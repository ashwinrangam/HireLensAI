ALTER TABLE resumes ADD COLUMN parsing_error_reason VARCHAR(1024);

UPDATE resumes SET parsed_status = 'PARSED' WHERE parsed_status = 'COMPLETED';
