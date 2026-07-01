import type { JobFilters, JobListing } from "./mockJobs";

export function filterJobs(jobs: JobListing[], filters: JobFilters): JobListing[] {
  return jobs.filter((job) => {
    if (filters.location.trim()) {
      const query = filters.location.trim().toLowerCase();
      if (!job.location.toLowerCase().includes(query)) return false;
    }

    if (filters.remote.length > 0 && !filters.remote.includes(job.remoteStatus)) {
      return false;
    }

    if (filters.salaryMin !== "") {
      const min = Number(filters.salaryMin);
      if (!Number.isNaN(min) && job.salaryMax < min) return false;
    }

    if (filters.salaryMax !== "") {
      const max = Number(filters.salaryMax);
      if (!Number.isNaN(max) && job.salaryMin > max) return false;
    }

    if (filters.skills.length > 0) {
      const hasAllSkills = filters.skills.every((skill) =>
        job.skills.some((s) => s.toLowerCase() === skill.toLowerCase()),
      );
      if (!hasAllSkills) return false;
    }

    if (filters.experience.length > 0 && !filters.experience.includes(job.experienceLevel)) {
      return false;
    }

    return true;
  });
}

export function hasActiveFilters(filters: JobFilters) {
  return (
    filters.location.trim() !== "" ||
    filters.remote.length > 0 ||
    filters.salaryMin !== "" ||
    filters.salaryMax !== "" ||
    filters.skills.length > 0 ||
    filters.experience.length > 0
  );
}

export type ActiveFilterChip = {
  id: string;
  label: string;
  onRemove: () => void;
};

export function buildActiveFilterChips(
  filters: JobFilters,
  onUpdate: (next: JobFilters) => void,
): ActiveFilterChip[] {
  const chips: ActiveFilterChip[] = [];

  if (filters.location.trim()) {
    chips.push({
      id: "location",
      label: `Location: ${filters.location.trim()}`,
      onRemove: () => onUpdate({ ...filters, location: "" }),
    });
  }

  filters.remote.forEach((value) => {
    chips.push({
      id: `remote-${value}`,
      label: value === "onsite" ? "On-site" : value.charAt(0).toUpperCase() + value.slice(1),
      onRemove: () => onUpdate({ ...filters, remote: filters.remote.filter((r) => r !== value) }),
    });
  });

  if (filters.salaryMin !== "") {
    chips.push({
      id: "salary-min",
      label: `Min salary: $${Number(filters.salaryMin).toLocaleString()}`,
      onRemove: () => onUpdate({ ...filters, salaryMin: "" }),
    });
  }

  if (filters.salaryMax !== "") {
    chips.push({
      id: "salary-max",
      label: `Max salary: $${Number(filters.salaryMax).toLocaleString()}`,
      onRemove: () => onUpdate({ ...filters, salaryMax: "" }),
    });
  }

  filters.skills.forEach((skill) => {
    chips.push({
      id: `skill-${skill}`,
      label: skill,
      onRemove: () => onUpdate({ ...filters, skills: filters.skills.filter((s) => s !== skill) }),
    });
  });

  filters.experience.forEach((level) => {
    chips.push({
      id: `exp-${level}`,
      label: level.charAt(0).toUpperCase() + level.slice(1),
      onRemove: () => onUpdate({ ...filters, experience: filters.experience.filter((e) => e !== level) }),
    });
  });

  return chips;
}
