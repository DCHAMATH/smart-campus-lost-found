import { useEffect, useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { api } from '../api/client';
import { StatusBadge, TypeBadge, VerifiedBadge } from '../components/Badges';
import Spinner from '../components/Spinner';
import { categoryIcon, formatDate } from '../constants';

/** All reports of the logged-in user, including the ones still waiting for verification. */
export default function MyReports() {
  const location = useLocation();
  const [items, setItems] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    api.myItems().then(setItems).catch((e) => setError(e.message));
  }, []);

  return (
    <section className="container section">
      <div className="section__head">
        <h1>My reports</h1>
        <div className="row-actions">
          <Link to="/report/lost" className="btn btn--lost btn--sm">+ Lost item</Link>
          <Link to="/report/found" className="btn btn--found btn--sm">+ Found item</Link>
        </div>
      </div>

      {location.state?.flash && <p className="alert alert--success">{location.state.flash}</p>}
      {error && <p className="alert alert--error">{error}</p>}
      {!items && !error && <Spinner />}
      {items && items.length === 0 && (
        <p className="empty">You have not reported anything yet.</p>
      )}

      {items && items.length > 0 && (
        <div className="list card">
          {items.map((item) => (
            <Link to={`/items/${item.id}`} key={item.id} className="list__row">
              <span className="list__icon">{categoryIcon(item.category)}</span>
              <div className="list__main">
                <strong>{item.title}</strong>
                <span className="muted">{item.location} · {formatDate(item.eventDate)}</span>
              </div>
              <div className="list__badges">
                <TypeBadge type={item.type} />
                <StatusBadge status={item.status} />
                <VerifiedBadge verified={item.verified} />
              </div>
            </Link>
          ))}
        </div>
      )}
    </section>
  );
}
