import type { CSSProperties } from "react";
import { Link } from "react-router-dom";
import "./landing.css";

const blips = [
  { name: "Netflix", angle: 38, dist: 62 },
  { name: "Gym", angle: 118, dist: 48 },
  { name: "Spotify", angle: 210, dist: 70 },
  { name: "Adobe", angle: 295, dist: 55 },
];

const pillars = [
  {
    k: "01",
    title: "Previsión",
    body: "Outflow a 30, 90 y 365 días. Ves el cargo antes de que llegue.",
  },
  {
    k: "02",
    title: "Señales",
    body: "Anomalías, trials y presupuesto en una sola torre de control.",
  },
  {
    k: "03",
    title: "Recortes",
    body: "Plan de choque y copiloto IA para pausar o cancelar sin dudar.",
  },
];

export function LandingPage() {
  return (
    <main className="landing">
      <section className="hero-stage" aria-label="Abonva">
        <div className="scope" aria-hidden>
          <div className="scope-mesh" />
          <div className="scope-glow" />
          <div className="scope-ring r1" />
          <div className="scope-ring r2" />
          <div className="scope-ring r3" />
          <div className="scope-ring r4" />
          <div className="scope-cross" />
          <div className="scope-sweep" />
          {blips.map((b, i) => (
            <div
              key={b.name}
              className="scope-blip"
              style={
                {
                  "--a": `${b.angle}deg`,
                  "--d": `${b.dist}%`,
                  animationDelay: `${0.25 + i * 0.12}s`,
                } as CSSProperties
              }
              title={b.name}
            >
              <span className="scope-dot" />
            </div>
          ))}
          <div className="scope-vignette" />
        </div>

        <header className="landing-top">
          <span className="brand-lock display">Abonva</span>
          <nav className="landing-nav">
            <a href="#sistema" className="nav-quiet">
              Sistema
            </a>
            <Link className="nav-enter" to="/login">
              Entrar
            </Link>
          </nav>
        </header>

        <div className="hero-copy">
          <p className="brand-mark display" aria-label="Abonva">
            Abonva
          </p>
          <h1 className="hero-line">Ve el gasto antes de que cobren.</h1>
          <p className="hero-sub">Torre de control del dinero recurrente.</p>
          <div className="cta-row">
            <Link className="btn-signal" to="/register">
              Activar radar
            </Link>
            <Link className="btn-ghost" to="/login">
              Entrar al panel
            </Link>
          </div>
        </div>
      </section>

      <section id="sistema" className="landing-below">
        <div className="pillars-head">
          <p className="eyebrow">Sistema</p>
          <h2 className="display">Una señal clara. Cero ruido.</h2>
        </div>
        <div className="pillars-grid">
          {pillars.map((p) => (
            <article key={p.k} className="pillar">
              <span className="pillar-k mono">{p.k}</span>
              <h3 className="display">{p.title}</h3>
              <p>{p.body}</p>
            </article>
          ))}
        </div>

        <div className="landing-trust">
          <p className="display trust-line">Tus datos. Tu radar.</p>
          <p className="muted">
            Sin bancos todavía. Preferencias propias, modo pánico y decisiones con calma.
          </p>
          <Link className="btn-signal" to="/register">
            Crear cuenta
          </Link>
        </div>

        <footer className="landing-foot">
          <span className="display brand-lock">Abonva</span>
          <span className="muted">Signal Finance · Nocturne Volt</span>
        </footer>
      </section>
    </main>
  );
}
