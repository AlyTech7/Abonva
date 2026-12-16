import { useCallback, useEffect, useMemo, useState, type FormEvent } from "react";
import { Navigate } from "react-router-dom";
import {
  api,
  type AiRecommend,
  type AlertItem,
  type Anomaly,
  type Category,
  type Charge,
  type CrisisPlan,
  type Dashboard,
  type Insights,
  type ParsedInvoice,
  type PaymentMethod,
  type Preferences,
  type PriceHistory,
  type Settlement,
  type Simulation,
  type Space,
  type Subscription,
} from "../api/client";
import { useAuth } from "../auth/AuthContext";
import { AjustesSection } from "./dashboard/AjustesSection";
import { DashboardProvider, type DashboardContextValue } from "./dashboard/DashboardContext";
import { DashSidebar } from "./dashboard/DashSidebar";
import { HogarSection } from "./dashboard/HogarSection";
import { IntelSection } from "./dashboard/IntelSection";
import { RadarSection } from "./dashboard/RadarSection";
import { SubsSection } from "./dashboard/SubsSection";
import type { NavSection } from "./dashboard/types";
import {
  loadSetupChecklist,
  saveSetupChecklist,
  type SetupChecklist,
} from "./dashboard/setupChecklist";
import { money as fmtMoney } from "../lib/format";
import "./dashboard.css";
import "./dashboard-elevate.css";

function tomorrow() {
  const d = new Date();
  d.setDate(d.getDate() + 7);
  return d.toISOString().slice(0, 10);
}

export function DashboardPage() {
  const { token } = useAuth();

  useEffect(() => {
    document.documentElement.classList.add("abonva-app");
    return () => document.documentElement.classList.remove("abonva-app");
  }, []);

  const [dashboard, setDashboard] = useState<Dashboard | null>(null);
  const [subs, setSubs] = useState<Subscription[]>([]);
  const [categories, setCategories] = useState<Category[]>([]);
  const [paymentMethods, setPaymentMethods] = useState<PaymentMethod[]>([]);
  const [anomalies, setAnomalies] = useState<Anomaly[]>([]);
  const [alerts, setAlerts] = useState<AlertItem[]>([]);
  const [crisis, setCrisis] = useState<CrisisPlan | null>(null);
  const [spaces, setSpaces] = useState<Space[]>([]);
  const [prefs, setPrefs] = useState<Preferences | null>(null);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [budgetInput, setBudgetInput] = useState("180");
  const [alertDaysInput, setAlertDaysInput] = useState("3");
  const [goalInput, setGoalInput] = useState("45");
  const [ghost, setGhost] = useState(false);
  const [settlement, setSettlement] = useState<Settlement | null>(null);
  const [charges, setCharges] = useState<Charge[]>([]);
  const [insights, setInsights] = useState<Insights | null>(null);
  const [priceHistory, setPriceHistory] = useState<PriceHistory | null>(null);
  const [filterQuery, setFilterQuery] = useState("");
  const [filterStatus, setFilterStatus] = useState("ALL");
  const [filterCategory, setFilterCategory] = useState("ALL");
  const [spaceName, setSpaceName] = useState("Familia");
  const [inviteEmail, setInviteEmail] = useState("");
  const [ai, setAi] = useState<AiRecommend | null>(null);
  const [simulation, setSimulation] = useState<Simulation | null>(null);
  const [selected, setSelected] = useState<number[]>([]);
  const [chat, setChat] = useState("");
  const [reply, setReply] = useState<string | null>(null);
  const [engine, setEngine] = useState<string | null>(null);
  const [invoiceText, setInvoiceText] = useState(
    "Servicio Premium\nImporte: 12,99 EUR\nPróximo cobro: 2026-11-01\nFactura mensual",
  );
  const [parsed, setParsed] = useState<ParsedInvoice | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [activity, setActivity] = useState<
    Array<{ id: number; type: string; message: string; createdAt: string }>
  >([]);
  const [calendar, setCalendar] = useState<{
    month: string;
    days: Array<{
      date: string;
      total: number;
      events: Array<{ subscriptionId: number; name: string; amount: number; color: string }>;
    }>;
  } | null>(null);
  const [healthInfo, setHealthInfo] = useState<{
    score: number;
    factors: Array<{ label: string; impact: number; detail: string }>;
    tip: string;
  } | null>(null);
  const [renewals, setRenewals] = useState<{
    horizonDays: number;
    totalOutflow: number;
    tip: string;
    points: Array<{ date: string; dayTotal: number; cumulative: number }>;
  } | null>(null);
  const [categoryShare, setCategoryShare] = useState<{
    monthlyTotal: number;
    categories: Array<{
      category: string;
      color: string;
      amount: number;
      percent: number;
      count: number;
    }>;
  } | null>(null);
  const [reminders, setReminders] = useState<{
    summary: string;
    items: Array<{
      type: string;
      severity: string;
      subscriptionId: number;
      name: string;
      message: string;
      date: string;
    }>;
  } | null>(null);
  const [digest, setDigest] = useState<{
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
  } | null>(null);
  const [watchlist, setWatchlist] = useState<{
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
  } | null>(null);
  const [savingsGoal, setSavingsGoal] = useState<{
    goal: number;
    progress: number;
    percent: number;
    headroom: number;
    onTrack: boolean;
    tip: string;
  } | null>(null);
  const [templates, setTemplates] = useState<
    Array<{
      code: string;
      name: string;
      price: number;
      billingPeriod: string;
      categoryName: string;
      blurb: string;
    }>
  >([]);
  const [runway, setRunway] = useState<{
    monthlySpend: number;
    budget: number;
    dailyBurn: number;
    daysLeft: number;
    status: string;
    tip: string;
  } | null>(null);
  const [benchmark, setBenchmark] = useState<{
    yourMonthly: number;
    yourCount: number;
    peerMonthly: number;
    peerCount: number;
    delta: number;
    percentVsPeer: number;
    verdict: string;
    peerLabel: string;
    tip: string;
  } | null>(null);
  const [loadingAi, setLoadingAi] = useState(false);
  const [section, setSection] = useState<NavSection>("radar");
  const [setupChecklist, setSetupChecklist] = useState<SetupChecklist>(() => loadSetupChecklist());
  const [form, setForm] = useState({
    name: "",
    price: "9.99",
    billingPeriod: "MONTHLY",
    nextBillingDate: tomorrow(),
    categoryId: "",
    paymentMethodId: "",
  });

  const reload = useCallback(async () => {
    const soft = <T,>(p: Promise<T>) =>
      p.then(
        (v) => ({ ok: true as const, v }),
        () => ({ ok: false as const, v: undefined as T | undefined }),
      );

    // Primero lo crítico: pintar el radar al instante
    // (sin .map: conserva la tupla tipada de cada soft())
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

    // Luego el resto sin bloquear la UI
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
      dR, sR, prR, digR, alR,
      cR, aR, spR, chR, insR, actR, calR, hbR, renR, catsR, remR, wlR, sgR, tplR, rwR, bmR, pmR,
    ].filter((r) => !r.ok).length;
    if (failed > 0) {
      setError(`Radar listo · ${failed} señal(es) secundaria(s) no respondieron`);
      window.setTimeout(() => setError(null), 4200);
    }
  }, []);

  function flash(msg: string) {
    setSuccess(msg);
    setError(null);
    window.setTimeout(() => setSuccess(null), 3200);
  }

  function flashWithSavingsGoal(base: string, sg: typeof savingsGoal) {
    if (sg && sg.goal > 0) {
      flash(
        `${base} · meta ${sg.percent}% (${fmtMoney(sg.progress, ghost)} de ${fmtMoney(sg.goal, ghost)})`,
      );
    } else {
      flash(base);
    }
  }

  function dismissSetupChecklist() {
    setSetupChecklist((prev) => {
      const next = { ...prev, dismissed: true };
      saveSetupChecklist(next);
      return next;
    });
  }

  useEffect(() => {
    if (!prefs) return;
    setSetupChecklist((prev) => {
      const next: SetupChecklist = {
        ...prev,
        budgetDone: prev.budgetDone || prefs.monthlyBudget > 0,
        subsDone: prev.subsDone || subs.length > 0,
        alertsDone: prev.alertsDone || prefs.alertDaysBefore > 0,
      };
      // Si ya está todo hecho, ocultar solo — no tapar el radar
      if (next.budgetDone && next.subsDone && next.alertsDone) {
        next.dismissed = true;
      }
      if (
        next.budgetDone !== prev.budgetDone ||
        next.subsDone !== prev.subsDone ||
        next.alertsDone !== prev.alertsDone ||
        next.dismissed !== prev.dismissed
      ) {
        saveSetupChecklist(next);
      }
      return next;
    });
  }, [prefs, subs.length]);

  const filteredSubs = useMemo(() => {
    return subs.filter((s) => {
      const q = filterQuery.trim().toLowerCase();
      const matchQ = !q || s.name.toLowerCase().includes(q);
      const matchStatus = filterStatus === "ALL" || s.status === filterStatus;
      const matchCat = filterCategory === "ALL" || s.categoryName === filterCategory;
      return matchQ && matchStatus && matchCat;
    });
  }, [subs, filterQuery, filterStatus, filterCategory]);

  const criticalAlerts = useMemo(
    () => alerts.filter((a) => a.severity === "CRITICAL" || a.severity === "HIGH").slice(0, 3),
    [alerts],
  );

  const upcomingSlice = useMemo(() => dashboard?.upcoming.slice(0, 6) ?? [], [dashboard]);

  const categoryRows = useMemo(
    () =>
      categoryShare?.categories ??
      (dashboard?.byCategory.map((c) => ({
        category: c.category,
        color: c.color,
        amount: c.amount,
        percent: 0,
        count: 0,
      })) ??
        []),
    [categoryShare, dashboard],
  );

  const signalFillColor = useMemo(
    () =>
      dashboard && dashboard.budgetUsagePercent > 90
        ? "var(--danger)"
        : dashboard && dashboard.budgetUsagePercent > 70
          ? "var(--warn)"
          : "var(--signal)",
    [dashboard],
  );

  useEffect(() => {
    if (!token) return;
    let alive = true;
    (async () => {
      try {
        await reload();
      } catch (err) {
        if (!alive) return;
        setError(err instanceof Error ? err.message : "Error cargando datos");
      }
    })();
    return () => {
      alive = false;
    };
  }, [token, reload]);

  async function recommend() {
    setLoadingAi(true);
    setError(null);
    try {
      const rec = await api.recommendCuts();
      setAi(rec);
      setSelected(rec.cuts.map((c) => c.subscriptionId));
    } catch (err) {
      setError(err instanceof Error ? err.message : "IA no disponible");
    } finally {
      setLoadingAi(false);
    }
  }

  async function onChat(e: FormEvent) {
    e.preventDefault();
    if (!chat.trim()) return;
    setLoadingAi(true);
    try {
      const res = await api.chat(chat.trim());
      setReply(res.reply);
      setEngine(res.engine);
      setChat("");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Chat falló");
    } finally {
      setLoadingAi(false);
    }
  }

  async function onCreate(e: FormEvent) {
    e.preventDefault();
    setError(null);
    try {
      const payload = {
        name: form.name,
        price: Number(form.price),
        billingPeriod: form.billingPeriod,
        nextBillingDate: form.nextBillingDate,
        categoryId: form.categoryId ? Number(form.categoryId) : null,
        paymentMethodId: form.paymentMethodId ? Number(form.paymentMethodId) : null,
        status: "ACTIVE" as const,
      };
      if (editingId != null) {
        await api.updateSubscription(editingId, payload);
        flash("Suscripción actualizada");
      } else {
        await api.createSubscription(payload);
        flash("Suscripción añadida");
      }
      setEditingId(null);
      setForm((f) => ({
        ...f,
        name: "",
        price: "9.99",
        categoryId: "",
        paymentMethodId: "",
        nextBillingDate: tomorrow(),
      }));
      await reload();
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo guardar");
    }
  }

  function startEdit(sub: Subscription) {
    setEditingId(sub.id);
    setForm({
      name: sub.name,
      price: String(sub.price),
      billingPeriod: sub.billingPeriod,
      nextBillingDate: sub.nextBillingDate?.slice(0, 10) || tomorrow(),
      categoryId: sub.categoryId?.toString() ?? "",
      paymentMethodId: sub.paymentMethodId?.toString() ?? "",
    });
    setSection("subs");
  }

  function resetEditForm() {
    setEditingId(null);
    setForm((f) => ({
      ...f,
      name: "",
      price: "9.99",
      categoryId: "",
      paymentMethodId: "",
      nextBillingDate: tomorrow(),
    }));
  }

  async function onDelete(id: number) {
    try {
      await api.deleteSubscription(id);
      setSelected((prev) => prev.filter((x) => x !== id));
      await reload();
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo borrar");
    }
  }

  async function onPause(id: number) {
    try {
      await api.pauseSubscription(id);
      await reload();
      const sg = await api.savingsGoal();
      setSavingsGoal(sg);
      flashWithSavingsGoal("Suscripción pausada", sg);
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo pausar");
    }
  }

  async function onBulkPause() {
    if (!selected.length) {
      setError("Selecciona suscripciones para pausar");
      return;
    }
    try {
      const count = selected.length;
      await api.bulkPause(selected);
      setSelected([]);
      await reload();
      flash(`Pausadas ${count} suscripciones`);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Pausa en lote falló");
    }
  }

  async function onActivate(id: number) {
    try {
      await api.activateSubscription(id);
      await reload();
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo activar");
    }
  }

  async function onCancel(id: number) {
    try {
      await api.cancelSubscription(id);
      await reload();
      const sg = await api.savingsGoal();
      setSavingsGoal(sg);
      flashWithSavingsGoal("Suscripción cancelada", sg);
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo cancelar");
    }
  }

  async function markNextPaid(subscriptionId: number) {
    try {
      await api.markNextPaid(subscriptionId);
      await reload();
      const sg = await api.savingsGoal();
      setSavingsGoal(sg);
      flashWithSavingsGoal("Próximo cobro marcado como pagado", sg);
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo marcar el cobro");
    }
  }

  async function loadSettlement(spaceId: number) {
    try {
      setSettlement(await api.settlement(spaceId));
    } catch (err) {
      setError(err instanceof Error ? err.message : "Liquidación falló");
    }
  }

  async function markPaid(id: number) {
    try {
      await api.markChargePaid(id);
      await reload();
      flash("Cobro marcado como pagado y fecha avanzada");
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo marcar como pagado");
    }
  }

  async function markChargePending(id: number) {
    try {
      await api.markChargePending(id);
      await reload();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Error");
    }
  }

  async function showPriceHistory(id: number) {
    try {
      setPriceHistory(await api.priceHistory(id));
    } catch (err) {
      setError(err instanceof Error ? err.message : "Historial no disponible");
    }
  }

  async function onPin(id: number) {
    try {
      await api.togglePin(id);
      await reload();
      flash("Preferido actualizado");
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo fijar");
    }
  }

  async function onSimulate() {
    if (!selected.length) {
      setError("Selecciona al menos una suscripción para simular");
      return;
    }
    try {
      setSimulation(await api.simulateCancel(selected));
    } catch (err) {
      setError(err instanceof Error ? err.message : "Simulación falló");
    }
  }

  async function onParseInvoice(e: FormEvent) {
    e.preventDefault();
    try {
      const result = await api.parseInvoice(invoiceText);
      setParsed(result);
      setForm({
        name: result.name,
        price: String(result.price),
        billingPeriod: result.billingPeriod,
        nextBillingDate: result.nextBillingDate,
        categoryId:
          categories.find((c) => c.name.toLowerCase() === result.categoryHint.toLowerCase())?.id.toString() ??
          "",
        paymentMethodId: "",
      });
    } catch (err) {
      setError(err instanceof Error ? err.message : "Parseo falló");
    }
  }

  function toggleSelect(id: number) {
    setSelected((prev) => (prev.includes(id) ? prev.filter((x) => x !== id) : [...prev, id]));
  }

  async function saveBudget(e: FormEvent) {
    e.preventDefault();
    if (!prefs) return;
    try {
      const updated = await api.updatePreferences({
        ...prefs,
        monthlyBudget: Number(budgetInput),
        alertDaysBefore: Number(alertDaysInput),
        savingsGoal: Number(goalInput),
        aiConsent: prefs.aiConsent ?? false,
      });
      setPrefs(updated);
      flash("Preferencias guardadas");
      await reload();
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo guardar presupuesto");
    }
  }

  async function applyTemplate(code: string) {
    try {
      const created = await api.applyTemplate(code);
      flash(`Plantilla añadida: ${created.name}`);
      await reload();
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo aplicar plantilla");
    }
  }

  async function createSpace(e: FormEvent) {
    e.preventDefault();
    try {
      await api.createSpace(spaceName, "HOME");
      await reload();
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo crear espacio");
    }
  }

  async function inviteToHome(e: FormEvent) {
    e.preventDefault();
    const home = spaces.find((s) => s.kind === "HOME") ?? spaces[0];
    if (!home) {
      setError("Crea un espacio primero");
      return;
    }
    try {
      await api.addSpaceMember(home.id, inviteEmail, "EDITOR", 50);
      await reload();
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo invitar");
    }
  }

  async function downloadCsv() {
    try {
      await api.download("/api/export/subscriptions.csv", "abonva-subscriptions.csv");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Export CSV falló");
    }
  }

  async function downloadReport() {
    try {
      await api.download("/api/export/report.txt", "abonva-report.txt");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Export informe falló");
    }
  }

  async function runCrisis() {
    setLoadingAi(true);
    setError(null);
    try {
      const plan = await api.crisisPlan();
      setCrisis(plan);
      setSelected(plan.steps.map((s) => s.subscriptionId));
    } catch (err) {
      setError(err instanceof Error ? err.message : "Modo crisis falló");
    } finally {
      setLoadingAi(false);
    }
  }

  const dashboardContextValue = useMemo((): DashboardContextValue => {
    return {
      section,
      setSection,
      ghost,
      setGhost,
      loadingAi,
      dashboard,
      digest,
      runCrisis,
      upcomingSlice,
      signalFillColor,
      runway,
      benchmark,
      savingsGoal,
      criticalAlerts,
      alerts,
      categoryShare,
      categoryRows,
      reload,
      setError,
      setSuccess,
      filteredSubs,
      subs,
      selected,
      filterQuery,
      setFilterQuery,
      filterStatus,
      setFilterStatus,
      filterCategory,
      setFilterCategory,
      categories,
      priceHistory,
      setPriceHistory,
      toggleSelect,
      startEdit,
      onPin,
      showPriceHistory,
      onActivate,
      onPause,
      onCancel,
      markNextPaid,
      onDelete,
      onBulkPause,
      calendar,
      templates,
      applyTemplate,
      form,
      setForm,
      editingId,
      setEditingId,
      onCreate,
      paymentMethods,
      resetEditForm,
      invoiceText,
      setInvoiceText,
      onParseInvoice,
      parsed,
      charges,
      markPaid,
      markChargePending,
      recommend,
      crisis,
      ai,
      onSimulate,
      simulation,
      healthInfo,
      anomalies,
      watchlist,
      reminders,
      renewals,
      insights,
      chat,
      setChat,
      onChat,
      reply,
      engine,
      spaces,
      loadSettlement,
      settlement,
      spaceName,
      setSpaceName,
      createSpace,
      inviteEmail,
      setInviteEmail,
      inviteToHome,
      downloadCsv,
      downloadReport,
      prefs,
      setPrefs,
      saveBudget,
      budgetInput,
      setBudgetInput,
      alertDaysInput,
      setAlertDaysInput,
      goalInput,
      setGoalInput,
      activity,
    };
  }, [
    section,
    ghost,
    loadingAi,
    dashboard,
    digest,
    upcomingSlice,
    signalFillColor,
    runway,
    benchmark,
    savingsGoal,
    criticalAlerts,
    alerts,
    categoryShare,
    categoryRows,
    filteredSubs,
    subs,
    selected,
    filterQuery,
    filterStatus,
    filterCategory,
    categories,
    priceHistory,
    calendar,
    templates,
    form,
    editingId,
    paymentMethods,
    invoiceText,
    parsed,
    charges,
    crisis,
    ai,
    simulation,
    healthInfo,
    anomalies,
    watchlist,
    reminders,
    renewals,
    insights,
    chat,
    reply,
    engine,
    spaces,
    settlement,
    spaceName,
    inviteEmail,
    prefs,
    budgetInput,
    alertDaysInput,
    goalInput,
    activity,
  ]);

  if (!token) return <Navigate to="/login" replace />;

  return (
    <DashboardProvider value={dashboardContextValue}>
      <div className="dash">
        <DashSidebar />

        <main className="dash-main">
          {error && <p className="banner-error">{error}</p>}
          {success && <p className="banner-ok">{success}</p>}

          {!setupChecklist.dismissed && (
            <section className="setup-banner" aria-label="Primeros pasos">
              <div className="setup-banner-head">
                <strong>Configura Abonva en 3 pasos</strong>
                <button type="button" className="btn-ghost tiny" onClick={dismissSetupChecklist}>
                  Ocultar
                </button>
              </div>
              <ul className="setup-checklist">
                <li className={setupChecklist.budgetDone ? "done" : ""}>
                  <span>Presupuesto mensual</span>
                  {!setupChecklist.budgetDone && (
                    <button type="button" className="link-ok" onClick={() => setSection("ajustes")}>
                      Ir a ajustes
                    </button>
                  )}
                </li>
                <li className={setupChecklist.subsDone ? "done" : ""}>
                  <span>Al menos una suscripción</span>
                  {!setupChecklist.subsDone && (
                    <button type="button" className="link-ok" onClick={() => setSection("subs")}>
                      Añadir
                    </button>
                  )}
                </li>
                <li className={setupChecklist.alertsDone ? "done" : ""}>
                  <span>Avisos antes del cobro</span>
                  {!setupChecklist.alertsDone && (
                    <button type="button" className="link-ok" onClick={() => setSection("ajustes")}>
                      Configurar alertas
                    </button>
                  )}
                </li>
              </ul>
            </section>
          )}

          {!dashboard ? (
            <p className="loading-radar">Sincronizando radar…</p>
          ) : (
            <>
              {section === "radar" && <RadarSection />}
              {section === "subs" && <SubsSection />}
              {section === "intel" && <IntelSection />}
              {section === "hogar" && <HogarSection />}
              {section === "ajustes" && <AjustesSection />}
            </>
          )}
        </main>
      </div>
    </DashboardProvider>
  );
}