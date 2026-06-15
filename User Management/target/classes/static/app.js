// ============================================================
// User Management Service — app.js
// Port 8081 | Handles Login & Registration
// Session is forwarded to other services via URL params (no API dependency).
// ============================================================

const API_URL = 'http://localhost:8081/api/users';

// URLs of other microservice frontends
const EVENT_SERVICE_USER_URL  = 'http://localhost:8082/events.html';
const EVENT_SERVICE_ADMIN_URL = 'http://localhost:8082/admin-events.html';

function showSection(sectionId, btn) {
    document.querySelectorAll('.section').forEach(sec => sec.classList.remove('active'));
    document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
    document.getElementById(sectionId).classList.add('active');
    if (btn) btn.classList.add('active');
}

// Register functionality
document.getElementById('registerForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const user = {
        name: document.getElementById('regName').value,
        email: document.getElementById('regEmail').value,
        password: document.getElementById('regPassword').value,
        phone: document.getElementById('regPhone').value
    };

    try {
        const response = await fetch(`${API_URL}/register`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(user)
        });
        if (response.ok) {
            alert('Account created successfully! You can now login.');
            e.target.reset();
            document.querySelectorAll('.tab-btn')[0].click();
        } else {
            alert('Registration failed. The email may already be in use.');
        }
    } catch (err) {
        alert('Could not connect to the server. Make sure the Spring Boot backend is running.');
    }
});

// Login functionality
document.getElementById('loginForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const creds = {
        email: document.getElementById('logEmail').value,
        password: document.getElementById('logPassword').value
    };

    const msg = document.getElementById('loginMessage');

    try {
        const response = await fetch(`${API_URL}/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(creds)
        });

        if (response.ok) {
            const user = await response.json();

            // Store in this service's own localStorage (port 8081 scope)
            localStorage.setItem('currentUser', JSON.stringify(user));

            msg.style.color = '#00cec9';
            msg.textContent = `Welcome back, ${user.name}! Redirecting...`;

            setTimeout(() => {
                if (user.role === 'ADMIN') {
                    window.location.href = 'admin-dashboard.html';
                } else {
                    window.location.href = 'user-dashboard.html';
                }
            }, 1000);

        } else {
            msg.style.color = '#ff7675';
            msg.textContent = 'Invalid email or password.';
        }
    } catch (err) {
        msg.style.color = '#ff7675';
        msg.textContent = 'Could not connect to the server.';
    }
});
