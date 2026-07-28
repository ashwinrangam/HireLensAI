export type ResumeInfo = {
  fileName: string;
  uploadedAt: string;
  parsingStatus: "idle" | "parsing" | "parsed" | "failed";
  parsingMessage: string;
};

export type ResumeVersionStatus = "uploaded" | "parsing" | "parsed" | "failed" | "inactive";

export type ResumeVersion = {
  id: string;
  fileName: string;
  uploadedAt: string;
  fileSize: string;
  status: ResumeVersionStatus;
  isActive: boolean;
  parsingMessage?: string;
};

export type Skill = {
  id: string;
  name: string;
};

export type Experience = {
  id: string;
  title: string;
  company: string;
  startDate: string;
  endDate: string;
  location: string;
  description: string;
};

export type Education = {
  id: string;
  school: string;
  degree: string;
  field: string;
  startDate: string;
  endDate: string;
  description: string;
};

export type Project = {
  id: string;
  name: string;
  description: string;
  techStack: string[];
  linkPlaceholder: string;
};

export type CandidateProfile = {
  name: string;
  headline: string;
  location: string;
  email: string;
  resume: ResumeInfo;
  resumeVersions: ResumeVersion[];
  skills: Skill[];
  experience: Experience[];
  education: Education[];
  projects: Project[];
};

export const mockCandidateProfile: CandidateProfile = {
  name: "Sarah Chen",
  headline: "Product Designer · 5+ years building 0→1 products",
  location: "San Francisco, CA · Open to remote",
  email: "sarah.chen@email.com",
  resume: {
    fileName: "Sarah_Chen_Resume.pdf",
    uploadedAt: "Mar 12, 2026",
    parsingStatus: "parsed",
    parsingMessage: "Resume parsed — 14 skills and 3 roles extracted.",
  },
  resumeVersions: [
    {
      id: "rv-1",
      fileName: "Sarah_Chen_Resume.pdf",
      uploadedAt: "Mar 12, 2026",
      fileSize: "248 KB",
      status: "parsed",
      isActive: true,
      parsingMessage: "Resume parsed — 14 skills and 3 roles extracted.",
    },
    {
      id: "rv-2",
      fileName: "Sarah_Chen_Resume_v2.docx",
      uploadedAt: "Feb 3, 2026",
      fileSize: "312 KB",
      status: "parsed",
      isActive: false,
      parsingMessage: "Resume parsed — 12 skills and 3 roles extracted.",
    },
    {
      id: "rv-3",
      fileName: "Old_Resume_2024.pdf",
      uploadedAt: "Nov 18, 2024",
      fileSize: "198 KB",
      status: "inactive",
      isActive: false,
    },
  ],
  skills: [
    { id: "1", name: "Figma" },
    { id: "2", name: "UX Research" },
    { id: "3", name: "Design Systems" },
    { id: "4", name: "Prototyping" },
    { id: "5", name: "User Testing" },
    { id: "6", name: "Product Strategy" },
    { id: "7", name: "HTML/CSS" },
  ],
  experience: [
    {
      id: "1",
      title: "Senior Product Designer",
      company: "Northwind",
      startDate: "Jan 2022",
      endDate: "Present",
      location: "Remote",
      description:
        "Led design for two 0→1 product launches. Built the design system used across 4 teams and mentored three junior designers.",
    },
    {
      id: "2",
      title: "Product Designer",
      company: "Brightpath",
      startDate: "Jun 2019",
      endDate: "Dec 2021",
      location: "San Francisco, CA",
      description:
        "Owned end-to-end flows for onboarding and billing. Ran weekly user research sessions that shaped the product roadmap.",
    },
  ],
  education: [
    {
      id: "1",
      school: "California College of the Arts",
      degree: "BFA",
      field: "Interaction Design",
      startDate: "2015",
      endDate: "2019",
      description: "Focus on human-computer interaction and visual design fundamentals.",
    },
  ],
  projects: [
    {
      id: "1",
      name: "MatchLens Portfolio",
      description:
        "A case-study site showcasing product design work with interactive prototypes and measurable outcomes.",
      techStack: ["Figma", "Framer", "React"],
      linkPlaceholder: "matchlens.design",
    },
    {
      id: "2",
      name: "HireFlow Research Toolkit",
      description:
        "Lightweight templates and scripts for running moderated usability tests with hiring managers.",
      techStack: ["Notion", "Maze", "TypeScript"],
      linkPlaceholder: "github.com/schen/hireflow-toolkit",
    },
  ],
};
