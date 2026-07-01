import { useState } from "react";
import { Sparkles } from "lucide-react";
import type { DetectedSkill } from "./mockEnrichmentData";
import { EnrichmentActions, EnrichmentStatusBadge } from "./EnrichmentActions";
import { Badge } from "../../components/ui/badge";
import { Input } from "../../components/ui/input";
import { cn } from "../../components/ui/utils";

type DetectedSkillsProps = {
  skills: DetectedSkill[];
  onChange: (skills: DetectedSkill[]) => void;
};

export function DetectedSkills({ skills, onChange }: DetectedSkillsProps) {
  const [editingId, setEditingId] = useState<string | null>(null);
  const [editValue, setEditValue] = useState("");

  function updateSkill(id: string, patch: Partial<DetectedSkill>) {
    onChange(skills.map((s) => (s.id === id ? { ...s, ...patch } : s)));
  }

  function startEdit(skill: DetectedSkill) {
    setEditingId(skill.id);
    setEditValue(skill.editedName ?? skill.name);
  }

  function saveEdit(id: string) {
    updateSkill(id, { editedName: editValue.trim(), status: "edited" });
    setEditingId(null);
  }

  if (skills.length === 0) {
    return (
      <p className="text-sm text-foreground/50">No skills detected from your resume yet.</p>
    );
  }

  return (
    <div className="space-y-3">
      <div className="flex items-center gap-2">
        <Sparkles className="h-4 w-4 text-[#3d7a52]" />
        <h3 className="text-sm font-semibold text-foreground">Detected skills</h3>
      </div>
      <ul className="space-y-2">
        {skills.map((skill) => (
          <li
            key={skill.id}
            className={cn(
              "flex flex-col gap-2 rounded-lg border border-border/60 px-3 py-2.5 sm:flex-row sm:items-center sm:justify-between",
              skill.status === "rejected" && "opacity-60",
            )}
          >
            <div className="flex flex-wrap items-center gap-2 min-w-0">
              {editingId === skill.id ? (
                <Input
                  value={editValue}
                  onChange={(e) => setEditValue(e.target.value)}
                  className="h-8 max-w-xs text-sm"
                  autoFocus
                />
              ) : (
                <Badge
                  variant="secondary"
                  className={cn(skill.status === "rejected" && "line-through opacity-70")}
                >
                  {skill.editedName ?? skill.name}
                </Badge>
              )}
              <span className="text-xs text-foreground/40">{Math.round(skill.confidence * 100)}% confidence</span>
              <EnrichmentStatusBadge status={skill.status} />
            </div>
            <EnrichmentActions
              status={skill.status}
              editing={editingId === skill.id}
              onAccept={() => updateSkill(skill.id, { status: "accepted" })}
              onReject={() => updateSkill(skill.id, { status: "rejected" })}
              onEdit={() => startEdit(skill)}
              onSaveEdit={() => saveEdit(skill.id)}
              onCancelEdit={() => setEditingId(null)}
              compact
            />
          </li>
        ))}
      </ul>
    </div>
  );
}
