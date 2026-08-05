import React, { useState, useEffect } from "react";
import "./DashboardPage_s.css";
import { API } from "../../lib/api";
import { Link, useNavigate } from "react-router-dom";
import Logo from "../../assets/Logo.png";
import user from "../../assets/user.png";
import { IoMdSearch } from "react-icons/io";
import { AiOutlineDashboard } from "react-icons/ai";
import { LuBookOpenText } from "react-icons/lu";
import { MdOutlineCalendarMonth } from "react-icons/md";
import { HiOutlineInboxArrowDown } from "react-icons/hi2";
import { IoMdHelpCircleOutline } from "react-icons/io";
import { RiProfileLine } from "react-icons/ri";
import { TbSettings } from "react-icons/tb";
import { LuBrain } from "react-icons/lu";
import { MdOutlineQuiz } from "react-icons/md";
import CourseDrawer from "./CourseDrawer.jsx";

// 定义假数据

const quickLinks = [
  { id: 1, title: "Upcoming deadlines", description: "Review items due this week", to: "/calendar" },
  { id: 2, title: "Latest feedback", description: "Read mentor and staff comments", to: "/inbox" },
  { id: 3, title: "Ask AI tutor", description: "Clarify lecture concepts quickly", to: "/ask-ai" },
];

// const todoItems = [
//   { id: 1, title: "Complete Stage One Report", due: "Oct 12" },
//   { id: 2, title: "Complete Stage Two Report", due: "Jul 30" },
//   { id: 5, title: "Revise UML", due: "Oct 5" },
//   { id: 3, title: "Prepare for Exam", due: "Oct 5" },
//   { id: 4, title: "Prepare for Code Submission", due: "Nov 2 " },
// ];


function DashboardPage_s() {
    const [courses, setCourses] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [isAccountPanelOpen, setAccountPanelOpen] = useState(false);
    const [isCourseDrawerOpen, setCourseDrawerOpen] = useState(false);
    const [todoItems, setTodoItems] = useState([]);
    const navigate = useNavigate();
    const today = new Date();
    const options = { year: 'numeric', month: 'long', day: 'numeric' };
    const formattedDate = today.toLocaleDateString('en-US', options);

    const handleLogout = () => {
        // 1. 跳转回登录界面
        navigate('/login');

        // 2. 关闭账户面板
        setAccountPanelOpen(false);
    };

    useEffect(() => {
        const fetchData = async () => {
            try {
                setLoading(true);
                const data = await API.getStudentDashboardSummary();
                if (Array.isArray(data)) {
                    setCourses(data);
                } else if (Array.isArray(data?.courses)) {
                    setCourses(data.courses);
                } else {
                    setCourses([]);
                }
                setError(null);
            } catch (err) {
                setError(err.message);
                setCourses([]);
            } finally {
                setLoading(false);
            }
        };
        fetchData();
    }, []);

    useEffect(() => {
        if (!courses.length) {
            setTodoItems([]);
            return;
        }

        let cancelled = false;

        async function loadTodos() {
            const now = Date.now();
            const items = [];

            for (const course of courses) {
                const rawCourseId = course?.id ?? course?.courseId;
                if (!rawCourseId) continue;
                const numericCourseId = Number(rawCourseId);
                const courseIdForApi = Number.isFinite(numericCourseId) && numericCourseId > 0 ? numericCourseId : rawCourseId;

                try {
                    const assignments = await API.getAssignmentsByCourse(courseIdForApi);
                    if (!Array.isArray(assignments)) continue;

                    assignments.forEach((assignment) => {
                        const dueRaw = assignment.dueDate ?? assignment.dueAt;
                        const submission = assignment.submission ?? assignment.latestSubmission;
                        if (!dueRaw || submission) return;

                        const due = new Date(dueRaw);
                        if (Number.isNaN(due.getTime()) || due.getTime() <= now) return;

                        items.push({
                            id: `${courseIdForApi}-${assignment.id ?? assignment.assignmentId ?? assignment.title}`,
                            title: assignment.title,
                            courseTitle: course.title ?? course.code ?? "My Course",
                            due,
                        });
                    });
                } catch (err) {
                    console.warn("loadTodos failed", err);
                }
            }

            if (!cancelled) {
                items.sort((a, b) => a.due - b.due);
                setTodoItems(items);
            }
        }

        loadTodos();
        return () => {
            cancelled = true;
        };
    }, [courses]);


    if (error) return <div style={{ color: 'red' }}>Error: {error}</div>;



    return (
        // Area 1: Left sidebar
        <div className="dashboard-layout">
            <aside className="sidebar">
                <div className="Logo" style={{display: 'flex', alignItems: 'center', gap: '15px', marginBottom: '40px', width: '100%',}}>
                     <img src={Logo} alt="Side Logo" className="sidelogo" />
                     <span className="logo-text">ILS</span>
                </div>
                <div className="account-section">
                    <button className="account-button" onClick={() => setAccountPanelOpen(!isAccountPanelOpen)}>
                        <img src={user} alt="User Avatar" className="sidebar-avatar" />
                        <span>Account</span>
                    </button>
                </div>
                <nav className="nav-menu">
                    <Link to="/dashboard" className="nav-item active">
                        <AiOutlineDashboard className="nav-icon"/>Dashboard</Link>
                    <button
                        type="button"
                        className="nav-item nav-item-button"
                        onClick={() => setCourseDrawerOpen(true)}
                    >
                        <LuBookOpenText className="nav-icon"/>Courses
                    </button>
                    <Link to="/ask-ai" className="nav-item">
                        <LuBrain className="nav-icon"/>Ask AI tutor</Link>
                    <Link to="/quiz" className="nav-item">
                        <MdOutlineQuiz className="nav-icon"/>Intelligent Quiz</Link>
                    <Link to="/calendar" className="nav-item">
                        <MdOutlineCalendarMonth className="nav-icon"/>Calendar</Link>
                    <Link to="/inbox" className="nav-item">
                        <HiOutlineInboxArrowDown className="nav-icon"/>Feedback</Link>
                    <Link to="/help" className="nav-item">
                        <IoMdHelpCircleOutline className="nav-icon"/>Help</Link>
                </nav>
                {isAccountPanelOpen && (
                    <div className="account-panel">
                        <button
                            className="close-panel-button"
                            onClick={() => setAccountPanelOpen(false)}
                        >
                            &times; {/* 杩欐槸涓€涓?"x" 绗﹀彿 */}
                        </button>
                        <div className="panel-profile">
                            <img src={user} alt="User Avatar" className="panel-avatar" />
                            <h3>User</h3>
                            <button className="logout-button" onClick={handleLogout}>Logout</button>
                        </div>
                        <nav className="panel-nav">
                            <Link to="/profile" className="panel-link">
                                <RiProfileLine className="nav-icon"/>Profile</Link>
                            <Link to="/settings" className="panel-link">
                                <TbSettings className="nav-icon"/>Settings</Link>
                        </nav>

                    </div>
                )}
            </aside>

            {/* 区域2: 主要内容区 */}
            <main className="main-content">
                {/*<header className="main-header">*/}
                {/*    <div className="search-bar">*/}
                {/*        <IoMdSearch className='search-icon'/>*/}
                {/*        <input type="text" placeholder="Search..." />*/}
                {/*    </div>*/}
                {/*</header>*/}
                <section className="dashboard-section">
                    <div className="welcome-header">
                        <h1>Dashboard</h1>
                        <span className="current-date">{formattedDate}</span>
                    </div>
                    <div className="enrolled-courses-card card">
                        <div className="enrolled-courses-header">
                            <h2>Courses</h2>
                        </div>
                        <div className="course-list">
                            {courses.length > 0 ? (
                                courses.map((course) => (
                                <div key={course.id} className="course-list-item">
                                    <div className="course-list-info">
                                        <h3>{course.title}</h3>
                                        <p>{course.instructorName ?? course.instructor ?? "Instructor N/A"}</p>
                                    </div>
                                    <Link to={`/course/${course.id}`} className="course-list-link">
                                        Open course
                                    </Link>
                                </div>
                            ))
                            ) : (
                                <p>No courses enrolled yet.</p>
                            )}
                        </div>
                    </div>
                </section>
            </main>

            {/* 区域3：rightside bar*/}
            <aside className="right-sidebar">
                <div className="todo-list-card card sidebar-card">
                    <h3>To-Do List</h3>
                    <ul>
                        {todoItems.length > 0 ? (
                            todoItems.map((item) => (
                                <li key={item.id}>
                                    <label className="todo-item">
                                        <input type="checkbox" />
                                        <div className="todo-item-content">
                                            <span className="todo-item-title">
                                              <span className="todo-item-name">{item.title}</span>
                                              <span className="todo-item-course">{item.courseTitle}</span>
                                            </span>

                                            <span className="todo-item-meta">
                                            Due: {new Intl.DateTimeFormat("en-AU", {
                                                month: "short",
                                                day: "2-digit",
                                                hour: "2-digit",
                                                minute: "2-digit",
                                                hour12: false,
                                            }).format(item.due)}
                                            </span>

                                        </div>
                                    </label>
                                </li>
                            ))
                        ) : (
                            <li>No upcoming tasks.</li>
                        )}
                    </ul>
                </div>
                <div className="quick-links-card card sidebar-card">
                    <h3>Quick links</h3>
                    <div className="quick-links-list">
                        {quickLinks.map((link) => (
                            <Link key={link.id} to={link.to} className="quick-link-item">
                                <span className="quick-link-title">{link.title}</span>
                                <span className="quick-link-description">{link.description}</span>
                            </Link>
                        ))}
                    </div>
                </div>
            </aside>

            <CourseDrawer
                open={isCourseDrawerOpen}
                onClose={() => setCourseDrawerOpen(false)}
            />
        </div>
    );
}

export default DashboardPage_s;

