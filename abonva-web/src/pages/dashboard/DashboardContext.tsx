import {
  createContext,
  useContext,
  type Dispatch,
  type FormEvent,
  type ReactNode,
  type SetStateAction,
} from "react";
import type {
  AiRecommend,
  AlertItem,
  Anomaly,
  Category,
  Charge,
  CrisisPlan,
  Dashboard,
  Insights,
  ParsedInvoice,
  PaymentMethod,
  Preferences,
  PriceHistory,
  Settlement,
  Simulation,
  Space,
  Subscription,
} from "../../api/client";
import type { NavSection } from "./types";

export type CategoryShareRow = {
  category: string;
  color: string;
  amount: number;
  percent: number;
  count: number;
};

export type DashboardContextValue = {
  section: NavSection;
  setSection: Dispatch<SetStateAction<NavSection>>;
  ghost: boolean;
  setGhost: Dispatch<SetStateAction<boolean>>;
  loadingAi: boolean;
  dashboard: Dashboard | null;
  digest: {
    headline: string;
    action: string;
    monthlySpend: number;
    budget: number;
    budgetUsagePercent: number;
    chargesNext7Days: number;
    trials: number;
    anomalies: number;
    outflow30: number;
    highlights: Array<{ label: string; tone: string; detail: string }>;
  } | null;
  runCrisis: () => Promise<void>;
  upcomingSlice: Dashboard["upcoming"];
  signalFillColor: string;
  runway: {
    monthlySpend: number;
    budget: number;
    dailyBurn: number;
    daysLeft: number;
    status: string;
    tip: string;
  } | null;
  benchmark: {
    yourMonthly: number;
    yourCount: number;
    peerMonthly: number;
    peerCount: number;
    delta: number;
    percentVsPeer: number;
    verdict: string;
    peerLabel: string;
    tip: string;
  } | null;
  savingsGoal: {
    goal: number;
    progress: number;
    percent: number;
    headroom: number;
    onTrack: boolean;
    tip: string;
  } | null;
  criticalAlerts: AlertItem[];
  alerts: AlertItem[];
  categoryShare: {
    monthlyTotal: number;
    categories: CategoryShareRow[];
  } | null;
  categoryRows: CategoryShareRow[];
  reload: () => Promise<void>;
  setError: Dispatch<SetStateAction<string | null>>;
  setSuccess: Dispatch<SetStateAction<string | null>>;
  filteredSubs: Subscription[];
  subs: Subscription[];
  selected: number[];
  filterQuery: string;
  setFilterQuery: Dispatch<SetStateAction<string>>;
  filterStatus: string;
  setFilterStatus: Dispatch<SetStateAction<string>>;
  filterCategory: string;
  setFilterCategory: Dispatch<SetStateAction<string>>;
  categories: Category[];
  priceHistory: PriceHistory | null;
  setPriceHistory: Dispatch<SetStateAction<PriceHistory | null>>;
  toggleSelect: (id: number) => void;
  startEdit: (sub: Subscription) => void;
  onPin: (id: number) => Promise<void>;
  showPriceHistory: (id: number) => Promise<void>;
  onActivate: (id: number) => Promise<void>;
  onPause: (id: number) => Promise<void>;
  onCancel: (id: number) => Promise<void>;
  markNextPaid: (subscriptionId: number) => Promise<void>;
  onDelete: (id: number) => Promise<void>;
  onBulkPause: () => Promise<void>;
  calendar: {
    month: string;
    days: Array<{
      date: string;
      total: number;
      events: Array<{ subscriptionId: number; name: string; amount: number; color: string }>;
    }>;
  } | null;
  templates: Array<{
    code: string;
    name: string;
    price: number;
    billingPeriod: string;
    categoryName: string;
    blurb: string;
  }>;
  applyTemplate: (code: string) => Promise<void>;
  form: {
    name: string;
    price: string;
    billingPeriod: string;
    nextBillingDate: string;
    categoryId: string;
    paymentMethodId: string;
  };
  setForm: Dispatch<
    SetStateAction<{
      name: string;
      price: string;
      billingPeriod: string;
      nextBillingDate: string;
      categoryId: string;
      paymentMethodId: string;
    }>
  >;
  editingId: number | null;
  setEditingId: Dispatch<SetStateAction<number | null>>;
  onCreate: (e: FormEvent) => Promise<void>;
  paymentMethods: PaymentMethod[];
  resetEditForm: () => void;
  invoiceText: string;
  setInvoiceText: Dispatch<SetStateAction<string>>;
  onParseInvoice: (e: FormEvent) => Promise<void>;
  parsed: ParsedInvoice | null;
  charges: Charge[];
  markPaid: (id: number) => Promise<void>;
  markChargePending: (id: number) => Promise<void>;
  recommend: () => Promise<void>;
  crisis: CrisisPlan | null;
  ai: AiRecommend | null;
  onSimulate: () => Promise<void>;
  simulation: Simulation | null;
  healthInfo: {
    score: number;
    factors: Array<{ label: string; impact: number; detail: string }>;
    tip: string;
  } | null;
  anomalies: Anomaly[];
  watchlist: {
    summary: string;
    potentialMonthlySaving: number;
    items: Array<{
      subscriptionId: number;
      name: string;
      category: string;
      monthly: number;
      cancelScore: number;
      recommendation: string;
      reason: string;
    }>;
  } | null;
  reminders: {
    summary: string;
    items: Array<{
      type: string;
      severity: string;
      subscriptionId: number;
      name: string;
      message: string;
      date: string;
    }>;
  } | null;
  renewals: {
    horizonDays: number;
    totalOutflow: number;
    tip: string;
    points: Array<{ date: string; dayTotal: number; cumulative: number }>;
  } | null;
  insights: Insights | null;
  chat: string;
  setChat: Dispatch<SetStateAction<string>>;
  onChat: (e: FormEvent) => Promise<void>;
  reply: string | null;
  engine: string | null;
  spaces: Space[];
  loadSettlement: (spaceId: number) => Promise<void>;
  settlement: Settlement | null;
  spaceName: string;
  setSpaceName: Dispatch<SetStateAction<string>>;
  createSpace: (e: FormEvent) => Promise<void>;
  inviteEmail: string;
  setInviteEmail: Dispatch<SetStateAction<string>>;
  inviteToHome: (e: FormEvent) => Promise<void>;
  downloadCsv: () => Promise<void>;
  downloadReport: () => Promise<void>;
  prefs: Preferences | null;
  setPrefs: (prefs: Preferences | null) => void;
  saveBudget: (e: FormEvent) => Promise<void>;
  budgetInput: string;
  setBudgetInput: Dispatch<SetStateAction<string>>;
  alertDaysInput: string;
  setAlertDaysInput: Dispatch<SetStateAction<string>>;
  goalInput: string;
  setGoalInput: Dispatch<SetStateAction<string>>;
  activity: Array<{ id: number; type: string; message: string; createdAt: string }>;
};

const DashboardContext = createContext<DashboardContextValue | null>(null);

export function DashboardProvider({
  value,
  children,
}: {
  value: DashboardContextValue;
  children: ReactNode;
}) {
  return <DashboardContext.Provider value={value}>{children}</DashboardContext.Provider>;
}

export function useDashboard(): DashboardContextValue {
  const ctx = useContext(DashboardContext);
  if (!ctx) {
    throw new Error("useDashboard must be used within DashboardProvider");
  }
  return ctx;
}