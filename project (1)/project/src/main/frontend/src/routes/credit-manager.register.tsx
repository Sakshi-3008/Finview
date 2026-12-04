import { createFileRoute, redirect } from "@tanstack/react-router";
export const Route = createFileRoute("/credit-manager/register")({
  beforeLoad: () => { throw redirect({ to: "/credit-manager/login" }); },
  component: () => null,
});
