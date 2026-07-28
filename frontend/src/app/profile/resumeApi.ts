import { supabase } from "../../lib/supabase";
import { ensureCandidateId } from "../candidate-data/candidateAccount";
import { formatFileSize } from "./resumeValidation";

const RESUME_BUCKET = "candidate-resumes";

export type MockUploadResult = {
  id: string;
  fileName: string;
  uploadedAt: string;
  fileSize: string;
};

export type MockUploadOptions = {
  simulateFailure?: boolean;
  onProgress?: (percent: number) => void;
};

export class ResumeUploadError extends Error {
  constructor(message: string) {
    super(message);
    this.name = "ResumeUploadError";
  }
}

function today(): string {
  return new Date().toLocaleDateString("en-US", { month: "short", day: "numeric", year: "numeric" });
}

/**
 * Uploads the resume to Supabase Storage under the candidate's own folder, then
 * records the version row. Storage uploads do not report progress, so the bar
 * animates to 90% and snaps to 100% when the request resolves.
 */
export async function mockUploadResume(
  file: File,
  options: MockUploadOptions = {},
): Promise<MockUploadResult> {
  const { onProgress } = options;

  let progress = 0;
  onProgress?.(0);
  const timer = setInterval(() => {
    progress = Math.min(90, progress + 12);
    onProgress?.(progress);
  }, 150);

  try {
    const candidateId = await ensureCandidateId();
    const { data: authData } = await supabase.auth.getUser();
    const userId = authData.user?.id;
    if (!userId) throw new ResumeUploadError("You need to be signed in to upload a resume.");

    const storagePath = `${userId}/${crypto.randomUUID()}-${file.name}`;
    const { error: uploadError } = await supabase.storage
      .from(RESUME_BUCKET)
      .upload(storagePath, file, { contentType: file.type, upsert: false });

    if (uploadError) throw new ResumeUploadError(uploadError.message);

    // Older uploads stay for history but are no longer the active resume.
    await supabase
      .from("candidate_resumes")
      .update({ is_active: false })
      .eq("candidate_id", candidateId);

    const { data, error } = await supabase
      .from("candidate_resumes")
      .insert({
        candidate_id: candidateId,
        file_name: file.name,
        storage_path: storagePath,
        file_size: file.size,
        content_type: file.type || null,
        is_active: true,
      })
      .select("id, uploaded_at")
      .single();

    if (error) {
      await supabase.storage.from(RESUME_BUCKET).remove([storagePath]);
      throw new ResumeUploadError(error.message);
    }

    onProgress?.(100);

    return {
      id: data.id,
      fileName: file.name,
      uploadedAt: data.uploaded_at
        ? new Date(data.uploaded_at).toLocaleDateString("en-US", {
            month: "short",
            day: "numeric",
            year: "numeric",
          })
        : today(),
      fileSize: formatFileSize(file.size),
    };
  } finally {
    clearInterval(timer);
  }
}

export async function deleteResume(resumeId: string): Promise<void> {
  const { data: existing } = await supabase
    .from("candidate_resumes")
    .select("storage_path")
    .eq("id", resumeId)
    .maybeSingle();

  const { error } = await supabase.from("candidate_resumes").delete().eq("id", resumeId);
  if (error) throw new ResumeUploadError(error.message);

  if (existing?.storage_path) {
    await supabase.storage.from(RESUME_BUCKET).remove([existing.storage_path]);
  }
}

/** Short-lived link for viewing or downloading a stored resume. */
export async function createResumeDownloadUrl(resumeId: string): Promise<string | null> {
  const { data: resume } = await supabase
    .from("candidate_resumes")
    .select("storage_path")
    .eq("id", resumeId)
    .maybeSingle();

  if (!resume?.storage_path) return null;

  const { data, error } = await supabase.storage
    .from(RESUME_BUCKET)
    .createSignedUrl(resume.storage_path, 60 * 10);

  if (error) return null;
  return data.signedUrl;
}
