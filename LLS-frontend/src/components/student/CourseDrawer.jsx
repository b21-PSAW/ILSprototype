import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { API } from "../../lib/api";

export default function CourseDrawer({ open, onClose, activeCourseId }) {
  const [courses, setCourses] = useState([]);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);

  useEffect(() => {
    if (!open) {
      return;
    }

    let ignore = false;
    setIsLoading(true);
    setError(null);

    API.getStudentDashboardSummary()
      .then((data) => {
        if (ignore) return;
        if (Array.isArray(data)) {
          setCourses(data);
        } else if (Array.isArray(data?.courses)) {
          setCourses(data.courses);
        } else {
          setCourses([]);
        }
      })
      .catch((err) => {
        if (!ignore) {
          setError(err.message || "Failed to load courses.");
          setCourses([]);
        }
      })
      .finally(() => {
        if (!ignore) {
          setIsLoading(false);
        }
      });

    return () => {
      ignore = true;
    };
  }, [open]);

  if (!open) {
    return null;
  }

  const handleLinkClick = () => {
    if (typeof onClose === "function") {
      onClose();
    }
  };

  const handleContainerClick = (event) => {
    event.stopPropagation();
  };

  return (
    <div className="course-drawer-overlay" onClick={onClose}>
      <aside className="course-drawer" onClick={handleContainerClick}>
        <div className="course-drawer-header">
          <h2>Courses</h2>
          <button
            type="button"
            className="course-drawer-close"
            onClick={onClose}
            aria-label="Close courses drawer"
          >
            &times;
          </button>
        </div>
        <p className="course-drawer-subtitle">All Courses</p>
        <ul className="course-drawer-list">
          {isLoading ? (
            <li className="course-drawer-status">Loading…</li>
          ) : error ? (
            <li className="course-drawer-status" style={{ color: "#c92a2a" }}>
              {error}
            </li>
          ) : courses.length === 0 ? (
            <li className="course-drawer-status">No courses available.</li>
          ) : (
            courses.map((course) => {
              const isActive =
                activeCourseId != null &&
                Number(activeCourseId) === Number(course.id);
              const linkClass = isActive
                ? "course-drawer-link active"
                : "course-drawer-link";
              return (
                <li key={course.id}>
                  <Link
                    to={`/course/${course.id}`}
                    className={linkClass}
                    onClick={handleLinkClick}
                  >
                    <h3>{course.title ?? course.name ?? `Course ${course.id}`}</h3>
                    <p>{course.instructorName ?? course.instructor ?? "Instructor N/A"}</p>
                  </Link>
                </li>
              );
            })
          )}
        </ul>
      </aside>
    </div>
  );
}
