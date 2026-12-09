
document.addEventListener("DOMContentLoaded", () => {

    const notificationList = document.getElementById("notificationList");
    const cards = [...document.querySelectorAll(".notification-card")];
    const filterButtons = document.querySelectorAll("[data-filter]");

    const totalCount = document.getElementById("totalCount");
    const unreadCount = document.getElementById("unreadCount");
    const requestCount = document.getElementById("requestCount");
    const sessionCount = document.getElementById("sessionCount");
    const sidebarUnread = document.getElementById("sidebarUnread");

    const emptyState = document.getElementById("emptyState");
    const summary = document.getElementById("notificationSummary");

    let currentFilter = "all";

    // Toast notification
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

    // Update notification statistics
    function updateStats() {
        const unread = cards.filter(card => card.dataset.unread === "true");

        totalCount.textContent = cards.length;
        unreadCount.textContent = unread.length;
        requestCount.textContent = cards.filter(
            card => card.dataset.category === "requests"
        ).length;

        sessionCount.textContent = cards.filter(
            card => card.dataset.category === "sessions"
        ).length;

        sidebarUnread.textContent = unread.length;
        sidebarUnread.style.display = unread.length === 0 ? "none" : "inline-flex";
    }

    // Mark one notification as read
    function markAsRead(card) {
        if (card.dataset.unread !== "true") return;

        card.dataset.unread = "false";
        card.classList.remove("unread");

        const dot = card.querySelector(".unread-dot");
        if (dot) dot.remove();

        const markButton = card.querySelector('[data-action="mark-read"]');
        if (markButton) markButton.remove();

        updateStats();
        applyFilter();
    }

    // Apply selected filter
    function applyFilter() {
        let visibleCount = 0;

        cards.forEach(card => {
            const category = card.dataset.category;
            const isUnread = card.dataset.unread === "true";

            let visible = false;

            if (currentFilter === "all") {
                visible = true;
            } else if (currentFilter === "unread") {
                visible = isUnread;
            } else if (currentFilter === "requests") {
                visible = category === "requests";
            } else if (currentFilter === "sessions") {
                visible = category === "sessions";
            }

            card.style.display = visible ? "flex" : "none";

            if (visible) visibleCount++;
        });

        emptyState.style.display = visibleCount === 0 ? "block" : "none";
        notificationList.style.display = visibleCount === 0 ? "none" : "grid";

        const filterNames = {
            all: "all notifications",
            unread: "unread notifications",
            requests: "request notifications",
            sessions: "session notifications"
        };

        summary.textContent = `Showing ${visibleCount} ${filterNames[currentFilter]}`;
    }

    // Filter button events
    filterButtons.forEach(button => {
        button.addEventListener("click", () => {
            filterButtons.forEach(btn => btn.classList.remove("active"));

            button.classList.add("active");
            currentFilter = button.dataset.filter;

            applyFilter();
        });
    });

    // Mark all notifications as read
    document.getElementById("markAllRead").addEventListener("click", () => {
        cards.forEach(card => markAsRead(card));

        updateStats();
        applyFilter();

        showToast("All notifications marked as read!");
    });

    // Notification actions
    notificationList.addEventListener("click", event => {
        const button = event.target.closest("[data-action]");
        if (!button) return;

        const action = button.dataset.action;
        const card = button.closest(".notification-card");

        const routes = {
            "open-requests": "requests.html",
            "open-sessions": "sessions.html",
            "open-messages": "messages.html",
            "open-profile": "profile.html",
            "open-explore": "explore-teachers.html",
            "open-dashboard": "dashboard.html"
        };

        if (action === "mark-read") {
            markAsRead(card);
            showToast("Notification marked as read.");
            return;
        }

        if (routes[action]) {
            window.location.href = routes[action];
        }
    });

    // Mobile sidebar
    const mobileMenu = document.getElementById("mobileMenu");
    const sidebar = document.getElementById("sidebar");

    if (mobileMenu && sidebar) {
        mobileMenu.addEventListener("click", () => {
            sidebar.classList.toggle("show");
        });
    }

    // Initial setup
    updateStats();
    applyFilter();

});
