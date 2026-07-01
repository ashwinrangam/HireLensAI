import { Building2, MapPin, Sparkles, Wifi } from "lucide-react";
import { Link } from "react-router";
import type { RecommendedJob } from "./mockRecommendations";
import {
  formatRecommendedJobSalary,
  formatRecommendedRemote,
} from "./mockRecommendations";
import { Button } from "../components/ui/button";
import { cn } from "../components/ui/utils";

type RecommendedJobCardProps = {
  job: RecommendedJob;
  saved: boolean;
  applied: boolean;
  onSave: () => void;
  onApply: () => void;
};

function matchStyles(pct: number) {
  if (pct >= 85) return "bg-[#eaf2ec] text-[#1a3d2e]";
  if (pct >= 70) return "bg-amber-50 text-amber-800";
  return "bg-muted text-foreground/55";
}

export function RecommendedJobCard({ job, saved, applied, onSave, onApply }: RecommendedJobCardProps) {
  return (
    <article className="rounded-xl border border-border/70 bg-white p-4 transition-shadow hover:shadow-sm sm:p-5">
      <Link to={`/candidate/jobs/${job.id}`} className="block group">
        <div className="flex items-start justify-between gap-3">
          <div className="min-w-0">
            <h3 className="text-base font-semibold text-foreground group-hover:text-[#3d7a52] transition-colors">
              {job.title}
            </h3>
            <p className="mt-0.5 flex items-center gap-1.5 text-sm text-foreground/60">
              <Building2 className="h-3.5 w-3.5 shrink-0" />
              {job.company}
            </p>
          </div>
          <span
            className={cn(
              "inline-flex shrink-0 items-center gap-1 rounded-full px-2.5 py-0.5 text-xs font-semibold tabular-nums",
              matchStyles(job.matchPercentage),
            )}
          >
            <Sparkles className="h-3 w-3" />
            {job.matchPercentage}%
          </span>
        </div>

        <div className="mt-3 flex flex-col gap-1 text-sm text-foreground/55 sm:flex-row sm:flex-wrap sm:gap-x-4">
          <span className="flex items-center gap-1.5">
            <MapPin className="h-3.5 w-3.5 shrink-0" />
            {job.location}
          </span>
          <span className="flex items-center gap-1.5">
            <Wifi className="h-3.5 w-3.5 shrink-0" />
            {formatRecommendedRemote(job.remoteStatus)}
          </span>
          <span className="font-medium text-foreground/70">{formatRecommendedJobSalary(job)}</span>
        </div>
      </Link>

      <div className="mt-4 flex flex-wrap gap-2 border-t border-border/40 pt-4">
        <Button type="button" size="sm" className="h-8 text-xs" disabled={applied} onClick={onApply}>
          {applied ? "Applied" : "Apply"}
        </Button>
        <Button
          type="button"
          variant={saved ? "default" : "outline"}
          size="sm"
          className={cn("h-8 text-xs", saved && "bg-[#1a2e1f] hover:bg-[#1a2e1f]")}
          onClick={onSave}
        >
          {saved ? "Saved" : "Save"}
        </Button>
        <Button type="button" variant="ghost" size="sm" className="h-8 text-xs" asChild>
          <Link to={`/candidate/jobs/${job.id}`}>View details</Link>
        </Button>
      </div>
    </article>
  );
}
