import { Building2, MapPin, Wifi } from "lucide-react";
import { Link } from "react-router";
import type { JobListing } from "./mockJobs";
import {
  formatExperienceLevel,
  formatRemoteStatus,
  formatSalaryRange,
} from "./mockJobs";
import { Badge } from "../components/ui/badge";
import { Button } from "../components/ui/button";

type JobCardProps = {
  job: JobListing;
};

export function JobCard({ job }: JobCardProps) {
  return (
    <article className="rounded-xl border border-border/70 bg-white p-4 transition-shadow hover:shadow-sm sm:p-5">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between">
        <div className="min-w-0 space-y-1">
          <h3 className="text-base font-semibold text-foreground">{job.title}</h3>
          <p className="flex items-center gap-1.5 text-sm text-foreground/60">
            <Building2 className="h-3.5 w-3.5 shrink-0" />
            {job.company}
          </p>
        </div>
        <Button type="button" variant="outline" size="sm" className="shrink-0 self-start" asChild>
          <Link to={`/candidate/jobs/${job.id}`}>View job</Link>
        </Button>
      </div>

      <div className="mt-3 flex flex-col gap-1.5 text-sm text-foreground/55 sm:flex-row sm:flex-wrap sm:gap-x-4">
        <span className="flex items-center gap-1.5">
          <MapPin className="h-3.5 w-3.5 shrink-0" />
          {job.location}
        </span>
        <span className="flex items-center gap-1.5">
          <Wifi className="h-3.5 w-3.5 shrink-0" />
          {formatRemoteStatus(job.remoteStatus)}
        </span>
        <span className="font-medium text-foreground/70">{formatSalaryRange(job.salaryMin, job.salaryMax)}</span>
      </div>

      <div className="mt-3 flex flex-wrap gap-1.5">
        <Badge variant="secondary" className="text-xs capitalize">
          {formatExperienceLevel(job.experienceLevel)}
        </Badge>
        {job.skills.map((skill) => (
          <Badge key={skill} variant="outline" className="text-xs">
            {skill}
          </Badge>
        ))}
      </div>
    </article>
  );
}
