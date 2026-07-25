import { Inbox } from "lucide-react";
import { Button } from "../components/ui/button";

type ProfileEmptyStateProps = {
  title: string;
  description: string;
  actionLabel: string;
};

export function ProfileEmptyState({ title, description, actionLabel }: ProfileEmptyStateProps) {
  return (
    <div className="rounded-lg border border-dashed border-border bg-muted/20 px-6 py-10 text-center">
      <Inbox className="mx-auto h-8 w-8 text-foreground/25" aria-hidden />
      <p className="mt-3 text-sm font-medium text-foreground/70">{title}</p>
      <p className="mt-1 text-xs text-foreground/45">{description}</p>
      <Button type="button" variant="outline" size="sm" className="mt-4">
        {actionLabel}
      </Button>
    </div>
  );
}
