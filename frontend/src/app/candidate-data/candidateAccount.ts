import { supabase } from "../../lib/supabase";
import type { CandidateRow } from "../../types/db";

export class CandidateDataError extends Error {
  constructor(message: string) {
    super(message);
    this.name = "CandidateDataError";
  }
}

/**
 * Creates the candidate row for the signed-in user if it does not exist yet and
 * returns its id. Backed by an idempotent RPC, so it is safe to call on signup
 * and again on every page load.
 */
export async function ensureCandidateId(fullName?: string | null): Promise<string> {
  const { data, error } = await supabase.rpc("ensure_candidate_profile", {
    p_full_name: fullName ?? null,
  });
  if (error) throw new CandidateDataError(error.message);
  if (!data) throw new CandidateDataError("Could not create your candidate profile.");
  return data as string;
}

/** The signed-in user's candidate row, or `null` when they have none yet. */
export async function fetchMyCandidate(): Promise<CandidateRow | null> {
  const { data: authData } = await supabase.auth.getUser();
  const userId = authData.user?.id;
  if (!userId) return null;

  const { data, error } = await supabase
    .from("candidates")
    .select("*")
    .eq("user_id", userId)
    .maybeSingle();

  if (error) throw new CandidateDataError(error.message);
  return data;
}

/** Fetches the candidate row, creating it first when missing. */
export async function fetchOrCreateMyCandidate(fullName?: string | null): Promise<CandidateRow> {
  const existing = await fetchMyCandidate();
  if (existing) return existing;

  await ensureCandidateId(fullName);
  const created = await fetchMyCandidate();
  if (!created) throw new CandidateDataError("Could not load your candidate profile.");
  return created;
}

export type CandidateProfileUpdate = {
  name?: string;
  headline?: string | null;
  location?: string | null;
  phone?: string | null;
  current_title?: string | null;
  years_experience?: number | null;
  skills?: string[];
  summary?: string | null;
  remote_pref?: CandidateRow["remote_pref"];
};

export async function updateMyCandidate(
  candidateId: string,
  patch: CandidateProfileUpdate,
): Promise<CandidateRow> {
  const { data, error } = await supabase
    .from("candidates")
    .update(patch)
    .eq("id", candidateId)
    .select("*")
    .single();

  if (error) throw new CandidateDataError(error.message);
  return data;
}
