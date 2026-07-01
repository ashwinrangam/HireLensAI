import type { Project } from "./mockCandidateProfile";
import { ProfileSection } from "./ProfileSection";
import { ProjectCard } from "./ProjectCard";

type ProjectsSectionProps = {
  items: Project[];
};

export function ProjectsSection({ items }: ProjectsSectionProps) {
  return (
    <ProfileSection title="Projects" description="Side projects and portfolio work." onAddLabel="Add project">
      <div className="space-y-3">
        {items.map((item) => (
          <ProjectCard key={item.id} item={item} />
        ))}
      </div>
    </ProfileSection>
  );
}
