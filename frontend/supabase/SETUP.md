# Supabase setup for HireLensAI (employer workspace)

## 1. Create a Supabase project

1. Go to [https://supabase.com/dashboard](https://supabase.com/dashboard) and create a new project.
2. Choose a region close to your users and set a strong database password.
3. Wait for the project to finish provisioning.

## 2. Run the database migration

1. In the Supabase dashboard, open **SQL Editor** → **New query**.
2. Paste the full contents of:

   `frontend/supabase/migrations/001_initial_schema.sql`

3. Click **Run**. This creates all tables, indexes, helper functions, and RLS policies.

4. Run the second migration for logo storage and policy fixes:

   `frontend/supabase/migrations/002_company_storage.sql`

5. Run the third migration for resume uploads:

   `frontend/supabase/migrations/003_resume_storage.sql`

6. Run the fourth migration for candidate self-service (job board, applications,
   saved jobs, candidate-owned resumes):

   `frontend/supabase/migrations/004_candidate_self_service.sql`

## 3. Configure authentication

1. Open **Authentication** → **Providers** → **Email**.
2. For local development, **disable “Confirm email”** so signup returns a session immediately and `complete_employer_signup` can run.
3. For production, keep email confirmation enabled; users must confirm before signing in and completing onboarding.

Optional: **Authentication** → **URL Configuration** — add `http://localhost:5173` to **Site URL** and redirect URLs for password reset.

## 4. Set environment variables

1. In Supabase, open **Project Settings** → **API**.
2. Copy **Project URL** and **anon public** key.
3. In the frontend folder:

   ```bash
   cp .env.example .env
   ```

4. Edit `frontend/.env`:

   ```env
   VITE_SUPABASE_URL=https://YOUR_PROJECT_REF.supabase.co
   VITE_SUPABASE_ANON_KEY=your-anon-key
   ```

`.env` is already listed in the root `.gitignore` — never commit real keys.

## 5. Regenerate TypeScript types (after schema changes)

Install the Supabase CLI, link your project, then:

```bash
cd frontend
npx supabase gen types typescript --project-id YOUR_PROJECT_REF > src/types/db.ts
```

The repo includes a hand-written `src/types/db.ts` that matches the migration; regenerate after any schema change.

## 6. Start the app

```bash
cd frontend
npm install
npm run dev
```

- Sign up: [http://localhost:5173/signup](http://localhost:5173/signup) — creates auth user, company, profile, and workspace settings.
- Sign in: [http://localhost:5173/login](http://localhost:5173/login)
- Employer workspace: [http://localhost:5173/employer](http://localhost:5173/employer) (protected)

## Schema overview

| Table | Purpose |
|-------|---------|
| `profiles` | One row per auth user; links to `company_id` |
| `companies` | Employer organization |
| `jobs` | Job postings |
| `candidates` | Candidate records; `user_id` marks a self-signed-up candidate |
| `candidate_resumes` | Resume versions uploaded by a candidate |
| `saved_jobs` | Jobs a candidate bookmarked |
| `applications` | Candidate ↔ job pipeline |
| `shortlist_entries` | Manual / AI shortlist |
| `match_scores` | AI match scores and explainability |
| `interviews` | Scheduled interviews |
| `team_members` | Invited teammates |
| `workspace_settings` | Integrations and notification prefs |

RLS ensures every employer query is scoped to the signed-in user’s `profiles.company_id`, with candidates and related rows scoped through `jobs.company_id`.

Candidates authenticate through the same Supabase project and get their own
access path: they can read any `published` job (and the company behind it), and
read/write only the `candidates`, `applications`, `saved_jobs`, and
`candidate_resumes` rows that belong to them.

## 7. Seed demo data (optional)

After migrations and env setup, add your **service role** key to `frontend/.env` (see `.env.example`). Then:

```bash
cd frontend
npm run seed:demo
```

This creates **Northwind Talent** with jobs, candidates, applications, interviews, AI match scores, and two login accounts. The script prints credentials when it finishes. Re-running the seed removes and recreates the demo company.
