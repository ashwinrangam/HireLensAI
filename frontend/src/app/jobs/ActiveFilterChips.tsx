import { X } from "lucide-react";
import type { ActiveFilterChip } from "./jobFilters";
import { Badge } from "../components/ui/badge";
import { Button } from "../components/ui/button";

type ActiveFilterChipsProps = {
  chips: ActiveFilterChip[];
  onClearAll: () => void;
};

export function ActiveFilterChips({ chips, onClearAll }: ActiveFilterChipsProps) {
  if (chips.length === 0) return null;

  return (
    <div className="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
      <div className="flex flex-wrap items-center gap-2">
        <span className="text-xs font-medium text-foreground/45">Active filters:</span>
        {chips.map((chip) => (
          <Badge key={chip.id} variant="secondary" className="gap-1 pr-1">
            {chip.label}
            <button
              type="button"
              onClick={chip.onRemove}
              className="rounded p-0.5 hover:bg-muted"
              aria-label={`Remove ${chip.label} filter`}
            >
              <X className="h-3 w-3" />
            </button>
          </Badge>
        ))}
      </div>
      <Button type="button" variant="ghost" size="sm" className="h-7 self-start text-xs text-foreground/50" onClick={onClearAll}>
        Clear all
      </Button>
    </div>
  );
}
