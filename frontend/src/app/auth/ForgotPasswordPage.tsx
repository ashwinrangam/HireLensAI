import { FormEvent, useState } from "react";
import { Link } from "react-router";
import { AuthCard } from "./AuthLayout";
import { isRequired, isValidEmail } from "./validation";
import { Button } from "../components/ui/button";
import { Input } from "../components/ui/input";
import { Label } from "../components/ui/label";

type Status = "idle" | "success" | "error";

export default function ForgotPasswordPage() {
  const [email, setEmail] = useState("");
  const [error, setError] = useState("");
  const [status, setStatus] = useState<Status>("idle");

  function handleSubmit(e: FormEvent) {
    e.preventDefault();
    if (!isRequired(email)) {
      setError("Email is required.");
      setStatus("error");
      return;
    }
    if (!isValidEmail(email)) {
      setError("Enter a valid email address.");
      setStatus("error");
      return;
    }
    setError("");
    setStatus("success");
  }

  return (
    <AuthCard
      title="Reset password"
      description="Enter your email and we'll send a reset link when the service is connected."
      footer={
        <Link to="/auth/login" className="text-foreground/55 hover:text-foreground hover:underline">
          Back to sign in
        </Link>
      }
    >
      <form onSubmit={handleSubmit} className="space-y-4" noValidate>
        <div className="space-y-2">
          <Label htmlFor="forgot-email">Email</Label>
          <Input
            id="forgot-email"
            type="email"
            autoComplete="email"
            value={email}
            onChange={(e) => {
              setEmail(e.target.value);
              if (status !== "idle") setStatus("idle");
            }}
            aria-invalid={!!error}
            placeholder="you@company.com"
          />
          {error && <p className="text-xs text-destructive">{error}</p>}
        </div>

        <Button type="submit" className="w-full">
          Send reset link
        </Button>

        {status === "success" && (
          <p className="rounded-lg border border-border bg-muted/40 px-3 py-2.5 text-sm text-foreground/70">
            If an account exists for <strong>{email}</strong>, a reset link will be sent. (Placeholder — backend pending.)
          </p>
        )}

        {status === "error" && !error && (
          <p className="rounded-lg border border-destructive/30 bg-destructive/5 px-3 py-2.5 text-sm text-destructive">
            Something went wrong. Please try again.
          </p>
        )}
      </form>
    </AuthCard>
  );
}
