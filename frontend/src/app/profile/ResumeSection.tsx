import { useRef, useState } from "react";
import { CheckCircle2, FileText, Loader2 } from "lucide-react";
import type { ResumeInfo, ResumeVersion } from "./mockCandidateProfile";
import { ProfileSection } from "./ProfileSection";
import { ResumeUpload, type ResumeUploadResult } from "./ResumeUpload";
import { ResumeVersionHistory } from "./ResumeVersionHistory";

type ResumeSectionProps = {
  resume: ResumeInfo;
  initialVersions: ResumeVersion[];
};

function ParsingStatus({ resume }: { resume: ResumeInfo }) {
  if (resume.parsingStatus === "parsing") {
    return (
      <div className="flex items-center gap-2 text-sm text-foreground/60">
        <Loader2 className="h-4 w-4 animate-spin" />
        Parsing resume…
      </div>
    );
  }

  if (resume.parsingStatus === "parsed") {
    return (
      <div className="flex items-start gap-2 text-sm text-foreground/70">
        <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0 text-[#3d7a52]" />
        {resume.parsingMessage}
      </div>
    );
  }

  return (
    <p className="text-sm text-foreground/50">{resume.parsingMessage}</p>
  );
}

function versionToResumeInfo(version: ResumeVersion): ResumeInfo {
  const parsingStatus =
    version.status === "parsing"
      ? "parsing"
      : version.status === "parsed"
        ? "parsed"
        : version.status === "failed"
          ? "failed"
          : "idle";

  return {
    fileName: version.fileName,
    uploadedAt: version.uploadedAt,
    parsingStatus,
    parsingMessage: version.parsingMessage ?? "Upload complete — parsing will begin shortly.",
  };
}

export function ResumeSection({ resume, initialVersions }: ResumeSectionProps) {
  const fileInputRef = useRef<HTMLInputElement>(null);
  const [versions, setVersions] = useState<ResumeVersion[]>(initialVersions);

  const activeVersion = versions.find((v) => v.isActive) ?? versions[0];
  const activeResume = activeVersion ? versionToResumeInfo(activeVersion) : resume;

  function handleUploadComplete(result: ResumeUploadResult) {
    setVersions((prev) => {
      const deactivated = prev.map((v) => ({ ...v, isActive: false }));
      const newVersion: ResumeVersion = {
        id: result.id,
        fileName: result.fileName,
        uploadedAt: result.uploadedAt,
        fileSize: result.fileSize,
        status: "parsing",
        isActive: true,
        parsingMessage: "Parsing resume…",
      };

      // Simulate parsing completion after upload
      window.setTimeout(() => {
        setVersions((current) =>
          current.map((v) =>
            v.id === result.id
              ? {
                  ...v,
                  status: "parsed",
                  parsingMessage: "Resume parsed — skills and experience extracted.",
                }
              : v,
          ),
        );
      }, 3000);

      return [newVersion, ...deactivated];
    });
  }

  function handleSetActive(id: string) {
    setVersions((prev) =>
      prev.map((v) => ({
        ...v,
        isActive: v.id === id,
        status: v.id === id && v.status === "inactive" ? "parsed" : v.status,
      })),
    );
  }

  function handleDelete(id: string) {
    setVersions((prev) => {
      const target = prev.find((v) => v.id === id);
      if (!target || (target.isActive && prev.length === 1)) return prev;

      const next = prev.filter((v) => v.id !== id);
      if (target.isActive && next.length > 0) {
        return next.map((v, i) => ({ ...v, isActive: i === 0 }));
      }
      return next;
    });
  }

  function handleDeactivate(id: string) {
    setVersions((prev) =>
      prev.map((v) => (v.id === id ? { ...v, status: "inactive" as const, isActive: false } : v)),
    );
  }

  function handleHeaderUploadClick() {
    fileInputRef.current?.click();
  }

  return (
    <ProfileSection
      title="Resume"
      description="Upload your resume for AI parsing and matching."
      onAddLabel="Upload"
      onAddClick={handleHeaderUploadClick}
    >
      <div className="space-y-5">
        <ResumeUpload onUploadComplete={handleUploadComplete} fileInputRef={fileInputRef} />

        {activeVersion && (
          <div className="flex flex-col gap-3 rounded-lg border border-border/60 bg-muted/20 px-4 py-3 sm:flex-row sm:items-center sm:justify-between">
            <div className="flex items-center gap-3 min-w-0">
              <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-white border border-border/60">
                <FileText className="h-5 w-5 text-foreground/50" />
              </div>
              <div className="min-w-0">
                <p className="truncate text-sm font-medium text-foreground">{activeResume.fileName}</p>
                <p className="text-xs text-foreground/45">Uploaded {activeResume.uploadedAt}</p>
              </div>
            </div>
            <span className="inline-flex w-fit rounded-full bg-[#eaf2ec] px-2.5 py-1 text-xs font-medium text-[#1a3d2e]">
              Active resume
            </span>
          </div>
        )}

        <ParsingStatus resume={activeResume} />

        <ResumeVersionHistory
          versions={versions}
          onSetActive={handleSetActive}
          onDelete={handleDelete}
          onDeactivate={handleDeactivate}
        />
      </div>
    </ProfileSection>
  );
}
