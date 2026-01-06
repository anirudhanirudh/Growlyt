-- V30: Enterprise seed data for testing
-- Creates enterprise-related records for the demo organization
-- Author: Growlyt System
-- Date: 2026-01-03

-- Demo Organization IDs (from V20__reporting_seed_data.sql)
-- org_id: 11111111-1111-1111-1111-111111111111
-- user_id: 22222222-2222-2222-2222-222222222222

-- ============================================
-- Create Custom Roles for Demo Organization
-- ============================================

-- First, create custom roles (without permissions column)
INSERT INTO custom_roles (id, organization_id, name, description, base_role, is_active, created_by)
VALUES
    ('c0000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'Marketing Manager', 'Full access to marketing tools and content', 'EDITOR', TRUE, '22222222-2222-2222-2222-222222222222'),
    ('c0000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'SEO Specialist', 'Access to SEO tools and analytics', 'EDITOR', TRUE, '22222222-2222-2222-2222-222222222222'),
    ('c0000001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', 'Content Writer', 'Create and edit content only', 'EDITOR', TRUE, '22222222-2222-2222-2222-222222222222'),
    ('c0000001-0000-0000-0000-000000000004', '11111111-1111-1111-1111-111111111111', 'Analytics Viewer', 'View-only access to analytics and reports', 'VIEWER', TRUE, '22222222-2222-2222-2222-222222222222')
ON CONFLICT (organization_id, name) DO NOTHING;

-- Add permissions for Marketing Manager
INSERT INTO role_permissions (custom_role_id, permission, granted)
SELECT 'c0000001-0000-0000-0000-000000000001', permission, TRUE
FROM unnest(ARRAY[
    'content.create', 'content.edit', 'content.delete', 'content.publish',
    'seo.view', 'seo.edit',
    'leads.view', 'leads.edit',
    'reports.view',
    'websites.view'
]) AS permission
ON CONFLICT (custom_role_id, permission) DO NOTHING;

-- Add permissions for SEO Specialist
INSERT INTO role_permissions (custom_role_id, permission, granted)
SELECT 'c0000001-0000-0000-0000-000000000002', permission, TRUE
FROM unnest(ARRAY[
    'seo.view', 'seo.edit', 'seo.audit',
    'content.view', 'content.edit',
    'reports.view',
    'websites.view'
]) AS permission
ON CONFLICT (custom_role_id, permission) DO NOTHING;

-- Add permissions for Content Writer
INSERT INTO role_permissions (custom_role_id, permission, granted)
SELECT 'c0000001-0000-0000-0000-000000000003', permission, TRUE
FROM unnest(ARRAY[
    'content.create', 'content.edit', 'content.view'
]) AS permission
ON CONFLICT (custom_role_id, permission) DO NOTHING;

-- Add permissions for Analytics Viewer
INSERT INTO role_permissions (custom_role_id, permission, granted)
SELECT 'c0000001-0000-0000-0000-000000000004', permission, TRUE
FROM unnest(ARRAY[
    'reports.view',
    'content.view',
    'seo.view'
]) AS permission
ON CONFLICT (custom_role_id, permission) DO NOTHING;

-- ============================================
-- Create Security Settings for Demo Organization
-- ============================================

INSERT INTO security_settings (
    id,
    organization_id,
    mfa_required,
    mfa_methods,
    password_min_length,
    password_require_uppercase,
    password_require_lowercase,
    password_require_number,
    password_require_special,
    password_expiry_days,
    session_timeout_minutes,
    max_concurrent_sessions,
    ip_whitelist_enabled,
    ip_whitelist,
    login_attempt_limit,
    login_lockout_minutes
) VALUES (
    'aa000001-0000-0000-0000-000000000001',
    '11111111-1111-1111-1111-111111111111',
    FALSE,
    '["totp", "sms"]',
    8,
    TRUE,
    TRUE,
    TRUE,
    FALSE,
    90,
    480,
    5,
    FALSE,
    '[]',
    5,
    30
) ON CONFLICT (organization_id) DO NOTHING;

-- ============================================
-- Create Sample SSO Configuration (disabled)
-- ============================================

INSERT INTO sso_configurations (
    id,
    organization_id,
    provider,
    is_enabled,
    is_enforced,
    config,
    entity_id,
    sso_url,
    certificate,
    attribute_mapping,
    auto_provision_users,
    allowed_domains
) VALUES (
    'bb000001-0000-0000-0000-000000000001',
    '11111111-1111-1111-1111-111111111111',
    'saml',
    FALSE,
    FALSE,
    '{}',
    'https://growlyt.com/saml/metadata',
    NULL,
    NULL,
    '{"email": "email", "firstName": "givenName", "lastName": "surname"}',
    TRUE,
    '["demo-org.com"]'
) ON CONFLICT (organization_id) DO NOTHING;

-- ============================================
-- Create Sample Enterprise Audit Log Entries
-- ============================================

INSERT INTO enterprise_audit_log (
    id,
    organization_id,
    user_id,
    user_email,
    action,
    resource_type,
    resource_id,
    resource_name,
    changes,
    metadata,
    ip_address,
    user_agent,
    success,
    created_at
) VALUES
    ('ae000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', 'demo@growlyt.com', 'login', 'user', '22222222-2222-2222-2222-222222222222', 'Demo User', NULL, '{"method": "password"}', '192.168.1.100', 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7)', TRUE, NOW() - INTERVAL '2 hours'),
    ('ae000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', 'demo@growlyt.com', 'create', 'content', 'c0000001-0000-0000-0000-000000000001', 'Getting Started with SEO', '{"title": {"old": null, "new": "Getting Started with SEO"}}', '{"contentType": "blog_post"}', '192.168.1.100', 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7)', TRUE, NOW() - INTERVAL '1 hour'),
    ('ae000001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', 'demo@growlyt.com', 'update', 'organization', '11111111-1111-1111-1111-111111111111', 'Demo Organization', '{"name": {"old": "Demo Org", "new": "Demo Organization"}}', '{}', '192.168.1.100', 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7)', TRUE, NOW() - INTERVAL '30 minutes'),
    ('ae000001-0000-0000-0000-000000000004', '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', 'demo@growlyt.com', 'invite', 'team_member', 'de000001-0000-0000-0000-000000000001', 'john@example.com', NULL, '{"email": "john@example.com", "role": "EDITOR"}', '192.168.1.100', 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7)', TRUE, NOW() - INTERVAL '15 minutes'),
    ('ae000001-0000-0000-0000-000000000005', '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', 'demo@growlyt.com', 'export', 'report', 'ef000001-0000-0000-0000-000000000001', 'Analytics Report', NULL, '{"format": "pdf", "dateRange": "last_30_days"}', '192.168.1.100', 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7)', TRUE, NOW() - INTERVAL '5 minutes')
ON CONFLICT DO NOTHING;

-- ============================================
-- Create Sample GDPR Requests
-- ============================================

INSERT INTO gdpr_requests (
    id,
    organization_id,
    request_type,
    subject_email,
    subject_name,
    status,
    requested_at,
    due_date,
    completed_at,
    completed_by,
    notes
) VALUES
    ('d0f00001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'export', 'customer1@example.com', 'John Customer', 'completed', NOW() - INTERVAL '10 days', NOW() - INTERVAL '3 days', NOW() - INTERVAL '5 days', '22222222-2222-2222-2222-222222222222', 'Data export provided via secure download link'),
    ('d0f00001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'delete', 'customer2@example.com', 'Jane Customer', 'in_progress', NOW() - INTERVAL '3 days', NOW() + INTERVAL '27 days', NULL, NULL, 'Deletion request in review'),
    ('d0f00001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', 'rectify', 'customer3@example.com', 'Bob Customer', 'pending', NOW() - INTERVAL '1 day', NOW() + INTERVAL '29 days', NULL, NULL, 'Customer requested email address update')
ON CONFLICT DO NOTHING;

-- ============================================
-- Create Sample Session Logs
-- ============================================

INSERT INTO session_logs (
    id,
    user_id,
    organization_id,
    session_id,
    started_at,
    ended_at,
    ip_address,
    user_agent,
    device_type,
    browser,
    os,
    auth_method,
    is_current
) VALUES
    ('be000001-0000-0000-0000-000000000001', '22222222-2222-2222-2222-222222222222', '11111111-1111-1111-1111-111111111111', 'sess_current_001', NOW() - INTERVAL '2 hours', NULL, '192.168.1.100', 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36', 'desktop', 'Chrome', 'macOS', 'password', TRUE),
    ('be000001-0000-0000-0000-000000000002', '22222222-2222-2222-2222-222222222222', '11111111-1111-1111-1111-111111111111', 'sess_old_001', NOW() - INTERVAL '2 days', NOW() - INTERVAL '1 day', '192.168.1.50', 'Mozilla/5.0 (iPhone; CPU iPhone OS 17_0)', 'mobile', 'Safari', 'iOS', 'password', FALSE),
    ('be000001-0000-0000-0000-000000000003', '22222222-2222-2222-2222-222222222222', '11111111-1111-1111-1111-111111111111', 'sess_old_002', NOW() - INTERVAL '5 days', NOW() - INTERVAL '4 days', '10.0.0.25', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64)', 'desktop', 'Edge', 'Windows', 'magic_link', FALSE)
ON CONFLICT DO NOTHING;
