-- ========================
-- V2: Data-layer performance indexes for Lab 3 layer 4
-- These indexes match requirement trees, baseline views, defects, test cases, and links.
-- ========================

CREATE INDEX IF NOT EXISTS idx_manage_requirements_project_deleted_order
    ON manage_requirements(project_id, deleted, order_index ASC, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_manage_requirements_project_baseline_deleted
    ON manage_requirements(project_id, baseline_id, deleted);

CREATE INDEX IF NOT EXISTS idx_manage_requirements_project_source_deleted
    ON manage_requirements(project_id, source_req_id)
    WHERE source_req_id IS NOT NULL AND deleted = FALSE;

CREATE INDEX IF NOT EXISTS idx_manage_defects_project_created_at
    ON manage_defects(project_id, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_manage_defects_requirement_created_at
    ON manage_defects(requirement_id, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_manage_defects_requirement_status
    ON manage_defects(requirement_id, status);

CREATE INDEX IF NOT EXISTS idx_manage_test_cases_project_created_at
    ON manage_test_cases(project_id, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_manage_requirement_test_links_requirement_created_at
    ON manage_requirement_test_links(requirement_id, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_manage_requirement_test_links_test_case_created_at
    ON manage_requirement_test_links(test_case_id, created_at DESC);

