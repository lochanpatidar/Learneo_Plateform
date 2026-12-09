
document.addEventListener("DOMContentLoaded", () => {

    const transactionFilter = document.getElementById("transactionFilter");
    const transactions = document.querySelectorAll(".transaction");
    const transactionEmpty = document.getElementById("transactionEmpty");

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

    // Transaction filter
    transactionFilter.addEventListener("change", () => {

        const selectedType = transactionFilter.value;
        let visibleCount = 0;

        transactions.forEach(transaction => {

            const type = transaction.dataset.type;

            const show = selectedType === "all" || selectedType === type;

            transaction.style.display = show ? "flex" : "none";

            if (show) {
                visibleCount++;
            }

        });

        transactionEmpty.style.display = visibleCount === 0 ? "block" : "none";

    });

    // Withdraw button
    document.getElementById("withdrawButton").addEventListener("click", () => {
        showToast("Withdrawal feature will be available after payment backend integration.");
    });

    // Add payment method
    document.getElementById("addPaymentMethod").addEventListener("click", () => {
        showToast("Payment method setup will be added during payment integration.");
    });

    // Mobile sidebar
    const mobileMenu = document.getElementById("mobileMenu");
    const sidebar = document.getElementById("sidebar");

    if (mobileMenu && sidebar) {
        mobileMenu.addEventListener("click", () => {
            sidebar.classList.toggle("show");
        });
    }

});
