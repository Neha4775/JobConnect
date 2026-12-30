
const API = "http://localhost:8080/api";

async function searchJobs() {
    const keyword = document.getElementById("keyword").value;
    const location = document.getElementById("location").value;
    const jobType = document.getElementById("jobType").value;

    const params = new URLSearchParams({
        keyword,
        location,
        jobType
    });

    const jobsList = document.getElementById("jobsList");
    const message = document.getElementById("message");

    jobsList.innerHTML = "Loading jobs...";
    message.textContent = "";

    try {
        const response = await fetch(`${API}/jobs/search?${params}`);
        if (!response.ok) throw new Error("Unable to load jobs");

        const jobs = await response.json();

        jobsList.innerHTML = "";

        if (jobs.length === 0) {
            jobsList.textContent = "No jobs found.";
            return;
        }

        jobs.forEach(job => {
            const card = document.createElement("div");
            card.className = "job-card";

            const title = document.createElement("h3");
            title.textContent = job.jobTitle;

            const company = document.createElement("p");
            company.textContent = "Company: " + job.companyName;

            const locationText = document.createElement("p");
            locationText.textContent = "Location: " + job.location;

            const type = document.createElement("p");
            type.textContent = "Job Type: " + job.jobType;

            const salary = document.createElement("p");
            salary.textContent = "Salary: " + (job.salary || "Not specified");

            const description = document.createElement("p");
            description.textContent = job.description;

            card.append(title, company, locationText, type, salary, description);
            jobsList.appendChild(card);
        });

    } catch (error) {
        jobsList.textContent = error.message;
    }
}

searchJobs();
