// ============================================================
// session.js — Booking Service Session Utility
// Port 8083 | Reads user session from URL params or localStorage.
// ============================================================

const USER_MANAGEMENT_URL = 'http://localhost:8081';

function normalizeRole(role) {
    return (role || '').trim().toUpperCase();
}

function rolesMatch(actual, required) {
    return normalizeRole(actual) === normalizeRole(required);
}

function buildSessionUser(params) {
    return {
        id:    params.get('userId'),
        name:  params.get('name'),
        email: params.get('email'),
        phone: params.get('phone') || '',
        role:  normalizeRole(params.get('role'))
    };
}

function cacheUser(user) {
    localStorage.setItem('bookingServiceUser', JSON.stringify(user));
}

function getCachedUser() {
    const cached = localStorage.getItem('bookingServiceUser');
    if (!cached) return null;
    const user = JSON.parse(cached);
    user.role = normalizeRole(user.role);
    return user;
}

function redirectForRole(role) {
    if (normalizeRole(role) === 'ADMIN') {
        window.location.href = 'admin-dashboard.html';
    } else {
        window.location.href = 'user-dashboard.html';
    }
}

/**
 * Resolves the current user session.
 * @param {string} [requiredRole] - 'ADMIN' or 'USER'
 * @returns {Object|null} currentUser
 */
function resolveSession(requiredRole = null) {
    const params = new URLSearchParams(window.location.search);
    let currentUser = null;
    const fromUrl = params.has('userId') && params.has('role');

    if (fromUrl) {
        currentUser = buildSessionUser(params);
        cacheUser(currentUser);
        window.history.replaceState({}, document.title, window.location.pathname);
    }

    if (!currentUser) {
        currentUser = getCachedUser();
    }

    if (!currentUser || !currentUser.role) {
        alert('Session expired. Please log in again.');
        window.location.href = `${USER_MANAGEMENT_URL}/index.html`;
        return null;
    }

    if (requiredRole && !rolesMatch(currentUser.role, requiredRole)) {
        redirectForRole(currentUser.role);
        return null;
    }

    return currentUser;
}

/**
 * Navigate to another microservice page, forwarding session via URL params.
 */
function navigateWithSession(targetUrl) {
    const user = getCachedUser();
    if (!user) {
        alert('Session expired. Please log in again.');
        window.location.href = `${USER_MANAGEMENT_URL}/index.html`;
        return;
    }
    const params = new URLSearchParams({
        userId: user.id,
        name:   user.name,
        email:  user.email,
        phone:  user.phone || '',
        role:   user.role
    });
    window.location.href = `${targetUrl}?${params}`;
}

function authHeaders(user, extra = {}) {
    return {
        'X-User-Role': user.role,
        'X-User-Id': String(user.id),
        ...extra
    };
}

async function parseApiError(res) {
    try {
        const err = await res.json();
        return err.message || err.error || `Request failed (${res.status})`;
    } catch (_) {
        return `Request failed (${res.status})`;
    }
}

function goBackToPortal() {
    const user = getCachedUser();
    if (user && normalizeRole(user.role) === 'ADMIN') {
        window.location.href = `${USER_MANAGEMENT_URL}/admin-dashboard.html`;
        return;
    }
    window.location.href = `${USER_MANAGEMENT_URL}/user-dashboard.html`;
}

function logout() {
    localStorage.removeItem('bookingServiceUser');
    window.location.href = `${USER_MANAGEMENT_URL}/index.html`;
}
