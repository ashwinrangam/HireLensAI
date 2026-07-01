# Dashboard Routes

Skeleton dashboard pages for HireLensAI platform users. These provide role-specific navigation shells for candidate, employer, and admin workflows.

## Routes

| Role | Base path | Example sections |
|------|-----------|------------------|
| Candidate | `/candidate` | Profile, Resume, Job Search, AI Assistant, Applications, Saved Jobs, Settings |
| Employer | `/employer` | Company Profile, Job Postings, Candidates, AI Shortlists, Interviews, Reports, Settings |
| Admin | `/admin` | Users, Employers, Jobs, AI Services, Analytics, Audit Logs, Platform Settings |

## Shared components

Located in `src/app/dashboard/`:

- **DashboardShell** — responsive layout with sidebar + header
- **DashboardNav** — navigation menu with active route highlighting
- **DashboardHeader** — top bar with mobile menu toggle
- **DashboardHome** — landing page with welcome banner, quick actions, stat cards
- **DashboardSectionPage** — sub-page placeholder with loading and empty states
- **nav-config.ts** — role-specific navigation definitions

## Development

```bash
npm run dev
```

Visit:

- Landing page: `http://localhost:5173/`
- Candidate dashboard: `http://localhost:5173/candidate`
- Employer dashboard: `http://localhost:5173/employer`
- Admin dashboard: `http://localhost:5173/admin`

## Responsive behaviour

- **Desktop (lg+):** persistent sidebar navigation
- **Tablet / mobile:** sidebar hidden; hamburger opens overlay drawer
- Active menu item is highlighted based on current route

## Notes

These are skeleton pages intended for demos and parallel frontend/backend development. Widget data is placeholder content until API integration is complete.
