export type PipelineStage = "shortlisted" | "phone_screen" | "interview" | "offer";

export type ShortlistExplainability = {
  matchedSkills: string[];
  relevantExperience: string;
  strengths: string[];
  gaps: string[];
  recommendationReason: string;
};

export type ShortlistCandidate = {
  id: string;
  name: string;
  roleApplied: string;
  location: string;
  experience: string;
  skills: string[];
  matchScore: number;
  pipelineStage: PipelineStage;
  tags: string[];
  explainability: ShortlistExplainability;
};

export type ShortlistData = {
  jobTitle: string;
  candidates: ShortlistCandidate[];
};

export const PIPELINE_STAGE_LABELS: Record<PipelineStage, string> = {
  shortlisted: "Shortlisted",
  phone_screen: "Phone screen",
  interview: "Interview",
  offer: "Offer",
};

export const PIPELINE_STAGES: PipelineStage[] = [
  "shortlisted",
  "phone_screen",
  "interview",
  "offer",
];

export const mockShortlistData: ShortlistData = {
  jobTitle: "Senior Product Designer",
  candidates: [
    {
      id: "ea-1",
      name: "Sarah Chen",
      roleApplied: "Senior Product Designer",
      location: "San Francisco, CA",
      experience: "5+ years · Product design",
      skills: ["Figma", "UX Research", "Design Systems", "Prototyping"],
      matchScore: 94,
      pipelineStage: "shortlisted",
      tags: [],
      explainability: {
        matchedSkills: ["Figma", "UX Research", "Design Systems", "User Testing"],
        relevantExperience:
          "Led design for two 0→1 product launches at Northwind; built design system adopted by 4 teams.",
        strengths: [
          "Strong design systems leadership",
          "Weekly UX research practice",
          "Senior IC scope with mentorship",
        ],
        gaps: ["Limited WCAG accessibility examples", "Hybrid SF schedule needs confirmation"],
        recommendationReason:
          "Highest overall match — skills, seniority, and launch experience align closely with role requirements.",
      },
    },
    {
      id: "ea-2",
      name: "Michael Park",
      roleApplied: "Senior Product Designer",
      location: "Austin, TX · Remote",
      experience: "4 years · UX/UI design",
      skills: ["Figma", "HTML/CSS", "Prototyping", "User Testing"],
      matchScore: 82,
      pipelineStage: "shortlisted",
      tags: ["Portfolio reviewed"],
      explainability: {
        matchedSkills: ["Figma", "Prototyping", "User Testing"],
        relevantExperience:
          "Owned end-to-end flows for onboarding at Brightpath; component library contributor.",
        strengths: ["Solid prototyping craft", "Cross-functional collaboration", "Remote-ready"],
        gaps: ["Less design systems ownership", "Mid-level vs. senior scope on paper"],
        recommendationReason:
          "Strong craft and research skills; recommend portfolio review to validate senior scope.",
      },
    },
    {
      id: "ea-5",
      name: "Alex Morgan",
      roleApplied: "Senior Product Designer",
      location: "Remote (US)",
      experience: "6 years · Product & UX",
      skills: ["Figma", "Product Strategy", "UX Research", "HTML/CSS"],
      matchScore: 79,
      pipelineStage: "shortlisted",
      tags: [],
      explainability: {
        matchedSkills: ["Figma", "Product Strategy", "UX Research"],
        relevantExperience:
          "Hybrid product/design role with ML product surfaces; strong stakeholder management.",
        strengths: ["Product thinking depth", "Research-driven decisions", "Remote US timezone"],
        gaps: ["Primary background in ML products not pure design", "Portfolio skews technical"],
        recommendationReason:
          "Good strategic fit for design-led product team; verify visual craft in interview.",
      },
    },
    {
      id: "ea-4",
      name: "Jordan Lee",
      roleApplied: "Senior Product Designer",
      location: "Chicago, IL",
      experience: "3 years · Product design",
      skills: ["Figma", "UX Research", "SQL"],
      matchScore: 71,
      pipelineStage: "shortlisted",
      tags: [],
      explainability: {
        matchedSkills: ["Figma", "UX Research"],
        relevantExperience: "B2B SaaS product design with analytics-informed roadmap work.",
        strengths: ["Data-informed design", "Stakeholder management", "B2B domain familiarity"],
        gaps: ["Below target seniority", "Limited 0→1 launch experience", "Location mismatch"],
        recommendationReason:
          "Backup candidate — solid fundamentals but seniority and launch depth below top picks.",
      },
    },
  ],
};

export const emptyShortlistData: ShortlistData = {
  jobTitle: "",
  candidates: [],
};
