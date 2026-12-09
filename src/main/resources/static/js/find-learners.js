
const API_BASE = "/api";

let learners = [];
let selectedCategory = "All";

const searchInput = document.getElementById("searchInput");
const learnerGrid = document.getElementById("learnerGrid");
const resultCount = document.getElementById("resultCount");
const sortSelect = document.getElementById("sortSelect");

const token =
    localStorage.getItem("token") ||
    sessionStorage.getItem("token");

// Escape HTML
function escapeHTML(value) {
    return String(value ?? "").replace(/[&<>"']/g, char => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#039;"
    })[char]);
}

// Initials
function getInitials(name) {
    return String(name || "Learner")
        .trim()
        .split(/\s+/)
        .slice(0, 2)
        .map(word => word.charAt(0).toUpperCase())
        .join("");
}

// Show error
function showError(message) {
    learnerGrid.innerHTML = `
        <div class="empty-state">
            <strong>${escapeHTML(message)}</strong>
        </div>
    `;
    resultCount.textContent = "Unable to load";
}

// Convert API response into unique learners
function prepareLearners(data) {

    const learnerMap = new Map();

    data.forEach(item => {

        const userId = item.userId;

        if (userId == null) return;

        const skillName = item.skill?.name || "Skill";
        const category = item.skill?.category || "Other";
        const level = item.skillLevel || "Beginner";

        if (!learnerMap.has(userId)) {

            learnerMap.set(userId, {
                id: userId,
                name: item.userName || "Learneo Learner",
                bio: item.userBio || "",
                photo: item.userPhoto || "",
                skills: [],
                categories: [],
                levels: [],
                experience: 0,
                descriptions: []
            });
        }

        const learner = learnerMap.get(userId);

        if (!learner.skills.includes(skillName)) {
            learner.skills.push(skillName);
        }

        if (!learner.categories.includes(category)) {
            learner.categories.push(category);
        }

        if (!learner.levels.includes(level)) {
            learner.levels.push(level);
        }

        learner.experience = Math.max(
            learner.experience,
            Number(item.experience || 0)
        );

        if (item.description) {
            learner.descriptions.push(item.description);
        }

        if (item.skill?.description) {
            learner.descriptions.push(item.skill.description);
        }
    });

    return [...learnerMap.values()];
}

// Load learners from backend
async function loadLearners() {

    if (!token) {
        showError("Please login to find learners.");
        return;
    }

    learnerGrid.innerHTML = `
        <div class="empty-state">
            <strong>Loading learners...</strong>
        </div>
    `;

    try {

        const response = await fetch(`${API_BASE}/user-skills/learners`, {
            method: "GET",
            headers: {
                "Authorization": `Bearer ${token}`,
                "Content-Type": "application/json"
            }
        });

        if (response.status === 401 || response.status === 403) {
            showError("Your session has expired. Please login again.");
            return;
        }

        if (!response.ok) {
            throw new Error(`Server error: ${response.status}`);
        }

        const data = await response.json();

        if (!Array.isArray(data)) {
            throw new Error("Invalid learner data received.");
        }

        const learningSkills = data.filter(item =>
            String(item.skillType || "").toUpperCase() === "LEARN"
        );

        learners = prepareLearners(learningSkills);

        renderLearners();

    } catch (error) {

        console.error("Find Learners Error:", error);

        showError(
            "Unable to load learners. Please check your server and try again."
        );
    }
}

// Render learners
function renderLearners() {

    const search = (searchInput?.value || "").trim().toLowerCase();

    const selectedLevels = [
        ...document.querySelectorAll('input[name="level"]:checked')
    ].map(input => input.value.toLowerCase());

    let filtered = [...learners];

    // Search filter
    if (search) {
        filtered = filtered.filter(learner => {

            const searchable = [
                learner.name,
                learner.bio,
                ...learner.skills,
                ...learner.categories,
                ...learner.descriptions
            ].join(" ").toLowerCase();

            return searchable.includes(search);
        });
    }

    // Category filter
    if (selectedCategory !== "All") {
        filtered = filtered.filter(learner =>
            learner.categories.some(category =>
                category.toLowerCase() === selectedCategory.toLowerCase()
            )
        );
    }

    // Level filter
    if (selectedLevels.length > 0) {
        filtered = filtered.filter(learner =>
            learner.levels.some(level =>
                selectedLevels.includes(level.toLowerCase())
            )
        );
    }

    // Sorting
    const sortValue = sortSelect?.value || "recommended";

    if (sortValue === "newest") {
        filtered.sort((a, b) => a.name.localeCompare(b.name));
    }

    if (sortValue === "experience") {
        filtered.sort((a, b) => b.experience - a.experience);
    }

    resultCount.textContent = `${filtered.length} learners found`;

    if (filtered.length === 0) {
        learnerGrid.innerHTML = `
            <div class="empty-state">
                <strong>No learners found</strong>
                <p>Try changing your search or filters.</p>
            </div>
        `;
        return;
    }

    learnerGrid.innerHTML = filtered.map(learner => {

        const initials = getInitials(learner.name);

        const avatarHTML = learner.photo
            ? `
                <img
                    src="${escapeHTML(learner.photo)}"
                    alt="${escapeHTML(learner.name)}"
                    class="learner-avatar"
                    onerror="this.style.display='none';this.nextElementSibling.style.display='flex';"
                >
                <div class="learner-avatar" style="display:none;">
                    ${escapeHTML(initials)}
                </div>
            `
            : `
                <div class="learner-avatar">
                    ${escapeHTML(initials)}
                </div>
            `;

        const skillTags = learner.skills.map(skill => `
            <span class="skill-tag">${escapeHTML(skill)}</span>
        `).join("");

        return `
            <article class="learner-card">

                <div class="card-top">

                    ${avatarHTML}

                    <div class="learner-info">
                        <h3>${escapeHTML(learner.name)}</h3>
                        <p>Learneo Learner</p>
                    </div>

                </div>

                <p class="learner-bio">
                    ${escapeHTML(
                        learner.bio ||
                        learner.descriptions[0] ||
                        "Interested in learning and sharing knowledge."
                    )}
                </p>

                <div class="skill-tags">
                    ${skillTags}
                </div>

                <div class="learner-meta">
                    <span>✦ ${escapeHTML(learner.levels.join(", "))}</span>
                    <span>◷ ${learner.experience} years experience</span>
                </div>

                <div class="card-bottom">

                    <div class="goal-label">
                        Learning skills
                        <strong>${escapeHTML(learner.categories.join(", "))}</strong>
                    </div>

                    <div class="card-actions">

                        <button
                            class="view-btn"
                            type="button"
                            data-profile="${escapeHTML(learner.id)}">
                            View Profile
                        </button>

                        <button
                            class="connect-btn"
                            type="button"
                            data-connect="${escapeHTML(learner.id)}">
                            Connect
                        </button>

                    </div>

                </div>

            </article>
        `;
    }).join("");
}

// Category filter
document.querySelectorAll(".category-chip").forEach(button => {

    button.addEventListener("click", () => {

        document.querySelectorAll(".category-chip").forEach(item => {
            item.classList.remove("selected");
        });

        button.classList.add("selected");

        selectedCategory = button.dataset.category || "All";

        renderLearners();
    });
});

// Level filter
document.querySelectorAll('input[name="level"]').forEach(input => {
    input.addEventListener("change", renderLearners);
});

// Search
searchInput?.addEventListener("input", renderLearners);

document.getElementById("searchBtn")?.addEventListener(
    "click",
    renderLearners
);

// Sorting
sortSelect?.addEventListener("change", renderLearners);

// Clear filters
document.getElementById("clearFilters")?.addEventListener("click", () => {

    document.querySelectorAll('input[name="level"]').forEach(input => {
        input.checked = false;
    });

    if (searchInput) searchInput.value = "";

    selectedCategory = "All";

    if (sortSelect) sortSelect.value = "recommended";

    document.querySelectorAll(".category-chip").forEach(button => {
        button.classList.toggle(
            "selected",
            button.dataset.category === "All"
        );
    });

    renderLearners();
});

// Profile and Connect buttons
learnerGrid?.addEventListener("click", event => {

    const profileButton = event.target.closest("[data-profile]");
    const connectButton = event.target.closest("[data-connect]");

    if (profileButton) {

        const learner = learners.find(item =>
            String(item.id) === profileButton.dataset.profile
        );

        if (learner) {
            alert(
                `Name: ${learner.name}\n` +
                `Skills: ${learner.skills.join(", ")}\n` +
                `Level: ${learner.levels.join(", ")}\n` +
                `Experience: ${learner.experience} years\n\n` +
                `About: ${learner.bio || "No bio available."}`
            );
        }
    }

    if (connectButton) {

        const learner = learners.find(item =>
            String(item.id) === connectButton.dataset.connect
        );

        if (learner) {
            alert(
                `You selected ${learner.name}.\n\n` +
                "Connection request feature will be connected in the next step."
            );
        }
    }
});

// URL search parameters
const params = new URLSearchParams(window.location.search);

if (params.get("search") && searchInput) {
    searchInput.value = params.get("search");
}

if (params.get("category")) {

    const category = params.get("category");

    const matchingButton = [
        ...document.querySelectorAll(".category-chip")
    ].find(button => button.dataset.category === category);

    if (matchingButton) {

        selectedCategory = category;

        document.querySelectorAll(".category-chip").forEach(button => {
            button.classList.toggle("selected", button === matchingButton);
        });
    }
}

// User name and avatar
const savedName =
    localStorage.getItem("name") ||
    sessionStorage.getItem("name") ||
    "Learner";

const userNameElement = document.getElementById("userName");
const userAvatarElement = document.getElementById("userAvatar");

if (userNameElement) {
    userNameElement.textContent = savedName;
}

if (userAvatarElement) {
    userAvatarElement.textContent = getInitials(savedName);
}

// Mobile sidebar
const menuBtn = document.getElementById("menuBtn");
const sidebar = document.getElementById("sidebar");
const mobileOverlay = document.getElementById("mobileOverlay");

menuBtn?.addEventListener("click", () => {
    sidebar?.classList.toggle("open");
    mobileOverlay?.classList.toggle("show");
});

mobileOverlay?.addEventListener("click", () => {
    sidebar?.classList.remove("open");
    mobileOverlay?.classList.remove("show");
});

// Logout
document.getElementById("logoutBtn")?.addEventListener("click", () => {

    ["token", "userId", "name", "email"].forEach(key => {
        localStorage.removeItem(key);
        sessionStorage.removeItem(key);
    });

    window.location.href = "login.html";
});

// Start
loadLearners();
