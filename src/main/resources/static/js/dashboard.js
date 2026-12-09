
document.addEventListener("DOMContentLoaded", function () {

    const userId =
        localStorage.getItem("userId") ||
        sessionStorage.getItem("userId");

    const storedName =
        localStorage.getItem("name") ||
        sessionStorage.getItem("name") ||
        "Learner";

    document.getElementById("userName").textContent = storedName;
    document.getElementById("welcomeName").textContent = storedName;
    document.getElementById("userAvatar").textContent =
        storedName.charAt(0).toUpperCase();

    // Sidebar mobile menu
    const menuToggle = document.getElementById("menuToggle");
    const sidebar = document.getElementById("sidebar");

    menuToggle.addEventListener("click", function () {
        sidebar.classList.toggle("open");
    });

    // Close sidebar when clicking outside on mobile
    document.addEventListener("click", function (event) {
        if (
            window.innerWidth <= 850 &&
            !sidebar.contains(event.target) &&
            !menuToggle.contains(event.target)
        ) {
            sidebar.classList.remove("open");
        }
    });

    // Global search
    document.getElementById("globalSearch").addEventListener("keydown", function (event) {
        if (event.key === "Enter") {
            const searchValue = this.value.trim();

            if (searchValue) {
                window.location.href =
                    "explore-teachers.html?search=" +
                    encodeURIComponent(searchValue);
            }
        }
    });

    // Keyboard shortcut /
    document.addEventListener("keydown", function (event) {
        if (
            event.key === "/" &&
            !["INPUT", "TEXTAREA"].includes(document.activeElement.tagName)
        ) {
            event.preventDefault();
            document.getElementById("globalSearch").focus();
        }
    });

    // Logout
    document.getElementById("logoutButton").addEventListener("click", function (event) {
        event.preventDefault();

        localStorage.removeItem("token");
        localStorage.removeItem("tokenType");
        localStorage.removeItem("userId");
        localStorage.removeItem("name");
        localStorage.removeItem("email");

        sessionStorage.removeItem("token");
        sessionStorage.removeItem("tokenType");
        sessionStorage.removeItem("userId");
        sessionStorage.removeItem("name");
        sessionStorage.removeItem("email");

        window.location.href = "login.html";
    });

    // Load user skills
    if (!userId) {
        document.getElementById("learningSummary").textContent =
            "Log in to view your learning interests.";

        document.getElementById("teachingSummary").textContent =
            "Log in to view your teaching skills.";

        return;
    }

    const token =
        localStorage.getItem("token") ||
        sessionStorage.getItem("token");

    const headers = {};

    if (token) {
        headers["Authorization"] = "Bearer " + token;
    }

    fetch("/api/user-skills/" + encodeURIComponent(userId), {
        method: "GET",
        headers: headers
    })
    .then(async response => {
        if (!response.ok) {
            throw new Error("Unable to load user skills.");
        }

        return response.json();
    })
    .then(data => {

        const skills = Array.isArray(data) ? data : [];

        const learning = skills.filter(item =>
            String(item.skillType || item.type || "").toUpperCase() === "LEARN"
        );

        const teaching = skills.filter(item =>
            String(item.skillType || item.type || "").toUpperCase() === "TEACH"
        );

        document.getElementById("learningCount").textContent = learning.length;
        document.getElementById("teachingCount").textContent = teaching.length;

        document.getElementById("learningSummary").textContent =
            learning.length
                ? learning.map(item => item.skill?.name || item.skillName || "Skill").join(", ")
                : "No learning interests added yet.";

        document.getElementById("teachingSummary").textContent =
            teaching.length
                ? teaching.map(item => item.skill?.name || item.skillName || "Skill").join(", ")
                : "No teaching skills added yet.";

    })
    .catch(error => {
        console.error(error);

        document.getElementById("learningSummary").textContent =
            "Could not load learning interests.";

        document.getElementById("teachingSummary").textContent =
            "Could not load teaching skills.";
    });

});
