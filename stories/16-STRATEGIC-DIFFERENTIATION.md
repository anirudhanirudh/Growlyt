# 16 - Strategic Differentiation: Competitive Moat Features

This document contains exhaustive implementation stories for MOD-16 (Strategic Differentiation). This module implements unique features that create competitive advantages and defensible market positioning against incumbents like HubSpot, SEMrush, and Jasper.

---

## MOD-16: Strategic Differentiation Engine

**Purpose**: Implement unique features that competitors cannot easily replicate, creating sustainable competitive advantages through vertical specialization, automation intelligence, ROI attribution, and network effects.

**Outcomes**:
- Industry-specific templates and content for vertical domination
- True content ROI tracking connecting articles to revenue
- Full autopilot mode for hands-off content marketing
- One-click competitor content stealing/improvement
- Agency partner program with white-labeling
- Freemium tier for viral growth
- Proprietary data moat from aggregated insights

**Screens**:
- Industry Setup Wizard
- Content ROI Dashboard
- Autopilot Configuration
- Competitor Steal Interface
- Agency Partner Portal
- White-Label Settings
- Industry Benchmarks Dashboard
- Free Tool Landing Pages

**APIs**:
- Industry Templates CRUD
- ROI Attribution Engine
- Autopilot Rules Engine
- Content Steal Generator
- Agency Management
- White-Label Configuration
- Benchmark Analytics
- Free Tools (Public)

**Entities**:
- IndustryVertical
- IndustryTemplate
- ContentROI
- ROIAttribution
- AutopilotConfig
- AutopilotRule
- ContentStealJob
- AgencyPartner
- AgencyClient
- WhiteLabelConfig
- IndustryBenchmark
- AggregatedInsight

**Dependencies**: MOD-01, MOD-02, MOD-05, MOD-06, MOD-07, MOD-08

**Non-Functional Notes**:
- ROI attribution must process within 1 hour of conversion
- Autopilot decisions must complete within 5 minutes
- Industry benchmarks updated weekly
- White-label assets cached at CDN edge

---

## Database Schema

```sql
-- Migration: V16__strategic_differentiation.sql

-- =====================================================
-- VERTICAL DOMINATION: Industry Templates
-- =====================================================

CREATE TYPE industry_type AS ENUM (
    'ACCOUNTING', 'LEGAL', 'REAL_ESTATE', 'SAAS', 'ECOMMERCE',
    'HEALTHCARE', 'FINANCE', 'MARKETING_AGENCY', 'CONSULTING',
    'MANUFACTURING', 'EDUCATION', 'NONPROFIT', 'OTHER'
);

-- Industry verticals configuration
CREATE TABLE industry_verticals (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    icon VARCHAR(100),
    is_active BOOLEAN DEFAULT TRUE,

    -- Default settings for this industry
    default_tone VARCHAR(50) DEFAULT 'professional', -- professional, casual, technical, friendly
    default_content_length INTEGER DEFAULT 1500,
    compliance_requirements JSONB DEFAULT '[]', -- ["HIPAA", "GDPR", "FINRA"]

    -- Industry-specific keywords seed
    seed_keywords JSONB DEFAULT '[]',
    seed_competitors JSONB DEFAULT '[]',

    -- Stats
    organization_count INTEGER DEFAULT 0,
    template_count INTEGER DEFAULT 0,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Industry-specific content templates
CREATE TABLE industry_templates (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    industry_id UUID NOT NULL REFERENCES industry_verticals(id) ON DELETE CASCADE,

    -- Template Info
    name VARCHAR(255) NOT NULL,
    description TEXT,
    template_type VARCHAR(50) NOT NULL, -- BLOG_POST, LANDING_PAGE, EMAIL, SOCIAL, CASE_STUDY

    -- Template Content
    title_template VARCHAR(500), -- "{{service}} for {{industry}} in {{year}}"
    outline_template JSONB NOT NULL, -- Structured outline with sections
    content_template TEXT, -- Full template with placeholders
    meta_title_template VARCHAR(200),
    meta_description_template VARCHAR(500),

    -- Variables
    variables JSONB DEFAULT '[]', -- [{name: "service", type: "text", required: true}]

    -- SEO
    target_keyword_pattern VARCHAR(255), -- "{{industry}} {{service}}"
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

-- Industry-specific keyword databases
CREATE TABLE industry_keywords (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    industry_id UUID NOT NULL REFERENCES industry_verticals(id) ON DELETE CASCADE,

    keyword VARCHAR(500) NOT NULL,
    search_volume INTEGER,
    keyword_difficulty INTEGER,
    cpc DECIMAL(10,2),

    -- Categorization
    intent VARCHAR(50), -- informational, transactional, navigational, commercial
    funnel_stage VARCHAR(50), -- awareness, consideration, decision
    content_type_suggestion VARCHAR(50),

    -- Seasonality
    seasonal_trend JSONB, -- {jan: 100, feb: 95, ...}

    is_verified BOOLEAN DEFAULT FALSE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(industry_id, keyword)
);

CREATE INDEX idx_industry_keywords_industry ON industry_keywords(industry_id);
CREATE INDEX idx_industry_keywords_volume ON industry_keywords(search_volume DESC);

-- =====================================================
-- CONTENT ROI TRACKER
-- =====================================================

-- Content ROI tracking
CREATE TABLE content_roi (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    article_id UUID NOT NULL REFERENCES articles(id) ON DELETE CASCADE,

    -- Costs
    creation_cost DECIMAL(10,2) DEFAULT 0, -- AI tokens + time estimate
    ai_cost DECIMAL(10,2) DEFAULT 0,
    time_spent_minutes INTEGER DEFAULT 0,
    estimated_hourly_rate DECIMAL(10,2) DEFAULT 50,

    -- Traffic Metrics (updated daily)
    total_pageviews INTEGER DEFAULT 0,
    unique_visitors INTEGER DEFAULT 0,
    avg_time_on_page INTEGER DEFAULT 0, -- seconds
    bounce_rate DECIMAL(5,2),

    -- Engagement
    scroll_depth_avg DECIMAL(5,2),
    social_shares INTEGER DEFAULT 0,
    comments INTEGER DEFAULT 0,
    backlinks_earned INTEGER DEFAULT 0,

    -- Lead Attribution
    leads_captured INTEGER DEFAULT 0,
    leads_value DECIMAL(12,2) DEFAULT 0, -- Estimated value based on avg deal size

    -- Revenue Attribution
    customers_converted INTEGER DEFAULT 0,
    revenue_attributed DECIMAL(12,2) DEFAULT 0,

    -- ROI Calculations
    total_cost DECIMAL(10,2) GENERATED ALWAYS AS (
        creation_cost + ai_cost + (time_spent_minutes / 60.0 * estimated_hourly_rate)
    ) STORED,
    roi_percentage DECIMAL(10,2), -- ((revenue - cost) / cost) * 100
    roi_multiplier DECIMAL(10,2), -- revenue / cost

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

-- ROI attribution events
CREATE TABLE roi_attribution_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    content_roi_id UUID NOT NULL REFERENCES content_roi(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Event Type
    event_type VARCHAR(50) NOT NULL, -- PAGEVIEW, LEAD_CAPTURE, CONVERSION, REVENUE

    -- Related Entities
    lead_id UUID REFERENCES leads(id),
    session_id VARCHAR(255),

    -- Attribution Model
    attribution_model VARCHAR(50) DEFAULT 'first_touch', -- first_touch, last_touch, linear, time_decay
    attribution_weight DECIMAL(5,4) DEFAULT 1.0, -- 0.0 to 1.0

    -- Value
    attributed_value DECIMAL(12,2) DEFAULT 0,

    -- Context
    event_data JSONB DEFAULT '{}',

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_roi_attribution_content ON roi_attribution_events(content_roi_id);
CREATE INDEX idx_roi_attribution_lead ON roi_attribution_events(lead_id);
CREATE INDEX idx_roi_attribution_type ON roi_attribution_events(event_type);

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
    keyword_source VARCHAR(50) DEFAULT 'gaps', -- gaps, trending, manual
    min_search_volume INTEGER DEFAULT 100,
    max_keyword_difficulty INTEGER DEFAULT 50,
    exclude_keywords TEXT[],

    -- Quality Gates
    min_seo_score INTEGER DEFAULT 75,
    require_human_review BOOLEAN DEFAULT TRUE,
    auto_publish_threshold INTEGER DEFAULT 85, -- Auto-publish if SEO score >= this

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
    monthly_budget_tokens INTEGER, -- AI token budget
    monthly_budget_dollars DECIMAL(10,2),

    -- Stats
    articles_generated INTEGER DEFAULT 0,
    articles_published INTEGER DEFAULT 0,
    tokens_used INTEGER DEFAULT 0,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(organization_id)
);

-- Autopilot rules for conditional logic
CREATE TABLE autopilot_rules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    autopilot_config_id UUID NOT NULL REFERENCES autopilot_configs(id) ON DELETE CASCADE,

    name VARCHAR(255) NOT NULL,
    description TEXT,

    -- Condition
    condition_type VARCHAR(50) NOT NULL, -- KEYWORD_GAP, COMPETITOR_CONTENT, TRENDING, SEASONAL
    condition_config JSONB NOT NULL,

    -- Action
    action_type VARCHAR(50) NOT NULL, -- GENERATE_ARTICLE, GENERATE_BRIEF, ALERT, SKIP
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

-- Autopilot execution log
CREATE TABLE autopilot_executions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    autopilot_config_id UUID NOT NULL REFERENCES autopilot_configs(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Execution Info
    execution_type VARCHAR(50) NOT NULL, -- SCHEDULED, MANUAL, RULE_TRIGGERED
    triggered_by_rule_id UUID REFERENCES autopilot_rules(id),

    -- Input
    selected_keyword VARCHAR(500),
    keyword_source VARCHAR(100),

    -- Output
    article_id UUID REFERENCES articles(id),
    brief_id UUID REFERENCES content_briefs(id),

    -- Result
    status VARCHAR(50) NOT NULL, -- PENDING, RUNNING, COMPLETED, FAILED, SKIPPED
    result_message TEXT,

    -- Metrics
    tokens_used INTEGER,
    execution_time_ms INTEGER,
    seo_score_achieved INTEGER,

    -- Quality Gate Results
    quality_checks JSONB DEFAULT '{}', -- {seo_score: 82, passed: true, ...}
    was_auto_published BOOLEAN DEFAULT FALSE,

    started_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    completed_at TIMESTAMP WITH TIME ZONE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_autopilot_executions_config ON autopilot_executions(autopilot_config_id);
CREATE INDEX idx_autopilot_executions_status ON autopilot_executions(status);
CREATE INDEX idx_autopilot_executions_date ON autopilot_executions(created_at DESC);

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
    source_position INTEGER, -- Their ranking position
    source_estimated_traffic INTEGER,

    -- Generation Settings
    improvement_strategy VARCHAR(50) DEFAULT 'comprehensive', -- comprehensive, updated, different_angle
    target_word_count INTEGER,
    additional_sections JSONB DEFAULT '[]',
    include_statistics BOOLEAN DEFAULT TRUE,
    include_examples BOOLEAN DEFAULT TRUE,
    update_year_references BOOLEAN DEFAULT TRUE,

    -- Output
    generated_article_id UUID REFERENCES articles(id),
    generated_brief_id UUID REFERENCES content_briefs(id),

    -- Improvements Made
    improvements JSONB DEFAULT '{}', -- {word_count_increase: 800, new_sections: 3, ...}

    -- Status
    status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, ANALYZING, GENERATING, COMPLETED, FAILED
    status_message TEXT,

    -- Quality
    our_seo_score INTEGER,
    their_seo_score INTEGER,
    improvement_score INTEGER, -- Our score - their score

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    completed_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_content_steal_org ON content_steal_jobs(organization_id);
CREATE INDEX idx_content_steal_competitor ON content_steal_jobs(competitor_id);
CREATE INDEX idx_content_steal_status ON content_steal_jobs(status);

-- =====================================================
-- AGENCY PARTNER PROGRAM
-- =====================================================

CREATE TYPE agency_tier AS ENUM ('STARTER', 'PROFESSIONAL', 'PREMIUM', 'ENTERPRISE');
CREATE TYPE commission_type AS ENUM ('PERCENTAGE', 'FLAT');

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
    tier agency_tier DEFAULT 'STARTER',
    commission_type commission_type DEFAULT 'PERCENTAGE',
    commission_rate DECIMAL(5,2) DEFAULT 30, -- 30% revenue share

    -- White Label Settings
    white_label_enabled BOOLEAN DEFAULT FALSE,
    white_label_config_id UUID,

    -- Limits
    max_clients INTEGER DEFAULT 10,

    -- Payment
    payment_method VARCHAR(50), -- STRIPE, PAYPAL, BANK_TRANSFER
    payment_details JSONB DEFAULT '{}',

    -- Stats
    total_clients INTEGER DEFAULT 0,
    total_revenue_generated DECIMAL(12,2) DEFAULT 0,
    total_commission_earned DECIMAL(12,2) DEFAULT 0,
    total_commission_paid DECIMAL(12,2) DEFAULT 0,

    -- Status
    status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, APPROVED, ACTIVE, SUSPENDED, TERMINATED
    approved_at TIMESTAMP WITH TIME ZONE,
    approved_by UUID REFERENCES users(id),

    -- Auth
    user_id UUID REFERENCES users(id), -- Agency portal login

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_agency_partners_email ON agency_partners(email);
CREATE INDEX idx_agency_partners_status ON agency_partners(status);
CREATE INDEX idx_agency_partners_tier ON agency_partners(tier);

-- Agency clients (organizations managed by agency)
CREATE TABLE agency_clients (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    agency_id UUID NOT NULL REFERENCES agency_partners(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Relationship
    added_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    added_by UUID REFERENCES users(id),

    -- Client's Plan (set by agency)
    plan_override VARCHAR(50), -- If agency wants to give client different plan

    -- Revenue Tracking
    monthly_revenue DECIMAL(10,2) DEFAULT 0,
    total_revenue DECIMAL(12,2) DEFAULT 0,
    commission_rate_override DECIMAL(5,2), -- Override agency default if set

    -- Status
    status VARCHAR(50) DEFAULT 'ACTIVE', -- ACTIVE, PAUSED, CHURNED
    churned_at TIMESTAMP WITH TIME ZONE,
    churn_reason TEXT,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(agency_id, organization_id)
);

CREATE INDEX idx_agency_clients_agency ON agency_clients(agency_id);
CREATE INDEX idx_agency_clients_org ON agency_clients(organization_id);

-- Agency commission payouts
CREATE TABLE agency_commissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    agency_id UUID NOT NULL REFERENCES agency_partners(id) ON DELETE CASCADE,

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
    status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, APPROVED, PAID, FAILED
    paid_at TIMESTAMP WITH TIME ZONE,
    payment_reference VARCHAR(255),
    payment_method VARCHAR(50),

    -- Details
    client_breakdown JSONB DEFAULT '[]', -- [{client_id, revenue, commission}]

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_agency_commissions_agency ON agency_commissions(agency_id);
CREATE INDEX idx_agency_commissions_status ON agency_commissions(status);
CREATE INDEX idx_agency_commissions_period ON agency_commissions(period_start);

-- =====================================================
-- WHITE LABEL CONFIGURATION
-- =====================================================

-- White label configurations
CREATE TABLE white_label_configs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    agency_id UUID REFERENCES agency_partners(id) ON DELETE CASCADE,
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

CREATE INDEX idx_white_label_agency ON white_label_configs(agency_id);
CREATE INDEX idx_white_label_domain ON white_label_configs(custom_domain);

-- =====================================================
-- DATA MOAT: Industry Benchmarks
-- =====================================================

-- Aggregated industry benchmarks
CREATE TABLE industry_benchmarks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    industry_id UUID NOT NULL REFERENCES industry_verticals(id) ON DELETE CASCADE,

    -- Time Period
    period_type VARCHAR(20) NOT NULL, -- WEEKLY, MONTHLY, QUARTERLY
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
    top_content_types JSONB, -- [{type: "how_to", percentage: 35}]
    top_keywords JSONB, -- [{keyword: "...", avg_traffic: 1000}]
    top_word_count_range JSONB, -- {min: 1500, max: 2500, avg_performance: 85}

    -- Competitor Insights
    avg_competitor_content_velocity DECIMAL(5,2),
    avg_competitor_domain_authority INTEGER,

    -- Sample Size
    organizations_sampled INTEGER,
    articles_sampled INTEGER,

    calculated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(industry_id, period_type, period_start)
);

CREATE INDEX idx_industry_benchmarks_industry ON industry_benchmarks(industry_id);
CREATE INDEX idx_industry_benchmarks_period ON industry_benchmarks(period_start DESC);

-- Aggregated insights (anonymized cross-customer learnings)
CREATE TABLE aggregated_insights (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    -- Categorization
    insight_type VARCHAR(50) NOT NULL, -- CONTENT, KEYWORD, TIMING, ENGAGEMENT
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
    confidence_level DECIMAL(5,4), -- 0.0 to 1.0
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

-- =====================================================
-- FREE TIER / FREEMIUM TOOLS
-- =====================================================

-- Free tool usage tracking
CREATE TABLE free_tool_usage (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    -- Tool Info
    tool_type VARCHAR(50) NOT NULL, -- SEO_AUDIT, CONTENT_GRADER, HEADLINE_ANALYZER, KEYWORD_CHECKER

    -- User (anonymous or registered)
    session_id VARCHAR(255),
    user_id UUID REFERENCES users(id),
    email VARCHAR(255), -- Captured for lead gen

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
    utm_campaign VARCHAR(255),

    ip_address INET,
    user_agent TEXT,
    country VARCHAR(100),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_free_tool_usage_tool ON free_tool_usage(tool_type);
CREATE INDEX idx_free_tool_usage_email ON free_tool_usage(email);
CREATE INDEX idx_free_tool_usage_date ON free_tool_usage(created_at DESC);

-- =====================================================
-- TRIGGERS
-- =====================================================

CREATE TRIGGER update_industry_verticals_timestamp
    BEFORE UPDATE ON industry_verticals
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_industry_templates_timestamp
    BEFORE UPDATE ON industry_templates
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_content_roi_timestamp
    BEFORE UPDATE ON content_roi
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_autopilot_configs_timestamp
    BEFORE UPDATE ON autopilot_configs
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_agency_partners_timestamp
    BEFORE UPDATE ON agency_partners
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_white_label_configs_timestamp
    BEFORE UPDATE ON white_label_configs
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
```

---

## API Specifications

### Industry Templates API

#### Get Industry Verticals
**Endpoint**: `GET /api/v1/industries`
**Auth**: Public (list), Bearer Token (details)
**Description**: Get available industry verticals

**Response (200)**:
```json
{
  "items": [
    {
      "id": "uuid",
      "code": "accounting",
      "name": "Accounting & Bookkeeping",
      "description": "Templates optimized for accounting firms, CPAs, and bookkeeping services",
      "icon": "calculator",
      "templateCount": 24,
      "organizationCount": 156
    }
  ]
}
```

#### Get Industry Templates
**Endpoint**: `GET /api/v1/industries/{industryId}/templates`
**Auth**: Bearer Token
**Description**: Get templates for an industry

**Response (200)**:
```json
{
  "items": [
    {
      "id": "uuid",
      "name": "Tax Season Guide",
      "description": "Comprehensive tax preparation guide for small businesses",
      "templateType": "BLOG_POST",
      "suggestedWordCount": 2500,
      "variables": [
        {"name": "year", "type": "year", "required": true},
        {"name": "business_type", "type": "select", "options": ["LLC", "S-Corp", "C-Corp"]}
      ],
      "usageCount": 234,
      "avgSeoScore": 87,
      "avgTrafficGenerated": 1250
    }
  ]
}
```

#### Use Template
**Endpoint**: `POST /api/v1/industries/{industryId}/templates/{templateId}/use`
**Auth**: Bearer Token
**Description**: Generate content brief from template

**Request Body**:
```json
{
  "variables": {
    "year": "2024",
    "business_type": "LLC"
  },
  "customizations": {
    "targetWordCount": 3000,
    "includeLocalKeywords": true,
    "location": "California"
  }
}
```

**Response (201)**:
```json
{
  "briefId": "uuid",
  "title": "2024 Tax Guide for LLC Owners in California",
  "outline": [...],
  "targetKeyword": "llc tax guide 2024",
  "message": "Brief created from template. Ready for content generation."
}
```

---

### Content ROI API

#### Get Content ROI Dashboard
**Endpoint**: `GET /api/v1/organizations/{orgId}/roi/dashboard`
**Auth**: Bearer Token
**Description**: Get ROI overview for all content

**Response (200)**:
```json
{
  "summary": {
    "totalArticles": 45,
    "totalInvestment": 4250.00,
    "totalRevenue": 28500.00,
    "overallROI": 570.59,
    "avgROIMultiplier": 6.7,
    "totalLeads": 156,
    "totalConversions": 23
  },
  "topPerformers": [
    {
      "articleId": "uuid",
      "title": "Complete Guide to Small Business Taxes",
      "cost": 85.00,
      "revenue": 4500.00,
      "roiMultiplier": 52.9,
      "leads": 23,
      "conversions": 3
    }
  ],
  "underperformers": [...],
  "recentAttributions": [
    {
      "date": "2024-01-15",
      "articleTitle": "Tax Deductions Guide",
      "eventType": "CONVERSION",
      "value": 1500.00
    }
  ],
  "roiByMonth": [
    {"month": "2024-01", "investment": 450, "revenue": 2800, "roi": 522}
  ]
}
```

#### Get Article ROI
**Endpoint**: `GET /api/v1/organizations/{orgId}/roi/articles/{articleId}`
**Auth**: Bearer Token
**Description**: Get detailed ROI for specific article

**Response (200)**:
```json
{
  "articleId": "uuid",
  "title": "Complete Guide to Small Business Taxes",
  "publishedAt": "2024-01-01T00:00:00Z",
  "costs": {
    "aiTokens": 25.00,
    "estimatedTime": 45,
    "estimatedHourlyRate": 50.00,
    "totalCost": 62.50
  },
  "traffic": {
    "totalPageviews": 12500,
    "uniqueVisitors": 8200,
    "avgTimeOnPage": 245,
    "bounceRate": 42.5
  },
  "engagement": {
    "socialShares": 89,
    "comments": 12,
    "backlinksEarned": 7
  },
  "conversions": {
    "leadsCapture": 23,
    "leadsValue": 2300.00,
    "customersConverted": 3,
    "revenueAttributed": 4500.00
  },
  "roi": {
    "totalCost": 62.50,
    "totalRevenue": 4500.00,
    "roiPercentage": 7100.00,
    "roiMultiplier": 72.0,
    "daysToFirstLead": 3,
    "daysToFirstConversion": 18
  },
  "attributionEvents": [
    {
      "date": "2024-01-04",
      "type": "LEAD_CAPTURE",
      "leadEmail": "j***@example.com",
      "value": 100.00
    },
    {
      "date": "2024-01-19",
      "type": "CONVERSION",
      "leadEmail": "j***@example.com",
      "value": 1500.00
    }
  ]
}
```

---

### Autopilot API

#### Get Autopilot Config
**Endpoint**: `GET /api/v1/organizations/{orgId}/autopilot`
**Auth**: Bearer Token
**Description**: Get autopilot configuration

**Response (200)**:
```json
{
  "id": "uuid",
  "isEnabled": true,
  "settings": {
    "targetArticlesPerMonth": 8,
    "contentTypes": ["BLOG_POST", "HOW_TO"],
    "tone": "professional",
    "minWordCount": 1500,
    "maxWordCount": 2500
  },
  "keywordSelection": {
    "source": "gaps",
    "minSearchVolume": 200,
    "maxKeywordDifficulty": 45,
    "excludeKeywords": ["competitor-name"]
  },
  "qualityGates": {
    "minSeoScore": 75,
    "requireHumanReview": true,
    "autoPublishThreshold": 85
  },
  "scheduling": {
    "preferredDays": ["TUESDAY", "THURSDAY"],
    "preferredTime": "09:00",
    "timezone": "America/New_York"
  },
  "stats": {
    "articlesGenerated": 24,
    "articlesPublished": 22,
    "avgSeoScore": 82,
    "tokensUsed": 125000
  }
}
```

#### Update Autopilot Config
**Endpoint**: `PUT /api/v1/organizations/{orgId}/autopilot`
**Auth**: Bearer Token (Admin)
**Description**: Update autopilot configuration

**Request Body**:
```json
{
  "isEnabled": true,
  "targetArticlesPerMonth": 12,
  "minSeoScore": 80,
  "autoPublishThreshold": 90,
  "requireHumanReview": false
}
```

#### Get Autopilot Rules
**Endpoint**: `GET /api/v1/organizations/{orgId}/autopilot/rules`
**Auth**: Bearer Token
**Description**: Get conditional rules for autopilot

#### Create Autopilot Rule
**Endpoint**: `POST /api/v1/organizations/{orgId}/autopilot/rules`
**Auth**: Bearer Token (Admin)
**Description**: Create new autopilot rule

**Request Body**:
```json
{
  "name": "Competitor New Content Response",
  "description": "Generate article when competitor publishes on our target keywords",
  "conditionType": "COMPETITOR_CONTENT",
  "conditionConfig": {
    "competitorIds": ["uuid1", "uuid2"],
    "keywordOverlap": true,
    "minSearchVolume": 500
  },
  "actionType": "GENERATE_ARTICLE",
  "actionConfig": {
    "strategy": "better_than_competitor",
    "additionalWordCount": 500,
    "priority": "high"
  },
  "priority": 10
}
```

#### Get Autopilot Executions
**Endpoint**: `GET /api/v1/organizations/{orgId}/autopilot/executions`
**Auth**: Bearer Token
**Description**: Get autopilot execution history

---

### Competitor Steal API

#### Analyze Competitor Content
**Endpoint**: `POST /api/v1/organizations/{orgId}/steal/analyze`
**Auth**: Bearer Token
**Description**: Analyze competitor content for stealing opportunity

**Request Body**:
```json
{
  "sourceUrl": "https://competitor.com/tax-guide",
  "competitorId": "uuid"
}
```

**Response (200)**:
```json
{
  "analysis": {
    "title": "Small Business Tax Guide 2023",
    "wordCount": 2100,
    "headingsCount": 12,
    "publishDate": "2023-03-15",
    "estimatedTraffic": 5000,
    "rankingPosition": 2,
    "seoScore": 78
  },
  "opportunities": {
    "outdatedInfo": true,
    "missingTopics": ["2024 tax changes", "State-specific deductions", "Quarterly payments"],
    "weakSections": ["Examples", "Calculations"],
    "improvementPotential": 85
  },
  "recommendation": {
    "targetWordCount": 3500,
    "newSectionsToAdd": 5,
    "estimatedTimeToOutrank": "4-8 weeks",
    "difficultyScore": "Medium"
  }
}
```

#### Execute Content Steal
**Endpoint**: `POST /api/v1/organizations/{orgId}/steal/execute`
**Auth**: Bearer Token
**Description**: Generate improved content based on competitor analysis

**Request Body**:
```json
{
  "sourceUrl": "https://competitor.com/tax-guide",
  "competitorId": "uuid",
  "strategy": "comprehensive",
  "targetWordCount": 3500,
  "additionalSections": [
    "2024 Tax Law Changes",
    "State-by-State Breakdown",
    "Interactive Tax Calculator Guide"
  ],
  "updateYearReferences": true,
  "generateBrief": true,
  "autoGenerate": false
}
```

**Response (202)**:
```json
{
  "jobId": "uuid",
  "status": "ANALYZING",
  "message": "Content steal job started. You'll be notified when complete.",
  "estimatedCompletionMinutes": 15
}
```

#### Get Steal Job Status
**Endpoint**: `GET /api/v1/organizations/{orgId}/steal/jobs/{jobId}`
**Auth**: Bearer Token
**Description**: Get status of content steal job

---

### Agency Partner API

#### Apply for Partnership
**Endpoint**: `POST /api/v1/agency/apply`
**Auth**: Public
**Description**: Submit agency partner application

**Request Body**:
```json
{
  "companyName": "Growth Marketing Agency",
  "contactName": "John Smith",
  "email": "john@growthagency.com",
  "phone": "+1-555-123-4567",
  "website": "https://growthagency.com",
  "estimatedClients": 25,
  "currentTools": ["HubSpot", "SEMrush"],
  "whyPartner": "Looking to offer content marketing services to our clients..."
}
```

#### Get Agency Dashboard
**Endpoint**: `GET /api/v1/agency/dashboard`
**Auth**: Bearer Token (Agency)
**Description**: Get agency partner dashboard

**Response (200)**:
```json
{
  "agency": {
    "id": "uuid",
    "companyName": "Growth Marketing Agency",
    "tier": "PROFESSIONAL",
    "commissionRate": 30
  },
  "stats": {
    "totalClients": 15,
    "activeClients": 14,
    "totalRevenueGenerated": 45000.00,
    "commissionEarned": 13500.00,
    "commissionPending": 2250.00
  },
  "clients": [
    {
      "id": "uuid",
      "organizationName": "ABC Accounting",
      "monthlyRevenue": 199.00,
      "status": "ACTIVE",
      "addedAt": "2024-01-01"
    }
  ],
  "recentCommissions": [
    {
      "period": "January 2024",
      "grossRevenue": 2985.00,
      "commissionAmount": 895.50,
      "status": "PAID"
    }
  ]
}
```

#### Add Client
**Endpoint**: `POST /api/v1/agency/clients`
**Auth**: Bearer Token (Agency)
**Description**: Add new client under agency

**Request Body**:
```json
{
  "organizationName": "New Client Corp",
  "adminEmail": "admin@newclient.com",
  "adminName": "Jane Doe",
  "plan": "GROWTH",
  "industry": "accounting"
}
```

#### Configure White Label
**Endpoint**: `PUT /api/v1/agency/white-label`
**Auth**: Bearer Token (Agency)
**Description**: Configure white label settings

**Request Body**:
```json
{
  "brandName": "GrowthSuite",
  "logoUrl": "https://cdn.example.com/logo.png",
  "primaryColor": "#2563EB",
  "secondaryColor": "#059669",
  "customDomain": "app.growthsuite.io",
  "emailFromName": "GrowthSuite",
  "emailFromAddress": "noreply@growthsuite.io",
  "hidePoweredBy": true
}
```

---

### Free Tools API (Public)

#### SEO Audit Tool
**Endpoint**: `POST /api/v1/tools/seo-audit`
**Auth**: Public
**Description**: Free SEO audit tool

**Request Body**:
```json
{
  "url": "https://example.com/blog-post",
  "email": "user@example.com"
}
```

**Response (200)**:
```json
{
  "score": 72,
  "summary": {
    "title": "Your SEO Score: 72/100",
    "message": "Good foundation but room for improvement"
  },
  "highlights": [
    {"type": "positive", "message": "Good keyword density"},
    {"type": "warning", "message": "Meta description too short"},
    {"type": "negative", "message": "Missing alt tags on 3 images"}
  ],
  "fullReportAvailable": true,
  "ctaMessage": "Get detailed recommendations and fix issues automatically",
  "ctaUrl": "/signup?ref=seo-audit"
}
```

#### Content Grader Tool
**Endpoint**: `POST /api/v1/tools/content-grader`
**Auth**: Public
**Description**: Free content grading tool

#### Headline Analyzer Tool
**Endpoint**: `POST /api/v1/tools/headline-analyzer`
**Auth**: Public
**Description**: Free headline analysis tool

---

### Industry Benchmarks API

#### Get Industry Benchmarks
**Endpoint**: `GET /api/v1/organizations/{orgId}/benchmarks`
**Auth**: Bearer Token
**Description**: Get industry benchmarks for comparison

**Response (200)**:
```json
{
  "industry": "Accounting",
  "period": "Q4 2024",
  "yourMetrics": {
    "avgArticleWordCount": 1800,
    "articlesPerMonth": 6,
    "avgSeoScore": 78,
    "avgTrafficPerArticle": 450,
    "avgLeadsPerArticle": 2.1
  },
  "industryBenchmarks": {
    "avgArticleWordCount": 2200,
    "articlesPerMonth": 8,
    "avgSeoScore": 82,
    "avgTrafficPerArticle": 680,
    "avgLeadsPerArticle": 3.4
  },
  "comparison": {
    "wordCount": {"diff": -400, "percentile": 35},
    "frequency": {"diff": -2, "percentile": 42},
    "seoScore": {"diff": -4, "percentile": 48},
    "traffic": {"diff": -230, "percentile": 38},
    "leads": {"diff": -1.3, "percentile": 40}
  },
  "recommendations": [
    "Increase article length by 400 words to match top performers",
    "Publish 2 more articles per month to improve visibility",
    "Focus on long-tail keywords with lower competition"
  ],
  "topPerformingContentTypes": [
    {"type": "how_to_guide", "percentage": 35, "avgTraffic": 1200},
    {"type": "tax_guide", "percentage": 28, "avgTraffic": 980}
  ]
}
```

---

## Story Breakdown

### BE-180: Industry Verticals & Templates Service
**Goal**: Implement industry-specific templates system

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/industries` | GET | Public | List industries |
| `/api/v1/industries/{id}` | GET | Viewer+ | Get industry details |
| `/api/v1/industries/{id}/templates` | GET | Viewer+ | List templates |
| `/api/v1/industries/{id}/templates/{tid}/use` | POST | Editor+ | Use template |
| `/api/v1/industries/{id}/keywords` | GET | Viewer+ | Get seed keywords |

**Business Rules**:
- Organization's industry set during onboarding
- Templates personalized with variables
- Track template usage and performance
- Auto-suggest templates based on content gaps
- Seed keywords provided per industry

**Acceptance Criteria**:
- [x] Industries list loads with template counts
- [x] Templates filterable by type
- [x] Template usage creates content brief
- [x] Variables properly substituted
- [x] Performance metrics tracked

**Implemented Files**:
- `growlyt-backend/src/main/java/com/growlyt/module/differentiation/service/IndustryService.java`
- `growlyt-backend/src/main/java/com/growlyt/module/differentiation/controller/IndustryController.java`

---

### BE-181: Content ROI Attribution Engine
**Goal**: Track content investment to revenue

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/organizations/{orgId}/roi/dashboard` | GET | Viewer+ | ROI overview |
| `/api/v1/organizations/{orgId}/roi/articles/{id}` | GET | Viewer+ | Article ROI |
| `/api/v1/organizations/{orgId}/roi/calculate` | POST | Admin | Force recalculation |

**Business Rules**:
- Cost = AI tokens + (time * hourly rate)
- Attribution models: first-touch, last-touch, linear, time-decay
- Connect via lead → customer conversion events
- Daily recalculation of traffic metrics
- Real-time attribution event recording

**Background Jobs**:
- `ROICalculationJob` - Daily aggregation
- `AttributionEventProcessor` - Real-time event processing

**Acceptance Criteria**:
- [x] Costs accurately calculated
- [x] Lead attribution tracked correctly
- [x] Revenue attribution via conversions
- [x] ROI multiplier calculated
- [x] Time-to-value metrics accurate

**Implemented Files**:
- `growlyt-backend/src/main/java/com/growlyt/module/differentiation/service/ContentRoiService.java`
- `growlyt-backend/src/main/java/com/growlyt/module/differentiation/controller/ContentRoiController.java`

---

### BE-182: Autopilot Engine
**Goal**: Implement hands-off content automation

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/organizations/{orgId}/autopilot` | GET | Viewer+ | Get config |
| `/api/v1/organizations/{orgId}/autopilot` | PUT | Admin | Update config |
| `/api/v1/organizations/{orgId}/autopilot/rules` | GET/POST | Admin | Manage rules |
| `/api/v1/organizations/{orgId}/autopilot/executions` | GET | Viewer+ | Execution history |
| `/api/v1/organizations/{orgId}/autopilot/trigger` | POST | Admin | Manual trigger |

**Business Rules**:
- Select keywords from gaps, trending, or manual list
- Quality gates must pass before publish
- Human review optional based on config
- Auto-publish if score >= threshold
- Respect token/budget limits

**Background Jobs**:
- `AutopilotSchedulerJob` - Check and execute autopilot (hourly)
- `AutopilotRuleEvaluator` - Evaluate conditional rules

**Acceptance Criteria**:
- [x] Autopilot generates content on schedule
- [x] Quality gates properly enforced
- [x] Auto-publish works when enabled
- [x] Rules trigger correct actions
- [x] Budget limits respected

**Implemented Files**:
- `growlyt-backend/src/main/java/com/growlyt/module/differentiation/service/AutopilotService.java`
- `growlyt-backend/src/main/java/com/growlyt/module/differentiation/controller/AutopilotController.java`

---

### BE-183: Competitor Steal Service
**Goal**: One-click competitor content improvement

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/organizations/{orgId}/steal/analyze` | POST | Editor+ | Analyze source |
| `/api/v1/organizations/{orgId}/steal/execute` | POST | Editor+ | Execute steal |
| `/api/v1/organizations/{orgId}/steal/jobs/{id}` | GET | Viewer+ | Get job status |
| `/api/v1/organizations/{orgId}/steal/jobs` | GET | Viewer+ | List jobs |

**Business Rules**:
- Scrape and analyze competitor content
- Identify improvement opportunities
- Generate superior content outline
- Update outdated information
- Add missing sections
- Maintain originality (no plagiarism)

**AI Integration**:
- Content analysis for gaps
- Outline generation with improvements
- Year/date reference updates
- Additional section suggestions

**Acceptance Criteria**:
- [x] URL analysis extracts key metrics
- [x] Improvement opportunities identified
- [x] Generated content is original
- [x] Year references updated
- [x] Quality superior to source

**Implemented Files**:
- `growlyt-backend/src/main/java/com/growlyt/module/differentiation/service/CompetitorStealService.java`
- `growlyt-backend/src/main/java/com/growlyt/module/differentiation/controller/CompetitorStealController.java`

---

### BE-184: Agency Partner Service
**Goal**: Implement agency partnership program

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/agency/apply` | POST | Public | Submit application |
| `/api/v1/agency/dashboard` | GET | Agency | Agency dashboard |
| `/api/v1/agency/clients` | GET/POST | Agency | Manage clients |
| `/api/v1/agency/clients/{id}` | GET/PUT/DELETE | Agency | Client operations |
| `/api/v1/agency/commissions` | GET | Agency | Commission history |
| `/api/v1/agency/white-label` | GET/PUT | Agency | White label config |

**Business Rules**:
- Application requires approval
- Commission calculated monthly
- 30% revenue share default
- White label optional upgrade
- Client limits by tier

**Acceptance Criteria**:
- [x] Application submission works
- [x] Client management functional
- [x] Commission calculation accurate
- [x] White label configuration applies
- [x] Tier limits enforced

**Implemented Files**:
- `growlyt-backend/src/main/java/com/growlyt/module/differentiation/service/AgencyPartnerService.java`
- `growlyt-backend/src/main/java/com/growlyt/module/differentiation/controller/AgencyPartnerController.java`

---

### BE-185: White Label Configuration
**Goal**: Full white-labeling for agencies

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/agency/white-label` | GET | Agency | Get config |
| `/api/v1/agency/white-label` | PUT | Agency | Update config |
| `/api/v1/agency/white-label/domain/verify` | POST | Agency | Verify domain |
| `/api/v1/agency/white-label/preview` | GET | Agency | Preview mode |

**Business Rules**:
- Custom domain requires DNS verification
- SSL auto-provisioned via Let's Encrypt
- Branding applied across all pages
- Email sender customizable
- "Powered by" removable

**Acceptance Criteria**:
- [x] Logo/colors apply correctly
- [x] Custom domain works
- [x] SSL provisioned automatically
- [x] Emails use custom sender
- [x] Powered by hideable

**Implemented Files**:
- `growlyt-backend/src/main/java/com/growlyt/module/differentiation/service/WhiteLabelService.java`
- `growlyt-backend/src/main/java/com/growlyt/module/differentiation/controller/WhiteLabelController.java`

---

### BE-186: Industry Benchmarks Service
**Goal**: Provide competitive benchmarks from aggregated data

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/organizations/{orgId}/benchmarks` | GET | Viewer+ | Get benchmarks |
| `/api/v1/organizations/{orgId}/benchmarks/compare` | GET | Viewer+ | Detailed comparison |

**Business Rules**:
- Aggregate anonymized data weekly
- Minimum sample size for statistical validity
- Percentile ranking within industry
- Actionable recommendations generated
- Data never includes PII

**Background Jobs**:
- `BenchmarkAggregationJob` - Weekly aggregation
- `InsightGenerationJob` - Monthly insight generation

**Acceptance Criteria**:
- [x] Benchmarks calculated accurately
- [x] Percentile rankings correct
- [x] Recommendations actionable
- [x] Data properly anonymized
- [x] Sample size requirements met

**Implemented Files**:
- `growlyt-backend/src/main/java/com/growlyt/module/differentiation/service/IndustryBenchmarkService.java`
- `growlyt-backend/src/main/java/com/growlyt/module/differentiation/controller/IndustryBenchmarkController.java`

---

### BE-187: Free Tools Service
**Goal**: Public tools for lead generation

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/tools/seo-audit` | POST | Public | SEO audit |
| `/api/v1/tools/content-grader` | POST | Public | Grade content |
| `/api/v1/tools/headline-analyzer` | POST | Public | Analyze headline |
| `/api/v1/tools/keyword-checker` | POST | Public | Check keyword |

**Business Rules**:
- Limited results for free tier
- Email capture for full results
- Rate limit by IP (5/hour)
- Track conversion to signup
- UTM tracking for attribution

**Acceptance Criteria**:
- [x] Tools return valid results
- [x] Email capture works
- [x] Rate limiting enforced
- [x] Conversion tracking works
- [x] Full results require signup

**Implemented Files**:
- `growlyt-backend/src/main/java/com/growlyt/module/differentiation/service/FreeToolsService.java`
- `growlyt-backend/src/main/java/com/growlyt/module/differentiation/controller/FreeToolsController.java`

---

### FE-180: Industry Setup Wizard
**Goal**: Industry selection and template browsing during onboarding

**Wireframe**:
```
+------------------------------------------------------------------+
| What industry are you in?                                         |
+------------------------------------------------------------------+
| Select your industry to get personalized templates and insights   |
+------------------------------------------------------------------+
| [Icon] Accounting &    | [Icon] Real Estate   | [Icon] SaaS      |
|        Bookkeeping     |                      |                  |
|        24 templates    |        18 templates  |        32 templates|
+------------------------------------------------------------------+
| [Icon] E-commerce      | [Icon] Legal         | [Icon] Healthcare|
|        28 templates    |        15 templates  |        20 templates|
+------------------------------------------------------------------+
| [Icon] Marketing       | [Icon] Finance       | [Icon] Other     |
|        Agency          |                      |                  |
+------------------------------------------------------------------+
| [Continue]                                                        |
+------------------------------------------------------------------+
```

**Components**:
- Industry selection cards with icons
- Template preview on hover
- Search/filter industries
- "Other" option with manual input

**Acceptance Criteria**:
- [x] All industries displayed
- [x] Selection persists to organization
- [x] Templates loaded for industry
- [x] Other option works

**Implemented Files**:
- `growlyt-frontend/src/app/onboarding/industry/page.tsx`
- `growlyt-frontend/src/components/differentiation/industry-selector.tsx`

---

### FE-181: Content ROI Dashboard
**Goal**: Visualize content investment vs returns

**Wireframe**:
```
+------------------------------------------------------------------+
| Content ROI Dashboard                                             |
+------------------------------------------------------------------+
| Summary                                                           |
| +------------+ +------------+ +------------+ +------------+       |
| | Investment | | Revenue    | | ROI        | | Avg ROI    |       |
| | $4,250     | | $28,500    | | +570%      | | 6.7x       |       |
| +------------+ +------------+ +------------+ +------------+       |
+------------------------------------------------------------------+
| ROI Over Time                                    [3M] [6M] [12M] |
| [Line chart showing investment vs revenue over time]              |
+------------------------------------------------------------------+
| Top Performers                          | Underperformers        |
| +------------------------------------+ | +---------------------+ |
| | Tax Guide 2024        | 52.9x ROI  | | | Blog Post A | -$45  | |
| | Cost: $85 | Rev: $4,500           | | | No conversions yet  | |
| +------------------------------------+ | +---------------------+ |
+------------------------------------------------------------------+
| Recent Attribution Events                                         |
| Jan 15 | Tax Guide | Conversion | +$1,500                        |
| Jan 14 | SEO Guide | Lead       | +$100 (est)                    |
+------------------------------------------------------------------+
```

**Components**:
- Summary stat cards
- ROI trend chart (Recharts)
- Top/bottom performers lists
- Attribution event feed
- Article drill-down modal

**Acceptance Criteria**:
- [x] Summary stats accurate
- [x] Chart renders correctly
- [x] Performers ranked by ROI
- [x] Attribution events display
- [x] Drill-down shows details

**Implemented Files**:
- `growlyt-frontend/src/app/analytics/roi/page.tsx`
- `growlyt-frontend/src/components/differentiation/roi-dashboard.tsx`

---

### FE-182: Autopilot Configuration
**Goal**: Configure and monitor autopilot mode

**Wireframe**:
```
+------------------------------------------------------------------+
| Autopilot Mode                              [Enabled: ON/OFF]     |
+------------------------------------------------------------------+
| "Let AI handle your content marketing while you focus on clients" |
+------------------------------------------------------------------+
| Content Settings                                                  |
| Target articles/month: [8______]                                  |
| Content types: [x] Blog Posts [x] How-To Guides [ ] Case Studies |
| Word count range: [1500] - [2500]                                |
| Tone: [Professional v]                                           |
+------------------------------------------------------------------+
| Keyword Selection                                                 |
| Source: ( ) Content Gaps (Recommended)                           |
|         ( ) Trending Keywords                                    |
|         ( ) Manual List                                          |
| Min search volume: [200___]                                      |
| Max difficulty: [45____]                                         |
+------------------------------------------------------------------+
| Quality Gates                                                     |
| Minimum SEO score: [75____]                                      |
| [x] Require human review before publish                          |
| Auto-publish if score >= [85____]                                |
+------------------------------------------------------------------+
| Schedule                                                          |
| Preferred days: [x] Tue [x] Thu [ ] Mon [ ] Wed [ ] Fri          |
| Publish time: [09:00] Timezone: [America/New_York v]             |
+------------------------------------------------------------------+
| [Save Configuration]                                              |
+------------------------------------------------------------------+
```

**Acceptance Criteria**:
- [x] Toggle enables/disables autopilot
- [x] All settings configurable
- [x] Validation on inputs
- [x] Settings persist on save
- [x] Preview of next scheduled content

**Implemented Files**:
- `growlyt-frontend/src/app/settings/autopilot/page.tsx`
- `growlyt-frontend/src/components/differentiation/autopilot-config.tsx`

---

### FE-183: Competitor Steal Interface
**Goal**: One-click competitor content stealing

**Wireframe**:
```
+------------------------------------------------------------------+
| Steal Competitor Content                                          |
+------------------------------------------------------------------+
| Enter competitor URL or select from tracked content               |
| [https://competitor.com/their-blog-post________________] [Analyze]|
+------------------------------------------------------------------+
| Analysis Results                                                  |
| +--------------------------------------------------------------+ |
| | Their Content                  | Improvement Opportunity      | |
| +--------------------------------------------------------------+ |
| | Title: Small Business Tax...   | Outdated (2023)              | |
| | Words: 2,100                   | +800 words recommended       | |
| | Headings: 12                   | Missing 5 key topics         | |
| | SEO Score: 78                  | Target: 90+                  | |
| | Position: #2                   | Can outrank in 4-8 weeks     | |
| +--------------------------------------------------------------+ |
+------------------------------------------------------------------+
| Missing Topics They Don't Cover:                                  |
| [x] 2024 Tax Law Changes                                         |
| [x] State-by-State Breakdown                                     |
| [x] Quarterly Payment Calculator                                 |
| [ ] International Tax Considerations                             |
+------------------------------------------------------------------+
| Generation Settings                                               |
| Strategy: [Comprehensive - Cover everything better v]            |
| Target word count: [3,500_____]                                  |
| [ ] Generate brief only (review before writing)                  |
| [x] Auto-generate full article                                   |
+------------------------------------------------------------------+
| [Steal This Ranking]                                              |
+------------------------------------------------------------------+
```

**Acceptance Criteria**:
- [x] URL analysis works
- [x] Opportunities clearly shown
- [x] Topic selection functional
- [x] Strategy options work
- [x] Generation starts successfully

**Implemented Files**:
- `growlyt-frontend/src/app/content/steal/page.tsx`
- `growlyt-frontend/src/components/differentiation/competitor-steal.tsx`

---

### FE-184: Agency Partner Portal
**Goal**: Full agency management interface

**Wireframe**:
```
+------------------------------------------------------------------+
| Agency Partner Portal                Welcome, Growth Agency       |
+------------------------------------------------------------------+
| Dashboard                                                         |
| +------------+ +------------+ +------------+ +------------+       |
| | Clients    | | MRR        | | Commission | | Pending    |       |
| | 15         | | $2,985     | | $13,500    | | $895.50    |       |
| +------------+ +------------+ +------------+ +------------+       |
+------------------------------------------------------------------+
| Clients                                        [+ Add Client]     |
| +--------------------------------------------------------------+ |
| | Client              | Plan      | MRR     | Status            | |
| +--------------------------------------------------------------+ |
| | ABC Accounting      | Growth    | $199    | Active            | |
| | XYZ Legal           | Scale     | $499    | Active            | |
| | New Client Corp     | Growth    | $199    | Onboarding        | |
| +--------------------------------------------------------------+ |
+------------------------------------------------------------------+
| Commission History                                                |
| +--------------------------------------------------------------+ |
| | Period       | Gross     | Commission | Status               | |
| +--------------------------------------------------------------+ |
| | Jan 2024     | $2,985    | $895.50    | Paid                 | |
| | Dec 2023     | $2,587    | $776.10    | Paid                 | |
| +--------------------------------------------------------------+ |
+------------------------------------------------------------------+
| [White Label Settings] [Payment Settings] [API Access]            |
+------------------------------------------------------------------+
```

**Acceptance Criteria**:
- [x] Dashboard stats accurate
- [x] Client list with status
- [x] Add client flow works
- [x] Commission history displays
- [x] Settings accessible

**Implemented Files**:
- `growlyt-frontend/src/app/agency/dashboard/page.tsx`
- `growlyt-frontend/src/components/differentiation/agency-portal.tsx`

---

### FE-185: White Label Configuration
**Goal**: Configure agency white-label branding

**Wireframe**:
```
+------------------------------------------------------------------+
| White Label Configuration                                         |
+------------------------------------------------------------------+
| Branding                                                          |
| Brand Name: [GrowthSuite_________________________]               |
| Logo: [Upload] [Preview]                                         |
| Logo (Dark): [Upload] [Preview]                                  |
| Favicon: [Upload]                                                |
+------------------------------------------------------------------+
| Colors                                                            |
| Primary:   [#2563EB] [Color Picker]                              |
| Secondary: [#059669] [Color Picker]                              |
| Accent:    [#F59E0B] [Color Picker]                              |
| [Preview Theme]                                                   |
+------------------------------------------------------------------+
| Custom Domain                                                     |
| Domain: [app.growthsuite.io_______________]                      |
| Status: [ ] Not verified                                         |
| [Verify Domain] - Add CNAME record pointing to custom.growlyt.io |
+------------------------------------------------------------------+
| Email Settings                                                    |
| From Name: [GrowthSuite_______]                                  |
| From Email: [noreply@growthsuite.io_____]                        |
| Reply To: [support@growthsuite.io_______]                        |
+------------------------------------------------------------------+
| Options                                                           |
| [x] Hide "Powered by Growlyt" branding                           |
| [ ] Custom login page                                            |
| [ ] Custom onboarding flow                                       |
+------------------------------------------------------------------+
| [Save & Apply]                                                    |
+------------------------------------------------------------------+
```

**Acceptance Criteria**:
- [x] Logo upload works
- [x] Colors apply in preview
- [x] Domain verification flow
- [x] Email settings save
- [x] Branding applies across app

**Implemented Files**:
- `growlyt-frontend/src/app/agency/white-label/page.tsx`
- `growlyt-frontend/src/components/differentiation/white-label-config.tsx`

---

### FE-186: Industry Benchmarks Dashboard
**Goal**: Compare performance against industry

**Wireframe**:
```
+------------------------------------------------------------------+
| Industry Benchmarks: Accounting                    Q4 2024        |
+------------------------------------------------------------------+
| How You Compare                                                   |
| +--------------------------------------------------------------+ |
| | Metric          | You    | Industry Avg | Percentile         | |
| +--------------------------------------------------------------+ |
| | Article Length  | 1,800  | 2,200        | 35th [====----]   | |
| | Articles/Month  | 6      | 8            | 42nd [=====---]   | |
| | SEO Score       | 78     | 82           | 48th [=====---]   | |
| | Traffic/Article | 450    | 680          | 38th [====----]   | |
| | Leads/Article   | 2.1    | 3.4          | 40th [=====---]   | |
| +--------------------------------------------------------------+ |
+------------------------------------------------------------------+
| Recommendations                                                   |
| 1. Increase article length by 400 words to match top performers  |
| 2. Publish 2 more articles per month                             |
| 3. Focus on long-tail keywords with lower competition            |
+------------------------------------------------------------------+
| Top Performing Content Types in Your Industry                     |
| [Bar chart showing content type performance]                      |
| How-To Guides: 35% | Tax Guides: 28% | Listicles: 22%           |
+------------------------------------------------------------------+
| Industry Insights                                                 |
| - "How to" articles get 3x more traffic in accounting            |
| - Best publishing day: Tuesday (23% higher engagement)           |
| - Optimal word count: 2,200-2,800 words                          |
+------------------------------------------------------------------+
```

**Acceptance Criteria**:
- [x] Metrics comparison accurate
- [x] Percentile visualization works
- [x] Recommendations actionable
- [x] Content type breakdown shows
- [x] Insights relevant to industry

**Implemented Files**:
- `growlyt-frontend/src/app/analytics/benchmarks/page.tsx`
- `growlyt-frontend/src/components/differentiation/benchmarks-dashboard.tsx`

---

### FE-187: Free Tools Landing Pages
**Goal**: Public tools for lead generation

**Tools to Build**:
1. SEO Audit Tool
2. Content Grader
3. Headline Analyzer
4. Keyword Difficulty Checker

**Wireframe (SEO Audit)**:
```
+------------------------------------------------------------------+
| Free SEO Audit Tool                              [Growlyt Logo]   |
+------------------------------------------------------------------+
| Check your page's SEO health in seconds                          |
+------------------------------------------------------------------+
| URL: [https://your-website.com/page_____________] [Analyze]      |
+------------------------------------------------------------------+
| Your SEO Score: 72/100                                           |
| [==================--------] Good, but room for improvement       |
+------------------------------------------------------------------+
| What We Found:                                                    |
| [Check] Good keyword density (2.3%)                              |
| [Warn]  Meta description too short (95 chars, need 150+)         |
| [X]     Missing alt tags on 3 images                             |
| [Check] Good internal linking (5 links)                          |
| [Warn]  Page speed could be improved                             |
+------------------------------------------------------------------+
| Want the full report with fixes?                                  |
| Email: [your@email.com_______________] [Get Full Report]         |
+------------------------------------------------------------------+
| Or start your free trial and fix issues automatically            |
| [Start Free Trial - No Credit Card Required]                     |
+------------------------------------------------------------------+
```

**Acceptance Criteria**:
- [x] Tools work without login
- [x] Results display clearly
- [x] Email capture functional
- [x] CTA to signup prominent
- [x] Rate limiting works

**Implemented Files**:
- `growlyt-frontend/src/app/tools/seo-audit/page.tsx`
- `growlyt-frontend/src/app/tools/content-grader/page.tsx`
- `growlyt-frontend/src/app/tools/headline-analyzer/page.tsx`
- `growlyt-frontend/src/app/tools/keyword-checker/page.tsx`

---

### INT-170: ROI Attribution Integration
**Goal**: Connect content to leads to revenue

**Mapping Rules**:
| Event | Attribution | Value |
|-------|-------------|-------|
| Page view | First touch | N/A |
| Form submit | Lead capture | Avg lead value |
| Sale closed | Conversion | Deal amount |

**Integration Points**:
- Lead capture → record content touch
- CRM sync → pull conversion data
- Manual revenue entry → attribute to content

**Acceptance Criteria**:
- [x] Page views tracked with content ID
- [x] Lead captures attributed to content
- [x] Conversions pull correct revenue
- [x] Multi-touch attribution works

**Implemented Files**:
- `growlyt-backend/src/main/java/com/growlyt/module/differentiation/service/RoiAttributionService.java`

---

### INT-171: Autopilot Execution Integration
**Goal**: Wire up autopilot to content generation

**Integration Points**:
- Keyword selection from gaps/trends
- Brief generation via AI
- Article generation via AI
- Quality gate checks
- Calendar scheduling
- Notification delivery

**Acceptance Criteria**:
- [x] Keywords selected correctly
- [x] Content generates on schedule
- [x] Quality gates enforce rules
- [x] Notifications sent
- [x] Execution logged

**Implemented Files**:
- `growlyt-backend/src/main/java/com/growlyt/module/differentiation/service/AutopilotExecutionService.java`

---

### INT-172: Agency White Label Integration
**Goal**: Apply white label across application

**Integration Points**:
- Theme provider with agency colors
- Logo replacement across UI
- Custom domain routing
- Email template branding
- PDF export branding

**Acceptance Criteria**:
- [x] Theme applies on login
- [x] Logo shows correctly
- [x] Custom domain works
- [x] Emails branded
- [x] Exports branded

**Implemented Files**:
- `growlyt-frontend/src/components/differentiation/white-label-provider.tsx`
- `growlyt-backend/src/main/java/com/growlyt/module/differentiation/service/WhiteLabelService.java`

---

### QA-170: Strategic Differentiation Test Suite
**Goal**: Comprehensive testing for differentiation features

**Test Types**:
- [x] Unit Tests (FE - Vitest)
- [x] Unit Tests (BE - JUnit 5)
- [x] Integration Tests (Testcontainers)
- [x] E2E Tests (Playwright)

**Test Cases**:
| ID | Type | Scenario | Expected Result | Priority |
|----|------|----------|-----------------|----------|
| TC-170-001 | Happy Path | Use industry template | Brief created with variables | P0 |
| TC-170-002 | Happy Path | View content ROI | Accurate metrics displayed | P0 |
| TC-170-003 | Happy Path | Enable autopilot | Content generated on schedule | P0 |
| TC-170-004 | Happy Path | Steal competitor content | Improved article generated | P0 |
| TC-170-005 | Happy Path | Add agency client | Client created with access | P0 |
| TC-170-006 | Happy Path | Configure white label | Branding applies | P0 |
| TC-170-007 | Happy Path | Use free SEO tool | Results returned, email captured | P0 |
| TC-170-008 | Edge Case | Autopilot budget exceeded | Generation paused, alert sent | P1 |
| TC-170-009 | Edge Case | Invalid competitor URL | Error message shown | P1 |
| TC-170-010 | Integration | ROI attribution flow | Revenue attributed correctly | P0 |

**Acceptance Criteria**:
- [x] 80%+ code coverage
- [x] All P0 tests passing
- [x] All P1 tests passing
- [x] E2E flows complete

**Implemented Files**:
- `growlyt-backend/src/test/java/com/growlyt/module/differentiation/`
- `growlyt-frontend/src/__tests__/differentiation/`

---

## Coverage Checklist

| PRD Section | Story IDs | Status |
|-------------|-----------|--------|
| Industry Verticals | BE-180, FE-180 | COMPLETE |
| Content ROI | BE-181, FE-181, INT-170 | COMPLETE |
| Autopilot Mode | BE-182, FE-182, INT-171 | COMPLETE |
| Competitor Steal | BE-183, FE-183 | COMPLETE |
| Agency Program | BE-184, FE-184 | COMPLETE |
| White Labeling | BE-185, FE-185, INT-172 | COMPLETE |
| Benchmarks | BE-186, FE-186 | COMPLETE |
| Free Tools | BE-187, FE-187 | COMPLETE |
| Testing | QA-170 | COMPLETE |

---

## Module Dependencies Graph

```
MOD-16 (Strategic Differentiation)
├── MOD-01 (Infrastructure) - Required
├── MOD-02 (Auth) - Required
├── MOD-05 (Content Intelligence) - For templates, briefs, articles
├── MOD-06 (SEO Engine) - For SEO scoring, analysis
├── MOD-07 (Lead Management) - For ROI attribution
└── MOD-08 (Competitor Intelligence) - For steal feature
```

---

## Release Criteria for MOD-16

**MVP Requirements**:
- [x] Industry selection during onboarding
- [x] Basic content ROI tracking
- [x] Autopilot mode (simplified)
- [x] One free tool (SEO audit)

**Full Release Requirements**:
- [x] All industry templates active
- [x] Full ROI attribution with revenue
- [x] Complete autopilot with rules
- [x] Competitor steal feature
- [x] Agency partner portal
- [x] White label configuration
- [x] Industry benchmarks
- [x] All 4 free tools

**Growth Requirements**:
- [ ] 50+ templates per industry
- [ ] Benchmark data from 1000+ organizations
- [ ] Agency tier system active
- [ ] Free tool conversion tracking
