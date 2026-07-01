import {
  AlertTriangle,
  Briefcase,
  GraduationCap,
  MapPin,
  Sparkles,
  TrendingUp,
} from "lucide-react";
import type { MatchGap, MatchGapType } from "./mockCandidateJobMatch";
import { GAP_TYPE_LABELS } from "./mockCandidateJobMatch";

type MatchGapsSectionProps = {
  gaps: MatchGap[];
};

const GAP_ICONS: Record<MatchGapType, typeof AlertTriangle> = {
  missing_skill: Sparkles,
  experience_mismatch: Briefcase,
  seniority_mismatch: TrendingUp,
  location_mismatch: MapPin,
  incomplete_profile: GraduationCap,
};

export function MatchGapsSection({ gaps }: MatchGapsSectionProps) {
  if (gaps.length === 0) {
    return (
      <section className="rounded-xl border border-border/70 bg-white p-5 sm:p-6">
        <h2 className="text-sm font-semibold text-foreground">Match gaps</h2>
        <p className="mt-3 text-sm text-foreground/50">No significant gaps detected for this candidate-job pairing.</p>
      </section>
    );
  }

  return (
    <section className="rounded-xl border border-border/70 bg-white p-5 sm:p-6">
      <div className="flex items-center gap-2">
        <AlertTriangle className="h-4 w-4 text-amber-600" />
        <h2 className="text-sm font-semibold text-foreground">Match gaps</h2>
      </div>

      <ul className="mt-4 space-y-3">
        {gaps.map((gap) => {
          const Icon = GAP_ICONS[gap.type];
          return (
            <li key={gap.id} className="flex gap-3 rounded-lg border border-amber-200/60 bg-amber-50/40 px-4 py-3">
              <div className="flex h-8 w-8 shrink-0 items-center justify-center rounded-lg bg-white">
                <Icon className="h-4 w-4 text-amber-700" />
              </div>
              <div className="min-w-0">
                <div className="flex flex-wrap items-center gap-2">
                  <p className="text-sm font-medium text-foreground">{gap.title}</p>
                  <span className="rounded-full bg-white px-2 py-0.5 text-[10px] font-medium text-foreground/50">
                    {GAP_TYPE_LABELS[gap.type]}
                  </span>
                </div>
                <p className="mt-1 text-sm text-foreground/60">{gap.explanation}</p>
              </div>
            </li>
          );
        })}
      </ul>
    </section>
  );
}
