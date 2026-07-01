import { Inbox, Loader2 } from "lucide-react";

type DashboardSectionPageProps = {
  title: string;
  description: string;
  showLoading?: boolean;
  showEmpty?: boolean;
};

export function DashboardSectionPage({
  title,
  description,
  showLoading = true,
  showEmpty = true,
}: DashboardSectionPageProps) {
  return (
    <div className="mx-auto max-w-4xl space-y-6">
      <div>
        <h1 className="text-2xl font-semibold tracking-tight text-foreground">{title}</h1>
        <p className="mt-2 text-sm text-foreground/55">{description}</p>
      </div>

      {showLoading && (
        <div className="rounded-xl border border-border/70 bg-white px-6 py-10 text-center">
          <Loader2 className="mx-auto h-6 w-6 animate-spin text-foreground/30" />
          <p className="mt-3 text-sm font-medium text-foreground/70">Loading {title.toLowerCase()}…</p>
          <p className="mt-1 text-xs text-foreground/45">Skeleton placeholder — backend integration pending.</p>
        </div>
      )}

      {showEmpty && (
        <div className="rounded-xl border border-dashed border-border bg-muted/30 px-6 py-10 text-center">
          <Inbox className="mx-auto h-8 w-8 text-foreground/25" />
          <p className="mt-3 text-sm font-medium text-foreground/70">Nothing here yet</p>
          <p className="mt-1 max-w-sm mx-auto text-xs text-foreground/45">
            {title} content will appear once this section is connected to live data.
          </p>
        </div>
      )}
    </div>
  );
}
