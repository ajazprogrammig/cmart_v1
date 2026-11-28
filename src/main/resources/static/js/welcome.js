document.addEventListener("DOMContentLoaded", async () => {
    const emailEl = document.getElementById("adminEmail");
    const logoutBtn = document.getElementById("logoutBtn");

    try {
        const res = await fetch("/api/auth/session", {
            method: "GET",
            credentials: "same-origin"
        });
        if (!res.ok) {
            window.location.href = "/";
            return;
        }
        const data = await res.json();
        if (data.emailId && emailEl) {
            emailEl.textContent = data.emailId;
        }
    } catch (e) {
        window.location.href = "/";
    }

    logoutBtn.addEventListener("click", async () => {
        await fetch("/api/auth/logout", {
            method: "POST",
            credentials: "same-origin"
        });
        window.location.href = "/";
    });
});