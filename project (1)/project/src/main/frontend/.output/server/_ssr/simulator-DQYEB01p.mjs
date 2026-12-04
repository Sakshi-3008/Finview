import { i as __toESM } from "../_runtime.mjs";
import { D as simulate, O as simulations, c as getAuth, h as getTwin, s as deleteSimulation } from "./api-kew5xspW.mjs";
import { u as require_react } from "../_libs/@floating-ui/react-dom+[...].mjs";
import { o as require_jsx_runtime } from "../_libs/@radix-ui/react-collection+[...].mjs";
import { f as Save } from "../_libs/lucide-react.mjs";
import { _ as money, g as cn, m as SimulationHistory, n as Button, o as EstimateNote, p as Section, r as ComparisonChart, s as FinancialHealthCard } from "./shell-rL5T2ZE0.mjs";
import { i as Trigger, n as List, r as Root2, t as Content } from "../_libs/radix-ui__react-tabs.mjs";
//#region node_modules/.nitro/vite/services/ssr/assets/simulator-DQYEB01p.js
var import_react = /* @__PURE__ */ __toESM(require_react());
var import_jsx_runtime = require_jsx_runtime();
var Tabs = Root2;
var TabsList = import_react.forwardRef(({ className, ...props }, ref) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)(List, {
	ref,
	className: cn("inline-flex h-9 items-center justify-center rounded-lg bg-muted p-1 text-muted-foreground", className),
	...props
}));
TabsList.displayName = List.displayName;
var TabsTrigger = import_react.forwardRef(({ className, ...props }, ref) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Trigger, {
	ref,
	className: cn("inline-flex items-center justify-center whitespace-nowrap rounded-md px-3 py-1 text-sm font-medium ring-offset-background cursor-pointer transition-all focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:pointer-events-none disabled:opacity-50 disabled:cursor-not-allowed data-[state=active]:bg-background data-[state=active]:text-foreground data-[state=active]:shadow", className),
	...props
}));
TabsTrigger.displayName = Trigger.displayName;
var TabsContent = import_react.forwardRef(({ className, ...props }, ref) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Content, {
	ref,
	className: cn("mt-2 ring-offset-background focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2", className),
	...props
}));
TabsContent.displayName = Content.displayName;
var modes = [
	"Income Change",
	"Expense Change",
	"Interest Rate Change",
	"EMI / Tenure Change",
	"New Obligation"
];
var scenarioType = (m) => m === "Income Change" ? "INCOME_CHANGE" : m === "Expense Change" ? "EXPENSE_CHANGE" : m === "Interest Rate Change" ? "INTEREST_RATE_CHANGE" : m === "EMI / Tenure Change" ? "EMI_TENURE_CHANGE" : "NEW_OBLIGATION";
function SimulationWorkbench({ manager = false, customerId }) {
	const auth = getAuth();
	const targetId = customerId || auth?.customerId;
	const [mode, setMode] = (0, import_react.useState)(modes[0]);
	const [incomePct, setIncomePct] = (0, import_react.useState)(0), [expenseDelta, setExpenseDelta] = (0, import_react.useState)(0), [rate, setRate] = (0, import_react.useState)(0), [emi, setEmi] = (0, import_react.useState)(0), [tenure, setTenure] = (0, import_react.useState)(0), [obligation, setObligation] = (0, import_react.useState)(0);
	const [result, setResult] = (0, import_react.useState)();
	const [history, setHistory] = (0, import_react.useState)([]);
	const [busy, setBusy] = (0, import_react.useState)(false), [error, setError] = (0, import_react.useState)("");
	(0, import_react.useEffect)(() => {
		if (!targetId) return;
		Promise.all([getTwin(targetId), simulations(targetId)]).then(([t, h]) => {
			setRate(t.loan?.interestRate ?? 0);
			setEmi(t.loan?.emi ?? 0);
			setTenure(t.loan?.remainingTenure ?? 0);
			setHistory(h);
		}).catch(() => {});
	}, [targetId]);
	async function run() {
		if (!targetId) return;
		setBusy(true);
		setError("");
		try {
			const body = {
				scenarioType: scenarioType(mode),
				name: mode,
				changeDescription: mode === "Income Change" ? `Income ${incomePct}%` : mode === "Expense Change" ? `Expenses ${expenseDelta >= 0 ? "+" : ""}${money(expenseDelta)}` : mode === "Interest Rate Change" ? `Rate ${rate}%` : mode === "EMI / Tenure Change" ? `${money(emi)} / ${tenure} months` : `New obligation ${money(obligation)}`
			};
			if (mode === "Income Change") body.incomeChangePercent = incomePct;
			if (mode === "Expense Change") body.expenseChange = expenseDelta;
			if (mode === "Interest Rate Change") body.interestRate = rate;
			if (mode === "EMI / Tenure Change") {
				body.emi = emi;
				body.tenure = tenure;
			}
			if (mode === "New Obligation") body.newObligation = obligation;
			const r = await simulate(targetId, body);
			setResult(r);
			setHistory((h) => [r.savedSimulation, ...h]);
		} catch (e) {
			setError(e instanceof Error ? e.message : "Unable to run simulation.");
		} finally {
			setBusy(false);
		}
	}
	const presets = (values, value, set, suffix = "") => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
		className: "flex flex-wrap gap-2",
		children: values.map((v) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Button, {
			size: "sm",
			variant: value === v ? "default" : "outline",
			onClick: () => set(v),
			children: [
				v > 0 ? "+" : "",
				v,
				suffix
			]
		}, v))
	});
	const current = result?.current, sim = result?.simulated;
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "space-y-5",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Tabs, {
			value: mode,
			onValueChange: setMode,
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "overflow-x-auto",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(TabsList, {
					className: "h-auto min-w-max",
					children: modes.map((m) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)(TabsTrigger, {
						value: m,
						className: "py-2",
						children: m
					}, m))
				})
			}), modes.map((m) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)(TabsContent, {
				value: m,
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "grid gap-5 xl:grid-cols-[.75fr_1.25fr]",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Section, {
						title: m,
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "mb-4 text-sm text-muted-foreground",
								children: "Values are loaded from your current Financial Digital Twin."
							}),
							m === "Income Change" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [presets([
								-20,
								-10,
								0,
								10,
								20
							], incomePct, setIncomePct, "%"), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
								className: "mt-5 block text-xs font-bold",
								children: ["Custom percentage", /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
									type: "number",
									value: incomePct,
									onChange: (e) => setIncomePct(Number(e.target.value)),
									className: "mt-2 h-10 w-full rounded-md border px-3"
								})]
							})] }),
							m === "Expense Change" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [presets([
								5e3,
								1e4,
								-5e3,
								-1e4
							], expenseDelta, setExpenseDelta), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
								className: "mt-5 block text-xs font-bold",
								children: ["Custom monthly change", /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
									type: "number",
									value: expenseDelta,
									onChange: (e) => setExpenseDelta(Number(e.target.value)),
									className: "mt-2 h-10 w-full rounded-md border px-3"
								})]
							})] }),
							m === "Interest Rate Change" && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(import_jsx_runtime.Fragment, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
								className: "text-xs font-bold",
								children: ["Simulated interest rate", /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
									type: "number",
									step: ".1",
									value: rate,
									onChange: (e) => setRate(Number(e.target.value)),
									className: "mt-2 h-10 w-full rounded-md border px-3"
								})]
							}) }),
							m === "EMI / Tenure Change" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "space-y-5",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
									className: "block text-xs font-bold",
									children: ["Simulated monthly EMI", /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
										type: "number",
										value: emi,
										onChange: (e) => setEmi(Number(e.target.value)),
										className: "mt-2 h-10 w-full rounded-md border px-3"
									})]
								}) }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
									className: "block text-xs font-bold",
									children: ["Simulated remaining tenure (months)", /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
										type: "number",
										value: tenure,
										onChange: (e) => setTenure(Number(e.target.value)),
										className: "mt-2 h-10 w-full rounded-md border px-3"
									})]
								}) })]
							}),
							m === "New Obligation" && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
								className: "block text-xs font-bold",
								children: ["Additional monthly obligation", /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
									type: "number",
									value: obligation,
									onChange: (e) => setObligation(Number(e.target.value)),
									className: "mt-2 h-10 w-full rounded-md border px-3"
								})]
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
								disabled: busy,
								className: "mt-6 w-full",
								onClick: run,
								children: busy ? "Running simulation..." : manager ? "Run Manager Analysis" : "Run Simulation"
							}),
							error && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "mt-3 text-sm text-destructive",
								children: error
							})
						]
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, {
						title: "Estimated Financial Impact",
						children: !result ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "text-sm text-muted-foreground",
							children: "Run a scenario to see the current versus simulated state."
						}) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "grid grid-cols-2 gap-3 sm:grid-cols-4",
								children: [
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
										className: "text-xs text-muted-foreground",
										children: "Income"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
										className: "font-bold",
										children: money(sim.monthlyIncome)
									})] }),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
										className: "text-xs text-muted-foreground",
										children: "Available balance"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
										className: "font-bold",
										children: money(sim.metrics.availableBalance)
									})] }),
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)(FinancialHealthCard, {
										label: "Stress",
										value: sim.metrics.financialStress
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)(FinancialHealthCard, {
										label: "Risk",
										value: sim.metrics.repaymentRisk
									})
								]
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
								className: "mt-4",
								children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ComparisonChart, {
									current: current.currentEmi,
									simulated: sim.currentEmi
								})
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
								className: "mt-4 overflow-x-auto",
								children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("table", {
									className: "w-full text-left text-sm",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("thead", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tr", {
										className: "border-b",
										children: [
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
												className: "p-2",
												children: "Metric"
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", { children: "Current" }),
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", { children: "Simulated" }),
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", { children: "Change" })
										]
									}) }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("tbody", { children: [
										[
											"Income",
											current.monthlyIncome,
											sim.monthlyIncome
										],
										[
											"Expenses",
											current.monthlyExpenses,
											sim.monthlyExpenses
										],
										[
											"Obligations",
											current.otherObligations,
											sim.otherObligations
										],
										[
											"EMI",
											current.currentEmi,
											sim.currentEmi
										],
										[
											"Disposable Income",
											current.metrics.disposableIncome,
											sim.metrics.disposableIncome
										]
									].map(([k, a, b]) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tr", {
										className: "border-b",
										children: [
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
												className: "p-2 font-semibold",
												children: String(k)
											}),
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", { children: money(Number(a)) }),
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", { children: money(Number(b)) }),
											/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", { children: money(Number(b) - Number(a)) })
										]
									}, String(k))) })]
								})
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Button, {
								className: "mt-4",
								onClick: () => {},
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Save, {}), "Saved automatically to simulation history"]
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)(EstimateNote, {})
						] })
					})]
				})
			}, m))]
		}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(SimulationHistory, {
			items: history.map((s) => ({
				id: s.id,
				name: s.name || s.scenarioType,
				change: s.changeDescription || s.scenarioType,
				income: s.simulatedState?.income || 0,
				expenses: s.simulatedState?.expenses || 0,
				obligations: s.simulatedState?.obligations || 0,
				emi: s.simulatedState?.emi || 0,
				tenure: s.simulatedState?.tenure || 0,
				rate: s.simulatedState?.rate || 0,
				balance: s.simulatedState?.balance || 0,
				stress: s.impact?.financialStress || "—",
				risk: s.impact?.repaymentRisk || "—",
				total: s.estimatedTotalRepayment || 0
			})),
			onDelete: async (id) => {
				if (targetId) {
					await deleteSimulation(targetId, id);
					setHistory((h) => h.filter((x) => x.id !== id));
				}
			}
		})]
	});
}
//#endregion
export { SimulationWorkbench as t };
