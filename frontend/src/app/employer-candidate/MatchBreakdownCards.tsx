import type { MatchBreakdownExtended } from "./mockCandidateJobMatch";
import { getScoreLevel, getScoreLevelStyles } from "./mockEmployerCandidateProfile";
import { cn } from "../components/ui/utils";

type MatchBreakdownCardsProps = {
  breakdown: MatchBreakdownExtended;
};

const BREAKDOWN_ITEMS: { key: keyof MatchBreakdownExtended; label: string }[] = [
  { key: "skills", label: "Skills" },
  { key: "experience", label: "Experience" },
  { key: "seniority", label: "Seniority" },
  { key: "domain", label: "Domain" },
  { key: "location", label: "Location" },
];

export function MatchBreakdownCards({ breakdown }: MatchBreakdownCardsProps) {
  return (
    <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-5">
      {BREAKDOWN_ITEMS.map(({ key, label }) => {
        const value = breakdown[key];
        const level = getScoreLevel(value);
        const styles = getScoreLevelStyles(level);

        return (
          <div key={key} className={cn("rounded-lg border p-3 text-center", styles.ring)}>
            <p className="text-xs font-medium text-foreground/45">{label}</p>
            <p className={cn("mt-1 text-xl font-semibold tabular-nums", styles.text)}>{value}%</p>
          </div>
        );
      })}
    </div>
  );
}
