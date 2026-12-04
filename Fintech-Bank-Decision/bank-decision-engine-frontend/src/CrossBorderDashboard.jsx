import React, { useState, useEffect, useCallback } from "react";
import "./CrossBorderDashboard.css";
import { Sidebar } from "./components/Sidebar";
import { Header } from "./components/Header";
import { DashboardView } from "./components/DashboardView";
import { CrossBorderPaymentView } from "./components/CrossBorderPaymentView";
import { RiskManagementView } from "./components/RiskManagementView";
import { TransactionHistoryView } from "./components/TransactionHistoryView";
import { SettingsView } from "./components/SettingsView";

const API_BASE_URL = "http://localhost:8080/api/cross-border";

export default function CrossBorderDashboard() {
  // Navigation State: "dashboard" | "payments" | "risks" | "history" | "settings"
  const [activeTab, setActiveTab] = useState("dashboard");
  const [mobileOpen, setMobileOpen] = useState(false);

  // Global Backend Data State
  const [transactions, setTransactions] = useState([]);
  const [txLoading, setTxLoading] = useState(false);
  const [risks, setRisks] = useState([]);
  const [riskLoading, setRiskLoading] = useState(false);
  const [riskError, setRiskError] = useState("");
  const [marketData, setMarketData] = useState(null);
  const [backendOnline, setBackendOnline] = useState(false);
  const [refreshing, setRefreshing] = useState(false);
  const [providerStatus, setProviderStatus] = useState(null);
  const [dashboardMetrics, setDashboardMetrics] = useState(null);

  // Fetch real data from backend
  const loadTransactions = useCallback(async () => {
    try {
      setTxLoading(true);
      const res = await fetch(`${API_BASE_URL}/transactions`);
      if (res.ok) {
        const data = await res.json();
        setTransactions(Array.isArray(data) ? data : []);
      }
    } catch (err) {
      console.warn("Transactions fetch error:", err);
    } finally {
      setTxLoading(false);
    }
  }, []);

  const loadRisks = useCallback(async () => {
    try {
      setRiskLoading(true);
      setRiskError("");
      const res = await fetch(`${API_BASE_URL}/risk-assessments`);
      if (res.ok) {
        const data = await res.json();
        setRisks(Array.isArray(data) ? data : []);
      } else {
        // Fallback to legacy risks
        const fallbackRes = await fetch(`${API_BASE_URL}/risks`);
        if (fallbackRes.ok) {
          const fallbackData = await fallbackRes.json();
          setRisks(Array.isArray(fallbackData) ? fallbackData : []);
        } else {
          setRiskError(`Risk API error: ${res.statusText}`);
        }
      }
    } catch (err) {
      setRiskError("Unable to reach Risk Management service at " + API_BASE_URL);
    } finally {
      setRiskLoading(false);
    }
  }, []);

  const loadMarket = useCallback(async () => {
    try {
      const res = await fetch(`${API_BASE_URL}/market`);
      if (res.ok) {
        const data = await res.json();
        setMarketData(data);
      }
    } catch (err) {
      console.warn("Market fetch error:", err);
    }
  }, []);

  const loadProviderStatus = useCallback(async () => {
    try {
      const res = await fetch(`${API_BASE_URL}/provider-status`);
      if (res.ok) {
        const data = await res.json();
        setProviderStatus(data);
      }
    } catch (err) {
      console.warn("Provider status fetch error:", err);
    }
  }, []);

  const loadDashboardMetrics = useCallback(async () => {
    try {
      const res = await fetch(`${API_BASE_URL}/dashboard-metrics`);
      if (res.ok) {
        const data = await res.json();
        setDashboardMetrics(data);
      }
    } catch (err) {
      console.warn("Dashboard metrics fetch error:", err);
    }
  }, []);

  const checkHealth = useCallback(async () => {
    try {
      const res = await fetch(`${API_BASE_URL}/health`);
      setBackendOnline(res.ok);
    } catch {
      setBackendOnline(false);
    }
  }, []);

  // Initial load
  useEffect(() => {
    checkHealth();
    loadTransactions();
    loadRisks();
    loadMarket();
    loadProviderStatus();
    loadDashboardMetrics();

    const interval = setInterval(() => {
      checkHealth();
      loadProviderStatus();
    }, 30000);
    return () => clearInterval(interval);
  }, [checkHealth, loadTransactions, loadRisks, loadMarket, loadProviderStatus, loadDashboardMetrics]);

  // Manual refresh handler
  const handleRefresh = async () => {
    setRefreshing(true);
    await Promise.all([
      checkHealth(),
      loadTransactions(),
      loadRisks(),
      loadMarket(),
      loadProviderStatus(),
      loadDashboardMetrics(),
    ]);
    setRefreshing(false);
  };

  // Called when a payment is created in CrossBorderPaymentView
  const handleTransactionCreated = (newTx) => {
    setTransactions((prev) => [newTx, ...prev]);
    loadTransactions();
    loadDashboardMetrics();
    loadRisks();
  };

  // Called when clearing ledger in Settings
  const handleClearLedger = () => {
    setTransactions([]);
    loadTransactions();
    loadDashboardMetrics();
    loadRisks();
  };

  return (
    <div className="enterprise-layout">
      {/* Sidebar Navigation */}
      <Sidebar
        activeTab={activeTab}
        onSelectTab={setActiveTab}
        backendOnline={backendOnline}
        mobileOpen={mobileOpen}
        onCloseMobile={() => setMobileOpen(false)}
      />

      {/* Main Content Area */}
      <div className="main-wrapper">
        <Header
          activeTab={activeTab}
          onOpenMobile={() => setMobileOpen(true)}
          onNewPayment={() => setActiveTab("payments")}
          backendOnline={backendOnline}
          marketData={marketData}
          onRefresh={handleRefresh}
          refreshing={refreshing}
          providerStatus={providerStatus}
        />

        <main className="main-content">
          {activeTab === "dashboard" && (
            <DashboardView
              transactions={transactions}
              risks={risks}
              metrics={dashboardMetrics}
              providerStatus={providerStatus}
              loading={txLoading}
              onNavigateTab={setActiveTab}
              onViewTransaction={() => setActiveTab("history")}
              onRefresh={handleRefresh}
            />
          )}

          {activeTab === "payments" && (
            <CrossBorderPaymentView
              providerStatus={providerStatus}
              onTransactionCreated={handleTransactionCreated}
              onNavigateTab={setActiveTab}
            />
          )}

          {activeTab === "risks" && (
            <RiskManagementView
              risks={risks}
              loading={riskLoading}
              error={riskError}
              onRetry={loadRisks}
            />
          )}

          {activeTab === "history" && (
            <TransactionHistoryView
              transactions={transactions}
              loading={txLoading}
              onRefresh={loadTransactions}
              onNavigateTab={setActiveTab}
            />
          )}

          {activeTab === "settings" && (
            <SettingsView
              providerStatus={providerStatus}
              onClearLedger={handleClearLedger}
              onRefreshStatus={loadProviderStatus}
            />
          )}
        </main>
      </div>
    </div>
  );
}
