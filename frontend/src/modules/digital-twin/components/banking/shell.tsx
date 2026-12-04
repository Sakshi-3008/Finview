import { type ElementType, type ReactNode } from 'react';
import { Link, useLocation } from '../../lib/tanstack-shim';
import {
  BarChart3,
  BriefcaseBusiness,
  FileClock,
  FileText,
  GitCompareArrows,
  History,
  Landmark,
  LayoutDashboard,
  MessageSquareMore,
  SlidersHorizontal,
  Sparkles,
  UserRound,
  WalletCards,
} from 'lucide-react';
import { cn } from '@/lib/utils';
import { NotificationDropdown } from './core';
import { useBanking } from '../../features/banking/store';

type Item = { label: string; href: string; icon: ElementType };

const customerNav: Item[] = [
  { label: 'Dashboard', href: '/customer/dashboard', icon: LayoutDashboard },
  { label: 'Financial Onboarding', href: '/customer/onboarding', icon: Sparkles },
  { label: 'Financial Profile', href: '/customer/profile', icon: UserRound },
  { label: 'Digital Twin', href: '/customer/digital-twin', icon: GitCompareArrows },
  { label: 'Financial Scenario Simulator', href: '/customer/simulator', icon: SlidersHorizontal },
  { label: 'Repayment Negotiation', href: '/customer/repayment-request', icon: MessageSquareMore },
  { label: 'My Requests', href: '/customer/requests', icon: FileText },
];

const getManagerNav = (id: string): Item[] => [
  { label: 'Dashboard', href: '/credit-manager/dashboard', icon: LayoutDashboard },
  { label: 'Negotiation Requests', href: '/credit-manager/requests', icon: FileText },
  ...(id
    ? [
        { label: 'Customer Case', href: `/credit-manager/requests/${id}`, icon: BriefcaseBusiness },
        { label: 'Digital Twin', href: `/credit-manager/requests/${id}/digital-twin`, icon: GitCompareArrows },
        { label: 'What-If Analysis', href: `/credit-manager/requests/${id}/simulation`, icon: SlidersHorizontal },
        { label: 'Scenario Comparison', href: `/credit-manager/requests/${id}/scenarios`, icon: BarChart3 },
        { label: 'Repayment Options', href: `/credit-manager/requests/${id}/repayment-plans`, icon: WalletCards },
        { label: 'Repayment History', href: `/credit-manager/requests/${id}/repayment-history`, icon: Landmark },
        { label: 'Review & Approve', href: `/credit-manager/requests/${id}/review`, icon: FileClock },
        { label: 'Conversation', href: `/credit-manager/requests/${id}/conversation`, icon: MessageSquareMore },
        { label: 'Audit History', href: `/credit-manager/requests/${id}/history`, icon: History },
      ]
    : [
        { label: 'Audit History', href: '/credit-manager/history', icon: History },
      ]),
];

export function AppShell({ role, children }: { role: 'customer' | 'manager'; children: ReactNode }) {
  const path = useLocation({ select: (l) => l.pathname });
  const match = path.match(/\/requests\/([^/]+)/);
  const reqId = match ? match[1] : '';
  const nav = role === 'customer' ? customerNav : getManagerNav(reqId);
  const { auth } = useBanking();
  const person = auth?.displayName || 'Operator';

  return (
    <div className="space-y-4">
      <div className="bg-white border border-slate-200 rounded-xl p-2 flex flex-wrap items-center justify-between gap-2">
        <div className="flex flex-wrap gap-1.5">
          {nav.map(({ label, href, icon: Icon }) => (
            <Link
              key={label}
              to={href}
              className={cn(
                'inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-semibold transition',
                path === href
                  ? 'bg-[#16325C] text-white shadow-xs'
                  : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900',
              )}
            >
              <Icon className="w-3.5 h-3.5 shrink-0" />
              <span>{label}</span>
            </Link>
          ))}
        </div>
        <div className="flex items-center gap-2 pr-1">
          <span className="text-[11px] font-semibold px-2.5 py-0.5 rounded-full bg-slate-100 text-slate-700">
            {person} ({role === 'customer' ? 'Customer Twin' : 'Analyst / Credit View'})
          </span>
          <NotificationDropdown role={role} />
        </div>
      </div>

      <div className="page-enter">{children}</div>
    </div>
  );
}
