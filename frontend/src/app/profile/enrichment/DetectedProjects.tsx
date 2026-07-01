import { useState } from "react";
import { FolderKanban } from "lucide-react";
import type { DetectedProject } from "./mockEnrichmentData";
import { EnrichmentActions, EnrichmentStatusBadge } from "./EnrichmentActions";
import { Badge } from "../../components/ui/badge";
import { Input } from "../../components/ui/input";
import { Textarea } from "../../components/ui/textarea";
import { cn } from "../../components/ui/utils";

type DetectedProjectsProps = {
  projects: DetectedProject[];
  onChange: (projects: DetectedProject[]) => void;
};

export function DetectedProjects({ projects, onChange }: DetectedProjectsProps) {
  const [editingId, setEditingId] = useState<string | null>(null);
  const [editName, setEditName] = useState("");
  const [editDescription, setEditDescription] = useState("");

  function updateProject(id: string, patch: Partial<DetectedProject>) {
    onChange(projects.map((p) => (p.id === id ? { ...p, ...patch } : p)));
  }

  function startEdit(project: DetectedProject) {
    setEditingId(project.id);
    setEditName(project.editedName ?? project.name);
    setEditDescription(project.editedDescription ?? project.description);
  }

  function saveEdit(id: string) {
    updateProject(id, {
      editedName: editName.trim(),
      editedDescription: editDescription.trim(),
      status: "edited",
    });
    setEditingId(null);
  }

  if (projects.length === 0) {
    return (
      <p className="text-sm text-foreground/50">No projects detected from your resume yet.</p>
    );
  }

  return (
    <div className="space-y-3">
      <div className="flex items-center gap-2">
        <FolderKanban className="h-4 w-4 text-[#3d7a52]" />
        <h3 className="text-sm font-semibold text-foreground">Detected projects</h3>
      </div>
      <ul className="space-y-3">
        {projects.map((project) => (
          <li
            key={project.id}
            className={cn(
              "rounded-lg border border-border/60 bg-muted/10 p-4",
              project.status === "rejected" && "opacity-60",
            )}
          >
            {editingId === project.id ? (
              <div className="space-y-2">
                <Input value={editName} onChange={(e) => setEditName(e.target.value)} placeholder="Project name" />
                <Textarea
                  value={editDescription}
                  onChange={(e) => setEditDescription(e.target.value)}
                  placeholder="Description"
                  rows={3}
                  className="text-sm"
                />
              </div>
            ) : (
              <>
                <div className="flex flex-wrap items-center gap-2">
                  <h4 className={cn("text-sm font-semibold text-foreground", project.status === "rejected" && "line-through")}>
                    {project.editedName ?? project.name}
                  </h4>
                  <EnrichmentStatusBadge status={project.status} />
                </div>
                <p className={cn("mt-2 text-sm leading-relaxed text-foreground/65", project.status === "rejected" && "line-through opacity-70")}>
                  {project.editedDescription ?? project.description}
                </p>
                <div className="mt-3 flex flex-wrap gap-1.5">
                  {project.techStack.map((tech) => (
                    <Badge key={tech} variant="outline" className="text-xs">
                      {tech}
                    </Badge>
                  ))}
                </div>
              </>
            )}
            <div className="mt-3 border-t border-border/40 pt-3">
              <EnrichmentActions
                status={project.status}
                editing={editingId === project.id}
                onAccept={() => updateProject(project.id, { status: "accepted" })}
                onReject={() => updateProject(project.id, { status: "rejected" })}
                onEdit={() => startEdit(project)}
                onSaveEdit={() => saveEdit(project.id)}
                onCancelEdit={() => setEditingId(null)}
              />
            </div>
          </li>
        ))}
      </ul>
    </div>
  );
}
