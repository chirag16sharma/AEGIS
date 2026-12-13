// AEGIS Role-Based Access Control

const currentRole = localStorage.getItem("aegisRole");
const isLoggedIn = localStorage.getItem("aegisLoggedIn");

const currentPage = window.location.pathname
    .split("/")
    .pop()
    .toLowerCase();

// Login page must always remain accessible
if (currentPage !== "login.html") {

    // Check whether user is logged in
    if (isLoggedIn !== "true" || !currentRole) {
        window.location.href = "login.html";
    }

    // Page permissions
    const pagePermissions = {
        "index.html": ["admin", "supervisor", "worker"],
        "reports.html": ["admin", "supervisor"],
        "report.html": ["admin", "supervisor"],
        "details.html": ["admin", "supervisor"],
        "assignment.html": ["admin", "supervisor"],
        "worker.html": ["admin", "worker"],
        "verification.html": ["admin", "supervisor"],
        "map.html": ["admin", "supervisor", "worker"]
    };

    const allowedRoles = pagePermissions[currentPage];

    if (allowedRoles && !allowedRoles.includes(currentRole)) {
        alert("Access Denied! You are not authorized to view this page.");
        window.location.href = "login.html";
    }
}

// Logout function
function logout() {
    localStorage.removeItem("aegisLoggedIn");
    localStorage.removeItem("aegisUsername");
    localStorage.removeItem("aegisRole");

    window.location.href = "login.html";
}