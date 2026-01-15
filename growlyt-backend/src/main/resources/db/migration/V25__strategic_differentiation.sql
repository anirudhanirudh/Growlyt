-- Growlyt Strategic Differentiation Schema Migration
-- V25: Create strategic differentiation tables
-- Module: MOD-16 Strategic Differentiation Engine
-- Author: Growlyt System
-- Date: 2025-01-02

-- =====================================================
-- VERTICAL DOMINATION: Industry Verticals
-- =====================================================

-- Industry verticals configuration
CREATE TABLE industry_verticals (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    icon VARCHAR(100),
    is_active BOOLEAN DEFAULT TRUE,

    -- Default settings for this industry
    default_tone VARCHAR(50) DEFAULT 'professional',
    default_content_length INTEGER DEFAULT 1500,
    compliance_requirements JSONB DEFAULT '[]',

    -- Industry-specific keywords seed
    seed_keywords JSONB DEFAULT '[]',
    seed_competitors JSONB DEFAULT '[]',

    -- Stats
    organization_count INTEGER DEFAULT 0,
    template_count INTEGER DEFAULT 0,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_industry_verticals_code ON industry_verticals(code);
CREATE INDEX idx_industry_verticals_active ON industry_verticals(is_active) WHERE is_active = TRUE;

CREATE TRIGGER update_industry_verticals_timestamp
    BEFORE UPDATE ON industry_verticals
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE industry_verticals IS 'Industry verticals for specialized templates and content';
COMMENT ON COLUMN industry_verticals.code IS 'Unique code identifier for the industry';
COMMENT ON COLUMN industry_verticals.compliance_requirements IS 'JSON array of compliance requirements like HIPAA, GDPR, FINRA';

-- Industry-specific content templates
CREATE TABLE industry_templates (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    industry_id UUID NOT NULL REFERENCES industry_verticals(id) ON DELETE CASCADE,

    -- Template Info
    name VARCHAR(255) NOT NULL,
    description TEXT,
    template_type VARCHAR(50) NOT NULL,

    -- Template Content
    title_template VARCHAR(500),
    outline_template JSONB NOT NULL,
    content_template TEXT,
    meta_title_template VARCHAR(200),
    meta_description_template VARCHAR(500),

    -- Variables
    variables JSONB DEFAULT '[]',

    -- SEO
    target_keyword_pattern VARCHAR(255),
    suggested_word_count INTEGER,
    suggested_headings INTEGER,

    -- Performance
    usage_count INTEGER DEFAULT 0,
    avg_seo_score DECIMAL(5,2),
    avg_traffic_generated INTEGER,

    -- Status
    is_featured BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_industry_templates_industry ON industry_templates(industry_id);
CREATE INDEX idx_industry_templates_type ON industry_templates(template_type);
CREATE INDEX idx_industry_templates_featured ON industry_templates(is_featured) WHERE is_featured = TRUE;
CREATE INDEX idx_industry_templates_active ON industry_templates(is_active) WHERE is_active = TRUE;

CREATE TRIGGER update_industry_templates_timestamp
    BEFORE UPDATE ON industry_templates
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE industry_templates IS 'Industry-specific content templates';
COMMENT ON COLUMN industry_templates.template_type IS 'Type: BLOG_POST, LANDING_PAGE, EMAIL, SOCIAL, CASE_STUDY';
COMMENT ON COLUMN industry_templates.variables IS 'JSON array of template variables with name, type, required fields';

-- Industry-specific keyword databases
CREATE TABLE industry_keywords (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    industry_id UUID NOT NULL REFERENCES industry_verticals(id) ON DELETE CASCADE,

    keyword VARCHAR(500) NOT NULL,
    search_volume INTEGER,
    keyword_difficulty INTEGER,
    cpc DECIMAL(10,2),

    -- Categorization
    intent VARCHAR(50),
    funnel_stage VARCHAR(50),
    content_type_suggestion VARCHAR(50),

    -- Seasonality
    seasonal_trend JSONB,

    is_verified BOOLEAN DEFAULT FALSE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(industry_id, keyword)
);

CREATE INDEX idx_industry_keywords_industry ON industry_keywords(industry_id);
CREATE INDEX idx_industry_keywords_volume ON industry_keywords(search_volume DESC);
CREATE INDEX idx_industry_keywords_verified ON industry_keywords(is_verified) WHERE is_verified = TRUE;

COMMENT ON TABLE industry_keywords IS 'Pre-researched keywords for each industry vertical';
COMMENT ON COLUMN industry_keywords.intent IS 'Search intent: informational, transactional, navigational, commercial';
COMMENT ON COLUMN industry_keywords.funnel_stage IS 'Funnel stage: awareness, consideration, decision';

-- =====================================================
-- CONTENT ROI TRACKER
-- =====================================================

-- Content ROI tracking
CREATE TABLE content_roi (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    article_id UUID NOT NULL REFERENCES articles(id) ON DELETE CASCADE,

    -- Costs
    creation_cost DECIMAL(10,2) DEFAULT 0,
    ai_cost DECIMAL(10,2) DEFAULT 0,
    time_spent_minutes INTEGER DEFAULT 0,
    estimated_hourly_rate DECIMAL(10,2) DEFAULT 50,

    -- Traffic Metrics (updated daily)
    total_pageviews INTEGER DEFAULT 0,
    unique_visitors INTEGER DEFAULT 0,
    avg_time_on_page INTEGER DEFAULT 0,
    bounce_rate DECIMAL(5,2),

    -- Engagement
    scroll_depth_avg DECIMAL(5,2),
    social_shares INTEGER DEFAULT 0,
    comments INTEGER DEFAULT 0,
    backlinks_earned INTEGER DEFAULT 0,

    -- Lead Attribution
    leads_captured INTEGER DEFAULT 0,
    leads_value DECIMAL(12,2) DEFAULT 0,

    -- Revenue Attribution
    customers_converted INTEGER DEFAULT 0,
    revenue_attributed DECIMAL(12,2) DEFAULT 0,

    -- ROI Calculations
    total_cost DECIMAL(10,2) DEFAULT 0,
    roi_percentage DECIMAL(10,2),
    roi_multiplier DECIMAL(10,2),

    -- Time to value
    days_to_first_lead INTEGER,
    days_to_first_conversion INTEGER,

    -- Status
    tracking_started_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    last_calculated_at TIMESTAMP WITH TIME ZONE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(organization_id, article_id)
);

CREATE INDEX idx_content_roi_org ON content_roi(organization_id);
CREATE INDEX idx_content_roi_article ON content_roi(article_id);
CREATE INDEX idx_content_roi_roi ON content_roi(roi_multiplier DESC);
CREATE INDEX idx_content_roi_last_calc ON content_roi(last_calculated_at);

CREATE TRIGGER update_content_roi_timestamp
    BEFORE UPDATE ON content_roi
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE content_roi IS 'ROI tracking for content pieces';
COMMENT ON COLUMN content_roi.total_cost IS 'Total cost = creation_cost + ai_cost + (time_spent_minutes / 60.0 * estimated_hourly_rate)';
COMMENT ON COLUMN content_roi.roi_multiplier IS 'Revenue / Cost ratio';

-- ROI attribution events
CREATE TABLE roi_attribution_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    content_roi_id UUID NOT NULL REFERENCES content_roi(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Event Type
    event_type VARCHAR(50) NOT NULL,

    -- Related Entities
    lead_id UUID REFERENCES leads(id),
    session_id VARCHAR(255),

    -- Attribution Model
    attribution_model VARCHAR(50) DEFAULT 'first_touch',
    attribution_weight DECIMAL(5,4) DEFAULT 1.0,

    -- Value
    attributed_value DECIMAL(12,2) DEFAULT 0,

    -- Context
    event_data JSONB DEFAULT '{}',

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_roi_attribution_content ON roi_attribution_events(content_roi_id);
CREATE INDEX idx_roi_attribution_lead ON roi_attribution_events(lead_id);
CREATE INDEX idx_roi_attribution_type ON roi_attribution_events(event_type);
CREATE INDEX idx_roi_attribution_org ON roi_attribution_events(organization_id);
CREATE INDEX idx_roi_attribution_date ON roi_attribution_events(created_at DESC);

COMMENT ON TABLE roi_attribution_events IS 'Attribution events for content ROI tracking';
COMMENT ON COLUMN roi_attribution_events.event_type IS 'Event type: PAGEVIEW, LEAD_CAPTURE, CONVERSION, REVENUE';
COMMENT ON COLUMN roi_attribution_events.attribution_model IS 'Model: first_touch, last_touch, linear, time_decay';

-- =====================================================
-- AUTOPILOT MODE
-- =====================================================

-- Autopilot configurations
CREATE TABLE autopilot_configs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- General Settings
    is_enabled BOOLEAN DEFAULT FALSE,
    name VARCHAR(255) DEFAULT 'Default Autopilot',

    -- Content Generation Settings
    target_articles_per_month INTEGER DEFAULT 8,
    content_types JSONB DEFAULT '["BLOG_POST"]',
    min_word_count INTEGER DEFAULT 1200,
    max_word_count INTEGER DEFAULT 2500,
    tone VARCHAR(50) DEFAULT 'professional',

    -- Keyword Selection
    keyword_source VARCHAR(50) DEFAULT 'gaps',
    min_search_volume INTEGER DEFAULT 100,
    max_keyword_difficulty INTEGER DEFAULT 50,
    exclude_keywords TEXT[],

    -- Quality Gates
    min_seo_score INTEGER DEFAULT 75,
    require_human_review BOOLEAN DEFAULT TRUE,
    auto_publish_threshold INTEGER DEFAULT 85,

    -- Scheduling
    preferred_publish_days JSONB DEFAULT '["TUESDAY", "THURSDAY"]',
    preferred_publish_time TIME DEFAULT '09:00',
    timezone VARCHAR(100) DEFAULT 'UTC',

    -- Notifications
    notify_on_draft BOOLEAN DEFAULT TRUE,
    notify_on_publish BOOLEAN DEFAULT TRUE,
    notification_emails TEXT[],
    slack_webhook_url VARCHAR(500),

    -- Limits
    monthly_budget_tokens INTEGER,
    monthly_budget_dollars DECIMAL(10,2),

    -- Stats
    articles_generated INTEGER DEFAULT 0,
    articles_published INTEGER DEFAULT 0,
    tokens_used INTEGER DEFAULT 0,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(organization_id)
);

CREATE INDEX idx_autopilot_configs_org ON autopilot_configs(organization_id);
CREATE INDEX idx_autopilot_configs_enabled ON autopilot_configs(is_enabled) WHERE is_enabled = TRUE;

CREATE TRIGGER update_autopilot_configs_timestamp
    BEFORE UPDATE ON autopilot_configs
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE autopilot_configs IS 'Autopilot mode configuration for automated content generation';
COMMENT ON COLUMN autopilot_configs.keyword_source IS 'Source: gaps, trending, manual';

-- Autopilot rules for conditional logic
CREATE TABLE autopilot_rules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    autopilot_config_id UUID NOT NULL REFERENCES autopilot_configs(id) ON DELETE CASCADE,

    name VARCHAR(255) NOT NULL,
    description TEXT,

    -- Condition
    condition_type VARCHAR(50) NOT NULL,
    condition_config JSONB NOT NULL,

    -- Action
    action_type VARCHAR(50) NOT NULL,
    action_config JSONB NOT NULL,

    -- Priority (lower = higher priority)
    priority INTEGER DEFAULT 100,

    is_enabled BOOLEAN DEFAULT TRUE,

    -- Stats
    times_triggered INTEGER DEFAULT 0,
    last_triggered_at TIMESTAMP WITH TIME ZONE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_autopilot_rules_config ON autopilot_rules(autopilot_config_id);
CREATE INDEX idx_autopilot_rules_enabled ON autopilot_rules(is_enabled) WHERE is_enabled = TRUE;
CREATE INDEX idx_autopilot_rules_priority ON autopilot_rules(autopilot_config_id, priority);

COMMENT ON TABLE autopilot_rules IS 'Conditional rules for autopilot execution';
COMMENT ON COLUMN autopilot_rules.condition_type IS 'Type: KEYWORD_GAP, COMPETITOR_CONTENT, TRENDING, SEASONAL';
COMMENT ON COLUMN autopilot_rules.action_type IS 'Type: GENERATE_ARTICLE, GENERATE_BRIEF, ALERT, SKIP';

-- Autopilot execution log
CREATE TABLE autopilot_executions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    autopilot_config_id UUID NOT NULL REFERENCES autopilot_configs(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Execution Info
    execution_type VARCHAR(50) NOT NULL,
    triggered_by_rule_id UUID REFERENCES autopilot_rules(id),

    -- Input
    selected_keyword VARCHAR(500),
    keyword_source VARCHAR(100),

    -- Output
    article_id UUID REFERENCES articles(id),
    brief_id UUID REFERENCES content_briefs(id),

    -- Result
    status VARCHAR(50) NOT NULL,
    result_message TEXT,

    -- Metrics
    tokens_used INTEGER,
    execution_time_ms INTEGER,
    seo_score_achieved INTEGER,

    -- Quality Gate Results
    quality_checks JSONB DEFAULT '{}',
    was_auto_published BOOLEAN DEFAULT FALSE,

    started_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    completed_at TIMESTAMP WITH TIME ZONE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_autopilot_executions_config ON autopilot_executions(autopilot_config_id);
CREATE INDEX idx_autopilot_executions_org ON autopilot_executions(organization_id);
CREATE INDEX idx_autopilot_executions_status ON autopilot_executions(status);
CREATE INDEX idx_autopilot_executions_date ON autopilot_executions(created_at DESC);

COMMENT ON TABLE autopilot_executions IS 'Execution history for autopilot runs';
COMMENT ON COLUMN autopilot_executions.execution_type IS 'Type: SCHEDULED, MANUAL, RULE_TRIGGERED';
COMMENT ON COLUMN autopilot_executions.status IS 'Status: PENDING, RUNNING, COMPLETED, FAILED, SKIPPED';

-- =====================================================
-- COMPETITOR STEAL FEATURE
-- =====================================================

-- Content steal jobs
CREATE TABLE content_steal_jobs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Source
    competitor_id UUID REFERENCES competitors(id),
    source_url VARCHAR(2000) NOT NULL,
    source_title VARCHAR(500),
    source_keyword VARCHAR(500),

    -- Source Analysis
    source_word_count INTEGER,
    source_headings_count INTEGER,
    source_publish_date DATE,
    source_position INTEGER,
    source_estimated_traffic INTEGER,

    -- Generation Settings
    improvement_strategy VARCHAR(50) DEFAULT 'comprehensive',
    target_word_count INTEGER,
    additional_sections JSONB DEFAULT '[]',
    include_statistics BOOLEAN DEFAULT TRUE,
    include_examples BOOLEAN DEFAULT TRUE,
    update_year_references BOOLEAN DEFAULT TRUE,

    -- Output
    generated_article_id UUID REFERENCES articles(id),
    generated_brief_id UUID REFERENCES content_briefs(id),

    -- Improvements Made
    improvements JSONB DEFAULT '{}',

    -- Status
    status VARCHAR(50) DEFAULT 'PENDING',
    status_message TEXT,

    -- Quality
    our_seo_score INTEGER,
    their_seo_score INTEGER,
    improvement_score INTEGER,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    completed_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_content_steal_org ON content_steal_jobs(organization_id);
CREATE INDEX idx_content_steal_competitor ON content_steal_jobs(competitor_id);
CREATE INDEX idx_content_steal_status ON content_steal_jobs(status);
CREATE INDEX idx_content_steal_date ON content_steal_jobs(created_at DESC);

COMMENT ON TABLE content_steal_jobs IS 'Competitor content analysis and improvement jobs';
COMMENT ON COLUMN content_steal_jobs.improvement_strategy IS 'Strategy: comprehensive, updated, different_angle';
COMMENT ON COLUMN content_steal_jobs.status IS 'Status: PENDING, ANALYZING, GENERATING, COMPLETED, FAILED';

-- =====================================================
-- AGENCY PARTNER PROGRAM (Enhanced)
-- =====================================================

-- Agency partners
CREATE TABLE agency_partners (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    -- Agency Info
    company_name VARCHAR(255) NOT NULL,
    contact_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(50),
    website VARCHAR(500),

    -- Address
    address_line1 VARCHAR(255),
    address_line2 VARCHAR(255),
    city VARCHAR(100),
    state VARCHAR(100),
    country VARCHAR(100),
    postal_code VARCHAR(20),

    -- Tier & Commission
    tier VARCHAR(50) DEFAULT 'STARTER',
    commission_type VARCHAR(50) DEFAULT 'PERCENTAGE',
    commission_rate DECIMAL(5,2) DEFAULT 30,

    -- White Label Settings
    white_label_enabled BOOLEAN DEFAULT FALSE,
    white_label_config_id UUID,

    -- Limits
    max_clients INTEGER DEFAULT 10,

    -- Payment
    payment_method VARCHAR(50),
    payment_details JSONB DEFAULT '{}',

    -- Stats
    total_clients INTEGER DEFAULT 0,
    total_revenue_generated DECIMAL(12,2) DEFAULT 0,
    total_commission_earned DECIMAL(12,2) DEFAULT 0,
    total_commission_paid DECIMAL(12,2) DEFAULT 0,

    -- Status
    status VARCHAR(50) DEFAULT 'PENDING',
    approved_at TIMESTAMP WITH TIME ZONE,
    approved_by UUID REFERENCES users(id),

    -- Auth
    user_id UUID REFERENCES users(id),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_agency_partners_email ON agency_partners(email);
CREATE INDEX idx_agency_partners_status ON agency_partners(status);
CREATE INDEX idx_agency_partners_tier ON agency_partners(tier);
CREATE INDEX idx_agency_partners_user ON agency_partners(user_id);

CREATE TRIGGER update_agency_partners_timestamp
    BEFORE UPDATE ON agency_partners
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE agency_partners IS 'Agency partner program registrations';
COMMENT ON COLUMN agency_partners.tier IS 'Tier: STARTER, PROFESSIONAL, PREMIUM, ENTERPRISE';
COMMENT ON COLUMN agency_partners.commission_type IS 'Type: PERCENTAGE, FLAT';
COMMENT ON COLUMN agency_partners.status IS 'Status: PENDING, APPROVED, ACTIVE, SUSPENDED, TERMINATED';

-- Agency clients (organizations managed by agency partner)
CREATE TABLE agency_partner_clients (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    agency_partner_id UUID NOT NULL REFERENCES agency_partners(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Relationship
    added_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    added_by UUID REFERENCES users(id),

    -- Client's Plan (set by agency)
    plan_override VARCHAR(50),

    -- Revenue Tracking
    monthly_revenue DECIMAL(10,2) DEFAULT 0,
    total_revenue DECIMAL(12,2) DEFAULT 0,
    commission_rate_override DECIMAL(5,2),

    -- Status
    status VARCHAR(50) DEFAULT 'ACTIVE',
    churned_at TIMESTAMP WITH TIME ZONE,
    churn_reason TEXT,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(agency_partner_id, organization_id)
);

CREATE INDEX idx_agency_partner_clients_agency ON agency_partner_clients(agency_partner_id);
CREATE INDEX idx_agency_partner_clients_org ON agency_partner_clients(organization_id);
CREATE INDEX idx_agency_partner_clients_status ON agency_partner_clients(status);

COMMENT ON TABLE agency_partner_clients IS 'Clients managed under agency partner program';

-- Agency commission payouts
CREATE TABLE agency_partner_commissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    agency_partner_id UUID NOT NULL REFERENCES agency_partners(id) ON DELETE CASCADE,

    -- Period
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,

    -- Amounts
    gross_revenue DECIMAL(12,2) NOT NULL,
    commission_rate DECIMAL(5,2) NOT NULL,
    commission_amount DECIMAL(12,2) NOT NULL,
    adjustments DECIMAL(10,2) DEFAULT 0,
    net_payout DECIMAL(12,2) NOT NULL,

    -- Payment
    status VARCHAR(50) DEFAULT 'PENDING',
    paid_at TIMESTAMP WITH TIME ZONE,
    payment_reference VARCHAR(255),
    payment_method VARCHAR(50),

    -- Details
    client_breakdown JSONB DEFAULT '[]',

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_agency_partner_commissions_agency ON agency_partner_commissions(agency_partner_id);
CREATE INDEX idx_agency_partner_commissions_status ON agency_partner_commissions(status);
CREATE INDEX idx_agency_partner_commissions_period ON agency_partner_commissions(period_start);

COMMENT ON TABLE agency_partner_commissions IS 'Commission payouts for agency partners';

-- =====================================================
-- WHITE LABEL CONFIGURATION (Enhanced)
-- =====================================================

-- White label configurations for agency partners
CREATE TABLE agency_white_label_configs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    agency_partner_id UUID REFERENCES agency_partners(id) ON DELETE CASCADE,
    organization_id UUID REFERENCES organizations(id) ON DELETE CASCADE,

    -- Branding
    brand_name VARCHAR(255) NOT NULL,
    logo_url VARCHAR(500),
    logo_dark_url VARCHAR(500),
    favicon_url VARCHAR(500),

    -- Colors
    primary_color VARCHAR(7) DEFAULT '#3B82F6',
    secondary_color VARCHAR(7) DEFAULT '#10B981',
    accent_color VARCHAR(7) DEFAULT '#F59E0B',

    -- Domain
    custom_domain VARCHAR(255),
    domain_verified BOOLEAN DEFAULT FALSE,
    ssl_provisioned BOOLEAN DEFAULT FALSE,

    -- Email
    email_from_name VARCHAR(255),
    email_from_address VARCHAR(255),
    email_reply_to VARCHAR(255),

    -- Legal
    terms_url VARCHAR(500),
    privacy_url VARCHAR(500),
    support_email VARCHAR(255),

    -- Features
    hide_powered_by BOOLEAN DEFAULT FALSE,
    custom_login_page BOOLEAN DEFAULT FALSE,
    custom_onboarding BOOLEAN DEFAULT FALSE,

    -- Custom CSS/JS
    custom_css TEXT,
    custom_js TEXT,

    is_active BOOLEAN DEFAULT TRUE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_agency_white_label_agency ON agency_white_label_configs(agency_partner_id);
CREATE INDEX idx_agency_white_label_org ON agency_white_label_configs(organization_id);
CREATE INDEX idx_agency_white_label_domain ON agency_white_label_configs(custom_domain);

CREATE TRIGGER update_agency_white_label_configs_timestamp
    BEFORE UPDATE ON agency_white_label_configs
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE agency_white_label_configs IS 'White label branding configuration for agency partners';

-- =====================================================
-- DATA MOAT: Industry Vertical Benchmarks
-- =====================================================

-- Aggregated industry vertical benchmarks (different from onboarding industry_benchmarks)
CREATE TABLE industry_vertical_benchmarks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    industry_id UUID NOT NULL REFERENCES industry_verticals(id) ON DELETE CASCADE,

    -- Time Period
    period_type VARCHAR(20) NOT NULL,
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,

    -- Content Metrics (averages)
    avg_article_word_count INTEGER,
    avg_articles_per_month DECIMAL(5,2),
    avg_seo_score DECIMAL(5,2),
    avg_time_to_rank_days INTEGER,

    -- Performance Metrics
    avg_traffic_per_article INTEGER,
    avg_leads_per_article DECIMAL(5,2),
    avg_conversion_rate DECIMAL(5,4),
    avg_roi_multiplier DECIMAL(10,2),

    -- Top Performing
    top_content_types JSONB,
    top_keywords JSONB,
    top_word_count_range JSONB,

    -- Competitor Insights
    avg_competitor_content_velocity DECIMAL(5,2),
    avg_competitor_domain_authority INTEGER,

    -- Sample Size
    organizations_sampled INTEGER,
    articles_sampled INTEGER,

    calculated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(industry_id, period_type, period_start)
);

CREATE INDEX idx_industry_vertical_benchmarks_industry ON industry_vertical_benchmarks(industry_id);
CREATE INDEX idx_industry_vertical_benchmarks_period ON industry_vertical_benchmarks(period_start DESC);
CREATE INDEX idx_industry_vertical_benchmarks_type ON industry_vertical_benchmarks(period_type);

COMMENT ON TABLE industry_vertical_benchmarks IS 'Aggregated benchmarks per industry vertical';
COMMENT ON COLUMN industry_vertical_benchmarks.period_type IS 'Period type: WEEKLY, MONTHLY, QUARTERLY';

-- Aggregated insights (anonymized cross-customer learnings)
CREATE TABLE aggregated_insights (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    -- Categorization
    insight_type VARCHAR(50) NOT NULL,
    industry_id UUID REFERENCES industry_verticals(id),

    -- Insight
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,

    -- Data
    metric_name VARCHAR(100),
    metric_value DECIMAL(10,4),
    comparison_value DECIMAL(10,4),
    improvement_percentage DECIMAL(10,2),

    -- Confidence
    sample_size INTEGER,
    confidence_level DECIMAL(5,4),
    statistical_significance BOOLEAN,

    -- Actionability
    recommendation TEXT,
    action_items JSONB DEFAULT '[]',

    -- Validity
    valid_from DATE,
    valid_until DATE,

    is_featured BOOLEAN DEFAULT FALSE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_aggregated_insights_type ON aggregated_insights(insight_type);
CREATE INDEX idx_aggregated_insights_industry ON aggregated_insights(industry_id);
CREATE INDEX idx_aggregated_insights_featured ON aggregated_insights(is_featured) WHERE is_featured = TRUE;

COMMENT ON TABLE aggregated_insights IS 'Anonymized cross-customer insights for data moat';
COMMENT ON COLUMN aggregated_insights.insight_type IS 'Type: CONTENT, KEYWORD, TIMING, ENGAGEMENT';

-- =====================================================
-- FREE TIER / FREEMIUM TOOLS
-- =====================================================

-- Free tool usage tracking
CREATE TABLE free_tool_usage (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    -- Tool Info
    tool_type VARCHAR(50) NOT NULL,

    -- User (anonymous or registered)
    session_id VARCHAR(255),
    user_id UUID REFERENCES users(id),
    email VARCHAR(255),

    -- Input
    input_url VARCHAR(2000),
    input_text TEXT,
    input_data JSONB,

    -- Output (summary only, not full results)
    output_score INTEGER,
    output_summary JSONB,

    -- Conversion
    showed_upgrade_prompt BOOLEAN DEFAULT FALSE,
    clicked_upgrade BOOLEAN DEFAULT FALSE,
    converted_to_trial BOOLEAN DEFAULT FALSE,

    -- Context
    referrer_url VARCHAR(2000),
    utm_source VARCHAR(255),
    utm_medium VARCHAR(255),
    utm_campaign VARCHAR(255),

    ip_address VARCHAR(45),
    user_agent TEXT,
    country VARCHAR(100),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_free_tool_usage_tool ON free_tool_usage(tool_type);
CREATE INDEX idx_free_tool_usage_email ON free_tool_usage(email);
CREATE INDEX idx_free_tool_usage_date ON free_tool_usage(created_at DESC);
CREATE INDEX idx_free_tool_usage_session ON free_tool_usage(session_id);
CREATE INDEX idx_free_tool_usage_user ON free_tool_usage(user_id);

COMMENT ON TABLE free_tool_usage IS 'Usage tracking for free public tools';
COMMENT ON COLUMN free_tool_usage.tool_type IS 'Type: SEO_AUDIT, CONTENT_GRADER, HEADLINE_ANALYZER, KEYWORD_CHECKER';

-- =====================================================
-- SEED DATA: Industry Verticals
-- =====================================================

INSERT INTO industry_verticals (code, name, description, icon, default_tone, default_content_length, seed_keywords)
VALUES
    ('accounting', 'Accounting & Bookkeeping', 'Templates optimized for accounting firms, CPAs, and bookkeeping services', 'calculator', 'professional', 1800, '["tax preparation", "bookkeeping services", "cpa firm", "accounting software", "tax deductions"]'),
    ('legal', 'Legal Services', 'Templates for law firms, attorneys, and legal service providers', 'scale', 'formal', 2000, '["personal injury lawyer", "divorce attorney", "estate planning", "business law", "legal consultation"]'),
    ('real_estate', 'Real Estate', 'Templates for realtors, property managers, and real estate agencies', 'home', 'friendly', 1500, '["homes for sale", "real estate agent", "property management", "first time home buyer", "sell my house"]'),
    ('saas', 'SaaS & Technology', 'Templates for software companies, startups, and tech businesses', 'laptop', 'technical', 2200, '["software solution", "cloud platform", "productivity tools", "workflow automation", "enterprise software"]'),
    ('ecommerce', 'E-commerce & Retail', 'Templates for online stores, DTC brands, and retail businesses', 'shopping-cart', 'conversational', 1400, '["online shopping", "product reviews", "best deals", "shipping and returns", "customer reviews"]'),
    ('healthcare', 'Healthcare & Medical', 'Templates for healthcare providers, clinics, and medical practices', 'heart-pulse', 'empathetic', 1800, '["healthcare provider", "medical clinic", "patient care", "health services", "medical consultation"]'),
    ('finance', 'Finance & Insurance', 'Templates for financial advisors, insurance agents, and fintech', 'landmark', 'trustworthy', 2000, '["financial planning", "investment advice", "insurance quotes", "retirement planning", "wealth management"]'),
    ('marketing_agency', 'Marketing Agency', 'Templates for marketing agencies, consultants, and creative firms', 'megaphone', 'creative', 1600, '["digital marketing", "seo services", "social media marketing", "brand strategy", "content marketing"]'),
    ('consulting', 'Consulting & Professional Services', 'Templates for consultants, coaches, and professional service providers', 'briefcase', 'authoritative', 1800, '["business consulting", "management consulting", "executive coaching", "strategy consulting", "operational improvement"]'),
    ('manufacturing', 'Manufacturing & Industrial', 'Templates for manufacturing companies and industrial services', 'factory', 'technical', 1500, '["manufacturing solutions", "industrial equipment", "supply chain", "quality control", "production optimization"]'),
    ('education', 'Education & Training', 'Templates for educational institutions, online courses, and training providers', 'graduation-cap', 'educational', 1700, '["online learning", "professional development", "certification programs", "training courses", "educational resources"]'),
    ('nonprofit', 'Nonprofit & Charity', 'Templates for nonprofits, charities, and social enterprises', 'heart', 'compassionate', 1400, '["donate now", "volunteer opportunities", "community impact", "charitable giving", "nonprofit mission"]'),
    ('other', 'Other Industries', 'General templates adaptable to various industries', 'building', 'professional', 1500, '[]');

-- Update template counts
UPDATE industry_verticals SET template_count = 0;

-- =====================================================
-- SEED DATA: Sample Industry Templates
-- =====================================================

-- Accounting templates
INSERT INTO industry_templates (industry_id, name, description, template_type, title_template, outline_template, suggested_word_count, is_featured)
SELECT
    id,
    '{{year}} Tax Deduction Guide for {{business_type}}',
    'Comprehensive guide to tax deductions specific to business type',
    'BLOG_POST',
    '{{year}} Complete Tax Deduction Guide for {{business_type}} Owners',
    '{"sections": [{"title": "Introduction to Tax Deductions", "type": "intro"}, {"title": "Common Business Deductions", "type": "list"}, {"title": "Industry-Specific Deductions", "type": "detailed"}, {"title": "How to Track and Document Deductions", "type": "how_to"}, {"title": "Common Mistakes to Avoid", "type": "list"}, {"title": "Conclusion and Next Steps", "type": "cta"}]}',
    2500,
    TRUE
FROM industry_verticals WHERE code = 'accounting';

INSERT INTO industry_templates (industry_id, name, description, template_type, title_template, outline_template, suggested_word_count, is_featured)
SELECT
    id,
    'Bookkeeping Best Practices',
    'Guide to maintaining clean financial records',
    'BLOG_POST',
    'Bookkeeping Best Practices: A Complete Guide for {{business_type}}',
    '{"sections": [{"title": "Why Bookkeeping Matters", "type": "intro"}, {"title": "Setting Up Your Chart of Accounts", "type": "how_to"}, {"title": "Daily, Weekly, Monthly Tasks", "type": "list"}, {"title": "Software Recommendations", "type": "comparison"}, {"title": "When to Hire a Professional", "type": "decision"}]}',
    2000,
    FALSE
FROM industry_verticals WHERE code = 'accounting';

-- SaaS templates
INSERT INTO industry_templates (industry_id, name, description, template_type, title_template, outline_template, suggested_word_count, is_featured)
SELECT
    id,
    'Product Comparison Guide',
    'Compare your product against competitors',
    'BLOG_POST',
    '{{your_product}} vs {{competitor}}: Complete {{year}} Comparison',
    '{"sections": [{"title": "Overview", "type": "intro"}, {"title": "Feature Comparison", "type": "table"}, {"title": "Pricing Analysis", "type": "comparison"}, {"title": "Use Cases", "type": "list"}, {"title": "Our Recommendation", "type": "cta"}]}',
    2200,
    TRUE
FROM industry_verticals WHERE code = 'saas';

INSERT INTO industry_templates (industry_id, name, description, template_type, title_template, outline_template, suggested_word_count, is_featured)
SELECT
    id,
    'How-To Integration Guide',
    'Step-by-step integration tutorial',
    'BLOG_POST',
    'How to Integrate {{product}} with {{integration}}: Step-by-Step Guide',
    '{"sections": [{"title": "Prerequisites", "type": "list"}, {"title": "Step-by-Step Integration", "type": "how_to"}, {"title": "Configuration Options", "type": "detailed"}, {"title": "Testing Your Integration", "type": "how_to"}, {"title": "Troubleshooting", "type": "faq"}]}',
    1800,
    FALSE
FROM industry_verticals WHERE code = 'saas';

-- E-commerce templates
INSERT INTO industry_templates (industry_id, name, description, template_type, title_template, outline_template, suggested_word_count, is_featured)
SELECT
    id,
    'Product Buying Guide',
    'Help customers choose the right product',
    'BLOG_POST',
    'How to Choose the Best {{product_category}} in {{year}}: Complete Buying Guide',
    '{"sections": [{"title": "What to Look For", "type": "list"}, {"title": "Top Features Explained", "type": "detailed"}, {"title": "Price Ranges and What to Expect", "type": "comparison"}, {"title": "Our Top Picks", "type": "list"}, {"title": "FAQs", "type": "faq"}]}',
    1800,
    TRUE
FROM industry_verticals WHERE code = 'ecommerce';

-- Update template counts
UPDATE industry_verticals iv
SET template_count = (SELECT COUNT(*) FROM industry_templates it WHERE it.industry_id = iv.id);

-- =====================================================
-- UPDATE ORGANIZATIONS TABLE
-- =====================================================

ALTER TABLE organizations ADD COLUMN IF NOT EXISTS industry_vertical_id UUID REFERENCES industry_verticals(id);
ALTER TABLE organizations ADD COLUMN IF NOT EXISTS autopilot_enabled BOOLEAN DEFAULT FALSE;

CREATE INDEX idx_organizations_industry_vertical ON organizations(industry_vertical_id);
CREATE INDEX idx_organizations_autopilot ON organizations(autopilot_enabled) WHERE autopilot_enabled = TRUE;

COMMENT ON COLUMN organizations.industry_vertical_id IS 'Selected industry vertical for templates and benchmarks';
COMMENT ON COLUMN organizations.autopilot_enabled IS 'Whether autopilot mode is enabled for this organization';

-- =====================================================
-- FEATURE FLAGS
-- =====================================================

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'feature_flags') THEN
        INSERT INTO feature_flags (flag_key, flag_name, description, is_enabled)
        VALUES
            ('strategic_differentiation', 'Strategic Differentiation Module', 'Enable strategic differentiation features', TRUE),
            ('content_roi_tracking', 'Content ROI Tracking', 'Enable content ROI tracking and attribution', TRUE),
            ('autopilot_mode', 'Autopilot Mode', 'Enable autopilot content generation', TRUE),
            ('competitor_steal', 'Competitor Content Steal', 'Enable competitor content analysis and improvement', TRUE),
            ('industry_benchmarks', 'Industry Benchmarks', 'Enable industry benchmark comparisons', TRUE),
            ('free_tools', 'Free Public Tools', 'Enable free SEO tools for lead generation', TRUE),
            ('agency_partner_program', 'Agency Partner Program', 'Enable agency partner program features', TRUE)
        ON CONFLICT (flag_key) DO UPDATE SET is_enabled = EXCLUDED.is_enabled;
    END IF;
END $$;
