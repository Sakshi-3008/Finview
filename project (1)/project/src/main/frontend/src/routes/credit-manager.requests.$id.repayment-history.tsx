import { createFileRoute } from "@tanstack/react-router";
import { ManagerPage } from "@/features/banking/manager-pages";

export const Route = createFileRoute("/credit-manager/requests/$id/repayment-history")({
  head: () => ({
    meta: [
      { title: "Repayment History — Financial Decision Intelligence" },
      { name: "description", content: "Customer Repayment History in the Financial Decision Intelligence banking workspace." },
      { property: "og:title", content: "Repayment History — Financial Decision Intelligence" },
      { property: "og:description", content: "Customer Repayment History in the Financial Decision Intelligence banking workspace." },
      { property: "og:type", content: "website" },
      { name: "twitter:card", content: "summary_large_image" },
    ],
  }),
  component: () => {
    const { id } = Route.useParams();
    return <ManagerPage page="repayment-history" requestId={id} />;
  },
});

