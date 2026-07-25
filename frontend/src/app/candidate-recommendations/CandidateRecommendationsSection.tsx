import { useCallback, useEffect, useState } from "react";
import { Link } from "react-router";
import { motion } from "motion/react";
import { AlertCircle, Inbox, Loader2, RefreshCw, Sparkles } from "lucide-react";
import { fetchCandidateRecommendations } from "./mockRecommendationsApi";
import type { CandidateRecommendations } from "./mockRecommendations";
import { RecommendedJobCard } from "./RecommendedJobCard";
import { SuggestedActionsList } from "./SuggestedActionsList";
import { fadeUpItem, staggerContainer } from "../components/motion";
import { Button } from "../components/ui/button";

type LoadState = "loading" | "success" | "error" | "empty";

function RecommendationsSkeleton() {
  return (
    <div className="grid gap-6 lg:grid-cols-2 animate-pulse">
      <div className="space-y-3">
        <div className="h-32 rounded-xl bg-muted/40" />
        <div className="h-32 rounded-xl bg-muted/40" />
      </div>
      <div className="h-64 rounded-xl bg-muted/40" />
    </div>
  );
}

export function CandidateRecommendationsSection() {
  const [loadState, setLoadState] = useState<LoadState>("loading");
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [data, setData] = useState<CandidateRecommendations | null>(null);
  const [savedJobIds, setSavedJobIds] = useState<Set<string>>(new Set());
  const [appliedJobIds, setAppliedJobIds] = useState<Set<string>>(new Set());
  const [dismissedActionIds, setDismissedActionIds] = useState<Set<string>>(new Set());

  const loadRecommendations = useCallback(async () => {
    setLoadState("loading");
    setErrorMessage(null);

    try {
      const result = await fetchCandidateRecommendations();
      const isEmpty = result.jobs.length === 0;
      setData(result);
      setLoadState(isEmpty ? "empty" : "success");
    } catch (err) {
      setLoadState("error");
      setErrorMessage(err instanceof Error ? err.message : "Failed to load recommendations.");
    }
  }, []);

  useEffect(() => {
    void loadRecommendations();
  }, [loadRecommendations]);

  function toggleSave(jobId: string) {
    setSavedJobIds((prev) => {
      const next = new Set(prev);
      if (next.has(jobId)) next.delete(jobId);
      else next.add(jobId);
      return next;
    });
  }

  function markApplied(jobId: string) {
    setAppliedJobIds((prev) => new Set(prev).add(jobId));
  }

  function dismissAction(id: string) {
    setDismissedActionIds((prev) => new Set(prev).add(id));
  }

  return (
    <section className="space-y-6">
      <div className="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
        <div className="flex items-center gap-2">
          <Sparkles className="h-4 w-4 text-[#3d7a52]" />
          <h2 className="text-sm font-semibold text-foreground">Recommended for you</h2>
        </div>
        <Button type="button" variant="ghost" size="sm" className="h-7 self-start text-xs text-foreground/50" asChild>
          <Link to="/candidate/jobs">Browse all jobs</Link>
        </Button>
      </div>

      {loadState === "loading" && (
        <>
          <div className="flex items-center gap-2 text-sm text-foreground/55">
            <Loader2 className="h-4 w-4 animate-spin" />
            Loading recommendations…
          </div>
          <RecommendationsSkeleton />
        </>
      )}

      {loadState === "error" && (
        <div className="flex flex-col items-center gap-3 rounded-xl border border-destructive/30 bg-destructive/5 px-6 py-10 text-center">
          <AlertCircle className="h-7 w-7 text-destructive/70" />
          <p className="text-sm font-medium text-foreground">{errorMessage}</p>
          <Button type="button" variant="outline" size="sm" onClick={() => void loadRecommendations()}>
            <RefreshCw className="h-3.5 w-3.5" />
            Retry
          </Button>
        </div>
      )}

      {loadState === "empty" && (
        <div className="flex flex-col items-center gap-3 rounded-xl border border-dashed border-border/70 bg-muted/10 px-6 py-10 text-center">
          <Inbox className="h-7 w-7 text-foreground/25" />
          <p className="text-sm font-medium text-foreground/70">No recommendations yet</p>
          <p className="max-w-sm text-xs text-foreground/45">
            Complete your profile and upload a resume to get personalised job matches.
          </p>
          <Button type="button" variant="outline" size="sm" asChild>
            <Link to="/candidate/profile">Complete profile</Link>
          </Button>
        </div>
      )}

      {loadState === "success" && data && (
        <div className={data.actions.length > 0 ? "grid gap-6 lg:grid-cols-2" : "grid gap-6"}>
          <div>
            <h3 className="mb-3 text-xs font-semibold uppercase tracking-wide text-foreground/45">Top jobs</h3>
            <motion.ul
              className="space-y-3"
              variants={staggerContainer}
              initial="hidden"
              animate="show"
            >
              {data.jobs.map((job) => (
                <motion.li key={job.id} variants={fadeUpItem}>
                  <RecommendedJobCard
                    job={job}
                    saved={savedJobIds.has(job.id)}
                    applied={appliedJobIds.has(job.id)}
                    onSave={() => toggleSave(job.id)}
                    onApply={() => markApplied(job.id)}
                  />
                </motion.li>
              ))}
            </motion.ul>
          </div>

          {data.actions.length > 0 && (
            <div className="rounded-xl border border-border/70 bg-white p-5 sm:p-6">
              <h3 className="text-xs font-semibold uppercase tracking-wide text-foreground/45">Suggested actions</h3>
              <p className="mt-1 text-xs text-foreground/45">Improve your profile to boost match quality</p>
              <div className="mt-4">
                <SuggestedActionsList
                  actions={data.actions}
                  dismissedIds={dismissedActionIds}
                  onDismiss={dismissAction}
                />
              </div>
            </div>
          )}
        </div>
      )}
    </section>
  );
}
