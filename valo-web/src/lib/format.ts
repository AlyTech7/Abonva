export function euro(n: number) {
  return new Intl.NumberFormat("es-ES", {
    style: "currency",
    currency: "EUR",
  }).format(n);
}

export function money(n: number, ghost: boolean) {
  return ghost ? "••• €" : euro(n);
}

const STATUS_ES: Record<string, string> = {
  ACTIVE: "Activa",
  PAUSED: "Pausada",
  TRIAL: "Prueba",
  CANCELLED: "Cancelada",
  PENDING_RENEWAL: "Renovación",
  PAID: "Pagado",
  PENDING: "Pendiente",
};

const SEVERITY_ES: Record<string, string> = {
  CRITICAL: "Crítica",
  HIGH: "Alta",
  MEDIUM: "Media",
  LOW: "Baja",
  INFO: "Info",
  OK: "Ok",
  WARN: "Aviso",
};

export function statusLabel(status: string) {
  return STATUS_ES[status] ?? status;
}

export function severityLabel(severity: string) {
  return SEVERITY_ES[severity] ?? severity;
}

export function kindLabel(kind: string) {
  if (kind === "HOME") return "Hogar";
  if (kind === "PERSONAL") return "Personal";
  return kind;
}

export function roleLabel(role: string) {
  const map: Record<string, string> = {
    OWNER: "Propietario",
    EDITOR: "Editor",
    VIEWER: "Lector",
  };
  return map[role] ?? role;
}
