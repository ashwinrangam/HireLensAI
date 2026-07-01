import type { LucideIcon } from "lucide-react";
import {
  LayoutDashboard,
  User,
  FileText,
  Search,
  Sparkles,
  Briefcase,
  Bookmark,
  Settings,
  Building2,
  Users,
  ListChecks,
  Calendar,
  BarChart3,
  ListFilter,
  Cpu,
  LineChart,
  ScrollText,
  SlidersHorizontal,
} from "lucide-react";

export type DashboardRole = "candidate" | "employer" | "admin";

export type NavItem = {
  label: string;
  href: string;
  icon: LucideIcon;
};

export type RoleConfig = {
  role: DashboardRole;
  title: string;
  basePath: string;
  nav: NavItem[];
};

export const CANDIDATE_NAV: NavItem[] = [
  { label: "Dashboard", href: "/candidate", icon: LayoutDashboard },
  { label: "My Profile", href: "/candidate/profile", icon: User },
  { label: "Resume", href: "/candidate/resume", icon: FileText },
  { label: "Job Search", href: "/candidate/search", icon: Search },
  { label: "Browse Jobs", href: "/candidate/jobs", icon: ListFilter },
  { label: "AI Job Search", href: "/candidate/ai-search", icon: Sparkles },
  { label: "AI Assistant", href: "/candidate/assistant", icon: Cpu },
  { label: "Applications", href: "/candidate/applications", icon: Briefcase },
  { label: "Saved Jobs", href: "/candidate/saved", icon: Bookmark },
  { label: "Settings", href: "/candidate/settings", icon: Settings },
];

export const EMPLOYER_NAV: NavItem[] = [
  { label: "Dashboard", href: "/employer", icon: LayoutDashboard },
  { label: "Company Profile", href: "/employer/company", icon: Building2 },
  { label: "Job Postings", href: "/employer/jobs", icon: Briefcase },
  { label: "Candidates", href: "/employer/candidates", icon: Users },
  { label: "Shortlist", href: "/employer/shortlist", icon: ListChecks },
  { label: "AI Shortlists", href: "/employer/shortlists", icon: Sparkles },
  { label: "Interviews", href: "/employer/interviews", icon: Calendar },
  { label: "Reports", href: "/employer/reports", icon: BarChart3 },
  { label: "Settings", href: "/employer/settings", icon: Settings },
];

export const ADMIN_NAV: NavItem[] = [
  { label: "Dashboard", href: "/admin", icon: LayoutDashboard },
  { label: "Users", href: "/admin/users", icon: Users },
  { label: "Employers", href: "/admin/employers", icon: Building2 },
  { label: "Jobs", href: "/admin/jobs", icon: Briefcase },
  { label: "AI Services", href: "/admin/ai-services", icon: Cpu },
  { label: "Analytics", href: "/admin/analytics", icon: LineChart },
  { label: "Audit Logs", href: "/admin/audit-logs", icon: ScrollText },
  { label: "Platform Settings", href: "/admin/settings", icon: SlidersHorizontal },
];

export const ROLE_CONFIGS: Record<DashboardRole, RoleConfig> = {
  candidate: {
    role: "candidate",
    title: "Candidate",
    basePath: "/candidate",
    nav: CANDIDATE_NAV,
  },
  employer: {
    role: "employer",
    title: "Employer",
    basePath: "/employer",
    nav: EMPLOYER_NAV,
  },
  admin: {
    role: "admin",
    title: "Admin",
    basePath: "/admin",
    nav: ADMIN_NAV,
  },
};

export function isNavActive(pathname: string, href: string) {
  if (href === "/candidate" || href === "/employer" || href === "/admin") {
    return pathname === href;
  }
  return pathname === href || pathname.startsWith(`${href}/`);
}
