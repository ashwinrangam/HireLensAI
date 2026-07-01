import { Link } from "react-router";
import { ChevronDown, ArrowRight, Play } from "lucide-react";
import { HireLensAILogo } from "../components/HireLensAILogo";
import { CandidateSection } from "../components/CandidateSection";
import { EmployerSection } from "../components/EmployerSection";

const INK = "#1a2e1f";
const MOSS = "#3d7a52";

const NAV_LINKS = [
  { label: "Candidates", href: "#for-candidates", hasDropdown: false },
  { label: "Employers", href: "#for-employers", hasDropdown: false },
  { label: "AI Matching", href: "#for-candidates", hasDropdown: false },
  { label: "Pricing", href: "#", hasDropdown: false },
  { label: "Resources", href: "#", hasDropdown: true },
];

export default function LandingPage() {
  return (
    <div
      className="min-h-dvh bg-background text-foreground"
      style={{ fontFamily: "'Inter', sans-serif" }}
    >
      <header className="w-full border-b border-border/40 bg-background/95 backdrop-blur-sm sticky top-0 z-50">
        <div className="max-w-6xl mx-auto px-6 h-16 flex items-center justify-between">
          <Link to="/" className="flex items-center shrink-0" aria-label="HireLensAI home">
            <HireLensAILogo className="h-8 w-auto" />
          </Link>

          <nav className="hidden lg:flex items-center gap-1">
            {NAV_LINKS.map((link) => (
              <a
                key={link.label}
                href={link.href}
                className="flex items-center gap-0.5 px-3.5 py-2 text-sm text-foreground/75 hover:text-foreground transition-colors rounded-md hover:bg-muted"
              >
                {link.label}
                {link.hasDropdown && <ChevronDown className="w-3.5 h-3.5 opacity-50" />}
              </a>
            ))}
          </nav>

          <div className="flex items-center gap-3">
            <Link
              to="/auth/login"
              className="text-sm font-medium text-foreground/75 hover:text-foreground transition-colors hidden lg:block"
            >
              Sign in
            </Link>
            <Link
              to="/auth/signup"
              className="text-sm font-medium px-4 py-2 rounded-lg text-primary-foreground transition-colors hover:opacity-90"
              style={{ backgroundColor: INK }}
            >
              Get started
            </Link>
          </div>
        </div>
      </header>

      <main>
        <section className="mx-auto max-w-3xl px-6 text-center pt-24 pb-12 sm:pt-32 sm:pb-16">
          <h1
            className="text-4xl sm:text-5xl md:text-6xl font-normal leading-[1.06] tracking-tight"
            style={{ fontFamily: "'DM Serif Display', serif", color: INK }}
          >
            The Search Is Over.
          </h1>

          <p className="mx-auto mt-6 max-w-xl text-base sm:text-lg text-foreground/55 leading-relaxed font-light">
            No more skimming through a hundred résumés at midnight. No more good people
            lost to a keyword they forgot to type. Just the right work and the right
            people, finally finding each other.
          </p>

          <div className="mt-9 flex flex-wrap items-center justify-center gap-3">
            <Link
              to="/auth/signup"
              className="flex items-center gap-2 px-5 py-2.5 rounded-lg text-sm font-medium text-primary-foreground transition-all hover:opacity-90"
              style={{ backgroundColor: INK }}
            >
              Get started
              <ArrowRight className="w-4 h-4" />
            </Link>
            <a
              href="#for-candidates"
              className="flex items-center gap-2 px-5 py-2.5 rounded-lg text-sm font-medium text-foreground/70 border border-border hover:bg-muted/60 transition-colors"
            >
              <span
                className="w-5 h-5 rounded-full border-2 flex items-center justify-center"
                style={{ borderColor: MOSS }}
              >
                <Play className="w-2.5 h-2.5 fill-current" style={{ color: MOSS }} />
              </span>
              See how it works
            </a>
          </div>
        </section>

        <CandidateSection />
        <EmployerSection />

        <section className="mx-auto max-w-3xl px-6 py-24 text-center sm:py-32">
          <h2
            className="text-3xl sm:text-4xl leading-tight tracking-tight"
            style={{ fontFamily: "'DM Serif Display', serif", color: INK }}
          >
            Hiring, the way it should have worked all along.
          </h2>
          <p className="mx-auto mt-4 max-w-lg text-base text-foreground/55 font-light leading-relaxed">
            Whether you're looking for the role or the person, start with a clearer picture.
          </p>
          <div className="mt-8 flex flex-wrap items-center justify-center gap-3">
            <Link
              to="/auth/signup"
              className="flex items-center gap-2 px-5 py-2.5 rounded-lg text-sm font-medium text-primary-foreground transition-all hover:opacity-90"
              style={{ backgroundColor: INK }}
            >
              Get started
              <ArrowRight className="w-4 h-4" />
            </Link>
          </div>
        </section>
      </main>

      <footer className="border-t border-border/50">
        <div className="mx-auto max-w-6xl px-6 py-8 flex flex-col sm:flex-row items-center justify-between gap-4">
          <HireLensAILogo className="h-7 w-auto" />
          <div className="flex flex-wrap items-center justify-center gap-4 text-xs text-foreground/45">
            <Link to="/candidate" className="hover:text-foreground transition-colors">
              Candidate dashboard
            </Link>
            <Link to="/employer" className="hover:text-foreground transition-colors">
              Employer dashboard
            </Link>
            <Link to="/admin" className="hover:text-foreground transition-colors">
              Admin dashboard
            </Link>
            <span>© {new Date().getFullYear()} HireLensAI. All rights reserved.</span>
          </div>
        </div>
      </footer>
    </div>
  );
}
