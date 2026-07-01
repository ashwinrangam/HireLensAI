import { mockCandidateProfile } from "./mockCandidateProfile";
import { ResumeSection } from "./ResumeSection";

export default function CandidateResumePage() {
  const profile = mockCandidateProfile;

  return (
    <div className="mx-auto max-w-3xl space-y-6">
      <div>
        <h1 className="text-2xl font-semibold tracking-tight text-foreground">Resume</h1>
        <p className="mt-1 text-sm text-foreground/55">
          Upload, preview, and maintain your resume versions.
        </p>
      </div>

      <ResumeSection resume={profile.resume} initialVersions={profile.resumeVersions} />
    </div>
  );
}
