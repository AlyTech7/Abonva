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
import {
  euro,
  kindLabel,
  money,
  roleLabel,
  severityLabel,
  statusLabel,
} from "../lib/format";
import { ImportBankPanel } from "./dashboard/ImportBankPanel";
import "./dashboard.css";
import "./dashboard-elevate.css";

function tomorrow() {
  const d = new Date();
  d.setDate(d.getDate() + 7);
  return d.toISOString().slice(0, 10);
}

type NavSection = "radar" | "subs" | "intel" | "hogar" | "ajustes";

export function DashboardPage() {
  const { token, user, logout } = useAuth();

  useEffect(() => {
    document.documentElement.classList.add("valo-app");
    return () => document.documentElement.classList.remove("valo-app");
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
  const [form, setForm] = useState({
    name: "",
    price: "9.99",
    billingPeriod: "MONTHLY",
    nextBillingDate: tomorrow(),
    categoryId: "",
    paymentMethodId: "",
  });

  const reload = useCallback(async () => {
    const [d, s, c, a, sp, pr, al, ch, ins, act, cal, hb, ren, cats, rem, dig, wl, sg, tpl, rw, bm, pm] =
      await Promise.all([
        api.dashboard(),
        api.subscriptions(),
        api.categories(),
        api.anomalies(),
        api.spaces(),
        api.preferences(),
        api.alerts(),
        api.charges(),
        api.insights(),
        api.activity(),
        api.calendar(),
        api.healthBreakdown(),
        api.renewals(30),
        api.categoryShare(),
        api.reminders(),
        api.digest(),
        api.watchlist(),
        api.savingsGoal(),
        api.templates(),
        api.runway(),
        api.benchmark(),
        api.paymentMethods(),
      ]);
    setDashboard(d);
    setSubs(s);
    setCategories(c);
    setAnomalies(a);
    setSpaces(sp);
    setPrefs(pr);
    setAlerts(al);
    setCharges(ch);
    setInsights(ins);
    setActivity(act);
    setCalendar(cal);
    setHealthInfo(hb);
    setRenewals(ren);
    setCategoryShare(cats);
    setReminders(rem);
    setDigest(dig);
    setWatchlist(wl);
    setSavingsGoal(sg);
    setTemplates(tpl);
    setRunway(rw);
    setBenchmark(bm);
    setPaymentMethods(pm);
    setBudgetInput(String(pr.monthlyBudget));
    setAlertDaysInput(String(pr.alertDaysBefore));
    setGoalInput(String(pr.savingsGoal));
  }, []);

  function flash(msg: string) {
    setSuccess(msg);
    setError(null);
    window.setTimeout(() => setSuccess(null), 3200);
  }

  const filteredSubs = useMemo(() => {
    return subs.filter((s) => {
      const q = filterQuery.trim().toLowerCase();
      const matchQ = !q || s.name.toLowerCase().includes(q);
      const matchStatus = filterStatus === "ALL" || s.status === filterStatus;
      const matchCat = filterCategory === "ALL" || s.categoryName === filterCategory;
      return matchQ && matchStatus && matchCat;
    });
  }, [subs, filterQuery, filterStatus, filterCategory]);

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

  if (!token) return <Navigate to="/login" replace />;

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
      flash("Suscripción pausada");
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
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo cancelar");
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
      await api.download("/api/export/subscriptions.csv", "valo-subscriptions.csv");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Export CSV falló");
    }
  }

  async function downloadReport() {
    try {
      await api.download("/api/export/report.txt", "valo-report.txt");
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

  const nav: Array<{ id: NavSection; label: string; hint: string }> = [
    { id: "radar", label: "Radar", hint: "Visión general" },
    { id: "subs", label: "Suscripciones", hint: "Lista y altas" },
    { id: "intel", label: "Inteligencia", hint: "IA y señales" },
    { id: "hogar", label: "Hogar", hint: "Espacios" },
    { id: "ajustes", label: "Ajustes", hint: "Presupuesto" },
  ];

  const criticalAlerts = alerts.filter((a) => a.severity === "CRITICAL" || a.severity === "HIGH").slice(0, 3);
  const upcomingSlice = dashboard?.upcoming.slice(0, 6) ?? [];
  const categoryRows =
    categoryShare?.categories ??
    (dashboard?.byCategory.map((c) => ({
      category: c.category,
      color: c.color,
      amount: c.amount,
      percent: 0,
      count: 0,
    })) ??
      []);
  const signalFillColor =
    dashboard && dashboard.budgetUsagePercent > 90
      ? "var(--danger)"
      : dashboard && dashboard.budgetUsagePercent > 70
        ? "var(--warn)"
        : "var(--signal)";

  return (
    <div className="dash">
      <aside className="side">
        <div>
          <p className="display brand">VALO</p>
          <p className="side-kicker">Signal Finance</p>
        </div>
        <nav aria-label="Secciones">
          {nav.map((item) => (
            <button
              key={item.id}
              type="button"
              className={section === item.id ? "nav-active" : undefined}
              onClick={() => setSection(item.id)}
            >
              <strong>{item.label}</strong>
              <span>{item.hint}</span>
            </button>
          ))}
        </nav>
        <div className="side-foot">
          <strong>{user?.displayName}</strong>
          <button type="button" className="btn-ghost tiny" onClick={() => setGhost((g) => !g)}>
            {ghost ? "Mostrar importes" : "Modo pánico"}
          </button>
          <button type="button" className="btn-ghost tiny" onClick={logout}>
            Salir
          </button>
        </div>
      </aside>

      <main className="dash-main">
        {error && <p className="banner-error">{error}</p>}
        {success && <p className="banner-ok">{success}</p>}

        {!dashboard ? (
          <p className="loading-radar">Sincronizando radar…</p>
        ) : (
          <>
            {section === "radar" && (
              <>
                <header className="dash-header">
                  <div>
                    <p className="eyebrow">Gasto recurrente este mes</p>
                    <h1 className="money-hero mono">{money(dashboard.monthlySpend, ghost)}</h1>
                    <p className="muted">
                      Anual {money(dashboard.yearlySpend, ghost)} · presupuesto{" "}
                      {money(dashboard.monthlyBudget, ghost)}
                    </p>
                  </div>
                  <div className="health">
                    <div
                      className="health-ring"
                      style={{
                        background: `conic-gradient(var(--signal) ${dashboard.healthScore * 3.6}deg, var(--line) 0)`,
                      }}
                    >
                      <span className="mono">{dashboard.healthScore}</span>
                    </div>
                    <p className="health-label">Health score</p>
                  </div>
                </header>

                <section className="signal-block" aria-label="Uso de presupuesto">
                  <div className="signal-meta">
                    <span>Señal de presupuesto</span>
                    <span className="mono">{dashboard.budgetUsagePercent}%</span>
                  </div>
                  <div className="signal-track">
                    <div
                      className="signal-fill"
                      style={{
                        width: `${Math.min(dashboard.budgetUsagePercent, 100)}%`,
                        background: signalFillColor,
                      }}
                    />
                  </div>
                </section>

                <section className="signal-card" aria-label="Digest">
                  {digest ? (
                    <>
                      <p className="digest-headline">{digest.headline}</p>
                      <p className="muted">{digest.action}</p>
                    </>
                  ) : (
                    <p className="empty-state">Digest aún no disponible. El radar sigue activo.</p>
                  )}
                  <div className="quick-rail">
                    <button type="button" className="btn-signal" onClick={() => setSection("intel")}>
                      Ver inteligencia
                    </button>
                    <button type="button" className="btn-ghost" onClick={() => setSection("subs")}>
                      Gestionar suscripciones
                    </button>
                    <button type="button" className="btn-ghost" onClick={runCrisis} disabled={loadingAi}>
                      Plan de choque
                    </button>
                  </div>
                </section>

                <section className="radar-board" aria-label="Próximos cobros">
                  <div className="radar-board-head">
                    <h2>Radar de cobros</h2>
                    <span className="muted">{dashboard.upcoming.length} en horizonte</span>
                  </div>
                  {upcomingSlice.length === 0 ? (
                    <p className="empty-state">Sin cobros próximos. Radar limpio.</p>
                  ) : (
                    <div className="radar-timeline">
                      {upcomingSlice.map((u) => (
                        <div key={`${u.subscriptionId}-${u.date}`} className="radar-blip">
                          <span className="dot" />
                          <strong>{u.name}</strong>
                          <em>{u.daysUntil <= 0 ? "hoy" : `en ${u.daysUntil}d`}</em>
                          <span className="mono">{money(u.price, ghost)}</span>
                        </div>
                      ))}
                    </div>
                  )}
                </section>

                <details className="more-signals">
                  <summary>Más señales · runway, alertas y previsión</summary>

                  <section className="grid-3">
                    {runway && (
                      <article className="stat-tile">
                        <span className="muted">Runway</span>
                        <strong className="mono">{runway.daysLeft}d</strong>
                        <em>{runway.tip}</em>
                      </article>
                    )}
                    {benchmark && (
                      <article className="stat-tile">
                        <span className="muted">Vs peer</span>
                        <strong className="mono">{benchmark.percentVsPeer}%</strong>
                        <em>{benchmark.tip}</em>
                      </article>
                    )}
                    {savingsGoal && (
                      <article className="stat-tile">
                        <span className="muted">Meta ahorro</span>
                        <strong className="mono">{savingsGoal.percent}%</strong>
                        <em>{savingsGoal.tip}</em>
                      </article>
                    )}
                  </section>

                  <section className="grid-2" style={{ marginTop: "1rem" }}>
                    <article className="panel">
                      <div className="panel-head">
                        <h2>Alertas prioritarias</h2>
                        <span className="muted">{criticalAlerts.length || alerts.length}</span>
                      </div>
                      <div className="anomaly-list">
                        {(criticalAlerts.length ? criticalAlerts : alerts.slice(0, 3)).map((a) => (
                          <div
                            key={`${a.subscriptionId}-${a.date}`}
                            className={`anomaly ${a.severity.toLowerCase()}`}
                          >
                            <strong>{a.name}</strong>
                            <span className="sev">{severityLabel(a.severity)}</span>
                            <p>{a.message}</p>
                          </div>
                        ))}
                        {alerts.length === 0 && (
                          <p className="empty-state">Sin alertas en ventana. Radar limpio.</p>
                        )}
                      </div>
                    </article>

                    <article className="panel">
                      <div className="panel-head">
                        <h2>Previsión</h2>
                      </div>
                      <div className="forecast">
                        {dashboard.forecast.map((f) => (
                          <div key={f.label} className="forecast-item">
                            <span className="muted">{f.label}</span>
                            <strong className="mono">{money(f.amount, ghost)}</strong>
                            <div className="bar">
                              <i
                                style={{
                                  width: `${Math.min(
                                    (f.amount / (dashboard.forecast[2]?.amount || 1)) * 100,
                                    100,
                                  )}%`,
                                }}
                              />
                            </div>
                          </div>
                        ))}
                      </div>
                    </article>
                  </section>

                  <section className="panel" style={{ marginTop: "1rem" }}>
                    <div className="panel-head">
                      <h2>Categorías</h2>
                      <span className="mono">{money(categoryShare?.monthlyTotal ?? 0, ghost)}</span>
                    </div>
                    <div className="share-list">
                      {categoryRows.slice(0, 5).map((c) => (
                        <div key={c.category} className="share-row">
                          <div className="share-meta">
                            <i style={{ background: c.color }} />
                            <strong>{c.category}</strong>
                            {c.percent > 0 && <span className="muted">{c.percent}%</span>}
                          </div>
                          <div className="share-track">
                            <b
                              style={{
                                width: `${c.percent || 40}%`,
                                background: c.color,
                              }}
                            />
                          </div>
                          <span className="mono">{money(c.amount, ghost)}</span>
                        </div>
                      ))}
                      {categoryRows.length === 0 && (
                        <p className="empty-state">Sin desglose por categoría todavía.</p>
                      )}
                    </div>
                  </section>
                </details>
              </>
            )}

            {section === "subs" && (
              <>
                <div className="view-head">
                  <div>
                    <p className="eyebrow">Gestión</p>
                    <h1>Suscripciones</h1>
                    <p>Busca, filtra, pausa o añade con plantillas. Una sola lista clara.</p>
                  </div>
                  <div className="actions">
                    <button type="button" className="btn-ghost tiny" onClick={onBulkPause}>
                      Pausar seleccionadas ({selected.length})
                    </button>
                  </div>
                </div>

                <ImportBankPanel
                  onImported={async () => {
                    await reload();
                  }}
                  onError={setError}
                  onOk={setSuccess}
                />

                <section className="panel">
                  <div className="panel-head">
                    <h2>Listado</h2>
                    <span className="muted">
                      {filteredSubs.length}/{subs.length}
                    </span>
                  </div>
                  <div className="filters">
                    <input
                      placeholder="Buscar servicio…"
                      value={filterQuery}
                      onChange={(e) => setFilterQuery(e.target.value)}
                    />
                    <select value={filterStatus} onChange={(e) => setFilterStatus(e.target.value)}>
                      <option value="ALL">Todos los estados</option>
                      <option value="ACTIVE">Activa</option>
                      <option value="TRIAL">Prueba</option>
                      <option value="PAUSED">Pausada</option>
                      <option value="CANCELLED">Cancelada</option>
                    </select>
                    <select value={filterCategory} onChange={(e) => setFilterCategory(e.target.value)}>
                      <option value="ALL">Todas las categorías</option>
                      {categories.map((c) => (
                        <option key={c.id} value={c.name}>
                          {c.name}
                        </option>
                      ))}
                    </select>
                  </div>
                  {priceHistory && (
                    <div className="sim-box">
                      <p>
                        Historial de <strong>{priceHistory.name}</strong>
                      </p>
                      <p className="mono">
                        {priceHistory.points.map((p) => `${money(p.price, ghost)}`).join(" → ") || "Sin puntos"}
                      </p>
                      <button type="button" className="btn-ghost tiny" onClick={() => setPriceHistory(null)}>
                        Cerrar
                      </button>
                    </div>
                  )}
                  <div className="table">
                    <div className="tr head">
                      <span />
                      <span>Servicio</span>
                      <span>Categoría</span>
                      <span>Próximo</span>
                      <span>Mensual</span>
                      <span>Acciones</span>
                    </div>
                    {filteredSubs.length === 0 && (
                      <p className="empty-state">No hay suscripciones con estos filtros.</p>
                    )}
                    {filteredSubs.map((s) => (
                      <div className="tr" key={s.id}>
                        <input
                          type="checkbox"
                          checked={selected.includes(s.id)}
                          onChange={() => toggleSelect(s.id)}
                          aria-label={`Seleccionar ${s.name}`}
                        />
                        <strong>
                          {s.pinned ? "★ " : ""}
                          {s.name}
                          <em className={`status-pill ${s.status.toLowerCase()}`}>
                            {statusLabel(s.status)}
                          </em>
                        </strong>
                        <span style={{ color: s.categoryColor }}>{s.categoryName}</span>
                        <span className="mono">{s.nextBillingDate}</span>
                        <span className="mono">{money(s.monthlyEquivalent, ghost)}</span>
                        <details className="row-menu">
                          <summary>Acciones</summary>
                          <div className="menu-panel">
                            <button type="button" onClick={() => startEdit(s)}>
                              Editar
                            </button>
                            <button type="button" onClick={() => onPin(s.id)}>
                              {s.pinned ? "Desfijar" : "Fijar"}
                            </button>
                            <button type="button" onClick={() => showPriceHistory(s.id)}>
                              Precios
                            </button>
                            {s.status === "PAUSED" || s.status === "CANCELLED" ? (
                              <button type="button" onClick={() => onActivate(s.id)}>
                                Activar
                              </button>
                            ) : (
                              <button type="button" onClick={() => onPause(s.id)}>
                                Pausar
                              </button>
                            )}
                            {s.status !== "CANCELLED" && (
                              <button type="button" onClick={() => onCancel(s.id)}>
                                Cancelar
                              </button>
                            )}
                            <button type="button" className="danger" onClick={() => onDelete(s.id)}>
                              Borrar
                            </button>
                          </div>
                        </details>
                      </div>
                    ))}
                  </div>
                </section>

                <section className="panel">
                  <div className="panel-head">
                    <h2>Calendario {calendar?.month ?? ""}</h2>
                    <span className="muted">{calendar?.days.length ?? 0} días con cobro</span>
                  </div>
                  <div className="cal-grid">
                    {(calendar?.days ?? []).map((day) => (
                      <div key={day.date} className="cal-day">
                        <strong className="mono">{day.date.slice(8)}</strong>
                        <span className="mono">{money(day.total, ghost)}</span>
                        <ul>
                          {day.events.map((ev) => (
                            <li key={ev.subscriptionId} style={{ color: ev.color }}>
                              {ev.name}
                            </li>
                          ))}
                        </ul>
                      </div>
                    ))}
                    {(calendar?.days.length ?? 0) === 0 && (
                      <p className="empty-state">No hay cobros programados este mes.</p>
                    )}
                  </div>
                </section>

                <section className="grid-2">
                  <article className="panel">
                    <div className="panel-head">
                      <h2>Alta rápida</h2>
                    </div>
                    <p className="section-lead">Elige plantilla o crea manualmente.</p>
                    {templates.length > 0 && (
                      <div className="template-grid">
                        {templates.map((t) => (
                          <button
                            key={t.code}
                            type="button"
                            className="template-chip"
                            onClick={() => applyTemplate(t.code)}
                          >
                            <strong>{t.name}</strong>
                            <span className="mono">{money(t.price, ghost)}</span>
                            <em>{t.blurb}</em>
                          </button>
                        ))}
                      </div>
                    )}
                    <form className="create-form" onSubmit={onCreate}>
                      <input
                        placeholder="Nombre"
                        value={form.name}
                        onChange={(e) => setForm({ ...form, name: e.target.value })}
                        required
                      />
                      <input
                        type="number"
                        step="0.01"
                        min="0"
                        value={form.price}
                        onChange={(e) => setForm({ ...form, price: e.target.value })}
                        required
                      />
                      <select
                        value={form.billingPeriod}
                        onChange={(e) => setForm({ ...form, billingPeriod: e.target.value })}
                      >
                        <option value="WEEKLY">Semanal</option>
                        <option value="MONTHLY">Mensual</option>
                        <option value="QUARTERLY">Trimestral</option>
                        <option value="YEARLY">Anual</option>
                      </select>
                      <input
                        type="date"
                        value={form.nextBillingDate}
                        onChange={(e) => setForm({ ...form, nextBillingDate: e.target.value })}
                        required
                      />
                      <select
                        value={form.categoryId}
                        onChange={(e) => setForm({ ...form, categoryId: e.target.value })}
                      >
                        <option value="">Sin categoría</option>
                        {categories.map((c) => (
                          <option key={c.id} value={c.id}>
                            {c.name}
                          </option>
                        ))}
                      </select>
                      <select
                        value={form.paymentMethodId}
                        onChange={(e) => setForm({ ...form, paymentMethodId: e.target.value })}
                      >
                        <option value="">Sin método de pago</option>
                        {paymentMethods.map((pm) => (
                          <option key={pm.id} value={pm.id}>
                            {pm.label}
                            {pm.lastFour ? ` ····${pm.lastFour}` : ""}
                          </option>
                        ))}
                      </select>
                      <button className="btn-signal" type="submit">
                        {editingId != null ? "Guardar cambios" : "Añadir"}
                      </button>
                      {editingId != null && (
                        <button
                          className="btn-ghost"
                          type="button"
                          onClick={() => {
                            setEditingId(null);
                            setForm((f) => ({
                              ...f,
                              name: "",
                              price: "9.99",
                              categoryId: "",
                              paymentMethodId: "",
                              nextBillingDate: tomorrow(),
                            }));
                          }}
                        >
                          Cancelar edición
                        </button>
                      )}
                    </form>
                  </article>

                  <article className="panel">
                    <div className="panel-head">
                      <h2>Parser + cobros</h2>
                    </div>
                    <form className="create-form" onSubmit={onParseInvoice}>
                      <textarea
                        rows={4}
                        value={invoiceText}
                        onChange={(e) => setInvoiceText(e.target.value)}
                        placeholder="Pega el texto de un email/factura"
                      />
                      <button className="btn-ghost" type="submit">
                        Extraer datos
                      </button>
                    </form>
                    {parsed && (
                      <p className="muted">
                        Detectado: <strong>{parsed.name}</strong> · {euro(parsed.price)} ·{" "}
                        {Math.round(parsed.confidence * 100)}% — revisa y pulsa Añadir.
                      </p>
                    )}
                    <div className="anomaly-list">
                      {charges.slice(0, 5).map((c) => (
                        <div key={c.id} className={`anomaly ${c.status === "PAID" ? "ok" : "warn"}`}>
                          <strong>
                            {c.subscriptionName} · {money(c.amount, ghost)}
                          </strong>
                          <span className="sev">{statusLabel(c.status)}</span>
                          <p>
                            {c.chargeDate}{" "}
                            {c.status === "PAID" ? (
                              <button
                                type="button"
                                className="btn-ghost tiny"
                                onClick={async () => {
                                  try {
                                    await api.markChargePending(c.id);
                                    await reload();
                                  } catch (err) {
                                    setError(err instanceof Error ? err.message : "Error");
                                  }
                                }}
                              >
                                Marcar pendiente
                              </button>
                            ) : null}
                            {c.status !== "PAID" && (
                              <button type="button" className="link-ok" onClick={() => markPaid(c.id)}>
                                Marcar pagado
                              </button>
                            )}
                          </p>
                        </div>
                      ))}
                      {charges.length === 0 && (
                        <p className="empty-state">Sin cobros registrados aún.</p>
                      )}
                    </div>
                  </article>
                </section>
              </>
            )}

            {section === "intel" && (
              <>
                <div className="view-head">
                  <div>
                    <p className="eyebrow">Decisiones</p>
                    <h1>Inteligencia</h1>
                    <p>Señales, recortes y copiloto. Primero mira, luego actúa.</p>
                  </div>
                  <div className="actions">
                    <button type="button" className="btn-signal" onClick={recommend} disabled={loadingAi}>
                      {loadingAi ? "Analizando…" : "¿Qué puedo cortar?"}
                    </button>
                    <button type="button" className="btn-ghost" onClick={runCrisis} disabled={loadingAi}>
                      Modo crisis
                    </button>
                  </div>
                </div>

                {(crisis || ai) && (
                  <section className="panel intel-hero">
                    <div className="panel-head">
                      <h2>{crisis ? "Plan de crisis" : "Recortes recomendados"}</h2>
                      <button type="button" className="btn-ghost tiny" onClick={onSimulate}>
                        Simular selección ({selected.length})
                      </button>
                    </div>
                    {crisis && (
                      <div className="cuts">
                        <p className="ai-summary">{crisis.summary}</p>
                        <p className="mono save">
                          Ahorro {euro(crisis.totalSaving)}/mes → {euro(crisis.afterMonthly)}
                        </p>
                        {crisis.steps.map((step) => (
                          <div key={step.subscriptionId} className="cut-card">
                            <div>
                              <strong>
                                {step.name} <em className="action-tag">{step.action}</em>
                              </strong>
                              <p>{step.reason}</p>
                            </div>
                            <span className="mono save">{euro(step.monthlySaving)}</span>
                          </div>
                        ))}
                      </div>
                    )}
                    {ai && (
                      <div className="cuts">
                        <p className="ai-summary">{ai.summary}</p>
                        <p className="mono save">Ahorro potencial {euro(ai.potentialMonthlySaving)}/mes</p>
                        {ai.cuts.map((cut) => (
                          <div key={cut.subscriptionId} className="cut-card">
                            <div>
                              <strong>{cut.name}</strong>
                              <p>{cut.reason}</p>
                            </div>
                            <span className="mono save">{euro(cut.monthlySaving)}</span>
                          </div>
                        ))}
                      </div>
                    )}
                    {simulation && (
                      <div className="sim-box">
                        <p>{simulation.narrative}</p>
                        <p className="mono save">
                          {euro(simulation.monthlySaving)}/mes · {euro(simulation.yearlySaving)}/año
                        </p>
                      </div>
                    )}
                  </section>
                )}

                {healthInfo && (
                  <section className="panel">
                    <div className="panel-head">
                      <h2>Salud financiera</h2>
                      <span className="mono">{healthInfo.score}</span>
                    </div>
                    <p className="muted">{healthInfo.tip}</p>
                    <div className="anomaly-list">
                      {healthInfo.factors.map((f) => (
                        <div key={f.label} className="anomaly medium">
                          <strong>{f.label}</strong>
                          <span className="sev">{f.impact} pts</span>
                          <p>{f.detail}</p>
                        </div>
                      ))}
                    </div>
                  </section>
                )}

                <section className="grid-2">
                  <article className="panel">
                    <div className="panel-head">
                      <h2>Anomalías</h2>
                      <span className="muted">{anomalies.length}</span>
                    </div>
                    <div className="anomaly-list">
                      {anomalies.length === 0 && (
                        <p className="empty-state">Sin anomalías detectadas.</p>
                      )}
                      {anomalies.map((a, idx) => (
                        <div key={`${a.type}-${a.label}-${idx}`} className={`anomaly ${a.severity.toLowerCase()}`}>
                          <strong>{a.label}</strong>
                          <span className="sev">{severityLabel(a.severity)}</span>
                          <p>{a.message}</p>
                        </div>
                      ))}
                    </div>
                  </article>

                  <article className="panel">
                    <div className="panel-head">
                      <h2>Watchlist</h2>
                      <span className="mono">{money(watchlist?.potentialMonthlySaving ?? 0, ghost)}</span>
                    </div>
                    <p className="muted">{watchlist?.summary}</p>
                    <div className="watch-list">
                      {(watchlist?.items ?? []).slice(0, 6).map((w) => (
                        <div key={w.subscriptionId} className="watch-row">
                          <strong>
                            {w.name} · {w.recommendation}
                          </strong>
                          <span className="mono">{w.cancelScore}</span>
                          <span className="muted">
                            {w.category} · {money(w.monthly, ghost)}
                          </span>
                        </div>
                      ))}
                      {(watchlist?.items.length ?? 0) === 0 && (
                        <p className="empty-state">Watchlist vacía por ahora.</p>
                      )}
                    </div>
                  </article>
                </section>

                {reminders && reminders.items.length > 0 && (
                  <section className="panel">
                    <div className="panel-head">
                      <h2>Recordatorios</h2>
                      <span className="muted">{reminders.summary}</span>
                    </div>
                    <div className="anomaly-list">
                      {reminders.items.slice(0, 6).map((r) => (
                        <div
                          key={`${r.type}-${r.subscriptionId}-${r.date}`}
                          className={`anomaly ${r.severity.toLowerCase()}`}
                        >
                          <strong>
                            {r.name} · {r.type}
                          </strong>
                          <span className="sev">{severityLabel(r.severity)}</span>
                          <p>{r.message}</p>
                        </div>
                      ))}
                    </div>
                  </section>
                )}

                <section className="grid-2">
                  <article className="panel">
                    <div className="panel-head">
                      <h2>Curva 30 días</h2>
                      <span className="mono">{money(renewals?.totalOutflow ?? 0, ghost)}</span>
                    </div>
                    <p className="muted">{renewals?.tip}</p>
                    <div className="renewal-curve">
                      {(renewals?.points ?? [])
                        .filter((p) => p.dayTotal > 0)
                        .slice(0, 10)
                        .map((p) => (
                          <div key={p.date} className="renewal-bar">
                            <i
                              style={{
                                height: `${Math.max(
                                  8,
                                  (p.dayTotal / Math.max(renewals?.totalOutflow || 1, 1)) * 100,
                                )}%`,
                              }}
                            />
                            <span className="mono">{p.date.slice(5)}</span>
                            <em className="mono">{money(p.dayTotal, ghost)}</em>
                          </div>
                        ))}
                    </div>
                    {(renewals?.points.filter((p) => p.dayTotal > 0).length ?? 0) === 0 && (
                      <p className="empty-state">Sin salidas previstas en 30 días.</p>
                    )}
                  </article>

                  <article className="panel">
                    <div className="panel-head">
                      <h2>Insights anual</h2>
                    </div>
                    {insights ? (
                      <>
                        <p className="ai-summary">{insights.summary}</p>
                        <div className="cuts">
                          {insights.annualOpportunities
                            .filter((o) => o.worthSwitching)
                            .map((o) => (
                              <div key={o.subscriptionId} className="cut-card">
                                <div>
                                  <strong>{o.name}</strong>
                                  <p>
                                    Mensual {money(o.yearlyIfMonthly, ghost)}/año → anual{" "}
                                    {money(o.yearlyPlanEstimate, ghost)}
                                  </p>
                                </div>
                                <span className="mono save">-{money(o.potentialSaving, ghost)}</span>
                              </div>
                            ))}
                          {insights.annualOpportunities.filter((o) => o.worthSwitching).length === 0 && (
                            <p className="empty-state">Sin candidatos fuertes a plan anual.</p>
                          )}
                        </div>
                      </>
                    ) : (
                      <p className="empty-state">Sin insights todavía.</p>
                    )}
                  </article>
                </section>

                <section className="panel">
                  <div className="panel-head">
                    <h2>Copiloto IA</h2>
                    {!crisis && !ai && (
                      <button type="button" className="btn-ghost tiny" onClick={onSimulate}>
                        Simular selección ({selected.length})
                      </button>
                    )}
                  </div>
                  {!crisis && !ai && (
                    <p className="empty-state">
                      Pulsa «¿Qué puedo cortar?» o «Modo crisis» para generar recortes.
                    </p>
                  )}
                  {simulation && !crisis && !ai && (
                    <div className="sim-box">
                      <p>{simulation.narrative}</p>
                      <p className="mono save">
                        {euro(simulation.monthlySaving)}/mes · {euro(simulation.yearlySaving)}/año
                      </p>
                    </div>
                  )}
                  <form className="chat-form" onSubmit={onChat}>
                    <input
                      value={chat}
                      onChange={(e) => setChat(e.target.value)}
                      placeholder="Pregunta: ¿puedo permitirme Disney+?"
                    />
                    <button className="btn-ghost" type="submit" disabled={loadingAi}>
                      Enviar
                    </button>
                  </form>
                  {reply && (
                    <p className="ai-reply">
                      {engine && <span className="engine">{engine}</span>}
                      {reply}
                    </p>
                  )}
                </section>
              </>
            )}

            {section === "hogar" && (
              <>
                <div className="view-head">
                  <div>
                    <p className="eyebrow">Compartido</p>
                    <h1>Hogar</h1>
                    <p>Espacios, miembros y liquidación del mes.</p>
                  </div>
                </div>
                <section className="panel">
                  <div className="panel-head">
                    <h2>Espacios</h2>
                    <span className="muted">{spaces.length}</span>
                  </div>
                  <div className="space-list">
                    {spaces.length === 0 && (
                      <p className="empty-state">Crea un espacio HOME para empezar a compartir.</p>
                    )}
                    {spaces.map((sp) => (
                      <div key={sp.id} className="space-card">
                        <strong>
                          {sp.name} <em className="action-tag">{kindLabel(sp.kind)}</em>
                        </strong>
                        <p>
                          Owner {sp.ownerName} · estimado {money(sp.sharedMonthlyEstimate, ghost)}/mes
                        </p>
                        <p>
                          {sp.members
                            .map((m) => `${m.displayName} (${roleLabel(m.role)} ${m.sharePercent}%)`)
                            .join(" · ")}
                        </p>
                        {sp.kind === "HOME" && (
                          <button type="button" className="btn-ghost tiny" onClick={() => loadSettlement(sp.id)}>
                            Liquidar mes
                          </button>
                        )}
                      </div>
                    ))}
                  </div>
                  {settlement && (
                    <div className="sim-box">
                      <p>{settlement.narrative}</p>
                      {settlement.transfers.map((t, i) => (
                        <p key={i} className="mono save">
                          {t.fromMember} → {t.toMember}: {money(t.amount, ghost)} ({t.detail})
                        </p>
                      ))}
                    </div>
                  )}
                  <form className="create-form tight" onSubmit={createSpace}>
                    <input
                      value={spaceName}
                      onChange={(e) => setSpaceName(e.target.value)}
                      placeholder="Nombre espacio"
                      required
                    />
                    <button className="btn-ghost" type="submit">
                      Crear HOME
                    </button>
                  </form>
                  <form className="create-form tight" onSubmit={inviteToHome}>
                    <input
                      type="email"
                      value={inviteEmail}
                      onChange={(e) => setInviteEmail(e.target.value)}
                      placeholder="email miembro"
                      required
                    />
                    <button className="btn-ghost" type="submit">
                      Invitar
                    </button>
                  </form>
                </section>
              </>
            )}

            {section === "ajustes" && (
              <>
                <div className="view-head">
                  <div>
                    <p className="eyebrow">Control</p>
                    <h1>Ajustes</h1>
                    <p>Presupuesto, meta, exports y actividad reciente.</p>
                  </div>
                  <div className="actions">
                    <button type="button" className="btn-ghost tiny" onClick={downloadCsv}>
                      CSV
                    </button>
                    <button type="button" className="btn-ghost tiny" onClick={downloadReport}>
                      Informe
                    </button>
                  </div>
                </div>

                <section className="grid-2">
                  <article className="panel">
                    <div className="panel-head">
                      <h2>Preferencias</h2>
                      <span className="muted">{prefs?.currency ?? "EUR"}</span>
                    </div>
                    <form className="create-form" onSubmit={saveBudget}>
                      <label className="muted">
                        Tope mensual (EUR)
                        <input
                          type="number"
                          min="0"
                          step="1"
                          value={budgetInput}
                          onChange={(e) => setBudgetInput(e.target.value)}
                        />
                      </label>
                      <label className="muted">
                        Aviso (días antes)
                        <input
                          type="number"
                          min="0"
                          max="30"
                          value={alertDaysInput}
                          onChange={(e) => setAlertDaysInput(e.target.value)}
                        />
                      </label>
                      <label className="muted">
                        Meta de ahorro (EUR/mes)
                        <input
                          type="number"
                          min="0"
                          step="1"
                          value={goalInput}
                          onChange={(e) => setGoalInput(e.target.value)}
                        />
                      </label>
                      {savingsGoal && (
                        <div className="goal-box">
                          <div className="signal-meta">
                            <span>{savingsGoal.onTrack ? "En meta" : "Fuera de meta"}</span>
                            <span className="mono">{savingsGoal.percent}%</span>
                          </div>
                          <div className="signal-track">
                            <div
                              className="signal-fill"
                              style={{
                                width: `${savingsGoal.percent}%`,
                                background: savingsGoal.onTrack ? "var(--signal)" : "var(--warn)",
                              }}
                            />
                          </div>
                          <p className="muted tiny-note">{savingsGoal.tip}</p>
                        </div>
                      )}
                      <button className="btn-signal" type="submit">
                        Guardar
                      </button>
                    </form>
                  </article>

                  <article className="panel">
                    <div className="panel-head">
                      <h2>Actividad</h2>
                      <span className="muted">{activity.length}</span>
                    </div>
                    <div className="anomaly-list">
                      {activity.length === 0 && (
                        <p className="empty-state">Aún no hay eventos.</p>
                      )}
                      {activity.slice(0, 10).map((ev) => (
                        <div key={ev.id} className="anomaly medium">
                          <strong>{ev.type}</strong>
                          <span className="sev">{new Date(ev.createdAt).toLocaleString("es-ES")}</span>
                          <p>{ev.message}</p>
                        </div>
                      ))}
                    </div>
                  </article>
                </section>
              </>
            )}
          </>
        )}
      </main>
    </div>
  );
}
