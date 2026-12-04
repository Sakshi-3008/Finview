import React, { useState, useEffect } from "react";
import { createFileRoute, Link } from "@tanstack/react-router";
import { AppShell } from "@/components/AppShell";
import { RiskBadge } from "@/components/RiskBadge";
import { assessments, formatAmount, mapBackendAssessmentToFrontend, riskLevel, type Assessment } from "@/lib/intent-data";
import { fetchAssessmentsList } from "@/lib/api-client";

export const Route = createFileRoute("/risk-reviews")({
  head: () => ({
    meta: [
      { title: "Risk Reviews | Intent Security" },
      { name: "description", content: "Payments awaiting verification, hold or analyst review." },
    ],
  }),
  component: RiskReviewsPage,
});

function RiskReviewsPage() {
  const [queue, setQueue] = useState<Assessment[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    async function load() {
      try {
        const data = await fetchAssessmentsList();
        if (data && data.assessments && data.assessments.length > 0) {
          const mapped: Assessment[] = data.assessments.map(mapBackendAssessmentToFrontend);
          const filtered = mapped.filter((a) => riskLevel(a.updatedScore ?? a.initialScore) !== "low");
          setQueue(filtered.length > 0 ? filtered : assessments.filter((a) => riskLevel(a.updatedScore ?? a.initialScore) !== "low"));
        } else {
          setQueue(assessments.filter((a) => riskLevel(a.updatedScore ?? a.initialScore) !== "low"));
        }
      } catch {
        setQueue(assessments.filter((a) => riskLevel(a.updatedScore ?? a.initialScore) !== "low"));
      } finally {
        setLoading(false);
      }
    }
    load();
  }, []);

  return (
    <AppShell title="Risk Reviews Queue" subtitle="Payments requiring verification or analyst operational decision">
      {loading ? (
        <div className="p-8 text-center text-xs text-muted-foreground">Loading risk reviews queue...</div>
      ) : (
        <div className="grid grid-cols-2 gap-4">
          {queue.map((a) => (
            <div key={a.id} className="rounded border border-border bg-card p-5">
              <div className="flex items-start justify-between">
                <div>
                  <p className="text-xs font-bold text-foreground">{a.customer}</p>
                  <p className="text-[11px] text-muted-foreground font-mono">
                    {a.id} · {a.time}
                  </p>
                </div>
                <RiskBadge score={a.updatedScore ?? a.initialScore} />
              </div>
              <dl className="mt-3 grid grid-cols-2 gap-2 text-xs border-t border-b border-border py-2.5 my-3">
                <div>
                  <dt className="text-[11px] text-muted-foreground font-medium">Amount</dt>
                  <dd className="font-mono font-bold text-foreground">{formatAmount(a.amount)}</dd>
                </div>
                <div>
                  <dt className="text-[11px] text-muted-foreground font-medium">Beneficiary</dt>
                  <dd className="font-medium text-foreground">{a.beneficiary}</dd>
                </div>
              </dl>
              <p className="text-xs text-muted-foreground">{a.rationale}</p>
              <div className="mt-4 flex justify-end">
                <Link
                  to="/transactions/$id"
                  params={{ id: a.id }}
                  className="rounded border border-secondary px-3 py-1 text-xs font-semibold text-secondary hover:bg-secondary hover:text-white transition-colors"
                >
                  Open Review
                </Link>
              </div>
            </div>
          ))}
        </div>
      )}
    </AppShell>
  );
}
