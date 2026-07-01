import { AlertCircle } from "lucide-react";
import type { ChatMessage } from "./mockAiSearchApi";
import { JobRecommendationCard } from "./JobRecommendationCard";
import { cn } from "../components/ui/utils";

type MessageBubbleProps = {
  message: ChatMessage;
  savedJobIds: Set<string>;
  appliedJobIds: Set<string>;
  onSaveJob: (jobId: string) => void;
  onApplyJob: (jobId: string) => void;
};

export function MessageBubble({
  message,
  savedJobIds,
  appliedJobIds,
  onSaveJob,
  onApplyJob,
}: MessageBubbleProps) {
  const isUser = message.role === "user";

  if (isUser) {
    return (
      <div className="flex justify-end">
        <div className="max-w-[85%] rounded-2xl rounded-tr-md bg-[#1a2e1f] px-4 py-2.5 text-sm text-white sm:max-w-[75%]">
          {message.content}
        </div>
      </div>
    );
  }

  return (
    <div className="flex items-start gap-3">
      <div className="flex h-8 w-8 shrink-0 items-center justify-center rounded-full bg-[#eaf2ec] text-xs font-semibold text-[#3d7a52]">
        AI
      </div>
      <div className="min-w-0 max-w-[92%] flex-1 space-y-3 sm:max-w-[85%]">
        <div
          className={cn(
            "rounded-2xl rounded-tl-md border px-4 py-3 text-sm shadow-sm",
            message.isError
              ? "border-destructive/30 bg-destructive/5 text-destructive"
              : "border-border/60 bg-white text-foreground/75",
          )}
        >
          {message.isError && (
            <div className="mb-2 flex items-center gap-1.5 font-medium">
              <AlertCircle className="h-4 w-4 shrink-0" />
              Something went wrong
            </div>
          )}
          {message.content}
        </div>

        {message.jobs && message.jobs.length > 0 && (
          <div className="space-y-2">
            {message.jobs.map((job) => (
              <JobRecommendationCard
                key={job.id}
                job={job}
                saved={savedJobIds.has(job.id)}
                applied={appliedJobIds.has(job.id)}
                onSave={() => onSaveJob(job.id)}
                onApply={() => onApplyJob(job.id)}
              />
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
