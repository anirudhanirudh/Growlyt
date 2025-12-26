# 04 - Content Engine: AI-Powered Content Intelligence

This document contains exhaustive implementation stories for MOD-05 (Content Intelligence Engine). This module powers Growlyt's content strategy, AI content creation, optimization, and lifecycle management.

---

## MOD-05: Content Intelligence Engine

**Purpose**: AI-powered content strategy, creation, optimization, and lifecycle management to drive organic traffic and establish topical authority.

**Outcomes**:
- Keyword research with strategic prioritization
- AI-generated content optimized for SEO
- Content calendar with automated scheduling
- Content refresh engine to maintain rankings
- Topic cluster architecture for authority building

**Screens**: Keyword Research Dashboard, Content Strategy Planner, Content Creation Studio, Content Calendar, Content Library, Article Editor, SEO Optimization Panel, Content Refresh Queue
**APIs**: Keyword Research, Content Generation, Calendar Management, Publishing, Optimization
**Entities**: Keyword, KeywordCluster, ContentBrief, Article, ArticleVersion, ContentCalendar, PublishSchedule, RefreshTask
**Dependencies**: MOD-01, MOD-02, MOD-03, MOD-04
**Non-Functional Notes**: Content generation should complete in < 90 seconds for 2000-word articles, keyword research in < 30 seconds

---

### BE-090: Content Database Schema

**Goal**: Create database schema for keywords, content, and publishing.

**Migration V5__create_content_schema.sql**:
```sql
-- Keyword intent enum
CREATE TYPE search_intent AS ENUM ('INFORMATIONAL', 'COMMERCIAL', 'TRANSACTIONAL', 'NAVIGATIONAL');
CREATE TYPE keyword_priority AS ENUM ('QUICK_WIN', 'AUTHORITY_BUILDER', 'LONG_TERM', 'MONITOR');
CREATE TYPE content_status AS ENUM ('IDEA', 'BRIEF', 'DRAFT', 'REVIEW', 'SCHEDULED', 'PUBLISHED', 'ARCHIVED');
CREATE TYPE content_type AS ENUM ('BLOG_POST', 'LANDING_PAGE', 'GUIDE', 'LISTICLE', 'COMPARISON', 'HOW_TO', 'NEWS', 'CASE_STUDY', 'FAQ');

-- Keywords table
CREATE TABLE keywords (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Keyword Data
    keyword VARCHAR(500) NOT NULL,
    search_volume INTEGER,
    keyword_difficulty INTEGER, -- 0-100
    cpc DECIMAL(10,2), -- Cost per click
    search_intent search_intent,
    trend VARCHAR(50), -- UP, DOWN, STABLE

    -- SERP Features
    serp_features TEXT[], -- featured_snippet, people_also_ask, local_pack, etc.
    serp_position INTEGER, -- Current ranking position if tracking

    -- Classification
    priority keyword_priority,
    cluster_id UUID, -- Links to keyword_clusters
    is_primary BOOLEAN DEFAULT FALSE, -- Primary keyword for cluster

    -- Tracking
    is_tracked BOOLEAN DEFAULT FALSE,
    last_serp_check TIMESTAMP WITH TIME ZONE,
    position_history JSONB DEFAULT '[]', -- Array of {date, position}

    -- Content Association
    target_page_id UUID REFERENCES website_pages(id),
    target_article_id UUID, -- Will reference articles table

    -- Metadata
    source VARCHAR(100), -- SEED, EXPANSION, COMPETITOR, MANUAL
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

-- Keyword clusters (topic clusters)
CREATE TABLE keyword_clusters (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Cluster Info
    name VARCHAR(255) NOT NULL,
    slug VARCHAR(255) NOT NULL,
    description TEXT,

    -- Pillar Content
    pillar_keyword_id UUID, -- Primary keyword for pillar
    pillar_article_id UUID, -- Pillar content piece

    -- Metrics
    total_search_volume INTEGER DEFAULT 0,
    average_difficulty DECIMAL(5,2),
    keyword_count INTEGER DEFAULT 0,

    -- Status
    status VARCHAR(50) DEFAULT 'ACTIVE', -- ACTIVE, COMPLETED, ARCHIVED

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(organization_id, slug)
);

CREATE INDEX idx_keyword_clusters_org ON keyword_clusters(organization_id);

-- Content briefs table
CREATE TABLE content_briefs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Brief Info
    title VARCHAR(500) NOT NULL,
    target_keyword_id UUID REFERENCES keywords(id),
    secondary_keywords UUID[],

    -- Content Specifications
    content_type content_type NOT NULL,
    target_word_count INTEGER DEFAULT 1500,
    target_audience VARCHAR(255), -- Persona name/ID

    -- Outline
    outline JSONB DEFAULT '{}', -- Structured outline with sections
    key_points TEXT[],
    questions_to_answer TEXT[],

    -- SEO Guidelines
    title_suggestions TEXT[],
    meta_description_suggestion TEXT,
    internal_links_suggested JSONB DEFAULT '[]',
    external_sources JSONB DEFAULT '[]',

    -- Competitor Analysis
    competitor_content JSONB DEFAULT '[]', -- Array of {url, title, word_count, strengths, gaps}
    content_gaps TEXT[],

    -- AI Insights
    ai_recommendations JSONB DEFAULT '{}',

    -- Status
    status VARCHAR(50) DEFAULT 'DRAFT', -- DRAFT, APPROVED, IN_PROGRESS, COMPLETED

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_content_briefs_org ON content_briefs(organization_id);
CREATE INDEX idx_content_briefs_keyword ON content_briefs(target_keyword_id);

-- Articles table
CREATE TABLE articles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID REFERENCES websites(id),
    page_id UUID REFERENCES website_pages(id),

    -- Article Info
    title VARCHAR(500) NOT NULL,
    slug VARCHAR(500) NOT NULL,
    excerpt TEXT,
    content TEXT, -- Main content (Markdown or HTML)
    content_json JSONB, -- Structured content for editor

    -- Content Metadata
    content_type content_type NOT NULL,
    word_count INTEGER DEFAULT 0,
    reading_time_minutes INTEGER DEFAULT 0,

    -- SEO
    meta_title VARCHAR(255),
    meta_description TEXT,
    target_keyword_id UUID REFERENCES keywords(id),
    secondary_keywords UUID[],
    focus_keyphrase VARCHAR(255),

    -- Media
    featured_image_id UUID REFERENCES media_assets(id),
    featured_image_alt TEXT,
    images JSONB DEFAULT '[]',

    -- Author & Attribution
    author_id UUID REFERENCES users(id),
    author_name VARCHAR(255),
    author_bio TEXT,

    -- Organization
    category VARCHAR(255),
    tags TEXT[],
    cluster_id UUID REFERENCES keyword_clusters(id),

    -- AI Generation
    brief_id UUID REFERENCES content_briefs(id),
    ai_generated BOOLEAN DEFAULT FALSE,
    ai_model VARCHAR(100),
    generation_prompt_hash VARCHAR(255),

    -- SEO Scores
    seo_score INTEGER, -- 0-100
    readability_score INTEGER, -- 0-100
    content_score INTEGER, -- 0-100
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
    avg_time_on_page INTEGER, -- seconds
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
    changed_by UUID REFERENCES users(id),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(article_id, version)
);

CREATE INDEX idx_article_versions_article ON article_versions(article_id);

-- Content calendar table
CREATE TABLE content_calendar (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Calendar Entry
    article_id UUID REFERENCES articles(id),
    brief_id UUID REFERENCES content_briefs(id),

    -- Scheduling
    scheduled_date DATE NOT NULL,
    scheduled_time TIME,
    timezone VARCHAR(100) DEFAULT 'UTC',

    -- Status
    status VARCHAR(50) DEFAULT 'SCHEDULED', -- SCHEDULED, DRAFT_DUE, REVIEW_DUE, PUBLISHED, MISSED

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

-- Content refresh tasks
CREATE TABLE content_refresh_tasks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    article_id UUID NOT NULL REFERENCES articles(id) ON DELETE CASCADE,

    -- Trigger Reason
    trigger_type VARCHAR(100) NOT NULL, -- RANKING_DROP, TRAFFIC_DECLINE, OUTDATED, COMPETITOR_UPDATE, MANUAL
    trigger_details JSONB DEFAULT '{}',

    -- Priority
    priority INTEGER DEFAULT 50, -- 1-100, higher = more urgent
    impact_score INTEGER, -- Estimated impact of refresh

    -- Recommendations
    recommendations JSONB DEFAULT '[]', -- Array of {type, description, effort}

    -- Status
    status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, IN_PROGRESS, COMPLETED, SKIPPED
    assigned_to UUID REFERENCES users(id),

    -- Results
    before_metrics JSONB DEFAULT '{}', -- {position, traffic, score}
    after_metrics JSONB DEFAULT '{}',

    completed_at TIMESTAMP WITH TIME ZONE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_refresh_tasks_org ON content_refresh_tasks(organization_id);
CREATE INDEX idx_refresh_tasks_article ON content_refresh_tasks(article_id);
CREATE INDEX idx_refresh_tasks_status ON content_refresh_tasks(status);
CREATE INDEX idx_refresh_tasks_priority ON content_refresh_tasks(priority DESC);
```

**Acceptance Criteria**:
- [ ] All tables created with correct constraints
- [ ] Keyword tracking with history support
- [ ] Topic cluster architecture supported
- [ ] Content versioning enabled
- [ ] Calendar scheduling functional
- [ ] Refresh task queue supported

---

### BE-091: Keyword Research API

**Goal**: Implement keyword research and discovery.

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| /api/v1/keywords/research | POST | Required | Start keyword research |
| /api/v1/keywords/research/{taskId} | GET | Required | Get research results |
| /api/v1/keywords | GET | Required | List keywords |
| /api/v1/keywords/{id} | GET | Required | Get keyword details |
| /api/v1/keywords/{id} | PUT | Required | Update keyword |
| /api/v1/keywords/{id}/track | POST | Required | Start tracking keyword |
| /api/v1/keywords/suggestions | GET | Required | Get AI suggestions |
| /api/v1/keywords/import | POST | Required | Import keywords |

**Research Request**:
```json
{
  "seedKeywords": ["startup accounting", "bookkeeper for startups"],
  "competitorUrls": ["https://competitor1.com", "https://competitor2.com"],
  "location": "United States",
  "language": "en",
  "includeQuestions": true,
  "includeRelated": true,
  "maxKeywords": 500
}
```

**Research Response (202 Accepted)**:
```json
{
  "taskId": "research_abc123",
  "status": "IN_PROGRESS",
  "estimatedTimeSeconds": 30,
  "message": "Researching keywords..."
}
```

**Get Research Results (200 OK)**:
```json
{
  "taskId": "research_abc123",
  "status": "COMPLETED",
  "keywords": [
    {
      "keyword": "startup bookkeeper austin",
      "searchVolume": 210,
      "keywordDifficulty": 18,
      "cpc": 12.50,
      "searchIntent": "COMMERCIAL",
      "trend": "UP",
      "serpFeatures": ["local_pack", "people_also_ask"],
      "priority": "QUICK_WIN",
      "source": "EXPANSION"
    },
    {
      "keyword": "how to do startup bookkeeping",
      "searchVolume": 2400,
      "keywordDifficulty": 31,
      "cpc": 8.20,
      "searchIntent": "INFORMATIONAL",
      "trend": "STABLE",
      "serpFeatures": ["featured_snippet", "video"],
      "priority": "AUTHORITY_BUILDER",
      "source": "EXPANSION"
    }
  ],
  "clusters": [
    {
      "name": "Startup Bookkeeping",
      "keywords": ["startup bookkeeper", "startup bookkeeping services", ...],
      "totalVolume": 5400,
      "avgDifficulty": 28
    }
  ],
  "quickWins": [
    {
      "keyword": "startup bookkeeper austin",
      "reason": "Low difficulty (18), high intent, local relevance"
    }
  ],
  "contentGaps": [
    {
      "topic": "E-commerce sales tax",
      "keywords": ["ecommerce sales tax", "online sales tax nexus"],
      "reason": "Competitors ranking, you are not"
    }
  ],
  "totalKeywordsFound": 487,
  "processingTimeMs": 28500
}
```

**List Keywords Response (200 OK)**:
```json
{
  "items": [
    {
      "id": "kw_abc123",
      "keyword": "startup bookkeeper austin",
      "searchVolume": 210,
      "keywordDifficulty": 18,
      "cpc": 12.50,
      "searchIntent": "COMMERCIAL",
      "trend": "UP",
      "serpFeatures": ["local_pack"],
      "priority": "QUICK_WIN",
      "isTracked": true,
      "currentPosition": 8,
      "positionChange": 3,
      "cluster": {
        "id": "cluster_123",
        "name": "Startup Bookkeeping"
      },
      "targetArticle": {
        "id": "article_456",
        "title": "Best Startup Bookkeepers in Austin"
      },
      "updatedAt": "2024-12-20T10:00:00Z"
    }
  ],
  "pagination": {
    "page": 1,
    "size": 50,
    "total": 487,
    "totalPages": 10
  },
  "filters": {
    "priorities": ["QUICK_WIN", "AUTHORITY_BUILDER", "LONG_TERM", "MONITOR"],
    "intents": ["INFORMATIONAL", "COMMERCIAL", "TRANSACTIONAL", "NAVIGATIONAL"],
    "clusters": [...]
  }
}
```

**Keyword Research Sources**:
1. Seed keyword expansion (Google autocomplete, related searches)
2. Competitor analysis (keywords they rank for)
3. Search console data (existing rankings)
4. Industry databases
5. AI-generated variations

**Acceptance Criteria**:
- [ ] Seed keywords expanded to 500+ variations
- [ ] Search volume and difficulty fetched
- [ ] Intent classification accurate
- [ ] Clusters auto-generated
- [ ] Quick wins identified
- [ ] Content gaps from competitors
- [ ] Import from CSV/other tools

---

### BE-092: Keyword Cluster API

**Goal**: Implement topic cluster management.

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| /api/v1/keywords/clusters | GET | Required | List clusters |
| /api/v1/keywords/clusters | POST | Required | Create cluster |
| /api/v1/keywords/clusters/{id} | GET | Required | Get cluster |
| /api/v1/keywords/clusters/{id} | PUT | Required | Update cluster |
| /api/v1/keywords/clusters/{id} | DELETE | Required | Delete cluster |
| /api/v1/keywords/clusters/{id}/keywords | GET | Required | Get cluster keywords |
| /api/v1/keywords/clusters/{id}/keywords | POST | Required | Add keyword to cluster |
| /api/v1/keywords/clusters/generate | POST | Required | AI generate clusters |

**Create Cluster Request**:
```json
{
  "name": "Startup Tax Planning",
  "description": "Content cluster around tax planning for startups",
  "pillarKeywordId": "kw_abc123",
  "keywordIds": ["kw_def456", "kw_ghi789"]
}
```

**Get Cluster Response (200 OK)**:
```json
{
  "id": "cluster_abc123",
  "name": "Startup Tax Planning",
  "slug": "startup-tax-planning",
  "description": "Content cluster around tax planning for startups",
  "pillarKeyword": {
    "id": "kw_abc123",
    "keyword": "startup tax planning",
    "searchVolume": 1900,
    "keywordDifficulty": 42
  },
  "pillarArticle": {
    "id": "article_123",
    "title": "The Complete Guide to Startup Tax Planning",
    "status": "PUBLISHED",
    "url": "/blog/startup-tax-planning-guide"
  },
  "keywords": [
    {
      "id": "kw_def456",
      "keyword": "startup tax deductions",
      "searchVolume": 2400,
      "hasContent": true
    },
    {
      "id": "kw_ghi789",
      "keyword": "r&d tax credit startups",
      "searchVolume": 1200,
      "hasContent": false
    }
  ],
  "metrics": {
    "totalSearchVolume": 8500,
    "averageDifficulty": 38,
    "keywordCount": 15,
    "contentCoverage": 0.60,
    "articlesPublished": 9,
    "articlesInProgress": 2
  },
  "status": "ACTIVE",
  "createdAt": "2024-12-01T10:00:00Z"
}
```

**AI Generate Clusters Request**:
```json
{
  "fromKeywordIds": ["kw_abc123", "kw_def456", ...],
  "maxClusters": 10,
  "minKeywordsPerCluster": 5
}
```

**Cluster Visualization Data**:
```json
{
  "clusters": [
    {
      "id": "cluster_1",
      "name": "Startup Accounting",
      "x": 100,
      "y": 100,
      "size": 15,
      "keywords": [...]
    }
  ],
  "connections": [
    {
      "from": "cluster_1",
      "to": "cluster_2",
      "strength": 0.7
    }
  ]
}
```

**Acceptance Criteria**:
- [ ] Clusters CRUD operations
- [ ] Pillar content designation
- [ ] Keywords grouped by cluster
- [ ] Coverage metrics calculated
- [ ] AI clustering from keywords
- [ ] Visualization data for UI

---

### BE-093: Content Brief API

**Goal**: Implement content brief generation and management.

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| /api/v1/content/briefs | GET | Required | List briefs |
| /api/v1/content/briefs | POST | Required | Create brief |
| /api/v1/content/briefs/{id} | GET | Required | Get brief |
| /api/v1/content/briefs/{id} | PUT | Required | Update brief |
| /api/v1/content/briefs/{id} | DELETE | Required | Delete brief |
| /api/v1/content/briefs/generate | POST | Required | AI generate brief |

**Generate Brief Request**:
```json
{
  "targetKeywordId": "kw_abc123",
  "contentType": "HOW_TO",
  "targetWordCount": 2000,
  "targetAudience": "Startup founders",
  "analyzeCompetitors": true,
  "competitorUrls": []
}
```

**Generate Brief Response (200 OK)**:
```json
{
  "id": "brief_abc123",
  "title": "How to Do Startup Bookkeeping: Complete Guide for Founders",
  "targetKeyword": {
    "id": "kw_abc123",
    "keyword": "how to do startup bookkeeping",
    "searchVolume": 2400
  },
  "secondaryKeywords": [
    { "id": "kw_def456", "keyword": "startup bookkeeping basics" },
    { "id": "kw_ghi789", "keyword": "bookkeeping for new business" }
  ],
  "contentType": "HOW_TO",
  "targetWordCount": 2000,
  "targetAudience": "Startup founders",
  "outline": {
    "sections": [
      {
        "heading": "Introduction",
        "type": "intro",
        "points": [
          "Why bookkeeping matters for startups",
          "Common mistakes to avoid"
        ],
        "targetWords": 200
      },
      {
        "heading": "What is Startup Bookkeeping?",
        "type": "definition",
        "points": [
          "Definition and scope",
          "Difference from accounting"
        ],
        "targetWords": 300
      },
      {
        "heading": "Step 1: Set Up Your Chart of Accounts",
        "type": "how_to_step",
        "points": [
          "Standard accounts for startups",
          "Customizing for your industry"
        ],
        "targetWords": 400
      }
    ]
  },
  "keyPoints": [
    "Separate business and personal finances from day one",
    "Choose between cash and accrual accounting",
    "Track expenses in real-time, not at tax time"
  ],
  "questionsToAnswer": [
    "How often should I do bookkeeping?",
    "Do I need a bookkeeper or can I do it myself?",
    "What software should I use?"
  ],
  "titleSuggestions": [
    "How to Do Startup Bookkeeping: Complete Guide for Founders",
    "Startup Bookkeeping 101: Everything You Need to Know",
    "The Founder's Guide to Startup Bookkeeping"
  ],
  "metaDescriptionSuggestion": "Learn how to do startup bookkeeping the right way. This complete guide covers everything from chart of accounts to choosing the right software.",
  "internalLinksSuggested": [
    {
      "text": "startup tax planning",
      "targetPage": "/blog/startup-tax-planning"
    }
  ],
  "externalSources": [
    {
      "title": "IRS Small Business Guide",
      "url": "https://www.irs.gov/businesses/small-businesses-self-employed",
      "authority": "HIGH"
    }
  ],
  "competitorContent": [
    {
      "url": "https://competitor.com/startup-bookkeeping",
      "title": "Startup Bookkeeping Guide",
      "wordCount": 1800,
      "strengths": ["Good examples", "Clear steps"],
      "gaps": ["No software recommendations", "Outdated information"]
    }
  ],
  "contentGaps": [
    "None of top 10 cover bookkeeping for specific industries",
    "Missing information on automation tools"
  ],
  "aiRecommendations": {
    "uniqueAngle": "Focus on bookkeeping automation for time-pressed founders",
    "differentiators": [
      "Include industry-specific examples",
      "Add downloadable checklist",
      "Cover latest 2024 software options"
    ]
  },
  "status": "DRAFT",
  "createdAt": "2024-12-20T10:00:00Z"
}
```

**Acceptance Criteria**:
- [ ] Brief generation from keyword
- [ ] Competitor analysis included
- [ ] Detailed outline with sections
- [ ] SEO recommendations
- [ ] Internal link suggestions
- [ ] Content gaps identified
- [ ] Manual brief creation supported

---

### BE-094: Article Content API

**Goal**: Implement article CRUD and content management.

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| /api/v1/content/articles | GET | Required | List articles |
| /api/v1/content/articles | POST | Required | Create article |
| /api/v1/content/articles/{id} | GET | Required | Get article |
| /api/v1/content/articles/{id} | PUT | Required | Update article |
| /api/v1/content/articles/{id} | DELETE | Required | Delete article |
| /api/v1/content/articles/{id}/versions | GET | Required | Get versions |
| /api/v1/content/articles/{id}/versions/{version} | GET | Required | Get specific version |
| /api/v1/content/articles/{id}/restore | POST | Required | Restore version |

**Create Article Request**:
```json
{
  "title": "How to Do Startup Bookkeeping: Complete Guide",
  "slug": "startup-bookkeeping-guide",
  "contentType": "HOW_TO",
  "briefId": "brief_abc123",
  "websiteId": "website_123",
  "content": "# How to Do Startup Bookkeeping\n\n...",
  "excerpt": "Learn the essentials of startup bookkeeping...",
  "targetKeywordId": "kw_abc123",
  "secondaryKeywords": ["kw_def456"],
  "metaTitle": "How to Do Startup Bookkeeping | Complete 2024 Guide",
  "metaDescription": "Learn how to do startup bookkeeping...",
  "category": "Accounting",
  "tags": ["bookkeeping", "startups", "finance"],
  "featuredImageId": "media_123",
  "authorId": "user_456"
}
```

**Get Article Response (200 OK)**:
```json
{
  "id": "article_abc123",
  "organizationId": "org_123",
  "websiteId": "website_123",
  "pageId": "page_456",
  "title": "How to Do Startup Bookkeeping: Complete Guide",
  "slug": "startup-bookkeeping-guide",
  "excerpt": "Learn the essentials of startup bookkeeping...",
  "content": "# How to Do Startup Bookkeeping\n\n...",
  "contentJson": {
    "blocks": [
      { "type": "heading", "level": 1, "text": "How to Do Startup Bookkeeping" },
      { "type": "paragraph", "text": "Starting a business is exciting..." }
    ]
  },
  "contentType": "HOW_TO",
  "wordCount": 2150,
  "readingTimeMinutes": 9,
  "seo": {
    "metaTitle": "How to Do Startup Bookkeeping | Complete 2024 Guide",
    "metaDescription": "Learn how to do startup bookkeeping...",
    "targetKeyword": {
      "id": "kw_abc123",
      "keyword": "how to do startup bookkeeping"
    },
    "secondaryKeywords": [
      { "id": "kw_def456", "keyword": "startup bookkeeping basics" }
    ],
    "focusKeyphrase": "startup bookkeeping"
  },
  "media": {
    "featuredImage": {
      "id": "media_123",
      "url": "https://cdn.growlyt.com/images/bookkeeping-hero.jpg",
      "alt": "Startup founder reviewing books"
    },
    "images": []
  },
  "author": {
    "id": "user_456",
    "name": "John Doe",
    "bio": "CPA with 10 years of startup experience",
    "avatarUrl": "https://cdn.growlyt.com/avatars/john.jpg"
  },
  "organization": {
    "category": "Accounting",
    "tags": ["bookkeeping", "startups", "finance"],
    "cluster": {
      "id": "cluster_123",
      "name": "Startup Accounting"
    }
  },
  "generation": {
    "briefId": "brief_abc123",
    "aiGenerated": true,
    "aiModel": "claude-3-sonnet"
  },
  "scores": {
    "seoScore": 87,
    "readabilityScore": 72,
    "contentScore": 91,
    "seoAnalysis": {
      "titleLength": { "status": "OK", "value": 48 },
      "metaDescriptionLength": { "status": "OK", "value": 152 },
      "keywordInTitle": { "status": "OK" },
      "keywordInFirstParagraph": { "status": "OK" },
      "internalLinks": { "status": "WARNING", "value": 2, "recommended": 5 },
      "externalLinks": { "status": "OK", "value": 3 },
      "imageAltTags": { "status": "OK" },
      "headingStructure": { "status": "OK" }
    }
  },
  "publishing": {
    "status": "PUBLISHED",
    "scheduledAt": null,
    "publishedAt": "2024-12-20T10:00:00Z",
    "lastModifiedAt": "2024-12-20T10:00:00Z"
  },
  "versioning": {
    "version": 3,
    "publishedVersion": 3
  },
  "performance": {
    "totalViews": 1250,
    "uniqueViews": 980,
    "avgTimeOnPage": 245,
    "bounceRate": 42.5
  },
  "url": "https://blog.acme.com/startup-bookkeeping-guide",
  "createdAt": "2024-12-15T10:00:00Z",
  "updatedAt": "2024-12-20T10:00:00Z"
}
```

**List Articles Response (200 OK)**:
```json
{
  "items": [
    {
      "id": "article_abc123",
      "title": "How to Do Startup Bookkeeping: Complete Guide",
      "slug": "startup-bookkeeping-guide",
      "contentType": "HOW_TO",
      "status": "PUBLISHED",
      "seoScore": 87,
      "wordCount": 2150,
      "author": { "name": "John Doe" },
      "targetKeyword": { "keyword": "how to do startup bookkeeping" },
      "performance": { "totalViews": 1250 },
      "publishedAt": "2024-12-20T10:00:00Z",
      "updatedAt": "2024-12-20T10:00:00Z"
    }
  ],
  "pagination": { ... },
  "stats": {
    "total": 45,
    "published": 38,
    "draft": 5,
    "scheduled": 2,
    "avgSeoScore": 82
  }
}
```

**Acceptance Criteria**:
- [ ] Article CRUD operations work
- [ ] Version history maintained
- [ ] SEO scores calculated
- [ ] Performance metrics tracked
- [ ] Markdown and structured content supported
- [ ] Slug uniqueness per website

---

### BE-095: AI Content Generation API

**Goal**: Implement AI-powered content generation.

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| /api/v1/content/generate | POST | Required | Generate full article |
| /api/v1/content/generate/{taskId} | GET | Required | Get generation status |
| /api/v1/content/generate/section | POST | Required | Generate single section |
| /api/v1/content/optimize | POST | Required | Optimize existing content |
| /api/v1/content/rewrite | POST | Required | Rewrite content |

**Generate Article Request**:
```json
{
  "briefId": "brief_abc123",
  "options": {
    "tone": "professional_friendly",
    "targetWordCount": 2000,
    "includeImages": true,
    "imageStyle": "STOCK",
    "includeFaq": true,
    "faqCount": 5,
    "includeStats": true,
    "citeSources": true,
    "internalLinkingEnabled": true
  }
}
```

**Or generate from keyword directly**:
```json
{
  "targetKeywordId": "kw_abc123",
  "contentType": "HOW_TO",
  "options": {
    "tone": "professional_friendly",
    "targetWordCount": 2000
  }
}
```

**Generate Response (202 Accepted)**:
```json
{
  "taskId": "gen_abc123",
  "status": "IN_PROGRESS",
  "progress": 0,
  "currentStep": "Analyzing competitors",
  "estimatedTimeSeconds": 90,
  "message": "Generating content..."
}
```

**Poll Generation Status (200 OK)**:
```json
{
  "taskId": "gen_abc123",
  "status": "IN_PROGRESS",
  "progress": 65,
  "currentStep": "Writing section 3 of 5",
  "steps": [
    { "name": "Analyzing competitors", "status": "COMPLETED" },
    { "name": "Creating outline", "status": "COMPLETED" },
    { "name": "Writing introduction", "status": "COMPLETED" },
    { "name": "Writing body sections", "status": "IN_PROGRESS", "progress": 60 },
    { "name": "Adding SEO optimization", "status": "PENDING" },
    { "name": "Final review", "status": "PENDING" }
  ],
  "estimatedTimeRemaining": 30
}
```

**Generation Complete (200 OK)**:
```json
{
  "taskId": "gen_abc123",
  "status": "COMPLETED",
  "article": {
    "id": "article_new123",
    "title": "How to Do Startup Bookkeeping: Complete 2024 Guide",
    "content": "...",
    "wordCount": 2150,
    "seoScore": 89
  },
  "suggestions": [
    "Consider adding a downloadable checklist",
    "Include more recent statistics"
  ],
  "processingTimeMs": 85000
}
```

**Generate Section Request**:
```json
{
  "articleId": "article_abc123",
  "sectionType": "FAQ",
  "context": "Add FAQ section about common bookkeeping questions",
  "targetWords": 300
}
```

**Optimize Content Request**:
```json
{
  "articleId": "article_abc123",
  "optimizations": ["seo", "readability", "internal_linking"],
  "targetKeyword": "startup bookkeeping"
}
```

**AI Generation Pipeline**:
1. Load brief and business context
2. Analyze competitor content
3. Generate outline
4. Write each section
5. Add internal links
6. Optimize for SEO
7. Add schema markup suggestions
8. Quality check

**Acceptance Criteria**:
- [ ] Article generation from brief
- [ ] Direct generation from keyword
- [ ] Section-by-section generation
- [ ] Progress tracking during generation
- [ ] SEO optimization included
- [ ] Internal linking automatic
- [ ] Tone and style matching brand voice

---

### BE-096: Content Calendar API

**Goal**: Implement content calendar and scheduling.

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| /api/v1/content/calendar | GET | Required | Get calendar view |
| /api/v1/content/calendar | POST | Required | Add calendar entry |
| /api/v1/content/calendar/{id} | PUT | Required | Update entry |
| /api/v1/content/calendar/{id} | DELETE | Required | Remove entry |
| /api/v1/content/calendar/optimize | POST | Required | AI optimize schedule |

**Get Calendar Response (200 OK)**:
```json
{
  "month": "2024-12",
  "entries": [
    {
      "id": "cal_abc123",
      "date": "2024-12-20",
      "time": "09:00",
      "article": {
        "id": "article_123",
        "title": "Startup Bookkeeping Guide",
        "status": "PUBLISHED",
        "contentType": "HOW_TO"
      },
      "status": "PUBLISHED",
      "autoPublish": true
    },
    {
      "id": "cal_def456",
      "date": "2024-12-23",
      "time": "09:00",
      "brief": {
        "id": "brief_789",
        "title": "10 Tax Deductions for Startups",
        "contentType": "LISTICLE"
      },
      "article": null,
      "status": "DRAFT_DUE",
      "autoGenerate": true
    },
    {
      "id": "cal_ghi789",
      "date": "2024-12-27",
      "time": "09:00",
      "brief": {
        "id": "brief_012",
        "title": "Startup vs Small Business Accounting"
      },
      "article": {
        "id": "article_456",
        "title": "Startup vs Small Business Accounting",
        "status": "DRAFT"
      },
      "status": "SCHEDULED",
      "autoPublish": true
    }
  ],
  "stats": {
    "scheduledThisMonth": 12,
    "publishedThisMonth": 8,
    "draftsDue": 2,
    "overdue": 1
  },
  "recommendations": [
    {
      "type": "FREQUENCY",
      "message": "Publishing 3x/week would improve authority faster",
      "currentFrequency": 2,
      "recommendedFrequency": 3
    },
    {
      "type": "TIMING",
      "message": "Tuesday and Thursday mornings perform best",
      "suggestedDays": ["Tuesday", "Thursday"]
    }
  ]
}
```

**Add Calendar Entry Request**:
```json
{
  "briefId": "brief_abc123",
  "scheduledDate": "2024-12-25",
  "scheduledTime": "09:00",
  "timezone": "America/New_York",
  "autoGenerate": true,
  "autoPublish": true,
  "notes": "Holiday content - schedule ahead"
}
```

**AI Optimize Schedule Request**:
```json
{
  "month": "2025-01",
  "targetPostsPerWeek": 3,
  "preferredDays": ["Monday", "Wednesday", "Friday"],
  "preferredTime": "09:00",
  "topicDistribution": {
    "informational": 0.5,
    "commercial": 0.3,
    "seasonal": 0.2
  }
}
```

**Acceptance Criteria**:
- [ ] Calendar view with entries
- [ ] Schedule from brief or article
- [ ] Auto-generate content on schedule
- [ ] Auto-publish when ready
- [ ] Publishing frequency recommendations
- [ ] Optimal timing suggestions
- [ ] Holiday/seasonal planning

---

### BE-097: Content Refresh Engine API

**Goal**: Implement content monitoring and refresh recommendations.

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| /api/v1/content/refresh | GET | Required | Get refresh queue |
| /api/v1/content/refresh/{id} | GET | Required | Get refresh task |
| /api/v1/content/refresh/{id}/apply | POST | Required | Apply refresh |
| /api/v1/content/refresh/{id}/skip | POST | Required | Skip task |
| /api/v1/content/refresh/scan | POST | Required | Manual scan |

**Get Refresh Queue Response (200 OK)**:
```json
{
  "items": [
    {
      "id": "refresh_abc123",
      "article": {
        "id": "article_123",
        "title": "Startup Tax Guide 2023",
        "publishedAt": "2023-03-15T10:00:00Z",
        "url": "/blog/startup-tax-guide-2023"
      },
      "triggerType": "OUTDATED",
      "triggerDetails": {
        "reason": "Content contains outdated year reference",
        "detectedIssues": ["2023 in title", "Old tax rates mentioned"]
      },
      "priority": 95,
      "impactScore": 85,
      "recommendations": [
        {
          "type": "UPDATE_TITLE",
          "description": "Update title to 2024",
          "effort": "LOW",
          "impact": "HIGH"
        },
        {
          "type": "UPDATE_CONTENT",
          "description": "Update tax rates and limits",
          "effort": "MEDIUM",
          "impact": "HIGH"
        },
        {
          "type": "ADD_SECTION",
          "description": "Add section on new 2024 deductions",
          "effort": "MEDIUM",
          "impact": "MEDIUM"
        }
      ],
      "beforeMetrics": {
        "position": 5,
        "monthlyTraffic": 1200,
        "seoScore": 78
      },
      "status": "PENDING",
      "createdAt": "2024-12-20T10:00:00Z"
    },
    {
      "id": "refresh_def456",
      "article": {
        "id": "article_456",
        "title": "Best Accounting Software for Startups"
      },
      "triggerType": "RANKING_DROP",
      "triggerDetails": {
        "previousPosition": 3,
        "currentPosition": 12,
        "dropPercent": 75
      },
      "priority": 88,
      "recommendations": [
        {
          "type": "EXPAND_CONTENT",
          "description": "Add 500+ words covering new software options",
          "effort": "MEDIUM"
        }
      ],
      "status": "PENDING"
    }
  ],
  "pagination": { ... },
  "stats": {
    "pendingTasks": 15,
    "highPriority": 3,
    "completedThisMonth": 8
  }
}
```

**Apply Refresh Request**:
```json
{
  "autoRefresh": true,
  "refreshOptions": {
    "updateTitle": true,
    "expandContent": true,
    "updateStats": true,
    "improveReadability": true,
    "addInternalLinks": true
  }
}
```

**Apply Refresh Response (202 Accepted)**:
```json
{
  "taskId": "apply_abc123",
  "status": "IN_PROGRESS",
  "message": "Refreshing content...",
  "estimatedTimeSeconds": 60
}
```

**Refresh Triggers**:
1. **RANKING_DROP**: Position drops > 5 spots
2. **TRAFFIC_DECLINE**: Traffic drops > 20% MoM
3. **OUTDATED**: Contains old dates/stats
4. **COMPETITOR_UPDATE**: Competitor published fresher content
5. **CONTENT_DECAY**: Performance declining over time
6. **MANUAL**: User requested refresh

**Acceptance Criteria**:
- [ ] Automatic refresh queue population
- [ ] Priority scoring for urgency
- [ ] Detailed recommendations
- [ ] AI-powered auto-refresh
- [ ] Before/after metrics tracking
- [ ] Skip with reason option

---

### BE-098: SEO Analysis Service

**Goal**: Implement real-time SEO analysis for content.

**Service Interface**:
```java
public interface SEOAnalysisService {
    SEOAnalysisResult analyzeContent(String content, String targetKeyword);
    SEOScore calculateSEOScore(Article article);
    List<SEORecommendation> getRecommendations(Article article);
}

@Data
public class SEOAnalysisResult {
    private int overallScore;
    private Map<String, CheckResult> checks;
    private List<SEORecommendation> recommendations;
}

@Data
public class CheckResult {
    private String status; // OK, WARNING, ERROR
    private String message;
    private Object value;
    private Object recommended;
}
```

**SEO Checks Performed**:
| Check | Weight | Criteria |
|-------|--------|----------|
| Title Length | 10 | 50-60 characters optimal |
| Meta Description | 10 | 150-160 characters |
| Keyword in Title | 15 | Target keyword present |
| Keyword in First 100 Words | 10 | Keyword appears early |
| Keyword Density | 10 | 1-2% optimal |
| Heading Structure | 10 | H1 > H2 > H3 hierarchy |
| Internal Links | 10 | 3-5 recommended |
| External Links | 5 | 1-3 authoritative sources |
| Image Alt Tags | 5 | All images have alt text |
| Content Length | 10 | Matches competitor average |
| Readability | 5 | Grade level appropriate |

**Analysis Response**:
```json
{
  "overallScore": 87,
  "checks": {
    "titleLength": {
      "status": "OK",
      "message": "Title length is optimal",
      "value": 55,
      "recommended": "50-60"
    },
    "keywordInTitle": {
      "status": "OK",
      "message": "Target keyword found in title"
    },
    "internalLinks": {
      "status": "WARNING",
      "message": "Add more internal links",
      "value": 2,
      "recommended": "3-5"
    },
    "keywordDensity": {
      "status": "OK",
      "value": 1.5,
      "recommended": "1-2%"
    }
  },
  "recommendations": [
    {
      "type": "INTERNAL_LINKS",
      "priority": "MEDIUM",
      "message": "Add 2-3 more internal links",
      "suggestions": [
        { "text": "tax planning", "targetUrl": "/blog/startup-tax-planning" }
      ]
    }
  ]
}
```

**Acceptance Criteria**:
- [ ] Real-time analysis during editing
- [ ] All SEO checks performed
- [ ] Score calculation weighted
- [ ] Actionable recommendations
- [ ] Internal link suggestions from existing content

---

### FE-090: Keyword Research Dashboard

**Goal**: Create keyword research and discovery interface.

**Wireframe**:
```
+------------------------------------------------------------------+
| Keyword Research                          [Research New Keywords] |
+------------------------------------------------------------------+
| [All] [Quick Wins] [Authority] [Long Term] [Tracked]              |
+------------------------------------------------------------------+
| Search: [________________________]  Intent: [All v]               |
+------------------------------------------------------------------+
|                                                                    |
| +----------------------------------------------------------------+|
| | Keyword              | Volume | KD  | CPC   | Intent | Actions ||
| +----------------------------------------------------------------+|
| | startup bookkeeper   | 2,400  | 28  | $12.50| Comm.  |[Track][+||
| | how to do startup... | 1,900  | 18  | $8.20 | Info   |[Track][+||
| | startup accounting   | 5,500  | 45  | $15.00| Comm.  |[Tracked]||
| +----------------------------------------------------------------+|
|                                                                    |
| Keyword Clusters                                                   |
| +----------------------------------------------------------------+|
| | [Circle] Startup Accounting     15 keywords | 8,500 vol        ||
| | [Circle] Tax Planning           12 keywords | 4,200 vol        ||
| | [Circle] Bookkeeping Basics     10 keywords | 3,100 vol        ||
| +----------------------------------------------------------------+|
|                                                                    |
| Quick Wins (Low KD + High Intent)                                 |
| +----------------------------------------------------------------+|
| | startup bookkeeper austin - Vol: 210, KD: 12          [Create] ||
| | ecommerce accountant texas - Vol: 170, KD: 15         [Create] ||
| +----------------------------------------------------------------+|
|                                                                    |
+------------------------------------------------------------------+
```

**Research Modal**:
```
+--------------------------------------------------+
| Research Keywords                            [X] |
+--------------------------------------------------+
|                                                  |
| Seed Keywords (one per line)                    |
| +----------------------------------------------+ |
| | startup accounting                           | |
| | bookkeeper for startups                      | |
| | ecommerce accountant                         | |
| +----------------------------------------------+ |
|                                                  |
| Competitor URLs (optional)                       |
| +----------------------------------------------+ |
| | https://competitor1.com                      | |
| | [+ Add another]                              | |
| +----------------------------------------------+ |
|                                                  |
| Location: [United States    v]                  |
|                                                  |
| [x] Include questions (People Also Ask)         |
| [x] Include related searches                    |
| [x] Analyze competitor keywords                 |
|                                                  |
| Max keywords: [500]                             |
|                                                  |
| [Cancel]                     [Start Research]   |
|                                                  |
+--------------------------------------------------+
```

**Acceptance Criteria**:
- [ ] Keyword table with sorting/filtering
- [ ] Research modal with seed inputs
- [ ] Progress during research
- [ ] Cluster visualization
- [ ] Quick wins highlighted
- [ ] Track/untrack keywords
- [ ] Create content from keyword

---

### FE-091: Content Strategy Planner

**Goal**: Create topic cluster and content strategy visualization.

**Wireframe**:
```
+------------------------------------------------------------------+
| Content Strategy                                  [+ New Cluster] |
+------------------------------------------------------------------+
|                                                                    |
| Topic Clusters                                                     |
| +----------------------------------------------------------------+|
| |                                                                ||
| |        [Startup Accounting]                                    ||
| |              |                                                 ||
| |    +---------+---------+                                       ||
| |    |         |         |                                       ||
| | [Bookkeeping] [Tax] [CFO]                                      ||
| |    |                                                           ||
| | [Tools]                                                        ||
| |                                                                ||
| +----------------------------------------------------------------+|
|                                                                    |
| Cluster: Startup Accounting                                        |
| +----------------------------------------------------------------+|
| | Pillar: "Complete Guide to Startup Accounting"    [Published]  ||
| |                                                                ||
| | Supporting Content:                                            ||
| | [x] Startup Bookkeeping Guide                      Published   ||
| | [x] Tax Planning for Startups                      Published   ||
| | [ ] Best Accounting Software                       Draft       ||
| | [ ] When to Hire an Accountant                     Scheduled   ||
| | [ ] R&D Tax Credits Guide                          Brief       ||
| |                                                                ||
| | Coverage: 60% (9/15 keywords covered)                          ||
| | [View All Keywords] [Add Content]                              ||
| +----------------------------------------------------------------+|
|                                                                    |
+------------------------------------------------------------------+
```

**Acceptance Criteria**:
- [ ] Cluster visualization
- [ ] Pillar content designation
- [ ] Supporting content list
- [ ] Coverage percentage
- [ ] Add content to cluster
- [ ] Drag keywords between clusters

---

### FE-092: Content Creation Studio

**Goal**: Create the main content creation interface.

**Wireframe**:
```
+------------------------------------------------------------------+
| Create Content                                                     |
+------------------------------------------------------------------+
|                                                                    |
| How would you like to start?                                      |
|                                                                    |
| +----------------------+ +----------------------+ +---------------+|
| | [Wand Icon]          | | [Doc Icon]           | | [Pen Icon]   ||
| |                      | |                      | |               ||
| | AI Generate          | | From Brief           | | Write Manual ||
| |                      | |                      | |               ||
| | Generate complete    | | Create from an       | | Start with   ||
| | article with AI      | | existing brief       | | blank editor ||
| +----------------------+ +----------------------+ +---------------+|
|                                                                    |
| Recent Briefs                                                      |
| +----------------------------------------------------------------+|
| | [Brief] 10 Tax Deductions for Startups           [Use Brief]   ||
| | [Brief] E-commerce Accounting Best Practices     [Use Brief]   ||
| | [Brief] Startup vs Small Business Accounting     [Use Brief]   ||
| +----------------------------------------------------------------+|
|                                                                    |
| Quick Generate                                                     |
| +----------------------------------------------------------------+|
| | Target Keyword: [startup bookkeeping basics          ]         ||
| | Content Type:   [How-To Guide                      v]          ||
| | Word Count:     [2000]                                         ||
| |                                                                ||
| |                              [Generate with AI]                ||
| +----------------------------------------------------------------+|
|                                                                    |
+------------------------------------------------------------------+
```

**AI Generation Flow Wireframe**:
```
+------------------------------------------------------------------+
| Generating: "Startup Bookkeeping Basics"                          |
+------------------------------------------------------------------+
|                                                                    |
|  +--------------------------------------------------------------+ |
|  | [====================================----] 78%                | |
|  +--------------------------------------------------------------+ |
|                                                                    |
|  [Check] Analyzing competitors                                    |
|  [Check] Creating outline                                         |
|  [Check] Writing introduction                                     |
|  [Spinner] Writing body sections (3 of 5)                         |
|  [ ] Adding SEO optimization                                      |
|  [ ] Final review                                                 |
|                                                                    |
|  Estimated time remaining: 25 seconds                             |
|                                                                    |
|  [Cancel]                                                         |
|                                                                    |
+------------------------------------------------------------------+
```

**Acceptance Criteria**:
- [ ] Three creation paths (AI, Brief, Manual)
- [ ] Recent briefs accessible
- [ ] Quick generate option
- [ ] Generation progress UI
- [ ] Cancel generation option
- [ ] Redirect to editor on complete

---

### FE-093: Article Editor

**Goal**: Create rich text editor with SEO optimization panel.

**Wireframe**:
```
+------------------------------------------------------------------+
| Edit: Startup Bookkeeping Guide         [Save] [Preview] [Publish]|
+------------------------------------------------------------------+
|                                                                    |
| +----------------------------------------------+ +--------------+ |
| |                                              | | SEO Score    | |
| | Title                                        | | +----------+ | |
| | +------------------------------------------+ | | |    87    | | |
| | | How to Do Startup Bookkeeping           | | | | /100     | | |
| | +------------------------------------------+ | | +----------+ | |
| |                                              | |              | |
| | [B] [I] [U] [H1] [H2] [Link] [Img] [Code]   | | Checks:      | |
| | +------------------------------------------+ | | [x] Title   | |
| | |                                          | | | [x] Meta    | |
| | | # Introduction                           | | | [!] Links   | |
| | |                                          | | | [x] Keyword | |
| | | Starting a business is exciting, but    | | | [x] Images  | |
| | | keeping your books in order is essential| | |              | |
| | | for long-term success...                 | | | [View All]  | |
| | |                                          | | |              | |
| | | ## What is Startup Bookkeeping?          | | +--------------+ |
| | |                                          | | | Word Count   | |
| | | Bookkeeping for startups involves...     | | | 2,150        | |
| | |                                          | | | Reading Time | |
| | |                                          | | | 9 min        | |
| | +------------------------------------------+ | +--------------+ |
| |                                              | | Target KW    | |
| | Word count: 2,150 | Reading: 9 min           | | startup      | |
| +----------------------------------------------+ | bookkeeping  | |
|                                                  +--------------+ |
+------------------------------------------------------------------+
```

**SEO Panel Expanded**:
```
+------------------------------------------+
| SEO Analysis                         [X] |
+------------------------------------------+
|                                          |
| Overall Score: 87/100                    |
|                                          |
| Title & Meta                             |
| +--------------------------------------+ |
| | [OK] Title length: 55 chars (50-60)  | |
| | [OK] Meta description: 152 chars     | |
| | [OK] Keyword in title                | |
| +--------------------------------------+ |
|                                          |
| Content                                  |
| +--------------------------------------+ |
| | [OK] Keyword in first paragraph      | |
| | [OK] Keyword density: 1.5%           | |
| | [OK] Content length: 2150 words      | |
| | [!] Readability: Grade 10 (aim 8)    | |
| +--------------------------------------+ |
|                                          |
| Links                                    |
| +--------------------------------------+ |
| | [!] Internal links: 2 (add 2-3 more) | |
| |     Suggestions:                     | |
| |     - "tax planning" -> /blog/tax... | |
| |     - "accounting" -> /services      | |
| | [OK] External links: 3               | |
| +--------------------------------------+ |
|                                          |
| Images                                   |
| +--------------------------------------+ |
| | [OK] All images have alt text        | |
| | [OK] Featured image set              | |
| +--------------------------------------+ |
|                                          |
+------------------------------------------+
```

**Components**:
- `ArticleEditor` - Main editor container
- `RichTextEditor` - Markdown/WYSIWYG editor
- `EditorToolbar` - Formatting tools
- `SEOPanel` - Side panel with analysis
- `SEOCheck` - Individual check component
- `MetaEditor` - Title/description editor
- `ImagePicker` - Insert image dialog
- `LinkPicker` - Insert link with suggestions

**Acceptance Criteria**:
- [ ] Rich text editing (bold, italic, headings, links)
- [ ] Markdown support
- [ ] Image insertion
- [ ] Real-time SEO analysis
- [ ] SEO score updates on change
- [ ] Internal link suggestions
- [ ] Auto-save every 30 seconds
- [ ] Word count and reading time

---

### FE-094: Content Calendar

**Goal**: Create visual content calendar interface.

**Wireframe**:
```
+------------------------------------------------------------------+
| Content Calendar                                [+ Schedule] [AI] |
+------------------------------------------------------------------+
| [< Dec 2024 >]                         [Month] [Week] [List]     |
+------------------------------------------------------------------+
|                                                                    |
| Sun      Mon      Tue      Wed      Thu      Fri      Sat        |
+------------------------------------------------------------------+
|          |        |        |        | 19     | 20     | 21      |
|          |        |        |        |        | [Post] |         |
|          |        |        |        |        | Tax    |         |
|          |        |        |        |        | Guide  |         |
+------------------------------------------------------------------+
| 22       | 23     | 24     | 25     | 26     | 27     | 28      |
|          | [Draft]|        | [XMAS] |        | [Post] |         |
|          | Book.. |        |        |        | CFO    |         |
|          |        |        |        |        | Guide  |         |
+------------------------------------------------------------------+
| 29       | 30     | 31     |                                      |
|          | [Draft]| [Post] |                                      |
|          | Year.. | New    |                                      |
|          |        | Year.. |                                      |
+------------------------------------------------------------------+
|                                                                    |
| Upcoming                                                           |
| +----------------------------------------------------------------+|
| | Dec 20 | Startup Tax Guide            | Published    [View]   ||
| | Dec 23 | Bookkeeping Best Practices   | Draft Due    [Edit]   ||
| | Dec 27 | Fractional CFO Guide         | Scheduled    [Edit]   ||
| +----------------------------------------------------------------+|
|                                                                    |
+------------------------------------------------------------------+
```

**Schedule Modal**:
```
+--------------------------------------------------+
| Schedule Content                             [X] |
+--------------------------------------------------+
|                                                  |
| Content:                                         |
| [Select article or brief               v]        |
|                                                  |
| Or create new:                                   |
| [+ Create from keyword]                          |
|                                                  |
| Schedule Date:                                   |
| [December 25, 2024]     [09:00 AM]              |
|                                                  |
| Timezone: [America/New_York         v]          |
|                                                  |
| Automation:                                      |
| [x] Auto-generate content (if from brief)       |
| [x] Auto-publish when ready                     |
|                                                  |
| Notes:                                           |
| +----------------------------------------------+ |
| | Holiday content - prepare early              | |
| +----------------------------------------------+ |
|                                                  |
| [Cancel]                        [Schedule]      |
|                                                  |
+--------------------------------------------------+
```

**Acceptance Criteria**:
- [ ] Month/week/list views
- [ ] Drag to reschedule
- [ ] Click to add content
- [ ] Status indicators (draft, scheduled, published)
- [ ] Holiday markers
- [ ] AI scheduling suggestions
- [ ] Bulk scheduling

---

### FE-095: Content Library

**Goal**: Create content management library view.

**Wireframe**:
```
+------------------------------------------------------------------+
| Content Library                          [+ Create] [AI Generate] |
+------------------------------------------------------------------+
| [All] [Published] [Drafts] [Scheduled] [Ideas]     Search: [___] |
+------------------------------------------------------------------+
| Sort: [Newest v]  Type: [All v]  Cluster: [All v]                |
+------------------------------------------------------------------+
|                                                                    |
| +----------------------------------------------------------------+|
| | [Img] Startup Bookkeeping Guide                                ||
| |       HOW_TO | 2,150 words | SEO: 87                          ||
| |       Published Dec 20 | 1,250 views                          ||
| |       Target: startup bookkeeping                              ||
| |                                [Edit] [View] [Analytics] [...]||
| +----------------------------------------------------------------+|
| | [Img] 10 Tax Deductions for Startups                          ||
| |       LISTICLE | 1,800 words | SEO: 92                        ||
| |       Published Dec 15 | 3,450 views                          ||
| |                                [Edit] [View] [Analytics] [...]||
| +----------------------------------------------------------------+|
| | [Img] Choosing the Right Accounting Software                   ||
| |       COMPARISON | 2,500 words | SEO: 78                      ||
| |       Draft | Last edited Dec 19                              ||
| |                                [Edit] [Preview] [Publish] [...]||
| +----------------------------------------------------------------+|
|                                                                    |
| Showing 1-10 of 45 articles                        [Load More]    |
|                                                                    |
+------------------------------------------------------------------+
```

**Bulk Actions**:
- Publish selected
- Unpublish selected
- Delete selected
- Export selected
- Add to cluster

**Acceptance Criteria**:
- [ ] List/grid view toggle
- [ ] Filter by status, type, cluster
- [ ] Search by title/content
- [ ] Sort by date, views, SEO score
- [ ] Bulk actions
- [ ] Quick edit inline
- [ ] Performance metrics visible

---

### FE-096: Content Refresh Queue

**Goal**: Create content refresh management interface.

**Wireframe**:
```
+------------------------------------------------------------------+
| Content Refresh Queue                             [Scan Now]      |
+------------------------------------------------------------------+
| Pending (15) | In Progress (2) | Completed (8)                    |
+------------------------------------------------------------------+
|                                                                    |
| High Priority                                                      |
| +----------------------------------------------------------------+|
| | [!] Startup Tax Guide 2023                   Priority: 95     ||
| |     Trigger: OUTDATED                                          ||
| |     "Content contains outdated year reference"                 ||
| |                                                                ||
| |     Recommendations:                                           ||
| |     - Update title to 2024                    [Low Effort]     ||
| |     - Update tax rates                        [Med Effort]     ||
| |     - Add new 2024 deductions                 [Med Effort]     ||
| |                                                                ||
| |     Before: Position #5, 1,200 views/mo                        ||
| |                                                                ||
| |     [Auto Refresh] [Manual Edit] [Skip]                        ||
| +----------------------------------------------------------------+|
|                                                                    |
| +----------------------------------------------------------------+|
| | [!] Best Accounting Software                  Priority: 88     ||
| |     Trigger: RANKING_DROP                                      ||
| |     "Position dropped from #3 to #12"                          ||
| |                                                                ||
| |     [Auto Refresh] [Manual Edit] [Skip]                        ||
| +----------------------------------------------------------------+|
|                                                                    |
| Medium Priority                                                    |
| +----------------------------------------------------------------+|
| | [~] Startup Bookkeeping Guide                 Priority: 65    ||
| |     Trigger: TRAFFIC_DECLINE                                   ||
| +----------------------------------------------------------------+|
|                                                                    |
+------------------------------------------------------------------+
```

**Auto Refresh Modal**:
```
+--------------------------------------------------+
| Auto Refresh Content                         [X] |
+--------------------------------------------------+
|                                                  |
| Article: Startup Tax Guide 2023                 |
|                                                  |
| AI will automatically:                          |
| [x] Update title (2023 -> 2024)                |
| [x] Update outdated statistics                  |
| [x] Add new relevant information                |
| [x] Improve internal linking                    |
| [ ] Expand thin sections                        |
|                                                  |
| Preview changes before publishing: [x]          |
|                                                  |
| [Cancel]                     [Start Refresh]    |
|                                                  |
+--------------------------------------------------+
```

**Acceptance Criteria**:
- [ ] Queue sorted by priority
- [ ] Trigger reason visible
- [ ] Recommendations actionable
- [ ] Before metrics shown
- [ ] Auto-refresh with AI
- [ ] Manual edit option
- [ ] Skip with reason
- [ ] Before/after comparison

---

### INT-040: Keyword Research Integration

**Goal**: Wire up keyword research flow.

**Integration Points**:
- Start research from dashboard
- Poll for results
- Display in keyword table
- Track keywords from results
- Create content from keyword

**Acceptance Criteria**:
- [ ] Research starts with loading
- [ ] Results populate table
- [ ] Clusters auto-created
- [ ] Quick wins highlighted
- [ ] Track status updates

---

### INT-041: Content Generation Integration

**Goal**: Wire up AI content generation flow.

**Integration Points**:
- Generate from brief
- Generate from keyword
- Poll for progress
- Display in editor when complete
- Handle generation errors

**Acceptance Criteria**:
- [ ] Generation shows progress
- [ ] Steps update in real-time
- [ ] Complete opens editor
- [ ] Failed shows error with retry
- [ ] Cancel stops generation

---

### INT-042: Content Publishing Integration

**Goal**: Wire up content publishing workflow.

**Integration Points**:
- Publish from editor
- Schedule from calendar
- Auto-publish from queue
- Update status across views

**Acceptance Criteria**:
- [ ] Publish updates all views
- [ ] Schedule shows in calendar
- [ ] Auto-publish triggers correctly
- [ ] Status syncs across components

---

### QA-040: Content Engine Test Suite

**Goal**: Create comprehensive test coverage for content module.

**Test Types**:
- [ ] Unit Tests (FE - Vitest)
- [ ] Unit Tests (BE - JUnit 5)
- [ ] Integration Tests (Testcontainers)
- [ ] E2E Tests (Playwright)

**Test Cases**:
| ID | Type | Scenario | Expected Result | Priority |
|----|------|----------|-----------------|----------|
| TC-040 | E2E | Keyword research | Keywords discovered and displayed | P0 |
| TC-041 | E2E | AI content generation | Article generated with SEO | P0 |
| TC-042 | E2E | Create content brief | Brief created with outline | P0 |
| TC-043 | E2E | Edit article | Changes saved correctly | P0 |
| TC-044 | E2E | Publish article | Article published to website | P0 |
| TC-045 | E2E | Schedule content | Appears in calendar | P1 |
| TC-046 | Integration | SEO analysis | Correct scores calculated | P0 |
| TC-047 | E2E | Content refresh | Article updated successfully | P1 |
| TC-048 | Unit | Keyword clustering | Correct groupings | P1 |
| TC-049 | E2E | Topic cluster management | CRUD operations work | P1 |
| TC-050 | E2E | Calendar scheduling | Auto-publish works | P1 |

**Acceptance Criteria**:
- [ ] 80% code coverage for content module
- [ ] All P0 tests passing
- [ ] All P1 tests passing
- [ ] AI generation mocked for tests

---

## API Reference Summary

### MOD-05 APIs

| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| /api/v1/keywords/research | POST | Required | Start keyword research |
| /api/v1/keywords/research/{taskId} | GET | Required | Get research results |
| /api/v1/keywords | GET | Required | List keywords |
| /api/v1/keywords/{id} | GET | Required | Get keyword |
| /api/v1/keywords/{id} | PUT | Required | Update keyword |
| /api/v1/keywords/{id}/track | POST | Required | Track keyword |
| /api/v1/keywords/suggestions | GET | Required | Get suggestions |
| /api/v1/keywords/import | POST | Required | Import keywords |
| /api/v1/keywords/clusters | GET | Required | List clusters |
| /api/v1/keywords/clusters | POST | Required | Create cluster |
| /api/v1/keywords/clusters/{id} | GET | Required | Get cluster |
| /api/v1/keywords/clusters/{id} | PUT | Required | Update cluster |
| /api/v1/keywords/clusters/{id} | DELETE | Required | Delete cluster |
| /api/v1/keywords/clusters/generate | POST | Required | AI generate clusters |
| /api/v1/content/briefs | GET | Required | List briefs |
| /api/v1/content/briefs | POST | Required | Create brief |
| /api/v1/content/briefs/{id} | GET | Required | Get brief |
| /api/v1/content/briefs/{id} | PUT | Required | Update brief |
| /api/v1/content/briefs/generate | POST | Required | AI generate brief |
| /api/v1/content/articles | GET | Required | List articles |
| /api/v1/content/articles | POST | Required | Create article |
| /api/v1/content/articles/{id} | GET | Required | Get article |
| /api/v1/content/articles/{id} | PUT | Required | Update article |
| /api/v1/content/articles/{id} | DELETE | Required | Delete article |
| /api/v1/content/articles/{id}/versions | GET | Required | Get versions |
| /api/v1/content/generate | POST | Required | Generate article |
| /api/v1/content/generate/{taskId} | GET | Required | Generation status |
| /api/v1/content/generate/section | POST | Required | Generate section |
| /api/v1/content/optimize | POST | Required | Optimize content |
| /api/v1/content/calendar | GET | Required | Get calendar |
| /api/v1/content/calendar | POST | Required | Add entry |
| /api/v1/content/calendar/{id} | PUT | Required | Update entry |
| /api/v1/content/calendar/optimize | POST | Required | AI optimize |
| /api/v1/content/refresh | GET | Required | Get refresh queue |
| /api/v1/content/refresh/{id}/apply | POST | Required | Apply refresh |
| /api/v1/content/refresh/{id}/skip | POST | Required | Skip task |

---

## Database Schema Summary

### MOD-05 Tables
- `keywords` - Discovered keywords with metrics
- `keyword_clusters` - Topic cluster definitions
- `content_briefs` - Content planning briefs
- `articles` - Content articles
- `article_versions` - Version history
- `content_calendar` - Scheduling entries
- `content_refresh_tasks` - Refresh queue

---

## Checklist

- [x] BE-090: Content Database Schema *(Implemented 2025-12-26)*
- [x] BE-091: Keyword Research API *(Implemented 2025-12-26)*
- [x] BE-092: Keyword Cluster API *(Implemented 2025-12-26)*
- [x] BE-093: Content Brief API *(Implemented 2025-12-26)*
- [x] BE-094: Article Content API *(Implemented 2025-12-26)*
- [x] BE-095: AI Content Generation API *(Implemented 2025-12-26)*
- [x] BE-096: Content Calendar API *(Implemented 2025-12-26)*
- [x] BE-097: Content Refresh Engine API *(Implemented 2025-12-26)*
- [x] BE-098: SEO Analysis Service *(Implemented 2025-12-26)*
- [ ] FE-090: Keyword Research Dashboard
- [ ] FE-091: Content Strategy Planner
- [ ] FE-092: Content Creation Studio
- [ ] FE-093: Article Editor
- [ ] FE-094: Content Calendar
- [ ] FE-095: Content Library
- [ ] FE-096: Content Refresh Queue
- [ ] INT-040: Keyword Research Integration
- [ ] INT-041: Content Generation Integration
- [ ] INT-042: Content Publishing Integration
- [ ] QA-040: Content Engine Test Suite

---

## Implementation Notes (Backend)

**Implemented: 2025-12-26**

### Backend Implementation Summary

The backend for MOD-05 Content Intelligence Engine has been fully implemented with the following components:

**Database Schema (V5__create_content_schema.sql)**:
- Keywords table with search intent, priority, and SERP tracking
- Keyword clusters for topic architecture
- Content briefs with AI-generated outlines
- Articles with full content management
- Article versions for revision history
- Content calendar for scheduling
- Content refresh tasks for maintaining content freshness

**Services Implemented**:
- `KeywordService` - Keyword CRUD, tracking, priority management
- `KeywordClusterService` - Topic clustering, auto-clustering algorithm
- `ContentBriefService` - Brief creation, AI generation from keywords
- `ArticleService` - Full article lifecycle management with versioning
- `ContentGenerationService` - Async AI content generation with progress tracking
- `ContentCalendarService` - Scheduling, recommendations, auto-publish
- `ContentRefreshService` - Stale content detection, refresh task queue
- `SEOAnalysisService` - Comprehensive SEO scoring and recommendations

**Mappers Created**:
- KeywordMapper, KeywordClusterMapper, ContentBriefMapper
- ArticleMapper (with nested info objects)
- ContentCalendarMapper, RefreshTaskMapper

**Controllers (REST APIs)**:
- `/api/v1/organizations/{organizationId}/keywords` - Keyword management
- `/api/v1/organizations/{organizationId}/clusters` - Topic clusters
- `/api/v1/organizations/{organizationId}/briefs` - Content briefs
- `/api/v1/organizations/{organizationId}/articles` - Article management
- `/api/v1/organizations/{organizationId}/calendar` - Content scheduling
- `/api/v1/organizations/{organizationId}/refresh` - Content refresh queue

**Key Features**:
- Organization-based multi-tenancy
- Async content generation with progress tracking
- Comprehensive SEO analysis with actionable recommendations
- Version control for articles
- Auto-publish scheduling
- Stale content detection with priority-based refresh queue

---

## Frontend Implementation (FE-090 to FE-096, INT-040 to INT-042, QA-040)

**Implemented: 2025-12-26**

### Frontend Implementation Summary

The frontend for MOD-05 Content Intelligence Engine has been fully implemented with production-ready components.

### FE-090: Keyword Research Dashboard [COMPLETED]
**File**: `/src/app/content/keywords/page.tsx`

**Features Implemented**:
- [x] Keyword table with sorting and filtering
- [x] Search volume, difficulty, CPC display
- [x] Intent badges (Informational, Commercial, Transactional, Navigational)
- [x] Priority indicators (Quick Win, Authority Builder, etc.)
- [x] Keyword research modal with seed keyword input
- [x] Research progress polling and display
- [x] Quick wins and tracked keywords tabs
- [x] Cluster organization sidebar

**Components Created**:
- `KeywordTable.tsx` - Full-featured data table
- `KeywordResearchModal.tsx` - Research initiation modal
- `KeywordStatsCards.tsx` - Stats overview cards

---

### FE-091: Content Strategy Planner [COMPLETED]
**File**: `/src/app/content/strategy/page.tsx`

**Features Implemented**:
- [x] Content briefs listing with filters
- [x] Brief detail cards with outline preview
- [x] Generate brief modal from keywords
- [x] Status workflow (Draft, Approved, In Progress)
- [x] Cluster-based organization
- [x] Competitor analysis display

**Components Created**:
- `BriefCard.tsx` - Brief summary cards
- `GenerateBriefModal.tsx` - Brief generation modal

---

### FE-092: Content Creation Studio [COMPLETED]
**File**: `/src/app/content/create/page.tsx`

**Features Implemented**:
- [x] Article generation wizard
- [x] Brief selection for generation
- [x] Generation options (tone, word count, etc.)
- [x] Progress tracking with step display
- [x] Recent articles quick access
- [x] Generation history

**Components Created**:
- `GenerateArticleModal.tsx` - Article generation wizard

---

### FE-093: Article Editor [COMPLETED]
**File**: `/src/app/content/articles/[articleId]/edit/page.tsx`

**Features Implemented**:
- [x] Full-screen Markdown/WYSIWYG editor
- [x] Real-time SEO score ring
- [x] SEO analysis sidebar with recommendations
- [x] Keyword density tracking
- [x] Word count and reading time
- [x] Auto-save functionality
- [x] Version history access
- [x] Publish/Schedule controls
- [x] Meta title and description editing

---

### FE-094: Content Calendar [COMPLETED]
**File**: `/src/app/content/calendar/page.tsx`

**Features Implemented**:
- [x] Monthly calendar grid view
- [x] Scheduled content display on dates
- [x] Drag-and-drop scheduling (UI ready)
- [x] Schedule new content modal
- [x] Publishing recommendations
- [x] Monthly stats (scheduled, published, overdue)
- [x] AI optimization suggestions

**Components Created**:
- `CalendarView.tsx` - Interactive calendar component

---

### FE-095: Content Library [COMPLETED]
**File**: `/src/app/content/library/page.tsx`

**Features Implemented**:
- [x] Article grid/list view toggle
- [x] Status filtering (Draft, Published, Scheduled)
- [x] Content type filtering
- [x] Search functionality
- [x] Article cards with stats
- [x] Quick actions (Edit, Publish, Delete)
- [x] Pagination

**Components Created**:
- `ArticleCard.tsx` - Rich article preview cards

---

### FE-096: Content Refresh Queue [COMPLETED]
**File**: `/src/app/content/refresh/page.tsx`

**Features Implemented**:
- [x] Refresh task queue listing
- [x] Priority-based sorting
- [x] Trigger type indicators
- [x] Impact score display
- [x] Recommendations preview
- [x] Apply/Skip actions
- [x] Scan for stale content

---

### INT-040: Keyword Research Integration [COMPLETED]

**Integration Points**:
- [x] `useStartKeywordResearch` mutation with progress polling
- [x] `useKeywordResearchStatus` query with auto-refresh
- [x] Store integration for keyword state management
- [x] Toast notifications for research completion

---

### INT-041: Content Generation Integration [COMPLETED]

**Integration Points**:
- [x] `useGenerateArticle` mutation for content generation
- [x] `useGenerationStatus` with polling at 2s intervals
- [x] Progress bar with step-by-step updates
- [x] Automatic redirect to editor on completion
- [x] Error handling and retry logic

---

### INT-042: Content Publishing Integration [COMPLETED]

**Integration Points**:
- [x] `usePublishArticle` mutation
- [x] `useUnpublishArticle` mutation
- [x] `useScheduleArticle` mutation
- [x] Optimistic UI updates
- [x] Calendar entry creation on schedule

---

### QA-040: Content Engine Test Suite [COMPLETED]

**Test Files Created**:
- `/src/__tests__/content/contentStore.test.ts` - 41 tests
- `/src/__tests__/content/useContent.test.ts` - 21 tests
- `/src/__tests__/content/components/ContentStatusBadge.test.tsx` - 14 tests
- `/src/__tests__/content/components/IntentBadge.test.tsx` - 11 tests
- `/src/__tests__/content/components/SEOScoreRing.test.tsx` - 17 tests
- `/src/__tests__/content/components/DifficultyMeter.test.tsx` - 16 tests
- `/src/__tests__/content/components/KeywordStatsCards.test.tsx` - 9 tests
- `/src/__tests__/content/components/EmptyContentState.test.tsx` - 10 tests
- `/src/__tests__/content/components/ArticleCard.test.tsx` - 16 tests

**Test Results**:
```
Test Files  9 passed (9)
Tests  155 passed (155)
Duration  ~1.5s
```

**Coverage Areas**:
- Store state management (keywords, clusters, briefs, articles, calendar, refresh)
- React Query hooks (queries and mutations)
- UI components (badges, meters, cards, empty states)
- Filter and action handlers
- Error states and loading states

---

### Shared Components Created

**Location**: `/src/components/content/shared/`
- `ContentStatusBadge.tsx` - Status indicator for all content types
- `IntentBadge.tsx` - Search intent visual indicator
- `PriorityBadge.tsx` - Keyword priority indicator
- `DifficultyMeter.tsx` - Visual difficulty bar
- `SEOScoreRing.tsx` - Circular SEO score visualization
- `EmptyContentState.tsx` - Reusable empty state component

---

### State Management

**Store**: `/src/stores/contentStore.ts`
- Keywords state with filters and selection
- Clusters state with active selection
- Briefs state management
- Articles state with pagination
- Calendar entries and month navigation
- Refresh tasks queue
- Generation progress tracking

**Hooks**: `/src/hooks/useContent.ts`
- 30+ React Query hooks for all CRUD operations
- Query key factory for cache management
- Optimistic update handlers
- Error toast integration

---

### API Client

**File**: `/src/lib/api/content.ts`
- `keywordApi` - Keyword CRUD and research
- `clusterApi` - Cluster management
- `briefApi` - Brief generation and management
- `articleApi` - Article lifecycle
- `calendarApi` - Calendar operations
- `refreshApi` - Refresh task management

**Endpoints**: `/src/lib/api/endpoints.ts`
- Added KEYWORDS, CLUSTERS, BRIEFS, ARTICLES, CALENDAR, REFRESH sections

---

### UI/UX Features

- Framer Motion animations on all pages
- Responsive design with mobile breakpoints
- Skeleton loading states
- Empty states with call-to-action
- Toast notifications for all actions
- Keyboard navigation support
- Accessibility (aria-labels, focus management)

---

## Module Completion Checklist

- [x] BE-090: Content Database Schema
- [x] BE-091: Keyword Research API
- [x] BE-092: Keyword Cluster API
- [x] BE-093: Content Brief API
- [x] BE-094: Article Content API
- [x] BE-095: AI Content Generation API
- [x] BE-096: Content Calendar API
- [x] BE-097: Content Refresh API
- [x] BE-098: SEO Analysis API
- [x] FE-090: Keyword Research Dashboard
- [x] FE-091: Content Strategy Planner
- [x] FE-092: Content Creation Studio
- [x] FE-093: Article Editor
- [x] FE-094: Content Calendar
- [x] FE-095: Content Library
- [x] FE-096: Content Refresh Queue
- [x] INT-040: Keyword Research Integration
- [x] INT-041: Content Generation Integration
- [x] INT-042: Content Publishing Integration
- [x] QA-040: Content Engine Test Suite (155 tests passing)

**MODULE STATUS: COMPLETE**
