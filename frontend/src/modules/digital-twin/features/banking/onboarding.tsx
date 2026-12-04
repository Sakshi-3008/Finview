import { useState, useEffect } from "react";
import { useNavigate } from "../../lib/tanstack-shim";
import { 
  CheckCircle2, ArrowRight, ArrowLeft, ShieldCheck, Plus, Trash2, 
  Landmark, WalletCards, LineChart, Sparkles, Building, User, Calendar, 
  Briefcase, MapPin, DollarSign, PieChart, Target, AlertCircle
} from "lucide-react";
import { Button } from "@/components/ui/button";
import { Section, PageHeader, FinancialHealthCard } from "../../components/banking/core";
import { money } from "./data";
import { getAuth, saveOnboarding, getCustomer } from "../../lib/api";

interface LoanInput {
  id: string;
  loanType: string;
  outstandingPrincipal: number;
  interestRate: number;
  monthlyEmi: number;
  remainingTenure: number;
}

interface GoalInput {
  id: string;
  goalType: string;
  targetAmount: number;
  targetDate: string;
  monthlyContribution: number;
}

const EMPLOYMENT_TYPES = ["Salaried", "Self-Employed", "Business Owner", "Freelancer", "Student", "Retired", "Other"];
const LOAN_TYPES = ["Home Loan", "Personal Loan", "Car Loan", "Education Loan", "Credit Card", "Other"];
const GOAL_CATEGORIES = ["House Purchase", "Vehicle Purchase", "Higher Education", "Emergency Fund", "Retirement", "Debt Repayment", "Investment Growth", "Other"];

export function CustomerOnboarding() {
  const nav = useNavigate();
  const auth = getAuth();
  const customerId = auth?.customerId || "";

  const [step, setStep] = useState(1);
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [successModal, setSuccessModal] = useState(false);

  // Step 1: Personal Profile
  const [fullName, setFullName] = useState(auth?.displayName || "");
  const [email, setEmail] = useState("");
  const [contact, setContact] = useState("");
  const [dob, setDob] = useState("1992-05-15");
  const [employmentType, setEmploymentType] = useState("Salaried");
  const [occupation, setOccupation] = useState("Software Engineer");
  const [city, setCity] = useState("Mumbai");

  // Step 2: Income
  const [primaryMonthlyIncome, setPrimaryMonthlyIncome] = useState(75000);
  const [otherMonthlyIncome, setOtherMonthlyIncome] = useState(0);
  const [incomeFrequency, setIncomeFrequency] = useState("Monthly");
  const [incomeStability, setIncomeStability] = useState("Stable");

  // Step 3: Monthly Expenses
  const [rentExpenses, setRentExpenses] = useState(15000);
  const [foodExpenses, setFoodExpenses] = useState(8000);
  const [utilitiesExpenses, setUtilitiesExpenses] = useState(3000);
  const [transportExpenses, setTransportExpenses] = useState(3000);
  const [healthcareExpenses, setHealthcareExpenses] = useState(1500);
  const [educationExpenses, setEducationExpenses] = useState(0);
  const [entertainmentExpenses, setEntertainmentExpenses] = useState(2500);
  const [otherExpenses, setOtherExpenses] = useState(1000);

  // Step 4: Loans
  const [hasExistingLoans, setHasExistingLoans] = useState(true);
  const [loansList, setLoansList] = useState<LoanInput[]>([
    {
      id: "1",
      loanType: "Personal Loan",
      outstandingPrincipal: 300000,
      interestRate: 11.5,
      monthlyEmi: 18000,
      remainingTenure: 24,
    }
  ]);

  // Step 5: Other Obligations
  const [familySupportObligation, setFamilySupportObligation] = useState(5000);
  const [insuranceObligation, setInsuranceObligation] = useState(2000);
  const [educationObligation, setEducationObligation] = useState(0);
  const [otherObligationsBreakdown, setOtherObligationsBreakdown] = useState(1000);

  // Step 6: Savings & Balance
  const [availableBalance, setAvailableBalance] = useState(45000);
  const [savings, setSavings] = useState(120000);
  const [emergencyFund, setEmergencyFund] = useState(60000);
  const [investments, setInvestments] = useState(50000);

  // Step 7: Goals
  const [goalsList, setGoalsList] = useState<GoalInput[]>([
    {
      id: "1",
      goalType: "Emergency Fund",
      targetAmount: 150000,
      targetDate: "2027-12-31",
      monthlyContribution: 5000,
    }
  ]);

  // Load existing profile if available
  useEffect(() => {
    if (customerId) {
      getCustomer(customerId).then((c) => {
        if (c.name) setFullName(c.name);
        if (c.email) setEmail(c.email);
        if (c.contact) setContact(c.contact);
      }).catch((err) => {
        console.warn("[Onboarding] Customer profile pre-fetch notice:", err);
      });
    } else {
      setError("No banking customer identity is associated with this account. Please sign in with an authorized customer account.");
    }
  }, [customerId]);

  // Dynamic calculations
  const totalIncome = Math.max(0, primaryMonthlyIncome) + Math.max(0, otherMonthlyIncome);
  const totalExpenses = 
    Math.max(0, rentExpenses) + Math.max(0, foodExpenses) + Math.max(0, utilitiesExpenses) + 
    Math.max(0, transportExpenses) + Math.max(0, healthcareExpenses) + Math.max(0, educationExpenses) + 
    Math.max(0, entertainmentExpenses) + Math.max(0, otherExpenses);
  const totalEmi = hasExistingLoans 
    ? loansList.reduce((acc, l) => acc + Math.max(0, l.monthlyEmi), 0)
    : 0;
  const totalObligations = 
    Math.max(0, familySupportObligation) + Math.max(0, insuranceObligation) + 
    Math.max(0, educationObligation) + Math.max(0, otherObligationsBreakdown);
  
  const disposableIncome = totalIncome - (totalExpenses + totalEmi + totalObligations);

  // Validation functions per step
  function validateCurrentStep(): boolean {
    setError("");
    if (step === 1) {
      if (!fullName.trim()) { setError("Full name is required"); return false; }
      if (!email.trim() || !email.includes("@")) { setError("Valid email address is required"); return false; }
      if (!contact.trim()) { setError("Mobile contact number is required"); return false; }
      if (!city.trim()) { setError("City is required"); return false; }
    }
    if (step === 2) {
      if (primaryMonthlyIncome < 0 || otherMonthlyIncome < 0) {
        setError("Income amounts cannot be negative");
        return false;
      }
      if (totalIncome <= 0) {
        setError("Total monthly income must be greater than zero");
        return false;
      }
    }
    if (step === 3) {
      if ([rentExpenses, foodExpenses, utilitiesExpenses, transportExpenses, healthcareExpenses, educationExpenses, entertainmentExpenses, otherExpenses].some(v => v < 0)) {
        setError("Expense values cannot be negative");
        return false;
      }
    }
    if (step === 4 && hasExistingLoans) {
      for (const l of loansList) {
        if (l.outstandingPrincipal < 0 || l.monthlyEmi < 0) {
          setError("Loan balance and EMI cannot be negative");
          return false;
        }
        if (l.interestRate < 0 || l.interestRate > 100) {
          setError("Interest rate must be between 0% and 100%");
          return false;
        }
        if (l.remainingTenure < 1) {
          setError("Remaining tenure must be at least 1 month");
          return false;
        }
      }
    }
    if (step === 5) {
      if ([familySupportObligation, insuranceObligation, educationObligation, otherObligationsBreakdown].some(v => v < 0)) {
        setError("Obligation values cannot be negative");
        return false;
      }
    }
    if (step === 6) {
      if ([availableBalance, savings, emergencyFund, investments].some(v => v < 0)) {
        setError("Balance and savings values cannot be negative");
        return false;
      }
    }
    if (step === 7) {
      for (const g of goalsList) {
        if (g.targetAmount < 0 || g.monthlyContribution < 0) {
          setError("Goal target amount and monthly contribution cannot be negative");
          return false;
        }
      }
    }
    return true;
  }

  function handleNext() {
    if (validateCurrentStep()) {
      setStep((prev) => Math.min(8, prev + 1));
    }
  }

  function handleBack() {
    setError("");
    setStep((prev) => Math.max(1, prev - 1));
  }

  function addLoan() {
    setLoansList((prev) => [
      ...prev,
      {
        id: String(Date.now()),
        loanType: "Personal Loan",
        outstandingPrincipal: 100000,
        interestRate: 12.0,
        monthlyEmi: 5000,
        remainingTenure: 24,
      },
    ]);
  }

  function removeLoan(id: string) {
    setLoansList((prev) => prev.filter((l) => l.id !== id));
  }

  function addGoal() {
    setGoalsList((prev) => [
      ...prev,
      {
        id: String(Date.now()),
        goalType: "Investment Growth",
        targetAmount: 200000,
        targetDate: "2028-12-31",
        monthlyContribution: 5000,
      },
    ]);
  }

  function removeGoal(id: string) {
    setGoalsList((prev) => prev.filter((g) => g.id !== id));
  }

  async function handleSubmit() {
    if (!customerId) {
      setError("Cannot create Financial Digital Twin: No customer banking identity is linked to this account.");
      return;
    }
    if (!validateCurrentStep()) return;
    setSubmitting(true);
    setError("");

    const payload = {
      customerId,
      fullName: fullName.trim(),
      email: email.trim(),
      contact: contact.trim(),
      dob,
      employmentType,
      occupation,
      city,
      primaryMonthlyIncome,
      otherMonthlyIncome,
      incomeFrequency,
      incomeStability,
      rentExpenses,
      foodExpenses,
      utilitiesExpenses,
      transportExpenses,
      healthcareExpenses,
      educationExpenses,
      entertainmentExpenses,
      otherExpenses,
      hasExistingLoans,
      loansList: hasExistingLoans ? loansList.map(({ id, ...rest }) => rest) : [],
      familySupportObligation,
      insuranceObligation,
      educationObligation,
      otherObligationsBreakdown,
      availableBalance,
      savings,
      emergencyFund: emergencyFund,
      investments,
      goalsList: goalsList.map(({ id, ...rest }) => rest),
    };

    try {
      await saveOnboarding(customerId, payload);
      setSuccessModal(true);
      setTimeout(() => {
        nav({ to: "/customer/dashboard" });
      }, 2000);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to create Financial Digital Twin.");
    } finally {
      setSubmitting(false);
    }
  }

  const stepsList = [
    "Profile", "Income", "Expenses", "Loans", 
    "Obligations", "Savings", "Goals", "Review"
  ];

  return (
    <div className="mx-auto max-w-4xl space-y-6 pb-12">
      <PageHeader
        title="New Customer Financial Onboarding"
        subtitle="Provide your financial baseline to initialize your personalized Financial Digital Twin."
        action={
          <div className="flex items-center gap-2 rounded-full bg-secondary px-3 py-1 text-xs font-semibold text-primary">
            <Sparkles className="size-3.5" /> Step {step} of 8: {stepsList[step - 1]}
          </div>
        }
      />

      {/* Stepper Header */}
      <div className="overflow-x-auto rounded-xl border bg-card p-4 shadow-sm">
        <div className="flex items-center justify-between min-w-[600px] text-xs font-medium">
          {stepsList.map((stName, idx) => {
            const stNum = idx + 1;
            const isDone = stNum < step;
            const isCurrent = stNum === step;
            return (
              <div key={stName} className="flex flex-1 items-center">
                <div 
                  onClick={() => { if (stNum < step) setStep(stNum); }}
                  className={`flex cursor-pointer items-center gap-2 ${isCurrent ? "font-bold text-primary" : isDone ? "text-muted-foreground hover:text-foreground" : "text-muted-foreground/50"}`}
                >
                  <span className={`grid size-7 place-items-center rounded-full text-xs font-bold transition-all ${
                    isCurrent ? "bg-primary text-primary-foreground shadow" :
                    isDone ? "bg-primary/20 text-primary" : "bg-muted text-muted-foreground"
                  }`}>
                    {isDone ? <CheckCircle2 className="size-4" /> : stNum}
                  </span>
                  <span className="hidden sm:inline">{stName}</span>
                </div>
                {idx < stepsList.length - 1 && (
                  <div className={`mx-2 h-0.5 flex-1 ${stNum < step ? "bg-primary/40" : "bg-muted"}`} />
                )}
              </div>
            );
          })}
        </div>
      </div>

      {error && (
        <div className="flex items-center gap-3 rounded-lg border border-destructive/50 bg-destructive/10 p-4 text-sm font-medium text-destructive">
          <AlertCircle className="size-5 shrink-0" />
          <span>{error}</span>
        </div>
      )}

      {/* STEP 1: PERSONAL PROFILE */}
      {step === 1 && (
        <Section title="Step 1: Personal & Employment Profile">
          <p className="mb-4 text-sm text-muted-foreground">
            Basic personal and employment details to link with your customer account.
          </p>
          <div className="grid gap-4 sm:grid-cols-2">
            <div>
              <label className="text-xs font-bold text-muted-foreground">Full Name *</label>
              <input
                type="text"
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
                placeholder="e.g. Ramesh Kumar"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-muted-foreground">Email Address *</label>
              <input
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
                placeholder="e.g. ramesh@example.com"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-muted-foreground">Mobile Contact Number *</label>
              <input
                type="text"
                value={contact}
                onChange={(e) => setContact(e.target.value)}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
                placeholder="e.g. +91 98765 43210"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-muted-foreground">Date of Birth *</label>
              <input
                type="date"
                value={dob}
                onChange={(e) => setDob(e.target.value)}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-muted-foreground">Employment Type *</label>
              <select
                value={employmentType}
                onChange={(e) => setEmploymentType(e.target.value)}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
              >
                {EMPLOYMENT_TYPES.map((t) => (
                  <option key={t} value={t}>{t}</option>
                ))}
              </select>
            </div>
            <div>
              <label className="text-xs font-bold text-muted-foreground">Occupation / Designation</label>
              <input
                type="text"
                value={occupation}
                onChange={(e) => setOccupation(e.target.value)}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
                placeholder="e.g. Data Analyst"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-muted-foreground">City *</label>
              <input
                type="text"
                value={city}
                onChange={(e) => setCity(e.target.value)}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
                placeholder="e.g. Bengaluru"
              />
            </div>
          </div>
        </Section>
      )}

      {/* STEP 2: INCOME */}
      {step === 2 && (
        <Section title="Step 2: Monthly Income Baseline">
          <p className="mb-4 text-sm text-muted-foreground">
            Specify your regular primary monthly earnings and any secondary income streams.
          </p>
          <div className="grid gap-4 sm:grid-cols-2">
            <div>
              <label className="text-xs font-bold text-muted-foreground">Primary Monthly Income (₹) *</label>
              <input
                type="number"
                min="0"
                value={primaryMonthlyIncome}
                onChange={(e) => setPrimaryMonthlyIncome(Number(e.target.value))}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm font-semibold"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-muted-foreground">Other / Secondary Monthly Income (₹)</label>
              <input
                type="number"
                min="0"
                value={otherMonthlyIncome}
                onChange={(e) => setOtherMonthlyIncome(Number(e.target.value))}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm font-semibold"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-muted-foreground">Income Frequency</label>
              <select
                value={incomeFrequency}
                onChange={(e) => setIncomeFrequency(e.target.value)}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
              >
                <option value="Monthly">Monthly</option>
                <option value="Bi-weekly">Bi-weekly</option>
                <option value="Weekly">Weekly</option>
                <option value="Annual">Annual</option>
              </select>
            </div>
            <div>
              <label className="text-xs font-bold text-muted-foreground">Income Stability</label>
              <select
                value={incomeStability}
                onChange={(e) => setIncomeStability(e.target.value)}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
              >
                <option value="Stable">Stable / Permanent Salary</option>
                <option value="Variable">Variable / Commission-based</option>
                <option value="Contractual">Contractual / Project-based</option>
              </select>
            </div>
          </div>
          <div className="mt-6 rounded-lg border bg-secondary/50 p-4">
            <div className="flex justify-between text-sm">
              <span className="font-semibold text-muted-foreground">Total Monthly Income</span>
              <span className="font-extrabold text-primary text-base">{money(totalIncome)}</span>
            </div>
          </div>
        </Section>
      )}

      {/* STEP 3: MONTHLY EXPENSES */}
      {step === 3 && (
        <Section title="Step 3: Categorized Monthly Expenses">
          <p className="mb-4 text-sm text-muted-foreground">
            Break down your regular living expenses to establish your expense baseline.
          </p>
          <div className="grid gap-4 sm:grid-cols-2 md:grid-cols-4">
            <div>
              <label className="text-xs font-bold text-muted-foreground">Rent / Housing (₹)</label>
              <input
                type="number"
                min="0"
                value={rentExpenses}
                onChange={(e) => setRentExpenses(Number(e.target.value))}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-muted-foreground">Food & Groceries (₹)</label>
              <input
                type="number"
                min="0"
                value={foodExpenses}
                onChange={(e) => setFoodExpenses(Number(e.target.value))}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-muted-foreground">Utilities & Bills (₹)</label>
              <input
                type="number"
                min="0"
                value={utilitiesExpenses}
                onChange={(e) => setUtilitiesExpenses(Number(e.target.value))}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-muted-foreground">Transport & Fuel (₹)</label>
              <input
                type="number"
                min="0"
                value={transportExpenses}
                onChange={(e) => setTransportExpenses(Number(e.target.value))}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-muted-foreground">Healthcare & Medical (₹)</label>
              <input
                type="number"
                min="0"
                value={healthcareExpenses}
                onChange={(e) => setHealthcareExpenses(Number(e.target.value))}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-muted-foreground">Education (₹)</label>
              <input
                type="number"
                min="0"
                value={educationExpenses}
                onChange={(e) => setEducationExpenses(Number(e.target.value))}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-muted-foreground">Entertainment (₹)</label>
              <input
                type="number"
                min="0"
                value={entertainmentExpenses}
                onChange={(e) => setEntertainmentExpenses(Number(e.target.value))}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-muted-foreground">Other Expenses (₹)</label>
              <input
                type="number"
                min="0"
                value={otherExpenses}
                onChange={(e) => setOtherExpenses(Number(e.target.value))}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
              />
            </div>
          </div>
          <div className="mt-6 rounded-lg border bg-secondary/50 p-4">
            <div className="flex justify-between text-sm">
              <span className="font-semibold text-muted-foreground">Total Monthly Expenses</span>
              <span className="font-extrabold text-foreground text-base">{money(totalExpenses)}</span>
            </div>
          </div>
        </Section>
      )}

      {/* STEP 4: LOANS / EMI */}
      {step === 4 && (
        <Section title="Step 4: Existing Loans & Monthly EMIs">
          <p className="mb-4 text-sm text-muted-foreground">
            Do you currently have active loans or credit commitments?
          </p>
          <div className="mb-5 flex items-center gap-6">
            <label className="flex cursor-pointer items-center gap-2 text-sm font-semibold">
              <input
                type="radio"
                name="loansCheck"
                checked={hasExistingLoans}
                onChange={() => setHasExistingLoans(true)}
                className="size-4 text-primary"
              />
              Yes, I have existing loans / EMIs
            </label>
            <label className="flex cursor-pointer items-center gap-2 text-sm font-semibold">
              <input
                type="radio"
                name="loansCheck"
                checked={!hasExistingLoans}
                onChange={() => setHasExistingLoans(false)}
                className="size-4 text-primary"
              />
              No existing loans
            </label>
          </div>

          {hasExistingLoans && (
            <div className="space-y-4">
              {loansList.map((loan, index) => (
                <div key={loan.id} className="rounded-lg border bg-card p-4 shadow-sm space-y-3">
                  <div className="flex items-center justify-between">
                    <span className="text-xs font-bold uppercase tracking-wider text-muted-foreground">
                      Loan #{index + 1}
                    </span>
                    {loansList.length > 1 && (
                      <Button size="sm" variant="ghost" className="h-7 text-destructive hover:bg-destructive/10" onClick={() => removeLoan(loan.id)}>
                        <Trash2 className="size-3.5 mr-1" /> Remove
                      </Button>
                    )}
                  </div>
                  <div className="grid gap-3 sm:grid-cols-2 md:grid-cols-5">
                    <div>
                      <label className="text-xs font-bold text-muted-foreground">Loan Type</label>
                      <select
                        value={loan.loanType}
                        onChange={(e) => {
                          const val = e.target.value;
                          setLoansList(prev => prev.map(item => item.id === loan.id ? { ...item, loanType: val } : item));
                        }}
                        className="mt-1 h-9 w-full rounded-md border bg-background px-2 text-xs"
                      >
                        {LOAN_TYPES.map(t => <option key={t} value={t}>{t}</option>)}
                      </select>
                    </div>
                    <div>
                      <label className="text-xs font-bold text-muted-foreground">Outstanding (₹)</label>
                      <input
                        type="number"
                        min="0"
                        value={loan.outstandingPrincipal}
                        onChange={(e) => {
                          const val = Number(e.target.value);
                          setLoansList(prev => prev.map(item => item.id === loan.id ? { ...item, outstandingPrincipal: val } : item));
                        }}
                        className="mt-1 h-9 w-full rounded-md border bg-background px-2 text-xs"
                      />
                    </div>
                    <div>
                      <label className="text-xs font-bold text-muted-foreground">Interest Rate (%)</label>
                      <input
                        type="number"
                        step="0.1"
                        min="0"
                        max="100"
                        value={loan.interestRate}
                        onChange={(e) => {
                          const val = Number(e.target.value);
                          setLoansList(prev => prev.map(item => item.id === loan.id ? { ...item, interestRate: val } : item));
                        }}
                        className="mt-1 h-9 w-full rounded-md border bg-background px-2 text-xs"
                      />
                    </div>
                    <div>
                      <label className="text-xs font-bold text-muted-foreground">Monthly EMI (₹)</label>
                      <input
                        type="number"
                        min="0"
                        value={loan.monthlyEmi}
                        onChange={(e) => {
                          const val = Number(e.target.value);
                          setLoansList(prev => prev.map(item => item.id === loan.id ? { ...item, monthlyEmi: val } : item));
                        }}
                        className="mt-1 h-9 w-full rounded-md border bg-background px-2 text-xs font-bold"
                      />
                    </div>
                    <div>
                      <label className="text-xs font-bold text-muted-foreground">Remaining (mo)</label>
                      <input
                        type="number"
                        min="1"
                        value={loan.remainingTenure}
                        onChange={(e) => {
                          const val = Number(e.target.value);
                          setLoansList(prev => prev.map(item => item.id === loan.id ? { ...item, remainingTenure: val } : item));
                        }}
                        className="mt-1 h-9 w-full rounded-md border bg-background px-2 text-xs"
                      />
                    </div>
                  </div>
                </div>
              ))}
              <Button size="sm" variant="outline" onClick={addLoan} className="mt-2">
                <Plus className="size-4 mr-1" /> Add Another Loan
              </Button>
            </div>
          )}

          <div className="mt-6 rounded-lg border bg-secondary/50 p-4">
            <div className="flex justify-between text-sm">
              <span className="font-semibold text-muted-foreground">Total Monthly EMI Obligations</span>
              <span className="font-extrabold text-foreground text-base">{money(totalEmi)}</span>
            </div>
          </div>
        </Section>
      )}

      {/* STEP 5: OTHER OBLIGATIONS */}
      {step === 5 && (
        <Section title="Step 5: Other Recurring Obligations">
          <p className="mb-4 text-sm text-muted-foreground">
            Include recurring monthly commitments such as family support or insurance premiums.
          </p>
          <div className="grid gap-4 sm:grid-cols-2 md:grid-cols-4">
            <div>
              <label className="text-xs font-bold text-muted-foreground">Family Support (₹)</label>
              <input
                type="number"
                min="0"
                value={familySupportObligation}
                onChange={(e) => setFamilySupportObligation(Number(e.target.value))}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-muted-foreground">Insurance Premiums (₹)</label>
              <input
                type="number"
                min="0"
                value={insuranceObligation}
                onChange={(e) => setInsuranceObligation(Number(e.target.value))}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-muted-foreground">Education Obligations (₹)</label>
              <input
                type="number"
                min="0"
                value={educationObligation}
                onChange={(e) => setEducationObligation(Number(e.target.value))}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-muted-foreground">Other Recurring Obligations (₹)</label>
              <input
                type="number"
                min="0"
                value={otherObligationsBreakdown}
                onChange={(e) => setOtherObligationsBreakdown(Number(e.target.value))}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
              />
            </div>
          </div>
          <div className="mt-6 rounded-lg border bg-secondary/50 p-4">
            <div className="flex justify-between text-sm">
              <span className="font-semibold text-muted-foreground">Total Other Monthly Obligations</span>
              <span className="font-extrabold text-foreground text-base">{money(totalObligations)}</span>
            </div>
          </div>
        </Section>
      )}

      {/* STEP 6: SAVINGS & BALANCE */}
      {step === 6 && (
        <Section title="Step 6: Liquid Savings & Assets">
          <p className="mb-4 text-sm text-muted-foreground">
            Current liquid balances and financial safety nets available.
          </p>
          <div className="grid gap-4 sm:grid-cols-2 md:grid-cols-4">
            <div>
              <label className="text-xs font-bold text-muted-foreground">Available Bank Balance (₹)</label>
              <input
                type="number"
                min="0"
                value={availableBalance}
                onChange={(e) => setAvailableBalance(Number(e.target.value))}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm font-semibold"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-muted-foreground">Total Savings (₹)</label>
              <input
                type="number"
                min="0"
                value={savings}
                onChange={(e) => setSavings(Number(e.target.value))}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-muted-foreground">Emergency Reserve (₹)</label>
              <input
                type="number"
                min="0"
                value={emergencyFund}
                onChange={(e) => setEmergencyFund(Number(e.target.value))}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-muted-foreground">Investments (Mutual Funds, Stocks) (₹)</label>
              <input
                type="number"
                min="0"
                value={investments}
                onChange={(e) => setInvestments(Number(e.target.value))}
                className="mt-1 h-10 w-full rounded-md border bg-background px-3 text-sm"
              />
            </div>
          </div>
        </Section>
      )}

      {/* STEP 7: FINANCIAL GOALS */}
      {step === 7 && (
        <Section title="Step 7: Financial Goals & Targets">
          <p className="mb-4 text-sm text-muted-foreground">
            Set major financial milestones you wish to plan for.
          </p>
          <div className="space-y-4">
            {goalsList.map((g, idx) => (
              <div key={g.id} className="rounded-lg border bg-card p-4 shadow-sm space-y-3">
                <div className="flex items-center justify-between">
                  <span className="text-xs font-bold uppercase tracking-wider text-muted-foreground">
                    Goal #{idx + 1}
                  </span>
                  {goalsList.length > 1 && (
                    <Button size="sm" variant="ghost" className="h-7 text-destructive hover:bg-destructive/10" onClick={() => removeGoal(g.id)}>
                      <Trash2 className="size-3.5 mr-1" /> Remove
                    </Button>
                  )}
                </div>
                <div className="grid gap-3 sm:grid-cols-2 md:grid-cols-4">
                  <div>
                    <label className="text-xs font-bold text-muted-foreground">Goal Category</label>
                    <select
                      value={g.goalType}
                      onChange={(e) => {
                        const val = e.target.value;
                        setGoalsList(prev => prev.map(item => item.id === g.id ? { ...item, goalType: val } : item));
                      }}
                      className="mt-1 h-9 w-full rounded-md border bg-background px-2 text-xs"
                    >
                      {GOAL_CATEGORIES.map(c => <option key={c} value={c}>{c}</option>)}
                    </select>
                  </div>
                  <div>
                    <label className="text-xs font-bold text-muted-foreground">Target Amount (₹)</label>
                    <input
                      type="number"
                      min="0"
                      value={g.targetAmount}
                      onChange={(e) => {
                        const val = Number(e.target.value);
                        setGoalsList(prev => prev.map(item => item.id === g.id ? { ...item, targetAmount: val } : item));
                      }}
                      className="mt-1 h-9 w-full rounded-md border bg-background px-2 text-xs"
                    />
                  </div>
                  <div>
                    <label className="text-xs font-bold text-muted-foreground">Target Date</label>
                    <input
                      type="date"
                      value={g.targetDate}
                      onChange={(e) => {
                        const val = e.target.value;
                        setGoalsList(prev => prev.map(item => item.id === g.id ? { ...item, targetDate: val } : item));
                      }}
                      className="mt-1 h-9 w-full rounded-md border bg-background px-2 text-xs"
                    />
                  </div>
                  <div>
                    <label className="text-xs font-bold text-muted-foreground">Monthly Contribution (₹)</label>
                    <input
                      type="number"
                      min="0"
                      value={g.monthlyContribution}
                      onChange={(e) => {
                        const val = Number(e.target.value);
                        setGoalsList(prev => prev.map(item => item.id === g.id ? { ...item, monthlyContribution: val } : item));
                      }}
                      className="mt-1 h-9 w-full rounded-md border bg-background px-2 text-xs"
                    />
                  </div>
                </div>
              </div>
            ))}
            <Button size="sm" variant="outline" onClick={addGoal}>
              <Plus className="size-4 mr-1" /> Add Another Financial Goal
            </Button>
          </div>
        </Section>
      )}

      {/* STEP 8: REVIEW */}
      {step === 8 && (
        <Section title="Step 8: Review & Initialize Digital Twin">
          <p className="mb-4 text-sm text-muted-foreground">
            Please review your financial summary before generating your Financial Digital Twin.
          </p>

          <div className="grid gap-4 sm:grid-cols-3">
            <div className="rounded-lg border bg-card p-4">
              <p className="text-xs font-bold text-muted-foreground">Total Monthly Income</p>
              <p className="mt-1 text-xl font-extrabold text-primary">{money(totalIncome)}</p>
            </div>
            <div className="rounded-lg border bg-card p-4">
              <p className="text-xs font-bold text-muted-foreground">Total Outflows (Expenses + EMI + Obligations)</p>
              <p className="mt-1 text-xl font-extrabold text-foreground">{money(totalExpenses + totalEmi + totalObligations)}</p>
            </div>
            <div className="rounded-lg border bg-card p-4">
              <p className="text-xs font-bold text-muted-foreground">Calculated Net Disposable Income</p>
              <p className={`mt-1 text-xl font-extrabold ${disposableIncome >= 0 ? "text-emerald-600" : "text-destructive"}`}>
                {money(disposableIncome)}
              </p>
            </div>
          </div>

          <div className="mt-6 rounded-lg border bg-card p-5 space-y-4">
            <h4 className="text-sm font-extrabold">Detailed Summary Breakdown</h4>
            <div className="grid gap-3 text-sm sm:grid-cols-2">
              <div className="flex justify-between border-b pb-2">
                <span className="text-muted-foreground">Customer:</span>
                <span className="font-semibold">{fullName} ({city})</span>
              </div>
              <div className="flex justify-between border-b pb-2">
                <span className="text-muted-foreground">Employment:</span>
                <span className="font-semibold">{employmentType} · {occupation}</span>
              </div>
              <div className="flex justify-between border-b pb-2">
                <span className="text-muted-foreground">Monthly Expenses:</span>
                <span className="font-semibold">{money(totalExpenses)}</span>
              </div>
              <div className="flex justify-between border-b pb-2">
                <span className="text-muted-foreground">Monthly EMI:</span>
                <span className="font-semibold">{money(totalEmi)}</span>
              </div>
              <div className="flex justify-between border-b pb-2">
                <span className="text-muted-foreground">Other Obligations:</span>
                <span className="font-semibold">{money(totalObligations)}</span>
              </div>
              <div className="flex justify-between border-b pb-2">
                <span className="text-muted-foreground">Available Bank Balance:</span>
                <span className="font-semibold">{money(availableBalance)}</span>
              </div>
              <div className="flex justify-between border-b pb-2">
                <span className="text-muted-foreground">Savings & Emergency Reserve:</span>
                <span className="font-semibold">{money(savings + emergencyFund)}</span>
              </div>
              <div className="flex justify-between border-b pb-2">
                <span className="text-muted-foreground">Active Loans Count:</span>
                <span className="font-semibold">{hasExistingLoans ? loansList.length : 0}</span>
              </div>
            </div>
          </div>

          <div className="mt-6 rounded-lg border bg-emerald-500/10 border-emerald-500/30 p-4 flex items-start gap-3">
            <ShieldCheck className="size-5 text-emerald-600 mt-0.5 shrink-0" />
            <div className="text-xs text-emerald-900 dark:text-emerald-200">
              <p className="font-bold text-sm">Bank-grade Data Security Guarantee</p>
              <p className="mt-0.5">
                Your financial baseline is stored securely in your private bank record. 
                We will <strong>never</strong> ask you for bank passwords, UPI PINs, debit/credit card PINs, OTPs, or secret credentials.
              </p>
            </div>
          </div>
        </Section>
      )}

      {/* Navigation Buttons */}
      <div className="flex items-center justify-between border-t pt-4">
        <Button
          variant="outline"
          onClick={handleBack}
          disabled={step === 1 || submitting}
        >
          <ArrowLeft className="size-4 mr-1" /> Previous Step
        </Button>

        {step < 8 ? (
          <Button onClick={handleNext}>
            Continue <ArrowRight className="size-4 ml-1" />
          </Button>
        ) : (
          <Button disabled={submitting} onClick={handleSubmit} className="bg-emerald-600 hover:bg-emerald-700 text-white font-bold">
            {submitting ? "Building Digital Twin..." : "Create Financial Digital Twin"}
            <Sparkles className="size-4 ml-2" />
          </Button>
        )}
      </div>

      {/* Success Modal */}
      {successModal && (
        <div className="fixed inset-0 z-50 grid place-items-center bg-background/80 backdrop-blur-sm">
          <div className="w-full max-w-md rounded-2xl border bg-card p-6 shadow-2xl text-center space-y-4">
            <div className="mx-auto grid size-16 place-items-center rounded-full bg-emerald-500/10 text-emerald-600">
              <CheckCircle2 className="size-10 animate-bounce" />
            </div>
            <h3 className="text-xl font-extrabold">Financial Digital Twin Created!</h3>
            <p className="text-sm text-muted-foreground">
              Your financial baseline has been analyzed and stored in your Digital Twin. 
              Redirecting you to your Customer Dashboard...
            </p>
          </div>
        </div>
      )}
    </div>
  );
}
