import { Lightbulb, MessageCircle, Sparkles, TrendingUp, Users } from "lucide-react";
import type { MatchRecommendation, RecommendationType } from "./mockCandidateJobMatch";
import { RECOMMENDATION_TYPE_LABELS } from "./mockCandidateJobMatch";
import { Badge } from "../components/ui/badge";

type MatchRecommendationsPanelProps = {
  recommendations: MatchRecommendation[];
};

const REC_ICONS: Record<RecommendationType, typeof Lightbulb> = {
  interview_focus: Users,
  training: TrendingUp,
  follow_up_question: MessageCircle,
  next_stage: Lightbulb,
};

export function MatchRecommendationsPanel({ recommendations }: MatchRecommendationsPanelProps) {
  if (recommendations.length === 0) {
    return (
      <section className="rounded-xl border border-border/70 bg-white p-5 sm:p-6">
        <h2 className="text-sm font-semibold text-foreground">AI recommendations</h2>
        <p className="mt-3 text-sm text-foreground/50">No recommendations available yet.</p>
      </section>
    );
  }

  return (
    <section className="rounded-xl border border-[#3d7a52]/20 bg-gradient-to-b from-[#eaf2ec]/30 to-white p-5 sm:p-6">
      <div className="flex flex-wrap items-center gap-2">
        <Sparkles className="h-4 w-4 text-[#3d7a52]" />
        <h2 className="text-sm font-semibold text-foreground">AI recommendations</h2>
        <Badge variant="outline" className="text-[10px]">
          AI-assisted insight
        </Badge>
      </div>

      <ul className="mt-4 space-y-3">
        {recommendations.map((rec) => {
          const Icon = REC_ICONS[rec.type];
          return (
            <li key={rec.id} className="flex gap-3 rounded-lg border border-border/60 bg-white px-4 py-3">
              <div className="flex h-8 w-8 shrink-0 items-center justify-center rounded-lg bg-[#eaf2ec]">
                <Icon className="h-4 w-4 text-[#3d7a52]" />
              </div>
              <div className="min-w-0">
                <div className="flex flex-wrap items-center gap-2">
                  <p className="text-sm font-medium text-foreground">{rec.title}</p>
                  <span className="text-[10px] font-medium uppercase tracking-wide text-foreground/40">
                    {RECOMMENDATION_TYPE_LABELS[rec.type]}
                  </span>
                </div>
                <p className="mt-1 text-sm text-foreground/60">{rec.description}</p>
              </div>
            </li>
          );
        })}
      </ul>
    </section>
  );
}
