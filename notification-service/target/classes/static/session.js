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
    localStorage.setItem('notificationServiceUser', JSON.stringify(user));
}

function getCachedUser() {
    const cached = localStorage.getItem('notificationServiceUser');
    if (!cached) return null;
    const user = JSON.parse(cached);
    user.role = normalizeRole(user.role);
    return user;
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
        window.location.href = `${USER_MANAGEMENT_URL}/${normalizeRole(currentUser.role) === 'ADMIN' ? 'admin' : 'user'}-dashboard.html`;
        return null;
    }

    return currentUser;
}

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
    if (user) {
        window.location.href = `${USER_MANAGEMENT_URL}/${normalizeRole(user.role) === 'ADMIN' ? 'admin' : 'user'}-dashboard.html`;
        return;
    }
    window.location.href = `${USER_MANAGEMENT_URL}/index.html`;
}

function logout() {
    localStorage.removeItem('notificationServiceUser');
    window.location.href = `${USER_MANAGEMENT_URL}/index.html`;
}
