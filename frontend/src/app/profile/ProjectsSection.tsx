import type { Project } from "./mockCandidateProfile";
import { ProfileEmptyState } from "./ProfileEmptyState";
import { ProfileSection } from "./ProfileSection";
import { ProjectCard } from "./ProjectCard";

type ProjectsSectionProps = {
  items: Project[];
};

export function ProjectsSection({ items }: ProjectsSectionProps) {
  return (
    <ProfileSection title="Projects" description="Side projects and portfolio work." onAddLabel="Add project">
      {items.length === 0 ? (
        <ProfileEmptyState
          title="No projects added yet"
          description="Showcase side projects or portfolio work to strengthen your profile."
          actionLabel="Add a project"
        />
      ) : (
        <div className="space-y-3">
          {items.map((item) => (
            <ProjectCard key={item.id} item={item} />
          ))}
        </div>
      )}
    </ProfileSection>
  );
}
