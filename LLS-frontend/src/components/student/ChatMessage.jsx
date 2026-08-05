import React, { useMemo, useState } from "react";
import "./ChatMessage.css";

const MAX_CHARS_COLLAPSED = 260;

export default function ChatMessage({ sender, text, status }) {
  const [isExpanded, setExpanded] = useState(false);
  const safeText = useMemo(() => (text ?? "").trim(), [text]);
  const isThinking = status === "thinking";
  const isLongMessage = safeText.length > MAX_CHARS_COLLAPSED;
  const shouldCollapse = isLongMessage && !isExpanded && !isThinking;
  const displayedText = shouldCollapse
    ? `${safeText.slice(0, MAX_CHARS_COLLAPSED)}...`
    : safeText || (isThinking ? "Thinking..." : "");

  return (
    <article
      className={`ask-ai-message ${
        sender === "user" ? "user" : "assistant"
      } ${isThinking ? "thinking" : ""}`}
    >
      <header className="message-sender">
        {sender === "user" ? "You" : "AI Tutor"}
      </header>
      <div className="message-content">
        <p>{displayedText}</p>
      </div>
      {isLongMessage && !isThinking && (
        <button
          type="button"
          className="toggle-expand-button"
          onClick={() => setExpanded((prev) => !prev)}
        >
          {isExpanded ? "Show less" : "Show more"}
        </button>
      )}
    </article>
  );
}

