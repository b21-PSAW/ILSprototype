// src/pages/teacher/Dashboard.jsx
import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { API } from "../../lib/api";

export default function TeacherDashboard() {
    const [summary, setSummary] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [recentAssignments, setRecentAssignments] = useState([]);
    const [snapshot, setSnapshot] = useState([
        { label: "≥ 90", value: 0 },
        { label: "80–89", value: 0 },
        { label: "70–79", value: 0 },
        { label: "60–69", value: 0 },
        { label: "< 60",  value: 0 },
    ]);

    // 获取最近作业列表
    const fetchRecentAssignments = async () => {
        try {
            // 获取所有课程
            const courses = await API.listTeacherCourses();
            if (!courses || courses.length === 0) {
                setRecentAssignments([]);
                return;
            }

            // 获取所有课程的作业
            const allAssignments = [];
            for (const course of courses) {
                try {
                    const assignments = await API.listAssignmentsForCourse(course.id);
                    if (assignments && assignments.length > 0) {
                        // 为每个作业添加课程信息
                        const assignmentsWithCourse = assignments.map(a => ({
                            ...a,
                            courseId: course.id,
                            courseTitle: course.title,
                        }));
                        allAssignments.push(...assignmentsWithCourse);
                    }
                } catch (err) {
                    console.error(`Failed to fetch assignments for course ${course.id}:`, err);
                }
            }

            // 按ID排序取最近的（假设ID越大越新），最多显示3个
            const sorted = allAssignments
                .sort((a, b) => (b.id || 0) - (a.id || 0))
                .slice(0, 3);

            setRecentAssignments(sorted);
        } catch (err) {
            console.error("Failed to fetch recent assignments:", err);
            setRecentAssignments([]);
        }
    };

    // 获取Performance Snapshot数据（基于最近一个已评分的作业）
    const fetchSnapshot = async () => {
        try {
            const courses = await API.listTeacherCourses();
            if (!courses || courses.length === 0) {
                return;
            }

            // 获取所有作业的提交数据
            let allSubmissions = [];
            for (const course of courses) {
                try {
                    const assignments = await API.listAssignmentsForCourse(course.id);
                    for (const assignment of assignments) {
                        try {
                            const submissions = await API.listSubmissionsByAssignment(assignment.id);
                            if (submissions && submissions.length > 0) {
                                // 只包含已评分的提交（grade不为null）
                                const graded = submissions
                                    .filter(s => s.grade != null)
                                    .map(s => ({ ...s, assignmentId: assignment.id }));
                                allSubmissions.push(...graded);
                            }
                        } catch (err) {
                            // 忽略获取失败的情况
                        }
                    }
                } catch (err) {
                    // 忽略获取失败的情况
                }
            }

            if (allSubmissions.length === 0) {
                return;
            }

            // 计算成绩分布
            const total = allSubmissions.length;
            const dist = [
                { label: "≥ 90", min: 90, max: 100 },
                { label: "80–89", min: 80, max: 89 },
                { label: "70–79", min: 70, max: 79 },
                { label: "60–69", min: 60, max: 69 },
                { label: "< 60", min: 0, max: 59 },
            ].map(b => ({
                label: b.label,
                value: Math.round(allSubmissions.filter(s => {
                    const score = Number(s.grade || 0);
                    return score >= b.min && score <= b.max;
                }).length / total * 100)
            }));

            setSnapshot(dist);
        } catch (err) {
            console.error("Failed to fetch snapshot:", err);
        }
    };

    // Refresh function to reload all data
    const refreshAllData = async () => {
        try {
            setLoading(true);
            // Fetch summary data
            const summaryData = await API.getTeacherDashboardSummary();
            setSummary(summaryData);
            setError(null);
            
            // Fetch recent assignments and snapshot in parallel
            await Promise.all([
                fetchRecentAssignments(),
                fetchSnapshot()
            ]);
        } catch (err) {
            setError(err.message);
            console.error("Failed to fetch dashboard data:", err);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        refreshAllData();
        // Set up auto-refresh every 30 seconds to keep data current
        const intervalId = setInterval(() => {
            refreshAllData();
        }, 30000);
        return () => clearInterval(intervalId);
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, []);

    if (loading) {
        return <div>Loading dashboard...</div>;
    }
    if (error) {
        return <div style={{ color: 'red' }}>Error: {error}</div>;
    }
    if (!summary) {
        return <div>No summary data available.</div>;
    }
    return (
        <section>
            <div className="welcome-header" style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                <h2>Teacher Dashboard</h2>
                <button 
                    onClick={refreshAllData} 
                    disabled={loading}
                    style={{ 
                        padding: "8px 16px", 
                        background: "#111", 
                        color: "#fff", 
                        border: "none", 
                        borderRadius: "6px", 
                        cursor: loading ? "not-allowed" : "pointer",
                        fontSize: 14
                    }}
                >
                    {loading ? "Refreshing..." : "Refresh"}
                </button>
            </div>

            {/* 统计卡：固定列数，缩放但不乱排 */}
            <div className="card" style={{ padding: 12, marginBottom: 16 }}>
                <div className="stats-grid">
                    <Stat title="Courses" value={summary.courses} />
                    <Stat title="Students" value={summary.students} />
                    <Stat title="To Grade" value={summary.toGrade} />
                </div>
            </div>

            {/* 两列：左（最近作业+快捷）/ 右（快照）—— 这里只保留两个子元素！ */}
            <div className="two-col">
                {/* 左列 */}
                <div style={{ display: "grid", gap: 16, minWidth: 0 }}>
                    <div className="card" style={{ padding: 16 }}>
                        <SectionTitle>Recent Assignments</SectionTitle>
                        <ul style={{ listStyle: "none", padding: 0, margin: 0, display: "grid", gap: 8 }}>
                            {recentAssignments.length === 0 ? (
                                <li className="card" style={{ padding: 12 }}>
                                    <div style={{ fontSize: 14, color: "#6b7280" }}>No recent assignments</div>
                                </li>
                            ) : (
                                recentAssignments.map((a) => (
                                    <li key={a.id} className="card" style={{ padding: 12, display: "grid", gridTemplateColumns: "1fr auto", gap: 8, alignItems: "center" }}>
                                        <div style={{ minWidth: 0 }}>
                                            <div style={{ fontWeight: 600, overflow: "hidden", textOverflow: "ellipsis", whiteSpace: "nowrap" }}>{a.title}</div>
                                            <div style={{ fontSize: 12, color: "#6b7280" }}>{a.courseTitle ? `Course: ${a.courseTitle}` : `ID: ${a.id}`}</div>
                                        </div>
                                        <Link to="/teacher/grades" style={{ fontSize: 14, textDecoration: "none" }}>View →</Link>
                                    </li>
                                ))
                            )}
                        </ul>
                    </div>

                    <div className="card" style={{ padding: 16, minWidth: 0 }}>
                        <SectionTitle>Quick Actions</SectionTitle>
                        <div style={{ display: "flex", gap: 12, flexWrap: "wrap" }}>
                            <Link className="login-button" to="/teacher/publish" style={btnLike()}>Publish Assignment</Link>
                            <Link className="login-button" to="/teacher/grades"  style={btnLike()}>Class Grades</Link>
                        </div>
                    </div>
                </div>

                {/* 右列 */}
                <div className="card" style={{ padding: 16, minWidth: 0 }}>
                    <SectionTitle>Performance Snapshot</SectionTitle>
                    <div style={{ display: "grid", gap: 10, marginTop: 6 }}>
                        {snapshot.map((row, i) => (
                            <div key={i} style={{ display: "grid", gridTemplateColumns: "60px 1fr 40px", gap: 8, alignItems: "center" }}>
                                <div style={{ fontSize: 12, color: "#6b7280" }}>{row.label}</div>
                                <div style={{ background: "#eee", height: 10, borderRadius: 999 }}>
                                    <div style={{ width: `${row.value}%`, height: "100%", borderRadius: 999, background: "#111" }} />
                                </div>
                                <div style={{ fontSize: 12, color: "#6b7280", textAlign: "right" }}>{row.value}%</div>
                            </div>
                        ))}
                    </div>
                    <div style={{ marginTop: 10, fontSize: 12, color: "#6b7280" }}>* Performance data from all graded submissions</div>
                </div>
            </div>
        </section>
    );
}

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
function btnLike() {
    return { display: "inline-grid", placeItems: "center", height: 40, padding: "0 16px", borderRadius: 10, textDecoration: "none", color: "#fff", background: "#111" };
}