import { useEffect, useState } from "react";
import { AlertCircle, Loader2, Mail, MapPin, Pencil, RefreshCw } from "lucide-react";
import type { CandidateProfile } from "./mockCandidateProfile";
import { fetchCandidateProfile } from "./candidateProfileApi";
import { ResumeSection } from "./ResumeSection";
import { SkillsSection } from "./SkillsSection";
import { ExperienceSection } from "./ExperienceSection";
import { EducationSection } from "./EducationSection";
import { ProjectsSection } from "./ProjectsSection";
import { AiEnrichmentSection } from "./enrichment/AiEnrichmentSection";
import { EditProfileDialog } from "./EditProfileDialog";
import { Button } from "../components/ui/button";

type LoadState = "loading" | "success" | "error";

export default function CandidateProfilePage() {
  const [profile, setProfile] = useState<CandidateProfile | null>(null);
  const [loadState, setLoadState] = useState<LoadState>("loading");
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [editOpen, setEditOpen] = useState(false);

  async function load() {
    setLoadState("loading");
    setErrorMessage(null);
    try {
      setProfile(await fetchCandidateProfile());
      setLoadState("success");
    } catch (err) {
      setLoadState("error");
      setErrorMessage(err instanceof Error ? err.message : "Failed to load your profile.");
    }
  }

  useEffect(() => {
    void load();
  }, []);

  if (loadState === "loading") {
    return (
      <div className="mx-auto flex max-w-3xl items-center gap-2 py-12 text-sm text-foreground/55">
        <Loader2 className="h-4 w-4 animate-spin" />
        Loading your profile…
      </div>
    );
  }

  if (loadState === "error" || !profile) {
    return (
      <div className="mx-auto flex max-w-3xl flex-col items-center gap-3 rounded-xl border border-destructive/30 bg-destructive/5 px-6 py-12 text-center">
        <AlertCircle className="h-8 w-8 text-destructive/70" />
        <p className="text-sm font-medium text-foreground">{errorMessage}</p>
        <Button type="button" variant="outline" size="sm" onClick={() => void load()}>
          <RefreshCw className="h-3.5 w-3.5" />
          Retry
        </Button>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-3xl space-y-6">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight text-foreground">My Profile</h1>
          <p className="mt-1 text-sm text-foreground/55">
            Manage your background so employers and AI matching can recommend relevant roles.
          </p>
        </div>
        <Button
          type="button"
          variant="outline"
          size="sm"
          className="shrink-0 self-start"
          onClick={() => setEditOpen(true)}
        >
          <Pencil className="h-3.5 w-3.5" />
          Edit profile
        </Button>
      </div>

      <EditProfileDialog open={editOpen} onOpenChange={setEditOpen} onSaved={() => void load()} />

      <div className="rounded-xl border border-border/70 bg-white px-5 py-5 sm:px-6">
        <h2 className="text-lg font-semibold text-foreground">{profile.name}</h2>
        <p className="mt-1 text-sm text-foreground/65">
          {profile.headline || "Add a headline so employers know what you do."}
        </p>
        <div className="mt-3 flex flex-col gap-1.5 text-sm text-foreground/50 sm:flex-row sm:flex-wrap sm:gap-4">
          {profile.location && (
            <span className="flex items-center gap-1.5">
              <MapPin className="h-3.5 w-3.5" />
              {profile.location}
            </span>
          )}
          {profile.email && (
            <span className="flex items-center gap-1.5">
              <Mail className="h-3.5 w-3.5" />
              {profile.email}
            </span>
          )}
        </div>
      </div>

      <ResumeSection resume={profile.resume} initialVersions={profile.resumeVersions} />
      <AiEnrichmentSection />
      <SkillsSection skills={profile.skills} onEdit={() => setEditOpen(true)} />
      <ExperienceSection items={profile.experience} />
      <EducationSection items={profile.education} />
      <ProjectsSection items={profile.projects} />
    </div>
  );
}
