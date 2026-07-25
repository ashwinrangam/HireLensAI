import { useEffect, useState } from "react";
import { Link } from "react-router";
import { ArrowRight, UserPlus } from "lucide-react";
import {
  fetchProfileCompleteness,
  type ProfileCompleteness,
} from "../profile/candidateProfileApi";

type LoadState = "loading" | "ready" | "no-profile";

export function ProfileCompletenessCard() {
  const [loadState, setLoadState] = useState<LoadState>("loading");
  const [data, setData] = useState<ProfileCompleteness | null>(null);

  useEffect(() => {
    let cancelled = false;

    void (async () => {
      const result = await fetchProfileCompleteness();
      if (cancelled) return;
      setData(result);
      setLoadState(result ? "ready" : "no-profile");
    })();

    return () => {
      cancelled = true;
    };
  }, []);

  if (loadState === "loading") {
    return <div className="h-28 animate-pulse rounded-xl bg-muted/40" />;
  }

  if (loadState === "no-profile" || !data) {
    return (
      <section className="rounded-xl border border-border/70 bg-white px-5 py-6">
        <div className="flex items-start gap-3">
          <span className="mt-0.5 rounded-lg bg-muted/60 p-2">
            <UserPlus className="h-4 w-4 text-foreground/50" aria-hidden />
          </span>
          <div className="min-w-0">
            <h2 className="text-sm font-semibold text-foreground">Set up your profile</h2>
            <p className="mt-1 text-sm text-foreground/55">
              Add your details and upload a resume so AI matching can find roles for you.
            </p>
            <Link
              to="/candidate/profile"
              className="mt-3 inline-flex items-center gap-2 rounded-lg border border-border bg-white px-3.5 py-2 text-sm font-medium text-foreground transition-colors hover:bg-muted/60"
            >
              Get started
              <ArrowRight className="h-3.5 w-3.5 text-foreground/40" aria-hidden />
            </Link>
          </div>
        </div>
      </section>
    );
  }

  const percentage = Math.max(0, Math.min(100, Math.round(data.totalPercentage)));

  return (
    <section className="rounded-xl border border-border/70 bg-white px-5 py-6">
      <div className="flex flex-wrap items-baseline justify-between gap-2">
        <h2 className="text-sm font-semibold text-foreground">Profile completeness</h2>
        <p className="text-2xl font-semibold text-foreground">{percentage}%</p>
      </div>

      <div
        className="mt-3 h-2 overflow-hidden rounded-full bg-muted"
        role="progressbar"
        aria-valuenow={percentage}
        aria-valuemin={0}
        aria-valuemax={100}
        aria-label="Profile completeness"
      >
        <div className="h-full rounded-full bg-[#3d7a52]" style={{ width: `${percentage}%` }} />
      </div>

      {data.missingSections.length > 0 && (
        <>
          <p className="mt-4 text-xs font-semibold uppercase tracking-wide text-foreground/45">
            Still missing
          </p>
          <ul className="mt-2 space-y-1.5">
            {data.missingSections.map((section) => (
              <li key={section} className="flex items-center gap-2 text-sm text-foreground/65">
                <span className="h-1.5 w-1.5 shrink-0 rounded-full bg-[#3d7a52]" aria-hidden />
                {section}
              </li>
            ))}
          </ul>
        </>
      )}

      <Link
        to="/candidate/profile"
        className="mt-4 inline-flex items-center gap-2 text-sm font-medium text-[#3d7a52] hover:underline"
      >
        Update profile
        <ArrowRight className="h-3.5 w-3.5" aria-hidden />
      </Link>
    </section>
  );
}
