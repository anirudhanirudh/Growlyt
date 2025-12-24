-- Growlyt Base Schema Migration
-- V1: Create foundational tables and types
-- Author: Growlyt System
-- Date: 2024-12-20

-- Enable required PostgreSQL extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Create custom enum types
CREATE TYPE user_status AS ENUM ('ACTIVE', 'INACTIVE', 'SUSPENDED', 'PENDING_VERIFICATION');
CREATE TYPE subscription_status AS ENUM ('TRIALING', 'ACTIVE', 'PAST_DUE', 'CANCELED', 'UNPAID');
CREATE TYPE subscription_tier AS ENUM ('STARTER', 'GROWTH', 'SCALE', 'ENTERPRISE', 'AGENCY');

-- ============================================
-- Audit Logs Table (used by all modules)
-- ============================================
CREATE TABLE audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    entity_type VARCHAR(100) NOT NULL,
    entity_id UUID NOT NULL,
    action VARCHAR(50) NOT NULL,
    actor_id UUID,
    actor_type VARCHAR(50) DEFAULT 'USER',
    old_value JSONB,
    new_value JSONB,
    ip_address INET,
    user_agent TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_audit_logs_entity ON audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_logs_actor ON audit_logs(actor_id);
CREATE INDEX idx_audit_logs_created_at ON audit_logs(created_at);
CREATE INDEX idx_audit_logs_action ON audit_logs(action);

COMMENT ON TABLE audit_logs IS 'Stores audit trail for all entity changes';
COMMENT ON COLUMN audit_logs.entity_type IS 'Type of entity (e.g., User, Organization, Article)';
COMMENT ON COLUMN audit_logs.action IS 'Action performed (CREATE, UPDATE, DELETE, ACCESS)';
COMMENT ON COLUMN audit_logs.actor_type IS 'Type of actor (USER, SYSTEM, API_KEY)';

-- ============================================
-- System Configuration Table
-- ============================================
CREATE TABLE system_configs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    config_key VARCHAR(255) UNIQUE NOT NULL,
    config_value JSONB NOT NULL,
    description TEXT,
    is_public BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_system_configs_key ON system_configs(config_key);

COMMENT ON TABLE system_configs IS 'System-wide configuration settings';
COMMENT ON COLUMN system_configs.is_public IS 'Whether config can be exposed to frontend';

-- ============================================
-- Feature Flags Table
-- ============================================
CREATE TABLE feature_flags (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    flag_key VARCHAR(255) UNIQUE NOT NULL,
    flag_name VARCHAR(255) NOT NULL,
    description TEXT,
    is_enabled BOOLEAN DEFAULT FALSE,
    enabled_for_tiers subscription_tier[] DEFAULT '{}',
    enabled_for_users UUID[] DEFAULT '{}',
    enabled_for_organizations UUID[] DEFAULT '{}',
    rollout_percentage INTEGER DEFAULT 0 CHECK (rollout_percentage >= 0 AND rollout_percentage <= 100),
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_feature_flags_key ON feature_flags(flag_key);
CREATE INDEX idx_feature_flags_enabled ON feature_flags(is_enabled);

COMMENT ON TABLE feature_flags IS 'Feature toggles for gradual rollouts and A/B testing';
COMMENT ON COLUMN feature_flags.rollout_percentage IS 'Percentage of users to enable feature for (0-100)';

-- ============================================
-- Utility Functions
-- ============================================

-- Function to automatically update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE 'plpgsql';

-- Apply trigger to system_configs
CREATE TRIGGER update_system_configs_updated_at
    BEFORE UPDATE ON system_configs
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Apply trigger to feature_flags
CREATE TRIGGER update_feature_flags_updated_at
    BEFORE UPDATE ON feature_flags
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ============================================
-- Seed Initial System Configuration
-- ============================================
INSERT INTO system_configs (config_key, config_value, description, is_public) VALUES
    ('app.version', '"1.0.0"', 'Current application version', true),
    ('app.maintenance_mode', 'false', 'Enable maintenance mode', true),
    ('app.registration_enabled', 'true', 'Allow new user registrations', true),
    ('email.from_address', '"noreply@growlyt.com"', 'Default from email address', false),
    ('rate_limit.default', '{"requests": 100, "window_seconds": 60}', 'Default rate limit configuration', false);

-- ============================================
-- Seed Initial Feature Flags
-- ============================================
INSERT INTO feature_flags (flag_key, flag_name, description, is_enabled) VALUES
    ('ai_content_generation', 'AI Content Generation', 'Enable AI-powered content generation', true),
    ('dual_website_architecture', 'Dual Website Architecture', 'Enable separate company and blog sites', true),
    ('competitor_analysis', 'Competitor Analysis', 'Enable competitor monitoring features', false),
    ('ab_testing', 'A/B Testing', 'Enable A/B testing capabilities', false),
    ('white_label', 'White Label Mode', 'Enable white label features for agencies', false);
