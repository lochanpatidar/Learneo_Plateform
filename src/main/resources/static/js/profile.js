
document.addEventListener("DOMContentLoaded", () => {

    const profileForm = document.getElementById("profileForm");

    const fullName = document.getElementById("fullName");
    const email = document.getElementById("email");
    const bio = document.getElementById("bio");
    const location = document.getElementById("location");

    const displayName = document.getElementById("displayName");
    const profileAvatar = document.getElementById("profileAvatar");

    const editButton = document.getElementById("editProfile");
    const cancelButton = document.getElementById("cancelEdit");
    const saveButton = document.getElementById("saveProfile");

    const fields = [fullName, email, bio, location];

    let originalData = {};

    function showToast(message) {
        let toast = document.querySelector(".toast");

        if (!toast) {
            toast = document.createElement("div");
            toast.className = "toast";
            document.body.appendChild(toast);
        }

        toast.textContent = message;
        toast.classList.add("show");

        setTimeout(() => {
            toast.classList.remove("show");
        }, 2500);
    }

    // Load saved profile data
    function loadProfile() {

        const savedProfile = JSON.parse(
            localStorage.getItem("learneoProfile") || "{}"
        );

        const name =
            savedProfile.name ||
            localStorage.getItem("name") ||
            "Learneo User";

        const userEmail =
            savedProfile.email ||
            localStorage.getItem("email") ||
            "";

        fullName.value = name;
        email.value = userEmail;
        bio.value = savedProfile.bio || "";
        location.value = savedProfile.location || "";

        displayName.textContent = name;
        profileAvatar.textContent = name.charAt(0).toUpperCase();

        originalData = {
            name: fullName.value,
            email: email.value,
            bio: bio.value,
            location: location.value
        };
    }

    // Enable edit mode
    editButton.addEventListener("click", () => {

        fields.forEach(field => {
            field.disabled = false;
        });

        email.disabled = true;

        editButton.style.display = "none";
        cancelButton.style.display = "inline-flex";
        saveButton.style.display = "inline-flex";

        fullName.focus();
    });

    // Cancel editing
    cancelButton.addEventListener("click", () => {

        fullName.value = originalData.name;
        email.value = originalData.email;
        bio.value = originalData.bio;
        location.value = originalData.location;

        fields.forEach(field => {
            field.disabled = true;
        });

        editButton.style.display = "inline-flex";
        cancelButton.style.display = "none";
        saveButton.style.display = "none";

        showToast("Changes cancelled.");
    });

    // Save profile
    profileForm.addEventListener("submit", event => {

        event.preventDefault();

        const name = fullName.value.trim();
        const about = bio.value.trim();
        const city = location.value.trim();

        if (!name) {
            showToast("Please enter your full name.");
            fullName.focus();
            return;
        }

        const profileData = {
            name: name,
            email: email.value,
            bio: about,
            location: city
        };

        // Save profile in browser storage
        localStorage.setItem(
            "learneoProfile",
            JSON.stringify(profileData)
        );

        localStorage.setItem("name", name);

        displayName.textContent = name;
        profileAvatar.textContent = name.charAt(0).toUpperCase();

        originalData = {
            name: name,
            email: email.value,
            bio: about,
            location: city
        };

        fields.forEach(field => {
            field.disabled = true;
        });

        editButton.style.display = "inline-flex";
        cancelButton.style.display = "none";
        saveButton.style.display = "none";

        showToast("Profile saved successfully!");
    });

    // Mobile sidebar
    const mobileMenu = document.getElementById("mobileMenu");
    const sidebar = document.getElementById("sidebar");

    if (mobileMenu && sidebar) {
        mobileMenu.addEventListener("click", () => {
            sidebar.classList.toggle("show");
        });
    }

    // Initial load
    loadProfile();

    document.getElementById("memberSince").textContent =
        localStorage.getItem("memberSince") || "Recently";

});
