import { supabase } from "../../lib/supabase";
import type { CandidateResumeRow, CandidateRow } from "../../types/db";
import {
  fetchOrCreateMyCandidate,
  updateMyCandidate,
  type CandidateProfileUpdate,
} from "../candidate-data/candidateAccount";
import { formatFileSize } from "./resumeValidation";
import type {
  CandidateProfile,
  ResumeInfo,
  ResumeVersion,
  Skill,
} from "./mockCandidateProfile";

/**
 * Candidate profile backed by Supabase. Identity, skills and experience live on
 * the candidate's own `candidates` row; resume versions in `candidate_resumes`.
 * Structured experience / education / projects are not modeled yet, so those
 * stay empty rather than showing sample content.
 */

function formatDate(iso: string | null): string {
  if (!iso) return "";
  const date = new Date(iso);
  if (Number.isNaN(date.getTime())) return "";
  return date.toLocaleDateString("en-US", { month: "short", day: "numeric", year: "numeric" });
}

function toResumeVersion(resume: CandidateResumeRow, index: number): ResumeVersion {
  return {
    id: resume.id,
    fileName: resume.file_name,
    uploadedAt: formatDate(resume.uploaded_at),
    fileSize: resume.file_size != null ? formatFileSize(resume.file_size) : "—",
    status: resume.is_active && index === 0 ? "uploaded" : "inactive",
    isActive: resume.is_active && index === 0,
    parsingMessage:
      resume.is_active && index === 0
        ? "Stored on your profile. Automatic parsing isn't available yet — add skills below to improve matching."
        : "Replaced by a newer upload.",
  };
}

function toResumeInfo(version: ResumeVersion | undefined): ResumeInfo {
  if (!version) {
    return {
      fileName: "No resume uploaded",
      uploadedAt: "",
      parsingStatus: "idle",
      parsingMessage: "Upload a resume so employers can review your background.",
    };
  }
  return {
    fileName: version.fileName,
    uploadedAt: version.uploadedAt,
    parsingStatus: "idle",
    parsingMessage: version.parsingMessage ?? "",
  };
}

export async function fetchResumeVersions(candidateId: string): Promise<ResumeVersion[]> {
  const { data, error } = await supabase
    .from("candidate_resumes")
    .select("*")
    .eq("candidate_id", candidateId)
    .order("uploaded_at", { ascending: false });

  if (error) return [];
  return (data ?? []).map(toResumeVersion);
}

function toSkills(candidate: CandidateRow): Skill[] {
  return (candidate.skills ?? []).map((name, index) => ({ id: `${index + 1}`, name }));
}

export async function fetchCandidateProfile(): Promise<CandidateProfile> {
  const candidate = await fetchOrCreateMyCandidate();
  const versions = await fetchResumeVersions(candidate.id);

  return {
    name: candidate.name,
    headline: candidate.headline ?? candidate.current_title ?? "",
    location: candidate.location ?? "",
    email: candidate.email ?? "",
    resume: toResumeInfo(versions[0]),
    resumeVersions: versions,
    skills: toSkills(candidate),
    // Not modeled in the schema yet.
    experience: [],
    education: [],
    projects: [],
  };
}

export type ProfileEditForm = {
  name: string;
  headline: string;
  location: string;
  currentTitle: string;
  yearsExperience: string;
  skills: string[];
  summary: string;
  remotePref: CandidateRow["remote_pref"];
};

export async function fetchProfileEditForm(): Promise<ProfileEditForm> {
  const candidate = await fetchOrCreateMyCandidate();
  return {
    name: candidate.name,
    headline: candidate.headline ?? "",
    location: candidate.location ?? "",
    currentTitle: candidate.current_title ?? "",
    yearsExperience: candidate.years_experience != null ? String(candidate.years_experience) : "",
    skills: candidate.skills ?? [],
    summary: candidate.summary ?? "",
    remotePref: candidate.remote_pref,
  };
}

export async function saveProfileEditForm(form: ProfileEditForm): Promise<void> {
  const candidate = await fetchOrCreateMyCandidate();

  const years = form.yearsExperience.trim();
  const parsedYears = years === "" ? null : Number(years);

  const patch: CandidateProfileUpdate = {
    name: form.name.trim() || candidate.name,
    headline: form.headline.trim() || null,
    location: form.location.trim() || null,
    current_title: form.currentTitle.trim() || null,
    years_experience: parsedYears != null && Number.isFinite(parsedYears) ? parsedYears : null,
    skills: form.skills.map((skill) => skill.trim()).filter(Boolean),
    summary: form.summary.trim() || null,
    remote_pref: form.remotePref,
  };

  await updateMyCandidate(candidate.id, patch);
}

export type ProfileCompleteness = {
  totalPercentage: number;
  missingSections: string[];
};

type CompletenessSection = {
  label: string;
  weight: number;
  complete: boolean;
};

/** Completeness measured against the fields matching actually uses. */
export function completenessFor(
  candidate: CandidateRow,
  hasResume: boolean,
): ProfileCompleteness {
  const sections: CompletenessSection[] = [
    { label: "Location", weight: 15, complete: Boolean(candidate.location?.trim()) },
    {
      label: "Headline or current title",
      weight: 15,
      complete: Boolean(candidate.headline?.trim() || candidate.current_title?.trim()),
    },
    { label: "At least 3 skills", weight: 25, complete: (candidate.skills ?? []).length >= 3 },
    { label: "Years of experience", weight: 15, complete: candidate.years_experience != null },
    { label: "Summary", weight: 15, complete: Boolean(candidate.summary?.trim()) },
    { label: "Resume upload", weight: 15, complete: hasResume },
  ];

  const earned = sections.reduce((sum, section) => (section.complete ? sum + section.weight : sum), 0);

  return {
    totalPercentage: earned,
    missingSections: sections.filter((section) => !section.complete).map((section) => section.label),
  };
}

/** Resolves to `null` when the candidate has no profile row to measure. */
export async function fetchProfileCompleteness(): Promise<ProfileCompleteness | null> {
  try {
    const candidate = await fetchOrCreateMyCandidate();
    const { count, error } = await supabase
      .from("candidate_resumes")
      .select("id", { count: "exact", head: true })
      .eq("candidate_id", candidate.id);

    const hasResume = !error && (count ?? 0) > 0;
    return completenessFor(candidate, hasResume);
  } catch {
    return null;
  }
}
