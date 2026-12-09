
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

// Session filters
const filterButtons = document.querySelectorAll("[data-filter]");
const sessionCards = document.querySelectorAll(".session-card");

filterButtons.forEach(button => {
    button.addEventListener("click", () => {

        filterButtons.forEach(btn => {
            btn.classList.remove("active");
            btn.classList.add("light");
        });

        button.classList.add("active");
        button.classList.remove("light");

        const filter = button.dataset.filter;
        let visibleCount = 0;

        sessionCards.forEach(card => {
            const visible = card.dataset.status === filter;

            card.style.display = visible ? "block" : "none";

            if (visible) visibleCount++;
        });

        if (visibleCount === 0) {
            toast("No " + filter + " sessions found.");
        }
    });
});

// Session actions
document.querySelectorAll("[data-action]").forEach(button => {
    button.addEventListener("click", () => {

        const action = button.dataset.action;
        const card = button.closest(".session-card");
        const sessionName = card.querySelector("h3").textContent;

        switch (action) {

            case "join":
                toast("Learning Room for " + sessionName + " is not connected yet.");
                break;

            case "reschedule":
                toast("Rescheduling feature will be connected with the backend.");
                break;

            case "cancel":
                toast("Cancellation request selected. Backend connection pending.");
                break;

            case "review":
                window.location.href = "reviews.html";
                break;

            case "details":
                toast("Session details: " + sessionName);
                break;
        }
    });
});

// Schedule session
document.getElementById("scheduleBtn").addEventListener("click", () => {
    window.location.href = "requests.html";
});

// Learning room
document.getElementById("openRoomBtn").addEventListener("click", () => {
    toast("Your private Learning Room will open after a session is confirmed.");
});
