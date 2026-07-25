import type { Experience } from "./mockCandidateProfile";
import { ExperienceCard } from "./ExperienceCard";
import { ProfileEmptyState } from "./ProfileEmptyState";
import { ProfileSection } from "./ProfileSection";

type ExperienceSectionProps = {
  items: Experience[];
};

export function ExperienceSection({ items }: ExperienceSectionProps) {
  return (
    <ProfileSection title="Experience" description="Your work history helps match you to the right roles." onAddLabel="Add experience">
      {items.length === 0 ? (
        <ProfileEmptyState
          title="No experience added yet"
          description="Add roles manually or upload a resume to extract your work history."
          actionLabel="Add your first role"
        />
      ) : (
        <div className="space-y-3">
          {items.map((item) => (
            <ExperienceCard key={item.id} item={item} />
          ))}
        </div>
      )}
    </ProfileSection>
  );
}
