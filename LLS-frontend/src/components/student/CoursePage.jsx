import React, { useMemo, useState, useEffect } from "react";
import { Link, NavLink, useParams, useNavigate } from "react-router-dom";
import "./CoursePage.css";
import "./DashboardPage_s.css";
import Logo from "../../assets/Logo.png";
import user from "../../assets/user.png";
import courseimg from "../../assets/courseimg.jpg";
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

export const FALLBACK_COURSE = {
  id: "0",
  code: "Course Overview",
  title: "Welcome to Your Course",
  term: "Current Semester",
  announcements: [
    {
      id: "a1",
      title: "No announcements yet",
      preview: "Check back soon for updates from your instructor.",
      postedAt: "Pending",
      postedBy: "Course Staff",
      initials: "CS",
      sections: "All Sections",
      read: true,
    },
  ],
  overview: {
    intro:
      "Use this space to explore the course modules, keep up with assessments, and stay informed about upcoming tutorials.",
    notice:
      "All important announcements will appear at the top of this page. Please review them regularly to keep up to date.",
  },

  assignments: [],
  grading: {
    groups: [],
    footnote: "Weighting details will be published once available.",
  },
};

export const COURSE_LIBRARY = {
  "1": {
    id: "1",
    code: "ELEC5620",
    title: "Model based Software Engineering",
    term: "Semester 2 2025",
    announcements: [
      {
        id: "an1",
        title: "Guest Lecture Today 5pm - Don't Miss Out!",
        preview:
          "We are excited to welcome a guest lecturer from xxx. The session will cover real-world architecture practice insights.",
        postedAt: "22 Jul 2025 · 2:30 PM",
        postedBy: "Sarah Fleming",
        initials: "SF",
        sections: "All Sections",
        read: true,
      },
    ],
    assignments: [
      {
        id: "assignment-1",
        title: "Project Submission (.zip file)",
        dueAt: "2025-11-02T23:59:00+11:00",
        points: 20,
        weight: 35,
        details: `Prepare a production-ready release of your course project.

- Include documentation and deployment instructions.
- Submit as a single PDF containing links to your repository and release notes.`,
        rubric: [
          { criterion: "Release Package & Build", description: "Evidence of reproducible build", points: 8 },
          { criterion: "Documentation", description: "Setup, usage, and troubleshooting", points: 6 },
          { criterion: "Quality Review", description: "Testing, code quality, retrospectives", points: 6 },
        ],
        submission: null,
      },
      {
        id: "assignment-2",
        title: "Final Report Submission",
        dueAt: "2025-11-07T23:59:00+11:00",
        points: 10,
        weight: 20,
        details: `Summarise your semester project outcomes.

- Reflect on architecture decisions.
- Provide evaluation, limitations, and future work.`,
        rubric: [
          { criterion: "Problem Context", description: "Clear articulation of objectives", points: 3 },
          { criterion: "Architecture & Implementation", description: "Analysis of design trade-offs", points: 4 },
          { criterion: "Reflection", description: "Critical insights and lessons learnt", points: 3 },
        ],
        submission: {
          submittedAt: "2025-11-08T01:12:00+11:00",
          score: null,
        },
      },
    ],
  },
};

export default function CoursePage() {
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
  const isCourseUnavailable = !courseLoading && course?._isPlaceholder;
  const [isAccountPanelOpen, setAccountPanelOpen] = useState(false);
  const [isCourseDrawerOpen, setCourseDrawerOpen] = useState(false);
  const [announcements, setAnnouncements] = useState([]);
  const [announcementsLoading, setAnnouncementsLoading] = useState(true);
  const basePath = `/course/${courseId ?? course.id}`;

  // Fetch announcements from backend
  useEffect(() => {
    const fetchAnnouncements = async () => {
      if (!courseId) {
        setAnnouncementsLoading(false);
        return;
      }
      
      try {
        setAnnouncementsLoading(true);
        const data = await API.getAnnouncementsByCourse(courseId);
        // Get only the 3 most recent announcements for home page
        setAnnouncements((data || []).slice(0, 3));
      } catch (err) {
        console.error("Failed to fetch announcements:", err);
        setAnnouncements([]);
      } finally {
        setAnnouncementsLoading(false);
      }
    };

    fetchAnnouncements();
  }, [courseId]);

  const handleLogout = () => {
    navigate("/login");
    setAccountPanelOpen(false);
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
            {courseLoading ? "Loading..." : course.term ?? ""}
          </span>
          <h2 className="course-code">
            {isCourseReady ? course.code : ""}
          </h2>
          <span className="course-name">
            {isCourseReady
              ? displayTitle
              : isCourseUnavailable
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

      <main className="course-main">
        <section className="course-announcements">
          <h1>Recent Announcements</h1>
          {announcementsLoading ? (
            <div style={{ padding: "20px", textAlign: "center", color: "#666" }}>
              Loading announcements...
            </div>
          ) : announcements.length === 0 ? (
            <div style={{ padding: "20px", textAlign: "center", color: "#666" }}>
              No announcements yet
            </div>
          ) : (
            <ul className="announcement-list">
              {announcements.map((item) => (
                <li key={item.id} className="announcement-item">
                  <div>
                    <h3>{item.title}</h3>
                    <p>{item.content?.substring(0, 150)}{item.content?.length > 150 ? '...' : ''}</p>
                  </div>
                  <span>{item.createdAt ? new Date(item.createdAt).toLocaleDateString('en-AU', { 
                    day: '2-digit', 
                    month: 'short', 
                    year: 'numeric',
                    hour: '2-digit',
                    minute: '2-digit'
                  }) : 'Recently'}</span>
                </li>
              ))}
            </ul>
          )}
        </section>

        <section className="course-welcome">
          {courseLoading ? (
            <div style={{ padding: "40px", textAlign: "center", color: "#666" }}>
              Loading course information...
            </div>
          ) : (
            <>
              <div className="course-welcome-header">
                <h2>
                  {courseLoading
                    ? "Loading..."
                    : isCourseReady
                    ? course.code
                    : "Course details unavailable"}
                </h2>
                <span>
                  {isCourseReady ? displayTitle : ""}
                </span>
              </div>
              <div className="course-hero-image">
                <img src={courseimg} alt="Course illustration" />
              </div>
              <div className="welcome-body">
                <h3>
                  {courseLoading
                    ? "Loading course overview..."
                    : isCourseReady
                    ? `Welcome to ${course.code} ${displayTitle}!`
                    : "Course details unavailable."}
                </h3>
                <p>{isCourseReady ? course.overview.intro : ""}</p>
                {isCourseReady && course.instructorName && (
                  <p style={{ marginTop: "10px", fontStyle: "italic", color: "#555" }}>
                    Instructor: {course.instructorName}
                  </p>
                )}
                {isCourseReady && (
                  <>
                    <h4>Notice</h4>
                    <p>{course.overview.notice}</p>
                  </>
                )}
              </div>
            </>
          )}
        </section>
      </main>

      <CourseDrawer
        open={isCourseDrawerOpen}
        onClose={() => setCourseDrawerOpen(false)}
        activeCourseId={course.id}
      />
    </div>
  );
}
