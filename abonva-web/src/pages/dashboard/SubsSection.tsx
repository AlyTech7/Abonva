import { useState } from "react";
import { euro, money, statusLabel } from "../../lib/format";
import { useDashboard } from "./DashboardContext";
import { ImportBankPanel } from "./ImportBankPanel";

type SubsTab = "lista" | "alta";

export function SubsSection() {
  const {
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
    ghost,
    toggleSelect,
    startEdit,
    onPin,
    showPriceHistory,
    onActivate,
    onPause,
    onCancel,
    onDelete,
    onBulkPause,
    calendar,
    templates,
    applyTemplate,
    form,
    setForm,
    editingId,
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
  } = useDashboard();
  const [tab, setTab] = useState<SubsTab>("lista");

  return (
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

      <nav className="section-tabs" aria-label="Vista suscripciones">
        <button
          type="button"
          className={tab === "lista" ? "section-tab section-tab-active" : "section-tab"}
          onClick={() => setTab("lista")}
        >
          Lista
        </button>
        <button
          type="button"
          className={tab === "alta" ? "section-tab section-tab-active" : "section-tab"}
          onClick={() => setTab("alta")}
        >
          Añadir / Importar
        </button>
      </nav>

      {tab === "lista" && (
        <>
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
                    <em className={`status-pill ${s.status.toLowerCase()}`}>{statusLabel(s.status)}</em>
                  </strong>
                  <span style={{ color: s.categoryColor }}>{s.categoryName}</span>
                  <span className="mono">{s.nextBillingDate}</span>
                  <span className="mono">{money(s.monthlyEquivalent, ghost)}</span>
                  <div className="row-actions">
                    {s.status !== "PAUSED" && s.status !== "CANCELLED" && (
                      <button
                        type="button"
                        className="btn-ghost tiny row-pause"
                        onClick={() => onPause(s.id)}
                      >
                        Pausar
                      </button>
                    )}
                    <details className="row-menu">
                      <summary>Más</summary>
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
                        ) : null}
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
        </>
      )}

      {tab === "alta" && (
        <>
          <ImportBankPanel
            onImported={async () => {
              await reload();
            }}
            onError={setError}
            onOk={setSuccess}
          />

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
                  <button className="btn-ghost" type="button" onClick={resetEditForm}>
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
                          onClick={() => markChargePending(c.id)}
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
                {charges.length === 0 && <p className="empty-state">Sin cobros registrados aún.</p>}
              </div>
            </article>
          </section>
        </>
      )}
    </>
  );
}