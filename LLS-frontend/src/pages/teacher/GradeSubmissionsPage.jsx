// src/pages/teacher/GradeSubmissionsPage.jsx
import { useEffect, useMemo, useState } from "react";
import { API } from "../../lib/api";
import { getToken } from "../../lib/auth";

export default function GradeSubmissionsPage() {
  const [courses, setCourses] = useState([]);
  const [activeCourseId, setActiveCourseId] = useState("");
  const [assignments, setAssignments] = useState([]);
  const [activeAssignmentId, setActiveAssignmentId] = useState("");
  const [keyword, setKeyword] = useState("");
  const [rows, setRows] = useState([]);
  const [selected, setSelected] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);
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
    // 课程改变时，立即清空提交列表和选中项
    setRows([]);
    setSelected(null);
    
    if (!activeCourseId) {
      setAssignments([]);
      setActiveAssignmentId("");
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
          setActiveAssignmentId(String(safe[0].id));
        } else {
          setActiveAssignmentId("");
          // 如果没有作业，确保清空提交列表
          setRows([]);
          setSelected(null);
        }
      })
      .catch((e) => {
        console.error(e);
        setError(e.message || "Failed to load assignments");
        setAssignments([]);
        setActiveAssignmentId("");
        setRows([]);
        setSelected(null);
      })
      .finally(() => {
        if (mounted) setLoadingAssignments(false);
      });
    return () => {
      mounted = false;
    };
  }, [activeCourseId]);

  // 拉取某作业的提交列表
  const fetchSubmissions = async (assignmentId) => {
    if (!assignmentId) return;
    try {
      setLoading(true);
      setError("");
      const list = await API.listSubmissionsByAssignment(Number(assignmentId));
      const mapped = (list || []).map(s => ({
        id: s.submissionId,
        studentId: String(s.studentId),
        studentName: s.studentName,
        submittedAt: toReadableTime(s.submittedAt),
        hasFile: s.hasFile,
        score: s.grade == null ? null : Number(s.grade),
        comment: "",
        fileUrl: null, // 初始化为null，在需要时加载
      }));
      setRows(mapped);
      // 自动加载第一个提交的详情（如果它有文件）
      if (mapped.length > 0 && mapped[0].hasFile) {
        try {
          const detail = await API.getSubmissionDetail(mapped[0].id);
          mapped[0].score = detail?.grade == null ? mapped[0].score : Number(detail.grade);
          mapped[0].comment = detail?.feedback || "";
          mapped[0].fileId = detail?.fileInfo?.fileId || null;
          mapped[0].fileName = detail?.fileInfo?.originalName || null;
          
          // 如果有文件，创建blob URL用于预览
          if (detail?.fileInfo?.fileId) {
            try {
              const token = getToken();
              const response = await fetch(`http://localhost:8080/api/files/download/${detail.fileInfo.fileId}`, {
                headers: {
                  'Authorization': `Bearer ${token}`,
                },
              });
              if (response.ok) {
                const blob = await response.blob();
                const blobUrl = window.URL.createObjectURL(blob);
                mapped[0].fileUrl = blobUrl;
              }
            } catch (e) {
              console.error("Failed to load file for preview:", e);
            }
          }
        } catch (e) {
          console.error("Failed to load first submission detail:", e);
        }
      }
      setRows(mapped);
      setSelected(mapped[0] || null);
    } catch (e) {
      console.error(e);
      setError(e.message || "Failed to load submissions");
      setRows([]);
      setSelected(null);
    } finally {
      setLoading(false);
    }
  };


  useEffect(() => {
    if (!activeAssignmentId) {
      // 如果没有选中的作业，清空提交列表并显示"no submission"
      setRows([]);
      setSelected(null);
      setLoading(false);
      return;
    }
    fetchSubmissions(activeAssignmentId);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [activeAssignmentId]);

  // 清理blob URL，避免内存泄漏
  useEffect(() => {
    return () => {
      rows.forEach(row => {
        if (row?.fileUrl && row.fileUrl.startsWith('blob:')) {
          window.URL.revokeObjectURL(row.fileUrl);
        }
      });
    };
  }, []);

  const filtered = useMemo(() => {
    const key = keyword.trim().toLowerCase();
    return rows.filter(r => {
      if (!key) return true;
      return (
        r.studentName?.toLowerCase().includes(key) ||
        r.studentId?.toLowerCase().includes(key)
      );
    });
  }, [rows, keyword]);

  const onScoreChange = (v) => {
    if (!selected) return;
    const num = v === "" ? "" : Number(v);
    if (num === "" || (Number.isFinite(num) && num >= 0 && num <= 100)) {
      setSelected({ ...selected, score: v === "" ? "" : num });
    }
  };
  const onCommentChange = (v) => selected && setSelected({ ...selected, comment: v });

  // 根据 submissionId 拉取详情，获取文件下载地址等
  const loadDetail = async (row) => {
    try {
      const detail = await API.getSubmissionDetail(row.id);
      const updatedRow = {
        ...row,
        score: detail?.grade == null ? row.score : Number(detail.grade),
        comment: detail?.feedback || row.comment || "",
        fileId: detail?.fileInfo?.fileId || null,
        fileName: detail?.fileInfo?.originalName || null,
        // 为了iframe预览，需要创建blob URL（在需要时创建）
        fileUrl: null,
      };
      
      // 如果有文件，创建blob URL用于预览
      if (detail?.fileInfo?.fileId) {
        try {
          const token = getToken();
          const response = await fetch(`http://localhost:8080/api/files/download/${detail.fileInfo.fileId}`, {
            headers: {
              'Authorization': `Bearer ${token}`,
            },
          });
          if (response.ok) {
            const blob = await response.blob();
            const blobUrl = window.URL.createObjectURL(blob);
            updatedRow.fileUrl = blobUrl;
          }
        } catch (e) {
          console.error("Failed to load file for preview:", e);
        }
      }
      
      // 同时更新rows中的对应项，以便下次使用时不需要重新加载
      setRows(rows.map(r => r.id === row.id ? updatedRow : r));
      setSelected(updatedRow);
    } catch (e) {
      console.error(e);
      alert("Failed to load details: " + (e.message || "Please try again later"));
    }
  };

  // 通过fetch下载文件（带认证）并创建下载链接
  const downloadFileWithAuth = async (fileId, fileName) => {
    try {
      const token = getToken();
      if (!token) {
        alert("Please log in again.");
        return;
      }

      const response = await fetch(`http://localhost:8080/api/files/download/${fileId}`, {
        headers: {
          'Authorization': `Bearer ${token}`,
        },
      });

      if (!response.ok) {
        throw new Error(`Failed to download file: ${response.statusText}`);
      }

      // 获取blob数据
      const blob = await response.blob();
      
      // 创建临时URL并触发下载
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = fileName || 'submission.pdf';
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      window.URL.revokeObjectURL(url);
    } catch (e) {
      console.error(e);
      alert("Failed to download file: " + (e.message || "Please try again later"));
    }
  };

  const openPdf = async (row) => {
    // 如果没有fileUrl但有hasFile，先获取详情
    if (!row?.fileUrl && row?.hasFile) {
      try {
        const detail = await API.getSubmissionDetail(row.id);
        let fileId = detail?.fileInfo?.fileId;
        
        if (fileId) {
          // 更新row的fileId以便下次使用
          const updatedRow = { ...row, fileId };
          setRows(rows.map(r => r.id === row.id ? updatedRow : r));
          if (selected?.id === row.id) {
            setSelected(updatedRow);
          }
          // 下载文件
          await downloadFileWithAuth(fileId, detail?.fileInfo?.originalName || 'submission.pdf');
        } else {
          alert("This submission has no file to preview/download.");
        }
      } catch (e) {
        console.error(e);
        alert("Failed to load file: " + (e.message || "Please try again later"));
      }
      return;
    }
    
    // 如果有fileId，直接下载
    if (row?.fileId) {
      await downloadFileWithAuth(row.fileId, row.fileName || 'submission.pdf');
      return;
    }
    
    // 既没有fileUrl也没有hasFile
    alert("This submission has no file to preview/download.");
  };

  const saveGrade = async () => {
    if (!selected) return;
    if (selected.score === "" || selected.score == null) {
      alert("Please enter a score between 0 and 100.");
      return;
    }
    setSaving(true);
    try {
      await API.gradeSubmission(selected.id, { grade: selected.score, feedback: selected.comment || "" });
      // 保存成功后，重新从数据库获取最新数据，确保显示数据库的所有变化
      await fetchSubmissions(activeAssignmentId);
      alert("Grade saved.");
    } catch (e) {
      console.error(e);
      alert("Save failed: " + (e.message || "please try again"));
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="page-inner" style={{ display: "grid", gap: 16 }}>
      <h2 className="page-title">Grade Submissions</h2>

      <div className="two-col">
        {/* Left: filters + list */}
        <section className="card">
          <div className="card-header">
            <div className="row">
              <div className="col">
                <label className="label">Course</label>
                <select className="input" value={activeCourseId} onChange={(e) => setActiveCourseId(e.target.value)} disabled={loadingCourses}>
                  <option value="">Select course…</option>
                  {courses.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.title} (ID: {c.id})
                    </option>
                  ))}
                </select>
              </div>
              <div className="col">
                <label className="label">Assignment</label>
                <select className="input" value={activeAssignmentId} onChange={(e) => setActiveAssignmentId(e.target.value)} disabled={loadingAssignments || !activeCourseId}>
                  <option value="">Select assignment…</option>
                  {assignments.map((a) => (
                    <option key={a.id} value={a.id}>
                      {a.title} (ID: {a.id})
                    </option>
                  ))}
                </select>
              </div>
              <div className="col">
                <label className="label">Search Student</label>
                <input className="input" placeholder="Name or ID…" value={keyword} onChange={(e) => setKeyword(e.target.value)} />
              </div>
            </div>
            {loadingCourses && <div style={{ marginTop: 8, color: "#6b7280" }}>Loading courses…</div>}
            {loadingAssignments && <div style={{ marginTop: 8, color: "#6b7280" }}>Loading assignments…</div>}
            {loading && <div style={{ marginTop: 8, color: "#6b7280" }}>Loading submissions…</div>}
            {error && <div style={{ marginTop: 8, color: "#b00" }}>Error: {error}</div>}
          </div>

          <div className="table">
            <div className="table-head">
              <div>Student</div>
              <div>Submitted At</div>
              <div style={{ textAlign: "right" }}>Action</div>
            </div>
            <div className="table-body">
              {!activeAssignmentId && activeCourseId && assignments.length === 0 && !loadingAssignments && (
                <div className="empty">No assignments in this course</div>
              )}
              {activeAssignmentId && filtered.length === 0 && !loading && (
                <div className="empty">No submissions</div>
              )}
              {!activeCourseId && (
                <div className="empty">Please select a course</div>
              )}
              {filtered.map(row => (
                <div key={row.id}
                  className={`table-row ${selected?.id === row.id ? "is-active" : ""}`}
                  onClick={() => loadDetail(row)}
                >
                  <div>
                    <div className="primary">{row.studentName}</div>
                    <div className="secondary">{row.studentId}</div>
                  </div>
                  <div>{row.submittedAt}</div>
                  <div style={{ textAlign: "right", display: "flex", justifyContent: "flex-end", gap: 8 }}>
                    <button className="btn ghost" onClick={(e) => { e.stopPropagation(); openPdf(row); }}>Download PDF</button>
                    <button className="btn" onClick={(e) => { e.stopPropagation(); loadDetail(row); }}>Grade</button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </section>

        {/* Right: detail + grading */}
        <section className="card">
          {selected ? (
            <>
              <div className="card-title" style={{ display: "flex", justifyContent: "space-between", gap: 12 }}>
                <div>
                  <div className="primary">{selected.studentName}</div>
                  <div className="secondary">{selected.studentId}</div>
                </div>
                <div style={{ display: "flex", gap: 8 }}>
                  <button className="btn ghost" onClick={() => openPdf(selected)}>Open PDF</button>
                </div>
              </div>

              <div className="pdf-frame">
                {selected.fileUrl ? (
                  <iframe title="PDF Preview" src={selected.fileUrl} />
                ) : (
                  <div className="empty">No file to preview</div>
                )}
              </div>

              <div className="row">
                <div className="col">
                  <label className="label">Score (0–100)</label>
                  <input type="number" min={0} max={100} className="input"
                         value={selected.score === "" ? "" : (selected.score ?? "")}
                         onChange={(e) => onScoreChange(e.target.value)} />
                </div>
                <div className="col">
                  <label className="label">Comment (optional)</label>
                  <input className="input" placeholder="Short feedback…"
                         value={selected.comment || ""} onChange={(e) => onCommentChange(e.target.value)} />
                </div>
              </div>

              <div style={{ display: "flex", justifyContent: "flex-end", gap: 8 }}>
                <button className="btn ghost"
                        onClick={() => setSelected(filtered.find(f => f.id !== selected.id) || selected)}>
                  Next
                </button>
                <button className="btn primary" disabled={saving} onClick={saveGrade}>
                  {saving ? "Saving…" : "Save Grade"}
                </button>
              </div>
            </>
          ) : (
            <div className="empty">Select a submission to start grading</div>
          )}
        </section>
      </div>
    </div>
  );
}

function toReadableTime(isoLike) {
  if (!isoLike) return "";
  try {
    const d = new Date(isoLike);
    const yyyy = d.getFullYear();
    const mm = String(d.getMonth() + 1).padStart(2, '0');
    const dd = String(d.getDate()).padStart(2, '0');
    const hh = String(d.getHours()).padStart(2, '0');
    const mi = String(d.getMinutes()).padStart(2, '0');
    return `${yyyy}-${mm}-${dd} ${hh}:${mi}`;
  } catch {
    return String(isoLike);
  }
}
