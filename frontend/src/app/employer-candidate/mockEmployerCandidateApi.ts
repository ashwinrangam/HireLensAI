import { getEmployerCandidateById, type EmployerCandidateProfile } from "./mockEmployerCandidateProfile";

export type FetchCandidateProfileOptions = {
  simulateError?: boolean;
};

/**
 * Placeholder for backend employer candidate profile API.
 */
export async function fetchEmployerCandidateProfile(
  candidateId: string,
  options: FetchCandidateProfileOptions = {},
): Promise<EmployerCandidateProfile | null> {
  await delay(650);

  if (options.simulateError) {
    throw new Error("Unable to load candidate profile. Please try again.");
  }

  const profile = getEmployerCandidateById(candidateId);
  return profile ? structuredClone(profile) : null;
}

function delay(ms: number) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}
