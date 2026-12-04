import React from 'react';
import { AlertCircle, X } from 'lucide-react';

export default function ConfirmModal({ title, message, onConfirm, onCancel }) {
  return (
    <div
      style={{
        position: 'fixed',
        top: 0,
        left: 0,
        right: 0,
        bottom: 0,
        background: 'rgba(15, 23, 42, 0.65)',
        backdropFilter: 'blur(2px)',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        zIndex: 99999,
      }}
    >
      <div
        style={{
          background: '#ffffff',
          borderRadius: '8px',
          width: '380px',
          maxWidth: '90%',
          boxShadow: '0 20px 25px -5px rgba(0,0,0,0.1), 0 10px 10px -5px rgba(0,0,0,0.04)',
          overflow: 'hidden',
          border: '1px solid #e2e8f0',
        }}
      >
        <div
          style={{
            padding: '14px 18px',
            background: '#0f172a',
            color: '#ffffff',
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center',
          }}
        >
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px', fontWeight: 600, fontSize: '14px' }}>
            <AlertCircle size={16} color="#f87171" />
            <span>{title || 'Confirm Action'}</span>
          </div>
          <X size={16} style={{ cursor: 'pointer', opacity: 0.8 }} onClick={onCancel} />
        </div>

        <div style={{ padding: '20px', fontSize: '13px', color: '#334155', lineHeight: 1.5 }}>
          {message}
        </div>

        <div
          style={{
            padding: '12px 18px',
            background: '#f8fafc',
            borderTop: '1px solid #e2e8f0',
            display: 'flex',
            justifyContent: 'flex-end',
            gap: '8px',
          }}
        >
          <button className="secondary" onClick={onCancel} style={{ padding: '6px 14px', fontSize: '12px' }}>
            Cancel
          </button>
          <button
            onClick={onConfirm}
            style={{
              padding: '6px 14px',
              fontSize: '12px',
              background: '#991b1b',
              borderColor: '#7f1d1d',
              color: '#ffffff',
            }}
          >
            Confirm Delete
          </button>
        </div>
      </div>
    </div>
  );
}
