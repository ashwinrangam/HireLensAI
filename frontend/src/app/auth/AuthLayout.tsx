import type { ReactNode } from "react";
import { Link, Outlet } from "react-router";
import { HireLensAILogo } from "../components/HireLensAILogo";

export function AuthLayout() {
  return (
    <div
      className="min-h-dvh bg-background text-foreground flex flex-col"
      style={{ fontFamily: "'Inter', sans-serif" }}
    >
      <header className="border-b border-border/40 bg-background/95 px-6 py-4">
        <div className="mx-auto flex max-w-md items-center justify-between">
          <Link to="/" aria-label="HireLensAI home">
            <HireLensAILogo className="h-8 w-auto" />
          </Link>
          <Link to="/" className="text-xs text-foreground/50 hover:text-foreground transition-colors">
            Back to site
          </Link>
        </div>
      </header>

      <main className="flex flex-1 items-center justify-center px-4 py-10 sm:px-6">
        <div className="w-full max-w-md">
          <Outlet />
        </div>
      </main>
    </div>
  );
}

type AuthCardProps = {
  title: string;
  description: string;
  children: ReactNode;
  footer?: ReactNode;
};

export function AuthCard({ title, description, children, footer }: AuthCardProps) {
  return (
    <div className="rounded-2xl border border-border/70 bg-white p-6 shadow-sm sm:p-8">
      <h1
        className="text-2xl tracking-tight text-foreground"
        style={{ fontFamily: "'DM Serif Display', serif" }}
      >
        {title}
      </h1>
      <p className="mt-2 text-sm text-foreground/55">{description}</p>
      <div className="mt-6">{children}</div>
      {footer && <div className="mt-6 border-t border-border/60 pt-5 text-center text-sm">{footer}</div>}
    </div>
  );
}
