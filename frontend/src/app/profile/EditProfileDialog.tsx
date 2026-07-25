import { useEffect, useState } from "react";
import { Loader2 } from "lucide-react";
import { toast } from "sonner";
import { Button } from "../components/ui/button";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "../components/ui/dialog";
import { Input } from "../components/ui/input";
import { Label } from "../components/ui/label";
import { Textarea } from "../components/ui/textarea";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "../components/ui/select";
import type { RemotePolicy } from "../../types/db";
import {
  fetchProfileEditForm,
  saveProfileEditForm,
  type ProfileEditForm,
} from "./candidateProfileApi";

type EditProfileDialogProps = {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  onSaved: () => void;
};

function parseSkills(value: string): string[] {
  return value
    .split(/[,\n]/)
    .map((skill) => skill.trim())
    .filter(Boolean);
}

export function EditProfileDialog({ open, onOpenChange, onSaved }: EditProfileDialogProps) {
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);
  const [form, setForm] = useState<ProfileEditForm | null>(null);
  const [skillsText, setSkillsText] = useState("");

  useEffect(() => {
    if (!open) return;

    let cancelled = false;
    setLoading(true);

    void (async () => {
      try {
        const loaded = await fetchProfileEditForm();
        if (cancelled) return;
        setForm(loaded);
        setSkillsText(loaded.skills.join(", "));
      } catch (err) {
        if (cancelled) return;
        toast.error(err instanceof Error ? err.message : "Failed to load your profile.");
        onOpenChange(false);
      } finally {
        if (!cancelled) setLoading(false);
      }
    })();

    return () => {
      cancelled = true;
    };
  }, [open, onOpenChange]);

  function patch(changes: Partial<ProfileEditForm>) {
    setForm((prev) => (prev ? { ...prev, ...changes } : prev));
  }

  async function handleSubmit(event: React.FormEvent) {
    event.preventDefault();
    if (!form) return;

    if (!form.name.trim()) {
      toast.error("Your name is required.");
      return;
    }

    setSaving(true);
    try {
      await saveProfileEditForm({ ...form, skills: parseSkills(skillsText) });
      toast.success("Profile updated.");
      onOpenChange(false);
      onSaved();
    } catch (err) {
      toast.error(err instanceof Error ? err.message : "Failed to save your profile.");
    } finally {
      setSaving(false);
    }
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-h-[90vh] overflow-y-auto sm:max-w-lg">
        <DialogHeader>
          <DialogTitle style={{ fontFamily: "'DM Serif Display', serif" }}>Edit profile</DialogTitle>
          <DialogDescription>
            These details drive your job matches, so the more you add the better the results.
          </DialogDescription>
        </DialogHeader>

        {loading || !form ? (
          <div className="flex items-center gap-2 py-8 text-sm text-foreground/55">
            <Loader2 className="h-4 w-4 animate-spin" />
            Loading your details…
          </div>
        ) : (
          <form onSubmit={(e) => void handleSubmit(e)} className="space-y-4">
            <div className="space-y-2">
              <Label htmlFor="profile-name">Full name</Label>
              <Input
                id="profile-name"
                value={form.name}
                onChange={(e) => patch({ name: e.target.value })}
                required
              />
            </div>

            <div className="space-y-2">
              <Label htmlFor="profile-headline">Headline</Label>
              <Input
                id="profile-headline"
                value={form.headline}
                onChange={(e) => patch({ headline: e.target.value })}
                placeholder="Frontend engineer focused on design systems"
              />
            </div>

            <div className="grid gap-4 sm:grid-cols-2">
              <div className="space-y-2">
                <Label htmlFor="profile-title">Current title</Label>
                <Input
                  id="profile-title"
                  value={form.currentTitle}
                  onChange={(e) => patch({ currentTitle: e.target.value })}
                />
              </div>
              <div className="space-y-2">
                <Label htmlFor="profile-years">Years of experience</Label>
                <Input
                  id="profile-years"
                  type="number"
                  min={0}
                  value={form.yearsExperience}
                  onChange={(e) => patch({ yearsExperience: e.target.value })}
                />
              </div>
            </div>

            <div className="grid gap-4 sm:grid-cols-2">
              <div className="space-y-2">
                <Label htmlFor="profile-location">Location</Label>
                <Input
                  id="profile-location"
                  value={form.location}
                  onChange={(e) => patch({ location: e.target.value })}
                  placeholder="Austin, TX"
                />
              </div>
              <div className="space-y-2">
                <Label>Remote preference</Label>
                <Select
                  value={form.remotePref ?? "hybrid"}
                  onValueChange={(value) => patch({ remotePref: value as RemotePolicy })}
                >
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="onsite">On-site</SelectItem>
                    <SelectItem value="hybrid">Hybrid</SelectItem>
                    <SelectItem value="remote">Remote</SelectItem>
                  </SelectContent>
                </Select>
              </div>
            </div>

            <div className="space-y-2">
              <Label htmlFor="profile-skills">Skills</Label>
              <Textarea
                id="profile-skills"
                value={skillsText}
                onChange={(e) => setSkillsText(e.target.value)}
                placeholder="React, TypeScript, PostgreSQL"
                rows={2}
              />
              <p className="text-xs text-foreground/45">
                Comma or line separated. Matching compares these against each job's required skills.
              </p>
            </div>

            <div className="space-y-2">
              <Label htmlFor="profile-summary">Summary</Label>
              <Textarea
                id="profile-summary"
                value={form.summary}
                onChange={(e) => patch({ summary: e.target.value })}
                rows={3}
              />
            </div>

            <DialogFooter>
              <Button type="button" variant="outline" onClick={() => onOpenChange(false)}>
                Cancel
              </Button>
              <Button type="submit" disabled={saving}>
                {saving && <Loader2 className="h-4 w-4 animate-spin" />}
                {saving ? "Saving…" : "Save profile"}
              </Button>
            </DialogFooter>
          </form>
        )}
      </DialogContent>
    </Dialog>
  );
}
