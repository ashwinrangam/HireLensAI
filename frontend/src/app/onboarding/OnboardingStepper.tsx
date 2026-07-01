import { Check } from "lucide-react";
import { cn } from "../components/ui/utils";
import { ONBOARDING_STEPS } from "./mockOnboardingData";

type OnboardingStepperProps = {
  currentStep: number;
  onStepClick?: (step: number) => void;
};

export function OnboardingStepper({ currentStep, onStepClick }: OnboardingStepperProps) {
  return (
    <nav aria-label="Onboarding progress" className="w-full">
      {/* Desktop stepper */}
      <ol className="hidden sm:flex sm:items-center sm:justify-between">
        {ONBOARDING_STEPS.map((step, index) => {
          const isComplete = index < currentStep;
          const isCurrent = index === currentStep;
          const isClickable = onStepClick && index <= currentStep;

          return (
            <li key={step.id} className="relative flex flex-1 flex-col items-center">
              {index > 0 && (
                <span
                  className={cn(
                    "absolute right-1/2 top-4 h-0.5 w-full -translate-y-1/2 translate-x-1/2",
                    isComplete ? "bg-[#3d7a52]" : "bg-border",
                  )}
                  aria-hidden
                />
              )}
              <button
                type="button"
                disabled={!isClickable}
                onClick={() => isClickable && onStepClick?.(index)}
                className={cn(
                  "relative z-10 flex h-8 w-8 items-center justify-center rounded-full border-2 text-xs font-semibold transition-colors",
                  isComplete && "border-[#3d7a52] bg-[#3d7a52] text-white",
                  isCurrent && !isComplete && "border-[#3d7a52] bg-white text-[#3d7a52]",
                  !isComplete && !isCurrent && "border-border bg-white text-foreground/40",
                  isClickable && "cursor-pointer hover:border-[#3d7a52]/70",
                  !isClickable && "cursor-default",
                )}
                aria-current={isCurrent ? "step" : undefined}
              >
                {isComplete ? <Check className="h-4 w-4" /> : index + 1}
              </button>
              <span
                className={cn(
                  "mt-2 text-xs font-medium",
                  isCurrent ? "text-foreground" : "text-foreground/50",
                )}
              >
                {step.label}
              </span>
            </li>
          );
        })}
      </ol>

      {/* Mobile progress */}
      <div className="sm:hidden">
        <div className="flex items-center justify-between text-xs text-foreground/50">
          <span>
            Step {currentStep + 1} of {ONBOARDING_STEPS.length}
          </span>
          <span className="font-medium text-foreground">{ONBOARDING_STEPS[currentStep].label}</span>
        </div>
        <div className="mt-2 h-1.5 overflow-hidden rounded-full bg-muted">
          <div
            className="h-full rounded-full bg-[#3d7a52] transition-all duration-300"
            style={{ width: `${((currentStep + 1) / ONBOARDING_STEPS.length) * 100}%` }}
          />
        </div>
      </div>
    </nav>
  );
}
