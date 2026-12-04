import { API_BASE } from "../lib/api";

const API_BASE_URL = API_BASE;

export async function apiFetch<T>(path: string, init?: RequestInit): Promise<T> {
  let token = localStorage.getItem("fdi_token") || "";
  if (!token) {
    try {
      const raw = localStorage.getItem("fdi_auth");
      if (raw) {
        const parsed = JSON.parse(raw);
        token = parsed.token || "";
      }
    } catch {}
  }

  const headers: Record<string, string> = {
    "Content-Type": "application/json",
    ...((init?.headers as Record<string, string>) ?? {}),
  };
  if (token) {
    headers["Authorization"] = `Bearer ${token}`;
  }

  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...init,
    headers,
  });

  if (!response.ok) {
    let message = `API request failed: ${response.status}`;
    try {
      const data = await response.json();
      message = data.error || data.message || message;
    } catch {
      const text = await response.text();
      if (text) message = text;
    }
    throw new Error(message);
  }

  return response.json() as Promise<T>;
}

export const api = {
  login: (body: unknown) =>
    apiFetch("/auth/login", { method: "POST", body: JSON.stringify(body) }),
  registerCustomer: (body: unknown) =>
    apiFetch("/auth/register/customer", { method: "POST", body: JSON.stringify(body) }),
  customer: (customerId: string) => apiFetch(`/customers/${customerId}`),
  loan: (customerId: string) => apiFetch(`/customers/${customerId}/loan`),
  financialProfile: (customerId: string) =>
    apiFetch(`/customers/${customerId}/financial-profile`),
  repaymentHistory: (customerId: string) =>
    apiFetch(`/customers/${customerId}/repayment-history`),
  digitalTwin: (customerId: string) =>
    apiFetch(`/digital-twins/${customerId}`),
  simulations: (customerId: string) =>
    apiFetch(`/digital-twins/${customerId}/simulations`),
  simulate: (customerId: string, body: unknown) =>
    apiFetch(`/digital-twins/${customerId}/simulate`, {
      method: "POST",
      body: JSON.stringify(body),
    }),
  myNegotiations: (customerId: string) =>
    apiFetch(`/negotiations/my-requests?customerId=${encodeURIComponent(customerId)}`),
  negotiation: (requestId: string) => apiFetch(`/negotiations/${requestId}`),
  messages: (requestId: string) => apiFetch(`/negotiations/${requestId}/messages`),
  proposals: (requestId: string) => apiFetch(`/negotiations/${requestId}/proposals`),
};
