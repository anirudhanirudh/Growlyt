-- V26: Convert business_profiles enum columns to VARCHAR for Hibernate 6.x compatibility
-- This fixes the "column X is of type enum but expression is of type character varying" error
-- Author: Growlyt System
-- Date: 2026-01-03

-- ============================================
-- Step 1: Drop ALL indexes that reference enum columns
-- ============================================

DROP INDEX IF EXISTS idx_business_profiles_status;
DROP INDEX IF EXISTS idx_business_profiles_org_active;

-- ============================================
-- Step 2: Convert business_profiles table enum columns
-- ============================================

-- Convert business_model from business_model enum to VARCHAR
ALTER TABLE business_profiles
    ALTER COLUMN business_model TYPE VARCHAR(50) USING business_model::text;

-- Convert company_stage from company_stage enum to VARCHAR
ALTER TABLE business_profiles
    ALTER COLUMN company_stage DROP DEFAULT;
ALTER TABLE business_profiles
    ALTER COLUMN company_stage TYPE VARCHAR(50) USING company_stage::text;
ALTER TABLE business_profiles
    ALTER COLUMN company_stage SET DEFAULT 'STARTUP';

-- Convert source_type from profile_source_type enum to VARCHAR
ALTER TABLE business_profiles
    ALTER COLUMN source_type DROP DEFAULT;
ALTER TABLE business_profiles
    ALTER COLUMN source_type TYPE VARCHAR(50) USING source_type::text;
ALTER TABLE business_profiles
    ALTER COLUMN source_type SET DEFAULT 'MANUAL';

-- Convert status from profile_status enum to VARCHAR
ALTER TABLE business_profiles
    ALTER COLUMN status DROP DEFAULT;
ALTER TABLE business_profiles
    ALTER COLUMN status TYPE VARCHAR(50) USING status::text;
ALTER TABLE business_profiles
    ALTER COLUMN status SET DEFAULT 'DRAFT';

-- ============================================
-- Step 3: Recreate indexes with VARCHAR columns
-- ============================================

CREATE INDEX idx_business_profiles_status ON business_profiles(status);
CREATE UNIQUE INDEX idx_business_profiles_org_active ON business_profiles(organization_id)
    WHERE status = 'ACTIVE';

-- ============================================
-- Step 4: Drop unused enum types from onboarding schema
-- ============================================

DROP TYPE IF EXISTS business_model CASCADE;
DROP TYPE IF EXISTS company_stage CASCADE;
DROP TYPE IF EXISTS profile_source_type CASCADE;
DROP TYPE IF EXISTS profile_status CASCADE;
