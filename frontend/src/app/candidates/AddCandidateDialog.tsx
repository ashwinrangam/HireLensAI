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
import { fetchJobs, type Job } from "../employer-jobs/jobsApi";
import type { RemotePolicy } from "../../types/db";
import {
  CandidatesApiError,
  createCandidateWithApplication,
  type CompanyCandidateRow,
} from "./candidatesApi";

type AddCandidateDialogProps = {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  companyId: string;
  onCreated: (row: CompanyCandidateRow) => void;
};

function parseSkills(value: string): string[] {
  return value
    .split(/[,\n]/)
    .map((s) => s.trim())
    .filter(Boolean);
}

export function AddCandidateDialog({
  open,
  onOpenChange,
  companyId,
  onCreated,
}: AddCandidateDialogProps) {
  const [jobs, setJobs] = useState<Job[]>([]);
  const [loadingJobs, setLoadingJobs] = useState(false);
  const [saving, setSaving] = useState(false);
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [location, setLocation] = useState("");
  const [remotePref, setRemotePref] = useState<RemotePolicy>("hybrid");
  const [currentTitle, setCurrentTitle] = useState("");
  const [yearsExperience, setYearsExperience] = useState("");
  const [skills, setSkills] = useState("");
  const [summary, setSummary] = useState("");
  const [source, setSource] = useState("manual");
  const [jobId, setJobId] = useState("");
  const [resumeFile, setResumeFile] = useState<File | null>(null);

  useEffect(() => {
    if (!open) return;
    setLoadingJobs(true);
    fetchJobs(companyId)
      .then((rows) => {
        setJobs(rows);
        if (rows[0]) setJobId(rows[0].id);
      })
      .catch(() => toast.error("Failed to load jobs for assignment."))
      .finally(() => setLoadingJobs(false));
  }, [open, companyId]);

  function resetForm() {
    setName("");
    setEmail("");
    setLocation("");
    setRemotePref("hybrid");
    setCurrentTitle("");
    setYearsExperience("");
    setSkills("");
    setSummary("");
    setSource("manual");
    setResumeFile(null);
  }

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (!name.trim() || !jobId) {
      toast.error("Name and job assignment are required.");
      return;
    }

    setSaving(true);
    try {
      const candidate = await createCandidateWithApplication(companyId, {
        name,
        email: email || null,
        location: location || null,
        remotePref,
        currentTitle: currentTitle || null,
        yearsExperience: yearsExperience ? Number(yearsExperience) : null,
        skills: parseSkills(skills),
        summary: summary || null,
        source: source || "manual",
        jobId,
        resumeFile,
      });

      const job = jobs.find((j) => j.id === jobId);
      onCreated({
        id: candidate.id,
        name: candidate.name,
        email: candidate.email,
        currentTitle: candidate.current_title,
        location: candidate.location,
        yearsExperience: candidate.years_experience,
        skills: candidate.skills ?? [],
        source: candidate.source,
        remotePref: candidate.remote_pref,
        stage: "applied",
        applicationId: "",
        jobId,
        jobTitle: job?.title ?? "—",
        matchScore: null,
        updatedAt: new Date().toISOString(),
      });

      toast.success("Candidate added.");
      resetForm();
      onOpenChange(false);
    } catch (err) {
      toast.error(
        err instanceof CandidatesApiError ? err.message : "Failed to add candidate.",
      );
    } finally {
      setSaving(false);
    }
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-h-[90vh] overflow-y-auto sm:max-w-lg">
        <DialogHeader>
          <DialogTitle style={{ fontFamily: "'DM Serif Display', serif" }}>
            Add candidate
          </DialogTitle>
          <DialogDescription>
            Manually add a candidate and assign them to a job opening.
          </DialogDescription>
        </DialogHeader>

        <form onSubmit={(e) => void handleSubmit(e)} className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="cand-name">Full name</Label>
            <Input
              id="cand-name"
              value={name}
              onChange={(e) => setName(e.target.value)}
              required
            />
          </div>

          <div className="grid gap-4 sm:grid-cols-2">
            <div className="space-y-2">
              <Label htmlFor="cand-email">Email</Label>
              <Input
                id="cand-email"
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="cand-location">Location</Label>
              <Input
                id="cand-location"
                value={location}
                onChange={(e) => setLocation(e.target.value)}
              />
            </div>
          </div>

          <div className="grid gap-4 sm:grid-cols-2">
            <div className="space-y-2">
              <Label htmlFor="cand-title">Current title</Label>
              <Input
                id="cand-title"
                value={currentTitle}
                onChange={(e) => setCurrentTitle(e.target.value)}
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="cand-years">Years experience</Label>
              <Input
                id="cand-years"
                type="number"
                min={0}
                value={yearsExperience}
                onChange={(e) => setYearsExperience(e.target.value)}
              />
            </div>
          </div>

          <div className="grid gap-4 sm:grid-cols-2">
            <div className="space-y-2">
              <Label>Remote preference</Label>
              <Select
                value={remotePref}
                onValueChange={(v) => setRemotePref(v as RemotePolicy)}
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
            <div className="space-y-2">
              <Label htmlFor="cand-source">Source</Label>
              <Input
                id="cand-source"
                value={source}
                onChange={(e) => setSource(e.target.value)}
                placeholder="LinkedIn, referral…"
              />
            </div>
          </div>

          <div className="space-y-2">
            <Label htmlFor="cand-skills">Skills</Label>
            <Textarea
              id="cand-skills"
              value={skills}
              onChange={(e) => setSkills(e.target.value)}
              placeholder="Comma or line separated"
              rows={2}
            />
          </div>

          <div className="space-y-2">
            <Label htmlFor="cand-summary">Summary</Label>
            <Textarea
              id="cand-summary"
              value={summary}
              onChange={(e) => setSummary(e.target.value)}
              rows={3}
            />
          </div>

          <div className="space-y-2">
            <Label>Assign to job</Label>
            {loadingJobs ? (
              <p className="text-xs text-foreground/45">Loading jobs…</p>
            ) : jobs.length === 0 ? (
              <p className="text-xs text-destructive">Create a job posting first.</p>
            ) : (
              <Select value={jobId} onValueChange={setJobId}>
                <SelectTrigger>
                  <SelectValue placeholder="Select job" />
                </SelectTrigger>
                <SelectContent>
                  {jobs.map((job) => (
                    <SelectItem key={job.id} value={job.id}>
                      {job.title}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            )}
          </div>

          <div className="space-y-2">
            <Label htmlFor="cand-resume">Resume (optional)</Label>
            <Input
              id="cand-resume"
              type="file"
              accept=".pdf,.doc,.docx,application/pdf"
              onChange={(e) => setResumeFile(e.target.files?.[0] ?? null)}
            />
          </div>

          <DialogFooter>
            <Button type="button" variant="outline" onClick={() => onOpenChange(false)}>
              Cancel
            </Button>
            <Button type="submit" disabled={saving || jobs.length === 0}>
              {saving && <Loader2 className="h-4 w-4 animate-spin" />}
              {saving ? "Adding…" : "Add candidate"}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
}
