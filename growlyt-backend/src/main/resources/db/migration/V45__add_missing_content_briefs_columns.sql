-- ============================================
-- V45: Add missing columns to content_briefs table
-- ============================================

-- Add description column
ALTER TABLE content_briefs ADD COLUMN IF NOT EXISTS description TEXT;

-- Add external_site_id column for CMS integration
ALTER TABLE content_briefs ADD COLUMN IF NOT EXISTS external_site_id UUID;
