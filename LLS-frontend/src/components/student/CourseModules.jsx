import React, { useMemo, useState } from "react";
import { NavLink, Link, useParams, useNavigate } from "react-router-dom";
import "./CoursePage.css";
import "./DashboardPage_s.css";
import "./CourseModules.css";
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

const weeklyTemplate = [
  { id: "lecture", title: "Week ${n} Lecture Slides", meta: "Slides · placeholder", type: "Slides" },
  { id: "tutorial", title: "Week ${n} Tutorial Worksheet", meta: "PDF · placeholder", type: "Document" },
  { id: "reading", title: "Week ${n} Recommended Reading", meta: "Link · placeholder", type: "Link" },
];

function buildWeeks() {
  const weeks = [];
  for (let i = 1; i <= 13; i += 1) {
    weeks.push({
      id: `week-${i}`,
      title: `Week ${i}`,
      resources: weeklyTemplate.map((resource) => ({
        ...resource,
        id: `${resource.id}-${i}`,
        title: resource.title.replace("${n}", `${i}`),
      })),
    });
  }
  return weeks;
}

export default function CourseModules() {
  const { courseId } = useParams();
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
  const navigate = useNavigate();
  const weeks = useMemo(buildWeeks, []);
  const [openSections, setOpenSections] = useState(() => new Set([ "week-1"]));
  const [isAccountPanelOpen, setAccountPanelOpen] = useState(false);
  const [isCourseDrawerOpen, setCourseDrawerOpen] = useState(false);

  const handleLogout = () => {
    navigate("/login");
    setAccountPanelOpen(false);
  };

  const basePath = `/course/${courseId ?? course.id}`;

  const toggleSection = (sectionId) => {
    setOpenSections((prev) => {
      const next = new Set(prev);
      if (next.has(sectionId)) {
        next.delete(sectionId);
      } else {
        next.add(sectionId);
      }
      return next;
    });
  };

  const expandAll = () => {
    const next = new Set(["introduction"]);
    weeks.forEach((week) => next.add(week.id));
    setOpenSections(next);
  };

  const collapseAll = () => {
    setOpenSections(new Set());
  };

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

      <main className="course-main modules-main">
        <header className="modules-header">
          <h1>Modules</h1>
          <div className="modules-actions">
            <button type="button" className="modules-button" onClick={expandAll}>
              Expand All
            </button>
            <button type="button" className="modules-button" onClick={collapseAll}>
              Collapse All
            </button>
          </div>
        </header>

        <div className="modules-accordion">
          {weeks.map((week) => (
            <section
              key={week.id}
              className={`module-section ${openSections.has(week.id) ? "open" : ""}`}
            >
              <button
                type="button"
                className="module-toggle"
                onClick={() => toggleSection(week.id)}
              >
                {week.title}
                <span>{openSections.has(week.id) ? "▾" : "▸"}</span>
              </button>
              {openSections.has(week.id) && (
                <div className="module-resources">
                  {week.resources.map((resource) => (
                    <article key={resource.id} className="module-resource">
                      <div className="module-resource-info">
                        <div className="module-resource-title">{resource.title}</div>
                        <div className="module-resource-meta">{resource.meta}</div>
                      </div>
                      <div className="module-resource-actions">
                        <span className="module-tag">{resource.type}</span>
                        <button type="button" className="modules-button">
                          Open
                        </button>
                      </div>
                    </article>
                  ))}
                  <div className="upload-placeholder">
                    <strong>Upload to {week.title}</strong>
                    <p>Teachers can drag & drop files here or click upload (coming soon).</p>
                  </div>
                </div>
              )}
            </section>
          ))}
        </div>
      </main>

      <CourseDrawer
        open={isCourseDrawerOpen}
        onClose={() => setCourseDrawerOpen(false)}
        activeCourseId={course.id}
      />
    </div>
  );
}
