// src/App.jsx  —— 覆盖此文件
import './App.css';
import { Routes, Route, Navigate } from 'react-router-dom';
import bookImage from './assets/book-illustration.jpg';
import LoginPage from './components/LoginPage';
import RegisterPage from './components/RegisterPage';
import DashboardPage_s from "./components/student/DashboardPage_s.jsx";
import CoursePage from "./components/student/CoursePage.jsx";
import CourseModules from "./components/student/CourseModules.jsx";
import CourseAnnouncements from "./components/student/CourseAnnouncements.jsx";
import CourseAssignments from "./components/student/CourseAssignments.jsx";
import CourseAssignmentDetail from "./components/student/CourseAssignmentDetail.jsx";
import CourseMarks from "./components/student/CourseMarks.jsx";
import AskAiTutor from "./components/student/AskAiTutor.jsx";
import QuizGenerator from "./components/student/QuizGenerator.jsx";
import CalendarPage from "./components/student/CalendarPage.jsx";
import InboxPage from "./components/student/InboxPage.jsx";
import HelpPage from "./components/student/HelpPage.jsx";

// 教师端
import TeacherLayout from './components/layout/TeacherLayout.jsx';
import PublishAssignment from './pages/teacher/PublishAssignment.jsx';
import TeacherDashboard from "./pages/teacher/Dashboard.jsx";
import GradesChart from './pages/teacher/GradesChart.jsx';

// ✅ 新增导入：成绩发布/打分界面（英文、可用 mock）
import GradeSubmissionsPage from './pages/teacher/GradeSubmissionsPage.jsx';
import TeacherAnnouncements from './pages/teacher/Announcements.jsx';
import StudentFeedbacks from './pages/teacher/StudentFeedbacks.jsx';

import { isAuthed, getUser } from './lib/auth.js';

const Private = ({children}) => isAuthed() ? children : <Navigate to="/login" replace />;
const Role = ({children, allow}) => (allow.includes(getUser()?.role) ? children : <Navigate to="/login" replace />);

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={
        <div className="auth-layout">
          <div className="form-container"><LoginPage /></div>
          <div className="decorative-panel"><img src={bookImage} alt="Book Illustration" /></div>
        </div>
      }/>

      <Route path="/register" element={
        <div className="auth-layout">
          <div className="form-container"><RegisterPage /></div>
          <div className="decorative-panel"><img src={bookImage} alt="Book Illustration" /></div>
        </div>
      }/>

      {/* 学生端受保护路由（保持不变） */}
      <Route path="/dashboard" element={
        <Private>
          <Role allow={['STUDENT', 'TEACHER']}>
            <DashboardPage_s />
          </Role>
        </Private>
      } />
      <Route path="/course/:courseId" element={
        <Private>
          <Role allow={['STUDENT', 'TEACHER']}><CoursePage /></Role>
        </Private>
      } />
      <Route path="/course/:courseId/modules" element={
        <Private>
          <Role allow={['STUDENT', 'TEACHER']}><CourseModules /></Role>
        </Private>
      } />
      <Route path="/course/:courseId/announcements" element={
        <Private>
          <Role allow={['STUDENT', 'TEACHER']}><CourseAnnouncements /></Role>
        </Private>
      } />
      <Route path="/course/:courseId/assignments" element={
        <Private>
          <Role allow={['STUDENT', 'TEACHER']}><CourseAssignments /></Role>
        </Private>
      } />
      <Route path="/course/:courseId/assignments/:assignmentId" element={
        <Private>
          <Role allow={['STUDENT', 'TEACHER']}><CourseAssignmentDetail /></Role>
        </Private>
      } />
      <Route path="/course/:courseId/marks" element={
        <Private>
          <Role allow={['STUDENT', 'TEACHER']}><CourseMarks /></Role>
        </Private>
      } />
      <Route path="/ask-ai" element={
        <Private>
          <Role allow={['STUDENT', 'TEACHER']}><AskAiTutor /></Role>
        </Private>
      } />
      <Route path="/quiz" element={
        <Private>
          <Role allow={['STUDENT', 'TEACHER']}><QuizGenerator /></Role>
        </Private>
      } />
      <Route path="/calendar" element={
        <Private>
          <Role allow={['STUDENT', 'TEACHER']}><CalendarPage /></Role>
        </Private>
      } />
      <Route path="/inbox" element={
        <Private>
          <Role allow={['STUDENT', 'TEACHER']}><InboxPage /></Role>
        </Private>
      } />
      <Route path="/help" element={
        <Private>
          <Role allow={['STUDENT', 'TEACHER']}><HelpPage /></Role>
        </Private>
      } />

      {/* ✅ 教师端受保护嵌套路由 */}
      <Route path="/teacher" element={
        <Private>
          <Role allow={['TEACHER']}><TeacherLayout /></Role>
        </Private>
      }>
        <Route index element={<TeacherDashboard />} />
        <Route path="publish" element={<PublishAssignment />} />
        <Route path="announcements" element={<TeacherAnnouncements />} />
        <Route path="grades" element={<GradesChart />} />
        {/* ➕ 新增：成绩发布/打分页 */}
        <Route path="GradeSubmissionsPage" element={<GradeSubmissionsPage />} />
        {/* （可选）更好记的小写别名 */}
        <Route path="grade" element={<GradeSubmissionsPage />} />
        {/* ➕ 新增：学生反馈页 */}
        <Route path="feedbacks" element={<StudentFeedbacks />} />
      </Route>

      <Route path="/" element={<Navigate to="/login" />} />
    </Routes>
  );
}
