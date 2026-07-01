import { Mail, Plus, Shield, Trash2, UserPlus } from "lucide-react";
import type { TeamMemberInvite } from "./mockOnboardingData";
import { PERMISSIONS_OPTIONS, TEAM_ROLE_OPTIONS } from "./mockOnboardingData";
import { Button } from "../components/ui/button";
import { Input } from "../components/ui/input";
import { Label } from "../components/ui/label";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "../components/ui/select";

type TeamStepProps = {
  invites: TeamMemberInvite[];
  draft: Omit<TeamMemberInvite, "id">;
  onDraftChange: (draft: Omit<TeamMemberInvite, "id">) => void;
  onAddInvite: () => void;
  onRemoveInvite: (id: string) => void;
};

export function TeamStep({ invites, draft, onDraftChange, onAddInvite, onRemoveInvite }: TeamStepProps) {
  function updateDraft<K extends keyof Omit<TeamMemberInvite, "id">>(
    field: K,
    value: Omit<TeamMemberInvite, "id">[K],
  ) {
    onDraftChange({ ...draft, [field]: value });
  }

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-lg font-semibold text-foreground">Team setup</h2>
        <p className="mt-1 text-sm text-foreground/55">
          Invite teammates who will help post jobs and review candidates.
        </p>
      </div>

      <div className="rounded-xl border border-border/70 bg-muted/10 p-4 sm:p-5">
        <div className="mb-4 flex items-center gap-2">
          <UserPlus className="h-4 w-4 text-foreground/50" />
          <h3 className="text-sm font-semibold text-foreground">Invite team member</h3>
        </div>

        <div className="grid gap-4 sm:grid-cols-2">
          <div className="space-y-2">
            <Label htmlFor="invite-name">Name</Label>
            <Input
              id="invite-name"
              value={draft.name}
              onChange={(e) => updateDraft("name", e.target.value)}
              placeholder="Jordan Lee"
            />
          </div>

          <div className="space-y-2">
            <Label htmlFor="invite-email">Email</Label>
            <Input
              id="invite-email"
              type="email"
              value={draft.email}
              onChange={(e) => updateDraft("email", e.target.value)}
              placeholder="jordan@company.com"
            />
          </div>

          <div className="space-y-2">
            <Label>Role</Label>
            <Select value={draft.role} onValueChange={(v) => updateDraft("role", v)}>
              <SelectTrigger className="w-full">
                <SelectValue placeholder="Select role" />
              </SelectTrigger>
              <SelectContent>
                {TEAM_ROLE_OPTIONS.map((option) => (
                  <SelectItem key={option} value={option}>
                    {option}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
          </div>

          <div className="space-y-2">
            <Label>Permissions</Label>
            <Select value={draft.permissions} onValueChange={(v) => updateDraft("permissions", v)}>
              <SelectTrigger className="w-full">
                <SelectValue placeholder="Select permissions" />
              </SelectTrigger>
              <SelectContent>
                {PERMISSIONS_OPTIONS.map((option) => (
                  <SelectItem key={option} value={option}>
                    {option}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
          </div>
        </div>

        <Button type="button" variant="outline" size="sm" className="mt-4" onClick={onAddInvite}>
          <Plus className="h-3.5 w-3.5" />
          Send invite
        </Button>
      </div>

      {invites.length > 0 ? (
        <ul className="space-y-3">
          {invites.map((invite) => (
            <li
              key={invite.id}
              className="flex flex-col gap-3 rounded-lg border border-border/60 bg-white px-4 py-3 sm:flex-row sm:items-center sm:justify-between"
            >
              <div className="min-w-0">
                <p className="text-sm font-medium text-foreground">{invite.name}</p>
                <p className="mt-0.5 flex items-center gap-1.5 text-xs text-foreground/50">
                  <Mail className="h-3 w-3" />
                  {invite.email}
                </p>
                <div className="mt-2 flex flex-wrap gap-2 text-xs text-foreground/55">
                  <span className="rounded-full bg-muted px-2 py-0.5">{invite.role}</span>
                  <span className="flex items-center gap-1 rounded-full bg-muted px-2 py-0.5">
                    <Shield className="h-3 w-3" />
                    {invite.permissions}
                  </span>
                </div>
              </div>
              <Button
                type="button"
                variant="ghost"
                size="sm"
                className="self-start text-foreground/50 hover:text-destructive sm:self-center"
                onClick={() => onRemoveInvite(invite.id)}
              >
                <Trash2 className="h-3.5 w-3.5" />
                Remove
              </Button>
            </li>
          ))}
        </ul>
      ) : (
        <div className="rounded-lg border border-dashed border-border/70 bg-muted/10 px-5 py-8 text-center">
          <p className="text-sm text-foreground/50">No team members invited yet.</p>
          <p className="mt-1 text-xs text-foreground/40">You can skip this step and invite teammates later.</p>
        </div>
      )}
    </div>
  );
}
