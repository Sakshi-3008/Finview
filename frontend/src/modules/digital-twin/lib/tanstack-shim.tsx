import React from 'react';
import {
  Link as RRLink,
  useLocation as useRRLocation,
  useNavigate as useRRNavigate,
  useParams as useRRParams,
} from 'react-router-dom';

function rewriteDigitalTwinPath(to: string, params?: Record<string, string>): string {
  let path = to || '/intelligence/digital-twin';
  if (params) {
    Object.entries(params).forEach(([k, v]) => {
      path = path.replace(`$${k}`, encodeURIComponent(String(v)));
    });
  }
  if (path.startsWith('/customer/')) {
    return `/intelligence/digital-twin${path}`;
  }
  if (path.startsWith('/credit-manager/')) {
    return `/intelligence/digital-twin${path}`;
  }
  if (path === '/customer' || path === '/credit-manager') {
    return `/intelligence/digital-twin${path}/dashboard`;
  }
  return path;
}

export function Link({
  to,
  params,
  children,
  ...rest
}: {
  to: string;
  params?: Record<string, string>;
  children?: React.ReactNode;
  [key: string]: any;
}) {
  return (
    <RRLink to={rewriteDigitalTwinPath(to, params)} {...rest}>
      {children}
    </RRLink>
  );
}

export function useNavigate() {
  const nav = useRRNavigate();
  return (opts: string | { to: string; params?: Record<string, string>; replace?: boolean }) => {
    if (typeof opts === 'string') {
      nav(rewriteDigitalTwinPath(opts));
    } else {
      nav(rewriteDigitalTwinPath(opts.to, opts.params), { replace: opts.replace });
    }
  };
}

export function useParams(_opts?: any) {
  return useRRParams();
}

export function useLocation<T = any>(opts?: { select?: (loc: { pathname: string }) => T }): any {
  const loc = useRRLocation();
  const normalized = {
    ...loc,
    pathname: loc.pathname.replace(/^\/intelligence\/digital-twin/, '') || '/',
  };
  return opts?.select ? opts.select(normalized) : normalized;
}

