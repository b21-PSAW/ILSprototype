// src/pages/teacher/StudentFeedbacks.jsx
import { useEffect, useMemo, useState } from "react";
import { API } from "../../lib/api";

export default function StudentFeedbacks() {
  const [courses, setCourses] = useState([]);
  const [activeCourseId, setActiveCourseId] = useState("all"); // "all" means show feedbacks from all courses
  const [list, setList] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [search, setSearch] = useState("");

  // Fetch course list
  useEffect(() => {
    let mounted = true;
    API.listTeacherCourses()
      .then((arr) => {
        if (!mounted) return;
        const safe = Array.isArray(arr) ? arr : [];
        setCourses(safe);
      })
      .catch((e) => setError(e.message || "Failed to load courses"));
    return () => {
      mounted = false;
    };
  }, []);

  // Fetch feedback list
  const fetchFeedbacks = async (courseId) => {
    try {
      setLoading(true);
      setError("");
      let data;
      if (courseId === "all" || !courseId) {
        // Get all feedbacks
        data = await API.teacherListAllFeedbacks();
      } else {
        // Filter by course
        data = await API.teacherListFeedbacksByCourse(courseId);
      }
      setList(Array.isArray(data) ? data : []);
    } catch (e) {
      console.error(e);
      setError(e.message || "Failed to load feedbacks");
      setList([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchFeedbacks(activeCourseId);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [activeCourseId]);

  // Get course title by courseId
  const getCourseTitle = (courseId) => {
    const course = courses.find((c) => c.id === courseId);
    return course ? course.title : `Course ID: ${courseId}`;
  };

  // Search filter
  const filtered = useMemo(() => {
    const key = search.trim().toLowerCase();
    if (!key) return list;
    return list.filter((f) => {
      const courseTitle = getCourseTitle(f.courseId).toLowerCase();
      return (
        f.title?.toLowerCase().includes(key) ||
        f.content?.toLowerCase().includes(key) ||
        courseTitle.includes(key)
      );
    });
  }, [list, search, courses]);

  // Format date
  const formatDate = (dateString) => {
    if (!dateString) return "";
    try {
      return new Date(dateString).toLocaleString("en-US", {
        year: "numeric",
        month: "2-digit",
        day: "2-digit",
        hour: "2-digit",
        minute: "2-digit",
      });
    } catch (e) {
      return dateString;
    }
  };

  return (
    <div className="page-inner" style={{ display: "grid", gap: 16 }}>
      <h2 className="page-title">Student Feedbacks</h2>

      <section className="card" style={{ display: "grid", gap: 12 }}>
        <div className="row">
          <div className="col">
            <label className="label">Filter by Course</label>
            <select
              className="input"
              value={activeCourseId}
              onChange={(e) => setActiveCourseId(e.target.value)}
            >
              <option value="all">All Courses</option>
              {courses.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.title}
                </option>
              ))}
            </select>
          </div>
          <div className="col">
            <label className="label">Search</label>
            <input
              className="input"
              placeholder="Title/Content/Course name..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>
        </div>

        {loading && <div style={{ color: "#6b7280" }}>Loading feedbacks...</div>}
        {error && <div style={{ color: "#b00" }}>Error: {error}</div>}

        <div className="table">
          <div className="table-head">
            <div>Title</div>
            <div>Course</div>
            <div>Submitted</div>
          </div>
          <div className="table-body">
            {filtered.length === 0 && (
              <div className="empty">No feedbacks</div>
            )}
            {filtered.map((row) => (
              <div key={row.id} className="table-row">
                <div style={{ minWidth: 0 }}>
                  <div className="primary">{row.title || "(No title)"}</div>
                  <div
                    className="secondary"
                    style={{
                      maxWidth: 600,
                      marginTop: 4,
                      whiteSpace: "pre-wrap",
                      wordBreak: "break-word",
                    }}
                  >
                    {row.content || "(No content)"}
                  </div>
                </div>
                <div style={{ minWidth: 150 }}>
                  {getCourseTitle(row.courseId)}
                </div>
                <div style={{ minWidth: 150 }}>
                  {formatDate(row.createdAt)}
                </div>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Statistics */}
      {!loading && list.length > 0 && (
        <section className="card" style={{ padding: 12 }}>
          <div style={{ fontSize: 14, color: "#6b7280" }}>
            Total {list.length} feedback{list.length !== 1 ? "s" : ""}
            {activeCourseId !== "all" &&
              ` from ${getCourseTitle(Number(activeCourseId))}`}
          </div>
        </section>
      )}
    </div>
  );
}

