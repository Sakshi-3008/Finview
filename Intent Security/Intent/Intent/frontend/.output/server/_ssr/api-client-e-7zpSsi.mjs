//#region node_modules/.nitro/vite/services/ssr/assets/api-client-e-7zpSsi.js
var riskLevel = (score) => score >= 70 ? "high" : score >= 35 ? "medium" : "low";
var riskLabel = (score) => score >= 70 ? "High Risk" : score >= 35 ? "Needs Verification" : "Low Risk";
var formatAmount = (value) => new Intl.NumberFormat("en-GB", {
	style: "currency",
	currency: "GBP",
	maximumFractionDigits: 0
}).format(value);
var assessments = [
	{
		id: "TXN-884213",
		customer: "Margaret Ellis",
		customerRef: "Personal · 12 yrs tenure",
		amount: 24500,
		beneficiary: "N. Whitcombe",
		beneficiaryRef: "Sort 20-45-11 · Acc ••4471",
		time: "21 Sep 2026, 14:32",
		channel: "Mobile app",
		initialScore: 78,
		updatedScore: 91,
		status: "On hold",
		recommendation: "Hold",
		rationale: "Payment pattern and customer response are consistent with an authorised push payment scam involving a third party directing the transfer.",
		outcome: "Payment stopped",
		evidence: {
			transaction: [{
				label: "Amount significantly above customer baseline",
				detail: "14x the 90-day average payment",
				weight: "high"
			}, {
				label: "High balance transfer ratio",
				detail: "82% of available balance",
				weight: "high"
			}],
			behaviour: [{
				label: "Unusual session length",
				detail: "Payment entered over 22 minutes with repeated edits",
				weight: "medium"
			}, {
				label: "Payment made outside typical hours",
				detail: "First weekday afternoon transfer in 9 months",
				weight: "low"
			}],
			beneficiary: [{
				label: "First-time beneficiary",
				detail: "Added 6 minutes before the payment",
				weight: "high"
			}, {
				label: "Unusual beneficiary activity",
				detail: "Account received 11 new-payer credits this week",
				weight: "high"
			}],
			context: [{
				label: "Active call during payment",
				detail: "Device signalled a concurrent voice call",
				weight: "medium"
			}, {
				label: "No prior contact with the bank",
				detail: "No advice or support request logged",
				weight: "low"
			}]
		},
		intervention: {
			question: "Has anyone, including someone claiming to be from your bank or the police, asked you to move this money today?",
			response: "\"A bank safety officer called and said my account was compromised, so he's helping me move it to a safe account.\"",
			interpretation: "Customer describes a safe-account instruction from an unverified third party — a recognised APP fraud pattern. Risk raised from 78 to 91."
		}
	},
	{
		id: "TXN-884190",
		customer: "Daniel Okafor",
		customerRef: "Business · Okafor Joinery Ltd",
		amount: 8200,
		beneficiary: "Northgate Timber",
		beneficiaryRef: "Sort 30-12-08 · Acc ••9012",
		time: "21 Sep 2026, 13:58",
		channel: "Online banking",
		initialScore: 46,
		updatedScore: 18,
		status: "Proceeded",
		recommendation: "Proceed",
		rationale: "Customer confirmed an existing supplier relationship and invoice reference; the amount fits the trading pattern.",
		outcome: "Payment released",
		evidence: {
			transaction: [{
				label: "Amount above customer baseline",
				detail: "2.1x the 90-day average supplier payment",
				weight: "medium"
			}],
			behaviour: [{
				label: "Normal session behaviour",
				detail: "Typical device, location and pacing",
				weight: "low"
			}],
			beneficiary: [{
				label: "First-time beneficiary",
				detail: "New supplier account added 2 days ago",
				weight: "medium"
			}],
			context: [{
				label: "Consistent with trading cycle",
				detail: "Matches monthly materials ordering",
				weight: "low"
			}]
		},
		intervention: {
			question: "Can you tell us what this payment is for and how you received the account details?",
			response: "\"Timber order 4412 — details came on headed invoice and I rang the supplier to confirm them.\"",
			interpretation: "Independent verification of account details reported. Risk reduced from 46 to 18."
		}
	},
	{
		id: "TXN-884176",
		customer: "Priya Raman",
		customerRef: "Personal · 4 yrs tenure",
		amount: 1150,
		beneficiary: "R. Raman",
		beneficiaryRef: "Sort 60-02-19 · Acc ••3388",
		time: "21 Sep 2026, 13:20",
		channel: "Mobile app",
		initialScore: 12,
		status: "Proceeded",
		recommendation: "Proceed",
		rationale: "Established beneficiary, routine amount and familiar device. No intervention required.",
		outcome: "Payment released",
		evidence: {
			transaction: [{
				label: "Amount within baseline",
				detail: "Comparable to 14 prior payments",
				weight: "low"
			}],
			behaviour: [{
				label: "Known device and location",
				detail: "Primary handset, home network",
				weight: "low"
			}],
			beneficiary: [{
				label: "Established beneficiary",
				detail: "Paid regularly for 3 years",
				weight: "low"
			}],
			context: [{
				label: "Recurring monthly pattern",
				detail: "Same date each month",
				weight: "low"
			}]
		}
	},
	{
		id: "TXN-884142",
		customer: "Alan Prescott",
		customerRef: "Personal · 21 yrs tenure",
		amount: 15750,
		beneficiary: "Crestline Capital",
		beneficiaryRef: "Sort 04-00-75 · Acc ••7710",
		time: "21 Sep 2026, 12:47",
		channel: "Online banking",
		initialScore: 63,
		status: "Awaiting verification",
		recommendation: "Verify",
		rationale: "Investment-style beneficiary with a first-time payment above baseline. A targeted question should resolve the uncertainty.",
		evidence: {
			transaction: [{
				label: "Amount significantly above customer baseline",
				detail: "9x the 90-day average",
				weight: "high"
			}, {
				label: "High balance transfer ratio",
				detail: "61% of available balance",
				weight: "medium"
			}],
			behaviour: [{
				label: "New payee added same session",
				detail: "Beneficiary created 3 minutes prior",
				weight: "medium"
			}],
			beneficiary: [{
				label: "Unusual beneficiary activity",
				detail: "Recently opened account, rising inbound volume",
				weight: "medium"
			}],
			context: [{
				label: "Reference mentions investment",
				detail: "Free-text reference: 'bond allocation'",
				weight: "medium"
			}]
		}
	},
	{
		id: "TXN-884098",
		customer: "Sofia Lindqvist",
		customerRef: "Business · Lindqvist Design",
		amount: 4300,
		beneficiary: "M. Ferris",
		beneficiaryRef: "Sort 23-05-80 · Acc ••2265",
		time: "21 Sep 2026, 11:15",
		channel: "Mobile app",
		initialScore: 55,
		updatedScore: 58,
		status: "Human review",
		recommendation: "Human Review",
		rationale: "Customer response was inconclusive; a fraud analyst should contact the customer directly.",
		outcome: "Cleared after review",
		evidence: {
			transaction: [{
				label: "Amount above customer baseline",
				detail: "3.4x the 90-day average",
				weight: "medium"
			}],
			behaviour: [{
				label: "Payment retried after failure",
				detail: "Two earlier attempts declined",
				weight: "medium"
			}],
			beneficiary: [{
				label: "First-time beneficiary",
				detail: "Individual, not a registered supplier",
				weight: "medium"
			}],
			context: [{
				label: "Reference left blank",
				detail: "No payment purpose provided",
				weight: "low"
			}]
		},
		intervention: {
			question: "Who is this payment going to, and how do you know them?",
			response: "\"A contractor — I'd rather not go into detail.\"",
			interpretation: "Response neither confirms nor resolves the concern. Risk broadly unchanged, 55 to 58."
		}
	}
];
var getAssessment = (id) => assessments.find((a) => a.id === id);
function mapBackendAssessmentToFrontend(raw) {
	const initialScore = raw.initialRisk ?? raw.intentRiskScore ?? 0;
	const updatedScore = raw.updatedRisk ?? void 0;
	const score = updatedScore ?? initialScore;
	let status = "Proceeded";
	if (raw.recommendation === "HOLD") status = "On hold";
	else if (raw.recommendation === "VERIFY" || raw.assessmentStatus === "NEEDS_VERIFICATION") status = "Awaiting verification";
	else if (raw.recommendation === "HUMAN_REVIEW") status = "Human review";
	let recommendation = "Proceed";
	if (raw.recommendation === "HOLD") recommendation = "Hold";
	else if (raw.recommendation === "VERIFY") recommendation = "Verify";
	else if (raw.recommendation === "HUMAN_REVIEW") recommendation = "Human Review";
	let outcome = void 0;
	if (raw.outcome) {
		const label = (raw.outcome.outcomeLabel || raw.outcomeLabel || "").toUpperCase();
		if (label.includes("SCAM") || label.includes("FRAUD")) outcome = "Confirmed fraud";
		else if (label.includes("BLOCK") || label.includes("STOP")) outcome = "Payment stopped";
		else if (label.includes("LEGITIMATE") || label.includes("RELEASE")) outcome = "Payment released";
		else outcome = "Cleared after review";
	}
	const reasons = raw.reasons || [];
	const categorizeEvidence = (groupNames) => {
		return reasons.filter((r) => groupNames.includes((r.group || "").toUpperCase())).map((r) => ({
			label: r.code ? r.code.replace(/_/g, " ") : "Risk Indicator",
			detail: r.message || "",
			weight: score >= 70 ? "high" : score >= 35 ? "medium" : "low"
		}));
	};
	const transactionEvidence = categorizeEvidence(["TRANSACTION", "SENDER"]);
	const behaviourEvidence = categorizeEvidence(["BEHAVIOUR", "BEHAVIOR"]);
	const beneficiaryEvidence = categorizeEvidence([
		"BENEFICIARY",
		"RELATIONSHIP",
		"NETWORK"
	]);
	const contextEvidence = categorizeEvidence(["CONTEXT"]);
	if (transactionEvidence.length === 0) transactionEvidence.push({
		label: "Amount baseline check",
		detail: `Payment evaluated against personalized customer distribution`,
		weight: score >= 60 ? "high" : "low"
	});
	let intervention = void 0;
	if (raw.intervention && (raw.intervention.required || raw.intervention.question)) {
		const isAnswered = !!raw.interventionResponse?.answer;
		intervention = {
			code: raw.intervention.code,
			question: raw.intervention.question || "Please verify payment circumstances.",
			response: isAnswered ? `Customer response: "${raw.interventionResponse.answer}"` : "Awaiting customer response...",
			interpretation: raw.riskChangeReasons?.[0] || (isAnswered ? `Sequential update: score adjusted to ${score}` : "Targeted question to rule out social engineering or coercion.")
		};
	}
	return {
		id: raw.assessmentId || raw.transactionId || raw.id,
		customer: raw.customerId || "Bank Customer",
		customerRef: raw.derivedFeatures?.accountAgeDays ? `${raw.derivedFeatures.accountAgeDays} days tenure` : "Verified Account",
		amount: raw.amount ?? raw.derivedFeatures?.amount ?? 15e3,
		beneficiary: raw.beneficiaryId || "Beneficiary",
		beneficiaryRef: raw.derivedFeatures?.isNewBeneficiary ? "First-time payee" : "Existing payee",
		time: raw.createdAt ? new Date(raw.createdAt).toLocaleString("en-GB", {
			dateStyle: "medium",
			timeStyle: "short"
		}) : "Recent",
		channel: "Web Banking",
		initialScore,
		updatedScore,
		status,
		recommendation,
		rationale: raw.reasons?.[0]?.message || raw.riskChangeReasons?.[0] || `Scored with intent risk level ${raw.riskLevel || "LOW"}.`,
		outcome,
		evidence: {
			transaction: transactionEvidence,
			behaviour: behaviourEvidence,
			beneficiary: beneficiaryEvidence,
			context: contextEvidence
		},
		intervention
	};
}
/**
* API Client for Intent Security Backend Service
* Base URL: http://localhost:8080/api/v1/intent
*/
var API_BASE_URL = {
	"BASE_URL": "/",
	"DEV": false,
	"MODE": "production",
	"PROD": true,
	"SSR": true,
	"TSS_DEV_SERVER": "false",
	"TSS_DEV_SSR_STYLES_BASEPATH": "/",
	"TSS_DEV_SSR_STYLES_ENABLED": "true",
	"TSS_DISABLE_CSRF_MIDDLEWARE_WARNING": "false",
	"TSS_INLINE_CSS_ENABLED": "false",
	"TSS_ROUTER_BASEPATH": "",
	"TSS_SERVER_FN_BASE": "/_serverFn/"
}["VITE_API_URL"] || "http://localhost:8080/api/v1/intent";
async function evaluateIntent(payload) {
	const formattedPayload = {
		transactionId: payload.transactionId,
		customerId: payload.customerId,
		beneficiaryId: payload.beneficiaryId || payload.transaction?.beneficiaryId,
		amount: payload.amount !== void 0 ? Number(payload.amount) : Number(payload.transaction?.amount),
		currency: payload.currency || payload.transaction?.currency || "GBP",
		availableBalance: payload.availableBalance ?? payload.transaction?.availableBalance ?? 25e3,
		timestamp: payload.timestamp || (/* @__PURE__ */ new Date()).toISOString(),
		behaviour: payload.behaviour,
		context: payload.context
	};
	const res = await fetch(`${API_BASE_URL}/evaluate`, {
		method: "POST",
		headers: { "Content-Type": "application/json" },
		body: JSON.stringify(formattedPayload)
	});
	if (!res.ok) {
		const errorData = await res.json().catch(() => ({}));
		const message = errorData.detail || errorData.errors?.map((e) => `${e.field}: ${e.message}`).join(", ") || errorData.message || "Failed to evaluate intent";
		throw new Error(message);
	}
	return res.json();
}
async function submitInterventionResponse(assessmentId, payload) {
	const res = await fetch(`${API_BASE_URL}/${assessmentId}/response`, {
		method: "POST",
		headers: { "Content-Type": "application/json" },
		body: JSON.stringify(payload)
	});
	if (!res.ok) {
		const errorData = await res.json().catch(() => ({}));
		throw new Error(errorData.detail || errorData.message || "Failed to submit response");
	}
	return res.json();
}
async function fetchAssessmentById(assessmentId) {
	const res = await fetch(`${API_BASE_URL}/${assessmentId}`);
	if (!res.ok) throw new Error(`Assessment not found (${res.status})`);
	return res.json();
}
async function fetchAssessmentsList(filters) {
	const queryParams = new URLSearchParams(filters).toString();
	const url = `${API_BASE_URL}${queryParams ? `?${queryParams}` : ""}`;
	const res = await fetch(url);
	if (!res.ok) throw new Error("Failed to fetch assessments");
	return res.json();
}
async function submitOutcome(assessmentId, outcome, notes) {
	const res = await fetch(`${API_BASE_URL}/${assessmentId}/outcome`, {
		method: "POST",
		headers: { "Content-Type": "application/json" },
		body: JSON.stringify({
			outcomeLabel: outcome,
			notes: notes || "Recorded from Intent Security Operations Console",
			source: "FRAUD_ANALYST"
		})
	});
	if (!res.ok) {
		const errorData = await res.json().catch(() => ({}));
		throw new Error(errorData.detail || errorData.message || "Failed to submit outcome");
	}
	return res.json();
}
//#endregion
export { formatAmount as a, riskLabel as c, submitOutcome as d, fetchAssessmentsList as i, riskLevel as l, evaluateIntent as n, getAssessment as o, fetchAssessmentById as r, mapBackendAssessmentToFrontend as s, assessments as t, submitInterventionResponse as u };
