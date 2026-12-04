import { i as __toESM } from "../_runtime.mjs";
import { c as getAuth, l as getCustomer, w as saveOnboarding } from "./api-kew5xspW.mjs";
import { u as require_react } from "../_libs/@floating-ui/react-dom+[...].mjs";
import { o as require_jsx_runtime } from "../_libs/@radix-ui/react-collection+[...].mjs";
import { _ as useNavigate } from "../_libs/@tanstack/react-router+[...].mjs";
import { A as CircleAlert, R as ArrowRight, c as Sparkles, k as CircleCheck, p as Plus, s as Trash2, u as ShieldCheck, z as ArrowLeft } from "../_libs/lucide-react.mjs";
import { _ as money, n as Button, p as Section, t as AppShell, u as PageHeader } from "./shell-rL5T2ZE0.mjs";
//#region node_modules/.nitro/vite/services/ssr/assets/customer.onboarding-C9M4AaYD.js
var import_react = /* @__PURE__ */ __toESM(require_react());
var import_jsx_runtime = require_jsx_runtime();
var EMPLOYMENT_TYPES = [
	"Salaried",
	"Self-Employed",
	"Business Owner",
	"Freelancer",
	"Student",
	"Retired",
	"Other"
];
var LOAN_TYPES = [
	"Home Loan",
	"Personal Loan",
	"Car Loan",
	"Education Loan",
	"Credit Card",
	"Other"
];
var GOAL_CATEGORIES = [
	"House Purchase",
	"Vehicle Purchase",
	"Higher Education",
	"Emergency Fund",
	"Retirement",
	"Debt Repayment",
	"Investment Growth",
	"Other"
];
function CustomerOnboarding() {
	const nav = useNavigate();
	const auth = getAuth();
	const customerId = auth?.customerId || auth?.userId || "";
	const [step, setStep] = (0, import_react.useState)(1);
	const [loading, setLoading] = (0, import_react.useState)(false);
	const [submitting, setSubmitting] = (0, import_react.useState)(false);
	const [error, setError] = (0, import_react.useState)("");
	const [successModal, setSuccessModal] = (0, import_react.useState)(false);
	const [fullName, setFullName] = (0, import_react.useState)(auth?.displayName || "");
	const [email, setEmail] = (0, import_react.useState)("");
	const [contact, setContact] = (0, import_react.useState)("");
	const [dob, setDob] = (0, import_react.useState)("1992-05-15");
	const [employmentType, setEmploymentType] = (0, import_react.useState)("Salaried");
	const [occupation, setOccupation] = (0, import_react.useState)("Software Engineer");
	const [city, setCity] = (0, import_react.useState)("Mumbai");
	const [primaryMonthlyIncome, setPrimaryMonthlyIncome] = (0, import_react.useState)(75e3);
	const [otherMonthlyIncome, setOtherMonthlyIncome] = (0, import_react.useState)(0);
	const [incomeFrequency, setIncomeFrequency] = (0, import_react.useState)("Monthly");
	const [incomeStability, setIncomeStability] = (0, import_react.useState)("Stable");
	const [rentExpenses, setRentExpenses] = (0, import_react.useState)(15e3);
	const [foodExpenses, setFoodExpenses] = (0, import_react.useState)(8e3);
	const [utilitiesExpenses, setUtilitiesExpenses] = (0, import_react.useState)(3e3);
	const [transportExpenses, setTransportExpenses] = (0, import_react.useState)(3e3);
	const [healthcareExpenses, setHealthcareExpenses] = (0, import_react.useState)(1500);
	const [educationExpenses, setEducationExpenses] = (0, import_react.useState)(0);
	const [entertainmentExpenses, setEntertainmentExpenses] = (0, import_react.useState)(2500);
	const [otherExpenses, setOtherExpenses] = (0, import_react.useState)(1e3);
	const [hasExistingLoans, setHasExistingLoans] = (0, import_react.useState)(true);
	const [loansList, setLoansList] = (0, import_react.useState)([{
		id: "1",
		loanType: "Personal Loan",
		outstandingPrincipal: 3e5,
		interestRate: 11.5,
		monthlyEmi: 18e3,
		remainingTenure: 24
	}]);
	const [familySupportObligation, setFamilySupportObligation] = (0, import_react.useState)(5e3);
	const [insuranceObligation, setInsuranceObligation] = (0, import_react.useState)(2e3);
	const [educationObligation, setEducationObligation] = (0, import_react.useState)(0);
	const [otherObligationsBreakdown, setOtherObligationsBreakdown] = (0, import_react.useState)(1e3);
	const [availableBalance, setAvailableBalance] = (0, import_react.useState)(45e3);
	const [savings, setSavings] = (0, import_react.useState)(12e4);
	const [emergencyFund, setEmergencyFund] = (0, import_react.useState)(6e4);
	const [investments, setInvestments] = (0, import_react.useState)(5e4);
	const [goalsList, setGoalsList] = (0, import_react.useState)([{
		id: "1",
		goalType: "Emergency Fund",
		targetAmount: 15e4,
		targetDate: "2027-12-31",
		monthlyContribution: 5e3
	}]);
	(0, import_react.useEffect)(() => {
		if (customerId) getCustomer(customerId).then((c) => {
			if (c.name) setFullName(c.name);
			if (c.email) setEmail(c.email);
			if (c.contact) setContact(c.contact);
		}).catch(() => {});
	}, [customerId]);
	const totalIncome = Math.max(0, primaryMonthlyIncome) + Math.max(0, otherMonthlyIncome);
	const totalExpenses = Math.max(0, rentExpenses) + Math.max(0, foodExpenses) + Math.max(0, utilitiesExpenses) + Math.max(0, transportExpenses) + Math.max(0, healthcareExpenses) + Math.max(0, educationExpenses) + Math.max(0, entertainmentExpenses) + Math.max(0, otherExpenses);
	const totalEmi = hasExistingLoans ? loansList.reduce((acc, l) => acc + Math.max(0, l.monthlyEmi), 0) : 0;
	const totalObligations = Math.max(0, familySupportObligation) + Math.max(0, insuranceObligation) + Math.max(0, educationObligation) + Math.max(0, otherObligationsBreakdown);
	const disposableIncome = totalIncome - (totalExpenses + totalEmi + totalObligations);
	function validateCurrentStep() {
		setError("");
		if (step === 1) {
			if (!fullName.trim()) {
				setError("Full name is required");
				return false;
			}
			if (!email.trim() || !email.includes("@")) {
				setError("Valid email address is required");
				return false;
			}
			if (!contact.trim()) {
				setError("Mobile contact number is required");
				return false;
			}
			if (!city.trim()) {
				setError("City is required");
				return false;
			}
		}
		if (step === 2) {
			if (primaryMonthlyIncome < 0 || otherMonthlyIncome < 0) {
				setError("Income amounts cannot be negative");
				return false;
			}
			if (totalIncome <= 0) {
				setError("Total monthly income must be greater than zero");
				return false;
			}
		}
		if (step === 3) {
			if ([
				rentExpenses,
				foodExpenses,
				utilitiesExpenses,
				transportExpenses,
				healthcareExpenses,
				educationExpenses,
				entertainmentExpenses,
				otherExpenses
			].some((v) => v < 0)) {
				setError("Expense values cannot be negative");
				return false;
			}
		}
		if (step === 4 && hasExistingLoans) for (const l of loansList) {
			if (l.outstandingPrincipal < 0 || l.monthlyEmi < 0) {
				setError("Loan balance and EMI cannot be negative");
				return false;
			}
			if (l.interestRate < 0 || l.interestRate > 100) {
				setError("Interest rate must be between 0% and 100%");
				return false;
			}
			if (l.remainingTenure < 1) {
				setError("Remaining tenure must be at least 1 month");
				return false;
			}
		}
		if (step === 5) {
			if ([
				familySupportObligation,
				insuranceObligation,
				educationObligation,
				otherObligationsBreakdown
			].some((v) => v < 0)) {
				setError("Obligation values cannot be negative");
				return false;
			}
		}
		if (step === 6) {
			if ([
				availableBalance,
				savings,
				emergencyFund,
				investments
			].some((v) => v < 0)) {
				setError("Balance and savings values cannot be negative");
				return false;
			}
		}
		if (step === 7) {
			for (const g of goalsList) if (g.targetAmount < 0 || g.monthlyContribution < 0) {
				setError("Goal target amount and monthly contribution cannot be negative");
				return false;
			}
		}
		return true;
	}
	function handleNext() {
		if (validateCurrentStep()) setStep((prev) => Math.min(8, prev + 1));
	}
	function handleBack() {
		setError("");
		setStep((prev) => Math.max(1, prev - 1));
	}
	function addLoan() {
		setLoansList((prev) => [...prev, {
			id: String(Date.now()),
			loanType: "Personal Loan",
			outstandingPrincipal: 1e5,
			interestRate: 12,
			monthlyEmi: 5e3,
			remainingTenure: 24
		}]);
	}
	function removeLoan(id) {
		setLoansList((prev) => prev.filter((l) => l.id !== id));
	}
	function addGoal() {
		setGoalsList((prev) => [...prev, {
			id: String(Date.now()),
			goalType: "Investment Growth",
			targetAmount: 2e5,
			targetDate: "2028-12-31",
			monthlyContribution: 5e3
		}]);
	}
	function removeGoal(id) {
		setGoalsList((prev) => prev.filter((g) => g.id !== id));
	}
	async function handleSubmit() {
		if (!validateCurrentStep()) return;
		setSubmitting(true);
		setError("");
		const payload = {
			customerId,
			fullName: fullName.trim(),
			email: email.trim(),
			contact: contact.trim(),
			dob,
			employmentType,
			occupation,
			city,
			primaryMonthlyIncome,
			otherMonthlyIncome,
			incomeFrequency,
			incomeStability,
			rentExpenses,
			foodExpenses,
			utilitiesExpenses,
			transportExpenses,
			healthcareExpenses,
			educationExpenses,
			entertainmentExpenses,
			otherExpenses,
			hasExistingLoans,
			loansList: hasExistingLoans ? loansList.map(({ id, ...rest }) => rest) : [],
			familySupportObligation,
			insuranceObligation,
			educationObligation,
			otherObligationsBreakdown,
			availableBalance,
			savings,
			emergencyFund,
			investments,
			goalsList: goalsList.map(({ id, ...rest }) => rest)
		};
		try {
			await saveOnboarding(customerId, payload);
			setSuccessModal(true);
			setTimeout(() => {
				nav({ to: "/customer/dashboard" });
			}, 2e3);
		} catch (err) {
			setError(err instanceof Error ? err.message : "Failed to create Financial Digital Twin.");
		} finally {
			setSubmitting(false);
		}
	}
	const stepsList = [
		"Profile",
		"Income",
		"Expenses",
		"Loans",
		"Obligations",
		"Savings",
		"Goals",
		"Review"
	];
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "mx-auto max-w-4xl space-y-6 pb-12",
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)(PageHeader, {
				title: "New Customer Financial Onboarding",
				subtitle: "Provide your financial baseline to initialize your personalized Financial Digital Twin.",
				action: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex items-center gap-2 rounded-full bg-secondary px-3 py-1 text-xs font-semibold text-primary",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sparkles, { className: "size-3.5" }),
						" Step ",
						step,
						" of 8: ",
						stepsList[step - 1]
					]
				})
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "overflow-x-auto rounded-xl border bg-card p-4 shadow-sm",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: "flex items-center justify-between min-w-[600px] text-xs font-medium",
					children: stepsList.map((stName, idx) => {
						const stNum = idx + 1;
						const isDone = stNum < step;
						const isCurrent = stNum === step;
						return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex flex-1 items-center",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								onClick: () => {
									if (stNum < step) setStep(stNum);
								},
								className: `flex cursor-pointer items-center gap-2 ${isCurrent ? "font-bold text-primary" : isDone ? "text-muted-foreground hover:text-foreground" : "text-muted-foreground/50"}`,
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
									className: `grid size-7 place-items-center rounded-full text-xs font-bold transition-all ${isCurrent ? "bg-primary text-primary-foreground shadow" : isDone ? "bg-primary/20 text-primary" : "bg-muted text-muted-foreground"}`,
									children: isDone ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(CircleCheck, { className: "size-4" }) : stNum
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
									className: "hidden sm:inline",
									children: stName
								})]
							}), idx < stepsList.length - 1 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", { className: `mx-2 h-0.5 flex-1 ${stNum < step ? "bg-primary/40" : "bg-muted"}` })]
						}, stName);
					})
				})
			}),
			error && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "flex items-center gap-3 rounded-lg border border-destructive/50 bg-destructive/10 p-4 text-sm font-medium text-destructive",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(CircleAlert, { className: "size-5 shrink-0" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: error })]
			}),
			step === 1 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Section, {
				title: "Step 1: Personal & Employment Profile",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					className: "mb-4 text-sm text-muted-foreground",
					children: "Basic personal and employment details to link with your customer account."
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "grid gap-4 sm:grid-cols-2",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
							className: "text-xs font-bold text-muted-foreground",
							children: "Full Name *"
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
							type: "text",
							value: fullName,
							onChange: (e) => setFullName(e.target.value),
							className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm",
							placeholder: "e.g. Ramesh Kumar"
						})] }),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
							className: "text-xs font-bold text-muted-foreground",
							children: "Email Address *"
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
							type: "email",
							value: email,
							onChange: (e) => setEmail(e.target.value),
							className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm",
							placeholder: "e.g. ramesh@example.com"
						})] }),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
							className: "text-xs font-bold text-muted-foreground",
							children: "Mobile Contact Number *"
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
							type: "text",
							value: contact,
							onChange: (e) => setContact(e.target.value),
							className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm",
							placeholder: "e.g. +91 98765 43210"
						})] }),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
							className: "text-xs font-bold text-muted-foreground",
							children: "Date of Birth *"
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
							type: "date",
							value: dob,
							onChange: (e) => setDob(e.target.value),
							className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
						})] }),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
							className: "text-xs font-bold text-muted-foreground",
							children: "Employment Type *"
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("select", {
							value: employmentType,
							onChange: (e) => setEmploymentType(e.target.value),
							className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm",
							children: EMPLOYMENT_TYPES.map((t) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
								value: t,
								children: t
							}, t))
						})] }),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
							className: "text-xs font-bold text-muted-foreground",
							children: "Occupation / Designation"
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
							type: "text",
							value: occupation,
							onChange: (e) => setOccupation(e.target.value),
							className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm",
							placeholder: "e.g. Data Analyst"
						})] }),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
							className: "text-xs font-bold text-muted-foreground",
							children: "City *"
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
							type: "text",
							value: city,
							onChange: (e) => setCity(e.target.value),
							className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm",
							placeholder: "e.g. Bengaluru"
						})] })
					]
				})]
			}),
			step === 2 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Section, {
				title: "Step 2: Monthly Income Baseline",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "mb-4 text-sm text-muted-foreground",
						children: "Specify your regular primary monthly earnings and any secondary income streams."
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "grid gap-4 sm:grid-cols-2",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
								className: "text-xs font-bold text-muted-foreground",
								children: "Primary Monthly Income (₹) *"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								type: "number",
								min: "0",
								value: primaryMonthlyIncome,
								onChange: (e) => setPrimaryMonthlyIncome(Number(e.target.value)),
								className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm font-semibold"
							})] }),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
								className: "text-xs font-bold text-muted-foreground",
								children: "Other / Secondary Monthly Income (₹)"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								type: "number",
								min: "0",
								value: otherMonthlyIncome,
								onChange: (e) => setOtherMonthlyIncome(Number(e.target.value)),
								className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm font-semibold"
							})] }),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
								className: "text-xs font-bold text-muted-foreground",
								children: "Income Frequency"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("select", {
								value: incomeFrequency,
								onChange: (e) => setIncomeFrequency(e.target.value),
								className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm",
								children: [
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
										value: "Monthly",
										children: "Monthly"
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
										value: "Bi-weekly",
										children: "Bi-weekly"
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
										value: "Weekly",
										children: "Weekly"
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
										value: "Annual",
										children: "Annual"
									})
								]
							})] }),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
								className: "text-xs font-bold text-muted-foreground",
								children: "Income Stability"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("select", {
								value: incomeStability,
								onChange: (e) => setIncomeStability(e.target.value),
								className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm",
								children: [
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
										value: "Stable",
										children: "Stable / Permanent Salary"
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
										value: "Variable",
										children: "Variable / Commission-based"
									}),
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
										value: "Contractual",
										children: "Contractual / Project-based"
									})
								]
							})] })
						]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						className: "mt-6 rounded-lg border bg-secondary/50 p-4",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex justify-between text-sm",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: "font-semibold text-muted-foreground",
								children: "Total Monthly Income"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: "font-extrabold text-primary text-base",
								children: money(totalIncome)
							})]
						})
					})
				]
			}),
			step === 3 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Section, {
				title: "Step 3: Categorized Monthly Expenses",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "mb-4 text-sm text-muted-foreground",
						children: "Break down your regular living expenses to establish your expense baseline."
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "grid gap-4 sm:grid-cols-2 md:grid-cols-4",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
								className: "text-xs font-bold text-muted-foreground",
								children: "Rent / Housing (₹)"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								type: "number",
								min: "0",
								value: rentExpenses,
								onChange: (e) => setRentExpenses(Number(e.target.value)),
								className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
							})] }),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
								className: "text-xs font-bold text-muted-foreground",
								children: "Food & Groceries (₹)"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								type: "number",
								min: "0",
								value: foodExpenses,
								onChange: (e) => setFoodExpenses(Number(e.target.value)),
								className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
							})] }),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
								className: "text-xs font-bold text-muted-foreground",
								children: "Utilities & Bills (₹)"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								type: "number",
								min: "0",
								value: utilitiesExpenses,
								onChange: (e) => setUtilitiesExpenses(Number(e.target.value)),
								className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
							})] }),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
								className: "text-xs font-bold text-muted-foreground",
								children: "Transport & Fuel (₹)"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								type: "number",
								min: "0",
								value: transportExpenses,
								onChange: (e) => setTransportExpenses(Number(e.target.value)),
								className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
							})] }),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
								className: "text-xs font-bold text-muted-foreground",
								children: "Healthcare & Medical (₹)"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								type: "number",
								min: "0",
								value: healthcareExpenses,
								onChange: (e) => setHealthcareExpenses(Number(e.target.value)),
								className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
							})] }),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
								className: "text-xs font-bold text-muted-foreground",
								children: "Education (₹)"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								type: "number",
								min: "0",
								value: educationExpenses,
								onChange: (e) => setEducationExpenses(Number(e.target.value)),
								className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
							})] }),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
								className: "text-xs font-bold text-muted-foreground",
								children: "Entertainment (₹)"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								type: "number",
								min: "0",
								value: entertainmentExpenses,
								onChange: (e) => setEntertainmentExpenses(Number(e.target.value)),
								className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
							})] }),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
								className: "text-xs font-bold text-muted-foreground",
								children: "Other Expenses (₹)"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								type: "number",
								min: "0",
								value: otherExpenses,
								onChange: (e) => setOtherExpenses(Number(e.target.value)),
								className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
							})] })
						]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						className: "mt-6 rounded-lg border bg-secondary/50 p-4",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex justify-between text-sm",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: "font-semibold text-muted-foreground",
								children: "Total Monthly Expenses"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: "font-extrabold text-foreground text-base",
								children: money(totalExpenses)
							})]
						})
					})
				]
			}),
			step === 4 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Section, {
				title: "Step 4: Existing Loans & Monthly EMIs",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "mb-4 text-sm text-muted-foreground",
						children: "Do you currently have active loans or credit commitments?"
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "mb-5 flex items-center gap-6",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
							className: "flex cursor-pointer items-center gap-2 text-sm font-semibold",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								type: "radio",
								name: "loansCheck",
								checked: hasExistingLoans,
								onChange: () => setHasExistingLoans(true),
								className: "size-4 text-primary"
							}), "Yes, I have existing loans / EMIs"]
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
							className: "flex cursor-pointer items-center gap-2 text-sm font-semibold",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								type: "radio",
								name: "loansCheck",
								checked: !hasExistingLoans,
								onChange: () => setHasExistingLoans(false),
								className: "size-4 text-primary"
							}), "No existing loans"]
						})]
					}),
					hasExistingLoans && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "space-y-4",
						children: [loansList.map((loan, index) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "rounded-lg border bg-card p-4 shadow-sm space-y-3",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "flex items-center justify-between",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
									className: "text-xs font-bold uppercase tracking-wider text-muted-foreground",
									children: ["Loan #", index + 1]
								}), loansList.length > 1 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Button, {
									size: "sm",
									variant: "ghost",
									className: "h-7 text-destructive hover:bg-destructive/10",
									onClick: () => removeLoan(loan.id),
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Trash2, { className: "size-3.5 mr-1" }), " Remove"]
								})]
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "grid gap-3 sm:grid-cols-2 md:grid-cols-5",
								children: [
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
										className: "text-xs font-bold text-muted-foreground",
										children: "Loan Type"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("select", {
										value: loan.loanType,
										onChange: (e) => {
											const val = e.target.value;
											setLoansList((prev) => prev.map((item) => item.id === loan.id ? {
												...item,
												loanType: val
											} : item));
										},
										className: "mt-1 h-9 w-full rounded-md border bg-background px-2 text-xs",
										children: LOAN_TYPES.map((t) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
											value: t,
											children: t
										}, t))
									})] }),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
										className: "text-xs font-bold text-muted-foreground",
										children: "Outstanding (₹)"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
										type: "number",
										min: "0",
										value: loan.outstandingPrincipal,
										onChange: (e) => {
											const val = Number(e.target.value);
											setLoansList((prev) => prev.map((item) => item.id === loan.id ? {
												...item,
												outstandingPrincipal: val
											} : item));
										},
										className: "mt-1 h-9 w-full rounded-md border bg-background px-2 text-xs"
									})] }),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
										className: "text-xs font-bold text-muted-foreground",
										children: "Interest Rate (%)"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
										type: "number",
										step: "0.1",
										min: "0",
										max: "100",
										value: loan.interestRate,
										onChange: (e) => {
											const val = Number(e.target.value);
											setLoansList((prev) => prev.map((item) => item.id === loan.id ? {
												...item,
												interestRate: val
											} : item));
										},
										className: "mt-1 h-9 w-full rounded-md border bg-background px-2 text-xs"
									})] }),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
										className: "text-xs font-bold text-muted-foreground",
										children: "Monthly EMI (₹)"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
										type: "number",
										min: "0",
										value: loan.monthlyEmi,
										onChange: (e) => {
											const val = Number(e.target.value);
											setLoansList((prev) => prev.map((item) => item.id === loan.id ? {
												...item,
												monthlyEmi: val
											} : item));
										},
										className: "mt-1 h-9 w-full rounded-md border bg-background px-2 text-xs font-bold"
									})] }),
									/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
										className: "text-xs font-bold text-muted-foreground",
										children: "Remaining (mo)"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
										type: "number",
										min: "1",
										value: loan.remainingTenure,
										onChange: (e) => {
											const val = Number(e.target.value);
											setLoansList((prev) => prev.map((item) => item.id === loan.id ? {
												...item,
												remainingTenure: val
											} : item));
										},
										className: "mt-1 h-9 w-full rounded-md border bg-background px-2 text-xs"
									})] })
								]
							})]
						}, loan.id)), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Button, {
							size: "sm",
							variant: "outline",
							onClick: addLoan,
							className: "mt-2",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Plus, { className: "size-4 mr-1" }), " Add Another Loan"]
						})]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						className: "mt-6 rounded-lg border bg-secondary/50 p-4",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex justify-between text-sm",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: "font-semibold text-muted-foreground",
								children: "Total Monthly EMI Obligations"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: "font-extrabold text-foreground text-base",
								children: money(totalEmi)
							})]
						})
					})
				]
			}),
			step === 5 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Section, {
				title: "Step 5: Other Recurring Obligations",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "mb-4 text-sm text-muted-foreground",
						children: "Include recurring monthly commitments such as family support or insurance premiums."
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "grid gap-4 sm:grid-cols-2 md:grid-cols-4",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
								className: "text-xs font-bold text-muted-foreground",
								children: "Family Support (₹)"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								type: "number",
								min: "0",
								value: familySupportObligation,
								onChange: (e) => setFamilySupportObligation(Number(e.target.value)),
								className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
							})] }),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
								className: "text-xs font-bold text-muted-foreground",
								children: "Insurance Premiums (₹)"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								type: "number",
								min: "0",
								value: insuranceObligation,
								onChange: (e) => setInsuranceObligation(Number(e.target.value)),
								className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
							})] }),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
								className: "text-xs font-bold text-muted-foreground",
								children: "Education Obligations (₹)"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								type: "number",
								min: "0",
								value: educationObligation,
								onChange: (e) => setEducationObligation(Number(e.target.value)),
								className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
							})] }),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
								className: "text-xs font-bold text-muted-foreground",
								children: "Other Recurring Obligations (₹)"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								type: "number",
								min: "0",
								value: otherObligationsBreakdown,
								onChange: (e) => setOtherObligationsBreakdown(Number(e.target.value)),
								className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
							})] })
						]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						className: "mt-6 rounded-lg border bg-secondary/50 p-4",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex justify-between text-sm",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: "font-semibold text-muted-foreground",
								children: "Total Other Monthly Obligations"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: "font-extrabold text-foreground text-base",
								children: money(totalObligations)
							})]
						})
					})
				]
			}),
			step === 6 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Section, {
				title: "Step 6: Liquid Savings & Assets",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					className: "mb-4 text-sm text-muted-foreground",
					children: "Current liquid balances and financial safety nets available."
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "grid gap-4 sm:grid-cols-2 md:grid-cols-4",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
							className: "text-xs font-bold text-muted-foreground",
							children: "Available Bank Balance (₹)"
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
							type: "number",
							min: "0",
							value: availableBalance,
							onChange: (e) => setAvailableBalance(Number(e.target.value)),
							className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm font-semibold"
						})] }),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
							className: "text-xs font-bold text-muted-foreground",
							children: "Total Savings (₹)"
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
							type: "number",
							min: "0",
							value: savings,
							onChange: (e) => setSavings(Number(e.target.value)),
							className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
						})] }),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
							className: "text-xs font-bold text-muted-foreground",
							children: "Emergency Reserve (₹)"
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
							type: "number",
							min: "0",
							value: emergencyFund,
							onChange: (e) => setEmergencyFund(Number(e.target.value)),
							className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
						})] }),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
							className: "text-xs font-bold text-muted-foreground",
							children: "Investments (Mutual Funds, Stocks) (₹)"
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
							type: "number",
							min: "0",
							value: investments,
							onChange: (e) => setInvestments(Number(e.target.value)),
							className: "mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
						})] })
					]
				})]
			}),
			step === 7 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Section, {
				title: "Step 7: Financial Goals & Targets",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					className: "mb-4 text-sm text-muted-foreground",
					children: "Set major financial milestones you wish to plan for."
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "space-y-4",
					children: [goalsList.map((g, idx) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "rounded-lg border bg-card p-4 shadow-sm space-y-3",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex items-center justify-between",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
								className: "text-xs font-bold uppercase tracking-wider text-muted-foreground",
								children: ["Goal #", idx + 1]
							}), goalsList.length > 1 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Button, {
								size: "sm",
								variant: "ghost",
								className: "h-7 text-destructive hover:bg-destructive/10",
								onClick: () => removeGoal(g.id),
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Trash2, { className: "size-3.5 mr-1" }), " Remove"]
							})]
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "grid gap-3 sm:grid-cols-2 md:grid-cols-4",
							children: [
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
									className: "text-xs font-bold text-muted-foreground",
									children: "Goal Category"
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("select", {
									value: g.goalType,
									onChange: (e) => {
										const val = e.target.value;
										setGoalsList((prev) => prev.map((item) => item.id === g.id ? {
											...item,
											goalType: val
										} : item));
									},
									className: "mt-1 h-9 w-full rounded-md border bg-background px-2 text-xs",
									children: GOAL_CATEGORIES.map((c) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("option", {
										value: c,
										children: c
									}, c))
								})] }),
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
									className: "text-xs font-bold text-muted-foreground",
									children: "Target Amount (₹)"
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
									type: "number",
									min: "0",
									value: g.targetAmount,
									onChange: (e) => {
										const val = Number(e.target.value);
										setGoalsList((prev) => prev.map((item) => item.id === g.id ? {
											...item,
											targetAmount: val
										} : item));
									},
									className: "mt-1 h-9 w-full rounded-md border bg-background px-2 text-xs"
								})] }),
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
									className: "text-xs font-bold text-muted-foreground",
									children: "Target Date"
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
									type: "date",
									value: g.targetDate,
									onChange: (e) => {
										const val = e.target.value;
										setGoalsList((prev) => prev.map((item) => item.id === g.id ? {
											...item,
											targetDate: val
										} : item));
									},
									className: "mt-1 h-9 w-full rounded-md border bg-background px-2 text-xs"
								})] }),
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("label", {
									className: "text-xs font-bold text-muted-foreground",
									children: "Monthly Contribution (₹)"
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
									type: "number",
									min: "0",
									value: g.monthlyContribution,
									onChange: (e) => {
										const val = Number(e.target.value);
										setGoalsList((prev) => prev.map((item) => item.id === g.id ? {
											...item,
											monthlyContribution: val
										} : item));
									},
									className: "mt-1 h-9 w-full rounded-md border bg-background px-2 text-xs"
								})] })
							]
						})]
					}, g.id)), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Button, {
						size: "sm",
						variant: "outline",
						onClick: addGoal,
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Plus, { className: "size-4 mr-1" }), " Add Another Financial Goal"]
					})]
				})]
			}),
			step === 8 && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Section, {
				title: "Step 8: Review & Initialize Digital Twin",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "mb-4 text-sm text-muted-foreground",
						children: "Please review your financial summary before generating your Financial Digital Twin."
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "grid gap-4 sm:grid-cols-3",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "rounded-lg border bg-card p-4",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
									className: "text-xs font-bold text-muted-foreground",
									children: "Total Monthly Income"
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
									className: "mt-1 text-xl font-extrabold text-primary",
									children: money(totalIncome)
								})]
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "rounded-lg border bg-card p-4",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
									className: "text-xs font-bold text-muted-foreground",
									children: "Total Outflows (Expenses + EMI + Obligations)"
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
									className: "mt-1 text-xl font-extrabold text-foreground",
									children: money(totalExpenses + totalEmi + totalObligations)
								})]
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
								className: "rounded-lg border bg-card p-4",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
									className: "text-xs font-bold text-muted-foreground",
									children: "Calculated Net Disposable Income"
								}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
									className: `mt-1 text-xl font-extrabold ${disposableIncome >= 0 ? "text-emerald-600" : "text-destructive"}`,
									children: money(disposableIncome)
								})]
							})
						]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "mt-6 rounded-lg border bg-card p-5 space-y-4",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h4", {
							className: "text-sm font-extrabold",
							children: "Detailed Summary Breakdown"
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "grid gap-3 text-sm sm:grid-cols-2",
							children: [
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex justify-between border-b pb-2",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
										className: "text-muted-foreground",
										children: "Customer:"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
										className: "font-semibold",
										children: [
											fullName,
											" (",
											city,
											")"
										]
									})]
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex justify-between border-b pb-2",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
										className: "text-muted-foreground",
										children: "Employment:"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
										className: "font-semibold",
										children: [
											employmentType,
											" · ",
											occupation
										]
									})]
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex justify-between border-b pb-2",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
										className: "text-muted-foreground",
										children: "Monthly Expenses:"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
										className: "font-semibold",
										children: money(totalExpenses)
									})]
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex justify-between border-b pb-2",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
										className: "text-muted-foreground",
										children: "Monthly EMI:"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
										className: "font-semibold",
										children: money(totalEmi)
									})]
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex justify-between border-b pb-2",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
										className: "text-muted-foreground",
										children: "Other Obligations:"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
										className: "font-semibold",
										children: money(totalObligations)
									})]
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex justify-between border-b pb-2",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
										className: "text-muted-foreground",
										children: "Available Bank Balance:"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
										className: "font-semibold",
										children: money(availableBalance)
									})]
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex justify-between border-b pb-2",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
										className: "text-muted-foreground",
										children: "Savings & Emergency Reserve:"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
										className: "font-semibold",
										children: money(savings + emergencyFund)
									})]
								}),
								/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
									className: "flex justify-between border-b pb-2",
									children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
										className: "text-muted-foreground",
										children: "Active Loans Count:"
									}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
										className: "font-semibold",
										children: hasExistingLoans ? loansList.length : 0
									})]
								})
							]
						})]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "mt-6 rounded-lg border bg-emerald-500/10 border-emerald-500/30 p-4 flex items-start gap-3",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(ShieldCheck, { className: "size-5 text-emerald-600 mt-0.5 shrink-0" }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "text-xs text-emerald-900 dark:text-emerald-200",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
								className: "font-bold text-sm",
								children: "Bank-grade Data Security Guarantee"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
								className: "mt-0.5",
								children: [
									"Your financial baseline is stored securely in your private bank record. We will ",
									/* @__PURE__ */ (0, import_jsx_runtime.jsx)("strong", { children: "never" }),
									" ask you for bank passwords, UPI PINs, debit/credit card PINs, OTPs, or secret credentials."
								]
							})]
						})]
					})
				]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "flex items-center justify-between border-t pt-4",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Button, {
					variant: "outline",
					onClick: handleBack,
					disabled: step === 1 || submitting,
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(ArrowLeft, { className: "size-4 mr-1" }), " Previous Step"]
				}), step < 8 ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Button, {
					onClick: handleNext,
					children: ["Continue ", /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ArrowRight, { className: "size-4 ml-1" })]
				}) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Button, {
					disabled: submitting,
					onClick: handleSubmit,
					className: "bg-emerald-600 hover:bg-emerald-700 text-white font-bold",
					children: [submitting ? "Building Digital Twin..." : "Create Financial Digital Twin", /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Sparkles, { className: "size-4 ml-2" })]
				})]
			}),
			successModal && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "fixed inset-0 z-50 grid place-items-center bg-background/80 backdrop-blur-sm",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "w-full max-w-md rounded-2xl border bg-card p-6 shadow-2xl text-center space-y-4",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
							className: "mx-auto grid size-16 place-items-center rounded-full bg-emerald-500/10 text-emerald-600",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(CircleCheck, { className: "size-10 animate-bounce" })
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
							className: "text-xl font-extrabold",
							children: "Financial Digital Twin Created!"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "text-sm text-muted-foreground",
							children: "Your financial baseline has been analyzed and stored in your Digital Twin. Redirecting you to your Customer Dashboard..."
						})
					]
				})
			})
		]
	});
}
var SplitComponent = () => /* @__PURE__ */ (0, import_jsx_runtime.jsx)(AppShell, {
	role: "customer",
	children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(CustomerOnboarding, {})
});
//#endregion
export { SplitComponent as component };
