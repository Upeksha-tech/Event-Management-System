const API_URL = 'http://localhost:8081/api/users';

// Load Users
async function loadUsers() {
    try {
        const res = await fetch(API_URL);
        const users = await res.json();
        renderTable(users);
    } catch(e) {
        console.error('Failed to fetch users', e);
    }
}

// Search Users
async function searchUsers() {
    const query = document.getElementById('searchInput').value;
    if(!query) return loadUsers();
    
    try {
        const res = await fetch(`${API_URL}/search?name=${encodeURIComponent(query)}`);
        if(res.ok) {
            const users = await res.json();
            renderTable(users);
        }
    } catch(e) {
        console.error('Search failed', e);
    }
}

// Change Role
async function changeRole(id, selectElement) {
    const newRole = selectElement.value;
    try {
        const res = await fetch(`${API_URL}/${id}/role`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ role: newRole })
        });
        if(res.ok) {
            alert('Role updated successfully.');
        } else {
            alert('Failed to update role.');
            loadUsers(); // revert UI
        }
    } catch(e) {
        alert('Server error.');
    }
}

// Render table
function renderTable(users) {
    const tbody = document.getElementById('userTableBody');
    tbody.innerHTML = '';
    
    if(users.length === 0) {
        tbody.innerHTML = `<tr><td colspan="6" style="text-align:center;">No users found.</td></tr>`;
        return;
    }

    users.forEach(u => {
        tbody.innerHTML += `
            <tr>
                <td>#${u.id}</td>
                <td style="font-weight:600;">${u.name}</td>
                <td>${u.email}</td>
                <td>${u.phone}</td>
                <td>
                    <select onchange="changeRole(${u.id}, this)" style="background: rgba(0,0,0,0.5); color: #fff; padding: 5px; border-radius: 5px; border: 1px solid #a29bfe;">
                        <option value="USER" ${u.role === 'USER' ? 'selected' : ''}>USER</option>
                        <option value="ADMIN" ${u.role === 'ADMIN' ? 'selected' : ''}>ADMIN</option>
                    </select>
                </td>
                <td>
                    <button class="action-btn btn-delete" onclick="deleteUser(${u.id})">Delete</button>
                </td>
            </tr>
        `;
    });
}

// Delete User
async function deleteUser(id) {
    if(!confirm('Warning: Are you sure you want to permanently delete this user account?')) return;
    
    try {
        const res = await fetch(`${API_URL}/${id}`, { method: 'DELETE' });
        if(res.ok) {
            loadUsers(); // Refresh the table
        } else {
            alert('Failed to delete the user.');
        }
    } catch(e) {
        alert('Error communicating with the server.');
    }
}

// Initial load
loadUsers();
