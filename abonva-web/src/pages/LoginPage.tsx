import { useState, type FormEvent } from "react";
import { Link, Navigate, useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import { GoogleSignInButton } from "../auth/GoogleSignInButton";
import "./auth.css";

export function LoginPage() {
  const { login, loginGoogle, token } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState("demo@abonva.app");
  const [password, setPassword] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  if (token) return <Navigate to="/app" replace />;

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    setLoading(true);
    setError(null);
    try {
      await login(email, password);
      navigate("/app");
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo entrar");
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="auth-page">
      <div className="auth-atmosphere" aria-hidden="true">
        <div className="auth-orb a" />
        <div className="auth-orb b" />
      </div>

      <header className="auth-top">
        <Link to="/" className="display auth-brand-link">
          Abonva
        </Link>
        <Link className="auth-top-alt" to="/register">
          Crear cuenta
        </Link>
      </header>

      <div className="auth-layout">
        <section className="auth-brand">
          <p className="mono auth-kicker">SIGNAL FINANCE</p>
          <p className="display auth-wordmark">Abonva</p>
          <h1 className="display auth-title">Vuelve a tu torre de control.</h1>
          <p className="auth-lede">
            Previsión, señales y recortes — el mismo radar que acabas de ver en la home, con tus
            datos.
          </p>
          <ul className="auth-proof" aria-hidden="true">
            <li>
              <span className="mono">78</span> Health score
            </li>
            <li>
              <span className="mono">128,96 €</span> Outflow 30d
            </li>
            <li>
              <span className="mono">5</span> Cobros en horizonte
            </li>
          </ul>
        </section>

        <form className="auth-panel" onSubmit={onSubmit}>
          <h2>Entrar</h2>
          <p className="auth-hint">Accede al panel. Sin saltos raros: tú eliges cuándo.</p>
          <label>
            Correo electrónico
            <input
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              type="email"
              autoComplete="email"
              required
            />
          </label>
          <label>
            Contraseña
            <input
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              type="password"
              autoComplete="current-password"
              required
              placeholder="abonva1234"
            />
          </label>
          {error && (
            <p className="error" role="alert">
              {error}
            </p>
          )}
          <button className="btn-signal full" disabled={loading} type="submit">
            {loading ? "Conectando…" : "Entrar al panel"}
          </button>
          <div className="auth-divider" role="separator">
            <span>o</span>
          </div>
          <GoogleSignInButton
            disabled={loading}
            onCredential={async (idToken) => {
              setLoading(true);
              setError(null);
              try {
                await loginGoogle(idToken);
                navigate("/app");
              } catch (err) {
                setError(err instanceof Error ? err.message : "No se pudo entrar con Google");
              } finally {
                setLoading(false);
              }
            }}
          />
          <p className="auth-switch">
            ¿Nuevo? <Link to="/register">Activar radar</Link>
            {" · "}
            <Link to="/">Volver al inicio</Link>
          </p>
        </form>
      </div>
    </main>
  );
}
