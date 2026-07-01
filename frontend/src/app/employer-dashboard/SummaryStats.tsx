import { Link } from "react-router";
import { Briefcase, Users } from "lucide-react";
import { Button } from "../components/ui/button";

type SummaryStatsProps = {
  openJobCount: number;
  totalApplicants: number;
};

export function SummaryStats({ openJobCount, totalApplicants }: SummaryStatsProps) {
  return (
    <div className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-2">
      <div className="rounded-xl border border-border/70 bg-white px-5 py-5">
        <div className="flex items-start justify-between gap-3">
          <div>
            <p className="text-xs font-medium uppercase tracking-wide text-foreground/45">Open jobs</p>
            <p className="mt-1 text-3xl font-semibold tabular-nums text-foreground">{openJobCount}</p>
          </div>
          <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-[#eaf2ec]">
            <Briefcase className="h-5 w-5 text-[#3d7a52]" />
          </div>
        </div>
        <Button type="button" variant="link" className="mt-3 h-auto p-0 text-xs text-[#3d7a52]" asChild>
          <Link to="/employer/jobs">View all jobs →</Link>
        </Button>
      </div>

      <div className="rounded-xl border border-border/70 bg-white px-5 py-5">
        <div className="flex items-start justify-between gap-3">
          <div>
            <p className="text-xs font-medium uppercase tracking-wide text-foreground/45">Total applicants</p>
            <p className="mt-1 text-3xl font-semibold tabular-nums text-foreground">{totalApplicants}</p>
          </div>
          <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-[#eaf2ec]">
            <Users className="h-5 w-5 text-[#3d7a52]" />
          </div>
        </div>
        <Button type="button" variant="link" className="mt-3 h-auto p-0 text-xs text-[#3d7a52]" asChild>
          <Link to="/employer/candidates">View all applicants →</Link>
        </Button>
      </div>
    </div>
  );
}
