ALTER TABLE resumes ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE;

CREATE INDEX idx_resumes_candidate_active ON resumes (candidate_id, active);
