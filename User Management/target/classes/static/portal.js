// ============================================================
// portal.js — User Management Service Navigation Helper
// Port 8081 | Used by dashboards to launch other microservices.
//
// The session lives in localStorage at port 8081. When the user
// clicks a microservice button, we build URL params from that
// session and navigate. The target service reads the params and
// caches them in its own localStorage (different origin/port).
// Zero API calls between services — just a URL handoff.
// ============================================================

/**
 * Navigate to a microservice page, forwarding the session via URL params.
 * @param {string} targetUrl  - Full URL of the target microservice page.
 */
function goToService(targetUrl) {
    const stored = localStorage.getItem('currentUser');
    if (!stored) {
        alert('Session expired. Please log in again.');
        window.location.href = 'index.html';
        return;
    }
    const user = JSON.parse(stored);
    const params = new URLSearchParams({
        userId: user.id,
        name:   user.name,
        email:  user.email,
        phone:  user.phone || '',
        role:   (user.role || 'USER').trim().toUpperCase()
    });
    window.location.href = `${targetUrl}?${params}`;
}

/**
 * Logout from the User Management portal.
 */
function portalLogout() {
    localStorage.removeItem('currentUser');
    window.location.href = 'index.html';
}

/**
 * Guard: ensure a valid session exists on dashboard pages.
 * @param {string} [requiredRole] - 'ADMIN' or 'USER'
 * @returns {Object|null}
 */
function requireSession(requiredRole = null) {
    const stored = localStorage.getItem('currentUser');
    if (!stored) {
        window.location.href = 'index.html';
        return null;
    }
    const user = JSON.parse(stored);
    if (requiredRole && user.role !== requiredRole) {
        alert(`Access Denied. This page requires the ${requiredRole} role.`);
        window.location.href = 'index.html';
        return null;
    }
    return user;
}
