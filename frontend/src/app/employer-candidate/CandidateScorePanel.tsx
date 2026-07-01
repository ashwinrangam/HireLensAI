import type { CandidateScoreBreakdown } from "./mockEmployerCandidateProfile";
import { getScoreLevel, getScoreLevelStyles } from "./mockEmployerCandidateProfile";
import { cn } from "../components/ui/utils";

type CandidateScorePanelProps = {
  overallScore: number;
  breakdown: CandidateScoreBreakdown;
};

const BREAKDOWN_LABELS: { key: keyof CandidateScoreBreakdown; label: string }[] = [
  { key: "skills", label: "Skills" },
  { key: "experience", label: "Experience" },
  { key: "seniority", label: "Seniority" },
  { key: "location", label: "Location" },
  { key: "education", label: "Education" },
];

export function CandidateScorePanel({ overallScore, breakdown }: CandidateScorePanelProps) {
  const level = getScoreLevel(overallScore);
  const styles = getScoreLevelStyles(level);

  return (
    <section className={cn("rounded-xl border p-5 sm:p-6", styles.ring)}>
      <h2 className="text-sm font-semibold text-foreground">Match score</h2>
      <div className="mt-3 flex items-baseline gap-2">
        <span className={cn("text-4xl font-semibold tabular-nums", styles.text)}>{overallScore}%</span>
        <span className={cn("text-sm font-medium", styles.text)}>
          {level === "high" ? "Strong match" : level === "medium" ? "Moderate match" : "Lower match"}
        </span>
      </div>

      <div className="mt-5 space-y-3">
        <p className="text-xs font-semibold uppercase tracking-wide text-foreground/45">Score breakdown</p>
        <ul className="space-y-3">
          {BREAKDOWN_LABELS.map(({ key, label }) => {
            const value = breakdown[key];
            return (
              <li key={key}>
                <div className="flex items-center justify-between text-xs text-foreground/55">
                  <span>{label}</span>
                  <span className="font-medium tabular-nums text-foreground">{value}%</span>
                </div>
                <div className="mt-1.5 h-1.5 overflow-hidden rounded-full bg-white/60">
                  <div className={cn("h-full rounded-full", styles.bar)} style={{ width: `${value}%` }} />
                </div>
              </li>
            );
          })}
        </ul>
      </div>
    </section>
  );
}
