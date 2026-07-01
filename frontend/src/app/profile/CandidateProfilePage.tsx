import { Mail, MapPin, Pencil } from "lucide-react";
import { mockCandidateProfile } from "./mockCandidateProfile";
import { ResumeSection } from "./ResumeSection";
import { SkillsSection } from "./SkillsSection";
import { ExperienceSection } from "./ExperienceSection";
import { EducationSection } from "./EducationSection";
import { ProjectsSection } from "./ProjectsSection";
import { AiEnrichmentSection } from "./enrichment/AiEnrichmentSection";
import { Button } from "../components/ui/button";

export default function CandidateProfilePage() {
  const profile = mockCandidateProfile;

  return (
    <div className="mx-auto max-w-3xl space-y-6">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight text-foreground">My Profile</h1>
          <p className="mt-1 text-sm text-foreground/55">
            Manage your background so employers and AI matching can recommend relevant roles.
          </p>
        </div>
        <Button type="button" variant="outline" size="sm" className="shrink-0 self-start">
          <Pencil className="h-3.5 w-3.5" />
          Edit profile
        </Button>
      </div>

      <div className="rounded-xl border border-border/70 bg-white px-5 py-5 sm:px-6">
        <h2 className="text-lg font-semibold text-foreground">{profile.name}</h2>
        <p className="mt-1 text-sm text-foreground/65">{profile.headline}</p>
        <div className="mt-3 flex flex-col gap-1.5 text-sm text-foreground/50 sm:flex-row sm:flex-wrap sm:gap-4">
          <span className="flex items-center gap-1.5">
            <MapPin className="h-3.5 w-3.5" />
            {profile.location}
          </span>
          <span className="flex items-center gap-1.5">
            <Mail className="h-3.5 w-3.5" />
            {profile.email}
          </span>
        </div>
      </div>

      <ResumeSection resume={profile.resume} initialVersions={profile.resumeVersions} />
      <AiEnrichmentSection />
      <SkillsSection skills={profile.skills} />
      <ExperienceSection items={profile.experience} />
      <EducationSection items={profile.education} />
      <ProjectsSection items={profile.projects} />
    </div>
  );
}
