import React, { useMemo, useState, useEffect } from "react";
import { NavLink, Link, useParams, useNavigate } from "react-router-dom";
import "./CoursePage.css";
import "./DashboardPage_s.css";
import "./CourseAnnouncements.css";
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

export default function CourseAnnouncements() {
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
  const courseUnavailable = !courseLoading && course?._isPlaceholder;
  const navigate = useNavigate();
  const [isAccountPanelOpen, setAccountPanelOpen] = useState(false);
  const [isCourseDrawerOpen, setCourseDrawerOpen] = useState(false);
  const [filter, setFilter] = useState("all");
  const [search, setSearch] = useState("");
  const [announcements, setAnnouncements] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const basePath = `/course/${courseId ?? course.id}`;

  const handleLogout = () => {
    navigate("/login");
    setAccountPanelOpen(false);
  };

  // Fetch announcements from backend
  useEffect(() => {
    const fetchAnnouncements = async () => {
      if (!courseId) {
        setLoading(false);
        return;
      }
      
      try {
        setLoading(true);
        setError(null);
        const data = await API.getAnnouncementsByCourse(courseId);
        setAnnouncements(data || []);
      } catch (err) {
        console.error("Failed to fetch announcements:", err);
        setError(err.message || "Failed to load announcements");
        setAnnouncements([]);
      } finally {
        setLoading(false);
      }
    };

    fetchAnnouncements();
  }, [courseId]);

  const filteredAnnouncements = useMemo(() => {
    return announcements.filter((announcement) => {
      const matchesSearch =
        search.trim().length === 0 ||
        announcement.title?.toLowerCase().includes(search.toLowerCase()) ||
        announcement.content?.toLowerCase().includes(search.toLowerCase()) ||
        announcement.instructorName?.toLowerCase().includes(search.toLowerCase());
      return matchesSearch;
    });
  }, [announcements, search]);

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
            {isCourseReady
              ? displayTitle
              : courseUnavailable
              ? "Course details unavailable"
              : ""}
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

      <main className="course-main announcements-main">
        <header className="announcements-header">
          <div className="announcements-title-block">
            <h1>Announcements</h1>
            <span style={{ fontSize: 13, color: "#6f6f6f" }}>
              Published by teaching staff. Students can read only.
            </span>
          </div>
          <div className="announcements-controls">
            <div className="announcements-search">
              <input
                type="search"
                placeholder="Search announcements..."
                value={search}
                onChange={(event) => setSearch(event.target.value)}
              />
            </div>
          </div>
        </header>

        {loading ? (
          <div className="announcements-empty">
            <h2>Loading announcements...</h2>
            <p>Please wait while we fetch the latest updates.</p>
          </div>
        ) : error ? (
          <div className="announcements-empty">
            <h2>Error loading announcements</h2>
            <p style={{ color: "#b00" }}>{error}</p>
          </div>
        ) : filteredAnnouncements.length === 0 ? (
          <div className="announcements-empty">
            <h2>No announcements yet</h2>
            <p>
              Your instructors haven&apos;t posted anything yet. Check back soon.
            </p>
          </div>
        ) : (
          <div className="announcements-list">
            {filteredAnnouncements.map((announcement) => {
              const initials = announcement.instructorName
                ? announcement.instructorName
                    .split(' ')
                    .map(n => n[0])
                    .join('')
                    .toUpperCase()
                    .slice(0, 2)
                : 'IN';
              
              const formattedDate = announcement.createdAt
                ? new Date(announcement.createdAt).toLocaleDateString('en-US', {
                    year: 'numeric',
                    month: 'short',
                    day: 'numeric'
                  })
                : 'Recently';

              return (
              <article
                key={announcement.id}
                  className="announcement-card"
              >
                <header>
                    <div className="announcement-avatar">{initials}</div>
                  <div className="announcement-meta">
                    <h2 className="announcement-title">{announcement.title}</h2>
                    <div className="announcement-submeta">
                        <span>{announcement.instructorName || 'Instructor'}</span>
                        <span>{announcement.courseName || displayTitle}</span>
                      </div>
                    </div>
                </header>
                  <p className="announcement-preview">{announcement.content}</p>
                <div className="announcement-foot">
                    <span>Posted on: {formattedDate}</span>
                  <span style={{ color: "#9b9b9b" }}>Read only</span>
                </div>
              </article>
              );
            })}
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
