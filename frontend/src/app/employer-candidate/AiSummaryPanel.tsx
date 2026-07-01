import { AlertCircle, CheckCircle2, Sparkles } from "lucide-react";
import type { EmployerCandidateProfile } from "./mockEmployerCandidateProfile";

type AiSummaryPanelProps = {
  aiSummary: EmployerCandidateProfile["aiSummary"];
};

export function AiSummaryPanel({ aiSummary }: AiSummaryPanelProps) {
  return (
    <section className="rounded-xl border border-border/70 bg-white p-5 sm:p-6">
      <div className="flex items-center gap-2">
        <Sparkles className="h-4 w-4 text-[#3d7a52]" />
        <h2 className="text-sm font-semibold text-foreground">AI summary</h2>
      </div>

      <p className="mt-3 text-sm leading-relaxed text-foreground/65">{aiSummary.summary}</p>

      <div className="mt-5 grid gap-4 sm:grid-cols-3">
        <div className="rounded-lg border border-[#3d7a52]/20 bg-[#eaf2ec]/30 p-4">
          <div className="flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wide text-[#1a3d2e]">
            <CheckCircle2 className="h-3.5 w-3.5" />
            Strengths
          </div>
          <ul className="mt-2 space-y-1.5 text-sm text-foreground/65">
            {aiSummary.strengths.map((item) => (
              <li key={item} className="flex gap-1.5">
                <span className="text-[#3d7a52]">·</span>
                {item}
              </li>
            ))}
          </ul>
        </div>

        <div className="rounded-lg border border-amber-200/60 bg-amber-50/50 p-4">
          <div className="flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wide text-amber-900">
            <AlertCircle className="h-3.5 w-3.5" />
            Gaps
          </div>
          <ul className="mt-2 space-y-1.5 text-sm text-foreground/65">
            {aiSummary.gaps.map((item) => (
              <li key={item} className="flex gap-1.5">
                <span className="text-amber-700">·</span>
                {item}
              </li>
            ))}
          </ul>
        </div>

        <div className="rounded-lg border border-border/60 bg-muted/10 p-4">
          <div className="text-xs font-semibold uppercase tracking-wide text-foreground/45">Recommended next steps</div>
          <ul className="mt-2 space-y-1.5 text-sm text-foreground/65">
            {aiSummary.nextSteps.map((item) => (
              <li key={item} className="flex gap-1.5">
                <span className="text-foreground/30">·</span>
                {item}
              </li>
            ))}
          </ul>
        </div>
      </div>
    </section>
  );
}
