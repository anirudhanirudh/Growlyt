-- V27: Agency seed data for testing
-- Creates agency records for the demo organization
-- Author: Growlyt System
-- Date: 2026-01-03

-- Demo Organization IDs (from V20__reporting_seed_data.sql)
-- org_id: 11111111-1111-1111-1111-111111111111
-- user_id: 22222222-2222-2222-2222-222222222222

-- ============================================
-- Create Agency for Demo Organization
-- ============================================

INSERT INTO agencies (
    id,
    organization_id,
    agency_name,
    agency_slug,
    max_clients,
    current_clients,
    wholesale_discount,
    is_verified,
    verification_date,
    settings
) VALUES (
    'a0000001-0000-0000-0000-000000000100',
    '11111111-1111-1111-1111-111111111111',
    'Demo Agency',
    'demo-agency',
    25,
    3,
    0.40,
    TRUE,
    NOW() - INTERVAL '30 days',
    '{"features": ["white-label", "bulk-operations", "client-impersonation"]}'
) ON CONFLICT (organization_id) DO NOTHING;

-- ============================================
-- Create White-Label Settings for Demo Agency
-- ============================================

INSERT INTO white_label_settings (
    id,
    agency_id,
    brand_name,
    logo_url,
    primary_color,
    secondary_color,
    accent_color,
    font_family,
    custom_domain,
    custom_domain_verified,
    support_email,
    hide_powered_by
) VALUES (
    'b0000001-0000-0000-0000-000000000100',
    'a0000001-0000-0000-0000-000000000100',
    'Demo Agency Brand',
    'https://demo-agency.growlyt.com/logo.png',
    '#3b82f6',
    '#10b981',
    '#f59e0b',
    'Inter',
    'app.demo-agency.com',
    FALSE,
    'support@demo-agency.com',
    FALSE
) ON CONFLICT DO NOTHING;

-- ============================================
-- Create Sample Agency Clients (Optional)
-- Creates additional test organizations as clients
-- ============================================

-- First, create client organizations
INSERT INTO organizations (id, name, slug, subscription_tier, subscription_status)
VALUES
    ('c1000001-0000-0000-0000-000000000001', 'Agency Client Alpha', 'agency-client-alpha', 'STARTER', 'ACTIVE'),
    ('c1000001-0000-0000-0000-000000000002', 'Agency Client Beta', 'agency-client-beta', 'GROWTH', 'ACTIVE'),
    ('c1000001-0000-0000-0000-000000000003', 'Agency Client Gamma', 'agency-client-gamma', 'SCALE', 'ACTIVE')
ON CONFLICT (id) DO NOTHING;

-- Create agency client relationships
INSERT INTO agency_clients (
    id,
    agency_id,
    client_organization_id,
    client_name,
    client_slug,
    status,
    plan_tier,
    seats_allocated,
    monthly_fee,
    notes,
    tags
) VALUES
    ('ac000001-0000-0000-0000-000000000001', 'a0000001-0000-0000-0000-000000000100', 'c1000001-0000-0000-0000-000000000001', 'Client Alpha', 'client-alpha', 'active', 'starter', 2, 299.00, 'First agency client', '["retail", "priority"]'),
    ('ac000001-0000-0000-0000-000000000002', 'a0000001-0000-0000-0000-000000000100', 'c1000001-0000-0000-0000-000000000002', 'Client Beta', 'client-beta', 'active', 'professional', 5, 499.00, 'Professional tier client', '["saas", "growth"]'),
    ('ac000001-0000-0000-0000-000000000003', 'a0000001-0000-0000-0000-000000000100', 'c1000001-0000-0000-0000-000000000003', 'Client Gamma', 'client-gamma', 'paused', 'enterprise', 10, 999.00, 'Enterprise client - on hold', '["enterprise", "healthcare"]')
ON CONFLICT DO NOTHING;

-- ============================================
-- Create Sample Agency Billing Records
-- ============================================

INSERT INTO agency_billing (
    id,
    agency_id,
    billing_month,
    wholesale_amount,
    retail_amount,
    margin_amount,
    client_breakdown,
    stripe_invoice_id,
    status
) VALUES
    ('ab000001-0000-0000-0000-000000000001', 'a0000001-0000-0000-0000-000000000100', DATE_TRUNC('month', CURRENT_DATE - INTERVAL '1 month')::date, 1078.20, 1797.00, 718.80, '{"clients": [{"clientId": "ac000001-0000-0000-0000-000000000001", "clientName": "Client Alpha", "plan": "starter", "wholesalePrice": 180.00, "retailPrice": 299.00, "margin": 119.00}, {"clientId": "ac000001-0000-0000-0000-000000000002", "clientName": "Client Beta", "plan": "professional", "wholesalePrice": 300.00, "retailPrice": 499.00, "margin": 199.00}, {"clientId": "ac000001-0000-0000-0000-000000000003", "clientName": "Client Gamma", "plan": "enterprise", "wholesalePrice": 598.20, "retailPrice": 999.00, "margin": 400.80}], "total_clients": 3}', 'inv_demo_001', 'paid'),
    ('ab000001-0000-0000-0000-000000000002', 'a0000001-0000-0000-0000-000000000100', DATE_TRUNC('month', CURRENT_DATE)::date, 1078.20, 1797.00, 718.80, '{"clients": [{"clientId": "ac000001-0000-0000-0000-000000000001", "clientName": "Client Alpha", "plan": "starter", "wholesalePrice": 180.00, "retailPrice": 299.00, "margin": 119.00}, {"clientId": "ac000001-0000-0000-0000-000000000002", "clientName": "Client Beta", "plan": "professional", "wholesalePrice": 300.00, "retailPrice": 499.00, "margin": 199.00}, {"clientId": "ac000001-0000-0000-0000-000000000003", "clientName": "Client Gamma", "plan": "enterprise", "wholesalePrice": 598.20, "retailPrice": 999.00, "margin": 400.80}], "total_clients": 3}', NULL, 'pending')
ON CONFLICT DO NOTHING;
