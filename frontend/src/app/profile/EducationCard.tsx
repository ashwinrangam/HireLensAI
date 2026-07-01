import { Pencil, Trash2 } from "lucide-react";
import type { Education } from "./mockCandidateProfile";
import { Button } from "../components/ui/button";

type EducationCardProps = {
  item: Education;
};

export function EducationCard({ item }: EducationCardProps) {
  return (
    <article className="rounded-lg border border-border/60 bg-muted/10 p-4 sm:p-5">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between">
        <div className="min-w-0 space-y-1">
          <h3 className="text-sm font-semibold text-foreground">{item.school}</h3>
          <p className="text-sm text-foreground/70">
            {item.degree} · {item.field}
          </p>
          <p className="text-xs text-foreground/45">
            {item.startDate} – {item.endDate}
          </p>
        </div>
        <div className="flex shrink-0 gap-1 self-start">
          <Button type="button" variant="ghost" size="sm" className="h-8 w-8 p-0" aria-label="Edit education">
            <Pencil className="h-3.5 w-3.5" />
          </Button>
          <Button type="button" variant="ghost" size="sm" className="h-8 w-8 p-0 text-foreground/50" aria-label="Delete education">
            <Trash2 className="h-3.5 w-3.5" />
          </Button>
        </div>
      </div>
      <p className="mt-3 text-sm leading-relaxed text-foreground/65">{item.description}</p>
    </article>
  );
}
