import type { ExperienceLevel, JobListing, RemoteStatus } from "./mockJobs";
import { mockJobListings } from "./mockJobs";

export type JobType = "full-time" | "part-time" | "contract" | "internship";

export type MatchLevel = "low" | "medium" | "high";

/** `null` means the profile or posting lacks the data to score that factor. */
export type MatchBreakdown = {
  skills: number | null;
  experience: number | null;
  location: number | null;
  seniority: number | null;
};

export type CompanyInfo = {
  id: string;
  name: string;
  industry: string;
  size: string;
  website: string;
  overview: string;
};

export type AiMatchInfo = {
  percentage: number;
  level: MatchLevel;
  breakdown: MatchBreakdown;
  summary: string;
};

export type JobDetail = {
  id: string;
  title: string;
  location: string;
  salaryMin: number;
  salaryMax: number;
  skills: string[];
  experienceLevel: ExperienceLevel;
  remoteStatus: RemoteStatus;
  jobType: JobType;
  description: string;
  responsibilities: string[];
  requirements: string[];
  postedAt: string;
  company: CompanyInfo;
  /** `null` until the candidate profile has enough data to score the match. */
  aiMatch: AiMatchInfo | null;
};

const COMPANY_PROFILES: Record<string, Omit<CompanyInfo, "name">> = {
  "Northwind Labs": {
    id: "co-northwind",
    industry: "Technology",
    size: "51–200 employees",
    website: "https://northwind.io",
    overview:
      "Northwind Labs builds B2B SaaS tools for product teams. We're known for design-led culture and shipping 0→1 products with small, autonomous squads.",
  },
  Brightpath: {
    id: "co-brightpath",
    industry: "Technology",
    size: "201–500 employees",
    website: "https://brightpath.com",
    overview:
      "Brightpath helps companies onboard and retain customers through polished web experiences. Engineering and design collaborate closely on every release.",
  },
  Cloudscale: {
    id: "co-cloudscale",
    industry: "Cloud Infrastructure",
    size: "500+ employees",
    website: "https://cloudscale.dev",
    overview:
      "Cloudscale provides infrastructure tooling for modern engineering orgs. We operate globally with a remote-first engineering culture.",
  },
  "Pixel & Co": {
    id: "co-pixel",
    industry: "Design Agency",
    size: "11–50 employees",
    website: "https://pixeland.co",
    overview:
      "Pixel & Co is a boutique UX studio partnering with startups on research, branding, and product design.",
  },
  "DataForge AI": {
    id: "co-dataforge",
    industry: "Artificial Intelligence",
    size: "51–200 employees",
    website: "https://dataforge.ai",
    overview:
      "DataForge AI builds applied machine learning products for enterprise customers across finance and healthcare.",
  },
  Launchpad: {
    id: "co-launchpad",
    industry: "Technology",
    size: "11–50 employees",
    website: "https://launchpad.io",
    overview:
      "Launchpad is an early-stage product studio helping founders validate ideas and ship MVPs quickly.",
  },
  "Enterprise Grid": {
    id: "co-enterprise",
    industry: "Enterprise Software",
    size: "500+ employees",
    website: "https://enterprisegrid.com",
    overview:
      "Enterprise Grid delivers large-scale integration and architecture solutions for Fortune 500 clients.",
  },
  "Studio Nova": {
    id: "co-nova",
    industry: "Design",
    size: "1–10 employees",
    website: "https://studionova.design",
    overview:
      "Studio Nova mentors emerging designers through client projects and studio residencies.",
  },
  Stackline: {
    id: "co-stackline",
    industry: "Technology",
    size: "51–200 employees",
    website: "https://stackline.dev",
    overview:
      "Stackline builds developer tools and internal platforms for fast-growing product companies.",
  },
  "Orbit Systems": {
    id: "co-orbit",
    industry: "Technology",
    size: "201–500 employees",
    website: "https://orbitsystems.com",
    overview:
      "Orbit Systems creates collaboration software used by distributed teams across 40 countries.",
  },
};

const MATCH_BY_JOB: Record<string, AiMatchInfo> = {
  "job-1": {
    percentage: 94,
    level: "high",
    breakdown: { skills: 96, experience: 92, location: 88, seniority: 95 },
    summary: "Strong fit — your design systems and UX research experience align closely with this role.",
  },
  "job-2": {
    percentage: 88,
    level: "high",
    breakdown: { skills: 90, experience: 85, location: 82, seniority: 88 },
    summary: "Strong fit — React and TypeScript match well; location preference is compatible.",
  },
  "job-3": {
    percentage: 72,
    level: "medium",
    breakdown: { skills: 68, experience: 75, location: 70, seniority: 78 },
    summary: "Moderate fit — backend stack differs from your profile but leadership scope is relevant.",
  },
  "job-4": {
    percentage: 45,
    level: "low",
    breakdown: { skills: 55, experience: 40, location: 50, seniority: 35 },
    summary: "Lower fit — role targets junior level; your senior experience may exceed scope.",
  },
  "job-5": {
    percentage: 68,
    level: "medium",
    breakdown: { skills: 62, experience: 70, location: 95, seniority: 65 },
    summary: "Moderate fit — remote-friendly and senior-level, but ML specialization is a stretch.",
  },
  "job-6": {
    percentage: 76,
    level: "medium",
    breakdown: { skills: 78, experience: 80, location: 65, seniority: 74 },
    summary: "Moderate fit — product strategy skills transfer; hybrid location may need consideration.",
  },
  "job-7": {
    percentage: 58,
    level: "low",
    breakdown: { skills: 52, experience: 60, location: 55, seniority: 62 },
    summary: "Lower fit — architecture focus differs from your design-oriented background.",
  },
  "job-8": {
    percentage: 38,
    level: "low",
    breakdown: { skills: 45, experience: 30, location: 40, seniority: 25 },
    summary: "Lower fit — internship level is below your current seniority.",
  },
  "job-9": {
    percentage: 85,
    level: "high",
    breakdown: { skills: 88, experience: 82, location: 90, seniority: 84 },
    summary: "Strong fit — full-stack skills overlap and remote preference aligns.",
  },
  "job-10": {
    percentage: 79,
    level: "medium",
    breakdown: { skills: 76, experience: 85, location: 88, seniority: 82 },
    summary: "Moderate fit — leadership scope matches; some tech stack gaps remain.",
  },
};

function buildJobDetail(listing: JobListing): JobDetail {
  const companyBase = COMPANY_PROFILES[listing.company] ?? {
    id: `co-${listing.id}`,
    industry: "Technology",
    size: "11–50 employees",
    website: "https://example.com",
    overview: `${listing.company} is hiring for ${listing.title}.`,
  };

  return {
    ...listing,
    jobType: listing.experienceLevel === "entry" ? "internship" : "full-time",
    description: `Join ${listing.company} as a ${listing.title}. You'll work with a collaborative team to deliver high-impact products while growing your career.`,
    responsibilities: [
      "Collaborate with cross-functional partners on roadmap priorities",
      "Ship features iteratively with measurable outcomes",
      "Contribute to team rituals, documentation, and knowledge sharing",
      "Mentor peers and participate in hiring as you grow",
    ],
    requirements: [
      `Demonstrated experience at ${listing.experienceLevel} level or equivalent`,
      `Proficiency with ${listing.skills.slice(0, 2).join(" and ")}`,
      "Strong communication and stakeholder management skills",
      `Comfort working in a ${listing.remoteStatus === "remote" ? "remote" : "hybrid or in-office"} environment`,
    ],
    postedAt: "Posted 3 days ago",
    company: {
      name: listing.company,
      ...companyBase,
    },
    aiMatch: MATCH_BY_JOB[listing.id] ?? {
      percentage: 70,
      level: "medium",
      breakdown: { skills: 70, experience: 70, location: 70, seniority: 70 },
      summary: "Moderate fit based on your profile.",
    },
  };
}

export const mockJobDetails: JobDetail[] = mockJobListings.map(buildJobDetail);

export function getJobDetailById(jobId: string): JobDetail | undefined {
  return mockJobDetails.find((job) => job.id === jobId);
}

export function getMatchLevelStyles(level: MatchLevel) {
  switch (level) {
    case "high":
      return {
        ring: "border-[#3d7a52]/40 bg-[#eaf2ec]",
        text: "text-[#1a3d2e]",
        bar: "bg-[#3d7a52]",
        label: "Strong match",
      };
    case "medium":
      return {
        ring: "border-amber-300/60 bg-amber-50",
        text: "text-amber-900",
        bar: "bg-amber-500",
        label: "Moderate match",
      };
    case "low":
      return {
        ring: "border-border bg-muted/30",
        text: "text-foreground/60",
        bar: "bg-foreground/35",
        label: "Lower match",
      };
  }
}

export function formatJobType(type: JobType) {
  const labels: Record<JobType, string> = {
    "full-time": "Full-time",
    "part-time": "Part-time",
    contract: "Contract",
    internship: "Internship",
  };
  return labels[type];
}
