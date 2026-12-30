// script.js
(function () {
  "use strict";

  const API_URL = "http://localhost:8080/api/chat";

  const chatMessages = document.getElementById("chat-messages");
  const chatForm = document.getElementById("chat-form");
  const messageInput = document.getElementById("message-input");
  const sendButton = document.getElementById("send-button");
  const statusBadge = document.getElementById("status-badge");

  let isBusy = false;

  /* ---------- helpers ---------- */

  function scrollToBottom() {
    chatMessages.scrollTop = chatMessages.scrollHeight;
  }

  function setStatus(state) {
    statusBadge.classList.remove("busy", "error");
    if (state === "busy") {
      statusBadge.classList.add("busy");
      statusBadge.textContent = "● thinking...";
    } else if (state === "error") {
      statusBadge.classList.add("error");
      statusBadge.textContent = "● offline";
    } else {
      statusBadge.textContent = "● online";
    }
  }

  function addMessage(text, sender, isError) {
    const wrapper = document.createElement("div");
    wrapper.classList.add("message", sender);

    const bubble = document.createElement("div");
    bubble.classList.add("bubble");
    if (isError) bubble.classList.add("error");
    bubble.textContent = text;

    wrapper.appendChild(bubble);
    chatMessages.appendChild(wrapper);
    scrollToBottom();
    return wrapper;
  }

  function setStreaming(wrapper, streaming) {
    if (streaming) {
      wrapper.classList.add("streaming");
    } else {
      wrapper.classList.remove("streaming");
    }
  }

  function setBusy(busy) {
    isBusy = busy;
    messageInput.disabled = busy;
    sendButton.disabled = busy;
    if (!busy) {
      messageInput.focus();
    }
  }

  /* ---------- core: send + stream ---------- */

  async function sendMessage(text) {
    const trimmed = text.trim();
    if (!trimmed || isBusy) return;

    // 1. show user message
    addMessage(trimmed, "user");

    // 2. create empty bot bubble for streaming
    const botWrapper = addMessage("", "bot");
    const botBubble = botWrapper.querySelector(".bubble");
    setStreaming(botWrapper, true);

    // 3. lock UI + status
    setBusy(true);
    setStatus("busy");

    try {
      const response = await fetch(API_URL, {
        method: "POST",
        headers: {
          "Content-Type": "text/plain;charset=UTF-8",
        },
        body: trimmed,
      });

      if (!response.ok) {
        throw new Error(`HTTP ${response.status} ${response.statusText}`);
      }

      if (!response.body) {
        throw new Error("Streaming not supported by this browser/response.");
      }

      const reader = response.body.getReader();
      const decoder = new TextDecoder("utf-8");

      let receivedAny = false;

      // 4. read the Flux stream chunk by chunk
      while (true) {
        const { done, value } = await reader.read();
        if (done) break;

        const chunk = decoder.decode(value, { stream: true });
        if (chunk.length > 0) {
          receivedAny = true;
          botBubble.textContent += chunk;
          scrollToBottom();
        }
      }

      // flush any remaining bytes
      const tail = decoder.decode();
      if (tail) {
        botBubble.textContent += tail;
      }

      if (!receivedAny && botBubble.textContent === "") {
        botBubble.textContent = "(empty response)";
      }
    } catch (err) {
      console.error("Streaming error:", err);
      botBubble.classList.add("error");

      if (botBubble.textContent === "") {
        botBubble.textContent =
          "⚠️ Could not reach the server. Make sure the backend is running on " +
          API_URL;
      } else {
        botBubble.textContent += "\n\n⚠️ Stream interrupted.";
      }
      setStatus("error");
    } finally {
      setStreaming(botWrapper, false);
      setBusy(false);
      if (!statusBadge.classList.contains("error")) {
        setStatus("idle");
      }
    }
  }

  /* ---------- events ---------- */

  chatForm.addEventListener("submit", (e) => {
    e.preventDefault();
    const text = messageInput.value;
    if (!text.trim() || isBusy) return;
    messageInput.value = "";
    sendMessage(text);
  });

  messageInput.addEventListener("keydown", (e) => {
    // Enter sends, Shift+Enter inserts newline (input is single-line so just send)
    if (e.key === "Enter" && !e.shiftKey) {
      e.preventDefault();
      chatForm.requestSubmit();
    }
  });

  // graceful reconnect feedback: clicking status resets error badge
  statusBadge.addEventListener("click", () => {
    if (!isBusy) setStatus("idle");
  });

  /* ---------- init ---------- */

  window.addEventListener("DOMContentLoaded", () => {
    addMessage(
      "Well, look who finally showed up. Ask me something — I promise to be *mostly* sarcastic.",
      "bot"
    );
    messageInput.focus();
  });
})();