import { i as __toESM } from "../_runtime.mjs";
import { C as requestModification, E as setAuth, S as registerCustomer, T as sendMessage, a as createNegotiation, d as getHistory, f as getNegotiation, g as login, h as getTwin, m as getProfile, n as api, p as getOnboardingStatus, t as acceptProposal, u as getGoals, x as myNegotiations } from "./api-kew5xspW.mjs";
import { u as require_react } from "../_libs/@floating-ui/react-dom+[...].mjs";
import { o as require_jsx_runtime } from "../_libs/@radix-ui/react-collection+[...].mjs";
import { n as useBanking } from "./store-DEU4FpA0.mjs";
import { _ as useNavigate, g as Link, v as useParams } from "../_libs/@tanstack/react-router+[...].mjs";
import { C as GitCompareArrows, P as ChartLine, R as ArrowRight, k as CircleCheck, n as WalletCards, o as UserPlus, r as Users, t as X, u as ShieldCheck, x as IndianRupee, y as Landmark } from "../_libs/lucide-react.mjs";
import { a as DialogOverlay$1, i as DialogDescription$1, n as DialogClose, o as DialogPortal$1, r as DialogContent$1, s as DialogTitle$1, t as Dialog$1 } from "../_libs/@radix-ui/react-dialog+[...].mjs";
import { _ as money, a as DigitalTwinFlow, c as FinancialMetricCard, d as ProposalCard, f as ProposalVersionHistory, g as cn, h as StatusBadge, i as ConversationThread, l as NegotiationTimeline, n as Button, o as EstimateNote, p as Section, r as ComparisonChart, s as FinancialHealthCard, t as AppShell, u as PageHeader } from "./shell-rL5T2ZE0.mjs";
import { t as SimulationWorkbench } from "./simulator-DQYEB01p.mjs";
//#region node_modules/.nitro/vite/services/ssr/assets/customer-pages-4wwuXghE.js
var import_react = /* @__PURE__ */ __toESM(require_react());
var import_jsx_runtime = require_jsx_runtime();
var Dialog = Dialog$1;
var DialogPortal = DialogPortal$1;
var DialogOverlay = import_react.forwardRef(({ className, ...props }, ref) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)(DialogOverlay$1, {
	ref,
	className: cn("fixed inset-0 z-50 bg-black/80  data-[state=open]:animate-in data-[state=closed]:animate-out data-[state=closed]:fade-out-0 data-[state=open]:fade-in-0", className),
	...props
}));
DialogOverlay.displayName = DialogOverlay$1.displayName;
var DialogContent = import_react.forwardRef(({ className, children, ...props }, ref) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(DialogPortal, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(DialogOverlay, {}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(DialogContent$1, {
	ref,
	className: cn("fixed left-[50%] top-[50%] z-50 grid w-full max-w-lg translate-x-[-50%] translate-y-[-50%] gap-4 border bg-background p-6 shadow-lg duration-200 data-[state=open]:animate-in data-[state=closed]:animate-out data-[state=closed]:fade-out-0 data-[state=open]:fade-in-0 data-[state=closed]:zoom-out-95 data-[state=open]:zoom-in-95 sm:rounded-lg", className),
	...props,
	children: [children, /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(DialogClose, {
		className: "absolute right-4 top-4 rounded-sm opacity-70 ring-offset-background cursor-pointer transition-opacity hover:opacity-100 focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-2 disabled:pointer-events-none data-[state=open]:bg-accent data-[state=open]:text-muted-foreground",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(X, { className: "h-4 w-4" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
			className: "sr-only",
			children: "Close"
		})]
	})]
})] }));
DialogContent.displayName = DialogContent$1.displayName;
var DialogHeader = ({ className, ...props }) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
	className: cn("flex flex-col space-y-1.5 text-center sm:text-left", className),
	...props
});
DialogHeader.displayName = "DialogHeader";
var DialogFooter = ({ className, ...props }) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
	className: cn("flex flex-col-reverse sm:flex-row sm:justify-end sm:space-x-2", className),
	...props
});
DialogFooter.displayName = "DialogFooter";
var DialogTitle = import_react.forwardRef(({ className, ...props }, ref) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)(DialogTitle$1, {
	ref,
	className: cn("text-lg font-semibold leading-none tracking-tight", className),
	...props
}));
DialogTitle.displayName = DialogTitle$1.displayName;
var DialogDescription = import_react.forwardRef(({ className, ...props }, ref) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)(DialogDescription$1, {
	ref,
	className: cn("text-sm text-muted-foreground", className),
	...props
}));
DialogDescription.displayName = DialogDescription$1.displayName;
function CustomerLogin() {
	const nav = useNavigate();
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(LoginPage, {
		role: "customer",
		initialMode: "login",
		onSuccess: () => nav({ to: "/customer/dashboard" })
	});
}
function CustomerRegister() {
	const nav = useNavigate();
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(LoginPage, {
		role: "customer",
		initialMode: "register",
		onSuccess: () => nav({ to: "/customer/dashboard" })
	});
}
function ManagerLogin() {
	const nav = useNavigate();
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(LoginPage, {
		role: "manager",
		initialMode: "login",
		onSuccess: () => nav({ to: "/credit-manager/dashboard" })
	});
}
function LoginPage({ role, initialMode = "login", onSuccess }) {
	const customerRole = role === "customer";
	const [mode, setMode] = (0, import_react.useState)(customerRole ? initialMode : "login");
	const [id, setId] = (0, import_react.useState)(""), [password, setPassword] = (0, import_react.useState)(""), [error, setError] = (0, import_react.useState)(""), [success, setSuccess] = (0, import_react.useState)(""), [loading, setLoading] = (0, import_react.useState)(false);
	const [fullName, setFullName] = (0, import_react.useState)(""), [email, setEmail] = (0, import_react.useState)(""), [contact, setContact] = (0, import_react.useState)(""), [confirmPassword, setConfirmPassword] = (0, import_react.useState)("");
	const banking = useBanking();
	async function submitLogin(e) {
		e.preventDefault();
		setLoading(true);
		setError("");
		setSuccess("");
		try {
			const u = await login(id.trim(), password, customerRole ? "CUSTOMER" : "CREDIT_MANAGER");
			setAuth(u);
			if (banking?.setAuth) banking.setAuth(u);
			onSuccess();
		} catch (err) {
			const msg = err instanceof Error ? err.message : "Sign in failed";
			setError(msg === "Failed to fetch" ? "Cannot connect to backend server. Please ensure Spring Boot is running on http://localhost:8080." : msg);
		} finally {
			setLoading(false);
		}
	}
	async function submitRegister(e) {
		e.preventDefault();
		setLoading(true);
		setError("");
		setSuccess("");
		if (password !== confirmPassword) {
			setError("Passwords do not match");
			setLoading(false);
			return;
		}
		try {
			let u;
			if (!customerRole) throw new Error("Credit Manager accounts are created by the bank administrator.");
			u = await registerCustomer({
				customerId: id.trim().toUpperCase(),
				fullName: fullName.trim(),
				email: email.trim(),
				contact: contact.trim(),
				password,
				confirmPassword
			});
			setAuth(u);
			if (banking?.setAuth) banking.setAuth(u);
			nav({ to: "/customer/onboarding" });
		} catch (err) {
			const msg = err instanceof Error ? err.message : "Registration failed";
			setError(msg === "Failed to fetch" ? "Cannot connect to backend server. Please ensure Spring Boot is running on http://localhost:8080." : msg);
		} finally {
			setLoading(false);
		}
	}
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("main", {
		className: "grid min-h-screen lg:grid-cols-[1.05fr_.95fr]",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: `hidden p-12 text-primary-foreground lg:flex lg:flex-col lg:justify-between ${customerRole ? "bg-primary" : "bg-navy"}`,
			children: [
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "flex items-center gap-3",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
						className: "grid size-10 place-items-center rounded-md bg-primary-foreground/15",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Landmark, {})
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: "FDI Banking" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "text-[10px] font-bold uppercase text-primary-foreground/60",
						children: customerRole ? "Customer Banking" : "Credit Operations"
					})] })]
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "max-w-xl",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "text-xs font-bold uppercase text-primary-foreground/60",
							children: customerRole ? "Financial Digital Twin" : "Human-led Credit Review"
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h1", {
							className: "mt-4 text-4xl font-bold",
							children: customerRole ? "Understand your finances before changing your plan." : "Review every case with context, clarity, and control."
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "mt-5 text-primary-foreground/70",
							children: customerRole ? "Explore your financial position and request manageable repayment options." : "Analyse customer Digital Twins, compare scenarios, and prepare repayment proposals."
						})
					]
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					className: "text-xs text-primary-foreground/50",
					children: "Demonstration environment · Connected to Spring Boot + MySQL backend"
				})
			]
		}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "flex items-center justify-center bg-background p-5 sm:p-8",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("form", {
				onSubmit: mode === "login" ? submitLogin : submitRegister,
				className: "w-full max-w-md",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "mb-7 grid grid-cols-2 rounded-md border bg-muted p-1",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
							asChild: true,
							variant: customerRole ? "default" : "ghost",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Link, {
								to: "/customer/login",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Users, {}), "Customer"]
							})
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
							asChild: true,
							variant: !customerRole ? "default" : "ghost",
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Link, {
								to: "/credit-manager/login",
								children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(ShieldCheck, {}), "Credit Manager"]
							})
						})]
					}),
					customerRole && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "mb-6 grid grid-cols-2 rounded-md border bg-muted p-1",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
							type: "button",
							variant: mode === "login" ? "default" : "ghost",
							onClick: () => {
								setMode("login");
								setError("");
								setSuccess("");
							},
							children: "Sign In"
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Button, {
							type: "button",
							variant: mode === "register" ? "default" : "ghost",
							onClick: () => {
								setMode("register");
								setError("");
								setSuccess("");
							},
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(UserPlus, {}), "Register"]
						})]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "text-xs font-bold uppercase text-primary",
						children: customerRole ? "Customer Portal" : "Credit Manager Portal"
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
						className: "mt-2 text-3xl font-bold",
						children: mode === "login" ? "Financial Decision Intelligence" : customerRole ? "Create Customer Account" : "Create Manager Account"
					}),
					mode === "login" ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "mt-2 text-sm text-muted-foreground",
							children: "Sign in with your database-backed account."
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
							className: "mt-8 block text-sm font-semibold",
							children: [customerRole ? "Customer ID" : "Manager ID", /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								value: id,
								onChange: (e) => setId(e.target.value),
								required: true,
								placeholder: customerRole ? "e.g. CUST2001" : "e.g. CM2001",
								className: "mt-2 h-11 w-full rounded-md border bg-card px-3"
							})]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
							className: "mt-5 block text-sm font-semibold",
							children: ["Password", /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								value: password,
								onChange: (e) => setPassword(e.target.value),
								required: true,
								type: "password",
								placeholder: "Enter your password",
								className: "mt-2 h-11 w-full rounded-md border bg-card px-3"
							})]
						})
					] }) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
							className: "mt-2 text-sm text-muted-foreground",
							children: customerRole ? "Create a new customer account. Your account and financial profile will be persisted in MySQL." : "Create a new Credit Manager account. The account will be persisted in MySQL."
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
							className: "mt-6 block text-sm font-semibold",
							children: [customerRole ? "Customer ID" : "Manager ID", /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								value: id,
								onChange: (e) => setId(e.target.value),
								required: true,
								placeholder: customerRole ? "e.g. CUST3001" : "e.g. CM3001",
								className: "mt-2 h-11 w-full rounded-md border bg-card px-3"
							})]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
							className: "mt-4 block text-sm font-semibold",
							children: ["Full Name", /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								value: fullName,
								onChange: (e) => setFullName(e.target.value),
								required: true,
								placeholder: customerRole ? "e.g. Amit Sharma" : "e.g. Priya Deshmukh",
								className: "mt-2 h-11 w-full rounded-md border bg-card px-3"
							})]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
							className: "mt-4 block text-sm font-semibold",
							children: ["Email", /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								value: email,
								onChange: (e) => setEmail(e.target.value),
								required: true,
								type: "email",
								placeholder: customerRole ? "e.g. amit@example.com" : "e.g. priya@bank.com",
								className: "mt-2 h-11 w-full rounded-md border bg-card px-3"
							})]
						}),
						customerRole && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
							className: "mt-4 block text-sm font-semibold",
							children: ["Contact Number", /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								value: contact,
								onChange: (e) => setContact(e.target.value),
								required: true,
								placeholder: "e.g. +91 90000 20001",
								className: "mt-2 h-11 w-full rounded-md border bg-card px-3"
							})]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
							className: "mt-4 block text-sm font-semibold",
							children: ["Password", /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								value: password,
								onChange: (e) => setPassword(e.target.value),
								required: true,
								minLength: 8,
								type: "password",
								placeholder: "Minimum 8 characters",
								className: "mt-2 h-11 w-full rounded-md border bg-card px-3"
							})]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("label", {
							className: "mt-4 block text-sm font-semibold",
							children: ["Confirm Password", /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								value: confirmPassword,
								onChange: (e) => setConfirmPassword(e.target.value),
								required: true,
								minLength: 8,
								type: "password",
								placeholder: "Re-enter password",
								className: "mt-2 h-11 w-full rounded-md border bg-card px-3"
							})]
						})
					] }),
					success && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "mt-3 text-sm font-semibold text-emerald-600",
						children: success
					}),
					error && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "mt-3 text-sm font-semibold text-destructive",
						children: error
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
						disabled: loading,
						className: "mt-6 h-11 w-full",
						children: loading ? mode === "login" ? "Signing in..." : "Creating account..." : mode === "login" ? "Sign In" : customerRole ? "Create Customer Account" : "Create Manager Account"
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
						className: "mt-4 text-center text-sm text-muted-foreground",
						children: mode === "login" ? /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: ["Don't have an account? ", /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							type: "button",
							onClick: () => {
								setMode("register");
								setError("");
								setSuccess("");
							},
							className: "font-semibold text-primary underline-offset-4 hover:underline",
							children: "Register"
						})] }) : /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: ["Already have an account? ", /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
							type: "button",
							onClick: () => {
								setMode("login");
								setError("");
								setSuccess("");
							},
							className: "font-semibold text-primary underline-offset-4 hover:underline",
							children: "Sign In"
						})] })
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "mt-5 rounded-md border bg-muted p-3 text-xs text-muted-foreground",
						children: customerRole ? mode === "login" ? "Database-backed customer authentication. Test customer: CUST2001 / Amit@12345." : "Customer registration creates the user account and initial financial records in MySQL." : "Database-backed credit manager authentication. Test manager: CM2001 / Priya@12345."
					})
				]
			})
		})]
	});
}
function CustomerPage({ page, requestId }) {
	const params = useParams({ strict: false });
	const resolvedId = requestId || params.id;
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(AppShell, {
		role: "customer",
		children: page === "dashboard" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Dashboard, {}) : page === "profile" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Profile, {}) : page === "digital-twin" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(DigitalTwin, {}) : page === "simulator" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Simulator, {}) : page === "repayment-request" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(RepaymentRequest, {}) : page === "requests" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Requests, {}) : page === "request-detail" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(RequestDetail, { requestId: resolvedId }) : page === "proposal" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Proposal, { requestId: resolvedId }) : page === "conversation" ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Conversation, { requestId: resolvedId }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(History$1, {})
	});
}
function Dashboard() {
	const { auth } = useBanking();
	const [p, setP] = (0, import_react.useState)();
	const [goals, setGoals] = (0, import_react.useState)([]);
	const [onboardingStatus, setOnboardingStatus] = (0, import_react.useState)(true);
	(0, import_react.useEffect)(() => {
		if (auth?.customerId) {
			getProfile(auth.customerId).then(setP).catch(() => {});
			getGoals(auth.customerId).then(setGoals).catch(() => {});
			getOnboardingStatus(auth.customerId).then((res) => setOnboardingStatus(res.onboardingCompleted)).catch(() => {});
		}
	}, [auth?.customerId]);
	if (!p) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
		className: "text-sm text-muted-foreground",
		children: "Loading financial overview..."
	}) });
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)(PageHeader, {
			title: "Financial Overview",
			subtitle: "Your current financial position loaded from the bank data layer."
		}),
		!onboardingStatus && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "mb-6 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 rounded-xl border border-amber-500/30 bg-amber-500/10 p-5",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h3", {
				className: "font-extrabold text-amber-900 dark:text-amber-300 text-sm",
				children: "Financial Onboarding Incomplete"
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
				className: "mt-1 text-xs text-amber-800/80 dark:text-amber-400",
				children: "Provide your full financial baseline to initialize your personalized Financial Digital Twin."
			})] }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
				asChild: true,
				size: "sm",
				className: "bg-amber-600 hover:bg-amber-700 text-white font-bold shrink-0",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Link, {
					to: "/customer/onboarding",
					children: ["Complete Financial Onboarding ", /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ArrowRight, { className: "size-4 ml-1" })]
				})
			})]
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "metric-grid",
			children: [
				[
					"Monthly Income",
					p.monthlyIncome,
					IndianRupee
				],
				[
					"Monthly Expenses",
					p.monthlyExpenses,
					WalletCards
				],
				[
					"Other Obligations",
					p.otherObligations,
					WalletCards
				],
				[
					"Current EMI",
					p.currentEmi,
					Landmark
				],
				[
					"Outstanding Loan",
					p.outstandingBalance,
					WalletCards
				],
				[
					"Available Balance",
					p.metrics.availableBalance,
					ChartLine
				]
			].map(([l, v, I]) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)(FinancialMetricCard, {
				label: String(l),
				value: money(Number(v)),
				icon: I
			}, String(l)))
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "mt-5 grid gap-4 md:grid-cols-3",
			children: [
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)(FinancialHealthCard, {
					label: "Repayment Capacity",
					value: p.metrics.repaymentCapacity
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)(FinancialHealthCard, {
					label: "Financial Stress",
					value: p.metrics.financialStress
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)(FinancialHealthCard, {
					label: "Repayment Risk",
					value: p.metrics.repaymentRisk
				})
			]
		}),
		goals.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, {
			title: "My Financial Goals",
			className: "mt-5",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "grid gap-3 sm:grid-cols-2 md:grid-cols-3",
				children: goals.map((g) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "rounded-lg border bg-card p-4 space-y-2",
					children: [
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex justify-between items-center",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: "font-bold text-sm text-primary",
								children: g.goalType
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: "text-[10px] uppercase font-bold text-muted-foreground",
								children: g.targetDate
							})]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex justify-between text-xs",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: "text-muted-foreground",
								children: "Target Amount:"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: "font-bold",
								children: money(g.targetAmount)
							})]
						}),
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "flex justify-between text-xs",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: "text-muted-foreground",
								children: "Monthly Contribution:"
							}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: "font-semibold text-emerald-600",
								children: money(g.monthlyContribution)
							})]
						})
					]
				}, g.id))
			})
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "mt-5",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(EstimateNote, {})
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "mt-5 section-grid",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Action, {
				title: "Explore My Financial Digital Twin",
				text: "View the complete virtual representation of your current finances.",
				to: "/customer/digital-twin"
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Action, {
				title: "Request Repayment Review",
				text: "Ask a Credit Manager to review manageable repayment alternatives.",
				to: "/customer/repayment-request"
			})]
		})
	] });
}
function Action({ title, text, to }) {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Link, {
		to,
		className: "panel group flex items-center justify-between p-5",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
			className: "font-bold",
			children: title
		}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
			className: "mt-1 text-sm text-muted-foreground",
			children: text
		})] }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
			className: "rounded-md bg-primary p-2 text-primary-foreground",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ArrowRight, {})
		})]
	});
}
function Profile() {
	const { auth } = useBanking();
	const [p, setP] = (0, import_react.useState)(), [history, setHistory] = (0, import_react.useState)([]);
	(0, import_react.useEffect)(() => {
		if (auth?.customerId) {
			getProfile(auth.customerId).then(setP);
			getHistory(auth.customerId).then(setHistory);
		}
	}, [auth?.customerId]);
	if (!p) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", { children: "Loading profile..." }) });
	const groups = {
		"Personal Information": [["Customer ID", p.customerId], ["Customer Name", p.customerName]],
		Income: [["Monthly Income", money(p.monthlyIncome)], ["Other Income", money(p.otherIncome)]],
		Expenses: [["Monthly Expenses", money(p.monthlyExpenses)]],
		"Financial Obligations": [["Other Obligations", money(p.otherObligations)]],
		Savings: [["Savings Balance", money(p.savingsBalance)], ["Emergency Reserve", money(p.emergencyReserve)]],
		"Loan Information": [
			["Outstanding", money(p.outstandingBalance)],
			["EMI", money(p.currentEmi)],
			["Interest Rate", `${p.interestRate}%`],
			["Remaining Tenure", `${p.remainingTenureMonths} months`]
		]
	};
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)(PageHeader, {
			title: "My Financial Profile",
			subtitle: "Current financial information represented in your Digital Twin."
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "section-grid",
			children: Object.entries(groups).map(([name, rows]) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, {
				title: name,
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("dl", {
					className: "space-y-3",
					children: rows.map(([k, v]) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex justify-between border-b pb-2 text-sm",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("dt", {
							className: "text-muted-foreground",
							children: k
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("dd", {
							className: "font-semibold",
							children: v
						})]
					}, k))
				})
			}, name))
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, {
			title: "Repayment History",
			className: "mt-5",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "overflow-x-auto",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("table", {
					className: "w-full text-left text-sm",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("thead", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tr", {
						className: "border-b",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", {
								className: "p-3",
								children: "Month"
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", { children: "Paid" }),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", { children: "Balance" }),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("th", { children: "Status" })
						]
					}) }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("tbody", { children: history.map((r) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("tr", {
						className: "border-b",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", {
								className: "p-3",
								children: r.month
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", { children: money(r.paid) }),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", { children: money(r.balance) }),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("td", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(StatusBadge, { label: r.status }) })
						]
					}, r.id)) })]
				})
			})
		})
	] });
}
function DigitalTwin() {
	const { auth } = useBanking();
	const [t, setT] = (0, import_react.useState)(), [err, setErr] = (0, import_react.useState)("");
	(0, import_react.useEffect)(() => {
		if (auth?.customerId) getTwin(auth.customerId).then(setT).catch((e) => setErr(e.message));
	}, [auth?.customerId]);
	if (err) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
		className: "text-destructive",
		children: err
	}) });
	if (!t) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", { children: "Loading your Financial Digital Twin..." }) });
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)(PageHeader, {
			title: "My Financial Digital Twin",
			subtitle: "A virtual representation of your current financial situation."
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "flex gap-4",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
				className: "rounded-md bg-secondary p-3 text-primary",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(GitCompareArrows, {})
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
				className: "font-bold",
				children: "Your finances, represented safely"
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
				className: "mt-1 text-sm text-muted-foreground",
				children: "Simulation uses a virtual copy and does not change actual banking data."
			})] })]
		}) }),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
			className: "mb-3 mt-7 text-xs font-extrabold uppercase text-muted-foreground",
			children: "Real Financial State"
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "metric-grid",
			children: [
				["Income", t.income],
				["Expenses", t.expenses],
				["Other Obligations", t.otherObligations],
				["Savings", t.savings],
				["Current EMI", t.loan.emi],
				["Outstanding Loan", t.loan.outstanding],
				["Interest Rate", `${t.loan.interestRate}%`],
				["Remaining Tenure", `${t.loan.remainingTenure} months`]
			].map(([l, v]) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)(FinancialMetricCard, {
				label: String(l),
				value: typeof v === "number" ? money(v) : String(v)
			}, String(l)))
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, {
			title: "Financial flow",
			className: "mt-5",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(DigitalTwinFlow, { twin: t })
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
			className: "mb-3 mt-7 text-xs font-extrabold uppercase text-muted-foreground",
			children: "Financial Health"
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "grid gap-4 sm:grid-cols-4",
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
					label: "Financial Stress",
					value: t.financialMetrics.financialStress
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)(FinancialHealthCard, {
					label: "Repayment Risk",
					value: t.financialMetrics.repaymentRisk
				})
			]
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)(EstimateNote, {}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
			asChild: true,
			className: "mt-5",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Link, {
				to: "/customer/simulator",
				children: ["Run What-If Simulation", /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ArrowRight, {})]
			})
		})
	] });
}
function Simulator() {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(PageHeader, {
		title: "What-If Simulator",
		subtitle: "Explore changes without modifying your actual financial data."
	}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(SimulationWorkbench, {})] });
}
function RepaymentRequest() {
	const { auth } = useBanking();
	const [step, setStep] = (0, import_react.useState)(1), [reason, setReason] = (0, import_react.useState)("Current EMI is difficult"), [support, setSupport] = (0, import_react.useState)("Lower EMI"), [message, setMessage] = (0, import_react.useState)(""), [submitted, setSubmitted] = (0, import_react.useState)(null);
	async function submit() {
		if (!auth?.customerId) return;
		const loan = await api(`/customers/${auth.customerId}/loan`);
		const twin = await getTwin(auth.customerId);
		const r = await createNegotiation({
			customerId: auth.customerId,
			loanAccount: loan.loanAccount,
			reason,
			customerMessage: message || reason,
			requestedSupport: support,
			twinSnapshotId: twin.id
		});
		setSubmitted(r);
	}
	if (submitted) return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Section, {
		className: "mx-auto max-w-xl py-12 text-center",
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)(CircleCheck, { className: "mx-auto size-14 text-success" }),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h1", {
				className: "mt-5 text-2xl font-bold",
				children: "Request Submitted"
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
				className: "mt-3 text-sm text-muted-foreground",
				children: [
					"Request ",
					submitted.requestId,
					" is now stored in MySQL and available to the Credit Manager."
				]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
				asChild: true,
				className: "mt-6",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Link, {
					to: "/customer/requests/$id",
					params: { id: submitted.requestId },
					children: "Track Request"
				})
			})
		]
	});
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(PageHeader, {
		title: "Request Repayment Review",
		subtitle: "Submit a request that a Credit Manager can review using your Digital Twin."
	}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Section, {
		title: step === 1 ? "Reason" : step === 2 ? "Preferred Support" : "Message",
		children: [
			step === 1 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Choice, {
				items: [
					"Income decreased",
					"Employment changed",
					"Expenses increased",
					"Medical / emergency",
					"Current EMI is difficult",
					"Multiple obligations",
					"Other"
				],
				value: reason,
				onChange: setReason
			}),
			" ",
			step === 2 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Choice, {
				items: [
					"Lower EMI",
					"Longer repayment period",
					"Temporary reduction",
					"Balanced repayment option",
					"Not sure",
					"Other"
				],
				value: support,
				onChange: setSupport
			}),
			" ",
			step === 3 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("textarea", {
				value: message,
				onChange: (e) => setMessage(e.target.value),
				className: "min-h-40 w-full rounded-md border p-3 text-sm",
				placeholder: "Explain what changed and what support would help..."
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "mt-6 flex justify-between",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
					variant: "outline",
					disabled: step === 1,
					onClick: () => setStep((s) => s - 1),
					children: "Back"
				}), step < 3 ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
					onClick: () => setStep((s) => s + 1),
					children: "Continue"
				}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
					onClick: submit,
					children: "Submit Repayment Review"
				})]
			})
		]
	})] });
}
function Choice({ items, value, onChange }) {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
		className: "grid gap-3 sm:grid-cols-2",
		children: items.map((i) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
			type: "button",
			onClick: () => onChange(i),
			className: `rounded-md border p-4 text-left text-sm font-semibold ${value === i ? "border-primary bg-secondary text-primary" : "bg-card"}`,
			children: i
		}, i))
	});
}
function Requests() {
	const { auth } = useBanking();
	const [items, setItems] = (0, import_react.useState)([]);
	(0, import_react.useEffect)(() => {
		if (auth?.customerId) myNegotiations(auth.customerId).then(setItems);
	}, [auth?.customerId]);
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(PageHeader, {
		title: "My Requests",
		subtitle: "Track repayment reviews, proposals, and final processing."
	}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: items.length === 0 ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
		className: "text-sm text-muted-foreground",
		children: "No repayment requests yet."
	}) : items.map((r) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Link, {
		to: "/customer/requests/$id",
		params: { id: r.requestId },
		className: "mb-2 grid gap-3 rounded-md border p-4 sm:grid-cols-[1fr_1fr_auto_auto] sm:items-center",
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: r.requestId }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
				className: "text-xs text-muted-foreground",
				children: r.reason
			})] }),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: r.loanAccount }),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)(StatusBadge, { status: r.status }),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)(ArrowRight, {})
		]
	}, r.requestId)) })] });
}
function useCustomerCase(explicitId) {
	const params = useParams({ strict: false });
	const id = explicitId || params.id || "";
	const [c, setC] = (0, import_react.useState)();
	const [loading, setLoading] = (0, import_react.useState)(true);
	const [error, setError] = (0, import_react.useState)(null);
	const loadCase = async (caseId) => {
		if (!caseId) {
			setLoading(false);
			setError("No request ID provided in URL");
			return;
		}
		setLoading(true);
		setError(null);
		try {
			const data = await getNegotiation(caseId);
			setC(data);
		} catch (err) {
			setError(err?.message || "Repayment request not found or access denied.");
		} finally {
			setLoading(false);
		}
	};
	(0, import_react.useEffect)(() => {
		if (id) loadCase(id);
		else {
			setLoading(false);
			setError("No request ID provided in URL");
		}
	}, [id]);
	return {
		id,
		c,
		setC,
		loading,
		error,
		reload: () => loadCase(id)
	};
}
function RequestDetail({ requestId }) {
	const { id, c, loading, error } = useCustomerCase(requestId);
	if (loading) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
		className: "text-sm text-muted-foreground",
		children: [
			"Loading request ",
			id,
			"..."
		]
	}) });
	if (error || !c) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
		className: "text-destructive font-semibold",
		children: ["Error: ", error || "Request not found."]
	}) });
	const req = c.request;
	const status = req.status;
	const current = status === "SUBMITTED" ? 0 : ["UNDER_REVIEW", "ANALYSIS_IN_PROGRESS"].includes(status) ? 1 : ["ANALYSIS_COMPLETED", "PROPOSAL_DRAFT"].includes(status) ? 2 : ["PROPOSAL_APPROVED", "CUSTOMER_REVIEW"].includes(status) ? 3 : ["MODIFICATION_REQUESTED", "NEGOTIATION_IN_PROGRESS"].includes(status) ? 3 : ["CUSTOMER_ACCEPTED", "PENDING_FINAL_PROCESSING"].includes(status) ? 4 : 5;
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(PageHeader, {
		title: "Repayment Request",
		subtitle: `Request ${req.requestId}`,
		action: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(StatusBadge, { status })
	}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "grid gap-5 lg:grid-cols-[1fr_.8fr]",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Section, { children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
				className: "text-sm",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: "Reason:" }),
					" ",
					req.reason
				]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
				className: "mt-2 text-sm",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: "Message:" }),
					" ",
					req.customerMessage
				]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "mt-6 flex flex-wrap gap-2",
				children: [c.proposals?.length > 0 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
					asChild: true,
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Link, {
						to: "/customer/requests/$id/proposal",
						params: { id: req.requestId },
						children: "View Proposal"
					})
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
					asChild: true,
					variant: "outline",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Link, {
						to: "/customer/requests/$id/conversation",
						params: { id: req.requestId },
						children: "Continue Discussion"
					})
				})]
			})
		] }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, {
			title: "Progress",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(NegotiationTimeline, {
				current,
				declined: status === "PROPOSAL_DECLINED"
			})
		})]
	})] });
}
function Proposal({ requestId }) {
	const { id, c, loading, error, reload } = useCustomerCase(requestId);
	const { auth } = useBanking();
	const [modify, setModify] = (0, import_react.useState)(false);
	const [busy, setBusy] = (0, import_react.useState)(false);
	if (loading) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
		className: "text-sm text-muted-foreground",
		children: "Loading proposal..."
	}) });
	if (error || !c) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
		className: "text-destructive font-semibold",
		children: ["Error: ", error || "Request not found."]
	}) });
	const status = c.request.status;
	if (status === "PENDING_FINAL_PROCESSING" || status === "CUSTOMER_ACCEPTED") return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Section, {
		className: "mx-auto max-w-2xl py-12 text-center",
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)(CircleCheck, { className: "mx-auto size-14 text-success" }),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h1", {
				className: "mt-4 text-2xl font-bold",
				children: "Proposal Accepted"
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)(StatusBadge, { label: "Pending Final Bank Processing" }),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
				className: "mt-5 text-sm text-muted-foreground",
				children: "Acceptance is recorded. The actual loan account is not changed automatically."
			})
		]
	});
	if (!c.proposals || c.proposals.length === 0) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", { children: "No proposal is currently available for customer review." }) });
	const latest = c.proposals[0];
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
	async function accept() {
		if (!auth) return;
		setBusy(true);
		try {
			await acceptProposal(id, p.version, auth.userId);
			await reload();
		} finally {
			setBusy(false);
		}
	}
	async function sendModify(message) {
		if (!auth) return;
		setBusy(true);
		try {
			await requestModification(id, auth.userId, {
				requestedChange: "Customer requested modification",
				message: message || "Please consider a different repayment option."
			});
			await reload();
			setModify(false);
		} finally {
			setBusy(false);
		}
	}
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)(PageHeader, {
			title: "Your Repayment Proposal is Ready",
			subtitle: "Review the alternative prepared by your Credit Manager."
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "grid gap-5 lg:grid-cols-2",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Section, {
				title: "Current Plan",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
					className: "text-2xl font-bold",
					children: [
						money(c.loan?.emi),
						" ",
						/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("span", {
							className: "text-sm text-muted-foreground",
							children: [
								"/ ",
								c.loan?.remainingTenure,
								" months"
							]
						})
					]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ComparisonChart, {
					current: c.loan?.emi || 0,
					simulated: p.emi
				})]
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ProposalCard, {
				proposal: p,
				actions: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
						disabled: busy,
						onClick: accept,
						children: busy ? "Processing..." : "Accept Proposal"
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
						disabled: busy,
						variant: "outline",
						onClick: () => setModify(true),
						children: "Request Modification"
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
						asChild: true,
						variant: "outline",
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Link, {
							to: "/customer/requests/$id/conversation",
							params: { id: c.request.requestId },
							children: "Continue Discussion"
						})
					})
				] })
			})]
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, {
			title: "Credit Manager Message",
			className: "mt-5",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
				className: "text-sm text-muted-foreground",
				children: latest.creditManagerMessage || "Please review this repayment option."
			})
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Dialog, {
			open: modify,
			onOpenChange: setModify,
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(DialogContent, { children: [
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)(DialogHeader, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(DialogTitle, { children: "Request a Modification" }) }),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("textarea", {
					id: "modmsg",
					className: "min-h-28 rounded-md border p-3",
					placeholder: "Explain the change you need..."
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
					disabled: busy,
					onClick: () => {
						sendModify(document.getElementById("modmsg")?.value || "");
					},
					children: busy ? "Sending..." : "Send Modification Request"
				})
			] })
		})
	] });
}
function Conversation({ requestId }) {
	const { id, c, loading, error, reload } = useCustomerCase(requestId);
	const { auth } = useBanking();
	if (loading) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
		className: "text-sm text-muted-foreground",
		children: "Loading conversation..."
	}) });
	if (error || !c) return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
		className: "text-destructive font-semibold",
		children: ["Error: ", error || "Request not found."]
	}) });
	const msgs = (c.messages || []).map((m) => ({
		id: m.id,
		sender: m.senderRole === "CUSTOMER" ? "customer" : "manager",
		text: m.message,
		time: new Date(m.createdAt).toLocaleString()
	}));
	const proposalList = (c.proposals || []).map((p) => ({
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
		title: "Repayment Discussion",
		subtitle: `Request ${id}`,
		action: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(StatusBadge, { status: c.request.status })
	}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "grid gap-5 lg:grid-cols-[1.3fr_.7fr]",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, {
			title: "Conversation",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ConversationThread, {
				messages: msgs,
				role: "customer",
				onSend: async (v) => {
					if (auth && id && v.trim()) {
						await sendMessage(id, {
							senderId: auth.userId,
							senderRole: "CUSTOMER",
							message: v.trim()
						});
						await reload();
					}
				}
			})
		}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, {
			title: "Proposal History",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ProposalVersionHistory, { items: proposalList })
		})]
	})] });
}
function History$1() {
	const { auth } = useBanking();
	const [items, setItems] = (0, import_react.useState)([]);
	(0, import_react.useEffect)(() => {
		if (auth?.customerId) myNegotiations(auth.customerId).then(setItems);
	}, [auth?.customerId]);
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(PageHeader, {
		title: "Negotiation History",
		subtitle: "A complete record of your repayment reviews."
	}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, { children: items.map((r) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "mb-3 rounded-md border p-4",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("b", { children: r.requestId }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "mt-2",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(StatusBadge, { status: r.status })
		})]
	}, r.requestId)) })] });
}
//#endregion
export { ManagerLogin as i, CustomerPage as n, CustomerRegister as r, CustomerLogin as t };
