import { useState } from "react";
import { api, type BankDetected, type Subscription } from "../../api/client";

type Props = {
  onImported: (created: Subscription[]) => void;
  onError: (message: string) => void;
  onOk: (message: string) => void;
};

/** Killer feature: detecta cobros recurrentes en un extracto CSV sin open banking. */
export function ImportBankPanel({ onImported, onError, onOk }: Props) {
  const [csv, setCsv] = useState("");
  const [preview, setPreview] = useState<BankDetected[]>([]);
  const [busy, setBusy] = useState(false);

  async function runPreview() {
    setBusy(true);
    try {
      const rows = await api.previewBankCsv(csv);
      setPreview(rows);
      onOk(rows.length ? `${rows.length} recurrentes detectados` : "No se detectaron cobros repetidos");
    } catch (e) {
      onError(e instanceof Error ? e.message : "Error al analizar CSV");
    } finally {
      setBusy(false);
    }
  }

  async function runImport() {
    setBusy(true);
    try {
      const created = await api.importBankCsv(csv);
      onImported(created);
      onOk(`Importadas ${created.length} suscripciones`);
      setPreview([]);
      setCsv("");
    } catch (e) {
      onError(e instanceof Error ? e.message : "Error al importar");
    } finally {
      setBusy(false);
    }
  }

  return (
    <section className="panel" aria-label="Importar extracto">
      <div className="panel-head">
        <h2>Importar extracto bancario</h2>
        <span className="muted">CSV / sin licencia bancaria</span>
      </div>
      <p className="section-lead">
        Pega un extracto (fecha;concepto;importe). Abonva detecta cobros que se repiten y propone altas.
      </p>
      <textarea
        rows={5}
        value={csv}
        onChange={(e) => setCsv(e.target.value)}
        placeholder={"fecha;concepto;importe\n2026-01-05;NETFLIX.COM;-15,99\n2026-02-05;NETFLIX.COM;-15,99"}
      />
      <div className="actions">
        <button type="button" className="btn-ghost" disabled={busy || !csv.trim()} onClick={runPreview}>
          Previsualizar
        </button>
        <button type="button" className="btn-signal" disabled={busy || !csv.trim()} onClick={runImport}>
          Importar detectados
        </button>
      </div>
      {preview.length > 0 && (
        <ul className="watch-list">
          {preview.map((row) => (
            <li key={row.merchant} className="watch-row">
              <strong>{row.merchant}</strong>
              <span className="mono">{row.typicalAmount.toFixed(2)} €</span>
              <p className="muted">
                {row.occurrences} cobros · próxima {row.nextLikelyDate}
              </p>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
