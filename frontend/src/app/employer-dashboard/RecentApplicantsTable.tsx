import { Link } from "react-router";
import type { RecentApplicant } from "./mockEmployerDashboard";
import { APPLICANT_STATUS_LABELS } from "./mockEmployerDashboard";
import { Button } from "../components/ui/button";
import { cn } from "../components/ui/utils";

type RecentApplicantsTableProps = {
  applicants: RecentApplicant[];
};

function StatusBadge({ status }: { status: RecentApplicant["status"] }) {
  return (
    <span
      className={cn(
        "inline-flex rounded-full px-2.5 py-0.5 text-xs font-medium capitalize",
        status === "new" && "bg-blue-50 text-blue-800",
        status === "reviewing" && "bg-[#eaf2ec] text-[#1a3d2e]",
        status === "interview" && "bg-purple-50 text-purple-800",
        status === "offered" && "bg-[#3d7a52] text-white",
        status === "rejected" && "bg-muted text-foreground/45",
      )}
    >
      {APPLICANT_STATUS_LABELS[status]}
    </span>
  );
}

function matchColor(pct: number) {
  if (pct >= 85) return "text-[#3d7a52]";
  if (pct >= 70) return "text-amber-700";
  return "text-foreground/50";
}

export function RecentApplicantsTable({ applicants }: RecentApplicantsTableProps) {
  if (applicants.length === 0) {
    return (
      <p className="py-6 text-center text-sm text-foreground/50">No applicants yet. Share your job posts to attract candidates.</p>
    );
  }

  return (
    <>
      <div className="hidden overflow-x-auto sm:block">
        <table className="w-full min-w-[540px] text-left text-sm">
          <thead>
            <tr className="border-b border-border/60 text-xs text-foreground/45">
              <th className="pb-2 font-medium">Name</th>
              <th className="pb-2 font-medium">Role applied</th>
              <th className="pb-2 font-medium">Status</th>
              <th className="pb-2 font-medium">Match</th>
              <th className="pb-2 text-right font-medium">Action</th>
            </tr>
          </thead>
          <tbody>
            {applicants.map((applicant) => (
              <tr key={applicant.id} className="border-b border-border/40 last:border-0">
                <td className="py-3 font-medium text-foreground">{applicant.name}</td>
                <td className="py-3 text-foreground/65">{applicant.roleApplied}</td>
                <td className="py-3">
                  <StatusBadge status={applicant.status} />
                </td>
                <td className={cn("py-3 font-semibold tabular-nums", matchColor(applicant.matchPercentage))}>
                  {applicant.matchPercentage}%
                </td>
                <td className="py-3 text-right">
                  <Button type="button" variant="ghost" size="sm" className="h-7 text-xs" asChild>
                    <Link to={`/employer/candidates/${applicant.id}`}>View</Link>
                  </Button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <ul className="space-y-3 sm:hidden">
        {applicants.map((applicant) => (
          <li key={applicant.id} className="rounded-lg border border-border/60 bg-muted/10 p-3">
            <div className="flex items-start justify-between gap-2">
              <div>
                <p className="font-medium text-foreground">{applicant.name}</p>
                <p className="text-xs text-foreground/50">{applicant.roleApplied}</p>
              </div>
              <span className={cn("text-sm font-semibold tabular-nums", matchColor(applicant.matchPercentage))}>
                {applicant.matchPercentage}%
              </span>
            </div>
            <div className="mt-2 flex items-center justify-between">
              <StatusBadge status={applicant.status} />
              <Button type="button" variant="outline" size="sm" className="h-7 text-xs" asChild>
                <Link to={`/employer/candidates/${applicant.id}`}>View applicant</Link>
              </Button>
            </div>
          </li>
        ))}
      </ul>
    </>
  );
}
