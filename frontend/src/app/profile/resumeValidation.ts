export const RESUME_ACCEPTED_EXTENSIONS = [".pdf", ".doc", ".docx"] as const;

export const RESUME_ACCEPTED_MIME_TYPES = [
  "application/pdf",
  "application/msword",
  "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
] as const;

export const RESUME_MAX_BYTES = 10 * 1024 * 1024;

export const RESUME_FORMATS_LABEL = "PDF, DOC, DOCX";
export const RESUME_SIZE_LIMIT_LABEL = "Max 10 MB";

export type ResumeValidationError =
  | "empty"
  | "invalid_type"
  | "too_large";

export function getFileExtension(fileName: string) {
  const dot = fileName.lastIndexOf(".");
  return dot >= 0 ? fileName.slice(dot).toLowerCase() : "";
}

export function isAcceptedResumeFile(file: File) {
  const ext = getFileExtension(file.name);
  if (RESUME_ACCEPTED_EXTENSIONS.includes(ext as (typeof RESUME_ACCEPTED_EXTENSIONS)[number])) {
    return true;
  }
  if (file.type && RESUME_ACCEPTED_MIME_TYPES.includes(file.type as (typeof RESUME_ACCEPTED_MIME_TYPES)[number])) {
    return true;
  }
  return false;
}

export function validateResumeFile(file: File | null | undefined): ResumeValidationError | null {
  if (!file || file.size === 0) return "empty";
  if (!isAcceptedResumeFile(file)) return "invalid_type";
  if (file.size > RESUME_MAX_BYTES) return "too_large";
  return null;
}

export function resumeValidationMessage(error: ResumeValidationError) {
  switch (error) {
    case "empty":
      return "Please select a resume file before uploading.";
    case "invalid_type":
      return `Invalid file type. Supported formats: ${RESUME_FORMATS_LABEL}.`;
    case "too_large":
      return `File exceeds the ${RESUME_SIZE_LIMIT_LABEL} limit. Choose a smaller file.`;
  }
}

export function formatFileSize(bytes: number) {
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
}
