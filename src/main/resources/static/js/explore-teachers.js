
const API_BASE = "/api";

let teachers = [];
let selectedCategory = "All";

const searchInput = document.getElementById("searchInput");
const searchBtn = document.getElementById("searchBtn");
const categoryList = document.getElementById("categoryList");
const teacherGrid = document.getElementById("teacherGrid");
const resultCount = document.getElementById("resultCount");
const sortSelect = document.getElementById("sortSelect");
const priceRange = document.getElementById("priceRange");
const priceValue = document.getElementById("priceValue");
const clearFilters = document.getElementById("clearFilters");

const token =
    localStorage.getItem("token") ||
    sessionStorage.getItem("token");

const userId =
    localStorage.getItem("userId") ||
    sessionStorage.getItem("userId");

function escapeHTML(value) {
    return String(value ?? "").replace(/[&<>"']/g, char => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#039;"
    })[char]);
}

function getInitials(name) {
    return String(name || "Teacher")
        .trim()
        .split(/\s+/)
        .slice(0, 2)
        .map(word => word.charAt(0).toUpperCase())
        .join("");
}

function showMessage(message, type = "info") {
    teacherGrid.innerHTML = `
        <div class="empty-state">
            <h3>${escapeHTML(message)}</h3>
        </div>
    `;
    resultCount.textContent = type === "error" ? "Error" : "0 teachers";
}

function getFavoriteIds() {
    try {
        return JSON.parse(localStorage.getItem("learneoFavorites") || "[]");
    } catch {
        return [];
    }
}

function saveFavoriteIds(ids) {
    localStorage.setItem("learneoFavorites", JSON.stringify(ids));
}

function normalizeTeacher(item) {
    return {
        id: item.id,
        userId: item.userId,
        name: item.userName || "Learneo Teacher",
        bio: item.userBio || item.description || "",
        photo: item.userPhoto || "",
        skillId: item.skill?.id,
        skillName: item.skill?.name || "Skill",
        skillDescription: item.skill?.description || "",
        category: item.skill?.category || "Other",
        level: item.skillLevel || "Beginner",
        experience: Number(item.experience || 0),
        price: Number(item.hourlyPrice || 0),
        description: item.description || ""
    };
}

// Load actual teachers from backend
async function loadTeachers() {

    if (!token) {
        showMessage("Please login to explore teachers.");
        return;
    }

    teacherGrid.innerHTML = `
        <div class="empty-state">
            <h3>Loading teachers...</h3>
        </div>
    `;

    try {
        const response = await fetch(`${API_BASE}/user-skills/teachers`, {
            method: "GET",
            headers: {
                "Authorization": `Bearer ${token}`,
                "Content-Type": "application/json"
            }
        });

        if (response.status === 401 || response.status === 403) {
            showMessage("Your session has expired. Please login again.", "error");
            return;
        }

        if (!response.ok) {
            throw new Error(`Unable to load teachers. Status: ${response.status}`);
        }

        const data = await response.json();

        if (!Array.isArray(data)) {
            throw new Error("Invalid teacher data received from server.");
        }

        teachers = data
            .filter(item => String(item.skillType || "").toUpperCase() === "TEACH")
            .map(normalizeTeacher);

        renderTeachers();

    } catch (error) {
        console.error("Explore Teachers Error:", error);
        showMessage("Unable to load teachers. Please check your server and try again.", "error");
    }
}

// Render teacher cards
function renderTeachers() {

    let filteredTeachers = [...teachers];

    const searchText = (searchInput?.value || "").trim().toLowerCase();

    // Search filter
    if (searchText) {
        filteredTeachers = filteredTeachers.filter(teacher =>
            teacher.name.toLowerCase().includes(searchText) ||
            teacher.skillName.toLowerCase().includes(searchText) ||
            teacher.category.toLowerCase().includes(searchText) ||
            teacher.bio.toLowerCase().includes(searchText) ||
            teacher.description.toLowerCase().includes(searchText)
        );
    }

    // Category filter
    if (selectedCategory !== "All") {
        filteredTeachers = filteredTeachers.filter(teacher =>
            teacher.category.toLowerCase() === selectedCategory.toLowerCase()
        );
    }

    // Level filter
    const selectedLevels = [
        ...document.querySelectorAll('input[name="level"]:checked')
    ].map(input => input.value.toLowerCase());

    if (selectedLevels.length > 0) {
        filteredTeachers = filteredTeachers.filter(teacher =>
            selectedLevels.includes(teacher.level.toLowerCase())
        );
    }

    // Price filter
    const maxPrice = Number(priceRange?.value || 1000);

    filteredTeachers = filteredTeachers.filter(teacher =>
        teacher.price <= maxPrice
    );

    // Experience filter
    const selectedExperience = [
        ...document.querySelectorAll('input[name="experience"]:checked')
    ].map(input => Number(input.value));

    if (selectedExperience.length > 0) {
        filteredTeachers = filteredTeachers.filter(teacher =>
            selectedExperience.some(minimum =>
                teacher.experience >= minimum
            )
        );
    }

    // Sorting
    const sortValue = sortSelect?.value || "recommended";

    if (sortValue === "low") {
        filteredTeachers.sort((a, b) => a.price - b.price);
    } else if (sortValue === "high") {
        filteredTeachers.sort((a, b) => b.price - a.price);
    } else if (sortValue === "experience") {
        filteredTeachers.sort((a, b) => b.experience - a.experience);
    }

    resultCount.textContent =
        `${filteredTeachers.length} teachers found`;

    if (filteredTeachers.length === 0) {
        teacherGrid.innerHTML = `
            <div class="empty-state">
                <h3>No teachers found</h3>
                <p>Try changing your search or filters.</p>
            </div>
        `;
        return;
    }

    const favorites = getFavoriteIds();

    teacherGrid.innerHTML = filteredTeachers.map(teacher => {

        const isFavorite = favorites.includes(teacher.id);
        const initials = getInitials(teacher.name);

        const photoHTML = teacher.photo
            ? `<img src="${escapeHTML(teacher.photo)}"
                    alt="${escapeHTML(teacher.name)}"
                    class="teacher-avatar"
                    onerror="this.style.display='none';this.nextElementSibling.style.display='flex';">
               <div class="teacher-avatar teacher-avatar-fallback" style="display:none;">
                    ${escapeHTML(initials)}
               </div>`
            : `<div class="teacher-avatar teacher-avatar-fallback">
                    ${escapeHTML(initials)}
               </div>`;

        return `
            <article class="teacher-card">

                <button
                    class="favorite-btn ${isFavorite ? "saved" : ""}"
                    onclick="toggleFavorite(${teacher.id})"
                    title="Add to favorites"
                    type="button">
                    ${isFavorite ? "♥" : "♡"}
                </button>

                <div class="teacher-card-header">
                    ${photoHTML}

                    <div class="teacher-info">
                        <h3>${escapeHTML(teacher.name)}</h3>
                        <p>${escapeHTML(teacher.skillName)}</p>
                    </div>
                </div>

                <div class="teacher-details">

                    <span class="teacher-category">
                        ${escapeHTML(teacher.category)}
                    </span>

                    <span class="teacher-level">
                        ${escapeHTML(teacher.level)}
                    </span>

                </div>

                <p class="teacher-bio">
                    ${escapeHTML(teacher.description || teacher.bio || "Ready to share knowledge and help learners.")}
                </p>

                <div class="teacher-meta">
                    <span>Experience: ${teacher.experience} years</span>
                    <strong>₹${teacher.price}/hr</strong>
                </div>

                <div class="teacher-actions">
                    <button
                        class="view-btn"
                        type="button"
                        onclick="viewTeacher(${teacher.id})">
                        View Profile
                    </button>

                    <button
                        class="request-btn"
                        type="button"
                        onclick="requestTeacher(${teacher.id})">
                        Request
                    </button>
                </div>

            </article>
        `;
    }).join("");
}

// Favorite action (currently saved in this browser)
function toggleFavorite(id) {

    let favorites = getFavoriteIds();

    if (favorites.includes(id)) {
        favorites = favorites.filter(item => item !== id);
    } else {
        favorites.push(id);
    }

    saveFavoriteIds(favorites);
    renderTeachers();
}

// View teacher details
function viewTeacher(id) {

    const teacher = teachers.find(item => item.id === id);

    if (!teacher) return;

    alert(
        `Teacher: ${teacher.name}\n` +
        `Skill: ${teacher.skillName}\n` +
        `Category: ${teacher.category}\n` +
        `Level: ${teacher.level}\n` +
        `Experience: ${teacher.experience} years\n` +
        `Hourly Price: ₹${teacher.price}\n\n` +
        `About: ${teacher.description || teacher.bio || "No description available."}`
    );
}

// Request action will be connected to Learning Request API
function requestTeacher(id) {

    const teacher = teachers.find(item => item.id === id);

    if (!teacher) return;

    alert(
        `You selected ${teacher.name} for ${teacher.skillName}.\n\n` +
        "Learning request feature will be connected in the next step."
    );
}

// Category chips
categoryList?.addEventListener("click", event => {

    const chip = event.target.closest("[data-category]");

    if (!chip) return;

    selectedCategory = chip.dataset.category;

    categoryList.querySelectorAll("[data-category]").forEach(item => {
        item.classList.toggle("active", item === chip);
    });

    renderTeachers();
});

// Search
searchBtn?.addEventListener("click", renderTeachers);

searchInput?.addEventListener("input", renderTeachers);

searchInput?.addEventListener("keydown", event => {
    if (event.key === "Enter") {
        renderTeachers();
    }
});

// Sort
sortSelect?.addEventListener("change", renderTeachers);

// Level and experience filters
document.querySelectorAll(
    'input[name="level"], input[name="experience"]'
).forEach(input => {
    input.addEventListener("change", renderTeachers);
});

// Price range
priceRange?.addEventListener("input", () => {

    if (priceValue) {
        priceValue.textContent = `₹${priceRange.value}`;
    }

    renderTeachers();
});

// Clear all filters
clearFilters?.addEventListener("click", () => {

    if (searchInput) searchInput.value = "";

    selectedCategory = "All";

    categoryList?.querySelectorAll("[data-category]").forEach(item => {
        item.classList.toggle(
            "active",
            item.dataset.category === "All"
        );
    });

    document.querySelectorAll(
        'input[name="level"], input[name="experience"]'
    ).forEach(input => {
        input.checked = false;
    });

    if (priceRange) priceRange.value = 1000;
    if (priceValue) priceValue.textContent = "₹1000";
    if (sortSelect) sortSelect.value = "recommended";

    renderTeachers();
});

// User name and avatar
const savedName =
    localStorage.getItem("name") ||
    sessionStorage.getItem("name") ||
    "User";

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
    mobileOverlay.classList.remove("show");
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
loadTeachers();
