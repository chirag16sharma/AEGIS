/* =====================================
   AEGIS - STATUS BADGE COLOURS
===================================== */

function getStatusBadgeClass(status) {
    const badgeClasses = {
        "Reported": "bg-danger",
        "Under Review": "bg-warning text-dark",
        "Assigned": "bg-info text-dark",
        "In Progress": "bg-primary",
        "Completed": "bg-success",
        "Verified": "bg-purple"
    };

    return badgeClasses[status] || "bg-secondary";
}


/* =====================================
   SUPERVISOR DASHBOARD COUNTS
===================================== */

function updateDashboardCounts() {
    const reports = JSON.parse(
        localStorage.getItem("aegisReports")
    ) || [];

    const counts = {
        totalReportsCount: reports.length,
        newReportsCount: reports.filter(r => r.status === "Reported").length,
        inProgressCount: reports.filter(r => r.status === "In Progress").length,
        completedCount: reports.filter(r => r.status === "Completed").length,
        verifiedCount: reports.filter(r => r.status === "Verified").length,
        roadCount: reports.filter(r => r.category === "Road").length,
        electricityCount: reports.filter(r => r.category === "Electricity").length,
        waterCount: reports.filter(r => r.category === "Water Supply").length,
        sanitationCount: reports.filter(r => r.category === "Sanitation").length
    };

    Object.keys(counts).forEach(function(id) {
        const element = document.getElementById(id);

        if (element) {
            element.textContent = counts[id];
        }
    });
}

updateDashboardCounts();


/* =====================================
   AEGIS - REPORT SUBMISSION
===================================== */

const reportForm = document.getElementById("reportForm");

if (reportForm) {
    reportForm.addEventListener("submit", function(event) {
        event.preventDefault();

        function saveReport(photoData) {
            const newReport = {
                id: "AEGIS" + Date.now(),
                title: document.getElementById("title").value,
                description: document.getElementById("description").value,
                category: document.getElementById("category").value,
                location: document.getElementById("location").value,
                latitude: parseFloat(document.getElementById("latitude").value),
                longitude: parseFloat(document.getElementById("longitude").value),
                photo: photoData,
                status: "Reported",
                statusHistory: [
                    {
                        status: "Reported",
                        date: new Date().toLocaleString()
                    }
                ]
            };

            let reports = JSON.parse(
                localStorage.getItem("aegisReports")
            ) || [];

            reports.push(newReport);

            localStorage.setItem(
                "aegisReports",
                JSON.stringify(reports)
            );

            updateDashboardCounts();

            alert("Your report has been submitted successfully!");

            reportForm.reset();

            if (imagePreview) {
                imagePreview.style.display = "none";
            }
        }

        const photoFile = document.getElementById("photo").files[0];

        if (photoFile) {
            const reader = new FileReader();

            reader.onload = function() {
                saveReport(reader.result);
            };

            reader.readAsDataURL(photoFile);
        } else {
            saveReport("");
        }
    });
}


/* =====================================
   IMAGE PREVIEW AND VALIDATION
===================================== */

const photoInput = document.getElementById("photo");
const imagePreview = document.getElementById("imagePreview");

if (photoInput && imagePreview) {
    photoInput.addEventListener("change", function() {
        const file = photoInput.files[0];

        if (!file) {
            imagePreview.style.display = "none";
            return;
        }

        if (!file.type.startsWith("image/")) {
            alert("Please select an image file!");
            photoInput.value = "";
            imagePreview.style.display = "none";
            return;
        }

        if (file.size > 5 * 1024 * 1024) {
            alert("Image size must be less than 5 MB!");
            photoInput.value = "";
            imagePreview.style.display = "none";
            return;
        }

        imagePreview.src = URL.createObjectURL(file);
        imagePreview.style.display = "block";
    });
}


/* =====================================
   DISPLAY SAVED REPORTS
===================================== */

const savedReportsContainer = document.getElementById("savedReports");

if (savedReportsContainer) {
    const savedReports = JSON.parse(
        localStorage.getItem("aegisReports")
    ) || [];

    savedReports.forEach(function(report) {
        const row = document.createElement("tr");

        const badgeClass = getStatusBadgeClass(report.status);

        row.innerHTML = `
            <td>${report.id}</td>
            <td>${report.title}</td>
            <td>${report.category}</td>
            <td>${report.location}</td>

            <td>
                <span class="badge ${badgeClass}">
                    ${report.status}
                </span>

                <select class="form-select status-select mt-2"
                    data-id="${report.id}">

                    <option value="Reported" ${report.status === "Reported" ? "selected" : ""}>Reported</option>
                    <option value="Under Review" ${report.status === "Under Review" ? "selected" : ""}>Under Review</option>
                    <option value="Assigned" ${report.status === "Assigned" ? "selected" : ""}>Assigned</option>
                    <option value="In Progress" ${report.status === "In Progress" ? "selected" : ""}>In Progress</option>
                    <option value="Completed" ${report.status === "Completed" ? "selected" : ""}>Completed</option>
                    <option value="Verified" ${report.status === "Verified" ? "selected" : ""}>Verified</option>

                </select>
            </td>

            <td>
                <button class="btn btn-primary btn-sm view-details"
                    data-id="${report.id}">
                    View Details
                </button>
            </td>
        `;

        savedReportsContainer.appendChild(row);
    });
}


/* =====================================
   SEARCH AND FILTER REPORTS
===================================== */

const searchInput = document.getElementById("searchInput");
const categoryFilter = document.getElementById("categoryFilter");
const statusFilter = document.getElementById("statusFilter");

function filterReports() {
    const searchValue = searchInput
        ? searchInput.value.toLowerCase()
        : "";

    const categoryValue = categoryFilter
        ? categoryFilter.value.toLowerCase()
        : "";

    const statusValue = statusFilter
        ? statusFilter.value.toLowerCase()
        : "";

    const rows = document.querySelectorAll(
        "#savedReports tr, table > tbody:not(#savedReports) tr"
    );

    rows.forEach(function(row) {
        const rowText = row.innerText.toLowerCase();

        const category = row.cells[2]
            ? row.cells[2].innerText.toLowerCase()
            : "";

        const status = row.cells[4]
            ? row.cells[4].innerText.toLowerCase()
            : "";

        const matchesSearch = rowText.includes(searchValue);

        const matchesCategory =
            categoryValue === "" || category === categoryValue;

        const matchesStatus =
            statusValue === "" || status.includes(statusValue);

        row.style.display =
            matchesSearch && matchesCategory && matchesStatus
                ? ""
                : "none";
    });
}

if (searchInput) {
    searchInput.addEventListener("input", filterReports);
}

if (categoryFilter) {
    categoryFilter.addEventListener("change", filterReports);
}

if (statusFilter) {
    statusFilter.addEventListener("change", filterReports);
}

filterReports();


/* =====================================
   UPDATE REPORT STATUS
===================================== */

document.addEventListener("change", function(event) {
    if (event.target.classList.contains("status-select")) {
        const reportId = event.target.dataset.id;
        const newStatus = event.target.value;

        let reports = JSON.parse(
            localStorage.getItem("aegisReports")
        ) || [];

        const report = reports.find(function(item) {
            return item.id === reportId;
        });

        if (report) {
            if (!report.statusHistory) {
                report.statusHistory = [];
            }

            report.statusHistory.push({
                status: newStatus,
                date: new Date().toLocaleString()
            });

            report.status = newStatus;

            localStorage.setItem(
                "aegisReports",
                JSON.stringify(reports)
            );

            alert("Report status updated!");

            location.reload();
        }
    }
});


/* =====================================
   VIEW REPORT DETAILS
===================================== */

document.addEventListener("click", function(event) {
    const button = event.target.closest(".view-details");

    if (!button) {
        return;
    }

    const reportId = button.dataset.id;

    const reports = JSON.parse(
        localStorage.getItem("aegisReports")
    ) || [];

    const report = reports.find(function(item) {
        return item.id === reportId;
    });

    if (report) {
        localStorage.setItem(
            "selectedReport",
            JSON.stringify(report)
        );

        window.location.href = "details.html";
    }
});


/* =====================================
   REPORT STATUS TIMELINE
===================================== */

const timelineReportId = document.getElementById("timelineReportId");
const statusTimeline = document.getElementById("statusTimeline");

if (timelineReportId || statusTimeline) {
    const savedReports = JSON.parse(
        localStorage.getItem("aegisReports")
    ) || [];

    if (savedReports.length > 0) {
        const latestReport = savedReports[savedReports.length - 1];

        if (timelineReportId) {
            timelineReportId.innerText =
                "Report ID: " + latestReport.id;
        }

        if (statusTimeline) {
            const stages = [
                "Reported",
                "Under Review",
                "Assigned",
                "In Progress",
                "Completed",
                "Verified"
            ];

            const currentStage = stages.indexOf(latestReport.status);

            statusTimeline.innerHTML = stages.map(function(stage, index) {
                return `
                    <li class="${index <= currentStage ? "active" : ""}">
                        ${stage}
                    </li>
                `;
            }).join("");
        }
    }
}


/* =====================================
   AEGIS - WORK ORDER ASSIGNMENT
===================================== */

const assignmentForm = document.getElementById("assignmentForm");

if (assignmentForm) {
    assignmentForm.addEventListener("submit", function(event) {
        event.preventDefault();

        const newWorkOrder = {
            id: "WO" + Date.now(),
            reportId: document.getElementById("reportId").value,
            worker: document.getElementById("worker").value,
            priority: document.getElementById("priority").value,
            deadline: document.getElementById("deadline").value,
            status: "Assigned"
        };

        let workOrders = JSON.parse(
            localStorage.getItem("aegisWorkOrders")
        ) || [];

        workOrders.push(newWorkOrder);

        localStorage.setItem(
            "aegisWorkOrders",
            JSON.stringify(workOrders)
        );

        alert("Work order assigned successfully!");

        assignmentForm.reset();
    });
}


/* =====================================
   AEGIS - WORKER TASK DASHBOARD
===================================== */

const workerTasksContainer = document.getElementById("workerTasks");

if (workerTasksContainer) {
    const workOrders = JSON.parse(
        localStorage.getItem("aegisWorkOrders")
    ) || [];

    if (workOrders.length === 0) {
        workerTasksContainer.innerHTML =
            "<p>No tasks have been assigned yet.</p>";
    } else {
        workOrders.forEach(function(order) {
            const card = document.createElement("div");
            card.className = "col-md-6";

            card.innerHTML = `
                <div class="card p-3 shadow-sm h-100">
                    <h5>Work Order: ${order.id}</h5>
                    <p><strong>Report ID:</strong> ${order.reportId}</p>
                    <p><strong>Worker:</strong> ${order.worker}</p>
                    <p><strong>Priority:</strong> ${order.priority}</p>
                    <p><strong>Deadline:</strong> ${order.deadline}</p>

                    <label class="form-label">Task Status</label>

                    <select class="form-select task-status"
                        data-id="${order.id}">

                        <option value="Assigned"
                            ${order.status === "Assigned" ? "selected" : ""}>
                            Assigned
                        </option>

                        <option value="In Progress"
                            ${order.status === "In Progress" ? "selected" : ""}>
                            In Progress
                        </option>

                        <option value="Completed"
                            ${order.status === "Completed" ? "selected" : ""}>
                            Completed
                        </option>

                    </select>
                </div>
            `;

            workerTasksContainer.appendChild(card);
        });
    }
}


/* =====================================
   UPDATE WORKER TASK STATUS
===================================== */

document.addEventListener("change", function(event) {
    if (event.target.classList.contains("task-status")) {
        const orderId = event.target.dataset.id;
        const newStatus = event.target.value;

        let workOrders = JSON.parse(
            localStorage.getItem("aegisWorkOrders")
        ) || [];

        const order = workOrders.find(function(item) {
            return item.id === orderId;
        });

        if (order) {
            const allowedNextStatus = {
                "Assigned": "In Progress",
                "In Progress": "Completed"
            };

            if (newStatus !== allowedNextStatus[order.status]) {
                alert("You cannot skip a status! Please follow the correct order.");

                event.target.value = order.status;
                return;
            }

            order.status = newStatus;

            localStorage.setItem(
                "aegisWorkOrders",
                JSON.stringify(workOrders)
            );

            alert("Task status updated successfully!");
        }
    }
});