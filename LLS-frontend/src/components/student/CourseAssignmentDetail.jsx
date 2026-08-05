import React, { useCallback, useEffect, useMemo, useState } from "react";
import { NavLink, Link, useParams, useNavigate } from "react-router-dom";
import "./CoursePage.css";
import "./DashboardPage_s.css";
import "./CourseAssignmentDetail.css";
import Logo from "../../assets/Logo.png";
import user from "../../assets/user.png";
import { AiOutlineDashboard } from "react-icons/ai";
import { LuBookOpenText, LuBrain } from "react-icons/lu";
import {MdOutlineCalendarMonth, MdOutlineQuiz} from "react-icons/md";
import { HiOutlineInboxArrowDown } from "react-icons/hi2";
import { IoMdHelpCircleOutline, IoMdNotificationsOutline } from "react-icons/io";
import { RiProfileLine } from "react-icons/ri";
import { TbSettings } from "react-icons/tb";
import CourseDrawer from "./CourseDrawer.jsx";
import { useCourseDetail } from "../../hooks/useCourseDetail";
import { resolveCourse, stripLeadingCourseCode } from "./courseData";
import { evaluateStatus } from "./CourseAssignments.jsx";
import { API } from "../../lib/api";

const formatter = new Intl.DateTimeFormat("en-AU", {
  weekday: "long",
  day: "2-digit",
  month: "short",
  year: "numeric",
  hour: "2-digit",
  minute: "2-digit",
  hour12: false,
});

export default function CourseAssignmentDetail() {
  const { courseId, assignmentId } = useParams();
  const navigate = useNavigate();
  const { detail: courseDetail, isLoading: courseLoading } = useCourseDetail(courseId);
  const course = useMemo(
    () => resolveCourse(courseId, courseDetail),
    [courseDetail, courseId]
  );
  const displayTitle = useMemo(
    () =>
      course && !course._isPlaceholder
        ? stripLeadingCourseCode(course.title, course.code)
        : "",
    [course]
  );
  const isCourseReady = !courseLoading && !course?._isPlaceholder;
  const basePath = `/course/${courseId ?? course.id}`;

  const [isAccountPanelOpen, setAccountPanelOpen] = useState(false);
  const [isCourseDrawerOpen, setCourseDrawerOpen] = useState(false);
  const [selectedFile, setSelectedFile] = useState(null);
  const [feedback, setFeedback] = useState(null);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [assignmentDetail, setAssignmentDetail] = useState(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState(null);

  const fetchAssignment = useCallback(() => {
    const numericId = Number(assignmentId);
    if (!assignmentId || Number.isNaN(numericId)) {
      setError("Invalid assignment id.");
      setAssignmentDetail(null);
      setIsLoading(false);
      return;
    }

    setIsLoading(true);
    setError(null);

    API.getAssignmentDetail(numericId)
      .then((detail) => {
        setAssignmentDetail(detail ?? null);
      })
      .catch((err) => {
        setAssignmentDetail(null);
        setError(err.message || "Failed to load assignment.");
      })
      .finally(() => {
        setIsLoading(false);
      });
  }, [assignmentId]);

  useEffect(() => {
    fetchAssignment();
  }, [fetchAssignment]);

  const handleLogout = () => {
    navigate("/login");
    setAccountPanelOpen(false);
  };

  const handleFileChange = (event) => {
    const file = event.target.files?.[0];
    if (!file) {
      setSelectedFile(null);
      setFeedback(null);
      return;
    }
    if (file.type !== "application/pdf") {
      setSelectedFile(null);
      setFeedback({ type: "error", message: "Please upload a PDF file (.pdf)." });
      return;
    }
    setSelectedFile(file);
    setFeedback({ type: "info", message: `${file.name} ready to submit.` });
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    const numericId = Number(assignmentId);
    if (!assignmentId || Number.isNaN(numericId)) {
      setFeedback({ type: "error", message: "Invalid assignment id." });
      return;
    }
    if (!selectedFile) {
      setFeedback({ type: "error", message: "Select a PDF file before submitting." });
      return;
    }
    try {
      setIsSubmitting(true);
      setFeedback({ type: "info", message: "Uploading your submission..." });
      await API.submitAssignment(numericId, selectedFile);
      setFeedback({ type: "success", message: "Submission uploaded successfully." });
      setSelectedFile(null);
      event.currentTarget.reset();
      fetchAssignment();
    } catch (err) {
      setFeedback({ type: "error", message: err.message || "Failed to submit assignment." });
    } finally {
      setIsSubmitting(false);
    }
  };

  const submission = assignmentDetail?.submission ?? null;

  const submittedAt = useMemo(() => {
    if (!submission?.submittedAt) {
      return null;
    }
    const parsed = new Date(submission.submittedAt);
    if (Number.isNaN(parsed.getTime())) {
      return null;
    }
    return formatter.format(parsed);
  }, [submission?.submittedAt]);

  const status = useMemo(() => {
    if (!assignmentDetail) {
      return null;
    }
    return evaluateStatus({ ...assignmentDetail, submission });
  }, [assignmentDetail, submission]);

  const { rubricRows, rubricText } = useMemo(() => {
    const raw = assignmentDetail?.rubric;
    if (!raw) {
      return { rubricRows: [], rubricText: null };
    }

    if (Array.isArray(raw)) {
      return { rubricRows: raw, rubricText: null };
    }

    try {
      const parsed = JSON.parse(raw);
      if (Array.isArray(parsed)) {
        return { rubricRows: parsed, rubricText: null };
      }
    } catch (err) {
      // fall through to treat rubric as plain text
    }

    return { rubricRows: [], rubricText: raw };
  }, [assignmentDetail?.rubric]);

  return (
    <div className="dashboard-layout course-layout">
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
            className="nav-item nav-item-button active"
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
              <Link to="/notifications" className="panel-link">
                <IoMdNotificationsOutline className="nav-icon" />
                Notifications
              </Link>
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

      <aside className="course-nav">
        <div className="course-nav-header">
          <span className="course-term">
            {courseLoading ? "Loading..." : course.term}
          </span>
          <h2 className="course-code">
            {isCourseReady ? course.code : ""}
          </h2>
          <span className="course-name">
            {isCourseReady ? displayTitle : ""}
          </span>
        </div>
        <nav className="course-nav-menu">
          <NavLink
            end
            to={basePath}
            className={({ isActive }) =>
              isActive ? "course-nav-item active" : "course-nav-item"
            }
          >
            Home
          </NavLink>
          <NavLink
            to={`${basePath}/modules`}
            className={({ isActive }) =>
              isActive ? "course-nav-item active" : "course-nav-item"
            }
          >
            Modules
          </NavLink>
          <NavLink
            to={`${basePath}/announcements`}
            className={({ isActive }) =>
              isActive ? "course-nav-item active" : "course-nav-item"
            }
          >
            Announcements
          </NavLink>
          <NavLink
            to={`${basePath}/assignments`}
            className={({ isActive }) =>
              isActive ? "course-nav-item active" : "course-nav-item"
            }
          >
            Assignments
          </NavLink>
          <NavLink
            to={`${basePath}/marks`}
            className={({ isActive }) =>
              isActive ? "course-nav-item active" : "course-nav-item"
            }
          >
            Marks
          </NavLink>
        </nav>
      </aside>

      <main className="course-main assignment-detail-main">
        {isLoading ? (
          <section className="detail-card">
            <h2>Loading assignment...</h2>
            <p>Please wait while we retrieve the assignment details.</p>
          </section>
        ) : error ? (
          <section className="detail-card">
            <h2>Unable to load assignment</h2>
            <p style={{ marginBottom: 24 }}>{error}</p>
            <button
              type="button"
              onClick={() => navigate(`${basePath}/assignments`)}
              className="backAssignment-button"
            >
              Back to Assignments
            </button>
          </section>
        ) : !assignmentDetail ? (
          <section className="detail-card">
            <h2>Assignment not found</h2>
            <p style={{ marginBottom: 24 }}>
              We couldn\'t locate that assignment.
            </p>
            <button
              type="button"
              onClick={() => navigate(`${basePath}/assignments`)}
              className="backAssignment-button"
            >
              Return to Assignments
            </button>
          </section>
        ) : (
          <>
            <header className="assignment-detail-header">
              <div>
                <h1>{assignmentDetail.title}</h1>
                <div className="assignment-detail-meta">
                  <span>
                    Due: 
                    {assignmentDetail.dueDate
                      ? formatter.format(new Date(assignmentDetail.dueDate))
                      : "N/A"}
                  </span>
                  {assignmentDetail.mark != null && (
                    <span>{assignmentDetail.mark} points possible</span>
                  )}
                  {submission && (
                    <span>Submitted on: {submittedAt ?? "N/A"}</span>
                  )}
                </div>
              </div>
              <div style={{ display: "grid", gap: 12, justifyItems: "end" }}>
                {status && (
                  <span className={`assignment-status-chip ${status.className}`}>
                    {status.label}
                  </span>
                )}
                <button
                  type="button"
                  onClick={() => navigate(`${basePath}/assignments`)}
                  className="backAssignment-button"
                >
                  Back to Assignments
                </button>
              </div>
            </header>

            <section className="detail-card">
              <h2>Details</h2>
              {assignmentDetail.description ? (
                assignmentDetail.description
                  .split(/\r?\n/)
                  .filter(Boolean)
                  .map((paragraph, index) => <p key={index}>{paragraph}</p>)
              ) : (
                <p>No description provided.</p>
              )}
            </section>

            <section className="detail-card assignment-rubric">
              <h2>Rubric</h2>
              {rubricRows.length ? (
                <table>
                  <thead>
                    <tr>
                      <th>Criteria</th>
                      <th>Description</th>
                      <th>Points</th>
                    </tr>
                  </thead>
                  <tbody>
                    {rubricRows.map((row, index) => (
                      <tr key={row?.criterion ?? row?.id ?? index}>
                        <td>{row?.criterion ?? row?.label ?? `Item ${index + 1}`}</td>
                        <td>{row?.description ?? row?.detail ?? "--"}</td>
                        <td>{row?.points ?? row?.score ?? "--"}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              ) : rubricText ? (
                rubricText
                  .split(/\r?\n/)
                  .filter(Boolean)
                  .map((line, index) => <p key={index}>{line}</p>)
              ) : (
                <p>No rubric provided.</p>
              )}
            </section>

            <section className="detail-card assignment-upload">
              <h2>Submit your work</h2>
              <p className="pdf-only-hint">
                Only PDF files are accepted. Uploading another file type will be rejected.
              </p>
              <form className="assignment-upload-form" onSubmit={handleSubmit}>
                <div className="assignment-upload-control">
                  <label htmlFor="assignment-file" className="assignment-upload-trigger">
                    {selectedFile ? "Replace PDF" : "Select PDF"}
                  </label>
                  <input
                    id="assignment-file"
                    type="file"
                    accept="application/pdf"
                    onChange={handleFileChange}
                    className="assignment-upload-hidden"
                  />
                  <span className="assignment-upload-filename">
                    {selectedFile ? selectedFile.name : "No PDF selected"}
                  </span>
                </div>
                <button type="submit" disabled={!selectedFile || isSubmitting}>
                  {isSubmitting ? "Submitting..." : "Submit Assignment"}
                </button>
              </form>
              {feedback && (
                <span
                  style={{
                    fontSize: 13,
                    color:
                      feedback.type === "error"
                        ? "#d12b2b"
                        : feedback.type === "success"
                        ? "#2b8a1d"
                        : "#2b61d1",
                  }}
                >
                  {feedback.message}
                </span>
              )}
            </section>
          </>
        )}
      </main>

      <CourseDrawer
        open={isCourseDrawerOpen}
        onClose={() => setCourseDrawerOpen(false)}
        activeCourseId={course.id}
      />
    </div>
  );
}
