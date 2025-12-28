-- V9: Convert PostgreSQL native enum columns to VARCHAR for Hibernate 6.x compatibility
-- This fixes the "column X is of type enum but expression is of type character varying" error
-- Author: Growlyt System
-- Date: 2024-12-28

-- ============================================
-- Step 1: Drop ALL indexes that reference enum types in WHERE clauses
-- ============================================

-- From V7 (Lead module)
DROP INDEX IF EXISTS idx_leads_nurture_next_step;
DROP INDEX IF EXISTS idx_nurture_enrollments_next_step;
DROP INDEX IF EXISTS idx_email_sends_scheduled;

-- From V8 (Competitor module)
DROP INDEX IF EXISTS idx_competitors_next_analysis;
DROP INDEX IF EXISTS idx_overtake_plans_active;

-- ============================================
-- Step 2: Leads Table Enum Conversions
-- ============================================

-- Convert source_type from lead_source_type to VARCHAR
ALTER TABLE leads
    ALTER COLUMN source_type DROP DEFAULT;
ALTER TABLE leads
    ALTER COLUMN source_type TYPE VARCHAR(50) USING source_type::text;
ALTER TABLE leads
    ALTER COLUMN source_type SET DEFAULT 'OTHER';

-- Convert temperature from lead_temperature to VARCHAR
ALTER TABLE leads
    ALTER COLUMN temperature DROP DEFAULT;
ALTER TABLE leads
    ALTER COLUMN temperature TYPE VARCHAR(20) USING temperature::text;
ALTER TABLE leads
    ALTER COLUMN temperature SET DEFAULT 'COLD';

-- Convert status from lead_status to VARCHAR
ALTER TABLE leads
    ALTER COLUMN status DROP DEFAULT;
ALTER TABLE leads
    ALTER COLUMN status TYPE VARCHAR(50) USING status::text;
ALTER TABLE leads
    ALTER COLUMN status SET DEFAULT 'NEW';

-- Convert nurture_status from nurture_status to VARCHAR
ALTER TABLE leads
    ALTER COLUMN nurture_status TYPE VARCHAR(50) USING nurture_status::text;

-- ============================================
-- Step 3: Nurture Enrollments Table Enum Conversions
-- ============================================

-- Convert status from nurture_status to VARCHAR
ALTER TABLE nurture_enrollments
    ALTER COLUMN status DROP DEFAULT;
ALTER TABLE nurture_enrollments
    ALTER COLUMN status TYPE VARCHAR(50) USING status::text;
ALTER TABLE nurture_enrollments
    ALTER COLUMN status SET DEFAULT 'ACTIVE';

-- ============================================
-- Step 4: Nurture Sequences Table Enum Conversions
-- ============================================

-- Convert trigger_type from trigger_type to VARCHAR
ALTER TABLE nurture_sequences
    ALTER COLUMN trigger_type DROP DEFAULT;
ALTER TABLE nurture_sequences
    ALTER COLUMN trigger_type TYPE VARCHAR(50) USING trigger_type::text;
ALTER TABLE nurture_sequences
    ALTER COLUMN trigger_type SET DEFAULT 'MANUAL';

-- ============================================
-- Step 5: Nurture Steps Table Enum Conversions
-- ============================================

-- Convert step_type from step_type to VARCHAR
ALTER TABLE nurture_steps
    ALTER COLUMN step_type TYPE VARCHAR(50) USING step_type::text;

-- Convert condition_type from condition_type to VARCHAR
ALTER TABLE nurture_steps
    ALTER COLUMN condition_type TYPE VARCHAR(50) USING condition_type::text;

-- Convert action_type from action_type to VARCHAR
ALTER TABLE nurture_steps
    ALTER COLUMN action_type TYPE VARCHAR(50) USING action_type::text;

-- ============================================
-- Step 6: Email Sends Table Enum Conversions
-- ============================================

-- Convert status from email_send_status to VARCHAR
ALTER TABLE email_sends
    ALTER COLUMN status DROP DEFAULT;
ALTER TABLE email_sends
    ALTER COLUMN status TYPE VARCHAR(50) USING status::text;
ALTER TABLE email_sends
    ALTER COLUMN status SET DEFAULT 'PENDING';

-- ============================================
-- Step 7: Lead Scoring Rules Table Enum Conversions
-- ============================================

-- Convert category from scoring_category to VARCHAR
ALTER TABLE lead_scoring_rules
    ALTER COLUMN category TYPE VARCHAR(50) USING category::text;

-- ============================================
-- Step 8: Capture Forms Table Enum Conversions
-- ============================================

-- Convert form_type from form_type to VARCHAR
ALTER TABLE capture_forms
    ALTER COLUMN form_type DROP DEFAULT;
ALTER TABLE capture_forms
    ALTER COLUMN form_type TYPE VARCHAR(50) USING form_type::text;
ALTER TABLE capture_forms
    ALTER COLUMN form_type SET DEFAULT 'CONTACT';

-- ============================================
-- Step 9: Lead Score History Table Enum Conversions
-- ============================================

-- Convert temperature from lead_temperature to VARCHAR
ALTER TABLE lead_score_history
    ALTER COLUMN temperature TYPE VARCHAR(20) USING temperature::text;

-- ============================================
-- Step 10: Lead Status History Table Enum Conversions
-- ============================================

-- Convert old_status and new_status from lead_status to VARCHAR
ALTER TABLE lead_status_history
    ALTER COLUMN old_status TYPE VARCHAR(50) USING old_status::text;

ALTER TABLE lead_status_history
    ALTER COLUMN new_status TYPE VARCHAR(50) USING new_status::text;

-- ============================================
-- Step 11: Competitors Table Enum Conversions
-- ============================================

-- Convert status from competitor_status to VARCHAR
ALTER TABLE competitors
    ALTER COLUMN status DROP DEFAULT;
ALTER TABLE competitors
    ALTER COLUMN status TYPE VARCHAR(50) USING status::text;
ALTER TABLE competitors
    ALTER COLUMN status SET DEFAULT 'ACTIVE';

-- Convert estimated_size from company_size_estimate to VARCHAR
ALTER TABLE competitors
    ALTER COLUMN estimated_size TYPE VARCHAR(50) USING estimated_size::text;

-- ============================================
-- Step 12: Competitor Content Table Enum Conversions
-- ============================================

-- Convert content_type from competitor_content_type to VARCHAR
ALTER TABLE competitor_content
    ALTER COLUMN content_type DROP DEFAULT;
ALTER TABLE competitor_content
    ALTER COLUMN content_type TYPE VARCHAR(50) USING content_type::text;
ALTER TABLE competitor_content
    ALTER COLUMN content_type SET DEFAULT 'OTHER';

-- ============================================
-- Step 13: Competitor Alerts Table Enum Conversions
-- ============================================

-- Convert alert_type from alert_type to VARCHAR
ALTER TABLE competitor_alerts
    ALTER COLUMN alert_type TYPE VARCHAR(50) USING alert_type::text;

-- Convert threshold_operator from threshold_operator to VARCHAR
ALTER TABLE competitor_alerts
    ALTER COLUMN threshold_operator TYPE VARCHAR(50) USING threshold_operator::text;

-- ============================================
-- Step 14: Competitor Alert History Table Enum Conversions
-- ============================================

-- Convert alert_type from alert_type to VARCHAR
ALTER TABLE competitor_alert_history
    ALTER COLUMN alert_type TYPE VARCHAR(50) USING alert_type::text;

-- Convert severity from alert_severity to VARCHAR
ALTER TABLE competitor_alert_history
    ALTER COLUMN severity DROP DEFAULT;
ALTER TABLE competitor_alert_history
    ALTER COLUMN severity TYPE VARCHAR(50) USING severity::text;
ALTER TABLE competitor_alert_history
    ALTER COLUMN severity SET DEFAULT 'INFO';

-- ============================================
-- Step 15: Content Gaps Table Enum Conversions
-- ============================================

-- Convert status from content_gap_status to VARCHAR
ALTER TABLE content_gaps
    ALTER COLUMN status DROP DEFAULT;
ALTER TABLE content_gaps
    ALTER COLUMN status TYPE VARCHAR(50) USING status::text;
ALTER TABLE content_gaps
    ALTER COLUMN status SET DEFAULT 'IDENTIFIED';

-- ============================================
-- Step 16: Strategy Recommendations Table Enum Conversions
-- ============================================

-- Convert recommendation_type from recommendation_type to VARCHAR
ALTER TABLE strategy_recommendations
    ALTER COLUMN recommendation_type TYPE VARCHAR(50) USING recommendation_type::text;

-- Convert expected_impact from impact_level to VARCHAR
ALTER TABLE strategy_recommendations
    ALTER COLUMN expected_impact DROP DEFAULT;
ALTER TABLE strategy_recommendations
    ALTER COLUMN expected_impact TYPE VARCHAR(50) USING expected_impact::text;
ALTER TABLE strategy_recommendations
    ALTER COLUMN expected_impact SET DEFAULT 'MEDIUM';

-- Convert effort_level from impact_level to VARCHAR
ALTER TABLE strategy_recommendations
    ALTER COLUMN effort_level DROP DEFAULT;
ALTER TABLE strategy_recommendations
    ALTER COLUMN effort_level TYPE VARCHAR(50) USING effort_level::text;
ALTER TABLE strategy_recommendations
    ALTER COLUMN effort_level SET DEFAULT 'MEDIUM';

-- Convert status from recommendation_status to VARCHAR
ALTER TABLE strategy_recommendations
    ALTER COLUMN status DROP DEFAULT;
ALTER TABLE strategy_recommendations
    ALTER COLUMN status TYPE VARCHAR(50) USING status::text;
ALTER TABLE strategy_recommendations
    ALTER COLUMN status SET DEFAULT 'PENDING';

-- ============================================
-- Step 17: Overtake Plans Table Enum Conversions
-- ============================================

-- Convert status from overtake_plan_status to VARCHAR
ALTER TABLE overtake_plans
    ALTER COLUMN status DROP DEFAULT;
ALTER TABLE overtake_plans
    ALTER COLUMN status TYPE VARCHAR(50) USING status::text;
ALTER TABLE overtake_plans
    ALTER COLUMN status SET DEFAULT 'DRAFT';

-- ============================================
-- Step 18: Recreate indexes with VARCHAR comparisons
-- ============================================

-- Lead module indexes
CREATE INDEX idx_leads_nurture_next_step ON leads(nurture_next_step_at) WHERE nurture_status = 'ACTIVE';
CREATE INDEX idx_nurture_enrollments_next_step ON nurture_enrollments(next_step_at) WHERE status = 'ACTIVE';
CREATE INDEX idx_email_sends_scheduled ON email_sends(scheduled_at) WHERE status = 'PENDING';

-- Competitor module indexes
CREATE INDEX idx_competitors_next_analysis ON competitors(next_analysis_at) WHERE status = 'ACTIVE';
CREATE INDEX idx_overtake_plans_active ON overtake_plans(organization_id, status) WHERE status = 'ACTIVE';

-- ============================================
-- Step 19: Drop unused enum types (cleanup)
-- ============================================

-- Lead module enum types
DROP TYPE IF EXISTS lead_status CASCADE;
DROP TYPE IF EXISTS lead_source_type CASCADE;
DROP TYPE IF EXISTS lead_temperature CASCADE;
DROP TYPE IF EXISTS nurture_status CASCADE;
DROP TYPE IF EXISTS step_type CASCADE;
DROP TYPE IF EXISTS email_send_status CASCADE;
DROP TYPE IF EXISTS form_type CASCADE;
DROP TYPE IF EXISTS trigger_type CASCADE;
DROP TYPE IF EXISTS condition_type CASCADE;
DROP TYPE IF EXISTS action_type CASCADE;
DROP TYPE IF EXISTS scoring_category CASCADE;

-- Competitor module enum types
DROP TYPE IF EXISTS competitor_status CASCADE;
DROP TYPE IF EXISTS company_size_estimate CASCADE;
DROP TYPE IF EXISTS alert_type CASCADE;
DROP TYPE IF EXISTS threshold_operator CASCADE;
DROP TYPE IF EXISTS alert_severity CASCADE;
DROP TYPE IF EXISTS content_gap_status CASCADE;
DROP TYPE IF EXISTS recommendation_type CASCADE;
DROP TYPE IF EXISTS recommendation_status CASCADE;
DROP TYPE IF EXISTS impact_level CASCADE;
DROP TYPE IF EXISTS overtake_plan_status CASCADE;
DROP TYPE IF EXISTS competitor_content_type CASCADE;
