# Employer Onboarding

Multi-step employer onboarding UI at `/employer/onboarding` within the shared dashboard shell. Renders from mock data and local state — no backend required.

## Steps

| Step | Component | Fields / features |
|------|-----------|-------------------|
| 1. Company | `CompanyStep` | Name, website, industry, size, location, logo upload placeholder |
| 2. Team | `TeamStep` | Invite form (name, email, role, permissions), pending invites list |
| 3. Hiring profile | `HiringProfileStep` | Roles, locations, employment types, seniority, remote/hybrid/on-site |
| 4. Subscription | `SubscriptionStep` | Plan cards, payment placeholder |

## Navigation

- **Progress stepper** — `OnboardingStepper` (desktop steps + mobile bar)
- **Back** — previous step (hidden on step 1)
- **Skip** — advance without saving (hidden on final step)
- **Next** — advance to next step
- **Finish** — completion screen with link to employer dashboard

## Mock data

`src/app/onboarding/mockOnboardingData.ts` — option lists, subscription plans, sample team invite.

## Development

Visit `http://localhost:5173/employer/onboarding` (or your dev server port).
