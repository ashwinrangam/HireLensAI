import { emptyShortlistData, mockShortlistData, type ShortlistData } from "./mockShortlist";

export type FetchShortlistOptions = {
  simulateError?: boolean;
  simulateEmpty?: boolean;
};

/**
 * Placeholder for backend recruiter shortlist API.
 */
export async function fetchShortlist(options: FetchShortlistOptions = {}): Promise<ShortlistData> {
  await delay(750);

  if (options.simulateError) {
    throw new Error("Unable to load shortlist. The AI ranking service is temporarily unavailable.");
  }

  if (options.simulateEmpty) {
    return structuredClone(emptyShortlistData);
  }

  return structuredClone(mockShortlistData);
}

function delay(ms: number) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}
