import type { JobFilters } from "./mockJobs";
import {
  ALL_SKILLS,
  EXPERIENCE_OPTIONS,
  REMOTE_OPTIONS,
  defaultJobFilters,
} from "./mockJobs";
import { Button } from "../components/ui/button";
import { Input } from "../components/ui/input";
import { Label } from "../components/ui/label";
import { cn } from "../components/ui/utils";

type JobFilterPanelProps = {
  draft: JobFilters;
  onDraftChange: (draft: JobFilters) => void;
  onApply: () => void;
  onClear: () => void;
  className?: string;
};

function toggleItem<T extends string>(list: T[], item: T) {
  return list.includes(item) ? list.filter((i) => i !== item) : [...list, item];
}

export function JobFilterPanel({ draft, onDraftChange, onApply, onClear, className }: JobFilterPanelProps) {
  function update<K extends keyof JobFilters>(key: K, value: JobFilters[K]) {
    onDraftChange({ ...draft, [key]: value });
  }

  return (
    <div className={cn("space-y-5", className)}>
      <div className="space-y-2">
        <Label htmlFor="job-location">Location</Label>
        <Input
          id="job-location"
          value={draft.location}
          onChange={(e) => update("location", e.target.value)}
          placeholder="City, state, or remote"
        />
      </div>

      <div className="space-y-2">
        <Label>Remote preference</Label>
        <div className="flex flex-wrap gap-2">
          {REMOTE_OPTIONS.map((option) => (
            <button
              key={option.value}
              type="button"
              onClick={() => update("remote", toggleItem(draft.remote, option.value))}
              className={cn(
                "rounded-full border px-3 py-1.5 text-xs font-medium transition-colors",
                draft.remote.includes(option.value)
                  ? "border-[#3d7a52] bg-[#eaf2ec] text-[#1a3d2e]"
                  : "border-border bg-white text-foreground/60 hover:border-foreground/20",
              )}
            >
              {option.label}
            </button>
          ))}
        </div>
      </div>

      <div className="space-y-2">
        <Label>Salary range (USD)</Label>
        <div className="grid grid-cols-2 gap-2">
          <Input
            type="number"
            min={0}
            step={5000}
            value={draft.salaryMin}
            onChange={(e) => update("salaryMin", e.target.value)}
            placeholder="Min"
          />
          <Input
            type="number"
            min={0}
            step={5000}
            value={draft.salaryMax}
            onChange={(e) => update("salaryMax", e.target.value)}
            placeholder="Max"
          />
        </div>
      </div>

      <div className="space-y-2">
        <Label>Skills</Label>
        <div className="flex flex-wrap gap-2">
          {ALL_SKILLS.map((skill) => (
            <button
              key={skill}
              type="button"
              onClick={() => update("skills", toggleItem(draft.skills, skill))}
              className={cn(
                "rounded-full border px-3 py-1.5 text-xs font-medium transition-colors",
                draft.skills.includes(skill)
                  ? "border-[#3d7a52] bg-[#eaf2ec] text-[#1a3d2e]"
                  : "border-border bg-white text-foreground/60 hover:border-foreground/20",
              )}
            >
              {skill}
            </button>
          ))}
        </div>
      </div>

      <div className="space-y-2">
        <Label>Experience level</Label>
        <div className="flex flex-wrap gap-2">
          {EXPERIENCE_OPTIONS.map((option) => (
            <button
              key={option.value}
              type="button"
              onClick={() => update("experience", toggleItem(draft.experience, option.value))}
              className={cn(
                "rounded-full border px-3 py-1.5 text-xs font-medium transition-colors",
                draft.experience.includes(option.value)
                  ? "border-[#3d7a52] bg-[#eaf2ec] text-[#1a3d2e]"
                  : "border-border bg-white text-foreground/60 hover:border-foreground/20",
              )}
            >
              {option.label}
            </button>
          ))}
        </div>
      </div>

      <div className="flex flex-col gap-2 sm:flex-row">
        <Button type="button" className="flex-1" onClick={onApply}>
          Apply filters
        </Button>
        <Button type="button" variant="outline" className="flex-1" onClick={onClear}>
          Clear filters
        </Button>
      </div>
    </div>
  );
}

export { defaultJobFilters };
