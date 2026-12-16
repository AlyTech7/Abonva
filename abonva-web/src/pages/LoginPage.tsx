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
      <section className="auth-brand">
        <p className="display brand-side">Abonva</p>
        <h2 className="display">Torre de control del dinero recurrente.</h2>
        <p className="muted">
          Entra al radar: previsión, señales y recortes en un panel frío y preciso.
        </p>
        <div className="auth-radar-mini" aria-hidden>
          <span />
          <span />
          <span />
        </div>
      </section>
      <form className="auth-panel" onSubmit={onSubmit}>
        <p className="display brand-mini">Abonva</p>
        <h1>Entrar al radar</h1>
        <p className="muted">Accede a tu torre de control de suscripciones.</p>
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
        <button className="btn-signal full" disabled={loading}>
          {loading ? "Conectando…" : "Entrar al radar"}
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
        <p className="muted">
          ¿Nuevo? <Link to="/register">Crear cuenta</Link>
        </p>
      </form>
    </main>
  );
}
