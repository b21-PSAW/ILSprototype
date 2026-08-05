import axios from "axios";
import React, { useEffect, useMemo, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import "./DashboardPage_s.css";
import "./QuizGenerator.css";
import Logo from "../../assets/Logo.png";
import user from "../../assets/user.png";
import { AiOutlineDashboard } from "react-icons/ai";
import { LuBookOpenText, LuBrain } from "react-icons/lu";
import {MdOutlineCalendarMonth, MdOutlineQuiz} from "react-icons/md";
import { HiOutlineInboxArrowDown } from "react-icons/hi2";
import { IoMdHelpCircleOutline } from "react-icons/io";
import { RiProfileLine } from "react-icons/ri";
import { TbSettings } from "react-icons/tb";
import CourseDrawer from "./CourseDrawer.jsx";


function formatDateTime(date = new Date()) {
  return date.toLocaleString("en-AU", {
    month: "short",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
  });
}

export default function QuizGenerator() {
  const navigate = useNavigate();
  const [isAccountPanelOpen, setAccountPanelOpen] = useState(false);
  const [isCourseDrawerOpen, setCourseDrawerOpen] = useState(false);
  const [courseId, setCourseId] = useState("");
  const [quizItems, setQuizItems] = useState([]);
  const [responses, setResponses] = useState({});
  const [view, setView] = useState("idle"); // idle | quiz | result
  const [result, setResult] = useState(null);
  const [history, setHistory] = useState([]);
  const [error, setError] = useState("");
  const [courses, setCourses] = useState([]);
  const [isGenerating, setIsGenerating] = useState(false);

    const fetchHistory = async () => {
        const token = localStorage.getItem("token");
        if (!token) return;

        try {
            const res = await axios.get("http://localhost:8080/api/quiz/history", {
                headers: { Authorization: `Bearer ${token}` },
            });
            console.log("Updated quiz history:", res.data);
            setHistory(res.data);
        } catch (err) {
            console.error("Failed to refresh quiz history:", err);
        }
    };


    useEffect(() => {
    const token = localStorage.getItem("token");
    if (!token) return;
    axios
        .get("http://localhost:8080/api/courses")
        .then((res) => {
            console.log("Loaded courses:", res.data);
            setCourses(res.data);
        })
        .catch((err) => {
            console.error("Failed to load courses:", err);
            setError("Unable to fetch courses.");
        });
  }, []);

    useEffect(() => {
        fetchHistory();
    }, []);



    const selectedCourse = useMemo(() => {
        if (!Array.isArray(courses)) return null;
        return courses.find((c) => String(c.id) === String(courseId)) ?? null;
    }, [courseId, courses]);

  const totalAnswered = useMemo(
    () => Object.keys(responses).length,
    [responses]
  );

  const canSubmit = view === "quiz" && totalAnswered === quizItems.length;

  const handleLogout = () => {
    navigate("/login");
    setAccountPanelOpen(false);
  };

    const startQuiz = async () => {
        if (!courseId) {
            setError("Please select a course to generate a quiz.");
            return;
        }

        setError("");
        setView("idle");
        setQuizItems([]);
        setResponses({});
        setResult(null);
        setIsGenerating(true);

        try {
            const token = localStorage.getItem("token");

            const courseTitle = courses.find((c) => String(c.id) === String(courseId))?.title;
            if (!courseTitle) {
                setError("Invalid course.");
                return;
            }

            const res = await axios.get(`http://localhost:8080/api/quiz/generate/${courseTitle}`, {
                headers: { Authorization: `Bearer ${token}` },
            });

            console.log("Raw response:", res.data);

            let rawOutput = res.data[0]?.rawOutput;
            if (!rawOutput) {
                setError("No rawOutput found in response.");
                return;
            }

            let parsed;
            try {
                parsed = JSON.parse(rawOutput);
                console.log("Parsed questions:", parsed);
            } catch (e) {
                console.error("JSON parse error:", e);
                setError("Failed to parse questions from server.");
                return;
            }

            const formatted = parsed.map((q, index) => {
                const choiceArray = Object.values(q.options);
                const correctIndex = ["A", "B", "C", "D"].indexOf(q.correctAnswer);

                return {
                    id: `${Date.now()}-${index}`,
                    prompt: q.question,
                    choices: choiceArray,
                    correctAnswer: q.correctAnswer,
                    answer: correctIndex,
                    explanation: q.explanation,
                };
            });


            setQuizItems(formatted);
            setResponses({});
            setResult(null);
            setView("quiz");

            console.log("Generated quiz:", formatted);
        } catch (err) {
            console.error("Failed to generate quiz:", err);
            setError("Failed to generate quiz questions.");
        } finally {
            setIsGenerating(false);
        }
    };

    const submitQuiz = async () => {
    if (!canSubmit) {
        setError("Please complete the quiz before submitting.");
        return;
    }

    try {
        const userAnswers = {};
        const gptAnswers = {};
        quizItems.forEach((item, index) => {
            userAnswers[index] = ["A", "B", "C", "D"][responses[item.id]];
            gptAnswers[index] = item.correctAnswer; // “A”~“D”
        });

        const token = localStorage.getItem("token");
        const res = await axios.post(
            `http://localhost:8080/api/quiz/submit/${courseId}`,
            { userAnswers, gptAnswers },
            { headers: { Authorization: `Bearer ${token}` } }
        );

        console.log("Quiz result:", res.data);

        setResult({
            score: res.data.correctAnswers,
            total: res.data.totalQuestions,
            courseLabel: res.data.courseTitle,
            generatedAt: formatDateTime(new Date(res.data.completedAt)),
            evaluation: quizItems.map((item) => ({
                ...item,
                selected: responses[item.id],
                answer: item.answer,
                isCorrect:
                    ["A", "B", "C", "D"][responses[item.id]] === item.correctAnswer,
            })),
        });

        await fetchHistory();

        setView("result");
    } catch (err) {
        console.error("Failed to submit quiz:", err);
        setError("Failed to submit quiz result.");
    }
};


    const selectHistory = (entry) => {
        setResult({
            evaluation: [],
            score: entry.score.split("/")[0],
            total: entry.score.split("/")[1],
            courseLabel: entry.courseTitle,
            generatedAt: new Date(entry.completedAt).toLocaleString("en-AU"),
        });
        setQuizItems([]);
        setResponses({});
        setView("result");
        setError("");
    };

  const renderQuiz = () => {
    if (view === "idle") {
      return (
        <div className="quiz-placeholder">
          <h2>Intelligent Testing</h2>
          <p>Select a course on the right and click the "Generate Quiz" button to begin practicing five multiple-choice questions.</p>
        </div>
      );
    }

    if (view === "quiz") {
      return (
        <div className="quiz-session">
          <div className="quiz-session-header">
            <h2>{selectedCourse?.label}</h2>
            <span>Total {quizItems.length} questions · Answered {totalAnswered}</span>
          </div>
          <ol className="quiz-question-list">
            {quizItems.map((item, index) => (
              <li key={item.id} className="quiz-question">
                <div className="quiz-question-title">
                  <span>Question {index + 1}</span>
                  <p>{item.prompt}</p>
                </div>
                <div className="quiz-options">
                  {item.choices.map((choice, choiceIndex) => {
                    const inputId = `${item.id}-${choiceIndex}`;
                    const checked = responses[item.id] === choiceIndex;
                    return (
                      <label
                        key={choice}
                        htmlFor={inputId}
                        className={`quiz-option ${checked ? "selected" : ""}`}
                      >
                        <input
                          type="radio"
                          id={inputId}
                          name={item.id}
                          value={choiceIndex}
                          checked={checked}
                          onChange={() =>
                            setResponses((prev) => ({
                              ...prev,
                              [item.id]: choiceIndex,
                            }))
                          }
                        />
                        <span className="quiz-option-tag">
                          {String.fromCharCode(65 + choiceIndex)}
                        </span>
                        <span>{choice}</span>
                      </label>
                    );
                  })}
                </div>
              </li>
            ))}
          </ol>
          <button
            type="button"
            className="quiz-submit"
            disabled={!canSubmit}
            onClick={submitQuiz}
          >
            Submit Answers
          </button>
          {error && <div className="quiz-error">{error}</div>}
        </div>
      );
    }

    if (view === "result" && result) {
      return (
        <div className="quiz-result">
          <header className="quiz-result-header">
            <div>
              <h2>{result.courseLabel}</h2>
              <span>{result.generatedAt}</span>
            </div>
            <div className="quiz-result-score">
              <strong>{result.score}</strong>
              <span>/ {result.total}</span>
            </div>
          </header>
          <section className="quiz-result-body">
            {result.evaluation.length === 0 ? (
              <p>This history only saves a summary of scores.</p>
            ) : (
              result.evaluation.map((item, index) => (
                <article key={item.id} className="quiz-result-item">
                  <header>
                    <span>Question {index + 1}</span>
                    <span
                      className={`quiz-result-tag ${
                        item.isCorrect ? "correct" : "incorrect"
                      }`}
                    >
                      {item.isCorrect ? "Correct Answer" : "Wrong Answer"}
                    </span>
                  </header>
                  <p className="quiz-result-question">{item.prompt}</p>
                  <div className="quiz-result-detail">
                    <p>
                      Your choice：{" "}
                      {typeof item.selected === "number"
                        ? `${String.fromCharCode(65 + item.selected)}. ${
                            item.choices[item.selected]
                          }`
                        : "Not yet answer"}
                    </p>
                      <p>
                          Correct answer：{" "}
                          {`${item.correctAnswer}. ${item.choices[["A","B","C","D"].indexOf(item.correctAnswer)]}`}
                      </p>
                    <p className="quiz-result-explanation">
                        Analysis：{item.explanation}
                    </p>
                  </div>
                </article>
              ))
            )}
          </section>
          <div className="quiz-result-actions">
            <button type="button" onClick={startQuiz}>
                Generate Quiz Again
            </button>
          </div>
        </div>
      );
    }

    return null;
  };

  return (
    <div className="dashboard-layout quiz-layout">
      <aside className="sidebar">
        <div
          className="Logo"
          style={{
            display: "flex",
            alignItems: "center",
            gap: "15px",
            marginBottom: "40px",
            width: "100%",
          }}
        >
          <img src={Logo} alt="Side Logo" className="sidelogo" />
          <span className="logo-text">ILS</span>
        </div>

        <div className="account-section">
          <button
            className="account-button"
            onClick={() => setAccountPanelOpen((prev) => !prev)}
          >
            <img src={user} alt="User Avatar" className="sidebar-avatar" />
            <span>Account</span>
          </button>
        </div>

        <nav className="nav-menu">
          <Link to="/dashboard" className="nav-item">
            <AiOutlineDashboard className="nav-icon" />
            Dashboard
          </Link>
          <button
            type="button"
            className="nav-item nav-item-button"
            onClick={() => setCourseDrawerOpen(true)}
          >
            <LuBookOpenText className="nav-icon" />
            Courses
          </button>
          <Link to="/ask-ai" className="nav-item">
            <LuBrain className="nav-icon" />
            Ask AI tutor
          </Link>
            <Link to="/quiz" className="nav-item">
                <MdOutlineQuiz className="nav-icon"/>Intelligent Quiz</Link>
          <Link to="/calendar" className="nav-item">
            <MdOutlineCalendarMonth className="nav-icon" />
            Calendar
          </Link>
          <Link to="/inbox" className="nav-item">
            <HiOutlineInboxArrowDown className="nav-icon" />
            Feedback
          </Link>
          <Link to="/help" className="nav-item">
            <IoMdHelpCircleOutline className="nav-icon" />
            Help
          </Link>
        </nav>

        {isAccountPanelOpen && (
          <div className="account-panel">
            <button
              className="close-panel-button"
              onClick={() => setAccountPanelOpen(false)}
            >
              &times;
            </button>
            <div className="panel-profile">
              <img src={user} alt="User Avatar" className="panel-avatar" />
              <h3>User</h3>
              <button className="logout-button" onClick={handleLogout}>
                Logout
              </button>
            </div>
            <nav className="panel-nav">
              <Link to="/profile" className="panel-link">
                <RiProfileLine className="nav-icon" />
                Profile
              </Link>
              <Link to="/settings" className="panel-link">
                <TbSettings className="nav-icon" />
                Settings
              </Link>
            </nav>
          </div>
        )}
      </aside>

      <main className="quiz-main">
        <header className="quiz-header">
          <div>
            <h1>Intelligent Quiz</h1>
            <span>
              Select a course, generate five intelligent quiz questions.
            </span>
          </div>
          <div className="quiz-controls">
            <label className="quiz-course-select">
              <span>Course</span>
              <select
                value={courseId}
                onChange={(event) => setCourseId(event.target.value)}
              >
                <option value="">Please select a course...</option>
                  {Array.isArray(courses)
                      ? courses.map((course) => (
                          <option key={course.id} value={course.id}>
                              {course.title}
                          </option>
                      ))
                      : null}


              </select>
            </label>
            <button type="button" onClick={startQuiz} disabled={isGenerating}>
                Generate Quiz
            </button>
          </div>
          {view === "idle" && error && (
            <div className="quiz-error" style={{ marginTop: 8 }}>
              {error}
            </div>
          )}
        </header>

        <section className="quiz-body">{renderQuiz()}</section>
      </main>

      <aside className="quiz-history">
        <div className="quiz-history-card">
          <h2>Testing History</h2>
          <p className="quiz-history-hint">
              Displaying your most recent 12 quiz results.
          </p>
            {history.length === 0 ? (
                <div className="quiz-history-empty">
                    You haven’t completed any quizzes yet.
                </div>
            ) : (
                <ul className="quiz-history-list">
                    {history.map((entry, index) => (
                        <li key={index}>
                            <button
                                type="button"
                                onClick={() => selectHistory(entry)}
                                className="quiz-history-item"
                            >
          <span className="quiz-history-course">
            {entry.courseTitle}
          </span>
                                <span className="quiz-history-meta">
            {new Date(entry.completedAt).toLocaleString("en-AU")} · {entry.score}
          </span>
                            </button>
                        </li>
                    ))}
                </ul>
            )}
        </div>
      </aside>

  <CourseDrawer
        open={isCourseDrawerOpen}
        onClose={() => setCourseDrawerOpen(false)}
      />
      {isGenerating && (
        <div className="quiz-loading-overlay">
          <div className="quiz-loading-card">
            <span className="quiz-loading-spinner" />
            <p>Generating test questions, please wait...</p>
          </div>
        </div>
      )}
    </div>
  );
}
