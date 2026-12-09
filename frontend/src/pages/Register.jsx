import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Register() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ fullName: '', email: '', password: '', confirm: '' });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  function update(field, value) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    if (form.password !== form.confirm) {
      setError('Passwords do not match.');
      return;
    }
    setBusy(true);
    setError('');
    try {
      await register(form.fullName, form.email, form.password);
      navigate('/my-reports', { replace: true, state: { flash: 'Account created. Welcome!' } });
    } catch (e) {
      setError(e.message);
      setBusy(false);
    }
  }

  return (
    <section className="container section auth">
      <form className="card form" onSubmit={handleSubmit}>
        <h1>Create an account</h1>
        <p className="muted">For students and staff of the university.</p>
        {error && <p className="alert alert--error">{error}</p>}
        <label className="field">
          <span>Full name</span>
          <input required maxLength={100} autoComplete="name" value={form.fullName} onChange={(e) => update('fullName', e.target.value)} />
        </label>
        <label className="field">
          <span>Email</span>
          <input type="email" required autoComplete="email" value={form.email} onChange={(e) => update('email', e.target.value)} />
        </label>
        <label className="field">
          <span>Password (min. 6 characters)</span>
          <input type="password" required minLength={6} autoComplete="new-password" value={form.password} onChange={(e) => update('password', e.target.value)} />
        </label>
        <label className="field">
          <span>Repeat password</span>
          <input type="password" required minLength={6} autoComplete="new-password" value={form.confirm} onChange={(e) => update('confirm', e.target.value)} />
        </label>
        <button className="btn btn--primary btn--block" disabled={busy}>{busy ? 'Creating account…' : 'Sign up'}</button>
        <p className="muted center">
          Already registered? <Link to="/login" className="link">Log in</Link>
        </p>
      </form>
    </section>
  );
}
