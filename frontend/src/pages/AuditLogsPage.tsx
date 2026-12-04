import React, { useEffect, useState } from 'react';
import { FileText } from 'lucide-react';
import { finviewApi } from '@/services/finviewApi';
import type { AuditLogRecord } from '@/types/finview';

export default function AuditLogsPage() {
  const [logs, setLogs] = useState<AuditLogRecord[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    finviewApi
      .getAuditLogs()
      .then((list) => setLogs(list || []))
      .catch((err) => setError(err?.message || 'Failed to load audit logs'))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="space-y-6">
      <div className="bg-white border border-slate-200 rounded-xl p-6">
        <div className="flex items-center gap-2 text-xs font-semibold text-[#2563EB] uppercase tracking-wider">
          <FileText className="w-4 h-4" />
          Immutable Compliance Trail
        </div>
        <h1 className="text-xl font-bold text-[#0F172A] mt-1">Audit Logs</h1>
        <p className="text-sm text-slate-600 mt-1">
          Tenant-isolated security, recommendation decision, and platform governance events.
        </p>
      </div>

      {error && (
        <div className="rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-700">
          {error}
        </div>
      )}

      <div className="bg-white border border-slate-200 rounded-xl overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="bg-slate-50 border-b border-slate-200 text-slate-500 uppercase">
              <tr>
                <th className="py-3 px-4">Timestamp</th>
                <th className="py-3 px-4">Actor</th>
                <th className="py-3 px-4">Role</th>
                <th className="py-3 px-4">Module</th>
                <th className="py-3 px-4">Action</th>
                <th className="py-3 px-4">Summary</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {loading && (
                <tr>
                  <td colSpan={6} className="py-8 text-center text-slate-400">
                    Loading audit logs...
                  </td>
                </tr>
              )}
              {!loading && logs.length === 0 && (
                <tr>
                  <td colSpan={6} className="py-8 text-center text-slate-400">
                    No audit records found.
                  </td>
                </tr>
              )}
              {logs.map((l) => (
                <tr key={l.id} className="hover:bg-slate-50">
                  <td className="py-3 px-4 font-mono text-slate-500 whitespace-nowrap">
                    {l.timestamp ? new Date(l.timestamp).toLocaleString() : '—'}
                  </td>
                  <td className="py-3 px-4 font-medium text-slate-900">{l.actorEmail}</td>
                  <td className="py-3 px-4 text-slate-600">{l.actorRole}</td>
                  <td className="py-3 px-4">
                    <span className="px-2 py-0.5 rounded bg-slate-100 text-slate-700 font-semibold">
                      {l.module}
                    </span>
                  </td>
                  <td className="py-3 px-4 font-mono font-semibold text-[#16325C]">{l.action}</td>
                  <td className="py-3 px-4 text-slate-700">{l.summary}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}

