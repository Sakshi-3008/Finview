import React from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import { useAuth } from '@/context/AuthContext';
import { BankingProvider } from './features/banking/store';
import { CustomerPage } from './features/banking/customer-pages';
import { ManagerPage } from './features/banking/manager-pages';
import { CustomerOnboarding } from './features/banking/onboarding';
import { AppShell as DigitalTwinAppShell } from './components/banking/shell';

export default function DigitalTwinModule() {
  const { session } = useAuth();
  const isCustomer = session?.role === 'CUSTOMER';
  const defaultRoute = isCustomer ? 'customer/dashboard' : 'credit-manager/dashboard';

  return (
    <BankingProvider key={`${session?.userId || 'anon'}:${session?.bankId || 'none'}`}>
      <Routes>
        <Route index element={<Navigate to={defaultRoute} replace />} />

        {/* Customer Workspace */}
        <Route path="customer/dashboard" element={<CustomerPage page="dashboard" />} />
        <Route
          path="customer/onboarding"
          element={
            <DigitalTwinAppShell role="customer">
              <CustomerOnboarding />
            </DigitalTwinAppShell>
          }
        />
        <Route path="customer/profile" element={<CustomerPage page="profile" />} />
        <Route path="customer/digital-twin" element={<CustomerPage page="digital-twin" />} />
        <Route path="customer/simulator" element={<CustomerPage page="simulator" />} />
        <Route path="customer/repayment-request" element={<CustomerPage page="repayment-request" />} />
        <Route path="customer/requests" element={<CustomerPage page="requests" />} />
        <Route path="customer/requests/:id" element={<CustomerPage page="request-detail" />} />
        <Route path="customer/requests/:id/proposal" element={<CustomerPage page="proposal" />} />
        <Route path="customer/requests/:id/conversation" element={<CustomerPage page="conversation" />} />
        <Route path="customer/history" element={<CustomerPage page="history" />} />

        {/* Credit Manager / Analyst Workspace */}
        <Route path="credit-manager/dashboard" element={<ManagerPage page="dashboard" />} />
        <Route path="credit-manager/requests" element={<ManagerPage page="requests" />} />
        <Route path="credit-manager/requests/:id" element={<ManagerPage page="case" />} />
        <Route path="credit-manager/requests/:id/digital-twin" element={<ManagerPage page="digital-twin" />} />
        <Route path="credit-manager/requests/:id/simulation" element={<ManagerPage page="simulation" />} />
        <Route path="credit-manager/requests/:id/scenarios" element={<ManagerPage page="scenarios" />} />
        <Route path="credit-manager/requests/:id/repayment-plans" element={<ManagerPage page="plans" />} />
        <Route path="credit-manager/requests/:id/repayment-history" element={<ManagerPage page="repayment-history" />} />
        <Route path="credit-manager/requests/:id/review" element={<ManagerPage page="review" />} />
        <Route path="credit-manager/requests/:id/conversation" element={<ManagerPage page="conversation" />} />
        <Route path="credit-manager/requests/:id/history" element={<ManagerPage page="history" />} />
        <Route path="credit-manager/history" element={<ManagerPage page="history" />} />

        <Route path="*" element={<Navigate to={defaultRoute} replace />} />
      </Routes>
    </BankingProvider>
  );
}

