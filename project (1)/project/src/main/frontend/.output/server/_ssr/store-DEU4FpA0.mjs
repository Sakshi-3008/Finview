import { i as __toESM } from "../_runtime.mjs";
import { C as requestModification, E as setAuth, T as sendMessage, _ as managerCase, b as managerRespond, c as getAuth, f as getNegotiation, i as approveProposal, o as createProposal, t as acceptProposal } from "./api-kew5xspW.mjs";
import { u as require_react } from "../_libs/@floating-ui/react-dom+[...].mjs";
import { o as require_jsx_runtime } from "../_libs/@radix-ui/react-collection+[...].mjs";
//#region node_modules/.nitro/vite/services/ssr/assets/store-DEU4FpA0.js
var import_react = /* @__PURE__ */ __toESM(require_react());
var import_jsx_runtime = require_jsx_runtime();
var C = (0, import_react.createContext)(void 0);
function mapProposal(p) {
	return {
		version: p.version,
		emi: p.emi,
		tenure: p.tenure,
		total: p.estimatedTotalRepayment,
		stress: p.estimatedStress,
		risk: p.estimatedRisk,
		recovery: p.expectedRecovery,
		policy: p.policyConstraintStatus
	};
}
function mapMessage(m) {
	return {
		id: m.id,
		sender: m.senderRole === "CUSTOMER" ? "customer" : "manager",
		text: m.message,
		time: new Date(m.createdAt).toLocaleString(),
		proposal: void 0
	};
}
function BankingProvider({ children }) {
	const [authState, setAuthState] = (0, import_react.useState)(() => getAuth());
	const [request, setRequest] = (0, import_react.useState)(null);
	const [status, setStatusState] = (0, import_react.useState)("SUBMITTED");
	const [proposal, setProposal] = (0, import_react.useState)({
		version: 1,
		emi: 0,
		tenure: 0,
		total: 0,
		stress: "—",
		risk: "—",
		recovery: "—",
		policy: "—"
	});
	const [proposals, setProposals] = (0, import_react.useState)([]);
	const [messages, setMessages] = (0, import_react.useState)([]);
	const [simulations, setSimulations] = (0, import_react.useState)([]);
	const refreshRequest = async (id) => {
		if (!id) return;
		const c = authState?.role === "CREDIT_MANAGER" ? await managerCase(id) : await getNegotiation(id);
		setRequest(c);
		setStatusState(c.request.status);
		const ps = (c.proposals || []).map(mapProposal);
		setProposals(ps);
		if (ps[0]) setProposal(ps[0]);
		setMessages((c.messages || []).map(mapMessage));
	};
	const logout = () => {
		setAuth(null);
		setAuthState(null);
		setRequest(null);
	};
	const saveAuth = (u) => {
		setAuth(u);
		setAuthState(u);
	};
	const value = (0, import_react.useMemo)(() => ({
		auth: authState,
		logout,
		status,
		setStatus: (s) => {
			setStatusState(s);
		},
		request,
		proposal,
		proposals,
		messages,
		simulations,
		refreshRequest,
		selectProposal: setProposal,
		createProposal: async () => {
			if (!request || !authState) return;
			const next = {
				planName: `Proposal V${proposals.length + 1}`,
				emi: proposal.emi,
				tenure: proposal.tenure,
				estimatedTotalRepayment: proposal.total,
				estimatedStress: proposal.stress,
				estimatedRisk: proposal.risk,
				expectedRecovery: proposal.recovery,
				policyConstraintStatus: proposal.policy,
				creditManagerMessage: "Prepared for customer review.",
				createdBy: authState.userId
			};
			await createProposal(request.request.requestId, next);
			await refreshRequest(request.request.requestId);
		},
		sendMessage: async (sender, text) => {
			if (!request || !authState) return;
			await sendMessage(request.request.requestId, {
				senderId: authState.userId,
				senderRole: authState.role,
				message: text
			});
			await refreshRequest(request.request.requestId);
		},
		acceptProposal: async () => {
			if (!request || !authState) return;
			await acceptProposal(request.request.requestId, proposal.version, authState.userId);
			await refreshRequest(request.request.requestId);
		},
		modifyProposal: async (requestedChange, message) => {
			if (!request || !authState) return;
			await requestModification(request.request.requestId, authState.userId, {
				requestedChange,
				message
			});
			await refreshRequest(request.request.requestId);
		},
		approveSelected: async () => {
			if (!request || !authState) return;
			await approveProposal(request.request.requestId, proposal.version, authState.userId);
			await refreshRequest(request.request.requestId);
		},
		managerRespond: async (action, message) => {
			if (!request || !authState) return;
			await managerRespond(request.request.requestId, {
				action,
				message
			}, authState.userId);
			await refreshRequest(request.request.requestId);
		}
	}), [
		authState,
		request,
		status,
		proposal,
		proposals,
		messages,
		simulations
	]);
	value.setAuth = saveAuth;
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(C.Provider, {
		value,
		children
	});
}
function useBanking() {
	const v = (0, import_react.useContext)(C);
	if (!v) throw new Error("BankingProvider missing");
	return v;
}
//#endregion
export { useBanking as n, BankingProvider as t };
