import { Loader2 } from "lucide-react";

export function TypingIndicator() {
  return (
    <div className="flex items-start gap-3">
      <div className="flex h-8 w-8 shrink-0 items-center justify-center rounded-full bg-[#eaf2ec] text-xs font-semibold text-[#3d7a52]">
        AI
      </div>
      <div className="rounded-2xl rounded-tl-md border border-border/60 bg-white px-4 py-3 shadow-sm">
        <div className="flex items-center gap-2 text-sm text-foreground/55">
          <Loader2 className="h-3.5 w-3.5 animate-spin" />
          Searching for matching roles…
        </div>
      </div>
    </div>
  );
}
