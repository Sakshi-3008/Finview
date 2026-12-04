import {useCallback,useEffect,useState} from "react";
import {Link,useParams} from "../../lib/tanstack-shim"; import {ArrowRight,CheckCircle2,FileCheck2,FilePlus2,Search,UsersRound} from "lucide-react";
import {Button} from "@/components/ui/button"; import {Dialog, DialogContent, DialogHeader, DialogTitle} from "@/components/ui/dialog"; import {AppShell} from "../../components/banking/shell"; import {FinancialHealthCard,FinancialMetricCard,NegotiationTimeline,PageHeader,ProposalCard,ProposalVersionHistory,RepaymentHistoryTable,Section,StatusBadge,ConversationThread,DigitalTwinFlow} from "../../components/banking/core"; import {SimulationWorkbench} from "../../components/banking/simulator";
import {managerNegotiations,managerCase,managerPlanCandidates,getManagerRepaymentHistory,type RepaymentHistoryPageResponse,approveProposal as apiApprove,createProposal as apiCreateProposal,managerRespond,finalizeRestructuring as apiFinalizeRestructuring} from "../../lib/api"; import {getAuth} from "../../lib/api"; import {money,type Proposal,type Status} from "./data"; import {useBanking} from "./store";

export function ManagerPage({page,requestId}:{page:string;requestId?:string}){const params=useParams() as {id?:string};const resolvedId=requestId||params.id;return <AppShell role="manager">{page==="dashboard"?<Dashboard/>:page==="requests"?<Requests/>:page==="case"?<Case requestId={resolvedId}/>:page==="digital-twin"?<DigitalTwin requestId={resolvedId}/>:page==="simulation"?<Simulation requestId={resolvedId}/>:page==="scenarios"?<Scenarios requestId={resolvedId}/>:page==="plans"?<Plans requestId={resolvedId}/>:page==="repayment-history"?<ManagerRepaymentHistoryPage requestId={resolvedId}/>:page==="review"?<Review requestId={resolvedId}/>:page==="conversation"?<Conversation requestId={resolvedId}/>:<History requestId={resolvedId}/>}</AppShell>;}
function Dashboard(){const [items,setItems]=useState<any[]>([]);useEffect(()=>{managerNegotiations().then(setItems).catch(()=>{})},[]);const count=(s:string)=>items.filter(x=>x.status===s).length;return <><PageHeader title="Credit Manager Dashboard" subtitle="Live negotiation requests from MongoDB."/><div className="metric-grid">{[["New Requests",count("SUBMITTED"),FilePlus2],["Under Review",count("UNDER_REVIEW"),Search],["Awaiting Customer",count("CUSTOMER_REVIEW"),UsersRound],["Modification Requested",count("MODIFICATION_REQUESTED"),UsersRound],["Customer Accepted",count("CUSTOMER_ACCEPTED")+count("PENDING_FINAL_PROCESSING"),CheckCircle2],["Completed",count("COMPLETED"),FileCheck2]].map(([l,v,I])=><FinancialMetricCard key={String(l)} label={String(l)} value={String(v)} icon={I as any}/>)}</div><Section title="Recent Requests" className="mt-5"><RequestList items={items.slice(0,5)}/></Section></>;}
function Requests(){const [items,setItems]=useState<any[]>([]);useEffect(()=>{managerNegotiations().then(setItems)},[]);return <><PageHeader title="Negotiation Requests" subtitle="Review and prioritize customer repayment requests."/><Section><div className="mb-4 flex items-center gap-2"><Search className="size-4 text-muted-foreground"/><span className="text-sm text-muted-foreground">{items.length} request(s) loaded from the backend.</span></div><RequestList items={items}/></Section></>;}
function RequestList({items}:{items:any[]}){return <div className="space-y-2">{items.map(r=><Link key={r.requestId} to="/credit-manager/requests/$id" params={{id:r.requestId}} className="grid gap-3 rounded-md border p-4 text-sm lg:grid-cols-[.8fr_1.2fr_1fr_1fr_1fr_auto] lg:items-center"><div><b>{r.requestId}</b></div><div><b>{r.customerId}</b><p className="text-xs text-muted-foreground">{r.loanAccount}</p></div><span>{r.reason}</span><span>{r.requestedSupport}</span><StatusBadge status={r.status as Status}/><ArrowRight/></Link>)}</div>;}
function useCase(explicitId?:string){const params=useParams() as {id?:string};const id=explicitId||params.id||"";const [c,setC]=useState<any>();const [loading,setLoading]=useState<boolean>(true);const [error,setError]=useState<string|null>(null);useEffect(()=>{if(!id){setLoading(false);setError("No request ID provided in URL");return;}setLoading(true);setError(null);managerCase(id).then(data=>{setC(data);setLoading(false);}).catch(err=>{setError(err?.message||"Customer case not found or access denied.");setLoading(false);});},[id]);return {id,c,setC,loading,error};}
function Case({requestId}:{requestId?:string}){const {id,c,loading,error}=useCase(requestId);if(loading)return <Section><p className="text-sm text-muted-foreground">Loading customer case...</p></Section>;if(error||!c)return <Section><p className="text-destructive font-semibold">Error: {error||"Customer case not found."}</p></Section>;const t=c.twin;return <><PageHeader title="Customer Case" subtitle={`Request ${id}`} action={<StatusBadge status={c.request.status}/>}/><Section><div className="grid gap-4 sm:grid-cols-4"><div><p className="text-xs text-muted-foreground">Customer</p><b>{c.customer?.name}</b></div><div><p className="text-xs text-muted-foreground">Customer ID</p><b>{c.request.customerId}</b></div><div><p className="text-xs text-muted-foreground">Loan</p><b>{c.request.loanAccount}</b></div><div><p className="text-xs text-muted-foreground">Reason</p><b>{c.request.reason}</b></div></div></Section><div className="mt-5 grid gap-4 sm:grid-cols-4">{t&&<><FinancialMetricCard label="Income" value={money(t.income)}/><FinancialMetricCard label="Expenses" value={money(t.expenses)}/><FinancialMetricCard label="EMI" value={money(t.loan.emi)}/><FinancialMetricCard label="Available Balance" value={money(t.financialMetrics.availableBalance)}/></>}</div><Section title="Case Workflow" className="mt-5"><div className="grid gap-3 sm:grid-cols-3 lg:grid-cols-7">{[["Digital Twin","digital-twin"],["What-If Analysis","simulation"],["Scenarios","scenarios"],["Repayment Options","repayment-plans"],["Repayment History","repayment-history"],["Review","review"],["Conversation","conversation"]].map(([label,path])=><Link key={path} to={`/credit-manager/requests/$id/${path}` as any} params={{id}} className="rounded-md border p-3 text-sm font-bold hover:border-primary">{label}<ArrowRight className="mt-3 size-4"/></Link>)}</div></Section></>;}

function ManagerRepaymentHistoryPage({ requestId }: { requestId?: string }) {
  const { id, c, loading: caseLoading, error: caseError } = useCase(requestId);
  const [page, setPage] = useState<number>(0);
  const [loanAccount, setLoanAccount] = useState<string>("");
  const [status, setStatus] = useState<string>("");
  const [source, setSource] = useState<string>("");
  const [historyPage, setHistoryPage] = useState<RepaymentHistoryPageResponse | null>(null);
  const [historyLoading, setHistoryLoading] = useState<boolean>(true);
  const [historyError, setHistoryError] = useState<string | null>(null);

  const loadHistory = useCallback(() => {
    if (!id) return;
    setHistoryLoading(true);
    setHistoryError(null);
    getManagerRepaymentHistory(id, {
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
        setHistoryError(err?.message || "Failed to load customer repayment history");
        setHistoryLoading(false);
      });
  }, [id, page, loanAccount, status, source]);

  useEffect(() => {
    let active = true;
    if (id) {
      setHistoryLoading(true);
      setHistoryError(null);
      getManagerRepaymentHistory(id, {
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
            setHistoryError(err?.message || "Failed to load customer repayment history");
            setHistoryLoading(false);
          }
        });
    }
    return () => {
      active = false;
    };
  }, [id, page, loanAccount, status, source]);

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

  if (caseLoading) return <Section><p className="text-sm text-muted-foreground">Loading customer case...</p></Section>;
  if (caseError || !c) return <Section><p className="text-destructive font-semibold">Error: {caseError || "Customer case not found."}</p></Section>;

  return (
    <>
      <PageHeader
        title="Customer Repayment History"
        subtitle={`Historical ledger records for case ${id} — Customer: ${c.customer?.name || c.request.customerId}`}
        action={<StatusBadge status={c.request.status} />}
      />
      <Section title="Case Overview" className="mb-5">
        <div className="grid gap-4 sm:grid-cols-4 text-xs">
          <div><p className="text-muted-foreground">Customer</p><b>{c.customer?.name}</b></div>
          <div><p className="text-muted-foreground">Customer ID</p><b>{c.request.customerId}</b></div>
          <div><p className="text-muted-foreground">Loan Account</p><b>{c.request.loanAccount}</b></div>
          <div><p className="text-muted-foreground">Current Status</p><b>{c.request.status}</b></div>
        </div>
      </Section>
      <Section title="Repayment Ledger">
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
          onRetry={loadHistory}
          role="manager"
        />
      </Section>
    </>
  );
}
function DigitalTwin({requestId}:{requestId?:string}){const {c,loading,error}=useCase(requestId);if(loading)return <Section><p className="text-sm text-muted-foreground">Loading Digital Twin...</p></Section>;if(error||!c?.twin)return <Section><p className="text-destructive font-semibold">Error: {error||"Customer Digital Twin not found."}</p></Section>;const t=c.twin;return <><PageHeader title="Customer Digital Twin" subtitle={`Current financial representation for ${c.customer?.name}.`}/><div className="metric-grid">{[["Income",t.income],["Expenses",t.expenses],["Other Obligations",t.otherObligations],["Savings",t.savings],["Current EMI",t.loan.emi],["Outstanding",t.loan.outstanding],["Interest Rate",`${t.loan.interestRate}%`],["Tenure",`${t.loan.remainingTenure} months`]].map(([l,v])=><FinancialMetricCard key={String(l)} label={String(l)} value={typeof v==="number"?money(v):String(v)}/>)}</div><Section title="Financial Flow" className="mt-5"><DigitalTwinFlow twin={t}/></Section><div className="mt-5 grid gap-4 sm:grid-cols-4"><FinancialMetricCard label="Available Balance" value={money(t.financialMetrics.availableBalance)}/><FinancialHealthCard label="Repayment Capacity" value={t.financialMetrics.repaymentCapacity}/><FinancialHealthCard label="Stress" value={t.financialMetrics.financialStress}/><FinancialHealthCard label="Risk" value={t.financialMetrics.repaymentRisk}/></div></>;}
function Simulation({requestId}:{requestId?:string}){const {c,loading,error}=useCase(requestId);if(loading)return <Section><p className="text-sm text-muted-foreground">Loading customer case for simulation...</p></Section>;if(error||!c)return <Section><p className="text-destructive font-semibold">Error: {error||"Customer case not found."}</p></Section>;return <><PageHeader title="What-If Analysis" subtitle="Run the same backend simulation engine using the customer's financial state."/><SimulationWorkbench manager customerId={c?.request?.customerId}/></>;}
function formatPolicyLabel(label?: string): string {
  if (!label) return "Standard Policy";
  if (label === "Pending Committee Policy") return "Awaiting Policy Approval";
  if (label.includes("Within Operational Search Bound")) return "Within Permitted Tenure Range (<= 84 mos)";
  if (label.includes("Exceeds Operational Search Bound")) return "Exceeds Permitted Tenure Range (> 84 mos)";
  if (label.includes("Operational Search Bound Limit Reached")) return "Tenure Limit Reached (Target Unmet)";
  if (label === "Current Contractual Terms") return "Contractual Baseline Terms";
  if (label === "Policy Approval Pending") return "Awaiting Policy Approval";
  return label;
}

function Scenarios({requestId}:{requestId?:string}){const {c,loading,error}=useCase(requestId);if(loading)return <Section><p className="text-sm text-muted-foreground">Loading scenarios...</p></Section>;if(error||!c)return <Section><p className="text-destructive font-semibold">Error: {error||"Customer case not found."}</p></Section>;const proposals=(c?.proposals||[]).map((p:any)=>({version:p.version,emi:p.emi,tenure:p.tenure,total:p.estimatedTotalRepayment,stress:p.estimatedStress,risk:p.estimatedRisk,recovery:p.expectedRecovery,policy:formatPolicyLabel(p.policyConstraintStatus)}));return <><PageHeader title="Scenario Comparison" subtitle="Compare proposal trade-offs using persisted proposal versions."/><Section>{proposals.length===0?<p>No repayment proposals yet.</p>:<div className="overflow-x-auto"><table className="w-full text-left text-sm"><thead><tr className="border-b"><th className="p-3">Version</th><th>EMI</th><th>Tenure</th><th>Stress</th><th>Risk</th><th>Recovery</th><th>Policy</th></tr></thead><tbody>{proposals.map(p=><tr key={p.version} className="border-b"><td className="p-3 font-bold">V{p.version}</td><td>{money(p.emi)}</td><td>{p.tenure} mo</td><td>{p.stress}</td><td>{p.risk}</td><td>{p.recovery}</td><td>{p.policy}</td></tr>)}</tbody></table></div>}</Section></>;}
function getProposalEligibility(p:any):{canPropose:boolean;reason?:string;isPendingInput?:boolean}{if(p.proposalType==="POLICY_APPROVAL_PENDING"||p.mathematicalStatus==="ADDITIONAL_POLICY_INPUT_REQUIRED"){return {canPropose:false,isPendingInput:true,reason:"Enter a target monthly EMI or target tenure above to evaluate scenario."};}if(p.mathematicalStatus==="NON_AMORTIZING_LOAN"){return {canPropose:false,reason:"Non-amortizing: Target EMI is less than or equal to monthly interest accrual."};}if(p.mathematicalStatus==="TENURE_EXCEEDS_SEARCH_BOUND"){return {canPropose:false,reason:"Permitted tenure limit reached: Target EMI cannot amortize principal within search bound (84 mos)."};}if(p.emi<=0||p.tenure<=0){return {canPropose:false,isPendingInput:true,reason:"Monthly EMI and tenure must both be greater than zero."};}if(p.mathematicalStatus!=="VALID_AMORTIZING"&&p.mathematicalStatus!=="SOLVED_TARGET_EMI"){return {canPropose:false,reason:`Unsolved schedule status (${p.mathematicalStatus}).`};}return {canPropose:true};}
function Plans({requestId}:{requestId?:string}){const {id,c,setC,loading,error}=useCase(requestId);const auth=getAuth();const [candidates,setCandidates]=useState<any[]>([]);const [busy,setBusy]=useState(false);const [successMsg,setSuccessMsg]=useState("");const [reqEmi,setReqEmi]=useState<number|undefined>();const [reqTenure,setReqTenure]=useState<number|undefined>();const load=useCallback((e?:number,t?:number)=>{if(id){setBusy(true);managerPlanCandidates(id,e,t).then(setCandidates).catch(()=>setCandidates([])).finally(()=>setBusy(false));}},[id]);useEffect(()=>{load();},[load]);async function create(p:any){const el=getProposalEligibility(p);if(!auth||!id||!el.canPropose)return;setBusy(true);setSuccessMsg("");try{await apiCreateProposal(id,{planName:p.planName,emi:p.emi,tenure:p.tenure,estimatedTotalRepayment:p.estimatedTotalRepayment,estimatedStress:p.estimatedStress,estimatedRisk:p.estimatedRisk,expectedRecovery:p.expectedRecovery,policyConstraintStatus:p.policyConstraintStatus,creditManagerMessage:"Repayment alternative prepared for customer review.",createdBy:auth.userId});setC(await managerCase(id));setSuccessMsg(`${p.planName} created successfully.`);}finally{setBusy(false);}}if(loading)return <Section><p className="text-sm text-muted-foreground">Loading customer case...</p></Section>;if(error||!c)return <Section><p className="text-destructive font-semibold">Error: {error||"Customer case not found."}</p></Section>;return <><PageHeader title="Repayment Options" subtitle="Alternatives generated from the customer's current Digital Twin and backend analysis."/><Section title="Explore Restructuring Scenarios" className="mb-5"><div className="grid gap-3 sm:grid-cols-3 items-end"><div><label className="text-xs font-bold">Solve by Target Monthly EMI (₹)<input type="number" placeholder="e.g. 15000" value={reqEmi||""} onChange={e=>setReqEmi(Number(e.target.value)||undefined)} className="mt-1 h-9 w-full rounded border px-3 text-sm"/></label></div><div><label className="text-xs font-bold">Evaluate by Target Tenure (Months)<input type="number" placeholder="e.g. 30" value={reqTenure||""} onChange={e=>setReqTenure(Number(e.target.value)||undefined)} className="mt-1 h-9 w-full rounded border px-3 text-sm"/></label></div><div className="flex gap-2"><Button disabled={busy||(!reqEmi&&!reqTenure)} onClick={()=>load(reqEmi,reqTenure)}>Calculate Scenario</Button><Button variant="outline" disabled={busy} onClick={()=>{setReqEmi(undefined);setReqTenure(undefined);load();}}>Reset Baseline</Button></div></div></Section>{successMsg&&<div className="mb-5 rounded-md bg-green-50 p-3 text-sm font-bold text-green-800 border border-green-200">{successMsg}</div>}<div className="section-grid">{candidates.length===0?<Section><p>No repayment alternatives available.</p></Section>:candidates.map(p=>{const el=getProposalEligibility(p);return <div key={p.planName} className="space-y-2"><div className="flex items-center justify-between"><span className={`rounded px-2 py-0.5 text-[11px] font-bold ${p.proposalType==="MATHEMATICAL_BASELINE"?"bg-blue-100 text-blue-800":p.proposalType==="USER_REQUESTED_SCENARIO"?"bg-purple-100 text-purple-800":"bg-amber-100 text-amber-800"}`}>{p.proposalType==="MATHEMATICAL_BASELINE"?"Theoretical Baseline":p.proposalType==="USER_REQUESTED_SCENARIO"?"Requested Scenario":"Awaiting Scenario Input"}</span></div>{p.emi>0?<ProposalCard proposal={{version:0,emi:p.emi,tenure:p.tenure,total:p.estimatedTotalRepayment,stress:p.estimatedStress,risk:p.estimatedRisk,recovery:p.expectedRecovery,policy:formatPolicyLabel(p.policyConstraintStatus)}} actions={el.canPropose?<Button disabled={busy} onClick={()=>create(p)}>{busy?"Creating...":`Create ${p.planName}`}</Button>:<div className="rounded border border-amber-300 bg-amber-50 p-2 text-xs font-semibold text-amber-900">Proposal Ineligible: {el.reason}</div>}/>:<Section title={p.planName}><p className="text-sm text-muted-foreground">{formatPolicyLabel(p.policyConstraintStatus)}</p><div className="mt-2 rounded border border-blue-200 bg-blue-50 p-2.5 text-xs font-semibold text-blue-900"><b>Awaiting Input:</b> {el.reason}</div></Section>}{p.mathematicalStatus&&p.emi>0&&<div className="rounded border bg-muted/40 p-3 text-xs space-y-1"><div className="flex justify-between"><span className="text-muted-foreground">Calculation Status:</span><b className="font-semibold">{p.mathematicalStatus==="VALID_AMORTIZING"?"Standard Amortizing Schedule":p.mathematicalStatus==="SOLVED_TARGET_EMI"?"Solved Target Schedule":p.mathematicalStatus}</b></div><div className="flex justify-between"><span className="text-muted-foreground">Affordability:</span><b className={p.affordabilityStatus==="NEGATIVE_CASHFLOW"?"text-destructive":p.affordabilityStatus==="AFFORDABLE_POSITIVE_CASHFLOW"?"text-emerald-700":"text-amber-800"}>{p.affordabilityStatus==="AFFORDABLE_POSITIVE_CASHFLOW"?"Affordable (Positive Cash Flow)":p.affordabilityStatus==="NEGATIVE_CASHFLOW"?"Negative Cash Flow":p.affordabilityStatus}</b></div><div className="flex justify-between"><span className="text-muted-foreground">Policy Status:</span><b>{formatPolicyLabel(p.policyConstraintStatus)}</b></div>{p.monthlyCashFlowRelief>0&&<div className="flex justify-between"><span className="text-muted-foreground">Monthly Relief:</span><b className="text-emerald-700">+{money(p.monthlyCashFlowRelief)}/mo</b></div>}{p.finalPayment>0&&<div className="flex justify-between"><span className="text-muted-foreground">Final Installment:</span><b>{money(p.finalPayment)}</b></div>}{p.totalRepaymentDifference!==0&&<div className="flex justify-between"><span className="text-muted-foreground">Diff vs Baseline:</span><b>{p.totalRepaymentDifference>0?"+":""}{money(p.totalRepaymentDifference)}</b></div>}</div>}</div>;})}</div></>;}
function Review({requestId}:{requestId?:string}){
  const {id,c,setC,loading,error}=useCase(requestId);
  const auth=getAuth();
  const latest=c?.proposals?.[0];
  const [busy,setBusy]=useState(false);
  const [confirmFinalize, setConfirmFinalize] = useState(false);
  const [finalizing, setFinalizing] = useState(false);
  const [finalizeNotes, setFinalizeNotes] = useState("");
  const [finalizeError, setFinalizeError] = useState<string|null>(null);

  if(loading)return <Section><p className="text-sm text-muted-foreground">Loading...</p></Section>;
  if(error||!c)return <Section><p className="text-destructive font-semibold">Error: {error||"Customer case not found."}</p></Section>;
  if(!latest)return <Section><p>Create a repayment proposal before review.</p></Section>;
  const p={version:latest.version,emi:latest.emi,tenure:latest.tenure,total:latest.estimatedTotalRepayment,stress:latest.estimatedStress,risk:latest.estimatedRisk,recovery:latest.expectedRecovery,policy:latest.policyConstraintStatus};

  const reqStatus = c.request?.status;
  const propStatus = latest?.status;

  const isCompleted = reqStatus === "COMPLETED";
  const isAccepted = !isCompleted && (
    reqStatus === "PENDING_FINAL_PROCESSING" ||
    reqStatus === "CUSTOMER_ACCEPTED" ||
    (propStatus === "ACCEPTED" && reqStatus !== "COMPLETED")
  );
  const isDeclined = reqStatus === "PROPOSAL_DECLINED" || propStatus === "DECLINED";

  const canApproveOrDecline = !isAccepted && !isCompleted && !isDeclined &&
    (reqStatus === "PROPOSAL_DRAFT" || reqStatus === "UNDER_REVIEW" || reqStatus === "SUBMITTED" || reqStatus === "MODIFICATION_REQUESTED" || propStatus === "DRAFT");

  async function approve(){
    if(!auth || busy) return;
    setBusy(true);
    try {
      await apiApprove(id,p.version,auth.userId);
      setC(await managerCase(id));
    } finally {
      setBusy(false);
    }
  }

  async function handleFinalizeRestructuring(){
    if(!auth)return;
    setFinalizing(true);
    setFinalizeError(null);
    try {
      await apiFinalizeRestructuring(id, auth.userId, finalizeNotes);
      const updatedCase = await managerCase(id);
      setC(updatedCase);
      setConfirmFinalize(false);
    } catch(err: any) {
      setFinalizeError(err?.message || "Failed to execute final restructuring. Please check server logs.");
    } finally {
      setFinalizing(false);
    }
  }

  return <>
    <PageHeader title="Review & Approve Repayment Proposal" subtitle="Human decision checkpoint before customer review." action={<StatusBadge status={c.request.status}/>}/>
    <div className="grid gap-5 lg:grid-cols-2">
      <Section title="Customer & Financial State">
        <p className="text-sm"><b>{c.customer?.name}</b> · {c.request.customerId}</p>
        <p className="mt-3 text-sm">Income: {money(c.twin?.income||0)}</p>
        <p className="text-sm">Available balance: {money(c.twin?.financialMetrics?.availableBalance||0)}</p>
        <p className="text-sm">Stress: {c.twin?.financialMetrics?.financialStress}</p>
        <p className="text-sm">Risk: {c.twin?.financialMetrics?.repaymentRisk}</p>
      </Section>
      <ProposalCard proposal={p}/>
    </div>
    {isCompleted ? (
      <div className="mt-5 rounded-lg border border-emerald-500/30 bg-emerald-500/10 p-5 space-y-2">
        <div className="flex items-center gap-2">
          <CheckCircle2 className="size-5 text-emerald-600 shrink-0" />
          <h3 className="font-extrabold text-emerald-900 dark:text-emerald-300 text-sm">
            Loan Restructuring Finalized & Completed
          </h3>
          <StatusBadge label="Completed" />
        </div>
        <p className="text-xs text-emerald-800/90 dark:text-emerald-400">
          Final bank processing has concluded. Contractual loan terms have been successfully updated to EMI {money(p.emi)}/mo for {p.tenure} months.
        </p>
      </div>
    ) : isAccepted ? (
      <div className="mt-5 rounded-lg border border-emerald-500/30 bg-emerald-500/10 p-5 space-y-4">
        <div className="flex items-start gap-3">
          <CheckCircle2 className="size-6 text-emerald-600 dark:text-emerald-400 shrink-0 mt-0.5" />
          <div className="space-y-1">
            <div className="flex items-center gap-2 flex-wrap">
              <h3 className="font-extrabold text-emerald-900 dark:text-emerald-300 text-sm">
                Customer Acceptance Recorded
              </h3>
              <StatusBadge label="Pending Final Bank Processing" />
            </div>
            <p className="text-xs text-emerald-800/90 dark:text-emerald-400">
              Proposal V{p.version} was accepted by {c.customer?.name || "the customer"}. The negotiation request is currently pending final bank processing.
            </p>
            <p className="text-xs font-semibold text-emerald-700/90 dark:text-emerald-500">
              Customer acceptance is recorded in audit history. The actual contractual loan account has not yet been modified. To execute loan restructuring and update the core banking record, click below.
            </p>
          </div>
        </div>

        {finalizeError && (
          <div className="rounded-md border border-destructive/40 bg-destructive/10 p-3 text-xs font-medium text-destructive">
            {finalizeError}
          </div>
        )}

        <div className="pt-2 flex items-center gap-3 border-t border-emerald-500/20">
          <Button
            disabled={busy || finalizing}
            className="bg-emerald-700 hover:bg-emerald-800 text-white font-bold"
            onClick={() => { setFinalizeError(null); setConfirmFinalize(true); }}
          >
            {finalizing ? "Processing..." : "Execute Final Bank Processing"}
          </Button>
        </div>
      </div>
    ) : isDeclined ? (
      <div className="mt-5 rounded-lg border border-destructive/20 bg-destructive/10 p-4 text-sm text-destructive font-semibold">
        This repayment request has been declined. No further review actions are available.
      </div>
    ) : canApproveOrDecline ? (
      <div className="mt-5 flex gap-2">
        <Button disabled={busy} onClick={approve}>Approve & Send to Customer</Button>
        <Button variant="destructive" disabled={busy} onClick={async()=>{
          if(auth){
            setBusy(true);
            try {
              await managerRespond(id,{action:"PROPOSAL_DECLINED",message:"The repayment request was not approved after review."},auth.userId);
              setC(await managerCase(id));
            } finally {
              setBusy(false);
            }
          }
        }}>Decline Request</Button>
      </div>
    ) : (reqStatus === "PROPOSAL_APPROVED" || reqStatus === "CUSTOMER_REVIEW") ? (
      <div className="mt-5 rounded-lg border border-blue-500/30 bg-blue-500/10 p-4 text-xs text-blue-900 dark:text-blue-300 flex items-center gap-2">
        <span>Proposal V{p.version} has been approved and sent to customer. Awaiting customer review.</span>
      </div>
    ) : null}

    <Dialog open={confirmFinalize} onOpenChange={setConfirmFinalize}>
      <DialogContent className="max-w-md">
        <DialogHeader>
          <DialogTitle>Confirm Final Loan Restructuring</DialogTitle>
        </DialogHeader>
        <div className="space-y-4 text-sm">
          <p className="text-xs text-muted-foreground">
            Please verify the contractual loan modification before applying it to the core banking ledger for <b>{c.customer?.name}</b> ({c.request?.customerId}).
          </p>

          <div className="grid grid-cols-2 gap-3 rounded-lg border bg-muted/40 p-3 text-xs">
            <div className="space-y-1">
              <span className="font-semibold text-muted-foreground uppercase text-[10px]">Current Contractual</span>
              <div>EMI: <b className="text-foreground">{money(c.twin?.loan?.emi || 0)}</b></div>
              <div>Tenure: <b className="text-foreground">{c.twin?.loan?.remainingTenure || 0} mos</b></div>
              <div>Principal: <b className="text-foreground">{money(c.twin?.loan?.outstanding || 0)}</b></div>
            </div>
            <div className="space-y-1 border-l pl-3">
              <span className="font-semibold text-emerald-700 dark:text-emerald-400 uppercase text-[10px]">Restructured (V{p.version})</span>
              <div>EMI: <b className="text-emerald-600 dark:text-emerald-400">{money(p.emi)}</b></div>
              <div>Tenure: <b className="text-emerald-600 dark:text-emerald-400">{p.tenure} mos</b></div>
              <div>Total: <b className="text-emerald-600 dark:text-emerald-400">{money(p.total)}</b></div>
            </div>
          </div>

          <label className="block text-xs font-semibold">
            Processing Notes (Optional)
            <textarea
              value={finalizeNotes}
              onChange={(e) => setFinalizeNotes(e.target.value)}
              placeholder="e.g. Approved by Credit Committee. Restructuring terms applied."
              className="mt-1 h-20 w-full rounded-md border bg-card p-2 text-xs"
            />
          </label>

          <div className="rounded-md border border-amber-500/40 bg-amber-500/10 p-2.5 text-xs text-amber-800 dark:text-amber-300">
            <b>Notice:</b> This action directly modifies contractual loan records and transitions request {id} to terminal status <b>COMPLETED</b>.
          </div>

          <div className="flex justify-end gap-2 pt-2">
            <Button variant="outline" disabled={finalizing} onClick={() => setConfirmFinalize(false)}>
              Cancel
            </Button>
            <Button
              disabled={finalizing}
              className="bg-emerald-700 hover:bg-emerald-800 text-white font-bold"
              onClick={handleFinalizeRestructuring}
            >
              {finalizing ? "Finalizing..." : "Confirm & Execute Restructuring"}
            </Button>
          </div>
        </div>
      </DialogContent>
    </Dialog>
  </>;
}
function Conversation({requestId}:{requestId?:string}){const {c,setC,id,loading,error}=useCase(requestId);const auth=getAuth();if(loading)return <Section><p className="text-sm text-muted-foreground">Loading...</p></Section>;if(error||!c)return <Section><p className="text-destructive font-semibold">Error: {error||"Customer case not found."}</p></Section>;const msgs=(c.messages||[]).map((m:any)=>({id:m.id,sender:m.senderRole==="CUSTOMER"?"customer":"manager",text:m.message,time:new Date(m.createdAt).toLocaleString()}));return <><PageHeader title="Repayment Discussion" subtitle={`Request ${id}`} action={<StatusBadge status={c.request.status}/>}/><div className="grid gap-5 lg:grid-cols-[1.3fr_.7fr]"><Section title="Conversation"><ConversationThread messages={msgs} role="manager" onSend={async v=>{if(auth){await import("../../lib/api").then(m=>m.sendMessage(id,{senderId:auth.userId,senderRole:"CREDIT_MANAGER",message:v}));setC(await managerCase(id));}}}/></Section><Section title="Proposal History"><ProposalVersionHistory items={(c.proposals||[]).map((p:any)=>({version:p.version,emi:p.emi,tenure:p.tenure,total:p.estimatedTotalRepayment,stress:p.estimatedStress,risk:p.estimatedRisk,recovery:p.expectedRecovery,policy:p.policyConstraintStatus}))}/></Section></div></>;}
function History({requestId}:{requestId?:string}){
  const params = useParams() as {id?: string};
  const targetId = requestId || params.id;
  if (targetId) {
    return <RequestAuditHistory id={targetId} />;
  }
  return <GlobalAuditHistory />;
}

function getNegotiationTimelineStep(status?: string): number {
  switch (status) {
    case "COMPLETED": return 6;
    case "PENDING_FINAL_PROCESSING":
    case "CUSTOMER_ACCEPTED": return 5;
    case "PROPOSAL_APPROVED":
    case "CUSTOMER_REVIEW": return 4;
    case "PROPOSAL_DRAFT": return 3;
    case "UNDER_REVIEW":
    case "ANALYSIS_IN_PROGRESS": return 1;
    case "SUBMITTED": return 0;
    case "PROPOSAL_DECLINED": return 4;
    default: return 2;
  }
}

function RequestAuditHistory({id}:{id:string}){
  const {c,loading,error}=useCase(id);
  if(loading)return <Section><p className="text-sm text-muted-foreground">Loading audit trail...</p></Section>;
  if(error||!c)return <Section><p className="text-destructive font-semibold">Error: {error||"Customer case not found."}</p></Section>;
  const auditList = c.audit || [];
  const latestAudit = auditList.length > 0 ? auditList[auditList.length - 1] : undefined;
  const currentTimestamp = latestAudit?.createdAt || c.request?.updatedAt || c.request?.createdAt;
  const currentStep = getNegotiationTimelineStep(c.request?.status);

  return (
    <>
      <PageHeader title="Negotiation Audit History" subtitle={`Audit trail for ${id}`}/>
      <Section title={`Audit Events (${auditList.length})`}>
        {auditList.length === 0 ? (
          <p className="text-sm text-muted-foreground">No audit events recorded for this request yet.</p>
        ) : (
          auditList.map((a:any)=>(
            <div key={a.id} className="border-b py-3 text-sm last:border-b-0">
              <div className="flex items-center justify-between">
                <span className="font-semibold text-slate-900">{a.toStatus}</span>
                <span className="text-xs text-muted-foreground">{new Date(a.createdAt).toLocaleString()}</span>
              </div>
              <p className="mt-1 text-slate-600">{a.message || "Status transition"}</p>
            </div>
          ))
        )}
      </Section>
      <Section title="Status Timeline" className="mt-5">
        <NegotiationTimeline current={currentStep} declined={c.request?.status==="PROPOSAL_DECLINED"} timestamp={currentTimestamp}/>
      </Section>
    </>
  );
}

function GlobalAuditHistory(){
  const [items,setItems]=useState<any[]>([]);
  const [loading,setLoading]=useState<boolean>(true);
  const [error,setError]=useState<string|null>(null);

  useEffect(()=>{
    setLoading(true);
    setError(null);
    managerNegotiations()
      .then(data=>{
        setItems(data||[]);
        setLoading(false);
      })
      .catch(err=>{
        setError(err?.message||"Failed to load negotiation requests.");
        setLoading(false);
      });
  },[]);

  return (
    <>
      <PageHeader
        title="Negotiation Audit History"
        subtitle="Select a negotiation request to view its audit trail."
      />
      <Section>
        {loading ? (
          <p className="text-sm text-muted-foreground">Loading negotiation requests...</p>
        ) : error ? (
          <p className="text-destructive font-semibold">Error: {error}</p>
        ) : items.length === 0 ? (
          <p className="text-sm text-muted-foreground">No negotiation requests found.</p>
        ) : (
          <div className="space-y-2">
            {items.map(r=>(
              <Link
                key={r.requestId}
                to={`/credit-manager/requests/${r.requestId}/history`}
                className="grid gap-3 rounded-md border p-4 text-sm lg:grid-cols-[.8fr_1.2fr_1fr_1fr_1fr_auto] lg:items-center hover:border-primary transition"
              >
                <div><b>{r.requestId}</b></div>
                <div><b>{r.customerId}</b><p className="text-xs text-muted-foreground">{r.loanAccount}</p></div>
                <span>{r.reason}</span>
                <span>{r.requestedSupport}</span>
                <StatusBadge status={r.status as Status}/>
                <ArrowRight className="size-4"/>
              </Link>
            ))}
          </div>
        )}
      </Section>
    </>
  );
}
