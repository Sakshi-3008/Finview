import React, { useState, useEffect } from "react";
import { createFileRoute, Link } from "@tanstack/react-router";
import { AppShell } from "@/components/AppShell";
import { RiskBadge } from "@/components/RiskBadge";
import { assessments, mapBackendAssessmentToFrontend, type Assessment } from "@/lib/intent-data";
import { fetchAssessmentsList } from "@/lib/api-client";

export const Route = createFileRoute("/interventions")({
  head: () => ({
    meta: [
      { title: "Interventions | Intent Security" },
      { name: "description", content: "Contextual verification questions and sequential risk updates." },
    ],
  }),
  component: InterventionsPage,
});

function InterventionsPage() {
  const [items, setItems] = useState<Assessment[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    async function load() {
      try {
        const data = await fetchAssessmentsList();
        if (data && data.assessments && data.assessments.length > 0) {
          const mapped: Assessment[] = data.assessments.map(mapBackendAssessmentToFrontend);
          const withIntervention = mapped.filter((a) => a.intervention);
          setItems(withIntervention.length > 0 ? withIntervention : assessments.filter((a) => a.intervention));
        } else {
          setItems(assessments.filter((a) => a.intervention));
        }
      } catch {
        setItems(assessments.filter((a) => a.intervention));
      } finally {
        setLoading(false);
      }
    }
    load();
  }, []);

  return (
    <AppShell
      title="Targeted Interventions"
      subtitle="Contextual verification questions executed during uncertain intent risk"
    >
      {loading ? (
        <div className="p-8 text-center text-xs text-muted-foreground">Loading active interventions...</div>
      ) : (
        <div className="space-y-4">
          {items.map((a) => (
            <div key={a.id} className="rounded border border-border bg-card p-5">
              <div className="flex items-start justify-between">
                <div>
                  <p className="text-xs font-bold text-foreground">
                    {a.customer} <span className="font-normal font-mono text-muted-foreground">· {a.id}</span>
                  </p>
                  <p className="mt-0.5 text-[11px] text-muted-foreground">{a.time}</p>
                </div>
                <div className="flex items-center gap-2 text-xs">
                  <span className="text-muted-foreground">Initial:</span>
                  <RiskBadge score={a.initialScore}>{a.initialScore}</RiskBadge>
                  <span className="text-slate-400">→</span>
                  <span className="text-muted-foreground">Updated:</span>
                  <RiskBadge score={a.updatedScore ?? a.initialScore}>
                    {a.updatedScore ?? a.initialScore}
                  </RiskBadge>
                </div>
              </div>

              <div className="mt-4 grid grid-cols-2 gap-3 text-xs">
                <div className="rounded border border-border bg-slate-50 p-3">
                  <p className="text-[11px] font-bold uppercase tracking-wider text-muted-foreground">
                    Question Presented
                  </p>
                  <p className="mt-1 font-medium text-foreground">{a.intervention!.question}</p>
                </div>
                <div className="rounded border border-border bg-slate-50 p-3">
                  <p className="text-[11px] font-bold uppercase tracking-wider text-muted-foreground">
                    Customer Response
                  </p>
                  <p className="mt-1 font-medium text-foreground">{a.intervention!.response}</p>
                </div>
              </div>

              <p className="mt-3 text-xs text-muted-foreground">{a.intervention!.interpretation}</p>

              <div className="mt-3 flex justify-end">
                <Link
                  to="/transactions/$id"
                  params={{ id: a.id }}
                  className="text-xs font-semibold text-secondary hover:underline"
                >
                  View Full Assessment →
                </Link>
              </div>
            </div>
          ))}
        </div>
      )}
    </AppShell>
  );
}
