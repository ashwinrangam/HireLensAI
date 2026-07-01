import { mockJobListings, type JobListing } from "./mockJobs";
import { getJobDetailById, type JobDetail } from "./mockJobDetails";

export type FetchJobsOptions = {
  simulateError?: boolean;
};

export type FetchJobByIdOptions = {
  simulateError?: boolean;
};

/**
 * Placeholder for backend job search API.
 * Replace with real fetch when BE job service is ready.
 */
export async function fetchJobs(options: FetchJobsOptions = {}): Promise<JobListing[]> {
  await delay(800);

  if (options.simulateError) {
    throw new Error("Unable to load jobs. The job search service is temporarily unavailable.");
  }

  return structuredClone(mockJobListings);
}

/**
 * Placeholder for backend job details API.
 */
export async function fetchJobById(jobId: string, options: FetchJobByIdOptions = {}): Promise<JobDetail | null> {
  await delay(600);

  if (options.simulateError) {
    throw new Error("Unable to load job details. Please try again.");
  }

  const job = getJobDetailById(jobId);
  return job ? structuredClone(job) : null;
}

/**
 * Placeholder for apply action API.
 */
export async function applyToJob(_jobId: string): Promise<void> {
  await delay(500);
}

/**
 * Placeholder for save/unsave job API.
 */
export async function toggleSavedJob(_jobId: string, _saved: boolean): Promise<void> {
  await delay(300);
}

function delay(ms: number) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}
