export type OpenJobStatus = "open" | "paused" | "draft";

export type OpenJob = {
  id: string;
  title: string;
  status: OpenJobStatus;
  applicantCount: number;
  postedAt: string;
};

export type ApplicantStatus = "new" | "reviewing" | "interview" | "offered" | "rejected";

export type RecentApplicant = {
  id: string;
  name: string;
  roleApplied: string;
  status: ApplicantStatus;
  matchPercentage: number;
};

export type AiInsightType = "top_match" | "hard_to_fill" | "missing_skill" | "pipeline";

export type AiInsight = {
  id: string;
  type: AiInsightType;
  title: string;
  description: string;
};

export type EmployerDashboardData = {
  openJobCount: number;
  totalApplicants: number;
  recentJobs: OpenJob[];
  recentApplicants: RecentApplicant[];
  aiInsights: AiInsight[];
};

export const JOB_STATUS_LABELS: Record<OpenJobStatus, string> = {
  open: "Open",
  paused: "Paused",
  draft: "Draft",
};

export const APPLICANT_STATUS_LABELS: Record<ApplicantStatus, string> = {
  new: "New",
  reviewing: "Reviewing",
  interview: "Interview",
  offered: "Offered",
  rejected: "Rejected",
};

export const mockEmployerDashboardData: EmployerDashboardData = {
  openJobCount: 8,
  totalApplicants: 142,
  recentJobs: [
    { id: "ej-1", title: "Senior Product Designer", status: "open", applicantCount: 34, postedAt: "Mar 8, 2026" },
    { id: "ej-2", title: "Frontend Engineer", status: "open", applicantCount: 28, postedAt: "Mar 5, 2026" },
    { id: "ej-3", title: "Staff Software Engineer", status: "open", applicantCount: 19, postedAt: "Feb 28, 2026" },
    { id: "ej-4", title: "Product Manager", status: "paused", applicantCount: 41, postedAt: "Feb 20, 2026" },
    { id: "ej-5", title: "ML Engineer", status: "open", applicantCount: 12, postedAt: "Feb 14, 2026" },
  ],
  recentApplicants: [
    { id: "ea-1", name: "Sarah Chen", roleApplied: "Senior Product Designer", status: "reviewing", matchPercentage: 94 },
    { id: "ea-2", name: "Michael Park", roleApplied: "Frontend Engineer", status: "new", matchPercentage: 88 },
    { id: "ea-3", name: "Priya Taylor", roleApplied: "Staff Software Engineer", status: "interview", matchPercentage: 83 },
    { id: "ea-4", name: "Jordan Lee", roleApplied: "Product Manager", status: "new", matchPercentage: 76 },
    { id: "ea-5", name: "Alex Morgan", roleApplied: "ML Engineer", status: "reviewing", matchPercentage: 91 },
  ],
  aiInsights: [
    {
      id: "ins-1",
      type: "top_match",
      title: "Top matching candidate",
      description: "Sarah Chen (94% match) for Senior Product Designer — strong design systems and UX research overlap.",
    },
    {
      id: "ins-2",
      type: "hard_to_fill",
      title: "Hard-to-fill role",
      description: "Staff Software Engineer has 40% fewer qualified applicants than similar roles. Consider broadening location or seniority.",
    },
    {
      id: "ins-3",
      type: "missing_skill",
      title: "Missing skills in pipeline",
      description: "Kubernetes experience is underrepresented across Backend applicants — 62% gap vs. job requirements.",
    },
    {
      id: "ins-4",
      type: "pipeline",
      title: "Pipeline recommendation",
      description: "Move 3 candidates from Frontend Engineer shortlist to interview — AI confidence above 85% for culture and skills fit.",
    },
  ],
};

export const emptyEmployerDashboardData: EmployerDashboardData = {
  openJobCount: 0,
  totalApplicants: 0,
  recentJobs: [],
  recentApplicants: [],
  aiInsights: [],
};
