import { i as __toESM } from "../_runtime.mjs";
import { u as require_react } from "../_libs/@floating-ui/react-dom+[...].mjs";
import { o as require_jsx_runtime } from "../_libs/@radix-ui/react-collection+[...].mjs";
import { t as BankingProvider } from "./store-DEU4FpA0.mjs";
import { c as HeadContent, d as createRouter, f as Outlet, g as Link, h as createRootRouteWithContext, j as redirect, m as createFileRoute, p as lazyRouteComponent, s as Scripts, y as useRouter } from "../_libs/@tanstack/react-router+[...].mjs";
import { t as Route$18 } from "./credit-manager.requests._id.conversation-CvuKUR24.mjs";
import { t as Route$19 } from "./credit-manager.requests._id.digital-twin-Dqijcp4y.mjs";
import { t as Route$20 } from "./credit-manager.requests._id.index-CCD5Ykes.mjs";
import { t as Route$21 } from "./credit-manager.requests._id.repayment-plans-CNqDdtCO.mjs";
import { t as Route$22 } from "./credit-manager.requests._id.review-jOCOoJEO.mjs";
import { t as Route$23 } from "./credit-manager.requests._id.scenarios-DgsewsE5.mjs";
import { t as Route$24 } from "./credit-manager.requests._id.simulation-Baw1D9PE.mjs";
import { t as Route$25 } from "./customer.requests._id.index-b4vOgWU5.mjs";
import { t as Route$26 } from "./customer.requests._id.proposal-6uzh5aVg.mjs";
import { t as Route$27 } from "./customer.requests._id.conversation-CHSsMUJF.mjs";
import { t as QueryClientProvider } from "../_libs/tanstack__react-query.mjs";
import { t as QueryClient } from "../_libs/tanstack__query-core.mjs";
//#region node_modules/.nitro/vite/services/ssr/assets/router-B1kxoyYt.js
var import_react = /* @__PURE__ */ __toESM(require_react());
var import_jsx_runtime = require_jsx_runtime();
var styles_default = "/assets/styles-DKX2HbOU.css";
function reportLovableError(error, context = {}) {
	if (typeof window === "undefined") return;
	window.__lovableEvents?.captureException?.(error, {
		source: "react_error_boundary",
		route: window.location.pathname,
		...context
	}, {
		mechanism: "react_error_boundary",
		handled: false,
		severity: "error"
	});
	const message = error instanceof Response ? `Response ${error.status}${error.url ? ` at ${error.url}` : ""}` : error instanceof Error ? error.message : String(error);
	const stack = error instanceof Error ? error.stack : void 0;
	window.__lovableReportRuntimeError?.({
		message,
		...stack !== void 0 && { stack },
		filename: window.location.pathname
	});
}
function NotFoundComponent() {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("main", {
		className: "flex min-h-screen items-center justify-center p-6",
		children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "panel max-w-md p-10 text-center",
			children: [
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("div", {
					className: "text-6xl font-bold text-primary",
					children: "404"
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h1", {
					className: "mt-4 text-xl font-semibold",
					children: "Page not found"
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)("p", {
					className: "mt-2 text-sm text-muted-foreground",
					children: "The page you requested is not available."
				}),
				/* @__PURE__ */ (0, import_jsx_runtime.jsx)(Link, {
					to: "/",
					className: "mt-6 inline-flex rounded-md bg-primary px-4 py-2 text-sm font-semibold text-primary-foreground",
					children: "Return to portal"
				})
			]
		})
	});
}
function ErrorComponent({ error, reset }) {
	const router = useRouter();
	(0, import_react.useEffect)(() => reportLovableError(error, { boundary: "root" }), [error]);
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)("main", {
		className: "flex min-h-screen items-center justify-center p-6",
		children: /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("div", {
			className: "panel p-10 text-center",
			children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("h1", {
				className: "text-xl font-semibold",
				children: "This page did not load"
			}), /* @__PURE__ */ (0, import_jsx_runtime.jsx)("button", {
				className: "mt-5 rounded-md bg-primary px-4 py-2 text-primary-foreground",
				onClick: () => {
					router.invalidate();
					reset();
				},
				children: "Try again"
			})]
		})
	});
}
var Route$17 = createRootRouteWithContext()({
	head: () => ({
		meta: [
			{ charSet: "utf-8" },
			{
				name: "viewport",
				content: "width=device-width, initial-scale=1"
			},
			{ title: "Financial Decision Intelligence" },
			{
				name: "description",
				content: "Digital Twin and repayment negotiation workspace"
			}
		],
		links: [
			{
				rel: "stylesheet",
				href: styles_default
			},
			{
				rel: "preconnect",
				href: "https://fonts.googleapis.com"
			},
			{
				rel: "preconnect",
				href: "https://fonts.gstatic.com",
				crossOrigin: "anonymous"
			},
			{
				rel: "stylesheet",
				href: "https://fonts.googleapis.com/css2?family=Manrope:wght@400;500;600;700;800&display=swap"
			}
		]
	}),
	shellComponent: RootShell,
	component: RootComponent,
	notFoundComponent: NotFoundComponent,
	errorComponent: ErrorComponent
});
function RootShell({ children }) {
	return /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("html", {
		lang: "en",
		children: [/* @__PURE__ */ (0, import_jsx_runtime.jsx)("head", { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(HeadContent, {}) }), /* @__PURE__ */ (0, import_jsx_runtime.jsxs)("body", { children: [children, /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Scripts, {})] })]
	});
}
function RootComponent() {
	const { queryClient } = Route$17.useRouteContext();
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(QueryClientProvider, {
		client: queryClient,
		children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(BankingProvider, { children: /* @__PURE__ */ (0, import_jsx_runtime.jsx)(Outlet, {}) })
	});
}
var $$splitComponentImporter$16 = () => import("./routes-DTEZEvkE.mjs");
var Route$16 = createFileRoute("/")({
	beforeLoad: () => {
		throw redirect({ to: "/customer/login" });
	},
	head: () => ({ meta: [
		{ title: "Financial Decision Intelligence" },
		{
			name: "description",
			content: "Financial Digital Twin and repayment negotiation system."
		},
		{
			property: "og:title",
			content: "Financial Decision Intelligence"
		},
		{
			property: "og:description",
			content: "Financial Digital Twin and repayment negotiation system."
		},
		{
			property: "og:type",
			content: "website"
		},
		{
			name: "twitter:card",
			content: "summary_large_image"
		}
	] }),
	component: lazyRouteComponent($$splitComponentImporter$16, "component")
});
var $$splitComponentImporter$15 = () => import("./credit-manager.dashboard-BwQTO8YZ.mjs");
var Route$15 = createFileRoute("/credit-manager/dashboard")({
	head: () => ({ meta: [
		{ title: "Credit Manager Dashboard — Financial Decision Intelligence" },
		{
			name: "description",
			content: "Credit Manager Dashboard in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:title",
			content: "Credit Manager Dashboard — Financial Decision Intelligence"
		},
		{
			property: "og:description",
			content: "Credit Manager Dashboard in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:type",
			content: "website"
		},
		{
			name: "twitter:card",
			content: "summary_large_image"
		}
	] }),
	component: lazyRouteComponent($$splitComponentImporter$15, "component")
});
var $$splitComponentImporter$14 = () => import("./credit-manager.history-CZgFnPtd.mjs");
var Route$14 = createFileRoute("/credit-manager/history")({
	head: () => ({ meta: [
		{ title: "Request History — Financial Decision Intelligence" },
		{
			name: "description",
			content: "Request History in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:title",
			content: "Request History — Financial Decision Intelligence"
		},
		{
			property: "og:description",
			content: "Request History in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:type",
			content: "website"
		},
		{
			name: "twitter:card",
			content: "summary_large_image"
		}
	] }),
	component: lazyRouteComponent($$splitComponentImporter$14, "component")
});
var $$splitComponentImporter$13 = () => import("./credit-manager.login-HG2T8lGO.mjs");
var Route$13 = createFileRoute("/credit-manager/login")({
	head: () => ({ meta: [
		{ title: "Credit Manager Sign In — Financial Decision Intelligence" },
		{
			name: "description",
			content: "Credit Manager Sign In in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:title",
			content: "Credit Manager Sign In — Financial Decision Intelligence"
		},
		{
			property: "og:description",
			content: "Credit Manager Sign In in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:type",
			content: "website"
		},
		{
			name: "twitter:card",
			content: "summary_large_image"
		}
	] }),
	component: lazyRouteComponent($$splitComponentImporter$13, "component")
});
var $$splitComponentImporter$12 = () => import("./credit-manager.register-nKJVDWn4.mjs");
var Route$12 = createFileRoute("/credit-manager/register")({
	beforeLoad: () => {
		throw redirect({ to: "/credit-manager/login" });
	},
	component: lazyRouteComponent($$splitComponentImporter$12, "component")
});
var $$splitComponentImporter$11 = () => import("./customer.dashboard-Dursb84i.mjs");
var Route$11 = createFileRoute("/customer/dashboard")({
	head: () => ({ meta: [
		{ title: "Financial Overview — Financial Decision Intelligence" },
		{
			name: "description",
			content: "Financial Overview in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:title",
			content: "Financial Overview — Financial Decision Intelligence"
		},
		{
			property: "og:description",
			content: "Financial Overview in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:type",
			content: "website"
		},
		{
			name: "twitter:card",
			content: "summary_large_image"
		}
	] }),
	component: lazyRouteComponent($$splitComponentImporter$11, "component")
});
var $$splitComponentImporter$10 = () => import("./customer.digital-twin-C2pzuP9q.mjs");
var Route$10 = createFileRoute("/customer/digital-twin")({
	head: () => ({ meta: [
		{ title: "My Financial Digital Twin — Financial Decision Intelligence" },
		{
			name: "description",
			content: "My Financial Digital Twin in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:title",
			content: "My Financial Digital Twin — Financial Decision Intelligence"
		},
		{
			property: "og:description",
			content: "My Financial Digital Twin in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:type",
			content: "website"
		},
		{
			name: "twitter:card",
			content: "summary_large_image"
		}
	] }),
	component: lazyRouteComponent($$splitComponentImporter$10, "component")
});
var $$splitComponentImporter$9 = () => import("./customer.history-7Kr_1GRd.mjs");
var Route$9 = createFileRoute("/customer/history")({
	head: () => ({ meta: [
		{ title: "Negotiation History — Financial Decision Intelligence" },
		{
			name: "description",
			content: "Negotiation History in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:title",
			content: "Negotiation History — Financial Decision Intelligence"
		},
		{
			property: "og:description",
			content: "Negotiation History in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:type",
			content: "website"
		},
		{
			name: "twitter:card",
			content: "summary_large_image"
		}
	] }),
	component: lazyRouteComponent($$splitComponentImporter$9, "component")
});
var $$splitComponentImporter$8 = () => import("./customer.login-CXjNj_5y.mjs");
var Route$8 = createFileRoute("/customer/login")({
	head: () => ({ meta: [
		{ title: "Customer Sign In — Financial Decision Intelligence" },
		{
			name: "description",
			content: "Customer Sign In in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:title",
			content: "Customer Sign In — Financial Decision Intelligence"
		},
		{
			property: "og:description",
			content: "Customer Sign In in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:type",
			content: "website"
		},
		{
			name: "twitter:card",
			content: "summary_large_image"
		}
	] }),
	component: lazyRouteComponent($$splitComponentImporter$8, "component")
});
var $$splitComponentImporter$7 = () => import("./customer.onboarding-C9M4AaYD.mjs");
var Route$7 = createFileRoute("/customer/onboarding")({
	head: () => ({ meta: [{ title: "Financial Onboarding — Financial Decision Intelligence" }, {
		name: "description",
		content: "Complete customer financial onboarding to generate your Financial Digital Twin."
	}] }),
	component: lazyRouteComponent($$splitComponentImporter$7, "component")
});
var $$splitComponentImporter$6 = () => import("./customer.profile-BOT7Q-5a.mjs");
var Route$6 = createFileRoute("/customer/profile")({
	head: () => ({ meta: [
		{ title: "My Financial Profile — Financial Decision Intelligence" },
		{
			name: "description",
			content: "My Financial Profile in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:title",
			content: "My Financial Profile — Financial Decision Intelligence"
		},
		{
			property: "og:description",
			content: "My Financial Profile in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:type",
			content: "website"
		},
		{
			name: "twitter:card",
			content: "summary_large_image"
		}
	] }),
	component: lazyRouteComponent($$splitComponentImporter$6, "component")
});
var $$splitComponentImporter$5 = () => import("./customer.register-By0_GqJy.mjs");
var Route$5 = createFileRoute("/customer/register")({
	head: () => ({ meta: [
		{ title: "Customer Registration — Financial Decision Intelligence" },
		{
			name: "description",
			content: "Register a customer account in the Financial Decision Intelligence platform."
		},
		{
			property: "og:title",
			content: "Customer Registration — Financial Decision Intelligence"
		},
		{
			property: "og:description",
			content: "Register a customer account in the Financial Decision Intelligence platform."
		},
		{
			property: "og:type",
			content: "website"
		},
		{
			name: "twitter:card",
			content: "summary_large_image"
		}
	] }),
	component: lazyRouteComponent($$splitComponentImporter$5, "component")
});
var $$splitComponentImporter$4 = () => import("./customer.repayment-request-CoI__v39.mjs");
var Route$4 = createFileRoute("/customer/repayment-request")({
	head: () => ({ meta: [
		{ title: "Request Repayment Review — Financial Decision Intelligence" },
		{
			name: "description",
			content: "Request Repayment Review in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:title",
			content: "Request Repayment Review — Financial Decision Intelligence"
		},
		{
			property: "og:description",
			content: "Request Repayment Review in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:type",
			content: "website"
		},
		{
			name: "twitter:card",
			content: "summary_large_image"
		}
	] }),
	component: lazyRouteComponent($$splitComponentImporter$4, "component")
});
var $$splitComponentImporter$3 = () => import("./customer.simulator-ADasrh8T.mjs");
var Route$3 = createFileRoute("/customer/simulator")({
	head: () => ({ meta: [
		{ title: "What-If Simulator — Financial Decision Intelligence" },
		{
			name: "description",
			content: "What-If Simulator in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:title",
			content: "What-If Simulator — Financial Decision Intelligence"
		},
		{
			property: "og:description",
			content: "What-If Simulator in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:type",
			content: "website"
		},
		{
			name: "twitter:card",
			content: "summary_large_image"
		}
	] }),
	component: lazyRouteComponent($$splitComponentImporter$3, "component")
});
var $$splitComponentImporter$2 = () => import("./credit-manager.requests.index-gC31ZKtz.mjs");
var Route$2 = createFileRoute("/credit-manager/requests/")({
	head: () => ({ meta: [
		{ title: "Negotiation Requests — Financial Decision Intelligence" },
		{
			name: "description",
			content: "Negotiation Requests in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:title",
			content: "Negotiation Requests — Financial Decision Intelligence"
		},
		{
			property: "og:description",
			content: "Negotiation Requests in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:type",
			content: "website"
		},
		{
			name: "twitter:card",
			content: "summary_large_image"
		}
	] }),
	component: lazyRouteComponent($$splitComponentImporter$2, "component")
});
var $$splitComponentImporter$1 = () => import("./customer.requests.index-CZqxpT5h.mjs");
var Route$1 = createFileRoute("/customer/requests/")({
	head: () => ({ meta: [
		{ title: "My Repayment Requests — Financial Decision Intelligence" },
		{
			name: "description",
			content: "My Repayment Requests in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:title",
			content: "My Repayment Requests — Financial Decision Intelligence"
		},
		{
			property: "og:description",
			content: "My Repayment Requests in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:type",
			content: "website"
		},
		{
			name: "twitter:card",
			content: "summary_large_image"
		}
	] }),
	component: lazyRouteComponent($$splitComponentImporter$1, "component")
});
var $$splitComponentImporter = () => import("./customer.simulation._id-C97x1rsg.mjs");
var Route = createFileRoute("/customer/simulation/$id")({
	head: () => ({ meta: [
		{ title: "Saved Simulation — Financial Decision Intelligence" },
		{
			name: "description",
			content: "Saved Simulation in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:title",
			content: "Saved Simulation — Financial Decision Intelligence"
		},
		{
			property: "og:description",
			content: "Saved Simulation in the Financial Decision Intelligence banking workspace."
		},
		{
			property: "og:type",
			content: "website"
		},
		{
			name: "twitter:card",
			content: "summary_large_image"
		}
	] }),
	component: lazyRouteComponent($$splitComponentImporter, "component")
});
var IndexRoute = Route$16.update({
	id: "/",
	path: "/",
	getParentRoute: () => Route$17
});
var CreditManagerDashboardRoute = Route$15.update({
	id: "/credit-manager/dashboard",
	path: "/credit-manager/dashboard",
	getParentRoute: () => Route$17
});
var CreditManagerHistoryRoute = Route$14.update({
	id: "/credit-manager/history",
	path: "/credit-manager/history",
	getParentRoute: () => Route$17
});
var CreditManagerLoginRoute = Route$13.update({
	id: "/credit-manager/login",
	path: "/credit-manager/login",
	getParentRoute: () => Route$17
});
var CreditManagerRegisterRoute = Route$12.update({
	id: "/credit-manager/register",
	path: "/credit-manager/register",
	getParentRoute: () => Route$17
});
var CustomerDashboardRoute = Route$11.update({
	id: "/customer/dashboard",
	path: "/customer/dashboard",
	getParentRoute: () => Route$17
});
var CustomerDigitalTwinRoute = Route$10.update({
	id: "/customer/digital-twin",
	path: "/customer/digital-twin",
	getParentRoute: () => Route$17
});
var CustomerHistoryRoute = Route$9.update({
	id: "/customer/history",
	path: "/customer/history",
	getParentRoute: () => Route$17
});
var CustomerLoginRoute = Route$8.update({
	id: "/customer/login",
	path: "/customer/login",
	getParentRoute: () => Route$17
});
var CustomerOnboardingRoute = Route$7.update({
	id: "/customer/onboarding",
	path: "/customer/onboarding",
	getParentRoute: () => Route$17
});
var CustomerProfileRoute = Route$6.update({
	id: "/customer/profile",
	path: "/customer/profile",
	getParentRoute: () => Route$17
});
var CustomerRegisterRoute = Route$5.update({
	id: "/customer/register",
	path: "/customer/register",
	getParentRoute: () => Route$17
});
var CustomerRepaymentRequestRoute = Route$4.update({
	id: "/customer/repayment-request",
	path: "/customer/repayment-request",
	getParentRoute: () => Route$17
});
var CustomerSimulatorRoute = Route$3.update({
	id: "/customer/simulator",
	path: "/customer/simulator",
	getParentRoute: () => Route$17
});
var CreditManagerRequestsIndexRoute = Route$2.update({
	id: "/credit-manager/requests/",
	path: "/credit-manager/requests/",
	getParentRoute: () => Route$17
});
var CustomerRequestsIndexRoute = Route$1.update({
	id: "/customer/requests/",
	path: "/customer/requests/",
	getParentRoute: () => Route$17
});
var CustomerSimulationIdRoute = Route.update({
	id: "/customer/simulation/$id",
	path: "/customer/simulation/$id",
	getParentRoute: () => Route$17
});
var CreditManagerRequestsIdIndexRoute = Route$20.update({
	id: "/credit-manager/requests/$id/",
	path: "/credit-manager/requests/$id/",
	getParentRoute: () => Route$17
});
var CreditManagerRequestsIdConversationRoute = Route$18.update({
	id: "/credit-manager/requests/$id/conversation",
	path: "/credit-manager/requests/$id/conversation",
	getParentRoute: () => Route$17
});
var CreditManagerRequestsIdDigitalTwinRoute = Route$19.update({
	id: "/credit-manager/requests/$id/digital-twin",
	path: "/credit-manager/requests/$id/digital-twin",
	getParentRoute: () => Route$17
});
var CreditManagerRequestsIdRepaymentPlansRoute = Route$21.update({
	id: "/credit-manager/requests/$id/repayment-plans",
	path: "/credit-manager/requests/$id/repayment-plans",
	getParentRoute: () => Route$17
});
var CreditManagerRequestsIdReviewRoute = Route$22.update({
	id: "/credit-manager/requests/$id/review",
	path: "/credit-manager/requests/$id/review",
	getParentRoute: () => Route$17
});
var CreditManagerRequestsIdScenariosRoute = Route$23.update({
	id: "/credit-manager/requests/$id/scenarios",
	path: "/credit-manager/requests/$id/scenarios",
	getParentRoute: () => Route$17
});
var CreditManagerRequestsIdSimulationRoute = Route$24.update({
	id: "/credit-manager/requests/$id/simulation",
	path: "/credit-manager/requests/$id/simulation",
	getParentRoute: () => Route$17
});
var CustomerRequestsIdIndexRoute = Route$25.update({
	id: "/customer/requests/$id/",
	path: "/customer/requests/$id/",
	getParentRoute: () => Route$17
});
var rootRouteChildren = {
	IndexRoute,
	CreditManagerDashboardRoute,
	CreditManagerHistoryRoute,
	CreditManagerLoginRoute,
	CreditManagerRegisterRoute,
	CustomerDashboardRoute,
	CustomerDigitalTwinRoute,
	CustomerHistoryRoute,
	CustomerLoginRoute,
	CustomerOnboardingRoute,
	CustomerProfileRoute,
	CustomerRegisterRoute,
	CustomerRepaymentRequestRoute,
	CustomerSimulatorRoute,
	CustomerSimulationIdRoute,
	CreditManagerRequestsIndexRoute,
	CustomerRequestsIndexRoute,
	CreditManagerRequestsIdConversationRoute,
	CreditManagerRequestsIdDigitalTwinRoute,
	CreditManagerRequestsIdRepaymentPlansRoute,
	CreditManagerRequestsIdReviewRoute,
	CreditManagerRequestsIdScenariosRoute,
	CreditManagerRequestsIdSimulationRoute,
	CustomerRequestsIdConversationRoute: Route$27.update({
		id: "/customer/requests/$id/conversation",
		path: "/customer/requests/$id/conversation",
		getParentRoute: () => Route$17
	}),
	CustomerRequestsIdProposalRoute: Route$26.update({
		id: "/customer/requests/$id/proposal",
		path: "/customer/requests/$id/proposal",
		getParentRoute: () => Route$17
	}),
	CreditManagerRequestsIdIndexRoute,
	CustomerRequestsIdIndexRoute
};
var routeTree = Route$17._addFileChildren(rootRouteChildren)._addFileTypes();
var getRouter = () => {
	const queryClient = new QueryClient();
	return createRouter({
		routeTree,
		context: { queryClient },
		scrollRestoration: true,
		defaultPreloadStaleTime: 0
	});
};
//#endregion
export { getRouter };
