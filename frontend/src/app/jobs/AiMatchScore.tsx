import { motion } from "motion/react";
import { Sparkles } from "lucide-react";
import type { AiMatchInfo } from "./mockJobDetails";
import { getMatchLevelStyles } from "./mockJobDetails";
import { AnimatedNumber } from "../components/motion";
import { cn } from "../components/ui/utils";

type AiMatchScoreProps = {
  match: AiMatchInfo;
};

const BREAKDOWN_LABELS: { key: keyof AiMatchInfo["breakdown"]; label: string }[] = [
  { key: "skills", label: "Skills" },
  { key: "experience", label: "Experience" },
  { key: "location", label: "Location" },
  { key: "seniority", label: "Seniority" },
];

export function AiMatchScore({ match }: AiMatchScoreProps) {
  const styles = getMatchLevelStyles(match.level);

  return (
    <section className={cn("rounded-xl border p-5 sm:p-6", styles.ring)}>
      <div className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
        <div className="flex items-start gap-3">
          <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-white/80">
            <Sparkles className={cn("h-5 w-5", styles.text)} />
          </div>
          <div>
            <p className="text-xs font-medium uppercase tracking-wide text-foreground/45">AI match score</p>
            <div className="mt-1 flex items-baseline gap-2">
              <AnimatedNumber
                value={match.percentage}
                suffix="%"
                className={cn("text-3xl font-semibold tabular-nums", styles.text)}
              />
              <span className={cn("text-sm font-medium", styles.text)}>{styles.label}</span>
            </div>
            <p className="mt-2 max-w-md text-sm text-foreground/60">{match.summary}</p>
          </div>
        </div>
      </div>

      <div className="mt-5 space-y-3 border-t border-border/40 pt-5">
        <p className="text-xs font-semibold uppercase tracking-wide text-foreground/45">Match breakdown</p>
        <ul className="grid gap-3 sm:grid-cols-2">
          {BREAKDOWN_LABELS.filter(({ key }) => match.breakdown[key] !== null).map(({ key, label }) => {
            const value = match.breakdown[key] as number;
            return (
              <li key={key}>
                <div className="flex items-center justify-between text-xs text-foreground/55">
                  <span>{label}</span>
                  <span className="font-medium tabular-nums text-foreground">{value}%</span>
                </div>
                <div className="mt-1.5 h-1.5 overflow-hidden rounded-full bg-white/60">
                  <motion.div
                    className={cn("h-full rounded-full", styles.bar)}
                    initial={{ width: 0 }}
                    animate={{ width: `${value}%` }}
                    transition={{ duration: 0.8, ease: [0.22, 1, 0.36, 1] }}
                  />
                </div>
              </li>
            );
          })}
        </ul>
      </div>
    </section>
  );
}
