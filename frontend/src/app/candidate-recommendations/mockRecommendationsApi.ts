import { fetchMyCandidate } from "../candidate-data/candidateAccount";
import { computeJobMatch } from "../candidate-data/jobMatching";
import { fetchJobs } from "../jobs/mockJobsApi";
import type { JobListing } from "../jobs/mockJobs";
import type { CandidateRecommendations, RecommendedJob } from "./mockRecommendations";

export type FetchRecommendationsOptions = {
  simulateError?: boolean;
  simulateEmpty?: boolean;
};

const MAX_RECOMMENDATIONS = 4;

function toRecommendedJob(job: JobListing, matchPercentage: number): RecommendedJob {
  return {
    id: job.id,
    title: job.title,
    company: job.company,
    location: job.location,
    salaryMin: job.salaryMin,
    salaryMax: job.salaryMax,
    remoteStatus: job.remoteStatus,
    matchPercentage,
  };
}

/**
 * Ranks published jobs by the same match scoring used on the job detail page.
 * A candidate with no skills or experience recorded gets no recommendations,
 * since there is nothing to rank against.
 */
export async function fetchCandidateRecommendations(
  _options: FetchRecommendationsOptions = {},
): Promise<CandidateRecommendations> {
  const candidate = await fetchMyCandidate();
  if (!candidate || ((candidate.skills ?? []).length === 0 && candidate.years_experience == null)) {
    return { jobs: [], actions: [] };
  }

  const matchable = {
    skills: candidate.skills ?? [],
    yearsExperience: candidate.years_experience,
    location: candidate.location,
    remotePref: candidate.remote_pref,
  };

  const listings = await fetchJobs();

  const ranked = listings
    .map((job) => {
      const match = computeJobMatch(matchable, {
        requiredSkills: job.skills.map((skill) => ({ skill, weight: 1 })),
        niceToHaveSkills: [],
        minYears: null,
        location: job.location,
        remotePolicy: job.remoteStatus,
        seniority: job.experienceLevel,
      });
      return match ? toRecommendedJob(job, match.percentage) : null;
    })
    .filter((job): job is RecommendedJob => job !== null)
    .sort((a, b) => b.matchPercentage - a.matchPercentage)
    .slice(0, MAX_RECOMMENDATIONS);

  return { jobs: ranked, actions: [] };
}
