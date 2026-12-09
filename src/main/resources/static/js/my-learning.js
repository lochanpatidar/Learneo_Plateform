
document.addEventListener("DOMContentLoaded", () => {

    const API = "/api";

    const userId =
        localStorage.getItem("userId") ||
        sessionStorage.getItem("userId");

    const token =
        localStorage.getItem("token") ||
        sessionStorage.getItem("token");

    const grid = document.getElementById("learningSkillsGrid");
    const count = document.getElementById("learningSkillsCount");
    const toast = document.getElementById("toast");

    let learningSkills = [];

    // API headers
    function headers() {
        return {
            "Authorization": "Bearer " + token,
            "Content-Type": "application/json"
        };
    }

    // Toast message
    function showToast(message) {
        toast.textContent = message;
        toast.classList.add("show");

        setTimeout(() => {
            toast.classList.remove("show");
        }, 3000);
    }

    // Prevent HTML injection
    function escapeHTML(value) {
        return String(value ?? "").replace(/[&<>"']/g, char => ({
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#39;"
        }[char]));
    }

    // Load learning skills
    async function loadLearningSkills() {

        if (!userId || !token) {
            count.textContent = "0";

            grid.innerHTML = `
                <div class="empty-state">
                    <h3>Please Login</h3>
                    <p>Login to view your learning skills.</p>
                    <a href="login.html" class="btn">Login</a>
                </div>
            `;

            return;
        }

        grid.innerHTML = `
            <p class="sub">Loading your learning skills...</p>
        `;

        try {

            const response = await fetch(
                `${API}/user-skills/${encodeURIComponent(userId)}/type?type=LEARN`,
                {
                    method: "GET",
                    headers: headers()
                }
            );

            if (!response.ok) {
                throw new Error(
                    "Unable to load learning skills. HTTP " + response.status
                );
            }

            const data = await response.json();

            learningSkills = Array.isArray(data) ? data : [];

            count.textContent = learningSkills.length;

            renderLearningSkills();

        } catch (error) {

            console.error("Learning Skills Error:", error);

            grid.innerHTML = `
                <div class="empty-state">
                    <h3>Something went wrong</h3>
                    <p>${escapeHTML(error.message)}</p>
                    <button class="btn" id="retryLearningBtn">
                        Try Again
                    </button>
                </div>
            `;

            document.getElementById("retryLearningBtn")
                ?.addEventListener("click", loadLearningSkills);
        }
    }

    // Display learning skills
    function renderLearningSkills() {

        if (learningSkills.length === 0) {

            grid.innerHTML = `
                <div class="empty-state">
                    <h3>No Learning Skills Added Yet</h3>
                    <p>
                        Explore skills and start your learning journey.
                    </p>

                    <a href="explore-skills.html" class="btn">
                        Explore Skills
                    </a>
                </div>
            `;

            return;
        }

        grid.innerHTML = learningSkills.map(item => {

            const skillName =
                item.skill?.name ||
                item.skillName ||
                item.name ||
                "Untitled Skill";

            const description =
                item.description ||
                item.skill?.description ||
                "Start learning and improve your knowledge.";

            const level = item.skillLevel || "BEGINNER";
            const experience = item.experience ?? 0;

            return `
                <article class="item-card">

                    <div class="item-top">

                        <div class="person">
                            ${escapeHTML(skillName.charAt(0).toUpperCase())}
                        </div>

                        <div>
                            <h3>${escapeHTML(skillName)}</h3>
                            <span class="sub">
                                ${escapeHTML(level)} · Learning
                            </span>
                        </div>

                    </div>

                    <p>${escapeHTML(description)}</p>

                    <span class="tag">LEARNING</span>

                    <div style="margin-top:15px">
                        <small class="sub">
                            Experience: ${escapeHTML(experience)} years
                        </small>
                    </div>

                    <div class="item-actions">

                        <button class="btn soft"
                            data-action="details"
                            data-id="${escapeHTML(item.id)}">
                            Details
                        </button>

                        <button class="btn light"
                            data-action="remove"
                            data-id="${escapeHTML(item.id)}">
                            Remove
                        </button>

                    </div>

                </article>
            `;

        }).join("");
    }

    // Details and Remove actions
    grid.addEventListener("click", async event => {

        const button = event.target.closest("button[data-action]");

        if (!button) return;

        const id = button.dataset.id;
        const action = button.dataset.action;

        // Details
        if (action === "details") {

            const item = learningSkills.find(
                skill => String(skill.id) === String(id)
            );

            if (!item) {
                showToast("Learning skill not found.");
                return;
            }

            const name =
                item.skill?.name ||
                item.skillName ||
                item.name ||
                "Learning Skill";

            showToast(name + " selected.");

            return;
        }

        // Remove
        if (action === "remove") {

            const confirmed = confirm(
                "Are you sure you want to remove this learning skill?"
            );

            if (!confirmed) return;

            try {

                const response = await fetch(
                    `${API}/user-skills/${encodeURIComponent(id)}`,
                    {
                        method: "DELETE",
                        headers: headers()
                    }
                );

                if (!response.ok) {
                    throw new Error("Unable to remove learning skill.");
                }

                showToast("Learning skill removed successfully!");

                await loadLearningSkills();

            } catch (error) {

                console.error(error);
                showToast(error.message);
            }
        }
    });

    // Add skill button
    const addSkillBtn = document.getElementById("addSkillBtn");

    if (addSkillBtn) {
        addSkillBtn.addEventListener("click", () => {
            window.location.href = "explore-skills.html";
        });
    }

    // Mobile sidebar
    const menuBtn = document.getElementById("menuBtn");
    const sidebar = document.getElementById("sidebar");

    if (menuBtn && sidebar) {
        menuBtn.addEventListener("click", () => {
            sidebar.classList.toggle("open");
        });
    }

    // Initial load
    loadLearningSkills();

});
