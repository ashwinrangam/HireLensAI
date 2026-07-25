import { Building2, MapPin, Sparkles } from "lucide-react";
import { Link } from "react-router";
import type { RecommendedJob } from "./mockAiSearchApi";
import { Button } from "../components/ui/button";
import { cn } from "../components/ui/utils";

type JobRecommendationCardProps = {
  job: RecommendedJob;
  saved: boolean;
  applied: boolean;
  onSave: () => void;
  onApply: () => void;
};

function matchColor(percentage: number) {
  if (percentage >= 80) return "text-[#3d7a52] bg-[#eaf2ec]";
  if (percentage >= 60) return "text-amber-800 bg-amber-50";
  return "text-foreground/55 bg-muted";
}

export function JobRecommendationCard({ job, saved, applied, onSave, onApply }: JobRecommendationCardProps) {
  return (
    <article className="rounded-lg border border-border/60 bg-muted/10 p-3 transition-colors hover:border-[#3d7a52]/30 sm:p-4">
      <Link to={`/candidate/jobs/${job.id}`} className="block min-w-0 group">
        <div className="flex items-start justify-between gap-2">
          <div className="min-w-0">
            <h4 className="text-sm font-semibold text-foreground group-hover:text-[#3d7a52] transition-colors">
              {job.title}
            </h4>
            <p className="mt-0.5 flex items-center gap-1 text-xs text-foreground/55">
              <Building2 className="h-3 w-3 shrink-0" />
              {job.company}
            </p>
          </div>
          {job.matchPercentage !== null && (
            <span
              className={cn(
                "inline-flex shrink-0 items-center gap-1 rounded-full px-2 py-0.5 text-xs font-semibold tabular-nums",
                matchColor(job.matchPercentage),
              )}
            >
              <Sparkles className="h-3 w-3" />
              {job.matchPercentage}%
            </span>
          )}
        </div>
        <p className="mt-2 flex items-center gap-1 text-xs text-foreground/50">
          <MapPin className="h-3 w-3 shrink-0" />
          {job.location}
        </p>
      </Link>

      <div className="mt-3 flex flex-wrap gap-2">
        <Button type="button" size="sm" className="h-7 text-xs" disabled={applied} onClick={onApply}>
          {applied ? "Applied" : "Apply"}
        </Button>
        <Button
          type="button"
          variant={saved ? "default" : "outline"}
          size="sm"
          className={cn("h-7 text-xs", saved && "bg-[#1a2e1f] hover:bg-[#1a2e1f]")}
          onClick={onSave}
        >
          {saved ? "Saved" : "Save"}
        </Button>
        <Button type="button" variant="ghost" size="sm" className="h-7 text-xs" asChild>
          <Link to={`/candidate/jobs/${job.id}`}>View details</Link>
        </Button>
      </div>
    </article>
  );
}
