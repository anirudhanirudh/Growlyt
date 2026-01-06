-- V31: Test Users with Different Roles
-- Creates test users for role-based access testing
-- Author: Growlyt System
-- Date: 2026-01-03

-- Demo Organization: 11111111-1111-1111-1111-111111111111
-- Password for all test users: Test@123
-- BCrypt hash for "Test@123": $2a$10$rDkPvvAFV6GgJjXpYWYqyOFXHvZPR.V8FxBUBxHHGDQ5RQZC/WIHa

-- ============================================
-- Create Test Users
-- ============================================

-- Admin User
INSERT INTO users (id, email, password_hash, first_name, last_name, status, email_verified_at)
VALUES ('33333333-3333-3333-3333-333333333333', 'admin@demo.growlyt.com', '$2a$10$rDkPvvAFV6GgJjXpYWYqyOFXHvZPR.V8FxBUBxHHGDQ5RQZC/WIHa', 'Admin', 'User', 'ACTIVE', NOW())
ON CONFLICT (id) DO NOTHING;

-- Editor User
INSERT INTO users (id, email, password_hash, first_name, last_name, status, email_verified_at)
VALUES ('44444444-4444-4444-4444-444444444444', 'editor@demo.growlyt.com', '$2a$10$rDkPvvAFV6GgJjXpYWYqyOFXHvZPR.V8FxBUBxHHGDQ5RQZC/WIHa', 'Editor', 'User', 'ACTIVE', NOW())
ON CONFLICT (id) DO NOTHING;

-- Viewer User
INSERT INTO users (id, email, password_hash, first_name, last_name, status, email_verified_at)
VALUES ('55555555-5555-5555-5555-555555555555', 'viewer@demo.growlyt.com', '$2a$10$rDkPvvAFV6GgJjXpYWYqyOFXHvZPR.V8FxBUBxHHGDQ5RQZC/WIHa', 'Viewer', 'User', 'ACTIVE', NOW())
ON CONFLICT (id) DO NOTHING;

-- Marketing Manager (Custom Role)
INSERT INTO users (id, email, password_hash, first_name, last_name, status, email_verified_at)
VALUES ('66666666-6666-6666-6666-666666666666', 'marketing@demo.growlyt.com', '$2a$10$rDkPvvAFV6GgJjXpYWYqyOFXHvZPR.V8FxBUBxHHGDQ5RQZC/WIHa', 'Marketing', 'Manager', 'ACTIVE', NOW())
ON CONFLICT (id) DO NOTHING;

-- SEO Specialist (Custom Role)
INSERT INTO users (id, email, password_hash, first_name, last_name, status, email_verified_at)
VALUES ('77777777-7777-7777-7777-777777777777', 'seo@demo.growlyt.com', '$2a$10$rDkPvvAFV6GgJjXpYWYqyOFXHvZPR.V8FxBUBxHHGDQ5RQZC/WIHa', 'SEO', 'Specialist', 'ACTIVE', NOW())
ON CONFLICT (id) DO NOTHING;

-- ============================================
-- Add Users to Demo Organization with Roles
-- ============================================

-- Admin User -> ADMIN role
INSERT INTO organization_members (organization_id, user_id, role_id, is_primary, accepted_at)
SELECT '11111111-1111-1111-1111-111111111111', '33333333-3333-3333-3333-333333333333', r.id, false, NOW()
FROM roles r WHERE r.name = 'ADMIN'
ON CONFLICT (organization_id, user_id) DO NOTHING;

-- Editor User -> EDITOR role
INSERT INTO organization_members (organization_id, user_id, role_id, is_primary, accepted_at)
SELECT '11111111-1111-1111-1111-111111111111', '44444444-4444-4444-4444-444444444444', r.id, false, NOW()
FROM roles r WHERE r.name = 'EDITOR'
ON CONFLICT (organization_id, user_id) DO NOTHING;

-- Viewer User -> VIEWER role
INSERT INTO organization_members (organization_id, user_id, role_id, is_primary, accepted_at)
SELECT '11111111-1111-1111-1111-111111111111', '55555555-5555-5555-5555-555555555555', r.id, false, NOW()
FROM roles r WHERE r.name = 'VIEWER'
ON CONFLICT (organization_id, user_id) DO NOTHING;

-- Marketing Manager -> EDITOR role + Custom Role
INSERT INTO organization_members (organization_id, user_id, role_id, custom_role_id, is_primary, accepted_at)
SELECT '11111111-1111-1111-1111-111111111111', '66666666-6666-6666-6666-666666666666', r.id, 'c0000001-0000-0000-0000-000000000001'::uuid, false, NOW()
FROM roles r WHERE r.name = 'EDITOR'
ON CONFLICT (organization_id, user_id) DO NOTHING;

-- SEO Specialist -> EDITOR role + Custom Role
INSERT INTO organization_members (organization_id, user_id, role_id, custom_role_id, is_primary, accepted_at)
SELECT '11111111-1111-1111-1111-111111111111', '77777777-7777-7777-7777-777777777777', r.id, 'c0000001-0000-0000-0000-000000000002'::uuid, false, NOW()
FROM roles r WHERE r.name = 'EDITOR'
ON CONFLICT (organization_id, user_id) DO NOTHING;

-- ============================================
-- Update Demo User password to Test@123 for consistency
-- ============================================
UPDATE users
SET password_hash = '$2a$10$rDkPvvAFV6GgJjXpYWYqyOFXHvZPR.V8FxBUBxHHGDQ5RQZC/WIHa'
WHERE id = '22222222-2222-2222-2222-222222222222';
