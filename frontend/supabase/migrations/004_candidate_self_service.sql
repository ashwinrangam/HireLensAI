-- Candidate self-service: lets a signed-up candidate own a `candidates` row,
-- browse published jobs across companies, apply, save jobs, and upload resumes.
--
-- The 001 schema is employer-scoped: `candidates` is a recruiter-managed talent
-- pool and `jobs` are only visible to the owning company. This migration adds
-- candidate ownership alongside those policies (policies for the same command
-- are OR'd, so employer access is unchanged).

-- ---------------------------------------------------------------------------
-- Candidate ownership + self-service profile fields
-- ---------------------------------------------------------------------------
ALTER TABLE public.candidates
  ADD COLUMN IF NOT EXISTS user_id  uuid REFERENCES auth.users (id) ON DELETE CASCADE,
  ADD COLUMN IF NOT EXISTS headline text,
  ADD COLUMN IF NOT EXISTS phone    text;

-- One candidate row per auth user; employer-created rows keep user_id NULL.
CREATE UNIQUE INDEX IF NOT EXISTS idx_candidates_user_id
  ON public.candidates (user_id)
  WHERE user_id IS NOT NULL;

-- ---------------------------------------------------------------------------
-- Resume versions
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.candidate_resumes (
  id           uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  candidate_id uuid NOT NULL REFERENCES public.candidates (id) ON DELETE CASCADE,
  file_name    text NOT NULL,
  storage_path text NOT NULL,
  file_size    bigint,
  content_type text,
  is_active    boolean NOT NULL DEFAULT true,
  uploaded_at  timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_candidate_resumes_candidate_id
  ON public.candidate_resumes (candidate_id);

-- ---------------------------------------------------------------------------
-- Saved jobs
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.saved_jobs (
  id           uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  candidate_id uuid NOT NULL REFERENCES public.candidates (id) ON DELETE CASCADE,
  job_id       uuid NOT NULL REFERENCES public.jobs (id) ON DELETE CASCADE,
  created_at   timestamptz NOT NULL DEFAULT now(),
  UNIQUE (candidate_id, job_id)
);

CREATE INDEX IF NOT EXISTS idx_saved_jobs_candidate_id
  ON public.saved_jobs (candidate_id);

-- ---------------------------------------------------------------------------
-- Helper functions
-- ---------------------------------------------------------------------------

-- SECURITY DEFINER so policies on other tables can reference the caller's
-- candidate row without recursing through candidates' own RLS.
CREATE OR REPLACE FUNCTION public.current_candidate_id()
RETURNS uuid
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = public
AS $$
  SELECT id FROM public.candidates WHERE user_id = auth.uid() LIMIT 1
$$;

GRANT EXECUTE ON FUNCTION public.current_candidate_id() TO authenticated;

-- Idempotent candidate onboarding: safe to call on signup and on every load.
CREATE OR REPLACE FUNCTION public.ensure_candidate_profile(p_full_name text DEFAULT NULL)
RETURNS uuid
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
  v_user_id      uuid := auth.uid();
  v_candidate_id uuid;
  v_email        text;
  v_name         text;
BEGIN
  IF v_user_id IS NULL THEN
    RAISE EXCEPTION 'Not authenticated';
  END IF;

  SELECT id INTO v_candidate_id FROM public.candidates WHERE user_id = v_user_id;
  IF v_candidate_id IS NOT NULL THEN
    RETURN v_candidate_id;
  END IF;

  SELECT email, COALESCE(raw_user_meta_data ->> 'full_name', '')
    INTO v_email, v_name
    FROM auth.users
   WHERE id = v_user_id;

  v_name := NULLIF(TRIM(COALESCE(p_full_name, v_name)), '');

  INSERT INTO public.candidates (user_id, name, email, source)
  VALUES (v_user_id, COALESCE(v_name, split_part(COALESCE(v_email, 'candidate'), '@', 1)), v_email, 'self_signup')
  RETURNING id INTO v_candidate_id;

  RETURN v_candidate_id;
END;
$$;

GRANT EXECUTE ON FUNCTION public.ensure_candidate_profile(text) TO authenticated;

-- ---------------------------------------------------------------------------
-- Row Level Security
-- ---------------------------------------------------------------------------
ALTER TABLE public.candidate_resumes ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.saved_jobs        ENABLE ROW LEVEL SECURITY;

-- candidates: a candidate manages their own row
DROP POLICY IF EXISTS candidates_self_select ON public.candidates;
CREATE POLICY candidates_self_select ON public.candidates
  FOR SELECT TO authenticated
  USING (user_id = auth.uid());

DROP POLICY IF EXISTS candidates_self_insert ON public.candidates;
CREATE POLICY candidates_self_insert ON public.candidates
  FOR INSERT TO authenticated
  WITH CHECK (user_id = auth.uid());

DROP POLICY IF EXISTS candidates_self_update ON public.candidates;
CREATE POLICY candidates_self_update ON public.candidates
  FOR UPDATE TO authenticated
  USING (user_id = auth.uid())
  WITH CHECK (user_id = auth.uid());

-- jobs: published roles form the public job board
DROP POLICY IF EXISTS jobs_published_select ON public.jobs;
CREATE POLICY jobs_published_select ON public.jobs
  FOR SELECT TO authenticated
  USING (status = 'published');

-- companies: readable only through their published jobs
DROP POLICY IF EXISTS companies_published_select ON public.companies;
CREATE POLICY companies_published_select ON public.companies
  FOR SELECT TO authenticated
  USING (
    EXISTS (
      SELECT 1 FROM public.jobs j
      WHERE j.company_id = companies.id AND j.status = 'published'
    )
  );

-- applications: a candidate sees and creates only their own
DROP POLICY IF EXISTS applications_self_select ON public.applications;
CREATE POLICY applications_self_select ON public.applications
  FOR SELECT TO authenticated
  USING (candidate_id = public.current_candidate_id());

DROP POLICY IF EXISTS applications_self_insert ON public.applications;
CREATE POLICY applications_self_insert ON public.applications
  FOR INSERT TO authenticated
  WITH CHECK (candidate_id = public.current_candidate_id());

-- candidate_resumes: owned by the candidate, readable by employers who can
-- already see that candidate through an application, shortlist, or match.
DROP POLICY IF EXISTS candidate_resumes_self_all ON public.candidate_resumes;
CREATE POLICY candidate_resumes_self_all ON public.candidate_resumes
  FOR ALL TO authenticated
  USING (candidate_id = public.current_candidate_id())
  WITH CHECK (candidate_id = public.current_candidate_id());

DROP POLICY IF EXISTS candidate_resumes_employer_select ON public.candidate_resumes;
CREATE POLICY candidate_resumes_employer_select ON public.candidate_resumes
  FOR SELECT TO authenticated
  USING (public.candidate_visible_to_user_company(candidate_id));

-- saved_jobs: private to the candidate
DROP POLICY IF EXISTS saved_jobs_self_all ON public.saved_jobs;
CREATE POLICY saved_jobs_self_all ON public.saved_jobs
  FOR ALL TO authenticated
  USING (candidate_id = public.current_candidate_id())
  WITH CHECK (candidate_id = public.current_candidate_id());

-- ---------------------------------------------------------------------------
-- Resume storage: candidates own the folder named after their auth user id
-- ---------------------------------------------------------------------------
DROP POLICY IF EXISTS candidate_resumes_own_folder_select ON storage.objects;
CREATE POLICY candidate_resumes_own_folder_select ON storage.objects
  FOR SELECT TO authenticated
  USING (
    bucket_id = 'candidate-resumes'
    AND (storage.foldername(name))[1] = auth.uid()::text
  );

DROP POLICY IF EXISTS candidate_resumes_own_folder_insert ON storage.objects;
CREATE POLICY candidate_resumes_own_folder_insert ON storage.objects
  FOR INSERT TO authenticated
  WITH CHECK (
    bucket_id = 'candidate-resumes'
    AND (storage.foldername(name))[1] = auth.uid()::text
  );

DROP POLICY IF EXISTS candidate_resumes_own_folder_update ON storage.objects;
CREATE POLICY candidate_resumes_own_folder_update ON storage.objects
  FOR UPDATE TO authenticated
  USING (
    bucket_id = 'candidate-resumes'
    AND (storage.foldername(name))[1] = auth.uid()::text
  )
  WITH CHECK (
    bucket_id = 'candidate-resumes'
    AND (storage.foldername(name))[1] = auth.uid()::text
  );

DROP POLICY IF EXISTS candidate_resumes_own_folder_delete ON storage.objects;
CREATE POLICY candidate_resumes_own_folder_delete ON storage.objects
  FOR DELETE TO authenticated
  USING (
    bucket_id = 'candidate-resumes'
    AND (storage.foldername(name))[1] = auth.uid()::text
  );
