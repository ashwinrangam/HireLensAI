import { Inbox, Pencil, X } from "lucide-react";
import type { Skill } from "./mockCandidateProfile";
import { ProfileSection } from "./ProfileSection";
import { Badge } from "../components/ui/badge";
import { Button } from "../components/ui/button";

type SkillsSectionProps = {
  skills: Skill[];
  onEdit?: () => void;
};

export function SkillsSection({ skills, onEdit }: SkillsSectionProps) {
  return (
    <ProfileSection
      title="Skills"
      description="Skills help employers and AI matching understand your strengths."
      onAddLabel="Add skill"
      onAddClick={onEdit}
    >
      {skills.length === 0 ? (
        <div className="rounded-lg border border-dashed border-border bg-muted/20 px-6 py-10 text-center">
          <Inbox className="mx-auto h-8 w-8 text-foreground/25" />
          <p className="mt-3 text-sm font-medium text-foreground/70">No skills added yet</p>
          <p className="mt-1 text-xs text-foreground/45">
            Skills are compared against each job's requirements to score your match.
          </p>
          <Button type="button" variant="outline" size="sm" className="mt-4" onClick={onEdit}>
            Add your first skill
          </Button>
        </div>
      ) : (
        <div className="space-y-4">
          <div className="flex flex-wrap gap-2">
            {skills.map((skill) => (
              <div key={skill.id} className="group inline-flex items-center gap-1">
                <Badge variant="secondary" className="pr-1">
                  {skill.name}
                  <button
                    type="button"
                    className="ml-1 rounded p-0.5 text-foreground/40 hover:bg-muted hover:text-foreground"
                    aria-label={`Remove ${skill.name}`}
                  >
                    <X className="h-3 w-3" />
                  </button>
                </Badge>
              </div>
            ))}
          </div>
          <div className="flex flex-wrap gap-2">
            <Button
              type="button"
              variant="ghost"
              size="sm"
              className="h-8 text-xs text-foreground/60"
              onClick={onEdit}
            >
              <Pencil className="h-3 w-3" />
              Edit skills
            </Button>
          </div>
        </div>
      )}
    </ProfileSection>
  );
}
