import { o as getAssessment, r as fetchAssessmentById, s as mapBackendAssessmentToFrontend } from "./api-client-e-7zpSsi.mjs";
import { j as notFound, m as createFileRoute, p as lazyRouteComponent } from "../_libs/@tanstack/react-router+[...].mjs";
//#region node_modules/.nitro/vite/services/ssr/assets/transactions._id-H4s7SAqU.js
var $$splitComponentImporter = () => import("./transactions._id-DmpA9pp5.mjs");
var Route = createFileRoute("/transactions/$id")({
	head: ({ params }) => ({ meta: [{ title: `${params.id} · Transaction Assessment | Intent Security` }, {
		name: "description",
		content: `Intent risk assessment for payment ${params.id}.`
	}] }),
	loader: async ({ params }) => {
		try {
			const live = await fetchAssessmentById(params.id);
			if (live) return mapBackendAssessmentToFrontend(live);
		} catch {}
		const assessment = getAssessment(params.id);
		if (!assessment) throw notFound();
		return assessment;
	},
	component: lazyRouteComponent($$splitComponentImporter, "component")
});
//#endregion
export { Route as t };
