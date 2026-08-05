// src/pages/teacher/DataDashboard.jsx
import { useEffect, useMemo, useState } from "react";
import { API } from "../../lib/api";

// 数据来源：教师端根据 assignmentId 拉取提交并统计分布

/* 统计（针对当前选中字段） */
function calcStats(rows) {
  const n = rows.length;
  if (!n) {
    return {
      avg: 0,
      median: 0,
      pass: 0,
      dist: [
        { label: "≥ 90", pct: 0 },
        { label: "80–89", pct: 0 },
        { label: "70–79", pct: 0 },
        { label: "60–69", pct: 0 },
        { label: "＜ 60", pct: 0 },
      ],
      top5: [],
      bottom5: [],
    };
  }
  const scores = rows.map(r => r.score).sort((a,b)=>a-b);
  const avg = scores.reduce((s,v)=>s+v,0) / n;
  const median = n % 2 ? scores[(n-1)/2] : (scores[n/2-1] + scores[n/2]) / 2;
  const pass = rows.filter(r => r.score >= 60).length / n * 100;
  const dist = [
    { label: "≥ 90", min: 90, max: 100 },
    { label: "80–89", min: 80, max: 89 },
    { label: "70–79", min: 70, max: 79 },
    { label: "60–69", min: 60, max: 69 },
    { label: "＜ 60", min: 0,  max: 59 },
  ].map(b => ({
    ...b,
    pct: Math.round(rows.filter(r => r.score >= b.min && r.score <= b.max).length / n * 100)
  }));
  const top5 = [...rows].sort((a,b)=>b.score-a.score).slice(0,5);
  const bottom5 = [...rows].sort((a,b)=>a.score-b.score).slice(0,5);
  return { avg, median, pass, dist, top5, bottom5 };
}

export default function DataDashboard() {
  const [courses, setCourses] = useState([]);
  const [activeCourseId, setActiveCourseId] = useState("");
  const [assignments, setAssignments] = useState([]);
  const [assignmentId, setAssignmentId] = useState("");
  const [data, setData] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [loadingCourses, setLoadingCourses] = useState(false);
  const [loadingAssignments, setLoadingAssignments] = useState(false);

  // 获取课程列表
  useEffect(() => {
    let mounted = true;
    setLoadingCourses(true);
    API.listTeacherCoursesForGrading()
      .then((arr) => {
        if (!mounted) return;
        const safe = Array.isArray(arr) ? arr : [];
        setCourses(safe);
        if (safe.length > 0) {
          setActiveCourseId(String(safe[0].id));
        }
      })
      .catch((e) => {
        console.error(e);
        setError(e.message || "Failed to load courses");
      })
      .finally(() => {
        if (mounted) setLoadingCourses(false);
      });
    return () => {
      mounted = false;
    };
  }, []);

  // 当课程改变时，获取该课程的作业列表
  useEffect(() => {
    if (!activeCourseId) {
      setAssignments([]);
      setAssignmentId("");
      return;
    }
    let mounted = true;
    setLoadingAssignments(true);
    API.listAssignmentsForCourse(Number(activeCourseId))
      .then((arr) => {
        if (!mounted) return;
        const safe = Array.isArray(arr) ? arr : [];
        setAssignments(safe);
        if (safe.length > 0) {
          setAssignmentId(String(safe[0].id));
        } else {
          setAssignmentId("");
        }
      })
      .catch((e) => {
        console.error(e);
        setError(e.message || "Failed to load assignments");
        setAssignments([]);
      })
      .finally(() => {
        if (mounted) setLoadingAssignments(false);
      });
    return () => {
      mounted = false;
    };
  }, [activeCourseId]);

  // 当作业ID改变时，获取提交数据
  useEffect(() => {
    if (!assignmentId) {
      setData([]);
      return;
    }
    let ignore = false;
    setLoading(true);
    setError("");
    API.listSubmissionsByAssignment(Number(assignmentId))
      .then(list => {
        if (ignore) return;
        const mapped = (list || []).map(s => ({
          id: s.submissionId,
          name: s.studentName ?? String(s.studentId),
          score: s.grade == null ? 0 : Number(s.grade),
        }));
        setData(mapped);
      })
      .catch(err => { if (!ignore) setError(err.message || "Failed to load"); })
      .finally(() => { if (!ignore) setLoading(false); });
    return () => { ignore = true; };
  }, [assignmentId]);

  const stats = useMemo(() => calcStats(data), [data]);

  return (
    <section>
      <div className="welcome-header">
        <h2>Class Grades</h2>
        <span />
      </div>

      {/* 筛选栏 */}
      <div
        className="card"
        style={{ padding: 16, marginBottom: 16, display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(200px, 1fr))", gap: 12, alignItems: "center" }}
      >
        <div>
          <label className="label">Course</label>
          <select className="input" value={activeCourseId} onChange={(e) => setActiveCourseId(e.target.value)} disabled={loadingCourses} style={{ width: "100%" }}>
            <option value="">Select course…</option>
            {courses.map((c) => (
              <option key={c.id} value={c.id}>
                {c.title} (ID: {c.id})
              </option>
            ))}
          </select>
        </div>
        <div>
          <label className="label">Assignment</label>
          <select className="input" value={assignmentId} onChange={(e) => setAssignmentId(e.target.value)} disabled={loadingAssignments || !activeCourseId} style={{ width: "100%" }}>
            <option value="">Select assignment…</option>
            {assignments.map((a) => (
              <option key={a.id} value={a.id}>
                {a.title} (ID: {a.id})
              </option>
            ))}
          </select>
        </div>
        <div style={{ display: "flex", flexDirection: "column", gap: 4 }}>
          {loadingCourses && <span style={{ color: "#6b7280", fontSize: 12 }}>Loading courses…</span>}
          {loadingAssignments && <span style={{ color: "#6b7280", fontSize: 12 }}>Loading assignments…</span>}
          {loading && <span style={{ color: "#6b7280", fontSize: 12 }}>Loading data…</span>}
          {error && <span style={{ color: "#b00", fontSize: 12 }}>Error: {error}</span>}
        </div>
      </div>

      {/* ===== A 区：两列并排（左：概览+分布；右：Top/Bottom 上下） ===== */}
      <div
        style={{
          display: "grid",
          gridTemplateColumns: "minmax(0, 2fr) minmax(0, 1fr)", // 左宽右窄
          gap: 16,
          alignItems: "stretch",
          marginBottom: 24   // ⬅️ 加大与下方 Scores 的垂直间距
        }}
      >
        {/* 左列 —— 图二两个框架 */}
        <div style={{ display: "grid", gap: 16, minWidth: 0 }}>
          {/* 概览统计 */}
          <div className="card" style={{ padding: 12 }}>
            <div className="stats-grid">
              <Stat title="Average" value={stats.avg.toFixed(1)} />
              <Stat title="Median"  value={typeof stats.median === "number" ? stats.median.toFixed(1) : stats.median} />
              <Stat title="Pass Rate" value={`${Math.round(stats.pass)}%`} />
            </div>
          </div>

          {/* Score Distribution（自适应高度，移除 height:100%） */}
          <div className="card" style={{ padding: 16 }}>
            <SectionTitle>Score Distribution</SectionTitle>
            <div style={{ display: "grid", gap: 10 }}>
              {stats.dist.map((row, i) => (
                <div key={i} style={{ display: "grid", gridTemplateColumns: "70px 1fr 40px", gap: 8, alignItems: "center" }}>
                  <div style={{ fontSize: 12, color: "#6b7280" }}>{row.label}</div>
                  <div style={{ background: "#eee", height: 10, borderRadius: 999 }}>
                    <div style={{ width: `${row.pct}%`, height: "100%", borderRadius: 999, background: "#111" }} />
                  </div>
                  <div style={{ fontSize: 12, color: "#6b7280", textAlign: "right" }}>{row.pct}%</div>
                </div>
              ))}
            </div>
          </div>
        </div>

        {/* 右列 —— Top5/Bottom5 上下等高 */}
        <div style={{ display: "grid", gap: 16, gridTemplateRows: "1fr 1fr", minWidth: 0 }}>
          <div className="card" style={{ padding: 10, display: "flex", flexDirection: "column" }}>
            <SectionTitle>Top 5</SectionTitle>
            <div style={{ marginTop: 4 }}>
              <RankList rows={stats.top5} />
            </div>
          </div>

          <div className="card" style={{ padding: 10, display: "flex", flexDirection: "column" }}>
            <SectionTitle>Bottom 5</SectionTitle>
            <div style={{ marginTop: 4 }}>
              <RankList rows={stats.bottom5} />
            </div>
          </div>
        </div>
      </div>
      {/* ===== A 区结束 ===== */}

      {/* B 区：Scores 表格 */}
      <div className="card" style={{ padding: 0, marginBottom: 16 }}>
        <div style={{ padding: 16 }}>
          <SectionTitle>Scores</SectionTitle>
        </div>
        <div style={{ maxHeight: "clamp(240px, 50vh, 520px)", overflow: "auto" }}>
          <table style={{ width: "100%", borderCollapse: "collapse" }}>
            <thead>
              <tr style={{ textAlign: "left" }}>
                <Th>ID</Th>
                <Th>Name</Th>
                <Th>Score</Th>
                <Th>Status</Th>
              </tr>
            </thead>
            <tbody>
              {data.map((r) => {
                const score = r.score;
                return (
                  <tr key={r.id} style={{ borderTop: "1px solid #eee" }}>
                    <Td>{String(r.id).padStart(2,"0")}</Td>
                    <Td style={{ whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }}>{r.name}</Td>
                    <Td>{score}</Td>
                    <Td>
                      <span
                        style={{
                          display: "inline-block",
                          padding: "2px 8px",
                          borderRadius: 999,
                          background: score >= 60 ? "#e6f7f0" : "#fdecec",
                          color: score >= 60 ? "#0a7" : "#c33",
                          fontSize: 12
                        }}
                      >
                        {score >= 60 ? "Pass" : "Fail"}
                      </span>
                    </Td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </div>
    </section>
  );
}

/* --- 小组件 --- */
function Stat({ title, value }) {
  return (
    <div className="card" style={{ padding: 16 }}>
      <div style={{ fontSize: 12, color: "#6b7280" }}>{title}</div>
      <div style={{ fontSize: 28, fontWeight: 800, lineHeight: "32px" }}>{value}</div>
    </div>
  );
}
function SectionTitle({ children }) {
  return <div style={{ fontWeight: 700, fontSize: 16, marginBottom: 8 }}>{children}</div>;
}
function Th({ children }) {
  return <th style={{ padding: "10px 16px", fontSize: 12, color: "#6b7280" }}>{children}</th>;
}
function Td({ children, style }) {
  return <td style={{ padding: "10px 16px", ...style }}>{children}</td>;
}

/* 极薄条目：每条高度仅略高于文字（无滚动条） */
function RankList({ rows }) {
  return (
    <ul style={{ listStyle: "none", padding: 0, margin: 0, display: "grid", gap: 6 }}>
      {rows.map((r, idx) => (
        <li
          key={r.id}
          style={{
            padding: "2px 6px",
            border: "1px solid #eee",
            borderRadius: 10,
            background: "#fff",
            boxShadow: "0 1px 2px rgba(0,0,0,.04)",
            display: "grid",
            gridTemplateColumns: "14px 1fr 32px",
            alignItems: "center",
            gap: 6,
            lineHeight: 1.2
          }}
        >
          <div
            style={{
              width: 14,
              height: 14,
              borderRadius: 4,
              fontSize: 10,
              lineHeight: "14px",
              textAlign: "center",
              fontWeight: 700,
              background: "#f3f4f6",
              color: "#111"
            }}
          >
            {idx + 1}
          </div>

          <div
            style={{
              minWidth: 0,
              overflow: "hidden",
              textOverflow: "ellipsis",
              whiteSpace: "nowrap",
              fontSize: 12
            }}
          >
            {r.name}
          </div>

          <div style={{ textAlign: "right", fontWeight: 600, fontSize: 12 }}>
            {r.score}
          </div>
        </li>
      ))}
    </ul>
  );
}
