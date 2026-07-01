import { AlertCircle, CheckCircle2, Sparkles } from "lucide-react";
import type { ShortlistExplainability } from "./mockShortlist";
import { Badge } from "../components/ui/badge";

type AiExplainabilityPanelProps = {
  explainability: ShortlistExplainability;
};

export function AiExplainabilityPanel({ explainability }: AiExplainabilityPanelProps) {
  return (
    <div className="rounded-lg border border-[#3d7a52]/15 bg-[#eaf2ec]/20 p-4">
      <div className="flex flex-wrap items-center gap-2">
        <Sparkles className="h-4 w-4 text-[#3d7a52]" />
        <h4 className="text-xs font-semibold uppercase tracking-wide text-[#1a3d2e]">AI explainability</h4>
        <Badge variant="outline" className="text-[10px]">
          Decision support only
        </Badge>
      </div>

      <p className="mt-3 text-sm font-medium text-foreground">{explainability.recommendationReason}</p>

      <div className="mt-4 grid gap-4 sm:grid-cols-2">
        <div>
          <p className="text-xs font-semibold text-foreground/45">Matched skills</p>
          <div className="mt-1.5 flex flex-wrap gap-1">
            {explainability.matchedSkills.map((skill) => (
              <Badge key={skill} className="border-transparent bg-white text-[#1a3d2e] hover:bg-white">
                {skill}
              </Badge>
            ))}
          </div>
        </div>

        <div>
          <p className="text-xs font-semibold text-foreground/45">Relevant experience</p>
          <p className="mt-1.5 text-sm text-foreground/65">{explainability.relevantExperience}</p>
        </div>

        <div>
          <p className="flex items-center gap-1 text-xs font-semibold text-[#3d7a52]">
            <CheckCircle2 className="h-3 w-3" />
            Strengths
          </p>
          <ul className="mt-1.5 space-y-1 text-sm text-foreground/65">
            {explainability.strengths.map((s) => (
              <li key={s}>· {s}</li>
            ))}
          </ul>
        </div>

        <div>
          <p className="flex items-center gap-1 text-xs font-semibold text-amber-700">
            <AlertCircle className="h-3 w-3" />
            Gaps
          </p>
          <ul className="mt-1.5 space-y-1 text-sm text-foreground/65">
            {explainability.gaps.map((g) => (
              <li key={g}>· {g}</li>
            ))}
          </ul>
        </div>
      </div>
    </div>
  );
}
