-- ========================
-- V4: Data-layer performance indexes for Lab 3 layer 4
-- These indexes match product/project dashboards, milestones, branches, and audit lists.
-- ========================

CREATE INDEX IF NOT EXISTS idx_manage_projects_product_status
    ON manage_projects(product_id, status);

CREATE INDEX IF NOT EXISTS idx_manage_projects_status_created_at
    ON manage_projects(status, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_manage_milestones_project_created_at
    ON manage_milestones(project_id, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_manage_branches_project_created_at
    ON manage_branches(project_id, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_manage_audit_logs_project_created_at
    ON manage_audit_logs(project_id, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_manage_audit_logs_product_created_at
    ON manage_audit_logs(product_id, created_at DESC);

