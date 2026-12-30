
const API = "http://localhost:8080/api";

const email = localStorage.getItem("userEmail");
const role = (localStorage.getItem("userRole") || "").toLowerCase();


document.getElementById("userEmail").textContent = email || "Recruiter";

function logout() {
    localStorage.clear();
    sessionStorage.clear();

    window.location.replace("login.html");
}

const jobForm = document.getElementById("jobForm");

if (jobForm) {
    jobForm.addEventListener("submit", async function (e) {
        e.preventDefault();

        const data = {
            recruiterId: Number(localStorage.getItem("userId")),
            jobTitle: document.getElementById("jobTitle").value,
            companyName: document.getElementById("companyName").value,
            location: document.getElementById("location").value,
            jobType: document.getElementById("jobType").value,
            salary: document.getElementById("salary").value,
            description: document.getElementById("description").value,
            requirements: document.getElementById("requirements").value
        };

        try {
            const response = await fetch(`${API}/jobs/post`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(data)
            });

            const result = await response.json();

            if (!response.ok) {
                throw new Error(result.message || "Job posting failed");
            }

            document.getElementById("message").textContent =
                "Job posted successfully!";

            jobForm.reset();
            loadMyJobs();

        } catch (error) {
            document.getElementById("message").textContent = error.message;
        }
    });
}


async function loadMyJobs() {
    const container = document.getElementById("myJobs");
    const recruiterId = localStorage.getItem("userId");

    try {
        const response = await fetch(
            `${API}/jobs/recruiter/${recruiterId}`
        );

        if (!response.ok) {
            throw new Error("Unable to load jobs");
        }

        const jobs = await response.json();
        container.innerHTML = "";

        if (jobs.length === 0) {
            container.textContent = "You have not posted any jobs yet.";
            return;
        }

        jobs.forEach(job => {
            const card = document.createElement("div");
            card.className = "job-card";

            const title = document.createElement("h3");
            title.textContent = job.jobTitle;

            const company = document.createElement("p");
            company.textContent = job.companyName;

            const location = document.createElement("p");
            location.textContent = job.location;

            const deleteBtn = document.createElement("button");
            deleteBtn.textContent = "Delete Job";
            deleteBtn.className = "delete-btn";

            deleteBtn.addEventListener("click", () => {
                deleteJob(job.jobId);
            });

            const editBtn = document.createElement("button");
            editBtn.textContent = "Edit Job";
            editBtn.className = "edit-btn";

            editBtn.addEventListener("click", () => {
                editJob(job);
            });

            const applicantsBtn = document.createElement("button");
            applicantsBtn.textContent = "View Applicants";
            applicantsBtn.className = "applicants-btn";

            applicantsBtn.addEventListener("click", () => {
                loadApplicants(job.jobId);
            });

            card.append(title, company, location, editBtn, deleteBtn, applicantsBtn);
            container.appendChild(card);
        });

    } catch (error) {
        container.textContent = error.message;
    }
}

async function deleteJob(jobId) {
    const recruiterId = localStorage.getItem("userId");

    if (!confirm("Are you sure you want to delete this job?")) {
        return;
    }

    try {
        const response = await fetch(
            `${API}/jobs/${jobId}?recruiterId=${recruiterId}`,
            {
                method: "DELETE"
            }
        );

        if (!response.ok) {
            throw new Error("Unable to delete job");
        }

        alert("Job deleted successfully!");
        loadMyJobs();

    } catch (error) {
        alert(error.message);
    }
}


async function editJob(job) {

    const jobTitle = prompt("Enter job title:", job.jobTitle);
    if (jobTitle === null) return;

    const companyName = prompt("Enter company name:", job.companyName);
    if (companyName === null) return;

    const location = prompt("Enter location:", job.location);
    if (location === null) return;

    const jobType = prompt("Enter job type:", job.jobType);
    if (jobType === null) return;

    const salary = prompt("Enter salary:", job.salary);
    if (salary === null) return;

    const description = prompt("Enter description:", job.description);
    if (description === null) return;

    const requirements = prompt("Enter requirements:", job.requirements);
    if (requirements === null) return;

    const recruiterId = localStorage.getItem("userId");

    const updatedJob = {
        jobTitle,
        companyName,
        location,
        jobType,
        salary,
        description,
        requirements
    };

    try {
        const response = await fetch(
            `${API}/jobs/${job.jobId}?recruiterId=${recruiterId}`,
            {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(updatedJob)
            }
        );

        if (!response.ok) {
            throw new Error("Unable to update job");
        }

        alert("Job updated successfully!");
        loadMyJobs();

    } catch (error) {
        alert(error.message);
    }
}



async function loadApplicants(jobId) {
    const container = document.getElementById("applicantsList");

    container.innerHTML = "Loading applicants...";

    try {
        const response = await fetch(
            `${API}/applications/job/${jobId}`
        );

        if (!response.ok) {
            throw new Error("Unable to load applicants");
        }

        const applicants = await response.json();
        container.innerHTML = "";

        if (applicants.length === 0) {
            container.textContent = "No applicants for this job yet.";
            return;
        }

        applicants.forEach(applicant => {
            const card = document.createElement("div");
            card.className = "job-card";

            const name = document.createElement("h3");
            name.textContent = applicant.candidateName || "Candidate";

            const email = document.createElement("p");
            email.textContent = "Email: " + applicant.email;

            const skills = document.createElement("p");
            skills.textContent = "Skills: " + applicant.skills;

            const resume = document.createElement("a");
            resume.textContent = "View / Download Resume";
            resume.href = `http://localhost:8080${applicant.resumePath}`;
            resume.target = "_blank";
            resume.rel = "noopener noreferrer";

            const status = document.createElement("p");
            status.textContent = "Status: " + applicant.status;

            const acceptBtn = document.createElement("button");
            acceptBtn.textContent = "Accept";
            acceptBtn.className = "accept-btn";

            acceptBtn.addEventListener("click", () => {
                updateApplicationStatus(
                    applicant.applicationId, "ACCEPTED", jobId
                );
            });

            const rejectBtn = document.createElement("button");
            rejectBtn.textContent = "Reject";
            rejectBtn.className = "reject-btn";

            rejectBtn.addEventListener("click", () => {
                updateApplicationStatus(
                    applicant.applicationId, "REJECTED", jobId
                );
            });

            card.append(
                name, email, skills, resume, status,
                acceptBtn, rejectBtn
            );

            container.appendChild(card);
        });

    } catch (error) {
        container.textContent = error.message;
    }
}

async function updateApplicationStatus(applicationId, status, jobId) {
    if (!confirm(`Are you sure you want to ${status.toLowerCase()} this application?`)) {
        return;
    }

    try {
        const response = await fetch(
            `${API}/applications/${applicationId}/status`,
            {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({ status: status })
            }
        );

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Unable to update status");
        }

        alert(`Application ${status.toLowerCase()} successfully!`);
        loadApplicants(jobId);

    } catch (error) {
        alert(error.message);
    }
}





if (role === "recruiter") {
    loadMyJobs();
}
