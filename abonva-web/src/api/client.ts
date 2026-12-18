export const AUTH_CLEARED_EVENT = "abonva:unauthorized";

export function clearAuthStorage() {
  localStorage.removeItem("abonva_token");
  localStorage.removeItem("abonva_user");
}

export type Health = {
  service: string;
  version: string;
  status: string;
};

function resolveApiUrl(): string {
  const envUrl = (import.meta.env.VITE_API_URL as string | undefined)?.trim();
  if (envUrl) return envUrl;

  if (import.meta.env.PROD) {
    const msg =
      "[Abonva] VITE_API_URL no está configurada. En producción debes definir la URL pública de la API al construir (ej. VITE_API_URL=https://api.tudominio.com).";
    console.error(msg);
    throw new Error(msg);
  }

  if (typeof window !== "undefined") {
    const host = window.location.hostname;
    if (host && host !== "localhost" && host !== "127.0.0.1") {
      const protocol = window.location.protocol === "https:" ? "https" : "http";
      return `${protocol}://${host}:8080`;
    }
  }
  return "http://localhost:8080";
}

const API_URL = resolveApiUrl();

export type User = { id: number; email: string; displayName: string };

export type Subscription = {
  id: number;
  name: string;
  price: number;
  billingPeriod: string;
  nextBillingDate: string;
  categoryName: string;
  categoryColor: string;
  categoryId: number | null;
  paymentMethodId: number | null;
  paymentMethodLabel: string | null;
  spaceId: number | null;
  status: string;
  notes: string | null;
  monthlyEquivalent: number;
  pinned: boolean;
};

export type Category = { id: number; name: string; color: string };
export type PaymentMethod = { id: number; label: string; brand: string; lastFour: string | null };

export type Dashboard = {
  monthlySpend: number;
  yearlySpend: number;
  monthlyBudget: number;
  budgetUsagePercent: number;
  healthScore: number;
  upcoming: Array<{
    subscriptionId: number;
    name: string;
    price: number;
    date: string;
    categoryName: string;
    daysUntil: number;
  }>;
  byCategory: Array<{ category: string; color: string; amount: number }>;
  forecast: Array<{ label: string; amount: number }>;
};

export type CutRecommendation = {
  subscriptionId: number;
  name: string;
  monthlySaving: number;
  reason: string;
  priority: number;
};

export type AiRecommend = {
  cuts: CutRecommendation[];
  summary: string;
  potentialMonthlySaving: number;
  engine?: string;
};

export type Anomaly = {
  type: string;
  severity: string;
  subscriptionId: number | null;
  label: string;
  message: string;
};

export type Simulation = {
  currentMonthly: number;
  afterMonthly: number;
  monthlySaving: number;
  yearlySaving: number;
  budgetUsageAfterPercent: number;
  cancelledNames: string[];
  narrative: string;
};

export type ParsedInvoice = {
  name: string;
  price: number;
  billingPeriod: string;
  nextBillingDate: string;
  categoryHint: string;
  confidence: number;
};

export type SpaceMember = {
  id: number;
  userId: number;
  email: string;
  displayName: string;
  role: string;
  status?: string;
  sharePercent: number;
};

export type PendingInvite = {
  spaceId: number;
  spaceName: string;
  membershipId: number;
  email: string;
  displayName: string;
  status: string;
};

export type Space = {
  id: number;
  name: string;
  kind: string;
  ownerId: number;
  ownerName: string;
  members: SpaceMember[];
  sharedMonthlyEstimate: number;
};

export type Preferences = {
  currency: string;
  alertDaysBefore: number;
  monthlyBudget: number;
  savingsGoal: number;
  aiConsent: boolean;
};

export type PriceRise = {
  subscriptionId: number;
  name: string;
  previousPrice: number;
  currentPrice: number;
  increase: number;
  increasePercent: number;
  detectedAt: string;
};

export type Wrapped = {
  year: number;
  totalSpent: number;
  subscriptionCount: number;
  topCategory: string;
  topCategorySpend: number;
  mostExpensive: string;
  mostExpensiveMonthly: number;
  shareText: string;
};

export type CancelGuide = {
  service: string;
  cancelUrl: string;
  steps: string[];
  letterTemplate: string;
};

export type AlertItem = {
  subscriptionId: number;
  name: string;
  date: string;
  daysUntil: number;
  severity: string;
  message: string;
};

export type CrisisStep = {
  subscriptionId: number;
  name: string;
  monthlySaving: number;
  action: string;
  reason: string;
};

export type CrisisPlan = {
  currentMonthly: number;
  budget: number;
  overflow: number;
  afterMonthly: number;
  totalSaving: number;
  underBudget: boolean;
  summary: string;
  steps: CrisisStep[];
};

export type Settlement = {
  spaceId: number;
  spaceName: string;
  totalMonthly: number;
  members: SpaceMember[];
  transfers: Array<{
    fromMember: string;
    toMember: string;
    amount: number;
    detail: string;
  }>;
  narrative: string;
};

export type Charge = {
  id: number;
  subscriptionId: number;
  subscriptionName: string;
  chargeDate: string;
  amount: number;
  status: string;
};

export type PriceHistory = {
  subscriptionId: number;
  name: string;
  points: Array<{ recordedAt: string; price: number }>;
};

export type Insights = {
  monthlySpend: number;
  yearlySpend: number;
  annualOpportunities: Array<{
    subscriptionId: number;
    name: string;
    monthlyCost: number;
    yearlyIfMonthly: number;
    yearlyPlanEstimate: number;
    potentialSaving: number;
    worthSwitching: boolean;
  }>;
  summary: string;
};

export type SubscriptionInput = {
  name: string;
  price: number;
  billingPeriod: string;
  nextBillingDate: string;
  categoryId?: number | null;
  paymentMethodId?: number | null;
  spaceId?: number | null;
  status?: string;
  notes?: string | null;
};

export type BankDetected = {
  merchant: string;
  typicalAmount: number;
  occurrences: number;
  lastSeen: string;
  nextLikelyDate: string;
};

function authHeaders(): HeadersInit {
  const token = localStorage.getItem("abonva_token");
  return token
    ? { Authorization: `Bearer ${token}`, "Content-Type": "application/json" }
    : { "Content-Type": "application/json" };
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const res = await fetch(`${API_URL}${path}`, {
    ...init,
    headers: { ...authHeaders(), ...(init?.headers ?? {}) },
  });
  if (res.status === 401) {
    clearAuthStorage();
    window.dispatchEvent(new Event(AUTH_CLEARED_EVENT));
    throw new Error("Sesión expirada. Vuelve a iniciar sesión.");
  }
  if (!res.ok) {
    let message = `Error ${res.status}`;
    try {
      const body = await res.json();
      message = body.detail ?? body.message ?? body.error ?? message;
    } catch {
      /* ignore */
    }
    throw new Error(message);
  }
  if (res.status === 204) return undefined as T;
  return res.json() as Promise<T>;
}

export const api = {
  health: () => request<Health>("/api/health"),
  login: (email: string, password: string) =>
    request<{ token: string; user: User }>("/api/auth/login", {
      method: "POST",
      body: JSON.stringify({ email, password }),
    }),
  register: (email: string, password: string, displayName: string) =>
    request<{ token: string; user: User }>("/api/auth/register", {
      method: "POST",
      body: JSON.stringify({ email, password, displayName }),
    }),
  loginGoogle: (idToken: string) =>
    request<{ token: string; user: User }>("/api/auth/google", {
      method: "POST",
      body: JSON.stringify({ idToken }),
    }),
  dashboard: () => request<Dashboard>("/api/dashboard"),
  subscriptions: () => request<Subscription[]>("/api/subscriptions"),
  categories: () => request<Category[]>("/api/categories"),
  paymentMethods: () => request<PaymentMethod[]>("/api/payment-methods"),
  createSubscription: (body: SubscriptionInput) =>
    request<Subscription>("/api/subscriptions", {
      method: "POST",
      body: JSON.stringify(body),
    }),
  updateSubscription: (id: number, body: SubscriptionInput) =>
    request<Subscription>(`/api/subscriptions/${id}`, {
      method: "PUT",
      body: JSON.stringify(body),
    }),
  deleteSubscription: (id: number) =>
    request<void>(`/api/subscriptions/${id}`, { method: "DELETE" }),
  pauseSubscription: (id: number) =>
    request<Subscription>(`/api/subscriptions/${id}/pause`, { method: "POST", body: "{}" }),
  activateSubscription: (id: number) =>
    request<Subscription>(`/api/subscriptions/${id}/activate`, { method: "POST", body: "{}" }),
  cancelSubscription: (id: number) =>
    request<Subscription>(`/api/subscriptions/${id}/cancel`, { method: "POST", body: "{}" }),
  markNextPaid: (subscriptionId: number) =>
    request<Charge>(`/api/subscriptions/${subscriptionId}/mark-next-paid`, {
      method: "POST",
      body: "{}",
    }),
  settlement: (spaceId: number) => request<Settlement>(`/api/spaces/${spaceId}/settlement`),
  charges: () => request<Charge[]>("/api/charges"),
  markChargePaid: (id: number) =>
    request<Charge>(`/api/charges/${id}/paid`, { method: "POST", body: "{}" }),
  markChargePending: (id: number) =>
    request<Charge>(`/api/charges/${id}/pending`, { method: "POST", body: "{}" }),
  priceHistory: (id: number) => request<PriceHistory>(`/api/subscriptions/${id}/price-history`),
  insights: () => request<Insights>("/api/insights"),
  priceRises: () =>
    request<{ rises: PriceRise[]; summary: string }>("/api/insights/price-rises"),
  cancelGuides: () => request<CancelGuide[]>("/api/cancel-guides"),
  wrapped: (year?: number) =>
    request<Wrapped>(`/api/wrapped${year ? `?year=${year}` : ""}`),
  exportAccount: async () => {
    const res = await fetch(`${API_URL}/api/account/export`, { headers: authHeaders() });
    if (!res.ok) throw new Error("No se pudo exportar");
    return res.blob();
  },
  deleteAccount: () => request<void>("/api/account", { method: "DELETE" }),
  activity: () =>
    request<Array<{ id: number; type: string; message: string; createdAt: string }>>("/api/activity"),
  bulkPause: (ids: number[]) =>
    request<Subscription[]>("/api/subscriptions/bulk-pause", {
      method: "POST",
      body: JSON.stringify({ ids }),
    }),
  anomalies: () => request<Anomaly[]>("/api/anomalies"),
  recommendCuts: () =>
    request<AiRecommend>("/api/ai/recommend-cuts", { method: "POST", body: "{}" }),
  chat: (message: string) =>
    request<{ reply: string; engine: string }>("/api/ai/chat", {
      method: "POST",
      body: JSON.stringify({ message }),
    }),
  simulateCancel: (subscriptionIds: number[]) =>
    request<Simulation>("/api/simulate/cancel", {
      method: "POST",
      body: JSON.stringify({ subscriptionIds }),
    }),
  parseInvoice: (text: string) =>
    request<ParsedInvoice>("/api/ai/parse-invoice", {
      method: "POST",
      body: JSON.stringify({ text }),
    }),
  spaces: () => request<Space[]>("/api/spaces"),
  spaceInvites: () => request<PendingInvite[]>("/api/spaces/invites"),
  createSpace: (name: string, kind: string) =>
    request<Space>("/api/spaces", {
      method: "POST",
      body: JSON.stringify({ name, kind }),
    }),
  addSpaceMember: (
    spaceId: number,
    email: string,
    role: string,
    sharePercent: number,
  ) =>
    request<Space>(`/api/spaces/${spaceId}/members`, {
      method: "POST",
      body: JSON.stringify({ email, role, sharePercent }),
    }),
  acceptSpaceInvite: (spaceId: number) =>
    request<Space>(`/api/spaces/${spaceId}/accept`, { method: "POST", body: "{}" }),
  declineSpaceInvite: (spaceId: number) =>
    request<void>(`/api/spaces/${spaceId}/decline`, { method: "POST", body: "{}" }),
  previewBankCsv: (csv: string) =>
    request<BankDetected[]>("/api/import/bank-csv/preview", {
      method: "POST",
      body: JSON.stringify({ csv }),
    }),
  importBankCsv: (csv: string) =>
    request<Subscription[]>("/api/import/bank-csv", {
      method: "POST",
      body: JSON.stringify({ csv }),
    }),
  preferences: () => request<Preferences>("/api/preferences"),
  updatePreferences: (body: Preferences) =>
    request<Preferences>("/api/preferences", {
      method: "PUT",
      body: JSON.stringify(body),
    }),
  alerts: () => request<AlertItem[]>("/api/alerts"),
  crisisPlan: () =>
    request<CrisisPlan>("/api/crisis/plan", { method: "POST", body: "{}" }),
  togglePin: (id: number) =>
    request<Subscription>(`/api/subscriptions/${id}/pin`, { method: "POST", body: "{}" }),
  calendar: (year?: number, month?: number) => {
    const q = year && month ? `?year=${year}&month=${month}` : "";
    return request<{
      month: string;
      days: Array<{
        date: string;
        total: number;
        events: Array<{ subscriptionId: number; name: string; amount: number; color: string }>;
      }>;
    }>(`/api/calendar${q}`);
  },
  healthBreakdown: () =>
    request<{
      score: number;
      factors: Array<{ label: string; impact: number; detail: string }>;
      tip: string;
    }>("/api/health-breakdown"),
  renewals: (days = 30) =>
    request<{
      horizonDays: number;
      totalOutflow: number;
      tip: string;
      points: Array<{ date: string; dayTotal: number; cumulative: number }>;
    }>(`/api/analytics/renewals?days=${days}`),
  categoryShare: () =>
    request<{
      monthlyTotal: number;
      categories: Array<{
        category: string;
        color: string;
        amount: number;
        percent: number;
        count: number;
      }>;
    }>("/api/analytics/categories"),
  reminders: () =>
    request<{
      summary: string;
      items: Array<{
        type: string;
        severity: string;
        subscriptionId: number;
        name: string;
        message: string;
        date: string;
      }>;
    }>("/api/reminders"),
  digest: () =>
    request<{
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
    }>("/api/digest"),
  watchlist: () =>
    request<{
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
    }>("/api/watchlist"),
  savingsGoal: () =>
    request<{
      goal: number;
      progress: number;
      percent: number;
      headroom: number;
      onTrack: boolean;
      tip: string;
    }>("/api/savings-goal"),
  templates: () =>
    request<
      Array<{
        code: string;
        name: string;
        price: number;
        billingPeriod: string;
        categoryName: string;
        blurb: string;
      }>
    >("/api/templates"),
  applyTemplate: (code: string) =>
    request<Subscription>(`/api/templates/${code}/apply`, { method: "POST", body: "{}" }),
  runway: () =>
    request<{
      monthlySpend: number;
      budget: number;
      dailyBurn: number;
      daysLeft: number;
      status: string;
      tip: string;
    }>("/api/runway"),
  benchmark: () =>
    request<{
      yourMonthly: number;
      yourCount: number;
      peerMonthly: number;
      peerCount: number;
      delta: number;
      percentVsPeer: number;
      verdict: string;
      peerLabel: string;
      tip: string;
    }>("/api/benchmark"),
  async download(path: string, filename: string) {
    const res = await fetch(`${API_URL}${path}`, { headers: authHeaders() });
    if (!res.ok) throw new Error(`Error ${res.status}`);
    const blob = await res.blob();
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = filename;
    a.click();
    URL.revokeObjectURL(url);
  },
};
