import React, { useEffect, useState } from 'react';
import { Activity, Shield, Settings } from 'lucide-react';
import { useAuth } from '@/context/AuthContext';
import { finviewApi } from '@/services/finviewApi';

export default function SettingsPage() {
  const { session } = useAuth();
  const [health, setHealth] = useState<any>(null);

  useEffect(() => {
    finviewApi.health().then(setHealth).catch(() => {});
  }, []);

  return (
    <div className="space-y-6">
      <div className="bg-white border border-slate-200 rounded-xl p-6">
        <div className="flex items-center gap-2 text-xs font-semibold text-[#2563EB] uppercase tracking-wider">
          <Settings className="w-4 h-4" />
          Workspace & Infrastructure
        </div>
        <h1 className="text-xl font-bold text-[#0F172A] mt-1">Platform Settings & Health</h1>
        <p className="text-sm text-slate-600 mt-1">
          Active JWT session claims and backing microservice health checks.
        </p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        <div className="bg-white border border-slate-200 rounded-xl p-6 space-y-3">
          <div className="flex items-center gap-2 text-sm font-bold text-[#0F172A]">
            <Shield className="w-4 h-4 text-[#2563EB]" />
            Active Session Identity
          </div>
          <div className="space-y-2 text-xs">
            <Row label="Email" value={session?.email} />
            <Row label="Display Name" value={session?.displayName} />
            <Row label="Role" value={`${session?.roleLabel} (${session?.role})`} />
            <Row label="Bound Institution" value={`${session?.bankName} (${session?.bankId})`} />
            {session?.linkedCustomerId && (
              <Row label="Linked Customer ID" value={session.linkedCustomerId} />
            )}
          </div>
        </div>

        <div className="bg-white border border-slate-200 rounded-xl p-6 space-y-3">
          <div className="flex items-center gap-2 text-sm font-bold text-[#0F172A]">
            <Activity className="w-4 h-4 text-emerald-600" />
            Service & Solver Connectivity
          </div>
          <div className="space-y-2 text-xs">
            <Row label="Platform Status" value={health?.status || 'Checking...'} />
            <Row label="MongoDB Persistence" value={health?.mongodb || 'Checking...'} />
            <Row label="HiGHS LP Microservice" value={health?.highsSolverService || 'Checking...'} />
            <Row label="Last Checked" value={health?.timestamp || '—'} />
          </div>
        </div>
      </div>
    </div>
  );
}

function Row({ label, value }: { label: string; value?: string | null }) {
  return (
    <div className="flex items-center justify-between py-2 border-b border-slate-100 last:border-b-0">
      <span className="text-slate-500">{label}</span>
      <span className="font-mono font-semibold text-slate-900">{value || '—'}</span>
    </div>
  );
}

