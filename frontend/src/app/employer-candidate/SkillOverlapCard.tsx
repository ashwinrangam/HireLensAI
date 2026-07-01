import { Layers } from "lucide-react";
import type { SkillOverlap } from "./mockCandidateJobMatch";
import { Badge } from "../components/ui/badge";

type SkillOverlapCardProps = {
  overlap: SkillOverlap;
};

export function SkillOverlapCard({ overlap }: SkillOverlapCardProps) {
  return (
    <section className="rounded-xl border border-border/70 bg-white p-5 sm:p-6">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div className="flex items-center gap-2">
          <Layers className="h-4 w-4 text-[#3d7a52]" />
          <h2 className="text-sm font-semibold text-foreground">Skill overlap</h2>
        </div>
        <div className="flex items-center gap-2">
          <span className="text-2xl font-semibold tabular-nums text-[#3d7a52]">{overlap.percentage}%</span>
          <span className="text-xs text-foreground/45">overlap with job requirements</span>
        </div>
      </div>

      <div className="mt-4 h-2 overflow-hidden rounded-full bg-muted">
        <div
          className="h-full rounded-full bg-[#3d7a52] transition-all"
          style={{ width: `${overlap.percentage}%` }}
        />
      </div>

      <div className="mt-5 grid gap-4 sm:grid-cols-3">
        <div>
          <p className="text-xs font-semibold uppercase tracking-wide text-[#3d7a52]">Matching skills</p>
          <div className="mt-2 flex flex-wrap gap-1.5">
            {overlap.matching.length > 0 ? (
              overlap.matching.map((skill) => (
                <Badge key={skill} className="border-transparent bg-[#eaf2ec] text-[#1a3d2e] hover:bg-[#eaf2ec]">
                  {skill}
                </Badge>
              ))
            ) : (
              <span className="text-xs text-foreground/45">None detected</span>
            )}
          </div>
        </div>

        <div>
          <p className="text-xs font-semibold uppercase tracking-wide text-amber-700">Partial match</p>
          <div className="mt-2 flex flex-wrap gap-1.5">
            {overlap.partial.length > 0 ? (
              overlap.partial.map((skill) => (
                <Badge key={skill} variant="outline" className="border-amber-300 bg-amber-50 text-amber-900">
                  {skill}
                </Badge>
              ))
            ) : (
              <span className="text-xs text-foreground/45">None</span>
            )}
          </div>
        </div>

        <div>
          <p className="text-xs font-semibold uppercase tracking-wide text-foreground/45">Missing skills</p>
          <div className="mt-2 flex flex-wrap gap-1.5">
            {overlap.missing.length > 0 ? (
              overlap.missing.map((skill) => (
                <Badge key={skill} variant="secondary" className="text-foreground/55 line-through decoration-foreground/30">
                  {skill}
                </Badge>
              ))
            ) : (
              <span className="text-xs text-foreground/45">None</span>
            )}
          </div>
        </div>
      </div>
    </section>
  );
}
