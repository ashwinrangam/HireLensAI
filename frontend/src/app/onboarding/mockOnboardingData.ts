export type CompanyForm = {
  name: string;
  website: string;
  industry: string;
  size: string;
  location: string;
  logoFileName: string | null;
};

export type TeamMemberInvite = {
  id: string;
  name: string;
  email: string;
  role: string;
  permissions: string;
};

export type HiringProfileForm = {
  roles: string[];
  locations: string[];
  employmentTypes: string[];
  seniorityLevels: string[];
  workPreference: "remote" | "hybrid" | "onsite" | "";
};

export type SubscriptionPlan = {
  id: string;
  name: string;
  price: string;
  period: string;
  description: string;
  features: string[];
  recommended?: boolean;
};

export const ONBOARDING_STEPS = [
  { id: "company", label: "Company", description: "Tell us about your organization" },
  { id: "team", label: "Team", description: "Invite colleagues to collaborate" },
  { id: "hiring", label: "Hiring profile", description: "Define your hiring preferences" },
  { id: "subscription", label: "Subscription", description: "Choose a plan to get started" },
] as const;

export const INDUSTRY_OPTIONS = [
  "Technology",
  "Healthcare",
  "Finance",
  "Retail",
  "Manufacturing",
  "Education",
  "Other",
];

export const COMPANY_SIZE_OPTIONS = [
  "1–10 employees",
  "11–50 employees",
  "51–200 employees",
  "201–500 employees",
  "500+ employees",
];

export const TEAM_ROLE_OPTIONS = [
  "Recruiter",
  "Hiring Manager",
  "HR Admin",
  "Interviewer",
];

export const PERMISSIONS_OPTIONS = [
  "View only",
  "Post jobs",
  "Manage candidates",
  "Full admin",
];

export const HIRING_ROLE_OPTIONS = [
  "Engineering",
  "Design",
  "Product",
  "Sales",
  "Marketing",
  "Operations",
  "Customer Success",
];

export const LOCATION_OPTIONS = [
  "San Francisco, CA",
  "New York, NY",
  "Austin, TX",
  "Remote (US)",
  "Remote (Global)",
  "London, UK",
];

export const EMPLOYMENT_TYPE_OPTIONS = ["Full-time", "Part-time", "Contract", "Internship"];

export const SENIORITY_OPTIONS = ["Entry", "Mid-level", "Senior", "Lead", "Executive"];

export const WORK_PREFERENCE_OPTIONS = [
  { value: "remote" as const, label: "Remote" },
  { value: "hybrid" as const, label: "Hybrid" },
  { value: "onsite" as const, label: "On-site" },
];

export const SUBSCRIPTION_PLANS: SubscriptionPlan[] = [
  {
    id: "starter",
    name: "Starter",
    price: "$99",
    period: "/ month",
    description: "For small teams posting their first roles.",
    features: ["3 active job posts", "50 candidate views / mo", "Basic AI shortlists", "Email support"],
  },
  {
    id: "growth",
    name: "Growth",
    price: "$249",
    period: "/ month",
    description: "For growing teams with ongoing hiring needs.",
    features: [
      "15 active job posts",
      "Unlimited candidate views",
      "Advanced AI matching",
      "Team collaboration",
      "Priority support",
    ],
    recommended: true,
  },
  {
    id: "enterprise",
    name: "Enterprise",
    price: "Custom",
    period: "",
    description: "For large organizations with custom workflows.",
    features: [
      "Unlimited job posts",
      "Dedicated success manager",
      "Custom AI models",
      "SSO & audit logs",
      "SLA guarantee",
    ],
  },
];

export const defaultCompanyForm: CompanyForm = {
  name: "",
  website: "",
  industry: "",
  size: "",
  location: "",
  logoFileName: null,
};

export const defaultHiringProfile: HiringProfileForm = {
  roles: [],
  locations: [],
  employmentTypes: [],
  seniorityLevels: [],
  workPreference: "",
};

export const mockPendingInvites: TeamMemberInvite[] = [
  {
    id: "1",
    name: "Jordan Lee",
    email: "jordan@northwind.io",
    role: "Recruiter",
    permissions: "Manage candidates",
  },
];
