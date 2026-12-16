import { useCallback, useState } from "react";
import {
  api,
  type AlertItem,
  type Anomaly,
  type Category,
  type Charge,
  type Dashboard,
  type Insights,
  type PaymentMethod,
  type Preferences,
  type Space,
  type Subscription,
} from "../../../api/client";

type ActivityItem = { id: number; type: string; message: string; createdAt: string };

type CalendarState = {
  month: string;
  days: Array<{
    date: string;
    total: number;
    events: Array<{ subscriptionId: number; name: string; amount: number; color: string }>;
  }>;
} | null;

type HealthInfo = {
  score: number;
  factors: Array<{ label: string; impact: number; detail: string }>;
  tip: string;
} | null;

type Renewals = {
  horizonDays: number;
  totalOutflow: number;
  tip: string;
  points: Array<{ date: string; dayTotal: number; cumulative: number }>;
} | null;

type CategoryShare = {
  monthlyTotal: number;
  categories: Array<{
    category: string;
    color: string;
    amount: number;
    percent: number;
    count: number;
  }>;
} | null;

type Reminders = {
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

type Digest = {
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

type Watchlist = {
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

type SavingsGoalState = {
  goal: number;
  progress: number;
  percent: number;
  headroom: number;
  onTrack: boolean;
  tip: string;
} | null;

type TemplateRow = {
  code: string;
  name: string;
  price: number;
  billingPeriod: string;
  categoryName: string;
  blurb: string;
};

type Runway = {
  monthlySpend: number;
  budget: number;
  dailyBurn: number;
  daysLeft: number;
  status: string;
  tip: string;
} | null;

type Benchmark = {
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

export type UseDashboardDataOptions = {
  setError: (msg: string | null) => void;
  setBudgetInput: (v: string) => void;
  setAlertDaysInput: (v: string) => void;
  setGoalInput: (v: string) => void;
};

export function useDashboardData({
  setError,
  setBudgetInput,
  setAlertDaysInput,
  setGoalInput,
}: UseDashboardDataOptions) {
  const [dashboard, setDashboard] = useState<Dashboard | null>(null);
  const [subs, setSubs] = useState<Subscription[]>([]);
  const [prefs, setPrefs] = useState<Preferences | null>(null);
  const [digest, setDigest] = useState<Digest>(null);
  const [alerts, setAlerts] = useState<AlertItem[]>([]);
  const [categories, setCategories] = useState<Category[]>([]);
  const [anomalies, setAnomalies] = useState<Anomaly[]>([]);
  const [spaces, setSpaces] = useState<Space[]>([]);
  const [charges, setCharges] = useState<Charge[]>([]);
  const [insights, setInsights] = useState<Insights | null>(null);
  const [activity, setActivity] = useState<ActivityItem[]>([]);
  const [calendar, setCalendar] = useState<CalendarState>(null);
  const [healthInfo, setHealthInfo] = useState<HealthInfo>(null);
  const [renewals, setRenewals] = useState<Renewals>(null);
  const [categoryShare, setCategoryShare] = useState<CategoryShare>(null);
  const [reminders, setReminders] = useState<Reminders>(null);
  const [watchlist, setWatchlist] = useState<Watchlist>(null);
  const [savingsGoal, setSavingsGoal] = useState<SavingsGoalState>(null);
  const [templates, setTemplates] = useState<TemplateRow[]>([]);
  const [runway, setRunway] = useState<Runway>(null);
  const [benchmark, setBenchmark] = useState<Benchmark>(null);
  const [paymentMethods, setPaymentMethods] = useState<PaymentMethod[]>([]);

  const reload = useCallback(async () => {
    const soft = <T,>(p: Promise<T>) =>
      p.then(
        (v) => ({ ok: true as const, v }),
        () => ({ ok: false as const, v: undefined as T | undefined }),
      );

    const [dR, sR, prR, digR, alR] = await Promise.all([
      soft(api.dashboard()),
      soft(api.subscriptions()),
      soft(api.preferences()),
      soft(api.digest()),
      soft(api.alerts()),
    ]);
    const d = dR.ok ? dR.v : undefined;
    const s = sR.ok ? sR.v : undefined;
    const pr = prR.ok ? prR.v : undefined;
    const dig = digR.ok ? digR.v : undefined;
    const al = alR.ok ? alR.v : undefined;
    if (!d) {
      throw new Error("No se pudo cargar el radar. ¿Está abonva-api en :8080?");
    }
    setDashboard(d);
    if (s) setSubs(s);
    if (pr) {
      setPrefs(pr);
      setBudgetInput(String(pr.monthlyBudget));
      setAlertDaysInput(String(pr.alertDaysBefore));
      setGoalInput(String(pr.savingsGoal));
    }
    if (dig) setDigest(dig);
    if (al) setAlerts(al);

    const [
      cR,
      aR,
      spR,
      chR,
      insR,
      actR,
      calR,
      hbR,
      renR,
      catsR,
      remR,
      wlR,
      sgR,
      tplR,
      rwR,
      bmR,
      pmR,
    ] = await Promise.all([
      soft(api.categories()),
      soft(api.anomalies()),
      soft(api.spaces()),
      soft(api.charges()),
      soft(api.insights()),
      soft(api.activity()),
      soft(api.calendar()),
      soft(api.healthBreakdown()),
      soft(api.renewals(30)),
      soft(api.categoryShare()),
      soft(api.reminders()),
      soft(api.watchlist()),
      soft(api.savingsGoal()),
      soft(api.templates()),
      soft(api.runway()),
      soft(api.benchmark()),
      soft(api.paymentMethods()),
    ]);
    const c = cR.ok ? cR.v : undefined;
    const a = aR.ok ? aR.v : undefined;
    const sp = spR.ok ? spR.v : undefined;
    const ch = chR.ok ? chR.v : undefined;
    const ins = insR.ok ? insR.v : undefined;
    const act = actR.ok ? actR.v : undefined;
    const cal = calR.ok ? calR.v : undefined;
    const hb = hbR.ok ? hbR.v : undefined;
    const ren = renR.ok ? renR.v : undefined;
    const cats = catsR.ok ? catsR.v : undefined;
    const rem = remR.ok ? remR.v : undefined;
    const wl = wlR.ok ? wlR.v : undefined;
    const sg = sgR.ok ? sgR.v : undefined;
    const tpl = tplR.ok ? tplR.v : undefined;
    const rw = rwR.ok ? rwR.v : undefined;
    const bm = bmR.ok ? bmR.v : undefined;
    const pm = pmR.ok ? pmR.v : undefined;
    if (c) setCategories(c);
    if (a) setAnomalies(a);
    if (sp) setSpaces(sp);
    if (ch) setCharges(ch);
    if (ins) setInsights(ins);
    if (act) setActivity(act);
    if (cal) setCalendar(cal);
    if (hb) setHealthInfo(hb);
    if (ren) setRenewals(ren);
    if (cats) setCategoryShare(cats);
    if (rem) setReminders(rem);
    if (wl) setWatchlist(wl);
    if (sg) setSavingsGoal(sg);
    if (tpl) setTemplates(tpl);
    if (rw) setRunway(rw);
    if (bm) setBenchmark(bm);
    if (pm) setPaymentMethods(pm);

    const failed = [
      dR,
      sR,
      prR,
      digR,
      alR,
      cR,
      aR,
      spR,
      chR,
      insR,
      actR,
      calR,
      hbR,
      renR,
      catsR,
      remR,
      wlR,
      sgR,
      tplR,
      rwR,
      bmR,
      pmR,
    ].filter((r) => !r.ok).length;
    if (failed > 0) {
      setError(`Radar listo · ${failed} señal(es) secundaria(s) no respondieron`);
      window.setTimeout(() => setError(null), 4200);
    }
  }, [setError, setBudgetInput, setAlertDaysInput, setGoalInput]);

  return {
    dashboard,
    subs,
    prefs,
    setPrefs,
    digest,
    alerts,
    categories,
    anomalies,
    spaces,
    charges,
    insights,
    activity,
    calendar,
    healthInfo,
    renewals,
    categoryShare,
    reminders,
    watchlist,
    savingsGoal,
    setSavingsGoal,
    templates,
    runway,
    benchmark,
    paymentMethods,
    reload,
  };
}