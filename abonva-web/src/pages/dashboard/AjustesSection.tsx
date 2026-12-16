import { api } from "../../api/client";
import { useAuth } from "../../auth/AuthContext";
import { useDashboard } from "./DashboardContext";

export function AjustesSection() {
  const { logout } = useAuth();
  const {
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
    savingsGoal,
    activity,
  } = useDashboard();

  async function exportAccount() {
    const blob = await api.exportAccount();
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = "abonva-account-export.json";
    a.click();
    URL.revokeObjectURL(url);
  }

  async function deleteAccount() {
    if (!confirm("¿Borrar tu cuenta y todos los datos? Esta acción no se puede deshacer.")) return;
    await api.deleteAccount();
    logout();
    window.location.href = "/";
  }

  return (
    <>
      <div className="view-head">
        <div>
          <p className="eyebrow">Control</p>
          <h1>Ajustes</h1>
          <p>Presupuesto, meta, exports, IA y cuenta.</p>
        </div>
        <div className="actions">
          <button type="button" className="btn-ghost tiny" onClick={downloadCsv}>
            CSV
          </button>
          <button type="button" className="btn-ghost tiny" onClick={downloadReport}>
            Informe
          </button>
          <button type="button" className="btn-ghost tiny" onClick={() => void exportAccount()}>
            Exportar cuenta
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
            <div className="muted tiny-note" style={{ marginBottom: "0.75rem" }}>
              <p>
                <strong>IA en Abonva:</strong> sin tu consentimiento, los recortes y el chat usan el{" "}
                <strong>motor local</strong> (reglas en tu navegador/API, sin enviar nombres ni importes a
                terceros).
              </p>
              <p style={{ marginTop: "0.35rem" }}>
                Con consentimiento activado, Abonva puede usar <strong>Gemini</strong> o un modo{" "}
                <strong>híbrido</strong> (cortes locales + resumen en la nube) para textos más ricos.
              </p>
            </div>
            <label className="muted" style={{ display: "flex", gap: "0.5rem", alignItems: "center" }}>
              <input
                type="checkbox"
                checked={prefs?.aiConsent ?? false}
                onChange={(e) => {
                  if (!prefs || !setPrefs) return;
                  setPrefs({ ...prefs, aiConsent: e.target.checked });
                }}
              />
              Permitir enviar datos de suscripciones a Gemini (IA en la nube)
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
            {activity.length === 0 && <p className="empty-state">Aún no hay eventos.</p>}
            {activity.slice(0, 10).map((ev) => (
              <div key={ev.id} className="anomaly medium">
                <strong>{ev.type}</strong>
                <span className="sev">{new Date(ev.createdAt).toLocaleString("es-ES")}</span>
                <p>{ev.message}</p>
              </div>
            ))}
          </div>
          <button type="button" className="btn-ghost" style={{ marginTop: "1rem", color: "var(--danger)" }} onClick={() => void deleteAccount()}>
            Borrar cuenta
          </button>
        </article>
      </section>
    </>
  );
}