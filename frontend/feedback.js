const baseUrl = "http://localhost:8080/feedback";  // your backend base URL

// Submit feedback
document.getElementById("feedbackForm").addEventListener("submit", async (e) => {
    e.preventDefault();

    const feedback = {
        customerName: document.getElementById("name").value,
        comments: document.getElementById("comments").value,
        rating: document.getElementById("rating").value
    };

    const res = await fetch(baseUrl, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(feedback)
    });

    if (res.ok) {
        alert("Feedback submitted!");
        loadFeedback();
    }
});

// Load all feedback
async function loadFeedback() {
    const res = await fetch(baseUrl);
    const data = await res.json();
    const tbody = document.querySelector("#feedbackTable tbody");
    tbody.innerHTML = "";
    data.forEach(f => {
        const row = `<tr>
      <td>${f.id}</td>
      <td>${f.customerName}</td>
      <td>${f.comments}</td>
      <td>${f.rating}</td>
    </tr>`;
        tbody.innerHTML += row;
    });
}

// Download CSV
function downloadCSV() {
    window.open(`${baseUrl}/export/csv`);
}

// Download PDF
function downloadPDF() {
    window.open(`${baseUrl}/export/pdf`);
}

// Load feedback on page load
window.onload = loadFeedback;