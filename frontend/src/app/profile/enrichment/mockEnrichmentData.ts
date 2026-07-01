export type EnrichmentItemStatus = "pending" | "accepted" | "rejected" | "edited";

export type DetectedSkill = {
  id: string;
  name: string;
  confidence: number;
  status: EnrichmentItemStatus;
  editedName?: string;
};

export type DetectedProject = {
  id: string;
  name: string;
  description: string;
  techStack: string[];
  status: EnrichmentItemStatus;
  editedName?: string;
  editedDescription?: string;
};

export type SeniorityStatus = "pending" | "confirmed" | "changed";

export type DetectedSeniority = {
  level: string;
  confidence: number;
  status: SeniorityStatus;
  selectedLevel?: string;
};

export type DetectedTechnology = {
  id: string;
  name: string;
  status: EnrichmentItemStatus;
  editedName?: string;
};

export type TechnologyGroup = {
  id: string;
  category: string;
  items: DetectedTechnology[];
};

export type ProfileGapType =
  | "missing_skill"
  | "missing_dates"
  | "unclear_experience"
  | "incomplete_education";

export type ProfileGapStatus = "open" | "resolved" | "ignored";

export type ProfileGap = {
  id: string;
  type: ProfileGapType;
  title: string;
  description: string;
  status: ProfileGapStatus;
};

export type EnrichmentData = {
  skills: DetectedSkill[];
  projects: DetectedProject[];
  seniority: DetectedSeniority;
  technologies: TechnologyGroup[];
  gaps: ProfileGap[];
};

export const SENIORITY_OPTIONS = ["Entry", "Mid-level", "Senior", "Lead", "Executive"];

export const mockEnrichmentData: EnrichmentData = {
  skills: [
    { id: "ds-1", name: "Design Systems", confidence: 0.92, status: "pending" },
    { id: "ds-2", name: "Accessibility (WCAG)", confidence: 0.78, status: "pending" },
    { id: "ds-3", name: "User Interviews", confidence: 0.85, status: "pending" },
    { id: "ds-4", name: "A/B Testing", confidence: 0.71, status: "pending" },
  ],
  projects: [
    {
      id: "dp-1",
      name: "Northwind Design System",
      description:
        "Built a component library and documentation site adopted by 4 product teams, reducing design-to-dev handoff time by 35%.",
      techStack: ["Figma", "Storybook", "React"],
      status: "pending",
    },
    {
      id: "dp-2",
      name: "Onboarding Flow Redesign",
      description:
        "Redesigned self-serve onboarding based on 12 user interviews, improving activation rate from 42% to 61%.",
      techStack: ["Figma", "Maze", "Amplitude"],
      status: "pending",
    },
  ],
  seniority: {
    level: "Senior",
    confidence: 0.88,
    status: "pending",
  },
  technologies: [
    {
      id: "tg-1",
      category: "Design tools",
      items: [
        { id: "dt-1", name: "Figma", status: "pending" },
        { id: "dt-2", name: "FigJam", status: "pending" },
        { id: "dt-3", name: "Principle", status: "pending" },
      ],
    },
    {
      id: "tg-2",
      category: "Research & testing",
      items: [
        { id: "dt-4", name: "Maze", status: "pending" },
        { id: "dt-5", name: "UserTesting", status: "pending" },
      ],
    },
    {
      id: "tg-3",
      category: "Frameworks & code",
      items: [
        { id: "dt-6", name: "React", status: "pending" },
        { id: "dt-7", name: "HTML/CSS", status: "pending" },
        { id: "dt-8", name: "Tailwind CSS", status: "pending" },
      ],
    },
  ],
  gaps: [
    {
      id: "gap-1",
      type: "missing_skill",
      title: "Missing skill: Prototyping tools",
      description: "Your resume mentions interactive prototypes but no specific tool (Framer, ProtoPie) was detected.",
      status: "open",
    },
    {
      id: "gap-2",
      type: "missing_dates",
      title: "Missing end date — Brightpath role",
      description: "The Product Designer role at Brightpath has a start date but the end date format was unclear.",
      status: "open",
    },
    {
      id: "gap-3",
      type: "unclear_experience",
      title: "Unclear scope — Northwind launch",
      description: "The 0→1 product launch bullet doesn't specify team size or your individual contribution.",
      status: "open",
    },
    {
      id: "gap-4",
      type: "incomplete_education",
      title: "Incomplete education — CCA",
      description: "Degree field is listed but GPA, honors, or relevant coursework is missing.",
      status: "open",
    },
  ],
};

export const emptyEnrichmentData: EnrichmentData = {
  skills: [],
  projects: [],
  seniority: { level: "", confidence: 0, status: "pending" },
  technologies: [],
  gaps: [],
};
