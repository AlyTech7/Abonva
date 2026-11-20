import { kindLabel, money, roleLabel } from "../../lib/format";
import { useDashboard } from "./DashboardContext";

export function HogarSection() {
  const {
    spaces,
    ghost,
    loadSettlement,
    settlement,
    spaceName,
    setSpaceName,
    createSpace,
    inviteEmail,
    setInviteEmail,
    inviteToHome,
  } = useDashboard();

  return (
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
  );
}