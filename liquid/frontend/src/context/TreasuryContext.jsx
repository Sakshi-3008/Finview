import React, { createContext, useContext, useState, useEffect } from 'react';
import {
  getSummary,
  getBranches,
  createBranch,
  updateBranch,
  deleteBranch,
} from '../services/liquidityService';
import {
  getConstraints,
  createConstraint as apiCreateConstraint,
  updateConstraint as apiUpdateConstraint,
  deleteConstraint as apiDeleteConstraint,
} from '../services/constraintService';
import { getForecast } from '../services/forecastService';
import { getDecisionHistory } from '../services/decisionHistoryService';

const TreasuryContext = createContext(null);

export function TreasuryProvider({ children }) {
  const [summary, setSummary] = useState(null);
  const [branches, setBranches] = useState([]);
  const [forecast, setForecast] = useState([]);
  const [constraints, setConstraints] = useState([]);
  const [decisionHistory, setDecisionHistory] = useState([]);
  const [loading, setLoading] = useState(true);

  const fetchBranchesData = async () => {
    try {
      const res = await getBranches();
      const branchList = res.branches || [];
      setBranches(branchList);
      return branchList;
    } catch (err) {
      console.error('Failed to fetch branches:', err);
      return [];
    }
  };

  const fetchSummaryData = async () => {
    try {
      const res = await getSummary();
      setSummary(res);
    } catch (err) {
      console.error('Failed to fetch summary:', err);
    }
  };

  const fetchForecastData = async () => {
    try {
      const res = await getForecast();
      setForecast(res.forecast || []);
    } catch (err) {
      console.error('Failed to fetch forecast:', err);
    }
  };

  const fetchConstraintsData = async () => {
    try {
      const res = await getConstraints();
      setConstraints(res.constraints || []);
    } catch (err) {
      console.error('Failed to fetch constraints:', err);
    }
  };

  const fetchHistoryData = async () => {
    try {
      const res = await getDecisionHistory();
      setDecisionHistory(res.history || []);
    } catch (err) {
      console.error('Failed to fetch history:', err);
    }
  };

  const refreshAll = async () => {
    setLoading(true);
    await Promise.all([
      fetchSummaryData(),
      fetchBranchesData(),
      fetchForecastData(),
      fetchConstraintsData(),
      fetchHistoryData(),
    ]);
    setLoading(false);
  };

  useEffect(() => {
    refreshAll();
  }, []);

  // Branch CRUD Actions
  const handleAddBranch = async (data) => {
    const created = await createBranch(data);
    await refreshAll();
    return created;
  };

  const handleUpdateBranch = async (id, data) => {
    const updated = await updateBranch(id, data);
    await refreshAll();
    return updated;
  };

  const handleDeleteBranch = async (id) => {
    await deleteBranch(id);
    await refreshAll();
  };

  // Constraint CRUD Actions
  const handleAddConstraint = async (data) => {
    const created = await apiCreateConstraint(data);
    await refreshAll();
    return created;
  };

  const handleUpdateConstraint = async (code, data) => {
    const updated = await apiUpdateConstraint(code, data);
    await refreshAll();
    return updated;
  };

  const handleDeleteConstraint = async (code) => {
    await apiDeleteConstraint(code);
    await refreshAll();
  };

  return (
    <TreasuryContext.Provider
      value={{
        summary,
        branches,
        forecast,
        constraints,
        decisionHistory,
        loading,
        refreshAll,
        // Branch Methods
        addBranch: handleAddBranch,
        editBranch: handleUpdateBranch,
        removeBranch: handleDeleteBranch,
        // Constraint Methods
        addConstraint: handleAddConstraint,
        editConstraint: handleUpdateConstraint,
        removeConstraint: handleDeleteConstraint,
      }}
    >
      {children}
    </TreasuryContext.Provider>
  );
}

export function useTreasury() {
  const context = useContext(TreasuryContext);
  if (!context) {
    throw new Error('useTreasury must be used within a TreasuryProvider');
  }
  return context;
}
