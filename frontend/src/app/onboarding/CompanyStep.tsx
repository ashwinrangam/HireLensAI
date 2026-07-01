import { Building2, UploadCloud } from "lucide-react";
import type { CompanyForm } from "./mockOnboardingData";
import { COMPANY_SIZE_OPTIONS, INDUSTRY_OPTIONS } from "./mockOnboardingData";
import { Button } from "../components/ui/button";
import { Input } from "../components/ui/input";
import { Label } from "../components/ui/label";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "../components/ui/select";

type CompanyStepProps = {
  value: CompanyForm;
  onChange: (value: CompanyForm) => void;
};

export function CompanyStep({ value, onChange }: CompanyStepProps) {
  function updateField<K extends keyof CompanyForm>(field: K, fieldValue: CompanyForm[K]) {
    onChange({ ...value, [field]: fieldValue });
  }

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-lg font-semibold text-foreground">Company setup</h2>
        <p className="mt-1 text-sm text-foreground/55">
          Add your organization details so candidates know who you are.
        </p>
      </div>

      <div className="grid gap-4 sm:grid-cols-2">
        <div className="space-y-2 sm:col-span-2">
          <Label htmlFor="company-name">Company name</Label>
          <Input
            id="company-name"
            value={value.name}
            onChange={(e) => updateField("name", e.target.value)}
            placeholder="Northwind Labs"
          />
        </div>

        <div className="space-y-2">
          <Label htmlFor="company-website">Website</Label>
          <Input
            id="company-website"
            type="url"
            value={value.website}
            onChange={(e) => updateField("website", e.target.value)}
            placeholder="https://northwind.io"
          />
        </div>

        <div className="space-y-2">
          <Label htmlFor="company-location">Location</Label>
          <Input
            id="company-location"
            value={value.location}
            onChange={(e) => updateField("location", e.target.value)}
            placeholder="San Francisco, CA"
          />
        </div>

        <div className="space-y-2">
          <Label>Industry</Label>
          <Select value={value.industry} onValueChange={(v) => updateField("industry", v)}>
            <SelectTrigger className="w-full">
              <SelectValue placeholder="Select industry" />
            </SelectTrigger>
            <SelectContent>
              {INDUSTRY_OPTIONS.map((option) => (
                <SelectItem key={option} value={option}>
                  {option}
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
        </div>

        <div className="space-y-2">
          <Label>Company size</Label>
          <Select value={value.size} onValueChange={(v) => updateField("size", v)}>
            <SelectTrigger className="w-full">
              <SelectValue placeholder="Select size" />
            </SelectTrigger>
            <SelectContent>
              {COMPANY_SIZE_OPTIONS.map((option) => (
                <SelectItem key={option} value={option}>
                  {option}
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
        </div>
      </div>

      <div className="space-y-2">
        <Label>Company logo</Label>
        <div className="flex flex-col items-center justify-center rounded-lg border border-dashed border-border bg-muted/20 px-6 py-8 text-center sm:flex-row sm:justify-between sm:px-5 sm:py-5 sm:text-left">
          <div className="flex flex-col items-center gap-3 sm:flex-row">
            <div className="flex h-14 w-14 shrink-0 items-center justify-center rounded-lg border border-border/60 bg-white">
              {value.logoFileName ? (
                <Building2 className="h-6 w-6 text-[#3d7a52]" />
              ) : (
                <UploadCloud className="h-6 w-6 text-foreground/30" />
              )}
            </div>
            <div>
              <p className="text-sm font-medium text-foreground/70">
                {value.logoFileName ?? "Upload your company logo"}
              </p>
              <p className="mt-0.5 text-xs text-foreground/45">PNG or SVG · Max 2 MB</p>
            </div>
          </div>
          <Button
            type="button"
            variant="outline"
            size="sm"
            className="mt-4 sm:mt-0"
            onClick={() => updateField("logoFileName", "northwind-logo.png")}
          >
            Choose file
          </Button>
        </div>
      </div>
    </div>
  );
}
