let csrfToken = null;

async function refreshCsrf() {
  const response = await fetch('/api/auth/csrf', { credentials: 'same-origin' });
  if (!response.ok) throw new Error('Could not initialize session security token');
  const data = await response.json();
  csrfToken = data.token;
  return csrfToken;
}

async function api(url, options = {}) {
  const method = (options.method || 'GET').toUpperCase();
  if (!['GET', 'HEAD', 'OPTIONS', 'TRACE'].includes(method) && !csrfToken) await refreshCsrf();
  const headers = new Headers(options.headers || {});
  if (options.body && !headers.has('Content-Type')) headers.set('Content-Type', 'application/json');
  if (!['GET', 'HEAD', 'OPTIONS', 'TRACE'].includes(method) && csrfToken) headers.set('X-CSRF-TOKEN', csrfToken);
  const response = await fetch(url, { ...options, method, headers, credentials: 'same-origin' });
  let data = null;
  const contentType = response.headers.get('content-type') || '';
  if (contentType.includes('application/json')) data = await response.json();
  if (!response.ok) {
    const detail = data?.message || data?.error || `Request failed (${response.status})`;
    const error = new Error(detail);
    error.status = response.status;
    error.data = data;
    throw error;
  }
  return data;
}

function showMessage(element, message, type = 'error') {
  if (!element) return;
  element.textContent = message;
  element.className = `message show ${type}`;
}

function escapeHtml(value) {
  return String(value ?? '').replace(/[&<>"']/g, char => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[char]));
}

function formatDate(value) {
  if (!value) return '';
  return new Date(`${value}T00:00:00`).toLocaleDateString(undefined, {day:'numeric', month:'short', year:'numeric'});
}

function roleHome(role) {
  return ({PATIENT:'/patient-dashboard.html', DOCTOR:'/doctor-dashboard.html', ADMIN:'/admin-dashboard.html'})[role] || '/';
}

async function requireRole(role) {
  try {
    const user = await api('/api/auth/me');
    if (role && user.role !== role) {
      window.location.href = roleHome(user.role);
      return null;
    }
    return user;
  } catch (_) {
    window.location.href = '/login.html';
    return null;
  }
}

async function logout() {
  try { await api('/api/auth/logout', { method: 'POST' }); } catch (error) { console.warn(error); }
  window.location.href = '/';
}
