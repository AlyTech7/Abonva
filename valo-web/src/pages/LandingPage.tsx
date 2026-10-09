import { Link } from "react-router-dom";
import "./landing.css";

const blips = [
  { name: "Netflix", day: "Mañana", amount: "15,99 €", left: "8%" },
  { name: "Gym", day: "3d", amount: "29,90 €", left: "28%" },
  { name: "Spotify", day: "2d", amount: "10,99 €", left: "48%" },
  { name: "Adobe", day: "12d", amount: "59,99 €", left: "72%" },
];

export function LandingPage() {
  return (
    <main className="landing">
      <div className="landing-atmosphere" aria-hidden />
      <header className="landing-top">
        <span className="brand display">VALO</span>
        <Link className="ghost-link" to="/login">
          Entrar
        </Link>
      </header>

      <section className="landing-hero">
        <p className="brand-mark display">VALO</p>
        <h1 className="hero-line">Ve el gasto antes de que cobren.</h1>
        <p className="hero-sub">
          Previsión, alertas y recortes con IA. Una torre de control clara para tu dinero recurrente.
        </p>
        <div className="cta-row">
          <Link className="btn-signal" to="/login">
            Entrar al panel
          </Link>
          <Link className="btn-ghost" to="/register">
            Crear cuenta
          </Link>
        </div>
      </section>

      <section className="radar" aria-label="Timeline de cobros">
        <div className="radar-line" />
        {blips.map((b, i) => (
          <article
            key={b.name}
            className="charge-blip"
            style={{ left: b.left, animationDelay: `${0.15 * i}s` }}
          >
            <span className="blip-dot" />
            <strong>{b.name}</strong>
            <span className="mono">{b.amount}</span>
            <em>{b.day}</em>
          </article>
        ))}
      </section>
    </main>
  );
}
