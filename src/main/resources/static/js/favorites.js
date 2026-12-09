
const toast = (message) => {
    const toastBox = document.getElementById("toast");

    toastBox.textContent = message;
    toastBox.classList.add("show");

    setTimeout(() => {
        toastBox.classList.remove("show");
    }, 2500);
};

// Mobile sidebar
document.getElementById("menuBtn").addEventListener("click", () => {
    document.getElementById("sidebar").classList.toggle("open");
});

// Filter favorites
const filterButtons = document.querySelectorAll("[data-filter]");
const favoriteCards = document.querySelectorAll(".favorite-card");
const emptyMessage = document.getElementById("emptyMessage");

filterButtons.forEach(button => {
    button.addEventListener("click", () => {

        filterButtons.forEach(btn => {
            btn.classList.remove("active");
            btn.classList.add("light");
        });

        button.classList.add("active");
        button.classList.remove("light");

        const filter = button.dataset.filter;
        let count = 0;

        favoriteCards.forEach(card => {
            const visible = filter === "all" || card.dataset.type === filter;

            card.style.display = visible ? "block" : "none";

            if (visible) count++;
        });

        emptyMessage.style.display = count === 0 ? "block" : "none";
    });
});

// Remove favorite from current demo view
document.querySelectorAll(".remove-favorite").forEach(button => {
    button.addEventListener("click", () => {

        const card = button.closest(".favorite-card");
        const personName = card.querySelector(".person strong").textContent;

        card.remove();

        toast(personName + " removed from this demo list.");

        const remaining = document.querySelectorAll(".favorite-card");

        if (remaining.length === 0) {
            emptyMessage.style.display = "block";
        }
    });
});

// Favorite card actions
document.querySelectorAll("[data-action]").forEach(button => {
    button.addEventListener("click", () => {

        const action = button.dataset.action;
        const card = button.closest(".favorite-card");
        const personName = card.querySelector(".person strong").textContent;

        switch (action) {

            case "profile":
                toast("Profile of " + personName + " will open after profile integration.");
                break;

            case "request":
                window.location.href = "requests.html";
                break;

            case "message":
                window.location.href = "messages.html";
                break;
        }
    });
});
