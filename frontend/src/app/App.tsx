import { createBrowserRouter, RouterProvider } from "react-router";
import LandingPage from "./pages/LandingPage";
import { DashboardShell } from "./dashboard/DashboardShell";
import { DashboardHome } from "./dashboard/DashboardHome";
import { DashboardSectionPage } from "./dashboard/DashboardSectionPage";
import { AuthLayout } from "./auth/AuthLayout";
import LoginPage from "./auth/LoginPage";
import SignupPage from "./auth/SignupPage";
import ForgotPasswordPage from "./auth/ForgotPasswordPage";
import OtpPage from "./auth/OtpPage";
import CandidateProfilePage from "./profile/CandidateProfilePage";
import CandidateResumePage from "./profile/CandidateResumePage";
import EmployerOnboardingPage from "./onboarding/EmployerOnboardingPage";
import JobSearchPage from "./jobs/JobSearchPage";
import JobDetailsPage from "./jobs/JobDetailsPage";
import AiSearchPage from "./ai-search/AiSearchPage";
import EmployerDashboardPage from "./employer-dashboard/EmployerDashboardPage";
import EmployerCandidateProfilePage from "./employer-candidate/EmployerCandidateProfilePage";
import EmployerShortlistPage from "./shortlist/EmployerShortlistPage";

const router = createBrowserRouter([
  { path: "/", element: <LandingPage /> },

  {
    path: "/auth",
    element: <AuthLayout />,
    children: [
      { path: "login", element: <LoginPage /> },
      { path: "signup", element: <SignupPage /> },
      { path: "forgot-password", element: <ForgotPasswordPage /> },
      { path: "otp", element: <OtpPage /> },
    ],
  },

  {
    path: "/candidate",
    element: <DashboardShell role="candidate" />,
    children: [
      { index: true, element: <DashboardHome role="candidate" /> },
      { path: "profile", element: <CandidateProfilePage /> },
      { path: "resume", element: <CandidateResumePage /> },
      { path: "jobs/:jobId", element: <JobDetailsPage /> },
      { path: "jobs", element: <JobSearchPage /> },
      { path: "search", element: <DashboardSectionPage title="Job Search" description="Browse and filter roles matched to your profile." /> },
      { path: "ai-search", element: <AiSearchPage /> },
      { path: "assistant", element: <DashboardSectionPage title="AI Assistant" description="Get guidance on applications, interviews, and career moves." /> },
      { path: "applications", element: <DashboardSectionPage title="Applications" description="Track submitted applications and their status." /> },
      { path: "saved", element: <DashboardSectionPage title="Saved Jobs" description="Review jobs you've bookmarked for later." /> },
      { path: "settings", element: <DashboardSectionPage title="Settings" description="Configure notifications, privacy, and account preferences." /> },
    ],
  },

  {
    path: "/employer",
    element: <DashboardShell role="employer" />,
    children: [
      { index: true, element: <EmployerDashboardPage /> },
      { path: "onboarding", element: <EmployerOnboardingPage /> },
      { path: "company", element: <DashboardSectionPage title="Company Profile" description="Edit your company details, culture, and hiring preferences." /> },
      { path: "jobs", element: <DashboardSectionPage title="Job Postings" description="Create, publish, and manage open roles." /> },
      { path: "candidates/:candidateId", element: <EmployerCandidateProfilePage /> },
      { path: "candidates", element: <DashboardSectionPage title="Candidates" description="Browse and review applicants across all pipelines." /> },
      { path: "shortlist", element: <EmployerShortlistPage /> },
      { path: "shortlists", element: <DashboardSectionPage title="AI Shortlists" description="Review AI-ranked shortlists with reasoning attached." /> },
      { path: "interviews", element: <DashboardSectionPage title="Interviews" description="Schedule and track interview progress." /> },
      { path: "reports", element: <DashboardSectionPage title="Reports" description="View hiring metrics and pipeline performance." /> },
      { path: "settings", element: <DashboardSectionPage title="Settings" description="Manage team access, integrations, and notifications." /> },
    ],
  },

  {
    path: "/admin",
    element: <DashboardShell role="admin" />,
    children: [
      { index: true, element: <DashboardHome role="admin" /> },
      { path: "users", element: <DashboardSectionPage title="Users" description="Manage candidate and employer accounts across the platform." /> },
      { path: "employers", element: <DashboardSectionPage title="Employers" description="Review employer organizations and onboarding status." /> },
      { path: "jobs", element: <DashboardSectionPage title="Jobs" description="Moderate and monitor job listings platform-wide." /> },
      { path: "ai-services", element: <DashboardSectionPage title="AI Services" description="Configure and monitor AI matching and scoring services." /> },
      { path: "analytics", element: <DashboardSectionPage title="Analytics" description="Platform-wide usage, conversion, and performance metrics." /> },
      { path: "audit-logs", element: <DashboardSectionPage title="Audit Logs" description="Review system events and administrative actions." /> },
      { path: "settings", element: <DashboardSectionPage title="Platform Settings" description="Global configuration for the HireLensAI platform." /> },
    ],
  },

  { path: "*", element: <LandingPage /> },
]);

export default function App() {
  return <RouterProvider router={router} />;
}
