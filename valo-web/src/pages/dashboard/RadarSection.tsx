import { money, severityLabel } from "../../lib/format";
import { useDashboard } from "./DashboardContext";

export function RadarSection() {
  const {
    dashboard,
    ghost,
    digest,
    loadingAi,
    runCrisis,
    setSection,
    upcomingSlice,
    signalFillColor,
    runway,
    benchmark,
    savingsGoal,
    criticalAlerts,
    alerts,
    categoryShare,
    categoryRows,
  } = useDashboard();

  if (!dashboard) return null;

  return (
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
                <div key={`${a.subscriptionId}-${a.date}`} className={`anomaly ${a.severity.toLowerCase()}`}>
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
  );
}