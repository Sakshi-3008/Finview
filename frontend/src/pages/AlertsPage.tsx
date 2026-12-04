import React, { useEffect, useState } from 'react';
import { Bell, CheckCircle2, AlertTriangle } from 'lucide-react';
import { useAuth } from '@/context/AuthContext';
import { finviewApi } from '@/services/finviewApi';
import type { AlertRecord } from '@/types/finview';

export default function AlertsPage() {
  const { session } = useAuth();
  const [alerts, setAlerts] = useState<AlertRecord[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const canAck = session && !['AUDITOR', 'ADMIN', 'CUSTOMER'].includes(session.role);

  const load = () => {
    setLoading(true);
    finviewApi
      .getAlerts()
      .then((list) => setAlerts(list || []))
      .catch((err) => setError(err?.message || 'Failed to load alerts'))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    load();
  }, []);

  const acknowledge = async (id: string) => {
    try {
      await finviewApi.ackAlert(id);
      load();
    } catch (err: any) {
      setError(err?.message || 'Unable to acknowledge alert');
    }
  };

  return (
    <div className="space-y-6">
      <div className="bg-white border border-slate-200 rounded-xl p-6 flex items-center justify-between">
        <div>
          <div className="flex items-center gap-2 text-xs font-semibold text-[#2563EB] uppercase tracking-wider">
            <Bell className="w-4 h-4" />
            Real-Time Monitoring
          </div>
          <h1 className="text-xl font-bold text-[#0F172A] mt-1">Institutional Alerts</h1>
          <p className="text-sm text-slate-600 mt-1">
            Live module anomaly, reserve breach, and high-risk alerts for {session?.bankName}.
          </p>
        </div>
        <button
          type="button"
          onClick={load}
          className="px-4 py-2 rounded-lg border border-slate-200 bg-white hover:bg-slate-50 text-xs font-semibold"
        >
          Refresh
        </button>
      </div>

      {error && (
        <div className="rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-700">
          {error}
        </div>
      )}

      <div className="space-y-3">
        {loading && (
          <div className="bg-white border border-slate-200 rounded-xl p-8 text-center text-sm text-slate-400">
            Loading alerts...
          </div>
        )}
        {!loading && alerts.length === 0 && (
          <div className="bg-white border border-slate-200 rounded-xl p-8 text-center text-sm text-slate-400">
            No active alerts for this institution.
          </div>
        )}
        {alerts.map((a) => (
          <div
            key={a.id}
            className="bg-white border border-slate-200 rounded-xl p-5 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4"
          >
            <div className="flex items-start gap-3">
              {a.acknowledged ? (
                <CheckCircle2 className="w-5 h-5 text-emerald-600 shrink-0 mt-0.5" />
              ) : (
                <AlertTriangle className="w-5 h-5 text-amber-600 shrink-0 mt-0.5" />
              )}
              <div>
                <div className="flex items-center gap-2">
                  <span className="text-[11px] font-semibold px-2 py-0.5 rounded bg-blue-50 text-[#16325C]">
                    {a.module}
                  </span>
                  <span className="text-[11px] font-semibold px-2 py-0.5 rounded bg-amber-50 text-amber-700">
                    {a.severity}
                  </span>
                  <span className="text-xs text-slate-400 font-mono">
                    {a.createdAt ? new Date(a.createdAt).toLocaleString() : ''}
                  </span>
                </div>
                <div className="text-sm font-bold text-[#0F172A] mt-1">{a.title}</div>
                <div className="text-xs text-slate-600 mt-0.5">{a.message}</div>
                {a.acknowledged && (
                  <div className="text-[11px] text-emerald-700 mt-1">
                    Acknowledged by {a.acknowledgedBy}
                  </div>
                )}
              </div>
            </div>

            {!a.acknowledged && canAck && (
              <button
                type="button"
                onClick={() => acknowledge(a.id)}
                className="px-3.5 py-2 rounded-lg bg-[#16325C] hover:bg-[#0F2444] text-white text-xs font-semibold shrink-0"
              >
                Acknowledge
              </button>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}

