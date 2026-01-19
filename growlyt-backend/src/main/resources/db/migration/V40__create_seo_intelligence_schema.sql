-- V40: Open-Source SEO Intelligence Schema
-- Comprehensive competitor SEO analysis using web crawling and public data sources
-- Author: Growlyt System
-- Date: 2025-01-19

-- ============================================
-- Custom Enum Types for SEO Intelligence Module
-- ============================================
DROP TYPE IF EXISTS crawl_job_status CASCADE;
DROP TYPE IF EXISTS search_intent CASCADE;
DROP TYPE IF EXISTS content_format CASCADE;
DROP TYPE IF EXISTS link_context CASCADE;
DROP TYPE IF EXISTS gap_category CASCADE;
DROP TYPE IF EXISTS roadmap_category CASCADE;
DROP TYPE IF EXISTS roadmap_status CASCADE;
DROP TYPE IF EXISTS gap_status CASCADE;

CREATE TYPE crawl_job_status AS ENUM ('PENDING', 'DISCOVERING', 'CRAWLING', 'ANALYZING', 'COMPLETED', 'FAILED', 'CANCELLED');
CREATE TYPE search_intent AS ENUM ('INFORMATIONAL', 'COMMERCIAL', 'TRANSACTIONAL', 'NAVIGATIONAL');
CREATE TYPE content_format AS ENUM ('HOW_TO', 'LISTICLE', 'COMPARISON', 'GUIDE', 'CASE_STUDY', 'TUTORIAL', 'NEWS', 'REVIEW', 'FAQ', 'OTHER');
CREATE TYPE link_context AS ENUM ('BODY', 'NAVIGATION', 'FOOTER', 'SIDEBAR', 'HEADER', 'AUTHOR');
CREATE TYPE gap_category AS ENUM ('TOPIC_CLUSTER', 'CONTENT_DEPTH', 'INTERNAL_LINKING', 'SCHEMA', 'TECHNICAL');
CREATE TYPE roadmap_category AS ENUM ('QUICK_WIN', 'MID_TERM', 'LONG_TERM');
CREATE TYPE roadmap_status AS ENUM ('DRAFT', 'ACTIVE', 'COMPLETED', 'ARCHIVED');
CREATE TYPE gap_status AS ENUM ('IDENTIFIED', 'PLANNED', 'IN_PROGRESS', 'COMPLETED', 'DISMISSED');

-- ============================================
-- Competitor Crawl Jobs Table
-- ============================================
CREATE TABLE competitor_crawl_jobs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    competitor_id UUID NOT NULL REFERENCES competitors(id) ON DELETE CASCADE,

    -- Job Status
    status crawl_job_status DEFAULT 'PENDING',

    -- Progress Tracking
    urls_discovered INTEGER DEFAULT 0,
    urls_crawled INTEGER DEFAULT 0,
    urls_failed INTEGER DEFAULT 0,
    content_items_created INTEGER DEFAULT 0,

    -- Robots.txt Information
    robots_info JSONB DEFAULT '{}',
    -- Structure: {
    --   "crawlDelay": 1,
    --   "sitemaps": ["https://example.com/sitemap.xml"],
    --   "disallowedPaths": ["/admin", "/private"],
    --   "userAgentRules": {}
    -- }

    -- Crawl Options
    options JSONB DEFAULT '{}',
    -- Structure: {
    --   "maxPages": 500,
    --   "followSitemaps": true,
    --   "crawlBlog": true,
    --   "respectRobotsTxt": true,
    --   "delayMs": 1000
    -- }

    -- Error Tracking
    errors JSONB DEFAULT '[]',
    -- Structure: [{"url": "...", "error": "...", "timestamp": "..."}]

    -- Timestamps
    started_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_crawl_jobs_competitor ON competitor_crawl_jobs(competitor_id);
CREATE INDEX idx_crawl_jobs_status ON competitor_crawl_jobs(status);
CREATE INDEX idx_crawl_jobs_created ON competitor_crawl_jobs(created_at DESC);
CREATE INDEX idx_crawl_jobs_active ON competitor_crawl_jobs(competitor_id, status) WHERE status IN ('PENDING', 'DISCOVERING', 'CRAWLING', 'ANALYZING');

COMMENT ON TABLE competitor_crawl_jobs IS 'Tracks competitor website crawl jobs for SEO analysis';
COMMENT ON COLUMN competitor_crawl_jobs.robots_info IS 'Parsed robots.txt information including sitemaps and crawl rules';
COMMENT ON COLUMN competitor_crawl_jobs.options IS 'Crawl configuration options';

-- ============================================
-- Extend Competitor Content Table
-- ============================================
ALTER TABLE competitor_content ADD COLUMN IF NOT EXISTS search_intent search_intent;
ALTER TABLE competitor_content ADD COLUMN IF NOT EXISTS content_format content_format DEFAULT 'OTHER';
ALTER TABLE competitor_content ADD COLUMN IF NOT EXISTS winning_patterns TEXT[] DEFAULT '{}';
ALTER TABLE competitor_content ADD COLUMN IF NOT EXISTS h1_heading VARCHAR(500);
ALTER TABLE competitor_content ADD COLUMN IF NOT EXISTS h2_headings TEXT[] DEFAULT '{}';
ALTER TABLE competitor_content ADD COLUMN IF NOT EXISTS canonical_url VARCHAR(2000);
ALTER TABLE competitor_content ADD COLUMN IF NOT EXISTS schema_types TEXT[] DEFAULT '{}';
ALTER TABLE competitor_content ADD COLUMN IF NOT EXISTS internal_link_count INTEGER DEFAULT 0;
ALTER TABLE competitor_content ADD COLUMN IF NOT EXISTS external_link_count INTEGER DEFAULT 0;
ALTER TABLE competitor_content ADD COLUMN IF NOT EXISTS clean_body_text TEXT;
ALTER TABLE competitor_content ADD COLUMN IF NOT EXISTS author VARCHAR(255);
ALTER TABLE competitor_content ADD COLUMN IF NOT EXISTS categories TEXT[] DEFAULT '{}';
ALTER TABLE competitor_content ADD COLUMN IF NOT EXISTS tags TEXT[] DEFAULT '{}';
ALTER TABLE competitor_content ADD COLUMN IF NOT EXISTS reading_time_minutes INTEGER;
ALTER TABLE competitor_content ADD COLUMN IF NOT EXISTS http_status INTEGER;
ALTER TABLE competitor_content ADD COLUMN IF NOT EXISTS is_indexable BOOLEAN DEFAULT TRUE;
ALTER TABLE competitor_content ADD COLUMN IF NOT EXISTS crawl_job_id UUID REFERENCES competitor_crawl_jobs(id) ON DELETE SET NULL;

CREATE INDEX idx_competitor_content_intent ON competitor_content(competitor_id, search_intent);
CREATE INDEX idx_competitor_content_format ON competitor_content(competitor_id, content_format);
CREATE INDEX idx_competitor_content_schema ON competitor_content USING GIN(schema_types);
CREATE INDEX idx_competitor_content_patterns ON competitor_content USING GIN(winning_patterns);
CREATE INDEX idx_competitor_content_crawl_job ON competitor_content(crawl_job_id);

COMMENT ON COLUMN competitor_content.search_intent IS 'Classified search intent: INFORMATIONAL, COMMERCIAL, TRANSACTIONAL, NAVIGATIONAL';
COMMENT ON COLUMN competitor_content.content_format IS 'Content format classification: HOW_TO, LISTICLE, COMPARISON, etc.';
COMMENT ON COLUMN competitor_content.winning_patterns IS 'Detected winning content patterns: "X vs Y", "Best [tools]", etc.';
COMMENT ON COLUMN competitor_content.schema_types IS 'JSON-LD schema.org types found: Article, FAQ, HowTo, Breadcrumb, etc.';

-- ============================================
-- Topic Clusters Table
-- ============================================
CREATE TABLE topic_clusters (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    competitor_id UUID NOT NULL REFERENCES competitors(id) ON DELETE CASCADE,

    -- Cluster Info
    cluster_index INTEGER NOT NULL,
    label VARCHAR(255),
    description TEXT,

    -- Keywords & Content
    top_keywords TEXT[] DEFAULT '{}',
    content_count INTEGER DEFAULT 0,
    content_ids UUID[] DEFAULT '{}',

    -- Metrics
    total_estimated_traffic INTEGER DEFAULT 0,
    avg_word_count INTEGER DEFAULT 0,
    avg_internal_links DECIMAL(5,2) DEFAULT 0,

    -- Pillar Analysis
    is_pillar_topic BOOLEAN DEFAULT FALSE,
    pillar_content_id UUID REFERENCES competitor_content(id) ON DELETE SET NULL,
    depth_score INTEGER DEFAULT 0, -- 0-100 how comprehensive the coverage is

    -- TF-IDF Data (for re-clustering)
    centroid_vector JSONB, -- Stored TF-IDF centroid for this cluster

    -- Timestamps
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_topic_clusters_competitor ON topic_clusters(competitor_id);
CREATE INDEX idx_topic_clusters_pillar ON topic_clusters(competitor_id, is_pillar_topic) WHERE is_pillar_topic = TRUE;
CREATE INDEX idx_topic_clusters_depth ON topic_clusters(competitor_id, depth_score DESC);
CREATE INDEX idx_topic_clusters_traffic ON topic_clusters(competitor_id, total_estimated_traffic DESC);

CREATE TRIGGER update_topic_clusters_updated_at
    BEFORE UPDATE ON topic_clusters
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE topic_clusters IS 'Topic clusters identified through TF-IDF + K-Means clustering of competitor content';
COMMENT ON COLUMN topic_clusters.depth_score IS 'Comprehensive coverage score 0-100 based on content count, word count, internal linking';
COMMENT ON COLUMN topic_clusters.centroid_vector IS 'TF-IDF centroid vector for this cluster used in similarity calculations';

-- ============================================
-- Content Links Table (Internal Link Graph)
-- ============================================
CREATE TABLE content_links (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    competitor_id UUID NOT NULL REFERENCES competitors(id) ON DELETE CASCADE,

    -- Link Relationship
    source_content_id UUID NOT NULL REFERENCES competitor_content(id) ON DELETE CASCADE,
    target_content_id UUID REFERENCES competitor_content(id) ON DELETE SET NULL,
    target_url VARCHAR(2000) NOT NULL,

    -- Link Details
    anchor_text VARCHAR(500),
    link_context link_context DEFAULT 'BODY',
    is_internal BOOLEAN DEFAULT TRUE,
    is_nofollow BOOLEAN DEFAULT FALSE,

    -- Timestamps
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(source_content_id, target_url)
);

CREATE INDEX idx_content_links_competitor ON content_links(competitor_id);
CREATE INDEX idx_content_links_source ON content_links(source_content_id);
CREATE INDEX idx_content_links_target ON content_links(target_content_id);
CREATE INDEX idx_content_links_internal ON content_links(competitor_id, is_internal) WHERE is_internal = TRUE;
CREATE INDEX idx_content_links_context ON content_links(competitor_id, link_context);

COMMENT ON TABLE content_links IS 'Internal link graph for competitor content hub/spoke analysis';
COMMENT ON COLUMN content_links.link_context IS 'Where the link appears: BODY, NAVIGATION, FOOTER, SIDEBAR, HEADER';

-- ============================================
-- Link Authority Scores Table
-- ============================================
CREATE TABLE content_link_authority (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    competitor_id UUID NOT NULL REFERENCES competitors(id) ON DELETE CASCADE,
    content_id UUID NOT NULL REFERENCES competitor_content(id) ON DELETE CASCADE,

    -- Link Metrics
    in_link_count INTEGER DEFAULT 0,
    out_link_count INTEGER DEFAULT 0,
    internal_in_links INTEGER DEFAULT 0,
    internal_out_links INTEGER DEFAULT 0,
    external_out_links INTEGER DEFAULT 0,

    -- Authority Scores
    authority_score DECIMAL(10,6) DEFAULT 0, -- PageRank-like score
    hub_score DECIMAL(10,6) DEFAULT 0, -- HITS hub score
    is_hub_page BOOLEAN DEFAULT FALSE,
    is_orphan_page BOOLEAN DEFAULT FALSE, -- No internal in-links

    -- Timestamps
    calculated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(competitor_id, content_id)
);

CREATE INDEX idx_link_authority_competitor ON content_link_authority(competitor_id);
CREATE INDEX idx_link_authority_hub ON content_link_authority(competitor_id, is_hub_page) WHERE is_hub_page = TRUE;
CREATE INDEX idx_link_authority_orphan ON content_link_authority(competitor_id, is_orphan_page) WHERE is_orphan_page = TRUE;
CREATE INDEX idx_link_authority_score ON content_link_authority(competitor_id, authority_score DESC);

COMMENT ON TABLE content_link_authority IS 'Calculated link authority metrics for internal link analysis';
COMMENT ON COLUMN content_link_authority.authority_score IS 'PageRank-like authority score based on internal link graph';
COMMENT ON COLUMN content_link_authority.is_hub_page IS 'TRUE if page has high in-links and out-links (pillar page indicator)';

-- ============================================
-- Content Freshness Analysis Table
-- ============================================
CREATE TABLE content_freshness_analysis (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    competitor_id UUID NOT NULL REFERENCES competitors(id) ON DELETE CASCADE,

    -- Analysis Period
    analysis_date DATE NOT NULL,
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,

    -- Publishing Cadence
    total_content_count INTEGER DEFAULT 0,
    posts_this_period INTEGER DEFAULT 0,
    posts_per_week DECIMAL(5,2) DEFAULT 0,
    posts_per_month DECIMAL(5,2) DEFAULT 0,

    -- Velocity Trends
    velocity_trend VARCHAR(20) DEFAULT 'STABLE', -- INCREASING, STABLE, DECREASING
    velocity_change_percent DECIMAL(5,2) DEFAULT 0,

    -- Day Distribution
    publish_day_distribution JSONB DEFAULT '{}',
    -- Structure: {"Monday": 5, "Tuesday": 3, ...}
    preferred_publish_day VARCHAR(20),

    -- Consistency
    consistency_score INTEGER DEFAULT 0, -- 0-100
    longest_gap_days INTEGER DEFAULT 0,

    -- Cluster Refresh Rates
    cluster_refresh_rates JSONB DEFAULT '[]',
    -- Structure: [{"clusterId": "...", "label": "...", "refreshRate": 2.5}]

    -- Timestamps
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(competitor_id, analysis_date)
);

CREATE INDEX idx_freshness_competitor ON content_freshness_analysis(competitor_id);
CREATE INDEX idx_freshness_date ON content_freshness_analysis(competitor_id, analysis_date DESC);

COMMENT ON TABLE content_freshness_analysis IS 'Publishing cadence and content freshness analysis';
COMMENT ON COLUMN content_freshness_analysis.velocity_trend IS 'Publishing velocity trend: INCREASING, STABLE, DECREASING';
COMMENT ON COLUMN content_freshness_analysis.consistency_score IS 'How consistent the publishing schedule is (0-100)';

-- ============================================
-- Comparison Gaps Table
-- ============================================
CREATE TABLE comparison_gaps (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Gap Classification
    category gap_category NOT NULL,
    gap_type VARCHAR(100) NOT NULL,

    -- Gap Details
    title VARCHAR(500) NOT NULL,
    description TEXT,
    reasoning TEXT,

    -- Scoring
    opportunity_score INTEGER DEFAULT 0, -- 0-100
    effort_score INTEGER DEFAULT 0, -- 0-100
    priority_score INTEGER DEFAULT 0, -- calculated: opportunity / effort * 50

    -- Proxy Metrics (since no real SEO API data)
    proxy_metrics JSONB DEFAULT '{}',
    -- Structure varies by category:
    -- TOPIC_CLUSTER: {"competitorCount": 3, "avgWordCount": 2000, "avgInternalLinks": 5}
    -- CONTENT_DEPTH: {"ourWordCount": 500, "competitorAvgWordCount": 2000, "depthRatio": 0.25}
    -- INTERNAL_LINKING: {"orphanPageCount": 10, "avgInternalLinks": 2, "competitorAvg": 8}
    -- SCHEMA: {"missingSchemas": ["FAQ", "HowTo"], "competitorSchemaUsage": 0.7}
    -- TECHNICAL: {"issueType": "missing_meta", "affectedPages": 15}

    -- Related Competitors
    competitor_ids UUID[] DEFAULT '{}',

    -- Roadmap Categorization
    roadmap_category roadmap_category,

    -- Status Tracking
    status gap_status DEFAULT 'IDENTIFIED',
    recommendation_id UUID REFERENCES strategy_recommendations(id) ON DELETE SET NULL,

    -- Action Items
    action_items JSONB DEFAULT '[]',
    -- Structure: [{"step": 1, "action": "Create pillar page", "effort": "MEDIUM"}]

    -- Estimated Impact
    estimated_traffic_gain INTEGER DEFAULT 0,
    estimated_time_weeks INTEGER,

    -- Timestamps
    identified_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    status_changed_at TIMESTAMP WITH TIME ZONE,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_comparison_gaps_org ON comparison_gaps(organization_id);
CREATE INDEX idx_comparison_gaps_category ON comparison_gaps(organization_id, category);
CREATE INDEX idx_comparison_gaps_priority ON comparison_gaps(organization_id, priority_score DESC);
CREATE INDEX idx_comparison_gaps_roadmap ON comparison_gaps(organization_id, roadmap_category);
CREATE INDEX idx_comparison_gaps_status ON comparison_gaps(organization_id, status);

CREATE TRIGGER update_comparison_gaps_updated_at
    BEFORE UPDATE ON comparison_gaps
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE comparison_gaps IS 'Identified SEO gaps from competitor comparison analysis';
COMMENT ON COLUMN comparison_gaps.proxy_metrics IS 'Metrics used to calculate opportunity score without paid API data';
COMMENT ON COLUMN comparison_gaps.priority_score IS 'Calculated priority: (opportunity / max(effort, 10)) * 50';

-- ============================================
-- SEO Roadmaps Table
-- ============================================
CREATE TABLE seo_roadmaps (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Roadmap Info
    title VARCHAR(255) NOT NULL,
    executive_summary TEXT,

    -- Roadmap Items (structured by category)
    quick_wins JSONB DEFAULT '[]',
    -- Structure: [{"gapId": "...", "title": "...", "priority": 95, "effortDays": 2}]

    mid_term_items JSONB DEFAULT '[]',
    -- Structure: [{"gapId": "...", "title": "...", "priority": 70, "effortWeeks": 2}]

    long_term_items JSONB DEFAULT '[]',
    -- Structure: [{"gapId": "...", "title": "...", "priority": 50, "effortWeeks": 8}]

    -- Summary Metrics
    total_gaps_identified INTEGER DEFAULT 0,
    total_estimated_traffic_gain INTEGER DEFAULT 0,
    quick_wins_count INTEGER DEFAULT 0,
    mid_term_count INTEGER DEFAULT 0,
    long_term_count INTEGER DEFAULT 0,

    -- Completion Tracking
    completed_items INTEGER DEFAULT 0,
    completion_percentage DECIMAL(5,2) DEFAULT 0,

    -- Status
    status roadmap_status DEFAULT 'DRAFT',

    -- Timestamps
    generated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    approved_by UUID REFERENCES users(id) ON DELETE SET NULL,
    approved_at TIMESTAMP WITH TIME ZONE,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_seo_roadmaps_org ON seo_roadmaps(organization_id);
CREATE INDEX idx_seo_roadmaps_status ON seo_roadmaps(organization_id, status);
CREATE INDEX idx_seo_roadmaps_generated ON seo_roadmaps(organization_id, generated_at DESC);

CREATE TRIGGER update_seo_roadmaps_updated_at
    BEFORE UPDATE ON seo_roadmaps
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE seo_roadmaps IS 'Prioritized SEO action roadmaps generated from gap analysis';
COMMENT ON COLUMN seo_roadmaps.quick_wins IS 'High priority, low effort items (priority >= 70, effort <= 40)';
COMMENT ON COLUMN seo_roadmaps.mid_term_items IS 'Medium effort items (effort 40-70)';
COMMENT ON COLUMN seo_roadmaps.long_term_items IS 'High effort strategic items (effort >= 70)';

-- ============================================
-- Crawl URL Queue Table (for Redis backup)
-- ============================================
CREATE TABLE crawl_url_queue (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    crawl_job_id UUID NOT NULL REFERENCES competitor_crawl_jobs(id) ON DELETE CASCADE,

    -- URL Info
    url VARCHAR(2000) NOT NULL,
    priority INTEGER DEFAULT 0, -- Higher = process first

    -- Discovery Info
    discovered_from VARCHAR(50) DEFAULT 'SITEMAP', -- SITEMAP, ROBOTS, CRAWL, MANUAL
    source_url VARCHAR(2000),

    -- Processing Status
    status VARCHAR(20) DEFAULT 'PENDING', -- PENDING, PROCESSING, COMPLETED, FAILED, SKIPPED
    attempts INTEGER DEFAULT 0,
    last_error TEXT,

    -- Timestamps
    queued_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    processed_at TIMESTAMP WITH TIME ZONE,

    UNIQUE(crawl_job_id, url)
);

CREATE INDEX idx_crawl_queue_job ON crawl_url_queue(crawl_job_id);
CREATE INDEX idx_crawl_queue_pending ON crawl_url_queue(crawl_job_id, status, priority DESC) WHERE status = 'PENDING';

COMMENT ON TABLE crawl_url_queue IS 'Backup URL queue for crawl jobs (primary queue in Redis)';

-- ============================================
-- Helper Functions
-- ============================================

-- Function to calculate gap priority score
CREATE OR REPLACE FUNCTION calculate_gap_priority_score(
    p_opportunity_score INTEGER,
    p_effort_score INTEGER
) RETURNS INTEGER AS $$
BEGIN
    RETURN ROUND((COALESCE(p_opportunity_score, 0)::DECIMAL / GREATEST(COALESCE(p_effort_score, 10), 10)) * 50)::INTEGER;
END;
$$ LANGUAGE plpgsql IMMUTABLE;

COMMENT ON FUNCTION calculate_gap_priority_score IS 'Calculates gap priority score: (opportunity / max(effort, 10)) * 50';

-- Function to categorize roadmap items
CREATE OR REPLACE FUNCTION categorize_roadmap_item(
    p_priority_score INTEGER,
    p_effort_score INTEGER
) RETURNS roadmap_category AS $$
BEGIN
    IF p_priority_score >= 70 AND p_effort_score <= 40 THEN
        RETURN 'QUICK_WIN';
    ELSIF p_effort_score >= 70 THEN
        RETURN 'LONG_TERM';
    ELSE
        RETURN 'MID_TERM';
    END IF;
END;
$$ LANGUAGE plpgsql IMMUTABLE;

COMMENT ON FUNCTION categorize_roadmap_item IS 'Categorizes roadmap items based on priority and effort scores';

-- ============================================
-- Seed Data: Example Gap Types
-- ============================================
COMMENT ON SCHEMA public IS 'SEO Intelligence gap types:
TOPIC_CLUSTER gaps:
- missing_topic_cluster: Competitor covers a topic cluster we dont have
- thin_topic_cluster: Our coverage is significantly less comprehensive
- missing_pillar_page: Competitor has pillar content we lack

CONTENT_DEPTH gaps:
- shallow_content: Our content word count is significantly lower
- missing_sections: Competitor content has sections we lack
- missing_media: Competitor content has images/videos we lack

INTERNAL_LINKING gaps:
- orphan_pages: Pages with no internal links pointing to them
- weak_hub_pages: Potential pillar pages with insufficient internal links
- missing_contextual_links: Body content lacking relevant internal links

SCHEMA gaps:
- missing_faq_schema: Competitor uses FAQ schema we dont
- missing_howto_schema: Competitor uses HowTo schema we dont
- missing_breadcrumb: Missing breadcrumb structured data

TECHNICAL gaps:
- missing_meta_descriptions: Pages without meta descriptions
- duplicate_titles: Multiple pages with same title
- slow_pages: Pages with poor Core Web Vitals (via CrUX)';
