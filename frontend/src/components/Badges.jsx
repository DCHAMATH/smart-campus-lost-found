import { statusLabel } from '../constants';

export function TypeBadge({ type }) {
  return <span className={`badge badge--${type.toLowerCase()}`}>{type === 'LOST' ? 'Lost' : 'Found'}</span>;
}

export function StatusBadge({ status }) {
  return <span className={`status status--${status.toLowerCase()}`}>{statusLabel(status)}</span>;
}

export function VerifiedBadge({ verified }) {
  return verified ? (
    <span className="status status--verified">✓ Verified</span>
  ) : (
    <span className="status status--pending">Pending review</span>
  );
}
