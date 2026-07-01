import { useState } from "react";
import { useNavigate } from "react-router";
import { OnboardingStepper } from "./OnboardingStepper";
import { CompanyStep } from "./CompanyStep";
import { TeamStep } from "./TeamStep";
import { HiringProfileStep } from "./HiringProfileStep";
import { SubscriptionStep } from "./SubscriptionStep";
import {
  defaultCompanyForm,
  defaultHiringProfile,
  mockPendingInvites,
  ONBOARDING_STEPS,
  type CompanyForm,
  type HiringProfileForm,
  type TeamMemberInvite,
} from "./mockOnboardingData";
import { Button } from "../components/ui/button";

const emptyInviteDraft = {
  name: "",
  email: "",
  role: "",
  permissions: "",
};

export default function EmployerOnboardingPage() {
  const navigate = useNavigate();
  const [currentStep, setCurrentStep] = useState(0);
  const [company, setCompany] = useState<CompanyForm>(defaultCompanyForm);
  const [invites, setInvites] = useState<TeamMemberInvite[]>(mockPendingInvites);
  const [inviteDraft, setInviteDraft] = useState(emptyInviteDraft);
  const [hiringProfile, setHiringProfile] = useState<HiringProfileForm>(defaultHiringProfile);
  const [selectedPlanId, setSelectedPlanId] = useState("growth");
  const [finished, setFinished] = useState(false);

  const isFirstStep = currentStep === 0;
  const isLastStep = currentStep === ONBOARDING_STEPS.length - 1;

  function goNext() {
    if (isLastStep) return;
    setCurrentStep((s) => s + 1);
  }

  function goBack() {
    if (isFirstStep) return;
    setCurrentStep((s) => s - 1);
  }

  function handleSkip() {
    goNext();
  }

  function handleFinish() {
    setFinished(true);
  }

  function handleAddInvite() {
    if (!inviteDraft.name.trim() && !inviteDraft.email.trim()) return;

    setInvites((prev) => [
      ...prev,
      {
        id: crypto.randomUUID(),
        name: inviteDraft.name.trim() || "Unnamed",
        email: inviteDraft.email.trim() || "no-email@placeholder.com",
        role: inviteDraft.role || "Recruiter",
        permissions: inviteDraft.permissions || "View only",
      },
    ]);
    setInviteDraft(emptyInviteDraft);
  }

  function handleRemoveInvite(id: string) {
    setInvites((prev) => prev.filter((invite) => invite.id !== id));
  }

  if (finished) {
    return (
      <div className="mx-auto max-w-lg py-10 text-center">
        <div className="rounded-xl border border-border/70 bg-white px-6 py-10 sm:px-10">
          <h1 className="text-2xl font-semibold text-foreground">You're all set!</h1>
          <p className="mt-2 text-sm text-foreground/55">
            Your company profile is ready. Start posting jobs and managing candidates on HireLensAI.
          </p>
          <Button type="button" className="mt-6" onClick={() => navigate("/employer")}>
            Go to dashboard
          </Button>
        </div>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-4xl space-y-6">
      <div>
        <h1
          className="text-2xl tracking-tight text-foreground"
          style={{ fontFamily: "'DM Serif Display', serif" }}
        >
          Employer onboarding
        </h1>
        <p className="mt-1 text-sm text-foreground/55">
          {ONBOARDING_STEPS[currentStep].description}
        </p>
      </div>

      <OnboardingStepper currentStep={currentStep} onStepClick={setCurrentStep} />

      <div className="rounded-xl border border-border/70 bg-white px-5 py-6 sm:px-8 sm:py-8">
        {currentStep === 0 && <CompanyStep value={company} onChange={setCompany} />}
        {currentStep === 1 && (
          <TeamStep
            invites={invites}
            draft={inviteDraft}
            onDraftChange={setInviteDraft}
            onAddInvite={handleAddInvite}
            onRemoveInvite={handleRemoveInvite}
          />
        )}
        {currentStep === 2 && <HiringProfileStep value={hiringProfile} onChange={setHiringProfile} />}
        {currentStep === 3 && (
          <SubscriptionStep selectedPlanId={selectedPlanId} onSelectPlan={setSelectedPlanId} />
        )}
      </div>

      <div className="flex flex-col-reverse gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div>
          {!isFirstStep && (
            <Button type="button" variant="outline" onClick={goBack}>
              Back
            </Button>
          )}
        </div>

        <div className="flex flex-col gap-2 sm:flex-row sm:items-center">
          {!isLastStep && (
            <Button type="button" variant="ghost" onClick={handleSkip}>
              Skip
            </Button>
          )}
          {isLastStep ? (
            <Button type="button" onClick={handleFinish}>
              Finish
            </Button>
          ) : (
            <Button type="button" onClick={goNext}>
              Next
            </Button>
          )}
        </div>
      </div>
    </div>
  );
}
