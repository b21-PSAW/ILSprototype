import axios from "axios";
import React, { useEffect, useState, useMemo } from "react";
import { Link, useNavigate } from "react-router-dom";
import "./DashboardPage_s.css";
import "./AskAiTutor.css";
import ChatMessage from "./ChatMessage.jsx";
import Logo from "../../assets/Logo.png";
import user from "../../assets/user.png";
import { AiOutlineDashboard } from "react-icons/ai";
import { LuBookOpenText, LuBrain } from "react-icons/lu";
import {MdOutlineCalendarMonth, MdOutlineQuiz} from "react-icons/md";
import { HiOutlineInboxArrowDown } from "react-icons/hi2";
import {IoMdHelpCircleOutline,} from "react-icons/io";
import { RiProfileLine } from "react-icons/ri";
import { TbSettings } from "react-icons/tb";
import CourseDrawer from "./CourseDrawer.jsx";


function formatTimestamp(iso) {
  if (!iso) return "";
  try {
    const date = new Date(iso);
    return date.toLocaleString("en-AU", {
      month: "short",
      day: "2-digit",
      hour: "2-digit",
      minute: "2-digit",
    });
  } catch (error) {
    return "";
  }
}


function cloneMessages(records) {
    if (!Array.isArray(records)) return [];

    const messages = [];
    records.forEach((r) => {
        messages.push({
            id: `q-${r.id}`,
            role: "user",
            content: r.question,
            createdAt: r.createdAt,
        });
        messages.push({
            id: `a-${r.id}`,
            role: "assistant",
            content: r.answer,
            createdAt: r.createdAt,
        });
    });
    return messages;
}


export default function AskAiTutor() {
  const navigate = useNavigate();
  const [isAccountPanelOpen, setAccountPanelOpen] = useState(false);
  const [isCourseDrawerOpen, setCourseDrawerOpen] = useState(false);

  const [courseId, setCourseId] = useState("");
  const [input, setInput] = useState("");
  const [conversation, setConversation] = useState([]);
  const [sessions, setSessions] = useState([]);
  const [activeSession, setActiveSession] = useState(null);

  const [isThinking, setIsThinking] = useState(false);
  const [courseError, setCourseError] = useState("");

const [courseOptions, setCourseOptions] = useState([]);

useEffect(() => {
    axios
        .get("http://localhost:8080/api/courses")
        .then((res) => {
            const options = res.data.map((c) => ({
                value: c.title,
                label: c.title,
            }));
            setCourseOptions(options);
        })
        .catch((err) => {
            console.error("Failed to load courses:", err);
        });
}, []);

useEffect(() => {
    loadHistory();
}, []);

useEffect(() => {
    if (activeSession) {
        setConversation(cloneMessages(activeSession.records));
    }
}, [activeSession]);

  const handleLogout = () => {
    navigate("/login");
    setAccountPanelOpen(false);
  };

    const loadHistory = async () => {
        const token = localStorage.getItem("token");
        if (!token) return;
        try {
            const res = await axios.get("http://localhost:8080/api/ai/history", {
                headers: { Authorization: `Bearer ${token}` },
            });
            setSessions(res.data);
        } catch (err) {
            console.error("Failed to reload chat history:", err);
        }
    };

    const handleSelectSession = (session) => {
        setActiveSession(session);
        setCourseId(session.course || "");
        setConversation(cloneMessages(session.records));
        setIsThinking(false);
    };


    const handleSend = async (event) => {
        event.preventDefault();
        const trimmed = input.trim();
        if (!trimmed) return;
        if (!courseId) {
            setCourseError("Please pick a course first.");
            return;
        }

        setCourseError("");
        setIsThinking(true);

        const questionMessage = {
            id: `user-${Date.now()}`,
            role: "user",
            content: trimmed,
            createdAt: new Date().toISOString(),
        };

        const placeholderId = `assistant-${Date.now()}`;
        setConversation((prev) => [
            ...prev,
            questionMessage,
            {
                id: placeholderId,
                role: "assistant",
                content: "Thinking...",
                status: "thinking",
            },
        ]);
        setInput("");

        try {
            const token = localStorage.getItem("token");

            const res = await axios.post(
                "http://localhost:8080/api/ai/ask",
                {
                    course: courseId,
                    question: trimmed,
                    sessionId: activeSession ? activeSession.sessionId : null, // 可能为空
                },
                { headers: { Authorization: `Bearer ${token}` } }
            );

            const answer = res.data.answer;
            setConversation((prev) =>
                prev.map((msg) =>
                    msg.id === placeholderId
                        ? { ...msg, content: answer, status: "done" }
                        : msg
                )
            );

            if (!activeSession) {
                const resHistory = await axios.get("http://localhost:8080/api/ai/history", {
                    headers: { Authorization: `Bearer ${token}` },
                });
                const latest = resHistory.data.find((s) => s.course === courseId);
                if (latest) {
                    setActiveSession(latest);
                    setSessions(resHistory.data);
                }
            }
        } catch (error) {
            console.error("Error calling AI tutor:", error);
        } finally {
            setIsThinking(false);
        }
    };


    const handleNewChat = () => {
        if (!courseId) {
            alert("Please select a course before starting a chat.");
            return;
        }
        // 不创建 session，只清空对话
        setActiveSession(null);
        setConversation([]);
        setIsThinking(false);
    };


    const handleCourseSelect = (nextCourseId) => {
        if (nextCourseId === courseId) return;

        setCourseError("");
        setIsThinking(false);
        setCourseId(nextCourseId);

        setConversation([]);
        setActiveSession(null);
    };


    const handleDeleteSession = async (sessionId) => {
        const token = localStorage.getItem("token");
        try {
            await axios.delete(`http://localhost:8080/api/ai/history/${sessionId}`, {
                headers: { Authorization: `Bearer ${token}` },
            });
            setSessions((prev) => prev.filter((s) => s.sessionId !== sessionId));

            if (activeSession?.sessionId === sessionId) {
                setActiveSession(null);
                setConversation([]);
            }
        } catch (err) {
            console.error("Failed to delete session:", err);
        }
    };

const renderedSessions = useMemo(() => {
    if (sessions.length === 0) {
        return (
            <div className="ask-ai-history-empty">
                No previous sessions yet.
            </div>
        );
    }

    return sessions.map((s) => (
        <button
            key={s.sessionId}
            type="button"
            className={
                activeSession?.sessionId === s.sessionId
                    ? "ask-ai-history-item active"
                    : "ask-ai-history-item"
            }
            onClick={() => handleSelectSession(s)}
        >
            <div className="ask-ai-history-summary">
                {s.records?.[0]?.question?.slice(0, 60) || "Untitled"}
            </div>
            <div className="ask-ai-history-meta">
                <time>{formatTimestamp(s.createdAt)}</time>
            </div>
            <span
                role="button"
                className="ask-ai-history-delete"
                onClick={(event) => {
                    event.stopPropagation();
                    handleDeleteSession(s.sessionId);
                }}
            >
    ×
  </span>
        </button>
    ));
}, [sessions, activeSession]);


    return (
    <div className="dashboard-layout ask-ai-layout">
      <aside className="sidebar">
        <div
          className="Logo"
          style={{
            display: "flex",
            alignItems: "center",
            gap: "15px",
            marginBottom: "40px",
            width: "100%",
          }}
        >
          <img src={Logo} alt="Side Logo" className="sidelogo" />
          <span className="logo-text">ILS</span>
        </div>

        <div className="account-section">
          <button
            className="account-button"
            onClick={() => setAccountPanelOpen((prev) => !prev)}
          >
            <img src={user} alt="User Avatar" className="sidebar-avatar" />
            <span>Account</span>
          </button>
        </div>

        <nav className="nav-menu">
          <Link to="/dashboard" className="nav-item">
            <AiOutlineDashboard className="nav-icon" />
            Dashboard
          </Link>
          <button
            type="button"
            className="nav-item nav-item-button"
            onClick={() => setCourseDrawerOpen(true)}
          >
            <LuBookOpenText className="nav-icon" />
            Courses
          </button>
          <Link to="/ask-ai" className="nav-item active">
            <LuBrain className="nav-icon" />
            Ask AI tutor
          </Link>
            <Link to="/quiz" className="nav-item">
                <MdOutlineQuiz className="nav-icon"/>Intelligent Quiz</Link>
          <Link to="/calendar" className="nav-item">
            <MdOutlineCalendarMonth className="nav-icon" />
            Calendar
          </Link>
          <Link to="/inbox" className="nav-item">
            <HiOutlineInboxArrowDown className="nav-icon" />
            Feedback
          </Link>
          <Link to="/help" className="nav-item">
            <IoMdHelpCircleOutline className="nav-icon" />
            Help
          </Link>
        </nav>

        {isAccountPanelOpen && (
          <div className="account-panel">
            <button
              className="close-panel-button"
              onClick={() => setAccountPanelOpen(false)}
            >
              &times;
            </button>
            <div className="panel-profile">
              <img src={user} alt="User Avatar" className="panel-avatar" />
              <h3>Your Name</h3>
              <button className="logout-button" onClick={handleLogout}>
                Logout
              </button>
            </div>
            <nav className="panel-nav">
              <Link to="/profile" className="panel-link">
                <RiProfileLine className="nav-icon" />
                Profile
              </Link>
              <Link to="/settings" className="panel-link">
                <TbSettings className="nav-icon" />
                Settings
              </Link>
            </nav>
          </div>
        )}
      </aside>

      <main className="ask-ai-main">
        <header className="ask-ai-main-header">
          <div>
            <h1>Ask AI Tutor</h1>
            <span>Conversational support grounded in your course materials.</span>
          </div>
          <button type="button" className="ask-ai-new-chat" onClick={handleNewChat}>
            + New Chat
          </button>
        </header>

        <section className="ask-ai-shell">
            <div className="ask-ai-history-list">{renderedSessions}</div>

            <section className="ask-ai-chat">
            <div className="ask-ai-course-select">
              <label htmlFor="ask-ai-course">Course</label>
              <select
                id="ask-ai-course"
                value={courseId}
                onChange={(event) => handleCourseSelect(event.target.value)}
              >
                <option value="">Choose a course...</option>
                {courseOptions.map((option) => (
                  <option key={option.value} value={option.value}>
                    {option.label}
                  </option>
                ))}
              </select>
              {courseError && <p className="ask-ai-course-error">{courseError}</p>}
            </div>

            <div className="ask-ai-messages">
              {conversation.length === 0 ? (
                <div className="ask-ai-empty">
                  <h2>Hello there</h2>
                  <p>Select a course and ask a question to begin. Your tutor will keep the chat focused on the chosen unit.</p>
                  <ul>
                    <li>Explore weekly concepts or clarify assessments.</li>
                    <li>Paste snippets from lectures for quick explanations.</li>
                    <li>Use "+ New Chat" to capture different discussion threads.</li>
                  </ul>
                </div>
              ) : (
                conversation.map((message) => (
                  <ChatMessage
                    key={message.id}
                    sender={message.role === "user" ? "user" : "assistant"}
                    text={message.content}
                    status={message.status}
                  />
                ))
              )}
            </div>

            <form className="ask-ai-input" onSubmit={handleSend}>
              <input
                type="text"
                placeholder={
                  courseId
                    ? "Ask something about this course..."
                    : "Choose a course to ask your AI tutor..."
                }
                value={input}
                onChange={(event) => setInput(event.target.value)}
                disabled={isThinking}
              />
              <button
                type="submit"
                disabled={!input.trim() || !courseId || isThinking}
              >
                {isThinking ? "..." : "Send"}
              </button>
            </form>
          </section>
        </section>
      </main>

      <CourseDrawer
        open={isCourseDrawerOpen}
        onClose={() => setCourseDrawerOpen(false)}
      />
    </div>
  );
}
