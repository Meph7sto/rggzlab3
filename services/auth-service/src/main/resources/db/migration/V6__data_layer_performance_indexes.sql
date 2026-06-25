-- ========================
-- V6: Data-layer performance indexes for Lab 3 layer 4
-- These indexes match high-frequency auth, permission, baseline, and review queries.
-- ========================

CREATE INDEX IF NOT EXISTS idx_auth_users_active_role_created_at
    ON auth_users(is_active, role, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_auth_users_registration_status_created_at
    ON auth_users(registration_status, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_baselines_project_created_at
    ON baselines(project_id, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_baselines_project_locked
    ON baselines(project_id, locked);

CREATE INDEX IF NOT EXISTS idx_change_requests_requirement_created_at
    ON change_requests(requirement_id, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_review_assignments_requirement_created_at
    ON review_assignments(requirement_id, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_review_assignments_reviewer_status_created_at
    ON review_assignments(reviewer_id, status, created_at DESC);

