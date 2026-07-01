import { useState } from "react";
import { Wrench } from "lucide-react";
import type { TechnologyGroup } from "./mockEnrichmentData";
import { EnrichmentActions, EnrichmentStatusBadge } from "./EnrichmentActions";
import { Input } from "../../components/ui/input";
import { cn } from "../../components/ui/utils";

type DetectedTechnologiesProps = {
  groups: TechnologyGroup[];
  onChange: (groups: TechnologyGroup[]) => void;
};

export function DetectedTechnologies({ groups, onChange }: DetectedTechnologiesProps) {
  const [editingId, setEditingId] = useState<string | null>(null);
  const [editValue, setEditValue] = useState("");

  function updateItem(groupId: string, itemId: string, patch: Partial<TechnologyGroup["items"][0]>) {
    onChange(
      groups.map((group) =>
        group.id === groupId
          ? {
              ...group,
              items: group.items.map((item) => (item.id === itemId ? { ...item, ...patch } : item)),
            }
          : group,
      ),
    );
  }

  function startEdit(groupId: string, item: TechnologyGroup["items"][0]) {
    setEditingId(`${groupId}:${item.id}`);
    setEditValue(item.editedName ?? item.name);
  }

  function saveEdit(groupId: string, itemId: string) {
    updateItem(groupId, itemId, { editedName: editValue.trim(), status: "edited" });
    setEditingId(null);
  }

  if (groups.length === 0) {
    return (
      <p className="text-sm text-foreground/50">No technologies detected from your resume yet.</p>
    );
  }

  return (
    <div className="space-y-4">
      <div className="flex items-center gap-2">
        <Wrench className="h-4 w-4 text-[#3d7a52]" />
        <h3 className="text-sm font-semibold text-foreground">Detected technologies</h3>
      </div>

      {groups.map((group) => (
        <div key={group.id} className="rounded-lg border border-border/60 bg-muted/10 p-4">
          <h4 className="text-xs font-semibold uppercase tracking-wide text-foreground/45">{group.category}</h4>
          <ul className="mt-3 space-y-2">
            {group.items.map((item) => {
              const editKey = `${group.id}:${item.id}`;
              return (
                <li
                  key={item.id}
                  className={cn(
                    "flex flex-col gap-2 rounded-md border border-border/40 bg-white px-3 py-2 sm:flex-row sm:items-center sm:justify-between",
                    item.status === "rejected" && "opacity-60",
                  )}
                >
                  <div className="flex flex-wrap items-center gap-2 min-w-0">
                    {editingId === editKey ? (
                      <Input
                        value={editValue}
                        onChange={(e) => setEditValue(e.target.value)}
                        className="h-8 max-w-xs text-sm"
                        autoFocus
                      />
                    ) : (
                      <span className={cn("text-sm font-medium text-foreground", item.status === "rejected" && "line-through")}>
                        {item.editedName ?? item.name}
                      </span>
                    )}
                    <EnrichmentStatusBadge status={item.status} />
                  </div>
                  <EnrichmentActions
                    status={item.status}
                    editing={editingId === editKey}
                    onAccept={() => updateItem(group.id, item.id, { status: "accepted" })}
                    onReject={() => updateItem(group.id, item.id, { status: "rejected" })}
                    onEdit={() => startEdit(group.id, item)}
                    onSaveEdit={() => saveEdit(group.id, item.id)}
                    onCancelEdit={() => setEditingId(null)}
                    compact
                  />
                </li>
              );
            })}
          </ul>
        </div>
      ))}
    </div>
  );
}
