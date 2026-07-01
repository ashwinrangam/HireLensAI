import {
  emptyCandidateRecommendations,
  mockCandidateRecommendations,
  type CandidateRecommendations,
} from "./mockRecommendations";

export type FetchRecommendationsOptions = {
  simulateError?: boolean;
  simulateEmpty?: boolean;
};

/**
 * Placeholder for backend candidate recommendations API.
 */
export async function fetchCandidateRecommendations(
  options: FetchRecommendationsOptions = {},
): Promise<CandidateRecommendations> {
  await delay(800);

  if (options.simulateError) {
    throw new Error("Unable to load recommendations. Please try again.");
  }

  if (options.simulateEmpty) {
    return structuredClone(emptyCandidateRecommendations);
  }

  return structuredClone(mockCandidateRecommendations);
}

function delay(ms: number) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}
