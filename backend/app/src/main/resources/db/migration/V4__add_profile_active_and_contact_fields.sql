ALTER TABLE candidates ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE candidates ADD COLUMN phone VARCHAR(32);
ALTER TABLE candidates ADD COLUMN contact_email VARCHAR(320);

ALTER TABLE employers ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE employers ADD COLUMN phone VARCHAR(32);

ALTER TABLE companies ADD COLUMN contact_email VARCHAR(320);
ALTER TABLE companies ADD COLUMN phone VARCHAR(32);

CREATE INDEX idx_candidates_user_active ON candidates (user_id, active);
CREATE INDEX idx_employers_user_active ON employers (user_id, active);
