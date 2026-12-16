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
      <section className="auth-brand">
        <p className="display brand-side">Abonva</p>
        <h2 className="display">En 30 segundos ves tu gasto del mes.</h2>
        <p className="muted">
          Health score, timeline de cobros y un plan de choque cuando el presupuesto se aprieta.
        </p>
        <ul className="auth-bullets">
          <li>Radar de cobros próximos</li>
          <li>Alertas antes del cargo</li>
          <li>Copiloto de recortes</li>
        </ul>
      </section>
      <form className="auth-panel" onSubmit={onSubmit}>
        <p className="display brand-mini">Abonva</p>
        <h1>Crear cuenta</h1>
        <p className="muted">Empieza tu torre de control personal.</p>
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
        <button className="btn-signal full" disabled={loading}>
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
        <p className="muted">
          ¿Ya tienes cuenta? <Link to="/login">Entrar</Link>
        </p>
      </form>
    </main>
  );
}
