import { Link } from "react-router";
import {
  ArrowRight,
  Check,
  FileText,
  MessageSquare,
  Sparkles,
  Wand2,
} from "lucide-react";

const INK = "#1a2e1f";
const MOSS = "#3d7a52";

const features = [
  {
    icon: FileText,
    title: "Resume upload & parsing",
    body: "Drag and drop your resume — we extract skills, experience, and projects automatically.",
  },
  {
    icon: Wand2,
    title: "AI profile enrichment",
    body: "Review AI-detected skills, projects, and gaps, then accept or refine them in a click.",
  },
  {
    icon: MessageSquare,
    title: "Chat-based job search",
    body: "Ask in plain language and get personalised, ranked roles with match reasoning.",
  },
];

const steps = [
  {
    n: "01",
    title: "Tell us who you actually are",
    body: "Import a resume or build a profile in minutes. We capture your real trajectory — not the keywords you happened to remember.",
  },
  {
    n: "02",
    title: "We read it the way a person would",
    body: "HireLensAI weighs your skills, growth, and judgment against each role, instead of scanning for exact-match phrases.",
  },
  {
    n: "03",
    title: "See precisely where you fit",
    body: "Every match arrives with plain-language reasoning, so your time goes to the few roles that are genuinely worth it.",
  },
];

const signals = [
  ["Skills", 94],
  ["Experience", 88],
  ["Title alignment", 82],
  ["Judgment", 91],
];

function MatchMockup() {
  return (
    <div className="relative">
      <div className="absolute -left-6 -top-6 h-24 w-24 rounded-full bg-accent/40 blur-2xl" aria-hidden />
      <div className="relative overflow-hidden rounded-2xl bg-white ring-1 ring-black/5 shadow-[0_30px_70px_-40px_rgba(26,46,31,0.55)]">
        <div className="flex items-center gap-2 border-b border-border/60 px-5 py-3.5">
          <span className="h-2 w-2 rounded-full" style={{ backgroundColor: MOSS }} />
          <span className="text-xs font-medium tracking-wide text-foreground/60">Your match · Northwind</span>
          <span className="ml-auto text-[11px] text-foreground/35">Updated today</span>
        </div>

        <div className="px-6 pb-6 pt-5">
          <div className="flex items-start justify-between gap-4">
            <div>
              <p className="text-[11px] uppercase tracking-[0.14em] text-foreground/40">Role</p>
              <p className="mt-1 text-lg font-semibold leading-tight text-foreground">
                Senior Product Designer
              </p>
              <p className="text-sm text-foreground/50">Full-time · Remote (US)</p>
            </div>
            <div className="text-right">
              <p className="font-serif text-4xl leading-none" style={{ fontFamily: "'DM Serif Display', serif", color: INK }}>
                94
                <span className="text-xl align-top">%</span>
              </p>
              <p className="mt-1 inline-flex items-center gap-1 text-xs font-medium" style={{ color: MOSS }}>
                <Sparkles className="h-3 w-3" /> Strong fit
              </p>
            </div>
          </div>

          <div className="mt-6 space-y-3.5">
            {signals.map(([label, value]) => (
              <div key={label as string}>
                <div className="mb-1.5 flex justify-between text-xs">
                  <span className="font-medium text-foreground/70">{label}</span>
                  <span className="text-foreground/40">{value}%</span>
                </div>
                <div className="h-1.5 rounded-full bg-muted/70">
                  <div
                    className="h-full rounded-full"
                    style={{ width: `${value}%`, backgroundColor: INK }}
                  />
                </div>
              </div>
            ))}
          </div>

          <div className="mt-6 border-t border-border/60 pt-4">
            <p className="text-[11px] uppercase tracking-[0.14em] text-foreground/40">Why this matched</p>
            <ul className="mt-2.5 space-y-2 text-sm text-foreground/70">
              <li className="flex items-start gap-2">
                <Check className="mt-0.5 h-4 w-4 shrink-0" style={{ color: MOSS }} />
                Led design on two 0→1 products — mirrors this team's roadmap.
              </li>
              <li className="flex items-start gap-2">
                <Check className="mt-0.5 h-4 w-4 shrink-0" style={{ color: MOSS }} />
                Mentored three designers, matching the role's leadership scope.
              </li>
            </ul>
          </div>
        </div>
      </div>
    </div>
  );
}

export function CandidateSection() {
  return (
    <section id="for-candidates" className="scroll-mt-24 py-20 sm:py-28">
      <div className="mx-auto max-w-6xl px-6">
        <div className="grid items-center gap-12 lg:grid-cols-2 lg:gap-20">
          <div>
            <p className="text-xs font-semibold uppercase tracking-[0.18em]" style={{ color: MOSS }}>
              For candidates
            </p>
            <h2
              className="mt-3 text-3xl leading-[1.1] tracking-tight sm:text-4xl"
              style={{ fontFamily: "'DM Serif Display', serif", color: INK }}
            >
              The right roles find you.
            </h2>
            <p className="mt-4 max-w-md text-base leading-relaxed text-foreground/55 font-light">
              Stop tailoring the same resume fifty different ways. Show up once, honestly,
              and let the work that actually suits you rise to the top.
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
                to="/auth/signup"
                className="inline-flex items-center gap-2 rounded-lg px-5 py-2.5 text-sm font-medium text-primary-foreground transition-all hover:opacity-90"
                style={{ backgroundColor: INK }}
              >
                Create your profile
                <ArrowRight className="h-4 w-4" />
              </Link>
              <Link
                to="/candidate/ai-search"
                className="inline-flex items-center gap-2 rounded-lg border border-border px-5 py-2.5 text-sm font-medium text-foreground/70 transition-colors hover:bg-muted/60"
              >
                <Sparkles className="h-4 w-4" style={{ color: MOSS }} />
                Try AI job search
              </Link>
            </div>
          </div>

          <div className="space-y-6">
            <MatchMockup />

            <div className="grid gap-3 sm:grid-cols-3">
              {features.map((feature) => (
                <div
                  key={feature.title}
                  className="rounded-xl border border-border/70 bg-white p-4"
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
        </div>
      </div>
    </section>
  );
}
