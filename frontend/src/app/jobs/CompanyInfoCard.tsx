import { Building2, ExternalLink, Globe, Users } from "lucide-react";
import type { CompanyInfo } from "./mockJobDetails";
import { Button } from "../components/ui/button";

type CompanyInfoCardProps = {
  company: CompanyInfo;
};

export function CompanyInfoCard({ company }: CompanyInfoCardProps) {
  return (
    <aside className="rounded-xl border border-border/70 bg-white p-5 sm:p-6">
      <h2 className="text-sm font-semibold text-foreground">About the company</h2>

      <div className="mt-4 flex items-start gap-3">
        <div className="flex h-14 w-14 shrink-0 items-center justify-center rounded-xl border border-border/60 bg-muted/30">
          <Building2 className="h-6 w-6 text-foreground/35" />
        </div>
        <div className="min-w-0">
          <p className="text-base font-semibold text-foreground">{company.name}</p>
          <p className="mt-0.5 text-xs text-foreground/45">Logo placeholder</p>
        </div>
      </div>

      <dl className="mt-4 space-y-2.5 text-sm">
        <div className="flex items-center gap-2 text-foreground/60">
          <Building2 className="h-3.5 w-3.5 shrink-0" />
          <dt className="sr-only">Industry</dt>
          <dd>{company.industry}</dd>
        </div>
        <div className="flex items-center gap-2 text-foreground/60">
          <Users className="h-3.5 w-3.5 shrink-0" />
          <dt className="sr-only">Company size</dt>
          <dd>{company.size}</dd>
        </div>
        <div className="flex items-center gap-2 text-foreground/60">
          <Globe className="h-3.5 w-3.5 shrink-0" />
          <dt className="sr-only">Website</dt>
          <dd className="truncate">{company.website.replace(/^https?:\/\//, "")}</dd>
        </div>
      </dl>

      <p className="mt-4 text-sm leading-relaxed text-foreground/65">{company.overview}</p>

      <Button type="button" variant="outline" size="sm" className="mt-4 w-full sm:w-auto">
        <ExternalLink className="h-3.5 w-3.5" />
        Visit website
      </Button>
    </aside>
  );
}
