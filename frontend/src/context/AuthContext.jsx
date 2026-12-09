import { createContext, useContext, useEffect, useState } from 'react';
import { api, getToken, setToken } from '../api/client';

/**
 * Keeps track of the logged-in user for the whole app.
 * The JWT token is saved in localStorage so the user stays logged in after a page refresh.
 */
const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(Boolean(getToken()));

  // On page load: if we have a token, ask the backend who we are
  useEffect(() => {
    if (!getToken()) return;
    api
      .me()
      .then(setUser)
      .catch(() => setToken(null))
      .finally(() => setLoading(false));
  }, []);

  // client.js fires this event when the backend answers 401 (expired token)
  useEffect(() => {
    const onExpired = () => setUser(null);
    window.addEventListener('auth:expired', onExpired);
    return () => window.removeEventListener('auth:expired', onExpired);
  }, []);

  async function login(email, password) {
    const response = await api.login({ email, password });
    setToken(response.token);
    setUser(response.user);
    return response.user;
  }

  async function register(fullName, email, password) {
    const response = await api.register({ fullName, email, password });
    setToken(response.token);
    setUser(response.user);
    return response.user;
  }

  function logout() {
    setToken(null);
    setUser(null);
  }

  const value = { user, loading, isAdmin: user?.role === 'ADMIN', login, register, logout };
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

// eslint-disable-next-line react-refresh/only-export-components
export function useAuth() {
  return useContext(AuthContext);
}
