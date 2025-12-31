-- ============================================
-- V20: Reporting Module Seed Data
-- Demo data for UI visualization and testing
-- ============================================

-- Demo Organization and User UUIDs
-- org_id: 11111111-1111-1111-1111-111111111111
-- user_id: 22222222-2222-2222-2222-222222222222

-- ============================================
-- Create Demo Organization and User (if not exists)
-- ============================================
INSERT INTO organizations (id, name, slug, website_url, industry, company_size, timezone)
VALUES ('11111111-1111-1111-1111-111111111111', 'Demo Company', 'demo-company', 'https://demo.growlyt.com', 'Technology', '11-50', 'America/New_York')
ON CONFLICT (id) DO NOTHING;

INSERT INTO users (id, email, password_hash, first_name, last_name, status, email_verified_at)
VALUES ('22222222-2222-2222-2222-222222222222', 'demo@growlyt.com', '$2b$10$lLpTuk/x/DdEn677axEX7ebCpB./RmSKc7ZEWAC21guyAVI4iKHZi', 'Demo', 'User', 'ACTIVE', NOW())
ON CONFLICT (id) DO NOTHING;

-- Add demo user to demo organization as OWNER
-- Note: role_id references the OWNER role created in V1
INSERT INTO organization_members (organization_id, user_id, role_id, is_primary, accepted_at)
SELECT '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', r.id, true, NOW()
FROM roles r WHERE r.name = 'OWNER'
ON CONFLICT (organization_id, user_id) DO NOTHING;

-- ============================================
-- Analytics Snapshots (Last 10 days)
-- ============================================
INSERT INTO analytics_snapshots (id, organization_id, snapshot_date, total_visitors, unique_visitors, page_views, avg_session_duration, bounce_rate, organic_visitors, direct_visitors, referral_visitors, social_visitors, paid_visitors, total_keywords, top_3_keywords, top_10_keywords, avg_position, impressions, clicks, ctr, articles_published, total_articles, avg_content_score, leads_captured, total_leads, lead_conversion_rate, social_engagements, email_opens, email_clicks, seo_health_score, overall_health_score)
VALUES
('a0000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', CURRENT_DATE - 9, 1200, 980, 3500, 185, 0.42, 720, 240, 120, 80, 40, 150, 12, 45, 15.5, 45000, 1800, 0.04, 2, 45, 78.5, 15, 320, 0.047, 450, 280, 45, 72, 74),
('a0000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', CURRENT_DATE - 8, 1350, 1100, 4100, 192, 0.38, 810, 270, 135, 90, 45, 152, 14, 48, 14.8, 48000, 2000, 0.042, 1, 46, 79.2, 18, 338, 0.053, 520, 310, 52, 74, 76),
('a0000001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', CURRENT_DATE - 7, 1450, 1180, 4350, 198, 0.36, 870, 290, 145, 97, 48, 155, 15, 50, 14.2, 52000, 2200, 0.042, 3, 49, 80.1, 22, 360, 0.061, 580, 345, 58, 76, 78),
('a0000001-0000-0000-0000-000000000004', '11111111-1111-1111-1111-111111111111', CURRENT_DATE - 6, 1380, 1120, 4100, 190, 0.39, 830, 275, 140, 92, 43, 158, 16, 52, 13.8, 55000, 2350, 0.043, 2, 51, 80.8, 19, 379, 0.050, 540, 330, 55, 77, 79),
('a0000001-0000-0000-0000-000000000005', '11111111-1111-1111-1111-111111111111', CURRENT_DATE - 5, 1520, 1240, 4600, 205, 0.35, 910, 305, 152, 100, 53, 160, 17, 55, 13.5, 58000, 2500, 0.043, 1, 52, 81.5, 25, 404, 0.062, 620, 380, 62, 79, 81),
('a0000001-0000-0000-0000-000000000006', '11111111-1111-1111-1111-111111111111', CURRENT_DATE - 4, 1680, 1380, 5100, 212, 0.33, 1010, 340, 170, 112, 48, 162, 18, 58, 13.2, 62000, 2700, 0.044, 2, 54, 82.2, 28, 432, 0.065, 680, 420, 68, 80, 82),
('a0000001-0000-0000-0000-000000000007', '11111111-1111-1111-1111-111111111111', CURRENT_DATE - 3, 1580, 1290, 4800, 208, 0.34, 950, 320, 160, 105, 45, 164, 19, 60, 12.9, 65000, 2850, 0.044, 1, 55, 82.8, 24, 456, 0.053, 640, 395, 64, 81, 83),
('a0000001-0000-0000-0000-000000000008', '11111111-1111-1111-1111-111111111111', CURRENT_DATE - 2, 1720, 1410, 5300, 218, 0.32, 1030, 345, 172, 115, 58, 166, 20, 62, 12.5, 68000, 3000, 0.044, 3, 58, 83.5, 30, 486, 0.062, 720, 440, 72, 82, 84),
('a0000001-0000-0000-0000-000000000009', '11111111-1111-1111-1111-111111111111', CURRENT_DATE - 1, 1850, 1520, 5700, 225, 0.30, 1110, 370, 185, 125, 60, 168, 21, 65, 12.2, 72000, 3200, 0.044, 2, 60, 84.2, 35, 521, 0.067, 780, 480, 78, 84, 86),
('a0000001-0000-0000-0000-000000000010', '11111111-1111-1111-1111-111111111111', CURRENT_DATE, 1920, 1580, 5950, 230, 0.29, 1150, 385, 192, 130, 63, 170, 22, 68, 11.8, 75000, 3350, 0.045, 1, 61, 84.8, 38, 559, 0.068, 820, 505, 82, 85, 87);

-- ============================================
-- Goals (3 goals with different statuses)
-- ============================================
INSERT INTO goals (id, organization_id, name, description, goal_type, metric, target_value, current_value, baseline_value, start_date, end_date, status, progress_percentage, is_on_track, created_by)
VALUES
-- Completed goal
('00000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'Q1 Traffic Growth', 'Increase monthly website traffic by 50%', 'TRAFFIC', 'monthly_visitors', 50000, 52500, 35000, '2025-01-01', '2025-03-31', 'ACHIEVED', 100.00, true, '22222222-2222-2222-2222-222222222222'),
-- In progress goal (on track)
('00000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'Top 10 Keywords Goal', 'Get 100 keywords ranking in top 10', 'KEYWORDS', 'top_10_keywords', 100, 68, 45, '2025-01-01', '2025-06-30', 'ACTIVE', 68.00, true, '22222222-2222-2222-2222-222222222222'),
-- At risk goal
('00000001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', 'Lead Generation Target', 'Generate 1000 new leads this quarter', 'LEADS', 'leads_captured', 1000, 420, 250, '2025-01-01', '2025-03-31', 'ACTIVE', 42.00, false, '22222222-2222-2222-2222-222222222222');

-- ============================================
-- Goal Progress History
-- ============================================
INSERT INTO goal_progress (id, goal_id, recorded_date, value, progress_percentage, is_on_track, notes)
VALUES
-- Progress for traffic goal
('00100001-0000-0000-0000-000000000001', '00000001-0000-0000-0000-000000000001', CURRENT_DATE - 30, 38000, 20.00, true, 'Good start to the quarter'),
('00100001-0000-0000-0000-000000000002', '00000001-0000-0000-0000-000000000001', CURRENT_DATE - 20, 42000, 46.67, true, 'On track with SEO improvements'),
('00100001-0000-0000-0000-000000000003', '00000001-0000-0000-0000-000000000001', CURRENT_DATE - 10, 48000, 86.67, true, 'Almost there'),
('00100001-0000-0000-0000-000000000004', '00000001-0000-0000-0000-000000000001', CURRENT_DATE, 52500, 100.00, true, 'Goal achieved!'),
-- Progress for keywords goal
('00100001-0000-0000-0000-000000000005', '00000001-0000-0000-0000-000000000002', CURRENT_DATE - 30, 52, 12.73, true, NULL),
('00100001-0000-0000-0000-000000000006', '00000001-0000-0000-0000-000000000002', CURRENT_DATE - 15, 60, 27.27, true, 'Content optimization working'),
('00100001-0000-0000-0000-000000000007', '00000001-0000-0000-0000-000000000002', CURRENT_DATE, 68, 41.82, true, 'Good momentum');

-- ============================================
-- Reports (Templates)
-- ============================================
INSERT INTO reports (id, organization_id, name, description, report_type, sections, date_range_type, is_template, created_by)
VALUES
('00200001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'Weekly Performance Summary', 'Comprehensive weekly performance overview', 'WEEKLY_SUMMARY', '[{"type": "traffic", "config": {}}, {"type": "seo", "config": {}}, {"type": "content", "config": {}}, {"type": "leads", "config": {}}]', 'LAST_7_DAYS', true, '22222222-2222-2222-2222-222222222222'),
('00200001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'Monthly Performance Report', 'Detailed monthly analysis with trends', 'MONTHLY_PERFORMANCE', '[{"type": "executive_summary", "config": {}}, {"type": "traffic", "config": {"include_sources": true}}, {"type": "seo", "config": {"include_keywords": true}}, {"type": "content", "config": {}}, {"type": "leads", "config": {}}, {"type": "recommendations", "config": {}}]', 'LAST_30_DAYS', true, '22222222-2222-2222-2222-222222222222');

-- ============================================
-- Scheduled Reports
-- ============================================
INSERT INTO scheduled_reports (id, organization_id, report_id, schedule_type, schedule_day, schedule_time, timezone, recipients, delivery_format, is_active, next_send_at)
VALUES
('00300001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', '00200001-0000-0000-0000-000000000001', 'WEEKLY', 1, '09:00', 'America/New_York', '[{"email": "team@example.com"}, {"email": "ceo@example.com"}]', 'PDF', true, CURRENT_DATE + INTERVAL '7 days'),
('00300001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', '00200001-0000-0000-0000-000000000002', 'MONTHLY', 1, '08:00', 'America/New_York', '[{"email": "management@example.com"}]', 'PDF', true, '2025-02-01 08:00:00'),
('00300001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', '00200001-0000-0000-0000-000000000001', 'WEEKLY', 1, '10:00', 'America/New_York', '[{"email": "marketing@example.com"}]', 'HTML', false, NULL);

-- ============================================
-- Report Deliveries
-- ============================================
INSERT INTO report_deliveries (id, organization_id, report_id, scheduled_report_id, file_url, file_size, delivery_status, recipients, sent_at, error_message, metadata, generated_at)
VALUES
('00400001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', '00200001-0000-0000-0000-000000000001', '00300001-0000-0000-0000-000000000001', '/reports/weekly-2024-12-23.pdf', 245000, 'SENT', '[{"email": "team@example.com"}, {"email": "ceo@example.com"}]', CURRENT_TIMESTAMP - INTERVAL '7 days', NULL, '{}', CURRENT_TIMESTAMP - INTERVAL '7 days'),
('00400001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', '00200001-0000-0000-0000-000000000001', '00300001-0000-0000-0000-000000000001', '/reports/weekly-2024-12-30.pdf', 252000, 'SENT', '[{"email": "team@example.com"}, {"email": "ceo@example.com"}]', CURRENT_TIMESTAMP, NULL, '{}', CURRENT_TIMESTAMP),
('00400001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', '00200001-0000-0000-0000-000000000002', '00300001-0000-0000-0000-000000000002', '/reports/monthly-2024-12.pdf', 580000, 'SENT', '[{"email": "management@example.com"}]', CURRENT_TIMESTAMP - INTERVAL '1 day', NULL, '{}', CURRENT_TIMESTAMP - INTERVAL '1 day'),
('00400001-0000-0000-0000-000000000004', '11111111-1111-1111-1111-111111111111', '00200001-0000-0000-0000-000000000001', NULL, NULL, NULL, 'GENERATED', '[{"email": "ad-hoc@example.com"}]', NULL, NULL, '{}', CURRENT_TIMESTAMP),
('00400001-0000-0000-0000-000000000005', '11111111-1111-1111-1111-111111111111', '00200001-0000-0000-0000-000000000002', NULL, NULL, NULL, 'FAILED', '[{"email": "broken-email@"}]', NULL, 'Invalid email address format', '{}', CURRENT_TIMESTAMP - INTERVAL '2 days');

-- ============================================
-- Transparency Log
-- ============================================
INSERT INTO transparency_log (id, organization_id, action_type, action_title, action_description, reasoning, related_entity_type, related_entity_id, expected_outcome, actual_outcome, outcome_status, performed_at, created_by)
VALUES
('00500001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'CONTENT_UPDATED', 'Meta Description Optimization', 'Optimized article meta description', 'Meta description was too short (45 chars) and missing primary keyword', 'article', 'a0000001-0000-0000-0000-000000000001', 'Increase CTR by 15%', 'CTR increased by 18%', 'SUCCESS', CURRENT_TIMESTAMP - INTERVAL '5 days', 'system'),
('00500001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'KEYWORD_TARGETED', 'Keyword Recommendations', 'Suggested 5 new target keywords', 'Competitor analysis revealed content gaps in these topic areas', 'keyword_strategy', NULL, 'Capture additional search traffic', NULL, 'PENDING', CURRENT_TIMESTAMP - INTERVAL '3 days', 'system'),
('00500001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', 'CONTENT_PUBLISHED', 'Optimal Publish Time', 'Auto-scheduled blog post for optimal time', 'Historical data shows highest engagement on Tuesday 10am EST', 'article', 'a0000001-0000-0000-0000-000000000002', 'Maximize initial engagement', 'Engagement 25% above average', 'SUCCESS', CURRENT_TIMESTAMP - INTERVAL '2 days', 'system'),
('00500001-0000-0000-0000-000000000004', '11111111-1111-1111-1111-111111111111', 'LEAD_SCORED', 'Scoring Model Update', 'Adjusted lead scoring weights', 'Email engagement signals correlated higher with conversions', 'scoring_model', NULL, 'Improve lead quality prediction', NULL, 'PENDING', CURRENT_TIMESTAMP - INTERVAL '1 day', 'system'),
('00500001-0000-0000-0000-000000000005', '11111111-1111-1111-1111-111111111111', 'SEO_FIX_APPLIED', 'Internal Link Repair', 'Fixed broken internal links on 3 pages', 'Site audit detected broken links affecting crawlability', 'website', NULL, 'Improve crawl efficiency', 'Pages now indexable', 'SUCCESS', CURRENT_TIMESTAMP, 'system');

-- ============================================
-- Revenue Attribution (references leads and articles which may not exist yet, skipping for now)
-- ============================================
-- Note: Revenue attribution data is dependent on having leads and articles in the system.
-- Add sample data after leads and articles are created.

-- ============================================
-- AI Insights
-- ============================================
INSERT INTO ai_insights (id, organization_id, insight_type, insight_category, title, description, action_text, action_url, related_entity_type, related_entity_id, priority, is_dismissed, expires_at, data_snapshot, created_at)
VALUES
('00700001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'OPPORTUNITY', 'SEO', 'High-Value Keyword Opportunity', 'Keyword "saas marketing strategies" has 2,400 monthly searches with low competition. Your site currently ranks #45.', 'Create Content', '/content/new?keyword=saas-marketing', 'keyword', NULL, 85, false, CURRENT_TIMESTAMP + INTERVAL '30 days', '{"search_volume": 2400, "competition": "low", "current_rank": 45}', CURRENT_TIMESTAMP - INTERVAL '2 days'),
('00700001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'WARNING', 'TRAFFIC', 'Traffic Drop Detected', 'Organic traffic decreased 15% week-over-week. Primary affected pages are product comparison articles.', 'View Analytics', '/analytics/traffic', 'analytics', NULL, 90, false, NULL, '{"traffic_change": -15, "affected_pages": 5}', CURRENT_TIMESTAMP - INTERVAL '3 days'),
('00700001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', 'POSITIVE', 'CONTENT', 'Content Refresh Needed', '5 articles published over 12 months ago have declining traffic but still receive significant impressions.', 'View Articles', '/content/articles', 'content_strategy', NULL, 70, true, NULL, '{"articles_count": 5, "avg_age_months": 14}', CURRENT_TIMESTAMP - INTERVAL '7 days');

-- Add dashboard cache entry for faster loading
INSERT INTO dashboard_cache (id, organization_id, cache_key, cache_data, expires_at, created_at)
VALUES
('dc000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'dashboard_quick', '{"health_score": 87, "traffic_trend": "up", "leads_this_month": 38}', CURRENT_TIMESTAMP + INTERVAL '15 minutes', CURRENT_TIMESTAMP);
