
const API = "http://localhost:8080/api";

const email = localStorage.getItem("userEmail");
const role = localStorage.getItem("userRole");

document.getElementById("userEmail").textContent = email || "Candidate";

function logout() {
    localStorage.clear();
    sessionStorage.clear();

    window.location.replace("login.html");
}

async function loadJobs() {
    const container = document.getElementById("jobsList");

    try {
        const response = await fetch(`${API}/jobs`);

        if (!response.ok) {
            throw new Error("Unable to load jobs");
        }

        const jobs = await response.json();
        container.innerHTML = "";

        if (jobs.length === 0) {
            container.textContent = "No jobs available currently.";
            return;
        }

        jobs.forEach(job => {
            const card = document.createElement("div");
            card.className = "job-card";

            const title = document.createElement("h3");
            title.textContent = job.jobTitle;

            const company = document.createElement("p");
            company.textContent = "Company: " + job.companyName;

            const location = document.createElement("p");
            location.textContent = "Location: " + job.location;

            const type = document.createElement("p");
            type.textContent = "Job Type: " + job.jobType;

            const salary = document.createElement("p");
            salary.textContent = "Salary: " + (job.salary || "Not specified");

            const description = document.createElement("p");
            description.textContent = job.description;

            const applyButton = document.createElement("button");
            applyButton.textContent = "Apply Now";

            applyButton.addEventListener("click", function () {

                const candidateId = localStorage.getItem("userId");

                if (!candidateId) {
                    alert("Please login again.");
                    return;
                }

                const fileInput = document.createElement("input");
                fileInput.type = "file";
                fileInput.accept = ".pdf,application/pdf";

                fileInput.addEventListener("change", async function () {

                    const file = fileInput.files[0];

                    if (!file) return;

                    if (
                        file.type !== "application/pdf" ||
                        !file.name.toLowerCase().endsWith(".pdf")
                    ) {
                        alert("Please select a PDF resume.");
                        return;
                    }

                    if (file.size > 5 * 1024 * 1024) {
                        alert("Resume must be smaller than 5 MB.");
                        return;
                    }

                    try {
                        // Upload resume
                        const formData = new FormData();
                        formData.append("file", file);

                        const uploadResponse = await fetch(
                            `${API}/resumes/upload`,
                            {
                                method: "POST",
                                body: formData
                            }
                        );

                        const uploadResult = await uploadResponse.json();

                        if (!uploadResponse.ok) {
                            throw new Error(
                                uploadResult.message || "Resume upload failed"
                            );
                        }

                        // Submit application
                        const applicationResponse = await fetch(
                            `${API}/applications/apply`,
                            {
                                method: "POST",
                                headers: {
                                    "Content-Type": "application/json"
                                },
                                body: JSON.stringify({
                                    jobId: job.jobId,
                                    candidateId: Number(candidateId),
                                    resumePath: uploadResult.resumePath
                                })
                            }
                        );

                        const applicationResult =
                            await applicationResponse.json();

                        if (!applicationResponse.ok) {
                            throw new Error(
                                applicationResult.message || "Application failed"
                            );
                        }

                        alert("Application submitted successfully!");

                        loadMyApplications();

                    } catch (error) {
                        alert(error.message);
                    }
                });

                // Open file selector after registering change listener
                fileInput.click();
            });

            // Add job details to card
            card.append(
                title,
                company,
                location,
                type,
                salary,
                description,
                applyButton
            );

            container.appendChild(card);
        });

    } catch (error) {
        container.textContent = error.message;
    }
}


async function loadMyApplications() {

        const container = document.getElementById("myApplications");
        const candidateId = localStorage.getItem("userId");

        if (!candidateId) {
            container.textContent = "Please login again.";
            return;
        }

        try {
            const response = await fetch(
                `${API}/applications/candidate/${candidateId}`
            );

            if (!response.ok) {
                throw new Error("Unable to load your applications");
            }

            const applications = await response.json();
            container.innerHTML = "";

            if (applications.length === 0) {
                container.textContent = "You haven't applied for any jobs yet.";
                return;
            }

            applications.forEach(application => {

                const card = document.createElement("div");
                card.className = "job-card";

                const title = document.createElement("h3");
                title.textContent = application.jobTitle;

                const company = document.createElement("p");
                company.textContent = "Company: " + application.companyName;

                const status = document.createElement("p");
                status.textContent = "Application Status: " + application.status;

                const date = document.createElement("p");
                date.textContent = "Applied On: " +
                    (application.appliedAt
                        ? new Date(application.appliedAt).toLocaleDateString()
                        : "Not available");

                card.append(title, company, status, date);
                container.appendChild(card);
            });

        } catch (error) {
            container.textContent = error.message;
        }
    }


    if (role === "candidate") {
        loadJobs();
        loadMyApplications();
    } else {
        window.location.href = "login.html";
    }
