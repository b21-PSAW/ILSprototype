import React, { useEffect, useMemo, useState } from "react";
import { NavLink, Link, useParams, useNavigate } from "react-router-dom";
import "./CoursePage.css";
import "./DashboardPage_s.css";
import "./CourseAssignments.css";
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
import { API } from "../../lib/api";

const formatter = new Intl.DateTimeFormat("en-AU", {
  weekday: "short",
  day: "2-digit",
  month: "short",
  year: "numeric",
  hour: "2-digit",
  minute: "2-digit",
  hour12: false,
});

export function evaluateStatus(assignment) {
  if (!assignment) {
    return null;
  }

  const dueRaw =
    assignment.dueAt ??
    assignment.due_at ??
    assignment.dueDate ??
    assignment.due_date;

  if (!dueRaw) {
    return null;
  }

  const due = new Date(dueRaw);
  if (Number.isNaN(due.getTime())) {
    return null;
  }

  const now = new Date();
  const submission = assignment.submission ?? assignment.latestSubmission;

  if (!submission?.submittedAt) {
    return now > due ? { label: "Missing", className: "missing" } : null;
  }

  const submittedAt = new Date(submission.submittedAt);
  if (Number.isNaN(submittedAt.getTime())) {
    return { label: "Submit Date Error", className: "error" };
  }

  if (submittedAt > due) {
    return { label: "Late", className: "late" };
  }

  return { label: "Submitted", className: "submitted" };
}

function buildSections(assignments) {
  const upcoming = [];
  const past = [];
  const now = new Date();

  assignments.forEach((assignment) => {
    const dueRaw = assignment.dueDate ?? assignment.dueAt;
    const due = dueRaw ? new Date(dueRaw) : null;
    if (due && !Number.isNaN(due.getTime())) {
      if (due >= now) {
        upcoming.push(assignment);
      } else {
        past.push(assignment);
      }
    } else {
      upcoming.push(assignment);
    }
  });

  upcoming.sort((a, b) => {
    const da = a.dueDate ? new Date(a.dueDate).getTime() : Infinity;
    const db = b.dueDate ? new Date(b.dueDate).getTime() : Infinity;
    return da - db;
  });
  past.sort((a, b) => {
    const da = a.dueDate ? new Date(a.dueDate).getTime() : 0;
    const db = b.dueDate ? new Date(b.dueDate).getTime() : 0;
    return db - da;
  });

  return { upcoming, past };
}

export default function CourseAssignments() {
  const { courseId } = useParams();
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

  const [isAccountPanelOpen, setAccountPanelOpen] = useState(false);
  const [isCourseDrawerOpen, setCourseDrawerOpen] = useState(false);
  const [search, setSearch] = useState("");
  const [assignments, setAssignments] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const numericId = Number(courseId);
    if (!courseId || Number.isNaN(numericId)) {
      setAssignments([]);
      setIsLoading(false);
      setError("Invalid course id.");
      return;
    }

    let ignore = false;
    setIsLoading(true);
    setError(null);

    //new
    API.getAssignmentsByCourseGroup(numericId)
        .then((data) => {
          if (ignore) return;
          // 兼容两种返回：
          // 1) 数组：[ {...}, {...} ]
          // 2) 分组：{ upcoming: [...], past: [...] }
          const merged = Array.isArray(data)
              ? data
              : [
                ...(Array.isArray(data?.upcoming) ? data.upcoming : []),
                ...(Array.isArray(data?.past) ? data.past : []),
              ];
          setAssignments(merged);
        })
        .catch((err) => {
          if (ignore) return;
          setAssignments([]);
          setError(err?.message || "Failed to load assignments.");
        })
        .finally(() => {
          if (!ignore) setIsLoading(false);
        });
    // API.getAssignmentsByCourse(numericId)
    //   .then((data) => {
    //     if (!ignore) {
    //       setAssignments(Array.isArray(data) ? data : []);
    //     }
    //   })
    //   .catch((err) => {
    //     if (!ignore) {
    //       setAssignments([]);
    //       setError(err.message || "Failed to load assignments.");
    //     }
    //   })
    //   .finally(() => {
    //     if (!ignore) {
    //       setIsLoading(false);
    //     }
    //   });

    return () => {
      ignore = true;
    };
  }, [courseId]);

  const basePath = `/course/${courseId ?? course.id}`;

  const handleLogout = () => {
    navigate("/login");
    setAccountPanelOpen(false);
  };

  const { upcoming, past } = useMemo(() => {
    const filtered = assignments.filter((assignment) => {
      if (!search.trim()) return true;
      return assignment.title
        ?.toLowerCase()
        .includes(search.toLowerCase());
    });
    return buildSections(filtered);
  }, [assignments, search]);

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

      <main className="course-main assignments-main">
        <header className="assignments-header">
          <div>
            <h1>Assignments</h1>
            <span>Submit PDFs only. Late or missing submissions are flagged automatically.</span>
          </div>
          <input
            type="search"
            placeholder="Search assignments..."
            value={search}
            onChange={(event) => setSearch(event.target.value)}
            style={{
              border: "1px solid #d6d6d6",
              borderRadius: 12,
              padding: "12px 18px",
              fontSize: 15,
              boxShadow: "0 1px 2px rgba(0,0,0,0.08)",
              width: "min(280px, 100%)",
            }}
          />
        </header>

        {isLoading ? (
          <div className="assignment-empty">Loading assignments...</div>
        ) : error ? (
          <div className="assignment-empty" style={{ color: "#c92a2a" }}>
            {error}
          </div>
        ) : (
          <>
            <section className="assignments-group">
              <details open>
                <summary className="assignments-group-header">
                  <span>Upcoming Assignments</span>
                  <span style={{ fontSize: 13, color: "#6f6f6f" }}>
                    {upcoming.length} item(s)
                  </span>
                </summary>
                <div className="assignments-section">
                  {upcoming.length === 0 ? (
                    <div className="assignment-empty">No upcoming assignments.</div>
                  ) : (
                    upcoming.map((assignment) => {
                      const dueDate = assignment.dueDate
                        ? new Date(assignment.dueDate)
                        : null;
                      return (
                        <NavLink
                          key={assignment.id}
                          to={`${basePath}/assignments/${assignment.id}`}
                          className="assignment-card"
                        >
                          <div className="assignment-card-title">{assignment.title}</div>
                          <div className="assignment-card-meta">
                            <span>
                              Due {dueDate ? formatter.format(dueDate) : "N/A"}
                            </span>
                            {assignment.mark != null && (
                              <span>{assignment.mark} pts possible</span>
                            )}
                          </div>
                        </NavLink>
                      );
                    })
                  )}
                </div>
              </details>
            </section>

            <section className="assignments-group">
              <details open>
                <summary className="assignments-group-header">
                  <span>Past Assignments</span>
                  <span style={{ fontSize: 13, color: "#6f6f6f" }}>
                    {past.length} item(s)
                  </span>
                </summary>
                <div className="assignments-section">
                  {past.length === 0 ? (
                    <div className="assignment-empty">No past assignments yet.</div>
                  ) : (
                    past.map((assignment) => {
                      const dueDate = assignment.dueDate
                        ? new Date(assignment.dueDate)
                        : null;
                      return (
                        <NavLink
                          key={assignment.id}
                          to={`${basePath}/assignments/${assignment.id}`}
                          className="assignment-card"
                        >
                          <div className="assignment-card-title">{assignment.title}</div>
                          <div className="assignment-card-meta">
                            <span>
                              Due {dueDate ? formatter.format(dueDate) : "N/A"}
                            </span>
                            {assignment.mark != null && (
                              <span>{assignment.mark} pts possible</span>
                            )}
                          </div>
                        </NavLink>
                      );
                    })
                  )}
                </div>
              </details>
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
