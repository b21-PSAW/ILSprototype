import React, { useMemo, useState, useEffect } from "react";
import { NavLink, Link, useNavigate, useParams } from "react-router-dom";
import "./CoursePage.css";
import "./DashboardPage_s.css";
import "./CourseMarks.css";
import Logo from "../../assets/Logo.png";
import user from "../../assets/user.png";
import { AiOutlineDashboard } from "react-icons/ai";
import { LuBookOpenText, LuBrain } from "react-icons/lu";
import {MdOutlineCalendarMonth, MdOutlineQuiz} from "react-icons/md";
import { HiOutlineInboxArrowDown } from "react-icons/hi2";
import { RiProfileLine } from "react-icons/ri";
import { TbSettings } from "react-icons/tb";
import CourseDrawer from "./CourseDrawer.jsx";
import {IoMdHelpCircleOutline, IoMdNotificationsOutline} from "react-icons/io";
import { API } from "../../lib/api";
import { useCourseDetail } from "../../hooks/useCourseDetail";
import { resolveCourse, stripLeadingCourseCode } from "./courseData";

const dueFormatter = new Intl.DateTimeFormat("en-AU", {
  month: "short",
  day: "2-digit",
});

const timeFormatter = new Intl.DateTimeFormat("en-AU", {
  hour: "2-digit",
  minute: "2-digit",
  hour12: false,
});

const submittedFormatter = new Intl.DateTimeFormat("en-AU", {
  month: "short",
  day: "2-digit",
});

function formatDueDate(iso) {
  if (!iso) return "--";
  const date = new Date(iso);
  if (Number.isNaN(date.getTime())) {
    return "--";
  }
  return `${dueFormatter.format(date)} by ${timeFormatter.format(date)}`;
}

function formatSubmittedAt(iso) {
  if (!iso) return "Not submitted";
  const date = new Date(iso);
  if (Number.isNaN(date.getTime())) {
    return "Not submitted";
  }
  return `${submittedFormatter.format(date)} at ${timeFormatter.format(date)}`;
}

function resolveStatus(status) {
  const statusMap = {
    "Submitted": { label: "Submitted", className: "submitted" },
    "Late": { label: "Late", className: "late" },
    "Missing": { label: "Missing", className: "missing" },
    "Pending": { label: "Pending", className: "pending" }
  };
  return statusMap[status] || { label: status || "Pending", className: "pending" };
}

export default function CourseMarks() {
  const { courseId } = useParams();
  const navigate = useNavigate();
  const { detail: courseDetail, isLoading: courseLoading } = useCourseDetail(courseId);
  const course = useMemo(
    () => resolveCourse(courseId, courseDetail),
    [courseDetail, courseId]
  );
  const isCourseReady = !courseLoading && !course?._isPlaceholder;
  const [isAccountPanelOpen, setAccountPanelOpen] = useState(false);
  const [isCourseDrawerOpen, setCourseDrawerOpen] = useState(false);
  const [marksData, setMarksData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const displayTitle = useMemo(
    () =>
      course && !course._isPlaceholder
        ? stripLeadingCourseCode(course.title, course.code)
        : "",
    [course]
  );
  const marksCourseTitle = useMemo(
    () =>
      marksData?.courseTitle
        ? stripLeadingCourseCode(marksData.courseTitle, course.code)
        : displayTitle,
    [marksData?.courseTitle, course.code, displayTitle]
  );

  const basePath = `/course/${courseId ?? course.id}`;

  const handleLogout = () => {
    navigate("/login");
    setAccountPanelOpen(false);
  };

  useEffect(() => {
    const loadMarks = async () => {
      if (!courseId) {
        setLoading(false);
        return;
      }

      try {
        setLoading(true);
        setError(null);
        const data = await API.getCourseMarks(courseId);
        setMarksData(data);
      } catch (err) {
        console.error("Failed to load marks:", err);
        setError(err.message || "Failed to load marks");
      } finally {
        setLoading(false);
      }
    };

    loadMarks();
  }, [courseId]);

  const rows = useMemo(() => {
    if (!marksData?.assignments) return [];
    return marksData.assignments;
  }, [marksData]);

  const weightGroups = useMemo(() => {
    if (!rows.length) return [];
    return rows.map((assignment) => ({
      id: assignment.assignmentId,
      label: assignment.title,
      weight: assignment.weightPercent || 0,
    }));
  }, [rows]);

  const totalWeight = useMemo(() => {
    return weightGroups.reduce(
      (acc, group) => acc + (Number(group.weight) || 0),
      0
    );
  }, [weightGroups]);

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
            {isCourseReady ? marksCourseTitle : ""}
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

      <main className="course-main marks-main">
        <header className="marks-header">
          <div>
            <h1>Marks</h1>
            <span>Sorted by due date. Students have read-only access.</span>
          </div>
        </header>

        {loading ? (
          <div className="marks-loading">Loading marks...</div>
        ) : error ? (
          <div className="marks-error">Error: {error}</div>
        ) : (
          <div className="marks-content">
            <section className="marks-table-card">
              <table className="marks-table">
                <thead>
                  <tr>
                    <th scope="col">Name</th>
                    <th scope="col">Due</th>
                    <th scope="col">Submitted</th>
                    <th scope="col">Status</th>
                    <th scope="col">Score</th>
                  </tr>
                </thead>
                <tbody>
                  {rows.length === 0 ? (
                    <tr>
                      <td colSpan={5} className="marks-empty">
                        Marks will appear here once assessments are scheduled.
                      </td>
                    </tr>
                  ) : (
                    rows.map((assignment) => {
                      const status = resolveStatus(assignment.status);
                      const scoreText =
                        assignment.studentScore != null
                          ? `${assignment.studentScore} / ${assignment.pointsPossible}`
                          : `-- / ${assignment.pointsPossible || "--"}`;
                      const submittedText = assignment.submittedAt
                        ? formatSubmittedAt(assignment.submittedAt)
                        : "Not submitted";
                      return (
                        <tr key={assignment.assignmentId}>
                          <td>
                            <div className="marks-assignment-name">
                              <span className="marks-assignment-title">
                                {assignment.title}
                              </span>
                              <span className="marks-assignment-type">
                                Assignment
                              </span>
                            </div>
                          </td>
                          <td>{formatDueDate(assignment.dueDate)}</td>
                          <td>{submittedText}</td>
                          <td>
                            <span
                              className={`marks-status ${
                                status?.className ?? "pending"
                              }`}
                            >
                              {status?.label ?? "Pending"}
                            </span>
                          </td>
                          <td>{scoreText}</td>
                        </tr>
                      );
                    })
                  )}
                </tbody>
              </table>
            </section>

          <aside className="marks-weight-panel">
            <div className="marks-weight-header">
              <h2>Weighting Summary</h2>
              <p>
                Assessment weights are set by teaching staff. This view is read-only for students.
              </p>
            </div>
            <table className="marks-weight-table">
              <thead>
                <tr>
                  <th scope="col">Group</th>
                  <th scope="col" className="marks-weight-right">
                    Weight
                  </th>
                </tr>
              </thead>
              <tbody>
                {weightGroups.length ? (
                  weightGroups.map((group) => (
                    <tr key={group.id ?? group.label}>
                      <td>{group.label}</td>
                      <td className="marks-weight-right">
                        {Number(group.weight ?? 0).toFixed(0)}%
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan={2} className="marks-empty">
                      No weighting information provided.
                    </td>
                  </tr>
                )}
              </tbody>
              {weightGroups.length ? (
                <tfoot>
                  <tr>
                    <th scope="row">Total</th>
                    <th scope="col" className="marks-weight-right">
                      {totalWeight.toFixed(0)}%
                    </th>
                  </tr>
                </tfoot>
              ) : null}
            </table>
              <div className="marks-weight-actions">
                <label className="marks-checkbox">
                  <input type="checkbox" />
                  <span>Calculate based only on marked assignments</span>
                </label>
                <p className="marks-footnote">
                  Marks update automatically once released by your instructor.
                </p>
              </div>
            </aside>
          </div>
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
