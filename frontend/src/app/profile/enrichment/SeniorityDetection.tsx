import { useState } from "react";
import { TrendingUp } from "lucide-react";
import type { DetectedSeniority } from "./mockEnrichmentData";
import { SENIORITY_OPTIONS } from "./mockEnrichmentData";
import { Button } from "../../components/ui/button";
import { cn } from "../../components/ui/utils";

type SeniorityDetectionProps = {
  seniority: DetectedSeniority;
  onChange: (seniority: DetectedSeniority) => void;
};

export function SeniorityDetection({ seniority, onChange }: SeniorityDetectionProps) {
  const [changing, setChanging] = useState(false);

  const displayLevel = seniority.selectedLevel ?? seniority.level;

  if (!seniority.level) {
    return (
      <p className="text-sm text-foreground/50">Seniority level could not be detected from your resume.</p>
    );
  }

  return (
    <div className="space-y-3">
      <div className="flex items-center gap-2">
        <TrendingUp className="h-4 w-4 text-[#3d7a52]" />
        <h3 className="text-sm font-semibold text-foreground">Detected seniority</h3>
      </div>

      <div className="rounded-lg border border-border/60 bg-muted/10 px-4 py-4">
        <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
          <div>
            <p className="text-xs text-foreground/45">AI suggests</p>
            <p className="mt-0.5 text-lg font-semibold text-foreground">{displayLevel}</p>
            <p className="mt-1 text-xs text-foreground/45">
              {Math.round(seniority.confidence * 100)}% confidence based on experience duration and role titles
            </p>
          </div>
          <span
            className={cn(
              "inline-flex w-fit rounded-full px-2.5 py-0.5 text-xs font-medium",
              seniority.status === "confirmed" && "bg-[#eaf2ec] text-[#1a3d2e]",
              seniority.status === "changed" && "bg-blue-50 text-blue-800",
              seniority.status === "pending" && "bg-muted text-foreground/55",
            )}
          >
            {seniority.status === "confirmed" ? "Confirmed" : seniority.status === "changed" ? "Updated" : "Pending"}
          </span>
        </div>

        {changing ? (
          <div className="mt-4 space-y-3 border-t border-border/40 pt-4">
            <p className="text-xs font-medium text-foreground/55">Select your seniority level</p>
            <div className="flex flex-wrap gap-2">
              {SENIORITY_OPTIONS.map((level) => (
                <button
                  key={level}
                  type="button"
                  onClick={() => {
                    onChange({ ...seniority, selectedLevel: level, status: "changed" });
                    setChanging(false);
                  }}
                  className={cn(
                    "rounded-full border px-3 py-1.5 text-xs font-medium transition-colors",
                    displayLevel === level
                      ? "border-[#3d7a52] bg-[#eaf2ec] text-[#1a3d2e]"
                      : "border-border bg-white text-foreground/60 hover:border-foreground/20",
                  )}
                >
                  {level}
                </button>
              ))}
            </div>
            <Button type="button" variant="ghost" size="sm" className="h-7 text-xs" onClick={() => setChanging(false)}>
              Cancel
            </Button>
          </div>
        ) : (
          <div className="mt-4 flex flex-wrap gap-2 border-t border-border/40 pt-4">
            <Button
              type="button"
              size="sm"
              className="h-8 text-xs"
              onClick={() => onChange({ ...seniority, status: "confirmed", selectedLevel: displayLevel })}
            >
              Confirm seniority
            </Button>
            <Button type="button" variant="outline" size="sm" className="h-8 text-xs" onClick={() => setChanging(true)}>
              Change level
            </Button>
          </div>
        )}
      </div>
    </div>
  );
}
