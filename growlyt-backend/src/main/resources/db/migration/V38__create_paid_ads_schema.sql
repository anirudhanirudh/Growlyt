-- =====================================================
-- MOD-20: AI-Powered Paid Ads Manager - Database Schema
-- =====================================================
-- This migration creates all tables required for the paid ads module
-- including campaigns, ad sets, ads, audiences, creatives, and analytics

-- =====================================================
-- Ad platform connections (OAuth)
-- =====================================================
CREATE TABLE IF NOT EXISTS ad_platform_connections (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Platform Info (GOOGLE_ADS, META, LINKEDIN, TWITTER, TIKTOK)
    platform VARCHAR(50) NOT NULL,
    account_id VARCHAR(255) NOT NULL,
    account_name VARCHAR(255),

    -- Authentication
    access_token TEXT,
    refresh_token TEXT,
    token_expires_at TIMESTAMP WITH TIME ZONE,

    -- Configuration
    currency VARCHAR(10) DEFAULT 'USD',
    timezone VARCHAR(100),
    is_mcc BOOLEAN DEFAULT FALSE,
    parent_account_id VARCHAR(255),

    -- Status
    is_connected BOOLEAN DEFAULT TRUE,
    last_synced_at TIMESTAMP WITH TIME ZONE,
    sync_error TEXT,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(organization_id, platform, account_id)
);

CREATE INDEX idx_ad_platform_connections_org ON ad_platform_connections(organization_id);
CREATE INDEX idx_ad_platform_connections_platform ON ad_platform_connections(platform);

-- =====================================================
-- Ad campaigns table
-- =====================================================
CREATE TABLE IF NOT EXISTS ad_campaigns (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    connection_id UUID REFERENCES ad_platform_connections(id) ON DELETE SET NULL,

    -- Platform Reference (GOOGLE_ADS, META, LINKEDIN, TWITTER, TIKTOK)
    platform VARCHAR(50) NOT NULL,
    platform_campaign_id VARCHAR(255),

    -- Campaign Info
    name VARCHAR(500) NOT NULL,
    -- Objective: AWARENESS, TRAFFIC, ENGAGEMENT, LEADS, CONVERSIONS, SALES
    objective VARCHAR(50) NOT NULL,
    description TEXT,

    -- Budget
    daily_budget DECIMAL(12,2),
    lifetime_budget DECIMAL(12,2),
    budget_type VARCHAR(50) DEFAULT 'DAILY',

    -- Schedule
    start_date DATE,
    end_date DATE,
    schedule_config JSONB DEFAULT '{}',

    -- Bidding (MANUAL_CPC, MAXIMIZE_CLICKS, MAXIMIZE_CONVERSIONS, TARGET_CPA, TARGET_ROAS, LOWEST_COST)
    bid_strategy VARCHAR(50) NOT NULL,
    target_cpa DECIMAL(12,2),
    target_roas DECIMAL(6,2),
    bid_cap DECIMAL(12,2),

    -- Targeting (campaign level)
    locations JSONB DEFAULT '[]',
    languages TEXT[],
    devices TEXT[],

    -- Status (DRAFT, PENDING_REVIEW, ACTIVE, PAUSED, COMPLETED, REJECTED)
    status VARCHAR(50) DEFAULT 'DRAFT',
    approval_status VARCHAR(100),
    rejection_reason TEXT,

    -- Performance (aggregated)
    total_spend DECIMAL(12,2) DEFAULT 0,
    total_impressions BIGINT DEFAULT 0,
    total_clicks BIGINT DEFAULT 0,
    total_conversions DECIMAL(12,2) DEFAULT 0,
    total_revenue DECIMAL(12,2) DEFAULT 0,

    -- AI Insights
    ai_recommendations JSONB DEFAULT '[]',
    optimization_score INTEGER,
    last_optimized_at TIMESTAMP WITH TIME ZONE,

    -- Metadata
    tags TEXT[],
    created_by UUID REFERENCES users(id),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_ad_campaigns_org ON ad_campaigns(organization_id);
CREATE INDEX idx_ad_campaigns_platform ON ad_campaigns(platform);
CREATE INDEX idx_ad_campaigns_status ON ad_campaigns(status);
CREATE INDEX idx_ad_campaigns_connection ON ad_campaigns(connection_id);

-- =====================================================
-- Ad audiences table
-- =====================================================
CREATE TABLE IF NOT EXISTS ad_audiences (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Audience Info
    name VARCHAR(255) NOT NULL,
    description TEXT,
    -- Type: CUSTOM, LOOKALIKE, SAVED, INTEREST
    audience_type VARCHAR(100) NOT NULL,

    -- Size Estimate
    estimated_size_min BIGINT,
    estimated_size_max BIGINT,

    -- Configuration
    targeting_config JSONB NOT NULL DEFAULT '{}',

    -- Demographics
    age_min INTEGER,
    age_max INTEGER,
    genders TEXT[],

    -- Interests & Behaviors
    interests JSONB DEFAULT '[]',
    behaviors JSONB DEFAULT '[]',
    job_titles JSONB DEFAULT '[]',
    industries JSONB DEFAULT '[]',

    -- Custom Audience (for retargeting)
    source_type VARCHAR(100),
    source_config JSONB DEFAULT '{}',

    -- Lookalike
    source_audience_id UUID REFERENCES ad_audiences(id),
    lookalike_percentage INTEGER,

    -- Platform References
    platform_audience_ids JSONB DEFAULT '{}',

    -- Usage
    use_count INTEGER DEFAULT 0,
    last_used_at TIMESTAMP WITH TIME ZONE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_ad_audiences_org ON ad_audiences(organization_id);
CREATE INDEX idx_ad_audiences_type ON ad_audiences(audience_type);

-- =====================================================
-- Ad sets / Ad groups table
-- =====================================================
CREATE TABLE IF NOT EXISTS ad_sets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campaign_id UUID NOT NULL REFERENCES ad_campaigns(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Platform Reference
    platform_adset_id VARCHAR(255),

    -- Ad Set Info
    name VARCHAR(500) NOT NULL,

    -- Budget (if ad set level)
    daily_budget DECIMAL(12,2),
    lifetime_budget DECIMAL(12,2),

    -- Bidding
    bid_amount DECIMAL(12,2),

    -- Targeting
    audience_id UUID REFERENCES ad_audiences(id),
    targeting_config JSONB DEFAULT '{}',

    -- Placements (Meta specific)
    placements JSONB DEFAULT '[]',
    placement_type VARCHAR(50) DEFAULT 'AUTOMATIC',

    -- Keywords (Google specific)
    keywords JSONB DEFAULT '[]',
    negative_keywords JSONB DEFAULT '[]',

    -- Schedule
    start_date DATE,
    end_date DATE,

    -- Status (DRAFT, PENDING_REVIEW, ACTIVE, PAUSED, COMPLETED, REJECTED)
    status VARCHAR(50) DEFAULT 'DRAFT',

    -- Performance
    total_spend DECIMAL(12,2) DEFAULT 0,
    total_impressions BIGINT DEFAULT 0,
    total_clicks BIGINT DEFAULT 0,
    total_conversions DECIMAL(12,2) DEFAULT 0,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_ad_sets_campaign ON ad_sets(campaign_id);
CREATE INDEX idx_ad_sets_org ON ad_sets(organization_id);
CREATE INDEX idx_ad_sets_audience ON ad_sets(audience_id);
CREATE INDEX idx_ad_sets_status ON ad_sets(status);

-- =====================================================
-- Ad creatives table
-- =====================================================
CREATE TABLE IF NOT EXISTS ad_creatives (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Creative Info
    name VARCHAR(500) NOT NULL,
    -- Type: IMAGE, VIDEO, CAROUSEL, HTML5, RESPONSIVE
    creative_type VARCHAR(100) NOT NULL,

    -- Content
    primary_text TEXT,
    headline VARCHAR(255),
    description TEXT,

    -- Media
    image_url TEXT,
    video_url TEXT,
    thumbnail_url TEXT,
    carousel_cards JSONB DEFAULT '[]',

    -- Specifications
    dimensions VARCHAR(50),
    aspect_ratio VARCHAR(20),
    file_size_bytes BIGINT,
    duration_seconds INTEGER,

    -- AI Generation
    ai_generated BOOLEAN DEFAULT FALSE,
    generation_prompt TEXT,
    generation_config JSONB DEFAULT '{}',
    source_article_id UUID REFERENCES articles(id),

    -- Testing
    test_group VARCHAR(50),
    performance_score INTEGER,

    -- Usage
    use_count INTEGER DEFAULT 0,
    platforms_used TEXT[],

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_ad_creatives_org ON ad_creatives(organization_id);
CREATE INDEX idx_ad_creatives_type ON ad_creatives(creative_type);

-- =====================================================
-- Ads table
-- =====================================================
CREATE TABLE IF NOT EXISTS ads (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ad_set_id UUID NOT NULL REFERENCES ad_sets(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Platform Reference
    platform_ad_id VARCHAR(255),

    -- Ad Info
    name VARCHAR(500) NOT NULL,
    -- Format: SEARCH, DISPLAY, VIDEO, CAROUSEL, SINGLE_IMAGE, STORY, RESPONSIVE
    ad_format VARCHAR(50) NOT NULL,

    -- Creative Reference
    creative_id UUID REFERENCES ad_creatives(id),

    -- Headlines (Google RSA, Meta)
    headlines JSONB DEFAULT '[]',

    -- Descriptions
    descriptions JSONB DEFAULT '[]',

    -- URLs
    final_url TEXT,
    display_url VARCHAR(255),
    tracking_url TEXT,

    -- Call to Action (LEARN_MORE, SIGN_UP, SHOP_NOW, etc.)
    cta_type VARCHAR(100),

    -- Status (DRAFT, PENDING_REVIEW, ACTIVE, PAUSED, COMPLETED, REJECTED)
    status VARCHAR(50) DEFAULT 'DRAFT',
    approval_status VARCHAR(100),
    rejection_reason TEXT,

    -- Performance
    impressions BIGINT DEFAULT 0,
    clicks BIGINT DEFAULT 0,
    spend DECIMAL(12,2) DEFAULT 0,
    conversions DECIMAL(12,2) DEFAULT 0,
    ctr DECIMAL(8,6),
    cpc DECIMAL(12,4),
    cpa DECIMAL(12,2),
    roas DECIMAL(8,4),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_ads_adset ON ads(ad_set_id);
CREATE INDEX idx_ads_org ON ads(organization_id);
CREATE INDEX idx_ads_status ON ads(status);
CREATE INDEX idx_ads_creative ON ads(creative_id);

-- =====================================================
-- Ad performance history (daily snapshots)
-- =====================================================
CREATE TABLE IF NOT EXISTS ad_performance_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    campaign_id UUID REFERENCES ad_campaigns(id) ON DELETE CASCADE,
    ad_set_id UUID REFERENCES ad_sets(id) ON DELETE CASCADE,
    ad_id UUID REFERENCES ads(id) ON DELETE CASCADE,

    -- Date and Platform
    date DATE NOT NULL,
    platform VARCHAR(50) NOT NULL,

    -- Core Metrics
    impressions BIGINT DEFAULT 0,
    clicks BIGINT DEFAULT 0,
    spend DECIMAL(12,2) DEFAULT 0,
    conversions DECIMAL(12,2) DEFAULT 0,
    conversion_value DECIMAL(12,2) DEFAULT 0,

    -- Calculated Metrics
    ctr DECIMAL(8,6),
    cpc DECIMAL(12,4),
    cpm DECIMAL(12,4),
    cpa DECIMAL(12,2),
    roas DECIMAL(8,4),

    -- Engagement (Social)
    likes INTEGER DEFAULT 0,
    shares INTEGER DEFAULT 0,
    comments INTEGER DEFAULT 0,
    video_views INTEGER DEFAULT 0,
    video_completions INTEGER DEFAULT 0,

    -- Reach
    reach BIGINT DEFAULT 0,
    frequency DECIMAL(6,2),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE UNIQUE INDEX idx_ad_perf_unique ON ad_performance_history(
    date, platform,
    COALESCE(campaign_id, '00000000-0000-0000-0000-000000000000'::uuid),
    COALESCE(ad_set_id, '00000000-0000-0000-0000-000000000000'::uuid),
    COALESCE(ad_id, '00000000-0000-0000-0000-000000000000'::uuid)
);

CREATE INDEX idx_ad_perf_org ON ad_performance_history(organization_id);
CREATE INDEX idx_ad_perf_date ON ad_performance_history(date);
CREATE INDEX idx_ad_perf_campaign ON ad_performance_history(campaign_id);
CREATE INDEX idx_ad_perf_adset ON ad_performance_history(ad_set_id);
CREATE INDEX idx_ad_perf_ad ON ad_performance_history(ad_id);

-- =====================================================
-- Ad spend tracking (daily aggregates)
-- =====================================================
CREATE TABLE IF NOT EXISTS ad_spend_daily (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Date and Platform
    date DATE NOT NULL,
    platform VARCHAR(50) NOT NULL,

    -- Spend
    spend DECIMAL(12,2) NOT NULL,
    budget DECIMAL(12,2),

    -- Metrics
    impressions BIGINT DEFAULT 0,
    clicks BIGINT DEFAULT 0,
    conversions DECIMAL(12,2) DEFAULT 0,
    revenue DECIMAL(12,2) DEFAULT 0,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(organization_id, date, platform)
);

CREATE INDEX idx_ad_spend_org ON ad_spend_daily(organization_id);
CREATE INDEX idx_ad_spend_date ON ad_spend_daily(date);

-- =====================================================
-- Competitor ads tracking
-- =====================================================
CREATE TABLE IF NOT EXISTS competitor_ads (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    competitor_id UUID REFERENCES competitors(id),

    -- Ad Info
    platform VARCHAR(50) NOT NULL,
    ad_url TEXT,

    -- Creative
    headline TEXT,
    description TEXT,
    image_url TEXT,
    video_url TEXT,

    -- Targeting Insights
    estimated_audience JSONB DEFAULT '{}',

    -- Activity
    first_seen_at TIMESTAMP WITH TIME ZONE,
    last_seen_at TIMESTAMP WITH TIME ZONE,
    is_active BOOLEAN DEFAULT TRUE,

    -- Analysis
    estimated_spend_daily DECIMAL(12,2),
    engagement_estimate VARCHAR(50),
    creative_score INTEGER,

    -- Tags
    ad_type VARCHAR(100),
    themes TEXT[],

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_competitor_ads_org ON competitor_ads(organization_id);
CREATE INDEX idx_competitor_ads_competitor ON competitor_ads(competitor_id);
CREATE INDEX idx_competitor_ads_platform ON competitor_ads(platform);

-- =====================================================
-- Bid optimization rules
-- =====================================================
CREATE TABLE IF NOT EXISTS bid_optimization_rules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    campaign_id UUID REFERENCES ad_campaigns(id) ON DELETE CASCADE,

    -- Rule Info
    name VARCHAR(255) NOT NULL,
    description TEXT,

    -- Conditions
    metric VARCHAR(100) NOT NULL,
    operator VARCHAR(50) NOT NULL,
    threshold_value DECIMAL(12,4),
    threshold_value_max DECIMAL(12,4),

    -- Actions (INCREASE_BID, DECREASE_BID, PAUSE, ENABLE)
    action_type VARCHAR(100) NOT NULL,
    action_value DECIMAL(6,2),
    action_cap DECIMAL(12,2),

    -- Timing
    evaluation_window_days INTEGER DEFAULT 7,
    min_data_threshold INTEGER DEFAULT 100,

    -- Status
    is_active BOOLEAN DEFAULT TRUE,
    last_triggered_at TIMESTAMP WITH TIME ZONE,
    trigger_count INTEGER DEFAULT 0,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_bid_rules_org ON bid_optimization_rules(organization_id);
CREATE INDEX idx_bid_rules_campaign ON bid_optimization_rules(campaign_id);

-- =====================================================
-- AI Ad Provider Configuration
-- =====================================================
CREATE TABLE IF NOT EXISTS ai_ad_providers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID REFERENCES organizations(id) ON DELETE CASCADE,

    -- Provider Info
    name VARCHAR(255) NOT NULL,
    -- Type: AD_COPY_LLM, AD_IMAGE, AD_VIDEO
    provider_type VARCHAR(50) NOT NULL,
    -- Code: GROQ, POLLINATIONS, OPENAI, TOGETHER_AI, IDEOGRAM, MOD18_VIDEO
    provider_code VARCHAR(100) NOT NULL,

    -- Tier: FREE, PAY_PER_USE, SELF_HOSTED
    tier VARCHAR(50) NOT NULL DEFAULT 'FREE',
    cost_per_request DECIMAL(10,6),
    free_requests_monthly INTEGER DEFAULT 0,
    requests_used_this_month INTEGER DEFAULT 0,

    -- API Configuration
    api_key_encrypted TEXT,
    api_endpoint TEXT,
    model_name VARCHAR(255),
    additional_config JSONB DEFAULT '{}',

    -- Self-Hosted Configuration
    is_self_hosted BOOLEAN DEFAULT FALSE,
    self_hosted_endpoint TEXT,

    -- Provider Capabilities
    quality_score INTEGER DEFAULT 80,
    avg_latency_ms INTEGER,
    supported_sizes TEXT[],
    supported_styles TEXT[],

    -- Failover
    priority INTEGER DEFAULT 1,
    is_enabled BOOLEAN DEFAULT TRUE,
    is_fallback BOOLEAN DEFAULT FALSE,
    fallback_provider_id UUID REFERENCES ai_ad_providers(id),

    -- Usage Tracking
    total_requests INTEGER DEFAULT 0,
    total_cost_usd DECIMAL(10,4) DEFAULT 0,
    last_used_at TIMESTAMP WITH TIME ZONE,
    last_error TEXT,
    error_count INTEGER DEFAULT 0,
    health_status VARCHAR(50) DEFAULT 'UNKNOWN',

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_ai_ad_providers_org ON ai_ad_providers(organization_id);
CREATE INDEX idx_ai_ad_providers_type ON ai_ad_providers(provider_type);
CREATE INDEX idx_ai_ad_providers_code ON ai_ad_providers(provider_code);
CREATE INDEX idx_ai_ad_providers_tier ON ai_ad_providers(tier);

-- =====================================================
-- Seed Default FREE Providers (System-wide)
-- =====================================================
INSERT INTO ai_ad_providers (
    id, organization_id, name, provider_type, provider_code, tier,
    cost_per_request, is_self_hosted, quality_score, avg_latency_ms,
    priority, is_enabled, is_fallback, api_endpoint, model_name
) VALUES
-- LLM Providers for Ad Copy
(gen_random_uuid(), NULL, 'Groq - Llama 3.2 70B', 'AD_COPY_LLM', 'GROQ', 'FREE',
    0, FALSE, 92, 500, 1, TRUE, FALSE,
    'https://api.groq.com/openai/v1/chat/completions', 'llama-3.2-70b-versatile'),

(gen_random_uuid(), NULL, 'Together AI - Llama 3.1', 'AD_COPY_LLM', 'TOGETHER_AI', 'FREE',
    0, FALSE, 90, 800, 2, TRUE, TRUE,
    'https://api.together.xyz/v1/chat/completions', 'meta-llama/Llama-3.1-70B-Instruct-Turbo'),

(gen_random_uuid(), NULL, 'OpenAI GPT-4 Turbo', 'AD_COPY_LLM', 'OPENAI', 'PAY_PER_USE',
    0.01, FALSE, 95, 1000, 10, TRUE, FALSE,
    'https://api.openai.com/v1/chat/completions', 'gpt-4-turbo-preview'),

-- Image Providers for Ad Creatives
(gen_random_uuid(), NULL, 'Pollinations - Flux', 'AD_IMAGE', 'POLLINATIONS', 'FREE',
    0, FALSE, 88, 5000, 1, TRUE, FALSE,
    'https://image.pollinations.ai/prompt/', 'flux'),

(gen_random_uuid(), NULL, 'Together AI - FLUX.1-schnell', 'AD_IMAGE', 'TOGETHER_AI_IMAGE', 'FREE',
    0, FALSE, 90, 3000, 2, TRUE, TRUE,
    'https://api.together.xyz/v1/images/generations', 'black-forest-labs/FLUX.1-schnell-Free'),

(gen_random_uuid(), NULL, 'HuggingFace - SDXL', 'AD_IMAGE', 'HUGGINGFACE_SDXL', 'FREE',
    0, FALSE, 85, 8000, 3, TRUE, TRUE,
    'https://api-inference.huggingface.co/models/stabilityai/stable-diffusion-xl-base-1.0', 'sdxl-base-1.0'),

(gen_random_uuid(), NULL, 'Ideogram 2.0', 'AD_IMAGE', 'IDEOGRAM', 'PAY_PER_USE',
    0.01, FALSE, 92, 3000, 10, TRUE, FALSE,
    'https://api.ideogram.ai/generate', 'ideogram-v2'),

-- Video Providers (Routes to MOD-18)
(gen_random_uuid(), NULL, 'MOD-18 Video Engine', 'AD_VIDEO', 'MOD18_VIDEO', 'FREE',
    0, FALSE, 90, 120000, 1, TRUE, FALSE,
    '/api/v1/video', 'hallo3-chatterbox')

ON CONFLICT DO NOTHING;

-- =====================================================
-- Update triggers
-- =====================================================
CREATE TRIGGER update_ad_platform_connections_updated_at
    BEFORE UPDATE ON ad_platform_connections
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_ad_campaigns_updated_at
    BEFORE UPDATE ON ad_campaigns
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_ad_audiences_updated_at
    BEFORE UPDATE ON ad_audiences
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_ad_sets_updated_at
    BEFORE UPDATE ON ad_sets
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_ad_creatives_updated_at
    BEFORE UPDATE ON ad_creatives
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_ads_updated_at
    BEFORE UPDATE ON ads
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_competitor_ads_updated_at
    BEFORE UPDATE ON competitor_ads
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_bid_optimization_rules_updated_at
    BEFORE UPDATE ON bid_optimization_rules
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_ai_ad_providers_updated_at
    BEFORE UPDATE ON ai_ad_providers
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- =====================================================
-- End of MOD-20 Paid Ads Engine Schema
-- =====================================================
