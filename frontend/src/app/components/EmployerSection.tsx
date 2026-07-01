import { Link } from "react-router";
import {
  ArrowRight,
  ArrowUpRight,
  LayoutDashboard,
  ListChecks,
  Search,
  SlidersHorizontal,
  UserSearch,
} from "lucide-react";

const INK = "#1a2e1f";
const MOSS = "#3d7a52";

const features = [
  {
    icon: LayoutDashboard,
    title: "Hiring dashboard",
    body: "Open jobs, applicants, and AI insights in one overview built for fast decisions.",
  },
  {
    icon: ListChecks,
    title: "Explainable shortlists",
    body: "Ranked candidates with matched skills, strengths, and gaps — decision support, not a black box.",
  },
  {
    icon: UserSearch,
    title: "Candidate match viewer",
    body: "See skill overlap, gaps, and recommendations for every applicant against the role.",
  },
];

const steps = [
  {
    n: "01",
    title: "Describe the role once",
    body: "Write the job in plain language. No boolean strings, no scorecards to maintain — just what good looks like to your team.",
  },
  {
    n: "02",
    title: "Open a shortlist that's already reasoned",
    body: "Candidates arrive ranked with the why attached, so a 200-applicant pile becomes a focused conversation.",
  },
  {
    n: "03",
    title: "Interview with real context",
    body: "Walk in knowing each person's genuine strengths and gaps, instead of guessing from a keyword-matched resume.",
  },
];

const pipeline = [
  { rank: 1, initials: "SC", name: "Sarah Chen", note: "0→1 product depth · design leadership", score: 94, top: true },
  { rank: 2, initials: "MP", name: "Michael Park", note: "Strong systems work · lighter on strategy", score: 88, top: false },
  { rank: 3, initials: "PT", name: "Priya Taylor", note: "Fast-growing IC · ready for scope", score: 83, top: false },
  { rank: 4, initials: "JR", name: "Jordan Reyes", note: "Adjacent industry · transferable craft", score: 79, top: false },
];

function PipelineMockup() {
  return (
    <div className="relative">
      <div className="absolute -right-6 -bottom-6 h-28 w-28 rounded-full bg-accent/40 blur-2xl" aria-hidden />
      <div className="relative overflow-hidden rounded-2xl bg-white ring-1 ring-black/5 shadow-[0_30px_70px_-40px_rgba(26,46,31,0.55)]">
        <div className="flex items-center gap-2 border-b border-border/60 px-5 py-3.5">
          <span className="h-2 w-2 rounded-full" style={{ backgroundColor: MOSS }} />
          <span className="text-xs font-medium tracking-wide text-foreground/60">Pipeline · Senior Product Designer</span>
          <span className="ml-auto text-[11px] text-foreground/35">23 applicants</span>
        </div>

        <div className="flex items-center gap-2 px-5 py-3">
          <div className="flex flex-1 items-center gap-2 rounded-lg bg-muted/50 px-3 py-2 text-xs text-foreground/45">
            <Search className="h-3.5 w-3.5" />
            Search this pipeline
          </div>
          <div className="flex items-center gap-1.5 rounded-lg border border-border/70 px-3 py-2 text-xs text-foreground/60">
            <SlidersHorizontal className="h-3.5 w-3.5" />
            Sort: Fit
          </div>
        </div>

        <div className="divide-y divide-border/50 px-2 pb-2">
          {pipeline.map((c) => (
            <div
              key={c.name}
              className="flex items-center gap-3 rounded-lg px-3 py-3"
              style={{ backgroundColor: c.top ? "rgba(212,232,208,0.45)" : "transparent" }}
            >
              <span className="w-4 text-center text-xs font-medium text-foreground/35">{c.rank}</span>
              <span
                className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full text-xs font-semibold text-white"
                style={{ backgroundColor: INK }}
              >
                {c.initials}
              </span>
              <div className="min-w-0 flex-1">
                <p className="truncate text-sm font-semibold text-foreground">{c.name}</p>
                <p className="truncate text-xs text-foreground/50">{c.note}</p>
              </div>
              <div className="text-right">
                <p className="text-sm font-semibold" style={{ color: INK }}>{c.score}%</p>
                <p className="text-[10px] uppercase tracking-wide text-foreground/35">fit</p>
              </div>
            </div>
          ))}
        </div>

        <div className="flex items-center justify-between border-t border-border/60 px-5 py-3 text-xs">
          <span className="text-foreground/45">Reasoning attached to every candidate</span>
          <span className="inline-flex items-center gap-1 font-medium" style={{ color: MOSS }}>
            Open shortlist <ArrowUpRight className="h-3.5 w-3.5" />
          </span>
        </div>
      </div>
    </div>
  );
}

export function EmployerSection() {
  return (
    <section id="for-employers" className="scroll-mt-24 border-y border-border/50 bg-white py-20 sm:py-28">
      <div className="mx-auto max-w-6xl px-6">
        <div className="grid items-center gap-12 lg:grid-cols-2 lg:gap-20">
          <div className="order-2 space-y-6 lg:order-1">
            <PipelineMockup />

            <div className="grid gap-3 sm:grid-cols-3">
              {features.map((feature) => (
                <div
                  key={feature.title}
                  className="rounded-xl border border-border/70 bg-background p-4"
                >
                  <div
                    className="flex h-9 w-9 items-center justify-center rounded-lg"
                    style={{ backgroundColor: "rgba(212,232,208,0.5)" }}
                  >
                    <feature.icon className="h-4 w-4" style={{ color: MOSS }} />
                  </div>
                  <h3 className="mt-3 text-sm font-semibold text-foreground">{feature.title}</h3>
                  <p className="mt-1 text-xs leading-relaxed text-foreground/55">{feature.body}</p>
                </div>
              ))}
            </div>
          </div>

          <div className="order-1 lg:order-2">
            <p className="text-xs font-semibold uppercase tracking-[0.18em]" style={{ color: MOSS }}>
              For employers
            </p>
            <h2
              className="mt-3 text-3xl leading-[1.1] tracking-tight sm:text-4xl"
              style={{ fontFamily: "'DM Serif Display', serif", color: INK }}
            >
              Read every candidate, not just the loud ones.
            </h2>
            <p className="mt-4 max-w-md text-base leading-relaxed text-foreground/55 font-light">
              The best person for the role rarely writes the best resume. HireLensAI surfaces
              substance over self-promotion — and tells you why it ranked them that way.
            </p>

            <ol className="mt-10 space-y-9">
              {steps.map((step, i) => (
                <li key={step.n} className="flex gap-5">
                  <div className="flex flex-col items-center">
                    <span
                      className="font-serif text-2xl leading-none"
                      style={{ fontFamily: "'DM Serif Display', serif", color: MOSS }}
                    >
                      {step.n}
                    </span>
                    {i < steps.length - 1 && (
                      <span className="mt-3 w-px flex-1 bg-border" aria-hidden />
                    )}
                  </div>
                  <div className="pb-1">
                    <h3 className="text-base font-semibold text-foreground">{step.title}</h3>
                    <p className="mt-1.5 max-w-sm text-sm leading-relaxed text-foreground/55">
                      {step.body}
                    </p>
                  </div>
                </li>
              ))}
            </ol>

            <div className="mt-10 flex flex-wrap items-center gap-3">
              <Link
                to="/employer/onboarding"
                className="inline-flex items-center gap-2 rounded-lg px-5 py-2.5 text-sm font-medium text-primary-foreground transition-all hover:opacity-90"
                style={{ backgroundColor: INK }}
              >
                Set up hiring
                <ArrowRight className="h-4 w-4" />
              </Link>
              <Link
                to="/employer/shortlist"
                className="inline-flex items-center gap-2 rounded-lg border border-border px-5 py-2.5 text-sm font-medium text-foreground/70 transition-colors hover:bg-muted/60"
              >
                <ListChecks className="h-4 w-4" style={{ color: MOSS }} />
                See a shortlist
              </Link>
            </div>
          </div>
        </div>
      </div>
    </section>
  );
}
