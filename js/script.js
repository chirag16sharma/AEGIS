const reportForm = document.getElementById("reportForm");

if (reportForm) {
    reportForm.addEventListener("submit", function(event) {

        event.preventDefault();

        alert("Your report has been submitted successfully!");

        reportForm.reset();

    });
}