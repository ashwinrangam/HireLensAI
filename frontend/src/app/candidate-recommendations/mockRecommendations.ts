import { formatRemoteStatus, formatSalaryRange } from "../jobs/mockJobs";
import type { RemoteStatus } from "../jobs/mockJobs";

export type RecommendedJob = {
  id: string;
  title: string;
  company: string;
  location: string;
  salaryMin: number;
  salaryMax: number;
  remoteStatus: RemoteStatus;
  matchPercentage: number;
};

export type SuggestedActionType =
  | "upload_resume"
  | "add_skills"
  | "complete_experience"
  | "review_ai_enrichment"
  | "apply_jobs";

export type SuggestedAction = {
  id: string;
  type: SuggestedActionType;
  title: string;
  description: string;
  href: string;
  completed: boolean;
};

export type CandidateRecommendations = {
  jobs: RecommendedJob[];
  actions: SuggestedAction[];
};

export const mockCandidateRecommendations: CandidateRecommendations = {
  jobs: [
    {
      id: "job-1",
      title: "Senior Product Designer",
      company: "Northwind Labs",
      location: "San Francisco, CA",
      salaryMin: 140000,
      salaryMax: 175000,
      remoteStatus: "hybrid",
      matchPercentage: 94,
    },
    {
      id: "job-2",
      title: "Frontend Engineer",
      company: "Brightpath",
      location: "Austin, TX",
      salaryMin: 120000,
      salaryMax: 155000,
      remoteStatus: "remote",
      matchPercentage: 88,
    },
    {
      id: "job-9",
      title: "Full Stack Developer",
      company: "Stackline",
      location: "Denver, CO",
      salaryMin: 110000,
      salaryMax: 140000,
      remoteStatus: "remote",
      matchPercentage: 85,
    },
    {
      id: "job-6",
      title: "Product Manager",
      company: "Launchpad",
      location: "Chicago, IL",
      salaryMin: 130000,
      salaryMax: 160000,
      remoteStatus: "hybrid",
      matchPercentage: 76,
    },
  ],
  actions: [
    {
      id: "act-1",
      type: "upload_resume",
      title: "Upload your latest resume",
      description: "Keep your resume current so AI matching stays accurate.",
      href: "/candidate/resume",
      completed: true,
    },
    {
      id: "act-2",
      type: "add_skills",
      title: "Add missing skills",
      description: "3 skills from your resume aren't on your profile yet.",
      href: "/candidate/profile",
      completed: false,
    },
    {
      id: "act-3",
      type: "complete_experience",
      title: "Complete work experience",
      description: "Add end dates and descriptions to improve match quality.",
      href: "/candidate/profile",
      completed: false,
    },
    {
      id: "act-4",
      type: "review_ai_enrichment",
      title: "Review AI enrichment insights",
      description: "Accept or edit AI-detected skills and projects from your resume.",
      href: "/candidate/profile",
      completed: false,
    },
    {
      id: "act-5",
      type: "apply_jobs",
      title: "Apply to top recommended jobs",
      description: "You have 4 strong matches waiting — start with the highest score.",
      href: "/candidate/jobs",
      completed: false,
    },
  ],
};

export function formatRecommendedJobSalary(job: RecommendedJob) {
  return formatSalaryRange(job.salaryMin, job.salaryMax);
}

export function formatRecommendedRemote(status: RemoteStatus) {
  return formatRemoteStatus(status);
}

export const emptyCandidateRecommendations: CandidateRecommendations = {
  jobs: [],
  actions: [],
};
