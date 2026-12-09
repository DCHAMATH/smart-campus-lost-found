export default function Spinner({ label = 'Loading…' }) {
  return (
    <div className="spinner" role="status">
      <span className="spinner__circle" />
      <span>{label}</span>
    </div>
  );
}
