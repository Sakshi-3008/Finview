import { n as __toESM } from "../_runtime.mjs";
import { i as fetchAssessmentsList, n as evaluateIntent, t as assessments } from "./api-client-e-7zpSsi.mjs";
import { n as require_jsx_runtime, r as require_react } from "../_libs/react+tanstack__react-query.mjs";
import { t as AppShell } from "./RiskBadge-Db2libtL.mjs";
import { t as DataTable } from "./DataTable-pkBhG2Gu.mjs";
//#region node_modules/.nitro/vite/services/ssr/assets/routes-C6CdRlYL.js
var import_react = /* @__PURE__ */ __toESM(require_react());
var import_jsx_runtime = require_jsx_runtime();
function Dashboard() {
	const [items, setItems] = (0, import_react.useState)([]);
	const [loading, setLoading] = (0, import_react.useState)(true);
	const [error, setError] = (0, import_react.useState)(null);
	const [showEvalModal, setShowEvalModal] = (0, import_react.useState)(false);
	const [evalForm, setEvalForm] = (0, import_react.useState)({
		transactionId: `TXN-${Math.floor(1e5 + Math.random() * 9e5)}`,
		customerId: "CUST-501",
		amount: 15e3,
		beneficiaryId: "BEN-9001",
		confirmationTimeSeconds: 45,
		authorityImpersonation: false,
		safeAccount: false,
		externalInstruction: false,
		investmentPromise: false
	});
	const [submitting, setSubmitting] = (0, import_react.useState)(false);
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
	const handleEvaluateSubmit = async (e) => {
		e.preventDefault();
		setSubmitting(true);
		try {
			await evaluateIntent({
				transactionId: evalForm.transactionId,
				customerId: evalForm.customerId,
				beneficiaryId: evalForm.beneficiaryId,
				amount: Number(evalForm.amount),
				currency: "GBP",
				availableBalance: 25e3,
				timestamp: (/* @__PURE__ */ new Date()).toISOString(),
				behaviour: { confirmationTimeSeconds: Number(evalForm.confirmationTimeSeconds) },
				context: {
					authorityImpersonation: evalForm.authorityImpersonation,
					safeAccount: evalForm.safeAccount,
					externalInstruction: evalForm.externalInstruction,
					investmentPromise: evalForm.investmentPromise
				}
			});
			setShowEvalModal(false);
			await loadData();
		} catch (err) {
			alert(`Error evaluating transaction: ${err.message}`);
		} finally {
			setSubmitting(false);
		}
	};
	const totalAnalyzed = items.length;
	const lowCount = items.filter((i) => i.score < 35).length;
	const verifyCount = items.filter((i) => i.score >= 35 && i.score < 70).length;
	const highCount = items.filter((i) => i.score >= 70).length;
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(AppShell, {
		title: "Intent Assessment Overview",
		subtitle: "Real-time monitoring across authenticated payments",
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "mb-6 flex items-center justify-between",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
					className: "text-sm font-bold text-foreground",
					children: "Operational Metrics"
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					onClick: () => setShowEvalModal(true),
					className: "rounded border border-secondary bg-secondary px-3.5 py-1.5 text-xs font-semibold text-white shadow-sm hover:bg-secondary/90",
					children: "+ Evaluate Payment"
				})]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "grid grid-cols-4 gap-4 mb-6",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "rounded border border-border bg-card p-4",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "text-[11px] font-bold uppercase tracking-wider text-muted-foreground",
								children: "Transactions Analyzed"
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "mt-2 text-2xl font-bold tracking-tight text-foreground tabular-nums",
								children: totalAnalyzed
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "mt-1 text-[11px] text-muted-foreground",
								children: "Active Operational Monitoring"
							})
						]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "rounded border border-border bg-card p-4",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "text-[11px] font-bold uppercase tracking-wider text-muted-foreground",
								children: "Low Intent Risk"
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "mt-2 text-2xl font-bold tracking-tight text-[#2E7D5B] tabular-nums",
								children: lowCount
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "mt-1 text-[11px] text-muted-foreground",
								children: "Released Automatically"
							})
						]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "rounded border border-border bg-card p-4",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "text-[11px] font-bold uppercase tracking-wider text-muted-foreground",
								children: "Needs Verification"
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "mt-2 text-2xl font-bold tracking-tight text-[#B7791F] tabular-nums",
								children: verifyCount
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "mt-1 text-[11px] text-muted-foreground",
								children: "Contextual Intervention Triggered"
							})
						]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "rounded border border-border bg-card p-4",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "text-[11px] font-bold uppercase tracking-wider text-muted-foreground",
								children: "High Risk Escalation"
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "mt-2 text-2xl font-bold tracking-tight text-[#B54747] tabular-nums",
								children: highCount
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "mt-1 text-[11px] text-muted-foreground",
								children: "Held for Operations Review"
							})
						]
					})
				]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
				className: "rounded border border-border bg-card",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: "border-b border-border px-5 py-3",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
						className: "text-xs font-bold uppercase tracking-wider text-muted-foreground",
						children: "Recent Payment Intent Assessments"
					})
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(DataTable, {
					items,
					loading,
					error,
					onRefresh: loadData
				})]
			}),
			showEvalModal && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-xs",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "w-full max-w-lg rounded border border-border bg-card p-6 shadow-lg",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
							className: "text-sm font-bold text-foreground",
							children: "Evaluate Payment Intent Risk"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "mt-1 text-xs text-muted-foreground",
							children: "Submit authenticated transaction details to analyze manipulation indicators."
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("form", {
							onSubmit: handleEvaluateSubmit,
							className: "mt-4 space-y-3 text-xs",
							children: [
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "grid grid-cols-2 gap-3",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
										className: "font-semibold text-foreground",
										children: "Transaction ID"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
										type: "text",
										required: true,
										value: evalForm.transactionId,
										onChange: (e) => setEvalForm({
											...evalForm,
											transactionId: e.target.value
										}),
										className: "mt-1 w-full rounded border border-border px-2.5 py-1.5"
									})] }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
										className: "font-semibold text-foreground",
										children: "Customer ID"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
										type: "text",
										required: true,
										value: evalForm.customerId,
										onChange: (e) => setEvalForm({
											...evalForm,
											customerId: e.target.value
										}),
										className: "mt-1 w-full rounded border border-border px-2.5 py-1.5"
									})] })]
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "grid grid-cols-2 gap-3",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
										className: "font-semibold text-foreground",
										children: "Amount (£)"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
										type: "number",
										required: true,
										value: evalForm.amount,
										onChange: (e) => setEvalForm({
											...evalForm,
											amount: Number(e.target.value)
										}),
										className: "mt-1 w-full rounded border border-border px-2.5 py-1.5"
									})] }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
										className: "font-semibold text-foreground",
										children: "Beneficiary ID"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
										type: "text",
										required: true,
										value: evalForm.beneficiaryId,
										onChange: (e) => setEvalForm({
											...evalForm,
											beneficiaryId: e.target.value
										}),
										className: "mt-1 w-full rounded border border-border px-2.5 py-1.5"
									})] })]
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "pt-2 border-t border-border",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
										className: "font-bold text-foreground mb-2",
										children: "Contextual Indicators"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
										className: "grid grid-cols-2 gap-2",
										children: [
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
												className: "flex items-center gap-2",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
													type: "checkbox",
													checked: evalForm.authorityImpersonation,
													onChange: (e) => setEvalForm({
														...evalForm,
														authorityImpersonation: e.target.checked
													})
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Authority Impersonation" })]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
												className: "flex items-center gap-2",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
													type: "checkbox",
													checked: evalForm.safeAccount,
													onChange: (e) => setEvalForm({
														...evalForm,
														safeAccount: e.target.checked
													})
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Safe Account Story" })]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
												className: "flex items-center gap-2",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
													type: "checkbox",
													checked: evalForm.externalInstruction,
													onChange: (e) => setEvalForm({
														...evalForm,
														externalInstruction: e.target.checked
													})
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "External Guidance" })]
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
												className: "flex items-center gap-2",
												children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
													type: "checkbox",
													checked: evalForm.investmentPromise,
													onChange: (e) => setEvalForm({
														...evalForm,
														investmentPromise: e.target.checked
													})
												}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Investment Promise" })]
											})
										]
									})]
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "mt-5 flex items-center justify-end gap-2 pt-3 border-t border-border",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
										type: "button",
										onClick: () => setShowEvalModal(false),
										className: "rounded border border-border px-3 py-1.5 font-medium hover:bg-slate-100",
										children: "Cancel"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
										type: "submit",
										disabled: submitting,
										className: "rounded bg-primary px-4 py-1.5 font-semibold text-white hover:bg-primary/90 disabled:opacity-50",
										children: submitting ? "Evaluating..." : "Run Risk Evaluation"
									})]
								})
							]
						})
					]
				})
			})
		]
	});
}
//#endregion
export { Dashboard as component };
