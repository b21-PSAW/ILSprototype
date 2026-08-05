import React, { useMemo, useState,useEffect } from "react";
import { Link, useNavigate } from "react-router-dom";
import "./DashboardPage_s.css";
import "./CalendarPage.css";
import Logo from "../../assets/Logo.png";
import user from "../../assets/user.png";
import { AiOutlineDashboard } from "react-icons/ai";
import { LuBookOpenText, LuBrain } from "react-icons/lu";
import {MdOutlineCalendarMonth, MdOutlineQuiz} from "react-icons/md";
import { HiOutlineInboxArrowDown } from "react-icons/hi2";
import {IoMdHelpCircleOutline} from "react-icons/io";
import { RiProfileLine } from "react-icons/ri";
import { TbSettings } from "react-icons/tb";
import CourseDrawer from "./CourseDrawer.jsx";
import {API} from "../../lib/api";

const WEEK_DAYS = ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"];


function formatISO(year, monthIndex, day) {
  const mm = `${monthIndex + 1}`.padStart(2, "0");
  const dd = `${day}`.padStart(2, "0");
  return `${year}-${mm}-${dd}`;
}

function groupEventsByDate(list) {
  return list.reduce((acc, event) => {
    if (!acc[event.date]) {
      acc[event.date] = [];
    }
    acc[event.date].push(event);
    return acc;
  }, {});
}

function buildCalendarGrid(baseDate, eventsByDate) {
  const year = baseDate.getFullYear();
  const monthIndex = baseDate.getMonth();
  const firstOfMonth = new Date(year, monthIndex, 1);
  const firstDayIndex = (firstOfMonth.getDay() + 6) % 7; // Monday as first day
  const totalDaysInMonth = new Date(year, monthIndex + 1, 0).getDate();
  const totalDaysInPrevMonth = new Date(year, monthIndex, 0).getDate();

  const cells = [];
  const totalCells = 42; // 6 rows * 7 days

  for (let slot = 0; slot < totalCells; slot += 1) {
    let displayDay = slot - firstDayIndex + 1;
    let cellYear = year;
    let cellMonthIndex = monthIndex;
    let relation = "current";

    if (displayDay < 1) {
      relation = "previous";
      cellMonthIndex = monthIndex - 1;
      if (cellMonthIndex < 0) {
        cellMonthIndex = 11;
        cellYear -= 1;
      }
      displayDay = totalDaysInPrevMonth + displayDay;
    } else if (displayDay > totalDaysInMonth) {
      relation = "next";
      cellMonthIndex = monthIndex + 1;
      if (cellMonthIndex > 11) {
        cellMonthIndex = 0;
        cellYear += 1;
      }
      displayDay -= totalDaysInMonth;
    }

    const iso = formatISO(cellYear, cellMonthIndex, displayDay);
    cells.push({
      key: `${iso}-${slot}`,
      day: displayDay,
      relation,
      events: eventsByDate[iso] ?? [],
    });
  }

  return cells;
}

function formatMonthLabel(date) {
  return date.toLocaleString("en-AU", {
    month: "long",
    year: "numeric",
  });
}

function formatDueLabel(event) {
  const [year, month, day] = event.date.split("-").map(Number);
  const eventDate = new Date(year, month - 1, day);
  const dayLabel = eventDate.toLocaleDateString("en-AU", {
    month: "short",
    day: "numeric",
  });
  return event.time ? `${dayLabel} · ${event.time}` : dayLabel;
}

export default function CalendarPage() {
  const navigate = useNavigate();
  const [isAccountPanelOpen, setAccountPanelOpen] = useState(false);
  const [isCourseDrawerOpen, setCourseDrawerOpen] = useState(false);
  const [currentMonth, setCurrentMonth] = useState(() => new Date(2025, 9, 1));

  const [events, setEvents] = useState([]);
  const [isLoading, setIsLoading] = useState(true);

    useEffect(() => {
        let cancelled = false;

        async function loadEvents() {
            setIsLoading(true);
            const now = Date.now();
            const collected = [];

            try {
                const courseListRaw = await API.listStudentCourses();
                const courseList = Array.isArray(courseListRaw?.courses)
                    ? courseListRaw.courses
                    : Array.isArray(courseListRaw)
                        ? courseListRaw
                        : [];

                for (const course of courseList) {
                    const rawCourseId = course?.id ?? course?.courseId;
                    if (!rawCourseId) continue;
                    const numericCourseId = Number(rawCourseId);
                    const courseIdForApi = Number.isFinite(numericCourseId) && numericCourseId > 0 ? numericCourseId : rawCourseId;

                    let assignments = [];
                    try {
                        assignments = await API.getAssignmentsByCourse(courseIdForApi);
                    } catch (err) {
                        console.warn("getAssignmentsByCourse failed", courseIdForApi, err);
                        continue;
                    }

                    (assignments || []).forEach((assignment) => {
                        const dueRaw = assignment.dueDate ?? assignment.dueAt;
                        const submission = assignment.submission ?? assignment.latestSubmission;
                        if (!dueRaw || submission) return;

                        const due = new Date(dueRaw);
                        if (Number.isNaN(due.getTime()) || due.getTime() <= now) return;

                        const isoDate = due.toISOString().slice(0, 10);
                        collected.push({
                            id: `${courseIdForApi}-${assignment.id ?? assignment.assignmentId ?? assignment.title}`,
                            date: isoDate,
                            title: assignment.title,
                            time: due.toISOString().slice(11, 16),
                            type: "deadline",
                            detail: course.title ?? course.code ?? "Course",
                        });
                    });
                }
            } catch (err) {
                console.error("loadEvents error", err);
            }

            if (!cancelled) {
                collected.sort((a, b) => new Date(a.date) - new Date(b.date));
                setEvents(collected);
                setIsLoading(false);
            }
        }

        loadEvents();
        return () => {
            cancelled = true;
        };
    }, []);


    const eventsByDate = useMemo(() => groupEventsByDate(events), [events]);

  const calendarCells = useMemo(
    () => buildCalendarGrid(currentMonth, eventsByDate),
    [currentMonth, eventsByDate]
  );

  const monthLabel = useMemo(
    () => formatMonthLabel(currentMonth),
    [currentMonth]
  );

  const upcomingEvents = useMemo(() => {
    return events
      .filter((event) => {
        const eventDate = new Date(event.date);
        return (
          eventDate.getFullYear() === currentMonth.getFullYear() &&
          eventDate.getMonth() === currentMonth.getMonth()
        );
      })
      .sort((a, b) => a.date.localeCompare(b.date));
  }, [currentMonth, events]);

  const handleLogout = () => {
    navigate("/login");
    setAccountPanelOpen(false);
  };

  const goPrevMonth = () => {
    setCurrentMonth((prev) => new Date(prev.getFullYear(), prev.getMonth() - 1, 1));
  };

  const goNextMonth = () => {
    setCurrentMonth((prev) => new Date(prev.getFullYear(), prev.getMonth() + 1, 1));
  };





  return (
    <div className="dashboard-layout calendar-layout">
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
          <Link to="/calendar" className="nav-item active">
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

      <main className="calendar-main">
        <header className="calendar-header">
          <div>
            <h1>Calendar</h1>
            <span>Keep track of deadlines and key course activities.</span>
          </div>
          <div className="calendar-month-indicator">
            <button
              type="button"
              aria-label="Previous month"
              onClick={goPrevMonth}
            >
              &lt;
            </button>
            <span>{monthLabel}</span>
            <button
              type="button"
              aria-label="Next month"
              onClick={goNextMonth}
            >
              &gt;
            </button>
          </div>
        </header>

        <section className="calendar-shell">
          <div className="calendar-grid-card">
            <div className="calendar-grid-head">
              {WEEK_DAYS.map((label) => (
                <div key={label} className="calendar-weekday">
                  {label}
                </div>
              ))}
            </div>
            <div className="calendar-grid-body">
              {calendarCells.map((cell) => {
                const isMuted = cell.relation !== "current";
                const hasEvents = cell.events.length > 0;
                return (
                  <div
                    key={cell.key}
                    className={`calendar-cell ${isMuted ? "muted" : ""} ${
                      hasEvents ? "has-events" : ""
                    }`}
                  >
                    <span className="calendar-cell-day">{cell.day}</span>
                    {hasEvents && (
                      <ul className="calendar-cell-events">
                        {cell.events.map((event) => (
                          <li key={event.id} className={event.type}>
                            <span className={`calendar-dot ${event.type}`} />
                            {event.title}
                          </li>
                        ))}
                      </ul>
                    )}
                  </div>
                );
              })}
            </div>
          </div>

          <aside className="calendar-side-panel">
            <div className="calendar-upcoming-card">
              <h2>Upcoming</h2>
              {upcomingEvents.length === 0 ? (
                <div className="calendar-upcoming-empty">
                  No events scheduled for this month.
                </div>
              ) : (
                <div className="calendar-upcoming-list">
                  {upcomingEvents.map((item) => (
                    <article key={item.id} className="calendar-upcoming-item">
                      <header>
                        <div className="calendar-upcoming-title">
                          <span className={`calendar-dot ${item.type}`} />
                          <h3>{item.title}</h3>
                        </div>
                        <time>{formatDueLabel(item)}</time>
                      </header>
                      <p>{item.detail}</p>
                    </article>
                  ))}
                </div>
              )}
            </div>

            <div className="calendar-legend-card">
              <h2>Events</h2>
              <ul>
                <li>
                  <span className="legend-dot deadline" />
                  Due date
                </li>
                <li>
                  <span className="legend-dot workshop" />
                  Workshop / guest session
                </li>
                <li>
                  <span className="legend-dot reminder" />
                  Reminder
                </li>
              </ul>
            </div>
          </aside>
        </section>
      </main>

      <CourseDrawer
        open={isCourseDrawerOpen}
        onClose={() => setCourseDrawerOpen(false)}
      />
    </div>
  );
}
