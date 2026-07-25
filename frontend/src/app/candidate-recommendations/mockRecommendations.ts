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
