-- V6: SEO Engine Schema - Technical SEO Automation
-- MOD-06: Site health monitoring, SEO issues, GSC/GA4 integrations, Core Web Vitals
-- Author: Growlyt System
-- Date: 2024-12-26

-- ============================================
-- Custom Enum Types for SEO Module
-- ============================================
-- Drop types if they exist (for idempotency in development)
DROP TYPE IF EXISTS seo_issue_severity CASCADE;
DROP TYPE IF EXISTS seo_issue_status CASCADE;
DROP TYPE IF EXISTS crawl_status CASCADE;
DROP TYPE IF EXISTS web_vitals_rating CASCADE;
DROP TYPE IF EXISTS index_state CASCADE;
DROP TYPE IF EXISTS device_type CASCADE;

CREATE TYPE seo_issue_severity AS ENUM ('CRITICAL', 'HIGH', 'MEDIUM', 'LOW', 'INFO');
CREATE TYPE seo_issue_status AS ENUM ('OPEN', 'IN_PROGRESS', 'FIXED', 'IGNORED', 'WONT_FIX');
CREATE TYPE crawl_status AS ENUM ('PENDING', 'IN_PROGRESS', 'COMPLETED', 'FAILED');
CREATE TYPE web_vitals_rating AS ENUM ('GOOD', 'NEEDS_IMPROVEMENT', 'POOR');
CREATE TYPE index_state AS ENUM ('INDEXED', 'DISCOVERED', 'CRAWLED', 'NOT_INDEXED', 'PENDING', 'EXCLUDED');
CREATE TYPE device_type AS ENUM ('DESKTOP', 'MOBILE');

-- ============================================
-- SEO Audits Table
-- ============================================
CREATE TABLE seo_audits (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,

    -- Audit Info
    audit_type VARCHAR(50) DEFAULT 'FULL', -- FULL, QUICK, SCHEDULED
    trigger_type VARCHAR(50) DEFAULT 'MANUAL', -- MANUAL, SCHEDULED, ON_PUBLISH

    -- Scores (0-100)
    overall_score INTEGER,
    technical_score INTEGER,
    content_score INTEGER,
    performance_score INTEGER,
    mobile_score INTEGER,
    security_score INTEGER,

    -- Crawl Stats
    pages_crawled INTEGER DEFAULT 0,
    pages_with_issues INTEGER DEFAULT 0,
    total_issues INTEGER DEFAULT 0,
    critical_issues INTEGER DEFAULT 0,
    high_issues INTEGER DEFAULT 0,
    medium_issues INTEGER DEFAULT 0,
    low_issues INTEGER DEFAULT 0,

    -- Results
    crawl_data JSONB DEFAULT '{}',
    summary JSONB DEFAULT '{}',

    -- Status
    status crawl_status DEFAULT 'PENDING',
    started_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    error_message TEXT,
    processing_time_ms INTEGER,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_seo_audits_org ON seo_audits(organization_id);
CREATE INDEX idx_seo_audits_website ON seo_audits(website_id);
CREATE INDEX idx_seo_audits_status ON seo_audits(status);
CREATE INDEX idx_seo_audits_created ON seo_audits(created_at DESC);

COMMENT ON TABLE seo_audits IS 'SEO audit records with scores and results';
COMMENT ON COLUMN seo_audits.audit_type IS 'Type of audit: FULL, QUICK, SCHEDULED';
COMMENT ON COLUMN seo_audits.crawl_data IS 'Raw crawl data in JSON format';
COMMENT ON COLUMN seo_audits.summary IS 'Audit summary with strengths, weaknesses, recommendations';

-- ============================================
-- SEO Issues Table
-- ============================================
CREATE TABLE seo_issues (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,
    audit_id UUID REFERENCES seo_audits(id) ON DELETE SET NULL,
    page_id UUID REFERENCES website_pages(id) ON DELETE CASCADE,

    -- Issue Details
    issue_type VARCHAR(100) NOT NULL,
    category VARCHAR(100) NOT NULL, -- TECHNICAL, CONTENT, PERFORMANCE, MOBILE, SECURITY
    severity seo_issue_severity NOT NULL,
    title VARCHAR(500) NOT NULL,
    description TEXT,

    -- Affected Resource
    affected_url TEXT,
    affected_element TEXT,

    -- Fix Information
    recommendation TEXT,
    auto_fixable BOOLEAN DEFAULT FALSE,
    fix_effort VARCHAR(50), -- LOW, MEDIUM, HIGH
    fix_impact VARCHAR(50), -- LOW, MEDIUM, HIGH

    -- Status
    status seo_issue_status DEFAULT 'OPEN',
    fixed_at TIMESTAMP WITH TIME ZONE,
    fixed_by UUID REFERENCES users(id) ON DELETE SET NULL,
    fix_notes TEXT,

    -- Tracking
    first_detected_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    last_detected_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    occurrences INTEGER DEFAULT 1,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_seo_issues_org ON seo_issues(organization_id);
CREATE INDEX idx_seo_issues_website ON seo_issues(website_id);
CREATE INDEX idx_seo_issues_audit ON seo_issues(audit_id);
CREATE INDEX idx_seo_issues_severity ON seo_issues(severity);
CREATE INDEX idx_seo_issues_status ON seo_issues(status);
CREATE INDEX idx_seo_issues_type ON seo_issues(issue_type);
CREATE INDEX idx_seo_issues_category ON seo_issues(category);
CREATE INDEX idx_seo_issues_page ON seo_issues(page_id);

CREATE TRIGGER update_seo_issues_updated_at
    BEFORE UPDATE ON seo_issues
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE seo_issues IS 'Detected SEO issues with severity and status tracking';
COMMENT ON COLUMN seo_issues.issue_type IS 'Issue type code: MISSING_META_DESCRIPTION, BROKEN_LINK, etc.';
COMMENT ON COLUMN seo_issues.category IS 'Issue category: TECHNICAL, CONTENT, PERFORMANCE, MOBILE, SECURITY';
COMMENT ON COLUMN seo_issues.auto_fixable IS 'Whether this issue can be automatically fixed';

-- ============================================
-- Core Web Vitals Tracking
-- ============================================
CREATE TABLE core_web_vitals (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,
    page_id UUID REFERENCES website_pages(id) ON DELETE CASCADE,

    -- Page URL
    url TEXT NOT NULL,
    device_type device_type DEFAULT 'DESKTOP',

    -- Core Metrics
    lcp_value DECIMAL(10,2), -- Largest Contentful Paint (ms)
    lcp_rating web_vitals_rating,
    fid_value DECIMAL(10,2), -- First Input Delay (ms)
    fid_rating web_vitals_rating,
    cls_value DECIMAL(10,4), -- Cumulative Layout Shift
    cls_rating web_vitals_rating,
    inp_value DECIMAL(10,2), -- Interaction to Next Paint (ms)
    inp_rating web_vitals_rating,
    ttfb_value DECIMAL(10,2), -- Time to First Byte (ms)
    ttfb_rating web_vitals_rating,

    -- Overall
    overall_rating web_vitals_rating,

    -- Source
    source VARCHAR(50) DEFAULT 'LIGHTHOUSE', -- LIGHTHOUSE, CRUX, FIELD_DATA

    measured_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_cwv_org ON core_web_vitals(organization_id);
CREATE INDEX idx_cwv_website ON core_web_vitals(website_id);
CREATE INDEX idx_cwv_page ON core_web_vitals(page_id);
CREATE INDEX idx_cwv_device ON core_web_vitals(device_type);
CREATE INDEX idx_cwv_measured ON core_web_vitals(measured_at DESC);
CREATE INDEX idx_cwv_url ON core_web_vitals(url);

COMMENT ON TABLE core_web_vitals IS 'Core Web Vitals measurements over time';
COMMENT ON COLUMN core_web_vitals.lcp_value IS 'Largest Contentful Paint in seconds';
COMMENT ON COLUMN core_web_vitals.fid_value IS 'First Input Delay in milliseconds';
COMMENT ON COLUMN core_web_vitals.cls_value IS 'Cumulative Layout Shift score';
COMMENT ON COLUMN core_web_vitals.inp_value IS 'Interaction to Next Paint in milliseconds';
COMMENT ON COLUMN core_web_vitals.ttfb_value IS 'Time to First Byte in milliseconds';

-- ============================================
-- Index Status Tracking
-- ============================================
CREATE TABLE index_status (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,
    page_id UUID REFERENCES website_pages(id) ON DELETE CASCADE,

    -- URL
    url TEXT NOT NULL,

    -- Status
    is_indexed BOOLEAN,
    index_state index_state DEFAULT 'PENDING',
    coverage_state VARCHAR(100), -- SUBMITTED_AND_INDEXED, CRAWLED_NOT_INDEXED, etc.

    -- Details
    last_crawl_time TIMESTAMP WITH TIME ZONE,
    crawl_allowed BOOLEAN,
    indexing_allowed BOOLEAN,
    robots_txt_state VARCHAR(100),
    canonical_url TEXT,

    -- Issues
    indexing_issues TEXT[],

    -- Indexing Request
    last_indexing_request_at TIMESTAMP WITH TIME ZONE,
    indexing_request_status VARCHAR(50),

    checked_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(website_id, url)
);

CREATE INDEX idx_index_status_org ON index_status(organization_id);
CREATE INDEX idx_index_status_website ON index_status(website_id);
CREATE INDEX idx_index_status_page ON index_status(page_id);
CREATE INDEX idx_index_status_indexed ON index_status(is_indexed);
CREATE INDEX idx_index_status_state ON index_status(index_state);

CREATE TRIGGER update_index_status_updated_at
    BEFORE UPDATE ON index_status
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE index_status IS 'Page indexation status from Google Search Console';
COMMENT ON COLUMN index_status.index_state IS 'Current index state: INDEXED, DISCOVERED, CRAWLED, NOT_INDEXED, PENDING, EXCLUDED';
COMMENT ON COLUMN index_status.coverage_state IS 'GSC coverage state description';

-- ============================================
-- Google Search Console Connections
-- ============================================
CREATE TABLE gsc_connections (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,

    -- GSC Property
    property_url TEXT NOT NULL,
    property_type VARCHAR(50), -- DOMAIN, URL_PREFIX

    -- OAuth
    access_token TEXT,
    refresh_token TEXT,
    token_expires_at TIMESTAMP WITH TIME ZONE,
    scopes TEXT[],

    -- Google Account Info
    google_account_email VARCHAR(255),
    google_account_id VARCHAR(100),

    -- Sync Status
    is_connected BOOLEAN DEFAULT FALSE,
    last_sync_at TIMESTAMP WITH TIME ZONE,
    sync_error TEXT,

    -- Settings
    auto_sync_enabled BOOLEAN DEFAULT TRUE,
    sync_frequency_hours INTEGER DEFAULT 24,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(website_id)
);

CREATE INDEX idx_gsc_connections_org ON gsc_connections(organization_id);
CREATE INDEX idx_gsc_connections_connected ON gsc_connections(is_connected);

CREATE TRIGGER update_gsc_connections_updated_at
    BEFORE UPDATE ON gsc_connections
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE gsc_connections IS 'Google Search Console OAuth connections';
COMMENT ON COLUMN gsc_connections.property_type IS 'GSC property type: DOMAIN or URL_PREFIX';
COMMENT ON COLUMN gsc_connections.access_token IS 'Encrypted OAuth access token';
COMMENT ON COLUMN gsc_connections.refresh_token IS 'Encrypted OAuth refresh token';

-- ============================================
-- GSC Performance Data
-- ============================================
CREATE TABLE gsc_performance_data (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,

    -- Dimensions
    date DATE NOT NULL,
    query TEXT,
    page TEXT,
    country VARCHAR(10),
    device VARCHAR(20),

    -- Metrics
    clicks INTEGER DEFAULT 0,
    impressions INTEGER DEFAULT 0,
    ctr DECIMAL(7,6),
    position DECIMAL(5,2),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Partial unique index - handle NULL values properly
CREATE UNIQUE INDEX idx_gsc_perf_unique ON gsc_performance_data(
    website_id,
    date,
    COALESCE(query, ''),
    COALESCE(page, ''),
    COALESCE(country, ''),
    COALESCE(device, '')
);

CREATE INDEX idx_gsc_perf_org ON gsc_performance_data(organization_id);
CREATE INDEX idx_gsc_perf_website ON gsc_performance_data(website_id);
CREATE INDEX idx_gsc_perf_date ON gsc_performance_data(date);
CREATE INDEX idx_gsc_perf_query ON gsc_performance_data(query) WHERE query IS NOT NULL;
CREATE INDEX idx_gsc_perf_page ON gsc_performance_data(page) WHERE page IS NOT NULL;
CREATE INDEX idx_gsc_perf_website_date ON gsc_performance_data(website_id, date DESC);

COMMENT ON TABLE gsc_performance_data IS 'Google Search Console performance metrics';
COMMENT ON COLUMN gsc_performance_data.ctr IS 'Click-through rate (0.0 to 1.0)';
COMMENT ON COLUMN gsc_performance_data.position IS 'Average position in search results';

-- ============================================
-- Google Analytics 4 Connections
-- ============================================
CREATE TABLE ga4_connections (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,

    -- GA4 Property
    property_id VARCHAR(50) NOT NULL,
    property_name VARCHAR(255),
    measurement_id VARCHAR(50),
    stream_id VARCHAR(50),

    -- OAuth
    access_token TEXT,
    refresh_token TEXT,
    token_expires_at TIMESTAMP WITH TIME ZONE,

    -- Google Account Info
    google_account_email VARCHAR(255),
    google_account_id VARCHAR(100),

    -- Status
    is_connected BOOLEAN DEFAULT FALSE,
    last_sync_at TIMESTAMP WITH TIME ZONE,
    sync_error TEXT,

    -- Settings
    auto_sync_enabled BOOLEAN DEFAULT TRUE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(website_id)
);

CREATE INDEX idx_ga4_connections_org ON ga4_connections(organization_id);
CREATE INDEX idx_ga4_connections_connected ON ga4_connections(is_connected);

CREATE TRIGGER update_ga4_connections_updated_at
    BEFORE UPDATE ON ga4_connections
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE ga4_connections IS 'Google Analytics 4 OAuth connections';
COMMENT ON COLUMN ga4_connections.property_id IS 'GA4 property ID';
COMMENT ON COLUMN ga4_connections.measurement_id IS 'GA4 measurement ID (G-XXXXX)';
COMMENT ON COLUMN ga4_connections.stream_id IS 'GA4 data stream ID';

-- ============================================
-- GA4 Traffic Data
-- ============================================
CREATE TABLE ga4_traffic_data (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,

    -- Dimensions
    date DATE NOT NULL,
    source VARCHAR(255),
    medium VARCHAR(100),
    page_path TEXT,
    country VARCHAR(10),
    device_category VARCHAR(50),

    -- Metrics
    sessions INTEGER DEFAULT 0,
    users INTEGER DEFAULT 0,
    new_users INTEGER DEFAULT 0,
    pageviews INTEGER DEFAULT 0,
    avg_session_duration DECIMAL(10,2),
    bounce_rate DECIMAL(5,4),
    pages_per_session DECIMAL(5,2),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE UNIQUE INDEX idx_ga4_traffic_unique ON ga4_traffic_data(
    website_id,
    date,
    COALESCE(source, ''),
    COALESCE(medium, ''),
    COALESCE(page_path, ''),
    COALESCE(country, ''),
    COALESCE(device_category, '')
);

CREATE INDEX idx_ga4_traffic_org ON ga4_traffic_data(organization_id);
CREATE INDEX idx_ga4_traffic_website ON ga4_traffic_data(website_id);
CREATE INDEX idx_ga4_traffic_date ON ga4_traffic_data(date);
CREATE INDEX idx_ga4_traffic_website_date ON ga4_traffic_data(website_id, date DESC);

COMMENT ON TABLE ga4_traffic_data IS 'Google Analytics 4 traffic metrics';
COMMENT ON COLUMN ga4_traffic_data.bounce_rate IS 'Bounce rate (0.0 to 1.0)';

-- ============================================
-- Crawl Results (Detailed Page-Level Data)
-- ============================================
CREATE TABLE crawl_results (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    audit_id UUID NOT NULL REFERENCES seo_audits(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,
    page_id UUID REFERENCES website_pages(id) ON DELETE SET NULL,

    -- URL
    url TEXT NOT NULL,
    status_code INTEGER,
    content_type VARCHAR(100),

    -- Page Data
    title VARCHAR(500),
    meta_description TEXT,
    canonical_url TEXT,
    robots_directives TEXT[],

    -- Content
    word_count INTEGER,
    heading_structure JSONB DEFAULT '{}',
    internal_links INTEGER DEFAULT 0,
    external_links INTEGER DEFAULT 0,
    images_count INTEGER DEFAULT 0,
    images_without_alt INTEGER DEFAULT 0,

    -- Technical
    page_size_bytes INTEGER,
    load_time_ms INTEGER,
    is_mobile_friendly BOOLEAN,
    has_structured_data BOOLEAN,
    structured_data_types TEXT[],

    -- Linking
    inbound_internal_links INTEGER DEFAULT 0,
    outbound_internal_links INTEGER DEFAULT 0,
    outbound_external_links INTEGER DEFAULT 0,
    broken_links JSONB DEFAULT '[]',

    -- Security
    has_https BOOLEAN,
    has_mixed_content BOOLEAN,

    -- Issues found on this page
    issues JSONB DEFAULT '[]',

    crawled_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_crawl_results_audit ON crawl_results(audit_id);
CREATE INDEX idx_crawl_results_website ON crawl_results(website_id);
CREATE INDEX idx_crawl_results_page ON crawl_results(page_id);
CREATE INDEX idx_crawl_results_url ON crawl_results(url);
CREATE INDEX idx_crawl_results_status ON crawl_results(status_code);

COMMENT ON TABLE crawl_results IS 'Detailed page-level crawl data from SEO audits';
COMMENT ON COLUMN crawl_results.heading_structure IS 'JSON structure of H1-H6 headings';
COMMENT ON COLUMN crawl_results.issues IS 'JSON array of issues found on this page';

-- ============================================
-- SEO Health History (For Trend Tracking)
-- ============================================
CREATE TABLE seo_health_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,

    -- Date
    recorded_date DATE NOT NULL,

    -- Scores
    overall_score INTEGER,
    technical_score INTEGER,
    content_score INTEGER,
    performance_score INTEGER,
    mobile_score INTEGER,
    security_score INTEGER,

    -- Issue Counts
    critical_issues INTEGER DEFAULT 0,
    high_issues INTEGER DEFAULT 0,
    medium_issues INTEGER DEFAULT 0,
    low_issues INTEGER DEFAULT 0,

    -- Pages
    total_pages INTEGER DEFAULT 0,
    indexed_pages INTEGER DEFAULT 0,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(website_id, recorded_date)
);

CREATE INDEX idx_health_history_org ON seo_health_history(organization_id);
CREATE INDEX idx_health_history_website ON seo_health_history(website_id);
CREATE INDEX idx_health_history_date ON seo_health_history(recorded_date DESC);

COMMENT ON TABLE seo_health_history IS 'Daily SEO health score history for trend analysis';

-- ============================================
-- SEO Issue Types Reference Data
-- ============================================
CREATE TABLE seo_issue_types (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    issue_code VARCHAR(100) UNIQUE NOT NULL,
    category VARCHAR(50) NOT NULL,
    default_severity seo_issue_severity NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    recommendation TEXT,
    auto_fixable BOOLEAN DEFAULT FALSE,
    fix_effort VARCHAR(50),
    fix_impact VARCHAR(50),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_issue_types_code ON seo_issue_types(issue_code);
CREATE INDEX idx_issue_types_category ON seo_issue_types(category);

-- Seed SEO Issue Types
INSERT INTO seo_issue_types (issue_code, category, default_severity, title, description, recommendation, auto_fixable, fix_effort, fix_impact) VALUES
-- Content Issues
('MISSING_TITLE', 'CONTENT', 'CRITICAL', 'Missing Page Title', 'Page is missing a title tag', 'Add a unique, descriptive title tag under 60 characters', TRUE, 'LOW', 'HIGH'),
('MISSING_META_DESCRIPTION', 'CONTENT', 'HIGH', 'Missing Meta Description', 'Page is missing a meta description tag', 'Add a compelling meta description between 150-160 characters', TRUE, 'LOW', 'HIGH'),
('DUPLICATE_TITLE', 'CONTENT', 'HIGH', 'Duplicate Title Tag', 'Multiple pages have the same title tag', 'Create unique title tags for each page', FALSE, 'MEDIUM', 'HIGH'),
('DUPLICATE_META_DESCRIPTION', 'CONTENT', 'MEDIUM', 'Duplicate Meta Description', 'Multiple pages have the same meta description', 'Create unique meta descriptions for each page', FALSE, 'MEDIUM', 'MEDIUM'),
('TITLE_TOO_LONG', 'CONTENT', 'MEDIUM', 'Title Too Long', 'Title tag exceeds 60 characters', 'Shorten the title tag to under 60 characters', FALSE, 'LOW', 'MEDIUM'),
('TITLE_TOO_SHORT', 'CONTENT', 'LOW', 'Title Too Short', 'Title tag is under 30 characters', 'Expand the title tag to be more descriptive', FALSE, 'LOW', 'LOW'),
('META_DESCRIPTION_TOO_LONG', 'CONTENT', 'LOW', 'Meta Description Too Long', 'Meta description exceeds 160 characters', 'Shorten the meta description to under 160 characters', FALSE, 'LOW', 'LOW'),
('META_DESCRIPTION_TOO_SHORT', 'CONTENT', 'LOW', 'Meta Description Too Short', 'Meta description is under 70 characters', 'Expand the meta description to be more compelling', FALSE, 'LOW', 'LOW'),
('MISSING_H1', 'CONTENT', 'HIGH', 'Missing H1 Heading', 'Page is missing an H1 heading', 'Add a single H1 heading that describes the page content', FALSE, 'LOW', 'HIGH'),
('MULTIPLE_H1', 'CONTENT', 'MEDIUM', 'Multiple H1 Headings', 'Page has more than one H1 heading', 'Use only one H1 heading per page', FALSE, 'LOW', 'MEDIUM'),
('THIN_CONTENT', 'CONTENT', 'MEDIUM', 'Thin Content', 'Page has less than 300 words of content', 'Add more substantive content to the page', FALSE, 'HIGH', 'MEDIUM'),
('MISSING_ALT_TEXT', 'CONTENT', 'MEDIUM', 'Images Missing Alt Text', 'Images are missing alt text attributes', 'Add descriptive alt text to all images', TRUE, 'LOW', 'MEDIUM'),

-- Technical Issues
('BROKEN_INTERNAL_LINK', 'TECHNICAL', 'HIGH', 'Broken Internal Link', 'Internal link points to a non-existent page', 'Fix or remove the broken link', TRUE, 'LOW', 'HIGH'),
('BROKEN_EXTERNAL_LINK', 'TECHNICAL', 'MEDIUM', 'Broken External Link', 'External link points to a non-existent page', 'Fix or remove the broken link', FALSE, 'LOW', 'LOW'),
('MISSING_CANONICAL', 'TECHNICAL', 'MEDIUM', 'Missing Canonical Tag', 'Page is missing a canonical tag', 'Add a canonical tag pointing to the preferred URL', TRUE, 'LOW', 'MEDIUM'),
('SELF_REFERENCING_CANONICAL', 'TECHNICAL', 'INFO', 'Self-Referencing Canonical', 'Page has a canonical tag pointing to itself', 'This is correct but can be removed if unnecessary', FALSE, 'LOW', 'LOW'),
('REDIRECT_CHAIN', 'TECHNICAL', 'MEDIUM', 'Redirect Chain', 'Multiple redirects before reaching final destination', 'Update links to point directly to the final URL', TRUE, 'MEDIUM', 'MEDIUM'),
('REDIRECT_LOOP', 'TECHNICAL', 'CRITICAL', 'Redirect Loop', 'Page is caught in an infinite redirect loop', 'Fix the redirect configuration immediately', FALSE, 'MEDIUM', 'CRITICAL'),
('MISSING_SITEMAP', 'TECHNICAL', 'HIGH', 'Missing XML Sitemap', 'Website does not have an XML sitemap', 'Create and submit an XML sitemap', TRUE, 'LOW', 'HIGH'),
('MISSING_ROBOTS_TXT', 'TECHNICAL', 'MEDIUM', 'Missing robots.txt', 'Website does not have a robots.txt file', 'Create a robots.txt file', TRUE, 'LOW', 'MEDIUM'),
('ORPHAN_PAGE', 'TECHNICAL', 'MEDIUM', 'Orphan Page', 'Page has no internal links pointing to it', 'Add internal links to this page from other pages', FALSE, 'MEDIUM', 'MEDIUM'),
('NOINDEX_IN_SITEMAP', 'TECHNICAL', 'MEDIUM', 'Noindex Page in Sitemap', 'Noindex page is included in the sitemap', 'Remove noindex pages from the sitemap', FALSE, 'LOW', 'MEDIUM'),

-- Performance Issues
('SLOW_PAGE_LOAD', 'PERFORMANCE', 'HIGH', 'Slow Page Load', 'Page takes more than 3 seconds to load', 'Optimize images, enable caching, minimize scripts', FALSE, 'HIGH', 'HIGH'),
('LARGE_PAGE_SIZE', 'PERFORMANCE', 'MEDIUM', 'Large Page Size', 'Page size exceeds 3MB', 'Reduce page size by optimizing assets', FALSE, 'MEDIUM', 'MEDIUM'),
('LARGE_IMAGE', 'PERFORMANCE', 'MEDIUM', 'Large Images', 'Images are not optimized and exceed 200KB', 'Compress and optimize images', TRUE, 'LOW', 'MEDIUM'),
('UNCOMPRESSED_RESOURCES', 'PERFORMANCE', 'MEDIUM', 'Uncompressed Resources', 'CSS/JS files are not compressed', 'Enable gzip compression', TRUE, 'LOW', 'MEDIUM'),
('RENDER_BLOCKING_RESOURCES', 'PERFORMANCE', 'MEDIUM', 'Render-Blocking Resources', 'CSS/JS blocking the page render', 'Defer or async load non-critical resources', FALSE, 'MEDIUM', 'MEDIUM'),
('POOR_LCP', 'PERFORMANCE', 'HIGH', 'Poor LCP Score', 'Largest Contentful Paint exceeds 2.5s', 'Optimize the largest content element', FALSE, 'HIGH', 'HIGH'),
('POOR_FID', 'PERFORMANCE', 'HIGH', 'Poor FID Score', 'First Input Delay exceeds 100ms', 'Reduce JavaScript execution time', FALSE, 'HIGH', 'HIGH'),
('POOR_CLS', 'PERFORMANCE', 'HIGH', 'Poor CLS Score', 'Cumulative Layout Shift exceeds 0.1', 'Add size attributes to images and embeds', FALSE, 'MEDIUM', 'HIGH'),

-- Mobile Issues
('NOT_MOBILE_FRIENDLY', 'MOBILE', 'HIGH', 'Not Mobile Friendly', 'Page is not optimized for mobile devices', 'Implement responsive design', FALSE, 'HIGH', 'HIGH'),
('VIEWPORT_NOT_SET', 'MOBILE', 'HIGH', 'Viewport Not Set', 'Page is missing a viewport meta tag', 'Add a viewport meta tag', TRUE, 'LOW', 'HIGH'),
('SMALL_TAP_TARGETS', 'MOBILE', 'MEDIUM', 'Small Tap Targets', 'Interactive elements are too small for mobile', 'Increase button and link sizes', FALSE, 'MEDIUM', 'MEDIUM'),
('CONTENT_WIDER_THAN_SCREEN', 'MOBILE', 'MEDIUM', 'Content Wider Than Screen', 'Content extends beyond mobile viewport', 'Fix layout to fit within viewport', FALSE, 'MEDIUM', 'MEDIUM'),
('SMALL_FONT_SIZE', 'MOBILE', 'LOW', 'Small Font Size', 'Font size is too small for mobile reading', 'Increase base font size to at least 16px', FALSE, 'LOW', 'LOW'),

-- Security Issues
('MISSING_HTTPS', 'SECURITY', 'CRITICAL', 'Missing HTTPS', 'Page is served over insecure HTTP', 'Install an SSL certificate and enable HTTPS', FALSE, 'MEDIUM', 'CRITICAL'),
('MIXED_CONTENT', 'SECURITY', 'HIGH', 'Mixed Content', 'Page loads resources over insecure HTTP', 'Update all resource URLs to use HTTPS', TRUE, 'LOW', 'HIGH'),
('MISSING_SECURITY_HEADERS', 'SECURITY', 'MEDIUM', 'Missing Security Headers', 'Important security headers are not set', 'Add security headers like CSP, X-Frame-Options', FALSE, 'MEDIUM', 'MEDIUM'),
('INSECURE_FORM', 'SECURITY', 'HIGH', 'Insecure Form', 'Form submits data over insecure HTTP', 'Update form action to use HTTPS', FALSE, 'LOW', 'HIGH');

COMMENT ON TABLE seo_issue_types IS 'Reference table of SEO issue types and their metadata';

-- ============================================
-- Integration OAuth States (for OAuth flow)
-- ============================================
CREATE TABLE integration_oauth_states (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,

    -- OAuth State
    state_token VARCHAR(255) UNIQUE NOT NULL,
    provider VARCHAR(50) NOT NULL, -- GSC, GA4
    redirect_uri TEXT,

    -- Expiry
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    used BOOLEAN DEFAULT FALSE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_oauth_states_token ON integration_oauth_states(state_token);
CREATE INDEX idx_oauth_states_expires ON integration_oauth_states(expires_at);

COMMENT ON TABLE integration_oauth_states IS 'Temporary OAuth state tokens for Google integration flows';
