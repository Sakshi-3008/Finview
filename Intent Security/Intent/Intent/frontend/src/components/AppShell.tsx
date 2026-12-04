import { Link, useRouterState } from "@tanstack/react-router";
import { cn } from "@/lib/utils";

const nav = [
  { to: "/", label: "Overview" },
  { to: "/transactions", label: "Transactions" },
  { to: "/risk-reviews", label: "Risk Reviews" },
  { to: "/interventions", label: "Interventions" },
  { to: "/history", label: "History" },
] as const;

export function AppShell({
  title,
  subtitle,
  children,
}: {
  title: string;
  subtitle?: string;
  children: React.ReactNode;
}) {
  const path = useRouterState({ select: (s) => s.location.pathname });

  return (
    <div className="min-h-screen bg-background text-foreground">
      {/* Simple Enterprise Sidebar */}
      <aside className="fixed inset-y-0 left-0 flex w-56 flex-col border-r border-sidebar-border bg-sidebar text-sidebar-foreground">
        <div className="flex h-16 items-center px-6 border-b border-sidebar-border">
          <span className="text-sm font-bold tracking-wide uppercase text-white">Intent Security</span>
        </div>
        <nav className="flex flex-col gap-1 px-3 py-4">
          {nav.map((item) => {
            const active = item.to === "/" ? path === "/" : path.startsWith(item.to);
            return (
              <Link
                key={item.to}
                to={item.to}
                className={cn(
                  "flex items-center rounded px-3 py-2 text-xs font-medium transition-colors",
                  active
                    ? "bg-sidebar-accent text-white font-semibold"
                    : "text-slate-300 hover:bg-sidebar-accent/50 hover:text-white"
                )}
              >
                {item.label}
              </Link>
            );
          })}
        </nav>
        <div className="mt-auto px-6 py-4 border-t border-sidebar-border text-[11px] text-slate-400">
          Fraud Operations · Enterprise Platform
        </div>
      </aside>

      {/* Main Workspace */}
      <div className="pl-56">
        <header className="sticky top-0 z-10 flex h-16 items-center justify-between border-b border-border bg-card px-8">
          <div>
            <h1 className="text-base font-bold text-foreground">{title}</h1>
            {subtitle && <p className="text-xs text-muted-foreground">{subtitle}</p>}
          </div>
          <div className="flex items-center gap-3">
            <div className="text-right">
              <p className="text-xs font-semibold text-foreground">Fraud Ops Analyst</p>
              <p className="text-[11px] text-muted-foreground">Authorized Operations</p>
            </div>
            <span className="flex size-8 items-center justify-center rounded bg-primary text-xs font-bold text-primary-foreground">
              FO
            </span>
          </div>
        </header>
        <main className="mx-auto max-w-[1280px] px-8 py-6">{children}</main>
      </div>
    </div>
  );
}
