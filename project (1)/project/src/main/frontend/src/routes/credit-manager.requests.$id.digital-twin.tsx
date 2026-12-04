import { createFileRoute } from "@tanstack/react-router";
import { ManagerPage } from "@/features/banking/manager-pages";

export const Route = createFileRoute("/credit-manager/requests/$id/digital-twin")({
  head: () => ({
    meta: [
      { title: "Customer Digital Twin — Financial Decision Intelligence" },
      { name: "description", content: "Customer Digital Twin in the Financial Decision Intelligence banking workspace." },
      { property: "og:title", content: "Customer Digital Twin — Financial Decision Intelligence" },
      { property: "og:description", content: "Customer Digital Twin in the Financial Decision Intelligence banking workspace." },
      { property: "og:type", content: "website" },
      { name: "twitter:card", content: "summary_large_image" }
    ]
  }),
  component: () => {
    const { id } = Route.useParams();
    return <ManagerPage page="digital-twin" requestId={id} />;
  }
});
