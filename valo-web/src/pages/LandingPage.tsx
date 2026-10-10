import type { CSSProperties } from "react";
import { Link } from "react-router-dom";
import "./landing.css";

const blips = [
  { name: "Netflix", day: "Mañana", amount: "15,99 €", angle: 38, dist: 62 },
  { name: "Gym", day: "3d", amount: "29,90 €", angle: 118, dist: 48 },
  { name: "Spotify", day: "5d", amount: "10,99 €", angle: 210, dist: 70 },
  { name: "Adobe", day: "12d", amount: "59,99 €", angle: 295, dist: 55 },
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
      <section className="hero-stage" aria-label="VALO">
        <div className="scope" aria-hidden>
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
                  animationDelay: `${0.2 + i * 0.15}s`,
                } as CSSProperties
              }
            >
              <span className="scope-dot" />
              <span className="scope-meta">
                <strong>{b.name}</strong>
                <em className="mono">{b.amount}</em>
                <small>{b.day}</small>
              </span>
            </div>
          ))}
          <div className="scope-vignette" />
        </div>

        <header className="landing-top">
          <span className="brand display">VALO</span>
          <nav className="landing-nav">
            <a href="#como" className="nav-quiet">
              Sistema
            </a>
            <Link className="nav-enter" to="/login">
              Entrar
            </Link>
          </nav>
        </header>

        <div className="hero-copy">
          <p className="brand-mark display" aria-label="VALO">
            VALO
          </p>
          <h1 className="hero-line">Ve el gasto antes de que cobren.</h1>
          <p className="hero-sub">
            Torre de control del dinero recurrente. Precisión, señales y recortes con IA.
          </p>
          <div className="cta-row">
            <Link className="btn-signal" to="/register">
              Activar radar
            </Link>
            <Link className="btn-ghost" to="/login">
              Entrar al panel
            </Link>
          </div>
        </div>

        <div className="hero-readout mono" aria-hidden>
          <span>SCOPE // LIVE</span>
          <span>LAT 40.4N</span>
          <span>SIGNAL OK</span>
        </div>
      </section>

      <section id="como" className="landing-below">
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
          <span className="display brand">VALO</span>
          <span className="muted">Signal Finance · Nocturne Volt</span>
        </footer>
      </section>
    </main>
  );
}
