import { useState } from "react";
import { Outlet, useLocation } from "react-router";
import { cn } from "../components/ui/utils";
import { DashboardHeader } from "./DashboardHeader";
import { DashboardNav } from "./DashboardNav";
import { ROLE_CONFIGS, type DashboardRole } from "./nav-config";

type DashboardShellProps = {
  role: DashboardRole;
};

export function DashboardShell({ role }: DashboardShellProps) {
  const config = ROLE_CONFIGS[role];
  const { pathname } = useLocation();
  const [mobileOpen, setMobileOpen] = useState(false);

  return (
    <div className="min-h-dvh bg-background text-foreground" style={{ fontFamily: "'Inter', sans-serif" }}>
      <div className="flex min-h-dvh">
        {/* Desktop sidebar */}
        <aside className="hidden w-64 shrink-0 border-r border-border/60 bg-white lg:block">
          <DashboardNav config={config} pathname={pathname} />
        </aside>

        {/* Mobile sidebar overlay */}
        {mobileOpen && (
          <div className="fixed inset-0 z-40 lg:hidden">
            <button
              type="button"
              className="absolute inset-0 bg-black/40"
              aria-label="Close navigation menu"
              onClick={() => setMobileOpen(false)}
            />
            <aside
              className={cn(
                "absolute inset-y-0 left-0 w-72 max-w-[85vw] border-r border-border/60 bg-white shadow-xl",
              )}
            >
              <DashboardNav
                config={config}
                pathname={pathname}
                mobile
                onNavigate={() => setMobileOpen(false)}
                onClose={() => setMobileOpen(false)}
              />
            </aside>
          </div>
        )}

        <div className="flex min-w-0 flex-1 flex-col">
          <DashboardHeader config={config} onMenuClick={() => setMobileOpen(true)} />
          <main className="flex-1 overflow-y-auto p-4 sm:p-6 lg:p-8">
            <Outlet context={{ role, config }} />
          </main>
        </div>
      </div>
    </div>
  );
}
