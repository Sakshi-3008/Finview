import { createFileRoute } from "@tanstack/react-router";
import { CustomerOnboarding } from "@/features/banking/onboarding";
import { AppShell } from "@/components/banking/shell";

export const Route = createFileRoute("/customer/onboarding")({
  head: () => ({
    meta: [
      { title: "Financial Onboarding — Financial Decision Intelligence" },
      { name: "description", content: "Complete customer financial onboarding to generate your Financial Digital Twin." },
    ],
  }),
  component: () => (
    <AppShell role="customer">
      <CustomerOnboarding />
    </AppShell>
  ),
});
