import { CheckCircle2, ChevronRight, X } from "lucide-react";
import { Link } from "react-router";
import type { SuggestedAction } from "./mockRecommendations";
import { Button } from "../components/ui/button";
import { cn } from "../components/ui/utils";

type SuggestedActionsListProps = {
  actions: SuggestedAction[];
  dismissedIds: Set<string>;
  onDismiss: (id: string) => void;
};

export function SuggestedActionsList({ actions, dismissedIds, onDismiss }: SuggestedActionsListProps) {
  const visible = actions.filter((a) => !dismissedIds.has(a.id));

  if (visible.length === 0) {
    return (
      <p className="py-4 text-center text-sm text-foreground/50">
        All suggested actions completed or dismissed. Great work!
      </p>
    );
  }

  return (
    <ul className="space-y-2">
      {visible.map((action) => (
        <li
          key={action.id}
          className={cn(
            "flex flex-col gap-3 rounded-lg border px-4 py-3 sm:flex-row sm:items-center sm:justify-between",
            action.completed
              ? "border-[#3d7a52]/20 bg-[#eaf2ec]/30 opacity-80"
              : "border-border/60 bg-muted/10",
          )}
        >
          <div className="flex items-start gap-3 min-w-0">
            {action.completed ? (
              <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0 text-[#3d7a52]" />
            ) : (
              <span className="mt-1 h-2 w-2 shrink-0 rounded-full bg-[#3d7a52]" />
            )}
            <div className="min-w-0">
              <p
                className={cn(
                  "text-sm font-medium text-foreground",
                  action.completed && "line-through decoration-foreground/30",
                )}
              >
                {action.title}
              </p>
              <p className="mt-0.5 text-xs text-foreground/50">{action.description}</p>
            </div>
          </div>

          <div className="flex shrink-0 items-center gap-1 self-start sm:self-center">
            {!action.completed && (
              <Button type="button" variant="outline" size="sm" className="h-7 text-xs" asChild>
                <Link to={action.href}>
                  Start
                  <ChevronRight className="h-3 w-3" />
                </Link>
              </Button>
            )}
            {action.completed && (
              <span className="rounded-full bg-[#eaf2ec] px-2 py-0.5 text-[10px] font-medium uppercase tracking-wide text-[#1a3d2e]">
                Done
              </span>
            )}
            <Button
              type="button"
              variant="ghost"
              size="sm"
              className="h-7 w-7 p-0 text-foreground/40 hover:text-foreground"
              onClick={() => onDismiss(action.id)}
              aria-label={`Dismiss ${action.title}`}
            >
              <X className="h-3.5 w-3.5" />
            </Button>
          </div>
        </li>
      ))}
    </ul>
  );
}
