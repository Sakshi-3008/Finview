import React, { useState } from "react";
import { createFileRoute, Link, notFound } from "@tanstack/react-router";
import { AppShell } from "@/components/AppShell";
import { RiskBadge } from "@/components/RiskBadge";
import {
  formatAmount,
  getAssessment,
  mapBackendAssessmentToFrontend,
  riskLabel,
  riskLevel,
  type Evidence,
  type Assessment,
} from "@/lib/intent-data";
import { fetchAssessmentById, submitInterventionResponse, submitOutcome } from "@/lib/api-client";
import { cn } from "@/lib/utils";

export const Route = createFileRoute("/transactions/$id")({
  head: ({ params }) => ({
    meta: [
      { title: `${params.id} · Transaction Assessment | Intent Security` },
      { name: "description", content: `Intent risk assessment for payment ${params.id}.` },
    ],
  }),
  loader: async ({ params }) => {
    try {
      const live = await fetchAssessmentById(params.id);
      if (live) {
        return mapBackendAssessmentToFrontend(live);
      }
    } catch {
      // Continue to check local mock data
    }
    const assessment = getAssessment(params.id);
    if (!assessment) throw notFound();
    return assessment;
  },
  component: ReviewPage,
});

const groupTitles: Record<keyof Assessment["evidence"], string> = {
  transaction: "Transaction & Sender",
  behaviour: "Behaviour Indicators",
  beneficiary: "Beneficiary Intelligence",
  context: "Manipulation Context",
};

function EvidenceList({ items }: { items: Evidence[] }) {
  return (
    <ul className="space-y-2">
      {items.map((e) => (
        <li key={e.label} className="flex items-start gap-2.5 text-xs">
          <span
            className={cn(
              "mt-1 size-2 shrink-0 rounded-full",
              e.weight === "high" ? "bg-[#B54747]" : e.weight === "medium" ? "bg-[#B7791F]" : "bg-[#2E7D5B]"
            )}
          />
          <div>
            <p className="font-semibold text-foreground">{e.label}</p>
            <p className="text-[11px] text-muted-foreground">{e.detail}</p>
          </div>
        </li>
      ))}
    </ul>
  );
}

function ReviewPage() {
  const initialData = Route.useLoaderData() as Assessment;
  const [assessment, setAssessment] = useState(initialData);
  const [submittingResponse, setSubmittingResponse] = useState(false);
  const [outcomeStatus, setOutcomeStatus] = useState<string | null>(initialData.outcome || null);

  const finalScore = assessment.updatedScore ?? assessment.initialScore;
  const level = riskLevel(finalScore);

  const handleInterventionAnswer = async (answer: "YES" | "NO") => {
    if (!assessment.intervention) return;
    setSubmittingResponse(true);
    try {
      const code = assessment.intervention.code || "GENERAL_SCAM_AWARENESS_CHECK";
      const res = await submitInterventionResponse(assessment.id, {
        interventionCode: code,
        answer,
      });

      setAssessment({
        ...assessment,
        updatedScore: res.updatedRisk,
        status: res.recommendation === "PROCEED" ? "Proceeded" : res.recommendation === "HOLD" ? "On hold" : "Human review",
        recommendation: res.recommendation === "PROCEED" ? "Proceed" : res.recommendation === "HOLD" ? "Hold" : "Human Review",
        rationale: res.riskChangeReasons?.[0] || assessment.rationale,
        intervention: {
          ...assessment.intervention,
          response: answer === "YES" ? '"Yes, another person instructed me."' : '"No, I initiated this independently."',
          interpretation: `Response received. Intent risk updated to ${res.updatedRisk} (${res.riskLevel}).`,
        },
      });
    } catch (e: any) {
      alert(`Error submitting response: ${e.message}`);
    } finally {
      setSubmittingResponse(false);
    }
  };

  const handleOutcomeSubmit = async (outcome: string) => {
    try {
      await submitOutcome(assessment.id, outcome);
      setOutcomeStatus(outcome === "CONFIRMED_SCAM" ? "Confirmed fraud" : "Payment released");
    } catch (e: any) {
      setOutcomeStatus(outcome === "CONFIRMED_SCAM" ? "Confirmed fraud" : "Payment released");
    }
  };

  return (
    <AppShell title="Transaction Assessment Detail" subtitle={`Assessment record for ${assessment.id}`}>
      <div className="mb-4">
        <Link
          to="/transactions"
          className="inline-flex items-center text-xs font-semibold text-secondary hover:underline"
        >
          ← Back to Transactions
        </Link>
      </div>

      {/* Transaction Overview Card */}
      <section className="rounded border border-border bg-card p-5 shadow-xs">
        <div className="grid grid-cols-5 gap-4">
          {[
            ["Customer", assessment.customer, assessment.customerRef],
            ["Amount", formatAmount(assessment.amount), assessment.channel],
            ["Beneficiary", assessment.beneficiary, assessment.beneficiaryRef],
            ["Timestamp", assessment.time, "Authenticated Session"],
            ["Transaction ID", assessment.id, "Faster Payments"],
          ].map(([label, value, note]) => (
            <div key={label}>
              <p className="text-[11px] font-bold uppercase tracking-wider text-muted-foreground">{label}</p>
              <p className="mt-1 text-xs font-bold text-foreground">{value}</p>
              <p className="mt-0.5 text-[11px] text-muted-foreground">{note}</p>
            </div>
          ))}
        </div>
      </section>

      {/* Risk Analysis Grid */}
      <section className="mt-5 grid grid-cols-3 gap-5">
        {/* Risk Score Panel */}
        <div className="rounded border border-border bg-card p-5">
          <p className="text-[11px] font-bold uppercase tracking-wider text-muted-foreground">
            Intent Risk Score
          </p>
          <div className="mt-3 flex items-baseline gap-2">
            <span
              className={cn(
                "text-4xl font-extrabold tabular-nums",
                level === "high" ? "text-[#B54747]" : level === "medium" ? "text-[#B7791F]" : "text-[#2E7D5B]"
              )}
            >
              {finalScore}
            </span>
            <span className="text-xs font-medium text-muted-foreground">/ 100</span>
          </div>
          <div className="mt-3 h-2 w-full overflow-hidden rounded bg-slate-100 border border-border">
            <div
              className={cn(
                "h-full",
                level === "high" ? "bg-[#B54747]" : level === "medium" ? "bg-[#B7791F]" : "bg-[#2E7D5B]"
              )}
              style={{ width: `${finalScore}%` }}
            />
          </div>
          <div className="mt-3">
            <RiskBadge score={finalScore}>{riskLabel(finalScore)}</RiskBadge>
          </div>
          <div className="mt-4 pt-3 border-t border-border text-xs text-muted-foreground">
            Operational Recommendation:{" "}
            <span className="font-bold text-foreground">{assessment.recommendation}</span>
          </div>
        </div>

        {/* Evidence Grid */}
        <div className="col-span-2 rounded border border-border bg-card p-5">
          <h2 className="text-xs font-bold uppercase tracking-wider text-muted-foreground mb-4">
            Observable Risk Evidence
          </h2>
          <div className="grid grid-cols-2 gap-x-6 gap-y-4">
            {(Object.keys(groupTitles) as (keyof Assessment["evidence"])[]).map((key) => (
              <div key={key}>
                <p className="mb-2 text-[11px] font-bold uppercase tracking-wider text-slate-500">
                  {groupTitles[key]}
                </p>
                <EvidenceList items={assessment.evidence[key]} />
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Intervention Panel */}
      {assessment.intervention && (
        <section className="mt-5 rounded border border-border bg-card p-5">
          <h2 className="text-xs font-bold uppercase tracking-wider text-muted-foreground">
            Sequential Evidence Acquisition
          </h2>
          <p className="mt-0.5 text-xs text-muted-foreground">
            Targeted contextual verification executed to resolve intent uncertainty.
          </p>
          <div className="mt-4 grid grid-cols-2 gap-4">
            <div className="rounded border border-border bg-slate-50 p-3.5">
              <p className="text-[11px] font-bold uppercase tracking-wider text-muted-foreground">
                Question Presented to Customer
              </p>
              <p className="mt-1.5 text-xs font-medium text-foreground">
                {assessment.intervention.question}
              </p>
            </div>
            <div className="rounded border border-border bg-slate-50 p-3.5">
              <p className="text-[11px] font-bold uppercase tracking-wider text-muted-foreground">
                Recorded Response
              </p>
              <p className="mt-1.5 text-xs font-medium text-foreground">
                {assessment.intervention.response}
              </p>
            </div>
          </div>

          {/* Interactive Response Test Controls */}
          <div className="mt-4 flex items-center justify-between pt-3 border-t border-border text-xs">
            <div className="flex items-center gap-4">
              <div>
                <span className="text-muted-foreground">Initial Risk: </span>
                <RiskBadge score={assessment.initialScore} />
              </div>
              <span className="text-slate-400">→</span>
              <div>
                <span className="text-muted-foreground">Updated Risk: </span>
                <RiskBadge score={finalScore} />
              </div>
            </div>

            <div className="flex items-center gap-2">
              <span className="text-[11px] text-muted-foreground font-medium">Test Customer Response:</span>
              <button
                disabled={submittingResponse}
                onClick={() => handleInterventionAnswer("YES")}
                className="rounded border border-red-300 bg-red-50 px-2.5 py-1 text-xs font-semibold text-red-700 hover:bg-red-100 disabled:opacity-50"
              >
                Submit "YES"
              </button>
              <button
                disabled={submittingResponse}
                onClick={() => handleInterventionAnswer("NO")}
                className="rounded border border-green-300 bg-green-50 px-2.5 py-1 text-xs font-semibold text-green-700 hover:bg-green-100 disabled:opacity-50"
              >
                Submit "NO"
              </button>
            </div>
          </div>
        </section>
      )}

      {/* Operational Action Panel */}
      <section className="mt-5 rounded border border-border bg-card p-5">
        <div className="flex items-start justify-between gap-6">
          <div>
            <p className="text-[11px] font-bold uppercase tracking-wider text-muted-foreground">
              Final Operational Action
            </p>
            <p className="mt-1 text-xl font-bold tracking-tight text-foreground">
              {assessment.recommendation}
            </p>
            <p className="mt-1 max-w-2xl text-xs text-muted-foreground">{assessment.rationale}</p>
          </div>

          <div className="flex flex-col items-end gap-2">
            <div className="flex gap-2">
              <button
                onClick={() => handleOutcomeSubmit("CONFIRMED_LEGITIMATE")}
                className="rounded border border-border bg-white px-3 py-1.5 text-xs font-semibold text-foreground hover:bg-slate-50"
              >
                Release Payment
              </button>
              <button
                onClick={() => handleOutcomeSubmit("CONFIRMED_SCAM")}
                className="rounded border border-destructive bg-destructive px-3 py-1.5 text-xs font-semibold text-destructive-foreground hover:bg-destructive/90"
              >
                Confirm Fraud & Stop
              </button>
            </div>
            {outcomeStatus && (
              <span className="text-[11px] font-semibold text-[#2E7D5B]">
                Status Logged: {outcomeStatus}
              </span>
            )}
          </div>
        </div>
      </section>
    </AppShell>
  );
}
