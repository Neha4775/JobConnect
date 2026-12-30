const API = "http://localhost:8080/api";

// Candidate registration
const candidateForm = document.getElementById("candidateForm");

if (candidateForm) {
    candidateForm.addEventListener("submit", async function(e) {
        e.preventDefault();

        const data = {
            fullName: document.getElementById("fullName").value,
            email: document.getElementById("email").value,
            password: document.getElementById("password").value,
            phone: document.getElementById("phone").value,
            skills: document.getElementById("skills").value
        };

        await registerUser("/candidates/register", data);
    });
}

// Recruiter registration
const recruiterForm = document.getElementById("recruiterForm");

if (recruiterForm) {
    recruiterForm.addEventListener("submit", async function(e) {
        e.preventDefault();

        const data = {
            companyName: document.getElementById("companyName").value,
            recruiterName: document.getElementById("recruiterName").value,
            email: document.getElementById("email").value,
            password: document.getElementById("password").value,
            phone: document.getElementById("phone").value
        };

        await registerUser("/recruiters/register", data);
    });
}

// Common registration function
async function registerUser(endpoint, data) {
    const message = document.getElementById("message");

    try {
        const response = await fetch(API + endpoint, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(data)
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || result.error || "Registration failed");
        }

        message.textContent = "Registration successful! Please login.";
        message.style.color = "green";

    } catch (error) {
        message.textContent = error.message;
        message.style.color = "red";
    }
}

// Login
const loginForm = document.getElementById("loginForm");

if (loginForm) {
    loginForm.addEventListener("submit", async function(e) {
        e.preventDefault();

        const data = {
            email: document.getElementById("email").value,
            password: document.getElementById("password").value,
            role: document.getElementById("role").value
        };

        try {
            const response = await fetch(API + "/auth/login", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(data)
            });

            const result = await response.json();

            if (!response.ok) {
                throw new Error(result.error || result.message || "Login failed");
            }

            localStorage.setItem("userEmail", result.email);
            localStorage.setItem("userRole", result.role);
            localStorage.setItem("userId", result.userId);

            window.location.href = result.role === "candidate"
                ? "candidate-dashboard.html"
                : "recruiter-dashboard.html";

        } catch (error) {
            document.getElementById("message").textContent = error.message;
        }
    });
}