import { createFileRoute } from "@tanstack/react-router";
import { ManagerPage } from "@/features/banking/manager-pages";

export const Route = createFileRoute("/credit-manager/requests/$id/repayment-plans")({
    head: () => ({
        meta: [
            { title: "Repayment Options — Financial Decision Intelligence" },
            { name: "description", content: "Repayment Options in the Financial Decision Intelligence banking workspace." },
            { property: "og:title", content: "Repayment Options — Financial Decision Intelligence" },
            { property: "og:description", content: "Repayment Options in the Financial Decision Intelligence banking workspace." },
            { property: "og:type", content: "website" },
            { name: "twitter:card", content: "summary_large_image" }
        ]
    }),
    component: () => {
        const { id } = Route.useParams();
        return <ManagerPage page="plans" requestId={id} />;
    }
});
