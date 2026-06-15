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
    localStorage.setItem('crmServiceUser', JSON.stringify(user));
}

function getCachedUser() {
    const cached = localStorage.getItem('crmServiceUser');
    if (!cached) return null;
    const user = JSON.parse(cached);
    user.role = normalizeRole(user.role);
    return user;
}

function redirectForRole(role) {
    if (normalizeRole(role) === 'ADMIN') {
        window.location.href = 'admin-crm.html';
    } else {
        window.location.href = 'crm.html';
    }
}

function resolveSession(requiredRole = null) {
    const params = new URLSearchParams(window.location.search);
    let currentUser = null;

    if (params.has('userId') && params.has('role')) {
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

function authHeaders(user, extra = {}) {
    return {
        'X-User-Role': user.role,
        'X-User-Id': String(user.id),
        'X-User-Name': user.name || '',
        'X-User-Email': user.email || '',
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
    localStorage.removeItem('crmServiceUser');
    window.location.href = `${USER_MANAGEMENT_URL}/index.html`;
}
