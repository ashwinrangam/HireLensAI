import { Check, CreditCard, Lock } from "lucide-react";
import type { SubscriptionPlan } from "./mockOnboardingData";
import { SUBSCRIPTION_PLANS } from "./mockOnboardingData";
import { Badge } from "../components/ui/badge";
import { Button } from "../components/ui/button";
import { Input } from "../components/ui/input";
import { Label } from "../components/ui/label";
import { cn } from "../components/ui/utils";

type SubscriptionStepProps = {
  selectedPlanId: string;
  onSelectPlan: (planId: string) => void;
};

function PlanCard({
  plan,
  selected,
  onSelect,
}: {
  plan: SubscriptionPlan;
  selected: boolean;
  onSelect: () => void;
}) {
  return (
    <button
      type="button"
      onClick={onSelect}
      className={cn(
        "flex h-full flex-col rounded-xl border p-5 text-left transition-colors",
        selected
          ? "border-[#3d7a52] bg-[#eaf2ec]/40 ring-1 ring-[#3d7a52]/30"
          : "border-border/70 bg-white hover:border-foreground/20",
      )}
    >
      <div className="flex items-start justify-between gap-2">
        <div>
          <h3 className="text-base font-semibold text-foreground">{plan.name}</h3>
          <p className="mt-1 text-xs text-foreground/50">{plan.description}</p>
        </div>
        {plan.recommended && (
          <Badge className="shrink-0 border-transparent bg-[#3d7a52] text-white hover:bg-[#3d7a52]">
            Popular
          </Badge>
        )}
      </div>

      <div className="mt-4 flex items-baseline gap-0.5">
        <span className="text-2xl font-semibold text-foreground">{plan.price}</span>
        {plan.period && <span className="text-sm text-foreground/50">{plan.period}</span>}
      </div>

      <ul className="mt-4 flex-1 space-y-2">
        {plan.features.map((feature) => (
          <li key={feature} className="flex items-start gap-2 text-xs text-foreground/65">
            <Check className="mt-0.5 h-3.5 w-3.5 shrink-0 text-[#3d7a52]" />
            {feature}
          </li>
        ))}
      </ul>

      <div
        className={cn(
          "mt-4 rounded-md border px-3 py-2 text-center text-xs font-medium",
          selected ? "border-[#3d7a52] bg-[#3d7a52] text-white" : "border-border text-foreground/50",
        )}
      >
        {selected ? "Selected" : "Select plan"}
      </div>
    </button>
  );
}

export function SubscriptionStep({ selectedPlanId, onSelectPlan }: SubscriptionStepProps) {
  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-lg font-semibold text-foreground">Choose a subscription</h2>
        <p className="mt-1 text-sm text-foreground/55">
          Pick a plan that fits your hiring volume. You can change plans anytime.
        </p>
      </div>

      <div className="grid gap-4 lg:grid-cols-3">
        {SUBSCRIPTION_PLANS.map((plan) => (
          <PlanCard
            key={plan.id}
            plan={plan}
            selected={selectedPlanId === plan.id}
            onSelect={() => onSelectPlan(plan.id)}
          />
        ))}
      </div>

      <div className="rounded-xl border border-border/70 bg-muted/10 p-4 sm:p-5">
        <div className="mb-4 flex items-center gap-2">
          <CreditCard className="h-4 w-4 text-foreground/50" />
          <h3 className="text-sm font-semibold text-foreground">Payment details</h3>
          <Badge variant="outline" className="ml-auto text-[10px]">
            Placeholder
          </Badge>
        </div>

        <div className="grid gap-4 sm:grid-cols-2">
          <div className="space-y-2 sm:col-span-2">
            <Label htmlFor="card-name">Name on card</Label>
            <Input id="card-name" placeholder="Alex Morgan" disabled />
          </div>
          <div className="space-y-2 sm:col-span-2">
            <Label htmlFor="card-number">Card number</Label>
            <Input id="card-number" placeholder="•••• •••• •••• ••••" disabled />
          </div>
          <div className="space-y-2">
            <Label htmlFor="card-expiry">Expiry</Label>
            <Input id="card-expiry" placeholder="MM / YY" disabled />
          </div>
          <div className="space-y-2">
            <Label htmlFor="card-cvc">CVC</Label>
            <Input id="card-cvc" placeholder="•••" disabled />
          </div>
        </div>

        <div className="mt-4 flex items-center gap-2 text-xs text-foreground/45">
          <Lock className="h-3.5 w-3.5" />
          Payment integration coming soon — no charges will be made.
        </div>

        <Button type="button" variant="outline" size="sm" className="mt-4" disabled>
          Add payment method
        </Button>
      </div>
    </div>
  );
}
