import { useState } from "react";
import {
  api,
  type CancelGuide,
  type CrisisStep,
  type PriceRise,
  type Wrapped,
} from "../../api/client";
import { euro, money, severityLabel } from "../../lib/format";
import { useDashboard } from "./DashboardContext";
import { engineHumanLabel } from "./engineLabels";

type IntelTab = "hoy" | "explorar";

function crisisPrimaryAction(step: CrisisStep, onPause: (id: number) => void, onCancel: (id: number) => void) {
  if (step.action === "PAUSAR" || step.action === "BAJAR_PLAN") {
    void onPause(step.subscriptionId);
    return;
  }
  void onCancel(step.subscriptionId);
}

function crisisCtaLabel(step: CrisisStep) {
  if (step.action === "PAUSAR") return "Pausar";
  if (step.action === "BAJAR_PLAN") return "Pausar y revisar plan";
  if (step.action === "CANCELAR_PRUEBA") return "Cancelar prueba";
  return "Cancelar";
}

export function IntelSection() {
  const {
    loadingAi,
    recommend,
    runCrisis,
    crisis,
    ai,
    onSimulate,
    simulation,
    selected,
    healthInfo,
    anomalies,
    watchlist,
    ghost,
    reminders,
    renewals,
    insights,
    chat,
    setChat,
    onChat,
    reply,
    engine,
    setError,
    onPause,
    onCancel,
  } = useDashboard();
  const [tab, setTab] = useState<IntelTab>("hoy");
  const [wrapped, setWrapped] = useState<Wrapped | null>(null);
  const [priceRises, setPriceRises] = useState<PriceRise[]>([]);
  const [guides, setGuides] = useState<CancelGuide[]>([]);
  const [extraLoading, setExtraLoading] = useState(false);

  async function loadExtras() {
    setExtraLoading(true);
    try {
      const [w, rises, g] = await Promise.all([
        api.wrapped(),
        api.priceRises(),
        api.cancelGuides(),
      ]);
      setWrapped(w);
      setPriceRises(rises.rises);
      setGuides(g);
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudieron cargar insights");
    } finally {
      setExtraLoading(false);
    }
  }

  return (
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

      <nav className="section-tabs" aria-label="Vista inteligencia">
        <button
          type="button"
          className={tab === "hoy" ? "section-tab section-tab-active" : "section-tab"}
          onClick={() => setTab("hoy")}
        >
          Hoy
        </button>
        <button
          type="button"
          className={tab === "explorar" ? "section-tab section-tab-active" : "section-tab"}
          onClick={() => setTab("explorar")}
        >
          Explorar
        </button>
      </nav>

      {tab === "hoy" && (
        <>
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
                        <div className="cut-actions">
                          <button
                            type="button"
                            className="btn-signal tiny"
                            onClick={() => crisisPrimaryAction(step, onPause, onCancel)}
                          >
                            {crisisCtaLabel(step)}
                          </button>
                          {step.action !== "CANCELAR_PRUEBA" && step.action !== "REVISAR_CANCELAR" && (
                            <button
                              type="button"
                              className="btn-ghost tiny"
                              onClick={() => onCancel(step.subscriptionId)}
                            >
                              Cancelar
                            </button>
                          )}
                        </div>
                      </div>
                      <span className="mono save">{euro(step.monthlySaving)}</span>
                    </div>
                  ))}
                </div>
              )}
              {ai && (
                <div className="cuts">
                  {engineHumanLabel(ai.engine) && (
                    <p className="muted tiny-note">
                      Motor: {engineHumanLabel(ai.engine)}
                    </p>
                  )}
                  <p className="ai-summary">{ai.summary}</p>
                  <p className="mono save">Ahorro potencial {euro(ai.potentialMonthlySaving)}/mes</p>
                  {ai.cuts.map((cut) => (
                    <div key={cut.subscriptionId} className="cut-card">
                      <div>
                        <strong>{cut.name}</strong>
                        <p>{cut.reason}</p>
                        <div className="cut-actions">
                          <button
                            type="button"
                            className="btn-ghost tiny"
                            onClick={() => onPause(cut.subscriptionId)}
                          >
                            Pausar
                          </button>
                          <button
                            type="button"
                            className="btn-signal tiny"
                            onClick={() => onCancel(cut.subscriptionId)}
                          >
                            Cancelar
                          </button>
                        </div>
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
                {anomalies.length === 0 && <p className="empty-state">Sin anomalías detectadas.</p>}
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

          {!crisis && !ai && (
            <section className="panel">
              <p className="empty-state">Pulsa «¿Qué puedo cortar?» o «Modo crisis» para ver acciones de hoy.</p>
            </section>
          )}
        </>
      )}

      {tab === "explorar" && (
        <>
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
              <button type="button" className="btn-ghost tiny" onClick={onSimulate}>
                Simular selección ({selected.length})
              </button>
            </div>
            {simulation && (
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
                {engineHumanLabel(engine) && (
                  <span className="engine">{engineHumanLabel(engine)}</span>
                )}
                {reply}
              </p>
            )}
          </section>

          <section className="panel">
            <div className="panel-head">
              <h2>Wrapped · subidas · guías</h2>
              <button
                type="button"
                className="btn-ghost tiny"
                onClick={() => void loadExtras()}
                disabled={extraLoading}
              >
                {extraLoading ? "Cargando…" : "Cargar"}
              </button>
            </div>
            {wrapped && (
              <div className="sim-box">
                <p>{wrapped.shareText}</p>
                <p className="mono">
                  {wrapped.year}: {money(wrapped.totalSpent, ghost)} · top {wrapped.topCategory} ·{" "}
                  {wrapped.mostExpensive}
                </p>
              </div>
            )}
            {priceRises.length > 0 && (
              <div className="cuts">
                {priceRises.map((r) => (
                  <div key={r.subscriptionId} className="cut-card">
                    <div>
                      <strong>{r.name}</strong>
                      <p>
                        {euro(r.previousPrice)} → {euro(r.currentPrice)} (+{r.increasePercent.toFixed(1)}%)
                      </p>
                    </div>
                  </div>
                ))}
              </div>
            )}
            {guides.length > 0 && (
              <div className="cuts">
                {guides.slice(0, 4).map((g) => (
                  <div key={g.service} className="cut-card">
                    <div>
                      <strong>{g.service}</strong>
                      <p>{g.steps.slice(0, 2).join(" · ")}</p>
                      <a href={g.cancelUrl} target="_blank" rel="noreferrer">
                        Cancelar
                      </a>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </section>
        </>
      )}
    </>
  );
}