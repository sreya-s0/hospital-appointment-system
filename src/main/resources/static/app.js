const BASE_URL = 'http://localhost:8080/api';

function showAlert(message, type = 'success') {
    const container = document.getElementById('alert-container');
    if(!container) return;
    container.innerHTML = `
        <div class="alert alert-${type} alert-dismissible fade show animate-fade-up" role="alert">
            ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    `;
}

// Authentication Handlers
const Auth = {
    setToken: (token) => localStorage.setItem('jwt_token', token),
    getToken: () => localStorage.getItem('jwt_token'),
    setUser: (user) => localStorage.setItem('auth_user', JSON.stringify(user)),
    getUser: () => JSON.parse(localStorage.getItem('auth_user')),
    logout: () => {
        localStorage.removeItem('jwt_token');
        localStorage.removeItem('auth_user');
        localStorage.removeItem('patientId');
        window.location.href = 'login.html';
    },
    isAuthenticated: () => !!localStorage.getItem('jwt_token')
};

async function apiFetch(endpoint, method = 'GET', body = null) {
    const options = {
        method,
        headers: {
            'Content-Type': 'application/json'
        }
    };
    
    const token = Auth.getToken();
    if (token) {
        options.headers['Authorization'] = `Bearer ${token}`;
    }
    
    if (body) {
        options.body = JSON.stringify(body);
    }
    
    try {
        const response = await fetch(`${BASE_URL}${endpoint}`, options);
        if (response.status === 401 || response.status === 403) {
            // Unauthorized or Forbidden
            Auth.logout();
            return null;
        }
        if (!response.ok) {
            if(response.status !== 409) {
                showAlert(`Error: ${response.statusText}`, 'danger');
            }
            return null;
        }
        if(response.status === 204) return true; // No content
        return await response.json();
    } catch (error) {
        showAlert('Network error occurred.', 'danger');
        console.error(error);
        return null;
    }
}

// Check role access on page load
document.addEventListener('DOMContentLoaded', () => {
    const user = Auth.getUser();
    
    // Update Navbar if user logged in
    const authLinks = document.getElementById('auth-links');
    if (authLinks) {
        if (user) {
            let dashLink = 'my-appointments.html'; // Default patient
            if (user.role === 'ROLE_ADMIN') dashLink = 'admin-dashboard.html';
            else if (user.role === 'ROLE_DOCTOR') dashLink = 'doctor-dashboard.html';
            else if (user.role === 'ROLE_NURSE') dashLink = 'nurse-dashboard.html';
            else if (user.role === 'ROLE_PATIENT') dashLink = 'patient-dashboard.html';
            
            authLinks.innerHTML = `
                <li class="nav-item"><a class="nav-link fw-bold text-primary" href="${dashLink}"><i class="fa-solid fa-gauge me-1"></i> Dashboard</a></li>
                <li class="nav-item"><a class="nav-link text-danger" href="#" onclick="Auth.logout()"><i class="fa-solid fa-right-from-bracket me-1"></i> Logout</a></li>
            `;
        } else {
            authLinks.innerHTML = `
                <li class="nav-item"><a class="nav-link" href="login.html">Login</a></li>
                <li class="nav-item ms-lg-3 mt-3 mt-lg-0"><a class="btn btn-primary px-4" href="register.html">Register</a></li>
            `;
        }
    }
});
