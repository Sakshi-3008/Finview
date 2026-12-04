import React, { useState, useEffect } from "react";
import { createFileRoute, Link } from "@tanstack/react-router";
import { AppShell } from "@/components/AppShell";
import { RiskBadge } from "@/components/RiskBadge";
import { assessments, formatAmount, mapBackendAssessmentToFrontend, type Assessment } from "@/lib/intent-data";
import { fetchAssessmentsList } from "@/lib/api-client";

export const Route = createFileRoute("/history")({
  head: () => ({
    meta: [
      { title: "History | Intent Security" },
      { name: "description", content: "Completed intent assessments and historical outcomes." },
    ],
  }),
  component: HistoryPage,
});

function HistoryPage() {
  const [past, setPast] = useState<Assessment[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    async function load() {
      try {
        const data = await fetchAssessmentsList();
        if (data && data.assessments && data.assessments.length > 0) {
          const mapped: Assessment[] = data.assessments.map(mapBackendAssessmentToFrontend);
          // Show items that have completed, or have logged outcomes, or have been processed
          const filtered = mapped.filter((a) => a.outcome || a.status === "On hold" || a.status === "Proceeded");
          setPast(filtered.length > 0 ? filtered : assessments.filter((a) => a.outcome));
        } else {
          setPast(assessments.filter((a) => a.outcome));
        }
      } catch {
        setPast(assessments.filter((a) => a.outcome));
      } finally {
        setLoading(false);
      }
    }
    load();
  }, []);

  return (
    <AppShell title="Assessment History" subtitle="Completed payment assessments and ground-truth operational outcomes">
      {loading ? (
        <div className="p-8 text-center text-xs text-muted-foreground">Loading assessment history...</div>
      ) : (
        <div className="rounded border border-border bg-card overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead>
              <tr className="border-b border-border bg-slate-50 text-[11px] font-bold uppercase tracking-wider text-muted-foreground">
                <th className="px-5 py-3 font-semibold">Transaction</th>
                <th className="px-5 py-3 font-semibold">Amount</th>
                <th className="px-5 py-3 font-semibold">Initial → Updated Risk</th>
                <th className="px-5 py-3 font-semibold">Final Recommendation</th>
                <th className="px-5 py-3 font-semibold">Logged Outcome</th>
                <th className="px-5 py-3 text-right font-semibold">Details</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-border bg-white">
              {past.map((a) => (
                <tr key={a.id} className="hover:bg-slate-50 transition-colors">
                  <td className="px-5 py-3">
                    <p className="font-semibold text-foreground">{a.customer}</p>
                    <p className="text-[11px] font-mono text-muted-foreground">{a.id}</p>
                  </td>
                  <td className="px-5 py-3 font-mono font-medium text-foreground">{formatAmount(a.amount)}</td>
                  <td className="px-5 py-3">
                    <div className="flex items-center gap-2">
                      <RiskBadge score={a.initialScore}>{a.initialScore}</RiskBadge>
                      <span className="text-slate-400">→</span>
                      <RiskBadge score={a.updatedScore ?? a.initialScore}>
                        {a.updatedScore ?? a.initialScore}
                      </RiskBadge>
                    </div>
                  </td>
                  <td className="px-5 py-3 font-semibold text-foreground">{a.recommendation}</td>
                  <td className="px-5 py-3 text-slate-700 font-medium">
                    {a.outcome || (a.status === "On hold" ? "Payment stopped" : "Payment released")}
                  </td>
                  <td className="px-5 py-3 text-right">
                    <Link
                      to="/transactions/$id"
                      params={{ id: a.id }}
                      className="text-xs font-semibold text-secondary hover:underline"
                    >
                      View →
                    </Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </AppShell>
  );
}
