import React, { useState, useEffect } from "react";
import { createFileRoute } from "@tanstack/react-router";
import { AppShell } from "@/components/AppShell";
import { DataTable, type TableAssessmentItem } from "@/components/DataTable";
import { assessments as mockAssessments } from "@/lib/intent-data";
import { fetchAssessmentsList } from "@/lib/api-client";

export const Route = createFileRoute("/transactions/")({
  head: () => ({
    meta: [
      { title: "Transactions | Intent Security" },
      { name: "description", content: "All authenticated payments scored for intent risk." },
    ],
  }),
  component: TransactionsPage,
});

function TransactionsPage() {
  const [items, setItems] = useState<TableAssessmentItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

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
    const mapped: TableAssessmentItem[] = mockAssessments.map((a) => ({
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

  return (
    <AppShell title="Transactions Registry" subtitle="Comprehensive record of authenticated payment assessments">
      <div className="rounded border border-border bg-card">
        <div className="border-b border-border px-5 py-3">
          <h2 className="text-xs font-bold uppercase tracking-wider text-muted-foreground">
            Authenticated Transactions
          </h2>
        </div>
        <DataTable items={items} loading={loading} error={error} onRefresh={loadData} />
      </div>
    </AppShell>
  );
}
