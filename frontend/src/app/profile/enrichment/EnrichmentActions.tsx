import { Check, Pencil, X } from "lucide-react";
import type { EnrichmentItemStatus } from "./mockEnrichmentData";
import { Button } from "../../components/ui/button";
import { cn } from "../../components/ui/utils";

type EnrichmentActionsProps = {
  status: EnrichmentItemStatus;
  editing?: boolean;
  onAccept: () => void;
  onReject: () => void;
  onEdit: () => void;
  onSaveEdit?: () => void;
  onCancelEdit?: () => void;
  compact?: boolean;
};

const statusLabel: Record<EnrichmentItemStatus, string> = {
  pending: "Pending review",
  accepted: "Accepted",
  rejected: "Rejected",
  edited: "Edited",
};

const statusClass: Record<EnrichmentItemStatus, string> = {
  pending: "bg-muted text-foreground/55",
  accepted: "bg-[#eaf2ec] text-[#1a3d2e]",
  rejected: "bg-muted/60 text-foreground/40 line-through",
  edited: "bg-blue-50 text-blue-800",
};

export function EnrichmentStatusBadge({ status }: { status: EnrichmentItemStatus }) {
  return (
    <span className={cn("inline-flex rounded-full px-2 py-0.5 text-[10px] font-medium uppercase tracking-wide", statusClass[status])}>
      {statusLabel[status]}
    </span>
  );
}

export function EnrichmentActions({
  status,
  editing,
  onAccept,
  onReject,
  onEdit,
  onSaveEdit,
  onCancelEdit,
  compact,
}: EnrichmentActionsProps) {
  if (editing) {
    return (
      <div className="flex flex-wrap gap-1.5">
        <Button type="button" size="sm" className="h-7 text-xs" onClick={onSaveEdit}>
          Save
        </Button>
        <Button type="button" variant="ghost" size="sm" className="h-7 text-xs" onClick={onCancelEdit}>
          Cancel
        </Button>
      </div>
    );
  }

  return (
    <div className={cn("flex flex-wrap gap-1", compact && "gap-0.5")}>
      {status !== "accepted" && (
        <Button type="button" variant="ghost" size="sm" className="h-7 px-2 text-xs text-[#3d7a52]" onClick={onAccept}>
          <Check className="h-3 w-3" />
          Accept
        </Button>
      )}
      {status !== "rejected" && (
        <Button type="button" variant="ghost" size="sm" className="h-7 px-2 text-xs text-foreground/50" onClick={onReject}>
          <X className="h-3 w-3" />
          Reject
        </Button>
      )}
      <Button type="button" variant="ghost" size="sm" className="h-7 px-2 text-xs text-foreground/50" onClick={onEdit}>
        <Pencil className="h-3 w-3" />
        Edit
      </Button>
    </div>
  );
}
