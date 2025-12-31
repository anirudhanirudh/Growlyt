-- V8: Competitor Intelligence Schema
-- MOD-08: Comprehensive competitive analysis with monitoring, strategy insights, and market positioning
-- Author: Growlyt System
-- Date: 2024-12-27

-- ============================================
-- Custom Enum Types for Competitor Module
-- ============================================
-- Drop types if they exist (for idempotency in development)
DROP TYPE IF EXISTS competitor_status CASCADE;
DROP TYPE IF EXISTS company_size_estimate CASCADE;
DROP TYPE IF EXISTS alert_type CASCADE;
DROP TYPE IF EXISTS threshold_operator CASCADE;
DROP TYPE IF EXISTS alert_severity CASCADE;
DROP TYPE IF EXISTS content_gap_status CASCADE;
DROP TYPE IF EXISTS recommendation_type CASCADE;
DROP TYPE IF EXISTS recommendation_status CASCADE;
DROP TYPE IF EXISTS impact_level CASCADE;
DROP TYPE IF EXISTS overtake_plan_status CASCADE;
DROP TYPE IF EXISTS competitor_content_type CASCADE;

CREATE TYPE competitor_status AS ENUM ('ACTIVE', 'PAUSED', 'ARCHIVED');
CREATE TYPE company_size_estimate AS ENUM ('STARTUP', 'SMALL', 'MEDIUM', 'LARGE', 'ENTERPRISE');
CREATE TYPE alert_type AS ENUM ('CONTENT_PUBLISHED', 'RANKING_CHANGE', 'TRAFFIC_CHANGE', 'BACKLINK_ACQUIRED', 'NEW_COMPETITOR');
CREATE TYPE threshold_operator AS ENUM ('GT', 'LT', 'EQ', 'GTE', 'LTE', 'PCT_CHANGE');
CREATE TYPE alert_severity AS ENUM ('INFO', 'WARNING', 'CRITICAL');
CREATE TYPE content_gap_status AS ENUM ('IDENTIFIED', 'PLANNED', 'IN_PROGRESS', 'COMPLETED', 'DISMISSED');
CREATE TYPE recommendation_type AS ENUM ('CONTENT', 'SEO', 'BACKLINK', 'POSITIONING');
CREATE TYPE recommendation_status AS ENUM ('PENDING', 'ACCEPTED', 'IN_PROGRESS', 'COMPLETED', 'DISMISSED');
CREATE TYPE impact_level AS ENUM ('LOW', 'MEDIUM', 'HIGH');
CREATE TYPE overtake_plan_status AS ENUM ('DRAFT', 'ACTIVE', 'PAUSED', 'COMPLETED', 'ABANDONED');
CREATE TYPE competitor_content_type AS ENUM ('BLOG', 'LANDING_PAGE', 'PRODUCT', 'SERVICE', 'CASE_STUDY', 'OTHER');

-- ============================================
-- Competitor Profiles Table
-- ============================================
CREATE TABLE competitors (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Basic Info
    name VARCHAR(255) NOT NULL,
    domain VARCHAR(255) NOT NULL,
    logo_url VARCHAR(500),
    description TEXT,
    industry VARCHAR(100),
    estimated_size company_size_estimate,

    -- Tracking Configuration
    is_primary BOOLEAN DEFAULT FALSE,
    status competitor_status DEFAULT 'ACTIVE',
    tracking_started_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    last_analyzed_at TIMESTAMP WITH TIME ZONE,
    next_analysis_at TIMESTAMP WITH TIME ZONE,

    -- Metadata
    metadata JSONB DEFAULT '{}',

    -- Timestamps
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by UUID REFERENCES users(id) ON DELETE SET NULL,

    -- Unique constraint to prevent duplicate competitors per organization
    UNIQUE(organization_id, domain)
);

CREATE INDEX idx_competitors_org ON competitors(organization_id);
CREATE INDEX idx_competitors_domain ON competitors(domain);
CREATE INDEX idx_competitors_status ON competitors(organization_id, status);
CREATE INDEX idx_competitors_primary ON competitors(organization_id, is_primary) WHERE is_primary = TRUE;
CREATE INDEX idx_competitors_next_analysis ON competitors(next_analysis_at) WHERE status = 'ACTIVE';

CREATE TRIGGER update_competitors_updated_at
    BEFORE UPDATE ON competitors
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE competitors IS 'Tracked competitor profiles for competitive intelligence';
COMMENT ON COLUMN competitors.is_primary IS 'Indicates the main/primary competitor to focus on';
COMMENT ON COLUMN competitors.status IS 'ACTIVE for tracking, PAUSED to pause, ARCHIVED for soft delete';

-- ============================================
-- Competitor Metrics Snapshots Table
-- ============================================
CREATE TABLE competitor_metrics (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    competitor_id UUID NOT NULL REFERENCES competitors(id) ON DELETE CASCADE,

    -- Snapshot Date
    snapshot_date DATE NOT NULL,

    -- Traffic Metrics
    estimated_monthly_traffic BIGINT,
    traffic_change_percent DECIMAL(10,2),
    traffic_trend VARCHAR(10), -- up, down, stable

    -- Authority Metrics
    domain_authority INTEGER,
    domain_authority_change INTEGER,

    -- Keyword Metrics
    total_keywords INTEGER,
    top_10_keywords INTEGER,
    top_3_keywords INTEGER,
    keywords_gained INTEGER DEFAULT 0,
    keywords_lost INTEGER DEFAULT 0,

    -- Backlink Metrics
    total_backlinks BIGINT,
    referring_domains INTEGER,
    backlinks_gained INTEGER DEFAULT 0,
    backlinks_lost INTEGER DEFAULT 0,

    -- Content Metrics
    content_count INTEGER,
    content_published_this_week INTEGER DEFAULT 0,
    publishing_frequency DECIMAL(5,2), -- posts per week

    -- Social Metrics
    social_followers JSONB DEFAULT '{}', -- {"linkedin": 1000, "twitter": 500, "facebook": 2000}

    -- Advertising
    estimated_ad_spend DECIMAL(12,2),

    -- Metadata
    metadata JSONB DEFAULT '{}',

    -- Timestamps
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(competitor_id, snapshot_date)
);

CREATE INDEX idx_competitor_metrics_competitor ON competitor_metrics(competitor_id);
CREATE INDEX idx_competitor_metrics_date ON competitor_metrics(competitor_id, snapshot_date DESC);
CREATE INDEX idx_competitor_metrics_traffic ON competitor_metrics(competitor_id, estimated_monthly_traffic DESC);

COMMENT ON TABLE competitor_metrics IS 'Historical metrics snapshots for competitor trend analysis';
COMMENT ON COLUMN competitor_metrics.publishing_frequency IS 'Average posts per week based on recent content';

-- ============================================
-- Competitor Discovered Content Table
-- ============================================
CREATE TABLE competitor_content (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    competitor_id UUID NOT NULL REFERENCES competitors(id) ON DELETE CASCADE,

    -- Content Info
    url VARCHAR(2000) NOT NULL,
    title VARCHAR(500),
    meta_description TEXT,
    content_type competitor_content_type DEFAULT 'OTHER',
    word_count INTEGER,

    -- Performance
    published_at TIMESTAMP WITH TIME ZONE,
    discovered_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    estimated_traffic INTEGER,

    -- SEO Data
    top_keyword VARCHAR(255),
    keyword_count INTEGER,
    backlink_count INTEGER,

    -- Social Engagement
    social_shares JSONB DEFAULT '{}', -- {"linkedin": 50, "twitter": 100, "facebook": 200}

    -- Change Tracking
    content_hash VARCHAR(64),
    last_checked_at TIMESTAMP WITH TIME ZONE,
    has_changed BOOLEAN DEFAULT FALSE,

    -- Metadata
    metadata JSONB DEFAULT '{}',

    -- Timestamps
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(competitor_id, url)
);

CREATE INDEX idx_competitor_content_competitor ON competitor_content(competitor_id);
CREATE INDEX idx_competitor_content_type ON competitor_content(competitor_id, content_type);
CREATE INDEX idx_competitor_content_traffic ON competitor_content(competitor_id, estimated_traffic DESC);
CREATE INDEX idx_competitor_content_published ON competitor_content(competitor_id, published_at DESC);
CREATE INDEX idx_competitor_content_keyword ON competitor_content(competitor_id, top_keyword);

CREATE TRIGGER update_competitor_content_updated_at
    BEFORE UPDATE ON competitor_content
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE competitor_content IS 'Discovered competitor content with performance metrics';
COMMENT ON COLUMN competitor_content.content_hash IS 'Hash of content to detect changes on subsequent scans';

-- ============================================
-- Competitor Keyword Rankings Table
-- ============================================
CREATE TABLE competitor_keywords (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    competitor_id UUID NOT NULL REFERENCES competitors(id) ON DELETE CASCADE,

    -- Keyword Info
    keyword VARCHAR(500) NOT NULL,
    search_volume INTEGER,
    keyword_difficulty INTEGER,

    -- Position Data
    current_position INTEGER,
    previous_position INTEGER,
    position_change INTEGER,
    best_position INTEGER,
    worst_position INTEGER,
    ranking_url VARCHAR(2000),

    -- Comparison
    is_tracked BOOLEAN DEFAULT FALSE, -- user specifically tracking this keyword
    is_overlapping BOOLEAN DEFAULT FALSE, -- we also target this keyword
    our_position INTEGER, -- our position for this keyword (null if not ranking)

    -- Timestamps
    first_seen_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    last_updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    -- Metadata
    metadata JSONB DEFAULT '{}',

    UNIQUE(competitor_id, keyword)
);

CREATE INDEX idx_competitor_keywords_competitor ON competitor_keywords(competitor_id);
CREATE INDEX idx_competitor_keywords_position ON competitor_keywords(competitor_id, current_position);
CREATE INDEX idx_competitor_keywords_volume ON competitor_keywords(competitor_id, search_volume DESC);
CREATE INDEX idx_competitor_keywords_overlapping ON competitor_keywords(competitor_id, is_overlapping) WHERE is_overlapping = TRUE;
CREATE INDEX idx_competitor_keywords_tracked ON competitor_keywords(competitor_id, is_tracked) WHERE is_tracked = TRUE;
CREATE INDEX idx_competitor_keywords_keyword ON competitor_keywords(keyword);

COMMENT ON TABLE competitor_keywords IS 'Competitor keyword rankings with position tracking';
COMMENT ON COLUMN competitor_keywords.is_overlapping IS 'TRUE if our organization also targets this keyword';

-- ============================================
-- Competitor Backlinks Table
-- ============================================
CREATE TABLE competitor_backlinks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    competitor_id UUID NOT NULL REFERENCES competitors(id) ON DELETE CASCADE,

    -- Backlink Info
    source_url VARCHAR(2000) NOT NULL,
    source_domain VARCHAR(255) NOT NULL,
    target_url VARCHAR(2000),
    anchor_text VARCHAR(500),

    -- Quality Metrics
    domain_rating INTEGER,
    page_authority INTEGER,
    is_dofollow BOOLEAN DEFAULT TRUE,
    is_image_link BOOLEAN DEFAULT FALSE,

    -- Opportunity Analysis
    is_opportunity BOOLEAN DEFAULT FALSE, -- potential link opportunity for us
    opportunity_score INTEGER, -- 0-100
    we_have_link BOOLEAN DEFAULT FALSE, -- we also have link from this source

    -- Timestamps
    first_seen_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    last_seen_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    -- Metadata
    metadata JSONB DEFAULT '{}',

    UNIQUE(competitor_id, source_url, target_url)
);

CREATE INDEX idx_competitor_backlinks_competitor ON competitor_backlinks(competitor_id);
CREATE INDEX idx_competitor_backlinks_domain ON competitor_backlinks(competitor_id, source_domain);
CREATE INDEX idx_competitor_backlinks_opportunity ON competitor_backlinks(competitor_id, is_opportunity) WHERE is_opportunity = TRUE;
CREATE INDEX idx_competitor_backlinks_dr ON competitor_backlinks(competitor_id, domain_rating DESC);
CREATE INDEX idx_competitor_backlinks_source_domain ON competitor_backlinks(source_domain);

COMMENT ON TABLE competitor_backlinks IS 'Competitor backlink profiles for link opportunity discovery';
COMMENT ON COLUMN competitor_backlinks.is_opportunity IS 'TRUE if this is a viable link opportunity for us';

-- ============================================
-- Alert Configurations Table
-- ============================================
CREATE TABLE competitor_alerts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    competitor_id UUID REFERENCES competitors(id) ON DELETE CASCADE, -- null = applies to all competitors

    -- Alert Configuration
    alert_type alert_type NOT NULL,
    threshold_value DECIMAL(10,2), -- e.g., 10 for 10% change
    threshold_operator threshold_operator,

    -- Notification Settings
    is_enabled BOOLEAN DEFAULT TRUE,
    notify_email BOOLEAN DEFAULT TRUE,
    notify_in_app BOOLEAN DEFAULT TRUE,
    notify_slack BOOLEAN DEFAULT FALSE,
    slack_webhook_url TEXT,

    -- Timestamps
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_competitor_alerts_org ON competitor_alerts(organization_id);
CREATE INDEX idx_competitor_alerts_competitor ON competitor_alerts(competitor_id);
CREATE INDEX idx_competitor_alerts_enabled ON competitor_alerts(organization_id, is_enabled) WHERE is_enabled = TRUE;
CREATE INDEX idx_competitor_alerts_type ON competitor_alerts(organization_id, alert_type);

CREATE TRIGGER update_competitor_alerts_updated_at
    BEFORE UPDATE ON competitor_alerts
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE competitor_alerts IS 'Alert configurations for competitor monitoring';
COMMENT ON COLUMN competitor_alerts.competitor_id IS 'NULL means the alert applies to all competitors';

-- ============================================
-- Alert History Log Table
-- ============================================
CREATE TABLE competitor_alert_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    alert_id UUID REFERENCES competitor_alerts(id) ON DELETE SET NULL,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    competitor_id UUID REFERENCES competitors(id) ON DELETE SET NULL,

    -- Alert Info
    alert_type alert_type NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    severity alert_severity DEFAULT 'INFO',

    -- Alert Data
    data JSONB DEFAULT '{}', -- additional context data

    -- Status
    is_read BOOLEAN DEFAULT FALSE,
    read_at TIMESTAMP WITH TIME ZONE,
    is_actioned BOOLEAN DEFAULT FALSE,
    actioned_at TIMESTAMP WITH TIME ZONE,
    action_taken TEXT,

    -- Timestamps
    triggered_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_competitor_alert_history_org ON competitor_alert_history(organization_id);
CREATE INDEX idx_competitor_alert_history_competitor ON competitor_alert_history(competitor_id);
CREATE INDEX idx_competitor_alert_history_unread ON competitor_alert_history(organization_id, is_read) WHERE is_read = FALSE;
CREATE INDEX idx_competitor_alert_history_date ON competitor_alert_history(organization_id, triggered_at DESC);
CREATE INDEX idx_competitor_alert_history_type ON competitor_alert_history(organization_id, alert_type);

COMMENT ON TABLE competitor_alert_history IS 'Log of triggered competitor alerts';
COMMENT ON COLUMN competitor_alert_history.data IS 'JSON containing relevant data that triggered the alert';

-- ============================================
-- Content Gaps Table
-- ============================================
CREATE TABLE content_gaps (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Gap Info
    keyword VARCHAR(500) NOT NULL,
    search_volume INTEGER,
    keyword_difficulty INTEGER,
    search_intent VARCHAR(50), -- informational, commercial, transactional, navigational

    -- Competitor Coverage
    competitor_count INTEGER, -- how many competitors rank for this
    competitors_ranking JSONB DEFAULT '[]', -- [{"competitor_id": "uuid", "name": "Comp A", "position": 3}]
    top_competitor_id UUID REFERENCES competitors(id) ON DELETE SET NULL,
    top_competitor_position INTEGER,

    -- Our Status
    our_position INTEGER, -- null if we don't rank
    our_url VARCHAR(2000), -- our ranking URL if we rank

    -- Opportunity Analysis
    opportunity_score INTEGER, -- 0-100 calculated score
    opportunity_reason TEXT,
    recommended_action TEXT,
    estimated_traffic_potential INTEGER,
    content_age_factor DECIMAL(3,2) DEFAULT 1.0, -- multiplier based on competitor content age

    -- Status Tracking
    status content_gap_status DEFAULT 'IDENTIFIED',
    content_brief_id UUID, -- link to created content brief if actioned
    article_id UUID, -- link to created article if completed

    -- Timestamps
    discovered_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    status_changed_at TIMESTAMP WITH TIME ZONE,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(organization_id, keyword)
);

CREATE INDEX idx_content_gaps_org ON content_gaps(organization_id);
CREATE INDEX idx_content_gaps_opportunity ON content_gaps(organization_id, opportunity_score DESC);
CREATE INDEX idx_content_gaps_status ON content_gaps(organization_id, status);
CREATE INDEX idx_content_gaps_volume ON content_gaps(organization_id, search_volume DESC);
CREATE INDEX idx_content_gaps_difficulty ON content_gaps(organization_id, keyword_difficulty);
CREATE INDEX idx_content_gaps_keyword ON content_gaps(keyword);

CREATE TRIGGER update_content_gaps_updated_at
    BEFORE UPDATE ON content_gaps
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE content_gaps IS 'Identified content opportunities from competitor analysis';
COMMENT ON COLUMN content_gaps.opportunity_score IS 'Calculated score: (volume/1000) * (100-difficulty) * (1 + competitorCount*0.1) * ageFactor';

-- ============================================
-- Strategy Recommendations Table
-- ============================================
CREATE TABLE strategy_recommendations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    competitor_id UUID REFERENCES competitors(id) ON DELETE SET NULL,

    -- Recommendation Info
    recommendation_type recommendation_type NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    reasoning TEXT, -- why this recommendation was generated

    -- Impact Analysis
    expected_impact impact_level DEFAULT 'MEDIUM',
    effort_level impact_level DEFAULT 'MEDIUM',
    priority INTEGER DEFAULT 50, -- 0-100
    estimated_traffic_gain INTEGER,
    estimated_time_weeks INTEGER,

    -- Action Items
    action_items JSONB DEFAULT '[]', -- ["Create content brief", "Publish article"]
    related_keywords TEXT[] DEFAULT '{}',
    related_content_gap_ids UUID[] DEFAULT '{}',

    -- Status
    status recommendation_status DEFAULT 'PENDING',

    -- User Actions
    actioned_at TIMESTAMP WITH TIME ZONE,
    actioned_by UUID REFERENCES users(id) ON DELETE SET NULL,
    dismissed_at TIMESTAMP WITH TIME ZONE,
    dismissed_by UUID REFERENCES users(id) ON DELETE SET NULL,
    dismissed_reason TEXT,

    -- Timestamps
    generated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    expires_at TIMESTAMP WITH TIME ZONE, -- recommendations may expire

    -- Metadata
    metadata JSONB DEFAULT '{}'
);

CREATE INDEX idx_strategy_recommendations_org ON strategy_recommendations(organization_id);
CREATE INDEX idx_strategy_recommendations_status ON strategy_recommendations(organization_id, status);
CREATE INDEX idx_strategy_recommendations_priority ON strategy_recommendations(organization_id, priority DESC);
CREATE INDEX idx_strategy_recommendations_type ON strategy_recommendations(organization_id, recommendation_type);
CREATE INDEX idx_strategy_recommendations_competitor ON strategy_recommendations(competitor_id);
CREATE INDEX idx_strategy_recommendations_impact ON strategy_recommendations(organization_id, expected_impact);

COMMENT ON TABLE strategy_recommendations IS 'AI-generated strategy recommendations based on competitive analysis';
COMMENT ON COLUMN strategy_recommendations.priority IS '0-100 score based on impact/effort ratio';

-- ============================================
-- Competitor Overtake Plans Table
-- ============================================
CREATE TABLE overtake_plans (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    competitor_id UUID NOT NULL REFERENCES competitors(id) ON DELETE CASCADE,

    -- Plan Info
    title VARCHAR(255) NOT NULL,
    description TEXT,

    -- Current State Snapshot
    current_comparison JSONB NOT NULL, -- snapshot of metrics comparison when plan was created

    -- Target State
    target_metrics JSONB NOT NULL, -- goals to achieve
    estimated_timeline_weeks INTEGER,
    target_date DATE,

    -- Plan Details
    milestones JSONB DEFAULT '[]', -- [{week: 4, goal: "Match content volume", metrics: {}, completed: false}]
    action_plan JSONB DEFAULT '[]', -- [{phase: 1, title: "Content Sprint", duration: "Weeks 1-4", actions: []}]

    -- Status & Progress
    status overtake_plan_status DEFAULT 'DRAFT',
    progress_percentage INTEGER DEFAULT 0,
    current_milestone_index INTEGER DEFAULT 0,

    -- Timestamps
    generated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    started_at TIMESTAMP WITH TIME ZONE,
    paused_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    abandoned_at TIMESTAMP WITH TIME ZONE,
    last_progress_update TIMESTAMP WITH TIME ZONE,

    -- User Actions
    activated_by UUID REFERENCES users(id) ON DELETE SET NULL,

    -- Metadata
    metadata JSONB DEFAULT '{}'
);

CREATE INDEX idx_overtake_plans_org ON overtake_plans(organization_id);
CREATE INDEX idx_overtake_plans_competitor ON overtake_plans(competitor_id);
CREATE INDEX idx_overtake_plans_status ON overtake_plans(organization_id, status);
CREATE INDEX idx_overtake_plans_active ON overtake_plans(organization_id, status) WHERE status = 'ACTIVE';

COMMENT ON TABLE overtake_plans IS 'Action plans to overtake specific competitors';
COMMENT ON COLUMN overtake_plans.current_comparison IS 'Snapshot of us vs competitor metrics when plan was generated';
COMMENT ON COLUMN overtake_plans.milestones IS 'Phased milestones with progress tracking';

-- ============================================
-- Competitor Comparison Snapshots Table
-- ============================================
CREATE TABLE competitor_comparison_snapshots (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    competitor_id UUID NOT NULL REFERENCES competitors(id) ON DELETE CASCADE,

    -- Snapshot Date
    snapshot_date DATE NOT NULL,

    -- Our Metrics
    our_traffic BIGINT,
    our_keywords INTEGER,
    our_top_10_keywords INTEGER,
    our_domain_authority INTEGER,
    our_content_count INTEGER,
    our_backlinks BIGINT,

    -- Their Metrics
    their_traffic BIGINT,
    their_keywords INTEGER,
    their_top_10_keywords INTEGER,
    their_domain_authority INTEGER,
    their_content_count INTEGER,
    their_backlinks BIGINT,

    -- Differences (positive = we're ahead, negative = behind)
    traffic_diff BIGINT,
    traffic_diff_percent DECIMAL(10,2),
    keywords_diff INTEGER,
    keywords_diff_percent DECIMAL(10,2),
    authority_diff INTEGER,
    content_diff INTEGER,
    backlinks_diff BIGINT,

    -- Overall Position
    overall_position VARCHAR(20), -- 'ahead', 'behind', 'competitive'

    -- Metadata
    metadata JSONB DEFAULT '{}',

    -- Timestamps
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(organization_id, competitor_id, snapshot_date)
);

CREATE INDEX idx_comparison_snapshots_org ON competitor_comparison_snapshots(organization_id);
CREATE INDEX idx_comparison_snapshots_competitor ON competitor_comparison_snapshots(competitor_id);
CREATE INDEX idx_comparison_snapshots_date ON competitor_comparison_snapshots(organization_id, competitor_id, snapshot_date DESC);

COMMENT ON TABLE competitor_comparison_snapshots IS 'Historical comparison data between us and competitors';

-- ============================================
-- Market Position Summary Table
-- ============================================
CREATE TABLE market_position_summaries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Summary Date
    summary_date DATE NOT NULL,

    -- Share of Voice
    share_of_voice_percent DECIMAL(5,2),
    share_of_voice_keywords INTEGER,
    share_of_voice_rank INTEGER, -- our rank among competitors

    -- Content Velocity
    our_posts_per_week DECIMAL(5,2),
    avg_competitor_posts_per_week DECIMAL(5,2),
    content_velocity_rank INTEGER,

    -- Authority
    our_authority INTEGER,
    industry_avg_authority DECIMAL(5,2),
    authority_rank INTEGER,

    -- Traffic
    our_traffic BIGINT,
    total_market_traffic BIGINT,
    traffic_rank INTEGER,

    -- Overall
    overall_market_rank INTEGER,
    competitor_count INTEGER,

    -- Details
    competitor_rankings JSONB DEFAULT '[]', -- [{competitor_id, name, share_of_voice, rank}]

    -- Metadata
    metadata JSONB DEFAULT '{}',

    -- Timestamps
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(organization_id, summary_date)
);

CREATE INDEX idx_market_position_org ON market_position_summaries(organization_id);
CREATE INDEX idx_market_position_date ON market_position_summaries(organization_id, summary_date DESC);

COMMENT ON TABLE market_position_summaries IS 'Daily market position summary for the organization';

-- ============================================
-- Seed Default Alert Configurations
-- ============================================
-- Note: These will be created per organization on first access

-- ============================================
-- Helper Functions
-- ============================================

-- Function to calculate content gap opportunity score
CREATE OR REPLACE FUNCTION calculate_opportunity_score(
    p_volume INTEGER,
    p_difficulty INTEGER,
    p_competitor_count INTEGER,
    p_content_age_factor DECIMAL
) RETURNS INTEGER AS $$
DECLARE
    v_score DECIMAL;
BEGIN
    -- Formula: (volume/1000) * (100-difficulty) * (1 + competitorCount*0.1) * ageFactor
    v_score := (COALESCE(p_volume, 0)::DECIMAL / 1000.0)
             * (100 - COALESCE(p_difficulty, 50))
             * (1 + COALESCE(p_competitor_count, 0) * 0.1)
             * COALESCE(p_content_age_factor, 1.0);

    -- Normalize to 0-100
    v_score := GREATEST(0, LEAST(100, v_score));

    RETURN ROUND(v_score)::INTEGER;
END;
$$ LANGUAGE plpgsql IMMUTABLE;

COMMENT ON FUNCTION calculate_opportunity_score IS 'Calculates content gap opportunity score based on volume, difficulty, competitor coverage, and content age';
