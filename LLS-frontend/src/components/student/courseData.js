export const FALLBACK_COURSE = {
  id: "0",
  code: "COURSE",
  title: "Course Overview",
  term: "Current Semester",
  announcements: [
    {
      id: "fallback-announcement",
      title: "No announcements yet",
      preview: "Check back soon for updates from your instructor.",
      postedAt: "Pending",
      postedBy: "Course Staff",
      initials: "CS",
      sections: "All Sections",
      read: true,
    },
  ],
  overview: {
    intro:
      "Use this space to explore modules, assessments, and announcements as they become available.",
    notice:
      "Announcements will appear here once published by your teaching team.",
  },
  assignments: [],
  grading: {
    groups: [],
    footnote: "Weighting details will be published once available.",
  },
  instructorName: "Course Staff",
  createdAt: null,
};

export const COURSE_LIBRARY = {
  "1": {
    ...FALLBACK_COURSE,
    id: "1",
    code: "ELEC5620",
    title: "Model based Software Engineering",
    term: "Semester 2 2025",
  },
};

export function resolveCourse(courseId, courseDetail) {
  const template = COURSE_LIBRARY[courseId ?? ""] ?? null;
  const base =
    template != null
      ? { ...template, _isPlaceholder: true }
      : {
          ...FALLBACK_COURSE,
          id: courseId ?? FALLBACK_COURSE.id,
          _isPlaceholder: true,
        };

  if (!courseDetail) {
    return base;
  }

  const titleText =
    typeof courseDetail.title === "string"
      ? courseDetail.title.trim()
      : null;
  const codePattern = /([A-Za-z]{3,})[\s\-]*(\d{3,})/;
  const contiguousPattern = /[A-Za-z]{3,}\d{3,}/;
  const flexibleMatch =
    titleText != null ? titleText.match(codePattern) : null;
  const contiguousMatch =
    titleText != null ? titleText.match(contiguousPattern) : null;
  const inferredCode =
    (flexibleMatch ? `${flexibleMatch[1]}${flexibleMatch[2]}` : null) ??
    contiguousMatch?.[0] ??
    null;
  const derivedCode =
    courseDetail.code ??
    courseDetail.courseCode ??
    courseDetail.course_code ??
    courseDetail.shortCode ??
    courseDetail.shortName ??
    inferredCode ??
    (titleText ? titleText.split(/\s+/)[0] : null);

  const derivedTerm =
    courseDetail.term ??
    courseDetail.semester ??
    courseDetail.termName ??
    courseDetail.session ??
    null;

  const fallbackCode = template?.code ?? FALLBACK_COURSE.code;
  const fallbackTerm = template?.term ?? FALLBACK_COURSE.term;

  return {
    ...base,
    id: courseDetail.id ?? base.id,
    title: courseDetail.title ?? base.title,
    code: derivedCode ?? fallbackCode,
    term: derivedTerm ?? fallbackTerm,
    overview: {
      ...base.overview,
      intro: courseDetail.description ?? base.overview.intro,
    },
    instructorName: courseDetail.instructorName ?? base.instructorName,
    createdAt: courseDetail.createdAt ?? base.createdAt,
    description: courseDetail.description ?? base.description,
    _isPlaceholder: false,
  };
}

export function stripLeadingCourseCode(title, code) {
  if (!title) {
    return title ?? "";
  }
  if (!code) {
    return `${title}`.trim();
  }

  const titleText = `${title}`.trim();
  const codeText = `${code}`.trim();
  if (!titleText.length || !codeText.length) {
    return titleText;
  }

  const escaped = codeText.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
  const pattern = new RegExp(`^${escaped}(?:\\b|[\\s\\-:,_])*`, "i");
  const segments = codeText.match(/[A-Za-z]+|\d+/g);
  const flexiblePattern =
    segments && segments.length > 1
      ? new RegExp(
          `^${segments.map((segment) =>
            segment.replace(/[.*+?^${}()|[\]\\]/g, "\\$&")
          ).join("[\\s\\-]*")}(?:\\b|[\\s\\-:,_])*`,
          "i"
        )
      : null;

  let stripped = null;
  if (pattern.test(titleText)) {
    stripped = titleText.replace(pattern, "").trim();
  } else if (flexiblePattern?.test(titleText)) {
    stripped = titleText.replace(flexiblePattern, "").trim();
  }

  if (stripped == null || stripped.length === 0) {
    return titleText;
  }
  return stripped;
}
