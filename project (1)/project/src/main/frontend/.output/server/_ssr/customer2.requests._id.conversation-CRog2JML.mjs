import { o as require_jsx_runtime } from "../_libs/@radix-ui/react-collection+[...].mjs";
import { n as CustomerPage } from "./customer-pages-4wwuXghE.mjs";
import { t as Route } from "./customer.requests._id.conversation-CHSsMUJF.mjs";
//#region node_modules/.nitro/vite/services/ssr/assets/customer2.requests._id.conversation-CRog2JML.js
var import_jsx_runtime = require_jsx_runtime();
var SplitComponent = () => {
	const { id } = Route.useParams();
	return /* @__PURE__ */ (0, import_jsx_runtime.jsx)(CustomerPage, {
		page: "conversation",
		requestId: id
	});
};
//#endregion
export { SplitComponent as component };
