import { riskLabel, riskLevel, type RiskLevel } from "@/lib/intent-data";
import { cn } from "@/lib/utils";

const styles: Record<RiskLevel, string> = {
  low: "bg-[#E8F5E9] text-[#2E7D5B] border-[#C8E6C9]",
  medium: "bg-[#FFF8E1] text-[#B7791F] border-[#FFE082]",
  high: "bg-[#FFEBEE] text-[#B54747] border-[#FFCDD2]",
};

export function RiskBadge({
  score,
  level,
  children,
  className,
}: {
  score?: number;
  level?: RiskLevel;
  children?: React.ReactNode;
  className?: string;
}) {
  const resolved = level ?? riskLevel(score ?? 0);
  return (
    <span
      className={cn(
        "inline-flex items-center gap-1.5 rounded border px-2 py-0.5 text-xs font-semibold tabular-nums",
        styles[resolved],
        className
      )}
    >
      {children ?? riskLabel(score ?? 0)}
    </span>
  );
}

export function StatusPill({ status }: { status: string }) {
  return (
    <span className="inline-flex items-center rounded border border-border bg-muted px-2 py-0.5 text-xs font-medium text-slate-700">
      {status}
    </span>
  );
}
