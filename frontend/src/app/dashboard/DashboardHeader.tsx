import { Link } from "react-router";
import { Menu } from "lucide-react";
import { HireLensAILogo } from "../components/HireLensAILogo";
import type { RoleConfig } from "./nav-config";

type DashboardHeaderProps = {
  config: RoleConfig;
  onMenuClick: () => void;
};

export function DashboardHeader({ config, onMenuClick }: DashboardHeaderProps) {
  return (
    <header className="sticky top-0 z-30 flex h-14 shrink-0 items-center gap-3 border-b border-border/60 bg-background/95 px-4 backdrop-blur-sm sm:px-6">
      <button
        type="button"
        onClick={onMenuClick}
        className="inline-flex h-9 w-9 items-center justify-center rounded-md text-foreground/70 hover:bg-muted lg:hidden"
        aria-label="Open navigation menu"
      >
        <Menu className="h-5 w-5" />
      </button>

      <div className="min-w-0 flex-1">
        <p className="truncate text-sm font-medium text-foreground">{config.title} workspace</p>
        <p className="truncate text-xs text-foreground/45">HireLensAI platform</p>
      </div>

      <Link
        to="/"
        className="hidden items-center gap-2 text-xs text-foreground/50 hover:text-foreground sm:inline-flex"
      >
        Back to site
      </Link>

      <Link to="/" className="shrink-0 lg:hidden" aria-label="HireLensAI home">
        <HireLensAILogo className="h-7 w-auto" />
      </Link>
    </header>
  );
}
