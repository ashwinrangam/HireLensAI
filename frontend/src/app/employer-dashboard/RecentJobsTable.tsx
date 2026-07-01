import { Link } from "react-router";
import type { OpenJob } from "./mockEmployerDashboard";
import { JOB_STATUS_LABELS } from "./mockEmployerDashboard";
import { Button } from "../components/ui/button";
import { cn } from "../components/ui/utils";

type RecentJobsTableProps = {
  jobs: OpenJob[];
};

function StatusBadge({ status }: { status: OpenJob["status"] }) {
  return (
    <span
      className={cn(
        "inline-flex rounded-full px-2.5 py-0.5 text-xs font-medium",
        status === "open" && "bg-[#eaf2ec] text-[#1a3d2e]",
        status === "paused" && "bg-amber-50 text-amber-800",
        status === "draft" && "bg-muted text-foreground/50",
      )}
    >
      {JOB_STATUS_LABELS[status]}
    </span>
  );
}

export function RecentJobsTable({ jobs }: RecentJobsTableProps) {
  if (jobs.length === 0) {
    return (
      <p className="py-6 text-center text-sm text-foreground/50">No open jobs yet. Post a role to get started.</p>
    );
  }

  return (
    <>
      <div className="hidden overflow-x-auto sm:block">
        <table className="w-full min-w-[540px] text-left text-sm">
          <thead>
            <tr className="border-b border-border/60 text-xs text-foreground/45">
              <th className="pb-2 font-medium">Title</th>
              <th className="pb-2 font-medium">Status</th>
              <th className="pb-2 font-medium">Applicants</th>
              <th className="pb-2 font-medium">Posted</th>
              <th className="pb-2 text-right font-medium">Action</th>
            </tr>
          </thead>
          <tbody>
            {jobs.map((job) => (
              <tr key={job.id} className="border-b border-border/40 last:border-0">
                <td className="py-3 font-medium text-foreground">{job.title}</td>
                <td className="py-3">
                  <StatusBadge status={job.status} />
                </td>
                <td className="py-3 tabular-nums text-foreground/65">{job.applicantCount}</td>
                <td className="py-3 text-foreground/55">{job.postedAt}</td>
                <td className="py-3 text-right">
                  <Button type="button" variant="ghost" size="sm" className="h-7 text-xs" asChild>
                    <Link to="/employer/jobs">Manage</Link>
                  </Button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <ul className="space-y-3 sm:hidden">
        {jobs.map((job) => (
          <li key={job.id} className="rounded-lg border border-border/60 bg-muted/10 p-3">
            <div className="flex items-start justify-between gap-2">
              <p className="font-medium text-foreground">{job.title}</p>
              <StatusBadge status={job.status} />
            </div>
            <p className="mt-1 text-xs text-foreground/50">
              {job.applicantCount} applicants · {job.postedAt}
            </p>
            <Button type="button" variant="outline" size="sm" className="mt-2 h-7 text-xs" asChild>
              <Link to="/employer/jobs">Manage job</Link>
            </Button>
          </li>
        ))}
      </ul>
    </>
  );
}
