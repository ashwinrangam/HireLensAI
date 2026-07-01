import { emptyEnrichmentData, mockEnrichmentData, type EnrichmentData } from "./mockEnrichmentData";

export type FetchEnrichmentOptions = {
  simulateError?: boolean;
  simulateEmpty?: boolean;
};

/**
 * Placeholder for backend AI enrichment API.
 * Replace with real fetch when BE enrichment service is ready.
 */
export async function fetchEnrichmentData(options: FetchEnrichmentOptions = {}): Promise<EnrichmentData> {
  await delay(900);

  if (options.simulateError) {
    throw new Error("Unable to load AI insights. The enrichment service is temporarily unavailable.");
  }

  if (options.simulateEmpty) {
    return emptyEnrichmentData;
  }

  return structuredClone(mockEnrichmentData);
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
