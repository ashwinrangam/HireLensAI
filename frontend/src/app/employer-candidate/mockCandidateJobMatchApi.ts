import { getCandidateJobMatch, type CandidateJobMatch } from "./mockCandidateJobMatch";

export type FetchCandidateJobMatchOptions = {
  simulateError?: boolean;
  simulateEmpty?: boolean;
};

/**
 * Placeholder for BE-018 candidate-job AI match API.
 */
export async function fetchCandidateJobMatch(
  candidateId: string,
  options: FetchCandidateJobMatchOptions = {},
): Promise<CandidateJobMatch | null> {
  await delay(750);

  if (options.simulateError) {
    throw new Error("Unable to load AI match visualisation. The matching service is temporarily unavailable.");
  }

  if (options.simulateEmpty) {
    return null;
  }

  const match = getCandidateJobMatch(candidateId);
  return match ? structuredClone(match) : null;
}

function delay(ms: number) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}
