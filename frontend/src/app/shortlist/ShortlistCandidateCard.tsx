import { Link } from "react-router";
import { MapPin, Tag, User } from "lucide-react";
import type { PipelineStage, ShortlistCandidate } from "./mockShortlist";
import { PIPELINE_STAGE_LABELS, PIPELINE_STAGES } from "./mockShortlist";
import { ShortlistMatchScore } from "./ShortlistMatchScore";
import { AiExplainabilityPanel } from "./AiExplainabilityPanel";
import { Badge } from "../components/ui/badge";
import { Button } from "../components/ui/button";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "../components/ui/select";

type ShortlistCandidateCardProps = {
  candidate: ShortlistCandidate;
  onStageChange: (stage: PipelineStage) => void;
  onAddTag: () => void;
};

export function ShortlistCandidateCard({ candidate, onStageChange, onAddTag }: ShortlistCandidateCardProps) {
  return (
    <article className="rounded-xl border border-border/70 bg-white overflow-hidden">
      <div className="p-4 sm:p-5">
        <div className="flex flex-col gap-4 lg:flex-row lg:items-start lg:justify-between">
          <div className="min-w-0 flex-1">
            <div className="flex flex-wrap items-center gap-2">
              <h3 className="text-base font-semibold text-foreground">{candidate.name}</h3>
              <ShortlistMatchScore score={candidate.matchScore} />
            </div>
            <p className="mt-1 text-sm text-foreground/60">{candidate.roleApplied}</p>
            <div className="mt-2 flex flex-col gap-1 text-sm text-foreground/50 sm:flex-row sm:gap-4">
              <span className="flex items-center gap-1.5">
                <MapPin className="h-3.5 w-3.5 shrink-0" />
                {candidate.location}
              </span>
              <span>{candidate.experience}</span>
            </div>
            <div className="mt-3 flex flex-wrap gap-1.5">
              {candidate.skills.map((skill) => (
                <Badge key={skill} variant="outline" className="text-xs">
                  {skill}
                </Badge>
              ))}
              {candidate.tags.map((tag) => (
                <Badge key={tag} variant="secondary" className="text-xs">
                  <Tag className="h-3 w-3" />
                  {tag}
                </Badge>
              ))}
            </div>
          </div>

          <div className="flex flex-col gap-2 sm:flex-row lg:flex-col lg:items-end lg:shrink-0">
            <Select value={candidate.pipelineStage} onValueChange={(v) => onStageChange(v as PipelineStage)}>
              <SelectTrigger className="w-full sm:w-44 lg:w-48">
                <SelectValue placeholder="Pipeline stage" />
              </SelectTrigger>
              <SelectContent>
                {PIPELINE_STAGES.map((stage) => (
                  <SelectItem key={stage} value={stage}>
                    {PIPELINE_STAGE_LABELS[stage]}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>

            <div className="flex flex-wrap gap-2">
              <Button type="button" variant="outline" size="sm" className="h-8 text-xs" onClick={onAddTag}>
                <Tag className="h-3 w-3" />
                Add tag
              </Button>
              <Button type="button" variant="outline" size="sm" className="h-8 text-xs" asChild>
                <Link to={`/employer/candidates/${candidate.id}`}>
                  <User className="h-3 w-3" />
                  View profile
                </Link>
              </Button>
            </div>
          </div>
        </div>

        <div className="mt-5">
          <AiExplainabilityPanel explainability={candidate.explainability} />
        </div>
      </div>
    </article>
  );
}
