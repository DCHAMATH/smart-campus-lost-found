import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { api } from '../api/client';
import ItemCard from '../components/ItemCard';
import Spinner from '../components/Spinner';
import { CATEGORIES, STATUSES } from '../constants';

const FILTER_KEYS = ['type', 'q', 'category', 'status', 'location', 'from', 'to'];

/** Search & filter page. Filters live in the URL (?type=LOST&q=phone) so results can be shared. */
export default function Browse() {
  const [params, setParams] = useSearchParams();
  const [form, setForm] = useState(() => readParams(params));
  const [items, setItems] = useState(null);
  const [error, setError] = useState('');

  // Every time the URL filters change, ask the API for matching items
  useEffect(() => {
    const filters = readParams(params);
    setForm(filters);
    setItems(null);
    setError('');
    api.searchItems(filters).then(setItems).catch((e) => setError(e.message));
  }, [params]);

  function update(field, value) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  function apply(next) {
    const clean = Object.fromEntries(Object.entries(next).filter(([, v]) => v));
    setParams(clean);
  }

  function handleSubmit(event) {
    event.preventDefault();
    apply(form);
  }

  return (
    <section className="container section">
      <div className="section__head">
        <h1>Browse items</h1>
        <div className="segmented" role="tablist">
          {[
            ['', 'All'],
            ['LOST', 'Lost'],
            ['FOUND', 'Found'],
          ].map(([value, label]) => (
            <button
              key={label}
              role="tab"
              className={form.type === value ? 'is-active' : ''}
              onClick={() => apply({ ...form, type: value })}
            >
              {label}
            </button>
          ))}
        </div>
      </div>

      <form className="filters card" onSubmit={handleSubmit}>
        <label className="field field--wide">
          <span>Keyword</span>
          <input value={form.q} onChange={(e) => update('q', e.target.value)} placeholder="e.g. samsung, wallet" />
        </label>
        <label className="field">
          <span>Category</span>
          <select value={form.category} onChange={(e) => update('category', e.target.value)}>
            <option value="">All categories</option>
            {CATEGORIES.map((c) => (
              <option key={c.value} value={c.value}>{c.label}</option>
            ))}
          </select>
        </label>
        <label className="field">
          <span>Status</span>
          <select value={form.status} onChange={(e) => update('status', e.target.value)}>
            <option value="">Any status</option>
            {STATUSES.map((s) => (
              <option key={s.value} value={s.value}>{s.label}</option>
            ))}
          </select>
        </label>
        <label className="field">
          <span>Location</span>
          <input value={form.location} onChange={(e) => update('location', e.target.value)} placeholder="e.g. library" />
        </label>
        <label className="field">
          <span>From date</span>
          <input type="date" value={form.from} onChange={(e) => update('from', e.target.value)} />
        </label>
        <label className="field">
          <span>To date</span>
          <input type="date" value={form.to} onChange={(e) => update('to', e.target.value)} />
        </label>
        <div className="filters__actions">
          <button type="submit" className="btn btn--primary">Search</button>
          <button type="button" className="btn btn--ghost" onClick={() => setParams({})}>Clear</button>
        </div>
      </form>

      {error && <p className="alert alert--error">{error}</p>}
      {!items && !error && <Spinner />}
      {items && (
        <>
          <p className="muted results-count">
            {items.length} {items.length === 1 ? 'item' : 'items'} found
          </p>
          {items.length === 0 ? (
            <p className="empty">Nothing matches these filters. Try a different keyword or clear the filters.</p>
          ) : (
            <div className="grid">
              {items.map((item) => (
                <ItemCard key={item.id} item={item} />
              ))}
            </div>
          )}
        </>
      )}
    </section>
  );
}

function readParams(params) {
  return Object.fromEntries(FILTER_KEYS.map((key) => [key, params.get(key) ?? '']));
}
