// src/components/layout/TeacherLayout.jsx
import { NavLink, Outlet } from "react-router-dom";
import { getUser, logout } from "../../lib/auth";
import "../student/DashboardPage_s.css"; // ✅ 路径已修正
import Logo from "../../assets/Logo.png";
import user from "../../assets/user.png";

/* ✅ 保持你原来的三个图标不变 */
import { AiOutlineDashboard } from "react-icons/ai";
import { LuBookOpenText } from "react-icons/lu";
import { RiBarChart2Line, RiFileList2Line } from "react-icons/ri"; 
import { IoMdNotificationsOutline } from "react-icons/io";
import { MdFeedback } from "react-icons/md";
// ↑ 新增 MdFeedback 作为"反馈页"图标

export default function TeacherLayout() {
  const u = getUser();

  return (
    <div className="dashboard-layout no-right">
      <aside className="sidebar">
        {/* 顶部 Logo */}
        <div
          className="logo"
          style={{
            display: "flex",
            alignItems: "center",
            gap: "15px",
            marginBottom: "28px",
            width: "100%",
          }}
        >
          <img src={Logo} alt="Side Logo" className="sidelogo" />
          <span className="logo-text">ILS</span>
        </div>

        {/* Account 按钮 */}
        <div className="account-section" style={{ marginBottom: "18px" }}>
          <button className="account-button">
            <img src={user} alt="User Avatar" className="sidebar-avatar" />
            Account
          </button>
        </div>

        {/* 菜单 */}
        <nav className="nav-menu" style={{ display: "grid", gap: 8 }}>
          <NavLink end to="/teacher" className="nav-item">
            <AiOutlineDashboard className="nav-icon" />
            Dashboard
          </NavLink>

          <NavLink to="/teacher/publish" className="nav-item">
            <LuBookOpenText className="nav-icon" />
            Publish Assignment
          </NavLink>

          <NavLink to="/teacher/announcements" className="nav-item">
            <IoMdNotificationsOutline className="nav-icon" />
            Announcements
          </NavLink>

          {/* 成绩分析页（保留不变，指向 /teacher/grades） */}
          <NavLink to="/teacher/grades" className="nav-item">
            <RiBarChart2Line className="nav-icon" />
            Class Grades
          </NavLink>

          {/* ➕ 新增：打分页（指向 /teacher/GradeSubmissionsPage） */}
          <NavLink to="/teacher/GradeSubmissionsPage" className="nav-item">
            <RiFileList2Line className="nav-icon" />
            Grade Submissions
          </NavLink>

          {/* ➕ 新增：学生反馈页（指向 /teacher/feedbacks） */}
          <NavLink to="/teacher/feedbacks" className="nav-item">
            <MdFeedback className="nav-icon" />
            Student Feedbacks
          </NavLink>
        </nav>

        {/* 底部登出 */}
        <div style={{ marginTop: "auto", display: "grid", gap: 8 }}>
          <div style={{ color: "#fff" }}>  {u?.username || "Teacher"}</div>
          <button className="login-button" onClick={logout}>
            Logout
          </button>
        </div>
      </aside>

      <main className="main-content">
        <Outlet />
      </main>
    </div>
  );
}
