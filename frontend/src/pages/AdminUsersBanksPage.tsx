import React, { useEffect, useState } from 'react';
import { Building2, Plus, Users } from 'lucide-react';
import { finviewApi } from '@/services/finviewApi';
import { FINVIEW_ROLES, type BankRecord } from '@/types/finview';

export default function AdminUsersBanksPage() {
  const [banks, setBanks] = useState<BankRecord[]>([]);
  const [users, setUsers] = useState<any[]>([]);
  const [newBankName, setNewBankName] = useState('');
  const [newBankCode, setNewBankCode] = useState('');
  const [error, setError] = useState<string | null>(null);

  const loadAll = () => {
    Promise.all([finviewApi.getAdminBanks(), finviewApi.getAdminUsers()])
      .then(([b, u]) => {
        setBanks(b || []);
        setUsers(u || []);
        setError(null);
      })
      .catch((err) => setError(err?.message || 'Admin privileges required'));
  };

  useEffect(() => {
    loadAll();
  }, []);

  const handleCreateBank = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!newBankName.trim()) return;
    try {
      await finviewApi.createAdminBank({
        name: newBankName.trim(),
        code: newBankCode.trim() || undefined,
      });
      setNewBankName('');
      setNewBankCode('');
      loadAll();
    } catch (err: any) {
      setError(err?.message || 'Failed to add bank');
    }
  };

  const toggleUserActive = async (u: any) => {
    try {
      await finviewApi.updateAdminUser(u.id, { active: !u.active });
      loadAll();
    } catch (err: any) {
      setError(err?.message || 'Failed to update user');
    }
  };

  const changeUserRole = async (u: any, role: string) => {
    try {
      await finviewApi.updateAdminUser(u.id, { role });
      loadAll();
    } catch (err: any) {
      setError(err?.message || 'Failed to update role');
    }
  };

  return (
    <div className="space-y-6">
      <div className="bg-white border border-slate-200 rounded-xl p-6">
        <h1 className="text-xl font-bold text-[#0F172A]">Users & Institutions Governance</h1>
        <p className="text-sm text-slate-600 mt-1">
          Register banking tenants and manage operator account roles and activation state.
          Bank financial data remains inaccessible to Admin.
        </p>
      </div>

      {error && (
        <div className="rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-700">
          {error}
        </div>
      )}

      {/* Banks Management */}
      <div className="bg-white border border-slate-200 rounded-xl p-6 space-y-4">
        <div className="flex items-center gap-2 text-sm font-bold text-[#0F172A]">
          <Building2 className="w-4 h-4 text-[#2563EB]" />
          Registered Banking Institutions
        </div>

        <form onSubmit={handleCreateBank} className="flex flex-wrap gap-3">
          <input
            type="text"
            required
            placeholder="New Bank Name (e.g. Summit Commercial Bank)"
            value={newBankName}
            onChange={(e) => setNewBankName(e.target.value)}
            className="flex-1 min-w-[220px] rounded-lg border border-slate-300 px-3 py-2 text-xs"
          />
          <input
            type="text"
            placeholder="Code (optional)"
            value={newBankCode}
            onChange={(e) => setNewBankCode(e.target.value)}
            className="w-40 rounded-lg border border-slate-300 px-3 py-2 text-xs"
          />
          <button
            type="submit"
            className="inline-flex items-center gap-1.5 px-4 py-2 rounded-lg bg-[#16325C] hover:bg-[#0F2444] text-white text-xs font-semibold"
          >
            <Plus className="w-3.5 h-3.5" /> Add Bank
          </button>
        </form>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="bg-slate-50 border-b border-slate-200 text-slate-500 uppercase">
              <tr>
                <th className="py-2.5 px-3">ID</th>
                <th className="py-2.5 px-3">Name</th>
                <th className="py-2.5 px-3">Code</th>
                <th className="py-2.5 px-3">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {banks.map((b) => (
                <tr key={b.id}>
                  <td className="py-2.5 px-3 font-mono font-semibold">{b.id}</td>
                  <td className="py-2.5 px-3 text-slate-800">{b.name}</td>
                  <td className="py-2.5 px-3 font-mono">{b.code}</td>
                  <td className="py-2.5 px-3">
                    <span className="px-2 py-0.5 rounded bg-emerald-50 text-emerald-700 font-semibold">
                      {b.status || 'ACTIVE'}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* Users Management */}
      <div className="bg-white border border-slate-200 rounded-xl p-6 space-y-4">
        <div className="flex items-center gap-2 text-sm font-bold text-[#0F172A]">
          <Users className="w-4 h-4 text-[#2563EB]" />
          Operator Directory
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="bg-slate-50 border-b border-slate-200 text-slate-500 uppercase">
              <tr>
                <th className="py-2.5 px-3">Email</th>
                <th className="py-2.5 px-3">Name</th>
                <th className="py-2.5 px-3">Bound Bank</th>
                <th className="py-2.5 px-3">Role</th>
                <th className="py-2.5 px-3">Status</th>
                <th className="py-2.5 px-3 text-right">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {users.map((u) => (
                <tr key={u.id}>
                  <td className="py-2.5 px-3 font-medium text-slate-900">{u.email}</td>
                  <td className="py-2.5 px-3 text-slate-700">{u.displayName}</td>
                  <td className="py-2.5 px-3 font-mono text-slate-600">{u.bankId}</td>
                  <td className="py-2.5 px-3">
                    <select
                      value={u.role}
                      onChange={(e) => changeUserRole(u, e.target.value)}
                      className="rounded border border-slate-300 bg-white px-2 py-1 text-xs"
                    >
                      {FINVIEW_ROLES.map((r) => (
                        <option key={r.key} value={r.key}>
                          {r.label}
                        </option>
                      ))}
                    </select>
                  </td>
                  <td className="py-2.5 px-3">
                    <span
                      className={`px-2 py-0.5 rounded font-semibold ${
                        u.active ? 'bg-emerald-50 text-emerald-700' : 'bg-red-50 text-red-700'
                      }`}
                    >
                      {u.active ? 'ACTIVE' : 'DISABLED'}
                    </span>
                  </td>
                  <td className="py-2.5 px-3 text-right">
                    <button
                      type="button"
                      onClick={() => toggleUserActive(u)}
                      className="px-2.5 py-1 rounded border border-slate-200 hover:bg-slate-50 text-xs font-medium"
                    >
                      {u.active ? 'Disable' : 'Enable'}
                    </button>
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

