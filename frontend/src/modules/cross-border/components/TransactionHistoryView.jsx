import React, { useState, useMemo, useEffect } from "react";
import {
  Search,
  Filter,
  RefreshCw,
  Copy,
  Check,
  Calendar,
  ExternalLink,
  ChevronRight,
  ShieldCheck,
  Clock,
  Building,
  Layers,
  ArrowRight,
  Receipt,
  Zap,
  FlaskConical,
  X,
  CheckCircle2,
  XCircle,
} from "lucide-react";
import { Card } from "./common/Card";
import { StatusBadge, RiskBadge } from "./common/Badge";
import { LoadingSpinner, EmptyState } from "./common/LoadingSpinner";
import { Modal } from "./common/Modal";

import { cbFetch as fetch } from "../cbFetch";

const API_BASE_URL = "/api/cross-border";

export function TransactionHistoryView({
  transactions = [],
  loading = false,
  onRefresh,
  onNavigateTab,
}) {
  const [searchTerm, setSearchTerm] = useState("");
  const [statusFilter, setStatusFilter] = useState("ALL");
  const [modeFilter, setModeFilter] = useState("ALL");
  const [copiedId, setCopiedId] = useState(null);
  const [selectedTx, setSelectedTx] = useState(null);
  const [timelineEvents, setTimelineEvents] = useState([]);
  const [loadingTimeline, setLoadingTimeline] = useState(false);
  const [simulating, setSimulating] = useState(false);
  const [simulateMsg, setSimulateMsg] = useState("");

  // Pagination
  const [currentPage, setCurrentPage] = useState(1);
  const pageSize = 8;

  const copyToClipboard = (text) => {
    navigator.clipboard.writeText(text);
    setCopiedId(text);
    setTimeout(() => setCopiedId(null), 2000);
  };

  const formatDate = (dateStr) => {
    if (!dateStr) return "—";
    try {
      const d = new Date(dateStr);
      return d.toLocaleDateString("en-US", {
        month: "short",
        day: "numeric",
        year: "numeric",
        hour: "2-digit",
        minute: "2-digit",
      });
    } catch {
      return String(dateStr);
    }
  };

  const handleSimulateStatus = async (targetStatus) => {
    if (!selectedTx) return;
    const ref = selectedTx.paymentReference || selectedTx.transactionId;
    if (!ref) return;

    try {
      setSimulating(true);
      setSimulateMsg("");
      const res = await fetch(`${API_BASE_URL}/sandbox/simulate`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ paymentReference: ref, targetStatus }),
      });
      if (res.ok) {
        const updated = await res.json();
        setSelectedTx((prev) => ({
          ...prev,
          status: updated.status,
          paymentStatus: updated.status,
          sandboxLabel: updated.sandboxLabel,
        }));
        setSimulateMsg(`Status successfully transitioned to ${updated.status} (Simulated)`);
        if (onRefresh) onRefresh();

        // Refresh timeline events
        const evRes = await fetch(`${API_BASE_URL}/transactions/${ref}/events`);
        if (evRes.ok) {
          const evData = await evRes.json();
          setTimelineEvents(Array.isArray(evData) ? evData : []);
        }
      } else {
        const err = await res.json();
        setSimulateMsg(`Simulation error: ${err.message || res.statusText}`);
      }
    } catch (e) {
      setSimulateMsg(`Network error: ${e.message}`);
    } finally {
      setSimulating(false);
    }
  };

  // Auto-poll while an in-flight transaction modal is open; stops on terminal state
  useEffect(() => {
    if (!selectedTx) return;
    const ref = selectedTx.paymentReference || selectedTx.transactionId;
    const st = (selectedTx.status || selectedTx.paymentStatus || "").toUpperCase();
    if (!st.includes("PROCESS") && !st.includes("PENDING")) {
      return; // Stop polling on terminal states
    }

    const interval = setInterval(async () => {
      try {
        const res = await fetch(`${API_BASE_URL}/transactions/${ref}`);
        if (res.ok) {
          const fresh = await res.json();
          const freshStatus = (fresh.status || fresh.paymentStatus || "").toUpperCase();
          if (freshStatus !== st) {
            setSelectedTx((prev) => ({ ...prev, ...fresh }));
            if (onRefresh) onRefresh();
            const evRes = await fetch(`${API_BASE_URL}/transactions/${ref}/events`);
            if (evRes.ok) {
              const evData = await evRes.json();
              setTimelineEvents(Array.isArray(evData) ? evData : []);
            }
          }
        }
      } catch (err) {
        console.warn("Auto-poll error:", err);
      }
    }, 4000);

    return () => clearInterval(interval);
  }, [selectedTx?.status, selectedTx?.paymentReference, selectedTx?.transactionId, onRefresh]);

  // Fetch status events when modal opens
  useEffect(() => {
    if (!selectedTx) {
      setTimelineEvents([]);
      setSimulateMsg("");
      return;
    }

    const ref = selectedTx.paymentReference || selectedTx.transactionId;
    if (!ref) return;

    let isMounted = true;
    const fetchEvents = async () => {
      setLoadingTimeline(true);
      try {
        const res = await fetch(`${API_BASE_URL}/transactions/${ref}/events`);
        if (res.ok) {
          const data = await res.json();
          if (isMounted) setTimelineEvents(Array.isArray(data) ? data : []);
        }
      } catch (e) {
        console.warn("Could not load timeline events", e);
      } finally {
        if (isMounted) setLoadingTimeline(false);
      }
    };

    fetchEvents();
    return () => { isMounted = false; };
  }, [selectedTx]);

  // Filtered transactions
  const filteredTransactions = useMemo(() => {
    return transactions.filter((tx) => {
      const ref = (tx.paymentReference || tx.transactionId || "").toLowerCase();
      const route = (tx.routeName || tx.route || "").toLowerCase();
      const sBank = (tx.sourceBank || "").toLowerCase();
      const dBank = (tx.destinationBank || "").toLowerCase();
      const notes = (tx.notes || "").toLowerCase();
      const term = searchTerm.toLowerCase();

      const matchSearch =
        !searchTerm.trim() ||
        ref.includes(term) ||
        route.includes(term) ||
        sBank.includes(term) ||
        dBank.includes(term) ||
        notes.includes(term);

      const txStatus = (tx.status || tx.paymentStatus || "").toUpperCase();
      let matchStatus = true;
      if (statusFilter === "PROCESSING") {
        matchStatus = txStatus.includes("PROCESS") || txStatus.includes("PENDING") || txStatus.includes("ACCEPT");
      } else if (statusFilter === "COMPLETED") {
        matchStatus = txStatus.includes("COMPLET") || txStatus.includes("SETTLE") || txStatus.includes("CONFIRM") || txStatus.includes("CREDIT");
      } else if (statusFilter === "FAILED") {
        matchStatus = txStatus.includes("FAIL") || txStatus.includes("BLOCK") || txStatus.includes("REJECT");
      }

      const txMode = (tx.environmentMode || "MOCK_SIMULATION").toUpperCase();
      let matchMode = true;
      if (modeFilter === "EXTERNAL_SANDBOX") {
        matchMode = txMode === "EXTERNAL_SANDBOX";
      } else if (modeFilter === "MOCK_SIMULATION") {
        matchMode = txMode === "MOCK_SIMULATION";
      }

      return matchSearch && matchStatus && matchMode;
    });
  }, [transactions, searchTerm, statusFilter, modeFilter]);

  // Pagination calculation
  const totalPages = Math.max(1, Math.ceil(filteredTransactions.length / pageSize));
  const paginatedTransactions = useMemo(() => {
    const start = (currentPage - 1) * pageSize;
    return filteredTransactions.slice(start, start + pageSize);
  }, [filteredTransactions, currentPage]);

  if (loading && transactions.length === 0) {
    return (
      <div className="view-content">
        <LoadingSpinner text="Loading payment ledger from MongoDB..." center />
      </div>
    );
  }

  return (
    <div className="view-content transaction-history-view">
      <Card
        title="Institutional Wire Ledger & Audit Trail"
        subtitle="Complete immutable payment records stored across MongoDB collections"
        action={
          <div className="card-header-actions">
            <button
              type="button"
              className="btn btn-secondary btn-sm"
              onClick={onRefresh}
              disabled={loading}
            >
              <RefreshCw size={14} className={loading ? "animate-spin" : ""} />
              <span>Refresh</span>
            </button>
          </div>
        }
      >
        {/* Search & Filters Bar */}
        <div className="ledger-controls-bar">
          <div className="ledger-search-box">
            <Search size={16} className="search-icon" />
            <input
              type="text"
              className="ledger-search-input"
              placeholder="Search by Payment Reference (SBX-...), Route, or Bank..."
              value={searchTerm}
              onChange={(e) => {
                setSearchTerm(e.target.value);
                setCurrentPage(1);
              }}
            />
          </div>

          <div className="ledger-filters-group">
            <div className="filter-select-wrapper">
              <label className="filter-label">Status:</label>
              <select
                className="form-select filter-select"
                value={statusFilter}
                onChange={(e) => {
                  setStatusFilter(e.target.value);
                  setCurrentPage(1);
                }}
              >
                <option value="ALL">All Statuses</option>
                <option value="PROCESSING">Processing</option>
                <option value="COMPLETED">Completed</option>
                <option value="FAILED">Failed / Blocked</option>
              </select>
            </div>

            <div className="filter-select-wrapper">
              <label className="filter-label">Mode:</label>
              <select
                className="form-select filter-select"
                value={modeFilter}
                onChange={(e) => {
                  setModeFilter(e.target.value);
                  setCurrentPage(1);
                }}
              >
                <option value="ALL">All Modes</option>
                <option value="EXTERNAL_SANDBOX">External Sandbox (Wise)</option>
                <option value="MOCK_SIMULATION">Mock Simulation</option>
              </select>
            </div>
          </div>
        </div>

        {/* Ledger Table */}
        {filteredTransactions.length === 0 ? (
          <EmptyState
            icon={Receipt}
            title="No matching transactions found"
            description={
              transactions.length === 0
                ? "Initiate and submit an India-to-USA payment to create real records."
                : "No transaction records match your active search and filter criteria."
            }
            action={
              transactions.length === 0 ? (
                <button
                  type="button"
                  className="btn btn-primary btn-sm"
                  onClick={() => onNavigateTab("payments")}
                >
                  <span>Start New Payment</span>
                  <ArrowRight size={14} />
                </button>
              ) : null
            }
          />
        ) : (
          <>
            <div className="table-responsive">
              <table className="enterprise-table ledger-table">
                <thead>
                  <tr>
                    <th>Payment Ref</th>
                    <th>Mode</th>
                    <th>Corridor</th>
                    <th>Principal Amount</th>
                    <th>Estimated Recipient</th>
                    <th>FX Rate</th>
                    <th>Route / Clearing</th>
                    <th>Status</th>
                    <th>Date</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {paginatedTransactions.map((tx) => {
                    const ref = tx.paymentReference || tx.transactionId || "—";
                    const isMock = !tx.environmentMode || tx.environmentMode === "MOCK_SIMULATION";
                    const fromCcy = tx.fromCurrency || tx.sourceCurrency || "INR";
                    const toCcy = tx.toCurrency || tx.destinationCurrency || "USD";
                    const amt = Number(tx.amount || tx.principalAmount || 0);
                    const recAmt = Number(tx.recipientAmount || tx.estimatedRecipientAmount || 0);
                    const fx = Number(tx.fxRate || tx.exchangeRate || 0);

                    return (
                      <tr key={ref} className="ledger-row">
                        <td>
                          <div className="ref-cell-flex">
                            <span className="mono-cell bold">{ref}</span>
                            <button
                              type="button"
                              className="btn-icon-tiny"
                              onClick={(e) => {
                                e.stopPropagation();
                                copyToClipboard(ref);
                              }}
                              title="Copy Payment Reference"
                            >
                              {copiedId === ref ? (
                                <Check size={12} className="text-success" />
                              ) : (
                                <Copy size={12} />
                              )}
                            </button>
                          </div>
                        </td>
                        <td>
                          <span className={`tag-mode-pill ${isMock ? "mode-mock" : "mode-external"}`}>
                            {isMock ? "Mock Demo" : "Wise Sandbox"}
                          </span>
                        </td>
                        <td>
                          <span className="currency-pair-pill">
                            {fromCcy} → {toCcy}
                          </span>
                        </td>
                        <td className="amount-cell">
                          <span className="amount-val">
                            {amt.toLocaleString(undefined, {
                              minimumFractionDigits: 2,
                              maximumFractionDigits: 2,
                            })}{" "}
                            {fromCcy}
                          </span>
                        </td>
                        <td className="amount-cell">
                          <span className="amount-val text-success">
                            ${recAmt.toLocaleString(undefined, {
                              minimumFractionDigits: 2,
                              maximumFractionDigits: 2,
                            })}{" "}
                            {toCcy}
                          </span>
                        </td>
                        <td>
                          <span className="mono-cell">
                            {fx > 0 ? fx.toFixed(2) : "83.10"}
                          </span>
                        </td>
                        <td>
                          <span className="settlement-text">
                            {tx.routeName || tx.route || tx.destinationBank || "Direct Route"}
                          </span>
                        </td>
                        <td>
                          <StatusBadge status={tx.status || tx.paymentStatus} />
                        </td>
                        <td className="date-cell">
                          {formatDate(tx.transactionDate || tx.createdAt)}
                        </td>
                        <td>
                          <button
                            type="button"
                            className="btn btn-secondary btn-xs"
                            onClick={() => setSelectedTx(tx)}
                          >
                            <span>Inspect</span>
                            <ChevronRight size={12} />
                          </button>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>

            {/* Pagination Controls */}
            {totalPages > 1 && (
              <div className="pagination-bar">
                <span className="pagination-info">
                  Showing {(currentPage - 1) * pageSize + 1} to{" "}
                  {Math.min(currentPage * pageSize, filteredTransactions.length)} of{" "}
                  {filteredTransactions.length} records
                </span>
                <div className="pagination-buttons">
                  <button
                    type="button"
                    className="btn btn-secondary btn-sm"
                    disabled={currentPage === 1}
                    onClick={() => setCurrentPage((p) => p - 1)}
                  >
                    Previous
                  </button>
                  <span className="pagination-current-page">
                    Page {currentPage} of {totalPages}
                  </span>
                  <button
                    type="button"
                    className="btn btn-secondary btn-sm"
                    disabled={currentPage === totalPages}
                    onClick={() => setCurrentPage((p) => p + 1)}
                  >
                    Next
                  </button>
                </div>
              </div>
            )}
          </>
        )}
      </Card>

      {/* Transaction Detail Modal */}
      {selectedTx && (
        <Modal
          isOpen={Boolean(selectedTx)}
          onClose={() => setSelectedTx(null)}
          title={`Payment Order: ${selectedTx.paymentReference || selectedTx.transactionId}`}
          subtitle="Verifiable institutional transaction parameters and immutable status history"
          maxWidth="700px"
          footer={
            <div className="modal-footer-actions" style={{ display: "flex", justifyContent: "flex-end", width: "100%", alignItems: "center" }}>
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => setSelectedTx(null)}
              >
                Close
              </button>
            </div>
          }
        >
          <div className="tx-detail-modal-body">
            {/* Mode Banner */}
            <div className="tx-modal-banner">
              <div className="tx-modal-banner-item">
                <span className="modal-label">Environment Mode</span>
                <span className="modal-val bold">
                  {selectedTx.environmentMode || "MOCK_SIMULATION"}
                </span>
              </div>
              <div className="tx-modal-banner-item">
                <span className="modal-label">Provider Name</span>
                <span className="modal-val">
                  {selectedTx.providerName || "Wise Sandbox / Mock Provider"}
                </span>
              </div>
              <div className="tx-modal-banner-item">
                <span className="modal-label">Status</span>
                <StatusBadge status={selectedTx.status || selectedTx.paymentStatus} />
              </div>
            </div>

            {/* Automatic Processing Notice & Collapsed Dev Tools when in PROCESSING state */}
            {(selectedTx.status || selectedTx.paymentStatus || "").toUpperCase().includes("PROCESS") && (
              <div style={{ margin: "16px 0" }}>
                <div
                  style={{
                    padding: "12px 14px",
                    background: "rgba(59, 130, 246, 0.08)",
                    border: "1px solid rgba(59, 130, 246, 0.25)",
                    borderRadius: "8px",
                    display: "flex",
                    alignItems: "center",
                    gap: "10px",
                  }}
                >
                  <LoadingSpinner size={16} text="" />
                  <div>
                    <span style={{ fontSize: "12px", fontWeight: "600", color: "#1e40af" }}>
                      Automatic Settlement Simulation In Progress
                    </span>
                    <p style={{ margin: "2px 0 0", fontSize: "11px", color: "#3b82f6" }}>
                      This transaction is currently in PROCESSING state. The background mock provider advances it to its terminal status automatically.
                    </p>
                  </div>
                </div>

                <details
                  className="developer-tools-accordion"
                  style={{
                    marginTop: "8px",
                    border: "1px dashed #cbd5e1",
                    borderRadius: "6px",
                    padding: "8px 12px",
                    background: "#f8fafc",
                  }}
                >
                  <summary
                    style={{
                      cursor: "pointer",
                      fontSize: "12px",
                      color: "#64748b",
                      fontWeight: 600,
                      display: "flex",
                      alignItems: "center",
                      gap: "6px",
                      userSelect: "none",
                    }}
                  >
                    <FlaskConical size={13} />
                    <span>Developer Simulation Tools (Manual Override)</span>
                  </summary>
                  <div style={{ marginTop: "10px", borderTop: "1px solid #e2e8f0", paddingTop: "8px" }}>
                    <p style={{ fontSize: "11px", color: "#64748b", margin: "0 0 8px" }}>
                      For testing: immediately force advance this transaction to a terminal status in MongoDB.
                    </p>
                    <div style={{ display: "flex", gap: "8px" }}>
                      <button
                        type="button"
                        className="btn btn-success btn-sm"
                        onClick={() => handleSimulateStatus("SANDBOX_COMPLETED")}
                        disabled={simulating}
                      >
                        {simulating ? <LoadingSpinner size={13} text="Advancing..." /> : (
                          <>
                            <CheckCircle2 size={13} />
                            <span>Force Settlement (SANDBOX_COMPLETED)</span>
                          </>
                        )}
                      </button>
                      <button
                        type="button"
                        className="btn btn-danger btn-sm"
                        onClick={() => handleSimulateStatus("SANDBOX_FAILED")}
                        disabled={simulating}
                      >
                        {simulating ? <LoadingSpinner size={13} text="Advancing..." /> : (
                          <>
                            <XCircle size={13} />
                            <span>Force Failure (SANDBOX_FAILED)</span>
                          </>
                        )}
                      </button>
                    </div>
                    {simulateMsg && (
                      <div className="alert alert-info" style={{ marginTop: "8px", padding: "6px 10px", fontSize: "11px" }}>
                        <span>{simulateMsg}</span>
                      </div>
                    )}
                  </div>
                </details>
              </div>
            )}

            {/* Financial Parameters Grid */}
            <div className="detail-section-title">Transfer Parameters</div>
            <div className="tx-modal-grid-2">
              <div className="modal-field-box">
                <span className="modal-field-lbl">Principal Amount</span>
                <span className="modal-field-val">
                  {Number(selectedTx.amount || selectedTx.principalAmount || 0).toLocaleString(undefined, {
                    minimumFractionDigits: 2,
                    maximumFractionDigits: 2,
                  })}{" "}
                  {selectedTx.fromCurrency || selectedTx.sourceCurrency || "INR"}
                </span>
              </div>

              <div className="modal-field-box">
                <span className="modal-field-lbl">Estimated Recipient (USD)</span>
                <span className="modal-field-val text-success">
                  ${Number(selectedTx.recipientAmount || selectedTx.estimatedRecipientAmount || 0).toLocaleString(undefined, {
                    minimumFractionDigits: 2,
                    maximumFractionDigits: 2,
                  })}{" "}
                  USD
                </span>
              </div>

              <div className="modal-field-box">
                <span className="modal-field-lbl">FX Rate</span>
                <span className="modal-field-val">
                  {Number(selectedTx.fxRate || selectedTx.exchangeRate || 83.10).toFixed(2)} INR/USD
                </span>
              </div>

              <div className="modal-field-box">
                <span className="modal-field-lbl">Recorded Total Fees</span>
                <span className="modal-field-val">
                  {Number(selectedTx.effectiveCost || selectedTx.totalFees || selectedTx.transferFee || 0).toFixed(2)} INR
                </span>
              </div>
            </div>

            {/* Banking & Routing Details */}
            <div className="detail-section-title">Sender & Beneficiary Details (US Payout)</div>
            <div className="tx-modal-grid-2">
              <div className="modal-field-box">
                <span className="modal-field-lbl">Sender Legal Name</span>
                <span className="modal-field-val">{selectedTx.senderName || "Acme Corp India Private Limited"}</span>
              </div>

              <div className="modal-field-box">
                <span className="modal-field-lbl">Beneficiary Legal Name</span>
                <span className="modal-field-val bold">{selectedTx.beneficiaryName || selectedTx.recipientName || "TechForward Global LLC"}</span>
              </div>

              <div className="modal-field-box">
                <span className="modal-field-lbl">Sending Bank (India)</span>
                <span className="modal-field-val">{selectedTx.sourceBank || "State Bank of India"}</span>
              </div>

              <div className="modal-field-box">
                <span className="modal-field-lbl">Beneficiary US Bank</span>
                <span className="modal-field-val">{selectedTx.destinationBank || selectedTx.recipientBankName || "JPMorgan Chase Bank, N.A."}</span>
              </div>

              <div className="modal-field-box">
                <span className="modal-field-lbl">Masked Routing Number (ABA / SWIFT)</span>
                <span className="modal-field-val mono-cell">{selectedTx.maskedRoutingNumber || "021*****1"}</span>
              </div>

              <div className="modal-field-box">
                <span className="modal-field-lbl">Masked US Recipient Account</span>
                <span className="modal-field-val mono-cell">{selectedTx.maskedAccountNumber || "****-****-9012"}</span>
              </div>

              <div className="modal-field-box">
                <span className="modal-field-lbl">Payout Mechanism</span>
                <span className="modal-field-val">{selectedTx.payoutMethod || "FEDWIRE (US Federal Reserve)"}</span>
              </div>

              <div className="modal-field-box">
                <span className="modal-field-lbl">Recipient Physical Address</span>
                <span className="modal-field-val" style={{ fontSize: "12px" }}>{selectedTx.recipientAddress || "383 Madison Ave, New York, NY 10017, USA"}</span>
              </div>
            </div>

            {/* Append-only Status Timeline */}
            <div className="detail-section-title">Status Event Timeline (payment_status_events)</div>
            {loadingTimeline ? (
              <LoadingSpinner text="Fetching timeline events..." />
            ) : timelineEvents.length === 0 ? (
              <div className="timeline-item-simple">
                <div className="timeline-dot-small" />
                <div>
                  <span className="bold">{selectedTx.status || selectedTx.paymentStatus}</span>
                  <p className="timeline-notes">{selectedTx.notes || "Order recorded in MongoDB"}</p>
                  <span className="timeline-timestamp">{formatDate(selectedTx.transactionDate || selectedTx.createdAt)}</span>
                </div>
              </div>
            ) : (
              <div className="tx-modal-timeline">
                {timelineEvents.map((evt, idx) => (
                  <div key={evt.eventId || idx} className="timeline-item-simple">
                    <div className="timeline-dot-small" />
                    <div>
                      <div className="timeline-header-row">
                        <span className="bold">{evt.newStatus}</span>
                        <span className="timeline-source-badge">{evt.eventSource}</span>
                      </div>
                      <p className="timeline-notes">{evt.description}</p>
                      <span className="timeline-timestamp">{formatDate(evt.timestamp)}</span>
                    </div>
                  </div>
                ))}
              </div>
            )}

            {/* Demo Indicator */}
            <div style={{ marginTop: "16px", display: "flex", justifyContent: "flex-end" }}>
              <span
                style={{
                  display: "inline-flex",
                  alignItems: "center",
                  gap: "5px",
                  padding: "4px 10px",
                  background: "#fef9c3",
                  border: "1px solid #fbbf24",
                  borderRadius: "6px",
                  fontSize: "11px",
                  fontWeight: 600,
                  color: "#92400e",
                }}
                title="DEMO MODE: Simulated transaction record."
              >
                <FlaskConical size={12} />
                DEMO MODE — No real funds transferred
              </span>
            </div>
          </div>
        </Modal>
      )}
    </div>
  );
}
