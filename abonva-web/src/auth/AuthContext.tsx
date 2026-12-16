import {
  createContext,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from "react";
import { AUTH_CLEARED_EVENT, api, clearAuthStorage, type User } from "../api/client";

type AuthState = {
  user: User | null;
  token: string | null;
  login: (email: string, password: string) => Promise<void>;
  register: (email: string, password: string, displayName: string) => Promise<void>;
  loginGoogle: (idToken: string) => Promise<void>;
  logout: () => void;
};

const AuthContext = createContext<AuthState | null>(null);

function readUser(): User | null {
  try {
    const raw = localStorage.getItem("abonva_user");
    return raw ? (JSON.parse(raw) as User) : null;
  } catch {
    localStorage.removeItem("abonva_user");
    return null;
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(localStorage.getItem("abonva_token"));
  const [user, setUser] = useState<User | null>(readUser());

  useEffect(() => {
    const onUnauthorized = () => {
      setToken(null);
      setUser(null);
    };
    window.addEventListener(AUTH_CLEARED_EVENT, onUnauthorized);
    return () => window.removeEventListener(AUTH_CLEARED_EVENT, onUnauthorized);
  }, []);

  const value = useMemo<AuthState>(
    () => ({
      user,
      token,
      async login(email, password) {
        const res = await api.login(email, password);
        localStorage.setItem("abonva_token", res.token);
        localStorage.setItem("abonva_user", JSON.stringify(res.user));
        setToken(res.token);
        setUser(res.user);
      },
      async register(email, password, displayName) {
        const res = await api.register(email, password, displayName);
        localStorage.setItem("abonva_token", res.token);
        localStorage.setItem("abonva_user", JSON.stringify(res.user));
        setToken(res.token);
        setUser(res.user);
      },
      async loginGoogle(idToken) {
        const res = await api.loginGoogle(idToken);
        localStorage.setItem("abonva_token", res.token);
        localStorage.setItem("abonva_user", JSON.stringify(res.user));
        setToken(res.token);
        setUser(res.user);
      },
      logout() {
        clearAuthStorage();
        setToken(null);
        setUser(null);
      },
    }),
    [token, user],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("AuthProvider required");
  return ctx;
}
