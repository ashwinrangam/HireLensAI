import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from "react";
import type { Session, User } from "@supabase/supabase-js";
import {
  assertSupabaseConfigured,
  isSupabaseConfigured,
  supabase,
} from "../../lib/supabase";
import type { Profile, ProfileRole } from "../../types/db";
import {
  clearSession as clearSpringSession,
  getSession as getSpringSession,
  setSession as setSpringSession,
  type AuthUser,
  type BackendRole,
} from "../lib/tokenStore";
import {
  forgotPasswordRequest,
  loginRequest,
  logoutRequest,
  signupRequest,
} from "./authApi";
import { ApiError } from "../lib/apiClient";

export type DashboardArea = "candidate" | "employer" | "admin";

/** Which kind of account a user signed up as. */
export type AccountType = "candidate" | "employer";

/** Sub-type for employer accounts. */
export type EmployerKind = "individual" | "company";

const SPRING_META_KEY = "hirelens.auth.meta";

type SpringAuthMeta = {
  fullName: string;
  accountType: AccountType;
  companyName?: string;
  employerKind?: EmployerKind;
};

function readSpringMeta(): SpringAuthMeta | null {
  try {
    const raw = localStorage.getItem(SPRING_META_KEY);
    if (!raw) return null;
    return JSON.parse(raw) as SpringAuthMeta;
  } catch {
    return null;
  }
}

function writeSpringMeta(meta: SpringAuthMeta | null): void {
  try {
    if (!meta) localStorage.removeItem(SPRING_META_KEY);
    else localStorage.setItem(SPRING_META_KEY, JSON.stringify(meta));
  } catch {
    // Ignore storage failures.
  }
}

function roleToAccountType(role: BackendRole): AccountType {
  return role === "CANDIDATE" ? "candidate" : "employer";
}

/** Builds a Supabase-shaped User so the rest of the UI can stay provider-agnostic. */
function springUserFromAuth(authUser: AuthUser, meta: SpringAuthMeta | null): User {
  const accountType = meta?.accountType ?? roleToAccountType(authUser.role);
  const fullName = meta?.fullName ?? authUser.email.split("@")[0] ?? "User";
  return {
    id: String(authUser.id),
    email: authUser.email,
    app_metadata: { provider: "spring", providers: ["email"] },
    user_metadata: {
      full_name: fullName,
      account_type: accountType,
      ...(meta?.companyName ? { company_name: meta.companyName } : {}),
      ...(meta?.employerKind ? { employer_kind: meta.employerKind } : {}),
    },
    aud: "authenticated",
    created_at: new Date().toISOString(),
  } as User;
}

function springProfileFromAuth(authUser: AuthUser, meta: SpringAuthMeta | null): Profile | null {
  const accountType = meta?.accountType ?? roleToAccountType(authUser.role);
  if (accountType === "candidate") return null;
  return {
    id: String(authUser.id),
    email: authUser.email,
    company_id: `spring-company-${authUser.id}`,
    full_name: meta?.fullName ?? authUser.email,
    role: "owner" as ProfileRole,
    created_at: new Date().toISOString(),
  };
}

/**
 * Reads the account type from the Supabase user metadata. Accounts created
 * before this field existed are treated as employers for backward compatibility.
 */
export function accountTypeFromUser(user: User | null): AccountType {
  const value = (user?.user_metadata as { account_type?: string } | undefined)?.account_type;
  return value === "candidate" ? "candidate" : "employer";
}

export function roleToArea(_role: ProfileRole | null): DashboardArea {
  return "employer";
}

export function homePathForRole(_role: ProfileRole | null): string {
  return "/employer";
}

/** Post-auth landing path based on the account type stored in user metadata. */
export function homePathForUser(user: User | null): string {
  return accountTypeFromUser(user) === "candidate" ? "/candidate" : "/employer";
}

export class AuthError extends Error {
  constructor(message: string) {
    super(message);
    this.name = "AuthError";
  }
}

type AuthContextValue = {
  user: User | null;
  profile: Profile | null;
  session: Session | null;
  loading: boolean;
  isAuthenticated: boolean;
  area: DashboardArea | null;
  signIn: (email: string, password: string) => Promise<User | null>;
  signUp: (params: {
    email: string;
    password: string;
    fullName: string;
    accountType: AccountType;
    /** Required for employer/company accounts; synthesized for individuals. */
    companyName?: string;
    employerKind?: EmployerKind;
  }) => Promise<{ needsEmailConfirmation: boolean }>;
  signOut: () => Promise<void>;
  forgotPassword: (email: string) => Promise<void>;
  refreshProfile: () => Promise<Profile | null>;
  /** @deprecated Use signIn */
  login: (email: string, password: string) => Promise<{ email: string }>;
  /** @deprecated Use signOut */
  logout: () => Promise<void>;
};

const AuthContext = createContext<AuthContextValue | null>(null);

async function fetchProfile(userId: string): Promise<Profile | null> {
  const { data, error } = await supabase
    .from("profiles")
    .select("*")
    .eq("id", userId)
    .maybeSingle();

  if (error) {
    throw new AuthError(error.message);
  }

  return data;
}

/**
 * Creates the candidate's `candidates` row. Best-effort: the candidate pages
 * also create it on demand, so a failure here must not block sign-in.
 */
async function ensureCandidateRow(fullName?: string | null): Promise<void> {
  await supabase.rpc("ensure_candidate_profile", { p_full_name: fullName ?? null });
}

async function completeOnboardingFromMetadata(user: User): Promise<Profile | null> {
  const meta = user.user_metadata as {
    full_name?: string;
    company_name?: string;
    account_type?: string;
  };
  // Candidates have no company workspace, just their own candidate row.
  if (meta.account_type === "candidate") {
    await ensureCandidateRow(meta.full_name);
    return null;
  }
  const fullName = meta.full_name?.trim();
  const companyName = meta.company_name?.trim();
  if (!fullName || !companyName) return null;

  const { error: rpcError } = await supabase.rpc("complete_employer_signup", {
    p_full_name: fullName,
    p_company_name: companyName,
  });
  if (rpcError) {
    throw new AuthError(rpcError.message);
  }
  return fetchProfile(user.id);
}

function toAuthError(err: unknown, fallback: string): AuthError {
  if (err instanceof AuthError) return err;
  if (err instanceof ApiError) return new AuthError(err.message);
  if (err instanceof Error) {
    if (/failed to fetch|networkerror|load failed/i.test(err.message)) {
      return new AuthError(
        "Cannot reach the auth server. Start the Spring backend on port 8080, or configure a valid Supabase project in frontend/.env.",
      );
    }
    return new AuthError(err.message);
  }
  return new AuthError(fallback);
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<Session | null>(null);
  const [user, setUser] = useState<User | null>(null);
  const [profile, setProfile] = useState<Profile | null>(null);
  const [loading, setLoading] = useState(true);
  /** Spring JWT mode is used when Supabase env vars are missing. */
  const useSpringAuth = !isSupabaseConfigured;

  const refreshProfile = useCallback(async () => {
    if (!user) {
      setProfile(null);
      return null;
    }
    if (useSpringAuth) {
      const spring = getSpringSession();
      const next = spring ? springProfileFromAuth(spring.user, readSpringMeta()) : null;
      setProfile(next);
      return next;
    }
    const next = await fetchProfile(user.id);
    setProfile(next);
    return next;
  }, [user, useSpringAuth]);

  useEffect(() => {
    if (useSpringAuth) {
      const spring = getSpringSession();
      if (spring) {
        const meta = readSpringMeta();
        const nextUser = springUserFromAuth(spring.user, meta);
        setUser(nextUser);
        setProfile(springProfileFromAuth(spring.user, meta));
        // Minimal session stub so isAuthenticated stays true in Spring mode.
        setSession({ access_token: spring.accessToken } as Session);
      }
      setLoading(false);
      return;
    }

    // A leftover Spring session would otherwise leak that account's identity
    // into pages that read it directly.
    if (getSpringSession()) {
      clearSpringSession();
      writeSpringMeta(null);
    }

    let mounted = true;

    async function init() {
      const { data, error } = await supabase.auth.getSession();
      if (!mounted) return;
      if (error) {
        console.error("[auth] getSession failed:", error.message);
      }
      setSession(data.session);
      setUser(data.session?.user ?? null);
      setLoading(false);
    }

    void init();

    const {
      data: { subscription },
    } = supabase.auth.onAuthStateChange((_event, nextSession) => {
      setSession(nextSession);
      setUser(nextSession?.user ?? null);
      setLoading(false);
    });

    return () => {
      mounted = false;
      subscription.unsubscribe();
    };
  }, [useSpringAuth]);

  useEffect(() => {
    if (useSpringAuth || !user) {
      if (!user) setProfile(null);
      return;
    }
    const currentUser = user;
    let cancelled = false;

    async function loadProfile() {
      try {
        let next = await fetchProfile(currentUser.id);
        if (!next) {
          next = await completeOnboardingFromMetadata(currentUser);
        }
        if (!cancelled) setProfile(next);
      } catch (err: unknown) {
        if (!cancelled) {
          console.error("[auth] profile fetch failed:", err);
          setProfile(null);
        }
      }
    }

    void loadProfile();

    return () => {
      cancelled = true;
    };
  }, [user, useSpringAuth]);

  const signIn = useCallback(
    async (email: string, password: string) => {
      if (useSpringAuth) {
        try {
          const auth = await loginRequest({ email: email.trim(), password });
          setSpringSession({
            accessToken: auth.accessToken,
            refreshToken: auth.refreshToken,
            user: auth.user,
          });
          const meta = readSpringMeta() ?? {
            fullName: auth.user.email.split("@")[0] ?? "User",
            accountType: roleToAccountType(auth.user.role),
          };
          writeSpringMeta(meta);
          const nextUser = springUserFromAuth(auth.user, meta);
          setUser(nextUser);
          setProfile(springProfileFromAuth(auth.user, meta));
          setSession({ access_token: auth.accessToken } as Session);
          return nextUser;
        } catch (err) {
          throw toAuthError(err, "Unable to sign in. Please try again.");
        }
      }

      assertSupabaseConfigured();
      try {
        const { data, error } = await supabase.auth.signInWithPassword({
          email: email.trim(),
          password,
        });
        if (error) throw new AuthError(error.message);
        return data.user ?? null;
      } catch (err) {
        throw toAuthError(err, "Unable to sign in. Please try again.");
      }
    },
    [useSpringAuth],
  );

  const signUp = useCallback(
    async (params: {
      email: string;
      password: string;
      fullName: string;
      accountType: AccountType;
      companyName?: string;
      employerKind?: EmployerKind;
    }) => {
      const fullName = params.fullName.trim();
      const isCandidate = params.accountType === "candidate";
      const employerKind: EmployerKind = params.employerKind ?? "company";
      const companyName = isCandidate
        ? undefined
        : params.companyName?.trim() || `${fullName}'s workspace`;

      if (useSpringAuth) {
        try {
          const role: BackendRole = isCandidate ? "CANDIDATE" : "EMPLOYER_ADMIN";
          const auth = await signupRequest({
            email: params.email.trim(),
            password: params.password,
            role,
          });
          const meta: SpringAuthMeta = {
            fullName,
            accountType: params.accountType,
            companyName,
            employerKind: isCandidate ? undefined : employerKind,
          };
          writeSpringMeta(meta);
          setSpringSession({
            accessToken: auth.accessToken,
            refreshToken: auth.refreshToken,
            user: auth.user,
          });
          const nextUser = springUserFromAuth(auth.user, meta);
          setUser(nextUser);
          setProfile(springProfileFromAuth(auth.user, meta));
          setSession({ access_token: auth.accessToken } as Session);
          return { needsEmailConfirmation: false };
        } catch (err) {
          throw toAuthError(err, "Unable to create account. Please try again.");
        }
      }

      assertSupabaseConfigured();

      const metadata: Record<string, string> = {
        full_name: fullName,
        account_type: params.accountType,
      };
      if (!isCandidate && companyName) {
        metadata.company_name = companyName;
        metadata.employer_kind = employerKind;
      }

      let data;
      try {
        const result = await supabase.auth.signUp({
          email: params.email.trim(),
          password: params.password,
          options: { data: metadata },
        });
        data = result.data;
        if (result.error) throw new AuthError(result.error.message);
      } catch (err) {
        throw toAuthError(
          err,
          "Unable to create account. Please try again.",
        );
      }
      if (!data.user) throw new AuthError("Signup failed — no user returned.");

      if (!data.session) {
        return { needsEmailConfirmation: true };
      }

      if (isCandidate) {
        await ensureCandidateRow(fullName);
      } else if (companyName) {
        const { error: rpcError } = await supabase.rpc("complete_employer_signup", {
          p_full_name: fullName,
          p_company_name: companyName,
        });
        if (rpcError) throw new AuthError(rpcError.message);
        const nextProfile = await fetchProfile(data.user.id);
        setProfile(nextProfile);
      }

      return { needsEmailConfirmation: false };
    },
    [useSpringAuth],
  );

  const signOut = useCallback(async () => {
    if (useSpringAuth) {
      const refresh = getSpringSession()?.refreshToken;
      try {
        if (refresh) await logoutRequest(refresh);
      } catch {
        // Still clear local session if the network call fails.
      }
      clearSpringSession();
      writeSpringMeta(null);
      setUser(null);
      setProfile(null);
      setSession(null);
      return;
    }

    assertSupabaseConfigured();
    const { error } = await supabase.auth.signOut();
    if (error) throw new AuthError(error.message);
    setProfile(null);
  }, [useSpringAuth]);

  const forgotPassword = useCallback(
    async (email: string) => {
      if (useSpringAuth) {
        try {
          await forgotPasswordRequest(email.trim());
        } catch (err) {
          throw toAuthError(err, "Unable to start password reset.");
        }
        return;
      }

      assertSupabaseConfigured();
      const redirectTo = `${window.location.origin}/login`;
      const { error } = await supabase.auth.resetPasswordForEmail(email.trim(), {
        redirectTo,
      });
      if (error) throw new AuthError(error.message);
    },
    [useSpringAuth],
  );

  const login = useCallback(
    async (email: string, password: string) => {
      await signIn(email, password);
      return { email: email.trim() };
    },
    [signIn],
  );

  const value = useMemo<AuthContextValue>(
    () => ({
      user,
      profile,
      session,
      loading,
      isAuthenticated: !!session && !!user,
      area: !user
        ? null
        : accountTypeFromUser(user) === "candidate"
          ? "candidate"
          : profile?.company_id
            ? "employer"
            : null,
      signIn,
      signUp,
      signOut,
      forgotPassword,
      refreshProfile,
      login,
      logout: signOut,
    }),
    [
      user,
      profile,
      session,
      loading,
      signIn,
      signUp,
      signOut,
      forgotPassword,
      refreshProfile,
      login,
    ],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth must be used within an AuthProvider");
  return ctx;
}
