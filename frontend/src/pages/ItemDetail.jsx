import { useCallback, useEffect, useState } from 'react';
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom';
import { api, imageSrc } from '../api/client';
import { StatusBadge, TypeBadge, VerifiedBadge } from '../components/Badges';
import Spinner from '../components/Spinner';
import { useAuth } from '../context/AuthContext';
import { categoryIcon, categoryLabel, formatDate } from '../constants';

export default function ItemDetail() {
  const { id } = useParams();
  const { user, isAdmin } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const [item, setItem] = useState(null);
  const [matches, setMatches] = useState([]);
  const [error, setError] = useState('');
  const [message, setMessage] = useState(location.state?.flash ?? '');
  const [busy, setBusy] = useState(false);

  const load = useCallback(async () => {
    try {
      const data = await api.getItem(id);
      setItem(data);
      const isOpen = data.status === 'LOST' || data.status === 'FOUND';
      setMatches(isOpen && data.verified ? await api.getMatches(id) : []);
    } catch (e) {
      setError(e.message);
    }
  }, [id]);

  useEffect(() => {
    setItem(null);
    setError('');
    load();
  }, [load, user]);

  /** Runs an API action, shows a message and reloads the item. */
  async function run(action, successMessage) {
    setBusy(true);
    setError('');
    try {
      await action();
      setMessage(successMessage);
      await load();
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }

  async function handleDelete() {
    if (!window.confirm('Delete this report? This cannot be undone.')) return;
    try {
      await api.deleteItem(item.id);
      navigate(isAdmin ? '/admin' : '/my-reports', { state: { flash: 'Report deleted.' } });
    } catch (e) {
      setError(e.message);
    }
  }

  if (error && !item) {
    return (
      <section className="container section">
        <p className="alert alert--error">{error}</p>
        <Link to="/browse" className="link">← Back to all items</Link>
      </section>
    );
  }
  if (!item) return <Spinner />;

  const canManage = user && (isAdmin || user.id === item.reporterId);
  const image = imageSrc(item.imageUrl);
  const isOpen = item.status === 'LOST' || item.status === 'FOUND';

  return (
    <section className="container section">
      <Link to="/browse" className="link">← Back to all items</Link>

      {message && <p className="alert alert--success">{message}</p>}
      {error && <p className="alert alert--error">{error}</p>}
      {!item.verified && (
        <p className="alert alert--warning">
          This report is waiting for admin verification. Only you and administrators can see it for now.
        </p>
      )}

      <div className="detail card">
        <div className="detail__image">
          {image ? <img src={image} alt={item.title} /> : <span className="detail__placeholder">{categoryIcon(item.category)}</span>}
        </div>

        <div className="detail__info">
          <div className="detail__badges">
            <TypeBadge type={item.type} />
            {!isOpen && <StatusBadge status={item.status} />}
            <VerifiedBadge verified={item.verified} />
          </div>
          <h1>{item.title}</h1>
          <p className="detail__description">{item.description}</p>

          <dl className="facts">
            <div><dt>Category</dt><dd>{categoryIcon(item.category)} {categoryLabel(item.category)}</dd></div>
            <div><dt>{item.type === 'LOST' ? 'Lost at' : 'Found at'}</dt><dd>{item.location}</dd></div>
            <div><dt>Date</dt><dd>{formatDate(item.eventDate)}</dd></div>
            <div><dt>Reported by</dt><dd>{item.reporterName}</dd></div>
          </dl>

          <div className="contact">
            {user && user.id === item.reporterId ? (
              <span>This is your report. Other users contact you at <strong>{item.reporterEmail}</strong>.</span>
            ) : user ? (
              <>
                <span>Contact the reporter:</span>
                <a className="link" href={`mailto:${item.reporterEmail}?subject=${encodeURIComponent(`About: ${item.title}`)}`}>
                  {item.reporterEmail}
                </a>
              </>
            ) : (
              <span>
                <Link to="/login" state={{ from: location.pathname }} className="link">Log in</Link> to see contact details.
              </span>
            )}
          </div>

          {item.status === 'MATCHED' && item.matchedItemId && (
            <p className="alert alert--info">
              Matched with <Link className="link" to={`/items/${item.matchedItemId}`}>{item.matchedItemTitle}</Link>.
              Arrange the hand-over, then mark it as returned.
            </p>
          )}
          {item.status === 'RETURNED' && <p className="alert alert--success">This item is back with its owner. 🎉</p>}

          {canManage && (
            <div className="detail__actions">
              {isAdmin && !item.verified && (
                <button className="btn btn--primary" disabled={busy}
                  onClick={() => run(() => api.admin.verify(item.id), 'Report verified and now public.')}>
                  Verify report
                </button>
              )}
              {item.status !== 'RETURNED' && (
                <button className="btn btn--found" disabled={busy}
                  onClick={() => run(() => api.updateStatus(item.id, 'RETURNED'), 'Marked as returned.')}>
                  Mark as returned
                </button>
              )}
              {!isOpen && (
                <button className="btn btn--ghost" disabled={busy}
                  onClick={() => run(() => api.updateStatus(item.id, item.type), 'Report reopened.')}>
                  Reopen
                </button>
              )}
              <Link to={`/items/${item.id}/edit`} className="btn btn--ghost">Edit</Link>
              <button className="btn btn--danger" disabled={busy} onClick={handleDelete}>Delete</button>
            </div>
          )}
        </div>
      </div>

      {isOpen && item.verified && (
        <div className="section">
          <div className="section__head">
            <h2>Possible matches</h2>
            <span className="muted">Compared by category, keywords, location and date</span>
          </div>
          {matches.length === 0 ? (
            <p className="empty">No similar {item.type === 'LOST' ? 'found' : 'lost'} reports yet. We will show them here as soon as they appear.</p>
          ) : (
            <div className="matches">
              {matches.map((match) => (
                <MatchRow
                  key={match.item.id}
                  match={match}
                  canConfirm={canManage}
                  busy={busy}
                  onConfirm={() =>
                    run(() => api.confirmMatch(item.id, match.item.id), 'Match confirmed! Both reports are now marked as matched.')
                  }
                />
              ))}
            </div>
          )}
        </div>
      )}
    </section>
  );
}

function MatchRow({ match, canConfirm, busy, onConfirm }) {
  const other = match.item;
  const image = imageSrc(other.imageUrl);
  return (
    <div className="match card">
      <div className="match__thumb">
        {image ? <img src={image} alt="" /> : <span>{categoryIcon(other.category)}</span>}
      </div>
      <div className="match__body">
        <div className="match__title">
          <TypeBadge type={other.type} />
          <Link to={`/items/${other.id}`} className="link">{other.title}</Link>
        </div>
        <p className="muted">📍 {other.location} · 📅 {formatDate(other.eventDate)}</p>
        <div className="chips">
          {match.reasons.map((reason) => (
            <span key={reason} className="chip">{reason}</span>
          ))}
        </div>
      </div>
      <div className="match__score">
        <strong>{match.score}%</strong>
        <div className="meter"><span style={{ width: `${match.score}%` }} /></div>
        {canConfirm && (
          <button className="btn btn--primary btn--sm" disabled={busy} onClick={onConfirm}>Confirm match</button>
        )}
      </div>
    </div>
  );
}
