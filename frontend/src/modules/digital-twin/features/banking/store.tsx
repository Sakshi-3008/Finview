import { createContext, useContext, useEffect, useMemo, useState, type ReactNode } from "react";
import { getAuth, setAuth, getNegotiation, managerCase, sendMessage as apiSendMessage, acceptProposal as apiAccept, requestModification as apiModify, createProposal as apiCreateProposal, approveProposal as apiApprove, managerRespond } from "../../lib/api";
import type { AuthUser } from "../../lib/api";
import { statusLabels, type Status, type Proposal, type Message, type Simulation } from "./data";
type Store = { auth: AuthUser | null; logout: () => void; status: Status; setStatus: (s: Status) => void; request: any | null; proposal: Proposal; proposals: Proposal[]; messages: Message[]; simulations: Simulation[]; refreshRequest: (id: string) => Promise<void>; selectProposal: (p: Proposal) => void; createProposal: () => Promise<void>; sendMessage: (sender: "customer" | "manager", text: string) => Promise<void>; acceptProposal: () => Promise<void>; modifyProposal: (requestedChange: string, message: string) => Promise<void>; approveSelected: () => Promise<void>; managerRespond: (action: Status, message?: string) => Promise<void> };
const C = createContext<Store | undefined>(undefined);
function mapProposal(p: any): Proposal { return { version: p.version, emi: p.emi, tenure: p.tenure, total: p.estimatedTotalRepayment, stress: p.estimatedStress, risk: p.estimatedRisk, recovery: p.expectedRecovery, policy: p.policyConstraintStatus } }
function mapMessage(m: any): Message { return { id: m.id, sender: m.senderRole === "CUSTOMER" ? "customer" : "manager", text: m.message, time: new Date(m.createdAt).toLocaleString(), proposal: undefined } }
export function BankingProvider({ children }: { children: ReactNode }) {
    const [authState, setAuthState] = useState<AuthUser | null>(() => getAuth()); const [request, setRequest] = useState<any | null>(null); const [status, setStatusState] = useState<Status>("SUBMITTED"); const [proposal, setProposal] = useState<Proposal>({ version: 1, emi: 0, tenure: 0, total: 0, stress: "—", risk: "—", recovery: "—", policy: "—" }); const [proposals, setProposals] = useState<Proposal[]>([]); const [messages, setMessages] = useState<Message[]>([]); const [simulations, setSimulations] = useState<Simulation[]>([]);
    const refreshRequest = async (id: string) => { if (!id) return; const c = authState?.role === "CREDIT_MANAGER" ? await managerCase(id) : await getNegotiation(id); setRequest(c); setStatusState(c.request.status); const ps = (c.proposals || []).map(mapProposal); setProposals(ps); if (ps[0]) setProposal(ps[0]); setMessages((c.messages || []).map(mapMessage)); };
    const logout = () => { setAuth(null); setAuthState(null); setRequest(null); };
    const saveAuth = (u: AuthUser) => { setAuth(u); setAuthState(u) };
    const value = useMemo<Store>(() => ({
        auth: authState, logout, status, setStatus: (s) => { setStatusState(s); }, request, proposal, proposals, messages, simulations, refreshRequest, selectProposal: setProposal,
        createProposal: async () => { if (!request || !authState) return; const next = { planName: `Proposal V${proposals.length + 1}`, emi: proposal.emi, tenure: proposal.tenure, estimatedTotalRepayment: proposal.total, estimatedStress: proposal.stress, estimatedRisk: proposal.risk, expectedRecovery: proposal.recovery, policyConstraintStatus: proposal.policy, creditManagerMessage: "Prepared for customer review.", createdBy: authState.userId }; await apiCreateProposal(request.request.requestId, next); await refreshRequest(request.request.requestId); },
        sendMessage: async (sender, text) => { if (!request || !authState) return; await apiSendMessage(request.request.requestId, { senderId: authState.userId, senderRole: authState.role, message: text }); await refreshRequest(request.request.requestId); },
        acceptProposal: async () => { if (!request || !authState) return; await apiAccept(request.request.requestId, proposal.version, authState.userId); await refreshRequest(request.request.requestId); },
        modifyProposal: async (requestedChange, message) => { if (!request || !authState) return; await apiModify(request.request.requestId, authState.userId, { requestedChange, message }); await refreshRequest(request.request.requestId); },
        approveSelected: async () => { if (!request || !authState) return; await apiApprove(request.request.requestId, proposal.version, authState.userId); await refreshRequest(request.request.requestId); },
        managerRespond: async (action, message) => { if (!request || !authState) return; await managerRespond(request.request.requestId, { action, message }, authState.userId); await refreshRequest(request.request.requestId); }
    }), [authState, request, status, proposal, proposals, messages, simulations]);
    (value as any).setAuth = saveAuth;
    return <C.Provider value={value}>{children}</C.Provider>
}
export function useBanking() { const v = useContext(C); if (!v) throw new Error("BankingProvider missing"); return v }
export const statusText = (s: Status) => statusLabels[s];
