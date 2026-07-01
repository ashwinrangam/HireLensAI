import {
  AlertTriangle,
  Calendar,
  GraduationCap,
  HelpCircle,
  Sparkles,
} from "lucide-react";
import type { ProfileGap, ProfileGapType } from "./mockEnrichmentData";
import { Button } from "../../components/ui/button";
import { cn } from "../../components/ui/utils";

type ProfileGapsProps = {
  gaps: ProfileGap[];
  onChange: (gaps: ProfileGap[]) => void;
};

const gapIcons: Record<ProfileGapType, typeof AlertTriangle> = {
  missing_skill: Sparkles,
  missing_dates: Calendar,
  unclear_experience: HelpCircle,
  incomplete_education: GraduationCap,
};

const gapTypeLabel: Record<ProfileGapType, string> = {
  missing_skill: "Missing skill",
  missing_dates: "Missing dates",
  unclear_experience: "Unclear experience",
  incomplete_education: "Incomplete education",
};

export function ProfileGaps({ gaps, onChange }: ProfileGapsProps) {
  function updateGap(id: string, status: ProfileGap["status"]) {
    onChange(gaps.map((g) => (g.id === id ? { ...g, status } : g)));
  }

  const openGaps = gaps.filter((g) => g.status === "open");

  if (gaps.length === 0) {
    return (
      <p className="text-sm text-foreground/50">No profile gaps detected — your profile looks complete.</p>
    );
  }

  return (
    <div className="space-y-3">
      <div className="flex items-center justify-between gap-2">
        <div className="flex items-center gap-2">
          <AlertTriangle className="h-4 w-4 text-amber-600" />
          <h3 className="text-sm font-semibold text-foreground">Profile gaps</h3>
        </div>
        {openGaps.length > 0 && (
          <span className="text-xs text-foreground/45">{openGaps.length} open</span>
        )}
      </div>

      <ul className="space-y-2">
        {gaps.map((gap) => {
          const Icon = gapIcons[gap.type];
          return (
            <li
              key={gap.id}
              className={cn(
                "rounded-lg border px-4 py-3",
                gap.status === "open" && "border-amber-200/80 bg-amber-50/50",
                gap.status === "resolved" && "border-[#3d7a52]/30 bg-[#eaf2ec]/30 opacity-80",
                gap.status === "ignored" && "border-border/60 bg-muted/20 opacity-60",
              )}
            >
              <div className="flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between">
                <div className="flex gap-3 min-w-0">
                  <div className="flex h-8 w-8 shrink-0 items-center justify-center rounded-lg bg-white border border-border/60">
                    <Icon className="h-4 w-4 text-foreground/45" />
                  </div>
                  <div className="min-w-0">
                    <div className="flex flex-wrap items-center gap-2">
                      <p className="text-sm font-medium text-foreground">{gap.title}</p>
                      <span className="rounded-full bg-muted px-2 py-0.5 text-[10px] font-medium text-foreground/50">
                        {gapTypeLabel[gap.type]}
                      </span>
                    </div>
                    <p className="mt-1 text-sm text-foreground/60">{gap.description}</p>
                  </div>
                </div>

                {gap.status === "open" ? (
                  <div className="flex shrink-0 flex-wrap gap-1.5 self-start">
                    <Button type="button" size="sm" className="h-7 text-xs" onClick={() => updateGap(gap.id, "resolved")}>
                      Mark resolved
                    </Button>
                    <Button type="button" variant="ghost" size="sm" className="h-7 text-xs text-foreground/50" onClick={() => updateGap(gap.id, "ignored")}>
                      Ignore
                    </Button>
                  </div>
                ) : (
                  <span
                    className={cn(
                      "inline-flex shrink-0 rounded-full px-2.5 py-0.5 text-xs font-medium self-start",
                      gap.status === "resolved" ? "bg-[#eaf2ec] text-[#1a3d2e]" : "bg-muted text-foreground/45",
                    )}
                  >
                    {gap.status === "resolved" ? "Resolved" : "Ignored"}
                  </span>
                )}
              </div>
            </li>
          );
        })}
      </ul>
    </div>
  );
}
