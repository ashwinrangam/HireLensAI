import { useCallback, useEffect, useState } from "react";
import { Link, useParams } from "react-router";
import {
  AlertCircle,
  ArrowLeft,
  Briefcase,
  CheckCircle2,
  Loader2,
  MapPin,
  RefreshCw,
  Wifi,
} from "lucide-react";
import { toast } from "sonner";
import { applyToJob, fetchJobById, toggleSavedJob } from "./mockJobsApi";
import type { JobDetail } from "./mockJobDetails";
import { formatJobType } from "./mockJobDetails";
import {
  formatExperienceLevel,
  formatRemoteStatus,
  formatSalaryRange,
} from "./mockJobs";
import { AiMatchScore } from "./AiMatchScore";
import { CompanyInfoCard } from "./CompanyInfoCard";
import { Badge } from "../components/ui/badge";
import { Button } from "../components/ui/button";
import { cn } from "../components/ui/utils";

type LoadState = "loading" | "success" | "error" | "not-found";
type ApplyState = "idle" | "confirming" | "applied";

function JobDetailsSkeleton() {
  return (
    <div className="space-y-4 animate-pulse">
      <div className="h-8 w-2/3 rounded bg-muted/50" />
      <div className="h-4 w-1/3 rounded bg-muted/40" />
      <div className="h-40 rounded-xl bg-muted/40" />
      <div className="h-64 rounded-xl bg-muted/40" />
    </div>
  );
}

export default function JobDetailsPage() {
  const { jobId } = useParams<{ jobId: string }>();
  const [loadState, setLoadState] = useState<LoadState>("loading");
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [job, setJob] = useState<JobDetail | null>(null);
  const [applyState, setApplyState] = useState<ApplyState>("idle");
  const [saved, setSaved] = useState(false);

  const loadJob = useCallback(async () => {
    if (!jobId) {
      setLoadState("not-found");
      return;
    }

    setLoadState("loading");
    setErrorMessage(null);

    try {
      const result = await fetchJobById(jobId);
      if (!result) {
        setLoadState("not-found");
        setJob(null);
      } else {
        setJob(result);
        setLoadState("success");
      }
    } catch (err) {
      setLoadState("error");
      setErrorMessage(err instanceof Error ? err.message : "Failed to load job details.");
    }
  }, [jobId]);

  useEffect(() => {
    setApplyState("idle");
    setSaved(false);
    void loadJob();
  }, [loadJob]);

  async function handleApply() {
    if (applyState === "applied" || !jobId) return;
    setApplyState("confirming");
    try {
      await applyToJob(jobId);
      setApplyState("applied");
      toast.success("Application submitted.");
    } catch {
      setApplyState("idle");
      toast.error("Could not submit your application. Please try again.");
    }
  }

  function toggleSave() {
    if (!jobId) return;
    const next = !saved;
    setSaved(next);
    void toggleSavedJob(jobId, next);
    toast.success(next ? "Job saved." : "Removed from saved jobs.");
  }

  return (
    <div className="mx-auto max-w-6xl space-y-6">
      <Link
        to="/candidate/jobs"
        className="inline-flex items-center gap-1.5 text-sm text-foreground/55 hover:text-foreground transition-colors"
      >
        <ArrowLeft className="h-4 w-4" />
        Back to job search
      </Link>

      {loadState === "loading" && (
        <>
          <div className="flex items-center gap-2 text-sm text-foreground/55">
            <Loader2 className="h-4 w-4 animate-spin" />
            Loading job details…
          </div>
          <JobDetailsSkeleton />
        </>
      )}

      {loadState === "error" && (
        <div className="flex flex-col items-center gap-3 rounded-xl border border-destructive/30 bg-destructive/5 px-6 py-12 text-center">
          <AlertCircle className="h-8 w-8 text-destructive/70" />
          <p className="text-sm font-medium text-foreground">{errorMessage}</p>
          <Button type="button" variant="outline" size="sm" onClick={() => void loadJob()}>
            <RefreshCw className="h-3.5 w-3.5" />
            Retry
          </Button>
        </div>
      )}

      {loadState === "not-found" && (
        <div className="flex flex-col items-center gap-3 rounded-xl border border-dashed border-border/70 bg-muted/10 px-6 py-12 text-center">
          <Briefcase className="h-8 w-8 text-foreground/25" />
          <p className="text-sm font-medium text-foreground/70">Job not found</p>
          <p className="max-w-sm text-xs text-foreground/45">
            This listing may have been removed or the link is incorrect.
          </p>
          <Button type="button" variant="outline" size="sm" asChild>
            <Link to="/candidate/jobs">Browse jobs</Link>
          </Button>
        </div>
      )}

      {loadState === "success" && job && (
        <div className="grid gap-6 lg:grid-cols-[1fr_320px] xl:grid-cols-[1fr_360px]">
          <div className="min-w-0 space-y-6">
            <div className="rounded-xl border border-border/70 bg-white p-5 sm:p-6">
              <div className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
                <div className="min-w-0 space-y-2">
                  <h1 className="text-2xl font-semibold tracking-tight text-foreground">{job.title}</h1>
                  <p className="text-base text-foreground/65">{job.company.name}</p>
                  <p className="text-xs text-foreground/45">{job.postedAt}</p>
                </div>

                <div className="flex flex-wrap gap-2 shrink-0">
                  <Button
                    type="button"
                    onClick={handleApply}
                    disabled={applyState === "confirming" || applyState === "applied"}
                    className={cn(applyState === "applied" && "bg-[#3d7a52] hover:bg-[#3d7a52]")}
                  >
                    {applyState === "confirming" && <Loader2 className="h-4 w-4 animate-spin" />}
                    {applyState === "applied" && <CheckCircle2 className="h-4 w-4" />}
                    {applyState === "idle" && "Apply now"}
                    {applyState === "confirming" && "Applying…"}
                    {applyState === "applied" && "Applied"}
                  </Button>
                  <Button
                    type="button"
                    variant={saved ? "default" : "outline"}
                    onClick={toggleSave}
                    className={cn(saved && "bg-[#1a2e1f] hover:bg-[#1a2e1f]")}
                  >
                    {saved ? "Saved" : "Save job"}
                  </Button>
                </div>
              </div>

              {applyState === "applied" && (
                <div className="mt-4 flex items-start gap-2 rounded-lg border border-[#3d7a52]/30 bg-[#eaf2ec]/50 px-3 py-2.5 text-sm text-[#1a3d2e]">
                  <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0" />
                  Application submitted. The employer will see your profile in their pipeline.
                </div>
              )}

              <div className="mt-5 flex flex-col gap-2 text-sm text-foreground/55 sm:flex-row sm:flex-wrap sm:gap-x-5">
                <span className="flex items-center gap-1.5">
                  <MapPin className="h-3.5 w-3.5 shrink-0" />
                  {job.location}
                </span>
                <span className="flex items-center gap-1.5">
                  <Wifi className="h-3.5 w-3.5 shrink-0" />
                  {formatRemoteStatus(job.remoteStatus)}
                </span>
                <span className="font-medium text-foreground/75">{formatSalaryRange(job.salaryMin, job.salaryMax)}</span>
              </div>

              <div className="mt-4 flex flex-wrap gap-2">
                <Badge variant="secondary">{formatExperienceLevel(job.experienceLevel)}</Badge>
                <Badge variant="outline">{formatJobType(job.jobType)}</Badge>
                {job.skills.map((skill) => (
                  <Badge key={skill} variant="outline" className="text-xs">
                    {skill}
                  </Badge>
                ))}
              </div>
            </div>

            {job.aiMatch ? (
              <AiMatchScore match={job.aiMatch} />
            ) : (
              <section className="rounded-xl border border-dashed border-border/70 bg-muted/10 px-5 py-6 text-sm text-foreground/55">
                <p className="font-medium text-foreground/70">No match score yet</p>
                <p className="mt-1 text-xs text-foreground/45">
                  Add your skills and experience to{" "}
                  <Link to="/candidate/profile" className="underline hover:text-foreground">
                    your profile
                  </Link>{" "}
                  to see how you compare to this role.
                </p>
              </section>
            )}

            <div className="rounded-xl border border-border/70 bg-white p-5 sm:p-6 space-y-5">
              <section>
                <h2 className="text-sm font-semibold text-foreground">About the role</h2>
                <p className="mt-2 text-sm leading-relaxed text-foreground/65">{job.description}</p>
              </section>

              <section>
                <h2 className="text-sm font-semibold text-foreground">Responsibilities</h2>
                <ul className="mt-2 list-disc space-y-1.5 pl-5 text-sm text-foreground/65">
                  {job.responsibilities.map((item) => (
                    <li key={item}>{item}</li>
                  ))}
                </ul>
              </section>

              <section>
                <h2 className="text-sm font-semibold text-foreground">Requirements</h2>
                <ul className="mt-2 list-disc space-y-1.5 pl-5 text-sm text-foreground/65">
                  {job.requirements.map((item) => (
                    <li key={item}>{item}</li>
                  ))}
                </ul>
              </section>
            </div>
          </div>

          <div className="lg:sticky lg:top-4 lg:self-start">
            <CompanyInfoCard company={job.company} />
          </div>
        </div>
      )}
    </div>
  );
}
