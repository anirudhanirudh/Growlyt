-- MOD-14: Integration Hub Tables
-- V16: Create tables for integrations, API keys, webhooks, and import/export
-- Author: Growlyt System
-- Date: 2024-12-29

-- ============================================
-- Connected Integrations
-- ============================================
CREATE TABLE integrations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    integration_type VARCHAR(50) NOT NULL, -- crm, email, payment, scheduling, analytics, etc.
    provider VARCHAR(50) NOT NULL, -- hubspot, salesforce, stripe, etc.
    name VARCHAR(100),
    credentials JSONB NOT NULL DEFAULT '{}', -- encrypted API keys, tokens
    config JSONB DEFAULT '{}', -- integration-specific config
    sync_config JSONB DEFAULT '{}', -- what to sync, direction, frequency
    status VARCHAR(30) DEFAULT 'active', -- active, paused, error, disconnected
    last_sync_at TIMESTAMP WITH TIME ZONE,
    last_sync_status VARCHAR(30),
    last_sync_error TEXT,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    connected_by UUID REFERENCES users(id),
    UNIQUE(organization_id, provider)
);

CREATE INDEX idx_integrations_org ON integrations(organization_id);
CREATE INDEX idx_integrations_type ON integrations(organization_id, integration_type);
CREATE INDEX idx_integrations_provider ON integrations(provider);
CREATE INDEX idx_integrations_status ON integrations(organization_id, status);

COMMENT ON TABLE integrations IS 'Connected third-party integrations for organizations';
COMMENT ON COLUMN integrations.credentials IS 'Encrypted OAuth tokens or API keys';
COMMENT ON COLUMN integrations.sync_config IS 'Configuration for what entities to sync, direction, and frequency';

-- ============================================
-- Integration Sync Logs
-- ============================================
CREATE TABLE integration_sync_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    integration_id UUID NOT NULL REFERENCES integrations(id) ON DELETE CASCADE,
    sync_type VARCHAR(30) NOT NULL, -- full, incremental, webhook
    direction VARCHAR(20) NOT NULL, -- inbound, outbound, bidirectional
    status VARCHAR(30) NOT NULL, -- started, completed, failed, partial
    started_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    completed_at TIMESTAMP WITH TIME ZONE,
    records_processed INTEGER DEFAULT 0,
    records_created INTEGER DEFAULT 0,
    records_updated INTEGER DEFAULT 0,
    records_failed INTEGER DEFAULT 0,
    error_details JSONB DEFAULT '[]',
    metadata JSONB DEFAULT '{}'
);

CREATE INDEX idx_integration_sync_logs_integration ON integration_sync_logs(integration_id);
CREATE INDEX idx_integration_sync_logs_date ON integration_sync_logs(integration_id, started_at DESC);
CREATE INDEX idx_integration_sync_logs_status ON integration_sync_logs(status);

COMMENT ON TABLE integration_sync_logs IS 'Audit trail for integration synchronization operations';

-- ============================================
-- API Keys for External Access
-- ============================================
CREATE TABLE api_keys (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    key_prefix VARCHAR(12) NOT NULL, -- first chars for identification (gly_live_, gly_test_)
    key_hash VARCHAR(255) NOT NULL, -- bcrypt hash of full key
    scopes JSONB DEFAULT '["read"]', -- read, write, admin
    rate_limit INTEGER DEFAULT 1000, -- requests per hour
    last_used_at TIMESTAMP WITH TIME ZONE,
    usage_count BIGINT DEFAULT 0,
    expires_at TIMESTAMP WITH TIME ZONE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by UUID REFERENCES users(id)
);

CREATE INDEX idx_api_keys_org ON api_keys(organization_id);
CREATE INDEX idx_api_keys_prefix ON api_keys(key_prefix);
CREATE INDEX idx_api_keys_active ON api_keys(organization_id, is_active);
CREATE INDEX idx_api_keys_hash ON api_keys(key_hash);

COMMENT ON TABLE api_keys IS 'API keys for programmatic access to Growlyt API';
COMMENT ON COLUMN api_keys.key_prefix IS 'Prefix for key identification (gly_live_ or gly_test_)';
COMMENT ON COLUMN api_keys.key_hash IS 'Bcrypt hash of the full API key';

-- ============================================
-- API Usage Tracking
-- ============================================
CREATE TABLE api_usage (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    api_key_id UUID NOT NULL REFERENCES api_keys(id) ON DELETE CASCADE,
    endpoint VARCHAR(255) NOT NULL,
    method VARCHAR(10) NOT NULL,
    status_code INTEGER,
    response_time_ms INTEGER,
    request_size INTEGER,
    response_size INTEGER,
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_api_usage_key ON api_usage(api_key_id);
CREATE INDEX idx_api_usage_date ON api_usage(api_key_id, created_at DESC);
CREATE INDEX idx_api_usage_endpoint ON api_usage(endpoint);
CREATE INDEX idx_api_usage_created_at ON api_usage(created_at);

COMMENT ON TABLE api_usage IS 'Tracks API usage per API key for rate limiting and analytics';

-- ============================================
-- Webhook Configurations
-- ============================================
CREATE TABLE webhooks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    url VARCHAR(2000) NOT NULL,
    secret VARCHAR(255), -- for HMAC signature verification
    events JSONB NOT NULL DEFAULT '[]', -- ["lead.created", "content.published"]
    headers JSONB DEFAULT '{}', -- custom headers to send
    is_active BOOLEAN DEFAULT TRUE,
    retry_count INTEGER DEFAULT 3,
    timeout_seconds INTEGER DEFAULT 30,
    consecutive_failures INTEGER DEFAULT 0,
    last_triggered_at TIMESTAMP WITH TIME ZONE,
    last_success_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by UUID REFERENCES users(id)
);

CREATE INDEX idx_webhooks_org ON webhooks(organization_id);
CREATE INDEX idx_webhooks_active ON webhooks(organization_id, is_active);
CREATE INDEX idx_webhooks_events ON webhooks USING GIN(events);

COMMENT ON TABLE webhooks IS 'Webhook subscriptions for real-time event notifications';
COMMENT ON COLUMN webhooks.secret IS 'Secret key for HMAC SHA-256 signature generation';
COMMENT ON COLUMN webhooks.events IS 'Array of event types to receive';

-- ============================================
-- Webhook Delivery Logs
-- ============================================
CREATE TABLE webhook_deliveries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    webhook_id UUID NOT NULL REFERENCES webhooks(id) ON DELETE CASCADE,
    event_type VARCHAR(100) NOT NULL,
    event_id VARCHAR(100), -- unique event identifier
    payload JSONB NOT NULL,
    attempt_number INTEGER DEFAULT 1,
    status VARCHAR(30) NOT NULL, -- pending, success, failed, retrying
    response_status_code INTEGER,
    response_body TEXT,
    response_time_ms INTEGER,
    error_message TEXT,
    next_retry_at TIMESTAMP WITH TIME ZONE,
    delivered_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_webhook_deliveries_webhook ON webhook_deliveries(webhook_id);
CREATE INDEX idx_webhook_deliveries_status ON webhook_deliveries(status);
CREATE INDEX idx_webhook_deliveries_retry ON webhook_deliveries(next_retry_at) WHERE status = 'retrying';
CREATE INDEX idx_webhook_deliveries_date ON webhook_deliveries(webhook_id, created_at DESC);
CREATE INDEX idx_webhook_deliveries_event_id ON webhook_deliveries(event_id);

COMMENT ON TABLE webhook_deliveries IS 'Log of webhook delivery attempts and results';

-- ============================================
-- Import Jobs
-- ============================================
CREATE TABLE import_jobs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    import_type VARCHAR(50) NOT NULL, -- leads, content, keywords, analytics
    source_type VARCHAR(30) NOT NULL, -- file, api, integration
    source_details JSONB, -- file info or source config
    file_name VARCHAR(255),
    file_size INTEGER,
    file_url VARCHAR(500),
    status VARCHAR(30) DEFAULT 'pending', -- pending, processing, completed, failed, cancelled
    total_records INTEGER,
    processed_records INTEGER DEFAULT 0,
    successful_records INTEGER DEFAULT 0,
    failed_records INTEGER DEFAULT 0,
    error_log JSONB DEFAULT '[]',
    field_mapping JSONB, -- source to target field mapping
    options JSONB DEFAULT '{}', -- skipDuplicates, updateExisting, etc.
    started_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by UUID REFERENCES users(id)
);

CREATE INDEX idx_import_jobs_org ON import_jobs(organization_id);
CREATE INDEX idx_import_jobs_status ON import_jobs(organization_id, status);
CREATE INDEX idx_import_jobs_type ON import_jobs(import_type);
CREATE INDEX idx_import_jobs_created ON import_jobs(created_at DESC);

COMMENT ON TABLE import_jobs IS 'Tracks data import operations from files or external sources';

-- ============================================
-- Export Jobs
-- ============================================
CREATE TABLE export_jobs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    export_type VARCHAR(50) NOT NULL, -- leads, content, analytics, full_backup
    format VARCHAR(20) NOT NULL, -- csv, json, xlsx, html, pdf
    filters JSONB DEFAULT '{}', -- what data to include
    fields JSONB DEFAULT '[]', -- specific fields to export
    status VARCHAR(30) DEFAULT 'pending', -- pending, processing, completed, failed
    total_records INTEGER,
    file_url VARCHAR(500),
    file_size INTEGER,
    file_name VARCHAR(255),
    expires_at TIMESTAMP WITH TIME ZONE,
    started_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by UUID REFERENCES users(id)
);

CREATE INDEX idx_export_jobs_org ON export_jobs(organization_id);
CREATE INDEX idx_export_jobs_status ON export_jobs(organization_id, status);
CREATE INDEX idx_export_jobs_type ON export_jobs(export_type);
CREATE INDEX idx_export_jobs_expires ON export_jobs(expires_at);
CREATE INDEX idx_export_jobs_created ON export_jobs(created_at DESC);

COMMENT ON TABLE export_jobs IS 'Tracks data export operations';
COMMENT ON COLUMN export_jobs.expires_at IS 'When the export file will be deleted (default 7 days)';

-- ============================================
-- Stripe Customer Mapping
-- ============================================
CREATE TABLE stripe_customers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    stripe_customer_id VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(255),
    name VARCHAR(255),
    default_payment_method_id VARCHAR(255),
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_stripe_customers_org ON stripe_customers(organization_id);
CREATE INDEX idx_stripe_customers_stripe ON stripe_customers(stripe_customer_id);
CREATE UNIQUE INDEX idx_stripe_customers_org_unique ON stripe_customers(organization_id);

COMMENT ON TABLE stripe_customers IS 'Maps Growlyt organizations to Stripe customers';

-- ============================================
-- Subscriptions (Stripe-backed)
-- ============================================
CREATE TABLE subscriptions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    stripe_customer_id UUID REFERENCES stripe_customers(id),
    stripe_subscription_id VARCHAR(255) UNIQUE,
    plan_id VARCHAR(100) NOT NULL, -- starter, growth, scale, enterprise
    status VARCHAR(30) NOT NULL, -- active, past_due, canceled, trialing, incomplete
    current_period_start TIMESTAMP WITH TIME ZONE,
    current_period_end TIMESTAMP WITH TIME ZONE,
    cancel_at_period_end BOOLEAN DEFAULT FALSE,
    canceled_at TIMESTAMP WITH TIME ZONE,
    trial_start TIMESTAMP WITH TIME ZONE,
    trial_end TIMESTAMP WITH TIME ZONE,
    quantity INTEGER DEFAULT 1,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_subscriptions_org ON subscriptions(organization_id);
CREATE INDEX idx_subscriptions_status ON subscriptions(status);
CREATE INDEX idx_subscriptions_stripe ON subscriptions(stripe_subscription_id);
CREATE INDEX idx_subscriptions_plan ON subscriptions(plan_id);

COMMENT ON TABLE subscriptions IS 'Subscription records backed by Stripe';

-- ============================================
-- Update Triggers
-- ============================================
CREATE TRIGGER update_integrations_timestamp
    BEFORE UPDATE ON integrations
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_webhooks_timestamp
    BEFORE UPDATE ON webhooks
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_stripe_customers_timestamp
    BEFORE UPDATE ON stripe_customers
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_subscriptions_timestamp
    BEFORE UPDATE ON subscriptions
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ============================================
-- Seed Integration Providers Catalog (Feature Flag)
-- ============================================
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'feature_flags') THEN
        INSERT INTO feature_flags (flag_key, flag_name, description, is_enabled, metadata) VALUES
            ('integration_hubspot', 'HubSpot Integration', 'Enable HubSpot CRM integration', true, '{"category": "crm", "provider": "hubspot"}'),
            ('integration_salesforce', 'Salesforce Integration', 'Enable Salesforce CRM integration', false, '{"category": "crm", "provider": "salesforce", "premium": true}'),
            ('integration_pipedrive', 'Pipedrive Integration', 'Enable Pipedrive CRM integration', true, '{"category": "crm", "provider": "pipedrive"}'),
            ('integration_zoho', 'Zoho CRM Integration', 'Enable Zoho CRM integration', true, '{"category": "crm", "provider": "zoho"}'),
            ('integration_stripe', 'Stripe Integration', 'Enable Stripe payment integration', true, '{"category": "payment", "provider": "stripe"}'),
            ('integration_mailchimp', 'Mailchimp Integration', 'Enable Mailchimp email integration', true, '{"category": "email", "provider": "mailchimp"}'),
            ('integration_calendly', 'Calendly Integration', 'Enable Calendly scheduling integration', true, '{"category": "scheduling", "provider": "calendly"}'),
            ('api_key_access', 'API Key Access', 'Enable API key creation and management', true, '{}'),
            ('webhook_events', 'Webhook Events', 'Enable webhook event delivery', true, '{}')
        ON CONFLICT (flag_key) DO NOTHING;
    END IF;
END $$;
