import React from 'react';
import { SignedIn, SignedOut, SignIn } from '@clerk/clerk-react';

const PUBLISHABLE_KEY = import.meta.env.VITE_CLERK_PUBLISHABLE_KEY;

export default function ProtectedRoute({ children }) {
  if (!PUBLISHABLE_KEY) {
    return <>{children}</>;
  }

  return (
    <>
      <SignedIn>{children}</SignedIn>
      <SignedOut>
        <div style={{
          minHeight: '100vh',
          display: 'flex',
          flexDirection: 'column',
          alignItems: 'center',
          justifyContent: 'center',
          background: 'linear-gradient(135deg, #0b1f3a 0%, #12345b 100%)',
          padding: '20px'
        }}>
          <div style={{ marginBottom: '24px', textAlign: 'center', color: '#ffffff' }}>
            <h1 style={{ fontSize: '32px', color: '#ffffff', margin: '0 0 8px' }}>LIQUIDEX</h1>
            <p style={{ color: '#b9c9dc', margin: 0 }}>Treasury Management & Liquidity Decision Platform</p>
          </div>
          <SignIn
            routing="hash"
            fallbackRedirectUrl="/control"
            signUpFallbackRedirectUrl="/control"
          />
        </div>
      </SignedOut>
    </>
  );
}
