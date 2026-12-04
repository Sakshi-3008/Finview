import { n as __toESM } from "../_runtime.mjs";
import { i as fetchAssessmentsList, s as mapBackendAssessmentToFrontend, t as assessments } from "./api-client-e-7zpSsi.mjs";
import { n as require_jsx_runtime, r as require_react } from "../_libs/react+tanstack__react-query.mjs";
import { g as Link } from "../_libs/@tanstack/react-router+[...].mjs";
import { n as RiskBadge, t as AppShell } from "./RiskBadge-Db2libtL.mjs";
//#region node_modules/.nitro/vite/services/ssr/assets/interventions-7qAgbtzX.js
var import_react = /* @__PURE__ */ __toESM(require_react());
var import_jsx_runtime = require_jsx_runtime();
function InterventionsPage() {
	const [items, setItems] = (0, import_react.useState)([]);
	const [loading, setLoading] = (0, import_react.useState)(true);
	(0, import_react.useEffect)(() => {
		async function load() {
			try {
				const data = await fetchAssessmentsList();
				if (data && data.assessments && data.assessments.length > 0) {
					const withIntervention = data.assessments.map(mapBackendAssessmentToFrontend).filter((a) => a.intervention);
					setItems(withIntervention.length > 0 ? withIntervention : assessments.filter((a) => a.intervention));
				} else setItems(assessments.filter((a) => a.intervention));
			} catch {
				setItems(assessments.filter((a) => a.intervention));
			} finally {
				setLoading(false);
			}
		}
		load();
	}, []);
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(AppShell, {
		title: "Targeted Interventions",
		subtitle: "Contextual verification questions executed during uncertain intent risk",
		children: loading ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "p-8 text-center text-xs text-muted-foreground",
			children: "Loading active interventions..."
		}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "space-y-4",
			children: items.map((a) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "rounded border border-border bg-card p-5",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex items-start justify-between",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
							className: "text-xs font-bold text-foreground",
							children: [
								a.customer,
								" ",
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
									className: "font-normal font-mono text-muted-foreground",
									children: ["· ", a.id]
								})
							]
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "mt-0.5 text-[11px] text-muted-foreground",
							children: a.time
						})] }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex items-center gap-2 text-xs",
							children: [
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
									className: "text-muted-foreground",
									children: "Initial:"
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)(RiskBadge, {
									score: a.initialScore,
									children: a.initialScore
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
									className: "text-slate-400",
									children: "→"
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
									className: "text-muted-foreground",
									children: "Updated:"
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)(RiskBadge, {
									score: a.updatedScore ?? a.initialScore,
									children: a.updatedScore ?? a.initialScore
								})
							]
						})]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "mt-4 grid grid-cols-2 gap-3 text-xs",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "rounded border border-border bg-slate-50 p-3",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "text-[11px] font-bold uppercase tracking-wider text-muted-foreground",
								children: "Question Presented"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "mt-1 font-medium text-foreground",
								children: a.intervention.question
							})]
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "rounded border border-border bg-slate-50 p-3",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "text-[11px] font-bold uppercase tracking-wider text-muted-foreground",
								children: "Customer Response"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "mt-1 font-medium text-foreground",
								children: a.intervention.response
							})]
						})]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "mt-3 text-xs text-muted-foreground",
						children: a.intervention.interpretation
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						className: "mt-3 flex justify-end",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Link, {
							to: "/transactions/$id",
							params: { id: a.id },
							className: "text-xs font-semibold text-secondary hover:underline",
							children: "View Full Assessment →"
						})
					})
				]
			}, a.id))
		})
	});
}
//#endregion
export { InterventionsPage as component };
