import React, { useState, useMemo } from "react";
import { Link } from "@tanstack/react-router";
import { RiskBadge, StatusPill } from "./RiskBadge";
import { formatAmount } from "@/lib/intent-data";

export type TableAssessmentItem = {
  id: string;
  customer: string;
  amount: number;
  beneficiary: string;
  score: number;
  status: string;
  time?: string;
  recommendation?: string;
};

export function DataTable({
  items,
  loading = false,
  error = null,
  onRefresh,
}: {
  items: TableAssessmentItem[];
  loading?: boolean;
  error?: string | null;
  onRefresh?: () => void;
}) {
  const [searchTerm, setSearchTerm] = useState("");
  const [pageSize, setPageSize] = useState(10);
  const [currentPage, setCurrentPage] = useState(1);
  const [statusFilter, setStatusFilter] = useState("ALL");
  const [sortField, setSortField] = useState<"id" | "amount" | "score">("id");
  const [sortOrder, setSortOrder] = useState<"asc" | "desc">("desc");

  // Filtering & Search
  const filteredItems = useMemo(() => {
    return items.filter((item) => {
      const matchesSearch =
        item.id.toLowerCase().includes(searchTerm.toLowerCase()) ||
        item.customer.toLowerCase().includes(searchTerm.toLowerCase()) ||
        item.beneficiary.toLowerCase().includes(searchTerm.toLowerCase());

      const matchesStatus =
        statusFilter === "ALL" ||
        item.status.toUpperCase() === statusFilter.toUpperCase() ||
        (statusFilter === "HIGH" && item.score >= 70) ||
        (statusFilter === "MEDIUM" && item.score >= 35 && item.score < 70) ||
        (statusFilter === "LOW" && item.score < 35);

      return matchesSearch && matchesStatus;
    });
  }, [items, searchTerm, statusFilter]);

  // Sorting
  const sortedItems = useMemo(() => {
    return [...filteredItems].sort((a, b) => {
      let valA = a[sortField];
      let valB = b[sortField];
      if (typeof valA === "string") {
        return sortOrder === "asc"
          ? (valA as string).localeCompare(valB as string)
          : (valB as string).localeCompare(valA as string);
      }
      return sortOrder === "asc"
        ? (valA as number) - (valB as number)
        : (valB as number) - (valA as number);
    });
  }, [filteredItems, sortField, sortOrder]);

  // Pagination
  const totalPages = Math.max(1, Math.ceil(sortedItems.length / pageSize));
  const paginatedItems = useMemo(() => {
    const start = (currentPage - 1) * pageSize;
    return sortedItems.slice(start, start + pageSize);
  }, [sortedItems, currentPage, pageSize]);

  const handleSort = (field: "id" | "amount" | "score") => {
    if (sortField === field) {
      setSortOrder(sortOrder === "asc" ? "desc" : "asc");
    } else {
      setSortField(field);
      setSortOrder("desc");
    }
  };

  return (
    <div className="w-full">
      {/* Table Toolbar */}
      <div className="flex flex-wrap items-center justify-between gap-4 border-b border-border bg-card px-5 py-3">
        <div className="flex items-center gap-3 text-xs">
          <label className="text-muted-foreground font-medium">Rows:</label>
          <select
            value={pageSize}
            onChange={(e) => {
              setPageSize(Number(e.target.value));
              setCurrentPage(1);
            }}
            className="rounded border border-border bg-white px-2 py-1 font-medium text-foreground focus:outline-none"
          >
            <option value={5}>5</option>
            <option value={10}>10</option>
            <option value={25}>25</option>
            <option value={50}>50</option>
          </select>

          <label className="text-muted-foreground font-medium ml-2">Filter:</label>
          <select
            value={statusFilter}
            onChange={(e) => {
              setStatusFilter(e.target.value);
              setCurrentPage(1);
            }}
            className="rounded border border-border bg-white px-2 py-1 font-medium text-foreground focus:outline-none"
          >
            <option value="ALL">All Payments</option>
            <option value="HIGH">High Risk (≥ 70)</option>
            <option value="MEDIUM">Needs Verification (35-69)</option>
            <option value="LOW">Low Risk (&lt; 35)</option>
          </select>
        </div>

        <div className="flex items-center gap-2">
          <input
            type="text"
            placeholder="Search ID, customer, beneficiary..."
            value={searchTerm}
            onChange={(e) => {
              setSearchTerm(e.target.value);
              setCurrentPage(1);
            }}
            className="w-64 rounded border border-border bg-white px-3 py-1 text-xs text-foreground placeholder:text-muted-foreground focus:outline-none focus:ring-1 focus:ring-primary"
          />
          {onRefresh && (
            <button
              onClick={onRefresh}
              className="rounded border border-border bg-muted px-2.5 py-1 text-xs font-medium hover:bg-slate-200"
            >
              Refresh
            </button>
          )}
        </div>
      </div>

      {/* Loading State */}
      {loading && (
        <div className="p-8 text-center text-xs text-muted-foreground">
          Loading assessment records...
        </div>
      )}

      {/* Error State */}
      {!loading && error && (
        <div className="p-6 bg-red-50 text-red-700 text-xs border-b border-red-200 flex items-center justify-between">
          <span>Failed to load data: {error}</span>
          {onRefresh && (
            <button onClick={onRefresh} className="underline font-semibold">
              Retry
            </button>
          )}
        </div>
      )}

      {/* Table Content */}
      {!loading && (
        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead>
              <tr className="border-b border-border bg-slate-50 text-[11px] font-bold uppercase tracking-wider text-muted-foreground">
                <th
                  onClick={() => handleSort("id")}
                  className="cursor-pointer px-5 py-3 hover:bg-slate-100"
                >
                  Transaction ID {sortField === "id" && (sortOrder === "asc" ? "▲" : "▼")}
                </th>
                <th className="px-5 py-3 font-semibold">Customer</th>
                <th
                  onClick={() => handleSort("amount")}
                  className="cursor-pointer px-5 py-3 hover:bg-slate-100"
                >
                  Amount {sortField === "amount" && (sortOrder === "asc" ? "▲" : "▼")}
                </th>
                <th className="px-5 py-3 font-semibold">Beneficiary</th>
                <th
                  onClick={() => handleSort("score")}
                  className="cursor-pointer px-5 py-3 hover:bg-slate-100"
                >
                  Intent Risk {sortField === "score" && (sortOrder === "asc" ? "▲" : "▼")}
                </th>
                <th className="px-5 py-3 font-semibold">Status</th>
                <th className="px-5 py-3 text-right font-semibold">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-border bg-white">
              {paginatedItems.length === 0 ? (
                <tr>
                  <td colSpan={7} className="px-5 py-8 text-center text-muted-foreground">
                    No matching transaction assessments found.
                  </td>
                </tr>
              ) : (
                paginatedItems.map((item) => (
                  <tr key={item.id} className="hover:bg-slate-50/80 transition-colors">
                    <td className="px-5 py-3 font-mono font-medium text-foreground">
                      {item.id}
                    </td>
                    <td className="px-5 py-3 font-medium text-foreground">{item.customer}</td>
                    <td className="px-5 py-3 font-mono font-medium text-foreground">
                      {formatAmount(item.amount)}
                    </td>
                    <td className="px-5 py-3 text-slate-600">{item.beneficiary}</td>
                    <td className="px-5 py-3">
                      <RiskBadge score={item.score} />
                    </td>
                    <td className="px-5 py-3">
                      <StatusPill status={item.status} />
                    </td>
                    <td className="px-5 py-3 text-right">
                      <Link
                        to="/transactions/$id"
                        params={{ id: item.id }}
                        className="font-medium text-secondary hover:underline"
                      >
                        View Details
                      </Link>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      )}

      {/* Pagination Footer */}
      {!loading && sortedItems.length > 0 && (
        <div className="flex items-center justify-between border-t border-border bg-card px-5 py-3 text-xs">
          <span className="text-muted-foreground">
            Showing {(currentPage - 1) * pageSize + 1} to{" "}
            {Math.min(currentPage * pageSize, sortedItems.length)} of {sortedItems.length} records
          </span>
          <div className="flex items-center gap-1">
            <button
              disabled={currentPage === 1}
              onClick={() => setCurrentPage((p) => Math.max(1, p - 1))}
              className="rounded border border-border bg-white px-2.5 py-1 font-medium hover:bg-slate-100 disabled:opacity-40"
            >
              Previous
            </button>
            <span className="px-2 font-medium text-foreground">
              {currentPage} / {totalPages}
            </span>
            <button
              disabled={currentPage === totalPages}
              onClick={() => setCurrentPage((p) => Math.min(totalPages, p + 1))}
              className="rounded border border-border bg-white px-2.5 py-1 font-medium hover:bg-slate-100 disabled:opacity-40"
            >
              Next
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
