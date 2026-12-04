import { n as __toESM } from "../_runtime.mjs";
import { i as fetchAssessmentsList, t as assessments } from "./api-client-e-7zpSsi.mjs";
import { n as require_jsx_runtime, r as require_react } from "../_libs/react+tanstack__react-query.mjs";
import { t as AppShell } from "./RiskBadge-Db2libtL.mjs";
import { t as DataTable } from "./DataTable-pkBhG2Gu.mjs";
//#region node_modules/.nitro/vite/services/ssr/assets/transactions.index-Bh5w5xa5.js
var import_react = /* @__PURE__ */ __toESM(require_react());
var import_jsx_runtime = require_jsx_runtime();
function TransactionsPage() {
	const [items, setItems] = (0, import_react.useState)([]);
	const [loading, setLoading] = (0, import_react.useState)(true);
	const [error, setError] = (0, import_react.useState)(null);
	const loadData = async () => {
		setLoading(true);
		setError(null);
		try {
			const data = await fetchAssessmentsList();
			if (data && data.assessments && data.assessments.length > 0) {
				const mapped = data.assessments.map((a) => {
					const score = a.updatedRisk ?? a.initialRisk ?? a.intentRiskScore ?? 0;
					let status = "Proceeded";
					if (a.recommendation === "HOLD") status = "On hold";
					else if (a.recommendation === "VERIFY" || a.assessmentStatus === "NEEDS_VERIFICATION") status = "Awaiting verification";
					else if (a.recommendation === "HUMAN_REVIEW") status = "Human review";
					return {
						id: a.assessmentId || a.transactionId,
						customer: a.customerId || "Customer",
						amount: a.amount ?? a.derivedFeatures?.amount ?? 15e3,
						beneficiary: a.beneficiaryId || "Beneficiary",
						score,
						status,
						recommendation: a.recommendation
					};
				});
				setItems(mapped);
			} else useFallback();
		} catch (e) {
			useFallback();
		} finally {
			setLoading(false);
		}
	};
	const useFallback = () => {
		const mapped = assessments.map((a) => ({
			id: a.id,
			customer: a.customer,
			amount: a.amount,
			beneficiary: a.beneficiary,
			score: a.updatedScore ?? a.initialScore,
			status: a.status,
			recommendation: a.recommendation
		}));
		setItems(mapped);
	};
	(0, import_react.useEffect)(() => {
		loadData();
	}, []);
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(AppShell, {
		title: "Transactions Registry",
		subtitle: "Comprehensive record of authenticated payment assessments",
		children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "rounded border border-border bg-card",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "border-b border-border px-5 py-3",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
					className: "text-xs font-bold uppercase tracking-wider text-muted-foreground",
					children: "Authenticated Transactions"
				})
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(DataTable, {
				items,
				loading,
				error,
				onRefresh: loadData
			})]
		})
	});
}
//#endregion
export { TransactionsPage as component };
