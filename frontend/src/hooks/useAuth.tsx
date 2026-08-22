import { createContext, useCallback, useContext, useMemo, useState, type ReactNode } from "react";
import { authApi } from "@/api/auth";
import type { AuthResponse, LoginRequest, RegisterRequest } from "@/types/api";

const TOKEN_KEY = "accessToken";
const USER_KEY = "authUser";

export interface AuthUser {
  userId: string;
  email: string;
  fullName: string;
}

export interface AuthState {
  isAuthenticated: boolean;
  user: AuthUser | null;
  login: (payload: LoginRequest) => Promise<void>;
  register: (payload: RegisterRequest) => Promise<void>;
  logout: () => void;
}

function readStoredUser(): AuthUser | null {
  const token = localStorage.getItem(TOKEN_KEY);
  const raw = localStorage.getItem(USER_KEY);
  if (!token || !raw) {
    return null;
  }
  try {
    return JSON.parse(raw) as AuthUser;
  } catch {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    return null;
  }
}

function persist(response: AuthResponse): AuthUser {
  const user: AuthUser = {
    userId: response.userId,
    email: response.email,
    fullName: response.fullName,
  };
  localStorage.setItem(TOKEN_KEY, response.accessToken);
  localStorage.setItem(USER_KEY, JSON.stringify(user));
  return user;
}

export const AuthContext = createContext<AuthState>({
  isAuthenticated: false,
  user: null,
  login: async () => undefined,
  register: async () => undefined,
  logout: () => undefined,
});

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<AuthUser | null>(() => readStoredUser());

  const login = useCallback(async (payload: LoginRequest) => {
    setUser(persist(await authApi.login(payload)));
  }, []);

  const register = useCallback(async (payload: RegisterRequest) => {
    setUser(persist(await authApi.register(payload)));
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    setUser(null);
  }, []);

  const value = useMemo<AuthState>(
    () => ({
      isAuthenticated: Boolean(user),
      user,
      login,
      register,
      logout,
    }),
    [user, login, register, logout],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
