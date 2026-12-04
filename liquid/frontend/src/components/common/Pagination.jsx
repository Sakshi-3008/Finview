import React from 'react';
import { ChevronLeft, ChevronRight } from 'lucide-react';

export default function Pagination({
  currentPage,
  totalPages,
  pageSize,
  totalRecords,
  onPageChange,
  onPageSizeChange,
  pageSizeOptions = [5, 10, 20, 50, 'All']
}) {
  const startRecord = totalRecords === 0 ? 0 : (currentPage - 1) * (pageSize === 'All' ? totalRecords : Number(pageSize)) + 1;
  const endRecord = pageSize === 'All'
    ? totalRecords
    : Math.min(currentPage * Number(pageSize), totalRecords);

  return (
    <div
      style={{
        display: 'flex',
        justify: 'space-between',
        alignItems: 'center',
        flexWrap: 'wrap',
        gap: '12px',
        padding: '12px 16px',
        background: '#f8fafc',
        borderTop: '1px solid #e2e8f0',
        fontSize: '12px',
        color: '#475569'
      }}
    >
      {/* Page Size Selector */}
      <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
        <span>Show</span>
        <select
          value={pageSize}
          onChange={(e) => {
            const val = e.target.value === 'All' ? 'All' : Number(e.target.value);
            onPageSizeChange(val);
          }}
          style={{
            padding: '4px 8px',
            fontSize: '12px',
            borderRadius: '4px',
            border: '1px solid #cbd5e1',
            background: '#ffffff',
            fontWeight: 600,
            cursor: 'pointer'
          }}
        >
          {pageSizeOptions.map((opt) => (
            <option key={opt} value={opt}>
              {opt}
            </option>
          ))}
        </select>
        <span>records per page</span>
      </div>

      {/* Record Counter Readout */}
      <div>
        Showing <b>{startRecord}</b> to <b>{endRecord}</b> of <b>{totalRecords}</b> entries
      </div>

      {/* Page Navigation Buttons */}
      {pageSize !== 'All' && totalPages > 1 && (
        <div style={{ display: 'flex', items: 'center', gap: '4px' }}>
          <button
            className="secondary"
            disabled={currentPage === 1}
            onClick={() => onPageChange(currentPage - 1)}
            style={{ padding: '4px 8px', fontSize: '11px' }}
          >
            <ChevronLeft size={12} /> Prev
          </button>

          {Array.from({ length: totalPages }, (_, i) => i + 1).map((p) => (
            <button
              key={p}
              className={currentPage === p ? '' : 'secondary'}
              onClick={() => onPageChange(p)}
              style={{
                padding: '4px 10px',
                fontSize: '11px',
                fontWeight: currentPage === p ? 'bold' : 'normal'
              }}
            >
              {p}
            </button>
          ))}

          <button
            className="secondary"
            disabled={currentPage === totalPages}
            onClick={() => onPageChange(currentPage + 1)}
            style={{ padding: '4px 8px', fontSize: '11px' }}
          >
            Next <ChevronRight size={12} />
          </button>
        </div>
      )}
    </div>
  );
}
