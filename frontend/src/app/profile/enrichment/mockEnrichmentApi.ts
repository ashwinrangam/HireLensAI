import { emptyEnrichmentData, type EnrichmentData } from "./mockEnrichmentData";

export type FetchEnrichmentOptions = {
  simulateError?: boolean;
  simulateEmpty?: boolean;
};

/**
 * The backend runs resume enrichment as a queue pipeline but exposes no
 * candidate-facing endpoint to read the results yet, so there is nothing real to
 * show. Resolving to empty makes the section render its "upload a resume" state
 * instead of sample insights; swap in the real request once it exists.
 */
export async function fetchEnrichmentData(
  options: FetchEnrichmentOptions = {},
): Promise<EnrichmentData> {
  if (options.simulateError) {
    throw new Error("Unable to load AI insights. The enrichment service is temporarily unavailable.");
  }

  return structuredClone(emptyEnrichmentData);
}

/**
 * Placeholder for submitting accepted enrichment items to profile.
 */
export async function submitEnrichmentUpdates(_data: EnrichmentData): Promise<void> {
  await delay(400);
  // Backend integration pending
}

function delay(ms: number) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}
