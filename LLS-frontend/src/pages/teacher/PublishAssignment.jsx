// src/pages/teacher/PublishAssignment.jsx
import { useEffect, useState } from "react";
import { API } from "../../lib/api";

export default function PublishAssignment(){
  const [form, setForm] = useState({ title:'', courseId:'', dueDate:'', description:'', rubric:'', mark:'' });
  const [courses, setCourses] = useState([]);
  const [msg, setMsg] = useState('');
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    let mounted = true;
    API.listTeacherCourses()
      .then(list => { if (mounted) setCourses(list || []); })
      .catch(err => setMsg(`Failed to load courses: ${err.message}`));
    return () => { mounted = false; };
  }, []);

  async function submit(e){
    e.preventDefault();
    setMsg('');
    if(!form.title.trim() || !String(form.courseId).trim()) return setMsg('Title and Course are required');
    try {
      setSubmitting(true);
      const res = await API.publishAssignment({
        title: form.title,
        courseId: form.courseId,
        dueDate: form.dueDate, // yyyy-mm-dd -> 在 API 内转换为 LocalDateTime
        description: form.description,
        rubric: form.rubric,
        mark: form.mark,
      });
      setMsg(`Published successfully (ID: ${res.id}, Title: ${res.title})`);
      setForm({ title:'', courseId:'', dueDate:'', description:'', rubric:'', mark:'' });
    } catch (err) {
      setMsg(`Publish failed: ${err.message}`);
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <section>
      <div className="welcome-header"><h2>Publish Assignment</h2><span /></div>

      {/* 自适应：上限 860px，小屏占满 */}
      <form onSubmit={submit} className="card" style={{ width: "min(860px, 100%)", display: "grid", gap: 12, padding: 16 }}>
        <label>Title
          <input value={form.title} onChange={e=>setForm({...form,title:e.target.value})} placeholder="e.g. Week 6 Essay" />
        </label>
        <label>Course
          <select value={form.courseId} onChange={e=>setForm({...form,courseId:e.target.value})}>
            <option value="">Select course…</option>
            {courses.map(c => (
              <option key={c.id} value={c.id}>{c.title} (ID: {c.id})</option>
            ))}
          </select>
        </label>
        <label>Due Date
          <input type="date" value={form.dueDate} onChange={e=>setForm({...form,dueDate:e.target.value})}/>
        </label>
        <label>Description
          <textarea rows="4" value={form.description} onChange={e=>setForm({...form,description:e.target.value})} placeholder="Brief requirements..." />
        </label>
        <label>Rubric (optional)
          <textarea rows="3" value={form.rubric} onChange={e=>setForm({...form,rubric:e.target.value})} placeholder="Criteria…" />
        </label>
        <label>Mark (optional)
          <input type="number" min={0} value={form.mark} onChange={e=>setForm({...form,mark:e.target.value})} placeholder="100" />
        </label>

        <button className="login-button" type="submit" disabled={submitting}>{submitting ? 'Publishing…' : 'Publish'}</button>
        {msg && <div style={{color: msg.startsWith('Publish failed')? '#b00':'#0a7'}}>{msg}</div>}
      </form>
    </section>
  );
}
