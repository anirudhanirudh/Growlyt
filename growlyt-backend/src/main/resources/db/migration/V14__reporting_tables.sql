-- V14: Reporting & Analytics Command Center Schema
-- MOD-12: Unified analytics, reporting, transparency logging, and revenue attribution
-- Author: Growlyt System
-- Date: 2024-12-29

-- ============================================
-- Daily Analytics Snapshots
-- ============================================
CREATE TABLE analytics_snapshots (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    snapshot_date DATE NOT NULL,

    -- Traffic metrics
    total_visitors INTEGER DEFAULT 0,
    unique_visitors INTEGER DEFAULT 0,
    page_views INTEGER DEFAULT 0,
    avg_session_duration INTEGER, -- seconds
    bounce_rate DECIMAL(5,4),

    -- Traffic sources
    organic_visitors INTEGER DEFAULT 0,
    direct_visitors INTEGER DEFAULT 0,
    referral_visitors INTEGER DEFAULT 0,
    social_visitors INTEGER DEFAULT 0,
    paid_visitors INTEGER DEFAULT 0,

    -- SEO metrics
    total_keywords INTEGER DEFAULT 0,
    top_3_keywords INTEGER DEFAULT 0,
    top_10_keywords INTEGER DEFAULT 0,
    avg_position DECIMAL(6,2),
    impressions INTEGER DEFAULT 0,
    clicks INTEGER DEFAULT 0,
    ctr DECIMAL(5,4),

    -- Content metrics
    articles_published INTEGER DEFAULT 0,
    total_articles INTEGER DEFAULT 0,
    avg_content_score DECIMAL(5,2),

    -- Lead metrics
    leads_captured INTEGER DEFAULT 0,
    total_leads INTEGER DEFAULT 0,
    lead_conversion_rate DECIMAL(5,4),

    -- Engagement
    social_engagements INTEGER DEFAULT 0,
    email_opens INTEGER DEFAULT 0,
    email_clicks INTEGER DEFAULT 0,

    -- SEO health
    seo_health_score INTEGER,

    -- Calculated scores
    overall_health_score INTEGER, -- 0-100

    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(organization_id, snapshot_date)
);

CREATE INDEX idx_analytics_snapshots_org ON analytics_snapshots(organization_id);
CREATE INDEX idx_analytics_snapshots_date ON analytics_snapshots(organization_id, snapshot_date DESC);

COMMENT ON TABLE analytics_snapshots IS 'Daily aggregated analytics metrics for organization dashboard';
COMMENT ON COLUMN analytics_snapshots.overall_health_score IS 'Calculated score from 0-100 based on all metrics';

-- ============================================
-- Keyword Rankings History
-- ============================================
CREATE TABLE keyword_rankings_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    keyword_id UUID NOT NULL REFERENCES keywords(id) ON DELETE CASCADE,
    snapshot_date DATE NOT NULL,
    position INTEGER,
    previous_position INTEGER,
    position_change INTEGER,
    search_volume INTEGER,
    impressions INTEGER DEFAULT 0,
    clicks INTEGER DEFAULT 0,
    ctr DECIMAL(5,4),
    ranking_url VARCHAR(2000),
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(keyword_id, snapshot_date)
);

CREATE INDEX idx_keyword_rankings_history_org ON keyword_rankings_history(organization_id);
CREATE INDEX idx_keyword_rankings_history_keyword ON keyword_rankings_history(keyword_id);
CREATE INDEX idx_keyword_rankings_history_date ON keyword_rankings_history(keyword_id, snapshot_date DESC);

COMMENT ON TABLE keyword_rankings_history IS 'Daily keyword ranking snapshots for trend analysis';

-- ============================================
-- Content Performance Metrics
-- ============================================
CREATE TABLE content_metrics (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    article_id UUID NOT NULL REFERENCES articles(id) ON DELETE CASCADE,
    snapshot_date DATE NOT NULL,
    page_views INTEGER DEFAULT 0,
    unique_visitors INTEGER DEFAULT 0,
    avg_time_on_page INTEGER, -- seconds
    bounce_rate DECIMAL(5,4),
    scroll_depth DECIMAL(5,4),
    social_shares INTEGER DEFAULT 0,
    backlinks_count INTEGER DEFAULT 0,
    comments_count INTEGER DEFAULT 0,
    leads_generated INTEGER DEFAULT 0,
    revenue_attributed DECIMAL(12,2) DEFAULT 0,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(article_id, snapshot_date)
);

CREATE INDEX idx_content_metrics_org ON content_metrics(organization_id);
CREATE INDEX idx_content_metrics_article ON content_metrics(article_id);
CREATE INDEX idx_content_metrics_date ON content_metrics(article_id, snapshot_date DESC);

COMMENT ON TABLE content_metrics IS 'Daily content performance metrics per article';

-- ============================================
-- Business Goals
-- ============================================
CREATE TABLE goals (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    goal_type VARCHAR(50) NOT NULL, -- traffic, keywords, leads, revenue, content, engagement
    metric VARCHAR(100) NOT NULL, -- specific metric to track
    target_value DECIMAL(12,2) NOT NULL,
    current_value DECIMAL(12,2) DEFAULT 0,
    baseline_value DECIMAL(12,2) DEFAULT 0,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(30) DEFAULT 'active', -- active, achieved, missed, paused
    progress_percentage DECIMAL(5,2) DEFAULT 0,
    is_on_track BOOLEAN DEFAULT TRUE,
    projected_completion_date DATE,
    achieved_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by UUID REFERENCES users(id)
);

CREATE INDEX idx_goals_org ON goals(organization_id);
CREATE INDEX idx_goals_status ON goals(organization_id, status);
CREATE INDEX idx_goals_type ON goals(organization_id, goal_type);
CREATE INDEX idx_goals_end_date ON goals(end_date);

CREATE TRIGGER update_goals_timestamp
    BEFORE UPDATE ON goals
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE goals IS 'Business goals with progress tracking';
COMMENT ON COLUMN goals.goal_type IS 'Goal type: traffic, keywords, leads, revenue, content, engagement';
COMMENT ON COLUMN goals.is_on_track IS 'Whether current progress is on track to meet deadline';

-- ============================================
-- Goal Progress History
-- ============================================
CREATE TABLE goal_progress (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    goal_id UUID NOT NULL REFERENCES goals(id) ON DELETE CASCADE,
    recorded_date DATE NOT NULL,
    value DECIMAL(12,2) NOT NULL,
    progress_percentage DECIMAL(5,2),
    is_on_track BOOLEAN,
    notes TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(goal_id, recorded_date)
);

CREATE INDEX idx_goal_progress_goal ON goal_progress(goal_id);
CREATE INDEX idx_goal_progress_date ON goal_progress(goal_id, recorded_date DESC);

COMMENT ON TABLE goal_progress IS 'Historical goal progress data for tracking trends';

-- ============================================
-- Report Definitions/Templates
-- ============================================
CREATE TABLE reports (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    report_type VARCHAR(50) NOT NULL, -- weekly_summary, monthly_performance, quarterly_review, custom
    template_id VARCHAR(100), -- predefined template
    sections JSONB NOT NULL DEFAULT '[]', -- [{type: "traffic", config: {...}}]
    date_range_type VARCHAR(30), -- last_7_days, last_30_days, last_quarter, custom
    custom_start_date DATE,
    custom_end_date DATE,
    include_ai_insights BOOLEAN DEFAULT TRUE,
    include_recommendations BOOLEAN DEFAULT TRUE,
    branding JSONB DEFAULT '{}', -- logo, colors for white-label
    is_template BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by UUID REFERENCES users(id)
);

CREATE INDEX idx_reports_org ON reports(organization_id);
CREATE INDEX idx_reports_type ON reports(organization_id, report_type);
CREATE INDEX idx_reports_template ON reports(is_template) WHERE is_template = TRUE;

CREATE TRIGGER update_reports_timestamp
    BEFORE UPDATE ON reports
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE reports IS 'Report templates and definitions';
COMMENT ON COLUMN reports.sections IS 'JSON array of section definitions with type and config';
COMMENT ON COLUMN reports.branding IS 'White-label branding options: logo_url, primary_color, etc.';

-- ============================================
-- Scheduled Reports
-- ============================================
CREATE TABLE scheduled_reports (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    report_id UUID NOT NULL REFERENCES reports(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    schedule_type VARCHAR(30) NOT NULL, -- daily, weekly, monthly, quarterly
    schedule_day INTEGER, -- day of week (0-6) or day of month (1-31)
    schedule_time TIME DEFAULT '09:00:00',
    timezone VARCHAR(50) DEFAULT 'UTC',
    recipients JSONB NOT NULL DEFAULT '[]', -- [{email, name}]
    delivery_format VARCHAR(20) DEFAULT 'pdf', -- pdf, html, both
    is_active BOOLEAN DEFAULT TRUE,
    last_sent_at TIMESTAMP WITH TIME ZONE,
    next_send_at TIMESTAMP WITH TIME ZONE,
    retry_count INTEGER DEFAULT 0,
    max_retries INTEGER DEFAULT 3,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_scheduled_reports_org ON scheduled_reports(organization_id);
CREATE INDEX idx_scheduled_reports_next ON scheduled_reports(next_send_at) WHERE is_active = TRUE;
CREATE INDEX idx_scheduled_reports_report ON scheduled_reports(report_id);

CREATE TRIGGER update_scheduled_reports_timestamp
    BEFORE UPDATE ON scheduled_reports
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE scheduled_reports IS 'Scheduled report delivery configurations';
COMMENT ON COLUMN scheduled_reports.schedule_day IS 'For weekly: 0-6 (Sunday-Saturday), for monthly: 1-31';

-- ============================================
-- Report Delivery History
-- ============================================
CREATE TABLE report_deliveries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    scheduled_report_id UUID REFERENCES scheduled_reports(id) ON DELETE SET NULL,
    report_id UUID NOT NULL REFERENCES reports(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    generated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    file_url VARCHAR(500),
    file_size INTEGER,
    date_range_start DATE,
    date_range_end DATE,
    recipients JSONB,
    delivery_status VARCHAR(30) DEFAULT 'generated', -- generated, sending, sent, failed
    sent_at TIMESTAMP WITH TIME ZONE,
    error_message TEXT,
    retry_count INTEGER DEFAULT 0,
    metadata JSONB DEFAULT '{}'
);

CREATE INDEX idx_report_deliveries_org ON report_deliveries(organization_id);
CREATE INDEX idx_report_deliveries_report ON report_deliveries(report_id);
CREATE INDEX idx_report_deliveries_scheduled ON report_deliveries(scheduled_report_id);
CREATE INDEX idx_report_deliveries_date ON report_deliveries(organization_id, generated_at DESC);
CREATE INDEX idx_report_deliveries_status ON report_deliveries(delivery_status);

COMMENT ON TABLE report_deliveries IS 'History of generated and delivered reports';

-- ============================================
-- Transparency Log (Why We Did This)
-- ============================================
CREATE TABLE transparency_log (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    action_type VARCHAR(100) NOT NULL, -- content_published, keyword_targeted, seo_fix_applied, etc.
    action_title VARCHAR(255) NOT NULL,
    action_description TEXT NOT NULL,
    reasoning TEXT NOT NULL, -- data-driven explanation
    expected_outcome TEXT,
    actual_outcome TEXT,
    outcome_status VARCHAR(30) DEFAULT 'pending', -- pending, success, partial, failed
    outcome_measured_at TIMESTAMP WITH TIME ZONE,
    related_entity_type VARCHAR(50), -- article, keyword, page, campaign
    related_entity_id UUID,
    data_points JSONB DEFAULT '{}', -- supporting data
    performed_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by VARCHAR(50) DEFAULT 'system', -- system or user UUID
    metadata JSONB DEFAULT '{}'
);

CREATE INDEX idx_transparency_log_org ON transparency_log(organization_id);
CREATE INDEX idx_transparency_log_type ON transparency_log(organization_id, action_type);
CREATE INDEX idx_transparency_log_date ON transparency_log(organization_id, performed_at DESC);
CREATE INDEX idx_transparency_log_entity ON transparency_log(related_entity_type, related_entity_id);
CREATE INDEX idx_transparency_log_status ON transparency_log(outcome_status);

COMMENT ON TABLE transparency_log IS 'Audit log explaining all automated actions with reasoning';
COMMENT ON COLUMN transparency_log.reasoning IS 'Data-driven explanation of why action was taken';
COMMENT ON COLUMN transparency_log.data_points IS 'Supporting metrics and data that informed the decision';

-- ============================================
-- Revenue Attribution
-- ============================================
CREATE TABLE revenue_attribution (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    lead_id UUID REFERENCES leads(id) ON DELETE SET NULL,
    deal_id VARCHAR(255), -- from CRM
    deal_value DECIMAL(12,2) NOT NULL,
    deal_closed_at TIMESTAMP WITH TIME ZONE,
    attribution_model VARCHAR(30) DEFAULT 'first_touch', -- first_touch, last_touch, linear, time_decay
    touchpoints JSONB NOT NULL DEFAULT '[]', -- [{type, entity_id, timestamp, weight}]
    first_touch_content_id UUID REFERENCES articles(id) ON DELETE SET NULL,
    last_touch_content_id UUID REFERENCES articles(id) ON DELETE SET NULL,
    attributed_content JSONB DEFAULT '[]', -- [{article_id, weight, value}]
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_revenue_attribution_org ON revenue_attribution(organization_id);
CREATE INDEX idx_revenue_attribution_lead ON revenue_attribution(lead_id);
CREATE INDEX idx_revenue_attribution_date ON revenue_attribution(organization_id, deal_closed_at DESC);
CREATE INDEX idx_revenue_attribution_first_touch ON revenue_attribution(first_touch_content_id);
CREATE INDEX idx_revenue_attribution_last_touch ON revenue_attribution(last_touch_content_id);
CREATE INDEX idx_revenue_attribution_model ON revenue_attribution(attribution_model);

COMMENT ON TABLE revenue_attribution IS 'Revenue attribution to content with multiple attribution models';
COMMENT ON COLUMN revenue_attribution.touchpoints IS 'Array of touchpoint interactions: [{type, entity_id, timestamp, weight}]';
COMMENT ON COLUMN revenue_attribution.attributed_content IS 'Content attribution breakdown: [{article_id, weight, value}]';

-- ============================================
-- AI Insights Cache
-- ============================================
CREATE TABLE ai_insights (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    insight_type VARCHAR(50) NOT NULL, -- positive, opportunity, warning, critical
    insight_category VARCHAR(50) NOT NULL, -- traffic, seo, content, leads, revenue
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    action_text VARCHAR(255),
    action_url VARCHAR(500),
    related_entity_type VARCHAR(50),
    related_entity_id UUID,
    priority INTEGER DEFAULT 50, -- 1-100, higher = more important
    is_dismissed BOOLEAN DEFAULT FALSE,
    dismissed_at TIMESTAMP WITH TIME ZONE,
    dismissed_by UUID REFERENCES users(id),
    expires_at TIMESTAMP WITH TIME ZONE,
    data_snapshot JSONB DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_ai_insights_org ON ai_insights(organization_id);
CREATE INDEX idx_ai_insights_type ON ai_insights(insight_type);
CREATE INDEX idx_ai_insights_category ON ai_insights(insight_category);
CREATE INDEX idx_ai_insights_active ON ai_insights(organization_id, is_dismissed, expires_at);
CREATE INDEX idx_ai_insights_priority ON ai_insights(priority DESC);

COMMENT ON TABLE ai_insights IS 'Cached AI-generated insights for dashboard display';
COMMENT ON COLUMN ai_insights.priority IS 'Higher priority insights shown first (1-100)';

-- ============================================
-- Dashboard Cache for Performance
-- ============================================
CREATE TABLE dashboard_cache (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    cache_key VARCHAR(100) NOT NULL,
    cache_data JSONB NOT NULL,
    period_start DATE,
    period_end DATE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(organization_id, cache_key)
);

CREATE INDEX idx_dashboard_cache_org ON dashboard_cache(organization_id);
CREATE INDEX idx_dashboard_cache_key ON dashboard_cache(cache_key);
CREATE INDEX idx_dashboard_cache_expires ON dashboard_cache(expires_at);

COMMENT ON TABLE dashboard_cache IS 'Cache for expensive dashboard queries to ensure < 2s load time';

-- ============================================
-- Create Functions for Analytics Aggregation
-- ============================================

-- Function to calculate overall health score
CREATE OR REPLACE FUNCTION calculate_health_score(
    traffic_growth DECIMAL,
    seo_score INTEGER,
    content_score INTEGER,
    lead_conversion DECIMAL
) RETURNS INTEGER AS $$
DECLARE
    score DECIMAL;
BEGIN
    -- Weight: Traffic 30%, SEO 30%, Content 20%, Leads 20%
    score := (
        COALESCE(LEAST(GREATEST(traffic_growth + 50, 0), 100) * 0.30, 15) +
        COALESCE(seo_score * 0.30, 15) +
        COALESCE(content_score * 0.20, 10) +
        COALESCE(LEAST(lead_conversion * 1000, 100) * 0.20, 10)
    );
    RETURN LEAST(GREATEST(ROUND(score), 0), 100);
END;
$$ LANGUAGE plpgsql IMMUTABLE;

-- Function to determine if goal is on track
CREATE OR REPLACE FUNCTION is_goal_on_track(
    start_date DATE,
    end_date DATE,
    baseline_value DECIMAL,
    target_value DECIMAL,
    current_value DECIMAL
) RETURNS BOOLEAN AS $$
DECLARE
    total_days INTEGER;
    elapsed_days INTEGER;
    expected_progress DECIMAL;
    actual_progress DECIMAL;
BEGIN
    total_days := end_date - start_date;
    elapsed_days := CURRENT_DATE - start_date;

    IF total_days <= 0 OR elapsed_days < 0 THEN
        RETURN TRUE;
    END IF;

    expected_progress := (elapsed_days::DECIMAL / total_days) * (target_value - baseline_value);
    actual_progress := current_value - baseline_value;

    -- On track if actual progress is at least 80% of expected
    RETURN actual_progress >= (expected_progress * 0.8);
END;
$$ LANGUAGE plpgsql IMMUTABLE;

-- ============================================
-- Seed Default Report Templates
-- ============================================
INSERT INTO reports (
    id,
    organization_id,
    name,
    description,
    report_type,
    template_id,
    sections,
    date_range_type,
    include_ai_insights,
    include_recommendations,
    is_template,
    created_by
) VALUES
    (
        gen_random_uuid(),
        (SELECT id FROM organizations LIMIT 1),
        'Weekly Performance Summary',
        'High-level weekly overview of key marketing metrics',
        'weekly_summary',
        'weekly_default',
        '[{"type": "executive_summary", "config": {}}, {"type": "traffic_overview", "config": {"includeBySource": true}}, {"type": "seo_highlights", "config": {"topKeywords": 10}}, {"type": "content_highlights", "config": {"topContent": 5}}, {"type": "lead_summary", "config": {}}, {"type": "ai_recommendations", "config": {"limit": 3}}]'::jsonb,
        'last_7_days',
        TRUE,
        TRUE,
        TRUE,
        NULL
    ),
    (
        gen_random_uuid(),
        (SELECT id FROM organizations LIMIT 1),
        'Monthly Performance Report',
        'Comprehensive monthly marketing performance analysis',
        'monthly_performance',
        'monthly_default',
        '[{"type": "executive_summary", "config": {}}, {"type": "traffic_overview", "config": {"includeBySource": true, "includeGeographic": true}}, {"type": "seo_performance", "config": {"topKeywords": 20}}, {"type": "content_performance", "config": {"topContent": 10}}, {"type": "lead_analysis", "config": {}}, {"type": "goal_progress", "config": {}}, {"type": "ai_recommendations", "config": {"limit": 5}}]'::jsonb,
        'last_30_days',
        TRUE,
        TRUE,
        TRUE,
        NULL
    ),
    (
        gen_random_uuid(),
        (SELECT id FROM organizations LIMIT 1),
        'Quarterly Business Review',
        'In-depth quarterly analysis with strategic recommendations',
        'quarterly_review',
        'quarterly_default',
        '[{"type": "executive_summary", "config": {"detailed": true}}, {"type": "traffic_overview", "config": {"includeBySource": true, "includeGeographic": true, "includeTrends": true}}, {"type": "seo_performance", "config": {"topKeywords": 50, "includeHistory": true}}, {"type": "content_performance", "config": {"topContent": 20, "includeROI": true}}, {"type": "lead_analysis", "config": {"includeJourney": true}}, {"type": "revenue_attribution", "config": {}}, {"type": "goal_progress", "config": {"includeHistory": true}}, {"type": "transparency_highlights", "config": {"limit": 10}}, {"type": "ai_recommendations", "config": {"limit": 10, "strategic": true}}]'::jsonb,
        'last_quarter',
        TRUE,
        TRUE,
        TRUE,
        NULL
    )
ON CONFLICT DO NOTHING;
