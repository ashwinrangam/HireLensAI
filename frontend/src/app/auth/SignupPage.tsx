import { FormEvent, useState } from "react";
import { Link } from "react-router";
import { AuthCard } from "./AuthLayout";
import { SocialLoginButtons } from "./SocialLoginButtons";
import { isRequired, isValidEmail, isValidPassword, passwordsMatch } from "./validation";
import { Button } from "../components/ui/button";
import { Input } from "../components/ui/input";
import { Label } from "../components/ui/label";
import { cn } from "../components/ui/utils";

type UserRole = "candidate" | "employer";

type FieldErrors = {
  name?: string;
  email?: string;
  password?: string;
  confirmPassword?: string;
  role?: string;
};

export default function SignupPage() {
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [role, setRole] = useState<UserRole>("candidate");
  const [errors, setErrors] = useState<FieldErrors>({});

  function validate() {
    const next: FieldErrors = {};
    if (!isRequired(name)) next.name = "Name is required.";
    if (!isRequired(email)) next.email = "Email is required.";
    else if (!isValidEmail(email)) next.email = "Enter a valid email address.";
    if (!isRequired(password)) next.password = "Password is required.";
    else if (!isValidPassword(password)) next.password = "Password must be at least 8 characters.";
    if (!isRequired(confirmPassword)) next.confirmPassword = "Please confirm your password.";
    else if (!passwordsMatch(password, confirmPassword)) next.confirmPassword = "Passwords do not match.";
    if (!role) next.role = "Select a role.";
    setErrors(next);
    return Object.keys(next).length === 0;
  }

  function handleSubmit(e: FormEvent) {
    e.preventDefault();
    if (!validate()) return;
    // Placeholder — backend integration pending
  }

  return (
    <AuthCard
      title="Create account"
      description="Join HireLensAI as a candidate or employer."
      footer={
        <p className="text-foreground/55">
          Already have an account?{" "}
          <Link to="/auth/login" className="font-medium text-foreground hover:underline">
            Sign in
          </Link>
        </p>
      }
    >
      <form onSubmit={handleSubmit} className="space-y-4" noValidate>
        <div className="space-y-2">
          <Label htmlFor="signup-name">Full name</Label>
          <Input
            id="signup-name"
            autoComplete="name"
            value={name}
            onChange={(e) => setName(e.target.value)}
            aria-invalid={!!errors.name}
            placeholder="Alex Morgan"
          />
          {errors.name && <p className="text-xs text-destructive">{errors.name}</p>}
        </div>

        <div className="space-y-2">
          <Label htmlFor="signup-email">Email</Label>
          <Input
            id="signup-email"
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
          <Label>I am joining as</Label>
          <div className="grid grid-cols-2 gap-2">
            {(["candidate", "employer"] as UserRole[]).map((option) => (
              <button
                key={option}
                type="button"
                onClick={() => setRole(option)}
                className={cn(
                  "rounded-lg border px-3 py-2.5 text-sm font-medium capitalize transition-colors",
                  role === option
                    ? "border-primary bg-primary text-primary-foreground"
                    : "border-border bg-background text-foreground/70 hover:bg-muted",
                )}
              >
                {option}
              </button>
            ))}
          </div>
          {errors.role && <p className="text-xs text-destructive">{errors.role}</p>}
        </div>

        <div className="space-y-2">
          <Label htmlFor="signup-password">Password</Label>
          <Input
            id="signup-password"
            type="password"
            autoComplete="new-password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            aria-invalid={!!errors.password}
            placeholder="At least 8 characters"
          />
          {errors.password && <p className="text-xs text-destructive">{errors.password}</p>}
        </div>

        <div className="space-y-2">
          <Label htmlFor="signup-confirm">Confirm password</Label>
          <Input
            id="signup-confirm"
            type="password"
            autoComplete="new-password"
            value={confirmPassword}
            onChange={(e) => setConfirmPassword(e.target.value)}
            aria-invalid={!!errors.confirmPassword}
            placeholder="Repeat password"
          />
          {errors.confirmPassword && <p className="text-xs text-destructive">{errors.confirmPassword}</p>}
        </div>

        <Button type="submit" className="w-full">
          Create account
        </Button>
      </form>

      <div className="mt-6">
        <SocialLoginButtons />
      </div>
    </AuthCard>
  );
}
