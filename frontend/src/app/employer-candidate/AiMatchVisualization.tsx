import { useCallback, useEffect, useState } from "react";
import { AlertCircle, Inbox, Loader2, RefreshCw, Sparkles } from "lucide-react";
import { fetchCandidateJobMatch } from "./mockCandidateJobMatchApi";
import type { CandidateJobMatch } from "./mockCandidateJobMatch";
import { getScoreLevel, getScoreLevelStyles } from "./mockEmployerCandidateProfile";
import { SkillOverlapCard } from "./SkillOverlapCard";
import { MatchGapsSection } from "./MatchGapsSection";
import { MatchRecommendationsPanel } from "./MatchRecommendationsPanel";
import { MatchBreakdownCards } from "./MatchBreakdownCards";
import { Button } from "../components/ui/button";
import { cn } from "../components/ui/utils";

type AiMatchVisualizationProps = {
  candidateId: string;
};

type VizLoadState = "loading" | "success" | "error" | "empty";

function VizSkeleton() {
  return (
    <div className="space-y-4 animate-pulse">
      <div className="h-24 rounded-xl bg-muted/40" />
      <div className="grid grid-cols-5 gap-3">
        {[1, 2, 3, 4, 5].map((i) => (
          <div key={i} className="h-16 rounded-lg bg-muted/30" />
        ))}
      </div>
      <div className="h-48 rounded-xl bg-muted/40" />
    </div>
  );
}

export function AiMatchVisualization({ candidateId }: AiMatchVisualizationProps) {
  const [loadState, setLoadState] = useState<VizLoadState>("loading");
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [match, setMatch] = useState<CandidateJobMatch | null>(null);

  const loadMatch = useCallback(async () => {
    setLoadState("loading");
    setErrorMessage(null);

    try {
      const result = await fetchCandidateJobMatch(candidateId);
      if (!result) {
        setMatch(null);
        setLoadState("empty");
      } else {
        setMatch(result);
        setLoadState("success");
      }
    } catch (err) {
      setLoadState("error");
      setErrorMessage(err instanceof Error ? err.message : "Failed to load match data.");
    }
  }, [candidateId]);

  useEffect(() => {
    void loadMatch();
  }, [loadMatch]);

  if (loadState === "loading") {
    return (
      <div className="space-y-3">
        <div className="flex items-center gap-2 text-sm text-foreground/55">
          <Loader2 className="h-4 w-4 animate-spin" />
          Loading AI match analysis…
        </div>
        <VizSkeleton />
      </div>
    );
  }

  if (loadState === "error") {
    return (
      <div className="flex flex-col items-center gap-3 rounded-xl border border-destructive/30 bg-destructive/5 px-6 py-10 text-center">
        <AlertCircle className="h-7 w-7 text-destructive/70" />
        <p className="text-sm font-medium text-foreground">{errorMessage}</p>
        <Button type="button" variant="outline" size="sm" onClick={() => void loadMatch()}>
          <RefreshCw className="h-3.5 w-3.5" />
          Retry
        </Button>
      </div>
    );
  }

  if (loadState === "empty") {
    return (
      <div className="flex flex-col items-center gap-3 rounded-xl border border-dashed border-border/70 bg-muted/10 px-6 py-10 text-center">
        <Inbox className="h-7 w-7 text-foreground/25" />
        <p className="text-sm font-medium text-foreground/70">No match data available</p>
        <p className="text-xs text-foreground/45">AI matching analysis will appear once job and profile data are linked.</p>
      </div>
    );
  }

  if (!match) return null;

  const level = getScoreLevel(match.overallScore);
  const styles = getScoreLevelStyles(level);

  return (
    <div className="space-y-6">
      <section className={cn("rounded-xl border p-5 sm:p-6", styles.ring)}>
        <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
          <div className="flex items-start gap-3">
            <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-white/80">
              <Sparkles className={cn("h-5 w-5", styles.text)} />
            </div>
            <div>
              <p className="text-xs font-medium uppercase tracking-wide text-foreground/45">AI match score</p>
              <p className="text-sm text-foreground/55">Candidate vs. {match.jobTitle}</p>
              <div className="mt-1 flex items-baseline gap-2">
                <span className={cn("text-4xl font-semibold tabular-nums", styles.text)}>{match.overallScore}%</span>
                <span className={cn("text-sm font-medium", styles.text)}>
                  {level === "high" ? "Strong fit" : level === "medium" ? "Moderate fit" : "Lower fit"}
                </span>
              </div>
            </div>
          </div>
        </div>

        <div className="mt-5">
          <p className="mb-3 text-xs font-semibold uppercase tracking-wide text-foreground/45">Dimension breakdown</p>
          <MatchBreakdownCards breakdown={match.breakdown} />
        </div>
      </section>

      <SkillOverlapCard overlap={match.skillOverlap} />
      <MatchGapsSection gaps={match.gaps} />
      <MatchRecommendationsPanel recommendations={match.recommendations} />

      <p className="rounded-lg border border-border/60 bg-muted/10 px-4 py-3 text-xs text-foreground/50">
        <Sparkles className="mb-1 inline h-3.5 w-3.5 text-[#3d7a52]" /> AI-assisted matching insights are generated from
        candidate profile and job requirement data. Employers should review and validate recommendations before making
        hiring decisions. Backend integration: BE-018.
      </p>
    </div>
  );
}
