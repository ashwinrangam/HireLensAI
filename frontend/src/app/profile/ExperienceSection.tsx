import type { Experience } from "./mockCandidateProfile";
import { ExperienceCard } from "./ExperienceCard";
import { ProfileSection } from "./ProfileSection";

type ExperienceSectionProps = {
  items: Experience[];
};

export function ExperienceSection({ items }: ExperienceSectionProps) {
  return (
    <ProfileSection title="Experience" description="Your work history helps match you to the right roles." onAddLabel="Add experience">
      <div className="space-y-3">
        {items.map((item) => (
          <ExperienceCard key={item.id} item={item} />
        ))}
      </div>
    </ProfileSection>
  );
}
