import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api } from '../api/client';
import ItemCard from '../components/ItemCard';
import Spinner from '../components/Spinner';

export default function Home() {
  const [items, setItems] = useState(null);
  const [error, setError] = useState('');
  const [search, setSearch] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    api
      .searchItems({})
      .then((all) => setItems(all.filter((i) => i.status === 'LOST' || i.status === 'FOUND').slice(0, 8)))
      .catch((e) => setError(e.message));
  }, []);

  return (
    <>
      <section className="hero">
        <div className="container hero__inner">
          <div>
            <p className="eyebrow">Smart Campus</p>
            <h1>
              Lost something on campus? <span>Found something?</span>
            </h1>
            <p className="hero__lead">
              One place for students and staff to report, search and recover lost belongings — instead of
              scrolling through group chats and notice boards.
            </p>
            <div className="hero__actions">
              <Link to="/report/lost" className="btn btn--lost btn--lg">I lost something</Link>
              <Link to="/report/found" className="btn btn--found btn--lg">I found something</Link>
            </div>
            <form
              className="hero__search"
              onSubmit={(e) => {
                e.preventDefault();
                navigate(`/browse?q=${encodeURIComponent(search.trim())}`);
              }}
            >
              <input
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                placeholder="Search: phone, keys, student card…"
                aria-label="Search items"
              />
              <button className="btn btn--primary">Search</button>
            </form>
          </div>
          <ol className="steps">
            <li>
              <strong>Report</strong>
              <span>Describe the item, where and when — add a photo.</span>
            </li>
            <li>
              <strong>Verify</strong>
              <span>An administrator checks the report to keep the board clean.</span>
            </li>
            <li>
              <strong>Match</strong>
              <span>The system suggests lost ↔ found reports that look alike.</span>
            </li>
            <li>
              <strong>Return</strong>
              <span>Contact each other and mark the item as returned.</span>
            </li>
          </ol>
        </div>
      </section>

      <section className="container section">
        <div className="section__head">
          <h2>Recently reported</h2>
          <Link to="/browse" className="link">See all items →</Link>
        </div>
        {error && <p className="alert alert--error">{error}</p>}
        {!items && !error && <Spinner />}
        {items && items.length === 0 && <p className="empty">No open reports yet.</p>}
        {items && items.length > 0 && (
          <div className="grid">
            {items.map((item) => (
              <ItemCard key={item.id} item={item} />
            ))}
          </div>
        )}
      </section>
    </>
  );
}
