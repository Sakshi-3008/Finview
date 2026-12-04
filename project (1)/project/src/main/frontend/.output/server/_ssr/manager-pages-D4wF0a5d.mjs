import { i as __toESM } from "../_runtime.mjs";
import { _ as managerCase, b as managerRespond, c as getAuth, i as approveProposal, o as createProposal, v as managerNegotiations, y as managerPlanCandidates } from "./api-kew5xspW.mjs";
import { u as require_react } from "../_libs/@floating-ui/react-dom+[...].mjs";
import { o as require_jsx_runtime } from "../_libs/@radix-ui/react-collection+[...].mjs";
import { g as Link, v as useParams } from "../_libs/@tanstack/react-router+[...].mjs";
import { D as FileCheckCorner, R as ArrowRight, T as FilePlusCorner, d as Search, i as UsersRound, k as CircleCheck } from "../_libs/lucide-react.mjs";
import { _ as money, a as DigitalTwinFlow, c as FinancialMetricCard, d as ProposalCard, f as ProposalVersionHistory, h as StatusBadge, i as ConversationThread, l as NegotiationTimeline, n as Button, p as Section, s as FinancialHealthCard, t as AppShell, u as PageHeader } from "./shell-rL5T2ZE0.mjs";
import { t as SimulationWorkbench } from "./simulator-DQYEB01p.mjs";
//#region node_modules/.nitro/vite/services/ssr/assets/manager-pages-D4wF0a5d.js
var import_react = /* @__PURE__ */ __toESM(require_react());
var import_jsx_runtime = require_jsx_runtime();
function ManagerPage({ page, requestId }) {
	const params = useParams({ strict: false });
	const resolvedId = requestId || params.id;
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(AppShell, {
		role: "manager",
		children: page === "dashboard" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Dashboard, {}) : page === "requests" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Requests, {}) : page === "case" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Case, { requestId: resolvedId }) : page === "digital-twin" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(DigitalTwin, { requestId: resolvedId }) : page === "simulation" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Simulation, { requestId: resolvedId }) : page === "scenarios" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Scenarios, { requestId: resolvedId }) : page === "plans" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Plans, { requestId: resolvedId }) : page === "review" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Review, { requestId: resolvedId }) : page === "conversation" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Conversation, { requestId: resolvedId }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(History$1, { requestId: resolvedId })
	});
}
function Dashboard() {
	const [items, setItems] = (0, import_react.useState)([]);
	(0, import_react.useEffect)(() => {
		managerNegotiations().then(setItems).catch(() => {});
	}, []);
	const count = (s) => items.filter((x) => x.status === s).length;
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)(PageHeader, {
			title: "Credit Manager Dashboard",
			subtitle: "Live negotiation requests from MySQL."
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "metric-grid",
			children: [
				[
					"New Requests",
					count("SUBMITTED"),
					FilePlusCorner
				],
				[
					"Under Review",
					count("UNDER_REVIEW"),
					Search
				],
				[
					"Awaiting Customer",
					count("CUSTOMER_REVIEW"),
					UsersRound
				],
				[
					"Modification Requested",
					count("MODIFICATION_REQUESTED"),
					UsersRound
				],
				[
					"Customer Accepted",
					count("CUSTOMER_ACCEPTED") + count("PENDING_FINAL_PROCESSING"),
					CircleCheck
				],
				[
					"Completed",
					count("COMPLETED"),
					FileCheckCorner
				]
			].map(([l, v, I]) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)(FinancialMetricCard, {
				label: String(l),
				value: String(v),
				icon: I
			}, String(l)))
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, {
			title: "Recent Requests",
			className: "mt-5",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(RequestList, { items: items.slice(0, 5) })
		})
	] });
}
function Requests() {
	const [items, setItems] = (0, import_react.useState)([]);
	(0, import_react.useEffect)(() => {
		managerNegotiations().then(setItems);
	}, []);
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(PageHeader, {
		title: "Negotiation Requests",
		subtitle: "Review and prioritize customer repayment requests."
	}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Section, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "mb-4 flex items-center gap-2",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Search, { className: "size-4 text-muted-foreground" }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
			className: "text-sm text-muted-foreground",
			children: [items.length, " request(s) loaded from the backend."]
		})]
	}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(RequestList, { items })] })] });
}
function RequestList({ items }) {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
		className: "space-y-2",
		children: items.map((r) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Link, {
			to: "/credit-manager/requests/$id",
			params: { id: r.requestId },
			className: "grid gap-3 rounded-md border p-4 text-sm lg:grid-cols-[.8fr_1.2fr_1fr_1fr_1fr_auto] lg:items-center",
			children: [
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: r.requestId }) }),
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: r.customerId }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					className: "text-xs text-muted-foreground",
					children: r.loanAccount
				})] }),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: r.reason }),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: r.requestedSupport }),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)(StatusBadge, { status: r.status }),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)(ArrowRight, {})
			]
		}, r.requestId))
	});
}
function useCase(explicitId) {
	const params = useParams({ strict: false });
	const id = explicitId || params.id || "";
	const [c, setC] = (0, import_react.useState)();
	const [loading, setLoading] = (0, import_react.useState)(true);
	const [error, setError] = (0, import_react.useState)(null);
	(0, import_react.useEffect)(() => {
		if (!id) {
			setLoading(false);
			setError("No request ID provided in URL");
			return;
		}
		setLoading(true);
		setError(null);
		managerCase(id).then((data) => {
			setC(data);
			setLoading(false);
		}).catch((err) => {
			setError(err?.message || "Customer case not found or access denied.");
			setLoading(false);
		});
	}, [id]);
	return {
		id,
		c,
		setC,
		loading,
		error
	};
}
function Case({ requestId }) {
	const { id, c, loading, error } = useCase(requestId);
	if (loading) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
		className: "text-sm text-muted-foreground",
		children: "Loading customer case..."
	}) });
	if (error || !c) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
		className: "text-destructive font-semibold",
		children: ["Error: ", error || "Customer case not found."]
	}) });
	const t = c.twin;
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)(PageHeader, {
			title: "Customer Case",
			subtitle: `Request ${id}`,
			action: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(StatusBadge, { status: c.request.status })
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "grid gap-4 sm:grid-cols-4",
			children: [
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					className: "text-xs text-muted-foreground",
					children: "Customer"
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: c.customer?.name })] }),
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					className: "text-xs text-muted-foreground",
					children: "Customer ID"
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: c.request.customerId })] }),
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					className: "text-xs text-muted-foreground",
					children: "Loan"
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: c.request.loanAccount })] }),
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					className: "text-xs text-muted-foreground",
					children: "Reason"
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: c.request.reason })] })
			]
		}) }),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "mt-5 grid gap-4 sm:grid-cols-4",
			children: t && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)(FinancialMetricCard, {
					label: "Income",
					value: money(t.income)
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)(FinancialMetricCard, {
					label: "Expenses",
					value: money(t.expenses)
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)(FinancialMetricCard, {
					label: "EMI",
					value: money(t.loan.emi)
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)(FinancialMetricCard, {
					label: "Available Balance",
					value: money(t.financialMetrics.availableBalance)
				})
			] })
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, {
			title: "Case Workflow",
			className: "mt-5",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "grid gap-3 sm:grid-cols-3 lg:grid-cols-6",
				children: [
					["Digital Twin", "digital-twin"],
					["What-If Analysis", "simulation"],
					["Scenarios", "scenarios"],
					["Repayment Options", "repayment-plans"],
					["Review", "review"],
					["Conversation", "conversation"]
				].map(([label, path]) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Link, {
					to: `/credit-manager/requests/$id/${path}`,
					params: { id },
					className: "rounded-md border p-3 text-sm font-bold hover:border-primary",
					children: [label, /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ArrowRight, { className: "mt-3 size-4" })]
				}, path))
			})
		})
	] });
}
function DigitalTwin({ requestId }) {
	const { c, loading, error } = useCase(requestId);
	if (loading) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
		className: "text-sm text-muted-foreground",
		children: "Loading Digital Twin..."
	}) });
	if (error || !c?.twin) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
		className: "text-destructive font-semibold",
		children: ["Error: ", error || "Customer Digital Twin not found."]
	}) });
	const t = c.twin;
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)(PageHeader, {
			title: "Customer Digital Twin",
			subtitle: `Current financial representation for ${c.customer?.name}.`
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "metric-grid",
			children: [
				["Income", t.income],
				["Expenses", t.expenses],
				["Other Obligations", t.otherObligations],
				["Savings", t.savings],
				["Current EMI", t.loan.emi],
				["Outstanding", t.loan.outstanding],
				["Interest Rate", `${t.loan.interestRate}%`],
				["Tenure", `${t.loan.remainingTenure} months`]
			].map(([l, v]) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)(FinancialMetricCard, {
				label: String(l),
				value: typeof v === "number" ? money(v) : String(v)
			}, String(l)))
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, {
			title: "Financial Flow",
			className: "mt-5",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(DigitalTwinFlow, { twin: t })
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "mt-5 grid gap-4 sm:grid-cols-4",
			children: [
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)(FinancialMetricCard, {
					label: "Available Balance",
					value: money(t.financialMetrics.availableBalance)
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)(FinancialHealthCard, {
					label: "Repayment Capacity",
					value: t.financialMetrics.repaymentCapacity
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)(FinancialHealthCard, {
					label: "Stress",
					value: t.financialMetrics.financialStress
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)(FinancialHealthCard, {
					label: "Risk",
					value: t.financialMetrics.repaymentRisk
				})
			]
		})
	] });
}
function Simulation({ requestId }) {
	const { c, loading, error } = useCase(requestId);
	if (loading) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
		className: "text-sm text-muted-foreground",
		children: "Loading customer case for simulation..."
	}) });
	if (error || !c) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
		className: "text-destructive font-semibold",
		children: ["Error: ", error || "Customer case not found."]
	}) });
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(PageHeader, {
		title: "What-If Analysis",
		subtitle: "Run the same backend simulation engine using the customer's financial state."
	}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(SimulationWorkbench, {
		manager: true,
		customerId: c?.request?.customerId
	})] });
}
function Scenarios({ requestId }) {
	const { c, loading, error } = useCase(requestId);
	if (loading) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
		className: "text-sm text-muted-foreground",
		children: "Loading scenarios..."
	}) });
	if (error || !c) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
		className: "text-destructive font-semibold",
		children: ["Error: ", error || "Customer case not found."]
	}) });
	const proposals = (c?.proposals || []).map((p) => ({
		version: p.version,
		emi: p.emi,
		tenure: p.tenure,
		total: p.estimatedTotalRepayment,
		stress: p.estimatedStress,
		risk: p.estimatedRisk,
		recovery: p.expectedRecovery,
		policy: p.policyConstraintStatus
	}));
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(PageHeader, {
		title: "Scenario Comparison",
		subtitle: "Compare proposal trade-offs using persisted proposal versions."
	}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: proposals.length === 0 ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", { children: "No repayment proposals yet." }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
		className: "overflow-x-auto",
		children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("table", {
			className: "w-full text-left text-sm",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("thead", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tr", {
				className: "border-b",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
						className: "p-3",
						children: "Version"
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", { children: "EMI" }),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", { children: "Tenure" }),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", { children: "Stress" }),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", { children: "Risk" }),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", { children: "Recovery" }),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", { children: "Policy" })
				]
			}) }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("tbody", { children: proposals.map((p) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tr", {
				className: "border-b",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("td", {
						className: "p-3 font-bold",
						children: ["V", p.version]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", { children: money(p.emi) }),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("td", { children: [p.tenure, " mo"] }),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", { children: p.stress }),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", { children: p.risk }),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", { children: p.recovery }),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", { children: p.policy })
				]
			}, p.version)) })]
		})
	}) })] });
}
function getProposalEligibility(p) {
	if (p.proposalType === "POLICY_APPROVAL_PENDING" || p.mathematicalStatus === "ADDITIONAL_POLICY_INPUT_REQUIRED") return {
		canPropose: false,
		reason: "Awaiting scenario input or committee policy configuration."
	};
	if (p.mathematicalStatus === "NON_AMORTIZING_LOAN") return {
		canPropose: false,
		reason: "Non-amortizing: Target EMI is less than or equal to monthly interest accrual."
	};
	if (p.mathematicalStatus === "TENURE_EXCEEDS_SEARCH_BOUND") return {
		canPropose: false,
		reason: "Operational limit reached: Target EMI cannot amortize principal within search bound (84 mos)."
	};
	if (p.emi <= 0 || p.tenure <= 0) return {
		canPropose: false,
		reason: "Invalid schedule: Monthly EMI and tenure must both be greater than zero."
	};
	if (p.mathematicalStatus !== "VALID_AMORTIZING" && p.mathematicalStatus !== "SOLVED_TARGET_EMI") return {
		canPropose: false,
		reason: `Unsolved schedule status (${p.mathematicalStatus}).`
	};
	return { canPropose: true };
}
function Plans({ requestId }) {
	const { id, c, setC, loading, error } = useCase(requestId);
	const auth = getAuth();
	const [candidates, setCandidates] = (0, import_react.useState)([]);
	const [busy, setBusy] = (0, import_react.useState)(false);
	const [successMsg, setSuccessMsg] = (0, import_react.useState)("");
	const [reqEmi, setReqEmi] = (0, import_react.useState)();
	const [reqTenure, setReqTenure] = (0, import_react.useState)();
	const load = (0, import_react.useCallback)((e, t) => {
		if (id) {
			setBusy(true);
			managerPlanCandidates(id, e, t).then(setCandidates).catch(() => setCandidates([])).finally(() => setBusy(false));
		}
	}, [id]);
	(0, import_react.useEffect)(() => {
		load();
	}, [load]);
	async function create(p) {
		const el = getProposalEligibility(p);
		if (!auth || !id || !el.canPropose) return;
		setBusy(true);
		setSuccessMsg("");
		try {
			await createProposal(id, {
				planName: p.planName,
				emi: p.emi,
				tenure: p.tenure,
				estimatedTotalRepayment: p.estimatedTotalRepayment,
				estimatedStress: p.estimatedStress,
				estimatedRisk: p.estimatedRisk,
				expectedRecovery: p.expectedRecovery,
				policyConstraintStatus: p.policyConstraintStatus,
				creditManagerMessage: "Repayment alternative prepared for customer review.",
				createdBy: auth.userId
			});
			setC(await managerCase(id));
			setSuccessMsg(`${p.planName} created successfully.`);
		} finally {
			setBusy(false);
		}
	}
	if (loading) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
		className: "text-sm text-muted-foreground",
		children: "Loading customer case..."
	}) });
	if (error || !c) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
		className: "text-destructive font-semibold",
		children: ["Error: ", error || "Customer case not found."]
	}) });
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)(PageHeader, {
			title: "Repayment Options",
			subtitle: "Alternatives generated from the customer's current Digital Twin and backend analysis."
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, {
			title: "Explore Restructuring Scenarios",
			className: "mb-5",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "grid gap-3 sm:grid-cols-3 items-end",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
						className: "text-xs font-bold",
						children: ["Solve by Target Monthly EMI (₹)", /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
							type: "number",
							placeholder: "e.g. 15000",
							value: reqEmi || "",
							onChange: (e) => setReqEmi(Number(e.target.value) || void 0),
							className: "mt-1 h-9 w-full rounded border px-3 text-sm"
						})]
					}) }),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
						className: "text-xs font-bold",
						children: ["Evaluate by Target Tenure (Months)", /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
							type: "number",
							placeholder: "e.g. 30",
							value: reqTenure || "",
							onChange: (e) => setReqTenure(Number(e.target.value) || void 0),
							className: "mt-1 h-9 w-full rounded border px-3 text-sm"
						})]
					}) }),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex gap-2",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
							disabled: busy || !reqEmi && !reqTenure,
							onClick: () => load(reqEmi, reqTenure),
							children: "Calculate Scenario"
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
							variant: "outline",
							disabled: busy,
							onClick: () => {
								setReqEmi(void 0);
								setReqTenure(void 0);
								load();
							},
							children: "Reset Baseline"
						})]
					})
				]
			})
		}),
		successMsg && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "mb-5 rounded-md bg-green-50 p-3 text-sm font-bold text-green-800 border border-green-200",
			children: successMsg
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "section-grid",
			children: candidates.length === 0 ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", { children: "No repayment alternatives available." }) }) : candidates.map((p) => {
				const el = getProposalEligibility(p);
				return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "space-y-2",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							className: "flex items-center justify-between",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: `rounded px-2 py-0.5 text-[11px] font-bold ${p.proposalType === "MATHEMATICAL_BASELINE" ? "bg-blue-100 text-blue-800" : p.proposalType === "USER_REQUESTED_SCENARIO" ? "bg-purple-100 text-purple-800" : "bg-amber-100 text-amber-800"}`,
								children: p.proposalType === "MATHEMATICAL_BASELINE" ? "Theoretical Baseline" : p.proposalType === "USER_REQUESTED_SCENARIO" ? "Requested Scenario" : "Policy Approval Pending"
							})
						}),
						p.emi > 0 ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ProposalCard, {
							proposal: {
								version: 0,
								emi: p.emi,
								tenure: p.tenure,
								total: p.estimatedTotalRepayment,
								stress: p.estimatedStress,
								risk: p.estimatedRisk,
								recovery: p.expectedRecovery,
								policy: p.policyConstraintStatus
							},
							actions: el.canPropose ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
								disabled: busy,
								onClick: () => create(p),
								children: busy ? "Creating..." : `Create ${p.planName}`
							}) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "rounded border border-amber-300 bg-amber-50 p-2 text-xs font-semibold text-amber-900",
								children: ["Proposal Ineligible: ", el.reason]
							})
						}) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Section, {
							title: p.planName,
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "text-sm text-muted-foreground",
								children: p.policyConstraintStatus
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
								className: "mt-2 text-xs font-semibold text-amber-800",
								children: ["Proposal Ineligible: ", el.reason]
							})]
						}),
						p.mathematicalStatus && p.emi > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "rounded border bg-muted/40 p-3 text-xs space-y-1",
							children: [
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex justify-between",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Math Status:" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", {
										className: "font-semibold",
										children: p.mathematicalStatus
									})]
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex justify-between",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Affordability:" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", {
										className: p.affordabilityStatus === "NEGATIVE_CASHFLOW" ? "text-destructive" : p.affordabilityStatus === "AFFORDABLE_POSITIVE_CASHFLOW" ? "text-emerald-700" : "text-amber-800",
										children: p.affordabilityStatus
									})]
								}),
								p.monthlyCashFlowRelief > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex justify-between",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Monthly Relief:" }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("b", {
										className: "text-emerald-700",
										children: [
											"+",
											money(p.monthlyCashFlowRelief),
											"/mo"
										]
									})]
								}),
								p.finalPayment > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex justify-between",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Final Installment:" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: money(p.finalPayment) })]
								}),
								p.totalRepaymentDifference !== 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex justify-between",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "Diff vs Baseline:" }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("b", { children: [p.totalRepaymentDifference > 0 ? "+" : "", money(p.totalRepaymentDifference)] })]
								})
							]
						})
					]
				}, p.planName);
			})
		})
	] });
}
function Review({ requestId }) {
	const { id, c, setC, loading, error } = useCase(requestId);
	const auth = getAuth();
	const latest = c?.proposals?.[0];
	const [busy, setBusy] = (0, import_react.useState)(false);
	if (loading) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
		className: "text-sm text-muted-foreground",
		children: "Loading..."
	}) });
	if (error || !c) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
		className: "text-destructive font-semibold",
		children: ["Error: ", error || "Customer case not found."]
	}) });
	if (!latest) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", { children: "Create a repayment proposal before review." }) });
	const p = {
		version: latest.version,
		emi: latest.emi,
		tenure: latest.tenure,
		total: latest.estimatedTotalRepayment,
		stress: latest.estimatedStress,
		risk: latest.estimatedRisk,
		recovery: latest.expectedRecovery,
		policy: latest.policyConstraintStatus
	};
	async function approve() {
		if (!auth) return;
		setBusy(true);
		await approveProposal(id, p.version, auth.userId);
		setC(await managerCase(id));
		setBusy(false);
	}
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)(PageHeader, {
			title: "Review & Approve Repayment Proposal",
			subtitle: "Human decision checkpoint before customer review.",
			action: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(StatusBadge, { status: c.request.status })
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "grid gap-5 lg:grid-cols-2",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Section, {
				title: "Customer & Financial State",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
						className: "text-sm",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: c.customer?.name }),
							" · ",
							c.request.customerId
						]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
						className: "mt-3 text-sm",
						children: ["Income: ", money(c.twin?.income || 0)]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
						className: "text-sm",
						children: ["Available balance: ", money(c.twin?.financialMetrics?.availableBalance || 0)]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
						className: "text-sm",
						children: ["Stress: ", c.twin?.financialMetrics?.financialStress]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
						className: "text-sm",
						children: ["Risk: ", c.twin?.financialMetrics?.repaymentRisk]
					})
				]
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ProposalCard, { proposal: p })]
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "mt-5 flex gap-2",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
				disabled: busy,
				onClick: approve,
				children: "Approve & Send to Customer"
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
				variant: "destructive",
				onClick: async () => {
					if (auth) {
						await managerRespond(id, {
							action: "PROPOSAL_DECLINED",
							message: "The repayment request was not approved after review."
						}, auth.userId);
						setC(await managerCase(id));
					}
				},
				children: "Decline Request"
			})]
		})
	] });
}
function Conversation({ requestId }) {
	const { c, setC, id, loading, error } = useCase(requestId);
	const auth = getAuth();
	if (loading) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
		className: "text-sm text-muted-foreground",
		children: "Loading..."
	}) });
	if (error || !c) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
		className: "text-destructive font-semibold",
		children: ["Error: ", error || "Customer case not found."]
	}) });
	const msgs = (c.messages || []).map((m) => ({
		id: m.id,
		sender: m.senderRole === "CUSTOMER" ? "customer" : "manager",
		text: m.message,
		time: new Date(m.createdAt).toLocaleString()
	}));
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(PageHeader, {
		title: "Repayment Discussion",
		subtitle: `Request ${id}`,
		action: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(StatusBadge, { status: c.request.status })
	}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "grid gap-5 lg:grid-cols-[1.3fr_.7fr]",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, {
			title: "Conversation",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ConversationThread, {
				messages: msgs,
				role: "manager",
				onSend: async (v) => {
					if (auth) {
						await import("./api-kew5xspW.mjs").then((n) => n.r).then((n) => n.r).then((m) => m.sendMessage(id, {
							senderId: auth.userId,
							senderRole: "CREDIT_MANAGER",
							message: v
						}));
						setC(await managerCase(id));
					}
				}
			})
		}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, {
			title: "Proposal History",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ProposalVersionHistory, { items: (c.proposals || []).map((p) => ({
				version: p.version,
				emi: p.emi,
				tenure: p.tenure,
				total: p.estimatedTotalRepayment,
				stress: p.estimatedStress,
				risk: p.estimatedRisk,
				recovery: p.expectedRecovery,
				policy: p.policyConstraintStatus
			})) })
		})]
	})] });
}
function History$1({ requestId }) {
	const { id, c, loading, error } = useCase(requestId);
	if (loading) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
		className: "text-sm text-muted-foreground",
		children: "Loading..."
	}) });
	if (error || !c) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
		className: "text-destructive font-semibold",
		children: ["Error: ", error || "Customer case not found."]
	}) });
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)(PageHeader, {
			title: "Negotiation History",
			subtitle: `Audit trail for ${id}`
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: (c.audit || []).map((a) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "border-b py-3 text-sm",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: a.toStatus }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
				className: "text-muted-foreground",
				children: [
					a.message,
					" · ",
					new Date(a.createdAt).toLocaleString()
				]
			})]
		}, a.id)) }),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, {
			title: "Status Timeline",
			className: "mt-5",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(NegotiationTimeline, {
				current: 5,
				declined: c.request.status === "PROPOSAL_DECLINED"
			})
		})
	] });
}
//#endregion
export { ManagerPage as t };
