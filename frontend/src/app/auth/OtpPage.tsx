import { FormEvent, useState } from "react";
import { Link } from "react-router";
import { AuthCard } from "./AuthLayout";
import { isValidOtp } from "./validation";
import { Button } from "../components/ui/button";
import { InputOTP, InputOTPGroup, InputOTPSlot } from "../components/ui/input-otp";
import { Label } from "../components/ui/label";

type OtpStatus = "idle" | "invalid" | "expired" | "success";

export default function OtpPage() {
  const [otp, setOtp] = useState("");
  const [status, setStatus] = useState<OtpStatus>("idle");
  const [resendMessage, setResendMessage] = useState("");

  function handleSubmit(e: FormEvent) {
    e.preventDefault();
    if (!isValidOtp(otp)) {
      setStatus("invalid");
      return;
    }
    // Placeholder: "000000" simulates expired, any other valid 6-digit code passes validation demo
    if (otp === "000000") {
      setStatus("expired");
      return;
    }
    setStatus("success");
  }

  function handleResend() {
    setResendMessage("A new code has been sent. (Placeholder — backend pending.)");
    setStatus("idle");
    setOtp("");
  }

  return (
    <AuthCard
      title="Verify code"
      description="Enter the 6-digit code sent to your email."
      footer={
        <Link to="/auth/login" className="text-foreground/55 hover:text-foreground hover:underline">
          Back to sign in
        </Link>
      }
    >
      <form onSubmit={handleSubmit} className="space-y-5" noValidate>
        <div className="space-y-3">
          <Label htmlFor="otp-input">One-time password</Label>
          <InputOTP id="otp-input" maxLength={6} value={otp} onChange={setOtp}>
            <InputOTPGroup>
              {Array.from({ length: 6 }).map((_, i) => (
                <InputOTPSlot key={i} index={i} />
              ))}
            </InputOTPGroup>
          </InputOTP>

          {status === "invalid" && (
            <p className="text-xs text-destructive">Enter a valid 6-digit code.</p>
          )}
          {status === "expired" && (
            <p className="text-xs text-destructive">This code has expired. Request a new one below.</p>
          )}
          {status === "success" && (
            <p className="text-xs text-foreground/60">Code verified. (Placeholder — backend pending.)</p>
          )}
        </div>

        <Button type="submit" className="w-full">
          Verify
        </Button>

        <div className="flex flex-col items-center gap-2 text-sm">
          <button
            type="button"
            onClick={handleResend}
            className="text-foreground/60 hover:text-foreground hover:underline"
          >
            Resend code
          </button>
          {resendMessage && <p className="text-xs text-foreground/45">{resendMessage}</p>}
        </div>
      </form>
    </AuthCard>
  );
}
