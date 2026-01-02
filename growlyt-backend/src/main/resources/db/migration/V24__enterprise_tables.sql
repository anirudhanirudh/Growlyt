-- Growlyt Enterprise & Compliance Features Migration
-- V24: Create enterprise tables for team collaboration, SSO, security, compliance
-- Author: Growlyt System
-- Date: 2025-01-02

-- ============================================
-- Team Invitations Table (Extended)
-- ============================================
CREATE TABLE team_invitations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    email VARCHAR(255) NOT NULL,
    role_id UUID REFERENCES roles(id),
    custom_role_id UUID,
    invited_by UUID NOT NULL REFERENCES users(id),
    token VARCHAR(255) NOT NULL UNIQUE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    accepted_at TIMESTAMP WITH TIME ZONE,
    status VARCHAR(30) DEFAULT 'pending',
    message TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_team_invitations_org ON team_invitations(organization_id);
CREATE INDEX idx_team_invitations_email ON team_invitations(email);
CREATE INDEX idx_team_invitations_token ON team_invitations(token);
CREATE INDEX idx_team_invitations_status ON team_invitations(organization_id, status);
CREATE INDEX idx_team_invitations_expires ON team_invitations(expires_at);

COMMENT ON TABLE team_invitations IS 'Team member invitations with extended status tracking';
COMMENT ON COLUMN team_invitations.status IS 'Status: pending, accepted, expired, revoked';
COMMENT ON COLUMN team_invitations.custom_role_id IS 'Reference to custom role if assigned';

-- ============================================
-- Custom Roles Table
-- ============================================
CREATE TABLE custom_roles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    base_role VARCHAR(30),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    UNIQUE(organization_id, name)
);

CREATE INDEX idx_custom_roles_org ON custom_roles(organization_id);
CREATE INDEX idx_custom_roles_active ON custom_roles(organization_id, is_active) WHERE is_active = TRUE;

CREATE TRIGGER update_custom_roles_updated_at
    BEFORE UPDATE ON custom_roles
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE custom_roles IS 'Organization-specific custom role definitions';
COMMENT ON COLUMN custom_roles.base_role IS 'Which built-in role this custom role extends';

-- ============================================
-- Role Permissions Table
-- ============================================
CREATE TABLE role_permissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    custom_role_id UUID NOT NULL REFERENCES custom_roles(id) ON DELETE CASCADE,
    permission VARCHAR(100) NOT NULL,
    granted BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(custom_role_id, permission)
);

CREATE INDEX idx_role_permissions_role ON role_permissions(custom_role_id);
CREATE INDEX idx_role_permissions_permission ON role_permissions(permission);

COMMENT ON TABLE role_permissions IS 'Granular permission mappings for custom roles';
COMMENT ON COLUMN role_permissions.permission IS 'Permission string like content.create, leads.view';

-- ============================================
-- SSO/SAML Configurations Table
-- ============================================
CREATE TABLE sso_configurations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    provider VARCHAR(50) NOT NULL,
    is_enabled BOOLEAN DEFAULT FALSE,
    is_enforced BOOLEAN DEFAULT FALSE,
    config JSONB NOT NULL DEFAULT '{}',
    metadata_url VARCHAR(500),
    entity_id VARCHAR(255),
    sso_url VARCHAR(500),
    slo_url VARCHAR(500),
    certificate TEXT,
    default_role_id UUID REFERENCES roles(id),
    auto_provision_users BOOLEAN DEFAULT TRUE,
    allowed_domains JSONB DEFAULT '[]',
    attribute_mapping JSONB DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(organization_id)
);

CREATE INDEX idx_sso_configurations_org ON sso_configurations(organization_id);
CREATE INDEX idx_sso_configurations_enabled ON sso_configurations(is_enabled) WHERE is_enabled = TRUE;

CREATE TRIGGER update_sso_configurations_updated_at
    BEFORE UPDATE ON sso_configurations
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE sso_configurations IS 'SSO/SAML/OIDC configuration per organization';
COMMENT ON COLUMN sso_configurations.provider IS 'Provider type: saml, oidc, google, azure, okta';
COMMENT ON COLUMN sso_configurations.is_enforced IS 'When true, password login is disabled';
COMMENT ON COLUMN sso_configurations.config IS 'Provider-specific encrypted configuration';
COMMENT ON COLUMN sso_configurations.allowed_domains IS 'Email domains allowed for SSO login';

-- ============================================
-- Security Settings Table
-- ============================================
CREATE TABLE security_settings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    mfa_required BOOLEAN DEFAULT FALSE,
    mfa_methods JSONB DEFAULT '["totp", "sms"]',
    password_min_length INTEGER DEFAULT 8,
    password_require_uppercase BOOLEAN DEFAULT TRUE,
    password_require_lowercase BOOLEAN DEFAULT TRUE,
    password_require_number BOOLEAN DEFAULT TRUE,
    password_require_special BOOLEAN DEFAULT FALSE,
    password_expiry_days INTEGER,
    session_timeout_minutes INTEGER DEFAULT 480,
    max_concurrent_sessions INTEGER DEFAULT 5,
    ip_whitelist_enabled BOOLEAN DEFAULT FALSE,
    ip_whitelist JSONB DEFAULT '[]',
    api_ip_whitelist_enabled BOOLEAN DEFAULT FALSE,
    api_ip_whitelist JSONB DEFAULT '[]',
    login_attempt_limit INTEGER DEFAULT 5,
    login_lockout_minutes INTEGER DEFAULT 30,
    require_email_verification BOOLEAN DEFAULT TRUE,
    allowed_auth_methods JSONB DEFAULT '["password", "sso", "magic_link"]',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(organization_id)
);

CREATE INDEX idx_security_settings_org ON security_settings(organization_id);

CREATE TRIGGER update_security_settings_updated_at
    BEFORE UPDATE ON security_settings
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE security_settings IS 'Organization security configuration settings';
COMMENT ON COLUMN security_settings.password_expiry_days IS 'Null means password never expires';
COMMENT ON COLUMN security_settings.ip_whitelist IS 'JSON array of allowed IP addresses/ranges';

-- ============================================
-- Comprehensive Audit Log Table
-- ============================================
CREATE TABLE enterprise_audit_log (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    user_email VARCHAR(255),
    action VARCHAR(100) NOT NULL,
    resource_type VARCHAR(50) NOT NULL,
    resource_id UUID,
    resource_name VARCHAR(255),
    changes JSONB,
    metadata JSONB DEFAULT '{}',
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    session_id VARCHAR(255),
    success BOOLEAN DEFAULT TRUE,
    failure_reason TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_enterprise_audit_log_org ON enterprise_audit_log(organization_id);
CREATE INDEX idx_enterprise_audit_log_user ON enterprise_audit_log(user_id);
CREATE INDEX idx_enterprise_audit_log_action ON enterprise_audit_log(organization_id, action);
CREATE INDEX idx_enterprise_audit_log_resource ON enterprise_audit_log(resource_type, resource_id);
CREATE INDEX idx_enterprise_audit_log_date ON enterprise_audit_log(organization_id, created_at DESC);
CREATE INDEX idx_enterprise_audit_log_success ON enterprise_audit_log(organization_id, success) WHERE success = FALSE;

COMMENT ON TABLE enterprise_audit_log IS 'Comprehensive audit trail for enterprise compliance';
COMMENT ON COLUMN enterprise_audit_log.changes IS 'JSON object with field changes: {field: {old: x, new: y}}';
COMMENT ON COLUMN enterprise_audit_log.user_email IS 'Preserved even if user is deleted';

-- ============================================
-- GDPR Data Subject Requests Table
-- ============================================
CREATE TABLE gdpr_requests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    request_type VARCHAR(30) NOT NULL,
    subject_email VARCHAR(255) NOT NULL,
    subject_name VARCHAR(255),
    status VARCHAR(30) DEFAULT 'pending',
    requested_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    due_date TIMESTAMP WITH TIME ZONE NOT NULL,
    completed_at TIMESTAMP WITH TIME ZONE,
    completed_by UUID REFERENCES users(id),
    result_file_url VARCHAR(500),
    notes TEXT,
    metadata JSONB DEFAULT '{}'
);

CREATE INDEX idx_gdpr_requests_org ON gdpr_requests(organization_id);
CREATE INDEX idx_gdpr_requests_status ON gdpr_requests(organization_id, status);
CREATE INDEX idx_gdpr_requests_email ON gdpr_requests(subject_email);
CREATE INDEX idx_gdpr_requests_due ON gdpr_requests(due_date) WHERE status = 'pending';

COMMENT ON TABLE gdpr_requests IS 'GDPR data subject request tracking';
COMMENT ON COLUMN gdpr_requests.request_type IS 'Type: export, delete, rectify, restrict';
COMMENT ON COLUMN gdpr_requests.status IS 'Status: pending, in_progress, completed, rejected';
COMMENT ON COLUMN gdpr_requests.due_date IS '30 days from request for GDPR compliance';

-- ============================================
-- Cookie Consent Tracking Table
-- ============================================
CREATE TABLE cookie_consents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID,
    visitor_id VARCHAR(100) NOT NULL,
    consent_given BOOLEAN NOT NULL,
    consent_level VARCHAR(30),
    categories_accepted JSONB DEFAULT '[]',
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    consent_method VARCHAR(30),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_cookie_consents_org ON cookie_consents(organization_id);
CREATE INDEX idx_cookie_consents_visitor ON cookie_consents(visitor_id);
CREATE INDEX idx_cookie_consents_date ON cookie_consents(created_at);

COMMENT ON TABLE cookie_consents IS 'Cookie consent tracking for GDPR/CCPA compliance';
COMMENT ON COLUMN cookie_consents.consent_level IS 'Level: essential, functional, analytics, marketing';
COMMENT ON COLUMN cookie_consents.consent_method IS 'Method: banner, settings, implied';

-- ============================================
-- Session Logs Table
-- ============================================
CREATE TABLE session_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    session_id VARCHAR(255) NOT NULL,
    started_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    ended_at TIMESTAMP WITH TIME ZONE,
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    device_type VARCHAR(30),
    browser VARCHAR(50),
    os VARCHAR(50),
    location JSONB,
    auth_method VARCHAR(30),
    is_current BOOLEAN DEFAULT TRUE,
    terminated_reason VARCHAR(50),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_session_logs_user ON session_logs(user_id);
CREATE INDEX idx_session_logs_org ON session_logs(organization_id);
CREATE INDEX idx_session_logs_session ON session_logs(session_id);
CREATE INDEX idx_session_logs_current ON session_logs(user_id, is_current) WHERE is_current = TRUE;
CREATE INDEX idx_session_logs_date ON session_logs(started_at DESC);

COMMENT ON TABLE session_logs IS 'User session tracking for security monitoring';
COMMENT ON COLUMN session_logs.auth_method IS 'Method: password, sso, magic_link';
COMMENT ON COLUMN session_logs.terminated_reason IS 'Reason: logout, timeout, forced, new_session';
COMMENT ON COLUMN session_logs.location IS 'JSON: {country, city, lat, lng}';

-- ============================================
-- Activity Comments Table (Collaboration)
-- ============================================
CREATE TABLE activity_comments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    resource_type VARCHAR(50) NOT NULL,
    resource_id UUID NOT NULL,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    content TEXT NOT NULL,
    parent_id UUID REFERENCES activity_comments(id),
    mentioned_users JSONB DEFAULT '[]',
    is_resolved BOOLEAN DEFAULT FALSE,
    resolved_by UUID REFERENCES users(id),
    resolved_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_activity_comments_resource ON activity_comments(resource_type, resource_id);
CREATE INDEX idx_activity_comments_user ON activity_comments(user_id);
CREATE INDEX idx_activity_comments_parent ON activity_comments(parent_id);
CREATE INDEX idx_activity_comments_unresolved ON activity_comments(resource_type, resource_id, is_resolved) WHERE is_resolved = FALSE;
CREATE INDEX idx_activity_comments_org ON activity_comments(organization_id);

CREATE TRIGGER update_activity_comments_updated_at
    BEFORE UPDATE ON activity_comments
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE activity_comments IS 'Threaded comments on any resource for team collaboration';
COMMENT ON COLUMN activity_comments.resource_type IS 'Type: article, lead, page, website, etc.';
COMMENT ON COLUMN activity_comments.mentioned_users IS 'JSON array of mentioned user IDs';

-- ============================================
-- Task Assignments Table
-- ============================================
CREATE TABLE task_assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    resource_type VARCHAR(50),
    resource_id UUID,
    assigned_to UUID NOT NULL REFERENCES users(id),
    assigned_by UUID NOT NULL REFERENCES users(id),
    due_date TIMESTAMP WITH TIME ZONE,
    priority VARCHAR(20) DEFAULT 'medium',
    status VARCHAR(30) DEFAULT 'pending',
    completed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_task_assignments_org ON task_assignments(organization_id);
CREATE INDEX idx_task_assignments_assignee ON task_assignments(assigned_to);
CREATE INDEX idx_task_assignments_status ON task_assignments(organization_id, status);
CREATE INDEX idx_task_assignments_resource ON task_assignments(resource_type, resource_id);
CREATE INDEX idx_task_assignments_due ON task_assignments(due_date) WHERE status != 'completed';
CREATE INDEX idx_task_assignments_priority ON task_assignments(organization_id, priority, status);

CREATE TRIGGER update_task_assignments_updated_at
    BEFORE UPDATE ON task_assignments
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE task_assignments IS 'Task assignments for team collaboration';
COMMENT ON COLUMN task_assignments.priority IS 'Priority: low, medium, high, urgent';
COMMENT ON COLUMN task_assignments.status IS 'Status: pending, in_progress, completed, cancelled';

-- ============================================
-- Audit Log Retention Settings Table
-- ============================================
CREATE TABLE audit_log_retention (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    retention_days INTEGER NOT NULL DEFAULT 730,
    last_cleanup_at TIMESTAMP WITH TIME ZONE,
    next_cleanup_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(organization_id)
);

CREATE INDEX idx_audit_log_retention_org ON audit_log_retention(organization_id);
CREATE INDEX idx_audit_log_retention_next_cleanup ON audit_log_retention(next_cleanup_at);

COMMENT ON TABLE audit_log_retention IS 'Audit log retention configuration per organization';
COMMENT ON COLUMN audit_log_retention.retention_days IS 'Number of days to retain logs (min 730 for compliance)';

-- ============================================
-- MFA Settings Table (User-Level)
-- ============================================
CREATE TABLE user_mfa_settings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    mfa_enabled BOOLEAN DEFAULT FALSE,
    mfa_method VARCHAR(30),
    totp_secret TEXT,
    backup_codes JSONB DEFAULT '[]',
    phone_number VARCHAR(20),
    last_verified_at TIMESTAMP WITH TIME ZONE,
    recovery_email VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(user_id)
);

CREATE INDEX idx_user_mfa_settings_user ON user_mfa_settings(user_id);
CREATE INDEX idx_user_mfa_settings_enabled ON user_mfa_settings(mfa_enabled) WHERE mfa_enabled = TRUE;

CREATE TRIGGER update_user_mfa_settings_updated_at
    BEFORE UPDATE ON user_mfa_settings
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE user_mfa_settings IS 'User MFA configuration and secrets';
COMMENT ON COLUMN user_mfa_settings.totp_secret IS 'Encrypted TOTP secret for authenticator apps';
COMMENT ON COLUMN user_mfa_settings.backup_codes IS 'Encrypted backup codes array';

-- ============================================
-- Add custom_role_id to organization_members
-- ============================================
ALTER TABLE organization_members ADD COLUMN IF NOT EXISTS custom_role_id UUID REFERENCES custom_roles(id);
CREATE INDEX IF NOT EXISTS idx_org_members_custom_role ON organization_members(custom_role_id);

-- ============================================
-- Add MFA fields to users table
-- ============================================
ALTER TABLE users ADD COLUMN IF NOT EXISTS mfa_enabled BOOLEAN DEFAULT FALSE;
ALTER TABLE users ADD COLUMN IF NOT EXISTS mfa_verified_at TIMESTAMP WITH TIME ZONE;

-- ============================================
-- Permission Categories Reference Table
-- ============================================
CREATE TABLE permission_categories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    category VARCHAR(50) NOT NULL UNIQUE,
    display_name VARCHAR(100) NOT NULL,
    description TEXT,
    sort_order INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE TABLE permissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    category_id UUID NOT NULL REFERENCES permission_categories(id) ON DELETE CASCADE,
    code VARCHAR(100) NOT NULL UNIQUE,
    display_name VARCHAR(100) NOT NULL,
    description TEXT,
    is_sensitive BOOLEAN DEFAULT FALSE,
    sort_order INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_permissions_category ON permissions(category_id);
CREATE INDEX idx_permissions_code ON permissions(code);

-- ============================================
-- Insert Permission Categories
-- ============================================
INSERT INTO permission_categories (category, display_name, description, sort_order) VALUES
    ('content', 'Content', 'Content creation and management permissions', 1),
    ('leads', 'Leads', 'Lead management permissions', 2),
    ('seo', 'SEO', 'SEO and keyword management permissions', 3),
    ('websites', 'Websites', 'Website management permissions', 4),
    ('reports', 'Reports', 'Reporting and analytics permissions', 5),
    ('settings', 'Settings', 'Organization settings permissions', 6),
    ('team', 'Team', 'Team management permissions', 7),
    ('billing', 'Billing', 'Billing and subscription permissions', 8),
    ('integrations', 'Integrations', 'Integration management permissions', 9),
    ('compliance', 'Compliance', 'Compliance and audit permissions', 10);

-- ============================================
-- Insert Permissions
-- ============================================
INSERT INTO permissions (category_id, code, display_name, description, is_sensitive, sort_order)
SELECT
    pc.id,
    p.code,
    p.display_name,
    p.description,
    p.is_sensitive,
    p.sort_order
FROM permission_categories pc
CROSS JOIN (VALUES
    -- Content permissions
    ('content', 'content.view', 'View content', 'View articles and content', FALSE, 1),
    ('content', 'content.create', 'Create content', 'Create new articles and content', FALSE, 2),
    ('content', 'content.edit', 'Edit content', 'Edit existing content', FALSE, 3),
    ('content', 'content.delete', 'Delete content', 'Delete content', FALSE, 4),
    ('content', 'content.publish', 'Publish content', 'Publish content to websites', FALSE, 5),
    ('content', 'content.approve', 'Approve content', 'Approve content for publishing', FALSE, 6),
    -- Leads permissions
    ('leads', 'leads.view', 'View leads', 'View lead information', FALSE, 1),
    ('leads', 'leads.create', 'Create leads', 'Manually add leads', FALSE, 2),
    ('leads', 'leads.edit', 'Edit leads', 'Edit lead information', FALSE, 3),
    ('leads', 'leads.delete', 'Delete leads', 'Delete leads', FALSE, 4),
    ('leads', 'leads.export', 'Export leads', 'Export lead data', TRUE, 5),
    -- SEO permissions
    ('seo', 'seo.view', 'View SEO data', 'View SEO metrics and keywords', FALSE, 1),
    ('seo', 'seo.manage', 'Manage SEO', 'Manage keywords and SEO settings', FALSE, 2),
    -- Websites permissions
    ('websites', 'websites.view', 'View websites', 'View website details', FALSE, 1),
    ('websites', 'websites.create', 'Create websites', 'Create new websites', FALSE, 2),
    ('websites', 'websites.edit', 'Edit websites', 'Edit website settings and content', FALSE, 3),
    ('websites', 'websites.delete', 'Delete websites', 'Delete websites', FALSE, 4),
    ('websites', 'websites.publish', 'Publish websites', 'Publish website changes', FALSE, 5),
    -- Reports permissions
    ('reports', 'reports.view', 'View reports', 'View analytics and reports', FALSE, 1),
    ('reports', 'reports.export', 'Export reports', 'Export report data', FALSE, 2),
    -- Settings permissions
    ('settings', 'settings.view', 'View settings', 'View organization settings', FALSE, 1),
    ('settings', 'settings.edit', 'Edit settings', 'Modify organization settings', TRUE, 2),
    -- Team permissions
    ('team', 'team.view', 'View team', 'View team members', FALSE, 1),
    ('team', 'team.invite', 'Invite members', 'Invite new team members', FALSE, 2),
    ('team', 'team.manage', 'Manage team', 'Manage team roles and permissions', TRUE, 3),
    ('team', 'team.remove', 'Remove members', 'Remove team members', TRUE, 4),
    -- Billing permissions
    ('billing', 'billing.view', 'View billing', 'View billing information', FALSE, 1),
    ('billing', 'billing.manage', 'Manage billing', 'Manage subscription and payments', TRUE, 2),
    -- Integrations permissions
    ('integrations', 'integrations.view', 'View integrations', 'View connected integrations', FALSE, 1),
    ('integrations', 'integrations.manage', 'Manage integrations', 'Connect and configure integrations', FALSE, 2),
    -- Compliance permissions
    ('compliance', 'compliance.view', 'View compliance', 'View audit logs and compliance data', TRUE, 1),
    ('compliance', 'compliance.manage', 'Manage compliance', 'Manage GDPR requests and settings', TRUE, 2),
    ('compliance', 'compliance.export', 'Export audit data', 'Export audit logs', TRUE, 3)
) AS p(category, code, display_name, description, is_sensitive, sort_order)
WHERE pc.category = p.category;

COMMENT ON TABLE permission_categories IS 'Permission category definitions for role management UI';
COMMENT ON TABLE permissions IS 'Available permissions for custom role assignment';
