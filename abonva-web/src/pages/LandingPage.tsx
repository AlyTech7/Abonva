import { useEffect, useRef, useState, type CSSProperties, type RefObject } from "react";
import { Link } from "react-router-dom";
import "./landing.css";

const marquee = [
  "Netflix",
  "Spotify",
  "Adobe CC",
  "Gym Peak",
  "iCloud+",
  "ChatGPT Plus",
  "Disney+",
  "Notion",
  "Figma",
  "YouTube Premium",
  "Dropbox",
  "Amazon Prime",
];

const horizon = [
  { name: "Netflix", when: "3d", amount: "12,99 €", hot: true },
  { name: "Gym Peak", when: "7d", amount: "39,00 €", hot: false },
  { name: "Spotify", when: "12d", amount: "10,99 €", hot: false },
  { name: "Adobe CC", when: "18d", amount: "62,99 €", hot: true },
];

const cuts = [
  { name: "Adobe CC", save: "62,99 €/mes", why: "Uso < 2h en 30 días" },
  { name: "Disney+", save: "8,99 €/mes", why: "Duplicado con Netflix" },
  { name: "Gym Peak", save: "39,00 €/mes", why: "3 check-ins este mes" },
];

const calendar = [
  { d: "12", label: "Netflix", tone: "hot" },
  { d: "16", label: "Gym", tone: "mid" },
  { d: "21", label: "Spotify", tone: "far" },
  { d: "27", label: "Adobe", tone: "hot" },
  { d: "02", label: "iCloud", tone: "far" },
];

function useReducedMotion() {
  const [reduced, setReduced] = useState(false);
  useEffect(() => {
    const mq = window.matchMedia("(prefers-reduced-motion: reduce)");
    const sync = () => setReduced(mq.matches);
    sync();
    mq.addEventListener("change", sync);
    return () => mq.removeEventListener("change", sync);
  }, []);
  return reduced;
}

function useReveal(root: RefObject<HTMLElement | null>) {
  useEffect(() => {
    const el = root.current;
    if (!el) return;
    const nodes = el.querySelectorAll("[data-reveal]");
    const io = new IntersectionObserver(
      (entries) => {
        for (const entry of entries) {
          if (entry.isIntersecting) {
            entry.target.classList.add("is-in");
            io.unobserve(entry.target);
          }
        }
      },
      { threshold: 0.16, rootMargin: "0px 0px -8% 0px" },
    );
    nodes.forEach((n) => io.observe(n));
    return () => io.disconnect();
  }, [root]);
}

export function LandingPage() {
  const reduced = useReducedMotion();
  const pageRef = useRef<HTMLElement>(null);
  const heroRef = useRef<HTMLElement>(null);
  const stageRef = useRef<HTMLDivElement>(null);
  const [outflow, setOutflow] = useState("0,00");
  const [navSolid, setNavSolid] = useState(false);
  const [activeBlip, setActiveBlip] = useState(0);

  useReveal(pageRef);

  useEffect(() => {
    const onScroll = () => setNavSolid(window.scrollY > 24);
    onScroll();
    window.addEventListener("scroll", onScroll, { passive: true });
    return () => window.removeEventListener("scroll", onScroll);
  }, []);

  useEffect(() => {
    if (reduced) {
      setOutflow("128,96");
      return;
    }
    const target = 128.96;
    const duration = 1700;
    const t0 = performance.now();
    const id = window.setInterval(() => {
      const p = Math.min(1, (performance.now() - t0) / duration);
      const eased = 1 - (1 - p) ** 3;
      setOutflow((target * eased).toFixed(2).replace(".", ","));
      if (p >= 1) window.clearInterval(id);
    }, 32);
    return () => window.clearInterval(id);
  }, [reduced]);

  useEffect(() => {
    if (reduced) return;
    const id = window.setInterval(() => {
      setActiveBlip((i) => (i + 1) % horizon.length);
    }, 2200);
    return () => window.clearInterval(id);
  }, [reduced]);

  useEffect(() => {
    const hero = heroRef.current;
    const stage = stageRef.current;
    if (!hero || reduced) return;

    let raf = 0;
    const onMove = (e: PointerEvent) => {
      cancelAnimationFrame(raf);
      raf = requestAnimationFrame(() => {
        const hr = hero.getBoundingClientRect();
        const hx = ((e.clientX - hr.left) / hr.width) * 100;
        const hy = ((e.clientY - hr.top) / hr.height) * 100;
        hero.style.setProperty("--spot-x", `${hx}%`);
        hero.style.setProperty("--spot-y", `${hy}%`);

        if (!stage) return;
        const sr = stage.getBoundingClientRect();
        const x = (e.clientX - sr.left) / sr.width - 0.5;
        const y = (e.clientY - sr.top) / sr.height - 0.5;
        stage.style.setProperty("--tilt-x", `${(-y * 5.5).toFixed(2)}deg`);
        stage.style.setProperty("--tilt-y", `${(x * 7).toFixed(2)}deg`);
        stage.style.setProperty("--glare-x", `${50 + x * 40}%`);
        stage.style.setProperty("--glare-y", `${40 + y * 30}%`);
      });
    };

    const onLeave = () => {
      if (!stage) return;
      stage.style.setProperty("--tilt-x", "0deg");
      stage.style.setProperty("--tilt-y", "0deg");
    };

    hero.addEventListener("pointermove", onMove);
    stage?.addEventListener("pointerleave", onLeave);
    return () => {
      cancelAnimationFrame(raf);
      hero.removeEventListener("pointermove", onMove);
      stage?.removeEventListener("pointerleave", onLeave);
    };
  }, [reduced]);

  return (
    <main className="landing" ref={pageRef}>
      <header className={`lp-nav ${navSolid ? "is-solid" : ""}`}>
        <Link to="/" className="lp-nav-brand display">
          Abonva
        </Link>
        <nav className="lp-nav-links" aria-label="Principal">
          <a href="#producto">Producto</a>
          <a href="#prevision">Previsión</a>
          <a href="#recortes">Recortes</a>
        </nav>
        <div className="lp-nav-actions">
          <Link className="lp-nav-ghost" to="/login">
            Entrar
          </Link>
          <Link className="lp-nav-cta" to="/register">
            Activar radar
          </Link>
        </div>
      </header>

      <section className="lp-hero" aria-label="Abonva" ref={heroRef}>
        <div className="lp-hero-atmosphere" aria-hidden="true">
          <div className="lp-spot" />
          <div className="lp-orb lp-orb-a" />
          <div className="lp-orb lp-orb-b" />
          <div className="lp-orb lp-orb-c" />
          <div className="lp-grid" />
          <div className="lp-scan" />
        </div>

        <div className="lp-hero-copy">
          <p className="lp-kicker mono">
            <span className="lp-live-dot" aria-hidden="true" />
            SIGNAL FINANCE · LIVE
          </p>
          <h1 className="lp-wordmark display">Abonva</h1>
          <p className="lp-headline">Ve el gasto antes de que cobren.</p>
          <p className="lp-lede">
            Torre de control del dinero recurrente: previsión, señales y recortes en un solo radar.
          </p>
          <div className="lp-hero-cta">
            <Link className="btn-signal" to="/register">
              Activar radar gratis
            </Link>
            <a className="btn-ghost" href="#producto">
              Ver el producto
            </a>
          </div>
        </div>

        <div className="lp-stage" id="producto" ref={stageRef}>
          <div className="lp-stage-glow" aria-hidden="true" />
          <div className="lp-window" aria-label="Vista del panel Abonva">
            <div className="lp-window-glare" aria-hidden="true" />
            <div className="lp-chrome">
              <span className="lp-dot" />
              <span className="lp-dot" />
              <span className="lp-dot" />
              <span className="lp-chrome-url mono">app.abonva / radar</span>
              <span className="lp-chrome-live mono">
                <i /> EN VIVO
              </span>
            </div>
            <div className="lp-app">
              <aside className="lp-side">
                <p className="display lp-side-brand">Abonva</p>
                <ul>
                  <li className="on">Radar</li>
                  <li>Intel</li>
                  <li>Suscripciones</li>
                  <li>Hogar</li>
                  <li>Ajustes</li>
                </ul>
                <div className="lp-mini-radar" aria-hidden="true">
                  <svg viewBox="0 0 120 120" className="lp-mini-svg">
                    <circle cx="60" cy="60" r="52" className="r-outer" />
                    <circle cx="60" cy="60" r="36" className="r-mid" />
                    <circle cx="60" cy="60" r="18" className="r-inner" />
                    <line x1="60" y1="8" x2="60" y2="112" className="r-cross" />
                    <line x1="8" y1="60" x2="112" y2="60" className="r-cross" />
                    <g className="r-sweep">
                      <path d="M60 60 L60 10 A50 50 0 0 1 98 28 Z" />
                    </g>
                    <circle cx="88" cy="34" r="2.5" className="r-blip" />
                    <circle cx="42" cy="78" r="2" className="r-blip dim" />
                    <circle cx="74" cy="86" r="2.2" className="r-blip" />
                  </svg>
                </div>
              </aside>
              <div className="lp-main">
                <div className="lp-main-top">
                  <div>
                    <p className="mono lp-label">Salud financiera</p>
                    <div className="lp-score-row">
                      <div className="lp-ring" aria-hidden="true">
                        <span className="mono">78</span>
                      </div>
                      <div>
                        <p className="lp-score-title display">Radar estable</p>
                        <p className="lp-score-sub">3 señales · 1 trial por caducar</p>
                      </div>
                    </div>
                  </div>
                  <div className="lp-outflow">
                    <p className="mono lp-label">Outflow 30d</p>
                    <p className="display lp-outflow-n">
                      <span className="lp-outflow-live">{outflow}</span>
                      <span className="lp-outflow-cur">€</span>
                    </p>
                  </div>
                </div>

                <div className="lp-board">
                  <div className="lp-board-head">
                    <span className="mono">PRÓXIMOS COBROS</span>
                    <span className="mono">HORIZONTE 30D</span>
                  </div>
                  <div className="lp-timeline">
                    {horizon.map((h, i) => (
                      <div
                        key={h.name}
                        className={`lp-blip ${h.hot ? "hot" : ""} ${activeBlip === i ? "active" : ""}`}
                        style={{ animationDelay: `${0.15 + i * 0.07}s` }}
                      >
                        <span className="lp-blip-dot" />
                        <span className="lp-blip-name">{h.name}</span>
                        <span className="mono lp-blip-when">{h.when}</span>
                        <span className="mono lp-blip-amt">{h.amount}</span>
                      </div>
                    ))}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <div className="lp-marquee" aria-hidden="true">
        <div className="lp-marquee-track">
          {[...marquee, ...marquee].map((name, i) => (
            <span key={`${name}-${i}`} className="lp-marquee-item">
              <i />
              {name}
            </span>
          ))}
        </div>
      </div>

      <section id="prevision" className="lp-band" data-reveal>
        <div className="lp-band-copy">
          <p className="lp-eyebrow mono">01 · PREVISIÓN</p>
          <h2 className="display">El cargo aparece en el radar antes que en el banco.</h2>
          <p>
            Outflow a 30, 90 y 365 días. Una línea temporal de cobros para decidir con calma, no a
            ciegas el día D.
          </p>
        </div>
        <div className="lp-band-visual" aria-hidden="true">
          <div className="lp-viz-card lp-viz-forecast">
            <div className="lp-viz-bars">
              {[42, 68, 55, 88, 61, 74, 96].map((h, i) => (
                <span key={i} style={{ "--h": `${h}%`, animationDelay: `${0.05 + i * 0.06}s` } as CSSProperties} />
              ))}
            </div>
            <div className="lp-cal">
              {calendar.map((c) => (
                <div key={c.d + c.label} className={`lp-cal-day tone-${c.tone}`}>
                  <span className="mono">{c.d}</span>
                  <span>{c.label}</span>
                </div>
              ))}
            </div>
            <div className="lp-viz-meta">
              <span className="mono">30D</span>
              <span className="mono signal">+12% vs mes</span>
            </div>
          </div>
        </div>
      </section>

      <section className="lp-band lp-band-flip" data-reveal>
        <div className="lp-band-copy">
          <p className="lp-eyebrow mono">02 · SEÑALES</p>
          <h2 className="display">Anomalías, trials y presupuesto en una sola torre.</h2>
          <p>
            Abonva no te inunda de notificaciones: te deja tres señales claras y un health score que
            explica por qué.
          </p>
        </div>
        <div className="lp-band-visual" aria-hidden="true">
          <div className="lp-viz-card lp-viz-signals">
            <div className="lp-signal-row warn">
              <span className="mono">TRIAL</span>
              <span>ChatGPT Plus caduca en 4 días</span>
              <em className="lp-pulse" />
            </div>
            <div className="lp-signal-row hot">
              <span className="mono">SPIKE</span>
              <span>Adobe CC +18 € sin aviso</span>
              <em className="lp-pulse" />
            </div>
            <div className="lp-signal-row ok">
              <span className="mono">OK</span>
              <span>Presupuesto hogar dentro de rango</span>
            </div>
          </div>
        </div>
      </section>

      <section id="recortes" className="lp-band" data-reveal>
        <div className="lp-band-copy">
          <p className="lp-eyebrow mono">03 · RECORTES</p>
          <h2 className="display">Plan de choque cuando el mes se aprieta.</h2>
          <p>
            El copiloto propone qué pausar o cancelar — con el ahorro mes a mes — para que el modo
            pánico dure minutos, no noches.
          </p>
        </div>
        <div className="lp-band-visual" aria-hidden="true">
          <div className="lp-viz-card lp-viz-cuts">
            <div className="lp-cut-total mono">
              Ahorro potencial <strong>110,98 €/mes</strong>
            </div>
            {cuts.map((c) => (
              <div key={c.name} className="lp-cut">
                <div>
                  <p className="lp-cut-name">{c.name}</p>
                  <p className="lp-cut-why">{c.why}</p>
                </div>
                <p className="mono lp-cut-save">{c.save}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      <section className="lp-manifesto" data-reveal>
        <p className="display lp-manifesto-line">
          Sin bancos todavía.
          <br />
          <span className="lp-manifesto-accent">Tus datos. Tu radar. Tus decisiones.</span>
        </p>
        <p className="lp-manifesto-sub">
          Preferencias propias, modo pánico y un panel frío para el dinero que se repite cada mes.
        </p>
      </section>

      <section className="lp-close" data-reveal>
        <p className="display lp-close-title">Activa el radar en menos de un minuto.</p>
        <p className="lp-close-sub">Gratis para empezar. Sin tarjeta. Entra cuando quieras al panel.</p>
        <div className="lp-hero-cta">
          <Link className="btn-signal" to="/register">
            Crear cuenta
          </Link>
          <Link className="btn-ghost" to="/login">
            Ya tengo cuenta
          </Link>
        </div>
      </section>

      <footer className="lp-foot">
        <span className="display lp-nav-brand">Abonva</span>
        <span className="muted">Signal Finance · Nocturne Volt</span>
        <div className="lp-foot-links">
          <Link to="/login">Entrar</Link>
          <Link to="/register">Registro</Link>
        </div>
      </footer>
    </main>
  );
}
