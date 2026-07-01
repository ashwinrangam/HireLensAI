import { useCallback, useEffect, useState } from "react";
import { AlertCircle, Inbox, ListChecks, Loader2, RefreshCw, Sparkles } from "lucide-react";
import { fetchShortlist } from "./mockShortlistApi";
import type { PipelineStage, ShortlistCandidate, ShortlistData } from "./mockShortlist";
import { ShortlistCandidateCard } from "./ShortlistCandidateCard";
import { Button } from "../components/ui/button";

type LoadState = "loading" | "success" | "error" | "empty";

function ShortlistSkeleton() {
  return (
    <div className="space-y-4 animate-pulse">
      {[1, 2, 3].map((i) => (
        <div key={i} className="h-64 rounded-xl bg-muted/40" />
      ))}
    </div>
  );
}

export default function EmployerShortlistPage() {
  const [loadState, setLoadState] = useState<LoadState>("loading");
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [data, setData] = useState<ShortlistData | null>(null);
  const [candidates, setCandidates] = useState<ShortlistCandidate[]>([]);

  const loadShortlist = useCallback(async () => {
    setLoadState("loading");
    setErrorMessage(null);

    try {
      const result = await fetchShortlist();
      if (result.candidates.length === 0) {
        setData(result);
        setCandidates([]);
        setLoadState("empty");
      } else {
        setData(result);
        setCandidates(result.candidates);
        setLoadState("success");
      }
    } catch (err) {
      setLoadState("error");
      setErrorMessage(err instanceof Error ? err.message : "Failed to load shortlist.");
    }
  }, []);

  useEffect(() => {
    void loadShortlist();
  }, [loadShortlist]);

  function handleStageChange(id: string, stage: PipelineStage) {
    setCandidates((prev) => prev.map((c) => (c.id === id ? { ...c, pipelineStage: stage } : c)));
  }

  function handleAddTag(id: string) {
    setCandidates((prev) =>
      prev.map((c) =>
        c.id === id && !c.tags.includes("Reviewed")
          ? { ...c, tags: [...c.tags, "Reviewed"] }
          : c,
      ),
    );
  }

  return (
    <div className="mx-auto max-w-5xl space-y-6">
      <div>
        <div className="flex items-center gap-2">
          <ListChecks className="h-5 w-5 text-[#3d7a52]" />
          <h1 className="text-2xl font-semibold tracking-tight text-foreground">AI shortlist</h1>
        </div>
        <p className="mt-1 text-sm text-foreground/55">
          Top shortlisted candidates with AI explainability for faster, informed hiring decisions.
        </p>
        {data?.jobTitle && loadState === "success" && (
          <p className="mt-2 text-sm font-medium text-foreground/70">Role: {data.jobTitle}</p>
        )}
      </div>

      {loadState === "loading" && (
        <>
          <div className="flex items-center gap-2 text-sm text-foreground/55">
            <Loader2 className="h-4 w-4 animate-spin" />
            Loading shortlist…
          </div>
          <ShortlistSkeleton />
        </>
      )}

      {loadState === "error" && (
        <div className="flex flex-col items-center gap-3 rounded-xl border border-destructive/30 bg-destructive/5 px-6 py-12 text-center">
          <AlertCircle className="h-8 w-8 text-destructive/70" />
          <p className="text-sm font-medium text-foreground">{errorMessage}</p>
          <Button type="button" variant="outline" size="sm" onClick={() => void loadShortlist()}>
            <RefreshCw className="h-3.5 w-3.5" />
            Retry
          </Button>
        </div>
      )}

      {loadState === "empty" && (
        <div className="flex flex-col items-center gap-3 rounded-xl border border-dashed border-border/70 bg-muted/10 px-6 py-12 text-center">
          <Inbox className="h-8 w-8 text-foreground/25" />
          <p className="text-sm font-medium text-foreground/70">No shortlisted candidates yet</p>
          <p className="max-w-sm text-xs text-foreground/45">
            AI shortlists appear once applicants are ranked for an open role.
          </p>
        </div>
      )}

      {loadState === "success" && (
        <>
          <ul className="space-y-4">
            {candidates.map((candidate) => (
              <li key={candidate.id}>
                <ShortlistCandidateCard
                  candidate={candidate}
                  onStageChange={(stage) => handleStageChange(candidate.id, stage)}
                  onAddTag={() => handleAddTag(candidate.id)}
                />
              </li>
            ))}
          </ul>

          <p className="rounded-lg border border-border/60 bg-muted/10 px-4 py-3 text-xs text-foreground/50">
            <Sparkles className="mb-0.5 inline h-3.5 w-3.5 text-[#3d7a52]" /> AI rankings and explainability
            are provided as decision support only. Recruiters should apply professional judgment and validate
            recommendations before advancing candidates.
          </p>
        </>
      )}
    </div>
  );
}
