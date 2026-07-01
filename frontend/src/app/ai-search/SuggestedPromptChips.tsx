import { Sparkles } from "lucide-react";
import { SUGGESTED_PROMPTS } from "./mockAiSearchApi";
import { cn } from "../components/ui/utils";

type SuggestedPromptChipsProps = {
  onSelect: (prompt: string) => void;
  disabled?: boolean;
  className?: string;
};

export function SuggestedPromptChips({ onSelect, disabled, className }: SuggestedPromptChipsProps) {
  return (
    <div className={cn("flex flex-wrap gap-2", className)}>
      {SUGGESTED_PROMPTS.map((prompt) => (
        <button
          key={prompt}
          type="button"
          disabled={disabled}
          onClick={() => onSelect(prompt)}
          className="rounded-full border border-border/70 bg-white px-3 py-1.5 text-left text-xs font-medium text-foreground/65 transition-colors hover:border-[#3d7a52]/40 hover:bg-[#eaf2ec]/50 hover:text-[#1a3d2e] disabled:opacity-50"
        >
          {prompt}
        </button>
      ))}
    </div>
  );
}

export function ChatEmptyState() {
  return (
    <div className="flex flex-col items-center justify-center px-4 py-12 text-center sm:py-16">
      <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-[#eaf2ec]">
        <Sparkles className="h-6 w-6 text-[#3d7a52]" />
      </div>
      <h2 className="mt-4 text-lg font-semibold text-foreground">AI job search assistant</h2>
      <p className="mt-2 max-w-md text-sm text-foreground/55">
        Ask in plain language — I'll find roles that match your skills, location, and experience.
      </p>
    </div>
  );
}
