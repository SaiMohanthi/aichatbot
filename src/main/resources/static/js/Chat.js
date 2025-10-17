// chat.js
document.addEventListener("DOMContentLoaded", function () {
    // DOM elements
    const form = document.getElementById("chat-form");
    const input = document.getElementById("message-input");
    const windowEl = document.getElementById("chat-window");

    // Function to append messages to the chat window
    function appendMessage(text, cls) {
        const el = document.createElement("div");
        el.className = "message " + cls;
        el.innerText = text;
        windowEl.appendChild(el);
        windowEl.scrollTop = windowEl.scrollHeight; // Auto-scroll
    }

    // Handle form submission
    form.addEventListener("submit", function (e) {
        e.preventDefault();
        const msg = input.value.trim();
        if (!msg) return;

        appendMessage("You: " + msg, "user");
        input.value = "";

        // Call backend API
        fetch("/api/chat", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ message: msg })
        })
        .then(resp => {
            if (!resp.ok) {
                throw new Error(`Server returned ${resp.status}`);
            }
            return resp.json();
        })
        .then(data => {
            if (data.matched) {
                appendMessage("Bot: " + data.answer, "bot");
            } else {
                if (data.message) appendMessage("Bot: " + data.message, "bot");
                if (data.suggestions && data.suggestions.length) {
                    appendMessage("Suggestions:", "bot-suggest-title");
                    data.suggestions.forEach(s => appendMessage("• " + s, "bot-suggest"));
                }
            }
        })
        .catch(err => {
            console.error(err);
            appendMessage("Bot: Something went wrong. Check the server logs.", "bot");
        });
    });

    // Optional: Enter key submits form
    input.addEventListener("keypress", function(e) {
        if (e.key === "Enter") {
            e.preventDefault();
            form.dispatchEvent(new Event("submit"));
        }
    });
});