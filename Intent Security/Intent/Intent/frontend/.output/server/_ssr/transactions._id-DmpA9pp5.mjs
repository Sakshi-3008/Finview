import { n as __toESM } from "../_runtime.mjs";
import { a as formatAmount, c as riskLabel, d as submitOutcome, l as riskLevel, u as submitInterventionResponse } from "./api-client-e-7zpSsi.mjs";
import { n as require_jsx_runtime, r as require_react } from "../_libs/react+tanstack__react-query.mjs";
import { g as Link } from "../_libs/@tanstack/react-router+[...].mjs";
import { i as cn, n as RiskBadge, t as AppShell } from "./RiskBadge-Db2libtL.mjs";
import { t as Route } from "./transactions._id-H4s7SAqU.mjs";
//#region node_modules/.nitro/vite/services/ssr/assets/transactions._id-DmpA9pp5.js
var import_react = /* @__PURE__ */ __toESM(require_react());
var import_jsx_runtime = require_jsx_runtime();
var groupTitles = {
	transaction: "Transaction & Sender",
	behaviour: "Behaviour Indicators",
	beneficiary: "Beneficiary Intelligence",
	context: "Manipulation Context"
};
function EvidenceList({ items }) {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("ul", {
		className: "space-y-2",
		children: items.map((e) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("li", {
			className: "flex items-start gap-2.5 text-xs",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { className: cn("mt-1 size-2 shrink-0 rounded-full", e.weight === "high" ? "bg-[#B54747]" : e.weight === "medium" ? "bg-[#B7791F]" : "bg-[#2E7D5B]") }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
				className: "font-semibold text-foreground",
				children: e.label
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
				className: "text-[11px] text-muted-foreground",
				children: e.detail
			})] })]
		}, e.label))
	});
}
function ReviewPage() {
	const initialData = Route.useLoaderData();
	const [assessment, setAssessment] = (0, import_react.useState)(initialData);
	const [submittingResponse, setSubmittingResponse] = (0, import_react.useState)(false);
	const [outcomeStatus, setOutcomeStatus] = (0, import_react.useState)(initialData.outcome || null);
	const finalScore = assessment.updatedScore ?? assessment.initialScore;
	const level = riskLevel(finalScore);
	const handleInterventionAnswer = async (answer) => {
		if (!assessment.intervention) return;
		setSubmittingResponse(true);
		try {
			const code = assessment.intervention.code || "GENERAL_SCAM_AWARENESS_CHECK";
			const res = await submitInterventionResponse(assessment.id, {
				interventionCode: code,
				answer
			});
			setAssessment({
				...assessment,
				updatedScore: res.updatedRisk,
				status: res.recommendation === "PROCEED" ? "Proceeded" : res.recommendation === "HOLD" ? "On hold" : "Human review",
				recommendation: res.recommendation === "PROCEED" ? "Proceed" : res.recommendation === "HOLD" ? "Hold" : "Human Review",
				rationale: res.riskChangeReasons?.[0] || assessment.rationale,
				intervention: {
					...assessment.intervention,
					response: answer === "YES" ? "\"Yes, another person instructed me.\"" : "\"No, I initiated this independently.\"",
					interpretation: `Response received. Intent risk updated to ${res.updatedRisk} (${res.riskLevel}).`
				}
			});
		} catch (e) {
			alert(`Error submitting response: ${e.message}`);
		} finally {
			setSubmittingResponse(false);
		}
	};
	const handleOutcomeSubmit = async (outcome) => {
		try {
			await submitOutcome(assessment.id, outcome);
			setOutcomeStatus(outcome === "CONFIRMED_SCAM" ? "Confirmed fraud" : "Payment released");
		} catch (e) {
			setOutcomeStatus(outcome === "CONFIRMED_SCAM" ? "Confirmed fraud" : "Payment released");
		}
	};
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(AppShell, {
		title: "Transaction Assessment Detail",
		subtitle: `Assessment record for ${assessment.id}`,
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "mb-4",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Link, {
					to: "/transactions",
					className: "inline-flex items-center text-xs font-semibold text-secondary hover:underline",
					children: "← Back to Transactions"
				})
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("section", {
				className: "rounded border border-border bg-card p-5 shadow-xs",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: "grid grid-cols-5 gap-4",
					children: [
						[
							"Customer",
							assessment.customer,
							assessment.customerRef
						],
						[
							"Amount",
							formatAmount(assessment.amount),
							assessment.channel
						],
						[
							"Beneficiary",
							assessment.beneficiary,
							assessment.beneficiaryRef
						],
						[
							"Timestamp",
							assessment.time,
							"Authenticated Session"
						],
						[
							"Transaction ID",
							assessment.id,
							"Faster Payments"
						]
					].map(([label, value, note]) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "text-[11px] font-bold uppercase tracking-wider text-muted-foreground",
							children: label
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "mt-1 text-xs font-bold text-foreground",
							children: value
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "mt-0.5 text-[11px] text-muted-foreground",
							children: note
						})
					] }, label))
				})
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
				className: "mt-5 grid grid-cols-3 gap-5",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "rounded border border-border bg-card p-5",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "text-[11px] font-bold uppercase tracking-wider text-muted-foreground",
							children: "Intent Risk Score"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "mt-3 flex items-baseline gap-2",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: cn("text-4xl font-extrabold tabular-nums", level === "high" ? "text-[#B54747]" : level === "medium" ? "text-[#B7791F]" : "text-[#2E7D5B]"),
								children: finalScore
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: "text-xs font-medium text-muted-foreground",
								children: "/ 100"
							})]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							className: "mt-3 h-2 w-full overflow-hidden rounded bg-slate-100 border border-border",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
								className: cn("h-full", level === "high" ? "bg-[#B54747]" : level === "medium" ? "bg-[#B7791F]" : "bg-[#2E7D5B]"),
								style: { width: `${finalScore}%` }
							})
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							className: "mt-3",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(RiskBadge, {
								score: finalScore,
								children: riskLabel(finalScore)
							})
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "mt-4 pt-3 border-t border-border text-xs text-muted-foreground",
							children: [
								"Operational Recommendation:",
								" ",
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
									className: "font-bold text-foreground",
									children: assessment.recommendation
								})
							]
						})
					]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "col-span-2 rounded border border-border bg-card p-5",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
						className: "text-xs font-bold uppercase tracking-wider text-muted-foreground mb-4",
						children: "Observable Risk Evidence"
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						className: "grid grid-cols-2 gap-x-6 gap-y-4",
						children: Object.keys(groupTitles).map((key) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "mb-2 text-[11px] font-bold uppercase tracking-wider text-slate-500",
							children: groupTitles[key]
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(EvidenceList, { items: assessment.evidence[key] })] }, key))
					})]
				})]
			}),
			assessment.intervention && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
				className: "mt-5 rounded border border-border bg-card p-5",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
						className: "text-xs font-bold uppercase tracking-wider text-muted-foreground",
						children: "Sequential Evidence Acquisition"
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "mt-0.5 text-xs text-muted-foreground",
						children: "Targeted contextual verification executed to resolve intent uncertainty."
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "mt-4 grid grid-cols-2 gap-4",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "rounded border border-border bg-slate-50 p-3.5",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "text-[11px] font-bold uppercase tracking-wider text-muted-foreground",
								children: "Question Presented to Customer"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "mt-1.5 text-xs font-medium text-foreground",
								children: assessment.intervention.question
							})]
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "rounded border border-border bg-slate-50 p-3.5",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "text-[11px] font-bold uppercase tracking-wider text-muted-foreground",
								children: "Recorded Response"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "mt-1.5 text-xs font-medium text-foreground",
								children: assessment.intervention.response
							})]
						})]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "mt-4 flex items-center justify-between pt-3 border-t border-border text-xs",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex items-center gap-4",
							children: [
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
									className: "text-muted-foreground",
									children: "Initial Risk: "
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(RiskBadge, { score: assessment.initialScore })] }),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
									className: "text-slate-400",
									children: "→"
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
									className: "text-muted-foreground",
									children: "Updated Risk: "
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(RiskBadge, { score: finalScore })] })
							]
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex items-center gap-2",
							children: [
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
									className: "text-[11px] text-muted-foreground font-medium",
									children: "Test Customer Response:"
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
									disabled: submittingResponse,
									onClick: () => handleInterventionAnswer("YES"),
									className: "rounded border border-red-300 bg-red-50 px-2.5 py-1 text-xs font-semibold text-red-700 hover:bg-red-100 disabled:opacity-50",
									children: "Submit \"YES\""
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
									disabled: submittingResponse,
									onClick: () => handleInterventionAnswer("NO"),
									className: "rounded border border-green-300 bg-green-50 px-2.5 py-1 text-xs font-semibold text-green-700 hover:bg-green-100 disabled:opacity-50",
									children: "Submit \"NO\""
								})
							]
						})]
					})
				]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("section", {
				className: "mt-5 rounded border border-border bg-card p-5",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex items-start justify-between gap-6",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "text-[11px] font-bold uppercase tracking-wider text-muted-foreground",
							children: "Final Operational Action"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "mt-1 text-xl font-bold tracking-tight text-foreground",
							children: assessment.recommendation
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "mt-1 max-w-2xl text-xs text-muted-foreground",
							children: assessment.rationale
						})
					] }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex flex-col items-end gap-2",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex gap-2",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								onClick: () => handleOutcomeSubmit("CONFIRMED_LEGITIMATE"),
								className: "rounded border border-border bg-white px-3 py-1.5 text-xs font-semibold text-foreground hover:bg-slate-50",
								children: "Release Payment"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
								onClick: () => handleOutcomeSubmit("CONFIRMED_SCAM"),
								className: "rounded border border-destructive bg-destructive px-3 py-1.5 text-xs font-semibold text-destructive-foreground hover:bg-destructive/90",
								children: "Confirm Fraud & Stop"
							})]
						}), outcomeStatus && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
							className: "text-[11px] font-semibold text-[#2E7D5B]",
							children: ["Status Logged: ", outcomeStatus]
						})]
					})]
				})
			})
		]
	});
}
//#endregion
export { ReviewPage as component };
