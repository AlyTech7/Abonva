import { useCallback, useEffect, useState } from "react";
import { api, type PendingInvite } from "../../api/client";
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
    reload,
    setError,
    setSuccess,
  } = useDashboard();
  const [invites, setInvites] = useState<PendingInvite[]>([]);

  const loadInvites = useCallback(async () => {
    try {
      setInvites(await api.spaceInvites());
    } catch {
      setInvites([]);
    }
  }, []);

  useEffect(() => {
    void loadInvites();
  }, [loadInvites, spaces]);

  async function acceptInvite(spaceId: number) {
    try {
      await api.acceptSpaceInvite(spaceId);
      setSuccess?.("Invitación aceptada");
      await reload();
      await loadInvites();
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo aceptar");
    }
  }

  async function declineInvite(spaceId: number) {
    try {
      await api.declineSpaceInvite(spaceId);
      setSuccess?.("Invitación rechazada");
      await loadInvites();
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo rechazar");
    }
  }

  return (
    <>
      <div className="view-head">
        <div>
          <p className="eyebrow">Compartido</p>
          <h1>Hogar</h1>
          <p>Espacios, miembros y liquidación del mes.</p>
        </div>
      </div>

      {invites.length > 0 && (
        <section className="panel">
          <div className="panel-head">
            <h2>Invitaciones pendientes</h2>
            <span className="muted">{invites.length}</span>
          </div>
          {invites.map((inv) => (
            <div key={inv.membershipId} className="space-card">
              <strong>{inv.spaceName}</strong>
              <p className="muted">Te han invitado a este espacio</p>
              <div className="actions">
                <button type="button" className="btn-signal tiny" onClick={() => void acceptInvite(inv.spaceId)}>
                  Aceptar
                </button>
                <button type="button" className="btn-ghost tiny" onClick={() => void declineInvite(inv.spaceId)}>
                  Rechazar
                </button>
              </div>
            </div>
          ))}
        </section>
      )}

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
