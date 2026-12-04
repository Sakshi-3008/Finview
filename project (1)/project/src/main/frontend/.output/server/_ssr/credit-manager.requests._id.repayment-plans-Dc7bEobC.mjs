import { o as require_jsx_runtime } from "../_libs/@radix-ui/react-collection+[...].mjs";
import { t as ManagerPage } from "./manager-pages-D4wF0a5d.mjs";
import { t as Route } from "./credit-manager.requests._id.repayment-plans-CNqDdtCO.mjs";
//#region node_modules/.nitro/vite/services/ssr/assets/credit-manager.requests._id.repayment-plans-Dc7bEobC.js
var import_jsx_runtime = require_jsx_runtime();
var SplitComponent = () => {
	const { id } = Route.useParams();
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(ManagerPage, {
		page: "plans",
		requestId: id
	});
};
//#endregion
export { SplitComponent as component };
