import React, { useEffect, useState } from 'react';
import { Link, NavLink, Navigate, Route, Routes, useParams } from 'react-router-dom';
import { cn } from '@/lib/utils';
import { RiskBadge } from './RiskBadge';
import { DataTable, type TableAssessmentItem } from './DataTable';
import {
  formatAmount,
  mapBackendAssessmentToFrontend,
  riskLabel,
  riskLevel,
  type Assessment,
  type Evidence,
} from './intent-data';
import {
  evaluateIntent,
  fetchAssessmentById,
  fetchAssessmentsList,
  submitInterventionResponse,
  submitOutcome,
} from './api-client';
import { useAuth } from '@/context/AuthContext';

const TABS = [
  { path: 'overview', label: 'Overview' },
  { path: 'transactions', label: 'Transactions' },
  { path: 'risk-reviews', label: 'Risk Reviews' },
  { path: 'interventions', label: 'Interventions' },
  { path: 'history', label: 'History' },
];

export default function IntentModule() {
  return (
    <div className="space-y-4">
      <div className="bg-white border border-slate-200 rounded-xl p-2 flex flex-wrap gap-1.5">
        {TABS.map((t) => (
          <NavLink
            key={t.path}
            to={`/intelligence/intent/${t.path}`}
            className={({ isActive }) =>
              `px-3.5 py-2 rounded-lg text-xs font-semibold transition ${
                isActive
                  ? 'bg-[#16325C] text-white shadow-xs'
                  : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
              }`
            }
          >
            {t.label}
          </NavLink>
        ))}
      </div>

      <Routes>
        <Route index element={<Navigate to="overview" replace />} />
        <Route path="overview" element={<IntentOverviewPage />} />
        <Route path="transactions" element={<IntentTransactionsPage />} />
        <Route path="transactions/:id" element={<IntentDetailPage />} />
        <Route path="risk-reviews" element={<IntentRiskReviewsPage />} />
        <Route path="interventions" element={<IntentInterventionsPage />} />
        <Route path="history" element={<IntentHistoryPage />} />
        <Route path="*" element={<Navigate to="overview" replace />} />
      </Routes>
    </div>
  );
}

function mapTableRow(a: any): TableAssessmentItem {
  const score = a.updatedRisk ?? a.initialRisk ?? a.intentRiskScore ?? 0;
  let status = 'Proceeded';
  if (a.recommendation === 'HOLD') status = 'On hold';
  else if (a.recommendation === 'VERIFY' || a.assessmentStatus === 'NEEDS_VERIFICATION') status = 'Awaiting verification';
  else if (a.recommendation === 'HUMAN_REVIEW') status = 'Human review';

  return {
    id: a.assessmentId || a.transactionId || a.id,
    customer: a.customerId || 'Customer',
    amount: a.amount ?? a.derivedFeatures?.amount ?? 0,
    beneficiary: a.beneficiaryId || 'Beneficiary',
    score,
    status,
    recommendation: a.recommendation,
  };
}

function IntentOverviewPage() {
  const { session } = useAuth();
  const canMutate = session && session.role !== 'AUDITOR';
  const [items, setItems] = useState<TableAssessmentItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [showEvalModal, setShowEvalModal] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [evalForm, setEvalForm] = useState({
    transactionId: `TXN-${Math.floor(100000 + Math.random() * 900000)}`,
    customerId: 'CUST-501',
    amount: 15000,
    beneficiaryId: 'BEN-9001',
    confirmationTimeSeconds: 45,
    authorityImpersonation: false,
    safeAccount: false,
    externalInstruction: false,
    investmentPromise: false,
  });

  const loadData = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await fetchAssessmentsList();
      const list = data?.assessments || [];
      setItems(list.map(mapTableRow));
    } catch (e: any) {
      setError(e?.message || 'Failed to load assessments');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleEvaluateSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      await evaluateIntent({
        transactionId: evalForm.transactionId,
        customerId: evalForm.customerId,
        beneficiaryId: evalForm.beneficiaryId,
        amount: Number(evalForm.amount),
        currency: 'GBP',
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
      setError(err?.message || 'Error evaluating payment');
    } finally {
      setSubmitting(false);
    }
  };

  const totalAnalyzed = items.length;
  const lowCount = items.filter((i) => i.score < 35).length;
  const verifyCount = items.filter((i) => i.score >= 35 && i.score < 70).length;
  const highCount = items.filter((i) => i.score >= 70).length;

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h2 className="text-lg font-bold text-[#0F172A]">Intent Assessment Overview</h2>
          <p className="text-xs text-slate-500">
            Real-time APP fraud manipulation detection across authenticated payments
          </p>
        </div>
        {canMutate && (
          <button
            onClick={() => setShowEvalModal(true)}
            className="rounded-lg bg-[#16325C] hover:bg-[#0F2444] px-3.5 py-2 text-xs font-semibold text-white shadow-xs transition"
          >
            + Evaluate Payment
          </button>
        )}
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <div className="rounded-xl border border-slate-200 bg-white p-4">
          <p className="text-[11px] font-bold uppercase tracking-wider text-slate-500">
            Transactions Analyzed
          </p>
          <p className="mt-2 text-2xl font-bold text-[#0F172A] tabular-nums">{totalAnalyzed}</p>
          <p className="mt-1 text-[11px] text-slate-500">Active Operational Monitoring</p>
        </div>
        <div className="rounded-xl border border-slate-200 bg-white p-4">
          <p className="text-[11px] font-bold uppercase tracking-wider text-slate-500">
            Low Intent Risk
          </p>
          <p className="mt-2 text-2xl font-bold text-[#2E7D5B] tabular-nums">{lowCount}</p>
          <p className="mt-1 text-[11px] text-slate-500">Released Automatically</p>
        </div>
        <div className="rounded-xl border border-slate-200 bg-white p-4">
          <p className="text-[11px] font-bold uppercase tracking-wider text-slate-500">
            Needs Verification
          </p>
          <p className="mt-2 text-2xl font-bold text-[#B7791F] tabular-nums">{verifyCount}</p>
          <p className="mt-1 text-[11px] text-slate-500">Contextual Intervention Triggered</p>
        </div>
        <div className="rounded-xl border border-slate-200 bg-white p-4">
          <p className="text-[11px] font-bold uppercase tracking-wider text-slate-500">
            High Risk Escalation
          </p>
          <p className="mt-2 text-2xl font-bold text-[#B54747] tabular-nums">{highCount}</p>
          <p className="mt-1 text-[11px] text-slate-500">Held for Operations Review</p>
        </div>
      </div>

      <section className="rounded-xl border border-slate-200 bg-white overflow-hidden">
        <div className="border-b border-slate-200 px-5 py-3">
          <h3 className="text-xs font-bold uppercase tracking-wider text-slate-500">
            Recent Payment Intent Assessments
          </h3>
        </div>
        <DataTable items={items} loading={loading} error={error} onRefresh={loadData} />
      </section>

      {showEvalModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4">
          <div className="w-full max-w-lg rounded-xl border border-slate-200 bg-white p-6 shadow-xl">
            <h2 className="text-sm font-bold text-slate-900">Evaluate Payment Intent Risk</h2>
            <p className="mt-1 text-xs text-slate-500">
              Submit authenticated transaction details to analyze manipulation indicators.
            </p>
            <form onSubmit={handleEvaluateSubmit} className="mt-4 space-y-3 text-xs">
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="font-semibold text-slate-700">Transaction ID</label>
                  <input
                    type="text"
                    required
                    value={evalForm.transactionId}
                    onChange={(e) => setEvalForm({ ...evalForm, transactionId: e.target.value })}
                    className="mt-1 w-full rounded border border-slate-300 px-2.5 py-1.5"
                  />
                </div>
                <div>
                  <label className="font-semibold text-slate-700">Customer ID</label>
                  <input
                    type="text"
                    required
                    value={evalForm.customerId}
                    onChange={(e) => setEvalForm({ ...evalForm, customerId: e.target.value })}
                    className="mt-1 w-full rounded border border-slate-300 px-2.5 py-1.5"
                  />
                </div>
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="font-semibold text-slate-700">Amount (£)</label>
                  <input
                    type="number"
                    required
                    value={evalForm.amount}
                    onChange={(e) => setEvalForm({ ...evalForm, amount: Number(e.target.value) })}
                    className="mt-1 w-full rounded border border-slate-300 px-2.5 py-1.5"
                  />
                </div>
                <div>
                  <label className="font-semibold text-slate-700">Beneficiary ID</label>
                  <input
                    type="text"
                    required
                    value={evalForm.beneficiaryId}
                    onChange={(e) => setEvalForm({ ...evalForm, beneficiaryId: e.target.value })}
                    className="mt-1 w-full rounded border border-slate-300 px-2.5 py-1.5"
                  />
                </div>
              </div>
              <div className="pt-2 border-t border-slate-200">
                <p className="font-bold text-slate-700 mb-2">Contextual Indicators</p>
                <div className="grid grid-cols-2 gap-2">
                  {[
                    ['authorityImpersonation', 'Authority Impersonation'],
                    ['safeAccount', 'Safe Account Story'],
                    ['externalInstruction', 'External Guidance'],
                    ['investmentPromise', 'Investment Promise'],
                  ].map(([k, label]) => (
                    <label key={k} className="flex items-center gap-2">
                      <input
                        type="checkbox"
                        checked={Boolean((evalForm as any)[k])}
                        onChange={(e) => setEvalForm({ ...evalForm, [k]: e.target.checked })}
                      />
                      <span>{label}</span>
                    </label>
                  ))}
                </div>
              </div>
              <div className="mt-5 flex items-center justify-end gap-2 pt-3 border-t border-slate-200">
                <button
                  type="button"
                  onClick={() => setShowEvalModal(false)}
                  className="rounded border border-slate-200 px-3 py-1.5 font-medium hover:bg-slate-100"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={submitting}
                  className="rounded bg-[#16325C] px-4 py-1.5 font-semibold text-white hover:bg-[#0F2444] disabled:opacity-50"
                >
                  {submitting ? 'Evaluating...' : 'Run Risk Evaluation'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

function IntentTransactionsPage() {
  const [items, setItems] = useState<TableAssessmentItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const loadData = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await fetchAssessmentsList();
      setItems((data?.assessments || []).map(mapTableRow));
    } catch (e: any) {
      setError(e?.message || 'Failed to load transactions');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  return (
    <div className="rounded-xl border border-slate-200 bg-white overflow-hidden">
      <div className="border-b border-slate-200 px-5 py-3">
        <h2 className="text-xs font-bold uppercase tracking-wider text-slate-500">
          Authenticated Transactions Registry
        </h2>
      </div>
      <DataTable items={items} loading={loading} error={error} onRefresh={loadData} />
    </div>
  );
}

function IntentRiskReviewsPage() {
  const [queue, setQueue] = useState<Assessment[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchAssessmentsList()
      .then((data) => {
        const mapped: Assessment[] = (data?.assessments || []).map(mapBackendAssessmentToFrontend);
        setQueue(mapped.filter((a) => riskLevel(a.updatedScore ?? a.initialScore) !== 'low'));
      })
      .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return <div className="p-8 text-center text-xs text-slate-500">Loading risk reviews queue...</div>;
  }

  return (
    <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
      {queue.length === 0 && (
        <div className="col-span-2 bg-white border border-slate-200 rounded-xl p-8 text-center text-xs text-slate-500">
          No high or medium-risk assessments currently awaiting review.
        </div>
      )}
      {queue.map((a) => (
        <div key={a.id} className="rounded-xl border border-slate-200 bg-white p-5">
          <div className="flex items-start justify-between">
            <div>
              <p className="text-xs font-bold text-slate-900">{a.customer}</p>
              <p className="text-[11px] text-slate-500 font-mono">
                {a.id} · {a.time}
              </p>
            </div>
            <RiskBadge score={a.updatedScore ?? a.initialScore} />
          </div>
          <dl className="mt-3 grid grid-cols-2 gap-2 text-xs border-t border-b border-slate-200 py-2.5 my-3">
            <div>
              <dt className="text-[11px] text-slate-500 font-medium">Amount</dt>
              <dd className="font-mono font-bold text-slate-900">{formatAmount(a.amount)}</dd>
            </div>
            <div>
              <dt className="text-[11px] text-slate-500 font-medium">Beneficiary</dt>
              <dd className="font-medium text-slate-900">{a.beneficiary}</dd>
            </div>
          </dl>
          <p className="text-xs text-slate-600">{a.rationale}</p>
          <div className="mt-4 flex justify-end">
            <Link
              to={`/intelligence/intent/transactions/${encodeURIComponent(a.id)}`}
              className="rounded border border-[#2563EB] px-3 py-1 text-xs font-semibold text-[#2563EB] hover:bg-[#2563EB] hover:text-white transition-colors"
            >
              Open Review
            </Link>
          </div>
        </div>
      ))}
    </div>
  );
}

function IntentInterventionsPage() {
  const [items, setItems] = useState<Assessment[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchAssessmentsList()
      .then((data) => {
        const mapped: Assessment[] = (data?.assessments || []).map(mapBackendAssessmentToFrontend);
        setItems(mapped.filter((a) => a.intervention));
      })
      .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return <div className="p-8 text-center text-xs text-slate-500">Loading active interventions...</div>;
  }

  return (
    <div className="space-y-4">
      {items.length === 0 && (
        <div className="bg-white border border-slate-200 rounded-xl p-8 text-center text-xs text-slate-500">
          No contextual verification interventions recorded yet for this bank.
        </div>
      )}
      {items.map((a) => (
        <div key={a.id} className="rounded-xl border border-slate-200 bg-white p-5">
          <div className="flex items-start justify-between">
            <div>
              <p className="text-xs font-bold text-slate-900">
                {a.customer} <span className="font-normal font-mono text-slate-500">· {a.id}</span>
              </p>
              <p className="mt-0.5 text-[11px] text-slate-500">{a.time}</p>
            </div>
            <div className="flex items-center gap-2 text-xs">
              <span className="text-slate-500">Initial:</span>
              <RiskBadge score={a.initialScore}>{a.initialScore}</RiskBadge>
              <span className="text-slate-400">→</span>
              <span className="text-slate-500">Updated:</span>
              <RiskBadge score={a.updatedScore ?? a.initialScore}>
                {a.updatedScore ?? a.initialScore}
              </RiskBadge>
            </div>
          </div>

          <div className="mt-4 grid grid-cols-1 md:grid-cols-2 gap-3 text-xs">
            <div className="rounded border border-slate-200 bg-slate-50 p-3">
              <p className="text-[11px] font-bold uppercase tracking-wider text-slate-500">
                Question Presented
              </p>
              <p className="mt-1 font-medium text-slate-900">{a.intervention!.question}</p>
            </div>
            <div className="rounded border border-slate-200 bg-slate-50 p-3">
              <p className="text-[11px] font-bold uppercase tracking-wider text-slate-500">
                Customer Response
              </p>
              <p className="mt-1 font-medium text-slate-900">{a.intervention!.response}</p>
            </div>
          </div>

          <p className="mt-3 text-xs text-slate-600">{a.intervention!.interpretation}</p>
          <div className="mt-3 flex justify-end">
            <Link
              to={`/intelligence/intent/transactions/${encodeURIComponent(a.id)}`}
              className="text-xs font-semibold text-[#2563EB] hover:underline"
            >
              View Full Assessment →
            </Link>
          </div>
        </div>
      ))}
    </div>
  );
}

function IntentHistoryPage() {
  const [past, setPast] = useState<Assessment[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchAssessmentsList()
      .then((data) => {
        const mapped: Assessment[] = (data?.assessments || []).map(mapBackendAssessmentToFrontend);
        setPast(mapped.filter((a) => a.outcome || a.status === 'On hold' || a.status === 'Proceeded'));
      })
      .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return <div className="p-8 text-center text-xs text-slate-500">Loading assessment history...</div>;
  }

  return (
    <div className="rounded-xl border border-slate-200 bg-white overflow-x-auto">
      <table className="w-full text-left text-xs">
        <thead>
          <tr className="border-b border-slate-200 bg-slate-50 text-[11px] font-bold uppercase tracking-wider text-slate-500">
            <th className="px-5 py-3 font-semibold">Transaction</th>
            <th className="px-5 py-3 font-semibold">Amount</th>
            <th className="px-5 py-3 font-semibold">Initial → Updated Risk</th>
            <th className="px-5 py-3 font-semibold">Final Recommendation</th>
            <th className="px-5 py-3 font-semibold">Logged Outcome</th>
            <th className="px-5 py-3 text-right font-semibold">Details</th>
          </tr>
        </thead>
        <tbody className="divide-y divide-slate-200 bg-white">
          {past.length === 0 && (
            <tr>
              <td colSpan={6} className="px-5 py-8 text-center text-slate-400">
                No completed historical assessments found.
              </td>
            </tr>
          )}
          {past.map((a) => (
            <tr key={a.id} className="hover:bg-slate-50 transition-colors">
              <td className="px-5 py-3">
                <p className="font-semibold text-slate-900">{a.customer}</p>
                <p className="text-[11px] font-mono text-slate-500">{a.id}</p>
              </td>
              <td className="px-5 py-3 font-mono font-medium text-slate-900">
                {formatAmount(a.amount)}
              </td>
              <td className="px-5 py-3">
                <div className="flex items-center gap-2">
                  <RiskBadge score={a.initialScore}>{a.initialScore}</RiskBadge>
                  <span className="text-slate-400">→</span>
                  <RiskBadge score={a.updatedScore ?? a.initialScore}>
                    {a.updatedScore ?? a.initialScore}
                  </RiskBadge>
                </div>
              </td>
              <td className="px-5 py-3 font-semibold text-slate-900">{a.recommendation}</td>
              <td className="px-5 py-3 text-slate-700 font-medium">
                {a.outcome || (a.status === 'On hold' ? 'Payment stopped' : 'Payment released')}
              </td>
              <td className="px-5 py-3 text-right">
                <Link
                  to={`/intelligence/intent/transactions/${encodeURIComponent(a.id)}`}
                  className="text-xs font-semibold text-[#2563EB] hover:underline"
                >
                  View →
                </Link>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

const groupTitles: Record<keyof Assessment['evidence'], string> = {
  transaction: 'Transaction & Sender',
  behaviour: 'Behaviour Indicators',
  beneficiary: 'Beneficiary Intelligence',
  context: 'Manipulation Context',
};

function EvidenceList({ items }: { items: Evidence[] }) {
  return (
    <ul className="space-y-2">
      {items.map((e) => (
        <li key={e.label} className="flex items-start gap-2.5 text-xs">
          <span
            className={cn(
              'mt-1 size-2 shrink-0 rounded-full',
              e.weight === 'high' ? 'bg-[#B54747]' : e.weight === 'medium' ? 'bg-[#B7791F]' : 'bg-[#2E7D5B]',
            )}
          />
          <div>
            <p className="font-semibold text-slate-900">{e.label}</p>
            <p className="text-[11px] text-slate-500">{e.detail}</p>
          </div>
        </li>
      ))}
    </ul>
  );
}

function IntentDetailPage() {
  const { id } = useParams();
  const { session } = useAuth();
  const canMutate = session && session.role !== 'AUDITOR';
  const [assessment, setAssessment] = useState<Assessment | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [submittingResponse, setSubmittingResponse] = useState(false);
  const [outcomeStatus, setOutcomeStatus] = useState<string | null>(null);

  useEffect(() => {
    if (!id) return;
    setLoading(true);
    fetchAssessmentById(id)
      .then((raw) => {
        const mapped = mapBackendAssessmentToFrontend(raw);
        setAssessment(mapped);
        setOutcomeStatus(mapped.outcome || null);
      })
      .catch((err) => setError(err?.message || 'Assessment not found'))
      .finally(() => setLoading(false));
  }, [id]);

  if (loading) {
    return <div className="p-8 text-center text-xs text-slate-500">Loading assessment...</div>;
  }
  if (error || !assessment) {
    return (
      <div className="bg-white border border-red-200 rounded-xl p-6 text-sm text-red-700">
        {error || 'Assessment not found'}
      </div>
    );
  }

  const finalScore = assessment.updatedScore ?? assessment.initialScore;
  const level = riskLevel(finalScore);

  const handleInterventionAnswer = async (answer: 'YES' | 'NO') => {
    if (!assessment.intervention) return;
    setSubmittingResponse(true);
    try {
      const code = assessment.intervention.code || 'GENERAL_SCAM_AWARENESS_CHECK';
      const res = await submitInterventionResponse(assessment.id, {
        interventionCode: code,
        answer,
      });
      setAssessment({
        ...assessment,
        updatedScore: res.updatedRisk,
        status:
          res.recommendation === 'PROCEED'
            ? 'Proceeded'
            : res.recommendation === 'HOLD'
              ? 'On hold'
              : 'Human review',
        recommendation:
          res.recommendation === 'PROCEED'
            ? 'Proceed'
            : res.recommendation === 'HOLD'
              ? 'Hold'
              : 'Human Review',
        rationale: res.riskChangeReasons?.[0] || assessment.rationale,
        intervention: {
          ...assessment.intervention,
          response:
            answer === 'YES'
              ? '"Yes, another person instructed me."'
              : '"No, I initiated this independently."',
          interpretation: `Response received. Intent risk updated to ${res.updatedRisk} (${res.riskLevel}).`,
        },
      });
    } catch (e: any) {
      setError(e?.message || 'Error submitting response');
    } finally {
      setSubmittingResponse(false);
    }
  };

  const handleOutcomeSubmit = async (outcome: string) => {
    try {
      await submitOutcome(assessment.id, outcome);
      setOutcomeStatus(outcome === 'CONFIRMED_SCAM' ? 'Confirmed fraud' : 'Payment released');
    } catch (e: any) {
      setError(e?.message || 'Error logging outcome');
    }
  };

  return (
    <div className="space-y-5">
      <div>
        <Link
          to="/intelligence/intent/transactions"
          className="inline-flex items-center text-xs font-semibold text-[#2563EB] hover:underline"
        >
          ← Back to Transactions
        </Link>
      </div>

      <section className="rounded-xl border border-slate-200 bg-white p-5">
        <div className="grid grid-cols-2 md:grid-cols-5 gap-4">
          {[
            ['Customer', assessment.customer, assessment.customerRef],
            ['Amount', formatAmount(assessment.amount), assessment.channel],
            ['Beneficiary', assessment.beneficiary, assessment.beneficiaryRef],
            ['Timestamp', assessment.time, 'Authenticated Session'],
            ['Transaction ID', assessment.id, 'Faster Payments'],
          ].map(([label, value, note]) => (
            <div key={label}>
              <p className="text-[11px] font-bold uppercase tracking-wider text-slate-500">{label}</p>
              <p className="mt-1 text-xs font-bold text-slate-900">{value}</p>
              <p className="mt-0.5 text-[11px] text-slate-500">{note}</p>
            </div>
          ))}
        </div>
      </section>

      <section className="grid grid-cols-1 lg:grid-cols-3 gap-5">
        <div className="rounded-xl border border-slate-200 bg-white p-5">
          <p className="text-[11px] font-bold uppercase tracking-wider text-slate-500">
            Intent Risk Score
          </p>
          <div className="mt-3 flex items-baseline gap-2">
            <span
              className={cn(
                'text-4xl font-extrabold tabular-nums',
                level === 'high' ? 'text-[#B54747]' : level === 'medium' ? 'text-[#B7791F]' : 'text-[#2E7D5B]',
              )}
            >
              {finalScore}
            </span>
            <span className="text-xs font-medium text-slate-500">/ 100</span>
          </div>
          <div className="mt-3 h-2 w-full overflow-hidden rounded bg-slate-100 border border-slate-200">
            <div
              className={cn(
                'h-full',
                level === 'high' ? 'bg-[#B54747]' : level === 'medium' ? 'bg-[#B7791F]' : 'bg-[#2E7D5B]',
              )}
              style={{ width: `${finalScore}%` }}
            />
          </div>
          <div className="mt-3">
            <RiskBadge score={finalScore}>{riskLabel(finalScore)}</RiskBadge>
          </div>
          <div className="mt-4 pt-3 border-t border-slate-200 text-xs text-slate-600">
            Operational Recommendation:{' '}
            <span className="font-bold text-slate-900">{assessment.recommendation}</span>
          </div>
        </div>

        <div className="lg:col-span-2 rounded-xl border border-slate-200 bg-white p-5">
          <h2 className="text-xs font-bold uppercase tracking-wider text-slate-500 mb-4">
            Observable Risk Evidence
          </h2>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-x-6 gap-y-4">
            {(Object.keys(groupTitles) as (keyof Assessment['evidence'])[]).map((key) => (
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

      {assessment.intervention && (
        <section className="rounded-xl border border-slate-200 bg-white p-5">
          <h2 className="text-xs font-bold uppercase tracking-wider text-slate-500">
            Sequential Evidence Acquisition
          </h2>
          <p className="mt-0.5 text-xs text-slate-500">
            Targeted contextual verification executed to resolve intent uncertainty.
          </p>
          <div className="mt-4 grid grid-cols-1 md:grid-cols-2 gap-4">
            <div className="rounded border border-slate-200 bg-slate-50 p-3.5">
              <p className="text-[11px] font-bold uppercase tracking-wider text-slate-500">
                Question Presented to Customer
              </p>
              <p className="mt-1.5 text-xs font-medium text-slate-900">
                {assessment.intervention.question}
              </p>
            </div>
            <div className="rounded border border-slate-200 bg-slate-50 p-3.5">
              <p className="text-[11px] font-bold uppercase tracking-wider text-slate-500">
                Recorded Response
              </p>
              <p className="mt-1.5 text-xs font-medium text-slate-900">
                {assessment.intervention.response}
              </p>
            </div>
          </div>

          <div className="mt-4 flex flex-wrap items-center justify-between gap-3 pt-3 border-t border-slate-200 text-xs">
            <div className="flex items-center gap-4">
              <div>
                <span className="text-slate-500">Initial Risk: </span>
                <RiskBadge score={assessment.initialScore} />
              </div>
              <span className="text-slate-400">→</span>
              <div>
                <span className="text-slate-500">Updated Risk: </span>
                <RiskBadge score={finalScore} />
              </div>
            </div>

            {canMutate && (
              <div className="flex items-center gap-2">
                <span className="text-[11px] text-slate-500 font-medium">Test Customer Response:</span>
                <button
                  disabled={submittingResponse}
                  onClick={() => handleInterventionAnswer('YES')}
                  className="rounded border border-red-300 bg-red-50 px-2.5 py-1 text-xs font-semibold text-red-700 hover:bg-red-100 disabled:opacity-50"
                >
                  Submit &quot;YES&quot;
                </button>
                <button
                  disabled={submittingResponse}
                  onClick={() => handleInterventionAnswer('NO')}
                  className="rounded border border-green-300 bg-green-50 px-2.5 py-1 text-xs font-semibold text-green-700 hover:bg-green-100 disabled:opacity-50"
                >
                  Submit &quot;NO&quot;
                </button>
              </div>
            )}
          </div>
        </section>
      )}

      <section className="rounded-xl border border-slate-200 bg-white p-5">
        <div className="flex flex-wrap items-start justify-between gap-6">
          <div>
            <p className="text-[11px] font-bold uppercase tracking-wider text-slate-500">
              Final Operational Action
            </p>
            <p className="mt-1 text-xl font-bold tracking-tight text-slate-900">
              {assessment.recommendation}
            </p>
            <p className="mt-1 max-w-2xl text-xs text-slate-600">{assessment.rationale}</p>
          </div>

          {canMutate && (
            <div className="flex flex-col items-end gap-2">
              <div className="flex gap-2">
                <button
                  onClick={() => handleOutcomeSubmit('CONFIRMED_LEGITIMATE')}
                  className="rounded border border-slate-200 bg-white px-3 py-1.5 text-xs font-semibold text-slate-800 hover:bg-slate-50"
                >
                  Release Payment
                </button>
                <button
                  onClick={() => handleOutcomeSubmit('CONFIRMED_SCAM')}
                  className="rounded bg-red-600 px-3 py-1.5 text-xs font-semibold text-white hover:bg-red-700"
                >
                  Confirm Fraud &amp; Stop
                </button>
              </div>
              {outcomeStatus && (
                <span className="text-[11px] font-semibold text-[#2E7D5B]">
                  Status Logged: {outcomeStatus}
                </span>
              )}
            </div>
          )}
        </div>
      </section>
    </div>
  );
}

