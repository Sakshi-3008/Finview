import { getStoredSession } from '@/services/finviewApi';

export const API_BASE = '/api';

export type AuthUser = {
  token?: string;
  userId: string;
  role: 'CUSTOMER' | 'CREDIT_MANAGER';
  displayName: string;
  customerId?: string | null;
};

export function getAuth(): AuthUser | null {
  const finview = getStoredSession();
  if (finview?.token) {
    const isCustomer = finview.role === 'CUSTOMER';
    return {
      token: finview.token,
      userId: finview.userId,
      role: isCustomer ? 'CUSTOMER' : 'CREDIT_MANAGER',
      displayName: finview.displayName || finview.email,
      customerId: isCustomer ? (finview.linkedCustomerId || null) : null,
    };
  }
  try {
    const raw = localStorage.getItem('fdi_auth');
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

export function setAuth(user: AuthUser | null) {
  if (user) {
    localStorage.setItem('fdi_auth', JSON.stringify(user));
    if (user.token) {
      localStorage.setItem('fdi_token', user.token);
    }
  } else {
    localStorage.removeItem('fdi_auth');
    localStorage.removeItem('fdi_token');
  }
}

export async function api<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = getAuth()?.token || getStoredSession()?.token || localStorage.getItem('fdi_token');
  const headers: Record<string, string> = {
    "Content-Type": "application/json",
    ...((options.headers as Record<string, string>) || {}),
  };
  if (token) {
    headers["Authorization"] = `Bearer ${token}`;
  }

  const res = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers,
  });

  if (res.status === 401 && !path.startsWith("/auth/")) {
    setAuth(null);
  }

  if (!res.ok) {
    let msg = `Request failed (${res.status})`;
    try {
      const b = await res.json();
      msg = b.error || b.message || msg;
    } catch {
      try {
        const text = await res.text();
        if (text) msg = text;
      } catch {}
    }
    throw new Error(msg);
  }

  return res.status === 204 ? (undefined as T) : ((await res.json()) as T);
}

export const login = async (userId: string, password: string, role: AuthUser["role"]) => {
  const user = await api<AuthUser>("/auth/login", {
    method: "POST",
    body: JSON.stringify({ userId, password, role }),
  });
  setAuth(user);
  return user;
};

export const getProfile = (id: string) => api<any>(`/financial-profiles/${id}`);
export const getTwin = (id: string) => api<any>(`/digital-twins/${id}`);
export const simulate = (id: string, body: any) =>
  api<any>(`/digital-twins/${id}/simulate`, { method: "POST", body: JSON.stringify(body) });
export const simulations = (id: string) => api<any[]>(`/digital-twins/${id}/simulations`);
export const deleteSimulation = (customerId: string, simulationId: string) =>
  api<void>(`/digital-twins/${customerId}/simulations/${simulationId}`, { method: "DELETE" });
export type NotificationType =
  | "REQUEST_SUBMITTED"
  | "PROPOSAL_APPROVED"
  | "PROPOSAL_AVAILABLE"
  | "MODIFICATION_REQUESTED"
  | "PROPOSAL_ACCEPTED"
  | "PROPOSAL_DECLINED"
  | "REQUEST_COMPLETED"
  | "SYSTEM_NOTICE";

export type NotificationItem = {
  id: string;
  recipientId: string;
  recipientRole: "CUSTOMER" | "CREDIT_MANAGER";
  title: string;
  message: string;
  type: NotificationType;
  targetPath: string;
  isRead: boolean;
  readAt?: string | null;
  createdAt: string;
};

export type NotificationPageResponse = {
  content: NotificationItem[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  unreadCount: number;
  isFirst?: boolean;
  isLast?: boolean;
  first?: boolean;
  last?: boolean;
};

export type UnreadCountResponse = {
  unreadCount: number;
};

export type MarkAllReadResponse = {
  markedCount: number;
};

export type RepaymentRecord = {
  id: string;
  customerId: string;
  loanAccount: string;
  month: string;
  paid: number;
  balance: number;
  status: string;
  recordedAt: string;
  source: string;
  isLegacyRecord: boolean;
};

export type RepaymentHistoryPageResponse = {
  content: RepaymentRecord[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
  empty: boolean;
};

export type RepaymentHistoryQuery = {
  page?: number;
  size?: number;
  loanAccount?: string;
  status?: string;
  source?: string;
};

export const getNotifications = (params?: { unreadOnly?: boolean; page?: number; size?: number }) => {
  const p = new URLSearchParams();
  if (params?.unreadOnly !== undefined) p.set("unreadOnly", String(params.unreadOnly));
  if (params?.page !== undefined) p.set("page", String(params.page));
  if (params?.size !== undefined) p.set("size", String(params.size));
  const q = p.toString();
  return api<NotificationPageResponse>(`/notifications${q ? `?${q}` : ""}`);
};

export const getUnreadCount = () => api<UnreadCountResponse>("/notifications/unread-count");

export const markNotificationRead = (id: string) =>
  api<NotificationItem>(`/notifications/${encodeURIComponent(id)}/read`, { method: "PATCH" });

export const markAllNotificationsRead = () =>
  api<MarkAllReadResponse>("/notifications/read-all", { method: "POST" });

export const deleteNotification = (id: string) =>
  api<void>(`/notifications/${encodeURIComponent(id)}`, { method: "DELETE" });

export const getCustomerRepaymentHistory = (customerId: string, params?: RepaymentHistoryQuery) => {
  const p = new URLSearchParams();
  if (params?.page !== undefined) p.set("page", String(params.page));
  if (params?.size !== undefined) p.set("size", String(params.size));
  if (params?.loanAccount) p.set("loanAccount", params.loanAccount.trim());
  if (params?.status) p.set("status", params.status.trim().toUpperCase());
  if (params?.source) p.set("source", params.source.trim().toUpperCase());
  const q = p.toString();
  return api<RepaymentHistoryPageResponse>(`/customers/${encodeURIComponent(customerId)}/repayment-history${q ? `?${q}` : ""}`);
};

export const getManagerRepaymentHistory = (negotiationCaseId: string, params?: RepaymentHistoryQuery) => {
  const p = new URLSearchParams();
  if (params?.page !== undefined) p.set("page", String(params.page));
  if (params?.size !== undefined) p.set("size", String(params.size));
  if (params?.loanAccount) p.set("loanAccount", params.loanAccount.trim());
  if (params?.status) p.set("status", params.status.trim().toUpperCase());
  if (params?.source) p.set("source", params.source.trim().toUpperCase());
  const q = p.toString();
  return api<RepaymentHistoryPageResponse>(`/credit-manager/negotiations/${encodeURIComponent(negotiationCaseId)}/repayment-history${q ? `?${q}` : ""}`);
};

export const getCustomer = (id: string) => api<any>(`/customers/${id}`);
export const getLoan = (id: string) => api<any>(`/customers/${id}/loan`);
export const getHistory = (id: string, params?: RepaymentHistoryQuery) => getCustomerRepaymentHistory(id, params);
export const createNegotiation = (body: any) =>
  api<any>("/negotiations", { method: "POST", body: JSON.stringify(body) });
export const myNegotiations = (id: string) =>
  api<any[]>(`/negotiations/my-requests?customerId=${encodeURIComponent(id)}`);
export const getNegotiation = (id: string) => api<any>(`/negotiations/${id}`);
export const sendMessage = (id: string, body: any) =>
  api<any>(`/negotiations/${id}/messages`, { method: "POST", body: JSON.stringify(body) });
export const requestModification = (id: string, customerId: string, body: any) =>
  api<any>(`/negotiations/${id}/modification?customerId=${encodeURIComponent(customerId)}`, {
    method: "POST",
    body: JSON.stringify(body),
  });
export const acceptProposal = (id: string, version: number, customerId: string) =>
  api<any>(`/negotiations/${id}/proposals/${version}/accept?customerId=${encodeURIComponent(customerId)}`, {
    method: "POST",
  });
export const managerNegotiations = () => api<any[]>("/credit-manager/negotiations");
export const managerCase = (id: string) => api<any>(`/credit-manager/negotiations/${id}`);
export const managerSimulate = (id: string, body: any) =>
  api<any>(`/credit-manager/negotiations/${id}/simulate`, { method: "POST", body: JSON.stringify(body) });
export const createProposal = (id: string, body: any) =>
  api<any>(`/credit-manager/negotiations/${id}/proposals`, { method: "POST", body: JSON.stringify(body) });
export const approveProposal = (id: string, version: number, managerId: string) =>
  api<any>(`/credit-manager/negotiations/${id}/proposals/${version}/approve?managerId=${encodeURIComponent(managerId)}`, {
    method: "POST",
  });
export const managerRespond = (id: string, body: any, managerId: string) =>
  api<any>(`/credit-manager/negotiations/${id}/respond?managerId=${encodeURIComponent(managerId)}`, {
    method: "POST",
    body: JSON.stringify(body),
  });
export const managerHistory = (id: string) => api<any[]>(`/credit-manager/negotiations/${id}/history`);
export const registerCustomer = (body: {
  customerId: string;
  fullName: string;
  email: string;
  contact: string;
  password: string;
  confirmPassword: string;
}) =>
  api<AuthUser>("/auth/register/customer", {
    method: "POST",
    body: JSON.stringify(body),
  });

export const managerPlanCandidates = (id: string, targetEmi?: number, targetTenure?: number) => {
  const p = new URLSearchParams();
  if (targetEmi !== undefined && targetEmi !== null && targetEmi > 0) p.set("targetEmi", String(targetEmi));
  if (targetTenure !== undefined && targetTenure !== null && targetTenure > 0) p.set("targetTenure", String(targetTenure));
  const q = p.toString();
  return api<any[]>(`/credit-manager/negotiations/${id}/repayment-plans${q ? `?${q}` : ""}`);
};

export const saveOnboarding = (customerId: string, body: any) =>
  api<any>(`/customers/${customerId}/onboarding`, {
    method: "POST",
    body: JSON.stringify(body),
  });

export const getGoals = (customerId: string) => api<any[]>(`/customers/${customerId}/goals`);

export const getOnboardingStatus = (customerId: string) =>
  api<{ customerId: string; onboardingCompleted: boolean }>(`/customers/${customerId}/onboarding-status`);

export const finalizeRestructuring = (id: string, managerId: string, notes?: string) =>
  api<any>(`/credit-manager/negotiations/${encodeURIComponent(id)}/finalize?managerId=${encodeURIComponent(managerId)}`, {
    method: "POST",
    body: JSON.stringify({ notes }),
  });

