-- Growlyt Agency White-Label Schema Migration
-- V23: Create agency management, white-label, templates, and billing tables
-- Module: MOD-15 Agency White-Label Solution
-- Author: Growlyt System
-- Date: 2025-01-01

-- ============================================
-- Agency Table (Extends Organizations)
-- ============================================
CREATE TABLE agencies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    agency_name VARCHAR(255) NOT NULL,
    agency_slug VARCHAR(100) NOT NULL UNIQUE,
    max_clients INTEGER DEFAULT 10,
    current_clients INTEGER DEFAULT 0,
    wholesale_discount DECIMAL(5,2) DEFAULT 0.40,
    is_verified BOOLEAN DEFAULT FALSE,
    verification_date TIMESTAMP WITH TIME ZONE,
    settings JSONB DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(organization_id)
);

CREATE INDEX idx_agencies_org ON agencies(organization_id);
CREATE INDEX idx_agencies_slug ON agencies(agency_slug);
CREATE INDEX idx_agencies_verified ON agencies(is_verified) WHERE is_verified = TRUE;

CREATE TRIGGER update_agencies_timestamp
    BEFORE UPDATE ON agencies
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE agencies IS 'Agency accounts for white-label multi-client management';
COMMENT ON COLUMN agencies.agency_slug IS 'URL-friendly unique identifier for subdomain';
COMMENT ON COLUMN agencies.wholesale_discount IS 'Discount percentage agencies receive (e.g., 0.40 = 40% off)';
COMMENT ON COLUMN agencies.max_clients IS 'Maximum number of clients allowed based on plan';

-- ============================================
-- Agency-Client Relationships
-- ============================================
CREATE TABLE agency_clients (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    agency_id UUID NOT NULL REFERENCES agencies(id) ON DELETE CASCADE,
    client_organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    client_name VARCHAR(255) NOT NULL,
    client_slug VARCHAR(100),
    status VARCHAR(30) DEFAULT 'active' CHECK (status IN ('active', 'paused', 'churned')),
    plan_tier VARCHAR(50) NOT NULL CHECK (plan_tier IN ('starter', 'professional', 'enterprise')),
    seats_allocated INTEGER DEFAULT 1,
    monthly_fee DECIMAL(10,2),
    notes TEXT,
    onboarded_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    last_activity_at TIMESTAMP WITH TIME ZONE,
    tags JSONB DEFAULT '[]',
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(agency_id, client_organization_id)
);

CREATE INDEX idx_agency_clients_agency ON agency_clients(agency_id);
CREATE INDEX idx_agency_clients_org ON agency_clients(client_organization_id);
CREATE INDEX idx_agency_clients_status ON agency_clients(agency_id, status);
CREATE INDEX idx_agency_clients_slug ON agency_clients(client_slug) WHERE client_slug IS NOT NULL;

CREATE TRIGGER update_agency_clients_timestamp
    BEFORE UPDATE ON agency_clients
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE agency_clients IS 'Agency-managed client relationships';
COMMENT ON COLUMN agency_clients.plan_tier IS 'Client subscription tier (starter, professional, enterprise)';
COMMENT ON COLUMN agency_clients.monthly_fee IS 'Amount agency charges the client per month';
COMMENT ON COLUMN agency_clients.tags IS 'JSON array of tags for organizing clients';

-- ============================================
-- White-Label Branding Settings
-- ============================================
CREATE TABLE white_label_settings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    agency_id UUID NOT NULL REFERENCES agencies(id) ON DELETE CASCADE,
    brand_name VARCHAR(255) NOT NULL,
    logo_url VARCHAR(500),
    logo_dark_url VARCHAR(500),
    favicon_url VARCHAR(500),
    primary_color VARCHAR(7) DEFAULT '#3b82f6',
    secondary_color VARCHAR(7) DEFAULT '#10b981',
    accent_color VARCHAR(7) DEFAULT '#f59e0b',
    font_family VARCHAR(100) DEFAULT 'Inter',
    custom_css TEXT,
    custom_domain VARCHAR(255),
    custom_domain_verified BOOLEAN DEFAULT FALSE,
    custom_domain_ssl_status VARCHAR(30) DEFAULT 'pending',
    custom_domain_dns_records JSONB DEFAULT '[]',
    email_from_name VARCHAR(100),
    email_from_domain VARCHAR(255),
    email_from_domain_verified BOOLEAN DEFAULT FALSE,
    email_reply_to VARCHAR(255),
    support_email VARCHAR(255),
    support_url VARCHAR(500),
    privacy_policy_url VARCHAR(500),
    terms_url VARCHAR(500),
    hide_powered_by BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(agency_id)
);

CREATE INDEX idx_white_label_settings_agency ON white_label_settings(agency_id);
CREATE INDEX idx_white_label_settings_domain ON white_label_settings(custom_domain) WHERE custom_domain IS NOT NULL;

CREATE TRIGGER update_white_label_settings_timestamp
    BEFORE UPDATE ON white_label_settings
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE white_label_settings IS 'Agency branding and white-label configuration';
COMMENT ON COLUMN white_label_settings.custom_domain IS 'Custom domain for client portal (e.g., clients.myagency.com)';
COMMENT ON COLUMN white_label_settings.hide_powered_by IS 'Enterprise feature to hide Growlyt branding';

-- ============================================
-- Reusable Agency Templates
-- ============================================
CREATE TABLE agency_templates (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    agency_id UUID NOT NULL REFERENCES agencies(id) ON DELETE CASCADE,
    template_type VARCHAR(50) NOT NULL CHECK (template_type IN (
        'content_strategy', 'website_theme', 'email_sequence',
        'report', 'seo_settings', 'lead_capture'
    )),
    name VARCHAR(255) NOT NULL,
    description TEXT,
    industry VARCHAR(100),
    template_data JSONB NOT NULL,
    is_public BOOLEAN DEFAULT FALSE,
    usage_count INTEGER DEFAULT 0,
    version INTEGER DEFAULT 1,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by UUID REFERENCES users(id) ON DELETE SET NULL
);

CREATE INDEX idx_agency_templates_agency ON agency_templates(agency_id);
CREATE INDEX idx_agency_templates_type ON agency_templates(agency_id, template_type);
CREATE INDEX idx_agency_templates_industry ON agency_templates(industry) WHERE industry IS NOT NULL;
CREATE INDEX idx_agency_templates_public ON agency_templates(is_public) WHERE is_public = TRUE;

CREATE TRIGGER update_agency_templates_timestamp
    BEFORE UPDATE ON agency_templates
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE agency_templates IS 'Reusable templates that agencies can apply to clients';
COMMENT ON COLUMN agency_templates.template_type IS 'Type of template (content_strategy, website_theme, etc.)';
COMMENT ON COLUMN agency_templates.is_public IS 'Whether template is shared with other agencies';

-- ============================================
-- Template Application Tracking
-- ============================================
CREATE TABLE template_applications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    template_id UUID NOT NULL REFERENCES agency_templates(id) ON DELETE CASCADE,
    client_id UUID NOT NULL REFERENCES agency_clients(id) ON DELETE CASCADE,
    applied_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    applied_by UUID REFERENCES users(id) ON DELETE SET NULL,
    customizations JSONB DEFAULT '{}',
    status VARCHAR(30) DEFAULT 'applied' CHECK (status IN ('applied', 'modified', 'removed', 'failed')),
    result_summary JSONB DEFAULT '{}',
    metadata JSONB DEFAULT '{}'
);

CREATE INDEX idx_template_applications_template ON template_applications(template_id);
CREATE INDEX idx_template_applications_client ON template_applications(client_id);
CREATE INDEX idx_template_applications_date ON template_applications(applied_at DESC);

COMMENT ON TABLE template_applications IS 'Tracks which templates have been applied to which clients';
COMMENT ON COLUMN template_applications.customizations IS 'Client-specific customizations made during application';
COMMENT ON COLUMN template_applications.result_summary IS 'Summary of what was applied (item counts, etc.)';

-- ============================================
-- Agency Billing and Reseller Tracking
-- ============================================
CREATE TABLE agency_billing (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    agency_id UUID NOT NULL REFERENCES agencies(id) ON DELETE CASCADE,
    billing_month DATE NOT NULL,
    wholesale_amount DECIMAL(12,2) NOT NULL,
    retail_amount DECIMAL(12,2) NOT NULL,
    margin_amount DECIMAL(12,2) NOT NULL,
    client_breakdown JSONB NOT NULL,
    stripe_invoice_id VARCHAR(255),
    status VARCHAR(30) DEFAULT 'pending' CHECK (status IN ('pending', 'paid', 'overdue', 'failed')),
    due_date DATE,
    paid_at TIMESTAMP WITH TIME ZONE,
    notes TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(agency_id, billing_month)
);

CREATE INDEX idx_agency_billing_agency ON agency_billing(agency_id);
CREATE INDEX idx_agency_billing_month ON agency_billing(billing_month);
CREATE INDEX idx_agency_billing_status ON agency_billing(status);
CREATE INDEX idx_agency_billing_due ON agency_billing(due_date) WHERE status = 'pending';

COMMENT ON TABLE agency_billing IS 'Monthly billing records for agency reseller accounts';
COMMENT ON COLUMN agency_billing.wholesale_amount IS 'Amount agency pays to Growlyt (discounted)';
COMMENT ON COLUMN agency_billing.retail_amount IS 'Amount agency collects from clients';
COMMENT ON COLUMN agency_billing.margin_amount IS 'Agency profit margin (retail - wholesale)';
COMMENT ON COLUMN agency_billing.client_breakdown IS 'Per-client billing details for the month';

-- ============================================
-- Client User Seats
-- ============================================
CREATE TABLE client_seats (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    client_id UUID NOT NULL REFERENCES agency_clients(id) ON DELETE CASCADE,
    user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    role VARCHAR(30) NOT NULL CHECK (role IN ('client_admin', 'client_editor', 'client_viewer')),
    email VARCHAR(255) NOT NULL,
    name VARCHAR(255),
    invited_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    accepted_at TIMESTAMP WITH TIME ZONE,
    status VARCHAR(30) DEFAULT 'invited' CHECK (status IN ('invited', 'active', 'revoked')),
    invitation_token_hash VARCHAR(255),
    invitation_expires_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_client_seats_client ON client_seats(client_id);
CREATE INDEX idx_client_seats_user ON client_seats(user_id) WHERE user_id IS NOT NULL;
CREATE INDEX idx_client_seats_email ON client_seats(email);
CREATE INDEX idx_client_seats_status ON client_seats(client_id, status);
CREATE INDEX idx_client_seats_token ON client_seats(invitation_token_hash) WHERE invitation_token_hash IS NOT NULL;

COMMENT ON TABLE client_seats IS 'User seats allocated to agency clients';
COMMENT ON COLUMN client_seats.role IS 'Client user role (admin, editor, viewer)';

-- ============================================
-- Agency Audit Log
-- ============================================
CREATE TABLE agency_audit_log (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    agency_id UUID NOT NULL REFERENCES agencies(id) ON DELETE CASCADE,
    client_id UUID REFERENCES agency_clients(id) ON DELETE SET NULL,
    user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    action VARCHAR(100) NOT NULL,
    resource_type VARCHAR(50),
    resource_id UUID,
    details JSONB DEFAULT '{}',
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    impersonation_context JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_agency_audit_log_agency ON agency_audit_log(agency_id);
CREATE INDEX idx_agency_audit_log_client ON agency_audit_log(client_id) WHERE client_id IS NOT NULL;
CREATE INDEX idx_agency_audit_log_user ON agency_audit_log(user_id) WHERE user_id IS NOT NULL;
CREATE INDEX idx_agency_audit_log_action ON agency_audit_log(action);
CREATE INDEX idx_agency_audit_log_date ON agency_audit_log(agency_id, created_at DESC);
CREATE INDEX idx_agency_audit_log_impersonation ON agency_audit_log(created_at DESC)
    WHERE impersonation_context IS NOT NULL;

COMMENT ON TABLE agency_audit_log IS 'Audit trail for all agency-related actions';
COMMENT ON COLUMN agency_audit_log.impersonation_context IS 'Context when action was performed during client impersonation';

-- ============================================
-- Client Impersonation Sessions
-- ============================================
CREATE TABLE impersonation_sessions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    agency_id UUID NOT NULL REFERENCES agencies(id) ON DELETE CASCADE,
    client_id UUID NOT NULL REFERENCES agency_clients(id) ON DELETE CASCADE,
    agency_user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    session_token_hash VARCHAR(255) NOT NULL UNIQUE,
    started_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    ended_at TIMESTAMP WITH TIME ZONE,
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    actions_performed INTEGER DEFAULT 0
);

CREATE INDEX idx_impersonation_sessions_agency ON impersonation_sessions(agency_id);
CREATE INDEX idx_impersonation_sessions_client ON impersonation_sessions(client_id);
CREATE INDEX idx_impersonation_sessions_user ON impersonation_sessions(agency_user_id);
CREATE INDEX idx_impersonation_sessions_token ON impersonation_sessions(session_token_hash);
CREATE INDEX idx_impersonation_sessions_active ON impersonation_sessions(agency_user_id, ended_at)
    WHERE ended_at IS NULL;
CREATE INDEX idx_impersonation_sessions_expires ON impersonation_sessions(expires_at)
    WHERE ended_at IS NULL;

COMMENT ON TABLE impersonation_sessions IS 'Active and historical client impersonation sessions';
COMMENT ON COLUMN impersonation_sessions.session_token_hash IS 'Hashed temporary token for impersonation';
COMMENT ON COLUMN impersonation_sessions.expires_at IS 'Session expires after 2 hours maximum';

-- ============================================
-- Bulk Action Jobs
-- ============================================
CREATE TABLE bulk_action_jobs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    agency_id UUID NOT NULL REFERENCES agencies(id) ON DELETE CASCADE,
    action_type VARCHAR(50) NOT NULL CHECK (action_type IN (
        'apply_template', 'run_seo_audit', 'generate_reports',
        'update_plan', 'pause_clients', 'resume_clients',
        'send_notification', 'export_data'
    )),
    client_ids UUID[] NOT NULL,
    parameters JSONB NOT NULL DEFAULT '{}',
    status VARCHAR(30) DEFAULT 'pending' CHECK (status IN (
        'pending', 'processing', 'completed', 'failed', 'cancelled'
    )),
    progress_current INTEGER DEFAULT 0,
    progress_total INTEGER NOT NULL,
    results JSONB DEFAULT '[]',
    error_message TEXT,
    started_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    created_by UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_bulk_action_jobs_agency ON bulk_action_jobs(agency_id);
CREATE INDEX idx_bulk_action_jobs_status ON bulk_action_jobs(status);
CREATE INDEX idx_bulk_action_jobs_created ON bulk_action_jobs(created_at DESC);
CREATE INDEX idx_bulk_action_jobs_processing ON bulk_action_jobs(agency_id, status)
    WHERE status IN ('pending', 'processing');

COMMENT ON TABLE bulk_action_jobs IS 'Bulk operations across multiple clients';
COMMENT ON COLUMN bulk_action_jobs.client_ids IS 'Array of client IDs to apply action to';
COMMENT ON COLUMN bulk_action_jobs.results IS 'Per-client results with success/failure status';

-- ============================================
-- Domain Verification Records
-- ============================================
CREATE TABLE domain_verifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    agency_id UUID NOT NULL REFERENCES agencies(id) ON DELETE CASCADE,
    domain_type VARCHAR(30) NOT NULL CHECK (domain_type IN ('custom_domain', 'email_domain')),
    domain VARCHAR(255) NOT NULL,
    verification_method VARCHAR(30) NOT NULL CHECK (verification_method IN ('dns_txt', 'dns_cname', 'http')),
    verification_token VARCHAR(255) NOT NULL,
    expected_records JSONB NOT NULL,
    verified BOOLEAN DEFAULT FALSE,
    verified_at TIMESTAMP WITH TIME ZONE,
    last_check_at TIMESTAMP WITH TIME ZONE,
    check_count INTEGER DEFAULT 0,
    ssl_certificate_id VARCHAR(255),
    ssl_issued_at TIMESTAMP WITH TIME ZONE,
    ssl_expires_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(agency_id, domain_type, domain)
);

CREATE INDEX idx_domain_verifications_agency ON domain_verifications(agency_id);
CREATE INDEX idx_domain_verifications_domain ON domain_verifications(domain);
CREATE INDEX idx_domain_verifications_pending ON domain_verifications(verified) WHERE verified = FALSE;
CREATE INDEX idx_domain_verifications_ssl_expiry ON domain_verifications(ssl_expires_at)
    WHERE ssl_expires_at IS NOT NULL;

CREATE TRIGGER update_domain_verifications_timestamp
    BEFORE UPDATE ON domain_verifications
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE domain_verifications IS 'Domain verification and SSL certificate tracking';
COMMENT ON COLUMN domain_verifications.expected_records IS 'DNS records required for verification';

-- ============================================
-- Agency Plan Pricing Reference
-- ============================================
CREATE TABLE agency_plan_pricing (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    plan_tier VARCHAR(50) NOT NULL UNIQUE,
    display_name VARCHAR(100) NOT NULL,
    monthly_retail_price DECIMAL(10,2) NOT NULL,
    wholesale_price DECIMAL(10,2) NOT NULL,
    included_seats INTEGER NOT NULL DEFAULT 1,
    features JSONB DEFAULT '[]',
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE TRIGGER update_agency_plan_pricing_timestamp
    BEFORE UPDATE ON agency_plan_pricing
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Insert default plan pricing
INSERT INTO agency_plan_pricing (plan_tier, display_name, monthly_retail_price, wholesale_price, included_seats, features) VALUES
    ('starter', 'Starter', 299.00, 180.00, 1, '["Basic SEO", "5 articles/month", "Lead capture"]'),
    ('professional', 'Professional', 499.00, 300.00, 3, '["Advanced SEO", "15 articles/month", "CRM integration", "Email marketing"]'),
    ('enterprise', 'Enterprise', 999.00, 600.00, 10, '["Unlimited articles", "Priority support", "Custom integrations", "White-label reports"]');

COMMENT ON TABLE agency_plan_pricing IS 'Reference pricing for agency client plans';
COMMENT ON COLUMN agency_plan_pricing.wholesale_price IS 'What agency pays Growlyt (with standard 40% discount)';

-- ============================================
-- Update Organizations Table for Agency Flag
-- ============================================
ALTER TABLE organizations ADD COLUMN IF NOT EXISTS is_agency_managed BOOLEAN DEFAULT FALSE;
ALTER TABLE organizations ADD COLUMN IF NOT EXISTS managing_agency_id UUID REFERENCES agencies(id) ON DELETE SET NULL;

CREATE INDEX idx_organizations_agency_managed ON organizations(is_agency_managed) WHERE is_agency_managed = TRUE;
CREATE INDEX idx_organizations_managing_agency ON organizations(managing_agency_id) WHERE managing_agency_id IS NOT NULL;

COMMENT ON COLUMN organizations.is_agency_managed IS 'Whether this organization is managed by an agency';
COMMENT ON COLUMN organizations.managing_agency_id IS 'The agency that manages this organization (if applicable)';

-- ============================================
-- Function to Update Agency Client Count
-- ============================================
CREATE OR REPLACE FUNCTION update_agency_client_count()
RETURNS TRIGGER AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        UPDATE agencies
        SET current_clients = current_clients + 1
        WHERE id = NEW.agency_id;
        RETURN NEW;
    ELSIF TG_OP = 'DELETE' THEN
        UPDATE agencies
        SET current_clients = current_clients - 1
        WHERE id = OLD.agency_id;
        RETURN OLD;
    END IF;
    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_update_agency_client_count
    AFTER INSERT OR DELETE ON agency_clients
    FOR EACH ROW EXECUTE FUNCTION update_agency_client_count();

-- ============================================
-- Function to Increment Template Usage Count
-- ============================================
CREATE OR REPLACE FUNCTION increment_template_usage()
RETURNS TRIGGER AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        UPDATE agency_templates
        SET usage_count = usage_count + 1
        WHERE id = NEW.template_id;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_increment_template_usage
    AFTER INSERT ON template_applications
    FOR EACH ROW EXECUTE FUNCTION increment_template_usage();

-- ============================================
-- Add Agency Role to System Roles
-- ============================================
INSERT INTO roles (name, description, permissions, is_system) VALUES
    ('AGENCY_ADMIN', 'Full access to agency management features',
     ARRAY['agency:read', 'agency:update', 'agency:clients:read', 'agency:clients:create',
           'agency:clients:update', 'agency:clients:delete', 'agency:clients:impersonate',
           'agency:whitelabel:read', 'agency:whitelabel:update',
           'agency:templates:read', 'agency:templates:create', 'agency:templates:update', 'agency:templates:delete',
           'agency:billing:read', 'agency:bulk:execute',
           'content:read', 'content:create', 'content:update', 'content:delete', 'content:publish',
           'sites:read', 'sites:create', 'sites:update', 'sites:delete',
           'reports:read', 'leads:read', 'leads:update'], TRUE),
    ('AGENCY_MANAGER', 'Client management capabilities for agencies',
     ARRAY['agency:read', 'agency:clients:read', 'agency:clients:create', 'agency:clients:update',
           'agency:clients:impersonate', 'agency:templates:read', 'agency:templates:apply',
           'content:read', 'content:create', 'content:update', 'content:publish',
           'sites:read', 'reports:read', 'leads:read'], TRUE)
ON CONFLICT (name, organization_id) DO NOTHING;

-- ============================================
-- Enable Agency Feature Flag
-- ============================================
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'feature_flags') THEN
        UPDATE feature_flags
        SET is_enabled = TRUE
        WHERE flag_key = 'white_label';
    END IF;
END $$;
