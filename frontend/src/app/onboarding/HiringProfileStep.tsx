import type { HiringProfileForm } from "./mockOnboardingData";
import {
  EMPLOYMENT_TYPE_OPTIONS,
  HIRING_ROLE_OPTIONS,
  LOCATION_OPTIONS,
  SENIORITY_OPTIONS,
  WORK_PREFERENCE_OPTIONS,
} from "./mockOnboardingData";
import { Label } from "../components/ui/label";
import { cn } from "../components/ui/utils";

type HiringProfileStepProps = {
  value: HiringProfileForm;
  onChange: (value: HiringProfileForm) => void;
};

function toggleItem(list: string[], item: string) {
  return list.includes(item) ? list.filter((i) => i !== item) : [...list, item];
}

type ChipGroupProps = {
  label: string;
  options: string[];
  selected: string[];
  onToggle: (item: string) => void;
};

function ChipGroup({ label, options, selected, onToggle }: ChipGroupProps) {
  return (
    <div className="space-y-2">
      <Label>{label}</Label>
      <div className="flex flex-wrap gap-2">
        {options.map((option) => {
          const isSelected = selected.includes(option);
          return (
            <button
              key={option}
              type="button"
              onClick={() => onToggle(option)}
              className={cn(
                "rounded-full border px-3 py-1.5 text-xs font-medium transition-colors",
                isSelected
                  ? "border-[#3d7a52] bg-[#eaf2ec] text-[#1a3d2e]"
                  : "border-border bg-white text-foreground/60 hover:border-foreground/20",
              )}
            >
              {option}
            </button>
          );
        })}
      </div>
    </div>
  );
}

export function HiringProfileStep({ value, onChange }: HiringProfileStepProps) {
  function updateField<K extends keyof HiringProfileForm>(field: K, fieldValue: HiringProfileForm[K]) {
    onChange({ ...value, [field]: fieldValue });
  }

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-lg font-semibold text-foreground">Hiring profile</h2>
        <p className="mt-1 text-sm text-foreground/55">
          Tell us what you hire for so AI can surface the best-matched candidates.
        </p>
      </div>

      <div className="space-y-5">
        <ChipGroup
          label="Hiring roles"
          options={HIRING_ROLE_OPTIONS}
          selected={value.roles}
          onToggle={(item) => updateField("roles", toggleItem(value.roles, item))}
        />

        <ChipGroup
          label="Locations"
          options={LOCATION_OPTIONS}
          selected={value.locations}
          onToggle={(item) => updateField("locations", toggleItem(value.locations, item))}
        />

        <ChipGroup
          label="Employment types"
          options={EMPLOYMENT_TYPE_OPTIONS}
          selected={value.employmentTypes}
          onToggle={(item) => updateField("employmentTypes", toggleItem(value.employmentTypes, item))}
        />

        <ChipGroup
          label="Seniority levels"
          options={SENIORITY_OPTIONS}
          selected={value.seniorityLevels}
          onToggle={(item) => updateField("seniorityLevels", toggleItem(value.seniorityLevels, item))}
        />

        <div className="space-y-2">
          <Label>Work preference</Label>
          <div className="grid grid-cols-1 gap-2 sm:grid-cols-3">
            {WORK_PREFERENCE_OPTIONS.map((option) => (
              <button
                key={option.value}
                type="button"
                onClick={() => updateField("workPreference", option.value)}
                className={cn(
                  "rounded-lg border px-4 py-3 text-sm font-medium transition-colors",
                  value.workPreference === option.value
                    ? "border-[#3d7a52] bg-[#eaf2ec] text-[#1a3d2e]"
                    : "border-border bg-white text-foreground/65 hover:border-foreground/20",
                )}
              >
                {option.label}
              </button>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
