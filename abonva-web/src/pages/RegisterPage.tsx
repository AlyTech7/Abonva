import { useState, type FormEvent } from "react";
import { Link, Navigate, useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import { GoogleSignInButton } from "../auth/GoogleSignInButton";
import "./auth.css";

export function RegisterPage() {
  const { register, loginGoogle, token } = useAuth();
  const navigate = useNavigate();
  const [displayName, setDisplayName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  if (token) return <Navigate to="/app" replace />;

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    setLoading(true);
    setError(null);
    try {
      await register(email, password, displayName);
      navigate("/app");
    } catch (err) {
      setError(err instanceof Error ? err.message : "No se pudo registrar");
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
        <Link className="auth-top-alt" to="/login">
          Entrar
        </Link>
      </header>

      <div className="auth-layout">
        <section className="auth-brand">
          <p className="mono auth-kicker">SIGNAL FINANCE</p>
          <p className="display auth-wordmark">Abonva</p>
          <h1 className="display auth-title">Activa el radar en menos de un minuto.</h1>
          <p className="auth-lede">
            En 30 segundos ves el gasto del mes: health score, timeline de cobros y plan de choque.
          </p>
          <ul className="auth-steps">
            <li>
              <span className="mono">01</span> Crea cuenta
            </li>
            <li>
              <span className="mono">02</span> Añade suscripciones
            </li>
            <li>
              <span className="mono">03</span> Lee el radar
            </li>
          </ul>
        </section>

        <form className="auth-panel" onSubmit={onSubmit}>
          <h2>Crear cuenta</h2>
          <p className="auth-hint">Gratis para empezar. Sin tarjeta.</p>
          <label>
            Nombre
            <input
              value={displayName}
              onChange={(e) => setDisplayName(e.target.value)}
              autoComplete="name"
              required
            />
          </label>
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
              autoComplete="new-password"
              minLength={6}
              required
            />
          </label>
          {error && (
            <p className="error" role="alert">
              {error}
            </p>
          )}
          <button className="btn-signal full" disabled={loading} type="submit">
            {loading ? "Creando…" : "Activar radar"}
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
                setError(err instanceof Error ? err.message : "No se pudo registrar con Google");
              } finally {
                setLoading(false);
              }
            }}
          />
          <p className="auth-switch">
            ¿Ya tienes cuenta? <Link to="/login">Entrar</Link>
            {" · "}
            <Link to="/">Volver al inicio</Link>
          </p>
        </form>
      </div>
    </main>
  );
}
