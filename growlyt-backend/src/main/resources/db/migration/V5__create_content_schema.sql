-- V5: Content Intelligence Engine Schema
-- MOD-05: Keywords, Articles, Content Calendar, and Refresh Tasks

-- Drop types if they exist (for idempotency in development)
DROP TYPE IF EXISTS search_intent CASCADE;
DROP TYPE IF EXISTS keyword_priority CASCADE;
DROP TYPE IF EXISTS content_status CASCADE;
DROP TYPE IF EXISTS content_type CASCADE;

-- Keyword intent enum
CREATE TYPE search_intent AS ENUM ('INFORMATIONAL', 'COMMERCIAL', 'TRANSACTIONAL', 'NAVIGATIONAL');
CREATE TYPE keyword_priority AS ENUM ('QUICK_WIN', 'AUTHORITY_BUILDER', 'LONG_TERM', 'MONITOR');
CREATE TYPE content_status AS ENUM ('IDEA', 'BRIEF', 'DRAFT', 'REVIEW', 'SCHEDULED', 'PUBLISHED', 'ARCHIVED');
CREATE TYPE content_type AS ENUM ('BLOG_POST', 'LANDING_PAGE', 'GUIDE', 'LISTICLE', 'COMPARISON', 'HOW_TO', 'NEWS', 'CASE_STUDY', 'FAQ');

-- Keyword clusters (topic clusters)
CREATE TABLE keyword_clusters (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Cluster Info
    name VARCHAR(255) NOT NULL,
    slug VARCHAR(255) NOT NULL,
    description TEXT,

    -- Pillar Content
    pillar_keyword_id UUID,
    pillar_article_id UUID,

    -- Metrics
    total_search_volume INTEGER DEFAULT 0,
    average_difficulty DECIMAL(5,2),
    keyword_count INTEGER DEFAULT 0,

    -- Status
    status VARCHAR(50) DEFAULT 'ACTIVE',

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(organization_id, slug)
);

CREATE INDEX idx_keyword_clusters_org ON keyword_clusters(organization_id);

CREATE TRIGGER update_keyword_clusters_updated_at
    BEFORE UPDATE ON keyword_clusters
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Keywords table
CREATE TABLE keywords (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Keyword Data
    keyword VARCHAR(500) NOT NULL,
    search_volume INTEGER,
    keyword_difficulty INTEGER,
    cpc DECIMAL(10,2),
    search_intent search_intent,
    trend VARCHAR(50),

    -- SERP Features
    serp_features TEXT[],
    serp_position INTEGER,

    -- Classification
    priority keyword_priority,
    cluster_id UUID REFERENCES keyword_clusters(id) ON DELETE SET NULL,
    is_primary BOOLEAN DEFAULT FALSE,

    -- Tracking
    is_tracked BOOLEAN DEFAULT FALSE,
    last_serp_check TIMESTAMP WITH TIME ZONE,
    position_history JSONB DEFAULT '[]',

    -- Content Association
    target_page_id UUID REFERENCES website_pages(id) ON DELETE SET NULL,
    target_article_id UUID,

    -- Metadata
    source VARCHAR(100),
    discovered_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(organization_id, keyword)
);

CREATE INDEX idx_keywords_org ON keywords(organization_id);
CREATE INDEX idx_keywords_cluster ON keywords(cluster_id);
CREATE INDEX idx_keywords_priority ON keywords(priority);
CREATE INDEX idx_keywords_tracked ON keywords(is_tracked);
CREATE INDEX idx_keywords_intent ON keywords(search_intent);

CREATE TRIGGER update_keywords_updated_at
    BEFORE UPDATE ON keywords
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Content briefs table
CREATE TABLE content_briefs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Brief Info
    title VARCHAR(500) NOT NULL,
    target_keyword_id UUID REFERENCES keywords(id) ON DELETE SET NULL,
    secondary_keywords UUID[],

    -- Content Specifications
    content_type content_type NOT NULL,
    target_word_count INTEGER DEFAULT 1500,
    target_audience VARCHAR(255),

    -- Outline
    outline JSONB DEFAULT '{}',
    key_points TEXT[],
    questions_to_answer TEXT[],

    -- SEO Guidelines
    title_suggestions TEXT[],
    meta_description_suggestion TEXT,
    internal_links_suggested JSONB DEFAULT '[]',
    external_sources JSONB DEFAULT '[]',

    -- Competitor Analysis
    competitor_content JSONB DEFAULT '[]',
    content_gaps TEXT[],

    -- AI Insights
    ai_recommendations JSONB DEFAULT '{}',

    -- Status
    status VARCHAR(50) DEFAULT 'DRAFT',

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_content_briefs_org ON content_briefs(organization_id);
CREATE INDEX idx_content_briefs_keyword ON content_briefs(target_keyword_id);

CREATE TRIGGER update_content_briefs_updated_at
    BEFORE UPDATE ON content_briefs
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Articles table
CREATE TABLE articles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID REFERENCES websites(id) ON DELETE SET NULL,
    page_id UUID REFERENCES website_pages(id) ON DELETE SET NULL,

    -- Article Info
    title VARCHAR(500) NOT NULL,
    slug VARCHAR(500) NOT NULL,
    excerpt TEXT,
    content TEXT,
    content_json JSONB,

    -- Content Metadata
    content_type content_type NOT NULL,
    word_count INTEGER DEFAULT 0,
    reading_time_minutes INTEGER DEFAULT 0,

    -- SEO
    meta_title VARCHAR(255),
    meta_description TEXT,
    target_keyword_id UUID REFERENCES keywords(id) ON DELETE SET NULL,
    secondary_keywords UUID[],
    focus_keyphrase VARCHAR(255),

    -- Media
    featured_image_id UUID REFERENCES media_assets(id) ON DELETE SET NULL,
    featured_image_alt TEXT,
    images JSONB DEFAULT '[]',

    -- Author & Attribution
    author_id UUID REFERENCES users(id) ON DELETE SET NULL,
    author_name VARCHAR(255),
    author_bio TEXT,

    -- Organization
    category VARCHAR(255),
    tags TEXT[],
    cluster_id UUID REFERENCES keyword_clusters(id) ON DELETE SET NULL,

    -- AI Generation
    brief_id UUID REFERENCES content_briefs(id) ON DELETE SET NULL,
    ai_generated BOOLEAN DEFAULT FALSE,
    ai_model VARCHAR(100),
    generation_prompt_hash VARCHAR(255),

    -- SEO Scores
    seo_score INTEGER,
    readability_score INTEGER,
    content_score INTEGER,
    seo_analysis JSONB DEFAULT '{}',

    -- Publishing
    status content_status DEFAULT 'DRAFT',
    scheduled_at TIMESTAMP WITH TIME ZONE,
    published_at TIMESTAMP WITH TIME ZONE,
    last_modified_at TIMESTAMP WITH TIME ZONE,

    -- Version Control
    version INTEGER DEFAULT 1,
    published_version INTEGER,

    -- Performance (updated by analytics)
    total_views INTEGER DEFAULT 0,
    unique_views INTEGER DEFAULT 0,
    avg_time_on_page INTEGER,
    bounce_rate DECIMAL(5,2),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(website_id, slug)
);

CREATE INDEX idx_articles_org ON articles(organization_id);
CREATE INDEX idx_articles_website ON articles(website_id);
CREATE INDEX idx_articles_status ON articles(status);
CREATE INDEX idx_articles_keyword ON articles(target_keyword_id);
CREATE INDEX idx_articles_cluster ON articles(cluster_id);
CREATE INDEX idx_articles_published ON articles(published_at);

CREATE TRIGGER update_articles_updated_at
    BEFORE UPDATE ON articles
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Article versions
CREATE TABLE article_versions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    article_id UUID NOT NULL REFERENCES articles(id) ON DELETE CASCADE,

    version INTEGER NOT NULL,
    title VARCHAR(500),
    content TEXT,
    content_json JSONB,

    -- Change tracking
    change_summary TEXT,
    changed_by UUID REFERENCES users(id) ON DELETE SET NULL,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(article_id, version)
);

CREATE INDEX idx_article_versions_article ON article_versions(article_id);

-- Content calendar table
CREATE TABLE content_calendar (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Calendar Entry
    article_id UUID REFERENCES articles(id) ON DELETE CASCADE,
    brief_id UUID REFERENCES content_briefs(id) ON DELETE CASCADE,

    -- Scheduling
    scheduled_date DATE NOT NULL,
    scheduled_time TIME,
    timezone VARCHAR(100) DEFAULT 'UTC',

    -- Status
    status VARCHAR(50) DEFAULT 'SCHEDULED',

    -- Automation
    auto_publish BOOLEAN DEFAULT FALSE,
    auto_generate BOOLEAN DEFAULT FALSE,

    -- Notes
    notes TEXT,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_content_calendar_org ON content_calendar(organization_id);
CREATE INDEX idx_content_calendar_date ON content_calendar(scheduled_date);
CREATE INDEX idx_content_calendar_article ON content_calendar(article_id);

CREATE TRIGGER update_content_calendar_updated_at
    BEFORE UPDATE ON content_calendar
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Content refresh tasks
CREATE TABLE content_refresh_tasks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    article_id UUID NOT NULL REFERENCES articles(id) ON DELETE CASCADE,

    -- Trigger Reason
    trigger_type VARCHAR(100) NOT NULL,
    trigger_details JSONB DEFAULT '{}',

    -- Priority
    priority INTEGER DEFAULT 50,
    impact_score INTEGER,

    -- Recommendations
    recommendations JSONB DEFAULT '[]',

    -- Status
    status VARCHAR(50) DEFAULT 'PENDING',
    assigned_to UUID REFERENCES users(id) ON DELETE SET NULL,

    -- Results
    before_metrics JSONB DEFAULT '{}',
    after_metrics JSONB DEFAULT '{}',

    completed_at TIMESTAMP WITH TIME ZONE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_refresh_tasks_org ON content_refresh_tasks(organization_id);
CREATE INDEX idx_refresh_tasks_article ON content_refresh_tasks(article_id);
CREATE INDEX idx_refresh_tasks_status ON content_refresh_tasks(status);
CREATE INDEX idx_refresh_tasks_priority ON content_refresh_tasks(priority DESC);

CREATE TRIGGER update_content_refresh_tasks_updated_at
    BEFORE UPDATE ON content_refresh_tasks
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Keyword research tasks (for async processing)
CREATE TABLE keyword_research_tasks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Task Config
    seed_keywords TEXT[],
    competitor_urls TEXT[],
    location VARCHAR(100) DEFAULT 'United States',
    language VARCHAR(10) DEFAULT 'en',
    include_questions BOOLEAN DEFAULT TRUE,
    include_related BOOLEAN DEFAULT TRUE,
    max_keywords INTEGER DEFAULT 500,

    -- Status
    status VARCHAR(50) DEFAULT 'PENDING',
    progress INTEGER DEFAULT 0,
    current_step VARCHAR(255),
    error_message TEXT,

    -- Results
    keywords_found INTEGER DEFAULT 0,
    clusters_created INTEGER DEFAULT 0,
    processing_time_ms INTEGER,

    started_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_keyword_research_tasks_org ON keyword_research_tasks(organization_id);
CREATE INDEX idx_keyword_research_tasks_status ON keyword_research_tasks(status);

CREATE TRIGGER update_keyword_research_tasks_updated_at
    BEFORE UPDATE ON keyword_research_tasks
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Content generation tasks (for async processing)
CREATE TABLE content_generation_tasks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Task Config
    brief_id UUID REFERENCES content_briefs(id) ON DELETE SET NULL,
    target_keyword_id UUID REFERENCES keywords(id) ON DELETE SET NULL,
    content_type content_type,
    target_word_count INTEGER DEFAULT 1500,
    tone VARCHAR(100) DEFAULT 'professional_friendly',
    options JSONB DEFAULT '{}',

    -- Status
    status VARCHAR(50) DEFAULT 'PENDING',
    progress INTEGER DEFAULT 0,
    current_step VARCHAR(255),
    error_message TEXT,

    -- Result
    article_id UUID REFERENCES articles(id) ON DELETE SET NULL,
    processing_time_ms INTEGER,

    started_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_content_generation_tasks_org ON content_generation_tasks(organization_id);
CREATE INDEX idx_content_generation_tasks_status ON content_generation_tasks(status);

CREATE TRIGGER update_content_generation_tasks_updated_at
    BEFORE UPDATE ON content_generation_tasks
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Add foreign key from keyword_clusters to keywords for pillar
ALTER TABLE keyword_clusters
    ADD CONSTRAINT fk_pillar_keyword
    FOREIGN KEY (pillar_keyword_id) REFERENCES keywords(id) ON DELETE SET NULL;

-- Add foreign key from keyword_clusters to articles for pillar article
ALTER TABLE keyword_clusters
    ADD CONSTRAINT fk_pillar_article
    FOREIGN KEY (pillar_article_id) REFERENCES articles(id) ON DELETE SET NULL;

-- Add foreign key from keywords to articles for target article
ALTER TABLE keywords
    ADD CONSTRAINT fk_target_article
    FOREIGN KEY (target_article_id) REFERENCES articles(id) ON DELETE SET NULL;
