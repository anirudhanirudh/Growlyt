-- ============================================
-- V14: Fix capture_forms array columns
-- Convert TEXT[] columns to JSONB for better Hibernate compatibility
-- ============================================

-- Convert tags_to_add from TEXT[] to JSONB
ALTER TABLE capture_forms
    ALTER COLUMN tags_to_add DROP DEFAULT;

ALTER TABLE capture_forms
    ALTER COLUMN tags_to_add TYPE JSONB
    USING COALESCE(to_jsonb(tags_to_add), '[]'::jsonb);

ALTER TABLE capture_forms
    ALTER COLUMN tags_to_add SET DEFAULT '[]'::jsonb;

-- Convert notify_emails from TEXT[] to JSONB
ALTER TABLE capture_forms
    ALTER COLUMN notify_emails DROP DEFAULT;

ALTER TABLE capture_forms
    ALTER COLUMN notify_emails TYPE JSONB
    USING COALESCE(to_jsonb(notify_emails), '[]'::jsonb);

ALTER TABLE capture_forms
    ALTER COLUMN notify_emails SET DEFAULT '[]'::jsonb;

-- Update comments
COMMENT ON COLUMN capture_forms.tags_to_add IS 'JSON array of tags to add to captured leads';
COMMENT ON COLUMN capture_forms.notify_emails IS 'JSON array of email addresses to notify on form submission';
