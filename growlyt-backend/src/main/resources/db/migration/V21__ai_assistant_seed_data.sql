-- ============================================
-- V21: AI-Assistant Module Seed Data
-- Demo data for UI visualization and testing
-- ============================================

-- Demo Organization and User UUIDs
-- org_id: 11111111-1111-1111-1111-111111111111
-- user_id: 22222222-2222-2222-2222-222222222222

-- ============================================
-- Conversations (3 conversations with different statuses)
-- ============================================
INSERT INTO assistant_conversations (id, organization_id, user_id, title, summary, message_count, last_message_at, is_pinned, is_starred, status)
VALUES
-- Active conversation
('c3000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', 'SEO Performance Analysis', 'Discussion about improving keyword rankings and organic traffic', 6, CURRENT_TIMESTAMP - INTERVAL '1 hour', false, false, 'active'),
-- Starred conversation
('c3000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', 'Content Strategy Planning', 'Planning Q1 content calendar and pillar content strategy', 4, CURRENT_TIMESTAMP - INTERVAL '2 days', true, true, 'active'),
-- Archived conversation
('c3000001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', 'Lead Nurture Sequence Setup', 'Setting up automated email sequences for new leads', 8, CURRENT_TIMESTAMP - INTERVAL '1 week', false, false, 'archived');

-- ============================================
-- Messages (10 messages across conversations)
-- ============================================
INSERT INTO assistant_messages (id, conversation_id, role, content, content_type, tokens_used, model_used, response_time_ms, created_at)
VALUES
-- Conversation 1: SEO Performance Analysis
('a1000001-0000-0000-0000-000000000001', 'c3000001-0000-0000-0000-000000000001', 'user', 'Can you analyze our SEO performance for the past month?', 'text', 15, NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '2 hours'),
('a1000001-0000-0000-0000-000000000002', 'c3000001-0000-0000-0000-000000000001', 'assistant', 'Based on your analytics data, here''s your SEO performance summary for the past 30 days:\n\n**Key Metrics:**\n- Organic Traffic: 45,200 sessions (+12% vs previous month)\n- Top 10 Keywords: 68 (+5 new rankings)\n- Average Position: 12.5 (improved by 1.8 positions)\n- Click-Through Rate: 4.2%\n\n**Top Performing Content:**\n1. "Complete Guide to SaaS Marketing" - 8,500 views\n2. "B2B Lead Generation Strategies" - 6,200 views\n3. "Content Marketing ROI Calculator" - 4,800 views\n\nWould you like me to dive deeper into any specific area?', 'text', 245, 'claude-3-5-sonnet-20241022', 2150, CURRENT_TIMESTAMP - INTERVAL '2 hours' + INTERVAL '30 seconds'),
('a1000001-0000-0000-0000-000000000003', 'c3000001-0000-0000-0000-000000000001', 'user', 'What keywords should we focus on next?', 'text', 12, NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '1 hour' - INTERVAL '30 minutes'),
('a1000001-0000-0000-0000-000000000004', 'c3000001-0000-0000-0000-000000000001', 'assistant', 'Based on your current performance and competitor analysis, here are my keyword recommendations:\n\n**High-Priority Opportunities:**\n1. "saas marketing strategies" - 2,400/mo, Low competition, Current rank: #45\n2. "b2b content marketing examples" - 1,800/mo, Medium competition, Not ranking\n3. "lead scoring best practices" - 1,200/mo, Low competition, Current rank: #32\n\n**Quick Wins (Already ranking 11-20):**\n1. "marketing automation tools" - Current: #14, Potential: Top 5\n2. "customer acquisition cost" - Current: #18, Potential: Top 10\n\nWould you like me to create a content brief for any of these keywords?', 'text', 312, 'claude-3-5-sonnet-20241022', 2850, CURRENT_TIMESTAMP - INTERVAL '1 hour' - INTERVAL '29 minutes'),
('a1000001-0000-0000-0000-000000000005', 'c3000001-0000-0000-0000-000000000001', 'user', 'Yes, create a brief for the saas marketing strategies keyword', 'text', 14, NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '1 hour'),
('a1000001-0000-0000-0000-000000000006', 'c3000001-0000-0000-0000-000000000001', 'assistant', 'I''ll create a comprehensive content brief for "SaaS Marketing Strategies". This will require accessing your content templates and competitor data.\n\n**Action Required:** I need your approval to proceed with creating this content brief, which will include:\n- Outline with H2/H3 structure\n- Key points to cover\n- Competitor gap analysis\n- Internal linking opportunities\n- Target word count: 3,500-4,000 words\n\nShall I proceed?', 'action_request', 185, 'claude-3-5-sonnet-20241022', 1950, CURRENT_TIMESTAMP - INTERVAL '1 hour' + INTERVAL '30 seconds'),

-- Conversation 2: Content Strategy Planning
('a1000001-0000-0000-0000-000000000007', 'c3000001-0000-0000-0000-000000000002', 'user', 'Help me plan our Q1 content calendar', 'text', 10, NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '2 days'),
('a1000001-0000-0000-0000-000000000008', 'c3000001-0000-0000-0000-000000000002', 'assistant', 'I''d be happy to help plan your Q1 content calendar! Let me analyze your current content gaps and audience interests.\n\nBased on your data, here''s a suggested Q1 content framework:\n\n**January (Theme: New Year Planning)**\n- Week 1: "2025 Marketing Trends Guide"\n- Week 2: "Annual Marketing Budget Template"\n- Week 3: "Setting Marketing OKRs"\n- Week 4: "Marketing Tech Stack Review"\n\n**February (Theme: Growth Strategies)**\n- Week 1: "Customer Acquisition Playbook"\n- Week 2: "Scaling Content Production"\n- Week 3: "Marketing Attribution Models"\n- Week 4: "ROI Measurement Guide"\n\nWant me to elaborate on any topic or adjust the themes?', 'text', 420, 'claude-3-5-sonnet-20241022', 3200, CURRENT_TIMESTAMP - INTERVAL '2 days' + INTERVAL '45 seconds'),
('a1000001-0000-0000-0000-000000000009', 'c3000001-0000-0000-0000-000000000002', 'user', 'This looks great! Can you add deadlines and assign writers?', 'text', 15, NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '2 days' + INTERVAL '10 minutes'),
('a1000001-0000-0000-0000-000000000010', 'c3000001-0000-0000-0000-000000000002', 'assistant', 'I''ll create a detailed content calendar with deadlines and team assignments. Based on your team capacity:\n\n| Article | Writer | Draft Due | Publish |\n|---------|--------|-----------|--------|\n| 2025 Marketing Trends | Sarah | Jan 3 | Jan 7 |\n| Budget Template | Mike | Jan 10 | Jan 14 |\n| Marketing OKRs | Sarah | Jan 17 | Jan 21 |\n| Tech Stack Review | Alex | Jan 24 | Jan 28 |\n\nI can add these directly to your content calendar. Should I proceed?', 'table', 285, 'claude-3-5-sonnet-20241022', 2100, CURRENT_TIMESTAMP - INTERVAL '2 days' + INTERVAL '11 minutes');

-- ============================================
-- Actions (2 pending actions awaiting confirmation)
-- ============================================
INSERT INTO assistant_actions (id, organization_id, conversation_id, message_id, action_type, action_name, action_description, parameters, risk_level, requires_confirmation, status, created_at)
VALUES
('aa000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'c3000001-0000-0000-0000-000000000001', 'a1000001-0000-0000-0000-000000000006', 'create_content_brief', 'Create Content Brief', 'Generate a comprehensive content brief for "SaaS Marketing Strategies" keyword', '{"keyword": "saas marketing strategies", "target_length": 4000, "include_competitor_analysis": true}', 'low', true, 'pending', CURRENT_TIMESTAMP - INTERVAL '1 hour'),
('aa000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'c3000001-0000-0000-0000-000000000002', 'a1000001-0000-0000-0000-000000000010', 'update_content_calendar', 'Update Content Calendar', 'Add Q1 content items with deadlines and assignments to the content calendar', '{"items": 4, "month": "January", "team_assignments": true}', 'medium', true, 'pending', CURRENT_TIMESTAMP - INTERVAL '2 days');

-- ============================================
-- Context Memory (5 context entries)
-- ============================================
INSERT INTO assistant_context (id, organization_id, context_type, context_key, context_value, confidence, source, is_active)
VALUES
('c5000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'business_info', 'industry', 'B2B SaaS', 1.0, 'user_stated', true),
('c5000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'business_info', 'target_audience', 'Marketing managers and CMOs at mid-market companies', 1.0, 'user_stated', true),
('c5000001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', 'preference', 'content_tone', 'Professional but approachable', 0.9, 'inferred', true),
('c5000001-0000-0000-0000-000000000004', '11111111-1111-1111-1111-111111111111', 'decision', 'primary_channel', 'Organic search is the primary acquisition channel', 0.95, 'inferred', true),
('c5000001-0000-0000-0000-000000000005', '11111111-1111-1111-1111-111111111111', 'outcome', 'content_performance', 'Long-form guides (3000+ words) perform 2.5x better than short posts', 0.85, 'inferred', true);

-- ============================================
-- User Preferences (Default preferences)
-- ============================================
INSERT INTO assistant_preferences (id, user_id, organization_id, response_style, tone, auto_confirm_low_risk, show_reasoning, show_token_usage, preferred_metrics, notification_triggers, default_date_range)
VALUES
('a5000001-0000-0000-0000-000000000001', '22222222-2222-2222-2222-222222222222', '11111111-1111-1111-1111-111111111111', 'balanced', 'professional', false, true, false, '["organic_traffic", "keyword_rankings", "leads_captured"]', '["ranking_change", "traffic_anomaly", "goal_milestone"]', 'last_30_days');

-- ============================================
-- Suggestions (5 proactive suggestions including 2 alerts)
-- ============================================
INSERT INTO assistant_suggestions (id, organization_id, suggestion_type, category, title, content, priority, trigger_type, trigger_data, suggested_actions, status, expires_at, related_entity_type, related_entity_id)
VALUES
-- High-priority alert
('a6000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', 'alert', 'traffic', 'Unusual Traffic Drop Detected', 'Your organic traffic dropped 18% yesterday compared to the 7-day average. This may indicate indexing issues or algorithm changes.', 95, 'traffic_anomaly', '{"change_percentage": -18, "comparison_period": "7d_avg"}', '[{"label": "Check GSC for Issues", "action": "open_gsc"}, {"label": "Run Site Audit", "action": "run_audit"}]', 'pending', CURRENT_TIMESTAMP + INTERVAL '1 day', 'analytics', NULL),
-- High-priority alert
('a6000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', 'alert', 'competitor', 'Competitor Published Similar Content', 'Your competitor "CompetitorX" just published an article on "SaaS Marketing Strategies" - a keyword you''re targeting.', 85, 'competitor_activity', '{"competitor": "CompetitorX", "keyword": "saas marketing strategies"}', '[{"label": "View Competitor Article", "action": "view_competitor"}, {"label": "Accelerate Your Content", "action": "prioritize_content"}]', 'pending', CURRENT_TIMESTAMP + INTERVAL '3 days', 'competitor', NULL),
-- Recommendation
('a6000001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', 'recommendation', 'content', 'Refresh Outdated Content', 'You have 3 articles from 2023 that are still getting traffic but have declining rankings. Refreshing these could boost performance.', 70, 'content_decay', '{"articles_count": 3, "avg_decline": -12}', '[{"label": "View Articles", "action": "show_articles"}, {"label": "Schedule Refresh", "action": "schedule_refresh"}]', 'pending', CURRENT_TIMESTAMP + INTERVAL '7 days', 'content', NULL),
-- Insight
('a6000001-0000-0000-0000-000000000004', '11111111-1111-1111-1111-111111111111', 'insight', 'seo', 'New Keyword Opportunity Found', 'Based on your content and competitor analysis, "marketing automation for startups" is an emerging keyword with 1,500 monthly searches and low competition.', 65, 'keyword_opportunity', '{"keyword": "marketing automation for startups", "volume": 1500, "difficulty": "low"}', '[{"label": "Add to Target List", "action": "add_keyword"}, {"label": "Create Content Brief", "action": "create_brief"}]', 'pending', CURRENT_TIMESTAMP + INTERVAL '14 days', 'keyword', NULL),
-- Already acted suggestion
('a6000001-0000-0000-0000-000000000005', '11111111-1111-1111-1111-111111111111', 'recommendation', 'leads', 'Optimize Lead Capture Form', 'Your homepage form has a 2.1% conversion rate. Testing a shorter form could improve this.', 60, 'conversion_opportunity', '{"current_rate": 2.1, "benchmark": 3.5}', '[{"label": "A/B Test Form", "action": "create_experiment"}]', 'acted', NULL, 'form', NULL);

-- Update acted_at for the acted suggestion
UPDATE assistant_suggestions SET acted_at = CURRENT_TIMESTAMP - INTERVAL '3 days' WHERE id = 'a6000001-0000-0000-0000-000000000005';

-- ============================================
-- Feedback (3 feedback entries)
-- ============================================
INSERT INTO assistant_feedback (id, organization_id, user_id, conversation_id, message_id, feedback_type, rating, comment, is_processed)
VALUES
('af000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', 'c3000001-0000-0000-0000-000000000001', 'a1000001-0000-0000-0000-000000000002', 'helpful', 5, 'Great summary of SEO performance!', true),
('af000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', 'c3000001-0000-0000-0000-000000000001', 'a1000001-0000-0000-0000-000000000004', 'helpful', 4, 'Good keyword suggestions, would like more volume data', false),
('af000001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', 'c3000001-0000-0000-0000-000000000002', 'a1000001-0000-0000-0000-000000000008', 'helpful', 5, NULL, true);

-- ============================================
-- Token Usage (Last 7 days)
-- ============================================
INSERT INTO assistant_token_usage (id, organization_id, user_id, usage_date, model, input_tokens, output_tokens, total_tokens, message_count, estimated_cost_usd)
VALUES
('c8000001-0000-0000-0000-000000000001', '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', CURRENT_DATE - 6, 'claude-3-5-sonnet-20241022', 1200, 3500, 4700, 8, 0.0705),
('c8000001-0000-0000-0000-000000000002', '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', CURRENT_DATE - 5, 'claude-3-5-sonnet-20241022', 850, 2800, 3650, 6, 0.0548),
('c8000001-0000-0000-0000-000000000003', '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', CURRENT_DATE - 4, 'claude-3-5-sonnet-20241022', 1500, 4200, 5700, 10, 0.0855),
('c8000001-0000-0000-0000-000000000004', '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', CURRENT_DATE - 3, 'claude-3-5-sonnet-20241022', 980, 3100, 4080, 7, 0.0612),
('c8000001-0000-0000-0000-000000000005', '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', CURRENT_DATE - 2, 'claude-3-5-sonnet-20241022', 1100, 3800, 4900, 9, 0.0735),
('c8000001-0000-0000-0000-000000000006', '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', CURRENT_DATE - 1, 'claude-3-5-sonnet-20241022', 750, 2200, 2950, 5, 0.0443),
('c8000001-0000-0000-0000-000000000007', '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', CURRENT_DATE, 'claude-3-5-sonnet-20241022', 420, 1250, 1670, 3, 0.0251);
