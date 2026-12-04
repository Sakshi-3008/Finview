import { r as __exportAll$1 } from "../_runtime.mjs";
//#region node_modules/.nitro/vite/services/ssr/assets/api-kew5xspW.js
var api_kew5xspW_exports = /* @__PURE__ */ __exportAll$1({
	C: () => requestModification,
	D: () => simulate,
	E: () => setAuth,
	O: () => simulations,
	S: () => registerCustomer,
	T: () => sendMessage,
	_: () => managerCase,
	a: () => createNegotiation,
	b: () => managerRespond,
	c: () => getAuth,
	d: () => getHistory,
	f: () => getNegotiation,
	g: () => login,
	h: () => getTwin,
	i: () => approveProposal,
	l: () => getCustomer,
	m: () => getProfile,
	n: () => api,
	o: () => createProposal,
	p: () => getOnboardingStatus,
	r: () => api_exports,
	s: () => deleteSimulation,
	t: () => acceptProposal,
	u: () => getGoals,
	v: () => managerNegotiations,
	w: () => saveOnboarding,
	x: () => myNegotiations,
	y: () => managerPlanCandidates
});
var __defProp = Object.defineProperty;
var __exportAll = (all, no_symbols) => {
	let target = {};
	for (var name in all) __defProp(target, name, {
		get: all[name],
		enumerable: true
	});
	if (!no_symbols) __defProp(target, Symbol.toStringTag, { value: "Module" });
	return target;
};
var api_exports = /* @__PURE__ */ __exportAll({
	API_BASE: () => API_BASE,
	acceptProposal: () => acceptProposal,
	api: () => api,
	approveProposal: () => approveProposal,
	createNegotiation: () => createNegotiation,
	createProposal: () => createProposal,
	deleteSimulation: () => deleteSimulation,
	getAuth: () => getAuth,
	getCustomer: () => getCustomer,
	getGoals: () => getGoals,
	getHistory: () => getHistory,
	getNegotiation: () => getNegotiation,
	getOnboardingStatus: () => getOnboardingStatus,
	getProfile: () => getProfile,
	getTwin: () => getTwin,
	login: () => login,
	managerCase: () => managerCase,
	managerNegotiations: () => managerNegotiations,
	managerPlanCandidates: () => managerPlanCandidates,
	managerRespond: () => managerRespond,
	myNegotiations: () => myNegotiations,
	registerCustomer: () => registerCustomer,
	requestModification: () => requestModification,
	saveOnboarding: () => saveOnboarding,
	sendMessage: () => sendMessage,
	setAuth: () => setAuth,
	simulate: () => simulate,
	simulations: () => simulations
});
var API_BASE = "http://localhost:8080/api".replace(/\/$/, "");
function getAuth() {
	try {
		const raw = localStorage.getItem("fdi_auth");
		return raw ? JSON.parse(raw) : null;
	} catch {
		return null;
	}
}
function setAuth(user) {
	if (user) {
		localStorage.setItem("fdi_auth", JSON.stringify(user));
		if (user.token) localStorage.setItem("fdi_token", user.token);
	} else {
		localStorage.removeItem("fdi_auth");
		localStorage.removeItem("fdi_token");
	}
}
async function api(path, options = {}) {
	const token = getAuth()?.token || localStorage.getItem("fdi_token");
	const headers = {
		"Content-Type": "application/json",
		...options.headers || {}
	};
	if (token) headers["Authorization"] = `Bearer ${token}`;
	const res = await fetch(`${API_BASE}${path}`, {
		...options,
		headers
	});
	if (res.status === 401 && !path.startsWith("/auth/")) setAuth(null);
	if (!res.ok) {
		let msg = `Request failed (${res.status})`;
		try {
			const b = await res.json();
			msg = b.error || b.message || msg;
		} catch {
			try {
				const text = await res.text();
				if (text) msg = text;
			} catch {}
		}
		throw new Error(msg);
	}
	return res.status === 204 ? void 0 : await res.json();
}
var login = async (userId, password, role) => {
	const user = await api("/auth/login", {
		method: "POST",
		body: JSON.stringify({
			userId,
			password,
			role
		})
	});
	setAuth(user);
	return user;
};
var getProfile = (id) => api(`/financial-profiles/${id}`);
var getTwin = (id) => api(`/digital-twins/${id}`);
var simulate = (id, body) => api(`/digital-twins/${id}/simulate`, {
	method: "POST",
	body: JSON.stringify(body)
});
var simulations = (id) => api(`/digital-twins/${id}/simulations`);
var deleteSimulation = (customerId, simulationId) => api(`/digital-twins/${customerId}/simulations/${simulationId}`, { method: "DELETE" });
var getCustomer = (id) => api(`/customers/${id}`);
var getHistory = (id) => api(`/customers/${id}/repayment-history`);
var createNegotiation = (body) => api("/negotiations", {
	method: "POST",
	body: JSON.stringify(body)
});
var myNegotiations = (id) => api(`/negotiations/my-requests?customerId=${encodeURIComponent(id)}`);
var getNegotiation = (id) => api(`/negotiations/${id}`);
var sendMessage = (id, body) => api(`/negotiations/${id}/messages`, {
	method: "POST",
	body: JSON.stringify(body)
});
var requestModification = (id, customerId, body) => api(`/negotiations/${id}/modification?customerId=${encodeURIComponent(customerId)}`, {
	method: "POST",
	body: JSON.stringify(body)
});
var acceptProposal = (id, version, customerId) => api(`/negotiations/${id}/proposals/${version}/accept?customerId=${encodeURIComponent(customerId)}`, { method: "POST" });
var managerNegotiations = () => api("/credit-manager/negotiations");
var managerCase = (id) => api(`/credit-manager/negotiations/${id}`);
var createProposal = (id, body) => api(`/credit-manager/negotiations/${id}/proposals`, {
	method: "POST",
	body: JSON.stringify(body)
});
var approveProposal = (id, version, managerId) => api(`/credit-manager/negotiations/${id}/proposals/${version}/approve?managerId=${encodeURIComponent(managerId)}`, { method: "POST" });
var managerRespond = (id, body, managerId) => api(`/credit-manager/negotiations/${id}/respond?managerId=${encodeURIComponent(managerId)}`, {
	method: "POST",
	body: JSON.stringify(body)
});
var registerCustomer = (body) => api("/auth/register/customer", {
	method: "POST",
	body: JSON.stringify(body)
});
var managerPlanCandidates = (id, targetEmi, targetTenure) => {
	const p = new URLSearchParams();
	if (targetEmi !== void 0 && targetEmi !== null && targetEmi > 0) p.set("targetEmi", String(targetEmi));
	if (targetTenure !== void 0 && targetTenure !== null && targetTenure > 0) p.set("targetTenure", String(targetTenure));
	const q = p.toString();
	return api(`/credit-manager/negotiations/${id}/repayment-plans${q ? `?${q}` : ""}`);
};
var saveOnboarding = (customerId, body) => api(`/customers/${customerId}/onboarding`, {
	method: "POST",
	body: JSON.stringify(body)
});
var getGoals = (customerId) => api(`/customers/${customerId}/goals`);
var getOnboardingStatus = (customerId) => api(`/customers/${customerId}/onboarding-status`);
//#endregion
export { requestModification as C, simulate as D, setAuth as E, simulations as O, registerCustomer as S, sendMessage as T, managerCase as _, createNegotiation as a, managerRespond as b, getAuth as c, getHistory as d, getNegotiation as f, login as g, getTwin as h, approveProposal as i, getCustomer as l, getProfile as m, api as n, createProposal as o, getOnboardingStatus as p, api_kew5xspW_exports as r, deleteSimulation as s, acceptProposal as t, getGoals as u, managerNegotiations as v, saveOnboarding as w, myNegotiations as x, managerPlanCandidates as y };
