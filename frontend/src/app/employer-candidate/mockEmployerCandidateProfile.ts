import type { ApplicantStatus } from "../employer-dashboard/mockEmployerDashboard";

export type ResumeParsingStatus = "parsing" | "parsed" | "failed";

export type CandidateResumeInfo = {
  fileName: string;
  uploadedAt: string;
  parsingStatus: ResumeParsingStatus;
  parsingMessage: string;
};

export type CandidateScoreBreakdown = {
  skills: number;
  experience: number;
  seniority: number;
  location: number;
  education: number;
};

export type EmployerCandidateProfile = {
  id: string;
  name: string;
  email: string;
  headline: string;
  location: string;
  appliedRole: string;
  applicationStatus: ApplicantStatus;
  resume: CandidateResumeInfo;
  overallScore: number;
  scoreBreakdown: CandidateScoreBreakdown;
  aiSummary: {
    summary: string;
    strengths: string[];
    gaps: string[];
    nextSteps: string[];
  };
  ranking: {
    position: number;
    totalCandidates: number;
    jobTitle: string;
    explanation: string;
  };
};

export const mockEmployerCandidateProfiles: EmployerCandidateProfile[] = [
  {
    id: "ea-1",
    name: "Sarah Chen",
    email: "sarah.chen@email.com",
    headline: "Product Designer · 5+ years building 0→1 products",
    location: "San Francisco, CA · Open to remote",
    appliedRole: "Senior Product Designer",
    applicationStatus: "reviewing",
    resume: {
      fileName: "Sarah_Chen_Resume.pdf",
      uploadedAt: "Mar 10, 2026",
      parsingStatus: "parsed",
      parsingMessage: "Resume parsed — 14 skills and 3 roles extracted.",
    },
    overallScore: 94,
    scoreBreakdown: { skills: 96, experience: 92, seniority: 95, location: 88, education: 90 },
    aiSummary: {
      summary:
        "Sarah brings strong 0→1 product design experience with a proven design systems background. Her portfolio shows measurable outcomes across onboarding and core product flows.",
      strengths: [
        "Design systems leadership across multiple teams",
        "UX research practice with weekly user sessions",
        "Strong Figma and prototyping craft",
      ],
      gaps: ["Limited explicit accessibility (WCAG) project examples", "No backend/API collaboration examples in resume"],
      nextSteps: [
        "Schedule portfolio review focused on Northwind launch",
        "Confirm availability for hybrid SF schedule",
        "Request case study on design system adoption metrics",
      ],
    },
    ranking: {
      position: 1,
      totalCandidates: 34,
      jobTitle: "Senior Product Designer",
      explanation:
        "Ranked #1 of 34 applicants. AI score reflects strongest overlap on design systems, senior IC scope, and product launch experience. Employer review recommended before advancing to interview.",
    },
  },
  {
    id: "ea-2",
    name: "Michael Park",
    email: "michael.park@email.com",
    headline: "Frontend Engineer · React & TypeScript specialist",
    location: "Austin, TX · Remote preferred",
    appliedRole: "Frontend Engineer",
    applicationStatus: "new",
    resume: {
      fileName: "Michael_Park_Resume.pdf",
      uploadedAt: "Mar 11, 2026",
      parsingStatus: "parsed",
      parsingMessage: "Resume parsed — 11 skills and 4 roles extracted.",
    },
    overallScore: 88,
    scoreBreakdown: { skills: 90, experience: 85, seniority: 88, location: 82, education: 84 },
    aiSummary: {
      summary:
        "Michael is a solid mid-level frontend engineer with deep React and TypeScript experience. Strong contributor on component libraries and performance-sensitive UI work.",
      strengths: ["React and TypeScript proficiency", "Component architecture experience", "Remote collaboration track record"],
      gaps: ["Limited Node.js backend depth", "No formal design system ownership"],
      nextSteps: ["Technical screen on React patterns", "Review GitHub portfolio links", "Assess system design readiness"],
    },
    ranking: {
      position: 2,
      totalCandidates: 28,
      jobTitle: "Frontend Engineer",
      explanation:
        "Ranked #2 of 28 applicants. Strong skills match; slightly below top candidate on full-stack breadth. AI-assisted ranking — employer may override based on team needs.",
    },
  },
  {
    id: "ea-3",
    name: "Priya Taylor",
    email: "priya.taylor@email.com",
    headline: "Staff Engineer · Distributed systems & cloud",
    location: "Seattle, WA · Hybrid",
    appliedRole: "Staff Software Engineer",
    applicationStatus: "interview",
    resume: {
      fileName: "Priya_Taylor_Resume.pdf",
      uploadedAt: "Mar 7, 2026",
      parsingStatus: "parsed",
      parsingMessage: "Resume parsed — 16 skills and 5 roles extracted.",
    },
    overallScore: 83,
    scoreBreakdown: { skills: 80, experience: 88, seniority: 85, location: 78, education: 86 },
    aiSummary: {
      summary:
        "Priya has extensive backend and infrastructure experience with Go and Kubernetes. Well-suited for staff-level scope with mentorship and cross-team influence.",
      strengths: ["Go and Kubernetes production experience", "Staff-level scope on prior roles", "AWS cloud architecture"],
      gaps: ["Frontend exposure limited", "Staff role at current company is platform-focused vs. product"],
      nextSteps: ["Panel interview with engineering leads", "Deep dive on system design examples", "Reference check on mentorship impact"],
    },
    ranking: {
      position: 3,
      totalCandidates: 19,
      jobTitle: "Staff Software Engineer",
      explanation:
        "Ranked #3 of 19 applicants. Strong seniority signal; skills gap on specific stack preferences lowered score vs. top two. Review recommended.",
    },
  },
  {
    id: "ea-4",
    name: "Jordan Lee",
    email: "jordan@northwind.io",
    headline: "Product Manager · B2B SaaS",
    location: "Chicago, IL",
    appliedRole: "Product Manager",
    applicationStatus: "new",
    resume: {
      fileName: "Jordan_Lee_Resume.docx",
      uploadedAt: "Mar 12, 2026",
      parsingStatus: "parsed",
      parsingMessage: "Resume parsed — 9 skills and 3 roles extracted.",
    },
    overallScore: 76,
    scoreBreakdown: { skills: 78, experience: 74, seniority: 76, location: 65, education: 80 },
    aiSummary: {
      summary:
        "Jordan shows solid product management fundamentals with SQL analytics and roadmap ownership. B2B SaaS background aligns with company stage.",
      strengths: ["Product strategy and roadmap execution", "SQL and data-informed decisions", "Stakeholder management"],
      gaps: ["Limited 0→1 launch experience", "Hybrid Chicago location may require relocation discussion"],
      nextSteps: ["Product case study review", "Assess analytics depth in interview", "Clarify location flexibility"],
    },
    ranking: {
      position: 5,
      totalCandidates: 41,
      jobTitle: "Product Manager",
      explanation:
        "Ranked #5 of 41 applicants. Moderate fit — experience level matches but location and launch depth are weaker signals than top-ranked candidates.",
    },
  },
  {
    id: "ea-5",
    name: "Alex Morgan",
    email: "alex.morgan@email.com",
    headline: "ML Engineer · Applied AI & MLOps",
    location: "Remote (US)",
    appliedRole: "ML Engineer",
    applicationStatus: "reviewing",
    resume: {
      fileName: "Alex_Morgan_Resume.pdf",
      uploadedAt: "Mar 9, 2026",
      parsingStatus: "parsed",
      parsingMessage: "Resume parsed — 13 skills and 4 roles extracted.",
    },
    overallScore: 91,
    scoreBreakdown: { skills: 93, experience: 90, seniority: 88, location: 95, education: 92 },
    aiSummary: {
      summary:
        "Alex combines strong Python ML engineering with production AWS deployment experience. Research background supports experimentation-heavy roles.",
      strengths: ["Python and ML pipeline expertise", "AWS production deployments", "Remote-ready with US timezone overlap"],
      gaps: ["Limited product-facing ML UX work", "No PhD — may matter for research-heavy teams"],
      nextSteps: ["ML system design interview", "Review published work or Kaggle profile", "Assess collaboration with product/design"],
    },
    ranking: {
      position: 1,
      totalCandidates: 12,
      jobTitle: "ML Engineer",
      explanation:
        "Ranked #1 of 12 applicants. Highest skills and education alignment for this role. AI ranking is advisory — confirm team fit in interview.",
    },
  },
];

export function getEmployerCandidateById(id: string): EmployerCandidateProfile | undefined {
  return mockEmployerCandidateProfiles.find((c) => c.id === id);
}

export function getScoreLevel(score: number): "high" | "medium" | "low" {
  if (score >= 85) return "high";
  if (score >= 70) return "medium";
  return "low";
}

export function getScoreLevelStyles(level: "high" | "medium" | "low") {
  switch (level) {
    case "high":
      return { ring: "border-[#3d7a52]/40 bg-[#eaf2ec]", text: "text-[#1a3d2e]", bar: "bg-[#3d7a52]" };
    case "medium":
      return { ring: "border-amber-300/60 bg-amber-50", text: "text-amber-900", bar: "bg-amber-500" };
    case "low":
      return { ring: "border-border bg-muted/30", text: "text-foreground/60", bar: "bg-foreground/35" };
  }
}
