import { useAuth } from "../../auth/AuthContext";
import { useDashboard } from "./DashboardContext";
import type { NavSection } from "./types";

const nav: Array<{ id: NavSection; label: string; hint: string }> = [
  { id: "radar", label: "Radar", hint: "Visión general" },
  { id: "subs", label: "Suscripciones", hint: "Lista y altas" },
  { id: "intel", label: "Inteligencia", hint: "IA y señales" },
  { id: "hogar", label: "Hogar", hint: "Espacios" },
  { id: "ajustes", label: "Ajustes", hint: "Presupuesto" },
];

export function DashSidebar() {
  const { user, logout } = useAuth();
  const { section, setSection, ghost, setGhost } = useDashboard();

  return (
    <aside className="side">
      <div>
        <p className="display brand">Abonva</p>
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
  );
}