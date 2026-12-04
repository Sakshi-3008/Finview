import React, { useEffect } from 'react';
import { ClerkProvider, useAuth, UserButton, SignedIn } from '@clerk/clerk-react';
import { useNavigate } from 'react-router-dom';
import { setAuthTokenGetter } from '../services/api';

const PUBLISHABLE_KEY = import.meta.env.VITE_CLERK_PUBLISHABLE_KEY;

function TokenInterceptorInitializer({ children }) {
  const { getToken } = useAuth();

  useEffect(() => {
    setAuthTokenGetter(getToken);
  }, [getToken]);

  return <>{children}</>;
}

export function ClerkAuthProvider({ children }) {
  const navigate = useNavigate();

  if (!PUBLISHABLE_KEY) {
    return (
      <div className="clerk-missing-key-banner">
        <div style={{ padding: '10px', background: '#fff3cd', color: '#856404', textAlign: 'center', fontSize: '13px', borderBottom: '1px solid #ffeeba' }}>
          <strong>Clerk Auth Notice:</strong> <code>VITE_CLERK_PUBLISHABLE_KEY</code> not configured in <code>frontend/.env</code>. Operating in fallback mode.
        </div>
        {children}
      </div>
    );
  }

  return (
    <ClerkProvider
      publishableKey={PUBLISHABLE_KEY}
      routerPush={(to) => navigate(to)}
      routerReplace={(to) => navigate(to, { replace: true })}
    >
      <TokenInterceptorInitializer>
        {children}
      </TokenInterceptorInitializer>
    </ClerkProvider>
  );
}

export function UserProfileHeader() {
  if (!PUBLISHABLE_KEY) {
    return (
      <div style={{ fontSize: '12px', color: '#b9c9dc' }}>
        Development Mode (Clerk key optional)
      </div>
    );
  }

  return (
    <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
      <SignedIn>
        <UserButton showName afterSignOutUrl="/" />
      </SignedIn>
    </div>
  );
}
