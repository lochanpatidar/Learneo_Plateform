
document.addEventListener("DOMContentLoaded", () => {

    const filterButtons = document.querySelectorAll("[data-filter]");
    const reviewCards = document.querySelectorAll(".review-card");
    const reviewList = document.getElementById("reviewList");
    const reviewEmpty = document.getElementById("reviewEmpty");

    let currentFilter = "all";

    // Toast message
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

    // Filter reviews
    function filterReviews() {

        let visibleCount = 0;

        reviewCards.forEach(card => {

            const type = card.dataset.type;

            const visible =
                currentFilter === "all" || currentFilter === type;

            card.style.display = visible ? "block" : "none";

            if (visible) visibleCount++;

        });

        reviewList.style.display = visibleCount === 0 ? "none" : "grid";
        reviewEmpty.style.display = visibleCount === 0 ? "block" : "none";
    }

    // Filter button events
    filterButtons.forEach(button => {

        button.addEventListener("click", () => {

            filterButtons.forEach(btn => {
                btn.classList.remove("active");
            });

            button.classList.add("active");

            currentFilter = button.dataset.filter;

            filterReviews();

        });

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
    filterReviews();

});
