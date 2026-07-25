/**
 * Database types for HireLensAI Supabase schema.
 * Regenerate after schema changes:
 *   npx supabase gen types typescript --project-id <ref> > src/types/db.ts
 */

export type Json =
  | string
  | number
  | boolean
  | null
  | { [key: string]: Json | undefined }
  | Json[];

export type ProfileRole = "owner" | "recruiter" | "viewer";
export type EmploymentType = "full_time" | "part_time" | "contract";
export type RemotePolicy = "onsite" | "hybrid" | "remote";
export type JobStatus = "draft" | "published" | "closed";
export type ApplicationStage =
  | "applied"
  | "screening"
  | "shortlisted"
  | "interview"
  | "offer"
  | "hired"
  | "rejected";
export type ShortlistStatus = "reviewing" | "shortlisted" | "passed";
export type InterviewType = "phone" | "video" | "onsite";
export type InterviewStatus = "scheduled" | "completed" | "cancelled" | "no_show";
export type TeamMemberStatus = "invited" | "active" | "inactive";

export type RequiredSkill = {
  skill: string;
  weight: number;
};

export type HiringPreferences = {
  preferred_skills: string[];
  seniority_focus: string;
  remote_policy: RemotePolicy;
};

export const DEFAULT_HIRING_PREFERENCES: HiringPreferences = {
  preferred_skills: [],
  seniority_focus: "",
  remote_policy: "hybrid",
};

export function parseHiringPreferences(value: Json): HiringPreferences {
  if (!value || typeof value !== "object" || Array.isArray(value)) {
    return { ...DEFAULT_HIRING_PREFERENCES };
  }
  const obj = value as Record<string, Json | undefined>;
  return {
    preferred_skills: Array.isArray(obj.preferred_skills)
      ? obj.preferred_skills.filter((s): s is string => typeof s === "string")
      : [],
    seniority_focus: typeof obj.seniority_focus === "string" ? obj.seniority_focus : "",
    remote_policy:
      obj.remote_policy === "onsite" ||
      obj.remote_policy === "hybrid" ||
      obj.remote_policy === "remote"
        ? obj.remote_policy
        : "hybrid",
  };
}

export interface Database {
  public: {
    Tables: {
      companies: {
        Row: {
          id: string;
          name: string;
          logo_url: string | null;
          website: string | null;
          industry: string | null;
          size: string | null;
          locations: string[];
          description: string | null;
          culture: string | null;
          hiring_preferences: Json;
          created_by: string;
          created_at: string;
        };
        Insert: {
          id?: string;
          name: string;
          logo_url?: string | null;
          website?: string | null;
          industry?: string | null;
          size?: string | null;
          locations?: string[];
          description?: string | null;
          culture?: string | null;
          hiring_preferences?: Json;
          created_by: string;
          created_at?: string;
        };
        Update: {
          id?: string;
          name?: string;
          logo_url?: string | null;
          website?: string | null;
          industry?: string | null;
          size?: string | null;
          locations?: string[];
          description?: string | null;
          culture?: string | null;
          hiring_preferences?: Json;
          created_by?: string;
          created_at?: string;
        };
        Relationships: [];
      };
      profiles: {
        Row: {
          id: string;
          email: string;
          full_name: string;
          role: ProfileRole;
          company_id: string | null;
          created_at: string;
        };
        Insert: {
          id: string;
          email: string;
          full_name: string;
          role?: ProfileRole;
          company_id?: string | null;
          created_at?: string;
        };
        Update: {
          id?: string;
          email?: string;
          full_name?: string;
          role?: ProfileRole;
          company_id?: string | null;
          created_at?: string;
        };
        Relationships: [
          {
            foreignKeyName: "profiles_company_id_fkey";
            columns: ["company_id"];
            isOneToOne: false;
            referencedRelation: "companies";
            referencedColumns: ["id"];
          },
        ];
      };
      jobs: {
        Row: {
          id: string;
          company_id: string;
          title: string;
          department: string | null;
          location: string | null;
          employment_type: EmploymentType;
          remote_policy: RemotePolicy;
          seniority: string | null;
          description: string | null;
          responsibilities: string[];
          required_skills: RequiredSkill[];
          nice_to_have_skills: string[];
          min_years: number | null;
          salary_min: number | null;
          salary_max: number | null;
          status: JobStatus;
          created_at: string;
        };
        Insert: {
          id?: string;
          company_id: string;
          title: string;
          department?: string | null;
          location?: string | null;
          employment_type?: EmploymentType;
          remote_policy?: RemotePolicy;
          seniority?: string | null;
          description?: string | null;
          responsibilities?: string[];
          required_skills?: RequiredSkill[];
          nice_to_have_skills?: string[];
          min_years?: number | null;
          salary_min?: number | null;
          salary_max?: number | null;
          status?: JobStatus;
          created_at?: string;
        };
        Update: {
          id?: string;
          company_id?: string;
          title?: string;
          department?: string | null;
          location?: string | null;
          employment_type?: EmploymentType;
          remote_policy?: RemotePolicy;
          seniority?: string | null;
          description?: string | null;
          responsibilities?: string[];
          required_skills?: RequiredSkill[];
          nice_to_have_skills?: string[];
          min_years?: number | null;
          salary_min?: number | null;
          salary_max?: number | null;
          status?: JobStatus;
          created_at?: string;
        };
        Relationships: [
          {
            foreignKeyName: "jobs_company_id_fkey";
            columns: ["company_id"];
            isOneToOne: false;
            referencedRelation: "companies";
            referencedColumns: ["id"];
          },
        ];
      };
      candidates: {
        Row: {
          id: string;
          user_id: string | null;
          name: string;
          email: string | null;
          headline: string | null;
          phone: string | null;
          location: string | null;
          remote_pref: RemotePolicy | null;
          current_title: string | null;
          years_experience: number | null;
          skills: string[];
          summary: string | null;
          resume_url: string | null;
          source: string | null;
          created_at: string;
        };
        Insert: {
          id?: string;
          user_id?: string | null;
          name: string;
          email?: string | null;
          headline?: string | null;
          phone?: string | null;
          location?: string | null;
          remote_pref?: RemotePolicy | null;
          current_title?: string | null;
          years_experience?: number | null;
          skills?: string[];
          summary?: string | null;
          resume_url?: string | null;
          source?: string | null;
          created_at?: string;
        };
        Update: {
          id?: string;
          user_id?: string | null;
          name?: string;
          email?: string | null;
          headline?: string | null;
          phone?: string | null;
          location?: string | null;
          remote_pref?: RemotePolicy | null;
          current_title?: string | null;
          years_experience?: number | null;
          skills?: string[];
          summary?: string | null;
          resume_url?: string | null;
          source?: string | null;
          created_at?: string;
        };
        Relationships: [];
      };
      candidate_resumes: {
        Row: {
          id: string;
          candidate_id: string;
          file_name: string;
          storage_path: string;
          file_size: number | null;
          content_type: string | null;
          is_active: boolean;
          uploaded_at: string;
        };
        Insert: {
          id?: string;
          candidate_id: string;
          file_name: string;
          storage_path: string;
          file_size?: number | null;
          content_type?: string | null;
          is_active?: boolean;
          uploaded_at?: string;
        };
        Update: {
          id?: string;
          candidate_id?: string;
          file_name?: string;
          storage_path?: string;
          file_size?: number | null;
          content_type?: string | null;
          is_active?: boolean;
          uploaded_at?: string;
        };
        Relationships: [
          {
            foreignKeyName: "candidate_resumes_candidate_id_fkey";
            columns: ["candidate_id"];
            isOneToOne: false;
            referencedRelation: "candidates";
            referencedColumns: ["id"];
          },
        ];
      };
      saved_jobs: {
        Row: {
          id: string;
          candidate_id: string;
          job_id: string;
          created_at: string;
        };
        Insert: {
          id?: string;
          candidate_id: string;
          job_id: string;
          created_at?: string;
        };
        Update: {
          id?: string;
          candidate_id?: string;
          job_id?: string;
          created_at?: string;
        };
        Relationships: [
          {
            foreignKeyName: "saved_jobs_job_id_fkey";
            columns: ["job_id"];
            isOneToOne: false;
            referencedRelation: "jobs";
            referencedColumns: ["id"];
          },
        ];
      };
      applications: {
        Row: {
          id: string;
          job_id: string;
          candidate_id: string;
          stage: ApplicationStage;
          created_at: string;
          updated_at: string;
        };
        Insert: {
          id?: string;
          job_id: string;
          candidate_id: string;
          stage?: ApplicationStage;
          created_at?: string;
          updated_at?: string;
        };
        Update: {
          id?: string;
          job_id?: string;
          candidate_id?: string;
          stage?: ApplicationStage;
          created_at?: string;
          updated_at?: string;
        };
        Relationships: [];
      };
      shortlist_entries: {
        Row: {
          id: string;
          job_id: string;
          candidate_id: string;
          status: ShortlistStatus;
          tags: string[];
          added_by: string | null;
          created_at: string;
        };
        Insert: {
          id?: string;
          job_id: string;
          candidate_id: string;
          status?: ShortlistStatus;
          tags?: string[];
          added_by?: string | null;
          created_at?: string;
        };
        Update: {
          id?: string;
          job_id?: string;
          candidate_id?: string;
          status?: ShortlistStatus;
          tags?: string[];
          added_by?: string | null;
          created_at?: string;
        };
        Relationships: [];
      };
      match_scores: {
        Row: {
          id: string;
          job_id: string;
          candidate_id: string;
          match_score: number;
          matched_skills: string[];
          missing_skills: string[];
          strengths: string[];
          gaps: string[];
          explanation: string | null;
          generated_at: string;
        };
        Insert: {
          id?: string;
          job_id: string;
          candidate_id: string;
          match_score: number;
          matched_skills?: string[];
          missing_skills?: string[];
          strengths?: string[];
          gaps?: string[];
          explanation?: string | null;
          generated_at?: string;
        };
        Update: {
          id?: string;
          job_id?: string;
          candidate_id?: string;
          match_score?: number;
          matched_skills?: string[];
          missing_skills?: string[];
          strengths?: string[];
          gaps?: string[];
          explanation?: string | null;
          generated_at?: string;
        };
        Relationships: [];
      };
      interviews: {
        Row: {
          id: string;
          job_id: string;
          candidate_id: string;
          scheduled_at: string;
          interview_type: InterviewType;
          interviewers: string[];
          status: InterviewStatus;
          notes: string | null;
          feedback: Json;
          created_at: string;
        };
        Insert: {
          id?: string;
          job_id: string;
          candidate_id: string;
          scheduled_at: string;
          interview_type?: InterviewType;
          interviewers?: string[];
          status?: InterviewStatus;
          notes?: string | null;
          feedback?: Json;
          created_at?: string;
        };
        Update: {
          id?: string;
          job_id?: string;
          candidate_id?: string;
          scheduled_at?: string;
          interview_type?: InterviewType;
          interviewers?: string[];
          status?: InterviewStatus;
          notes?: string | null;
          feedback?: Json;
          created_at?: string;
        };
        Relationships: [];
      };
      team_members: {
        Row: {
          id: string;
          company_id: string;
          email: string;
          full_name: string | null;
          role: ProfileRole;
          invited_at: string;
          status: TeamMemberStatus;
        };
        Insert: {
          id?: string;
          company_id: string;
          email: string;
          full_name?: string | null;
          role?: ProfileRole;
          invited_at?: string;
          status?: TeamMemberStatus;
        };
        Update: {
          id?: string;
          company_id?: string;
          email?: string;
          full_name?: string | null;
          role?: ProfileRole;
          invited_at?: string;
          status?: TeamMemberStatus;
        };
        Relationships: [];
      };
      workspace_settings: {
        Row: {
          id: string;
          company_id: string;
          integrations: Json;
          notifications: Json;
        };
        Insert: {
          id?: string;
          company_id: string;
          integrations?: Json;
          notifications?: Json;
        };
        Update: {
          id?: string;
          company_id?: string;
          integrations?: Json;
          notifications?: Json;
        };
        Relationships: [];
      };
    };
    Views: Record<string, never>;
    Functions: {
      complete_employer_signup: {
        Args: {
          p_full_name: string;
          p_company_name: string;
        };
        Returns: string;
      };
      user_company_id: {
        Args: Record<string, never>;
        Returns: string;
      };
      ensure_candidate_profile: {
        Args: { p_full_name?: string | null };
        Returns: string;
      };
      current_candidate_id: {
        Args: Record<string, never>;
        Returns: string;
      };
    };
    Enums: {
      profile_role: ProfileRole;
      employment_type: EmploymentType;
      remote_policy: RemotePolicy;
      job_status: JobStatus;
      application_stage: ApplicationStage;
      shortlist_status: ShortlistStatus;
      interview_type: InterviewType;
      interview_status: InterviewStatus;
      team_member_status: TeamMemberStatus;
    };
    CompositeTypes: Record<string, never>;
  };
}

export type Tables<T extends keyof Database["public"]["Tables"]> =
  Database["public"]["Tables"][T]["Row"];

export type Profile = Tables<"profiles">;
export type CandidateRow = Tables<"candidates">;
export type CandidateResumeRow = Tables<"candidate_resumes">;
