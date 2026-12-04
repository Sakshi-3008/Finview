import React, { useState } from 'react';
import { Download, FileSpreadsheet } from 'lucide-react';
import { useAuth } from '@/context/AuthContext';
import { finviewApi } from '@/services/finviewApi';

export default function ReportsPage() {
  const { session } = useAuth();
  const [downloading, setDownloading] = useState(false);
  const [preview, setPreview] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  const handleDownload = async () => {
    setDownloading(true);
    setError(null);
    try {
      const csv = await finviewApi.exportCsvReport();
      setPreview(csv);
      const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `finview-report-${session?.bankId || 'bank'}.csv`;
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      URL.revokeObjectURL(url);
    } catch (err: any) {
      setError(err?.message || 'Failed to generate CSV report');
    } finally {
      setDownloading(false);
    }
  };

  return (
    <div className="space-y-6">
      <div className="bg-white border border-slate-200 rounded-xl p-6 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <div className="flex items-center gap-2 text-xs font-semibold text-[#2563EB] uppercase tracking-wider">
            <FileSpreadsheet className="w-4 h-4" />
            Institutional Reporting
          </div>
          <h1 className="text-xl font-bold text-[#0F172A] mt-1">
            Regulatory & Executive Reports — {session?.bankName}
          </h1>
          <p className="text-sm text-slate-600 mt-1">
            Export bank-isolated summaries, liquidity reserves, fraud assessments, recommendations,
            and approval decisions as verifiable CSV.
          </p>
        </div>

        <button
          type="button"
          onClick={handleDownload}
          disabled={downloading}
          className="inline-flex items-center gap-2 px-5 py-2.5 rounded-lg bg-[#16325C] hover:bg-[#0F2444] text-white text-xs font-semibold transition shrink-0"
        >
          <Download className="w-4 h-4" />
          {downloading ? 'Generating CSV...' : 'Export Bank CSV Report'}
        </button>
      </div>

      {error && (
        <div className="rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-700">
          {error}
        </div>
      )}

      {preview && (
        <div className="bg-white border border-slate-200 rounded-xl p-5">
          <div className="text-xs font-bold text-slate-700 mb-2">Generated CSV Preview</div>
          <pre className="rounded-lg bg-slate-50 border border-slate-200 p-4 text-xs font-mono overflow-auto max-h-96 text-slate-800">
            {preview}
          </pre>
        </div>
      )}
    </div>
  );
}

