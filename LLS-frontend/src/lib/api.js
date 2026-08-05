// src/lib/api.js

import { getToken } from './auth';

const BASE_URL = 'http://localhost:8080/api';
const sleep = (ms = 400) => new Promise(r => setTimeout(r, ms));

async function _authedFetch(path, options = {}) {
        const token = getToken();
        if (!token) {
            throw new Error('Authentication token not found.');
        }

    const response = await fetch(`${BASE_URL}${path}`, {
        ...options,
        headers: {
            'Authorization': `Bearer ${token}`,
            // 只有当 body 是 JSON 字符串时才设置 Content-Type
            ...(options.body && typeof options.body === 'string' && { 'Content-Type': 'application/json' }),
            ...options.headers, // 允许覆盖 Content-Type，例如在上传文件时
        },
    });

    if (!response.ok) {
        let errorData;
        try {
            errorData = await response.json();
        } catch (e) {
            // 如果响应体不是 JSON 或为空
            errorData = { error: `API request failed with status ${response.status}: ${response.statusText}` };
        }
        throw new Error(errorData.error || `API request failed with status ${response.status}`);
    }

    // 如果响应状态码是 204 No Content，则不尝试解析 JSON
    if (response.status === 204) {
        return null; // 或者返回一个表示成功的特定对象，如 { success: true }
    }

    return response.json();
}

// _authedFetchFormData 用于需要认证的文件上传 (multipart/form-data)
async function _authedFetchFormData(path, formData, options = {}) {
    const token = getToken();
    if (!token) {
        throw new Error('Authentication token not found. Please log in again.');
    }

    const response = await fetch(`${BASE_URL}${path}`, {
        method: 'POST', // FormData 通常用于 POST
        ...options,
        headers: {
            'Authorization': `Bearer ${token}`,
            // 注意：当使用 FormData 时，浏览器会自动设置正确的 Content-Type (multipart/form-data; boundary=...)
            // 不要手动设置 Content-Type: 'multipart/form-data'，否则可能导致 boundary 缺失
            ...options.headers,
        },
        body: formData, // 直接传递 FormData 对象
    });

    if (!response.ok) {
        let errorData;
        try {
            errorData = await response.json();
        } catch (e) {
            errorData = { error: `API request failed with status ${response.status}: ${response.statusText}` };
        }
        throw new Error(errorData.error || `API request failed with status ${response.status}`);
    }

    if (response.status === 204) {
        return null;
    }

    return response.json();
}


export const API = {

    async getTeacherDashboardSummary() {
        return _authedFetch('/dashboard/teacher-summary');
    },

    async getStudentDashboardSummary() {
        return _authedFetch('/dashboard/student-summary');
    },

    async listStudentCourses() {
        return _authedFetch('/student/student-summary');
    },

    async getStudentAnnouncements() {
        return _authedFetch('/student/announcements');
    },

    async getAssignmentsByCourseGroup(courseId) {
        return _authedFetch(`/student/assignments/by-course-group/${courseId}`);
    },

    async getAssignmentsByCourse(courseId) {
        return _authedFetch(`/student/assignments/by-course/${courseId}`);
    },

    async getAssignmentDetail(assignmentId) {
        return _authedFetch(`/student/assignments/detail/${assignmentId}`); //
    },

    async getCourseDetail(courseId) {
        return _authedFetch(`/student/courses/detail/${courseId}`);
    },

    async submitAssignment(assignmentId, file) {
        const dataTosend = new FormData();
        dataTosend.append('assignmentId', String(assignmentId)); // 后端需要 assignmentId
        dataTosend.append('file', file); // 后端需要 file

        // 使用专门处理 FormData 的 fetch 函数
        return _authedFetchFormData('/student/submissions/upload', dataTosend);
    },

    async listTeacherCourses() {
        return _authedFetch('/assignments/courses');
    },

    async publishAssignment(payload) {
        // 后端需要 LocalDateTime 格式，例如: 2025-10-29T23:59:59
        // 前端若提供日期(yyyy-mm-dd)，这里补全为 23:59:59 作为截止时间
        const { title, courseId, dueDate, description, rubric, mark } = payload;
        const dueDateTime = dueDate && dueDate.length === 10
            ? `${dueDate}T23:59:59`
            : dueDate; // 如果已是完整 ISO 字符串则直接传

        return _authedFetch('/assignments/publish', {
            method: 'POST',
            body: JSON.stringify({
                title,
                courseId: Number(courseId),
                dueDate: dueDateTime,
                description: description || null,
                rubric: rubric || null,
                mark: mark != null && mark !== '' ? Number(mark) : null,
            })
        });
    },

    async classGrades(classId) {
        await sleep();
        // TODO: 改成真实：return _authedFetch(`/classes/${classId}/grades`);
        return [
            { name: 'Alice', score: 86 },
            { name: 'Bob',   score: 73 },
            { name: 'Cara',  score: 92 },
            { name: 'Dan',   score: 64 },
            { name: 'Evan',  score: 78 },
            { name: 'Fay',   score: 55 },
            { name: 'Gina',  score: 88 },
        ];
    },

    // --- Teacher grading ---
    async listSubmissionsByAssignment(assignmentId) {
        return _authedFetch(`/teacher/grading/assignments/${assignmentId}/submissions`);
    },
    async getSubmissionDetail(submissionId) {
        return _authedFetch(`/teacher/grading/submissions/${submissionId}`);
    },
    async gradeSubmission(submissionId, { grade, feedback }) {
        return _authedFetch(`/teacher/grading/submissions/${submissionId}/grade`, {
            method: 'POST',
            body: JSON.stringify({ grade: Number(grade), feedback: feedback || '' })
        });
    },

    // --- Student Announcements ---
    async getAnnouncementsByCourse(courseId) {
        return _authedFetch(`/student/announcements/by-course/${courseId}`);
    },

    async getAllAnnouncements() {
        return _authedFetch('/student/announcements/all');
    },

  // --- Teacher Announcements ---
  async teacherListAnnouncementsByCourse(courseId) {
      return _authedFetch(`/teacher/announcements/by-course/${Number(courseId)}`);
  },
  async teacherCreateAnnouncement({ courseId, title, content }) {
      return _authedFetch('/teacher/announcements', {
          method: 'POST',
          body: JSON.stringify({
              courseId: Number(courseId),
              title,
              content,
          }),
      });
  },
  async teacherUpdateAnnouncement(id, { title, content }) {
      return _authedFetch(`/teacher/announcements/${Number(id)}`, {
          method: 'PUT',
          body: JSON.stringify({ title, content }),
      });
  },
  async teacherDeleteAnnouncement(id) {
      return _authedFetch(`/teacher/announcements/${Number(id)}`, {
          method: 'DELETE',
      });
  },

  // --- Student Feedback ---
  async getMyFeedbacks() {
      return _authedFetch('/student/feedbacks');
  },
  async submitFeedback({ courseId, title, content }) {
      return _authedFetch('/student/feedbacks', {
          method: 'POST',
          body: JSON.stringify({
              courseId: Number(courseId),
              title,
              content,
          }),
      });
  },

    // --- Student Course Marks ---
    async getCourseMarks(courseId) {
        return _authedFetch(`/student/courses/${courseId}/marks`);
    },

    // --- Teacher Grading Additional APIs ---
    async listTeacherCoursesForGrading() {
        return _authedFetch('/teacher/grading/my-courses');
    },
    async listAssignmentsForCourse(courseId) {
        return _authedFetch(`/teacher/grading/courses/${courseId}/assignments`);
    },

    // --- Teacher Feedback ---
    async teacherListAllFeedbacks() {
        return _authedFetch('/teacher/feedbacks/all');
    },
    async teacherListFeedbacksByCourse(courseId) {
        return _authedFetch(`/teacher/feedbacks/by-course/${Number(courseId)}`);
    },
};
