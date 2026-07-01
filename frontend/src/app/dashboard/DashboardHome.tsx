import { ArrowRight, Loader2, Inbox } from "lucide-react";
import { Link } from "react-router";
import type { DashboardRole } from "./nav-config";
import { CandidateRecommendationsSection } from "../candidate-recommendations/CandidateRecommendationsSection";

const INK = "#1a2e1f";

type DashboardHomeProps = {
  role: DashboardRole;
};

const HOME_COPY: Record<
  DashboardRole,
  { greeting: string; subtitle: string; actions: { label: string; href: string }[]; stats: { label: string; value: string }[] }
> = {
  candidate: {
    greeting: "Welcome back",
    subtitle: "Track your profile, explore matches, and manage applications from one place.",
    actions: [
      { label: "Update profile", href: "/candidate/profile" },
      { label: "Search jobs", href: "/candidate/search" },
      { label: "Ask AI assistant", href: "/candidate/assistant" },
    ],
    stats: [
      { label: "Profile completeness", value: "78%" },
      { label: "Active applications", value: "4" },
      { label: "Saved jobs", value: "12" },
      { label: "Strong matches", value: "6" },
    ],
  },
  employer: {
    greeting: "Good morning",
    subtitle: "Review pipelines, shortlists, and interview progress across open roles.",
    actions: [
      { label: "Post a job", href: "/employer/jobs" },
      { label: "Review candidates", href: "/employer/candidates" },
      { label: "Open shortlists", href: "/employer/shortlists" },
    ],
    stats: [
      { label: "Open roles", value: "8" },
      { label: "New applicants", value: "23" },
      { label: "Interviews this week", value: "5" },
      { label: "Shortlist ready", value: "3" },
    ],
  },
  admin: {
    greeting: "Platform overview",
    subtitle: "Monitor users, employers, AI services, and platform health at a glance.",
    actions: [
      { label: "Manage users", href: "/admin/users" },
      { label: "View analytics", href: "/admin/analytics" },
      { label: "Audit logs", href: "/admin/audit-logs" },
    ],
    stats: [
      { label: "Active users", value: "1,284" },
      { label: "Employers", value: "96" },
      { label: "Open jobs", value: "412" },
      { label: "AI requests today", value: "3.2k" },
    ],
  },
};

export function DashboardHome({ role }: DashboardHomeProps) {
  const copy = HOME_COPY[role];

  return (
    <div className="mx-auto max-w-6xl space-y-8">
      {/* Welcome banner */}
      <section
        className="rounded-2xl px-6 py-8 text-primary-foreground sm:px-8"
        style={{ backgroundColor: INK }}
      >
        <p className="text-xs font-semibold uppercase tracking-[0.16em] text-primary-foreground/60">
          Dashboard
        </p>
        <h1
          className="mt-2 text-2xl sm:text-3xl tracking-tight"
          style={{ fontFamily: "'DM Serif Display', serif" }}
        >
          {copy.greeting}
        </h1>
        <p className="mt-2 max-w-xl text-sm text-primary-foreground/70">{copy.subtitle}</p>
      </section>

      {/* Quick actions */}
      <section>
        <h2 className="text-sm font-semibold text-foreground">Quick actions</h2>
        <div className="mt-3 flex flex-wrap gap-2">
          {copy.actions.map((action) => (
            <Link
              key={action.href}
              to={action.href}
              className="inline-flex items-center gap-2 rounded-lg border border-border bg-white px-4 py-2.5 text-sm font-medium text-foreground hover:bg-muted/60 transition-colors"
            >
              {action.label}
              <ArrowRight className="h-3.5 w-3.5 text-foreground/40" />
            </Link>
          ))}
        </div>
      </section>

      {/* Stat cards */}
      <section>
        <h2 className="text-sm font-semibold text-foreground">At a glance</h2>
        <div className="mt-3 grid grid-cols-2 gap-3 lg:grid-cols-4">
          {copy.stats.map((stat) => (
            <div
              key={stat.label}
              className="rounded-xl border border-border/70 bg-white px-4 py-5"
            >
              <p className="text-2xl font-semibold text-foreground">{stat.value}</p>
              <p className="mt-1 text-xs text-foreground/50">{stat.label}</p>
            </div>
          ))}
        </div>
      </section>

      {role === "candidate" && <CandidateRecommendationsSection />}

      {/* Loading + empty placeholders */}
      <section className="grid gap-4 md:grid-cols-2">
        <div className="rounded-xl border border-dashed border-border bg-muted/30 px-5 py-8 text-center">
          <Loader2 className="mx-auto h-6 w-6 animate-spin text-foreground/30" />
          <p className="mt-3 text-sm font-medium text-foreground/70">Loading recent activity</p>
          <p className="mt-1 text-xs text-foreground/45">Live data will appear here once connected.</p>
        </div>
        <div className="rounded-xl border border-dashed border-border bg-muted/30 px-5 py-8 text-center">
          <Inbox className="mx-auto h-6 w-6 text-foreground/30" />
          <p className="mt-3 text-sm font-medium text-foreground/70">No recent updates yet</p>
          <p className="mt-1 text-xs text-foreground/45">This section will populate as you use the platform.</p>
        </div>
      </section>
    </div>
  );
}
