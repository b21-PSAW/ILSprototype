import React, { useMemo, useState, useEffect } from "react";
import { Link, useNavigate } from "react-router-dom";
import "./DashboardPage_s.css";
import "./InboxPage.css";
import Logo from "../../assets/Logo.png";
import user from "../../assets/user.png";
import { AiOutlineDashboard } from "react-icons/ai";
import { LuBookOpenText, LuBrain } from "react-icons/lu";
import {MdOutlineCalendarMonth, MdOutlineQuiz} from "react-icons/md";
import { HiOutlineInboxArrowDown } from "react-icons/hi2";
import { IoMdHelpCircleOutline} from "react-icons/io";
import { RiProfileLine } from "react-icons/ri";
import { TbSettings } from "react-icons/tb";
import CourseDrawer from "./CourseDrawer.jsx";
import { API } from "../../lib/api";

export default function InboxPage() {
  const navigate = useNavigate();
  const [isAccountPanelOpen, setAccountPanelOpen] = useState(false);
  const [isCourseDrawerOpen, setCourseDrawerOpen] = useState(false);
  const [selectedFeedbackId, setSelectedFeedbackId] = useState(null);
  const [feedbacks, setFeedbacks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  
  // Compose modal state
  const [isComposeOpen, setIsComposeOpen] = useState(false);
  const [courses, setCourses] = useState([]);
  const [composeForm, setComposeForm] = useState({
    courseId: "",
    title: "",
    content: ""
  });
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [submitMessage, setSubmitMessage] = useState(null);

  const handleLogout = () => {
    navigate("/login");
    setAccountPanelOpen(false);
  };

  // Load feedbacks
  useEffect(() => {
    loadFeedbacks();
    loadCourses();
  }, []);

  const loadFeedbacks = async () => {
    try {
      setLoading(true);
      setError(null);
      const data = await API.getMyFeedbacks();
      setFeedbacks(data || []);
      if (data && data.length > 0 && !selectedFeedbackId) {
        setSelectedFeedbackId(data[0].id);
      }
    } catch (err) {
      console.error("Failed to load feedbacks:", err);
      setError(err.message || "Failed to load feedbacks");
      setFeedbacks([]);
    } finally {
      setLoading(false);
    }
  };

  const loadCourses = async () => {
    try {
      const data = await API.getStudentDashboardSummary();
      if (Array.isArray(data)) {
        setCourses(data);
      } else if (Array.isArray(data?.courses)) {
        setCourses(data.courses);
      }
    } catch (err) {
      console.error("Failed to load courses:", err);
    }
  };

  const selectedFeedback = useMemo(
    () => feedbacks.find(f => f.id === selectedFeedbackId) || null,
    [feedbacks, selectedFeedbackId]
  );

  const handleComposeOpen = () => {
    setIsComposeOpen(true);
    setComposeForm({ courseId: "", title: "", content: "" });
    setSubmitMessage(null);
  };

  const handleComposeClose = () => {
    setIsComposeOpen(false);
    setComposeForm({ courseId: "", title: "", content: "" });
    setSubmitMessage(null);
  };

  const handleComposeSubmit = async (e) => {
    e.preventDefault();
    
    if (!composeForm.courseId || !composeForm.title.trim() || !composeForm.content.trim()) {
      setSubmitMessage({ type: "error", text: "Please fill in all fields." });
      return;
    }

    try {
      setIsSubmitting(true);
      setSubmitMessage(null);
      
      await API.submitFeedback({
        courseId: Number(composeForm.courseId),
        title: composeForm.title.trim(),
        content: composeForm.content.trim(),
      });
      
      setSubmitMessage({ type: "success", text: "Feedback submitted successfully!" });
      setComposeForm({ courseId: "", title: "", content: "" });
      
      // Reload feedbacks
      await loadFeedbacks();
      
      // Close modal after 1.5s
      setTimeout(() => {
        handleComposeClose();
      }, 1500);
    } catch (err) {
      console.error("Failed to submit feedback:", err);
      setSubmitMessage({ 
        type: "error", 
        text: err.message || "Failed to submit feedback. Please try again." 
      });
    } finally {
      setIsSubmitting(false);
    }
  };

  const formatDate = (dateString) => {
    if (!dateString) return "";
    try {
      const date = new Date(dateString);
      return date.toLocaleString("en-AU", {
        month: "short",
        day: "2-digit",
        hour: "2-digit",
        minute: "2-digit",
      });
    } catch (error) {
      return "";
    }
  };

  const getCourseName = (courseId) => {
    const course = courses.find(c => c.id === courseId);
    return course ? course.title : `Course ${courseId}`;
  };

  return (
    <div className="dashboard-layout inbox-layout">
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
          <Link to="/ask-ai" className="nav-item">
            <LuBrain className="nav-icon" />
            Ask AI tutor
          </Link>
          <Link to="/quiz" className="nav-item">
            <MdOutlineQuiz className="nav-icon"/>Intelligent Quiz</Link>
          <Link to="/calendar" className="nav-item">
            <MdOutlineCalendarMonth className="nav-icon" />
            Calendar
          </Link>
          <Link to="/inbox" className="nav-item active">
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

      <main className="inbox-main">
        <header className="inbox-header">
          <div>
            <h1>Feedback</h1>
            <span>Submit and view your course feedback.</span>
          </div>
          <button type="button" className="inbox-compose" onClick={handleComposeOpen}>
            + New Feedback
          </button>
        </header>

        <section className="inbox-shell">
          <aside className="inbox-thread-list">
            <div className="inbox-thread-header">
              <span>Your Feedback</span>
              <span>{feedbacks.length} total</span>
            </div>
            <div className="inbox-thread-scroll">
              {loading ? (
                <div className="inbox-loading">Loading...</div>
              ) : error ? (
                <div className="inbox-error">{error}</div>
              ) : feedbacks.length === 0 ? (
                <div className="inbox-empty">
                  <p>No feedback yet.</p>
                  <p>Click "+ New Feedback" to submit your first feedback.</p>
                </div>
              ) : (
                feedbacks.map((feedback) => {
                  const isActive = feedback.id === selectedFeedbackId;
                  return (
                    <button
                      key={feedback.id}
                      type="button"
                      className={isActive ? "inbox-thread-card active" : "inbox-thread-card"}
                      onClick={() => setSelectedFeedbackId(feedback.id)}
                    >
                      <div className="inbox-thread-title">
                        <span>{feedback.title}</span>
                      </div>
                      <div className="inbox-thread-meta">
                        <span>{getCourseName(feedback.courseId)}</span>
                        <time>{formatDate(feedback.createdAt)}</time>
                      </div>
                      <p className="inbox-thread-preview">
                        {feedback.content.substring(0, 80)}
                        {feedback.content.length > 80 ? "..." : ""}
                      </p>
                    </button>
                  );
                })
              )}
            </div>
          </aside>

          <section className="inbox-message-pane">
            {!selectedFeedback ? (
              <div className="inbox-empty-state">
                <h2>Select a feedback</h2>
                <p>Choose a feedback from the list to view its details.</p>
              </div>
            ) : (
              <div className="inbox-message-scroll">
                <article className="inbox-message-card">
                  <header>
                    <h2>{selectedFeedback.title}</h2>
                    <time>{formatDate(selectedFeedback.createdAt)}</time>
                  </header>
                  <div className="inbox-feedback-course">
                    Course: {getCourseName(selectedFeedback.courseId)}
                  </div>
                  <pre className="inbox-message-body">{selectedFeedback.content}</pre>
                </article>
              </div>
            )}
          </section>
        </section>
      </main>

      <CourseDrawer
        open={isCourseDrawerOpen}
        onClose={() => setCourseDrawerOpen(false)}
      />

      {/* Compose Modal */}
      {isComposeOpen && (
        <div className="inbox-modal-overlay" onClick={handleComposeClose}>
          <div className="inbox-modal" onClick={(e) => e.stopPropagation()}>
            <div className="inbox-modal-header">
              <h2>Submit New Feedback</h2>
              <button className="inbox-modal-close" onClick={handleComposeClose}>
                &times;
              </button>
            </div>
            <form onSubmit={handleComposeSubmit} className="inbox-modal-form">
              <div className="inbox-form-group">
                <label htmlFor="compose-course">Course</label>
                <select
                  id="compose-course"
                  value={composeForm.courseId}
                  onChange={(e) => setComposeForm({ ...composeForm, courseId: e.target.value })}
                  disabled={isSubmitting}
                  required
                >
                  <option value="">Select a course...</option>
                  {courses.map((course) => (
                    <option key={course.id} value={course.id}>
                      {course.title}
                    </option>
                  ))}
                </select>
              </div>

              <div className="inbox-form-group">
                <label htmlFor="compose-title">Title</label>
                <input
                  id="compose-title"
                  type="text"
                  value={composeForm.title}
                  onChange={(e) => setComposeForm({ ...composeForm, title: e.target.value })}
                  placeholder="Brief summary of your feedback"
                  disabled={isSubmitting}
                  maxLength={200}
                  required
                />
              </div>

              <div className="inbox-form-group">
                <label htmlFor="compose-content">Feedback</label>
                <textarea
                  id="compose-content"
                  value={composeForm.content}
                  onChange={(e) => setComposeForm({ ...composeForm, content: e.target.value })}
                  placeholder="Please share your detailed feedback here..."
                  rows={8}
                  disabled={isSubmitting}
                  required
                />
              </div>

              {submitMessage && (
                <div className={`inbox-submit-message ${submitMessage.type}`}>
                  {submitMessage.text}
                </div>
              )}

              <div className="inbox-modal-actions">
                <button
                  type="button"
                  className="inbox-modal-cancel"
                  onClick={handleComposeClose}
                  disabled={isSubmitting}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="inbox-modal-submit"
                  disabled={isSubmitting || !composeForm.courseId || !composeForm.title.trim() || !composeForm.content.trim()}
                >
                  {isSubmitting ? "Submitting..." : "Submit Feedback"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
