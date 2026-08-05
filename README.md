# Intelligent Learning System

1. Project Overview
2. Functionality Description
3. Development Environment
4. Project Structure
5. LLM Agent Design
6. QA & Testing
7. Agile Development
8. Incorporation of Advanced Technologies
9. Version History & Update Log




# 1. Project Overview

## 1.1 Purpose and Background
The **Intelligent Learning System (ILS)** is a web-based education platform developed for the *ELEC5620 – Model-Based Software Engineering* course project.  
It aims to address three key challenges in university learning environments:
1) slow feedback cycles between students and instructors,
2) fragmented tools for assignments, announcements, and Q&A, and
3) lack of lightweight, teacher-guided AI assistance.

To solve these issues, the system integrates a secure assignment workflow with two AI-driven learning features:
- an **AI Tutor** that provides contextual Q&A and feedback suggestions;
- an **AI Self-Quiz Generator** that automatically creates practice questions based on selected topics.  
  Both modules are designed to support learning under teacher supervision, enhancing efficiency and interactivity.


## 1.2 System Overview
The system provides two main user interfaces:
- **Student Interface**: enables students to view courses, read announcements, submit assignments (multiple submissions allowed, only the latest kept), check grades, and access both AI Tutor and AI Self-Quiz functions.
- **Teacher Interface**: allows teachers to create and grade assignments, post announcements, monitor course progress, and review anonymous student feedback.

The platform covers the full academic workflow — from assignment release and submission to grading, feedback, and AI-assisted review — improving the efficiency and engagement of the learning process.

## 1.3 Technology Stack and Architecture
The system adopts a full-stack architecture with a clear separation between frontend and backend components.  
The frontend is built using **React + Vite + React Router**, enabling modular page design, efficient routing, and fast build performance.  
The backend follows a layered architecture based on **Spring Boot 3**, including Controller, Service, Repository, Entity, DTO, and Config packages.  
It uses **PostgreSQL** for data persistence and **JWT** for secure authentication and role-based access control.  
**Knife4j** is integrated for RESTful API documentation and visual testing (`/doc.html`).  
AI functionality is implemented through **LangChain4j + OpenAI API**, using the `resources/knowledge/` directory to store prompt templates and context data for both the **AI Tutor** and **AI Self-Quiz** modules.  
The system also plans to introduce **JUnit-based automated testing** to ensure backend reliability.  
During development, the team made extensive use of **GPT, Gemini, and Codex** for AI-assisted coding, improving development speed and quality.


## 1.4 Key Features
- **Dual-role Design** – Separate interfaces for teachers and students, with independent feature sets.
- **AI Tutor Module** – Provides contextual feedback and Q&A powered by LangChain4j + OpenAI API.
- **AI Self-Quiz Module** – Automatically generates practice questions for self-assessment and review.
- **Secure Authentication** – Implements JWT-based login and role-based access control.
- **RESTful API & Visual Testing** – Knife4j integration for documentation and live API testing.
- **Maintainable Architecture** – Layered backend design for clarity, scalability, and testing readiness.
- Developed collaboratively through **iterative sprints** under Agile principles

---

# 2. Functionality Description 

The Intelligent Learning System (ILS) provides secure login and registration, followed by two primary user interfaces — **Student** and **Instructor**.  
Each interface contains a structured navigation layout and role-specific features to support the complete learning and teaching workflow.


## 2.1 Authentication Module
**Functions**
- User registration and secure login authentication
- Role-based access control (Student / Instructor)
- Session management with JWT tokens
- Error handling and restriction for unauthorised access
![login](img/pages/student/login.png) ![register](img/pages/student/register.png)

## 2.2 Student Interface

### 2.2.1 Page Structure
- **Sidebar Navigation** — provides access to all modules 
- **Dashboard (Home)** — personal summary and latest notifications ![Sdashboard](img/pages/student/Sdashboard.png)
- **Course Page** — displays the selected course and related panels (Assignments, Marks, Announcements, etc.) ![Scoursehome](img/pages/student/coursehome.png)
- **Modules Panel** — displays uploaded course materials (*static placeholder, not yet functional*) ![Smodule](img/pages/student/module.png)
- **Announcement Panel** — view instructor announcements for the current course ![Sannounce](img/pages/student/announce.png)
- **Assignment Panel** — upload and view assignment submissions ![Sassignment](img/pages/student/Sassignment.png) ![Supload](img/pages/student/upload.png)
- **Grade Panel** — view detailed marks and instructor feedback ![Smark](img/pages/student/Smark.png)
- **AI Tutor Page** — interact with AI-based tutoring module ![Stutor](img/pages/student/AItutor.png)
- **AI Self-Practice Page** — auto-generate practice questions for self-assessment ![Squiz](img/pages/student/quiz.jpg)
- **Calendar Page** — view upcoming deadlines and study reminders ![Scalender](img/pages/student/calender.png)
- **Feedback Page** — submit anonymous course feedback ![Sfeedback](img/pages/student/Sfeedback.png)
- **Help Page** — display usage guidance (*static page*) ![Shelp](img/pages/student/help.png)



### 2.2.2 Core Functions
- **Course Detail Access** — enter a course to view assignments, marks, and announcements
- **Announcement Viewing** — read updates from instructors in real time
- **Assignment Submission** — upload files with metadata; students can resubmit multiple times, and the system retains only the **latest submission**
- **Grade and Feedback Viewing** — check instructor comments and grades per assignment
- **AI Tutor Interaction** — engage with the AI assistant for concept clarification
- **Self-Practice Generation** — generate auto quiz questions for self-testing
- **Calendar and Reminder** — manage study schedule and due date alerts
- **Anonymous Feedback Submission** — send feedback anonymously through a simple form



## 2.3 Instructor Interface

### 2.3.1 Page Structure
- **Sidebar Navigation** — unified control entry for instructor functions
- **Dashboard (Home)** — instructor overview, showing total courses, number of students, and recent submissions ![Tdashboard](img/pages/teacher/Tdashboard.png)
- **Assignment Management Page** — create and manage assignment tasks ![Tassignment](img/pages/teacher/publish-assignment.png)
- **Announcement Management Page** — post and update course announcements ![Tannounce](img/pages/teacher/announcement.png)
- **Course Grades Page** — view grade distribution and progress ![TMark](img/pages/teacher/CourseMark.png)
- **Grading Page** — evaluate submissions and provide feedback ![Tgrading](img/pages/teacher/grading.png)
- **Anonymous Feedback Page** — review anonymous feedback from students ![Tfeedback](img/pages/teacher/Tfeedback.png)

### 2.3.2 Core Functions
- **Assignment Creation and Publication** — create new assignments with deadlines
- **Announcement Management** — post, update, or remove announcements
- **Dashboard Overview** — monitor course statistics (students, submissions, deadlines)
- **Assignment Grading** — assign marks and record written feedback
- **Anonymous Feedback Review** — review student feedback for teaching improvement



##

The current version of ILS supports a full academic workflow —  
from assignment publishing to submission, grading, and feedback — with additional modules for AI-assisted tutoring, learning reminders, and anonymous feedback.

---


# 3. Development Environment and Configuration

## 3.1 Development Environment 

The **Intelligent Learning System (ILS)** backend is developed with **Spring Boot 3.5.6** and **Java 17**,  
using **PostgreSQL** as the database and **Maven** for build management.  
Development and testing were performed across **IntelliJ IDEA**, **Cursor**, and **VS Code**,  
with team members using different IDEs for collaborative development.

### **Environment Summary**

| Component                          | Version        | Purpose                        |
|------------------------------------|----------------|-------------------------------------------|
| **Java JDK**                       | 17             | Backend runtime             |
| **Spring Boot**                    | 3.5.6          | Core framework                 |
| **Maven**                          | 3.8+           | Build & dependency management |
| **PostgreSQL**                     | 14+            | Database                         |
| **IntelliJ IDEA / Cursor / VS Code** | Latest         | Development & editing     |
| **Git & GitHub**                   | Latest         | Version control                |
| **Springdoc + Knife4j**            | 2.3.0 / 4.4.0  | API documentation & visual testing |
| **curl**                           | Built-in (Latest) | Command-line API testing |
| **JUnit 5 + Mockito + MockMvc**             | Latest         | Automated testing framework |

[//]: # (| **Postman &#40;optional&#41;**    | Latest         |  Manual API verification   |)

[//]: # (| **JaCoCo &#40;optional&#41;**              | Latest         | Test coverage reporting  |)

**Visual Testing:**  
All RESTful APIs are auto-documented by **Springdoc + Knife4j**.  
After launching the backend, visit [http://localhost:8080/doc.html](http://localhost:8080/doc.html) to test APIs interactively.


## 3.2 Dependencies and Configuration

### Key Dependencies
- **spring-boot-starter-web** – RESTful API & MVC framework
- **spring-boot-starter-data-jpa** – ORM and database persistence
- **spring-boot-starter-security** – authentication & access control
- **postgresql (42.7.4)** – database driver
- **jjwt-api / impl / jackson (0.11.5)** – JWT authentication
- **springdoc-openapi + knife4j** – interactive API documentation
- **langchain4j (0.32.0)** – LLM & OpenAI integration
- **pdfbox (2.0.30)** – PDF file parsing
- **lombok** – reduce boilerplate code
- **spring-boot-starter-test** (JUnit 5)


### Configuration Summary
Essential configurations are defined in  
`src/main/resources/application.properties`:

| Setting | Value / Description                                     |
|----------|---------------------------------------------------------|
| **Server Port** | `8080`                                                  |
| **Database** | PostgreSQL: `jdbc:postgresql://localhost:5432/elec5620` |
| **Credentials** | user: `postgres` &nbsp;&nbsp; password: `your_password` |
| **Upload Path** | `D:/edu-storage`                                        |
| **JPA** | `ddl-auto=update` (development mode)                    |
| **JWT Secret** | `${JWT_SECRET:dev-secret-change-me-in-production}`      |
| **Token Expiry** | 120 minutes                                             |
| **OpenAI Key** | stored in `openai.api.key` (for LangChain4j)            |

**Notes**
- Port `8080` is the default backend endpoint.
- `ddl-auto=update` is for development only; change to `validate` in production.
- The JWT secret is environment-sensitive for security.
- File uploads are stored locally under `D:/edu-storage`.
- OpenAI Key is a development placeholder; do not expose in production.


## 3.3 Run and Access

To start and use the Intelligent Learning System (ILS) locally ：

### Backend
1. Ensure PostgreSQL is running, and a database named `elec5620` exists.  
2. Open the backend project in IntelliJ IDEA / Cursor / VS Code (Maven enabled).  
3. Run the backend from IDE or terminal:  
   ```bash
   mvn spring-boot:run
   ```
4. When startup succeeds, the console prints: `Started EduBackendApplication in ... seconds`.  
   Backend API base URL: `http://localhost:8080`  

### Frontend
1. Ensure Node.js (v18+) and npm are installed.  

2. In a terminal, change to your frontend root directory 
3. Start the dev server.  
   ```bash
   npm run dev
   ```
4. Open the printed local URL (typically `http://localhost:5173`) in a browser to use the system UI.  

### Access the System

| Purpose | URL | Description |
|---------------|-------------|-------------------|
| **Backend Root** | [http://localhost:8080](http://localhost:8080) | Default backend port (8080) |
| **API Documentation (Knife4j)** | [http://localhost:8080/doc.html](http://localhost:8080/doc.html) | Visual API documentation and testing entry |
| **Frontend (Web Interface)** | [http://localhost:5173](http://localhost:5173) | Vite development server for the user interface |
| **Database Connection** | `jdbc:postgresql://localhost:5432/elec5620` | PostgreSQL database used by backend |
| **Storage Path** | `D:/edu-storage` | File upload and storage directory |

**Notes**

- Use **Knife4j** for in-browser API testing; no external tools required.
- Ensure the configured JWT secret and OpenAI key are valid before using AI-related endpoints.
- The system runs on port **8080** by default; modify it in `application.properties` if needed.
- Uploaded files are stored locally under `D:/edu-storage`。


### Common Issues

| Issue | Possible Cause | Solution |
|---------------|--------------------------|-------------------|
| **Database connection error** | Database `elec5620` not created | Create DB manually in PostgreSQL |
| **Port already in use** | Another application is using port 8080 | Change `server.port` in `application.properties` |
| **API 401 Unauthorized** | Missing or expired JWT token | Re-login and include a new token |
| **LangChain4j / OpenAI error** | Invalid or missing API key | Check `openai.api.key` configuration |

Once running, the backend supports full RESTful API testing through **Knife4j**, allowing independent verification of student and instructor interfaces.

---

# 4. Project Structure


## 4.1 Frontend Structure

The frontend was developed using **React 19.1.1**, **Vite 7.1.7**, and **React Router 7.9.4**.  
The frontend project is located in the `LLS-frontend/` directory and follows a component-based layered architecture pattern.


### Directory Structure
```
LLS-frontend/
├── src/
│   ├── components/              # Reusable UI components
│   │   ├── layout/              # Layout components
│   │   │   └── TeacherLayout.jsx   # Teacher-side layout
│   │   ├── student/             # Student-side pages
│   │   │   ├── DashboardPage_s.jsx          # Student dashboard
│   │   │   ├── CoursePage.jsx               # Course detail page
│   │   │   ├── CourseAssignments.jsx        # Assignment list
│   │   │   ├── CourseAssignmentDetail.jsx   # Assignment detail
│   │   │   ├── CourseMarks.jsx              # Course grades
│   │   │   ├── AskAiTutor.jsx               # AI tutoring page
│   │   │   ├── QuizGenerator.jsx            # AI self-quiz generator
│   │   │   └── ...                          # Other student pages
│   │   ├── LoginPage.jsx                    # Login page
│   │   └── RegisterPage.jsx                 # Registration page
│   ├── pages/teacher/           # Teacher-side pages
│   │   ├── Dashboard.jsx                   # Teacher dashboard
│   │   ├── PublishAssignment.jsx            # Publish assignment
│   │   ├── GradeSubmissionsPage.jsx        # Grade submissions
│   │   └── ...                              # Other teacher pages
│   ├── lib/                     # Core utilities
│   │   ├── api.js               # API request wrapper
│   │   └── auth.js              # Authentication utilities
│   ├── hooks/                   # Custom React Hooks
│   │   └── useCourseDetail.js   # Custom hook for course details
│   ├── assets/                  # Static assets
│   ├── App.jsx                  # Main app (routing
│   └── main.jsx                 # Application entry point
├── package.json                 # Dependencies and scripts
└── vite.config.js               # Vite configuration
```

### Layer Description
| Layer | Directory | Description |
|-------------|------------------|-------------------|
| **Routing Layer ** | `App.jsx` | Defines all routes using React Router, includes protected routes (`Private` component) and role-based routes (`Role` component). |
| **Page Layer** | `components/student/`, `pages/teacher/` | Business page components separated by role (Student/Teacher), handles page-level logic and state management. |
| **Component Layer** | `components/layout/`, `components/*.jsx` | Reusable UI components for consistency and reusability. |
| **Service Layer** | `lib/api.js` | Encapsulates all backend API interactions, handles authentication, error handling, and request formatting uniformly. |
| **Utility Layer** | `lib/auth.js`, `hooks/` | Authentication utilities (Token management, user info) and custom Hooks for reusable data fetching logic. |
| **Asset Layer** | `assets/`, `public/` | Static resources (images, icons, etc.) for UI display. |



## 4.2 Backend Structure

The backend system is built with **Spring Boot 3**, following a standard **layered architecture** to maintain clean separation of concerns between API handling, business logic, and database interaction.  

### Directory Structure
```
edu-backend/
├── src/
│   ├── main/
│   │   ├── java/edu/demo/edubackend/
│   │   │   ├── controller/          # Controller layer: handles HTTP requests and delegates to corresponding services
│   │   │   ├── service/             # Service layer: contains business logic and connects Controller with Repository
│   │   │   ├── repository/          # Data access layer: defines JPA interfaces and manages database operations
│   │   │   ├── entity/              # Entity layer: defines database entity classes
│   │   │   ├── dto/                 # Data Transfer Objects: used for frontend-backend data exchange
│   │   │   ├── config/              # Global configurations (JWT, security policies, etc.)
│   │   │   └── EduBackendApplication.java    # Main application entry point
│   │   └── resources/
│   │       ├── application.properties      # Project configuration file
│   │       └── knowledge/                  # AI Agent resources (prompt templates and knowledge files)
│   └── test/
│       └── java/edu/demo/edubackend/       # Unit and integration tests
├── pom.xml                # Maven dependencies and build configuration
└── README.md              # Project documentation
```

### Layer Description
| Layer | Description |
|---------------|-------------------|
| **Controller** | Handles HTTP requests and RESTful responses. |
| **Service** | Implements business logic and connects controllers with repositories. |
| **Repository** | Uses Spring Data JPA for data access and persistence. |
| **Entity** | Defines entities mapped to relational tables. |
| **DTO (Data Transfer Object)** | Transfers data between backend and frontend. |
| **Config** | Contains system-wide configurations (JWT, CORS, OpenAI). |
| **Knowledge** | Stores AI Agent–related resources such as prompts and context files. |

- **Clear separation of concerns** ensures modular and maintainable backend design.
- **Extensible architecture** allows future integration of additional services (e.g., analytics or automated grading).


---

# 5. LLM Agent Design 

## 5.1 Purpose & Role

The **LLM Agent Design** module integrates large language model (LLM) capabilities into the learning platform to enhance intelligent feedback, formative assessment, and personalized learning support.

Its purpose is to address core limitations in traditional e-learning environments:

- **Scalable feedback:** Provides immediate, context-aware explanations instead of waiting for instructor input.  
- **Automated formative assessment:** Dynamically generates course-specific quiz questions for continuous evaluation.  
- **Consistent learning experience:** Ensures uniform answer explanations and question quality across different subjects.  

By embedding the LLM agent, the system transforms static materials into interactive, adaptive learning experiences that support continuous engagement and fast knowledge reinforcement.


## 5.2 Functional Components

The **LLM Agent Design** module consists of two key intelligent components that work together to deliver adaptive and personalized learning experiences.

| Component | Description |
|------------|-------------|
| **Ask AI Tutor** | Provides real-time conversational assistance where students can ask natural-language questions about their course materials and receive contextual, course-grounded explanations. |
| **Auto Quiz Generator** | Automatically generates five multiple-choice questions (MCQs) for the selected course using the LLM. It evaluates answers instantly and stores quiz results in the user’s learning history. |

These two components share the same underlying LLM infrastructure but serve different pedagogical goals — interactive inquiry versus formative assessment.



## 5.3 Workflow Overview

The **LLM Agent Design** module follows a structured workflow that connects course materials, language model reasoning, and user interaction.  
The overall flow ensures that generated content remains course-relevant and pedagogically meaningful.

1. **Knowledge Retrieval** – The backend loads and processes course documents (PDFs) from the local knowledge base using `Apache PDFBox`.  
2. **Prompt Construction** – The system dynamically builds structured prompts using course titles and extracted knowledge content.  
3. **LLM Invocation** – The `QuestionGenerationService` or `AiTutorService` communicates with the `OpenAiChatModel` through LangChain4j, requesting either explanations or quiz questions.  
4. **Response Parsing** – The JSON-formatted response is parsed into structured objects (question, options, correct answer, explanation).  
5. **Persistence & History** – The quiz results are saved in the PostgreSQL database through JPA repositories. Each user’s quiz history retains only the most recent 12 records.  
6. **Frontend Display** – The React frontend renders questions, explanations, and past quiz results using RESTful API responses.  

This workflow enables a closed feedback loop — the model generates questions or feedback, the user interacts and receives evaluation, and the data is stored to inform future learning analytics.



## 5.4 Example Prompt (for Quiz Generation)

The system constructs structured prompts to ensure that quiz questions are aligned with the selected course’s learning objectives.  
Below is a complete example showing both the **input prompt** sent to the LLM and the **expected JSON output** returned.

### **Input Prompt**
You are an educational assistant specializing in software engineering.  
Generate exactly 5 multiple-choice questions (MCQs) based on the course "Model Based Software Engineering".  
Each question must include:
- A clear, concise question statement.  
- Four options labeled A–D.  
- The correct answer key (A/B/C/D).  
- A short explanation of why that answer is correct.  

Return the result strictly in JSON format as a list of question objects.

### **Expected JSON Output**
```json
[
  {
    "question": "What is the primary goal of model-based software engineering?",
    "options": {
      "A": "To improve software deployment speed",
      "B": "To use abstract models as the central artifacts in development",
      "C": "To automate operating system configuration",
      "D": "To manage team communication during sprints"
    },
    "correctAnswer": "B",
    "explanation": "Model-based software engineering emphasizes the use of abstract models as the main development artifacts, improving automation and maintainability."
  }
]
```

## 5.5 Safety, Privacy & Compliance 

This module ensures that all interactions between users and the LLM remain safe, ethical, and compliant with university and platform policies.

### Safety
- Implements profanity and abuse filters to block inappropriate or harmful content.  
- Includes refusal and escalation mechanisms when users submit unsafe or non-academic prompts.  
- Provides hallucination mitigation through prompt constraints and result verification (e.g., consistency checks).  

### Privacy
- No Personally Identifiable Information (PII) or sensitive data (e.g., names, student IDs) is logged or transmitted.  
- All stored quiz and chat data are anonymized and linked only to internal user IDs.  
- Keeps only minimal metadata (timestamps, course IDs) to support analytics and history functions.  

### Compliance
- Displays academic integrity disclaimers for AI-assisted feedback and tutoring.  
- Follows institutional AI usage guidelines for formative learning tools.  
- Includes a human-in-the-loop design — educators can review AI-generated content and student responses.  

### Outcome
This design guarantees a responsible and transparent use of LLM technology, protecting users’ privacy while maintaining educational validity and compliance.


## 5.6 System Integration Architecture 

The LLM Agent module is deeply integrated into the overall architecture through a structured multi-layer design that connects the backend (Spring Boot), the LLM API (LangChain4j + OpenAI), and the frontend (React).

### Backend Integration (Spring Boot)
- The `QuestionGenerationService` acts as the primary entry point for LLM interaction.  
- It invokes LangChain4j’s API to send structured prompts and receive formatted JSON responses.  
- All responses are validated and parsed before being transmitted to the frontend, ensuring stability even when the LLM output varies.  
- The `QuizController` and `AskAITutorController` expose REST endpoints (`/api/quiz/generate`, `/api/ask-ai`) for the frontend to interact with the LLM module.

### LLM Layer (LangChain4j + OpenAI)
- LangChain4j provides the bridge between Java services and the LLM.  
- Uses prompt templates and output parsers to enforce consistent JSON structures.  
- Supports context-aware chaining, allowing course-specific or knowledge-based queries to be handled differently (e.g., quiz vs. tutoring).  
- Includes retry and timeout logic to handle transient API failures.

### Frontend Integration (React)
- The React components (`QuizGenerator.jsx`, `AskAiTutor.jsx`) call backend endpoints via Axios.  
- The returned JSON is transformed into user-friendly objects for rendering quiz questions or chat replies.  
- Results are stored locally for history display and synchronized with the user’s session data.  
- Errors (e.g., “No rawOutput found”) are caught and displayed gracefully.

### Data Flow Summary
1. The frontend sends a course title or question prompt to the backend.  
2. The backend constructs a structured prompt and sends it to the LLM through LangChain4j.  
3. The LLM returns a formatted JSON response containing questions, answers, and explanations.  
4. The backend validates and forwards the response to the frontend for display.  
5. Upon quiz submission, results are saved to the database and reflected in the user’s quiz history.

This layered integration ensures that the LLM functions as a modular and maintainable component within the Intelligent Learning System (ILS), supporting both real-time feedback and scalable assessment generation.



## 5.7 Error Handling & Robustness 

To ensure consistent behavior and reliability, the LLM Agent module includes comprehensive error handling and fallback mechanisms across all layers of the system.

### Backend-Level Robustness
- All API interactions with OpenAI are wrapped in try–catch blocks to prevent runtime failures from crashing the service.  
- Implements structured exception handling within `QuestionGenerationService` and `QuizService` to return meaningful error messages (e.g., “No knowledge content found for course”).  
- Fallback responses are returned when the LLM output is empty or cannot be parsed into valid JSON.  
- Invalid or incomplete data is filtered out before being sent to the frontend, maintaining API consistency.

### Frontend-Level Error Handling
- React components capture errors such as failed API requests, missing data, or JSON parsing failures.  
- User-friendly messages are displayed (e.g., “Failed to generate quiz questions” or “Unable to fetch courses”).  
- Prevents UI freezing by resetting state variables (`quizItems`, `error`, `view`) when requests fail.  
- Supports graceful degradation — if AI services are temporarily unavailable, users can still access saved quiz history and previous results.

### LLM-Level Safeguards
- Structured prompt design limits LLM ambiguity by enforcing strict output formats (e.g., fixed JSON schema).  
- Responses are validated against required keys (`question`, `options`, `correctAnswer`, `explanation`) before use.  
- Automatic retries are triggered for temporary API errors such as timeouts or rate limits.

### Logging and Debugging
- All backend requests and responses are logged with timestamps for traceability.  
- Errors are logged at multiple levels (service, controller, client) to simplify debugging.  
- Console logs in the frontend provide real-time diagnostics during development (e.g., `console.log("Raw response:", res.data)`).

This multi-layered approach ensures the LLM module remains stable under different runtime conditions, providing reliable quiz generation and AI tutoring even when external services encounter errors.



---

# 6. QA & Testing

To ensure the reliability and maintainability of our system, we implemented **unit testing and integration testing** across the repository, service, and controller layers.  

All tests were executed using **JUnit 5**, **Mockito**, and **Spring MockMvc**, allowing us to verify both core business logic and API-level behaviors without deploying the full application.  


## 6.1 Test Scope
- **Controller Layer**:
    - `SAsssignmentControllerTest`

- **Service Layer**:
    - `AiChatSessionServiceTest`、`AiTutorServiceTest`、`QuizGenerationServiceTest`、`SAssignmentQueryServiceTest`、`SAssignmentServiceTest`、`SFeedbackServiceTest`、`TAssignmentMarkServiceTest`、`TGradingServiceTest`

- **Repository Layer**:
    - `AssignmentRepoTest`、`CourseRepositoryTest`、`FeedbackRepoTest`、`SubmissionRepoTest`

## 6.2 Tools & Frameworks
- **JUnit 5**: Unit and integration testing framework.
- **Mockito**: Mocking framework for dependency isolation. 
- **Spring MockMvc**: Simulates HTTP requests to test controllers without running a full server.
- **JaCoCo**: For code coverage analysis


## 6.3 Coverage Summary
The overall project coverage (as measured by **JaCoCo**) reached approximately:

[//]: # (Example coverage report screenshot:  )

![Coverage Example](./img/coverage-report.png)


Through consistent automated testing and layer-based validation, the team ensured that:
- Core business logic and data persistence behave as expected.
- Controller endpoints return correct HTTP codes and messages under both normal and exceptional cases.
- All key modules (repository, service, and controller) maintain high reliability and testability.


---
# 7. Agile Development

## Sprint 1: Project Foundation & Framework Setup
**Duration:** 13 Oct – 20 Oct 2025  
**Goal:** Establish project backend & frontend frameworks, database schema, and user authentication.

**Highlights:**
- Completed 7 setup tasks (≈ 36 story points).
- Delivered functional registration/login and database structure.
- Tutors praised quick technical setup; dashboards were still static.
- Learned to perform story point estimation before sprint start for accurate tracking.

**Process Reflection:** Transition planned from technical tasks to **user-story-based** items in later sprints to emphasize user value.

## Sprint 2: Core Function Module Development
**Duration:** 20 Oct – 27 Oct 2025  
**Goal:** Connect student dashboard to backend, implement teacher assignment release, and build student course UIs.

**Highlights:**
- Completed 6 work items (≈ 35 story points).
- Demonstrated student dashboard with live data and assignment APIs.
- Front-/back-end collaboration significantly improved.
- Identified need for frontend upload and dynamic data binding.

**Process Reflection:** Burn-down chart failed due to late estimation. Decided to complete all story-point estimations **before Sprint start** and adopt a fully user-story workflow in Sprint 3.

## Sprint 3: Core Feature Delivery & AI Integration
**Duration:** 27 Oct – 2 Nov 2025  
**Goal:** Deliver all core modules and AI-related features, and complete Jira tracking & testing.

**Highlights:**
- Implemented AI Tutor, Intelligent Quiz, Course Modules, Marks & Announcements.
- Completed 148 of 195 story points (planned 128); strong team velocity and coordination.
- Successfully restored a functional burn-down chart with pre-sprint estimation.
- Remaining items (AI Feedback, AI Grading, some part of Testing, Docs) moved back to Backlog for future iteration.

**Process Reflection:**
- Established team velocity baseline (≈ 148 points/week) to avoid over-commitment.
- Reinforced prioritization of documentation and testing tasks within each sprint.
- Demonstrated effective agile feedback loop by carrying unfinished tasks into future planning.

![BrunDown](./img/burndown-chart.png)

## 
Across three sprints, the team showed continuous improvement in process discipline and delivery quality:
- Sprint 1 focused on foundation and team alignment.
- Sprint 2 strengthened backend integration and planning accuracy.
- Sprint 3 delivered core features and AI components while establishing realistic velocity and feedback management.

---


# 8. Incorporation of Advanced Technologies

| Technology | Purpose | Description                                                                                                             |
|--------------------|----------------|-------------------------------------------------------------------------------------------------------------------------|
| **LangChain4j + OpenAI API** | AI Agent & Automated Feedback | Provides intelligent tutoring and feedback through LLM integration, generating context-aware, rubric-aligned responses. |
| **JWT (JSON Web Token)** | Secure Authentication | Enables stateless, token-based authentication with fine-grained role control for students and teachers.                 |
| **Spring Boot 3 Framework** | Backend Foundation | Offers modular backend design, integrated JPA, and simplified configuration management.                                 |
| **Knife4j (OpenAPI UI)** | Visual API Testing | Enables browser-based API exploration and verification without external tools.                                          |
| **PostgreSQL + JPA** | Data Persistence | Ensures reliable data storage and schema consistency for users, assignments, and submissions.                           |
| **React + Vite + React Router** | Frontend Framework | Supports a responsive and modular frontend interface with fast build speed and dynamic routing.                         |
| **AI Code Assistants (GPT / Gemini / Codex)** | Productivity Enhancement | Used during development for code generation, refactoring, and debugging, significantly improving team productivity.     |
| **JUnit Automated Testing (Planned)** | Quality Assurance | Use of JUnit for unit and integration testing to verify core backend logic and improve long-term maintainability.       |

The project demonstrates a balanced and practical use of advanced technologies across both frontend and backend.  
Through integrating AI-powered feedback, secure authentication, modern web frameworks, and automated testing, the team achieved a system that is not only intelligent and interactive but also maintainable and efficient within a realistic student project scope.

---

# 9. Version History & Update Log

The project was continuously developed and updated through **GitHub commits**.  
While no formal version tagging was used, each major milestone was recorded through push history and collaborative updates.

![GitHub Commit History](./img/commit_history.png)

> Full commit history and detailed code updates are available on GitHub:
> https://github.sydney.edu.au/ELEC-5620-MON13-15-GROUP-14/Intelligent-Learning-system


---
