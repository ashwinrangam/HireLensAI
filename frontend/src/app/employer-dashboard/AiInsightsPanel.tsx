import { Link } from "react-router";
import { AlertTriangle, Sparkles, Target, TrendingUp, Users } from "lucide-react";
import type { AiInsight, AiInsightType } from "./mockEmployerDashboard";
import { Button } from "../components/ui/button";

type AiInsightsPanelProps = {
  insights: AiInsight[];
};

const INSIGHT_ICONS: Record<AiInsightType, typeof Sparkles> = {
  top_match: Target,
  hard_to_fill: AlertTriangle,
  missing_skill: TrendingUp,
  pipeline: Users,
};

export function AiInsightsPanel({ insights }: AiInsightsPanelProps) {
  if (insights.length === 0) {
    return (
      <p className="py-6 text-center text-sm text-foreground/50">
        No AI insights yet. Insights appear as applicants and jobs accumulate.
      </p>
    );
  }

  return (
    <ul className="space-y-3">
      {insights.map((insight) => {
        const Icon = INSIGHT_ICONS[insight.type];
        return (
          <li
            key={insight.id}
            className="flex gap-3 rounded-lg border border-[#3d7a52]/15 bg-[#eaf2ec]/20 px-4 py-3"
          >
            <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-lg bg-white">
              <Icon className="h-4 w-4 text-[#3d7a52]" />
            </div>
            <div className="min-w-0">
              <p className="text-sm font-semibold text-foreground">{insight.title}</p>
              <p className="mt-0.5 text-sm text-foreground/60">{insight.description}</p>
            </div>
          </li>
        );
      })}
      <li className="pt-1">
        <Button type="button" variant="outline" size="sm" className="w-full sm:w-auto" asChild>
          <Link to="/employer/shortlists">
            <Sparkles className="h-3.5 w-3.5" />
            View AI shortlists & insights
          </Link>
        </Button>
      </li>
    </ul>
  );
}
