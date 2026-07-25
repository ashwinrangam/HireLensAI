import { supabase } from "../../lib/supabase";
import { fetchMyCandidate } from "../candidate-data/candidateAccount";
import { computeJobMatch, type MatchableCandidate } from "../candidate-data/jobMatching";
import type { RequiredSkill, Tables } from "../../types/db";

export type RecommendedJob = {
  id: string;
  title: string;
  company: string;
  location: string;
  /** `null` until the candidate profile has enough data to score a match. */
  matchPercentage: number | null;
};

export type ChatMessage = {
  id: string;
  role: "user" | "assistant";
  content: string;
  jobs?: RecommendedJob[];
  isError?: boolean;
};

export const SUGGESTED_PROMPTS = [
  "Remote React roles",
  "Senior backend jobs in Austin",
  "Contract design work",
  "Jobs matching my skills",
] as const;

export type AiSearchResponse = {
  content: string;
  jobs: RecommendedJob[];
};

export type AiSearchOptions = {
  simulateError?: boolean;
};

const RESULT_LIMIT = 4;

type JobSearchRow = Pick<
  Tables<"jobs">,
  | "id"
  | "title"
  | "location"
  | "required_skills"
  | "nice_to_have_skills"
  | "min_years"
  | "remote_policy"
  | "seniority"
> & { companies: { name: string } | null };

const SEARCH_SELECT = `
  id, title, location, required_skills, nice_to_have_skills, min_years,
  remote_policy, seniority, companies ( name )
`;

/** Words too generic to narrow a job search. */
const STOP_WORDS = new Set([
  "find",
  "show",
  "me",
  "my",
  "jobs",
  "job",
  "roles",
  "role",
  "for",
  "with",
  "that",
  "the",
  "a",
  "an",
  "in",
  "near",
  "matching",
  "match",
  "skills",
  "what",
  "fit",
  "any",
  "and",
]);

function keywordsFrom(message: string): string[] {
  return message
    .toLowerCase()
    .split(/[^a-z0-9+#.]+/)
    .map((word) => word.trim())
    .filter((word) => word.length > 1 && !STOP_WORDS.has(word))
    .slice(0, 6);
}

function toMatchable(candidate: Tables<"candidates"> | null): MatchableCandidate | null {
  if (!candidate) return null;
  return {
    skills: candidate.skills ?? [],
    yearsExperience: candidate.years_experience,
    location: candidate.location,
    remotePref: candidate.remote_pref,
  };
}

function buildContent(message: string, jobs: RecommendedJob[], scored: boolean): string {
  if (jobs.length === 0) {
    return `I couldn't find published roles matching "${message}". Try a different stack, seniority, or location.`;
  }

  const lead = `Here ${jobs.length === 1 ? "is a role" : `are ${jobs.length} roles`} matching "${message}".`;
  return scored
    ? `${lead} Each score compares your skills and experience to the role's requirements.`
    : `${lead} Add skills and experience to your profile to see how well you match each one.`;
}

/**
 * Keyword search over published jobs in Supabase, ranked by how well the
 * signed-in candidate's profile matches each role. There is no embedding index,
 * so this matches on title, description and skills rather than true semantics.
 */
export async function sendAiSearchMessage(
  message: string,
  _options: AiSearchOptions = {},
): Promise<AiSearchResponse> {
  const keywords = keywordsFrom(message);

  let query = supabase.from("jobs").select(SEARCH_SELECT).eq("status", "published");

  if (keywords.length > 0) {
    const filters = keywords
      .flatMap((word) => [`title.ilike.%${word}%`, `description.ilike.%${word}%`])
      .join(",");
    query = query.or(filters);
  }

  const { data, error } = await query.limit(50);
  if (error) throw new Error(error.message);

  const rows = (data ?? []) as unknown as JobSearchRow[];
  const candidate = toMatchable(await fetchMyCandidate().catch(() => null));

  const jobs = rows
    .map((row) => {
      const match = computeJobMatch(candidate, {
        requiredSkills: (row.required_skills ?? []) as RequiredSkill[],
        niceToHaveSkills: row.nice_to_have_skills ?? [],
        minYears: row.min_years,
        location: row.location,
        remotePolicy: row.remote_policy,
        seniority: row.seniority,
      });

      return {
        id: row.id,
        title: row.title,
        company: row.companies?.name ?? "Confidential",
        location: row.location ?? "Location not specified",
        matchPercentage: match?.percentage ?? null,
      };
    })
    .sort((a, b) => (b.matchPercentage ?? -1) - (a.matchPercentage ?? -1))
    .slice(0, RESULT_LIMIT);

  const scored = jobs.some((job) => job.matchPercentage !== null);
  return { content: buildContent(message, jobs, scored), jobs };
}
