import React, { useEffect, useState } from 'react';
import { CheckSquare } from 'lucide-react';
import { finviewApi } from '@/services/finviewApi';
import type { ApprovalRecord } from '@/types/finview';

export default function ApprovalsPage() {
  const [approvals, setApprovals] = useState<ApprovalRecord[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    finviewApi
      .getApprovals()
      .then((list) => setApprovals(list || []))
      .catch((err) => setError(err?.message || 'Failed to load approvals'))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="space-y-6">
      <div className="bg-white border border-slate-200 rounded-xl p-6">
        <div className="flex items-center gap-2 text-xs font-semibold text-[#2563EB] uppercase tracking-wider">
          <CheckSquare className="w-4 h-4" />
          Human-in-the-Loop Ledger
        </div>
        <h1 className="text-xl font-bold text-[#0F172A] mt-1">Approvals Queue & Decisions</h1>
        <p className="text-sm text-slate-600 mt-1">
          Recorded analyst, officer, and manager decisions across FinView recommendations.
        </p>
      </div>

      {error && (
        <div className="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
          {error}
        </div>
      )}

      <div className="bg-white border border-slate-200 rounded-xl overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="bg-slate-50 border-b border-slate-200 text-slate-500 uppercase">
              <tr>
                <th className="py-3 px-4">Key</th>
                <th className="py-3 px-4">Module</th>
                <th className="py-3 px-4">Decision</th>
                <th className="py-3 px-4">Reviewer</th>
                <th className="py-3 px-4">Notes</th>
                <th className="py-3 px-4">Timestamp</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {loading && (
                <tr>
                  <td colSpan={6} className="py-8 text-center text-slate-400">
                    Loading approvals...
                  </td>
                </tr>
              )}
              {!loading && approvals.length === 0 && (
                <tr>
                  <td colSpan={6} className="py-8 text-center text-slate-400">
                    No decisions recorded yet for this bank. Visit Recommendations Center to review items.
                  </td>
                </tr>
              )}
              {approvals.map((a) => (
                <tr key={a.id} className="hover:bg-slate-50">
                  <td className="py-3 px-4 font-mono font-semibold text-slate-900">
                    {a.recommendationKey}
                  </td>
                  <td className="py-3 px-4 text-slate-700">{a.module}</td>
                  <td className="py-3 px-4">
                    <span className="px-2 py-0.5 rounded bg-blue-50 text-[#16325C] font-semibold">
                      {a.decision}
                    </span>
                  </td>
                  <td className="py-3 px-4 text-slate-700">
                    {a.reviewerEmail} ({a.reviewerRole})
                  </td>
                  <td className="py-3 px-4 text-slate-600 max-w-md truncate">{a.notes || '—'}</td>
                  <td className="py-3 px-4 font-mono text-slate-500">
                    {a.decidedAt ? new Date(a.decidedAt).toLocaleString() : '—'}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}

