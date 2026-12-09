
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

// Request tabs
const tabs = {
    receivedTab: "received",
    sentTab: "sent",
    acceptedTab: "accepted"
};

const requestCards = document.querySelectorAll(".request-card");
const emptyMessage = document.getElementById("emptyMessage");

Object.entries(tabs).forEach(([buttonId, status]) => {
    document.getElementById(buttonId).addEventListener("click", () => {

        Object.keys(tabs).forEach(id => {
            document.getElementById(id).classList.remove("active");
            document.getElementById(id).classList.add("light");
        });

        const selectedButton = document.getElementById(buttonId);
        selectedButton.classList.add("active");
        selectedButton.classList.remove("light");

        let visibleCount = 0;

        requestCards.forEach(card => {
            const visible = card.dataset.status === status;
            card.style.display = visible ? "block" : "none";

            if (visible) visibleCount++;
        });

        emptyMessage.style.display = visibleCount === 0 ? "block" : "none";
    });
});

// Request actions
document.querySelectorAll("[data-action]").forEach(button => {
    button.addEventListener("click", () => {

        const action = button.dataset.action;
        const card = button.closest(".request-card");
        const person = card.querySelector("h3").textContent;

        switch (action) {

            case "accept":
                toast("Request from " + person + " selected for acceptance. Backend connection pending.");
                break;

            case "reject":
                toast("Request from " + person + " selected for rejection. Backend connection pending.");
                break;

            case "negotiate":
                toast("Price negotiation with " + person + " will be available next.");
                break;

            case "schedule":
                window.location.href = "sessions.html";
                break;

            case "message":
                window.location.href = "messages.html";
                break;

            case "view":
                toast("Request details for " + person);
                break;

            case "cancel":
                toast("Cancel request selected. Backend connection pending.");
                break;
        }
    });
});
