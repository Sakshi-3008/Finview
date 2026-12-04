import { createFileRoute } from "@tanstack/react-router";
import { CustomerRegister } from "@/features/banking/customer-pages";

export const Route = createFileRoute("/customer/register")({
  head: () => ({
    meta: [
      { title: "Customer Registration — Financial Decision Intelligence" },
      { name: "description", content: "Register a customer account in the Financial Decision Intelligence platform." },
      { property: "og:title", content: "Customer Registration — Financial Decision Intelligence" },
      { property: "og:description", content: "Register a customer account in the Financial Decision Intelligence platform." },
      { property: "og:type", content: "website" },
      { name: "twitter:card", content: "summary_large_image" },
    ],
  }),
  component: () => <CustomerRegister />,
});
