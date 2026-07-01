import { CheckCircle2, FileText, Star, Trash2 } from "lucide-react";
import type { ResumeVersion } from "./mockCandidateProfile";
import { Button } from "../components/ui/button";
import { cn } from "../components/ui/utils";

type ResumeVersionHistoryProps = {
  versions: ResumeVersion[];
  onSetActive: (id: string) => void;
  onDelete: (id: string) => void;
  onDeactivate: (id: string) => void;
};

function StatusBadge({ version }: { version: ResumeVersion }) {
  const styles: Record<ResumeVersion["status"], string> = {
    uploaded: "bg-muted text-foreground/60",
    parsing: "bg-amber-50 text-amber-800",
    parsed: "bg-[#eaf2ec] text-[#1a3d2e]",
    failed: "bg-destructive/10 text-destructive",
    inactive: "bg-muted text-foreground/45",
  };

  const labels: Record<ResumeVersion["status"], string> = {
    uploaded: "Uploaded",
    parsing: "Parsing",
    parsed: "Parsed",
    failed: "Failed",
    inactive: "Inactive",
  };

  return (
    <span className={cn("inline-flex rounded-full px-2.5 py-0.5 text-xs font-medium capitalize", styles[version.status])}>
      {labels[version.status]}
    </span>
  );
}

export function ResumeVersionHistory({ versions, onSetActive, onDelete, onDeactivate }: ResumeVersionHistoryProps) {
  if (versions.length === 0) {
    return (
      <div className="rounded-lg border border-dashed border-border/70 bg-muted/10 px-5 py-8 text-center">
        <p className="text-sm text-foreground/50">No resume versions yet.</p>
        <p className="mt-1 text-xs text-foreground/40">Upload a resume to get started.</p>
      </div>
    );
  }

  return (
    <div className="space-y-3">
      <h3 className="text-sm font-semibold text-foreground">Version history</h3>

      {/* Desktop table */}
      <div className="hidden overflow-x-auto rounded-lg border border-border/60 sm:block">
        <table className="w-full min-w-[540px] text-left text-sm">
          <thead>
            <tr className="border-b border-border/60 bg-muted/30 text-xs text-foreground/50">
              <th className="px-4 py-2.5 font-medium">File</th>
              <th className="px-4 py-2.5 font-medium">Uploaded</th>
              <th className="px-4 py-2.5 font-medium">Status</th>
              <th className="px-4 py-2.5 font-medium">Active</th>
              <th className="px-4 py-2.5 font-medium text-right">Actions</th>
            </tr>
          </thead>
          <tbody>
            {versions.map((version) => (
              <tr key={version.id} className="border-b border-border/40 last:border-0">
                <td className="px-4 py-3">
                  <div className="flex items-center gap-2 min-w-0">
                    <FileText className="h-4 w-4 shrink-0 text-foreground/40" />
                    <div className="min-w-0">
                      <p className="truncate font-medium text-foreground">{version.fileName}</p>
                      <p className="text-xs text-foreground/45">{version.fileSize}</p>
                    </div>
                  </div>
                </td>
                <td className="px-4 py-3 text-foreground/60">{version.uploadedAt}</td>
                <td className="px-4 py-3">
                  <StatusBadge version={version} />
                </td>
                <td className="px-4 py-3">
                  {version.isActive ? (
                    <span className="inline-flex items-center gap-1 text-xs font-medium text-[#3d7a52]">
                      <Star className="h-3.5 w-3.5 fill-current" />
                      Default
                    </span>
                  ) : (
                    <Button type="button" variant="ghost" size="sm" className="h-7 px-2 text-xs" onClick={() => onSetActive(version.id)}>
                      Set active
                    </Button>
                  )}
                </td>
                <td className="px-4 py-3">
                  <div className="flex items-center justify-end gap-1">
                    {!version.isActive && version.status !== "inactive" && (
                      <Button type="button" variant="ghost" size="sm" className="h-7 px-2 text-xs text-foreground/50" onClick={() => onDeactivate(version.id)}>
                        Deactivate
                      </Button>
                    )}
                    <Button
                      type="button"
                      variant="ghost"
                      size="sm"
                      className="h-7 px-2 text-xs text-foreground/50 hover:text-destructive"
                      disabled={version.isActive && versions.length === 1}
                      onClick={() => onDelete(version.id)}
                    >
                      <Trash2 className="h-3.5 w-3.5" />
                      Delete
                    </Button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* Mobile cards */}
      <ul className="space-y-3 sm:hidden">
        {versions.map((version) => (
          <li key={version.id} className="rounded-lg border border-border/60 bg-muted/10 px-4 py-3">
            <div className="flex items-start gap-3">
              <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg border border-border/60 bg-white">
                <FileText className="h-5 w-5 text-foreground/50" />
              </div>
              <div className="min-w-0 flex-1">
                <p className="truncate text-sm font-medium text-foreground">{version.fileName}</p>
                <p className="text-xs text-foreground/45">
                  {version.uploadedAt} · {version.fileSize}
                </p>
                <div className="mt-2 flex flex-wrap items-center gap-2">
                  <StatusBadge version={version} />
                  {version.isActive && (
                    <span className="inline-flex items-center gap-1 text-xs font-medium text-[#3d7a52]">
                      <CheckCircle2 className="h-3.5 w-3.5" />
                      Active
                    </span>
                  )}
                </div>
              </div>
            </div>
            <div className="mt-3 flex flex-wrap gap-2">
              {!version.isActive && (
                <Button type="button" variant="outline" size="sm" className="h-7 text-xs" onClick={() => onSetActive(version.id)}>
                  Set active
                </Button>
              )}
              {!version.isActive && version.status !== "inactive" && (
                <Button type="button" variant="ghost" size="sm" className="h-7 text-xs" onClick={() => onDeactivate(version.id)}>
                  Deactivate
                </Button>
              )}
              <Button
                type="button"
                variant="ghost"
                size="sm"
                className="h-7 text-xs text-foreground/50 hover:text-destructive"
                disabled={version.isActive && versions.length === 1}
                onClick={() => onDelete(version.id)}
              >
                <Trash2 className="h-3.5 w-3.5" />
                Delete
              </Button>
            </div>
          </li>
        ))}
      </ul>
    </div>
  );
}
