import { useCallback, useEffect, useState } from "react";
import { Link } from "react-router";
import { AlertCircle, ArrowRight, Inbox, Loader2, RefreshCw, Settings } from "lucide-react";
import { fetchEmployerDashboard } from "./mockEmployerDashboardApi";
import type { EmployerDashboardData } from "./mockEmployerDashboard";
import { SummaryStats } from "./SummaryStats";
import { RecentJobsTable } from "./RecentJobsTable";
import { RecentApplicantsTable } from "./RecentApplicantsTable";
import { AiInsightsPanel } from "./AiInsightsPanel";
import { Button } from "../components/ui/button";

const INK = "#1a2e1f";

type LoadState = "loading" | "success" | "error" | "empty";

const QUICK_ACTIONS = [
  { label: "Post a job", href: "/employer/jobs" },
  { label: "Review candidates", href: "/employer/candidates" },
  { label: "Open shortlists", href: "/employer/shortlists" },
  { label: "Settings", href: "/employer/settings" },
];

function DashboardSkeleton() {
  return (
    <div className="space-y-6 animate-pulse">
      <div className="grid gap-3 sm:grid-cols-2">
        <div className="h-28 rounded-xl bg-muted/40" />
        <div className="h-28 rounded-xl bg-muted/40" />
      </div>
      <div className="h-64 rounded-xl bg-muted/40" />
      <div className="h-64 rounded-xl bg-muted/40" />
    </div>
  );
}

export default function EmployerDashboardPage() {
  const [loadState, setLoadState] = useState<LoadState>("loading");
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [data, setData] = useState<EmployerDashboardData | null>(null);

  const loadDashboard = useCallback(async () => {
    setLoadState("loading");
    setErrorMessage(null);

    try {
      const result = await fetchEmployerDashboard();
      const isEmpty =
        result.openJobCount === 0 &&
        result.totalApplicants === 0 &&
        result.recentJobs.length === 0 &&
        result.recentApplicants.length === 0;

      setData(result);
      setLoadState(isEmpty ? "empty" : "success");
    } catch (err) {
      setLoadState("error");
      setErrorMessage(err instanceof Error ? err.message : "Failed to load dashboard.");
    }
  }, []);

  useEffect(() => {
    void loadDashboard();
  }, [loadDashboard]);

  return (
    <div className="mx-auto max-w-6xl space-y-8">
      <section
        className="rounded-2xl px-6 py-8 text-primary-foreground sm:px-8"
        style={{ backgroundColor: INK }}
      >
        <p className="text-xs font-semibold uppercase tracking-[0.16em] text-primary-foreground/60">
          Employer dashboard
        </p>
        <h1
          className="mt-2 text-2xl sm:text-3xl tracking-tight"
          style={{ fontFamily: "'DM Serif Display', serif" }}
        >
          Good morning
        </h1>
        <p className="mt-2 max-w-xl text-sm text-primary-foreground/70">
          Monitor open jobs, applicants, and AI insights to make faster hiring decisions.
        </p>
      </section>

      <section>
        <h2 className="text-sm font-semibold text-foreground">Quick actions</h2>
        <div className="mt-3 flex flex-wrap gap-2">
          {QUICK_ACTIONS.map((action) => (
            <Link
              key={action.href}
              to={action.href}
              className="inline-flex items-center gap-2 rounded-lg border border-border bg-white px-4 py-2.5 text-sm font-medium text-foreground hover:bg-muted/60 transition-colors"
            >
              {action.label === "Settings" && <Settings className="h-3.5 w-3.5 text-foreground/40" />}
              {action.label}
              <ArrowRight className="h-3.5 w-3.5 text-foreground/40" />
            </Link>
          ))}
        </div>
      </section>

      {loadState === "loading" && (
        <>
          <div className="flex items-center gap-2 text-sm text-foreground/55">
            <Loader2 className="h-4 w-4 animate-spin" />
            Loading dashboard…
          </div>
          <DashboardSkeleton />
        </>
      )}

      {loadState === "error" && (
        <div className="flex flex-col items-center gap-3 rounded-xl border border-destructive/30 bg-destructive/5 px-6 py-12 text-center">
          <AlertCircle className="h-8 w-8 text-destructive/70" />
          <p className="text-sm font-medium text-foreground">{errorMessage}</p>
          <Button type="button" variant="outline" size="sm" onClick={() => void loadDashboard()}>
            <RefreshCw className="h-3.5 w-3.5" />
            Retry
          </Button>
        </div>
      )}

      {loadState === "empty" && (
        <div className="flex flex-col items-center gap-3 rounded-xl border border-dashed border-border/70 bg-muted/10 px-6 py-12 text-center">
          <Inbox className="h-8 w-8 text-foreground/25" />
          <p className="text-sm font-medium text-foreground/70">No hiring activity yet</p>
          <p className="max-w-sm text-xs text-foreground/45">
            Post your first job to start receiving applicants and AI insights.
          </p>
          <Button type="button" size="sm" asChild>
            <Link to="/employer/jobs">Post a job</Link>
          </Button>
        </div>
      )}

      {loadState === "success" && data && (
        <div className="space-y-8">
          <SummaryStats openJobCount={data.openJobCount} totalApplicants={data.totalApplicants} />

          <div className="grid gap-6 lg:grid-cols-2">
            <section className="rounded-xl border border-border/70 bg-white p-5 sm:p-6">
              <div className="mb-4 flex items-center justify-between gap-2">
                <h2 className="text-sm font-semibold text-foreground">Recent open jobs</h2>
                <Button type="button" variant="ghost" size="sm" className="h-7 text-xs" asChild>
                  <Link to="/employer/jobs">View all</Link>
                </Button>
              </div>
              <RecentJobsTable jobs={data.recentJobs} />
            </section>

            <section className="rounded-xl border border-border/70 bg-white p-5 sm:p-6">
              <div className="mb-4 flex items-center justify-between gap-2">
                <h2 className="text-sm font-semibold text-foreground">Recent applicants</h2>
                <Button type="button" variant="ghost" size="sm" className="h-7 text-xs" asChild>
                  <Link to="/employer/candidates">View all</Link>
                </Button>
              </div>
              <RecentApplicantsTable applicants={data.recentApplicants} />
            </section>
          </div>

          <section className="rounded-xl border border-border/70 bg-white p-5 sm:p-6">
            <div className="mb-4 flex items-center justify-between gap-2">
              <h2 className="text-sm font-semibold text-foreground">AI insights</h2>
              <Button type="button" variant="ghost" size="sm" className="h-7 text-xs" asChild>
                <Link to="/employer/shortlists">View shortlists</Link>
              </Button>
            </div>
            <AiInsightsPanel insights={data.aiInsights} />
          </section>
        </div>
      )}
    </div>
  );
}
