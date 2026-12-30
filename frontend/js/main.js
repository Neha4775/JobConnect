

function logout() {
    localStorage.clear();
    sessionStorage.clear();

    alert("You have logged out successfully.");

    window.location.replace("login.html");
}


function checkAccess(requiredRole) {
    const userId = localStorage.getItem("userId");
    const userRole = (
        localStorage.getItem("userRole") || ""
    ).toLowerCase();

    if (!userId || !userRole) {
        alert("Please login first.");
        window.location.href = "login.html";
        return false;
    }

    if (userRole !== requiredRole.toLowerCase()) {
        alert("You are not authorized to access this page.");

        if (userRole === "recruiter") {
            window.location.href = "recruiter-dashboard.html";
        } else {
            window.location.href = "candidate-dashboard.html";
        }

        return false;
    }

    return true;
}
