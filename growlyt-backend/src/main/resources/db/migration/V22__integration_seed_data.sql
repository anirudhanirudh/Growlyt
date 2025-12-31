-- ============================================
-- V22: Integration Hub Module Seed Data
-- Demo data for UI visualization and testing
-- ============================================

-- Demo Organization and User UUIDs
-- org_id: 11111111-1111-1111-1111-111111111111
-- user_id: 22222222-2222-2222-2222-222222222222

-- ============================================
-- Connected Integrations (2 integrations with different statuses)
-- ============================================
INSERT INTO integrations (id, organization_id, integration_type, provider, name, credentials, config, sync_config, status, last_sync_at, last_sync_status, connected_by)
VALUES
-- Active HubSpot integration
('b3000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'crm', 'hubspot', 'HubSpot CRM',
 '{"access_token": "***encrypted***", "refresh_token": "***encrypted***", "expires_at": "2025-03-01T00:00:00Z"}',
 '{"sync_contacts": true, "sync_deals": true, "sync_companies": true}',
 '{"direction": "bidirectional", "frequency": "hourly", "entities": ["contacts", "deals"]}',
 'active', CURRENT_TIMESTAMP - INTERVAL '2 hours', 'completed', '22222222-2222-2222-2222-222222222222'),
-- Needs reconnect - Salesforce
('b3000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'crm', 'salesforce', 'Salesforce',
 '{"access_token": "***expired***", "refresh_token": "***invalid***"}',
 '{"sync_leads": true, "sync_opportunities": true}',
 '{"direction": "inbound", "frequency": "daily", "entities": ["leads"]}',
 'error', CURRENT_TIMESTAMP - INTERVAL '3 days', 'failed', '22222222-2222-2222-2222-222222222222');

-- Update the Salesforce integration error
UPDATE integrations SET last_sync_error = 'OAuth token expired. Please reconnect.' WHERE id = 'b3000001-0000-0000-0000-000000000002';

-- ============================================
-- Integration Sync Logs
-- ============================================
INSERT INTO integration_sync_logs (id, integration_id, sync_type, direction, status, started_at, completed_at, records_processed, records_created, records_updated, records_failed)
VALUES
-- HubSpot sync logs
('b4000001-0000-0000-0000-000000000001', 'b3000001-0000-0000-0000-000000000001', 'incremental', 'inbound', 'completed', CURRENT_TIMESTAMP - INTERVAL '2 hours', CURRENT_TIMESTAMP - INTERVAL '2 hours' + INTERVAL '45 seconds', 125, 12, 113, 0),
('b4000001-0000-0000-0000-000000000002', 'b3000001-0000-0000-0000-000000000001', 'incremental', 'inbound', 'completed', CURRENT_TIMESTAMP - INTERVAL '3 hours', CURRENT_TIMESTAMP - INTERVAL '3 hours' + INTERVAL '38 seconds', 98, 5, 93, 0),
('b4000001-0000-0000-0000-000000000003', 'b3000001-0000-0000-0000-000000000001', 'full', 'bidirectional', 'completed', CURRENT_TIMESTAMP - INTERVAL '1 day', CURRENT_TIMESTAMP - INTERVAL '1 day' + INTERVAL '5 minutes', 2450, 0, 2420, 30),
-- Salesforce failed sync
('b4000001-0000-0000-0000-000000000004', 'b3000001-0000-0000-0000-000000000002', 'incremental', 'inbound', 'failed', CURRENT_TIMESTAMP - INTERVAL '3 days', CURRENT_TIMESTAMP - INTERVAL '3 days' + INTERVAL '5 seconds', 0, 0, 0, 0);

-- Update the failed sync with error details
UPDATE integration_sync_logs SET error_details = '[{"code": "AUTH_EXPIRED", "message": "OAuth token has expired"}]' WHERE id = 'b4000001-0000-0000-0000-000000000004';

-- ============================================
-- API Keys (3 keys with different statuses)
-- ============================================
INSERT INTO api_keys (id, organization_id, name, key_prefix, key_hash, scopes, rate_limit, last_used_at, usage_count, expires_at, is_active, created_by)
VALUES
-- Active production key
('a3000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'Production API Key', 'gly_live_', '$2a$10$dummyhashforproductionkey123456789', '["read", "write"]', 5000, CURRENT_TIMESTAMP - INTERVAL '5 minutes', 15420, NULL, true, '22222222-2222-2222-2222-222222222222'),
-- Key expiring soon
('a3000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'Test API Key', 'gly_test_', '$2a$10$dummyhashfortestkey123456789abcd', '["read"]', 1000, CURRENT_TIMESTAMP - INTERVAL '2 days', 245, CURRENT_TIMESTAMP + INTERVAL '7 days', true, '22222222-2222-2222-2222-222222222222'),
-- Expired key
('a3000001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', 'Legacy Integration Key', 'gly_live_', '$2a$10$dummyhashforlegacykey123456789ef', '["read", "write", "admin"]', 2000, CURRENT_TIMESTAMP - INTERVAL '30 days', 8750, CURRENT_TIMESTAMP - INTERVAL '7 days', false, '22222222-2222-2222-2222-222222222222');

-- ============================================
-- API Usage Records
-- ============================================
INSERT INTO api_usage (id, api_key_id, endpoint, method, status_code, response_time_ms, request_size, response_size, ip_address, created_at)
VALUES
('a4000001-0000-0000-0000-000000000001', 'a3000001-0000-0000-0000-000000000001', '/api/v1/leads', 'GET', 200, 125, 0, 4500, '192.168.1.100', CURRENT_TIMESTAMP - INTERVAL '5 minutes'),
('a4000001-0000-0000-0000-000000000002', 'a3000001-0000-0000-0000-000000000001', '/api/v1/leads', 'POST', 201, 245, 1200, 850, '192.168.1.100', CURRENT_TIMESTAMP - INTERVAL '10 minutes'),
('a4000001-0000-0000-0000-000000000003', 'a3000001-0000-0000-0000-000000000001', '/api/v1/content', 'GET', 200, 98, 0, 12500, '192.168.1.100', CURRENT_TIMESTAMP - INTERVAL '15 minutes'),
('a4000001-0000-0000-0000-000000000004', 'a3000001-0000-0000-0000-000000000001', '/api/v1/analytics', 'GET', 200, 350, 0, 8900, '10.0.0.50', CURRENT_TIMESTAMP - INTERVAL '30 minutes'),
('a4000001-0000-0000-0000-000000000005', 'a3000001-0000-0000-0000-000000000002', '/api/v1/leads', 'GET', 200, 112, 0, 3200, '172.16.0.25', CURRENT_TIMESTAMP - INTERVAL '2 days');

-- ============================================
-- Webhooks (3 webhooks with different event types)
-- ============================================
INSERT INTO webhooks (id, organization_id, name, url, secret, events, headers, is_active, retry_count, consecutive_failures, last_triggered_at, last_success_at, created_by)
VALUES
-- Active lead webhook
('b6000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'Lead Notifications', 'https://hooks.zapier.com/hooks/catch/12345/abcdef', 'whsec_demo_secret_key_1234567890', '["lead.created", "lead.updated", "lead.qualified"]', '{"X-Custom-Header": "growlyt-webhook"}', true, 3, 0, CURRENT_TIMESTAMP - INTERVAL '1 hour', CURRENT_TIMESTAMP - INTERVAL '1 hour', '22222222-2222-2222-2222-222222222222'),
-- Active content webhook
('b6000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'Content Published', 'https://api.slack.com/webhook/T123/B456', 'whsec_slack_webhook_secret_abc', '["content.published", "content.updated"]', '{}', true, 3, 0, CURRENT_TIMESTAMP - INTERVAL '3 hours', CURRENT_TIMESTAMP - INTERVAL '3 hours', '22222222-2222-2222-2222-222222222222'),
-- Inactive webhook with failures
('b6000001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', 'Analytics Sync', 'https://broken-endpoint.example.com/webhook', 'whsec_broken_endpoint_secret', '["analytics.daily"]', '{}', false, 3, 5, CURRENT_TIMESTAMP - INTERVAL '5 days', NULL, '22222222-2222-2222-2222-222222222222');

-- ============================================
-- Webhook Delivery Logs
-- ============================================
INSERT INTO webhook_deliveries (id, webhook_id, event_type, event_id, payload, attempt_number, status, response_status_code, response_time_ms, delivered_at, created_at)
VALUES
-- Successful deliveries for lead webhook
('b5000001-0000-0000-0000-000000000001', 'b6000001-0000-0000-0000-000000000001', 'lead.created', 'evt_lead_001', '{"lead_id": "lead-123", "email": "john@example.com", "source": "website"}', 1, 'success', 200, 245, CURRENT_TIMESTAMP - INTERVAL '1 hour', CURRENT_TIMESTAMP - INTERVAL '1 hour'),
('b5000001-0000-0000-0000-000000000002', 'b6000001-0000-0000-0000-000000000001', 'lead.qualified', 'evt_lead_002', '{"lead_id": "lead-124", "score": 85, "status": "qualified"}', 1, 'success', 200, 198, CURRENT_TIMESTAMP - INTERVAL '2 hours', CURRENT_TIMESTAMP - INTERVAL '2 hours'),
-- Successful delivery for content webhook
('b5000001-0000-0000-0000-000000000003', 'b6000001-0000-0000-0000-000000000002', 'content.published', 'evt_content_001', '{"article_id": "art-456", "title": "10 Marketing Tips", "url": "https://example.com/blog/marketing-tips"}', 1, 'success', 200, 312, CURRENT_TIMESTAMP - INTERVAL '3 hours', CURRENT_TIMESTAMP - INTERVAL '3 hours'),
-- Failed deliveries for broken webhook
('b5000001-0000-0000-0000-000000000004', 'b6000001-0000-0000-0000-000000000003', 'analytics.daily', 'evt_analytics_001', '{"date": "2024-12-25", "visitors": 1500}', 3, 'failed', 503, 30000, NULL, CURRENT_TIMESTAMP - INTERVAL '5 days'),
('b5000001-0000-0000-0000-000000000005', 'b6000001-0000-0000-0000-000000000003', 'analytics.daily', 'evt_analytics_002', '{"date": "2024-12-26", "visitors": 1600}', 3, 'failed', 503, 30000, NULL, CURRENT_TIMESTAMP - INTERVAL '4 days');

-- Update failed deliveries with error messages
UPDATE webhook_deliveries SET error_message = 'Service Unavailable - endpoint returned 503' WHERE id IN ('b5000001-0000-0000-0000-000000000004', 'b5000001-0000-0000-0000-000000000005');

-- ============================================
-- Import Jobs (2 jobs with different statuses)
-- ============================================
INSERT INTO import_jobs (id, organization_id, import_type, source_type, file_name, file_size, status, total_records, processed_records, successful_records, failed_records, field_mapping, started_at, completed_at, created_by)
VALUES
-- Completed import
('b2000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'leads', 'file', 'leads_december_2024.csv', 125000, 'completed', 500, 500, 485, 15, '{"email": "email", "first_name": "firstName", "last_name": "lastName", "company": "company"}', CURRENT_TIMESTAMP - INTERVAL '2 days', CURRENT_TIMESTAMP - INTERVAL '2 days' + INTERVAL '45 seconds', '22222222-2222-2222-2222-222222222222'),
-- In progress import
('b2000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'content', 'file', 'blog_posts_backup.csv', 850000, 'processing', 250, 125, 120, 5, '{"title": "title", "body": "content", "status": "status", "author": "author_email"}', CURRENT_TIMESTAMP - INTERVAL '5 minutes', NULL, '22222222-2222-2222-2222-222222222222');

-- Add error log to completed import
UPDATE import_jobs SET error_log = '[{"row": 45, "error": "Invalid email format"}, {"row": 123, "error": "Duplicate email"}, {"row": 234, "error": "Missing required field: email"}]' WHERE id = 'b2000001-0000-0000-0000-000000000001';

-- ============================================
-- Export Jobs (2 jobs with different statuses)
-- ============================================
INSERT INTO export_jobs (id, organization_id, export_type, format, filters, fields, status, total_records, file_url, file_size, file_name, expires_at, started_at, completed_at, created_by)
VALUES
-- Ready to download export
('e2000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'leads', 'csv', '{"status": "qualified", "created_after": "2024-12-01"}', '["email", "firstName", "lastName", "company", "score", "status", "createdAt"]', 'completed', 350, '/exports/leads_qualified_dec2024.csv', 45000, 'leads_qualified_dec2024.csv', CURRENT_TIMESTAMP + INTERVAL '7 days', CURRENT_TIMESTAMP - INTERVAL '30 minutes', CURRENT_TIMESTAMP - INTERVAL '29 minutes', '22222222-2222-2222-2222-222222222222'),
-- Processing export
('e2000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'analytics', 'xlsx', '{"date_range": "last_90_days"}', '["date", "visitors", "pageViews", "bounceRate", "avgSessionDuration"]', 'processing', 90, NULL, NULL, NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '2 minutes', NULL, '22222222-2222-2222-2222-222222222222');
