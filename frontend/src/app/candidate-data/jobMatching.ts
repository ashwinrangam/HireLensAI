import type { RemotePolicy, RequiredSkill } from "../../types/db";
import type { AiMatchInfo, MatchBreakdown, MatchLevel } from "../jobs/mockJobDetails";
import type { ExperienceLevel } from "../jobs/mockJobs";

/**
 * Deterministic match scoring from data both sides actually provided: the
 * candidate's skills, years of experience, location and remote preference
 * against the job's required skills, minimum years, location and seniority.
 * Factors the data cannot answer are left out rather than guessed, and a
 * candidate with no skills and no experience recorded gets no score at all.
 */

export type MatchableJob = {
  requiredSkills: RequiredSkill[];
  niceToHaveSkills: string[];
  minYears: number | null;
  location: string | null;
  remotePolicy: RemotePolicy;
  seniority: string | null;
};

export type MatchableCandidate = {
  skills: string[];
  yearsExperience: number | null;
  location: string | null;
  remotePref: RemotePolicy | null;
};

const FACTOR_WEIGHTS: Record<keyof MatchBreakdown, number> = {
  skills: 0.45,
  experience: 0.2,
  seniority: 0.2,
  location: 0.15,
};

const SENIORITY_ORDER: ExperienceLevel[] = [
  "entry",
  "junior",
  "mid",
  "senior",
  "lead",
  "architect",
];

function normalize(value: string): string {
  return value.trim().toLowerCase();
}

/** Maps a free-text seniority label, then minimum years, to a known level. */
export function jobExperienceLevel(
  seniority: string | null,
  minYears: number | null,
): ExperienceLevel {
  const label = normalize(seniority ?? "");
  if (label) {
    if (/(intern|graduate|entry)/.test(label)) return "entry";
    if (/junior/.test(label)) return "junior";
    if (/(principal|architect|distinguished)/.test(label)) return "architect";
    if (/(lead|staff|manager|head)/.test(label)) return "lead";
    if (/senior/.test(label)) return "senior";
    if (/mid/.test(label)) return "mid";
  }
  return levelFromYears(minYears) ?? "mid";
}

function levelFromYears(years: number | null): ExperienceLevel | null {
  if (years == null) return null;
  if (years <= 1) return "entry";
  if (years <= 2) return "junior";
  if (years <= 5) return "mid";
  if (years <= 8) return "senior";
  if (years <= 12) return "lead";
  return "architect";
}

function skillScore(candidate: MatchableCandidate, job: MatchableJob): number | null {
  const wanted: RequiredSkill[] =
    job.requiredSkills.length > 0
      ? job.requiredSkills
      : job.niceToHaveSkills.map((skill) => ({ skill, weight: 1 }));

  if (wanted.length === 0) return null;

  const owned = new Set(candidate.skills.map(normalize));
  let total = 0;
  let earned = 0;

  for (const { skill, weight } of wanted) {
    const factor = weight > 0 ? weight : 1;
    total += factor;
    if (owned.has(normalize(skill))) earned += factor;
  }

  return total === 0 ? null : (earned / total) * 100;
}

function experienceScore(candidate: MatchableCandidate, job: MatchableJob): number | null {
  if (job.minYears == null || candidate.yearsExperience == null) return null;
  if (job.minYears <= 0) return 100;
  return Math.min(100, (candidate.yearsExperience / job.minYears) * 100);
}

function seniorityScore(candidate: MatchableCandidate, job: MatchableJob): number | null {
  const candidateLevel = levelFromYears(candidate.yearsExperience);
  if (!candidateLevel) return null;

  const jobLevel = jobExperienceLevel(job.seniority, job.minYears);
  const distance = Math.abs(
    SENIORITY_ORDER.indexOf(jobLevel) - SENIORITY_ORDER.indexOf(candidateLevel),
  );
  return Math.max(0, 100 - distance * 25);
}

function locationScore(candidate: MatchableCandidate, job: MatchableJob): number | null {
  if (job.remotePolicy === "remote") return 100;

  const candidateLocation = normalize(candidate.location ?? "");
  const jobLocation = normalize(job.location ?? "");
  const preferenceMatches = candidate.remotePref === job.remotePolicy;

  if (!candidateLocation || !jobLocation) {
    return candidate.remotePref ? (preferenceMatches ? 80 : 40) : null;
  }

  const candidateParts = candidateLocation.split(/[,/]/).map((part) => part.trim());
  const sameArea = candidateParts.some((part) => part.length > 1 && jobLocation.includes(part));
  if (sameArea) return 100;

  return preferenceMatches ? 60 : 30;
}

function levelFor(percentage: number): MatchLevel {
  if (percentage >= 80) return "high";
  if (percentage >= 55) return "medium";
  return "low";
}

function summaryFor(percentage: number, missingSkills: string[]): string {
  const gap =
    missingSkills.length > 0
      ? ` Missing ${missingSkills.slice(0, 3).join(", ")}.`
      : " You cover every listed skill.";

  if (percentage >= 80) return `Strong fit based on your profile.${gap}`;
  if (percentage >= 55) return `Partial fit based on your profile.${gap}`;
  return `Limited fit based on your profile.${gap}`;
}

export function missingSkillsFor(candidate: MatchableCandidate, job: MatchableJob): string[] {
  const owned = new Set(candidate.skills.map(normalize));
  const wanted = job.requiredSkills.length > 0
    ? job.requiredSkills.map((entry) => entry.skill)
    : job.niceToHaveSkills;
  return wanted.filter((skill) => !owned.has(normalize(skill)));
}

/**
 * Returns `null` when the candidate profile has nothing to match on, or when the
 * job lists no requirements to compare against.
 */
export function computeJobMatch(
  candidate: MatchableCandidate | null,
  job: MatchableJob,
): AiMatchInfo | null {
  if (!candidate) return null;
  if (candidate.skills.length === 0 && candidate.yearsExperience == null) return null;

  const breakdown: MatchBreakdown = {
    skills: skillScore(candidate, job),
    experience: experienceScore(candidate, job),
    seniority: seniorityScore(candidate, job),
    location: locationScore(candidate, job),
  };

  let weightedTotal = 0;
  let weightSum = 0;
  for (const key of Object.keys(FACTOR_WEIGHTS) as (keyof MatchBreakdown)[]) {
    const score = breakdown[key];
    if (score == null) continue;
    weightedTotal += score * FACTOR_WEIGHTS[key];
    weightSum += FACTOR_WEIGHTS[key];
  }

  if (weightSum === 0) return null;

  const percentage = Math.round(weightedTotal / weightSum);

  return {
    percentage,
    level: levelFor(percentage),
    breakdown: {
      skills: breakdown.skills == null ? null : Math.round(breakdown.skills),
      experience: breakdown.experience == null ? null : Math.round(breakdown.experience),
      seniority: breakdown.seniority == null ? null : Math.round(breakdown.seniority),
      location: breakdown.location == null ? null : Math.round(breakdown.location),
    },
    summary: summaryFor(percentage, missingSkillsFor(candidate, job)),
  };
}
