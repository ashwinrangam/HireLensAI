import { useCallback, useEffect, useMemo, useState } from "react";
import { AlertCircle, Inbox, Loader2, RefreshCw, SlidersHorizontal } from "lucide-react";
import { fetchJobs } from "./mockJobsApi";
import { buildActiveFilterChips, filterJobs } from "./jobFilters";
import type { JobFilters, JobListing } from "./mockJobs";
import { defaultJobFilters } from "./mockJobs";
import { JobCard } from "./JobCard";
import { JobFilterPanel } from "./JobFilterPanel";
import { ActiveFilterChips } from "./ActiveFilterChips";
import { Button } from "../components/ui/button";
import {
  Sheet,
  SheetContent,
  SheetHeader,
  SheetTitle,
  SheetTrigger,
} from "../components/ui/sheet";

type LoadState = "loading" | "success" | "error";

function JobListSkeleton() {
  return (
    <div className="space-y-3 animate-pulse">
      {[1, 2, 3, 4].map((i) => (
        <div key={i} className="h-36 rounded-xl bg-muted/40" />
      ))}
    </div>
  );
}

export default function JobSearchPage() {
  const [loadState, setLoadState] = useState<LoadState>("loading");
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [allJobs, setAllJobs] = useState<JobListing[]>([]);
  const [draftFilters, setDraftFilters] = useState<JobFilters>(defaultJobFilters);
  const [appliedFilters, setAppliedFilters] = useState<JobFilters>(defaultJobFilters);
  const [mobileFiltersOpen, setMobileFiltersOpen] = useState(false);

  const loadJobs = useCallback(async () => {
    setLoadState("loading");
    setErrorMessage(null);
    try {
      const jobs = await fetchJobs();
      setAllJobs(jobs);
      setLoadState("success");
    } catch (err) {
      setLoadState("error");
      setErrorMessage(err instanceof Error ? err.message : "Failed to load jobs.");
    }
  }, []);

  useEffect(() => {
    void loadJobs();
  }, [loadJobs]);

  const filteredJobs = useMemo(
    () => filterJobs(allJobs, appliedFilters),
    [allJobs, appliedFilters],
  );

  const activeChips = useMemo(
    () => buildActiveFilterChips(appliedFilters, setAppliedFilters),
    [appliedFilters],
  );

  function handleApplyFilters() {
    setAppliedFilters({ ...draftFilters });
    setMobileFiltersOpen(false);
  }

  function handleClearFilters() {
    setDraftFilters(defaultJobFilters);
    setAppliedFilters(defaultJobFilters);
  }

  function handleClearAllChips() {
    handleClearFilters();
  }

  return (
    <div className="mx-auto max-w-6xl space-y-6">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight text-foreground">Job search</h1>
          <p className="mt-1 text-sm text-foreground/55">
            Discover roles by location, work preference, salary, skills, and experience.
          </p>
        </div>

        {/* Mobile filter trigger */}
        <Sheet open={mobileFiltersOpen} onOpenChange={setMobileFiltersOpen}>
          <SheetTrigger asChild>
            <Button type="button" variant="outline" size="sm" className="shrink-0 self-start lg:hidden">
              <SlidersHorizontal className="h-3.5 w-3.5" />
              Filters
            </Button>
          </SheetTrigger>
          <SheetContent side="left" className="w-full max-w-sm overflow-y-auto">
            <SheetHeader>
              <SheetTitle>Filter jobs</SheetTitle>
            </SheetHeader>
            <div className="mt-6">
              <JobFilterPanel
                draft={draftFilters}
                onDraftChange={setDraftFilters}
                onApply={handleApplyFilters}
                onClear={handleClearFilters}
              />
            </div>
          </SheetContent>
        </Sheet>
      </div>

      <ActiveFilterChips chips={activeChips} onClearAll={handleClearAllChips} />

      <div className="flex flex-col gap-6 lg:flex-row lg:items-start">
        {/* Desktop filter sidebar */}
        <aside className="hidden w-full shrink-0 lg:block lg:w-72 xl:w-80">
          <div className="sticky top-4 rounded-xl border border-border/70 bg-white p-5">
            <h2 className="mb-4 text-sm font-semibold text-foreground">Filters</h2>
            <JobFilterPanel
              draft={draftFilters}
              onDraftChange={setDraftFilters}
              onApply={handleApplyFilters}
              onClear={handleClearFilters}
            />
          </div>
        </aside>

        <div className="min-w-0 flex-1 space-y-4">
          {loadState === "loading" && (
            <>
              <div className="flex items-center gap-2 text-sm text-foreground/55">
                <Loader2 className="h-4 w-4 animate-spin" />
                Loading jobs…
              </div>
              <JobListSkeleton />
            </>
          )}

          {loadState === "error" && (
            <div className="flex flex-col items-center gap-3 rounded-xl border border-destructive/30 bg-destructive/5 px-6 py-12 text-center">
              <AlertCircle className="h-8 w-8 text-destructive/70" />
              <p className="text-sm font-medium text-foreground">{errorMessage}</p>
              <Button type="button" variant="outline" size="sm" onClick={() => void loadJobs()}>
                <RefreshCw className="h-3.5 w-3.5" />
                Retry
              </Button>
            </div>
          )}

          {loadState === "success" && (
            <>
              <p className="text-sm text-foreground/50">
                {filteredJobs.length} {filteredJobs.length === 1 ? "job" : "jobs"} found
              </p>

              {filteredJobs.length === 0 ? (
                <div className="flex flex-col items-center gap-3 rounded-xl border border-dashed border-border/70 bg-muted/10 px-6 py-12 text-center">
                  <Inbox className="h-8 w-8 text-foreground/25" />
                  <p className="text-sm font-medium text-foreground/70">No jobs match your filters</p>
                  <p className="max-w-sm text-xs text-foreground/45">
                    Try adjusting location, salary range, skills, or experience level.
                  </p>
                  <Button type="button" variant="outline" size="sm" onClick={handleClearFilters}>
                    Clear filters
                  </Button>
                </div>
              ) : (
                <ul className="space-y-3">
                  {filteredJobs.map((job) => (
                    <li key={job.id}>
                      <JobCard job={job} />
                    </li>
                  ))}
                </ul>
              )}
            </>
          )}
        </div>
      </div>
    </div>
  );
}
