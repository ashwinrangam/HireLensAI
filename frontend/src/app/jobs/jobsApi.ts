import { supabase } from "../../lib/supabase";
import type { EmploymentType, RequiredSkill, Tables } from "../../types/db";
import {
  CandidateDataError,
  ensureCandidateId,
  fetchMyCandidate,
} from "../candidate-data/candidateAccount";
import {
  computeJobMatch,
  jobExperienceLevel,
  type MatchableCandidate,
  type MatchableJob,
} from "../candidate-data/jobMatching";
import type { JobListing, RemoteStatus } from "./mockJobs";
import type { CompanyInfo, JobDetail, JobType } from "./mockJobDetails";

/**
 * Candidate-facing job board, backed by Supabase. Only published jobs are
 * readable (enforced by RLS), and the AI match is computed from the signed-in
 * candidate's own profile rather than synthesized.
 */

export class JobsDataError extends Error {
  constructor(message: string) {
    super(message);
    this.name = "JobsDataError";
  }
}

type CompanySummary = Pick<
  Tables<"companies">,
  "id" | "name" | "industry" | "size" | "website" | "description"
>;

type JobWithCompany = Tables<"jobs"> & { companies: CompanySummary | null };

const JOB_SELECT = `
  id, company_id, title, department, location, employment_type, remote_policy,
  seniority, description, responsibilities, required_skills, nice_to_have_skills,
  min_years, salary_min, salary_max, status, created_at,
  companies ( id, name, industry, size, website, description )
`;

const EMPLOYMENT_TYPE_LABELS: Record<EmploymentType, JobType> = {
  full_time: "full-time",
  part_time: "part-time",
  contract: "contract",
};

function skillNames(required: RequiredSkill[], niceToHave: string[]): string[] {
  const names = required.map((entry) => entry.skill).filter(Boolean);
  const extras = niceToHave.filter((skill) => !names.includes(skill));
  return [...names, ...extras];
}

function toMatchableJob(job: JobWithCompany): MatchableJob {
  return {
    requiredSkills: job.required_skills ?? [],
    niceToHaveSkills: job.nice_to_have_skills ?? [],
    minYears: job.min_years,
    location: job.location,
    remotePolicy: job.remote_policy,
    seniority: job.seniority,
  };
}

function toMatchableCandidate(candidate: Tables<"candidates"> | null): MatchableCandidate | null {
  if (!candidate) return null;
  return {
    skills: candidate.skills ?? [],
    yearsExperience: candidate.years_experience,
    location: candidate.location,
    remotePref: candidate.remote_pref,
  };
}

function toListing(job: JobWithCompany): JobListing {
  return {
    id: job.id,
    title: job.title,
    company: job.companies?.name ?? "Confidential",
    location: job.location ?? "Location not specified",
    salaryMin: job.salary_min ?? 0,
    salaryMax: job.salary_max ?? 0,
    skills: skillNames(job.required_skills ?? [], job.nice_to_have_skills ?? []),
    experienceLevel: jobExperienceLevel(job.seniority, job.min_years),
    remoteStatus: job.remote_policy as RemoteStatus,
  };
}

function relativePostedAt(iso: string | null): string {
  if (!iso) return "Recently posted";
  const posted = new Date(iso).getTime();
  if (Number.isNaN(posted)) return "Recently posted";

  const days = Math.floor((Date.now() - posted) / (1000 * 60 * 60 * 24));
  if (days <= 0) return "Posted today";
  if (days === 1) return "Posted 1 day ago";
  if (days < 30) return `Posted ${days} days ago`;

  const months = Math.floor(days / 30);
  return months === 1 ? "Posted 1 month ago" : `Posted ${months} months ago`;
}

function toCompanyInfo(job: JobWithCompany): CompanyInfo {
  const company = job.companies;
  return {
    id: company?.id ?? job.company_id,
    name: company?.name ?? "Confidential",
    industry: company?.industry ?? "",
    size: company?.size ?? "",
    website: company?.website ?? "",
    overview: company?.description ?? "",
  };
}

/** Requirements the posting actually states — no invented bullet points. */
function toRequirements(job: JobWithCompany): string[] {
  const requirements: string[] = [];

  if (job.min_years != null) {
    requirements.push(
      job.min_years === 1 ? "At least 1 year of experience" : `At least ${job.min_years} years of experience`,
    );
  }
  if (job.seniority) requirements.push(`${job.seniority} level role`);

  const required = (job.required_skills ?? []).map((entry) => entry.skill).filter(Boolean);
  if (required.length > 0) requirements.push(`Required skills: ${required.join(", ")}`);

  const niceToHave = job.nice_to_have_skills ?? [];
  if (niceToHave.length > 0) requirements.push(`Nice to have: ${niceToHave.join(", ")}`);

  return requirements;
}

export type FetchJobsOptions = {
  simulateError?: boolean;
};

export type FetchJobByIdOptions = {
  simulateError?: boolean;
};

export async function fetchJobs(_options: FetchJobsOptions = {}): Promise<JobListing[]> {
  const { data, error } = await supabase
    .from("jobs")
    .select(JOB_SELECT)
    .eq("status", "published")
    .order("created_at", { ascending: false })
    .limit(200);

  if (error) throw new JobsDataError(error.message);
  return ((data ?? []) as unknown as JobWithCompany[]).map(toListing);
}

export async function fetchJobById(
  jobId: string,
  _options: FetchJobByIdOptions = {},
): Promise<JobDetail | null> {
  const { data, error } = await supabase
    .from("jobs")
    .select(JOB_SELECT)
    .eq("id", jobId)
    .eq("status", "published")
    .maybeSingle();

  if (error) throw new JobsDataError(error.message);
  if (!data) return null;

  const job = data as unknown as JobWithCompany;
  const candidate = await fetchMyCandidate().catch(() => null);
  const listing = toListing(job);

  return {
    id: job.id,
    title: job.title,
    location: listing.location,
    salaryMin: listing.salaryMin,
    salaryMax: listing.salaryMax,
    skills: listing.skills,
    experienceLevel: listing.experienceLevel,
    remoteStatus: listing.remoteStatus,
    jobType: EMPLOYMENT_TYPE_LABELS[job.employment_type],
    description: job.description ?? "",
    responsibilities: job.responsibilities ?? [],
    requirements: toRequirements(job),
    postedAt: relativePostedAt(job.created_at),
    company: toCompanyInfo(job),
    aiMatch: computeJobMatch(toMatchableCandidate(candidate), toMatchableJob(job)),
  };
}

export async function applyToJob(jobId: string): Promise<void> {
  const candidateId = await ensureCandidateId();

  const { error } = await supabase
    .from("applications")
    .insert({ job_id: jobId, candidate_id: candidateId, stage: "applied" });

  // Unique violation means the candidate already applied, which is not a failure.
  if (error && error.code !== "23505") throw new JobsDataError(error.message);
}

export async function toggleSavedJob(jobId: string, saved: boolean): Promise<void> {
  const candidateId = await ensureCandidateId();

  if (saved) {
    const { error } = await supabase
      .from("saved_jobs")
      .insert({ job_id: jobId, candidate_id: candidateId });
    if (error && error.code !== "23505") throw new JobsDataError(error.message);
    return;
  }

  const { error } = await supabase
    .from("saved_jobs")
    .delete()
    .eq("job_id", jobId)
    .eq("candidate_id", candidateId);
  if (error) throw new JobsDataError(error.message);
}

export async function fetchSavedJobIds(): Promise<Set<string>> {
  try {
    const candidate = await fetchMyCandidate();
    if (!candidate) return new Set();

    const { data, error } = await supabase
      .from("saved_jobs")
      .select("job_id")
      .eq("candidate_id", candidate.id);

    if (error) throw new JobsDataError(error.message);
    return new Set((data ?? []).map((row) => row.job_id));
  } catch (err) {
    if (err instanceof CandidateDataError) return new Set();
    throw err;
  }
}

export async function fetchAppliedJobIds(): Promise<Set<string>> {
  try {
    const candidate = await fetchMyCandidate();
    if (!candidate) return new Set();

    const { data, error } = await supabase
      .from("applications")
      .select("job_id")
      .eq("candidate_id", candidate.id);

    if (error) throw new JobsDataError(error.message);
    return new Set((data ?? []).map((row) => row.job_id));
  } catch (err) {
    if (err instanceof CandidateDataError) return new Set();
    throw err;
  }
}
