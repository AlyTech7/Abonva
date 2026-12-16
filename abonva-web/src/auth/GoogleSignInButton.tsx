import { useEffect, useRef, useState } from "react";

declare global {
  interface Window {
    google?: {
      accounts: {
        id: {
          initialize: (cfg: {
            client_id: string;
            callback: (res: { credential: string }) => void;
            auto_select?: boolean;
          }) => void;
          renderButton: (
            parent: HTMLElement,
            options: {
              type?: string;
              theme?: string;
              size?: string;
              text?: string;
              shape?: string;
              width?: number;
            },
          ) => void;
        };
      };
    };
  }
}

type Props = {
  onCredential: (idToken: string) => void | Promise<void>;
  disabled?: boolean;
};

const CLIENT_ID = import.meta.env.VITE_GOOGLE_CLIENT_ID as string | undefined;

export function GoogleSignInButton({ onCredential, disabled }: Props) {
  const hostRef = useRef<HTMLDivElement>(null);
  const [ready, setReady] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const cbRef = useRef(onCredential);
  cbRef.current = onCredential;

  useEffect(() => {
    if (!CLIENT_ID) {
      setError("Falta VITE_GOOGLE_CLIENT_ID en .env");
      return;
    }

    let cancelled = false;

    function boot() {
      if (cancelled || !hostRef.current || !window.google?.accounts?.id) return;
      window.google.accounts.id.initialize({
        client_id: CLIENT_ID!,
        auto_select: false,
        callback: (res) => {
          void cbRef.current(res.credential);
        },
      });
      hostRef.current.innerHTML = "";
      window.google.accounts.id.renderButton(hostRef.current, {
        type: "standard",
        theme: "outline",
        size: "large",
        text: "continue_with",
        shape: "rectangular",
        width: 320,
      });
      setReady(true);
    }

    const existing = document.querySelector<HTMLScriptElement>('script[data-abonva-gis="1"]');
    if (existing && window.google?.accounts?.id) {
      boot();
      return;
    }

    const script = document.createElement("script");
    script.src = "https://accounts.google.com/gsi/client";
    script.async = true;
    script.defer = true;
    script.dataset.abonvaGis = "1";
    script.onload = () => boot();
    script.onerror = () => setError("No se pudo cargar Google Identity");
    document.head.appendChild(script);

    return () => {
      cancelled = true;
    };
  }, []);

  if (error) {
    return (
      <p className="muted" style={{ fontSize: "0.85rem", margin: "0.5rem 0 0" }}>
        Google: {error}
      </p>
    );
  }

  return (
    <div
      ref={hostRef}
      className="google-btn-host"
      style={{
        marginTop: "0.75rem",
        opacity: disabled || !ready ? 0.5 : 1,
        pointerEvents: disabled ? "none" : "auto",
        display: "flex",
        justifyContent: "center",
      }}
      aria-busy={!ready}
    />
  );
}
