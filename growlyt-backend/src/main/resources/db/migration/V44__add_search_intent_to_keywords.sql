-- ============================================
-- V44: Add search_intent column to keywords table
-- ============================================

-- Add the missing search_intent column
ALTER TABLE keywords ADD COLUMN IF NOT EXISTS search_intent search_intent;

-- Create index for search_intent queries
CREATE INDEX IF NOT EXISTS idx_keywords_search_intent ON keywords(search_intent);
