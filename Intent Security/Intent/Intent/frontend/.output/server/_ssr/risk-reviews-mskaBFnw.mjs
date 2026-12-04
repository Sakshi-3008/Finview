import { n as __toESM } from "../_runtime.mjs";
import { a as formatAmount, i as fetchAssessmentsList, l as riskLevel, s as mapBackendAssessmentToFrontend, t as assessments } from "./api-client-e-7zpSsi.mjs";
import { n as require_jsx_runtime, r as require_react } from "../_libs/react+tanstack__react-query.mjs";
import { g as Link } from "../_libs/@tanstack/react-router+[...].mjs";
import { n as RiskBadge, t as AppShell } from "./RiskBadge-Db2libtL.mjs";
//#region node_modules/.nitro/vite/services/ssr/assets/risk-reviews-mskaBFnw.js
var import_react = /* @__PURE__ */ __toESM(require_react());
var import_jsx_runtime = require_jsx_runtime();
function RiskReviewsPage() {
	const [queue, setQueue] = (0, import_react.useState)([]);
	const [loading, setLoading] = (0, import_react.useState)(true);
	(0, import_react.useEffect)(() => {
		async function load() {
			try {
				const data = await fetchAssessmentsList();
				if (data && data.assessments && data.assessments.length > 0) {
					const filtered = data.assessments.map(mapBackendAssessmentToFrontend).filter((a) => riskLevel(a.updatedScore ?? a.initialScore) !== "low");
					setQueue(filtered.length > 0 ? filtered : assessments.filter((a) => riskLevel(a.updatedScore ?? a.initialScore) !== "low"));
				} else setQueue(assessments.filter((a) => riskLevel(a.updatedScore ?? a.initialScore) !== "low"));
			} catch {
				setQueue(assessments.filter((a) => riskLevel(a.updatedScore ?? a.initialScore) !== "low"));
			} finally {
				setLoading(false);
			}
		}
		load();
	}, []);
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(AppShell, {
		title: "Risk Reviews Queue",
		subtitle: "Payments requiring verification or analyst operational decision",
		children: loading ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "p-8 text-center text-xs text-muted-foreground",
			children: "Loading risk reviews queue..."
		}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "grid grid-cols-2 gap-4",
			children: queue.map((a) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "rounded border border-border bg-card p-5",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex items-start justify-between",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "text-xs font-bold text-foreground",
							children: a.customer
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
							className: "text-[11px] text-muted-foreground font-mono",
							children: [
								a.id,
								" · ",
								a.time
							]
						})] }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(RiskBadge, { score: a.updatedScore ?? a.initialScore })]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("dl", {
						className: "mt-3 grid grid-cols-2 gap-2 text-xs border-t border-b border-border py-2.5 my-3",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("dt", {
							className: "text-[11px] text-muted-foreground font-medium",
							children: "Amount"
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("dd", {
							className: "font-mono font-bold text-foreground",
							children: formatAmount(a.amount)
						})] }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("dt", {
							className: "text-[11px] text-muted-foreground font-medium",
							children: "Beneficiary"
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("dd", {
							className: "font-medium text-foreground",
							children: a.beneficiary
						})] })]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "text-xs text-muted-foreground",
						children: a.rationale
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						className: "mt-4 flex justify-end",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Link, {
							to: "/transactions/$id",
							params: { id: a.id },
							className: "rounded border border-secondary px-3 py-1 text-xs font-semibold text-secondary hover:bg-secondary hover:text-white transition-colors",
							children: "Open Review"
						})
					})
				]
			}, a.id))
		})
	});
}
//#endregion
export { RiskReviewsPage as component };
