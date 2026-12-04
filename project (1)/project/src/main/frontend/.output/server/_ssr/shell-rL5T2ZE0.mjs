import { i as __toESM } from "../_runtime.mjs";
import { u as require_react } from "../_libs/@floating-ui/react-dom+[...].mjs";
import { o as require_jsx_runtime, r as Slot } from "../_libs/@radix-ui/react-collection+[...].mjs";
import { n as useBanking } from "./store-DEU4FpA0.mjs";
import { g as Link, l as useLocation } from "../_libs/@tanstack/react-router+[...].mjs";
import { C as GitCompareArrows, E as FileClock, F as ChartColumn, I as BriefcaseBusiness, L as Bell, M as ChevronLeft, N as Check, O as Circle, S as History, _ as LogOut, a as UserRound, b as Info, c as Sparkles, d as Search, g as Menu, h as MessageSquareMore, j as ChevronRight, l as SlidersHorizontal, m as MessageSquare, n as WalletCards, s as Trash2, t as X, v as LayoutDashboard, w as FileText, y as Landmark } from "../_libs/lucide-react.mjs";
import { n as clsx, t as cva } from "../_libs/class-variance-authority+clsx.mjs";
import { t as twMerge } from "../_libs/tailwind-merge.mjs";
import { a as Bar, i as CartesianGrid, n as YAxis, o as ResponsiveContainer, r as XAxis, s as Tooltip, t as BarChart } from "../_libs/recharts+[...].mjs";
import { a as Label2, c as Root2, d as SubTrigger2, f as Trigger, i as ItemIndicator2, l as Separator2, n as Content2, o as Portal2, r as Item2, s as RadioItem2, t as CheckboxItem2, u as SubContent2 } from "../_libs/@radix-ui/react-dropdown-menu+[...].mjs";
//#region node_modules/.nitro/vite/services/ssr/assets/shell-rL5T2ZE0.js
var import_react = /* @__PURE__ */ __toESM(require_react());
var import_jsx_runtime = require_jsx_runtime();
var money = (value) => `₹${Math.abs(Math.round(value)).toLocaleString("en-IN")}${value < 0 ? " deficit" : ""}`;
var statusLabels = {
	SUBMITTED: "Submitted",
	UNDER_REVIEW: "Under Review",
	ANALYSIS_IN_PROGRESS: "Analysis In Progress",
	ANALYSIS_COMPLETED: "Analysis Completed",
	PROPOSAL_DRAFT: "Proposal Draft",
	PROPOSAL_APPROVED: "Proposal Available",
	CUSTOMER_REVIEW: "Customer Review",
	CUSTOMER_ACCEPTED: "Customer Accepted",
	MODIFICATION_REQUESTED: "Modification Requested",
	NEGOTIATION_IN_PROGRESS: "Negotiation In Progress",
	PROPOSAL_DECLINED: "Proposal Declined",
	PENDING_FINAL_PROCESSING: "Pending Final Bank Processing",
	COMPLETED: "Completed"
};
function cn(...inputs) {
	return twMerge(clsx(inputs));
}
var buttonVariants = cva("inline-flex items-center justify-center gap-2 whitespace-nowrap rounded-md text-sm font-medium cursor-pointer transition-colors focus-visible:outline-none focus-visible:ring-1 focus-visible:ring-ring disabled:pointer-events-none disabled:opacity-50 disabled:cursor-not-allowed [&_svg]:pointer-events-none [&_svg]:size-4 [&_svg]:shrink-0", {
	variants: {
		variant: {
			default: "bg-primary text-primary-foreground shadow hover:bg-primary/90",
			destructive: "bg-destructive text-destructive-foreground shadow-sm hover:bg-destructive/90",
			outline: "border border-input bg-background shadow-sm hover:bg-accent hover:text-accent-foreground",
			secondary: "bg-secondary text-secondary-foreground shadow-sm hover:bg-secondary/80",
			ghost: "hover:bg-accent hover:text-accent-foreground",
			link: "text-primary underline-offset-4 hover:underline"
		},
		size: {
			default: "h-9 px-4 py-2",
			sm: "h-8 rounded-md px-3 text-xs",
			lg: "h-10 rounded-md px-8",
			icon: "h-9 w-9"
		}
	},
	defaultVariants: {
		variant: "default",
		size: "default"
	}
});
var Button = import_react.forwardRef(({ className, variant, size, asChild = false, ...props }, ref) => {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(asChild ? Slot : "button", {
		className: cn(buttonVariants({
			variant,
			size,
			className
		})),
		ref,
		...props
	});
});
Button.displayName = "Button";
var DropdownMenu = Root2;
var DropdownMenuTrigger = Trigger;
var DropdownMenuSubTrigger = import_react.forwardRef(({ className, inset, children, ...props }, ref) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(SubTrigger2, {
	ref,
	className: cn("flex cursor-default select-none items-center gap-2 rounded-sm px-2 py-1.5 text-sm outline-none focus:bg-accent data-[state=open]:bg-accent [&_svg]:pointer-events-none [&_svg]:size-4 [&_svg]:shrink-0", inset && "pl-8", className),
	...props,
	children: [children, /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ChevronRight, { className: "ml-auto" })]
}));
DropdownMenuSubTrigger.displayName = SubTrigger2.displayName;
var DropdownMenuSubContent = import_react.forwardRef(({ className, ...props }, ref) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)(SubContent2, {
	ref,
	className: cn("z-50 min-w-[8rem] overflow-hidden rounded-md border bg-popover p-1 text-popover-foreground shadow-lg data-[state=open]:animate-in data-[state=closed]:animate-out data-[state=closed]:fade-out-0 data-[state=open]:fade-in-0 data-[state=closed]:zoom-out-95 data-[state=open]:zoom-in-95 data-[side=bottom]:slide-in-from-top-2 data-[side=left]:slide-in-from-right-2 data-[side=right]:slide-in-from-left-2 data-[side=top]:slide-in-from-bottom-2 origin-(--radix-dropdown-menu-content-transform-origin)", className),
	...props
}));
DropdownMenuSubContent.displayName = SubContent2.displayName;
var DropdownMenuContent = import_react.forwardRef(({ className, sideOffset = 4, ...props }, ref) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Portal2, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Content2, {
	ref,
	sideOffset,
	className: cn("z-50 max-h-[var(--radix-dropdown-menu-content-available-height)] min-w-[8rem] overflow-y-auto overflow-x-hidden rounded-md border bg-popover p-1 text-popover-foreground shadow-md", "data-[state=open]:animate-in data-[state=closed]:animate-out data-[state=closed]:fade-out-0 data-[state=open]:fade-in-0 data-[state=closed]:zoom-out-95 data-[state=open]:zoom-in-95 data-[side=bottom]:slide-in-from-top-2 data-[side=left]:slide-in-from-right-2 data-[side=right]:slide-in-from-left-2 data-[side=top]:slide-in-from-bottom-2 origin-(--radix-dropdown-menu-content-transform-origin)", className),
	...props
}) }));
DropdownMenuContent.displayName = Content2.displayName;
var DropdownMenuItem = import_react.forwardRef(({ className, inset, ...props }, ref) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Item2, {
	ref,
	className: cn("relative flex cursor-default select-none items-center gap-2 rounded-sm px-2 py-1.5 text-sm outline-none transition-colors focus:bg-accent focus:text-accent-foreground data-[disabled]:pointer-events-none data-[disabled]:opacity-50 [&>svg]:size-4 [&>svg]:shrink-0", inset && "pl-8", className),
	...props
}));
DropdownMenuItem.displayName = Item2.displayName;
var DropdownMenuCheckboxItem = import_react.forwardRef(({ className, children, ...props }, ref) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(CheckboxItem2, {
	ref,
	className: cn("relative flex cursor-default select-none items-center rounded-sm py-1.5 pl-8 pr-2 text-sm outline-none transition-colors focus:bg-accent focus:text-accent-foreground data-[disabled]:pointer-events-none data-[disabled]:opacity-50", className),
	...props,
	children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
		className: "absolute left-2 flex h-3.5 w-3.5 items-center justify-center",
		children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ItemIndicator2, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Check, { className: "h-4 w-4" }) })
	}), children]
}));
DropdownMenuCheckboxItem.displayName = CheckboxItem2.displayName;
var DropdownMenuRadioItem = import_react.forwardRef(({ className, children, ...props }, ref) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(RadioItem2, {
	ref,
	className: cn("relative flex cursor-default select-none items-center rounded-sm py-1.5 pl-8 pr-2 text-sm outline-none transition-colors focus:bg-accent focus:text-accent-foreground data-[disabled]:pointer-events-none data-[disabled]:opacity-50", className),
	...props,
	children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
		className: "absolute left-2 flex h-3.5 w-3.5 items-center justify-center",
		children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ItemIndicator2, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Circle, { className: "h-2 w-2 fill-current" }) })
	}), children]
}));
DropdownMenuRadioItem.displayName = RadioItem2.displayName;
var DropdownMenuLabel = import_react.forwardRef(({ className, inset, ...props }, ref) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Label2, {
	ref,
	className: cn("px-2 py-1.5 text-sm font-semibold", inset && "pl-8", className),
	...props
}));
DropdownMenuLabel.displayName = Label2.displayName;
var DropdownMenuSeparator = import_react.forwardRef(({ className, ...props }, ref) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Separator2, {
	ref,
	className: cn("-mx-1 my-1 h-px bg-muted", className),
	...props
}));
DropdownMenuSeparator.displayName = Separator2.displayName;
var DropdownMenuShortcut = ({ className, ...props }) => {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
		className: cn("ml-auto text-xs tracking-widest opacity-60", className),
		...props
	});
};
DropdownMenuShortcut.displayName = "DropdownMenuShortcut";
function PageHeader({ title, subtitle, action }) {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "mb-6 flex flex-col justify-between gap-3 sm:flex-row sm:items-end",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h1", {
			className: "text-2xl font-bold tracking-normal text-foreground sm:text-3xl",
			children: title
		}), subtitle && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
			className: "mt-1 max-w-3xl text-sm text-muted-foreground",
			children: subtitle
		})] }), action]
	});
}
function Section({ title, children, className }) {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("section", {
		className: cn("panel p-5", className),
		children: [title && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("h2", {
			className: "mb-4 text-base font-bold",
			children: title
		}), children]
	});
}
function FinancialMetricCard({ label, value, detail, icon: Icon }) {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "panel min-h-31 p-5",
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "flex items-start justify-between",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					className: "text-xs font-semibold uppercase text-muted-foreground",
					children: label
				}), Icon && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
					className: "rounded-md bg-secondary p-2 text-primary",
					children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Icon, { className: "size-4" })
				})]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
				className: "mt-3 text-2xl font-bold",
				children: value
			}),
			detail && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
				className: "mt-1 text-xs text-muted-foreground",
				children: detail
			})
		]
	});
}
function StatusBadge({ status, label }) {
	const text = label ?? (status ? statusLabels[status] : "");
	const low = text.toLowerCase();
	const style = low.includes("declin") || low.includes("very high") || low === "high" ? "bg-destructive/10 text-destructive" : low.includes("complete") || low.includes("accepted") || low.includes("within") || low === "low" ? "bg-success/15 text-success-foreground" : low.includes("review") || low.includes("progress") || low.includes("medium") ? "bg-warning/20 text-warning-foreground" : "bg-info/15 text-info-foreground";
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
		className: cn("inline-flex rounded-full px-2.5 py-1 text-xs font-bold", style),
		children: text
	});
}
function FinancialHealthCard({ label, value }) {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "rounded-md border bg-muted/35 p-4",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "flex items-center justify-between gap-2",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
				className: "text-sm font-semibold",
				children: label
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
				className: "text-[10px] font-bold uppercase text-muted-foreground",
				children: "Estimated"
			})]
		}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "mt-3",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(StatusBadge, { label: value })
		})]
	});
}
function EstimateNote() {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "flex gap-2 rounded-md border border-info/20 bg-info/5 p-3 text-xs text-muted-foreground",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Info, { className: "mt-0.5 size-4 shrink-0 text-info" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: "These indicators are estimates based on the financial information represented in the Digital Twin. Simulations do not change actual banking data." })]
	});
}
function DigitalTwinFlow({ twin } = {}) {
	const steps = twin ? [
		`Income ${money(twin.income)}`,
		`Expenses ${money(twin.expenses)}`,
		`Other obligations ${money(twin.otherObligations)}`,
		`Current EMI ${money(twin.loan?.emi ?? 0)}`,
		`Available balance ${money(twin.financialMetrics?.availableBalance ?? 0)}`,
		`Repayment capacity ${twin.financialMetrics?.repaymentCapacity ?? "—"}`
	] : [
		"Income",
		"Expenses",
		"Other obligations",
		"Current EMI",
		"Available balance",
		"Repayment capacity"
	];
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
		className: "grid gap-2 sm:grid-cols-6",
		children: steps.map((s, i) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "relative rounded-md border bg-card p-3 text-center text-xs font-semibold",
			children: [s, i < 5 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
				className: "absolute -right-2 top-1/2 z-10 hidden -translate-y-1/2 text-muted-foreground sm:block",
				children: "→"
			})]
		}, s))
	});
}
var timeline = [
	"Request Submitted",
	"Credit Manager Review",
	"Financial Analysis",
	"Repayment Proposal",
	"Customer Review",
	"Final Processing",
	"Completed"
];
function NegotiationTimeline({ current = 2, declined = false }) {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
		className: "space-y-0",
		children: timeline.map((s, i) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "flex gap-3",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "flex flex-col items-center",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
					className: cn("flex size-7 items-center justify-center rounded-full border-2", i < current ? "border-success bg-success text-primary-foreground" : i === current ? declined ? "border-destructive bg-destructive text-destructive-foreground" : "border-primary bg-primary text-primary-foreground" : "border-border bg-card text-muted-foreground"),
					children: i < current ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Check, { className: "size-4" }) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Circle, { className: "size-2 fill-current" })
				}), i < timeline.length - 1 && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { className: cn("h-9 w-0.5", i < current ? "bg-success" : "bg-border") })]
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "pt-1",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					className: "text-sm font-semibold",
					children: s
				}), i === current && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					className: "text-xs text-muted-foreground",
					children: "Current status · Today, 11:05 AM"
				})]
			})]
		}, s))
	});
}
function ComparisonChart({ current, simulated }) {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
		className: "h-56",
		children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ResponsiveContainer, {
			width: "100%",
			height: "100%",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(BarChart, {
				data: [{
					name: "Current",
					current,
					simulated
				}, {
					name: "Simulated",
					current,
					simulated
				}],
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)(CartesianGrid, {
						strokeDasharray: "3 3",
						vertical: false
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)(XAxis, {
						dataKey: "name",
						fontSize: 11
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)(YAxis, { fontSize: 11 }),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Tooltip, { formatter: (v) => money(Number(v)) }),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Bar, {
						dataKey: "current",
						fill: "var(--chart-3)",
						radius: [
							3,
							3,
							0,
							0
						]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Bar, {
						dataKey: "simulated",
						fill: "var(--chart-1)",
						radius: [
							3,
							3,
							0,
							0
						]
					})
				]
			})
		})
	});
}
function ProposalCard({ proposal, actions }) {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "rounded-md border bg-card p-5",
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "flex items-center justify-between",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
					className: "font-bold",
					children: ["Proposal V", proposal.version]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(StatusBadge, { label: proposal.policy })]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
				className: "mt-4 text-2xl font-bold",
				children: [
					money(proposal.emi),
					" ",
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
						className: "text-sm font-medium text-muted-foreground",
						children: "/ month"
					})
				]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
				className: "text-sm text-muted-foreground",
				children: [
					proposal.tenure,
					" months · ",
					money(proposal.total),
					" estimated total"
				]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "mt-4 grid grid-cols-3 gap-2 text-xs",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
						className: "text-muted-foreground",
						children: "Stress"
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "font-bold",
						children: proposal.stress
					})] }),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
						className: "text-muted-foreground",
						children: "Risk"
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "font-bold",
						children: proposal.risk
					})] }),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
						className: "text-muted-foreground",
						children: "Recovery"
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "font-bold",
						children: proposal.recovery
					})] })
				]
			}),
			actions && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
				className: "mt-5 flex flex-wrap gap-2",
				children: actions
			})
		]
	});
}
function ProposalVersionHistory({ items }) {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
		className: "space-y-3",
		children: items.map((p) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "flex items-center justify-between rounded-md border p-3",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
				className: "text-sm font-bold",
				children: ["Version ", p.version]
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
				className: "text-xs text-muted-foreground",
				children: [
					money(p.emi),
					" / ",
					p.tenure,
					" months"
				]
			})] }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(StatusBadge, { label: p.policy })]
		}, p.version))
	});
}
function ConversationThread({ messages, onSend, role }) {
	let input = "";
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
		className: "max-h-105 space-y-4 overflow-y-auto p-1",
		children: messages.map((m) => /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: cn("flex", m.sender === role ? "justify-end" : "justify-start"),
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: cn("max-w-[84%] rounded-md p-3", m.sender === role ? "bg-primary text-primary-foreground" : "border bg-muted"),
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "mb-1 text-[10px] font-bold uppercase opacity-70",
						children: m.sender === "customer" ? "Customer" : "Credit Manager"
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "text-sm",
						children: m.text
					}),
					m.proposal && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "mt-3 rounded-md bg-card p-3 text-foreground",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("b", { children: ["Proposal V", m.proposal.version] }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
							className: "text-xs",
							children: [
								money(m.proposal.emi),
								" / ",
								m.proposal.tenure,
								" months"
							]
						})]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "mt-1 text-[10px] opacity-65",
						children: m.time
					})
				]
			})
		}, m.id))
	}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("form", {
		className: "mt-4 flex gap-2 border-t pt-4",
		onSubmit: (e) => {
			e.preventDefault();
			if (input.trim()) onSend(input);
			e.currentTarget.reset();
		},
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
			onChange: (e) => input = e.target.value,
			className: "h-10 flex-1 rounded-md border bg-background px-3 text-sm",
			placeholder: "Write a message..."
		}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
			type: "submit",
			size: "icon",
			"aria-label": "Send message",
			children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(MessageSquare, {})
		})]
	})] });
}
function NotificationDropdown({ role }) {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(DropdownMenu, { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(DropdownMenuTrigger, {
		asChild: true,
		children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Button, {
			variant: "outline",
			size: "icon",
			"aria-label": "Notifications",
			className: "relative",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Bell, {}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { className: "absolute right-1 top-1 size-2 rounded-full bg-destructive" })]
		})
	}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(DropdownMenuContent, {
		align: "end",
		className: "w-80 p-2",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
			className: "px-2 py-2 text-sm font-bold",
			children: "Notifications"
		}), (role === "customer" ? [
			"Proposal available",
			"Analysis completed",
			"Request under review"
		] : [
			"New repayment request",
			"Customer message",
			"Modification requested"
		]).map((n, i) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "border-t px-2 py-3",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
				className: "text-sm font-semibold",
				children: n
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
				className: "text-xs text-muted-foreground",
				children: i === 0 ? "5 minutes ago" : "Today"
			})]
		}, n))]
	})] });
}
function SimulationHistory({ items, onDelete }) {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Section, {
		title: "Simulation History",
		children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
			className: "space-y-2",
			children: items.map((s) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "grid items-center gap-3 rounded-md border p-3 sm:grid-cols-[1fr_1fr_1fr_auto]",
				children: [
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "text-sm font-bold",
						children: s.name
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("p", {
						className: "text-xs text-muted-foreground",
						children: ["Today · ", s.change]
					})] }),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "text-xs text-muted-foreground",
						children: "Available balance"
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "text-sm font-bold",
						children: money(s.balance)
					})] }),
					/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex gap-2",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(StatusBadge, { label: s.stress }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)(StatusBadge, { label: s.risk })]
					}),
					/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
						variant: "ghost",
						size: "icon",
						"aria-label": "Delete simulation",
						onClick: () => onDelete(s.id),
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Trash2, {})
					})
				]
			}, s.id))
		})
	});
}
var customerNav = [
	{
		label: "Dashboard",
		href: "/customer/dashboard",
		icon: LayoutDashboard
	},
	{
		label: "Financial Onboarding",
		href: "/customer/onboarding",
		icon: Sparkles
	},
	{
		label: "Financial Profile",
		href: "/customer/profile",
		icon: UserRound
	},
	{
		label: "Digital Twin",
		href: "/customer/digital-twin",
		icon: GitCompareArrows
	},
	{
		label: "What-If Simulator",
		href: "/customer/simulator",
		icon: SlidersHorizontal
	},
	{
		label: "Repayment Negotiation",
		href: "/customer/repayment-request",
		icon: MessageSquareMore
	},
	{
		label: "My Requests",
		href: "/customer/requests",
		icon: FileText
	}
];
var getManagerNav = (id) => [
	{
		label: "Dashboard",
		href: "/credit-manager/dashboard",
		icon: LayoutDashboard
	},
	{
		label: "Negotiation Requests",
		href: "/credit-manager/requests",
		icon: FileText
	},
	...id ? [
		{
			label: "Customer Case",
			href: `/credit-manager/requests/${id}`,
			icon: BriefcaseBusiness
		},
		{
			label: "Digital Twin",
			href: `/credit-manager/requests/${id}/digital-twin`,
			icon: GitCompareArrows
		},
		{
			label: "What-If Analysis",
			href: `/credit-manager/requests/${id}/simulation`,
			icon: SlidersHorizontal
		},
		{
			label: "Scenario Comparison",
			href: `/credit-manager/requests/${id}/scenarios`,
			icon: ChartColumn
		},
		{
			label: "Repayment Options",
			href: `/credit-manager/requests/${id}/repayment-plans`,
			icon: WalletCards
		},
		{
			label: "Review & Approve",
			href: `/credit-manager/requests/${id}/review`,
			icon: FileClock
		},
		{
			label: "Conversation",
			href: `/credit-manager/requests/${id}/conversation`,
			icon: MessageSquareMore
		}
	] : [],
	{
		label: "History",
		href: "/credit-manager/history",
		icon: History
	}
];
function AppShell({ role, children }) {
	const [compact, setCompact] = (0, import_react.useState)(false), [mobile, setMobile] = (0, import_react.useState)(false);
	const path = useLocation({ select: (l) => l.pathname });
	const match = path.match(/\/requests\/([^/]+)/);
	const reqId = match ? match[1] : "";
	const nav = role === "customer" ? customerNav : getManagerNav(reqId);
	const { auth, logout } = useBanking();
	const person = auth?.displayName || "User";
	const sidebar = /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(import_jsx_runtime.Fragment, { children: [
		/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "flex h-18 items-center gap-3 border-b px-4",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
				className: "grid size-9 shrink-0 place-items-center rounded-md bg-primary text-primary-foreground",
				children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Landmark, { className: "size-5" })
			}), !compact && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", { children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
				className: "text-sm font-extrabold",
				children: "FDI Banking"
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
				className: "text-[10px] font-bold uppercase text-muted-foreground",
				children: "Decision Intelligence"
			})] })]
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsx)("nav", {
			className: "flex-1 space-y-1 overflow-y-auto p-3",
			children: nav.map(({ label, href, icon: Icon }) => /* @__PURE__ */ (0, import_jsx_runtime.jsxs)(Link, {
				to: href,
				className: cn("flex min-h-10 items-center gap-3 rounded-md px-3 text-sm font-semibold text-muted-foreground transition-colors hover:bg-accent hover:text-accent-foreground", (path === href || path === "/credit-manager/requests" && href === "/credit-manager/requests") && "bg-secondary text-primary"),
				onClick: () => setMobile(false),
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Icon, { className: "size-4 shrink-0" }), !compact && /* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", { children: label })]
			}, label))
		}),
		/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "border-t p-3",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: cn("mb-2 flex items-center gap-3 p-2", compact && "justify-center"),
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
					className: "grid size-8 shrink-0 place-items-center rounded-full bg-secondary text-xs font-bold text-primary",
					children: role === "customer" ? "C" : "CM"
				}), !compact && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
					className: "min-w-0",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "truncate text-xs font-bold",
						children: person
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
						className: "text-[10px] text-muted-foreground",
						children: role === "customer" ? "Customer" : "Credit Manager"
					})]
				})]
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("button", {
				onClick: () => {
					logout();
					window.location.href = role === "customer" ? "/customer/login" : "/credit-manager/login";
				},
				className: cn("flex h-9 w-full items-center gap-3 rounded-md px-3 text-xs font-semibold text-muted-foreground hover:bg-muted", compact && "justify-center"),
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(LogOut, { className: "size-4" }), !compact && "Logout"]
			})]
		})
	] });
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
		className: "min-h-screen",
		children: [
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("aside", {
				className: cn("fixed inset-y-0 left-0 z-30 hidden border-r bg-card transition-all md:flex md:flex-col", compact ? "w-18" : "w-64"),
				children: [sidebar, /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
					variant: "outline",
					size: "icon",
					className: "absolute -right-4 top-21 rounded-full",
					onClick: () => setCompact(!compact),
					"aria-label": "Toggle sidebar",
					children: compact ? /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ChevronRight, {}) : /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ChevronLeft, {})
				})]
			}),
			mobile && /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: "fixed inset-0 z-50 md:hidden",
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
					className: "absolute inset-0 bg-foreground/30",
					onClick: () => setMobile(false),
					"aria-label": "Close navigation"
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("aside", {
					className: "relative flex h-full w-72 flex-col bg-card",
					children: [sidebar, /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
						variant: "ghost",
						size: "icon",
						className: "absolute right-2 top-4",
						onClick: () => setMobile(false),
						children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(X, {})
					})]
				})]
			}),
			/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
				className: cn("transition-all", compact ? "md:pl-18" : "md:pl-64"),
				children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("header", {
					className: "sticky top-0 z-20 flex h-18 items-center justify-between border-b bg-background/95 px-4 backdrop-blur sm:px-6",
					children: [/* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex items-center gap-3",
						children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Button, {
							variant: "outline",
							size: "icon",
							className: "md:hidden",
							onClick: () => setMobile(true),
							children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Menu, {})
						}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
							className: "relative hidden lg:block",
							children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Search, { className: "absolute left-3 top-2.5 size-4 text-muted-foreground" }), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("input", {
								className: "h-9 w-72 rounded-md border bg-card pl-9 pr-3 text-sm",
								placeholder: "Search customers, requests..."
							})]
						})]
					}), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
						className: "flex items-center gap-2",
						children: [
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: "hidden rounded-full bg-secondary px-3 py-1 text-xs font-bold text-primary sm:inline",
								children: role === "customer" ? "CUSTOMER" : "CREDIT MANAGER"
							}),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)(NotificationDropdown, { role }),
							/* @__PURE__ */ (0, import_jsx_runtime.jsx)("span", {
								className: "grid size-9 place-items-center rounded-full bg-navy text-xs font-bold text-primary-foreground",
								children: role === "customer" ? "C" : "CM"
							})
						]
					})]
				}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("main", {
					className: "page-enter mx-auto max-w-400 p-4 sm:p-6 lg:p-8",
					children
				})]
			})
		]
	});
}
//#endregion
export { money as _, DigitalTwinFlow as a, FinancialMetricCard as c, ProposalCard as d, ProposalVersionHistory as f, cn as g, StatusBadge as h, ConversationThread as i, NegotiationTimeline as l, SimulationHistory as m, Button as n, EstimateNote as o, Section as p, ComparisonChart as r, FinancialHealthCard as s, AppShell as t, PageHeader as u };
