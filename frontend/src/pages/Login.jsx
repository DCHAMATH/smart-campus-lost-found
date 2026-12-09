import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    setBusy(true);
    setError('');
    try {
      const user = await login(email, password);
      // go back to the page that asked for login, or to the right home page
      navigate(location.state?.from || (user.role === 'ADMIN' ? '/admin' : '/my-reports'), { replace: true });
    } catch (e) {
      setError(e.message);
      setBusy(false);
    }
  }

  return (
    <section className="container section auth">
      <form className="card form" onSubmit={handleSubmit}>
        <h1>Welcome back</h1>
        <p className="muted">Log in to report items and contact other users.</p>
        {error && <p className="alert alert--error">{error}</p>}
        <label className="field">
          <span>Email</span>
          <input type="email" required autoComplete="email" value={email} onChange={(e) => setEmail(e.target.value)} />
        </label>
        <label className="field">
          <span>Password</span>
          <input type="password" required autoComplete="current-password" value={password} onChange={(e) => setPassword(e.target.value)} />
        </label>
        <button className="btn btn--primary btn--block" disabled={busy}>{busy ? 'Logging in…' : 'Log in'}</button>
        <p className="muted center">
          No account yet? <Link to="/register" className="link">Sign up</Link>
        </p>
      </form>
    </section>
  );
}
