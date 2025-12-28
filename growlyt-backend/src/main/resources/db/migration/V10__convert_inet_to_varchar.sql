-- V10: Convert PostgreSQL INET columns to VARCHAR for Hibernate 6.x compatibility
-- This fixes the "column ip_address is of type inet but expression is of type character varying" error
-- Author: Growlyt System
-- Date: 2024-12-28

-- ============================================
-- Step 1: Audit Logs Table
-- ============================================
ALTER TABLE audit_logs
    ALTER COLUMN ip_address TYPE VARCHAR(45) USING ip_address::text;

-- ============================================
-- Step 2: Sessions Table
-- ============================================
ALTER TABLE sessions
    ALTER COLUMN ip_address TYPE VARCHAR(45) USING ip_address::text;

-- ============================================
-- Step 3: Lead Activities Table
-- ============================================
ALTER TABLE lead_activities
    ALTER COLUMN ip_address TYPE VARCHAR(45) USING ip_address::text;

-- ============================================
-- Step 4: Form Submissions Table
-- ============================================
ALTER TABLE form_submissions
    ALTER COLUMN ip_address TYPE VARCHAR(45) USING ip_address::text;
