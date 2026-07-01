import { Link, NavLink } from "react-router";
import { X } from "lucide-react";
import { HireLensAILogo } from "../components/HireLensAILogo";
import { cn } from "../components/ui/utils";
import { isNavActive, type RoleConfig } from "./nav-config";

type DashboardNavProps = {
  config: RoleConfig;
  pathname: string;
  mobile?: boolean;
  onNavigate?: () => void;
  onClose?: () => void;
};

export function DashboardNav({
  config,
  pathname,
  mobile = false,
  onNavigate,
  onClose,
}: DashboardNavProps) {
  return (
    <nav
      className={cn(
        "flex flex-col",
        mobile ? "h-full" : "h-full py-4",
      )}
      aria-label={`${config.title} navigation`}
    >
      <div className={cn("flex items-center justify-between px-4", mobile ? "pb-4" : "mb-6 px-6")}>
        <div>
          <Link to="/" onClick={onNavigate} className="inline-flex">
            <HireLensAILogo className="h-8 w-auto" />
          </Link>
          <p className="mt-2 text-xs font-semibold uppercase tracking-[0.14em] text-foreground/45">
            {config.title}
          </p>
        </div>
        {mobile && onClose && (
          <button
            type="button"
            onClick={onClose}
            className="inline-flex h-9 w-9 items-center justify-center rounded-md text-foreground/70 hover:bg-muted"
            aria-label="Close navigation menu"
          >
            <X className="h-5 w-5" />
          </button>
        )}
      </div>

      <ul className="flex-1 space-y-0.5 overflow-y-auto px-3">
        {config.nav.map((item) => {
          const active = isNavActive(pathname, item.href);
          const Icon = item.icon;
          return (
            <li key={item.href}>
              <NavLink
                to={item.href}
                end={item.href === config.basePath}
                onClick={onNavigate}
                className={cn(
                  "flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm transition-colors",
                  active
                    ? "bg-primary text-primary-foreground font-medium"
                    : "text-foreground/70 hover:bg-muted hover:text-foreground",
                )}
                aria-current={active ? "page" : undefined}
              >
                <Icon className="h-4 w-4 shrink-0" />
                {item.label}
              </NavLink>
            </li>
          );
        })}
      </ul>
    </nav>
  );
}
