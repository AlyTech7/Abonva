import { useCallback, useEffect, useState, type FormEvent } from "react";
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
  const [wizardStep, setWizardStep] = useState(0);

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

  async function submitWizardCreate(e: FormEvent) {
    e.preventDefault();
    try {
      await createSpace(e);
      setWizardStep(1);
    } catch {
      /* createSpace sets error */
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

      {spaces.length === 0 && (
        <section className="panel hogar-wizard" aria-label="Crear hogar">
          <div className="panel-head">
            <h2>Configura tu hogar</h2>
            <span className="muted">Paso {wizardStep + 1} de 2</span>
          </div>
          {wizardStep === 0 && (
            <>
              <p className="section-lead">
                Un espacio HOME agrupa suscripciones compartidas y reparte el gasto entre miembros.
              </p>
              <form className="create-form tight" onSubmit={submitWizardCreate}>
                <input
                  value={spaceName}
                  onChange={(e) => setSpaceName(e.target.value)}
                  placeholder="Nombre del hogar (ej. Familia)"
                  required
                />
                <button className="btn-signal" type="submit">
                  Crear espacio
                </button>
              </form>
            </>
          )}
          {wizardStep === 1 && (
            <>
              <p className="section-lead">Invita a quien comparte gastos contigo (opcional).</p>
              <form
                className="create-form tight"
                onSubmit={async (e) => {
                  e.preventDefault();
                  await inviteToHome(e);
                  setWizardStep(2);
                }}
              >
                <input
                  type="email"
                  value={inviteEmail}
                  onChange={(e) => setInviteEmail(e.target.value)}
                  placeholder="email del miembro"
                />
                <button className="btn-signal" type="submit" disabled={!inviteEmail.trim()}>
                  Enviar invitación
                </button>
                <button type="button" className="btn-ghost" onClick={() => setWizardStep(2)}>
                  Saltar por ahora
                </button>
              </form>
            </>
          )}
          {wizardStep === 2 && (
            <p className="empty-state">Hogar listo. Ya puedes liquidar el mes cuando haya miembros.</p>
          )}
        </section>
      )}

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

      {spaces.length > 0 && (
        <section className="panel">
          <div className="panel-head">
            <h2>Espacios</h2>
            <span className="muted">{spaces.length}</span>
          </div>
          <div className="space-list">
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
      )}
    </>
  );
}