-- V32: Strategic Differentiation Seed Data
-- Creates comprehensive test data for Story 16 features
-- Author: Growlyt System
-- Date: 2026-01-03

-- Demo Organization IDs (from V20__reporting_seed_data.sql)
-- org_id: 11111111-1111-1111-1111-111111111111
-- user_id: 22222222-2222-2222-2222-222222222222

-- ============================================
-- Set Demo Organization Industry to SaaS
-- ============================================

UPDATE organizations
SET industry_vertical_id = (SELECT id FROM industry_verticals WHERE code = 'saas')
WHERE id = '11111111-1111-1111-1111-111111111111';

-- ============================================
-- Create Sample Keyword Clusters
-- ============================================

INSERT INTO keyword_clusters (id, organization_id, name, slug, description, total_search_volume, average_difficulty, keyword_count, status)
VALUES
    ('ac000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'SaaS Marketing', 'saas-marketing', 'Keywords related to SaaS marketing strategies', 45000, 42.5, 15, 'ACTIVE'),
    ('ac000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'Product Analytics', 'product-analytics', 'Keywords about product analytics and metrics', 32000, 38.0, 12, 'ACTIVE'),
    ('ac000001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', 'Customer Success', 'customer-success', 'Keywords around customer success and retention', 28000, 35.5, 10, 'ACTIVE')
ON CONFLICT (organization_id, slug) DO NOTHING;

-- ============================================
-- Create Sample Keywords
-- ============================================

INSERT INTO keywords (id, organization_id, keyword, search_volume, keyword_difficulty, cpc, search_intent, priority, cluster_id, is_primary, is_tracked)
VALUES
    ('ab000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'saas marketing strategies', 4800, 45, 12.50, 'INFORMATIONAL', 'AUTHORITY_BUILDER', 'ac000001-0000-0000-0000-000000000001', TRUE, TRUE),
    ('ab000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'b2b saas growth', 3200, 42, 8.75, 'INFORMATIONAL', 'AUTHORITY_BUILDER', 'ac000001-0000-0000-0000-000000000001', FALSE, TRUE),
    ('ab000001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', 'product analytics tools', 5600, 52, 15.00, 'COMMERCIAL', 'QUICK_WIN', 'ac000001-0000-0000-0000-000000000002', TRUE, TRUE),
    ('ab000001-0000-0000-0000-000000000004', '11111111-1111-1111-1111-111111111111', 'user behavior analytics', 2900, 38, 9.25, 'INFORMATIONAL', 'LONG_TERM', 'ac000001-0000-0000-0000-000000000002', FALSE, TRUE),
    ('ab000001-0000-0000-0000-000000000005', '11111111-1111-1111-1111-111111111111', 'customer success metrics', 3800, 35, 7.50, 'INFORMATIONAL', 'QUICK_WIN', 'ac000001-0000-0000-0000-000000000003', TRUE, TRUE),
    ('ab000001-0000-0000-0000-000000000006', '11111111-1111-1111-1111-111111111111', 'reduce saas churn', 2100, 40, 11.00, 'INFORMATIONAL', 'AUTHORITY_BUILDER', 'ac000001-0000-0000-0000-000000000003', FALSE, TRUE)
ON CONFLICT (organization_id, keyword) DO NOTHING;

-- ============================================
-- Create Sample Content Briefs
-- ============================================

INSERT INTO content_briefs (id, organization_id, title, target_keyword_id, content_type, target_word_count, target_audience, outline, status)
VALUES
    ('cb000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'Complete Guide to SaaS Marketing Strategies in 2026', 'ab000001-0000-0000-0000-000000000001', 'GUIDE', 2500, 'SaaS Founders and Marketers', '{"sections": [{"title": "Introduction", "type": "intro"}, {"title": "Top 10 SaaS Marketing Strategies", "type": "list"}, {"title": "Implementation Tips", "type": "how_to"}, {"title": "Case Studies", "type": "examples"}, {"title": "Conclusion", "type": "cta"}]}', 'APPROVED'),
    ('cb000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'Best Product Analytics Tools Compared', 'ab000001-0000-0000-0000-000000000003', 'COMPARISON', 2200, 'Product Managers', '{"sections": [{"title": "Overview", "type": "intro"}, {"title": "Tool Comparison", "type": "table"}, {"title": "Pricing Analysis", "type": "comparison"}, {"title": "Our Recommendations", "type": "cta"}]}', 'APPROVED'),
    ('cb000001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', 'Essential Customer Success Metrics Every SaaS Should Track', 'ab000001-0000-0000-0000-000000000005', 'LISTICLE', 1800, 'Customer Success Teams', '{"sections": [{"title": "Why Metrics Matter", "type": "intro"}, {"title": "The 15 Essential Metrics", "type": "list"}, {"title": "How to Track", "type": "how_to"}, {"title": "Tools and Templates", "type": "resources"}]}', 'DRAFT')
ON CONFLICT DO NOTHING;

-- ============================================
-- Create Sample Articles (Published)
-- ============================================

INSERT INTO articles (id, organization_id, title, slug, excerpt, content_type, word_count, reading_time_minutes, meta_title, meta_description, target_keyword_id, focus_keyphrase, author_id, category, tags, cluster_id, brief_id, ai_generated, seo_score, readability_score, content_score, status, published_at, total_views, unique_views, avg_time_on_page, bounce_rate)
VALUES
    -- Article 1: SaaS Marketing Strategies
    ('a0000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111',
     'Complete Guide to SaaS Marketing Strategies in 2026',
     'saas-marketing-strategies-guide-2026',
     'Discover the most effective SaaS marketing strategies to grow your business in 2026. From content marketing to product-led growth, learn what works.',
     'GUIDE', 2450, 12,
     'SaaS Marketing Strategies Guide 2026 | Growlyt',
     'Learn the top SaaS marketing strategies for 2026. Comprehensive guide covering content marketing, PLG, SEO, and more for B2B SaaS companies.',
     'ab000001-0000-0000-0000-000000000001', 'saas marketing strategies',
     '22222222-2222-2222-2222-222222222222', 'Marketing',
     ARRAY['saas', 'marketing', 'growth', 'b2b'],
     'ac000001-0000-0000-0000-000000000001', 'cb000001-0000-0000-0000-000000000001',
     TRUE, 87, 82, 85, 'PUBLISHED', NOW() - INTERVAL '45 days',
     12450, 8920, 245, 42.5),

    -- Article 2: Product Analytics Tools
    ('a0000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111',
     'Best Product Analytics Tools Compared: 2026 Edition',
     'product-analytics-tools-comparison-2026',
     'Compare the top product analytics tools for SaaS. In-depth analysis of Amplitude, Mixpanel, Heap, and more.',
     'COMPARISON', 2180, 11,
     'Best Product Analytics Tools 2026 | Comparison Guide',
     'Compare top product analytics tools: Amplitude vs Mixpanel vs Heap. Features, pricing, and recommendations for SaaS companies.',
     'ab000001-0000-0000-0000-000000000003', 'product analytics tools',
     '22222222-2222-2222-2222-222222222222', 'Tools',
     ARRAY['analytics', 'product', 'tools', 'comparison'],
     'ac000001-0000-0000-0000-000000000002', 'cb000001-0000-0000-0000-000000000002',
     TRUE, 91, 78, 88, 'PUBLISHED', NOW() - INTERVAL '30 days',
     18320, 14560, 312, 38.2),

    -- Article 3: Customer Success Metrics
    ('a0000001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111',
     '15 Essential Customer Success Metrics Every SaaS Should Track',
     'customer-success-metrics-saas',
     'Master the key customer success metrics that drive SaaS growth. From NPS to customer health scores, learn what to measure.',
     'LISTICLE', 1780, 9,
     '15 Customer Success Metrics for SaaS | Essential Guide',
     'Discover the 15 most important customer success metrics for SaaS. Learn how to track NPS, churn rate, CSAT, and more.',
     'ab000001-0000-0000-0000-000000000005', 'customer success metrics',
     '22222222-2222-2222-2222-222222222222', 'Customer Success',
     ARRAY['customer-success', 'metrics', 'saas', 'retention'],
     'ac000001-0000-0000-0000-000000000003', 'cb000001-0000-0000-0000-000000000003',
     TRUE, 84, 85, 82, 'PUBLISHED', NOW() - INTERVAL '15 days',
     8940, 6780, 198, 45.8),

    -- Article 4: B2B SaaS Growth
    ('a0000001-0000-0000-0000-000000000004', '11111111-1111-1111-1111-111111111111',
     'B2B SaaS Growth Strategies: From $1M to $10M ARR',
     'b2b-saas-growth-strategies',
     'Learn proven strategies to scale your B2B SaaS from $1M to $10M ARR. Real tactics from successful SaaS founders.',
     'GUIDE', 2890, 14,
     'B2B SaaS Growth Strategies | $1M to $10M ARR Guide',
     'Scale your B2B SaaS with proven growth strategies. Learn from founders who grew from $1M to $10M ARR.',
     'ab000001-0000-0000-0000-000000000002', 'b2b saas growth',
     '22222222-2222-2222-2222-222222222222', 'Growth',
     ARRAY['b2b', 'saas', 'growth', 'scaling', 'arr'],
     'ac000001-0000-0000-0000-000000000001', NULL,
     TRUE, 89, 80, 86, 'PUBLISHED', NOW() - INTERVAL '60 days',
     21560, 16890, 285, 40.1),

    -- Article 5: Reduce Churn
    ('a0000001-0000-0000-0000-000000000005', '11111111-1111-1111-1111-111111111111',
     'How to Reduce SaaS Churn: 12 Proven Strategies',
     'reduce-saas-churn-strategies',
     'Reduce your SaaS churn rate with these 12 battle-tested strategies. Improve retention and grow MRR faster.',
     'HOW_TO', 2150, 11,
     'How to Reduce SaaS Churn | 12 Proven Strategies',
     'Learn 12 proven strategies to reduce SaaS churn. Improve customer retention and grow your MRR faster.',
     'ab000001-0000-0000-0000-000000000006', 'reduce saas churn',
     '22222222-2222-2222-2222-222222222222', 'Customer Success',
     ARRAY['churn', 'retention', 'saas', 'customer-success'],
     'ac000001-0000-0000-0000-000000000003', NULL,
     TRUE, 86, 83, 84, 'PUBLISHED', NOW() - INTERVAL '20 days',
     9870, 7450, 225, 43.2)
ON CONFLICT DO NOTHING;

-- ============================================
-- Create Content ROI Records
-- ============================================

INSERT INTO content_roi (id, organization_id, article_id, creation_cost, ai_cost, time_spent_minutes, estimated_hourly_rate, total_pageviews, unique_visitors, avg_time_on_page, bounce_rate, scroll_depth_avg, social_shares, comments, backlinks_earned, leads_captured, leads_value, customers_converted, revenue_attributed, total_cost, roi_percentage, roi_multiplier, days_to_first_lead, days_to_first_conversion, tracking_started_at, last_calculated_at)
VALUES
    -- Article 1: SaaS Marketing (High ROI)
    ('e0100001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'a0000001-0000-0000-0000-000000000001',
     0, 2.50, 45, 75.00,
     12450, 8920, 245, 42.5, 72.5,
     156, 23, 8,
     47, 14100.00,
     5, 24500.00,
     58.75, 41600.00, 416.17,
     3, 18,
     NOW() - INTERVAL '45 days', NOW() - INTERVAL '1 hour'),

    -- Article 2: Product Analytics (Very High ROI - Commercial Intent)
    ('e0100001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'a0000001-0000-0000-0000-000000000002',
     0, 2.80, 60, 75.00,
     18320, 14560, 312, 38.2, 78.3,
     234, 45, 12,
     89, 44500.00,
     12, 58800.00,
     77.80, 75560.00, 971.47,
     2, 12,
     NOW() - INTERVAL '30 days', NOW() - INTERVAL '1 hour'),

    -- Article 3: Customer Success Metrics (Good ROI)
    ('e0100001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', 'a0000001-0000-0000-0000-000000000003',
     0, 2.20, 35, 75.00,
     8940, 6780, 198, 45.8, 65.2,
     87, 12, 4,
     28, 8400.00,
     3, 14700.00,
     45.95, 31986.00, 696.00,
     5, 22,
     NOW() - INTERVAL '15 days', NOW() - INTERVAL '1 hour'),

    -- Article 4: B2B Growth (Excellent ROI)
    ('e0100001-0000-0000-0000-000000000004', '11111111-1111-1111-1111-111111111111', 'a0000001-0000-0000-0000-000000000004',
     0, 3.50, 75, 75.00,
     21560, 16890, 285, 40.1, 75.8,
     312, 67, 15,
     112, 56000.00,
     18, 88200.00,
     97.25, 90567.00, 931.25,
     2, 14,
     NOW() - INTERVAL '60 days', NOW() - INTERVAL '1 hour'),

    -- Article 5: Reduce Churn (Good ROI)
    ('e0100001-0000-0000-0000-000000000005', '11111111-1111-1111-1111-111111111111', 'a0000001-0000-0000-0000-000000000005',
     0, 2.60, 50, 75.00,
     9870, 7450, 225, 43.2, 68.4,
     98, 18, 6,
     35, 10500.00,
     4, 19600.00,
     65.10, 30073.00, 461.92,
     4, 20,
     NOW() - INTERVAL '20 days', NOW() - INTERVAL '1 hour')
ON CONFLICT (organization_id, article_id) DO NOTHING;

-- ============================================
-- Create ROI Attribution Events
-- ============================================

INSERT INTO roi_attribution_events (id, content_roi_id, organization_id, event_type, session_id, attribution_model, attribution_weight, attributed_value, event_data, created_at)
VALUES
    -- Events for Article 1
    ('ea000001-0000-0000-0000-000000000001', 'e0100001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'LEAD_CAPTURE', 'sess_abc123', 'first_touch', 1.0, 300.00, '{"lead_email": "john@techstartup.com", "source": "organic"}', NOW() - INTERVAL '40 days'),
    ('ea000001-0000-0000-0000-000000000002', 'e0100001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'CONVERSION', 'sess_abc123', 'first_touch', 1.0, 4900.00, '{"plan": "growth", "mrr": 490}', NOW() - INTERVAL '25 days'),
    ('ea000001-0000-0000-0000-000000000003', 'e0100001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'LEAD_CAPTURE', 'sess_def456', 'first_touch', 1.0, 300.00, '{"lead_email": "sarah@growthco.io", "source": "organic"}', NOW() - INTERVAL '35 days'),

    -- Events for Article 2 (High converting commercial intent)
    ('ea000001-0000-0000-0000-000000000004', 'e0100001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'LEAD_CAPTURE', 'sess_ghi789', 'first_touch', 1.0, 500.00, '{"lead_email": "mike@enterprise.com", "source": "organic"}', NOW() - INTERVAL '28 days'),
    ('ea000001-0000-0000-0000-000000000005', 'e0100001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'CONVERSION', 'sess_ghi789', 'first_touch', 1.0, 9800.00, '{"plan": "scale", "mrr": 980}', NOW() - INTERVAL '18 days'),
    ('ea000001-0000-0000-0000-000000000006', 'e0100001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'LEAD_CAPTURE', 'sess_jkl012', 'first_touch', 1.0, 500.00, '{"lead_email": "lisa@scaleup.io", "source": "organic"}', NOW() - INTERVAL '22 days'),
    ('ea000001-0000-0000-0000-000000000007', 'e0100001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'CONVERSION', 'sess_jkl012', 'first_touch', 1.0, 4900.00, '{"plan": "growth", "mrr": 490}', NOW() - INTERVAL '15 days'),

    -- Events for Article 4 (B2B Growth - high value leads)
    ('ea000001-0000-0000-0000-000000000008', 'e0100001-0000-0000-0000-000000000004', '11111111-1111-1111-1111-111111111111', 'LEAD_CAPTURE', 'sess_mno345', 'first_touch', 1.0, 500.00, '{"lead_email": "cto@bigtech.com", "source": "organic"}', NOW() - INTERVAL '55 days'),
    ('ea000001-0000-0000-0000-000000000009', 'e0100001-0000-0000-0000-000000000004', '11111111-1111-1111-1111-111111111111', 'CONVERSION', 'sess_mno345', 'first_touch', 1.0, 14700.00, '{"plan": "enterprise", "mrr": 1470}', NOW() - INTERVAL '42 days'),
    ('ea000001-0000-0000-0000-000000000010', 'e0100001-0000-0000-0000-000000000004', '11111111-1111-1111-1111-111111111111', 'LEAD_CAPTURE', 'sess_pqr678', 'first_touch', 1.0, 500.00, '{"lead_email": "founder@unicorn.io", "source": "organic"}', NOW() - INTERVAL '50 days')
ON CONFLICT DO NOTHING;

-- ============================================
-- Create Autopilot Config for Demo Organization
-- ============================================

INSERT INTO autopilot_configs (id, organization_id, is_enabled, name, target_articles_per_month, content_types, min_word_count, max_word_count, tone, keyword_source, min_search_volume, max_keyword_difficulty, min_seo_score, require_human_review, auto_publish_threshold, preferred_publish_days, preferred_publish_time, timezone, notify_on_draft, notify_on_publish, notification_emails, monthly_budget_dollars, articles_generated, articles_published, tokens_used)
VALUES (
    'a1000001-0000-0000-0000-000000000001',
    '11111111-1111-1111-1111-111111111111',
    FALSE,
    'Demo Autopilot Configuration',
    8,
    '["BLOG_POST", "HOW_TO", "LISTICLE"]',
    1500,
    2500,
    'professional',
    'gaps',
    500,
    45,
    80,
    TRUE,
    90,
    '["TUESDAY", "THURSDAY"]',
    '09:00',
    'America/New_York',
    TRUE,
    TRUE,
    ARRAY['demo@growlyt.com'],
    100.00,
    5,
    3,
    125000
) ON CONFLICT (organization_id) DO NOTHING;

-- ============================================
-- Create Autopilot Rules
-- ============================================

INSERT INTO autopilot_rules (id, autopilot_config_id, name, description, condition_type, condition_config, action_type, action_config, priority, is_enabled, times_triggered)
VALUES
    ('a2000001-0000-0000-0000-000000000001', 'a1000001-0000-0000-0000-000000000001',
     'Fill Keyword Gaps',
     'Generate content for high-value keyword gaps',
     'KEYWORD_GAP',
     '{"min_search_volume": 1000, "max_difficulty": 40, "min_opportunity_score": 70}',
     'GENERATE_ARTICLE',
     '{"content_type": "BLOG_POST", "word_count": 2000}',
     10, TRUE, 3),

    ('a2000001-0000-0000-0000-000000000002', 'a1000001-0000-0000-0000-000000000001',
     'Counter Competitor Content',
     'Create better content when competitor publishes on target topics',
     'COMPETITOR_CONTENT',
     '{"competitor_domains": ["competitor1.com", "competitor2.com"], "keyword_overlap": true}',
     'GENERATE_BRIEF',
     '{"improvement_strategy": "comprehensive"}',
     20, TRUE, 2),

    ('a2000001-0000-0000-0000-000000000003', 'a1000001-0000-0000-0000-000000000001',
     'Trending Topics',
     'Generate content for trending industry topics',
     'TRENDING',
     '{"min_trend_score": 80, "industry": "saas"}',
     'ALERT',
     '{"notify_via": ["email", "slack"]}',
     30, TRUE, 5)
ON CONFLICT DO NOTHING;

-- ============================================
-- Create Sample Autopilot Executions
-- ============================================

INSERT INTO autopilot_executions (id, autopilot_config_id, organization_id, execution_type, triggered_by_rule_id, selected_keyword, keyword_source, article_id, status, result_message, tokens_used, execution_time_ms, seo_score_achieved, quality_checks, was_auto_published, started_at, completed_at)
VALUES
    ('a3000001-0000-0000-0000-000000000001', 'a1000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111',
     'RULE_TRIGGERED', 'a2000001-0000-0000-0000-000000000001',
     'saas marketing strategies', 'gaps',
     'a0000001-0000-0000-0000-000000000001',
     'COMPLETED', 'Article generated and published successfully',
     28500, 45000, 87,
     '{"seo_check": true, "readability_check": true, "plagiarism_check": true}',
     FALSE,
     NOW() - INTERVAL '45 days', NOW() - INTERVAL '45 days' + INTERVAL '45 seconds'),

    ('a3000001-0000-0000-0000-000000000002', 'a1000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111',
     'SCHEDULED', NULL,
     'product analytics tools', 'gaps',
     'a0000001-0000-0000-0000-000000000002',
     'COMPLETED', 'Article generated and published successfully',
     32000, 52000, 91,
     '{"seo_check": true, "readability_check": true, "plagiarism_check": true}',
     TRUE,
     NOW() - INTERVAL '30 days', NOW() - INTERVAL '30 days' + INTERVAL '52 seconds'),

    ('a3000001-0000-0000-0000-000000000003', 'a1000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111',
     'MANUAL', NULL,
     'b2b saas growth', 'manual',
     'a0000001-0000-0000-0000-000000000004',
     'COMPLETED', 'Article generated successfully, awaiting review',
     35000, 58000, 89,
     '{"seo_check": true, "readability_check": true, "plagiarism_check": true}',
     FALSE,
     NOW() - INTERVAL '60 days', NOW() - INTERVAL '60 days' + INTERVAL '58 seconds')
ON CONFLICT DO NOTHING;

-- ============================================
-- Create Industry Vertical Benchmarks (SaaS)
-- ============================================

INSERT INTO industry_vertical_benchmarks (id, industry_id, period_type, period_start, period_end, avg_article_word_count, avg_articles_per_month, avg_seo_score, avg_time_to_rank_days, avg_traffic_per_article, avg_leads_per_article, avg_conversion_rate, avg_roi_multiplier, top_content_types, top_keywords, top_word_count_range, avg_competitor_content_velocity, avg_competitor_domain_authority, organizations_sampled, articles_sampled, calculated_at)
VALUES
    -- Current Month
    ('b0e00001-0000-0000-0000-000000000001', (SELECT id FROM industry_verticals WHERE code = 'saas'),
     'MONTHLY', DATE_TRUNC('month', CURRENT_DATE)::date, (DATE_TRUNC('month', CURRENT_DATE) + INTERVAL '1 month - 1 day')::date,
     2150, 6.5, 78.5, 45,
     8500, 12.3, 0.028, 4.85,
     '["COMPARISON", "HOW_TO", "GUIDE"]',
     '["saas tools", "software comparison", "product analytics", "automation tools", "workflow software"]',
     '{"min": 1800, "max": 2500, "optimal": 2200}',
     8.2, 52,
     156, 2340, NOW()),

    -- Last Month
    ('b0e00001-0000-0000-0000-000000000002', (SELECT id FROM industry_verticals WHERE code = 'saas'),
     'MONTHLY', (DATE_TRUNC('month', CURRENT_DATE) - INTERVAL '1 month')::date, (DATE_TRUNC('month', CURRENT_DATE) - INTERVAL '1 day')::date,
     2100, 6.2, 77.8, 48,
     8200, 11.8, 0.026, 4.62,
     '["COMPARISON", "HOW_TO", "LISTICLE"]',
     '["saas pricing", "software reviews", "crm tools", "project management", "b2b saas"]',
     '{"min": 1700, "max": 2400, "optimal": 2100}',
     7.8, 51,
     148, 2180, NOW() - INTERVAL '30 days'),

    -- Q4 2025
    ('b0e00001-0000-0000-0000-000000000003', (SELECT id FROM industry_verticals WHERE code = 'saas'),
     'QUARTERLY', '2025-10-01', '2025-12-31',
     2080, 6.0, 76.5, 52,
     7800, 10.5, 0.024, 4.25,
     '["GUIDE", "COMPARISON", "HOW_TO"]',
     '["ai tools", "automation software", "saas trends", "enterprise software", "productivity apps"]',
     '{"min": 1600, "max": 2300, "optimal": 2000}',
     7.5, 50,
     142, 6420, NOW() - INTERVAL '60 days')
ON CONFLICT (industry_id, period_type, period_start) DO NOTHING;

-- Also create benchmarks for other popular industries
INSERT INTO industry_vertical_benchmarks (id, industry_id, period_type, period_start, period_end, avg_article_word_count, avg_articles_per_month, avg_seo_score, avg_time_to_rank_days, avg_traffic_per_article, avg_leads_per_article, avg_conversion_rate, avg_roi_multiplier, top_content_types, top_keywords, top_word_count_range, avg_competitor_content_velocity, avg_competitor_domain_authority, organizations_sampled, articles_sampled, calculated_at)
VALUES
    -- E-commerce current month
    ('b0e00001-0000-0000-0000-000000000004', (SELECT id FROM industry_verticals WHERE code = 'ecommerce'),
     'MONTHLY', DATE_TRUNC('month', CURRENT_DATE)::date, (DATE_TRUNC('month', CURRENT_DATE) + INTERVAL '1 month - 1 day')::date,
     1650, 8.2, 74.2, 38,
     12500, 18.5, 0.035, 5.25,
     '["LISTICLE", "GUIDE", "COMPARISON"]',
     '["best products", "buying guide", "product reviews", "deals", "gift ideas"]',
     '{"min": 1400, "max": 2000, "optimal": 1700}',
     12.5, 48,
     234, 4560, NOW()),

    -- Marketing Agency current month
    ('b0e00001-0000-0000-0000-000000000005', (SELECT id FROM industry_verticals WHERE code = 'marketing_agency'),
     'MONTHLY', DATE_TRUNC('month', CURRENT_DATE)::date, (DATE_TRUNC('month', CURRENT_DATE) + INTERVAL '1 month - 1 day')::date,
     1850, 7.5, 76.8, 42,
     9200, 15.2, 0.032, 4.95,
     '["HOW_TO", "CASE_STUDY", "GUIDE"]',
     '["marketing strategies", "seo tips", "content marketing", "social media", "lead generation"]',
     '{"min": 1600, "max": 2200, "optimal": 1900}',
     9.8, 54,
     189, 3780, NOW())
ON CONFLICT (industry_id, period_type, period_start) DO NOTHING;

-- ============================================
-- Create Aggregated Insights
-- ============================================

INSERT INTO aggregated_insights (id, insight_type, industry_id, title, description, metric_name, metric_value, comparison_value, improvement_percentage, sample_size, confidence_level, statistical_significance, recommendation, action_items, valid_from, valid_until, is_featured, created_at)
VALUES
    -- SaaS Industry Insights
    ('a4000001-0000-0000-0000-000000000001', 'CONTENT',
     (SELECT id FROM industry_verticals WHERE code = 'saas'),
     'Comparison Articles Drive 3x More Conversions',
     'Analysis of 2,340 SaaS articles shows comparison content ("X vs Y") generates 3.2x more leads than standard blog posts, with an average conversion rate of 4.8% compared to 1.5% for informational content.',
     'conversion_rate', 0.048, 0.015, 220.00,
     2340, 0.95, TRUE,
     'Prioritize comparison articles for commercial-intent keywords. Focus on your top 3 competitors and create detailed feature comparison content.',
     '["Create at least 2 comparison articles per month", "Include pricing tables and feature matrices", "Add clear CTAs after each comparison section", "Update comparisons quarterly"]',
     CURRENT_DATE - INTERVAL '30 days', CURRENT_DATE + INTERVAL '60 days',
     TRUE, NOW()),

    ('a4000001-0000-0000-0000-000000000002', 'KEYWORD',
     (SELECT id FROM industry_verticals WHERE code = 'saas'),
     'Long-form Content Ranks 47% Faster for SaaS Keywords',
     'Content over 2,000 words reaches page 1 in an average of 38 days compared to 56 days for shorter content. The sweet spot for SaaS is 2,100-2,400 words.',
     'days_to_rank', 38.0, 56.0, 32.14,
     1850, 0.92, TRUE,
     'Target 2,100-2,400 words for pillar content. Include comprehensive sections covering all aspects of the topic.',
     '["Set minimum word count to 2,000 for new articles", "Add detailed sections with examples", "Include data and statistics", "Create comprehensive FAQs"]',
     CURRENT_DATE - INTERVAL '30 days', CURRENT_DATE + INTERVAL '60 days',
     TRUE, NOW()),

    ('a4000001-0000-0000-0000-000000000003', 'TIMING',
     (SELECT id FROM industry_verticals WHERE code = 'saas'),
     'Tuesday and Thursday Publishing Increases Traffic by 23%',
     'SaaS content published on Tuesdays and Thursdays between 9-11 AM EST receives 23% more organic traffic in the first 30 days compared to other days.',
     'traffic_increase', 1.23, 1.0, 23.00,
     3200, 0.88, TRUE,
     'Schedule content publication for Tuesday or Thursday mornings. Avoid weekend publishing for B2B SaaS content.',
     '["Update content calendar for Tuesday/Thursday publishing", "Schedule social promotion for same day", "Send newsletter on publish day"]',
     CURRENT_DATE - INTERVAL '30 days', CURRENT_DATE + INTERVAL '60 days',
     FALSE, NOW()),

    ('a4000001-0000-0000-0000-000000000004', 'ENGAGEMENT',
     (SELECT id FROM industry_verticals WHERE code = 'saas'),
     'Interactive Elements Boost Time on Page by 65%',
     'Articles with interactive elements (calculators, quizzes, comparison tools) show 65% higher average time on page and 40% lower bounce rates.',
     'time_on_page', 312.0, 189.0, 65.08,
     890, 0.91, TRUE,
     'Add at least one interactive element to high-value content. ROI calculators and feature comparison tools perform best.',
     '["Add ROI calculator to pricing pages", "Create interactive product selector", "Include expandable feature comparison tables", "Add progress indicators for long content"]',
     CURRENT_DATE - INTERVAL '30 days', CURRENT_DATE + INTERVAL '60 days',
     TRUE, NOW()),

    -- General Insights (cross-industry)
    ('a4000001-0000-0000-0000-000000000005', 'CONTENT', NULL,
     'AI-Generated Content with Human Editing Outperforms',
     'Content generated by AI and refined by human editors achieves an average SEO score of 84 compared to 72 for pure AI content and 79 for pure human content, while reducing production time by 60%.',
     'seo_score', 84.0, 72.0, 16.67,
     5600, 0.94, TRUE,
     'Use AI for first drafts and outlines, then have human editors refine for quality and brand voice. This hybrid approach maximizes both efficiency and quality.',
     '["Generate initial draft with AI", "Human review for accuracy and tone", "Add unique insights and examples", "Final SEO optimization pass"]',
     CURRENT_DATE - INTERVAL '30 days', CURRENT_DATE + INTERVAL '90 days',
     TRUE, NOW()),

    ('a4000001-0000-0000-0000-000000000006', 'KEYWORD', NULL,
     'Question-Based Keywords Convert 2.5x Better',
     'Keywords starting with "how to", "what is", or "why" have 2.5x higher conversion rates than generic informational keywords, despite often having lower search volumes.',
     'conversion_multiplier', 2.5, 1.0, 150.00,
     8900, 0.96, TRUE,
     'Prioritize question-based keywords in your content strategy. These indicate strong user intent and provide clear content direction.',
     '["Research question-based keywords for each topic cluster", "Create dedicated FAQ sections", "Use questions as H2 headings", "Add structured data for FAQ rich snippets"]',
     CURRENT_DATE - INTERVAL '30 days', CURRENT_DATE + INTERVAL '90 days',
     FALSE, NOW())
ON CONFLICT DO NOTHING;

-- ============================================
-- Create Sample Content Steal Jobs
-- ============================================

-- First, ensure we have some competitors (if not already created)
INSERT INTO competitors (id, organization_id, name, domain, status)
VALUES
    ('c00f0001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'Competitor Alpha', 'competitor-alpha.com', 'ACTIVE'),
    ('c00f0001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'Competitor Beta', 'competitor-beta.io', 'ACTIVE')
ON CONFLICT DO NOTHING;

INSERT INTO content_steal_jobs (id, organization_id, competitor_id, source_url, source_title, source_keyword, source_word_count, source_headings_count, source_position, source_estimated_traffic, improvement_strategy, target_word_count, additional_sections, include_statistics, include_examples, update_year_references, generated_article_id, improvements, status, status_message, our_seo_score, their_seo_score, improvement_score, created_at, completed_at)
VALUES
    ('c0e00001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111',
     'c00f0001-0000-0000-0000-000000000001',
     'https://competitor-alpha.com/blog/saas-growth-guide',
     '10 SaaS Growth Strategies', 'saas growth strategies',
     1850, 12, 3, 4500,
     'comprehensive', 2500,
     '["ROI Calculator Section", "Case Studies", "Implementation Checklist"]',
     TRUE, TRUE, TRUE,
     'a0000001-0000-0000-0000-000000000004',
     '{"added_sections": 3, "added_statistics": 12, "added_examples": 5, "word_count_increase": 56, "unique_insights": 8}',
     'COMPLETED', 'Successfully created improved content with 89 SEO score',
     89, 72, 17,
     NOW() - INTERVAL '65 days', NOW() - INTERVAL '60 days'),

    ('c0e00001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111',
     'c00f0001-0000-0000-0000-000000000002',
     'https://competitor-beta.io/product-analytics-comparison',
     'Product Analytics Tools Compared', 'product analytics tools',
     1600, 8, 5, 3200,
     'comprehensive', 2200,
     '["Pricing Deep Dive", "Integration Guide", "Implementation Timeline"]',
     TRUE, TRUE, TRUE,
     'a0000001-0000-0000-0000-000000000002',
     '{"added_sections": 4, "added_statistics": 8, "added_examples": 3, "word_count_increase": 36, "unique_insights": 6}',
     'COMPLETED', 'Successfully created improved content with 91 SEO score',
     91, 68, 23,
     NOW() - INTERVAL '35 days', NOW() - INTERVAL '30 days'),

    -- Pending job
    ('c0e00001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111',
     'c00f0001-0000-0000-0000-000000000001',
     'https://competitor-alpha.com/blog/customer-retention',
     'Customer Retention Strategies for SaaS', 'customer retention saas',
     2100, 14, 2, 6800,
     'different_angle', 2400,
     '["Industry Benchmarks", "Automation Tools", "Success Metrics Dashboard"]',
     TRUE, TRUE, TRUE,
     NULL,
     '{}',
     'PENDING', 'Queued for processing',
     NULL, 75, NULL,
     NOW() - INTERVAL '2 days', NULL)
ON CONFLICT DO NOTHING;

-- ============================================
-- Create Free Tool Usage Tracking Samples
-- ============================================

INSERT INTO free_tool_usage (id, tool_type, session_id, email, input_url, output_score, output_summary, showed_upgrade_prompt, clicked_upgrade, converted_to_trial, referrer_url, utm_source, utm_medium, utm_campaign, country, created_at)
VALUES
    ('f0e00001-0000-0000-0000-000000000001', 'SEO_AUDIT', 'sess_free_001', 'prospect1@techco.com', 'https://techco.com', 62, '{"issues": 12, "warnings": 8, "passed": 45, "opportunities": 5}', TRUE, TRUE, TRUE, 'https://google.com', 'google', 'organic', NULL, 'United States', NOW() - INTERVAL '10 days'),
    ('f0e00001-0000-0000-0000-000000000002', 'CONTENT_GRADER', 'sess_free_002', 'marketer@startup.io', NULL, 74, '{"readability": 78, "seo_score": 72, "word_count": 1450, "suggestions": 8}', TRUE, TRUE, FALSE, 'https://twitter.com', 'twitter', 'social', 'free-tools', 'United Kingdom', NOW() - INTERVAL '8 days'),
    ('f0e00001-0000-0000-0000-000000000003', 'HEADLINE_ANALYZER', 'sess_free_003', NULL, NULL, 68, '{"emotional_score": 45, "power_words": 2, "length_score": 85, "clarity": 72}', TRUE, FALSE, FALSE, 'https://linkedin.com', 'linkedin', 'social', NULL, 'Canada', NOW() - INTERVAL '5 days'),
    ('f0e00001-0000-0000-0000-000000000004', 'KEYWORD_CHECKER', 'sess_free_004', 'seo@agency.com', NULL, 82, '{"search_volume": 4500, "difficulty": 42, "cpc": 8.50, "trend": "rising"}', TRUE, TRUE, TRUE, 'https://google.com', 'google', 'organic', NULL, 'Australia', NOW() - INTERVAL '3 days'),
    ('f0e00001-0000-0000-0000-000000000005', 'SEO_AUDIT', 'sess_free_005', 'founder@newstartup.com', 'https://newstartup.com', 48, '{"issues": 24, "warnings": 15, "passed": 28, "opportunities": 12}', TRUE, TRUE, TRUE, 'https://producthunt.com', 'producthunt', 'referral', 'launch', 'Germany', NOW() - INTERVAL '1 day')
ON CONFLICT DO NOTHING;

-- ============================================
-- Update Statistics
-- ============================================

-- Update industry vertical organization count
UPDATE industry_verticals iv
SET organization_count = (
    SELECT COUNT(*) FROM organizations o WHERE o.industry_vertical_id = iv.id
);

-- Update keyword cluster pillar references
UPDATE keyword_clusters
SET pillar_keyword_id = 'ab000001-0000-0000-0000-000000000001'
WHERE id = 'ac000001-0000-0000-0000-000000000001';

UPDATE keyword_clusters
SET pillar_keyword_id = 'ab000001-0000-0000-0000-000000000003'
WHERE id = 'ac000001-0000-0000-0000-000000000002';

UPDATE keyword_clusters
SET pillar_keyword_id = 'ab000001-0000-0000-0000-000000000005'
WHERE id = 'ac000001-0000-0000-0000-000000000003';

-- Update autopilot config stats
UPDATE autopilot_configs
SET articles_generated = 5, articles_published = 3, tokens_used = 125000
WHERE id = 'a1000001-0000-0000-0000-000000000001';

COMMENT ON TABLE content_roi IS 'Content ROI tracking - seeded with demo data for 5 articles';
COMMENT ON TABLE autopilot_configs IS 'Autopilot configuration - seeded with demo config';
COMMENT ON TABLE industry_vertical_benchmarks IS 'Industry benchmarks - seeded with SaaS, E-commerce, and Marketing Agency data';
