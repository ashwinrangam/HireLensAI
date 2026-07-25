import type { Education } from "./mockCandidateProfile";
import { EducationCard } from "./EducationCard";
import { ProfileEmptyState } from "./ProfileEmptyState";
import { ProfileSection } from "./ProfileSection";

type EducationSectionProps = {
  items: Education[];
};

export function EducationSection({ items }: EducationSectionProps) {
  return (
    <ProfileSection title="Education" description="Academic background and certifications." onAddLabel="Add education">
      {items.length === 0 ? (
        <ProfileEmptyState
          title="No education added yet"
          description="Add your degrees and certifications so employers can see your background."
          actionLabel="Add education"
        />
      ) : (
        <div className="space-y-3">
          {items.map((item) => (
            <EducationCard key={item.id} item={item} />
          ))}
        </div>
      )}
    </ProfileSection>
  );
}
