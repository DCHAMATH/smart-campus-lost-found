import { useState } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, isAdmin, logout } = useAuth();
  const [open, setOpen] = useState(false);
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    setOpen(false);
    navigate('/');
  }

  const close = () => setOpen(false);

  return (
    <header className="navbar">
      <div className="container navbar__inner">
        <Link to="/" className="brand" onClick={close}>
          <svg className="brand__mark" viewBox="0 0 64 64" aria-hidden="true">
            <rect width="64" height="64" rx="16" fill="currentColor" />
            <circle cx="28" cy="28" r="12" fill="none" stroke="#fff" strokeWidth="6" />
            <path d="M37 37l11 11" stroke="#fff" strokeWidth="7" strokeLinecap="round" />
          </svg>
          <span>
            Campus <strong>Lost &amp; Found</strong>
          </span>
        </Link>

        <button className="navbar__toggle" onClick={() => setOpen(!open)} aria-label="Menu">
          ☰
        </button>

        <nav className={`navbar__links ${open ? 'is-open' : ''}`}>
          <NavLink to="/browse" onClick={close}>Browse</NavLink>
          <NavLink to="/report/lost" onClick={close}>Report lost</NavLink>
          <NavLink to="/report/found" onClick={close}>Report found</NavLink>
          {user && <NavLink to="/my-reports" onClick={close}>My reports</NavLink>}
          {isAdmin && <NavLink to="/admin" onClick={close}>Admin</NavLink>}

          {user ? (
            <div className="navbar__user">
              <span className="avatar" title={user.email}>{user.fullName.charAt(0).toUpperCase()}</span>
              <button className="btn btn--ghost btn--sm" onClick={handleLogout}>Log out</button>
            </div>
          ) : (
            <div className="navbar__user">
              <NavLink to="/login" onClick={close}>Log in</NavLink>
              <Link to="/register" className="btn btn--primary btn--sm" onClick={close}>Sign up</Link>
            </div>
          )}
        </nav>
      </div>
    </header>
  );
}
