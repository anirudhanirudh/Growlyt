-- =====================================================
-- MOD-17: External Website Integration Schema
-- Author: Growlyt System
-- Date: 2025-01-08
-- Note: Using VARCHAR for enums per V9 pattern (no PostgreSQL ENUMs)
-- =====================================================

-- =====================================================
-- EXTERNAL SITE MANAGEMENT
-- =====================================================

-- External sites table - represents websites not hosted by Growlyt
-- site_type: WORDPRESS, WIX, SHOPIFY, WEBFLOW, SQUARESPACE, GHOST, CUSTOM, HEADLESS
CREATE TABLE external_sites (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Site Information
    name VARCHAR(255) NOT NULL,
    site_url TEXT NOT NULL,
    site_type VARCHAR(30) NOT NULL, -- WORDPRESS, WIX, SHOPIFY, WEBFLOW, SQUARESPACE, GHOST, CUSTOM, HEADLESS

    -- Technical Details
    detected_cms VARCHAR(100),
    detected_cms_version VARCHAR(50),
    has_ssl BOOLEAN DEFAULT FALSE,
    is_mobile_friendly BOOLEAN,

    -- Analytics Integration
    ga4_property_id VARCHAR(50),
    gsc_property_url TEXT,
    ga4_connected BOOLEAN DEFAULT FALSE,
    gsc_connected BOOLEAN DEFAULT FALSE,

    -- Status
    is_active BOOLEAN DEFAULT TRUE,
    last_crawl_at TIMESTAMP WITH TIME ZONE,
    last_publish_at TIMESTAMP WITH TIME ZONE,

    -- Verification
    verification_method VARCHAR(50), -- META_TAG, DNS_TXT, HTML_FILE
    verification_token VARCHAR(255),
    is_verified BOOLEAN DEFAULT FALSE,
    verified_at TIMESTAMP WITH TIME ZONE,

    -- Metadata
    settings JSONB DEFAULT '{}',
    metadata JSONB DEFAULT '{}',

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by UUID REFERENCES users(id),

    UNIQUE(organization_id, site_url)
);

CREATE INDEX idx_external_sites_org ON external_sites(organization_id);
CREATE INDEX idx_external_sites_type ON external_sites(site_type);
CREATE INDEX idx_external_sites_active ON external_sites(is_active);

CREATE TRIGGER update_external_sites_updated_at
    BEFORE UPDATE ON external_sites
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE external_sites IS 'External websites not hosted by Growlyt (WordPress, Wix, Shopify, etc.)';
COMMENT ON COLUMN external_sites.site_type IS 'WORDPRESS, WIX, SHOPIFY, WEBFLOW, SQUARESPACE, GHOST, CUSTOM, HEADLESS';

-- =====================================================
-- CMS CONNECTIONS
-- =====================================================

-- CMS connections table - OAuth/API credentials for external CMS
-- status: CONNECTED, DISCONNECTED, ERROR, EXPIRED, PENDING
CREATE TABLE cms_connections (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,

    -- Connection Type
    cms_type VARCHAR(30) NOT NULL, -- WORDPRESS, WIX, SHOPIFY, WEBFLOW, SQUARESPACE, GHOST, CUSTOM, HEADLESS
    auth_type VARCHAR(50) NOT NULL, -- oauth2, api_key, application_password, webhook

    -- Credentials (encrypted)
    credentials JSONB NOT NULL DEFAULT '{}',

    -- OAuth Tokens (encrypted)
    access_token TEXT,
    refresh_token TEXT,
    token_expires_at TIMESTAMP WITH TIME ZONE,
    scopes TEXT[],

    -- API Endpoint
    api_base_url TEXT,
    api_version VARCHAR(20),

    -- Status
    status VARCHAR(30) DEFAULT 'PENDING', -- CONNECTED, DISCONNECTED, ERROR, EXPIRED, PENDING
    last_verified_at TIMESTAMP WITH TIME ZONE,
    error_message TEXT,
    error_count INTEGER DEFAULT 0,

    -- Sync Settings
    sync_posts BOOLEAN DEFAULT TRUE,
    sync_pages BOOLEAN DEFAULT TRUE,
    sync_media BOOLEAN DEFAULT TRUE,
    sync_categories BOOLEAN DEFAULT TRUE,
    auto_publish BOOLEAN DEFAULT FALSE,

    -- Metadata
    connection_metadata JSONB DEFAULT '{}',

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    connected_by UUID REFERENCES users(id),

    UNIQUE(external_site_id)
);

CREATE INDEX idx_cms_connections_org ON cms_connections(organization_id);
CREATE INDEX idx_cms_connections_site ON cms_connections(external_site_id);
CREATE INDEX idx_cms_connections_status ON cms_connections(status);

CREATE TRIGGER update_cms_connections_updated_at
    BEFORE UPDATE ON cms_connections
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE cms_connections IS 'OAuth/API credentials for external CMS platforms';
COMMENT ON COLUMN cms_connections.auth_type IS 'oauth2, api_key, application_password, webhook';
COMMENT ON COLUMN cms_connections.status IS 'CONNECTED, DISCONNECTED, ERROR, EXPIRED, PENDING';
COMMENT ON COLUMN cms_connections.credentials IS 'AES-256 encrypted credentials JSON';

-- =====================================================
-- EXTERNAL SEO AUDITING
-- =====================================================

-- External SEO audits table
CREATE TABLE external_seo_audits (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,

    -- Audit Configuration
    audit_type VARCHAR(50) DEFAULT 'FULL', -- FULL, QUICK, SCHEDULED, TARGETED
    max_pages INTEGER DEFAULT 100,
    respect_robots_txt BOOLEAN DEFAULT TRUE,
    crawl_delay_ms INTEGER DEFAULT 1000,

    -- Scores (0-100)
    overall_score INTEGER,
    technical_score INTEGER,
    content_score INTEGER,
    performance_score INTEGER,
    mobile_score INTEGER,
    security_score INTEGER,
    accessibility_score INTEGER,

    -- Crawl Stats
    pages_discovered INTEGER DEFAULT 0,
    pages_crawled INTEGER DEFAULT 0,
    pages_with_issues INTEGER DEFAULT 0,
    total_issues INTEGER DEFAULT 0,
    critical_issues INTEGER DEFAULT 0,
    high_issues INTEGER DEFAULT 0,
    medium_issues INTEGER DEFAULT 0,
    low_issues INTEGER DEFAULT 0,

    -- Results
    sitemap_found BOOLEAN,
    robots_txt_found BOOLEAN,
    ssl_valid BOOLEAN,
    crawl_data JSONB DEFAULT '{}',
    summary JSONB DEFAULT '{}',

    -- Status
    status VARCHAR(30) DEFAULT 'PENDING', -- PENDING, IN_PROGRESS, COMPLETED, FAILED, PAUSED
    started_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    error_message TEXT,
    processing_time_ms INTEGER,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    triggered_by UUID REFERENCES users(id)
);

CREATE INDEX idx_ext_seo_audits_org ON external_seo_audits(organization_id);
CREATE INDEX idx_ext_seo_audits_site ON external_seo_audits(external_site_id);
CREATE INDEX idx_ext_seo_audits_status ON external_seo_audits(status);
CREATE INDEX idx_ext_seo_audits_created ON external_seo_audits(created_at DESC);

COMMENT ON TABLE external_seo_audits IS 'SEO audit records for external websites';
COMMENT ON COLUMN external_seo_audits.audit_type IS 'FULL, QUICK, SCHEDULED, TARGETED';
COMMENT ON COLUMN external_seo_audits.status IS 'PENDING, IN_PROGRESS, COMPLETED, FAILED, PAUSED';

-- External pages table - crawled pages from external sites
CREATE TABLE external_pages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,
    audit_id UUID REFERENCES external_seo_audits(id) ON DELETE SET NULL,

    -- Page URL
    url TEXT NOT NULL,
    path TEXT,

    -- HTTP Response
    status_code INTEGER,
    content_type VARCHAR(100),
    response_time_ms INTEGER,
    page_size_bytes INTEGER,

    -- SEO Elements
    title VARCHAR(500),
    title_length INTEGER,
    meta_description TEXT,
    meta_description_length INTEGER,
    canonical_url TEXT,
    robots_directives TEXT[],

    -- Heading Structure
    h1_text TEXT,
    h1_count INTEGER DEFAULT 0,
    h2_count INTEGER DEFAULT 0,
    h3_count INTEGER DEFAULT 0,
    heading_structure JSONB DEFAULT '{}',

    -- Content Analysis
    word_count INTEGER,
    reading_time_minutes INTEGER,
    content_hash VARCHAR(64),

    -- Links
    internal_links INTEGER DEFAULT 0,
    external_links INTEGER DEFAULT 0,
    broken_links INTEGER DEFAULT 0,

    -- Images
    images_count INTEGER DEFAULT 0,
    images_without_alt INTEGER DEFAULT 0,

    -- Technical
    is_indexable BOOLEAN DEFAULT TRUE,
    is_mobile_friendly BOOLEAN,
    has_structured_data BOOLEAN DEFAULT FALSE,
    structured_data_types TEXT[],

    -- Core Web Vitals (if measurable)
    lcp_value DECIMAL(10,2),
    fid_value DECIMAL(10,2),
    cls_value DECIMAL(10,4),

    -- Issues on this page
    issues JSONB DEFAULT '[]',
    issue_count INTEGER DEFAULT 0,

    -- Tracking
    first_crawled_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    last_crawled_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    crawl_count INTEGER DEFAULT 1,

    UNIQUE(external_site_id, url)
);

CREATE INDEX idx_ext_pages_org ON external_pages(organization_id);
CREATE INDEX idx_ext_pages_site ON external_pages(external_site_id);
CREATE INDEX idx_ext_pages_audit ON external_pages(audit_id);
CREATE INDEX idx_ext_pages_url ON external_pages(url);
CREATE INDEX idx_ext_pages_issues ON external_pages(issue_count DESC);

COMMENT ON TABLE external_pages IS 'Crawled pages from external websites with SEO data';

-- External SEO issues table
CREATE TABLE external_seo_issues (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,
    audit_id UUID REFERENCES external_seo_audits(id) ON DELETE SET NULL,
    page_id UUID REFERENCES external_pages(id) ON DELETE CASCADE,

    -- Issue Details
    issue_type VARCHAR(100) NOT NULL,
    category VARCHAR(100) NOT NULL,
    severity VARCHAR(20) NOT NULL, -- CRITICAL, HIGH, MEDIUM, LOW (matches existing seo_issues pattern)
    title VARCHAR(500) NOT NULL,
    description TEXT,

    -- Affected Resource
    affected_url TEXT,
    affected_element TEXT,

    -- Recommendation
    recommendation TEXT,
    fix_effort VARCHAR(50), -- LOW, MEDIUM, HIGH
    fix_impact VARCHAR(50), -- LOW, MEDIUM, HIGH

    -- Status (external issues can only be tracked, not auto-fixed)
    status VARCHAR(20) DEFAULT 'OPEN', -- OPEN, ACKNOWLEDGED, IN_PROGRESS, FIXED, WONT_FIX (matches existing seo_issues pattern)
    acknowledged_at TIMESTAMP WITH TIME ZONE,
    acknowledged_by UUID REFERENCES users(id),
    notes TEXT,

    -- Tracking
    first_detected_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    last_detected_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    occurrences INTEGER DEFAULT 1,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_ext_seo_issues_org ON external_seo_issues(organization_id);
CREATE INDEX idx_ext_seo_issues_site ON external_seo_issues(external_site_id);
CREATE INDEX idx_ext_seo_issues_severity ON external_seo_issues(severity);
CREATE INDEX idx_ext_seo_issues_status ON external_seo_issues(status);
CREATE INDEX idx_ext_seo_issues_page ON external_seo_issues(page_id);

CREATE TRIGGER update_ext_seo_issues_updated_at
    BEFORE UPDATE ON external_seo_issues
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE external_seo_issues IS 'SEO issues detected on external website pages';
COMMENT ON COLUMN external_seo_issues.severity IS 'CRITICAL, HIGH, MEDIUM, LOW';
COMMENT ON COLUMN external_seo_issues.status IS 'OPEN, ACKNOWLEDGED, IN_PROGRESS, FIXED, WONT_FIX';

-- =====================================================
-- ENHANCED SOCIAL MEDIA PLATFORMS
-- =====================================================

-- Extended social platform accounts (adds YouTube, TikTok, Pinterest to existing)
CREATE TABLE extended_social_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Platform
    platform VARCHAR(50) NOT NULL, -- youtube, tiktok, pinterest, threads
    platform_user_id VARCHAR(255),

    -- Account Info
    account_name VARCHAR(255),
    account_handle VARCHAR(255),
    profile_image_url TEXT,

    -- OAuth Credentials (encrypted)
    access_token TEXT,
    refresh_token TEXT,
    token_expires_at TIMESTAMP WITH TIME ZONE,
    api_key TEXT,
    scopes TEXT[],

    -- Platform-Specific Data
    youtube_channel_id VARCHAR(100),
    youtube_upload_playlist_id VARCHAR(100),
    tiktok_open_id VARCHAR(100),
    pinterest_board_ids TEXT[],

    -- Status
    is_active BOOLEAN DEFAULT TRUE,
    is_verified BOOLEAN DEFAULT FALSE,
    last_verified_at TIMESTAMP WITH TIME ZONE,
    error_message TEXT,

    -- Stats
    follower_count INTEGER,
    following_count INTEGER,
    post_count INTEGER,
    stats_updated_at TIMESTAMP WITH TIME ZONE,

    -- Metadata
    metadata JSONB DEFAULT '{}',

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    connected_by UUID REFERENCES users(id),

    UNIQUE(organization_id, platform, platform_user_id)
);

CREATE INDEX idx_ext_social_org ON extended_social_accounts(organization_id);
CREATE INDEX idx_ext_social_platform ON extended_social_accounts(platform);
CREATE INDEX idx_ext_social_active ON extended_social_accounts(is_active);

CREATE TRIGGER update_ext_social_updated_at
    BEFORE UPDATE ON extended_social_accounts
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE extended_social_accounts IS 'Extended social platform accounts (YouTube, TikTok, Pinterest, Threads)';
COMMENT ON COLUMN extended_social_accounts.platform IS 'youtube, tiktok, pinterest, threads';

-- =====================================================
-- INFLUENCER/CREATOR TOOLKIT
-- =====================================================

-- Influencer profiles table
CREATE TABLE influencer_profiles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,

    -- Profile Info
    display_name VARCHAR(255),
    bio TEXT,
    niche VARCHAR(100),
    sub_niches TEXT[],

    -- Connected Platforms (aggregate)
    total_followers INTEGER DEFAULT 0,
    primary_platform VARCHAR(50),
    platforms_connected TEXT[],

    -- Content Strategy
    content_pillars TEXT[],
    posting_frequency VARCHAR(50),
    best_posting_times JSONB DEFAULT '{}',

    -- Performance Metrics
    avg_engagement_rate DECIMAL(5,2),
    avg_reach INTEGER,
    avg_impressions INTEGER,
    growth_rate_30d DECIMAL(5,2),

    -- Goals
    follower_goal INTEGER,
    engagement_goal DECIMAL(5,2),
    content_goal_weekly INTEGER,

    -- Settings
    settings JSONB DEFAULT '{}',

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(organization_id, user_id)
);

CREATE INDEX idx_influencer_org ON influencer_profiles(organization_id);
CREATE INDEX idx_influencer_user ON influencer_profiles(user_id);
CREATE INDEX idx_influencer_niche ON influencer_profiles(niche);

CREATE TRIGGER update_influencer_updated_at
    BEFORE UPDATE ON influencer_profiles
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE influencer_profiles IS 'Influencer/creator profile data and metrics';

-- Hashtag research table
CREATE TABLE hashtag_research (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Hashtag Info
    hashtag VARCHAR(255) NOT NULL,
    platform VARCHAR(50) NOT NULL,

    -- Metrics
    post_count BIGINT,
    avg_likes INTEGER,
    avg_comments INTEGER,
    avg_engagement_rate DECIMAL(5,2),

    -- Classification
    category VARCHAR(100),
    difficulty VARCHAR(20), -- LOW, MEDIUM, HIGH, VERY_HIGH
    trending BOOLEAN DEFAULT FALSE,
    trending_score INTEGER,

    -- Related
    related_hashtags TEXT[],

    -- Tracking
    last_updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(organization_id, hashtag, platform)
);

CREATE INDEX idx_hashtag_org ON hashtag_research(organization_id);
CREATE INDEX idx_hashtag_platform ON hashtag_research(platform);
CREATE INDEX idx_hashtag_trending ON hashtag_research(trending);
CREATE INDEX idx_hashtag_category ON hashtag_research(category);

COMMENT ON TABLE hashtag_research IS 'Hashtag research data for social media optimization';
COMMENT ON COLUMN hashtag_research.difficulty IS 'LOW, MEDIUM, HIGH, VERY_HIGH';

-- Trending topics table
CREATE TABLE trending_topics (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    -- Topic Info
    topic VARCHAR(500) NOT NULL,
    platform VARCHAR(50) NOT NULL,
    region VARCHAR(10) DEFAULT 'US',

    -- Metrics
    volume INTEGER,
    velocity INTEGER,
    trend_score INTEGER,

    -- Related Content
    related_hashtags TEXT[],
    sample_posts JSONB DEFAULT '[]',

    -- Tracking
    first_seen_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    last_seen_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    peak_at TIMESTAMP WITH TIME ZONE,
    is_active BOOLEAN DEFAULT TRUE,

    UNIQUE(topic, platform, region)
);

CREATE INDEX idx_trending_platform ON trending_topics(platform);
CREATE INDEX idx_trending_region ON trending_topics(region);
CREATE INDEX idx_trending_active ON trending_topics(is_active);
CREATE INDEX idx_trending_score ON trending_topics(trend_score DESC);

COMMENT ON TABLE trending_topics IS 'Trending topics across social media platforms';

-- =====================================================
-- EMBEDDABLE FORMS FOR EXTERNAL SITES
-- =====================================================

-- Embed forms table
CREATE TABLE embed_forms (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID REFERENCES external_sites(id) ON DELETE SET NULL,

    -- Form Details
    name VARCHAR(255) NOT NULL,
    form_type VARCHAR(50) DEFAULT 'LEAD_CAPTURE', -- LEAD_CAPTURE, NEWSLETTER, CONTACT, SURVEY

    -- Form Configuration
    fields JSONB NOT NULL DEFAULT '[]',
    styling JSONB DEFAULT '{}',
    settings JSONB DEFAULT '{}',

    -- Embed Code
    embed_code TEXT,
    embed_script_url TEXT,
    allowed_domains TEXT[],

    -- Tracking
    is_active BOOLEAN DEFAULT TRUE,
    submission_count INTEGER DEFAULT 0,
    view_count INTEGER DEFAULT 0,
    conversion_rate DECIMAL(5,2),

    -- Integration
    webhook_url TEXT,
    crm_integration_id UUID,
    email_notification BOOLEAN DEFAULT TRUE,
    notification_emails TEXT[],

    -- Success/Thank You Page
    success_message TEXT DEFAULT 'Thank you for your submission!',
    redirect_url TEXT,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by UUID REFERENCES users(id)
);

CREATE INDEX idx_embed_forms_org ON embed_forms(organization_id);
CREATE INDEX idx_embed_forms_site ON embed_forms(external_site_id);
CREATE INDEX idx_embed_forms_active ON embed_forms(is_active);

CREATE TRIGGER update_embed_forms_updated_at
    BEFORE UPDATE ON embed_forms
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE embed_forms IS 'Embeddable lead capture forms for external websites';
COMMENT ON COLUMN embed_forms.form_type IS 'LEAD_CAPTURE, NEWSLETTER, CONTACT, SURVEY';

-- External leads table (leads captured from embed forms on external sites)
CREATE TABLE external_leads (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID REFERENCES external_sites(id) ON DELETE SET NULL,
    embed_form_id UUID REFERENCES embed_forms(id) ON DELETE SET NULL,

    -- Lead Info
    email VARCHAR(255),
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    phone VARCHAR(50),
    company VARCHAR(255),

    -- Capture Details
    source_url TEXT,
    source_page TEXT,
    referrer TEXT,
    utm_source VARCHAR(100),
    utm_medium VARCHAR(100),
    utm_campaign VARCHAR(100),

    -- Form Data
    form_data JSONB DEFAULT '{}',

    -- Tracking
    ip_address VARCHAR(45),
    user_agent TEXT,
    device_type VARCHAR(50),
    country VARCHAR(10),
    city VARCHAR(100),

    -- Status
    status VARCHAR(50) DEFAULT 'NEW', -- NEW, CONTACTED, QUALIFIED, CONVERTED, LOST
    score INTEGER,

    -- Sync
    synced_to_crm BOOLEAN DEFAULT FALSE,
    crm_lead_id VARCHAR(255),
    synced_to_main_leads BOOLEAN DEFAULT FALSE,
    main_lead_id UUID REFERENCES leads(id),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_ext_leads_org ON external_leads(organization_id);
CREATE INDEX idx_ext_leads_site ON external_leads(external_site_id);
CREATE INDEX idx_ext_leads_form ON external_leads(embed_form_id);
CREATE INDEX idx_ext_leads_email ON external_leads(email);
CREATE INDEX idx_ext_leads_status ON external_leads(status);
CREATE INDEX idx_ext_leads_created ON external_leads(created_at DESC);

CREATE TRIGGER update_ext_leads_updated_at
    BEFORE UPDATE ON external_leads
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE external_leads IS 'Leads captured from embed forms on external websites';
COMMENT ON COLUMN external_leads.status IS 'NEW, CONTACTED, QUALIFIED, CONVERTED, LOST';

-- =====================================================
-- CMS PUBLISHING LOG
-- =====================================================

-- CMS publish log table
CREATE TABLE cms_publish_log (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,
    cms_connection_id UUID NOT NULL REFERENCES cms_connections(id) ON DELETE CASCADE,

    -- Content Reference
    source_article_id UUID REFERENCES articles(id) ON DELETE SET NULL,
    source_type VARCHAR(50), -- ARTICLE, PAGE, MEDIA

    -- Published Content
    title VARCHAR(500),
    published_url TEXT,
    external_post_id VARCHAR(255),

    -- Status
    status VARCHAR(50) NOT NULL, -- PENDING, PUBLISHING, PUBLISHED, FAILED, UPDATED, DELETED

    -- Response
    response_code INTEGER,
    response_data JSONB DEFAULT '{}',
    error_message TEXT,

    -- Timing
    scheduled_at TIMESTAMP WITH TIME ZONE,
    published_at TIMESTAMP WITH TIME ZONE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by UUID REFERENCES users(id)
);

CREATE INDEX idx_cms_publish_org ON cms_publish_log(organization_id);
CREATE INDEX idx_cms_publish_site ON cms_publish_log(external_site_id);
CREATE INDEX idx_cms_publish_article ON cms_publish_log(source_article_id);
CREATE INDEX idx_cms_publish_status ON cms_publish_log(status);
CREATE INDEX idx_cms_publish_created ON cms_publish_log(created_at DESC);

COMMENT ON TABLE cms_publish_log IS 'Log of content published to external CMS platforms';
COMMENT ON COLUMN cms_publish_log.source_type IS 'ARTICLE, PAGE, MEDIA';
COMMENT ON COLUMN cms_publish_log.status IS 'PENDING, PUBLISHING, PUBLISHED, FAILED, UPDATED, DELETED';

-- =====================================================
-- CONTENT IDEAS FOR INFLUENCERS
-- =====================================================

-- Content ideas table
CREATE TABLE content_ideas (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    influencer_profile_id UUID REFERENCES influencer_profiles(id) ON DELETE CASCADE,

    -- Idea Details
    title VARCHAR(500) NOT NULL,
    description TEXT,
    content_type VARCHAR(50), -- VIDEO, IMAGE, CAROUSEL, STORY, REEL, SHORT, POST

    -- Target Platforms
    target_platforms TEXT[],

    -- Classification
    pillar VARCHAR(100),
    category VARCHAR(100),
    tags TEXT[],

    -- Trending/Relevance
    is_trending BOOLEAN DEFAULT FALSE,
    trend_score INTEGER,
    relevance_score INTEGER,

    -- Suggested Details
    suggested_hashtags TEXT[],
    suggested_caption TEXT,
    suggested_cta TEXT,

    -- Status
    status VARCHAR(50) DEFAULT 'SUGGESTED', -- SUGGESTED, SAVED, IN_PROGRESS, PUBLISHED, ARCHIVED

    -- Tracking
    source VARCHAR(50), -- AI_GENERATED, TREND_BASED, USER_CREATED, COMPETITOR_INSPIRED

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_content_ideas_org ON content_ideas(organization_id);
CREATE INDEX idx_content_ideas_profile ON content_ideas(influencer_profile_id);
CREATE INDEX idx_content_ideas_status ON content_ideas(status);
CREATE INDEX idx_content_ideas_trending ON content_ideas(is_trending);
CREATE INDEX idx_content_ideas_type ON content_ideas(content_type);

CREATE TRIGGER update_content_ideas_updated_at
    BEFORE UPDATE ON content_ideas
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE content_ideas IS 'Content ideas for influencers/creators';
COMMENT ON COLUMN content_ideas.content_type IS 'VIDEO, IMAGE, CAROUSEL, STORY, REEL, SHORT, POST';
COMMENT ON COLUMN content_ideas.status IS 'SUGGESTED, SAVED, IN_PROGRESS, PUBLISHED, ARCHIVED';
COMMENT ON COLUMN content_ideas.source IS 'AI_GENERATED, TREND_BASED, USER_CREATED, COMPETITOR_INSPIRED';

-- =====================================================
-- WEBHOOK CONFIGURATIONS FOR CUSTOM SITES
-- =====================================================

-- Custom website webhook configurations
CREATE TABLE custom_site_webhooks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,

    -- Webhook Configuration
    webhook_url TEXT NOT NULL,
    webhook_secret VARCHAR(255) NOT NULL,

    -- Events to Send
    events TEXT[] DEFAULT ARRAY['content.publish', 'content.update', 'content.delete'],

    -- Retry Configuration
    max_retries INTEGER DEFAULT 5,
    retry_interval_seconds INTEGER DEFAULT 60,

    -- Status
    is_active BOOLEAN DEFAULT TRUE,
    last_triggered_at TIMESTAMP WITH TIME ZONE,
    last_success_at TIMESTAMP WITH TIME ZONE,
    last_failure_at TIMESTAMP WITH TIME ZONE,
    failure_count INTEGER DEFAULT 0,

    -- Metadata
    headers JSONB DEFAULT '{}',
    metadata JSONB DEFAULT '{}',

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(external_site_id)
);

CREATE INDEX idx_custom_webhooks_org ON custom_site_webhooks(organization_id);
CREATE INDEX idx_custom_webhooks_site ON custom_site_webhooks(external_site_id);
CREATE INDEX idx_custom_webhooks_active ON custom_site_webhooks(is_active);

CREATE TRIGGER update_custom_webhooks_updated_at
    BEFORE UPDATE ON custom_site_webhooks
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE custom_site_webhooks IS 'Webhook configurations for custom-built websites';

-- Webhook delivery log
CREATE TABLE webhook_delivery_log (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    webhook_id UUID NOT NULL REFERENCES custom_site_webhooks(id) ON DELETE CASCADE,

    -- Event Info
    event_type VARCHAR(100) NOT NULL,
    payload JSONB NOT NULL,

    -- Delivery Status
    status VARCHAR(30) DEFAULT 'PENDING', -- PENDING, DELIVERED, FAILED, RETRYING
    attempt_count INTEGER DEFAULT 0,

    -- Response
    response_status_code INTEGER,
    response_body TEXT,
    response_time_ms INTEGER,

    -- Error Info
    error_message TEXT,

    -- Timing
    scheduled_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    delivered_at TIMESTAMP WITH TIME ZONE,
    next_retry_at TIMESTAMP WITH TIME ZONE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_webhook_delivery_org ON webhook_delivery_log(organization_id);
CREATE INDEX idx_webhook_delivery_webhook ON webhook_delivery_log(webhook_id);
CREATE INDEX idx_webhook_delivery_status ON webhook_delivery_log(status);
CREATE INDEX idx_webhook_delivery_scheduled ON webhook_delivery_log(scheduled_at) WHERE status = 'PENDING';
CREATE INDEX idx_webhook_delivery_retry ON webhook_delivery_log(next_retry_at) WHERE status = 'RETRYING';

COMMENT ON TABLE webhook_delivery_log IS 'Log of webhook delivery attempts';
COMMENT ON COLUMN webhook_delivery_log.status IS 'PENDING, DELIVERED, FAILED, RETRYING';

-- =====================================================
-- EXTERNAL SITE CONTENT SYNC
-- =====================================================

-- Track content that exists on external sites (imported or discovered)
CREATE TABLE external_content (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,

    -- Content Identifiers
    external_id VARCHAR(255), -- ID in the external CMS
    url TEXT NOT NULL,
    slug VARCHAR(500),

    -- Content Info
    title VARCHAR(500),
    content_type VARCHAR(50) DEFAULT 'POST', -- POST, PAGE, PRODUCT
    status VARCHAR(50), -- PUBLISHED, DRAFT, SCHEDULED

    -- Content
    content_html TEXT,
    content_markdown TEXT,
    excerpt TEXT,

    -- SEO
    meta_title VARCHAR(500),
    meta_description TEXT,

    -- Media
    featured_image_url TEXT,

    -- Categories & Tags
    categories TEXT[],
    tags TEXT[],

    -- Author
    author_name VARCHAR(255),
    author_email VARCHAR(255),

    -- Dates
    published_at TIMESTAMP WITH TIME ZONE,
    modified_at TIMESTAMP WITH TIME ZONE,

    -- Sync Status
    sync_status VARCHAR(30) DEFAULT 'SYNCED', -- SYNCED, MODIFIED, OUT_OF_SYNC, ERROR
    last_synced_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    -- Metadata
    metadata JSONB DEFAULT '{}',

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(external_site_id, url)
);

CREATE INDEX idx_ext_content_org ON external_content(organization_id);
CREATE INDEX idx_ext_content_site ON external_content(external_site_id);
CREATE INDEX idx_ext_content_url ON external_content(url);
CREATE INDEX idx_ext_content_type ON external_content(content_type);
CREATE INDEX idx_ext_content_sync ON external_content(sync_status);

CREATE TRIGGER update_ext_content_updated_at
    BEFORE UPDATE ON external_content
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE external_content IS 'Content discovered or imported from external websites';
COMMENT ON COLUMN external_content.content_type IS 'POST, PAGE, PRODUCT';
COMMENT ON COLUMN external_content.sync_status IS 'SYNCED, MODIFIED, OUT_OF_SYNC, ERROR';

-- =====================================================
-- ADD PERMISSIONS FOR EXTERNAL MODULE
-- =====================================================

-- First, add the external permission category if it doesn't exist
INSERT INTO permission_categories (category, display_name, description, sort_order)
VALUES ('external', 'External', 'External website integration permissions', 11)
ON CONFLICT (category) DO NOTHING;

-- Insert new permissions for the external module using the correct schema
INSERT INTO permissions (category_id, code, display_name, description, is_sensitive, sort_order)
SELECT
    pc.id,
    p.code,
    p.display_name,
    p.description,
    p.is_sensitive,
    p.sort_order
FROM permission_categories pc
CROSS JOIN (VALUES
    ('external', 'external.view', 'View external sites', 'View external sites and integrations', FALSE, 1),
    ('external', 'external.manage', 'Manage external sites', 'Manage external sites and integrations', FALSE, 2),
    ('external', 'external.admin', 'Admin external sites', 'Full admin access to external integrations', TRUE, 3)
) AS p(category, code, display_name, description, is_sensitive, sort_order)
WHERE pc.category = p.category
ON CONFLICT (code) DO NOTHING;

-- Update system roles to include external permissions (roles use TEXT[] permissions array)
UPDATE roles
SET permissions = array_append(permissions, 'external:read')
WHERE name IN ('OWNER', 'ADMIN', 'EDITOR', 'VIEWER')
  AND NOT (permissions @> ARRAY['external:read']);

UPDATE roles
SET permissions = array_append(permissions, 'external:write')
WHERE name IN ('OWNER', 'ADMIN', 'EDITOR')
  AND NOT (permissions @> ARRAY['external:write']);

UPDATE roles
SET permissions = array_append(permissions, 'external:admin')
WHERE name = 'OWNER'
  AND NOT (permissions @> ARRAY['external:admin']);
