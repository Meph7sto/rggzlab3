-- Remove retired project metadata.
ALTER TABLE manage_projects DROP COLUMN IF EXISTS current_session_id;
