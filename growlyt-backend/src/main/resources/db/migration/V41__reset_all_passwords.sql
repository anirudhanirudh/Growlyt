-- V41: Reset all user passwords to "password" for development/testing
-- Password: password
-- BCrypt hash for "password": $2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG
-- Author: Growlyt System
-- Date: 2026-01-19

-- Reset all user passwords to "password"
UPDATE users
SET password_hash = '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG';

-- Also ensure all users are active and email verified for testing
UPDATE users
SET status = 'ACTIVE',
    email_verified_at = COALESCE(email_verified_at, NOW())
WHERE status != 'ACTIVE' OR email_verified_at IS NULL;
