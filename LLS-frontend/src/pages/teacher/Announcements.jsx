import { useEffect, useMemo, useState } from "react";
import { API } from "../../lib/api";

export default function TeacherAnnouncements() {
  const [courses, setCourses] = useState([]);
  const [activeCourseId, setActiveCourseId] = useState("");
  const [list, setList] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const [search, setSearch] = useState("");

  const [form, setForm] = useState({ id: null, title: "", content: "" });
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    let mounted = true;
    API.listTeacherCourses()
      .then((arr) => {
        if (!mounted) return;
        const safe = Array.isArray(arr) ? arr : [];
        setCourses(safe);
        if (safe.length > 0) {
          setActiveCourseId(String(safe[0].id));
        }
      })
      .catch((e) => setError(e.message || "Failed to load courses"));
    return () => {
      mounted = false;
    };
  }, []);

  const fetchByCourse = async (courseId) => {
    if (!courseId) return;
    try {
      setLoading(true);
      setError("");
      const data = await API.teacherListAnnouncementsByCourse(courseId);
      setList(Array.isArray(data) ? data : []);
    } catch (e) {
      console.error(e);
      setError(e.message || "Failed to load announcements");
      setList([]);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    if (!activeCourseId) return;
    fetchByCourse(activeCourseId);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [activeCourseId]);

  const filtered = useMemo(() => {
    const key = search.trim().toLowerCase();
    return list.filter((a) => {
      if (!key) return true;
      return (
        a.title?.toLowerCase().includes(key) ||
        a.content?.toLowerCase().includes(key) ||
        a.courseName?.toLowerCase().includes(key)
      );
    });
  }, [list, search]);

  const onEdit = (row) => {
    setForm({ id: row.id, title: row.title || "", content: row.content || "" });
  };

  const onDelete = async (row) => {
    if (!row?.id) return;
    if (!window.confirm("Are you sure you want to delete this announcement?")) return;
    try {
      await API.teacherDeleteAnnouncement(row.id);
      await fetchByCourse(activeCourseId);
      if (form.id === row.id) setForm({ id: null, title: "", content: "" });
    } catch (e) {
      alert(e.message || "Failed to delete");
    }
  };

  const onSubmit = async (e) => {
    e.preventDefault();
    if (!activeCourseId) return alert("Please select a course first");
    if (!form.title.trim() || !form.content.trim()) return alert("Title and content cannot be empty");
    setSaving(true);
    try {
      if (form.id) {
        await API.teacherUpdateAnnouncement(form.id, { title: form.title, content: form.content });
      } else {
        await API.teacherCreateAnnouncement({ courseId: activeCourseId, title: form.title, content: form.content });
      }
      await fetchByCourse(activeCourseId);
      setForm({ id: null, title: "", content: "" });
    } catch (e) {
      alert(e.message || "Failed to save");
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="page-inner" style={{ display: "grid", gap: 16 }}>
      <h2 className="page-title">Course Announcements</h2>

      <section className="card" style={{ display: "grid", gap: 12 }}>
        <div className="row">
          <div className="col">
            <label className="label">Course</label>
            <select className="input" value={activeCourseId} onChange={(e) => setActiveCourseId(e.target.value)}>
              <option value="">Select course…</option>
              {courses.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.title} (ID: {c.id})
                </option>
              ))}
            </select>
          </div>
          <div className="col">
            <label className="label">Search</label>
            <input className="input" placeholder="Title/Content…" value={search} onChange={(e) => setSearch(e.target.value)} />
          </div>
        </div>

        {loading && <div style={{ color: "#6b7280" }}>Loading announcements…</div>}
        {error && <div style={{ color: "#b00" }}>Error: {error}</div>}

        <div className="table">
          <div className="table-head">
            <div>Title</div>
            <div>Created</div>
            <div style={{ textAlign: "right" }}>Action</div>
          </div>
          <div className="table-body">
            {filtered.length === 0 && <div className="empty">No announcements</div>}
            {filtered.map((row) => (
              <div key={row.id} className="table-row">
                <div>
                  <div className="primary">{row.title}</div>
                  <div className="secondary" style={{ maxWidth: 520, overflow: "hidden", textOverflow: "ellipsis", whiteSpace: "nowrap" }}>{row.content}</div>
                </div>
                <div>{row.createdAt ? new Date(row.createdAt).toLocaleString() : ""}</div>
                <div style={{ textAlign: "right", display: "flex", justifyContent: "flex-end", gap: 8 }}>
                  <button className="btn" onClick={() => onEdit(row)}>Edit</button>
                  <button className="btn ghost" onClick={() => onDelete(row)}>Delete</button>
                </div>
              </div>
            ))}
          </div>
        </div>
      </section>

      <section className="card" style={{ display: "grid", gap: 12 }}>
        <div className="card-title">{form.id ? "Edit Announcement" : "Create Announcement"}</div>
        <form onSubmit={onSubmit} style={{ display: "grid", gap: 12 }}>
          <label className="label">Title
            <input className="input" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} placeholder="Announcement title" />
          </label>
          <label className="label">Content
            <textarea rows="5" className="input" value={form.content} onChange={(e) => setForm({ ...form, content: e.target.value })} placeholder="Write something for your students…" />
          </label>
          <div style={{ display: "flex", justifyContent: "flex-end", gap: 8 }}>
            {form.id && (
              <button type="button" className="btn ghost" onClick={() => setForm({ id: null, title: "", content: "" })}>
                Cancel
              </button>
            )}
            <button className="btn primary" type="submit" disabled={saving}>
              {saving ? "Saving…" : form.id ? "Save" : "Create"}
            </button>
          </div>
        </form>
      </section>
    </div>
  );
}


