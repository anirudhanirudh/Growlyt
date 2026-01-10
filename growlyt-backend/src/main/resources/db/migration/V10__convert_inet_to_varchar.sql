-- V10: Convert PostgreSQL INET columns to VARCHAR for Hibernate 6.x compatibility
-- This fixes the "column ip_address is of type inet but expression is of type character varying" error
-- Author: Growlyt System
-- Date: 2024-12-28
-- Updated: Made conditional to handle missing tables

-- ============================================
-- Step 1: Audit Logs Table (if exists)
-- ============================================
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'audit_logs') THEN
        IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name = 'audit_logs' AND column_name = 'ip_address' AND data_type = 'inet') THEN
            ALTER TABLE audit_logs ALTER COLUMN ip_address TYPE VARCHAR(45) USING ip_address::text;
        END IF;
    END IF;
END $$;

-- ============================================
-- Step 2: Sessions Table (if exists)
-- ============================================
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'sessions') THEN
        IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name = 'sessions' AND column_name = 'ip_address' AND data_type = 'inet') THEN
            ALTER TABLE sessions ALTER COLUMN ip_address TYPE VARCHAR(45) USING ip_address::text;
        END IF;
    END IF;
END $$;

-- ============================================
-- Step 3: Lead Activities Table (if exists)
-- ============================================
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'lead_activities') THEN
        IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name = 'lead_activities' AND column_name = 'ip_address' AND data_type = 'inet') THEN
            ALTER TABLE lead_activities ALTER COLUMN ip_address TYPE VARCHAR(45) USING ip_address::text;
        END IF;
    END IF;
END $$;

-- ============================================
-- Step 4: Form Submissions Table (if exists)
-- ============================================
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'form_submissions') THEN
        IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name = 'form_submissions' AND column_name = 'ip_address' AND data_type = 'inet') THEN
            ALTER TABLE form_submissions ALTER COLUMN ip_address TYPE VARCHAR(45) USING ip_address::text;
        END IF;
    END IF;
END $$;
