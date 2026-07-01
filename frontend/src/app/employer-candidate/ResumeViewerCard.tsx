import { CheckCircle2, Download, FileText, Loader2 } from "lucide-react";
import type { CandidateResumeInfo } from "./mockEmployerCandidateProfile";
import { Button } from "../components/ui/button";

type ResumeViewerCardProps = {
  resume: CandidateResumeInfo;
};

function ParsingStatus({ resume }: { resume: CandidateResumeInfo }) {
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

  return <p className="text-sm text-destructive">{resume.parsingMessage || "Parsing failed."}</p>;
}

export function ResumeViewerCard({ resume }: ResumeViewerCardProps) {
  return (
    <section className="rounded-xl border border-border/70 bg-white p-5 sm:p-6">
      <h2 className="text-sm font-semibold text-foreground">Resume</h2>

      <div className="mt-4 flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div className="flex items-center gap-3 min-w-0">
          <div className="flex h-12 w-12 shrink-0 items-center justify-center rounded-lg border border-border/60 bg-muted/20">
            <FileText className="h-6 w-6 text-foreground/45" />
          </div>
          <div className="min-w-0">
            <p className="truncate text-sm font-medium text-foreground">{resume.fileName}</p>
            <p className="text-xs text-foreground/45">Uploaded {resume.uploadedAt}</p>
          </div>
        </div>
        <div className="flex flex-wrap gap-2">
          <Button type="button" variant="outline" size="sm">
            View resume
          </Button>
          <Button type="button" variant="outline" size="sm">
            <Download className="h-3.5 w-3.5" />
            Download
          </Button>
        </div>
      </div>

      <div className="mt-4 rounded-lg border border-dashed border-border/70 bg-muted/10 px-4 py-8 text-center">
        <FileText className="mx-auto h-8 w-8 text-foreground/25" />
        <p className="mt-2 text-sm text-foreground/50">Resume viewer placeholder</p>
        <p className="mt-1 text-xs text-foreground/40">PDF preview will render here when backend integration is complete.</p>
      </div>

      <div className="mt-4">
        <ParsingStatus resume={resume} />
      </div>
    </section>
  );
}
