import { ExternalLink, Pencil, Trash2 } from "lucide-react";
import type { Project } from "./mockCandidateProfile";
import { Badge } from "../components/ui/badge";
import { Button } from "../components/ui/button";

type ProjectCardProps = {
  item: Project;
};

export function ProjectCard({ item }: ProjectCardProps) {
  return (
    <article className="rounded-lg border border-border/60 bg-muted/10 p-4 sm:p-5">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between">
        <div className="min-w-0 space-y-1">
          <h3 className="text-sm font-semibold text-foreground">{item.name}</h3>
          <p className="flex items-center gap-1 text-xs text-foreground/45">
            <ExternalLink className="h-3 w-3" />
            {item.linkPlaceholder}
          </p>
        </div>
        <div className="flex shrink-0 gap-1 self-start">
          <Button type="button" variant="ghost" size="sm" className="h-8 w-8 p-0" aria-label="Edit project">
            <Pencil className="h-3.5 w-3.5" />
          </Button>
          <Button type="button" variant="ghost" size="sm" className="h-8 w-8 p-0 text-foreground/50" aria-label="Delete project">
            <Trash2 className="h-3.5 w-3.5" />
          </Button>
        </div>
      </div>
      <p className="mt-3 text-sm leading-relaxed text-foreground/65">{item.description}</p>
      <div className="mt-3 flex flex-wrap gap-1.5">
        {item.techStack.map((tech) => (
          <Badge key={tech} variant="outline" className="text-xs">
            {tech}
          </Badge>
        ))}
      </div>
    </article>
  );
}
