import { n as __toESM } from "../_runtime.mjs";
import { a as formatAmount } from "./api-client-e-7zpSsi.mjs";
import { n as require_jsx_runtime, r as require_react } from "../_libs/react+tanstack__react-query.mjs";
import { g as Link } from "../_libs/@tanstack/react-router+[...].mjs";
import { n as RiskBadge, r as StatusPill } from "./RiskBadge-Db2libtL.mjs";
//#region node_modules/.nitro/vite/services/ssr/assets/DataTable-pkBhG2Gu.js
var import_react = /* @__PURE__ */ __toESM(require_react());
var import_jsx_runtime = require_jsx_runtime();
function DataTable({ items, loading = false, error = null, onRefresh }) {
	const [searchTerm, setSearchTerm] = (0, import_react.useState)("");
	const [pageSize, setPageSize] = (0, import_react.useState)(10);
	const [currentPage, setCurrentPage] = (0, import_react.useState)(1);
	const [statusFilter, setStatusFilter] = (0, import_react.useState)("ALL");
	const [sortField, setSortField] = (0, import_react.useState)("id");
	const [sortOrder, setSortOrder] = (0, import_react.useState)("desc");
	const filteredItems = (0, import_react.useMemo)(() => {
		return items.filter((item) => {
			const matchesSearch = item.id.toLowerCase().includes(searchTerm.toLowerCase()) || item.customer.toLowerCase().includes(searchTerm.toLowerCase()) || item.beneficiary.toLowerCase().includes(searchTerm.toLowerCase());
			const matchesStatus = statusFilter === "ALL" || item.status.toUpperCase() === statusFilter.toUpperCase() || statusFilter === "HIGH" && item.score >= 70 || statusFilter === "MEDIUM" && item.score >= 35 && item.score < 70 || statusFilter === "LOW" && item.score < 35;
			return matchesSearch && matchesStatus;
		});
	}, [
		items,
		searchTerm,
		statusFilter
	]);
	const sortedItems = (0, import_react.useMemo)(() => {
		return [...filteredItems].sort((a, b) => {
			let valA = a[sortField];
			let valB = b[sortField];
			if (typeof valA === "string") return sortOrder === "asc" ? valA.localeCompare(valB) : valB.localeCompare(valA);
			return sortOrder === "asc" ? valA - valB : valB - valA;
		});
	}, [
		filteredItems,
		sortField,
		sortOrder
	]);
	const totalPages = Math.max(1, Math.ceil(sortedItems.length / pageSize));
	const paginatedItems = (0, import_react.useMemo)(() => {
		const start = (currentPage - 1) * pageSize;
		return sortedItems.slice(start, start + pageSize);
	}, [
		sortedItems,
		currentPage,
		pageSize
	]);
	const handleSort = (field) => {
		if (sortField === field) setSortOrder(sortOrder === "asc" ? "desc" : "asc");
		else {
			setSortField(field);
			setSortOrder("desc");
		}
	};
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "w-full",
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "flex flex-wrap items-center justify-between gap-4 border-b border-border bg-card px-5 py-3",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex items-center gap-3 text-xs",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
							className: "text-muted-foreground font-medium",
							children: "Rows:"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("select", {
							value: pageSize,
							onChange: (e) => {
								setPageSize(Number(e.target.value));
								setCurrentPage(1);
							},
							className: "rounded border border-border bg-white px-2 py-1 font-medium text-foreground focus:outline-none",
							children: [
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
									value: 5,
									children: "5"
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
									value: 10,
									children: "10"
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
									value: 25,
									children: "25"
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
									value: 50,
									children: "50"
								})
							]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
							className: "text-muted-foreground font-medium ml-2",
							children: "Filter:"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("select", {
							value: statusFilter,
							onChange: (e) => {
								setStatusFilter(e.target.value);
								setCurrentPage(1);
							},
							className: "rounded border border-border bg-white px-2 py-1 font-medium text-foreground focus:outline-none",
							children: [
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
									value: "ALL",
									children: "All Payments"
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
									value: "HIGH",
									children: "High Risk (≥ 70)"
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
									value: "MEDIUM",
									children: "Needs Verification (35-69)"
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
									value: "LOW",
									children: "Low Risk (< 35)"
								})
							]
						})
					]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex items-center gap-2",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
						type: "text",
						placeholder: "Search ID, customer, beneficiary...",
						value: searchTerm,
						onChange: (e) => {
							setSearchTerm(e.target.value);
							setCurrentPage(1);
						},
						className: "w-64 rounded border border-border bg-white px-3 py-1 text-xs text-foreground placeholder:text-muted-foreground focus:outline-none focus:ring-1 focus:ring-primary"
					}), onRefresh && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
						onClick: onRefresh,
						className: "rounded border border-border bg-muted px-2.5 py-1 text-xs font-medium hover:bg-slate-200",
						children: "Refresh"
					})]
				})]
			}),
			loading && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "p-8 text-center text-xs text-muted-foreground",
				children: "Loading assessment records..."
			}),
			!loading && error && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "p-6 bg-red-50 text-red-700 text-xs border-b border-red-200 flex items-center justify-between",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", { children: ["Failed to load data: ", error] }), onRefresh && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					onClick: onRefresh,
					className: "underline font-semibold",
					children: "Retry"
				})]
			}),
			!loading && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "overflow-x-auto",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("table", {
					className: "w-full text-left text-xs",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("thead", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tr", {
						className: "border-b border-border bg-slate-50 text-[11px] font-bold uppercase tracking-wider text-muted-foreground",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("th", {
								onClick: () => handleSort("id"),
								className: "cursor-pointer px-5 py-3 hover:bg-slate-100",
								children: ["Transaction ID ", sortField === "id" && (sortOrder === "asc" ? "▲" : "▼")]
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
								className: "px-5 py-3 font-semibold",
								children: "Customer"
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("th", {
								onClick: () => handleSort("amount"),
								className: "cursor-pointer px-5 py-3 hover:bg-slate-100",
								children: ["Amount ", sortField === "amount" && (sortOrder === "asc" ? "▲" : "▼")]
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
								className: "px-5 py-3 font-semibold",
								children: "Beneficiary"
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("th", {
								onClick: () => handleSort("score"),
								className: "cursor-pointer px-5 py-3 hover:bg-slate-100",
								children: ["Intent Risk ", sortField === "score" && (sortOrder === "asc" ? "▲" : "▼")]
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
								className: "px-5 py-3 font-semibold",
								children: "Status"
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
								className: "px-5 py-3 text-right font-semibold",
								children: "Action"
							})
						]
					}) }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("tbody", {
						className: "divide-y divide-border bg-white",
						children: paginatedItems.length === 0 ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("tr", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
							colSpan: 7,
							className: "px-5 py-8 text-center text-muted-foreground",
							children: "No matching transaction assessments found."
						}) }) : paginatedItems.map((item) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tr", {
							className: "hover:bg-slate-50/80 transition-colors",
							children: [
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
									className: "px-5 py-3 font-mono font-medium text-foreground",
									children: item.id
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
									className: "px-5 py-3 font-medium text-foreground",
									children: item.customer
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
									className: "px-5 py-3 font-mono font-medium text-foreground",
									children: formatAmount(item.amount)
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
									className: "px-5 py-3 text-slate-600",
									children: item.beneficiary
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
									className: "px-5 py-3",
									children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(RiskBadge, { score: item.score })
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
									className: "px-5 py-3",
									children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(StatusPill, { status: item.status })
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
									className: "px-5 py-3 text-right",
									children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Link, {
										to: "/transactions/$id",
										params: { id: item.id },
										className: "font-medium text-secondary hover:underline",
										children: "View Details"
									})
								})
							]
						}, item.id))
					})]
				})
			}),
			!loading && sortedItems.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "flex items-center justify-between border-t border-border bg-card px-5 py-3 text-xs",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
					className: "text-muted-foreground",
					children: [
						"Showing ",
						(currentPage - 1) * pageSize + 1,
						" to",
						" ",
						Math.min(currentPage * pageSize, sortedItems.length),
						" of ",
						sortedItems.length,
						" records"
					]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex items-center gap-1",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							disabled: currentPage === 1,
							onClick: () => setCurrentPage((p) => Math.max(1, p - 1)),
							className: "rounded border border-border bg-white px-2.5 py-1 font-medium hover:bg-slate-100 disabled:opacity-40",
							children: "Previous"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
							className: "px-2 font-medium text-foreground",
							children: [
								currentPage,
								" / ",
								totalPages
							]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							disabled: currentPage === totalPages,
							onClick: () => setCurrentPage((p) => Math.min(totalPages, p + 1)),
							className: "rounded border border-border bg-white px-2.5 py-1 font-medium hover:bg-slate-100 disabled:opacity-40",
							children: "Next"
						})
					]
				})]
			})
		]
	});
}
//#endregion
export { DataTable as t };
