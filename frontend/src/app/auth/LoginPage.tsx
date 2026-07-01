import { FormEvent, useState } from "react";
import { Link } from "react-router";
import { AuthCard } from "./AuthLayout";
import { SocialLoginButtons } from "./SocialLoginButtons";
import { isRequired, isValidEmail } from "./validation";
import { Button } from "../components/ui/button";
import { Input } from "../components/ui/input";
import { Label } from "../components/ui/label";

type FieldErrors = {
  email?: string;
  password?: string;
};

export default function LoginPage() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [errors, setErrors] = useState<FieldErrors>({});
  const [submitted, setSubmitted] = useState(false);

  function validate() {
    const next: FieldErrors = {};
    if (!isRequired(email)) next.email = "Email is required.";
    else if (!isValidEmail(email)) next.email = "Enter a valid email address.";
    if (!isRequired(password)) next.password = "Password is required.";
    setErrors(next);
    return Object.keys(next).length === 0;
  }

  function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setSubmitted(true);
    if (!validate()) return;
    // Placeholder — backend integration pending
  }

  return (
    <AuthCard
      title="Sign in"
      description="Welcome back. Sign in to access your HireLensAI workspace."
      footer={
        <p className="text-foreground/55">
          Don&apos;t have an account?{" "}
          <Link to="/auth/signup" className="font-medium text-foreground hover:underline">
            Create one
          </Link>
        </p>
      }
    >
      <form onSubmit={handleSubmit} className="space-y-4" noValidate>
        <div className="space-y-2">
          <Label htmlFor="login-email">Email</Label>
          <Input
            id="login-email"
            type="email"
            autoComplete="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            aria-invalid={!!errors.email}
            placeholder="you@company.com"
          />
          {errors.email && <p className="text-xs text-destructive">{errors.email}</p>}
        </div>

        <div className="space-y-2">
          <div className="flex items-center justify-between">
            <Label htmlFor="login-password">Password</Label>
            <Link to="/auth/forgot-password" className="text-xs text-foreground/55 hover:text-foreground hover:underline">
              Forgot password?
            </Link>
          </div>
          <Input
            id="login-password"
            type="password"
            autoComplete="current-password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            aria-invalid={!!errors.password}
            placeholder="••••••••"
          />
          {errors.password && <p className="text-xs text-destructive">{errors.password}</p>}
        </div>

        <Button type="submit" className="w-full">
          Sign in
        </Button>

        {submitted && Object.keys(errors).length === 0 && (
          <p className="text-center text-xs text-foreground/45">
            Authentication service not connected yet — form validation passed.
          </p>
        )}
      </form>

      <div className="mt-6">
        <SocialLoginButtons />
      </div>
    </AuthCard>
  );
}
