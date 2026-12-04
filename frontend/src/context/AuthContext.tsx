import React, { createContext, useContext, useEffect, useState, useCallback } from 'react';
import type { FinviewSession } from '@/types/finview';
import { SESSION_STORAGE_KEY, finviewApi, getStoredSession } from '@/services/finviewApi';

interface AuthContextValue {
  session: FinviewSession | null;
  loading: boolean;
  login: (payload: {
    email: string;
    password: string;
    role: string;
    bankId?: string;
    customBankName?: string;
  }) => Promise<FinviewSession>;
  verifyOtp: (payload: {
    email: string;
    password: string;
    code: string;
    role: string;
    bankId?: string;
    customBankName?: string;
  }) => Promise<FinviewSession>;
  verifyFace: (payload: {
    email: string;
    password: string;
    faceFrame: string;
    role: string;
    bankId?: string;
    customBankName?: string;
  }) => Promise<FinviewSession>;
  register: (payload: {
    email: string;
    password: string;
    displayName: string;
    role: string;
    bankId?: string;
    customBankName?: string;
    faceData?: string;
  }) => Promise<FinviewSession>;
  logout: () => void;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [session, setSession] = useState<FinviewSession | null>(() => getStoredSession());
  const [loading, setLoading] = useState(false);

  const persistSession = useCallback((next: FinviewSession | null) => {
    setSession(next);
    if (next) {
      localStorage.setItem(SESSION_STORAGE_KEY, JSON.stringify(next));
    } else {
      localStorage.removeItem(SESSION_STORAGE_KEY);
    }
  }, []);

  const logout = useCallback(() => {
    persistSession(null);
  }, [persistSession]);

  useEffect(() => {
    const onUnauthorized = () => {
      console.warn('[FinView AuthContext] 401 Unauthorized detected from backend API.');
    };
    window.addEventListener('finview:unauthorized', onUnauthorized);
    return () => window.removeEventListener('finview:unauthorized', onUnauthorized);
  }, []);

  const login = useCallback(
    async (payload: {
      email: string;
      password: string;
      role: string;
      bankId?: string;
      customBankName?: string;
    }) => {
      setLoading(true);
      try {
        const res = await finviewApi.login(payload);
        persistSession(res);
        return res;
      } finally {
        setLoading(false);
      }
    },
    [persistSession],
  );

  const verifyOtp = useCallback(
    async (payload: {
      email: string;
      password: string;
      code: string;
      role: string;
      bankId?: string;
      customBankName?: string;
    }) => {
      setLoading(true);
      try {
        const res = await finviewApi.verifyOtp(payload);
        persistSession(res);
        return res;
      } finally {
        setLoading(false);
      }
    },
    [persistSession],
  );

  const verifyFace = useCallback(
    async (payload: {
      email: string;
      password: string;
      faceFrame: string;
      role: string;
      bankId?: string;
      customBankName?: string;
    }) => {
      setLoading(true);
      try {
        const res = await finviewApi.verifyFace(payload);
        persistSession(res);
        return res;
      } finally {
        setLoading(false);
      }
    },
    [persistSession],
  );

  const register = useCallback(
    async (payload: {
      email: string;
      password: string;
      displayName: string;
      role: string;
      bankId?: string;
      customBankName?: string;
    }) => {
      setLoading(true);
      try {
        const res = await finviewApi.register(payload);
        persistSession(res);
        return res;
      } finally {
        setLoading(false);
      }
    },
    [persistSession],
  );

  return (
    <AuthContext.Provider value={{ session, loading, login, verifyOtp, verifyFace, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth must be used within AuthProvider');
  }
  return ctx;
}

