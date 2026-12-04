import React from 'react';
import ReactDOM from 'react-dom/client';
import { BrowserRouter } from 'react-router-dom';
import { ClerkAuthProvider } from './auth/ClerkAuthProvider';
import App from './App';
import './index.css';

ReactDOM.createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <BrowserRouter>
      <ClerkAuthProvider>
        <App />
      </ClerkAuthProvider>
    </BrowserRouter>
  </React.StrictMode>
);
