import React, { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import "./DashboardPage_s.css";
import "./HelpPage.css";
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

const FAQ_SECTIONS = [
  {
    id: "faq-1",
    title: "Assessments & grading",
    items: [
      {
        question: "Where can I see assessment due dates?",
        answer:
          "Visit the Calendar or Assignments pages for a timeline of due dates. Use the course homepage for rubric details.",
      },
      {
        question: "How are late submissions handled?",
        answer:
          "Unless otherwise stated, late submissions attract a 5% deduction per day (including weekends). Contact your tutor early if you anticipate issues.",
      },
    ],
  },
  {
    id: "faq-2",
    title: "Course resources",
    items: [
      {
        question: "Where can I find lecture recordings?",
        answer:
          "Recordings are uploaded within 24 hours under Modules > Weekly Learning Materials. Reach out to staff if a recording is missing.",
      },
      {
        question: "Are slides downloadable?",
        answer:
          "Yes. Slide decks are provided as PDFs in each module section. Some sessions also include annotated versions and transcripts.",
      },
    ],
  },
  {
    id: "faq-3",
    title: "Support",
    items: [
      {
        question: "Who do I contact for technical issues?",
        answer:
          "Raise a ticket via the IT helpdesk or email support@campus.edu with detailed reproduction steps and screenshots where possible.",
      },
      {
        question: "How do I book time with a mentor?",
        answer:
          "Use the mentor booking form linked on the course home page. Sessions are available weekly; bookings close 24 hours in advance.",
      },
    ],
  },
];

const CONTACT_CARDS = [
  {
    id: "contact-course",
    title: "Course team email",
    detail: "Send course-specific queries to course.team@campus.edu",
    actionLabel: "Copy address",
  },
  {
    id: "contact-it",
    title: "IT service desk",
    detail: "Call +61 2 9999 1234 (08:00–18:00) or submit a support ticket online.",
    actionLabel: "Go to portal",
  },
  {
    id: "contact-welfare",
    title: "Student wellbeing",
    detail: "Confidential counselling available via wellbeing@campus.edu",
    actionLabel: "View resources",
  },
];

export default function HelpPage() {
  const navigate = useNavigate();
  const [isAccountPanelOpen, setAccountPanelOpen] = useState(false);
  const [isCourseDrawerOpen, setCourseDrawerOpen] = useState(false);

  const handleLogout = () => {
    navigate("/login");
    setAccountPanelOpen(false);
  };

  return (
    <div className="dashboard-layout help-layout">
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
          <Link to="/inbox" className="nav-item">
            <HiOutlineInboxArrowDown className="nav-icon" />
            Feedback
          </Link>
          <Link to="/help" className="nav-item active">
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

      <main className="help-main">
        <header className="help-header">
          <div>
            <h1>Help & Support</h1>
            <span>Find quick answers and connect with the right team.</span>
          </div>
          <button type="button" className="help-contact" disabled>
            Contact support
          </button>
        </header>

        <section className="help-shell">
          <section className="help-faq">
            {FAQ_SECTIONS.map((section) => (
              <article key={section.id} className="help-faq-card">
                <h2>{section.title}</h2>
                <div className="help-faq-items">
                  {section.items.map((item, index) => (
                    <details key={`${section.id}-${index}`}>
                      <summary>{item.question}</summary>
                      <p>{item.answer}</p>
                    </details>
                  ))}
                </div>
              </article>
            ))}
          </section>

          <aside className="help-side">
            <div className="help-search-card">
              <h2>Search guides</h2>
              <div className="help-search-field">
                <input type="search" placeholder="Find tutorials or policies..." />
                <button type="button" disabled>
                  Search
                </button>
              </div>
              <p className="help-search-note">
                Tip: Use keywords like “assessment rubric” or “studio attendance”.
              </p>
            </div>

            <div className="help-contact-cards">
              {CONTACT_CARDS.map((card) => (
                <article key={card.id} className="help-contact-card">
                  <header>
                    <h3>{card.title}</h3>
                  </header>
                  <p>{card.detail}</p>
                  <button type="button" disabled>
                    {card.actionLabel}
                  </button>
                </article>
              ))}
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
