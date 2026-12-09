import { useCallback, useEffect, useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { api } from '../api/client';
import { StatusBadge, TypeBadge, VerifiedBadge } from '../components/Badges';
import Spinner from '../components/Spinner';
import { useAuth } from '../context/AuthContext';
import { categoryIcon, formatDate } from '../constants';

const TABS = [
  ['pending', 'Waiting for review'],
  ['items', 'All reports'],
  ['users', 'Users'],
];

/** Admin panel: dashboard numbers, verify/remove reports, change status, block users. */
export default function Admin() {
  const { user: me } = useAuth();
  const location = useLocation();
  const [tab, setTab] = useState('pending');
  const [stats, setStats] = useState(null);
  const [items, setItems] = useState(null);
  const [users, setUsers] = useState(null);
  const [message, setMessage] = useState(location.state?.flash ?? '');
  const [error, setError] = useState('');

  const load = useCallback(async () => {
    try {
      const [s, i, u] = await Promise.all([api.admin.stats(), api.admin.items(), api.admin.users()]);
      setStats(s);
      setItems(i);
      setUsers(u);
    } catch (e) {
      setError(e.message);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  async function run(action, successMessage) {
    setError('');
    try {
      await action();
      setMessage(successMessage);
      await load();
    } catch (e) {
      setError(e.message);
    }
  }

  function removeItem(item) {
    if (!window.confirm(`Remove "${item.title}"? This cannot be undone.`)) return;
    run(() => api.admin.deleteItem(item.id), 'Report removed.');
  }

  if (!stats || !items || !users) return error ? <p className="container alert alert--error">{error}</p> : <Spinner />;

  const pending = items.filter((i) => !i.verified);

  return (
    <section className="container section">
      <div className="section__head">
        <h1>Admin panel</h1>
        <span className="muted">Signed in as {me.email}</span>
      </div>

      <div className="stats">
        <Stat label="Total reports" value={stats.totalItems} />
        <Stat label="Lost" value={stats.lostItems} tone="lost" />
        <Stat label="Found" value={stats.foundItems} tone="found" />
        <Stat label="Matched" value={stats.matchedItems} tone="matched" />
        <Stat label="Returned" value={stats.returnedItems} tone="returned" />
        <Stat label="Waiting for review" value={stats.pendingVerification} tone="pending" />
        <Stat label="Users" value={stats.totalUsers} />
      </div>

      {message && <p className="alert alert--success">{message}</p>}
      {error && <p className="alert alert--error">{error}</p>}

      <div className="tabs" role="tablist">
        {TABS.map(([key, label]) => (
          <button key={key} role="tab" className={tab === key ? 'is-active' : ''} onClick={() => setTab(key)}>
            {label}
            {key === 'pending' && pending.length > 0 && <span className="tabs__count">{pending.length}</span>}
          </button>
        ))}
      </div>

      {tab === 'pending' &&
        (pending.length === 0 ? (
          <p className="empty">All reports are verified. Nice!</p>
        ) : (
          <div className="list card">
            {pending.map((item) => (
              <div key={item.id} className="list__row">
                <span className="list__icon">{categoryIcon(item.category)}</span>
                <div className="list__main">
                  <Link to={`/items/${item.id}`} className="link"><strong>{item.title}</strong></Link>
                  <span className="muted">{item.description}</span>
                  <span className="muted">
                    {item.location} · {formatDate(item.eventDate)} · by {item.reporterName} ({item.reporterEmail})
                  </span>
                </div>
                <div className="list__badges">
                  <TypeBadge type={item.type} />
                  <button className="btn btn--primary btn--sm" onClick={() => run(() => api.admin.verify(item.id), 'Report verified and now public.')}>
                    Verify
                  </button>
                  <button className="btn btn--danger btn--sm" onClick={() => removeItem(item)}>Remove</button>
                </div>
              </div>
            ))}
          </div>
        ))}

      {tab === 'items' && (
        <div className="table-wrap card">
          <table className="table">
            <thead>
              <tr>
                <th>Item</th>
                <th>Type</th>
                <th>Reporter</th>
                <th>Date</th>
                <th>Verified</th>
                <th>Status</th>
                <th />
              </tr>
            </thead>
            <tbody>
              {items.map((item) => (
                <tr key={item.id}>
                  <td><Link to={`/items/${item.id}`} className="link">{item.title}</Link></td>
                  <td><TypeBadge type={item.type} /></td>
                  <td>{item.reporterName}</td>
                  <td>{formatDate(item.eventDate)}</td>
                  <td><VerifiedBadge verified={item.verified} /></td>
                  <td>
                    <StatusBadge status={item.status} />
                    {item.status !== 'RETURNED' && (
                      <button className="btn btn--ghost btn--xs" onClick={() => run(() => api.admin.setStatus(item.id, 'RETURNED'), 'Marked as returned.')}>
                        Mark returned
                      </button>
                    )}
                    {item.status !== item.type && (
                      <button className="btn btn--ghost btn--xs" onClick={() => run(() => api.admin.setStatus(item.id, item.type), 'Report reopened.')}>
                        Reopen
                      </button>
                    )}
                  </td>
                  <td><button className="btn btn--danger btn--xs" onClick={() => removeItem(item)}>Remove</button></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {tab === 'users' && (
        <div className="table-wrap card">
          <table className="table">
            <thead>
              <tr>
                <th>Name</th>
                <th>Email</th>
                <th>Role</th>
                <th>Joined</th>
                <th>Account</th>
              </tr>
            </thead>
            <tbody>
              {users.map((u) => (
                <tr key={u.id}>
                  <td>{u.fullName}</td>
                  <td>{u.email}</td>
                  <td>{u.role === 'ADMIN' ? <span className="status status--matched">Admin</span> : 'User'}</td>
                  <td>{formatDate(u.createdAt)}</td>
                  <td>
                    {u.id === me.id ? (
                      <span className="muted">You</span>
                    ) : (
                      <button
                        className={`btn btn--xs ${u.enabled ? 'btn--danger' : 'btn--found'}`}
                        onClick={() => run(() => api.admin.setUserEnabled(u.id, !u.enabled), u.enabled ? `${u.fullName} was blocked.` : `${u.fullName} was unblocked.`)}
                      >
                        {u.enabled ? 'Block' : 'Unblock'}
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}

function Stat({ label, value, tone = '' }) {
  return (
    <div className={`stat card ${tone ? `stat--${tone}` : ''}`}>
      <span className="stat__value">{value}</span>
      <span className="stat__label">{label}</span>
    </div>
  );
}
