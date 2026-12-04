import { n as __toESM } from "../_runtime.mjs";
import { a as formatAmount, i as fetchAssessmentsList, s as mapBackendAssessmentToFrontend, t as assessments } from "./api-client-e-7zpSsi.mjs";
import { n as require_jsx_runtime, r as require_react } from "../_libs/react+tanstack__react-query.mjs";
import { g as Link } from "../_libs/@tanstack/react-router+[...].mjs";
import { n as RiskBadge, t as AppShell } from "./RiskBadge-Db2libtL.mjs";
//#region node_modules/.nitro/vite/services/ssr/assets/history-CzaJvbz9.js
var import_react = /* @__PURE__ */ __toESM(require_react());
var import_jsx_runtime = require_jsx_runtime();
function HistoryPage() {
	const [past, setPast] = (0, import_react.useState)([]);
	const [loading, setLoading] = (0, import_react.useState)(true);
	(0, import_react.useEffect)(() => {
		async function load() {
			try {
				const data = await fetchAssessmentsList();
				if (data && data.assessments && data.assessments.length > 0) {
					const filtered = data.assessments.map(mapBackendAssessmentToFrontend).filter((a) => a.outcome || a.status === "On hold" || a.status === "Proceeded");
					setPast(filtered.length > 0 ? filtered : assessments.filter((a) => a.outcome));
				} else setPast(assessments.filter((a) => a.outcome));
			} catch {
				setPast(assessments.filter((a) => a.outcome));
			} finally {
				setLoading(false);
			}
		}
		load();
	}, []);
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(AppShell, {
		title: "Assessment History",
		subtitle: "Completed payment assessments and ground-truth operational outcomes",
		children: loading ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "p-8 text-center text-xs text-muted-foreground",
			children: "Loading assessment history..."
		}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "rounded border border-border bg-card overflow-x-auto",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("table", {
				className: "w-full text-left text-xs",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("thead", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tr", {
					className: "border-b border-border bg-slate-50 text-[11px] font-bold uppercase tracking-wider text-muted-foreground",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
							className: "px-5 py-3 font-semibold",
							children: "Transaction"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
							className: "px-5 py-3 font-semibold",
							children: "Amount"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
							className: "px-5 py-3 font-semibold",
							children: "Initial → Updated Risk"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
							className: "px-5 py-3 font-semibold",
							children: "Final Recommendation"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
							className: "px-5 py-3 font-semibold",
							children: "Logged Outcome"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
							className: "px-5 py-3 text-right font-semibold",
							children: "Details"
						})
					]
				}) }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("tbody", {
					className: "divide-y divide-border bg-white",
					children: past.map((a) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tr", {
						className: "hover:bg-slate-50 transition-colors",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("td", {
								className: "px-5 py-3",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
									className: "font-semibold text-foreground",
									children: a.customer
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
									className: "text-[11px] font-mono text-muted-foreground",
									children: a.id
								})]
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
								className: "px-5 py-3 font-mono font-medium text-foreground",
								children: formatAmount(a.amount)
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
								className: "px-5 py-3",
								children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex items-center gap-2",
									children: [
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)(RiskBadge, {
											score: a.initialScore,
											children: a.initialScore
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
											className: "text-slate-400",
											children: "→"
										}),
										/* @__PURE__ */ (0, import_jsx_runtime.jsx)(RiskBadge, {
											score: a.updatedScore ?? a.initialScore,
											children: a.updatedScore ?? a.initialScore
										})
									]
								})
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
								className: "px-5 py-3 font-semibold text-foreground",
								children: a.recommendation
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
								className: "px-5 py-3 text-slate-700 font-medium",
								children: a.outcome || (a.status === "On hold" ? "Payment stopped" : "Payment released")
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
								className: "px-5 py-3 text-right",
								children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Link, {
									to: "/transactions/$id",
									params: { id: a.id },
									className: "text-xs font-semibold text-secondary hover:underline",
									children: "View →"
								})
							})
						]
					}, a.id))
				})]
			})
		})
	});
}
//#endregion
export { HistoryPage as component };
