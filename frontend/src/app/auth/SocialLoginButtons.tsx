import { Button } from "../components/ui/button";

export function SocialLoginButtons() {
  return (
    <div className="space-y-3">
      <div className="relative">
        <div className="absolute inset-0 flex items-center">
          <span className="w-full border-t border-border/60" />
        </div>
        <div className="relative flex justify-center text-xs uppercase">
          <span className="bg-white px-2 text-foreground/45">Or continue with</span>
        </div>
      </div>

      <div className="grid grid-cols-1 gap-2 sm:grid-cols-2">
        <Button type="button" variant="outline" disabled className="relative w-full opacity-60">
          Google
          <span className="ml-1 rounded bg-muted px-1.5 py-0.5 text-[10px] font-medium text-foreground/50">
            Coming soon
          </span>
        </Button>
        <Button type="button" variant="outline" disabled className="relative w-full opacity-60">
          LinkedIn
          <span className="ml-1 rounded bg-muted px-1.5 py-0.5 text-[10px] font-medium text-foreground/50">
            Coming soon
          </span>
        </Button>
      </div>
    </div>
  );
}
