export type RemoteStatus = "remote" | "hybrid" | "onsite";

export type ExperienceLevel = "entry" | "junior" | "mid" | "senior" | "lead" | "architect";

export type JobListing = {
  id: string;
  title: string;
  company: string;
  location: string;
  salaryMin: number;
  salaryMax: number;
  skills: string[];
  experienceLevel: ExperienceLevel;
  remoteStatus: RemoteStatus;
};

export const REMOTE_OPTIONS: { value: RemoteStatus; label: string }[] = [
  { value: "remote", label: "Remote" },
  { value: "hybrid", label: "Hybrid" },
  { value: "onsite", label: "On-site" },
];

export const EXPERIENCE_OPTIONS: { value: ExperienceLevel; label: string }[] = [
  { value: "entry", label: "Entry" },
  { value: "junior", label: "Junior" },
  { value: "mid", label: "Mid" },
  { value: "senior", label: "Senior" },
  { value: "lead", label: "Lead" },
  { value: "architect", label: "Architect" },
];

export const ALL_SKILLS = [
  "React",
  "TypeScript",
  "Node.js",
  "Python",
  "Figma",
  "UX Research",
  "AWS",
  "PostgreSQL",
  "Product Strategy",
  "Design Systems",
  "Go",
  "Kubernetes",
  "Machine Learning",
  "SQL",
  "Java",
];

export const mockJobListings: JobListing[] = [
  {
    id: "job-1",
    title: "Senior Product Designer",
    company: "Northwind Labs",
    location: "San Francisco, CA",
    salaryMin: 140000,
    salaryMax: 175000,
    skills: ["Figma", "UX Research", "Design Systems"],
    experienceLevel: "senior",
    remoteStatus: "hybrid",
  },
  {
    id: "job-2",
    title: "Frontend Engineer",
    company: "Brightpath",
    location: "Austin, TX",
    salaryMin: 120000,
    salaryMax: 155000,
    skills: ["React", "TypeScript", "Node.js"],
    experienceLevel: "mid",
    remoteStatus: "remote",
  },
  {
    id: "job-3",
    title: "Staff Software Engineer",
    company: "Cloudscale",
    location: "Seattle, WA",
    salaryMin: 180000,
    salaryMax: 220000,
    skills: ["Go", "Kubernetes", "AWS"],
    experienceLevel: "lead",
    remoteStatus: "hybrid",
  },
  {
    id: "job-4",
    title: "Junior UX Designer",
    company: "Pixel & Co",
    location: "New York, NY",
    salaryMin: 70000,
    salaryMax: 90000,
    skills: ["Figma", "UX Research"],
    experienceLevel: "junior",
    remoteStatus: "onsite",
  },
  {
    id: "job-5",
    title: "ML Engineer",
    company: "DataForge AI",
    location: "Remote (US)",
    salaryMin: 150000,
    salaryMax: 190000,
    skills: ["Python", "Machine Learning", "AWS"],
    experienceLevel: "senior",
    remoteStatus: "remote",
  },
  {
    id: "job-6",
    title: "Product Manager",
    company: "Launchpad",
    location: "Chicago, IL",
    salaryMin: 130000,
    salaryMax: 160000,
    skills: ["Product Strategy", "SQL"],
    experienceLevel: "mid",
    remoteStatus: "hybrid",
  },
  {
    id: "job-7",
    title: "Solutions Architect",
    company: "Enterprise Grid",
    location: "Boston, MA",
    salaryMin: 170000,
    salaryMax: 210000,
    skills: ["AWS", "Java", "PostgreSQL"],
    experienceLevel: "architect",
    remoteStatus: "remote",
  },
  {
    id: "job-8",
    title: "Design Intern",
    company: "Studio Nova",
    location: "Los Angeles, CA",
    salaryMin: 45000,
    salaryMax: 55000,
    skills: ["Figma"],
    experienceLevel: "entry",
    remoteStatus: "onsite",
  },
  {
    id: "job-9",
    title: "Full Stack Developer",
    company: "Stackline",
    location: "Denver, CO",
    salaryMin: 110000,
    salaryMax: 140000,
    skills: ["React", "TypeScript", "PostgreSQL", "Node.js"],
    experienceLevel: "mid",
    remoteStatus: "remote",
  },
  {
    id: "job-10",
    title: "Engineering Lead",
    company: "Orbit Systems",
    location: "San Francisco, CA",
    salaryMin: 190000,
    salaryMax: 240000,
    skills: ["Go", "Kubernetes", "React"],
    experienceLevel: "lead",
    remoteStatus: "hybrid",
  },
];

export type JobFilters = {
  location: string;
  remote: RemoteStatus[];
  salaryMin: string;
  salaryMax: string;
  skills: string[];
  experience: ExperienceLevel[];
};

export const defaultJobFilters: JobFilters = {
  location: "",
  remote: [],
  salaryMin: "",
  salaryMax: "",
  skills: [],
  experience: [],
};

export function formatSalaryRange(min: number, max: number) {
  const fmt = (n: number) => `$${Math.round(n / 1000)}k`;
  return `${fmt(min)} – ${fmt(max)}`;
}

export function formatExperienceLevel(level: ExperienceLevel) {
  return EXPERIENCE_OPTIONS.find((o) => o.value === level)?.label ?? level;
}

export function formatRemoteStatus(status: RemoteStatus) {
  return REMOTE_OPTIONS.find((o) => o.value === status)?.label ?? status;
}
