import { useCallback, useEffect, useState, type ElementType, type ReactNode } from "react";
import { useNavigate } from "../../lib/tanstack-shim";
import { Bell, Check, CheckCheck, ChevronDown, ChevronLeft, ChevronRight, Circle, Info, Loader2, MessageSquare, RefreshCw, Trash2, X } from "lucide-react";
import { ResponsiveContainer, BarChart, Bar, XAxis, YAxis, Tooltip, CartesianGrid } from "recharts";
import { Button } from "@/components/ui/button";
import { Dialog,DialogContent,DialogDescription,DialogFooter,DialogHeader,DialogTitle } from "@/components/ui/dialog";
import { DropdownMenu,DropdownMenuContent,DropdownMenuTrigger } from "@/components/ui/dropdown-menu";
import { cn } from "@/lib/utils";
import { money,statusLabels,type Message,type Proposal,type Simulation,type Status } from "../../features/banking/data";
import {
  getNotifications,
  getUnreadCount,
  markNotificationRead,
  markAllNotificationsRead,
  deleteNotification,
  type NotificationItem,
  type RepaymentRecord,
} from "../../lib/api";
export function PageHeader({title,subtitle,action}:{title:string;subtitle?:string;action?:ReactNode}){return <div className="mb-6 flex flex-col justify-between gap-3 sm:flex-row sm:items-end"><div><h1 className="text-2xl font-bold tracking-normal text-foreground sm:text-3xl">{title}</h1>{subtitle&&<p className="mt-1 max-w-3xl text-sm text-muted-foreground">{subtitle}</p>}</div>{action}</div>}
export function Section({title,children,className}:{title?:string;children:ReactNode;className?:string}){return <section className={cn("panel p-5",className)}>{title&&<h2 className="mb-4 text-base font-bold">{title}</h2>}{children}</section>}
export function FinancialMetricCard({label,value,detail,icon:Icon}:{label:string;value:string;detail?:string;icon?:ElementType}){return <div className="panel min-h-31 p-5"><div className="flex items-start justify-between"><p className="text-xs font-semibold uppercase text-muted-foreground">{label}</p>{Icon&&<span className="rounded-md bg-secondary p-2 text-primary"><Icon className="size-4"/></span>}</div><p className="mt-3 text-2xl font-bold">{value}</p>{detail&&<p className="mt-1 text-xs text-muted-foreground">{detail}</p>}</div>}
export function StatusBadge({status,label}:{status?:Status;label?:string}){const text=label??(status?statusLabels[status]:"");const low=text.toLowerCase();const style=low.includes("declin")||low.includes("very high")||low==="high"?"bg-destructive/10 text-destructive":low.includes("complete")||low.includes("accepted")||low.includes("within")||low==="low"?"bg-success/15 text-success-foreground":low.includes("review")||low.includes("progress")||low.includes("medium")?"bg-warning/20 text-warning-foreground":"bg-info/15 text-info-foreground";return <span className={cn("inline-flex rounded-full px-2.5 py-1 text-xs font-bold",style)}>{text}</span>}
export function FinancialHealthCard({label,value}:{label:string;value:string}){return <div className="rounded-md border bg-muted/35 p-4"><div className="flex items-center justify-between gap-2"><p className="text-sm font-semibold">{label}</p><span className="text-[10px] font-bold uppercase text-muted-foreground">Estimated</span></div><div className="mt-3"><StatusBadge label={value}/></div></div>}
export function EstimateNote(){return <div className="flex gap-2 rounded-md border border-info/20 bg-info/5 p-3 text-xs text-muted-foreground"><Info className="mt-0.5 size-4 shrink-0 text-info"/><span>These indicators are estimates based on the financial information represented in the Digital Twin. Simulations do not change actual banking data.</span></div>}
export function DigitalTwinFlow({twin}:{twin?:any}={}){const steps=twin?[`Income ${money(twin.income)}`,`Expenses ${money(twin.expenses)}`,`Other obligations ${money(twin.otherObligations)}`,`Current EMI ${money(twin.loan?.emi??0)}`,`Available balance ${money(twin.financialMetrics?.availableBalance??0)}`,`Repayment capacity ${twin.financialMetrics?.repaymentCapacity??"—"}`]:["Income","Expenses","Other obligations","Current EMI","Available balance","Repayment capacity"];return <div className="grid gap-2 sm:grid-cols-6">{steps.map((s,i)=><div key={s} className="relative rounded-md border bg-card p-3 text-center text-xs font-semibold">{s}{i<5&&<span className="absolute -right-2 top-1/2 z-10 hidden -translate-y-1/2 text-muted-foreground sm:block">→</span>}</div>)}</div>}
const timeline=["Request Submitted","Credit Manager Review","Financial Analysis","Repayment Proposal","Customer Review","Final Processing","Completed"];
export function NegotiationTimeline({current=2,declined=false,timestamp}:{current?:number;declined?:boolean;timestamp?:string|number|Date}){
  const timeFormatted = timestamp ? (() => {
    try {
      const d = new Date(timestamp);
      return `${d.toLocaleDateString(undefined, { month: 'short', day: 'numeric', year: 'numeric' })}, ${d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}`;
    } catch {
      return String(timestamp);
    }
  })() : null;

  return <div className="space-y-0">{timeline.map((s,i)=><div key={s} className="flex gap-3"><div className="flex flex-col items-center"><span className={cn("flex size-7 items-center justify-center rounded-full border-2",i<current?"border-success bg-success text-primary-foreground":i===current?(declined?"border-destructive bg-destructive text-destructive-foreground":"border-primary bg-primary text-primary-foreground"):"border-border bg-card text-muted-foreground")}>{i<current?<Check className="size-4"/>:<Circle className="size-2 fill-current"/>}</span>{i<timeline.length-1&&<span className={cn("h-9 w-0.5",i<current?"bg-success":"bg-border")}/>}</div><div className="pt-1"><p className="text-sm font-semibold">{s}</p>{i===current&&<p className="text-xs text-muted-foreground">Current status{timeFormatted ? ` · ${timeFormatted}` : ""}</p>}</div></div>)}</div>;
}
export function ComparisonChart({current,simulated}:{current:number;simulated:number}){return <div className="h-56"><ResponsiveContainer width="100%" height="100%"><BarChart data={[{name:"Current",current,simulated},{name:"Simulated",current,simulated}]}><CartesianGrid strokeDasharray="3 3" vertical={false}/><XAxis dataKey="name" fontSize={11}/><YAxis fontSize={11}/><Tooltip formatter={(v)=>money(Number(v))}/><Bar dataKey="current" fill="var(--chart-3)" radius={[3,3,0,0]}/><Bar dataKey="simulated" fill="var(--chart-1)" radius={[3,3,0,0]}/></BarChart></ResponsiveContainer></div>}
export function ProposalCard({proposal,actions}:{proposal:Proposal;actions?:ReactNode}){return <div className="rounded-md border bg-card p-5"><div className="flex items-center justify-between"><p className="font-bold">Proposal V{proposal.version}</p><StatusBadge label={proposal.policy}/></div><p className="mt-4 text-2xl font-bold">{money(proposal.emi)} <span className="text-sm font-medium text-muted-foreground">/ month</span></p><p className="text-sm text-muted-foreground">{proposal.tenure} months · {money(proposal.total)} estimated total</p><div className="mt-4 grid grid-cols-3 gap-2 text-xs"><div><span className="text-muted-foreground">Stress</span><p className="font-bold">{proposal.stress}</p></div><div><span className="text-muted-foreground">Risk</span><p className="font-bold">{proposal.risk}</p></div><div><span className="text-muted-foreground">Recovery</span><p className="font-bold">{proposal.recovery}</p></div></div>{actions&&<div className="mt-5 flex flex-wrap gap-2">{actions}</div>}</div>}
export function ProposalVersionHistory({items}:{items:Proposal[]}){return <div className="space-y-3">{items.map(p=><div key={p.version} className="flex items-center justify-between rounded-md border p-3"><div><p className="text-sm font-bold">Version {p.version}</p><p className="text-xs text-muted-foreground">{money(p.emi)} / {p.tenure} months</p></div><StatusBadge label={p.policy}/></div>)}</div>}
export function ConversationThread({messages,onSend,role}:{messages:Message[];onSend:(v:string)=>void;role:"customer"|"manager"}){
  const [inputText, setInputText] = useState("");
  const templates = role === "manager" ? [
    { label: "Acknowledge Request", text: "Thank you for contacting First National Bank. I have received your restructuring request and will review your financial details and repayment options. I will update you once the review is complete." },
    { label: "Proposal Ready", text: "A revised repayment proposal has been prepared for your loan account and is ready for your review in the Customer Portal." },
    { label: "Request Profile Update", text: "To proceed with your repayment restructuring review, please ensure your financial profile and monthly expenses are up to date in the Customer Portal." }
  ] : [];

  return <div><div className="max-h-105 space-y-4 overflow-y-auto p-1">{messages.map(m=><div key={m.id} className={cn("flex",m.sender===role?"justify-end":"justify-start")}><div className={cn("max-w-[84%] rounded-md p-3",m.sender===role?"bg-primary text-primary-foreground":"border bg-muted")}><p className="mb-1 text-[10px] font-bold uppercase opacity-70">{m.sender==="customer"?"Customer":"Credit Manager"}</p><p className="text-sm">{m.text}</p>{m.proposal&&<div className="mt-3 rounded-md bg-card p-3 text-foreground"><b>Proposal V{m.proposal.version}</b><p className="text-xs">{money(m.proposal.emi)} / {m.proposal.tenure} months</p></div>}<p className="mt-1 text-[10px] opacity-65">{m.time}</p></div></div>)}</div>
  {templates.length > 0 && (
    <div className="mt-3 flex flex-wrap items-center gap-1.5 border-t pt-2.5">
      <span className="text-[10px] font-bold uppercase text-muted-foreground">Quick Responses:</span>
      {templates.map(t => (
        <button
          key={t.label}
          type="button"
          onClick={() => setInputText(t.text)}
          className="rounded border bg-muted/60 px-2 py-0.5 text-[11px] font-medium text-foreground hover:bg-muted transition"
        >
          {t.label}
        </button>
      ))}
    </div>
  )}
  <form className="mt-3 flex gap-2 border-t pt-3" onSubmit={e=>{e.preventDefault();if(inputText.trim()){onSend(inputText.trim());setInputText("");}}}>
    <input value={inputText} onChange={e=>setInputText(e.target.value)} className="h-10 flex-1 rounded-md border bg-background px-3 text-sm" placeholder={role === "manager" ? "Write an official credit manager response..." : "Write a message..."}/>
    <Button type="submit" size="icon" aria-label="Send message" disabled={!inputText.trim()}><MessageSquare className="size-4"/></Button>
  </form></div>;
}
function isValidTargetPath(path: string | undefined | null, role: "customer" | "manager"): boolean {
  if (!path || typeof path !== "string") return false;
  if (
    path.includes("://") ||
    path.startsWith("//") ||
    path.includes("\\") ||
    path.includes("..") ||
    path.toLowerCase().includes("javascript:") ||
    path.toLowerCase().includes("data:")
  ) {
    return false;
  }
  if (role === "customer") {
    return /^\/customer\/(digital-twin|profile|history|requests\/[A-Za-z0-9\-_]+(\/(proposal|conversation))?)$/.test(path);
  }
  if (role === "manager") {
    return /^\/credit-manager\/(dashboard|requests|history|requests\/[A-Za-z0-9\-_]+(\/(digital-twin|repayment-plans|review|conversation|repayment-history|scenarios|simulation))?)$/.test(path);
  }
  return false;
}

function formatRelativeTime(dateStr: string): string {
  try {
    const d = new Date(dateStr);
    const now = new Date();
    const diffSec = Math.floor((now.getTime() - d.getTime()) / 1000);
    if (diffSec < 60) return "Just now";
    if (diffSec < 3600) return `${Math.floor(diffSec / 60)}m ago`;
    if (diffSec < 86400) return `${Math.floor(diffSec / 3600)}h ago`;
    return d.toLocaleDateString(undefined, { month: "short", day: "numeric" });
  } catch {
    return dateStr;
  }
}

export function NotificationDropdown({ role }: { role: "customer" | "manager" }) {
  const navigate = useNavigate();
  const [unreadCount, setUnreadCount] = useState<number>(0);
  const [notifications, setNotifications] = useState<NotificationItem[]>([]);
  const [loading, setLoading] = useState<boolean>(false);
  const [error, setError] = useState<string | null>(null);
  const [filter, setFilter] = useState<"all" | "unread">("all");
  const [open, setOpen] = useState<boolean>(false);

  const refreshUnreadCount = useCallback(() => {
    getUnreadCount()
      .then(res => setUnreadCount(res.unreadCount || 0))
      .catch(() => {});
  }, []);

  useEffect(() => {
    refreshUnreadCount();
    const interval = setInterval(refreshUnreadCount, 30000);
    window.addEventListener("focus", refreshUnreadCount);
    return () => {
      clearInterval(interval);
      window.removeEventListener("focus", refreshUnreadCount);
    };
  }, [refreshUnreadCount]);

  const loadNotifications = useCallback(async (unreadOnly = false) => {
    setLoading(true);
    setError(null);
    try {
      const res = await getNotifications({ unreadOnly, page: 0, size: 20 });
      setNotifications(res.content || []);
      setUnreadCount(res.unreadCount || 0);
    } catch (err: any) {
      setError(err?.message || "Failed to load notifications");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    if (open) {
      loadNotifications(filter === "unread");
    }
  }, [open, filter, loadNotifications]);

  const handleMarkAllRead = async () => {
    try {
      await markAllNotificationsRead();
      setNotifications(prev => prev.map(n => ({ ...n, isRead: true })));
      setUnreadCount(0);
    } catch {}
  };

  const handleMarkRead = async (id: string, e?: React.MouseEvent) => {
    e?.stopPropagation();
    try {
      await markNotificationRead(id);
      setNotifications(prev => prev.map(n => n.id === id ? { ...n, isRead: true } : n));
      setUnreadCount(c => Math.max(0, c - 1));
    } catch {}
  };

  const handleDelete = async (id: string, isRead: boolean, e?: React.MouseEvent) => {
    e?.stopPropagation();
    try {
      await deleteNotification(id);
      setNotifications(prev => prev.filter(n => n.id !== id));
      if (!isRead) {
        setUnreadCount(c => Math.max(0, c - 1));
      }
    } catch {}
  };

  const handleItemClick = (n: NotificationItem) => {
    if (!n.isRead) {
      handleMarkRead(n.id);
    }
    if (isValidTargetPath(n.targetPath, role)) {
      setOpen(false);
      navigate({ to: n.targetPath as any });
    }
  };

  return (
    <DropdownMenu open={open} onOpenChange={setOpen}>
      <DropdownMenuTrigger asChild>
        <Button variant="outline" size="icon" aria-label="Notifications" className="relative">
          <Bell className="size-4" />
          {unreadCount > 0 && (
            <span className="absolute -right-1 -top-1 flex min-w-4 items-center justify-center rounded-full bg-destructive px-1 text-[10px] font-bold text-destructive-foreground">
              {unreadCount > 99 ? "99+" : unreadCount}
            </span>
          )}
        </Button>
      </DropdownMenuTrigger>
      <DropdownMenuContent align="end" className="w-88 p-0 sm:w-96">
        <div className="flex items-center justify-between border-b p-3">
          <div className="flex items-center gap-2">
            <span className="font-bold text-sm">Notifications</span>
            {unreadCount > 0 && (
              <span className="rounded-full bg-destructive/10 px-2 py-0.5 text-xs font-semibold text-destructive">
                {unreadCount} unread
              </span>
            )}
          </div>
          <div className="flex items-center gap-2">
            {unreadCount > 0 && (
              <Button
                variant="ghost"
                size="sm"
                className="h-7 px-2 text-xs text-muted-foreground hover:text-foreground"
                onClick={handleMarkAllRead}
              >
                <CheckCheck className="mr-1 size-3.5" />
                Mark all read
              </Button>
            )}
          </div>
        </div>

        <div className="flex border-b bg-muted/40 px-3 py-1.5 text-xs">
          <div className="flex gap-1">
            <button
              type="button"
              onClick={() => setFilter("all")}
              className={cn(
                "rounded px-2.5 py-1 font-semibold transition-colors",
                filter === "all" ? "bg-background text-foreground shadow-xs" : "text-muted-foreground hover:text-foreground"
              )}
            >
              All
            </button>
            <button
              type="button"
              onClick={() => setFilter("unread")}
              className={cn(
                "rounded px-2.5 py-1 font-semibold transition-colors",
                filter === "unread" ? "bg-background text-foreground shadow-xs" : "text-muted-foreground hover:text-foreground"
              )}
            >
              Unread
            </button>
          </div>
        </div>

        <div className="max-h-96 divide-y overflow-y-auto">
          {loading && (
            <div className="flex items-center justify-center p-8 text-sm text-muted-foreground">
              <Loader2 className="mr-2 size-4 animate-spin" />
              Loading notifications...
            </div>
          )}

          {!loading && error && (
            <div className="p-4 text-center text-xs">
              <p className="text-destructive font-semibold mb-2">{error}</p>
              <Button variant="outline" size="sm" onClick={() => loadNotifications(filter === "unread")}>
                <RefreshCw className="mr-1 size-3" /> Retry
              </Button>
            </div>
          )}

          {!loading && !error && notifications.length === 0 && (
            <div className="p-8 text-center text-xs text-muted-foreground">
              <Bell className="mx-auto mb-2 size-6 opacity-30" />
              {filter === "unread" ? "No unread notifications" : "No notifications yet"}
            </div>
          )}

          {!loading && !error && notifications.map(n => {
            const hasValidLink = isValidTargetPath(n.targetPath, role);
            return (
              <div
                key={n.id}
                onClick={() => handleItemClick(n)}
                className={cn(
                  "group relative flex cursor-pointer gap-3 p-3 transition-colors hover:bg-muted/50",
                  !n.isRead && "bg-primary/5 hover:bg-primary/10"
                )}
              >
                <div className="mt-1 shrink-0">
                  {!n.isRead ? (
                    <span className="block size-2 rounded-full bg-primary" />
                  ) : (
                    <span className="block size-2 rounded-full bg-muted-foreground/30" />
                  )}
                </div>
                <div className="min-w-0 flex-1">
                  <div className="flex items-start justify-between gap-1">
                    <p className={cn("text-xs leading-snug", !n.isRead ? "font-bold text-foreground" : "font-medium text-foreground/80")}>
                      {n.title}
                    </p>
                    <span className="shrink-0 text-[10px] text-muted-foreground">
                      {formatRelativeTime(n.createdAt)}
                    </span>
                  </div>
                  <p className="mt-1 text-xs text-muted-foreground line-clamp-2">{n.message}</p>
                  {hasValidLink && (
                    <span className="mt-1.5 inline-block text-[10px] font-semibold text-primary underline underline-offset-2">
                      View details →
                    </span>
                  )}
                </div>
                <div className="flex shrink-0 flex-col items-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
                  {!n.isRead && (
                    <button
                      type="button"
                      title="Mark as read"
                      onClick={(e) => handleMarkRead(n.id, e)}
                      className="rounded p-1 text-muted-foreground hover:bg-accent hover:text-foreground"
                    >
                      <Check className="size-3.5" />
                    </button>
                  )}
                  <button
                    type="button"
                    title="Delete"
                    onClick={(e) => handleDelete(n.id, n.isRead, e)}
                    className="rounded p-1 text-muted-foreground hover:bg-destructive/10 hover:text-destructive"
                  >
                    <Trash2 className="size-3.5" />
                  </button>
                </div>
              </div>
            );
          })}
        </div>
      </DropdownMenuContent>
    </DropdownMenu>
  );
}

export interface RepaymentHistoryTableProps {
  records: RepaymentRecord[];
  page: number;
  totalPages: number;
  totalElements: number;
  first: boolean;
  last: boolean;
  loading: boolean;
  error: string | null;
  loanAccount: string;
  status: string;
  source: string;
  onLoanAccountChange: (val: string) => void;
  onStatusChange: (val: string) => void;
  onSourceChange: (val: string) => void;
  onPageChange: (newPage: number) => void;
  onResetFilters: () => void;
  onRetry: () => void;
  role: "customer" | "manager";
}

export function RepaymentHistoryTable({
  records,
  page,
  totalPages,
  totalElements,
  first,
  last,
  loading,
  error,
  loanAccount,
  status,
  source,
  onLoanAccountChange,
  onStatusChange,
  onSourceChange,
  onPageChange,
  onResetFilters,
  onRetry,
  role,
}: RepaymentHistoryTableProps) {
  const [loanInput, setLoanInput] = useState(loanAccount);

  useEffect(() => {
    setLoanInput(loanAccount);
  }, [loanAccount]);

  const handleLoanSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onLoanAccountChange(loanInput.trim());
  };

  const hasActiveFilters = Boolean(loanAccount || status || source);

  return (
    <div className="space-y-4">
      {/* Ledger Transparency Notice */}
      <div className="flex gap-2 rounded-md border border-amber-500/20 bg-amber-500/5 p-3 text-xs text-amber-900 dark:text-amber-200">
        <Info className="mt-0.5 size-4 shrink-0 text-amber-600" />
        <div>
          <strong className="font-semibold">Ledger Statement Notice:</strong> Records marked as{" "}
          <span className="font-semibold">Historical Ledger (IMPORTED_LEDGER)</span> were imported from legacy core
          banking ledger systems. These statements reflect historical accounting entries and do not represent real-time
          platform transactions or independently verified payments.
        </div>
      </div>

      {/* Filter Toolbar */}
      <div className="flex flex-wrap items-center gap-3 rounded-md border bg-card p-3 text-xs">
        <form onSubmit={handleLoanSubmit} className="flex items-center gap-1.5">
          <input
            type="text"
            placeholder="Filter loan account..."
            value={loanInput}
            onChange={(e) => setLoanInput(e.target.value)}
            className="h-8 w-44 rounded-md border bg-background px-2 text-xs"
          />
          <Button type="submit" variant="outline" size="sm" className="h-8 px-2 text-xs">
            Apply
          </Button>
        </form>

        <div className="flex items-center gap-1.5">
          <span className="font-semibold text-muted-foreground">Status:</span>
          <select
            value={status}
            onChange={(e) => onStatusChange(e.target.value)}
            className="h-8 rounded-md border bg-background px-2 text-xs font-medium"
          >
            <option value="">All Statuses</option>
            <option value="PAID">Paid</option>
            <option value="PARTIAL">Partial</option>
            <option value="OVERDUE">Overdue</option>
            <option value="PENDING">Pending</option>
            <option value="DEFAULTED">Defaulted</option>
            <option value="MISSED">Missed</option>
          </select>
        </div>

        <div className="flex items-center gap-1.5">
          <span className="font-semibold text-muted-foreground">Source:</span>
          <select
            value={source}
            onChange={(e) => onSourceChange(e.target.value)}
            className="h-8 rounded-md border bg-background px-2 text-xs font-medium"
          >
            <option value="">All Sources</option>
            <option value="IMPORTED_LEDGER">Imported Ledger</option>
          </select>
        </div>

        {hasActiveFilters && (
          <Button
            variant="ghost"
            size="sm"
            onClick={() => {
              setLoanInput("");
              onResetFilters();
            }}
            className="h-8 text-xs text-muted-foreground hover:text-foreground"
          >
            <X className="mr-1 size-3" /> Reset Filters
          </Button>
        )}
      </div>

      {/* Main Table */}
      <div className="overflow-x-auto rounded-md border bg-card">
        <table className="w-full text-left text-sm">
          <thead>
            <tr className="border-b bg-muted/30 text-xs font-semibold text-muted-foreground">
              <th className="p-3">Month</th>
              <th className="p-3">Paid</th>
              <th className="p-3">Balance</th>
              <th className="p-3">Status</th>
              <th className="p-3">Loan Account</th>
              <th className="p-3">Ledger Source</th>
              {role === "manager" && <th className="p-3">Recorded Date</th>}
            </tr>
          </thead>
          <tbody>
            {loading && (
              <tr>
                <td colSpan={role === "manager" ? 7 : 6} className="p-8 text-center text-xs text-muted-foreground">
                  <Loader2 className="mx-auto mb-2 size-5 animate-spin text-primary" />
                  Loading repayment records...
                </td>
              </tr>
            )}

            {!loading && error && (
              <tr>
                <td colSpan={role === "manager" ? 7 : 6} className="p-8 text-center text-xs">
                  <p className="font-semibold text-destructive mb-2">{error}</p>
                  <Button variant="outline" size="sm" onClick={onRetry}>
                    <RefreshCw className="mr-1 size-3" /> Retry
                  </Button>
                </td>
              </tr>
            )}

            {!loading && !error && records.length === 0 && (
              <tr>
                <td colSpan={role === "manager" ? 7 : 6} className="p-8 text-center text-xs text-muted-foreground">
                  <p className="font-semibold text-foreground/80">
                    {hasActiveFilters
                      ? "No repayment records found matching the active filter criteria."
                      : "No historical repayment records have been imported for this loan yet."}
                  </p>
                  <p className="mt-1 text-[11px] text-muted-foreground">
                    {hasActiveFilters
                      ? "Try adjusting or clearing your filters to view all imported records."
                      : "Ledger records will appear here once external core banking transaction data is synchronized."}
                  </p>
                  {hasActiveFilters && onResetFilters && (
                    <Button variant="outline" size="sm" onClick={onResetFilters} className="mt-3 text-xs">
                      Reset Active Filters
                    </Button>
                  )}
                </td>
              </tr>
            )}

            {!loading && !error && records.map((r) => {
              const isHistorical = r.isLegacyRecord || r.source === "IMPORTED_LEDGER";
              return (
                <tr key={r.id} className="border-b transition-colors hover:bg-muted/40">
                  <td className="p-3 font-semibold">{r.month}</td>
                  <td className="p-3 font-medium">{money(r.paid)}</td>
                  <td className="p-3 font-medium">{money(r.balance)}</td>
                  <td className="p-3">
                    <StatusBadge label={r.status} />
                  </td>
                  <td className="p-3 text-xs font-mono">{r.loanAccount}</td>
                  <td className="p-3">
                    {isHistorical ? (
                      <span className="inline-flex items-center rounded border border-muted-foreground/30 bg-muted/60 px-2 py-0.5 text-[11px] font-semibold text-muted-foreground">
                        Historical Ledger
                      </span>
                    ) : (
                      <span className="inline-flex items-center rounded border px-2 py-0.5 text-[11px] font-semibold">
                        {r.source}
                      </span>
                    )}
                  </td>
                  {role === "manager" && (
                    <td className="p-3 text-xs text-muted-foreground">
                      {r.recordedAt ? new Date(r.recordedAt).toLocaleDateString() : "—"}
                    </td>
                  )}
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>

      {/* Pagination Bar */}
      <div className="flex items-center justify-between text-xs text-muted-foreground px-1">
        <span>
          Showing page <b>{page + 1}</b> of <b>{Math.max(1, totalPages)}</b> ({totalElements} total record
          {totalElements === 1 ? "" : "s"})
        </span>
        <div className="flex items-center gap-2">
          <Button
            variant="outline"
            size="sm"
            disabled={first || page === 0 || loading}
            onClick={() => onPageChange(page - 1)}
            className="h-8 px-2.5 text-xs"
          >
            <ChevronLeft className="mr-1 size-3.5" /> Previous
          </Button>
          <Button
            variant="outline"
            size="sm"
            disabled={last || page >= totalPages - 1 || loading}
            onClick={() => onPageChange(page + 1)}
            className="h-8 px-2.5 text-xs"
          >
            Next <ChevronRight className="ml-1 size-3.5" />
          </Button>
        </div>
      </div>
    </div>
  );
}
export function ConfirmModal({open,onOpenChange,title,description,confirm,onConfirm,destructive=false}:{open:boolean;onOpenChange:(v:boolean)=>void;title:string;description:string;confirm:string;onConfirm:()=>void;destructive?:boolean}){return <Dialog open={open} onOpenChange={onOpenChange}><DialogContent><DialogHeader><DialogTitle>{title}</DialogTitle><DialogDescription>{description}</DialogDescription></DialogHeader><DialogFooter><Button variant="outline" onClick={()=>onOpenChange(false)}>Cancel</Button><Button variant={destructive?"destructive":"default"} onClick={()=>{onConfirm();onOpenChange(false)}}>{confirm}</Button></DialogFooter></DialogContent></Dialog>}
export function SimulationHistory({items,onDelete}:{items:Simulation[];onDelete:(id:string)=>void}){return <Section title="Simulation History"><div className="space-y-2">{items.map(s=><div key={s.id} className="grid items-center gap-3 rounded-md border p-3 sm:grid-cols-[1fr_1fr_1fr_auto]"><div><p className="text-sm font-bold">{s.name}</p><p className="text-xs text-muted-foreground">Today · {s.change}</p></div><div><p className="text-xs text-muted-foreground">Monthly Surplus</p><p className="text-sm font-bold">{money(s.balance)}</p></div><div className="flex gap-2"><StatusBadge label={s.stress}/><StatusBadge label={s.risk}/></div><Button variant="ghost" size="icon" aria-label="Delete simulation" onClick={()=>onDelete(s.id)}><Trash2/></Button></div>)}</div></Section>}
