import { ArrowRight } from "lucide-react";
import { Link } from "react-router";
import type { DashboardRole } from "./nav-config";
import { CandidateRecommendationsSection } from "../candidate-recommendations/CandidateRecommendationsSection";
import { ProfileCompletenessCard } from "./ProfileCompletenessCard";
import { useAuth } from "../auth/AuthContext";

const INK = "#1a2e1f";

type DashboardHomeProps = {
  role: DashboardRole;
};

const HOME_COPY: Record<
  DashboardRole,
  { subtitle: string; actions: { label: string; href: string }[] }
> = {
  candidate: {
    subtitle: "Track your profile, explore matches, and manage applications from one place.",
    actions: [
      { label: "Update profile", href: "/candidate/profile" },
      { label: "Search jobs", href: "/candidate/search" },
      { label: "Ask AI assistant", href: "/candidate/assistant" },
    ],
  },
  employer: {
    subtitle: "Review pipelines, shortlists, and interview progress across open roles.",
    actions: [
      { label: "Post a job", href: "/employer/jobs" },
      { label: "Review candidates", href: "/employer/candidates" },
      { label: "Open shortlists", href: "/employer/shortlists" },
    ],
  },
  admin: {
    subtitle: "Monitor users, employers, AI services, and platform health.",
    actions: [
      { label: "Manage users", href: "/admin/users" },
      { label: "View analytics", href: "/admin/analytics" },
      { label: "Audit logs", href: "/admin/audit-logs" },
    ],
  },
};

function firstNameOf(fullName: string | undefined, email: string | undefined): string | null {
  const name = fullName?.trim();
  if (name) return name.split(/\s+/)[0];
  const local = email?.split("@")[0]?.trim();
  return local ? local : null;
}

export function DashboardHome({ role }: DashboardHomeProps) {
  const copy = HOME_COPY[role];
  const { user } = useAuth();

  const metadata = user?.user_metadata as { full_name?: string } | undefined;
  const firstName = firstNameOf(metadata?.full_name, user?.email);
  const greeting =
    role === "admin" ? "Platform overview" : firstName ? `Welcome, ${firstName}` : "Welcome";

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
          {greeting}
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

      {role === "candidate" && (
        <>
          <ProfileCompletenessCard />
          <CandidateRecommendationsSection />
        </>
      )}
    </div>
  );
}
