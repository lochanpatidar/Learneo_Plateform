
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

// Switch conversations
const people = document.querySelectorAll(".chat-person");

people.forEach(person => {
    person.addEventListener("click", () => {

        people.forEach(p => p.classList.remove("selected"));
        person.classList.add("selected");

        const name = person.dataset.name;
        const initial = person.dataset.initial;

        document.getElementById("activeName").textContent = name;
        document.getElementById("activeAvatar").textContent = initial;

        // Demo conversation messages
        document.getElementById("chatMessages").innerHTML = `
            <div class="message received">
                Hello! I want to discuss our learning sessions.
                <small>10:30 AM</small>
            </div>
            <div class="message sent">
                Sure! Let's discuss the details.
                <small>10:32 AM</small>
            </div>
        `;
    });
});

// Search conversations
document.getElementById("chatSearch").addEventListener("input", function () {

    const search = this.value.toLowerCase();

    people.forEach(person => {
        const name = person.dataset.name.toLowerCase();

        person.style.display = name.includes(search) ? "flex" : "none";
    });
});

// Send message
document.getElementById("chatForm").addEventListener("submit", function (event) {

    event.preventDefault();

    const input = document.getElementById("messageInput");
    const message = input.value.trim();

    if (!message) {
        toast("Please enter a message.");
        return;
    }

    const messageBox = document.createElement("div");
    messageBox.className = "message sent";
    messageBox.textContent = message;

    const time = document.createElement("small");
    time.textContent = new Date().toLocaleTimeString([], {
        hour: "2-digit",
        minute: "2-digit"
    });

    messageBox.appendChild(time);

    const chatMessages = document.getElementById("chatMessages");
    chatMessages.appendChild(messageBox);

    chatMessages.scrollTop = chatMessages.scrollHeight;

    input.value = "";

    toast("Demo message added. Backend messaging is not connected yet.");
});
