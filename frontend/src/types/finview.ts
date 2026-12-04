export type FinviewRoleKey =
  | 'ADMIN'
  | 'FRAUD_ANALYST'
  | 'TREASURY_OFFICER'
  | 'FINANCIAL_ANALYST'
  | 'PAYMENT_FX_OFFICER'
  | 'MANAGER'
  | 'AUDITOR'
  | 'CUSTOMER';

export const FINVIEW_ROLES: { key: FinviewRoleKey; label: string; description: string }[] = [
  { key: 'ADMIN', label: 'Admin', description: 'System governance & non-confidential platform analytics' },
  { key: 'FRAUD_ANALYST', label: 'Fraud Analyst', description: 'Intent Security fraud risk & interventions' },
  { key: 'TREASURY_OFFICER', label: 'Treasury Officer', description: 'Liquidity Optimization & HiGHS solver control' },
  { key: 'FINANCIAL_ANALYST', label: 'Financial Analyst', description: 'Financial Digital Twin & credit modeling' },
  { key: 'PAYMENT_FX_OFFICER', label: 'Payment / FX Officer', description: 'Cross-Border Payment optimization & FX routing' },
  { key: 'MANAGER', label: 'Manager', description: 'Executive supervisory access across bank intelligence' },
  { key: 'AUDITOR', label: 'Auditor', description: 'Read-only compliance & audit log oversight' },
  { key: 'CUSTOMER', label: 'Customer', description: 'Personal Financial Digital Twin & repayment workspace' },
];

export interface BankRecord {
  id: string;
  name: string;
  code: string;
  country?: string;
  baseCurrency?: string;
  status?: string;
}

export interface FinviewSession {
  token: string;
  userId: string;
  email: string;
  displayName: string;
  role: FinviewRoleKey;
  roleLabel: string;
  bankId: string;
  bankName: string;
  linkedCustomerId?: string | null;
}

export interface ExplainabilityFactor {
  factor: string;
  value: string;
}

export interface RecommendationItem {
  recommendationKey: string;
  bankId: string;
  module: string;
  severity: 'HIGH' | 'MEDIUM' | 'LOW';
  title: string;
  summary: string;
  recommendedAction: string;
  explainabilityFactors: ExplainabilityFactor[];
  status: string;
  reviewerEmail?: string;
  reviewerNotes?: string;
  modifiedParameters?: Record<string, unknown>;
  updatedAt?: string;
}

export interface ApprovalRecord {
  id: string;
  bankId: string;
  module: string;
  recommendationKey: string;
  decision: string;
  reviewerEmail: string;
  reviewerRole: string;
  notes?: string;
  modifiedParameters?: Record<string, unknown>;
  decidedAt: string;
}

export interface AlertRecord {
  id: string;
  bankId: string;
  module: string;
  severity: string;
  title: string;
  message: string;
  acknowledged: boolean;
  acknowledgedBy?: string;
  createdAt: string;
}

export interface AuditLogRecord {
  id: string;
  bankId: string;
  actorEmail: string;
  actorRole: string;
  action: string;
  module: string;
  targetId?: string;
  summary: string;
  details?: Record<string, unknown>;
  timestamp: string;
}

