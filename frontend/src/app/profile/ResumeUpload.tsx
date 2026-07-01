import { useCallback, useRef, useState, type RefObject } from "react";
import { AlertCircle, CheckCircle2, RefreshCw, UploadCloud } from "lucide-react";
import { mockUploadResume } from "./mockResumeApi";
import {
  RESUME_FORMATS_LABEL,
  RESUME_SIZE_LIMIT_LABEL,
  resumeValidationMessage,
  validateResumeFile,
  type ResumeValidationError,
} from "./resumeValidation";
import { Button } from "../components/ui/button";
import { Progress } from "../components/ui/progress";
import { cn } from "../components/ui/utils";

export type UploadState = "idle" | "uploading" | "success" | "error";

export type ResumeUploadResult = {
  id: string;
  fileName: string;
  uploadedAt: string;
  fileSize: string;
};

type ResumeUploadProps = {
  onUploadComplete: (result: ResumeUploadResult) => void;
  fileInputRef?: RefObject<HTMLInputElement | null>;
};

export function ResumeUpload({ onUploadComplete, fileInputRef: externalRef }: ResumeUploadProps) {
  const internalRef = useRef<HTMLInputElement>(null);
  const fileInputRef = externalRef ?? internalRef;

  const [isDragOver, setIsDragOver] = useState(false);
  const [uploadState, setUploadState] = useState<UploadState>("idle");
  const [progress, setProgress] = useState(0);
  const [validationError, setValidationError] = useState<ResumeValidationError | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [lastFile, setLastFile] = useState<File | null>(null);
  const [successFileName, setSuccessFileName] = useState<string | null>(null);

  const runUpload = useCallback(
    async (file: File) => {
      const validation = validateResumeFile(file);
      if (validation) {
        setValidationError(validation);
        setUploadState("idle");
        return;
      }

      setValidationError(null);
      setErrorMessage(null);
      setLastFile(file);
      setUploadState("uploading");
      setProgress(0);

      try {
        const result = await mockUploadResume(file, { onProgress: setProgress });
        setUploadState("success");
        setSuccessFileName(result.fileName);
        onUploadComplete(result);

        window.setTimeout(() => {
          setUploadState("idle");
          setProgress(0);
          setSuccessFileName(null);
          if (fileInputRef.current) fileInputRef.current.value = "";
        }, 2500);
      } catch (err) {
        setUploadState("error");
        setErrorMessage(err instanceof Error ? err.message : "Upload failed. Please try again.");
      }
    },
    [fileInputRef, onUploadComplete],
  );

  function handleFiles(files: FileList | null) {
    if (!files || files.length === 0) {
      setValidationError("empty");
      return;
    }
    void runUpload(files[0]);
  }

  function handleDragOver(e: React.DragEvent) {
    e.preventDefault();
    setIsDragOver(true);
  }

  function handleDragLeave(e: React.DragEvent) {
    e.preventDefault();
    setIsDragOver(false);
  }

  function handleDrop(e: React.DragEvent) {
    e.preventDefault();
    setIsDragOver(false);
    handleFiles(e.dataTransfer.files);
  }

  function handleBrowseClick() {
    setValidationError(null);
    fileInputRef.current?.click();
  }

  function handleInputChange(e: React.ChangeEvent<HTMLInputElement>) {
    handleFiles(e.target.files);
  }

  function handleRetry() {
    if (lastFile) void runUpload(lastFile);
  }

  return (
    <div className="space-y-3">
      <input
        ref={fileInputRef}
        type="file"
        accept=".pdf,.doc,.docx,application/pdf,application/msword,application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        className="sr-only"
        onChange={handleInputChange}
        aria-hidden
      />

      <div
        onDragOver={handleDragOver}
        onDragLeave={handleDragLeave}
        onDrop={handleDrop}
        className={cn(
          "flex flex-col items-center justify-center rounded-lg border border-dashed px-6 py-10 text-center transition-colors",
          isDragOver ? "border-[#3d7a52] bg-[#eaf2ec]/40" : "border-border bg-muted/20",
          uploadState === "uploading" && "pointer-events-none opacity-80",
        )}
      >
        <UploadCloud className={cn("h-8 w-8", isDragOver ? "text-[#3d7a52]" : "text-foreground/30")} />
        <p className="mt-3 text-sm font-medium text-foreground/70">Drag and drop your resume here</p>
        <p className="mt-1 text-xs text-foreground/45">
          {RESUME_FORMATS_LABEL} · {RESUME_SIZE_LIMIT_LABEL}
        </p>
        <Button
          type="button"
          variant="outline"
          size="sm"
          className="mt-4"
          onClick={handleBrowseClick}
          disabled={uploadState === "uploading"}
        >
          Choose file
        </Button>
      </div>

      {validationError && (
        <div className="flex items-start gap-2 rounded-lg border border-destructive/30 bg-destructive/5 px-3 py-2.5 text-sm text-destructive">
          <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
          {resumeValidationMessage(validationError)}
        </div>
      )}

      {uploadState === "uploading" && (
        <div className="space-y-2 rounded-lg border border-border/60 bg-muted/20 px-4 py-3">
          <div className="flex items-center justify-between text-sm">
            <span className="text-foreground/70">Uploading{lastFile ? `: ${lastFile.name}` : "…"}</span>
            <span className="font-medium text-foreground">{progress}%</span>
          </div>
          <Progress value={progress} className="h-2" />
        </div>
      )}

      {uploadState === "success" && successFileName && (
        <div className="flex items-start gap-2 rounded-lg border border-[#3d7a52]/30 bg-[#eaf2ec]/50 px-3 py-2.5 text-sm text-[#1a3d2e]">
          <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0" />
          <span>
            <strong>{successFileName}</strong> uploaded successfully. Parsing will begin shortly.
          </span>
        </div>
      )}

      {uploadState === "error" && (
        <div className="flex flex-col gap-3 rounded-lg border border-destructive/30 bg-destructive/5 px-3 py-2.5 sm:flex-row sm:items-center sm:justify-between">
          <div className="flex items-start gap-2 text-sm text-destructive">
            <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
            {errorMessage ?? "Upload failed. Please try again."}
          </div>
          <Button type="button" variant="outline" size="sm" className="shrink-0 self-start" onClick={handleRetry}>
            <RefreshCw className="h-3.5 w-3.5" />
            Retry upload
          </Button>
        </div>
      )}
    </div>
  );
}
