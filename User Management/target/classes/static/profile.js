const API_URL = 'http://localhost:8081/api/users';

// Check authorization
let currentUser = JSON.parse(localStorage.getItem('currentUser'));
if(!currentUser) {
    alert("Please log in first.");
    window.location.href = 'index.html';
}

function logout() {
    localStorage.removeItem('currentUser');
    window.location.href = 'index.html';
}

// Load data into form
document.getElementById('welcomeText').textContent = `Welcome, ${currentUser.name}!`;
document.getElementById('profName').value = currentUser.name;
document.getElementById('profEmail').value = currentUser.email;
document.getElementById('profPhone').value = currentUser.phone;

// Update profile
document.getElementById('profileForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const updatedUser = {
        name: document.getElementById('profName').value,
        email: document.getElementById('profEmail').value,
        phone: document.getElementById('profPhone').value,
        password: document.getElementById('profPassword').value // Only sent if user typed something
    };

    try {
        const response = await fetch(`${API_URL}/${currentUser.id}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(updatedUser)
        });
        
        if(response.ok) {
            const user = await response.json();
            // Update local storage
            localStorage.setItem('currentUser', JSON.stringify(user));
            currentUser = user;
            
            alert('Profile updated successfully!');
            document.getElementById('welcomeText').textContent = `Welcome, ${currentUser.name}!`;
            document.getElementById('profPassword').value = ''; // clear password field
        } else {
            alert('Failed to update profile.');
        }
    } catch(err) {
        alert('Server error.');
    }
});
