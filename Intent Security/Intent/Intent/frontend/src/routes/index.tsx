import React, { useState, useEffect } from "react";
import { createFileRoute, Link } from "@tanstack/react-router";
import { AppShell } from "@/components/AppShell";
import { RiskBadge } from "@/components/RiskBadge";
import { DataTable, type TableAssessmentItem } from "@/components/DataTable";
import { assessments as initialMockAssessments, summary as mockSummary } from "@/lib/intent-data";
import { evaluateIntent, fetchAssessmentsList } from "@/lib/api-client";

export const Route = createFileRoute("/")({
  head: () => ({
    meta: [
      { title: "Dashboard | Intent Security" },
      {
        name: "description",
        content: "Monitor authenticated payments and review transactions at risk of APP fraud.",
      },
    ],
  }),
  component: Dashboard,
});

function Dashboard() {
  const [items, setItems] = useState<TableAssessmentItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [showEvalModal, setShowEvalModal] = useState(false);

  // Form state for evaluating new payment
  const [evalForm, setEvalForm] = useState({
    transactionId: `TXN-${Math.floor(100000 + Math.random() * 900000)}`,
    customerId: "CUST-501",
    amount: 15000,
    beneficiaryId: "BEN-9001",
    confirmationTimeSeconds: 45,
    authorityImpersonation: false,
    safeAccount: false,
    externalInstruction: false,
    investmentPromise: false,
  });
  const [submitting, setSubmitting] = useState(false);

  const loadData = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await fetchAssessmentsList();
      if (data && data.assessments && data.assessments.length > 0) {
        const mapped: TableAssessmentItem[] = data.assessments.map((a: any) => {
          const score = a.updatedRisk ?? a.initialRisk ?? a.intentRiskScore ?? 0;
          let status = "Proceeded";
          if (a.recommendation === "HOLD") status = "On hold";
          else if (a.recommendation === "VERIFY" || a.assessmentStatus === "NEEDS_VERIFICATION") status = "Awaiting verification";
          else if (a.recommendation === "HUMAN_REVIEW") status = "Human review";

          return {
            id: a.assessmentId || a.transactionId,
            customer: a.customerId || "Customer",
            amount: a.amount ?? a.derivedFeatures?.amount ?? 15000,
            beneficiary: a.beneficiaryId || "Beneficiary",
            score,
            status,
            recommendation: a.recommendation,
          };
        });
        setItems(mapped);
      } else {
        useFallback();
      }
    } catch (e: any) {
      useFallback();
    } finally {
      setLoading(false);
    }
  };

  const useFallback = () => {
    const mapped: TableAssessmentItem[] = initialMockAssessments.map((a) => ({
      id: a.id,
      customer: a.customer,
      amount: a.amount,
      beneficiary: a.beneficiary,
      score: a.updatedScore ?? a.initialScore,
      status: a.status,
      recommendation: a.recommendation,
    }));
    setItems(mapped);
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleEvaluateSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      const res = await evaluateIntent({
        transactionId: evalForm.transactionId,
        customerId: evalForm.customerId,
        beneficiaryId: evalForm.beneficiaryId,
        amount: Number(evalForm.amount),
        currency: "GBP",
        availableBalance: 25000,
        timestamp: new Date().toISOString(),
        behaviour: {
          confirmationTimeSeconds: Number(evalForm.confirmationTimeSeconds),
        },
        context: {
          authorityImpersonation: evalForm.authorityImpersonation,
          safeAccount: evalForm.safeAccount,
          externalInstruction: evalForm.externalInstruction,
          investmentPromise: evalForm.investmentPromise,
        },
      });

      setShowEvalModal(false);
      await loadData();
    } catch (err: any) {
      alert(`Error evaluating transaction: ${err.message}`);
    } finally {
      setSubmitting(false);
    }
  };

  // Summary Metrics
  const totalAnalyzed = items.length;
  const lowCount = items.filter((i) => i.score < 35).length;
  const verifyCount = items.filter((i) => i.score >= 35 && i.score < 70).length;
  const highCount = items.filter((i) => i.score >= 70).length;

  return (
    <AppShell title="Intent Assessment Overview" subtitle="Real-time monitoring across authenticated payments">
      {/* Action Header */}
      <div className="mb-6 flex items-center justify-between">
        <h2 className="text-sm font-bold text-foreground">Operational Metrics</h2>
        <button
          onClick={() => setShowEvalModal(true)}
          className="rounded border border-secondary bg-secondary px-3.5 py-1.5 text-xs font-semibold text-white shadow-sm hover:bg-secondary/90"
        >
          + Evaluate Payment
        </button>
      </div>

      {/* Summary Cards */}
      <div className="grid grid-cols-4 gap-4 mb-6">
        <div className="rounded border border-border bg-card p-4">
          <p className="text-[11px] font-bold uppercase tracking-wider text-muted-foreground">
            Transactions Analyzed
          </p>
          <p className="mt-2 text-2xl font-bold tracking-tight text-foreground tabular-nums">
            {totalAnalyzed}
          </p>
          <p className="mt-1 text-[11px] text-muted-foreground">Active Operational Monitoring</p>
        </div>
        <div className="rounded border border-border bg-card p-4">
          <p className="text-[11px] font-bold uppercase tracking-wider text-muted-foreground">
            Low Intent Risk
          </p>
          <p className="mt-2 text-2xl font-bold tracking-tight text-[#2E7D5B] tabular-nums">
            {lowCount}
          </p>
          <p className="mt-1 text-[11px] text-muted-foreground">Released Automatically</p>
        </div>
        <div className="rounded border border-border bg-card p-4">
          <p className="text-[11px] font-bold uppercase tracking-wider text-muted-foreground">
            Needs Verification
          </p>
          <p className="mt-2 text-2xl font-bold tracking-tight text-[#B7791F] tabular-nums">
            {verifyCount}
          </p>
          <p className="mt-1 text-[11px] text-muted-foreground">Contextual Intervention Triggered</p>
        </div>
        <div className="rounded border border-border bg-card p-4">
          <p className="text-[11px] font-bold uppercase tracking-wider text-muted-foreground">
            High Risk Escalation
          </p>
          <p className="mt-2 text-2xl font-bold tracking-tight text-[#B54747] tabular-nums">
            {highCount}
          </p>
          <p className="mt-1 text-[11px] text-muted-foreground">Held for Operations Review</p>
        </div>
      </div>

      {/* Main Table Panel */}
      <section className="rounded border border-border bg-card">
        <div className="border-b border-border px-5 py-3">
          <h2 className="text-xs font-bold uppercase tracking-wider text-muted-foreground">
            Recent Payment Intent Assessments
          </h2>
        </div>
        <DataTable items={items} loading={loading} error={error} onRefresh={loadData} />
      </section>

      {/* Evaluate Transaction Modal */}
      {showEvalModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-xs">
          <div className="w-full max-w-lg rounded border border-border bg-card p-6 shadow-lg">
            <h2 className="text-sm font-bold text-foreground">Evaluate Payment Intent Risk</h2>
            <p className="mt-1 text-xs text-muted-foreground">
              Submit authenticated transaction details to analyze manipulation indicators.
            </p>

            <form onSubmit={handleEvaluateSubmit} className="mt-4 space-y-3 text-xs">
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="font-semibold text-foreground">Transaction ID</label>
                  <input
                    type="text"
                    required
                    value={evalForm.transactionId}
                    onChange={(e) => setEvalForm({ ...evalForm, transactionId: e.target.value })}
                    className="mt-1 w-full rounded border border-border px-2.5 py-1.5"
                  />
                </div>
                <div>
                  <label className="font-semibold text-foreground">Customer ID</label>
                  <input
                    type="text"
                    required
                    value={evalForm.customerId}
                    onChange={(e) => setEvalForm({ ...evalForm, customerId: e.target.value })}
                    className="mt-1 w-full rounded border border-border px-2.5 py-1.5"
                  />
                </div>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="font-semibold text-foreground">Amount (£)</label>
                  <input
                    type="number"
                    required
                    value={evalForm.amount}
                    onChange={(e) => setEvalForm({ ...evalForm, amount: Number(e.target.value) })}
                    className="mt-1 w-full rounded border border-border px-2.5 py-1.5"
                  />
                </div>
                <div>
                  <label className="font-semibold text-foreground">Beneficiary ID</label>
                  <input
                    type="text"
                    required
                    value={evalForm.beneficiaryId}
                    onChange={(e) => setEvalForm({ ...evalForm, beneficiaryId: e.target.value })}
                    className="mt-1 w-full rounded border border-border px-2.5 py-1.5"
                  />
                </div>
              </div>

              <div className="pt-2 border-t border-border">
                <p className="font-bold text-foreground mb-2">Contextual Indicators</p>
                <div className="grid grid-cols-2 gap-2">
                  <label className="flex items-center gap-2">
                    <input
                      type="checkbox"
                      checked={evalForm.authorityImpersonation}
                      onChange={(e) => setEvalForm({ ...evalForm, authorityImpersonation: e.target.checked })}
                    />
                    <span>Authority Impersonation</span>
                  </label>
                  <label className="flex items-center gap-2">
                    <input
                      type="checkbox"
                      checked={evalForm.safeAccount}
                      onChange={(e) => setEvalForm({ ...evalForm, safeAccount: e.target.checked })}
                    />
                    <span>Safe Account Story</span>
                  </label>
                  <label className="flex items-center gap-2">
                    <input
                      type="checkbox"
                      checked={evalForm.externalInstruction}
                      onChange={(e) => setEvalForm({ ...evalForm, externalInstruction: e.target.checked })}
                    />
                    <span>External Guidance</span>
                  </label>
                  <label className="flex items-center gap-2">
                    <input
                      type="checkbox"
                      checked={evalForm.investmentPromise}
                      onChange={(e) => setEvalForm({ ...evalForm, investmentPromise: e.target.checked })}
                    />
                    <span>Investment Promise</span>
                  </label>
                </div>
              </div>

              <div className="mt-5 flex items-center justify-end gap-2 pt-3 border-t border-border">
                <button
                  type="button"
                  onClick={() => setShowEvalModal(false)}
                  className="rounded border border-border px-3 py-1.5 font-medium hover:bg-slate-100"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={submitting}
                  className="rounded bg-primary px-4 py-1.5 font-semibold text-white hover:bg-primary/90 disabled:opacity-50"
                >
                  {submitting ? "Evaluating..." : "Run Risk Evaluation"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </AppShell>
  );
}
