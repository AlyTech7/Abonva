import {
  createContext,
  useContext,
  useMemo,
  useState,
  type ReactNode,
} from "react";
import { api, type User } from "../api/client";

type AuthState = {
  user: User | null;
  token: string | null;
  login: (email: string, password: string) => Promise<void>;
  register: (email: string, password: string, displayName: string) => Promise<void>;
  logout: () => void;
};

const AuthContext = createContext<AuthState | null>(null);

function readUser(): User | null {
  const raw = localStorage.getItem("valo_user");
  return raw ? (JSON.parse(raw) as User) : null;
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(localStorage.getItem("valo_token"));
  const [user, setUser] = useState<User | null>(readUser());

  const value = useMemo<AuthState>(
    () => ({
      user,
      token,
      async login(email, password) {
        const res = await api.login(email, password);
        localStorage.setItem("valo_token", res.token);
        localStorage.setItem("valo_user", JSON.stringify(res.user));
        setToken(res.token);
        setUser(res.user);
      },
      async register(email, password, displayName) {
        const res = await api.register(email, password, displayName);
        localStorage.setItem("valo_token", res.token);
        localStorage.setItem("valo_user", JSON.stringify(res.user));
        setToken(res.token);
        setUser(res.user);
      },
      logout() {
        localStorage.removeItem("valo_token");
        localStorage.removeItem("valo_user");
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
