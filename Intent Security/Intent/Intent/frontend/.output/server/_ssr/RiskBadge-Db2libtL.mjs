import { c as riskLabel, l as riskLevel } from "./api-client-e-7zpSsi.mjs";
import { n as require_jsx_runtime } from "../_libs/react+tanstack__react-query.mjs";
import { g as Link, l as useRouterState } from "../_libs/@tanstack/react-router+[...].mjs";
import { t as clsx } from "../_libs/clsx.mjs";
import { t as twMerge } from "../_libs/tailwind-merge.mjs";
//#region node_modules/.nitro/vite/services/ssr/assets/RiskBadge-Db2libtL.js
var import_jsx_runtime = require_jsx_runtime();
function cn(...inputs) {
	return twMerge(clsx(inputs));
}
var nav = [
	{
		to: "/",
		label: "Overview"
	},
	{
		to: "/transactions",
		label: "Transactions"
	},
	{
		to: "/risk-reviews",
		label: "Risk Reviews"
	},
	{
		to: "/interventions",
		label: "Interventions"
	},
	{
		to: "/history",
		label: "History"
	}
];
function AppShell({ title, subtitle, children }) {
	const path = useRouterState({ select: (s) => s.location.pathname });
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "min-h-screen bg-background text-foreground",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("aside", {
			className: "fixed inset-y-0 left-0 flex w-56 flex-col border-r border-sidebar-border bg-sidebar text-sidebar-foreground",
			children: [
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: "flex h-16 items-center px-6 border-b border-sidebar-border",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
						className: "text-sm font-bold tracking-wide uppercase text-white",
						children: "Intent Security"
					})
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("nav", {
					className: "flex flex-col gap-1 px-3 py-4",
					children: nav.map((item) => {
						const active = item.to === "/" ? path === "/" : path.startsWith(item.to);
						return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Link, {
							to: item.to,
							className: cn("flex items-center rounded px-3 py-2 text-xs font-medium transition-colors", active ? "bg-sidebar-accent text-white font-semibold" : "text-slate-300 hover:bg-sidebar-accent/50 hover:text-white"),
							children: item.label
						}, item.to);
					})
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: "mt-auto px-6 py-4 border-t border-sidebar-border text-[11px] text-slate-400",
					children: "Fraud Operations · Enterprise Platform"
				})
			]
		}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "pl-56",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("header", {
				className: "sticky top-0 z-10 flex h-16 items-center justify-between border-b border-border bg-card px-8",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h1", {
					className: "text-base font-bold text-foreground",
					children: title
				}), subtitle && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					className: "text-xs text-muted-foreground",
					children: subtitle
				})] }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex items-center gap-3",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "text-right",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "text-xs font-semibold text-foreground",
							children: "Fraud Ops Analyst"
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "text-[11px] text-muted-foreground",
							children: "Authorized Operations"
						})]
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
						className: "flex size-8 items-center justify-center rounded bg-primary text-xs font-bold text-primary-foreground",
						children: "FO"
					})]
				})]
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("main", {
				className: "mx-auto max-w-[1280px] px-8 py-6",
				children
			})]
		})]
	});
}
var styles = {
	low: "bg-[#E8F5E9] text-[#2E7D5B] border-[#C8E6C9]",
	medium: "bg-[#FFF8E1] text-[#B7791F] border-[#FFE082]",
	high: "bg-[#FFEBEE] text-[#B54747] border-[#FFCDD2]"
};
function RiskBadge({ score, level, children, className }) {
	const resolved = level ?? riskLevel(score ?? 0);
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
		className: cn("inline-flex items-center gap-1.5 rounded border px-2 py-0.5 text-xs font-semibold tabular-nums", styles[resolved], className),
		children: children ?? riskLabel(score ?? 0)
	});
}
function StatusPill({ status }) {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
		className: "inline-flex items-center rounded border border-border bg-muted px-2 py-0.5 text-xs font-medium text-slate-700",
		children: status
	});
}
//#endregion
export { cn as i, RiskBadge as n, StatusPill as r, AppShell as t };
