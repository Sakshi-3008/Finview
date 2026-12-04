import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "../../lib/tanstack-shim";
import { ArrowRight, CheckCircle2, GitCompareArrows, IndianRupee, Landmark, LineChart, ShieldCheck, SlidersHorizontal, UserPlus, Users, WalletCards } from "lucide-react";
import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import { Button } from "@/components/ui/button"; import { Dialog, DialogContent, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { api, login, registerCustomer, setAuth, getProfile, getTwin, getHistory, getCustomerRepaymentHistory, type RepaymentHistoryPageResponse, createNegotiation, myNegotiations, getGoals, getOnboardingStatus, getNegotiation, acceptProposal as apiAcceptProposal, requestModification as apiRequestModification, sendMessage as apiSendMessage } from "../../lib/api";
import { money, type Status } from "./data"; import { useBanking } from "./store"; import { AppShell } from "../../components/banking/shell";
import { ComparisonChart, ConfirmModal, ConversationThread, DigitalTwinFlow, EstimateNote, FinancialHealthCard, FinancialMetricCard, NegotiationTimeline, PageHeader, ProposalCard, ProposalVersionHistory, RepaymentHistoryTable, Section, StatusBadge } from "../../components/banking/core";
import { SimulationWorkbench } from "../../components/banking/simulator";

export function CustomerLogin() { const nav = useNavigate(); return <LoginPage role="customer" initialMode="login" onSuccess={() => nav({ to: "/customer/dashboard" })} />; }
export function CustomerRegister() { const nav = useNavigate(); return <LoginPage role="customer" initialMode="register" onSuccess={() => nav({ to: "/customer/dashboard" })} />; }
export function ManagerLogin() { const nav = useNavigate(); return <LoginPage role="manager" initialMode="login" onSuccess={() => nav({ to: "/credit-manager/dashboard" })} />; }
export function ManagerRegister() { const nav = useNavigate(); nav({ to: "/credit-manager/login" }); return null; }
function LoginPage({ role, initialMode = "login", onSuccess }: { role: "customer" | "manager"; initialMode?: "login" | "register"; onSuccess: () => void }) {
  const customerRole = role === "customer";
  const [mode, setMode] = useState<"login" | "register">(customerRole ? initialMode : "login");
  const [id, setId] = useState(""), [password, setPassword] = useState(""), [error, setError] = useState(""), [success, setSuccess] = useState(""), [loading, setLoading] = useState(false);
  const [fullName, setFullName] = useState(""), [email, setEmail] = useState(""), [contact, setContact] = useState(""), [confirmPassword, setConfirmPassword] = useState("");
  const banking = useBanking() as any;
  async function submitLogin(e: React.FormEvent) {
    e.preventDefault();
    setLoading(true);
    setError("");
    setSuccess("");
    try {
      const u = await login(id.trim(), password, customerRole ? "CUSTOMER" : "CREDIT_MANAGER");
      setAuth(u);
      if (banking?.setAuth) banking.setAuth(u);
      onSuccess();
    } catch (err) {
      const msg = err instanceof Error ? err.message : "Sign in failed";
      setError(msg === "Failed to fetch" ? "Cannot connect to backend server. Please ensure Spring Boot is running on http://localhost:8080." : msg);
    } finally {
      setLoading(false);
    }
  }
  async function submitRegister(e: React.FormEvent) {
    e.preventDefault();
    setLoading(true);
    setError("");
    setSuccess("");
    if (password !== confirmPassword) {
      setError("Passwords do not match");
      setLoading(false);
      return;
    }
    try {
      let u;
      if (!customerRole) { throw new Error("Credit Manager accounts are created by the bank administrator."); }
      u = await registerCustomer({
        customerId: id.trim().toUpperCase(),
        fullName: fullName.trim(),
        email: email.trim(),
        contact: contact.trim(),
        password,
        confirmPassword
      });
      setAuth(u);
      if (banking?.setAuth) banking.setAuth(u);
      onSuccess();
    } catch (err) {
      const msg = err instanceof Error ? err.message : "Registration failed";
      setError(msg === "Failed to fetch" ? "Cannot connect to backend server. Please ensure Spring Boot is running on http://localhost:8080." : msg);
    } finally {
      setLoading(false);
    }
  }
  return <main className="grid min-h-screen lg:grid-cols-[1.05fr_.95fr]">
    <div className={`hidden p-12 text-primary-foreground lg:flex lg:flex-col lg:justify-between ${customerRole ? "bg-primary" : "bg-navy"}`}><div className="flex items-center gap-3"><span className="grid size-10 place-items-center rounded-md bg-primary-foreground/15"><Landmark /></span><div><b>FDI Banking</b><p className="text-[10px] font-bold uppercase text-primary-foreground/60">{customerRole ? "Customer Banking" : "Credit Operations"}</p></div></div><div className="max-w-xl"><p className="text-xs font-bold uppercase text-primary-foreground/60">{customerRole ? "Financial Digital Twin" : "Human-led Credit Review"}</p><h1 className="mt-4 text-4xl font-bold">{customerRole ? "Understand your finances before changing your plan." : "Review every case with context, clarity, and control."}</h1><p className="mt-5 text-primary-foreground/70">{customerRole ? "Explore your financial position and request manageable repayment options." : "Analyse customer Digital Twins, compare scenarios, and prepare repayment proposals."}</p></div><p className="text-xs text-primary-foreground/50">Demonstration environment · Connected to Spring Boot + MySQL backend</p></div>
    <div className="flex items-center justify-center bg-background p-5 sm:p-8"><form onSubmit={mode === "login" ? submitLogin : submitRegister} className="w-full max-w-md">
      <div className="mb-7 grid grid-cols-2 rounded-md border bg-muted p-1"><Button asChild variant={customerRole ? "default" : "ghost"}><Link to="/customer/login"><Users />Customer</Link></Button><Button asChild variant={!customerRole ? "default" : "ghost"}><Link to="/credit-manager/login"><ShieldCheck />Credit Manager</Link></Button></div>
      {customerRole && <div className="mb-6 grid grid-cols-2 rounded-md border bg-muted p-1"><Button type="button" variant={mode === "login" ? "default" : "ghost"} onClick={() => { setMode("login"); setError(""); setSuccess(""); }}>Sign In</Button><Button type="button" variant={mode === "register" ? "default" : "ghost"} onClick={() => { setMode("register"); setError(""); setSuccess(""); }}><UserPlus />Register</Button></div>}
      <p className="text-xs font-bold uppercase text-primary">{customerRole ? "Customer Portal" : "Credit Manager Portal"}</p><h2 className="mt-2 text-3xl font-bold">{mode === "login" ? "Financial Decision Intelligence" : (customerRole ? "Create Customer Account" : "Create Manager Account")}</h2>
      {mode === "login" ? <>
        <p className="mt-2 text-sm text-muted-foreground">Sign in with your database-backed account.</p>
        <label className="mt-8 block text-sm font-semibold">{customerRole ? "Customer ID" : "Manager ID"}<input value={id} onChange={e => setId(e.target.value)} required placeholder={customerRole ? "e.g. CUST2001" : "e.g. CM2001"} className="mt-2 h-11 w-full rounded-md border bg-card px-3" /></label>
        <label className="mt-5 block text-sm font-semibold">Password<input value={password} onChange={e => setPassword(e.target.value)} required type="password" placeholder="Enter your password" className="mt-2 h-11 w-full rounded-md border bg-card px-3" /></label>
      </> : <>
        <p className="mt-2 text-sm text-muted-foreground">{customerRole ? "Create a new customer account. Your account and financial profile will be persisted in MySQL." : "Create a new Credit Manager account. The account will be persisted in MySQL."}</p>
        <label className="mt-6 block text-sm font-semibold">{customerRole ? "Customer ID" : "Manager ID"}<input value={id} onChange={e => setId(e.target.value)} required placeholder={customerRole ? "e.g. CUST3001" : "e.g. CM3001"} className="mt-2 h-11 w-full rounded-md border bg-card px-3" /></label>
        <label className="mt-4 block text-sm font-semibold">Full Name<input value={fullName} onChange={e => setFullName(e.target.value)} required placeholder={customerRole ? "e.g. Amit Sharma" : "e.g. Priya Deshmukh"} className="mt-2 h-11 w-full rounded-md border bg-card px-3" /></label>
        <label className="mt-4 block text-sm font-semibold">Email<input value={email} onChange={e => setEmail(e.target.value)} required type="email" placeholder={customerRole ? "e.g. amit@example.com" : "e.g. priya@bank.com"} className="mt-2 h-11 w-full rounded-md border bg-card px-3" /></label>
        {customerRole && <label className="mt-4 block text-sm font-semibold">Contact Number<input value={contact} onChange={e => setContact(e.target.value)} required placeholder="e.g. +91 90000 20001" className="mt-2 h-11 w-full rounded-md border bg-card px-3" /></label>}
        <label className="mt-4 block text-sm font-semibold">Password<input value={password} onChange={e => setPassword(e.target.value)} required minLength={8} type="password" placeholder="Minimum 8 characters" className="mt-2 h-11 w-full rounded-md border bg-card px-3" /></label>
        <label className="mt-4 block text-sm font-semibold">Confirm Password<input value={confirmPassword} onChange={e => setConfirmPassword(e.target.value)} required minLength={8} type="password" placeholder="Re-enter password" className="mt-2 h-11 w-full rounded-md border bg-card px-3" /></label>
      </>}
      {success && <p className="mt-3 text-sm font-semibold text-emerald-600">{success}</p>}{error && <p className="mt-3 text-sm font-semibold text-destructive">{error}</p>}
      <Button disabled={loading} className="mt-6 h-11 w-full">{loading ? (mode === "login" ? "Signing in..." : "Creating account...") : (mode === "login" ? "Sign In" : (customerRole ? "Create Customer Account" : "Create Manager Account"))}</Button>
      <div className="mt-4 text-center text-sm text-muted-foreground">
        {mode === "login" ? (
          <>Don&apos;t have an account? <button type="button" onClick={() => { setMode("register"); setError(""); setSuccess(""); }} className="font-semibold text-primary underline-offset-4 hover:underline">Register</button></>
        ) : (
          <>Already have an account? <button type="button" onClick={() => { setMode("login"); setError(""); setSuccess(""); }} className="font-semibold text-primary underline-offset-4 hover:underline">Sign In</button></>
        )}
      </div>
      <p className="mt-5 rounded-md border bg-muted p-3 text-xs text-muted-foreground">{customerRole ? (mode === "login" ? "Database-backed customer authentication. Test customer: CUST2001 / Amit@12345." : "Customer registration creates the user account and initial financial records in MySQL.") : "Database-backed credit manager authentication. Test manager: CM2001 / Priya@12345."}</p>
    </form></div></main>;
}
export function CustomerPage({ page, requestId }: { page: string; requestId?: string }) {
  const params = useParams({ strict: false }) as { id?: string };
  const resolvedId = requestId || params.id;
  return (
    <AppShell role="customer">
      {page === "dashboard" ? <Dashboard /> :
       page === "profile" ? <Profile /> :
       page === "digital-twin" ? <DigitalTwin /> :
       page === "simulator" ? <Simulator /> :
       page === "repayment-request" ? <RepaymentRequest /> :
       page === "requests" ? <Requests /> :
       page === "request-detail" ? <RequestDetail requestId={resolvedId} /> :
       page === "proposal" ? <Proposal requestId={resolvedId} /> :
       page === "conversation" ? <Conversation requestId={resolvedId} /> :
       <History />}
    </AppShell>
  );
}
function Dashboard() {
  const { auth } = useBanking();
  const [p, setP] = useState<any>();
  const [goals, setGoals] = useState<any[]>([]);
  const [onboardingStatus, setOnboardingStatus] = useState<boolean>(true);
  const [negotiations, setNegotiations] = useState<any[]>([]);

  useEffect(() => {
    if (auth?.customerId) {
      getProfile(auth.customerId).then(setP).catch(() => {});
      getGoals(auth.customerId).then(setGoals).catch(() => {});
      getOnboardingStatus(auth.customerId).then((res) => setOnboardingStatus(res.onboardingCompleted)).catch(() => {});
      myNegotiations(auth.customerId).then(setNegotiations).catch(() => {});
    }
  }, [auth?.customerId]);

  if (!p) return <Section><p className="text-sm text-muted-foreground">Loading financial overview...</p></Section>;

  const pendingReq = (negotiations || []).find(
    (n: any) => n.status === "PENDING_FINAL_PROCESSING" || n.status === "CUSTOMER_ACCEPTED"
  );
  const completedReq = (negotiations || []).find((n: any) => n.status === "COMPLETED");

  const totalMonthlyIncome = Number(p.monthlyIncome || 0) + Number(p.otherIncome || 0);
  const incomeDetail = Number(p.otherIncome || 0) > 0
    ? `Primary: ${money(Number(p.monthlyIncome || 0))} · Other: ${money(Number(p.otherIncome || 0))}`
    : undefined;

  return (
    <>
      <PageHeader title="Financial Overview" subtitle="Your current financial position loaded from the bank data layer." />

      {pendingReq && (
        <div className="mb-6 rounded-xl border border-amber-500/30 bg-amber-500/10 p-5">
          <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
            <div className="space-y-1">
              <div className="flex items-center gap-2">
                <span className="inline-flex size-2 rounded-full bg-amber-500 animate-pulse" />
                <h3 className="font-extrabold text-amber-900 dark:text-amber-300 text-sm">
                  Repayment Restructuring in Progress
                </h3>
                <StatusBadge label="Pending Final Bank Processing" />
              </div>
              <p className="text-xs text-amber-800/90 dark:text-amber-400">
                You have accepted the restructuring proposal for request <b>{pendingReq.requestId}</b>.
                Your accepted terms are currently awaiting final bank execution and committee sign-off.
              </p>
              <p className="text-xs font-semibold text-amber-900/80 dark:text-amber-300">
                Contractual Notice: Contractual terms below remain active until bank processing is finalized.
              </p>
            </div>
            <Button asChild size="sm" variant="outline" className="border-amber-500/40 text-amber-900 dark:text-amber-200 hover:bg-amber-500/20 shrink-0 font-bold">
              <Link to="/customer/requests/$id/proposal" params={{ id: pendingReq.requestId }}>
                View Accepted Proposal <ArrowRight className="size-4 ml-1" />
              </Link>
            </Button>
          </div>
        </div>
      )}

      {completedReq && !pendingReq && (
        <div className="mb-6 rounded-xl border border-emerald-500/30 bg-emerald-500/10 p-5">
          <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
            <div className="flex items-start gap-3">
              <CheckCircle2 className="size-5 text-emerald-600 dark:text-emerald-400 shrink-0 mt-0.5" />
              <div className="space-y-1">
                <div className="flex items-center gap-2">
                  <h3 className="font-extrabold text-emerald-900 dark:text-emerald-300 text-sm">
                    Loan Restructuring Active
                  </h3>
                  <StatusBadge label="Completed" />
                </div>
                <p className="text-xs text-emerald-800/90 dark:text-emerald-400">
                  Bank final processing for request <b>{completedReq.requestId}</b> is complete.
                  Your new contractual EMI and loan schedule are now live in the core banking records.
                </p>
              </div>
            </div>
            <Button asChild size="sm" variant="outline" className="border-emerald-500/40 text-emerald-900 dark:text-emerald-200 hover:bg-emerald-500/20 shrink-0 font-bold">
              <Link to="/customer/requests/$id" params={{ id: completedReq.requestId }}>
                View Request Details <ArrowRight className="size-4 ml-1" />
              </Link>
            </Button>
          </div>
        </div>
      )}

      {!onboardingStatus && (
        <div className="mb-6 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 rounded-xl border border-amber-500/30 bg-amber-500/10 p-5">
          <div>
            <h3 className="font-extrabold text-amber-900 dark:text-amber-300 text-sm">Financial Onboarding Incomplete</h3>
            <p className="mt-1 text-xs text-amber-800/80 dark:text-amber-400">
              Provide your full financial baseline to initialize your personalized Financial Digital Twin.
            </p>
          </div>
          <Button asChild size="sm" className="bg-amber-600 hover:bg-amber-700 text-white font-bold shrink-0">
            <Link to="/customer/onboarding">Complete Financial Onboarding <ArrowRight className="size-4 ml-1" /></Link>
          </Button>
        </div>
      )}

      <div className="metric-grid">
        {[
          ["Monthly Income", totalMonthlyIncome, IndianRupee, incomeDetail],
          ["Monthly Expenses", p.monthlyExpenses, WalletCards],
          ["Other Obligations", p.otherObligations, WalletCards],
          ["Current EMI", p.currentEmi, Landmark],
          ["Outstanding Loan", p.outstandingBalance, WalletCards],
          ["Available Balance", p.metrics.availableBalance, LineChart]
        ].map(([l, v, I, d]) => (
          <FinancialMetricCard key={String(l)} label={String(l)} value={money(Number(v))} icon={I as any} detail={d as string | undefined} />
        ))}
      </div>

      <div className="mt-5 grid gap-4 md:grid-cols-3">
        <FinancialHealthCard label="Repayment Capacity" value={p.metrics.repaymentCapacity} />
        <FinancialHealthCard label="Financial Stress" value={p.metrics.financialStress} />
        <FinancialHealthCard label="Repayment Risk" value={p.metrics.repaymentRisk} />
      </div>

      {goals.length > 0 && (
        <Section title="My Financial Goals" className="mt-5">
          <div className="grid gap-3 sm:grid-cols-2 md:grid-cols-3">
            {goals.map((g: any) => (
              <div key={g.id} className="rounded-lg border bg-card p-4 space-y-2">
                <div className="flex justify-between items-center">
                  <span className="font-bold text-sm text-primary">{g.goalType}</span>
                  <span className="text-[10px] uppercase font-bold text-muted-foreground">{g.targetDate}</span>
                </div>
                <div className="flex justify-between text-xs">
                  <span className="text-muted-foreground">Target Amount:</span>
                  <span className="font-bold">{money(g.targetAmount)}</span>
                </div>
                <div className="flex justify-between text-xs">
                  <span className="text-muted-foreground">Monthly Contribution:</span>
                  <span className="font-semibold text-emerald-600">{money(g.monthlyContribution)}</span>
                </div>
              </div>
            ))}
          </div>
        </Section>
      )}

      <div className="mt-5"><EstimateNote /></div>
      <div className="mt-5 section-grid">
        <Action title="Explore My Financial Digital Twin" text="View the complete virtual representation of your current finances." to="/customer/digital-twin" />
        <Action title="Request Repayment Review" text="Ask a Credit Manager to review manageable repayment alternatives." to="/customer/repayment-request" />
      </div>
    </>
  );
}
function Action({ title, text, to }: { title: string; text: string; to: "/customer/digital-twin" | "/customer/repayment-request" }) { return <Link to={to} className="panel group flex items-center justify-between p-5"><div><p className="font-bold">{title}</p><p className="mt-1 text-sm text-muted-foreground">{text}</p></div><span className="rounded-md bg-primary p-2 text-primary-foreground"><ArrowRight /></span></Link>; }
function Profile() {
  const { auth } = useBanking();
  const [p, setP] = useState<any>();
  const [profileLoading, setProfileLoading] = useState<boolean>(true);
  const [profileError, setProfileError] = useState<string | null>(null);

  const [page, setPage] = useState<number>(0);
  const [loanAccount, setLoanAccount] = useState<string>("");
  const [status, setStatus] = useState<string>("");
  const [source, setSource] = useState<string>("");
  const [historyPage, setHistoryPage] = useState<RepaymentHistoryPageResponse | null>(null);
  const [historyLoading, setHistoryLoading] = useState<boolean>(true);
  const [historyError, setHistoryError] = useState<string | null>(null);

  useEffect(() => {
    if (auth?.customerId) {
      setProfileLoading(true);
      getProfile(auth.customerId)
        .then((res) => {
          setP(res);
          setProfileLoading(false);
        })
        .catch((err) => {
          setProfileError(err?.message || "Failed to load financial profile");
          setProfileLoading(false);
        });
    }
  }, [auth?.customerId]);

  const loadRepaymentHistory = () => {
    if (!auth?.customerId) return;
    setHistoryLoading(true);
    setHistoryError(null);
    getCustomerRepaymentHistory(auth.customerId, {
      page,
      size: 20,
      loanAccount: loanAccount || undefined,
      status: status || undefined,
      source: source || undefined,
    })
      .then((res) => {
        setHistoryPage(res);
        setHistoryLoading(false);
      })
      .catch((err) => {
        setHistoryError(err?.message || "Failed to load repayment history");
        setHistoryLoading(false);
      });
  };

  useEffect(() => {
    let active = true;
    if (auth?.customerId) {
      setHistoryLoading(true);
      setHistoryError(null);
      getCustomerRepaymentHistory(auth.customerId, {
        page,
        size: 20,
        loanAccount: loanAccount || undefined,
        status: status || undefined,
        source: source || undefined,
      })
        .then((res) => {
          if (active) {
            setHistoryPage(res);
            setHistoryLoading(false);
          }
        })
        .catch((err) => {
          if (active) {
            setHistoryError(err?.message || "Failed to load repayment history");
            setHistoryLoading(false);
          }
        });
    }
    return () => {
      active = false;
    };
  }, [auth?.customerId, page, loanAccount, status, source]);

  const handleLoanAccountChange = (val: string) => {
    setLoanAccount(val);
    setPage(0);
  };

  const handleStatusChange = (val: string) => {
    setStatus(val);
    setPage(0);
  };

  const handleSourceChange = (val: string) => {
    setSource(val);
    setPage(0);
  };

  const handleResetFilters = () => {
    setLoanAccount("");
    setStatus("");
    setSource("");
    setPage(0);
  };

  if (profileLoading) return <Section><p>Loading profile...</p></Section>;
  if (profileError || !p) return <Section><p className="text-destructive font-semibold">Error: {profileError || "Profile not found."}</p></Section>;

  const groups = {
    "Personal Information": [["Customer ID", p.customerId], ["Customer Name", p.customerName]],
    Income: [["Monthly Income", money(p.monthlyIncome)], ["Other Income", money(p.otherIncome)]],
    Expenses: [["Monthly Expenses", money(p.monthlyExpenses)]],
    "Financial Obligations": [["Other Obligations", money(p.otherObligations)]],
    Savings: [["Savings Balance", money(p.savingsBalance)], ["Emergency Reserve", money(p.emergencyReserve)]],
    "Loan Information": [["Outstanding", money(p.outstandingBalance)], ["EMI", money(p.currentEmi)], ["Interest Rate", `${p.interestRate}%`], ["Remaining Tenure", `${p.remainingTenureMonths} months`]]
  };

  return (
    <>
      <PageHeader title="My Financial Profile" subtitle="Current financial information represented in your Digital Twin." />
      <div className="section-grid">
        {Object.entries(groups).map(([name, rows]) => (
          <Section key={name} title={name}>
            <dl className="space-y-3">
              {rows.map(([k, v]) => (
                <div className="flex justify-between border-b pb-2 text-sm" key={k}>
                  <dt className="text-muted-foreground">{k}</dt>
                  <dd className="font-semibold">{v}</dd>
                </div>
              ))}
            </dl>
          </Section>
        ))}
      </div>
      <Section title="Repayment History" className="mt-5">
        <RepaymentHistoryTable
          records={historyPage?.content || []}
          page={historyPage?.page || 0}
          totalPages={historyPage?.totalPages || 0}
          totalElements={historyPage?.totalElements || 0}
          first={historyPage?.first ?? true}
          last={historyPage?.last ?? true}
          loading={historyLoading}
          error={historyError}
          loanAccount={loanAccount}
          status={status}
          source={source}
          onLoanAccountChange={handleLoanAccountChange}
          onStatusChange={handleStatusChange}
          onSourceChange={handleSourceChange}
          onPageChange={setPage}
          onResetFilters={handleResetFilters}
          onRetry={loadRepaymentHistory}
          role="customer"
        />
      </Section>
    </>
  );
}
function DigitalTwin() { const { auth } = useBanking(); const [t, setT] = useState<any>(), [err, setErr] = useState(""); useEffect(() => { if (auth?.customerId) getTwin(auth.customerId).then(setT).catch(e => setErr(e.message)); }, [auth?.customerId]); if (err) return <Section><p className="text-destructive">{err}</p></Section>; if (!t) return <Section><p>Loading your Financial Digital Twin...</p></Section>; return <><PageHeader title="My Financial Digital Twin" subtitle="A virtual representation of your current financial situation." /><Section><div className="flex gap-4"><span className="rounded-md bg-secondary p-3 text-primary"><GitCompareArrows /></span><div><h2 className="font-bold">Your finances, represented safely</h2><p className="mt-1 text-sm text-muted-foreground">Simulation uses a virtual copy and does not change actual banking data.</p></div></div></Section><h2 className="mb-3 mt-7 text-xs font-extrabold uppercase text-muted-foreground">Real Financial State</h2><div className="metric-grid">{[["Income", t.income], ["Expenses", t.expenses], ["Other Obligations", t.otherObligations], ["Savings", t.savings], ["Current EMI", t.loan.emi], ["Outstanding Loan", t.loan.outstanding], ["Interest Rate", `${t.loan.interestRate}%`], ["Remaining Tenure", `${t.loan.remainingTenure} months`]].map(([l, v]) => <FinancialMetricCard key={String(l)} label={String(l)} value={typeof v === "number" ? money(v) : String(v)} />)}</div><Section title="Financial flow" className="mt-5"><DigitalTwinFlow twin={t} /></Section><h2 className="mb-3 mt-7 text-xs font-extrabold uppercase text-muted-foreground">Financial Health</h2><div className="grid gap-4 sm:grid-cols-4"><FinancialMetricCard label="Available Balance" value={money(t.financialMetrics.availableBalance)} /><FinancialHealthCard label="Repayment Capacity" value={t.financialMetrics.repaymentCapacity} /><FinancialHealthCard label="Financial Stress" value={t.financialMetrics.financialStress} /><FinancialHealthCard label="Repayment Risk" value={t.financialMetrics.repaymentRisk} /></div><EstimateNote /><Button asChild className="mt-5"><Link to="/customer/simulator">Run Financial Scenario Simulation<ArrowRight /></Link></Button></>; }
function Simulator() { return <><PageHeader title="Financial Scenario Simulator" subtitle="Explore changes without modifying your actual financial data." /><SimulationWorkbench /></>; }
function RepaymentRequest() { const { auth } = useBanking(); const [step, setStep] = useState(1), [reason, setReason] = useState("Current EMI is difficult"), [support, setSupport] = useState("Lower EMI"), [message, setMessage] = useState(""), [submitted, setSubmitted] = useState<any>(null); async function submit() { if (!auth?.customerId) return; const loan = await api<any>(`/customers/${auth.customerId}/loan`); const twin = await getTwin(auth.customerId); const r = await createNegotiation({ customerId: auth.customerId, loanAccount: loan.loanAccount, reason, customerMessage: message || reason, requestedSupport: support, twinSnapshotId: twin.id }); setSubmitted(r); } if (submitted) return <Section className="mx-auto max-w-xl py-12 text-center"><CheckCircle2 className="mx-auto size-14 text-success" /><h1 className="mt-5 text-2xl font-bold">Request Submitted</h1><p className="mt-3 text-sm text-muted-foreground">Request {submitted.requestId} is now stored in MySQL and available to the Credit Manager.</p><Button asChild className="mt-6"><Link to="/customer/requests/$id" params={{ id: submitted.requestId }}>Track Request</Link></Button></Section>; return <><PageHeader title="Request Repayment Review" subtitle="Submit a request that a Credit Manager can review using your Digital Twin." /><Section title={step === 1 ? "Reason" : step === 2 ? "Preferred Support" : "Message"}>{step === 1 && <Choice items={["Income decreased", "Employment changed", "Expenses increased", "Medical / emergency", "Current EMI is difficult", "Multiple obligations", "Other"]} value={reason} onChange={setReason} />} {step === 2 && <Choice items={["Lower EMI", "Longer repayment period", "Temporary reduction", "Balanced repayment option", "Not sure", "Other"]} value={support} onChange={setSupport} />} {step === 3 && <textarea value={message} onChange={e => setMessage(e.target.value)} className="min-h-40 w-full rounded-md border p-3 text-sm" placeholder="Explain what changed and what support would help..." />}<div className="mt-6 flex justify-between"><Button variant="outline" disabled={step === 1} onClick={() => setStep(s => s - 1)}>Back</Button>{step < 3 ? <Button onClick={() => setStep(s => s + 1)}>Continue</Button> : <Button onClick={submit}>Submit Repayment Review</Button>}</div></Section></>; }
function Choice({ items, value, onChange }: { items: string[]; value: string; onChange: (v: string) => void }) { return <div className="grid gap-3 sm:grid-cols-2">{items.map(i => <button type="button" key={i} onClick={() => onChange(i)} className={`rounded-md border p-4 text-left text-sm font-semibold ${value === i ? "border-primary bg-secondary text-primary" : "bg-card"}`}>{i}</button>)}</div>; }
function Requests() { const { auth } = useBanking(); const [items, setItems] = useState<any[]>([]); useEffect(() => { if (auth?.customerId) myNegotiations(auth.customerId).then(setItems) }, [auth?.customerId]); return <><PageHeader title="My Requests" subtitle="Track repayment reviews, proposals, and final processing." /><Section>{items.length === 0 ? <p className="text-sm text-muted-foreground">No repayment requests yet.</p> : items.map(r => <Link key={r.requestId} to="/customer/requests/$id" params={{ id: r.requestId }} className="mb-2 grid gap-3 rounded-md border p-4 sm:grid-cols-[1fr_1fr_auto_auto] sm:items-center"><div><b>{r.requestId}</b><p className="text-xs text-muted-foreground">{r.reason}</p></div><span>{r.loanAccount}</span><StatusBadge status={r.status as Status} /><ArrowRight /></Link>)}</Section></>; }
function useCustomerCase(explicitId?: string) {
  const params = useParams({ strict: false }) as { id?: string };
  const id = explicitId || params.id || "";
  const [c, setC] = useState<any>();
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  const loadCase = async (caseId: string) => {
    if (!caseId) {
      setLoading(false);
      setError("No request ID provided in URL");
      return;
    }
    setLoading(true);
    setError(null);
    try {
      const data = await getNegotiation(caseId);
      setC(data);
    } catch (err: any) {
      setError(err?.message || "Repayment request not found or access denied.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (id) {
      loadCase(id);
    } else {
      setLoading(false);
      setError("No request ID provided in URL");
    }
  }, [id]);

  return { id, c, setC, loading, error, reload: () => loadCase(id) };
}
function RequestDetail({ requestId }: { requestId?: string }) {
  const { id, c, loading, error } = useCustomerCase(requestId);
  if (loading) return <Section><p className="text-sm text-muted-foreground">Loading request {id}...</p></Section>;
  if (error || !c) return <Section><p className="text-destructive font-semibold">Error: {error || "Request not found."}</p></Section>;
  const req = c.request;
  const status = req.status;
  const current = status === "SUBMITTED" ? 0 : ["UNDER_REVIEW", "ANALYSIS_IN_PROGRESS"].includes(status) ? 1 : ["ANALYSIS_COMPLETED", "PROPOSAL_DRAFT"].includes(status) ? 2 : ["PROPOSAL_APPROVED", "CUSTOMER_REVIEW"].includes(status) ? 3 : ["MODIFICATION_REQUESTED", "NEGOTIATION_IN_PROGRESS"].includes(status) ? 3 : ["CUSTOMER_ACCEPTED", "PENDING_FINAL_PROCESSING"].includes(status) ? 4 : 5;
  return <>
    <PageHeader title="Repayment Request" subtitle={`Request ${req.requestId}`} action={<StatusBadge status={status} />} />
    <div className="grid gap-5 lg:grid-cols-[1fr_.8fr]">
      <Section>
        <p className="text-sm"><b>Reason:</b> {req.reason}</p>
        <p className="mt-2 text-sm"><b>Message:</b> {req.customerMessage}</p>
        <div className="mt-6 flex flex-wrap gap-2">
          {c.proposals?.length > 0 && <Button asChild><Link to="/customer/requests/$id/proposal" params={{ id: req.requestId }}>View Proposal</Link></Button>}
          <Button asChild variant="outline"><Link to="/customer/requests/$id/conversation" params={{ id: req.requestId }}>Continue Discussion</Link></Button>
        </div>
      </Section>
      <Section title="Progress"><NegotiationTimeline current={current} declined={status === "PROPOSAL_DECLINED"} /></Section>
    </div>
  </>;
}
function Proposal({ requestId }: { requestId?: string }) {
  const { id, c, loading, error, reload } = useCustomerCase(requestId);
  const { auth } = useBanking();
  const [modify, setModify] = useState(false);
  const [busy, setBusy] = useState(false);
  const [actionError, setActionError] = useState<string | null>(null);
  const [actionSuccess, setActionSuccess] = useState<string | null>(null);
  const [modifyError, setModifyError] = useState<string | null>(null);

  if (loading) return <Section><p className="text-sm text-muted-foreground">Loading proposal...</p></Section>;
  if (error || !c) return <Section><p className="text-destructive font-semibold">Error: {error || "Request not found."}</p></Section>;
  const status = c.request.status;
  if (status === "COMPLETED") return (
    <Section className="mx-auto max-w-2xl py-12 text-center">
      <CheckCircle2 className="mx-auto size-14 text-emerald-600" />
      <h1 className="mt-4 text-2xl font-bold">Restructuring Finalized</h1>
      <div className="mt-2 flex justify-center"><StatusBadge label="Completed" /></div>
      <p className="mt-4 text-sm text-muted-foreground">
        Your loan restructuring has been finalized by First National Bank. Your contractual loan terms have been updated to the accepted terms.
      </p>
      {c.proposals && c.proposals.length > 0 && (
        <div className="mt-6 rounded-lg border bg-card p-4 text-left text-xs space-y-2 max-w-md mx-auto">
          <div className="flex justify-between">
            <span className="text-muted-foreground">Contractual EMI:</span>
            <span className="font-bold text-emerald-600">{money(c.proposals[0].emi)}/month</span>
          </div>
          <div className="flex justify-between">
            <span className="text-muted-foreground">Remaining Tenure:</span>
            <span className="font-bold">{c.proposals[0].tenure} months</span>
          </div>
          <div className="flex justify-between">
            <span className="text-muted-foreground">Total Repayment:</span>
            <span className="font-bold">{money(c.proposals[0].estimatedTotalRepayment)}</span>
          </div>
        </div>
      )}
      <div className="mt-6 flex justify-center gap-3">
        <Button asChild><Link to="/customer/dashboard">Go to Dashboard</Link></Button>
      </div>
    </Section>
  );
  if (status === "PENDING_FINAL_PROCESSING" || status === "CUSTOMER_ACCEPTED") return <Section className="mx-auto max-w-2xl py-12 text-center"><CheckCircle2 className="mx-auto size-14 text-success" /><h1 className="mt-4 text-2xl font-bold">Proposal Accepted</h1><StatusBadge label="Pending Final Bank Processing" /><p className="mt-5 text-sm text-muted-foreground">Acceptance is recorded. The actual loan account is not changed automatically.</p></Section>;
  if (!c.proposals || c.proposals.length === 0) return <Section><p>No proposal is currently available for customer review.</p></Section>;
  const latest = c.proposals[0];
  const p = { version: latest.version, emi: latest.emi, tenure: latest.tenure, total: latest.estimatedTotalRepayment, stress: latest.estimatedStress, risk: latest.estimatedRisk, recovery: latest.expectedRecovery, policy: latest.policyConstraintStatus };

  async function accept() {
    if (busy) return;
    setActionError(null);
    setActionSuccess(null);
    if (!auth?.customerId) {
      setActionError("Customer profile identifier is missing or session expired. Please sign in again.");
      return;
    }
    setBusy(true);
    try {
      await apiAcceptProposal(id, p.version, auth.customerId);
      await reload();
    } catch (err: any) {
      setActionError(err?.message || "Failed to accept repayment proposal. Please try again.");
    } finally {
      setBusy(false);
    }
  }

  async function sendModify(message: string) {
    if (busy) return;
    setModifyError(null);
    setActionError(null);
    setActionSuccess(null);
    if (!auth?.customerId) {
      setModifyError("Customer profile identifier is missing or session expired. Please sign in again.");
      return;
    }
    setBusy(true);
    try {
      await apiRequestModification(id, auth.customerId, {
        requestedChange: "Customer requested modification",
        message: message || "Please consider a different repayment option."
      });
      await reload();
      setModify(false);
      setActionSuccess("Modification request submitted to Credit Manager successfully.");
    } catch (err: any) {
      setModifyError(err?.message || "Failed to submit modification request. Please try again.");
    } finally {
      setBusy(false);
    }
  }

  return <>
    <PageHeader title="Your Repayment Proposal is Ready" subtitle="Review the alternative prepared by your Credit Manager." />
    {actionError && (
      <div className="mb-4 rounded-md border border-destructive/50 bg-destructive/10 p-3 text-sm font-medium text-destructive">
        {actionError}
      </div>
    )}
    {actionSuccess && (
      <div className="mb-4 rounded-md border border-emerald-500/50 bg-emerald-500/10 p-3 text-sm font-medium text-emerald-600">
        {actionSuccess}
      </div>
    )}
    <div className="grid gap-5 lg:grid-cols-2">
      <Section title="Current Plan"><p className="text-2xl font-bold">{money(c.loan?.emi)} <span className="text-sm text-muted-foreground">/ {c.loan?.remainingTenure} months</span></p><ComparisonChart current={c.loan?.emi || 0} simulated={p.emi} /></Section>
      <ProposalCard proposal={p} actions={<><Button disabled={busy} onClick={accept}>{busy ? "Processing..." : "Accept Proposal"}</Button><Button disabled={busy} variant="outline" onClick={() => { setModifyError(null); setModify(true); }}>Request Modification</Button><Button asChild variant="outline"><Link to="/customer/requests/$id/conversation" params={{ id: c.request.requestId }}>Continue Discussion</Link></Button></>} />
    </div>
    <Section title="Credit Manager Message" className="mt-5"><p className="text-sm text-muted-foreground">{latest.creditManagerMessage || "Please review this repayment option."}</p></Section>
    <Dialog open={modify} onOpenChange={(open) => { setModify(open); if (!open) setModifyError(null); }}>
      <DialogContent>
        <DialogHeader>
          <DialogTitle>Request a Modification</DialogTitle>
        </DialogHeader>
        {modifyError && (
          <p className="rounded-md border border-destructive/50 bg-destructive/10 p-2.5 text-xs font-semibold text-destructive">
            {modifyError}
          </p>
        )}
        <textarea id="modmsg" className="min-h-28 rounded-md border p-3 text-sm" placeholder="Explain the change you need..." />
        <Button disabled={busy} onClick={() => { const el = document.getElementById("modmsg") as HTMLTextAreaElement; sendModify(el?.value || ""); }}>
          {busy ? "Sending..." : "Send Modification Request"}
        </Button>
      </DialogContent>
    </Dialog>
  </>;
}
function Conversation({ requestId }: { requestId?: string }) {
  const { id, c, loading, error, reload } = useCustomerCase(requestId);
  const { auth } = useBanking();
  if (loading) return <Section><p className="text-sm text-muted-foreground">Loading conversation...</p></Section>;
  if (error || !c) return <Section><p className="text-destructive font-semibold">Error: {error || "Request not found."}</p></Section>;
  const msgs = (c.messages || []).map((m: any) => ({ id: m.id, sender: m.senderRole === "CUSTOMER" ? "customer" : "manager", text: m.message, time: new Date(m.createdAt).toLocaleString() }));
  const proposalList = (c.proposals || []).map((p: any) => ({ version: p.version, emi: p.emi, tenure: p.tenure, total: p.estimatedTotalRepayment, stress: p.estimatedStress, risk: p.estimatedRisk, recovery: p.expectedRecovery, policy: p.policyConstraintStatus }));
  return <>
    <PageHeader title="Repayment Discussion" subtitle={`Request ${id}`} action={<StatusBadge status={c.request.status} />} />
    <div className="grid gap-5 lg:grid-cols-[1.3fr_.7fr]">
      <Section title="Conversation"><ConversationThread messages={msgs} role="customer" onSend={async v => { if (auth && id && v.trim()) { await apiSendMessage(id, { senderId: auth.userId, senderRole: "CUSTOMER", message: v.trim() }); await reload(); } }} /></Section>
      <Section title="Proposal History"><ProposalVersionHistory items={proposalList} /></Section>
    </div>
  </>;
}
function History() { const { auth } = useBanking(); const [items, setItems] = useState<any[]>([]); useEffect(() => { if (auth?.customerId) myNegotiations(auth.customerId).then(setItems) }, [auth?.customerId]); return <><PageHeader title="Negotiation History" subtitle="A complete record of your repayment reviews." /><Section>{items.map(r => <div key={r.requestId} className="mb-3 rounded-md border p-4"><b>{r.requestId}</b><div className="mt-2"><StatusBadge status={r.status} /></div></div>)}</Section></>; }
