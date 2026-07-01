import { useCallback, useEffect, useState } from "react";
import { AlertCircle, Inbox, Loader2, RefreshCw, Sparkles } from "lucide-react";
import { fetchEnrichmentData } from "./mockEnrichmentApi";
import type { EnrichmentData } from "./mockEnrichmentData";
import { DetectedSkills } from "./DetectedSkills";
import { DetectedProjects } from "./DetectedProjects";
import { SeniorityDetection } from "./SeniorityDetection";
import { DetectedTechnologies } from "./DetectedTechnologies";
import { ProfileGaps } from "./ProfileGaps";
import { Button } from "../../components/ui/button";

type LoadState = "loading" | "success" | "error" | "empty";

function EnrichmentSkeleton() {
  return (
    <div className="space-y-4 animate-pulse">
      {[1, 2, 3].map((i) => (
        <div key={i} className="h-20 rounded-lg bg-muted/40" />
      ))}
    </div>
  );
}

function isEnrichmentEmpty(data: EnrichmentData) {
  return (
    data.skills.length === 0 &&
    data.projects.length === 0 &&
    !data.seniority.level &&
    data.technologies.length === 0 &&
    data.gaps.length === 0
  );
}

export function AiEnrichmentSection() {
  const [loadState, setLoadState] = useState<LoadState>("loading");
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [data, setData] = useState<EnrichmentData | null>(null);

  const loadData = useCallback(async () => {
    setLoadState("loading");
    setErrorMessage(null);

    try {
      const result = await fetchEnrichmentData();
      if (isEnrichmentEmpty(result)) {
        setLoadState("empty");
        setData(result);
      } else {
        setData(result);
        setLoadState("success");
      }
    } catch (err) {
      setLoadState("error");
      setErrorMessage(err instanceof Error ? err.message : "Failed to load AI insights.");
    }
  }, []);

  useEffect(() => {
    void loadData();
  }, [loadData]);

  return (
    <section className="rounded-xl border border-[#3d7a52]/20 bg-gradient-to-b from-[#eaf2ec]/30 to-white">
      <div className="border-b border-border/60 px-5 py-4 sm:px-6">
        <div className="flex items-start gap-3">
          <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-lg bg-[#eaf2ec]">
            <Sparkles className="h-4 w-4 text-[#3d7a52]" />
          </div>
          <div>
            <h2 className="text-base font-semibold text-foreground">AI profile enrichment</h2>
            <p className="mt-0.5 text-sm text-foreground/50">
              Review insights detected from your resume to improve matching accuracy.
            </p>
          </div>
        </div>
      </div>

      <div className="space-y-6 px-5 py-5 sm:px-6 sm:py-6">
        {loadState === "loading" && (
          <div className="space-y-3">
            <div className="flex items-center gap-2 text-sm text-foreground/55">
              <Loader2 className="h-4 w-4 animate-spin" />
              Analyzing resume for profile insights…
            </div>
            <EnrichmentSkeleton />
          </div>
        )}

        {loadState === "error" && (
          <div className="flex flex-col items-center gap-3 rounded-lg border border-destructive/30 bg-destructive/5 px-6 py-10 text-center">
            <AlertCircle className="h-8 w-8 text-destructive/70" />
            <p className="text-sm font-medium text-foreground">{errorMessage}</p>
            <Button type="button" variant="outline" size="sm" onClick={() => void loadData()}>
              <RefreshCw className="h-3.5 w-3.5" />
              Retry
            </Button>
          </div>
        )}

        {loadState === "empty" && (
          <div className="flex flex-col items-center gap-3 rounded-lg border border-dashed border-border/70 bg-muted/10 px-6 py-10 text-center">
            <Inbox className="h-8 w-8 text-foreground/25" />
            <p className="text-sm font-medium text-foreground/70">No AI insights available yet</p>
            <p className="max-w-sm text-xs text-foreground/45">
              Upload and parse a resume to generate skills, projects, seniority, and gap recommendations.
            </p>
          </div>
        )}

        {loadState === "success" && data && (
          <div className="space-y-8">
            <DetectedSkills
              skills={data.skills}
              onChange={(skills) => setData({ ...data, skills })}
            />
            <DetectedProjects
              projects={data.projects}
              onChange={(projects) => setData({ ...data, projects })}
            />
            <SeniorityDetection
              seniority={data.seniority}
              onChange={(seniority) => setData({ ...data, seniority })}
            />
            <DetectedTechnologies
              groups={data.technologies}
              onChange={(technologies) => setData({ ...data, technologies })}
            />
            <ProfileGaps gaps={data.gaps} onChange={(gaps) => setData({ ...data, gaps })} />
          </div>
        )}
      </div>
    </section>
  );
}
