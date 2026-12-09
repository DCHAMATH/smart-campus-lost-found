// =====================================================================
//  API client: every call from React to the Spring Boot REST API
//  goes through request(), which adds the JWT token and handles errors.
// =====================================================================

// Empty = same server (Vite proxy in development, nginx in production).
// Set VITE_API_URL when the backend runs on a different domain.
const API_URL = import.meta.env.VITE_API_URL || '';
const TOKEN_KEY = 'lostfound_token';

export function getToken() {
  return localStorage.getItem(TOKEN_KEY);
}

export function setToken(token) {
  if (token) localStorage.setItem(TOKEN_KEY, token);
  else localStorage.removeItem(TOKEN_KEY);
}

/** Local images are returned as "/uploads/x.jpg"; Cloudinary images are full https URLs. */
export function imageSrc(url) {
  if (!url) return null;
  return url.startsWith('/') ? API_URL + url : url;
}

async function request(path, { method = 'GET', body, isForm = false } = {}) {
  const headers = {};
  const token = getToken();
  if (token) headers.Authorization = `Bearer ${token}`;
  if (body && !isForm) headers['Content-Type'] = 'application/json';

  const response = await fetch(API_URL + path, {
    method,
    headers,
    body: body ? (isForm ? body : JSON.stringify(body)) : undefined,
  });

  if (response.status === 204) return null; // No Content (e.g. after DELETE)

  const data = await response.json().catch(() => null);
  if (!response.ok) {
    if (response.status === 401 && token) {
      // token expired or user blocked -> log out
      setToken(null);
      window.dispatchEvent(new Event('auth:expired'));
    }
    throw new Error(data?.error || `Request failed (${response.status})`);
  }
  return data;
}

/** Builds "?type=LOST&q=phone" from an object, skipping empty values. */
function query(params = {}) {
  const search = new URLSearchParams();
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') search.append(key, value);
  });
  const text = search.toString();
  return text ? `?${text}` : '';
}

export const api = {
  // ---- authentication
  register: (data) => request('/api/auth/register', { method: 'POST', body: data }),
  login: (data) => request('/api/auth/login', { method: 'POST', body: data }),
  me: () => request('/api/auth/me'),

  // ---- items
  searchItems: (filters) => request(`/api/items${query(filters)}`),
  getItem: (id) => request(`/api/items/${id}`),
  myItems: () => request('/api/items/mine'),
  getMatches: (id) => request(`/api/items/${id}/matches`),
  createItem: (data) => request('/api/items', { method: 'POST', body: data }),
  updateItem: (id, data) => request(`/api/items/${id}`, { method: 'PUT', body: data }),
  deleteItem: (id) => request(`/api/items/${id}`, { method: 'DELETE' }),
  updateStatus: (id, status) => request(`/api/items/${id}/status`, { method: 'PATCH', body: { status } }),
  confirmMatch: (id, otherId) => request(`/api/items/${id}/match/${otherId}`, { method: 'POST' }),

  // ---- image upload (multipart/form-data)
  uploadImage: (file) => {
    const form = new FormData();
    form.append('file', file);
    return request('/api/uploads/image', { method: 'POST', body: form, isForm: true });
  },

  // ---- admin panel
  admin: {
    stats: () => request('/api/admin/stats'),
    items: (verified) => request(`/api/admin/items${query({ verified })}`),
    verify: (id) => request(`/api/admin/items/${id}/verify`, { method: 'PATCH' }),
    setStatus: (id, status) => request(`/api/admin/items/${id}/status`, { method: 'PATCH', body: { status } }),
    deleteItem: (id) => request(`/api/admin/items/${id}`, { method: 'DELETE' }),
    users: () => request('/api/admin/users'),
    setUserEnabled: (id, enabled) =>
      request(`/api/admin/users/${id}/enabled`, { method: 'PATCH', body: { enabled } }),
  },
};
