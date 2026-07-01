import type { ReactNode } from "react";
import { Plus } from "lucide-react";
import { Button } from "../components/ui/button";

type ProfileSectionProps = {
  title: string;
  description?: string;
  onAddLabel?: string;
  onAddClick?: () => void;
  children: ReactNode;
};

export function ProfileSection({ title, description, onAddLabel = "Add", onAddClick, children }: ProfileSectionProps) {
  return (
    <section className="rounded-xl border border-border/70 bg-white">
      <div className="flex flex-col gap-3 border-b border-border/60 px-5 py-4 sm:flex-row sm:items-center sm:justify-between sm:px-6">
        <div>
          <h2 className="text-base font-semibold text-foreground">{title}</h2>
          {description && <p className="mt-0.5 text-sm text-foreground/50">{description}</p>}
        </div>
        <Button type="button" variant="outline" size="sm" className="shrink-0 self-start sm:self-auto" onClick={onAddClick}>
          <Plus className="h-3.5 w-3.5" />
          {onAddLabel}
        </Button>
      </div>
      <div className="px-5 py-5 sm:px-6">{children}</div>
    </section>
  );
}
