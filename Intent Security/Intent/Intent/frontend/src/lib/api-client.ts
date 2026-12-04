/**
 * API Client for Intent Security Backend Service
 * Base URL: http://localhost:8080/api/v1/intent
 */

const API_BASE_URL = import.meta.env['VITE_API_URL'] || 'http://localhost:8080/api/v1/intent';

export interface EvaluateIntentRequest {
  transactionId: string;
  customerId: string;
  beneficiaryId: string;
  amount: number;
  currency?: string;
  availableBalance?: number;
  timestamp?: string;
  behaviour?: {
    confirmationTimeSeconds?: number;
    correctionCount?: number;
    sessionDurationSeconds?: number;
  };
  context?: {
    authorityImpersonation?: boolean;
    safeAccount?: boolean;
    urgency?: boolean;
    externalInstruction?: boolean;
    investmentPromise?: boolean;
    remoteAccessTool?: boolean;
    unusualHour?: boolean;
    newDevice?: boolean;
    pressureTactics?: boolean;
    [key: string]: boolean | undefined;
  };
}

export async function evaluateIntent(payload: any) {
  // Support both flattened and legacy nested formats seamlessly
  const formattedPayload: EvaluateIntentRequest = {
    transactionId: payload.transactionId,
    customerId: payload.customerId,
    beneficiaryId: payload.beneficiaryId || payload.transaction?.beneficiaryId,
    amount: payload.amount !== undefined ? Number(payload.amount) : Number(payload.transaction?.amount),
    currency: payload.currency || payload.transaction?.currency || 'GBP',
    availableBalance: payload.availableBalance ?? payload.transaction?.availableBalance ?? 25000,
    timestamp: payload.timestamp || new Date().toISOString(),
    behaviour: payload.behaviour,
    context: payload.context,
  };

  const res = await fetch(`${API_BASE_URL}/evaluate`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(formattedPayload),
  });

  if (!res.ok) {
    const errorData = await res.json().catch(() => ({}));
    const message =
      errorData.detail ||
      errorData.errors?.map((e: any) => `${e.field}: ${e.message}`).join(', ') ||
      errorData.message ||
      'Failed to evaluate intent';
    throw new Error(message);
  }
  return res.json();
}

export async function submitInterventionResponse(
  assessmentId: string,
  payload: {
    interventionCode: string;
    answer: string;
  }
) {
  const res = await fetch(`${API_BASE_URL}/${assessmentId}/response`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  });
  if (!res.ok) {
    const errorData = await res.json().catch(() => ({}));
    throw new Error(errorData.detail || errorData.message || 'Failed to submit response');
  }
  return res.json();
}

export async function fetchAssessmentById(assessmentId: string) {
  const res = await fetch(`${API_BASE_URL}/${assessmentId}`);
  if (!res.ok) {
    throw new Error(`Assessment not found (${res.status})`);
  }
  return res.json();
}

export async function fetchAssessmentsList(filters?: {
  riskLevel?: string;
  recommendation?: string;
  status?: string;
  customerId?: string;
}) {
  const queryParams = new URLSearchParams(filters as Record<string, string>).toString();
  const url = `${API_BASE_URL}${queryParams ? `?${queryParams}` : ''}`;
  const res = await fetch(url);
  if (!res.ok) {
    throw new Error('Failed to fetch assessments');
  }
  return res.json();
}

export async function submitOutcome(assessmentId: string, outcome: string, notes?: string) {
  const res = await fetch(`${API_BASE_URL}/${assessmentId}/outcome`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      outcomeLabel: outcome,
      notes: notes || 'Recorded from Intent Security Operations Console',
      source: 'FRAUD_ANALYST',
    }),
  });
  if (!res.ok) {
    const errorData = await res.json().catch(() => ({}));
    throw new Error(errorData.detail || errorData.message || 'Failed to submit outcome');
  }
  return res.json();
}

export async function fetchRoleExplanation(assessmentId: string, role = 'ANALYST') {
  const res = await fetch(`${API_BASE_URL}/${assessmentId}/explanation?role=${role}`);
  if (!res.ok) {
    throw new Error('Failed to fetch explanation');
  }
  return res.json();
}

export async function extractContextFromText(text: string) {
  const res = await fetch(`${API_BASE_URL}/extract-context`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ text }),
  });
  if (!res.ok) {
    throw new Error('Failed to extract context');
  }
  return res.json();
}
