import { Mail, MapPin } from "lucide-react";
import type { EmployerCandidateProfile } from "./mockEmployerCandidateProfile";
import { APPLICANT_STATUS_LABELS } from "../employer-dashboard/mockEmployerDashboard";
import { Badge } from "../components/ui/badge";
import { cn } from "../components/ui/utils";

type CandidateOverviewHeaderProps = {
  candidate: EmployerCandidateProfile;
};

export function CandidateOverviewHeader({ candidate }: CandidateOverviewHeaderProps) {
  return (
    <div className="rounded-xl border border-border/70 bg-white px-5 py-5 sm:px-6">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
        <div className="min-w-0">
          <h1 className="text-2xl font-semibold tracking-tight text-foreground">{candidate.name}</h1>
          <p className="mt-1 text-sm text-foreground/65">{candidate.headline}</p>
          <div className="mt-3 flex flex-col gap-1.5 text-sm text-foreground/50 sm:flex-row sm:flex-wrap sm:gap-4">
            <span className="flex items-center gap-1.5">
              <Mail className="h-3.5 w-3.5" />
              {candidate.email}
            </span>
            <span className="flex items-center gap-1.5">
              <MapPin className="h-3.5 w-3.5" />
              {candidate.location}
            </span>
          </div>
        </div>
        <div className="flex flex-col items-start gap-2 sm:items-end">
          <Badge variant="secondary">{candidate.appliedRole}</Badge>
          <span
            className={cn(
              "inline-flex rounded-full px-2.5 py-0.5 text-xs font-medium",
              candidate.applicationStatus === "new" && "bg-blue-50 text-blue-800",
              candidate.applicationStatus === "reviewing" && "bg-[#eaf2ec] text-[#1a3d2e]",
              candidate.applicationStatus === "interview" && "bg-purple-50 text-purple-800",
              candidate.applicationStatus === "offered" && "bg-[#3d7a52] text-white",
              candidate.applicationStatus === "rejected" && "bg-muted text-foreground/45",
            )}
          >
            {APPLICANT_STATUS_LABELS[candidate.applicationStatus]}
          </span>
        </div>
      </div>
    </div>
  );
}
