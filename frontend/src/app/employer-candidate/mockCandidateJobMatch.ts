export type MatchGapType =
  | "missing_skill"
  | "experience_mismatch"
  | "seniority_mismatch"
  | "location_mismatch"
  | "incomplete_profile";

export type SkillOverlap = {
  percentage: number;
  matching: string[];
  partial: string[];
  missing: string[];
};

export type MatchGap = {
  id: string;
  type: MatchGapType;
  title: string;
  explanation: string;
};

export type RecommendationType =
  | "interview_focus"
  | "training"
  | "follow_up_question"
  | "next_stage";

export type MatchRecommendation = {
  id: string;
  type: RecommendationType;
  title: string;
  description: string;
};

export type MatchBreakdownExtended = {
  skills: number;
  experience: number;
  seniority: number;
  domain: number;
  location: number;
};

export type CandidateJobMatch = {
  candidateId: string;
  jobTitle: string;
  overallScore: number;
  skillOverlap: SkillOverlap;
  gaps: MatchGap[];
  recommendations: MatchRecommendation[];
  breakdown: MatchBreakdownExtended;
};

export const GAP_TYPE_LABELS: Record<MatchGapType, string> = {
  missing_skill: "Missing skill",
  experience_mismatch: "Experience mismatch",
  seniority_mismatch: "Seniority mismatch",
  location_mismatch: "Location mismatch",
  incomplete_profile: "Incomplete profile",
};

export const RECOMMENDATION_TYPE_LABELS: Record<RecommendationType, string> = {
  interview_focus: "Interview focus",
  training: "Training need",
  follow_up_question: "Follow-up question",
  next_stage: "Next stage",
};

const MATCH_DATA: Record<string, CandidateJobMatch> = {
  "ea-1": {
    candidateId: "ea-1",
    jobTitle: "Senior Product Designer",
    overallScore: 94,
    skillOverlap: {
      percentage: 82,
      matching: ["Figma", "UX Research", "Design Systems", "Prototyping", "User Testing"],
      partial: ["HTML/CSS", "Product Strategy"],
      missing: ["Accessibility (WCAG)", "Framer"],
    },
    gaps: [
      {
        id: "g1",
        type: "missing_skill",
        title: "Accessibility (WCAG)",
        explanation: "Job requires WCAG compliance experience; not explicitly demonstrated in resume or portfolio.",
      },
      {
        id: "g2",
        type: "experience_mismatch",
        title: "Enterprise B2B depth",
        explanation: "Role emphasises enterprise workflows; candidate's recent work is primarily B2B SaaS at smaller scale.",
      },
      {
        id: "g3",
        type: "location_mismatch",
        title: "Hybrid SF schedule",
        explanation: "Role is hybrid in San Francisco 3 days/week; candidate prefers remote-first but is open to hybrid.",
      },
    ],
    recommendations: [
      {
        id: "r1",
        type: "interview_focus",
        title: "Portfolio deep-dive on design system",
        description: "Ask Sarah to walk through Northwind design system adoption metrics and cross-team rollout.",
      },
      {
        id: "r2",
        type: "follow_up_question",
        title: "Clarify accessibility approach",
        description: "How has she incorporated WCAG standards in recent projects, even if not labelled explicitly?",
      },
      {
        id: "r3",
        type: "next_stage",
        title: "Advance to portfolio review",
        description: "Strong overall fit — recommend moving to structured portfolio interview with design lead.",
      },
    ],
    breakdown: { skills: 96, experience: 92, seniority: 95, domain: 90, location: 88 },
  },
  "ea-2": {
    candidateId: "ea-2",
    jobTitle: "Frontend Engineer",
    overallScore: 88,
    skillOverlap: {
      percentage: 75,
      matching: ["React", "TypeScript", "HTML/CSS"],
      partial: ["Node.js"],
      missing: ["GraphQL", "Testing (Cypress)"],
    },
    gaps: [
      {
        id: "g1",
        type: "missing_skill",
        title: "GraphQL",
        explanation: "Job listing lists GraphQL as preferred; no GraphQL projects found in candidate profile.",
      },
      {
        id: "g2",
        type: "seniority_mismatch",
        title: "Mid vs. senior scope",
        explanation: "Candidate reads as solid mid-level; role may expect more architecture ownership.",
      },
    ],
    recommendations: [
      {
        id: "r1",
        type: "interview_focus",
        title: "React architecture patterns",
        description: "Assess component library design and state management approach in technical screen.",
      },
      {
        id: "r2",
        type: "training",
        title: "GraphQL onboarding",
        description: "If hired, plan GraphQL ramp-up — candidate shows strong fundamentals that transfer quickly.",
      },
      {
        id: "r3",
        type: "next_stage",
        title: "Schedule technical screen",
        description: "Skills overlap is strong enough to proceed to live coding session.",
      },
    ],
    breakdown: { skills: 90, experience: 85, seniority: 88, domain: 82, location: 82 },
  },
  "ea-3": {
    candidateId: "ea-3",
    jobTitle: "Staff Software Engineer",
    overallScore: 83,
    skillOverlap: {
      percentage: 68,
      matching: ["Go", "Kubernetes", "AWS"],
      partial: ["React", "PostgreSQL"],
      missing: ["Terraform", "Python"],
    },
    gaps: [
      {
        id: "g1",
        type: "missing_skill",
        title: "Terraform",
        explanation: "Infrastructure-as-code with Terraform is listed as required; candidate uses alternative tooling.",
      },
      {
        id: "g2",
        type: "experience_mismatch",
        title: "Product engineering vs. platform",
        explanation: "Recent role is platform-focused; this staff role spans product-facing services.",
      },
      {
        id: "g3",
        type: "location_mismatch",
        title: "Seattle hybrid",
        explanation: "Role expects 2 days on-site in Seattle; confirm relocation or commute flexibility.",
      },
    ],
    recommendations: [
      {
        id: "r1",
        type: "interview_focus",
        title: "System design panel",
        description: "Evaluate distributed systems design and cross-team technical leadership.",
      },
      {
        id: "r2",
        type: "follow_up_question",
        title: "Terraform familiarity",
        description: "Has she worked with IaC tools adjacent to Terraform that would shorten ramp-up?",
      },
      {
        id: "r3",
        type: "next_stage",
        title: "Panel interview recommended",
        description: "Seniority aligns — proceed to staff panel with architecture deep-dive.",
      },
    ],
    breakdown: { skills: 80, experience: 88, seniority: 85, domain: 78, location: 78 },
  },
  "ea-4": {
    candidateId: "ea-4",
    jobTitle: "Product Manager",
    overallScore: 76,
    skillOverlap: {
      percentage: 58,
      matching: ["Product Strategy", "SQL"],
      partial: ["Roadmap planning", "Stakeholder management"],
      missing: ["0→1 launch experience", "A/B testing"],
    },
    gaps: [
      {
        id: "g1",
        type: "missing_skill",
        title: "0→1 product launch",
        explanation: "Role requires greenfield product experience; candidate's background is mostly iteration on existing products.",
      },
      {
        id: "g2",
        type: "location_mismatch",
        title: "Chicago hybrid",
        explanation: "Office is in Chicago hybrid; candidate has not indicated willingness to relocate.",
      },
      {
        id: "g3",
        type: "incomplete_profile",
        title: "Missing portfolio link",
        explanation: "No case study or portfolio URL attached — limits validation of product decision-making.",
      },
    ],
    recommendations: [
      {
        id: "r1",
        type: "follow_up_question",
        title: "Request case study",
        description: "Ask Jordan to share a written case study on a roadmap decision with measurable outcome.",
      },
      {
        id: "r2",
        type: "interview_focus",
        title: "Analytics and prioritisation",
        description: "Probe SQL-driven prioritisation examples in product case interview.",
      },
      {
        id: "r3",
        type: "training",
        title: "Launch playbook exposure",
        description: "If advancing, pair with PM mentor on 0→1 launch framework during probation.",
      },
    ],
    breakdown: { skills: 78, experience: 74, seniority: 76, domain: 72, location: 65 },
  },
  "ea-5": {
    candidateId: "ea-5",
    jobTitle: "ML Engineer",
    overallScore: 91,
    skillOverlap: {
      percentage: 88,
      matching: ["Python", "Machine Learning", "AWS"],
      partial: ["MLOps", "TensorFlow"],
      missing: ["PyTorch production", "LLM fine-tuning"],
    },
    gaps: [
      {
        id: "g1",
        type: "missing_skill",
        title: "LLM fine-tuning",
        explanation: "Role increasingly involves LLM work; candidate's experience is classical ML focused.",
      },
      {
        id: "g2",
        type: "experience_mismatch",
        title: "Product-facing ML",
        explanation: "Limited examples of ML features shipped to end users vs. internal analytics models.",
      },
    ],
    recommendations: [
      {
        id: "r1",
        type: "interview_focus",
        title: "ML system design",
        description: "Cover training pipeline, deployment, monitoring, and failure modes in production.",
      },
      {
        id: "r2",
        type: "next_stage",
        title: "Advance to onsite",
        explanation: "Top-ranked candidate — recommend onsite with ML team and product partner.",
      },
      {
        id: "r3",
        type: "training",
        title: "LLM upskilling path",
        description: "Plan LLM module onboarding if team pivots toward generative AI use cases.",
      },
    ],
    breakdown: { skills: 93, experience: 90, seniority: 88, domain: 91, location: 95 },
  },
};

export function getCandidateJobMatch(candidateId: string): CandidateJobMatch | undefined {
  return MATCH_DATA[candidateId];
}

export const emptyCandidateJobMatch: CandidateJobMatch = {
  candidateId: "",
  jobTitle: "",
  overallScore: 0,
  skillOverlap: { percentage: 0, matching: [], partial: [], missing: [] },
  gaps: [],
  recommendations: [],
  breakdown: { skills: 0, experience: 0, seniority: 0, domain: 0, location: 0 },
};
