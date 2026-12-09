
document.addEventListener("DOMContentLoaded", () => {

    const API = "/api";

    const userId =
        localStorage.getItem("userId") ||
        sessionStorage.getItem("userId");

    const token =
        localStorage.getItem("token") ||
        sessionStorage.getItem("token");

    const grid = document.getElementById("teachingSkillsGrid");
    const count = document.getElementById("teachingSkillsCount");
    const toast = document.getElementById("toast");

    const modal = document.getElementById("editTeachingModal");
    const form = document.getElementById("editTeachingForm");

    let teachingSkills = [];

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

    // Load teaching skills
    async function loadTeachingSkills() {

        if (!userId || !token) {
            count.textContent = "0";
            grid.innerHTML = `
                <div class="empty-state">
                    <h3>Please Login</h3>
                    <p>Login to view your teaching skills.</p>
                    <a href="login.html" class="btn">Login</a>
                </div>
            `;
            return;
        }

        grid.innerHTML = '<p class="sub">Loading teaching skills...</p>';

        try {

            const response = await fetch(
                `${API}/user-skills/${encodeURIComponent(userId)}/type?type=TEACH`,
                {
                    method: "GET",
                    headers: headers()
                }
            );

            if (!response.ok) {
                throw new Error("Unable to load teaching skills. HTTP " + response.status);
            }

            const data = await response.json();

            teachingSkills = Array.isArray(data) ? data : [];

            count.textContent = teachingSkills.length;

            renderTeachingSkills();

        } catch (error) {

            console.error("Teaching Skills Error:", error);

            grid.innerHTML = `
                <div class="empty-state">
                    <h3>Something went wrong</h3>
                    <p>${escapeHTML(error.message)}</p>
                    <button class="btn" id="retryTeachingBtn">Try Again</button>
                </div>
            `;

            document.getElementById("retryTeachingBtn")
                ?.addEventListener("click", loadTeachingSkills);
        }
    }

    // Render teaching skills
    function renderTeachingSkills() {

        if (teachingSkills.length === 0) {

            grid.innerHTML = `
                <div class="empty-state">
                    <h3>No Teaching Skills Added Yet</h3>
                    <p>Add skills that you want to teach to other learners.</p>
                    <button class="btn" id="emptyAddTeachingBtn">
                        Explore Skills
                    </button>
                </div>
            `;

            document.getElementById("emptyAddTeachingBtn")
                .addEventListener("click", () => {
                    window.location.href = "explore-skills.html";
                });

            return;
        }

        grid.innerHTML = teachingSkills.map(item => {

            const skillName =
                item.skill?.name ||
                item.skillName ||
                item.name ||
                "Untitled Skill";

            const description =
                item.description ||
                item.skill?.description ||
                "Share your knowledge with other learners.";

            const level = item.skillLevel || "BEGINNER";
            const price = item.hourlyPrice ?? 0;
            const experience = item.experience ?? 0;

            return `
                <article class="item-card">

                    <div class="item-top">
                        <span class="tag green">Active</span>
                        <span>✦</span>
                    </div>

                    <h3>${escapeHTML(skillName)}</h3>

                    <p>${escapeHTML(description)}</p>

                    <div class="item-top">
                        <span class="tag">${escapeHTML(level)}</span>
                        <strong>₹${escapeHTML(price)}/hr</strong>
                    </div>

                    <p class="sub">
                        Experience: ${escapeHTML(experience)} years
                    </p>

                    <div class="item-actions">

                        <button class="btn light"
                            data-action="edit"
                            data-id="${escapeHTML(item.id)}">
                            Edit Skill
                        </button>

                        <button class="btn soft"
                            data-action="remove"
                            data-id="${escapeHTML(item.id)}">
                            Remove
                        </button>

                    </div>

                </article>
            `;

        }).join("");
    }

    // Open edit modal
    function openEditModal(id) {

        const item = teachingSkills.find(
            skill => String(skill.id) === String(id)
        );

        if (!item) {
            showToast("Teaching skill not found.");
            return;
        }

        document.getElementById("editTeachingId").value = item.id;

        document.getElementById("editTeachingLevel").value =
            item.skillLevel || "BEGINNER";

        document.getElementById("editTeachingExperience").value =
            item.experience ?? 0;

        document.getElementById("editTeachingPrice").value =
            item.hourlyPrice ?? 0;

        document.getElementById("editTeachingDescription").value =
            item.description || "";

        modal.style.display = "flex";
    }

    // Close edit modal
    function closeEditModal() {
        modal.style.display = "none";
        form.reset();
    }

    // Edit and remove actions
    grid.addEventListener("click", async event => {

        const button = event.target.closest("button[data-action]");

        if (!button) return;

        const id = button.dataset.id;
        const action = button.dataset.action;

        if (action === "edit") {
            openEditModal(id);
            return;
        }

        if (action === "remove") {

            const confirmed = confirm(
                "Are you sure you want to remove this teaching skill?"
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
                    throw new Error("Unable to remove teaching skill.");
                }

                showToast("Teaching skill removed successfully!");

                await loadTeachingSkills();

            } catch (error) {
                showToast(error.message);
            }
        }
    });

    // Cancel edit
    document.getElementById("cancelTeachingEdit")
        .addEventListener("click", closeEditModal);

    // Close modal on outside click
    modal.addEventListener("click", event => {
        if (event.target === modal) {
            closeEditModal();
        }
    });

    // Update teaching skill
    form.addEventListener("submit", async event => {

        event.preventDefault();

        const id = document.getElementById("editTeachingId").value;

        const payload = {
            skillLevel: document.getElementById("editTeachingLevel").value,

            experience: Number(
                document.getElementById("editTeachingExperience").value
            ),

            hourlyPrice: Number(
                document.getElementById("editTeachingPrice").value
            ),

            description: document.getElementById("editTeachingDescription")
                .value.trim()
        };

        try {

            const response = await fetch(
                `${API}/user-skills/${encodeURIComponent(id)}`,
                {
                    method: "PUT",
                    headers: headers(),
                    body: JSON.stringify(payload)
                }
            );

            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(errorText || "Unable to update teaching skill.");
            }

            closeEditModal();

            showToast("Teaching skill updated successfully!");

            await loadTeachingSkills();

        } catch (error) {

            console.error("Update Error:", error);
            showToast(error.message);
        }
    });

    // Add teaching skill
    document.getElementById("addTeachingBtn")
        .addEventListener("click", () => {
            window.location.href = "explore-skills.html";
        });

    // Manage skills
    document.getElementById("manageSkillsBtn")
        .addEventListener("click", () => {
            window.location.href = "explore-skills.html";
        });

    // Mobile sidebar
    const menuBtn = document.getElementById("menuBtn");
    const sidebar = document.getElementById("sidebar");

    if (menuBtn && sidebar) {
        menuBtn.addEventListener("click", () => {
            sidebar.classList.toggle("open");
        });
    }

    // Initial load
    loadTeachingSkills();

});
