-- =====================================================
-- MOD-17: External Website Feature Parity Tables
-- Author: Growlyt System
-- Date: 2025-01-08
-- Stories: BE-349, BE-352, BE-353, BE-354
-- =====================================================

-- =====================================================
-- BE-349: ADVANCED SEO INTEGRATION TABLES
-- =====================================================

-- External SEO health history tracking
CREATE TABLE external_seo_health_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,

    -- Health metrics (same as seo_health_history)
    overall_score INTEGER,
    technical_score INTEGER,
    content_score INTEGER,
    performance_score INTEGER,
    mobile_score INTEGER,

    -- Issue counts
    critical_issues INTEGER DEFAULT 0,
    warning_issues INTEGER DEFAULT 0,
    info_issues INTEGER DEFAULT 0,

    -- Core Web Vitals
    lcp_score DECIMAL(5,2),
    fid_score DECIMAL(5,2),
    cls_score DECIMAL(5,2),

    -- Tracking
    snapshot_date DATE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(external_site_id, snapshot_date)
);

CREATE INDEX idx_external_seo_health_site ON external_seo_health_history(external_site_id);
CREATE INDEX idx_external_seo_health_date ON external_seo_health_history(snapshot_date);
CREATE INDEX idx_external_seo_health_org ON external_seo_health_history(organization_id);

COMMENT ON TABLE external_seo_health_history IS 'Historical SEO health scores for external sites';

-- External GSC connections (separate from main gsc_connections for external sites)
CREATE TABLE external_gsc_connections (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,

    -- GSC Property
    property_url VARCHAR(500) NOT NULL,
    property_type VARCHAR(50) NOT NULL, -- URL_PREFIX, DOMAIN
    verification_status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, VERIFIED, FAILED

    -- OAuth Tokens (encrypted)
    access_token_encrypted TEXT,
    refresh_token_encrypted TEXT,
    token_expires_at TIMESTAMP WITH TIME ZONE,

    -- Sync Status
    last_sync_at TIMESTAMP WITH TIME ZONE,
    sync_status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, SYNCING, SYNCED, ERROR

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(external_site_id)
);

CREATE INDEX idx_external_gsc_site ON external_gsc_connections(external_site_id);
CREATE INDEX idx_external_gsc_org ON external_gsc_connections(organization_id);

CREATE TRIGGER update_external_gsc_updated_at
    BEFORE UPDATE ON external_gsc_connections
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE external_gsc_connections IS 'Google Search Console connections for external sites';
COMMENT ON COLUMN external_gsc_connections.property_type IS 'URL_PREFIX, DOMAIN';
COMMENT ON COLUMN external_gsc_connections.sync_status IS 'PENDING, SYNCING, SYNCED, ERROR';

-- External GA4 connections
CREATE TABLE external_ga4_connections (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,

    -- GA4 Property
    property_id VARCHAR(100) NOT NULL,
    property_name VARCHAR(255),

    -- OAuth Tokens (encrypted)
    access_token_encrypted TEXT,
    refresh_token_encrypted TEXT,
    token_expires_at TIMESTAMP WITH TIME ZONE,

    -- Sync Status
    last_sync_at TIMESTAMP WITH TIME ZONE,
    sync_status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, SYNCING, SYNCED, ERROR

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(external_site_id)
);

CREATE INDEX idx_external_ga4_site ON external_ga4_connections(external_site_id);
CREATE INDEX idx_external_ga4_org ON external_ga4_connections(organization_id);

CREATE TRIGGER update_external_ga4_updated_at
    BEFORE UPDATE ON external_ga4_connections
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE external_ga4_connections IS 'Google Analytics 4 connections for external sites';

-- External index status tracking
CREATE TABLE external_index_status (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,
    page_url VARCHAR(2000) NOT NULL,

    -- Index status
    coverage_state VARCHAR(100), -- Submitted and indexed, Crawled - currently not indexed, etc.
    indexing_state VARCHAR(100), -- INDEXING_ALLOWED, BLOCKED_BY_ROBOTS_TXT, etc.
    page_fetch_state VARCHAR(100),
    robots_txt_state VARCHAR(100),

    -- Last check
    last_checked_at TIMESTAMP WITH TIME ZONE,
    last_crawled_at TIMESTAMP WITH TIME ZONE,

    -- Request indexing
    indexing_requested_at TIMESTAMP WITH TIME ZONE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(external_site_id, page_url)
);

CREATE INDEX idx_external_index_site ON external_index_status(external_site_id);
CREATE INDEX idx_external_index_org ON external_index_status(organization_id);
CREATE INDEX idx_external_index_url ON external_index_status(page_url);

CREATE TRIGGER update_external_index_updated_at
    BEFORE UPDATE ON external_index_status
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE external_index_status IS 'Google index status for external site pages';

-- =====================================================
-- BE-352: CRO INTEGRATION TABLES
-- =====================================================

-- External CRO recommendations
CREATE TABLE external_cro_recommendations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,

    -- Recommendation details
    type VARCHAR(100) NOT NULL,
    category VARCHAR(100),
    title VARCHAR(500) NOT NULL,
    description TEXT,
    impact_level VARCHAR(50), -- HIGH, MEDIUM, LOW
    effort_level VARCHAR(50), -- HIGH, MEDIUM, LOW

    -- Status
    status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, IN_PROGRESS, IMPLEMENTED, DISMISSED
    implemented_at TIMESTAMP WITH TIME ZONE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_external_cro_site ON external_cro_recommendations(external_site_id);
CREATE INDEX idx_external_cro_org ON external_cro_recommendations(organization_id);
CREATE INDEX idx_external_cro_status ON external_cro_recommendations(status);

CREATE TRIGGER update_external_cro_updated_at
    BEFORE UPDATE ON external_cro_recommendations
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE external_cro_recommendations IS 'CRO recommendations for external sites';
COMMENT ON COLUMN external_cro_recommendations.impact_level IS 'HIGH, MEDIUM, LOW';
COMMENT ON COLUMN external_cro_recommendations.status IS 'PENDING, IN_PROGRESS, IMPLEMENTED, DISMISSED';

-- External conversion events tracking
CREATE TABLE external_conversion_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,

    -- Event details
    event_type VARCHAR(100) NOT NULL,
    event_name VARCHAR(255),
    page_url VARCHAR(2000),

    -- Visitor
    visitor_id VARCHAR(255),
    session_id VARCHAR(255),

    -- Value
    conversion_value DECIMAL(12,2),
    currency VARCHAR(10) DEFAULT 'USD',

    -- Metadata
    metadata JSONB DEFAULT '{}',

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_external_conv_site ON external_conversion_events(external_site_id);
CREATE INDEX idx_external_conv_org ON external_conversion_events(organization_id);
CREATE INDEX idx_external_conv_created ON external_conversion_events(created_at DESC);
CREATE INDEX idx_external_conv_type ON external_conversion_events(event_type);

COMMENT ON TABLE external_conversion_events IS 'Conversion events tracked on external sites';

-- =====================================================
-- BE-353: LOCAL SEO - Add GBP link to external sites
-- =====================================================

ALTER TABLE external_sites ADD COLUMN IF NOT EXISTS gbp_profile_id UUID;

-- =====================================================
-- BE-354: REPORTING INTEGRATION TABLES
-- =====================================================

-- External site analytics snapshots
CREATE TABLE external_analytics_snapshots (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,

    snapshot_date DATE NOT NULL,

    -- Traffic metrics (from GA4)
    sessions INTEGER DEFAULT 0,
    users INTEGER DEFAULT 0,
    page_views INTEGER DEFAULT 0,
    bounce_rate DECIMAL(5,2),
    avg_session_duration INTEGER,

    -- Search metrics (from GSC)
    impressions INTEGER DEFAULT 0,
    clicks INTEGER DEFAULT 0,
    average_position DECIMAL(5,2),
    ctr DECIMAL(5,2),

    -- Conversion metrics
    conversions INTEGER DEFAULT 0,
    conversion_rate DECIMAL(5,2),
    revenue DECIMAL(12,2),

    -- Content metrics
    articles_published INTEGER DEFAULT 0,
    social_posts INTEGER DEFAULT 0,
    leads_captured INTEGER DEFAULT 0,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(external_site_id, snapshot_date)
);

CREATE INDEX idx_ext_analytics_site ON external_analytics_snapshots(external_site_id);
CREATE INDEX idx_ext_analytics_org ON external_analytics_snapshots(organization_id);
CREATE INDEX idx_ext_analytics_date ON external_analytics_snapshots(snapshot_date);

COMMENT ON TABLE external_analytics_snapshots IS 'Daily analytics snapshots for external sites';

-- =====================================================
-- BE-350: LEAD MANAGEMENT - Extend embed forms
-- =====================================================

ALTER TABLE embed_forms ADD COLUMN IF NOT EXISTS nurture_sequence_id UUID;
ALTER TABLE embed_forms ADD COLUMN IF NOT EXISTS scoring_bonus INTEGER DEFAULT 10;

-- Add lead_id to external_leads if not exists (for linking to main leads table)
-- Already exists in V33, but ensure it's there
ALTER TABLE external_leads ADD COLUMN IF NOT EXISTS lead_id UUID REFERENCES leads(id);

-- =====================================================
-- BE-351: COMPETITOR ANALYSIS - Add external_site_id to competitors
-- =====================================================

-- Add external site reference to competitor tracking if tables exist
DO $$
BEGIN
    IF EXISTS (SELECT FROM information_schema.tables WHERE table_name = 'competitors') THEN
        ALTER TABLE competitors ADD COLUMN IF NOT EXISTS external_site_id UUID REFERENCES external_sites(id);
    END IF;
END $$;

-- =====================================================
-- BE-354: Add external_site_id to existing reporting tables
-- =====================================================

DO $$
BEGIN
    IF EXISTS (SELECT FROM information_schema.tables WHERE table_name = 'goals') THEN
        ALTER TABLE goals ADD COLUMN IF NOT EXISTS external_site_id UUID REFERENCES external_sites(id);
    END IF;

    IF EXISTS (SELECT FROM information_schema.tables WHERE table_name = 'reports') THEN
        ALTER TABLE reports ADD COLUMN IF NOT EXISTS external_site_id UUID REFERENCES external_sites(id);
    END IF;
END $$;
