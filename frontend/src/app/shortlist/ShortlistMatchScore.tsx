import { Sparkles } from "lucide-react";
import { cn } from "../components/ui/utils";

type ShortlistMatchScoreProps = {
  score: number;
  size?: "sm" | "lg";
};

function scoreStyles(score: number) {
  if (score >= 85) return { ring: "border-[#3d7a52]/40 bg-[#eaf2ec]", text: "text-[#1a3d2e]" };
  if (score >= 70) return { ring: "border-amber-300/60 bg-amber-50", text: "text-amber-900" };
  return { ring: "border-border bg-muted/40", text: "text-foreground/55" };
}

export function ShortlistMatchScore({ score, size = "sm" }: ShortlistMatchScoreProps) {
  const styles = scoreStyles(score);

  return (
    <div
      className={cn(
        "inline-flex items-center gap-1.5 rounded-full border font-semibold tabular-nums",
        styles.ring,
        styles.text,
        size === "lg" ? "px-3 py-1 text-sm" : "px-2.5 py-0.5 text-xs",
      )}
    >
      <Sparkles className={size === "lg" ? "h-3.5 w-3.5" : "h-3 w-3"} />
      {score}% match
    </div>
  );
}
