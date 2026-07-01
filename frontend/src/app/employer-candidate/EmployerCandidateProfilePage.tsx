import { useCallback, useEffect, useState } from "react";
import { Link, useParams } from "react-router";
import { AlertCircle, ArrowLeft, Loader2, RefreshCw, UserX } from "lucide-react";
import { fetchEmployerCandidateProfile } from "./mockEmployerCandidateApi";
import type { EmployerCandidateProfile } from "./mockEmployerCandidateProfile";
import { CandidateOverviewHeader } from "./CandidateOverviewHeader";
import { ResumeViewerCard } from "./ResumeViewerCard";
import { CandidateScorePanel } from "./CandidateScorePanel";
import { AiSummaryPanel } from "./AiSummaryPanel";
import { RankingDetailsSection } from "./RankingDetailsSection";
import { AiMatchVisualization } from "./AiMatchVisualization";
import { Button } from "../components/ui/button";

type LoadState = "loading" | "success" | "error" | "not-found";

function ProfileSkeleton() {
  return (
    <div className="space-y-4 animate-pulse">
      <div className="h-28 rounded-xl bg-muted/40" />
      <div className="h-48 rounded-xl bg-muted/40" />
      <div className="h-64 rounded-xl bg-muted/40" />
    </div>
  );
}

export default function EmployerCandidateProfilePage() {
  const { candidateId } = useParams<{ candidateId: string }>();
  const [loadState, setLoadState] = useState<LoadState>("loading");
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [candidate, setCandidate] = useState<EmployerCandidateProfile | null>(null);

  const loadProfile = useCallback(async () => {
    if (!candidateId) {
      setLoadState("not-found");
      return;
    }

    setLoadState("loading");
    setErrorMessage(null);

    try {
      const result = await fetchEmployerCandidateProfile(candidateId);
      if (!result) {
        setCandidate(null);
        setLoadState("not-found");
      } else {
        setCandidate(result);
        setLoadState("success");
      }
    } catch (err) {
      setLoadState("error");
      setErrorMessage(err instanceof Error ? err.message : "Failed to load candidate profile.");
    }
  }, [candidateId]);

  useEffect(() => {
    void loadProfile();
  }, [loadProfile]);

  return (
    <div className="mx-auto max-w-5xl space-y-6">
      <Link
        to="/employer/candidates"
        className="inline-flex items-center gap-1.5 text-sm text-foreground/55 hover:text-foreground transition-colors"
      >
        <ArrowLeft className="h-4 w-4" />
        Back to candidates
      </Link>

      {loadState === "loading" && (
        <>
          <div className="flex items-center gap-2 text-sm text-foreground/55">
            <Loader2 className="h-4 w-4 animate-spin" />
            Loading candidate profile…
          </div>
          <ProfileSkeleton />
        </>
      )}

      {loadState === "error" && (
        <div className="flex flex-col items-center gap-3 rounded-xl border border-destructive/30 bg-destructive/5 px-6 py-12 text-center">
          <AlertCircle className="h-8 w-8 text-destructive/70" />
          <p className="text-sm font-medium text-foreground">{errorMessage}</p>
          <Button type="button" variant="outline" size="sm" onClick={() => void loadProfile()}>
            <RefreshCw className="h-3.5 w-3.5" />
            Retry
          </Button>
        </div>
      )}

      {loadState === "not-found" && (
        <div className="flex flex-col items-center gap-3 rounded-xl border border-dashed border-border/70 bg-muted/10 px-6 py-12 text-center">
          <UserX className="h-8 w-8 text-foreground/25" />
          <p className="text-sm font-medium text-foreground/70">Candidate not found</p>
          <p className="max-w-sm text-xs text-foreground/45">
            This applicant may have been removed or the link is incorrect.
          </p>
          <Button type="button" variant="outline" size="sm" asChild>
            <Link to="/employer/candidates">Browse candidates</Link>
          </Button>
        </div>
      )}

      {loadState === "success" && candidate && (
        <div className="space-y-6">
          <CandidateOverviewHeader candidate={candidate} />

          <AiMatchVisualization candidateId={candidate.id} />

          <div className="grid gap-6 lg:grid-cols-[1fr_280px]">
            <div className="min-w-0 space-y-6">
              <ResumeViewerCard resume={candidate.resume} />
              <AiSummaryPanel aiSummary={candidate.aiSummary} />
              <RankingDetailsSection ranking={candidate.ranking} />
            </div>
            <div className="lg:sticky lg:top-4 lg:self-start">
              <CandidateScorePanel overallScore={candidate.overallScore} breakdown={candidate.scoreBreakdown} />
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
