globalThis.__nitro_main__ = import.meta.url;
import { i as HTTPError, n as defineLazyEventHandler, t as H3Core } from "./_libs/h3+rou3+srvx.mjs";
import { t as HookableCore } from "./_libs/hookable.mjs";
import { r as FastResponse } from "./_libs/h3-v2+rou3+srvx.mjs";
//#region #nitro-vite-setup
function lazyService(loader) {
	let promise, mod;
	return { fetch(req) {
		if (mod) return mod.fetch(req);
		if (!promise) promise = loader().then((_mod) => mod = _mod.default || _mod);
		return promise.then((mod) => mod.fetch(req));
	} };
}
var services = { ["ssr"]: lazyService(() => import("./_ssr/ssr.mjs")) };
globalThis.__nitro_vite_envs__ = services;
//#endregion
//#region #nitro/virtual/public-assets-data
var public_assets_data_default = {
	"/assets/api-BIZzNT2u.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"1000-kpVTscFCN8p71wQWtXV+nzfst9A\"",
		"mtime": "2026-11-12T07:05:00.384Z",
		"size": 4096,
		"path": "../public/assets/api-BIZzNT2u.js"
	},
	"/assets/credit-manager.dashboard-Cx5AHQbP.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"9a-KUFa/Dg3N+uka3dAeCosMeytQuo\"",
		"mtime": "2026-11-12T07:05:00.392Z",
		"size": 154,
		"path": "../public/assets/credit-manager.dashboard-Cx5AHQbP.js"
	},
	"/assets/credit-manager.history-BE1lmX5N.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"98-EHwZqaU4OpVBmVaaw/Xo5+52tw4\"",
		"mtime": "2026-11-12T07:05:00.405Z",
		"size": 152,
		"path": "../public/assets/credit-manager.history-BE1lmX5N.js"
	},
	"/assets/credit-manager.login-l-xaKdRV.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"90-8KMTKG7qW3eN1jbAat0ZCNYzdJc\"",
		"mtime": "2026-11-12T07:05:00.411Z",
		"size": 144,
		"path": "../public/assets/credit-manager.login-l-xaKdRV.js"
	},
	"/assets/credit-manager.register-DJ7LAi8J.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"26-SoFMfAHVJ5oqB5t+mpFRoQvFIoc\"",
		"mtime": "2026-11-12T07:05:00.420Z",
		"size": 38,
		"path": "../public/assets/credit-manager.register-DJ7LAi8J.js"
	},
	"/assets/credit-manager.requests._id.conversation-BiE-iEOm.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"114-3AfPCdEI1IUp5Hugx0nFPaMY1LE\"",
		"mtime": "2026-11-12T07:05:00.429Z",
		"size": 276,
		"path": "../public/assets/credit-manager.requests._id.conversation-BiE-iEOm.js"
	},
	"/assets/credit-manager.requests._id.conversation-Dyg_iv5o.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"485-yaGW9VKEI66ERcDqvfSYQjqjkms\"",
		"mtime": "2026-11-12T07:05:00.440Z",
		"size": 1157,
		"path": "../public/assets/credit-manager.requests._id.conversation-Dyg_iv5o.js"
	},
	"/assets/credit-manager.requests._id.digital-twin-B9yG2lCv.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"114-0plr6oHEfyg1wDZ4BmOC5IaFfdQ\"",
		"mtime": "2026-11-12T07:05:00.447Z",
		"size": 276,
		"path": "../public/assets/credit-manager.requests._id.digital-twin-B9yG2lCv.js"
	},
	"/assets/credit-manager.requests.index-BNSleufr.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"99-TjbH56UkW6RLMhwi7lJRI7otHoU\"",
		"mtime": "2026-11-12T07:05:00.536Z",
		"size": 153,
		"path": "../public/assets/credit-manager.requests.index-BNSleufr.js"
	},
	"/assets/credit-manager.requests._id.digital-twin-Cfq0F68M.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"489-bgQ2+h+CEozgfzjj8hFe4Fejtu8\"",
		"mtime": "2026-11-12T07:05:00.453Z",
		"size": 1161,
		"path": "../public/assets/credit-manager.requests._id.digital-twin-Cfq0F68M.js"
	},
	"/assets/credit-manager.requests._id.index-D5J0Ryc_.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"44f-UL0G6399UiLoxSxf7GO85AowdxI\"",
		"mtime": "2026-11-12T07:05:00.469Z",
		"size": 1103,
		"path": "../public/assets/credit-manager.requests._id.index-D5J0Ryc_.js"
	},
	"/assets/credit-manager.requests._id.repayment-plans-Bie-eP9x.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"482-9VTVYtE2G6Q8nCBvRzQrShHxA6o\"",
		"mtime": "2026-11-12T07:05:00.478Z",
		"size": 1154,
		"path": "../public/assets/credit-manager.requests._id.repayment-plans-Bie-eP9x.js"
	},
	"/assets/credit-manager.requests._id.repayment-plans-98QvZN7Q.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"110-tLz22Qf5T830WH+RFw1WI9GI1tI\"",
		"mtime": "2026-11-12T07:05:00.473Z",
		"size": 272,
		"path": "../public/assets/credit-manager.requests._id.repayment-plans-98QvZN7Q.js"
	},
	"/assets/credit-manager.requests._id.review-B56RVllc.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"487-MyZPM2OxffXD4YJ750Ti/VsH3WI\"",
		"mtime": "2026-11-12T07:05:00.483Z",
		"size": 1159,
		"path": "../public/assets/credit-manager.requests._id.review-B56RVllc.js"
	},
	"/assets/credit-manager.requests._id.review-DmUW7KbR.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"108-gB6kp8NsA2m16TYToGsW5w9MvAk\"",
		"mtime": "2026-11-12T07:05:00.488Z",
		"size": 264,
		"path": "../public/assets/credit-manager.requests._id.review-DmUW7KbR.js"
	},
	"/assets/credit-manager.requests._id.scenarios-CwGHE1qG.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"478-jAcWWqMX1uKb42X3oJ85x6ARD5I\"",
		"mtime": "2026-11-12T07:05:00.498Z",
		"size": 1144,
		"path": "../public/assets/credit-manager.requests._id.scenarios-CwGHE1qG.js"
	},
	"/assets/credit-manager.requests._id.index-BLvavZiy.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"105-D1sdvhmspIXE4SgInxaPRHSuY9M\"",
		"mtime": "2026-11-12T07:05:00.463Z",
		"size": 261,
		"path": "../public/assets/credit-manager.requests._id.index-BLvavZiy.js"
	},
	"/assets/credit-manager.requests._id.simulation-Bn0rPAlM.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"48f-75g07GYhD5GbyqMMWIoSud3XwY8\"",
		"mtime": "2026-11-12T07:05:00.518Z",
		"size": 1167,
		"path": "../public/assets/credit-manager.requests._id.simulation-Bn0rPAlM.js"
	},
	"/assets/customer-pages-RxAYW89m.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"8825-ObpbiiJgwGNkyg1BrknUAxyGYzA\"",
		"mtime": "2026-11-12T07:05:00.541Z",
		"size": 34853,
		"path": "../public/assets/customer-pages-RxAYW89m.js"
	},
	"/assets/credit-manager.requests._id.scenarios-P10VLEW5.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"10e-BHUn0Afs6CCqH39Mf+fpVSrX54k\"",
		"mtime": "2026-11-12T07:05:00.505Z",
		"size": 270,
		"path": "../public/assets/credit-manager.requests._id.scenarios-P10VLEW5.js"
	},
	"/assets/customer.dashboard-CN7gDycJ.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"a0-O9TnJOlAkWiJqN6D2P1dXwl+yh4\"",
		"mtime": "2026-11-12T07:05:00.547Z",
		"size": 160,
		"path": "../public/assets/customer.dashboard-CN7gDycJ.js"
	},
	"/assets/customer.digital-twin-C31LX9n2.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"a3-1lyersckbkh0PX271UMmiJyzhGg\"",
		"mtime": "2026-11-12T07:05:00.554Z",
		"size": 163,
		"path": "../public/assets/customer.digital-twin-C31LX9n2.js"
	},
	"/assets/credit-manager.requests._id.simulation-1WE-wrea.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"110-zc70bRQoJbk5pQZ4sIZV6vxTAQU\"",
		"mtime": "2026-11-12T07:05:00.513Z",
		"size": 272,
		"path": "../public/assets/credit-manager.requests._id.simulation-1WE-wrea.js"
	},
	"/assets/customer.history-BNCl2Gnu.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"9e-lqSs1RhGJ5jcLNIUqZa0gWJdDT8\"",
		"mtime": "2026-11-12T07:05:00.561Z",
		"size": 158,
		"path": "../public/assets/customer.history-BNCl2Gnu.js"
	},
	"/assets/customer.login-CVSyRdtI.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"8b-WxSiJApFOdKsjIdD0TIk4fylRZM\"",
		"mtime": "2026-11-12T07:05:00.567Z",
		"size": 139,
		"path": "../public/assets/customer.login-CVSyRdtI.js"
	},
	"/assets/customer.register-Bh5_knQo.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"90-KkpEMvN7IZ2Lqji+s35uu1PRGb8\"",
		"mtime": "2026-11-12T07:05:00.580Z",
		"size": 144,
		"path": "../public/assets/customer.register-Bh5_knQo.js"
	},
	"/assets/customer.profile-DohUciji.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"9e-sUrblq+YWpPuc7cKvmdGROTTFDU\"",
		"mtime": "2026-11-12T07:05:00.575Z",
		"size": 158,
		"path": "../public/assets/customer.profile-DohUciji.js"
	},
	"/assets/customer.onboarding-Bhrh5kXv.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"7393-vd7A8ZZlNhOZG3KaFibiXX0Ip1s\"",
		"mtime": "2026-11-12T07:05:00.571Z",
		"size": 29587,
		"path": "../public/assets/customer.onboarding-Bhrh5kXv.js"
	},
	"/assets/customer.repayment-request-D4tdaS68.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"a8-w+LEGzh4MPPRtPYuvYqTCV7L144\"",
		"mtime": "2026-11-12T07:05:00.584Z",
		"size": 168,
		"path": "../public/assets/customer.repayment-request-D4tdaS68.js"
	},
	"/assets/customer.requests._id.conversation-e-n3s_J4.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"497-Efsj24Xw+wSFkrVhqwhwl9jn1+Y\"",
		"mtime": "2026-11-12T07:05:00.586Z",
		"size": 1175,
		"path": "../public/assets/customer.requests._id.conversation-e-n3s_J4.js"
	},
	"/assets/customer.requests.index-v3cvT6OU.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"9f-9JMN8VtoYCcX/lWgx4HvN4GWL5M\"",
		"mtime": "2026-11-12T07:05:00.604Z",
		"size": 159,
		"path": "../public/assets/customer.requests.index-v3cvT6OU.js"
	},
	"/assets/customer.requests._id.index-DEw8RB-8.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"46f-V8N7LClupVvwoJTndN/jbuXbnes\"",
		"mtime": "2026-11-12T07:05:00.591Z",
		"size": 1135,
		"path": "../public/assets/customer.requests._id.index-DEw8RB-8.js"
	},
	"/assets/customer.requests._id.index-C4sUJWWz.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"105-HQFtI5g/GvOKcmSrgmbOsktqlNY\"",
		"mtime": "2026-11-12T07:05:00.589Z",
		"size": 261,
		"path": "../public/assets/customer.requests._id.index-C4sUJWWz.js"
	},
	"/assets/customer.requests._id.proposal-BeB-bn86.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"481-MHGQh5w934w5iuyLsoSiXU3afQM\"",
		"mtime": "2026-11-12T07:05:00.596Z",
		"size": 1153,
		"path": "../public/assets/customer.requests._id.proposal-BeB-bn86.js"
	},
	"/assets/customer.requests._id.proposal-GpiGTnEQ.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"102-xvDG0EvmJ6/3bfu/OVmSwyZKujE\"",
		"mtime": "2026-11-12T07:05:00.602Z",
		"size": 258,
		"path": "../public/assets/customer.requests._id.proposal-GpiGTnEQ.js"
	},
	"/assets/customer.simulator-D9wB3dTT.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"a0-k1/HXRp+p+HGVS78Q8iD0hN4yG8\"",
		"mtime": "2026-11-12T07:05:00.615Z",
		"size": 160,
		"path": "../public/assets/customer.simulator-D9wB3dTT.js"
	},
	"/assets/customer.simulation._id-D9wB3dTT.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"a0-k1/HXRp+p+HGVS78Q8iD0hN4yG8\"",
		"mtime": "2026-11-12T07:05:00.608Z",
		"size": 160,
		"path": "../public/assets/customer.simulation._id-D9wB3dTT.js"
	},
	"/assets/customer2.requests._id.conversation-CKvKss69.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"10a-WHbJCzfE5aMUgwZM2tFeDK8edik\"",
		"mtime": "2026-11-12T07:05:00.624Z",
		"size": 266,
		"path": "../public/assets/customer2.requests._id.conversation-CKvKss69.js"
	},
	"/assets/lazyRouteComponent-BfONCi_E.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"10f1-ZTIH96lHWjEBfQLQWKmCY+dDQlY\"",
		"mtime": "2026-11-12T07:05:00.634Z",
		"size": 4337,
		"path": "../public/assets/lazyRouteComponent-BfONCi_E.js"
	},
	"/assets/index-DEpG0keJ.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"558c6-GXxXQIdo1aSWVOc1otfXVpWbALs\"",
		"mtime": "2026-11-12T07:05:00.322Z",
		"size": 350406,
		"path": "../public/assets/index-DEpG0keJ.js"
	},
	"/assets/manager-pages-DOFdKfBo.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"4d8e-KrhJXFS+qPYOPP8OwGqTQXzW9PA\"",
		"mtime": "2026-11-12T07:05:00.646Z",
		"size": 19854,
		"path": "../public/assets/manager-pages-DOFdKfBo.js"
	},
	"/assets/preload-helper-Czpn1I53.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"4ac-sE+5KsaRXTMfwOfrOATQajMSGV4\"",
		"mtime": "2026-11-12T07:05:00.658Z",
		"size": 1196,
		"path": "../public/assets/preload-helper-Czpn1I53.js"
	},
	"/assets/shell-XJLqQ4OE.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"7c90f-9Ak9nQdqdsKVhGa2gzWLysBgIG8\"",
		"mtime": "2026-11-12T07:05:00.680Z",
		"size": 510223,
		"path": "../public/assets/shell-XJLqQ4OE.js"
	},
	"/assets/routes-DJ7LAi8J.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"26-SoFMfAHVJ5oqB5t+mpFRoQvFIoc\"",
		"mtime": "2026-11-12T07:05:00.668Z",
		"size": 38,
		"path": "../public/assets/routes-DJ7LAi8J.js"
	},
	"/assets/simulator-CSm1O5r0.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"295f-6H4x0eb9nNbcUudEDjC9P/GLq9I\"",
		"mtime": "2026-11-12T07:05:00.701Z",
		"size": 10591,
		"path": "../public/assets/simulator-CSm1O5r0.js"
	},
	"/assets/shield-check-DCxRwFQq.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"135-9H8EvcrokFkb6i6mlLgj8d/i8Qo\"",
		"mtime": "2026-11-12T07:05:00.689Z",
		"size": 309,
		"path": "../public/assets/shield-check-DCxRwFQq.js"
	},
	"/assets/store-CcaUe_2w.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"9552-dNMjnJTOaqlGMvHIPgZhQgCLJtk\"",
		"mtime": "2026-11-12T07:05:00.714Z",
		"size": 38226,
		"path": "../public/assets/store-CcaUe_2w.js"
	},
	"/assets/styles-DKX2HbOU.css": {
		"type": "text/css; charset=utf-8",
		"etag": "\"14a03-T5ALPiK2s6WVCi0hgiy4YvPhO5E\"",
		"mtime": "2026-11-12T07:05:00.749Z",
		"size": 84483,
		"path": "../public/assets/styles-DKX2HbOU.css"
	},
	"/assets/useNavigate-Bze2dfmX.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"d8-YhprOgVPZJ1JROB/yavj1vWtegg\"",
		"mtime": "2026-11-12T07:05:00.723Z",
		"size": 216,
		"path": "../public/assets/useNavigate-Bze2dfmX.js"
	},
	"/assets/useParams-C89RwhGu.js": {
		"type": "text/javascript; charset=utf-8",
		"etag": "\"ff-SP98bfSEIyvS/wNKVXIMrR17jEg\"",
		"mtime": "2026-11-12T07:05:00.736Z",
		"size": 255,
		"path": "../public/assets/useParams-C89RwhGu.js"
	}
};
//#endregion
//#region #nitro/virtual/public-assets
var publicAssetBases = {};
function isPublicAssetURL(id = "") {
	if (public_assets_data_default[id]) return true;
	for (const base in publicAssetBases) if (id.startsWith(base)) return true;
	return false;
}
//#endregion
//#region node_modules/nitro/dist/runtime/internal/route-rules.mjs
var headers = ((m) => function headersRouteRule(event) {
	for (const [key, value] of Object.entries(m.options || {})) event.res.headers.set(key, value);
});
//#endregion
//#region #nitro/virtual/routing
var findRouteRules = /* @__PURE__ */ (() => {
	const $0 = [{
		name: "headers",
		route: "/assets/**",
		handler: headers,
		options: { "cache-control": "public, max-age=31536000, immutable" }
	}];
	return (m, p) => {
		let r = [];
		if (p.charCodeAt(p.length - 1) === 47) p = p.slice(0, -1) || "/";
		let s = p.split("/");
		if (s.length > 1) {
			if (s[1] === "assets") r.unshift({
				data: $0,
				params: { "_": s.slice(2).join("/") }
			});
		}
		return r;
	};
})();
var _lazy_z3iRiF = defineLazyEventHandler(() => import("./_chunks/ssr-renderer.mjs"));
var findRoute = /* @__PURE__ */ (() => {
	const data = {
		route: "/**",
		handler: _lazy_z3iRiF
	};
	return ((_m, p) => {
		return {
			data,
			params: { "_": p.slice(1) }
		};
	});
})();
[].filter(Boolean);
//#endregion
//#region node_modules/nitro/dist/runtime/internal/error/prod.mjs
var errorHandler = (error, event) => {
	const res = defaultHandler(error, event);
	return new FastResponse(typeof res.body === "string" ? res.body : JSON.stringify(res.body, null, 2), res);
};
function defaultHandler(error, event) {
	const unhandled = error.unhandled ?? !HTTPError.isError(error);
	const { status = 500, statusText = "" } = unhandled ? {} : error;
	if (status === 404) {
		const url = event.url || new URL(event.req.url);
		const baseURL = "/";
		if (/^\/[^/]/.test(baseURL) && !url.pathname.startsWith(baseURL)) return {
			status: 302,
			headers: new Headers({ location: `${baseURL}${url.pathname.slice(1)}${url.search}` })
		};
	}
	const headers = new Headers(unhandled ? {} : error.headers);
	headers.set("content-type", "application/json; charset=utf-8");
	return {
		status,
		statusText,
		headers,
		body: {
			error: true,
			...unhandled ? {
				status,
				unhandled: true
			} : typeof error.toJSON === "function" ? error.toJSON() : {
				status,
				statusText,
				message: error.message
			}
		}
	};
}
//#endregion
//#region #nitro/virtual/error-handler
var errorHandlers = [errorHandler];
async function error_handler_default(error, event) {
	for (const handler of errorHandlers) try {
		const response = await handler(error, event, { defaultHandler });
		if (response) return response;
	} catch (error) {
		console.error(error);
	}
}
//#endregion
//#region #nitro/virtual/app
function createNitroApp() {
	const captureError = (error, errorCtx) => {
		if (errorCtx?.event) {
			const errors = errorCtx.event.req.context?.nitro?.errors;
			if (errors) errors.push({
				error,
				context: errorCtx
			});
		}
	};
	const h3App = createH3App({ onError(error, event) {
		return error_handler_default(error, event);
	} });
	let appHandler = (req) => {
		req.context ||= {};
		req.context.nitro = req.context.nitro || { errors: [] };
		return h3App.fetch(req);
	};
	return {
		fetch: appHandler,
		h3: h3App,
		hooks: void 0,
		captureError
	};
}
function createH3App(config) {
	const h3App = new H3Core(config);
	h3App["~findRoute"] = (event) => findRoute(event.req.method, event.url.pathname);
	h3App["~getMiddleware"] = (event, route) => {
		const pathname = event.url.pathname;
		const method = event.req.method;
		const middleware = [];
		const routeRules = getRouteRules(method, pathname);
		event.context.routeRules = routeRules?.routeRules;
		if (routeRules?.routeRuleMiddleware.length) middleware.push(...routeRules.routeRuleMiddleware);
		if (route?.data?.middleware?.length) middleware.push(...route.data.middleware);
		return middleware;
	};
	return h3App;
}
//#endregion
//#region node_modules/nitro/dist/runtime/internal/app.mjs
var APP_ID = "default";
function useNitroApp() {
	let instance = useNitroApp._instance;
	if (instance) return instance;
	instance = useNitroApp._instance = createNitroApp();
	globalThis.__nitro__ = globalThis.__nitro__ || {};
	globalThis.__nitro__[APP_ID] = instance;
	return instance;
}
function useNitroHooks() {
	const nitroApp = useNitroApp();
	const hooks = nitroApp.hooks;
	if (hooks) return hooks;
	return nitroApp.hooks = new HookableCore();
}
function getRouteRules(method, pathname) {
	const m = findRouteRules(method, pathname);
	if (!m?.length) return { routeRuleMiddleware: [] };
	const routeRules = {};
	for (const layer of m) for (const rule of layer.data) {
		const currentRule = routeRules[rule.name];
		if (currentRule) {
			if (rule.options === false) {
				delete routeRules[rule.name];
				continue;
			}
			if (typeof currentRule.options === "object" && typeof rule.options === "object") currentRule.options = {
				...currentRule.options,
				...rule.options
			};
			else currentRule.options = rule.options;
			currentRule.route = rule.route;
			currentRule.params = {
				...currentRule.params,
				...layer.params
			};
		} else if (rule.options !== false) routeRules[rule.name] = {
			...rule,
			params: layer.params
		};
	}
	const middleware = [];
	const orderedRules = Object.values(routeRules).sort((a, b) => (a.handler?.order || 0) - (b.handler?.order || 0));
	for (const rule of orderedRules) {
		if (rule.options === false || !rule.handler) continue;
		middleware.push(rule.handler(rule));
	}
	return {
		routeRules,
		routeRuleMiddleware: middleware
	};
}
//#endregion
//#region node_modules/nitro/dist/presets/cloudflare/runtime/_module-handler.mjs
function createHandler(hooks) {
	const nitroApp = useNitroApp();
	const nitroHooks = useNitroHooks();
	return {
		async fetch(request, env, context) {
			globalThis.__env__ = env;
			augmentReq(request, {
				env,
				context
			});
			const ctxExt = {};
			const url = new URL(request.url);
			if (hooks.fetch) {
				const res = await hooks.fetch(request, env, context, url, ctxExt);
				if (res) return res;
			}
			return await nitroApp.fetch(request);
		},
		scheduled(controller, env, context) {
			globalThis.__env__ = env;
			context.waitUntil(nitroHooks.callHook("cloudflare:scheduled", {
				controller,
				env,
				context
			}) || Promise.resolve());
		},
		email(message, env, context) {
			globalThis.__env__ = env;
			context.waitUntil(nitroHooks.callHook("cloudflare:email", {
				message,
				event: message,
				env,
				context
			}) || Promise.resolve());
		},
		queue(batch, env, context) {
			globalThis.__env__ = env;
			context.waitUntil(nitroHooks.callHook("cloudflare:queue", {
				batch,
				event: batch,
				env,
				context
			}) || Promise.resolve());
		},
		tail(traces, env, context) {
			globalThis.__env__ = env;
			context.waitUntil(nitroHooks.callHook("cloudflare:tail", {
				traces,
				env,
				context
			}) || Promise.resolve());
		},
		trace(traces, env, context) {
			globalThis.__env__ = env;
			context.waitUntil(nitroHooks.callHook("cloudflare:trace", {
				traces,
				env,
				context
			}) || Promise.resolve());
		}
	};
}
function augmentReq(cfReq, ctx) {
	const req = cfReq;
	req.ip = cfReq.headers.get("cf-connecting-ip") || void 0;
	req.runtime ??= { name: "cloudflare" };
	req.runtime.cloudflare = {
		...req.runtime.cloudflare,
		...ctx
	};
	req.waitUntil = ctx.context?.waitUntil.bind(ctx.context);
}
//#endregion
//#region node_modules/nitro/dist/presets/cloudflare/runtime/cloudflare-module.mjs
var cloudflare_module_default = createHandler({ fetch(cfRequest, env, context, url) {
	if (env.ASSETS && isPublicAssetURL(url.pathname)) return env.ASSETS.fetch(cfRequest);
} });
//#endregion
export { cloudflare_module_default as default };
