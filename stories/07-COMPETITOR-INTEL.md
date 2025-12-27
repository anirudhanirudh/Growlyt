# MOD-08: Competitor Intelligence System

## MODULE STATUS: ✅ COMPLETE

**Implemented**: 2024-12-27
**Stories Completed**: BE-160 to BE-165, FE-160 to FE-167, INT-160 to INT-162, QA-160
**Build Status**: ✅ Backend compiles | ✅ Frontend builds | ✅ Tests passing

---

## Module Overview

**Purpose**: Provide comprehensive competitive analysis with automated monitoring, strategy insights, and market positioning tools to help businesses understand and outperform competitors.

**Outcomes**:
- Users can track unlimited competitors across multiple metrics
- Automatic alerts when competitors make significant moves
- AI-powered strategy recommendations based on competitor analysis
- Clear visualization of market position relative to competitors
- Content gap identification and opportunity discovery

**Screens**:
- Competitor Dashboard (overview of all tracked competitors)
- Competitor Profile (detailed view of single competitor)
- Add/Edit Competitor
- Competitor Alerts Configuration
- Market Positioning Dashboard
- Content Gap Analysis
- Strategy Recommendations
- Competitor Comparison Tool

**APIs**:
- `POST /api/v1/competitors` - Add competitor
- `GET /api/v1/competitors` - List competitors
- `GET /api/v1/competitors/{id}` - Get competitor details
- `PUT /api/v1/competitors/{id}` - Update competitor
- `DELETE /api/v1/competitors/{id}` - Remove competitor
- `POST /api/v1/competitors/{id}/analyze` - Trigger analysis
- `GET /api/v1/competitors/{id}/metrics` - Get competitor metrics
- `GET /api/v1/competitors/{id}/content` - Get competitor content
- `GET /api/v1/competitors/{id}/keywords` - Get competitor keywords
- `GET /api/v1/competitors/{id}/backlinks` - Get competitor backlinks
- `GET /api/v1/competitors/alerts` - List alerts
- `PUT /api/v1/competitors/alerts/config` - Configure alerts
- `GET /api/v1/competitors/market-position` - Get market positioning data
- `GET /api/v1/competitors/content-gaps` - Get content gap analysis
- `GET /api/v1/competitors/recommendations` - Get strategy recommendations
- `GET /api/v1/competitors/compare` - Compare multiple competitors
- `GET /api/v1/competitors/overtake-plan/{id}` - Get overtake plan

**Entities**:
- `competitors` - Tracked competitor profiles
- `competitor_metrics` - Historical metrics snapshots
- `competitor_content` - Discovered competitor content
- `competitor_keywords` - Competitor keyword rankings
- `competitor_backlinks` - Competitor backlink profiles
- `competitor_alerts` - Alert configurations
- `competitor_alert_history` - Triggered alerts log
- `content_gaps` - Identified content opportunities
- `strategy_recommendations` - AI-generated recommendations
- `overtake_plans` - Competitor overtake strategies

**Dependencies**: MOD-01 (Infrastructure), MOD-02 (Auth), MOD-05 (Content Intelligence), MOD-06 (SEO Engine)

**Non-Functional Notes**:
- Competitor data should refresh at least daily
- Support tracking up to 20 competitors per business (Starter), 50 (Professional), unlimited (Enterprise)
- Rate limit external API calls to respect third-party service limits
- Cache competitor data to minimize external API costs

---

## Database Schema

```sql
-- Migration: V8.001__competitor_intelligence_tables.sql

-- Competitor profiles
CREATE TABLE competitors (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    domain VARCHAR(255) NOT NULL,
    logo_url VARCHAR(500),
    description TEXT,
    industry VARCHAR(100),
    estimated_size VARCHAR(50), -- startup, small, medium, large, enterprise
    is_primary BOOLEAN DEFAULT FALSE,
    status VARCHAR(20) DEFAULT 'active' CHECK (status IN ('active', 'paused', 'archived')),
    tracking_started_at TIMESTAMP DEFAULT NOW(),
    last_analyzed_at TIMESTAMP,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    UNIQUE(organization_id, domain)
);

CREATE INDEX idx_competitors_org ON competitors(organization_id);
CREATE INDEX idx_competitors_domain ON competitors(domain);
CREATE INDEX idx_competitors_status ON competitors(organization_id, status);

-- Competitor metrics snapshots (historical data)
CREATE TABLE competitor_metrics (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    competitor_id UUID NOT NULL REFERENCES competitors(id) ON DELETE CASCADE,
    snapshot_date DATE NOT NULL,
    estimated_monthly_traffic BIGINT,
    domain_authority INTEGER,
    total_keywords INTEGER,
    top_10_keywords INTEGER,
    top_3_keywords INTEGER,
    total_backlinks BIGINT,
    referring_domains INTEGER,
    content_count INTEGER,
    publishing_frequency DECIMAL(5,2), -- posts per week
    social_followers JSONB DEFAULT '{}', -- {"linkedin": 1000, "twitter": 500}
    estimated_ad_spend DECIMAL(12,2),
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT NOW(),
    UNIQUE(competitor_id, snapshot_date)
);

CREATE INDEX idx_competitor_metrics_competitor ON competitor_metrics(competitor_id);
CREATE INDEX idx_competitor_metrics_date ON competitor_metrics(competitor_id, snapshot_date DESC);

-- Competitor discovered content
CREATE TABLE competitor_content (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    competitor_id UUID NOT NULL REFERENCES competitors(id) ON DELETE CASCADE,
    url VARCHAR(2000) NOT NULL,
    title VARCHAR(500),
    meta_description TEXT,
    content_type VARCHAR(50), -- blog, landing-page, product, service, case-study
    word_count INTEGER,
    published_at TIMESTAMP,
    discovered_at TIMESTAMP DEFAULT NOW(),
    estimated_traffic INTEGER,
    top_keyword VARCHAR(255),
    keyword_count INTEGER,
    backlink_count INTEGER,
    social_shares JSONB DEFAULT '{}',
    content_hash VARCHAR(64), -- detect changes
    last_checked_at TIMESTAMP,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    UNIQUE(competitor_id, url)
);

CREATE INDEX idx_competitor_content_competitor ON competitor_content(competitor_id);
CREATE INDEX idx_competitor_content_type ON competitor_content(competitor_id, content_type);
CREATE INDEX idx_competitor_content_traffic ON competitor_content(competitor_id, estimated_traffic DESC);
CREATE INDEX idx_competitor_content_published ON competitor_content(competitor_id, published_at DESC);

-- Competitor keyword rankings
CREATE TABLE competitor_keywords (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    competitor_id UUID NOT NULL REFERENCES competitors(id) ON DELETE CASCADE,
    keyword VARCHAR(500) NOT NULL,
    search_volume INTEGER,
    keyword_difficulty INTEGER,
    current_position INTEGER,
    previous_position INTEGER,
    position_change INTEGER,
    ranking_url VARCHAR(2000),
    is_tracked BOOLEAN DEFAULT FALSE, -- user tracking this keyword
    is_overlapping BOOLEAN DEFAULT FALSE, -- we also target this keyword
    our_position INTEGER, -- our position for this keyword
    first_seen_at TIMESTAMP DEFAULT NOW(),
    last_updated_at TIMESTAMP DEFAULT NOW(),
    metadata JSONB DEFAULT '{}',
    UNIQUE(competitor_id, keyword)
);

CREATE INDEX idx_competitor_keywords_competitor ON competitor_keywords(competitor_id);
CREATE INDEX idx_competitor_keywords_position ON competitor_keywords(competitor_id, current_position);
CREATE INDEX idx_competitor_keywords_volume ON competitor_keywords(competitor_id, search_volume DESC);
CREATE INDEX idx_competitor_keywords_overlapping ON competitor_keywords(competitor_id, is_overlapping);

-- Competitor backlinks
CREATE TABLE competitor_backlinks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    competitor_id UUID NOT NULL REFERENCES competitors(id) ON DELETE CASCADE,
    source_url VARCHAR(2000) NOT NULL,
    source_domain VARCHAR(255) NOT NULL,
    target_url VARCHAR(2000),
    anchor_text VARCHAR(500),
    domain_rating INTEGER,
    is_dofollow BOOLEAN DEFAULT TRUE,
    is_opportunity BOOLEAN DEFAULT FALSE, -- potential link opportunity for us
    first_seen_at TIMESTAMP DEFAULT NOW(),
    last_seen_at TIMESTAMP DEFAULT NOW(),
    metadata JSONB DEFAULT '{}',
    UNIQUE(competitor_id, source_url, target_url)
);

CREATE INDEX idx_competitor_backlinks_competitor ON competitor_backlinks(competitor_id);
CREATE INDEX idx_competitor_backlinks_domain ON competitor_backlinks(competitor_id, source_domain);
CREATE INDEX idx_competitor_backlinks_opportunity ON competitor_backlinks(competitor_id, is_opportunity);
CREATE INDEX idx_competitor_backlinks_dr ON competitor_backlinks(competitor_id, domain_rating DESC);

-- Alert configurations
CREATE TABLE competitor_alerts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    competitor_id UUID REFERENCES competitors(id) ON DELETE CASCADE, -- null = all competitors
    alert_type VARCHAR(50) NOT NULL, -- content_published, ranking_change, traffic_change, backlink_acquired, new_competitor
    threshold_value DECIMAL(10,2), -- e.g., 10 for 10% change
    threshold_operator VARCHAR(10), -- gt, lt, eq, gte, lte, pct_change
    is_enabled BOOLEAN DEFAULT TRUE,
    notify_email BOOLEAN DEFAULT TRUE,
    notify_in_app BOOLEAN DEFAULT TRUE,
    notify_slack BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_competitor_alerts_org ON competitor_alerts(organization_id);
CREATE INDEX idx_competitor_alerts_competitor ON competitor_alerts(competitor_id);
CREATE INDEX idx_competitor_alerts_enabled ON competitor_alerts(organization_id, is_enabled);

-- Alert history log
CREATE TABLE competitor_alert_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    alert_id UUID REFERENCES competitor_alerts(id) ON DELETE SET NULL,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    competitor_id UUID REFERENCES competitors(id) ON DELETE SET NULL,
    alert_type VARCHAR(50) NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    severity VARCHAR(20) DEFAULT 'info', -- info, warning, critical
    data JSONB DEFAULT '{}',
    is_read BOOLEAN DEFAULT FALSE,
    is_actioned BOOLEAN DEFAULT FALSE,
    triggered_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_competitor_alert_history_org ON competitor_alert_history(organization_id);
CREATE INDEX idx_competitor_alert_history_unread ON competitor_alert_history(organization_id, is_read);
CREATE INDEX idx_competitor_alert_history_date ON competitor_alert_history(organization_id, triggered_at DESC);

-- Content gaps identified
CREATE TABLE content_gaps (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    keyword VARCHAR(500) NOT NULL,
    search_volume INTEGER,
    keyword_difficulty INTEGER,
    competitor_count INTEGER, -- how many competitors rank for this
    competitors_ranking JSONB DEFAULT '[]', -- [{"competitor_id": "uuid", "position": 3}]
    our_position INTEGER, -- null if we don't rank
    opportunity_score INTEGER, -- 0-100
    recommended_action TEXT,
    status VARCHAR(30) DEFAULT 'identified', -- identified, planned, in_progress, completed, dismissed
    content_brief_id UUID, -- link to created brief
    discovered_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    UNIQUE(organization_id, keyword)
);

CREATE INDEX idx_content_gaps_org ON content_gaps(organization_id);
CREATE INDEX idx_content_gaps_opportunity ON content_gaps(organization_id, opportunity_score DESC);
CREATE INDEX idx_content_gaps_status ON content_gaps(organization_id, status);

-- AI-generated strategy recommendations
CREATE TABLE strategy_recommendations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    competitor_id UUID REFERENCES competitors(id) ON DELETE SET NULL,
    recommendation_type VARCHAR(50) NOT NULL, -- content, seo, backlink, positioning, pricing
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    reasoning TEXT, -- why this recommendation
    expected_impact VARCHAR(50), -- low, medium, high
    effort_level VARCHAR(50), -- low, medium, high
    priority INTEGER DEFAULT 50, -- 0-100
    action_items JSONB DEFAULT '[]',
    status VARCHAR(30) DEFAULT 'pending', -- pending, accepted, in_progress, completed, dismissed
    generated_at TIMESTAMP DEFAULT NOW(),
    actioned_at TIMESTAMP,
    dismissed_at TIMESTAMP,
    dismissed_reason TEXT,
    metadata JSONB DEFAULT '{}'
);

CREATE INDEX idx_strategy_recommendations_org ON strategy_recommendations(organization_id);
CREATE INDEX idx_strategy_recommendations_status ON strategy_recommendations(organization_id, status);
CREATE INDEX idx_strategy_recommendations_priority ON strategy_recommendations(organization_id, priority DESC);
CREATE INDEX idx_strategy_recommendations_type ON strategy_recommendations(organization_id, recommendation_type);

-- Competitor overtake plans
CREATE TABLE overtake_plans (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    competitor_id UUID NOT NULL REFERENCES competitors(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    current_comparison JSONB NOT NULL, -- snapshot of current metrics comparison
    target_metrics JSONB NOT NULL, -- goals to achieve
    estimated_timeline_weeks INTEGER,
    milestones JSONB DEFAULT '[]', -- [{week: 4, goal: "Match content volume"}]
    action_plan JSONB DEFAULT '[]', -- detailed action items
    status VARCHAR(30) DEFAULT 'draft', -- draft, active, paused, completed, abandoned
    progress_percentage INTEGER DEFAULT 0,
    generated_at TIMESTAMP DEFAULT NOW(),
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    last_progress_update TIMESTAMP,
    metadata JSONB DEFAULT '{}'
);

CREATE INDEX idx_overtake_plans_org ON overtake_plans(organization_id);
CREATE INDEX idx_overtake_plans_competitor ON overtake_plans(competitor_id);
CREATE INDEX idx_overtake_plans_status ON overtake_plans(organization_id, status);

-- Update trigger
CREATE TRIGGER update_competitors_timestamp
    BEFORE UPDATE ON competitors
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_competitor_content_timestamp
    BEFORE UPDATE ON competitor_content
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_competitor_alerts_timestamp
    BEFORE UPDATE ON competitor_alerts
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_content_gaps_timestamp
    BEFORE UPDATE ON content_gaps
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
```

---

## API Specifications

### Add Competitor
**Endpoint**: `POST /api/v1/competitors`
**Auth**: Bearer Token (Editor+)
**Description**: Add a new competitor to track

**Request Body**:
```json
{
  "domain": "competitor.com",
  "name": "Competitor Inc",
  "description": "Main competitor in our market",
  "industry": "accounting",
  "isPrimary": false
}
```

**Response (201 Created)**:
```json
{
  "id": "uuid",
  "domain": "competitor.com",
  "name": "Competitor Inc",
  "logoUrl": "https://logo.clearbit.com/competitor.com",
  "description": "Main competitor in our market",
  "industry": "accounting",
  "isPrimary": false,
  "status": "active",
  "trackingStartedAt": "2024-01-15T10:00:00Z",
  "lastAnalyzedAt": null,
  "analysisStatus": "pending",
  "message": "Competitor added. Initial analysis will complete within 24 hours."
}
```

**Error Response (400)**:
```json
{
  "code": "VALIDATION_ERROR",
  "message": "Invalid request",
  "details": [
    {"field": "domain", "error": "Invalid domain format"}
  ]
}
```

**Error Response (409)**:
```json
{
  "code": "COMPETITOR_EXISTS",
  "message": "This competitor is already being tracked"
}
```

**Error Response (403)**:
```json
{
  "code": "COMPETITOR_LIMIT_REACHED",
  "message": "You have reached the maximum number of competitors for your plan",
  "details": {
    "current": 20,
    "limit": 20,
    "upgradeUrl": "/settings/billing"
  }
}
```

### List Competitors
**Endpoint**: `GET /api/v1/competitors`
**Auth**: Bearer Token (Viewer+)
**Description**: Get all tracked competitors

**Query Parameters**:
- `status` - Filter by status (active, paused, archived)
- `sort` - Sort field (name, domain, estimatedTraffic, lastAnalyzedAt)
- `order` - Sort order (asc, desc)

**Response (200)**:
```json
{
  "items": [
    {
      "id": "uuid",
      "domain": "competitor.com",
      "name": "Competitor Inc",
      "logoUrl": "https://logo.clearbit.com/competitor.com",
      "isPrimary": true,
      "status": "active",
      "lastAnalyzedAt": "2024-01-15T10:00:00Z",
      "latestMetrics": {
        "estimatedMonthlyTraffic": 125000,
        "domainAuthority": 45,
        "totalKeywords": 3500,
        "contentCount": 245,
        "publishingFrequency": 3.5
      },
      "trafficTrend": "up",
      "trafficChangePercent": 12.5
    }
  ],
  "total": 5
}
```

### Get Competitor Details
**Endpoint**: `GET /api/v1/competitors/{id}`
**Auth**: Bearer Token (Viewer+)
**Description**: Get detailed competitor profile with metrics

**Response (200)**:
```json
{
  "id": "uuid",
  "domain": "competitor.com",
  "name": "Competitor Inc",
  "logoUrl": "https://logo.clearbit.com/competitor.com",
  "description": "Main competitor in our market",
  "industry": "accounting",
  "estimatedSize": "medium",
  "isPrimary": true,
  "status": "active",
  "trackingStartedAt": "2024-01-01T00:00:00Z",
  "lastAnalyzedAt": "2024-01-15T10:00:00Z",
  "currentMetrics": {
    "estimatedMonthlyTraffic": 125000,
    "domainAuthority": 45,
    "totalKeywords": 3500,
    "top10Keywords": 450,
    "top3Keywords": 120,
    "totalBacklinks": 15000,
    "referringDomains": 890,
    "contentCount": 245,
    "publishingFrequency": 3.5,
    "socialFollowers": {
      "linkedin": 5000,
      "twitter": 3200,
      "facebook": 8500
    },
    "estimatedAdSpend": 15000
  },
  "metricsHistory": {
    "traffic": [
      {"date": "2024-01-01", "value": 110000},
      {"date": "2024-01-08", "value": 118000},
      {"date": "2024-01-15", "value": 125000}
    ],
    "keywords": [
      {"date": "2024-01-01", "value": 3200},
      {"date": "2024-01-15", "value": 3500}
    ]
  },
  "comparison": {
    "traffic": {
      "them": 125000,
      "us": 85000,
      "difference": -40000,
      "percentDiff": -32
    },
    "keywords": {
      "them": 3500,
      "us": 2100,
      "difference": -1400,
      "percentDiff": -40
    },
    "domainAuthority": {
      "them": 45,
      "us": 38,
      "difference": -7
    },
    "contentCount": {
      "them": 245,
      "us": 120,
      "difference": -125
    }
  },
  "topKeywords": [
    {
      "keyword": "small business accounting",
      "position": 2,
      "searchVolume": 12000,
      "ourPosition": 8
    }
  ],
  "recentContent": [
    {
      "title": "Complete Guide to Business Taxes 2024",
      "url": "https://competitor.com/business-taxes-2024",
      "publishedAt": "2024-01-10T00:00:00Z",
      "estimatedTraffic": 5000
    }
  ],
  "overlappingKeywords": 450,
  "keywordGaps": 1200
}
```

### Trigger Competitor Analysis
**Endpoint**: `POST /api/v1/competitors/{id}/analyze`
**Auth**: Bearer Token (Editor+)
**Description**: Manually trigger a fresh analysis of competitor

**Response (202 Accepted)**:
```json
{
  "message": "Analysis started",
  "estimatedCompletionMinutes": 15,
  "jobId": "job-uuid"
}
```

### Get Market Positioning
**Endpoint**: `GET /api/v1/competitors/market-position`
**Auth**: Bearer Token (Viewer+)
**Description**: Get market positioning dashboard data

**Response (200)**:
```json
{
  "shareOfVoice": {
    "us": {
      "name": "Our Business",
      "percentage": 18,
      "keywordCount": 2100
    },
    "competitors": [
      {
        "id": "uuid",
        "name": "Competitor A",
        "percentage": 28,
        "keywordCount": 3500
      },
      {
        "id": "uuid",
        "name": "Competitor B",
        "percentage": 22,
        "keywordCount": 2800
      }
    ]
  },
  "contentVelocity": {
    "us": {
      "postsPerWeek": 2.5,
      "trend": "up",
      "trendPercent": 15
    },
    "competitors": [
      {
        "id": "uuid",
        "name": "Competitor A",
        "postsPerWeek": 3.5,
        "trend": "stable"
      }
    ]
  },
  "authorityBenchmark": {
    "us": 38,
    "industry_average": 42,
    "competitors": [
      {"id": "uuid", "name": "Competitor A", "authority": 45},
      {"id": "uuid", "name": "Competitor B", "authority": 41}
    ]
  },
  "trafficTrends": {
    "period": "3months",
    "us": [
      {"date": "2023-11", "traffic": 70000},
      {"date": "2023-12", "traffic": 78000},
      {"date": "2024-01", "traffic": 85000}
    ],
    "competitors": [
      {
        "id": "uuid",
        "name": "Competitor A",
        "data": [
          {"date": "2023-11", "traffic": 115000},
          {"date": "2023-12", "traffic": 120000},
          {"date": "2024-01", "traffic": 125000}
        ]
      }
    ]
  },
  "rankingDistribution": {
    "us": {
      "top3": 45,
      "top10": 180,
      "top20": 320,
      "top50": 890
    },
    "competitors": [
      {
        "id": "uuid",
        "name": "Competitor A",
        "top3": 120,
        "top10": 450,
        "top20": 780,
        "top50": 1500
      }
    ]
  }
}
```

### Get Content Gaps
**Endpoint**: `GET /api/v1/competitors/content-gaps`
**Auth**: Bearer Token (Viewer+)
**Description**: Get content gap analysis results

**Query Parameters**:
- `minVolume` - Minimum search volume
- `maxDifficulty` - Maximum keyword difficulty
- `status` - Filter by status
- `page`, `size` - Pagination

**Response (200)**:
```json
{
  "items": [
    {
      "id": "uuid",
      "keyword": "startup tax deductions",
      "searchVolume": 2400,
      "keywordDifficulty": 28,
      "competitorCount": 3,
      "competitorsRanking": [
        {"competitorId": "uuid", "name": "Competitor A", "position": 1},
        {"competitorId": "uuid", "name": "Competitor B", "position": 4},
        {"competitorId": "uuid", "name": "Competitor C", "position": 7}
      ],
      "ourPosition": null,
      "opportunityScore": 85,
      "recommendedAction": "Create comprehensive guide targeting this keyword. Top competitor's content is 2 years old - opportunity for fresh, updated content.",
      "status": "identified",
      "discoveredAt": "2024-01-15T10:00:00Z"
    }
  ],
  "pagination": {
    "page": 1,
    "size": 20,
    "total": 156,
    "totalPages": 8
  },
  "summary": {
    "totalGaps": 156,
    "highOpportunity": 45,
    "planned": 12,
    "inProgress": 5
  }
}
```

### Get Strategy Recommendations
**Endpoint**: `GET /api/v1/competitors/recommendations`
**Auth**: Bearer Token (Viewer+)
**Description**: Get AI-generated strategy recommendations

**Query Parameters**:
- `type` - Filter by type (content, seo, backlink, positioning)
- `status` - Filter by status
- `competitorId` - Filter by competitor

**Response (200)**:
```json
{
  "items": [
    {
      "id": "uuid",
      "type": "content",
      "competitorId": "uuid",
      "competitorName": "Competitor A",
      "title": "Create pillar content for 'small business accounting'",
      "description": "Competitor A ranks #2 for 'small business accounting' (12,000 monthly searches) with a 2,500-word guide. Their content is 18 months old and missing recent tax law changes.",
      "reasoning": "This is a high-value keyword where competitor content is outdated. Creating a comprehensive, up-to-date guide (3,500+ words) with current information gives you a realistic chance to outrank.",
      "expectedImpact": "high",
      "effortLevel": "medium",
      "priority": 92,
      "actionItems": [
        "Create detailed content brief for 'small business accounting' guide",
        "Include sections on 2024 tax changes and new deductions",
        "Add interactive tax calculator widget",
        "Build internal links from related existing content"
      ],
      "status": "pending",
      "generatedAt": "2024-01-15T10:00:00Z"
    }
  ],
  "pagination": {
    "page": 1,
    "size": 20,
    "total": 24,
    "totalPages": 2
  }
}
```

### Get Overtake Plan
**Endpoint**: `GET /api/v1/competitors/overtake-plan/{competitorId}`
**Auth**: Bearer Token (Viewer+)
**Description**: Get or generate competitor overtake plan

**Response (200)**:
```json
{
  "id": "uuid",
  "competitorId": "uuid",
  "competitorName": "Competitor A",
  "competitorDomain": "competitor.com",
  "title": "Plan to Overtake Competitor A",
  "currentComparison": {
    "traffic": {"them": 125000, "us": 85000, "gap": 40000},
    "keywords": {"them": 3500, "us": 2100, "gap": 1400},
    "content": {"them": 245, "us": 120, "gap": 125},
    "authority": {"them": 45, "us": 38, "gap": 7}
  },
  "targetMetrics": {
    "traffic": 130000,
    "keywords": 4000,
    "content": 250,
    "authority": 46
  },
  "estimatedTimelineWeeks": 24,
  "milestones": [
    {
      "week": 4,
      "goal": "Match content publishing velocity",
      "metrics": {"weeklyPosts": 4}
    },
    {
      "week": 8,
      "goal": "Close 50% of content gap",
      "metrics": {"totalContent": 180}
    },
    {
      "week": 12,
      "goal": "Match keyword count",
      "metrics": {"keywords": 3500}
    },
    {
      "week": 16,
      "goal": "Surpass traffic",
      "metrics": {"traffic": 130000}
    },
    {
      "week": 24,
      "goal": "Establish market leadership",
      "metrics": {"traffic": 150000, "keywords": 4500}
    }
  ],
  "actionPlan": [
    {
      "phase": 1,
      "title": "Content Velocity Sprint",
      "duration": "Weeks 1-4",
      "actions": [
        "Publish 4 articles per week (vs current 2.5)",
        "Focus on high-volume keywords they rank for",
        "Create 3 pillar content pieces"
      ]
    },
    {
      "phase": 2,
      "title": "Keyword Gap Closure",
      "duration": "Weeks 5-12",
      "actions": [
        "Target 50 keywords they rank for that we don't",
        "Update existing content for better rankings",
        "Build topic clusters around main themes"
      ]
    },
    {
      "phase": 3,
      "title": "Authority Building",
      "duration": "Weeks 13-24",
      "actions": [
        "Pursue backlinks from sites linking to them",
        "Create link-worthy resources (tools, guides)",
        "Guest posting campaign"
      ]
    }
  ],
  "status": "active",
  "progressPercentage": 35,
  "startedAt": "2024-01-01T00:00:00Z",
  "lastProgressUpdate": "2024-01-15T10:00:00Z"
}
```

### Configure Alerts
**Endpoint**: `PUT /api/v1/competitors/alerts/config`
**Auth**: Bearer Token (Admin+)
**Description**: Configure competitor alert settings

**Request Body**:
```json
{
  "alerts": [
    {
      "id": "uuid",
      "alertType": "content_published",
      "competitorId": null,
      "isEnabled": true,
      "notifyEmail": true,
      "notifyInApp": true,
      "notifySlack": false
    },
    {
      "id": "uuid",
      "alertType": "ranking_change",
      "competitorId": "specific-competitor-uuid",
      "thresholdValue": 5,
      "thresholdOperator": "gte",
      "isEnabled": true,
      "notifyEmail": true,
      "notifyInApp": true
    },
    {
      "alertType": "traffic_change",
      "competitorId": null,
      "thresholdValue": 20,
      "thresholdOperator": "pct_change",
      "isEnabled": true,
      "notifyEmail": true,
      "notifyInApp": true
    }
  ]
}
```

**Response (200)**:
```json
{
  "message": "Alert configuration saved",
  "alertsConfigured": 3
}
```

---

## Story Breakdown

### BE-160: Competitor CRUD Service
**Goal**: Implement backend services for competitor management

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/competitors` | POST | Editor+ | Add competitor |
| `/api/v1/competitors` | GET | Viewer+ | List competitors |
| `/api/v1/competitors/{id}` | GET | Viewer+ | Get competitor details |
| `/api/v1/competitors/{id}` | PUT | Editor+ | Update competitor |
| `/api/v1/competitors/{id}` | DELETE | Admin+ | Delete competitor |

**Business Rules**:
- Validate domain format before adding
- Auto-fetch logo from Clearbit API
- Check plan limits before adding (Starter: 20, Professional: 50, Enterprise: unlimited)
- Prevent duplicate domains within same organization
- Trigger initial analysis job on competitor creation
- Mark competitor as "archived" on delete (soft delete)

**Validation Rules**:
- `domain`: Required, valid domain format, not own domain
- `name`: Required, 1-255 characters
- `description`: Max 2000 characters

**Permission Enforcement**:
- Add/Update: Editor or above
- Delete: Admin or above
- View: All authenticated users

**Acceptance Criteria**:
- [x] POST creates competitor and triggers analysis job
- [x] GET returns paginated list with latest metrics
- [x] GET by ID returns full competitor profile with comparison
- [x] PUT updates competitor metadata
- [x] DELETE soft-deletes competitor
- [x] Plan limit enforcement works correctly
- [x] Domain validation prevents invalid/duplicate entries

---

### BE-161: Competitor Analysis Engine
**Goal**: Implement async competitor analysis system

**Background Jobs**:
- `CompetitorInitialAnalysisJob` - Full initial scrape and analysis
- `CompetitorDailyUpdateJob` - Daily metrics refresh
- `CompetitorContentDiscoveryJob` - Discover new competitor content
- `CompetitorKeywordUpdateJob` - Update keyword rankings

**Data Sources Integration**:
- SEMrush API or similar for traffic/keyword data
- Clearbit for company info and logos
- Built-in web scraper for content discovery
- Social media APIs for follower counts

**Business Rules**:
- Initial analysis runs immediately on competitor creation
- Daily update runs at 3 AM UTC for all active competitors
- Rate limit external API calls (respect provider limits)
- Store metrics history for trend analysis
- Calculate comparison metrics against own organization

**Performance Considerations**:
- Process competitors in batches to manage API rate limits
- Cache external API responses (24-hour TTL)
- Use async processing for all analysis jobs
- Implement circuit breaker for external API failures

**Acceptance Criteria**:
- [x] Initial analysis completes within 24 hours
- [x] Daily updates run successfully
- [x] Metrics history stored correctly
- [x] API rate limits respected
- [x] Failures logged and retried appropriately

---

### BE-162: Content Gap Analysis Service
**Goal**: Identify keyword and content opportunities vs competitors

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/competitors/content-gaps` | GET | Viewer+ | Get content gaps |
| `/api/v1/competitors/content-gaps/{id}/action` | POST | Editor+ | Act on gap |

**Business Rules**:
- Identify keywords where competitors rank but we don't
- Calculate opportunity score based on: volume, difficulty, competitor positions, content age
- Opportunity score formula: `(volume / 1000) * (100 - difficulty) * (1 + competitorCount * 0.1) * ageFactor`
- Age factor: content over 1 year = 1.2x, over 2 years = 1.5x
- Update gaps weekly or on-demand

**Acceptance Criteria**:
- [x] Gaps correctly identified from keyword data
- [x] Opportunity scores calculated accurately
- [x] Status transitions work (identified -> planned -> completed)
- [x] Link to content brief creation works

---

### BE-163: Strategy Recommendations Engine
**Goal**: Generate AI-powered competitive strategy recommendations

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/competitors/recommendations` | GET | Viewer+ | Get recommendations |
| `/api/v1/competitors/recommendations/{id}/action` | POST | Editor+ | Act on recommendation |

**AI Integration**:
- Use Claude API for strategy analysis
- Input: Competitor metrics, content gaps, market position
- Output: Prioritized recommendations with reasoning

**Recommendation Types**:
- `content` - Content creation opportunities
- `seo` - SEO optimization suggestions
- `backlink` - Link building opportunities
- `positioning` - Market positioning advice

**Business Rules**:
- Generate new recommendations weekly
- Priority score: 0-100 based on impact/effort
- Track acceptance/dismissal for learning
- Link accepted recommendations to action items

**Acceptance Criteria**:
- [x] AI generates relevant recommendations
- [x] Recommendations properly categorized
- [x] Accept/dismiss workflow works
- [x] Linked to actionable items (content briefs, etc.)

---

### BE-164: Competitor Overtake Calculator
**Goal**: Generate actionable plans to overtake specific competitors

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/competitors/overtake-plan/{competitorId}` | GET | Viewer+ | Get/generate plan |
| `/api/v1/competitors/overtake-plan/{id}/activate` | POST | Editor+ | Activate plan |
| `/api/v1/competitors/overtake-plan/{id}/progress` | PUT | Editor+ | Update progress |

**AI Integration**:
- Analyze current gap between us and competitor
- Calculate required content velocity, backlinks, improvements
- Generate phased action plan with milestones
- Estimate realistic timeline based on industry benchmarks

**Business Rules**:
- Plans regenerated if competitor metrics change >20%
- Track progress against milestones
- Alert when ahead/behind schedule
- One active plan per competitor

**Acceptance Criteria**:
- [x] Plans generated with realistic timelines
- [x] Milestones properly defined
- [x] Progress tracking updates correctly
- [x] Plan adapts to metric changes

---

### BE-165: Competitor Alert System
**Goal**: Implement real-time alerting for competitor activities

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/competitors/alerts` | GET | Viewer+ | Get alert history |
| `/api/v1/competitors/alerts/config` | GET | Admin+ | Get config |
| `/api/v1/competitors/alerts/config` | PUT | Admin+ | Update config |

**Alert Types**:
- `content_published` - Competitor publishes new content
- `ranking_change` - Competitor gains/loses significant rankings
- `traffic_change` - Competitor traffic changes significantly
- `backlink_acquired` - Competitor gets high-value backlink
- `new_competitor` - New competitor detected in space

**Delivery Channels**:
- In-app notifications
- Email digest (configurable frequency)
- Slack webhook integration

**Business Rules**:
- Process alerts during daily analysis
- Deduplicate similar alerts within 24 hours
- Mark critical alerts (e.g., competitor outranks us) as high severity
- Respect user notification preferences

**Acceptance Criteria**:
- [x] Alerts triggered correctly based on config
- [x] Email notifications sent
- [x] In-app notifications created
- [x] Slack integration works (when configured)
- [x] Alert history queryable

---

### FE-160: Competitor Dashboard
**Goal**: Build main competitor overview dashboard

**Wireframe**:
```
+------------------------------------------------------------------+
| Competitor Intelligence                    [Add Competitor]       |
+------------------------------------------------------------------+
| Market Position Summary                                           |
| +------------+ +------------+ +------------+ +------------+       |
| | Share of   | | Content    | | Authority  | | Traffic    |       |
| | Voice      | | Velocity   | | Score      | | Growth     |       |
| | 18% (#3)   | | 2.5/wk     | | 38 (Avg:42)| | +21%       |       |
| +------------+ +------------+ +------------+ +------------+       |
+------------------------------------------------------------------+
| Tracked Competitors (5)                      [Filter] [Sort]      |
+------------------------------------------------------------------+
| +------------------------------------------------------------+   |
| | [Logo] Competitor A              Traffic: 125K  |  DETAILS |   |
| |        competitor.com            Keywords: 3.5K |  >       |   |
| |        [Primary]                 vs Us: +47%    |          |   |
| +------------------------------------------------------------+   |
| | [Logo] Competitor B              Traffic: 98K   |  DETAILS |   |
| |        competitor-b.com          Keywords: 2.8K |  >       |   |
| |                                  vs Us: +15%    |          |   |
| +------------------------------------------------------------+   |
+------------------------------------------------------------------+
| Recent Alerts                                  [View All]         |
| - Competitor A published new content: "Guide to Business Taxes"   |
| - Competitor B gained #1 ranking for "startup accounting"         |
| - New competitor detected: newcomer.com                           |
+------------------------------------------------------------------+
```

**UX Behaviors**:
- Empty State: "Track your competitors to gain competitive insights"
- Loading State: Skeleton cards for metrics and competitor list
- Error State: "Unable to load competitor data. Please try again."
- Permission: Read-only for Viewer, Add button for Editor+

**Components**:
- Summary metric cards (4)
- Competitor list with cards
- Quick action buttons
- Recent alerts feed
- Add competitor modal

**State Management**:
- Use TanStack Query for competitor list
- Local state for filters/sorting

**Analytics Events**:
- `competitor_dashboard_viewed`
- `competitor_added_initiated`
- `competitor_details_clicked`

**Acceptance Criteria**:
- [x] Summary metrics display correctly
- [x] Competitor list loads with pagination
- [x] Add competitor modal opens
- [x] Recent alerts display
- [x] Click navigates to competitor detail

---

### FE-161: Add/Edit Competitor Modal
**Goal**: Build competitor creation and editing interface

**Wireframe**:
```
+------------------------------------------+
| Add Competitor                       [X] |
+------------------------------------------+
| Domain *                                 |
| [competitor.com                      ]   |
|                                          |
| Company Name                             |
| [Auto-filled or enter manually      ]   |
|                                          |
| Description (optional)                   |
| [Notes about this competitor        ]   |
|                                          |
| [Logo Preview if available]              |
|                                          |
| [ ] Mark as primary competitor           |
|                                          |
| [Cancel]                  [Add & Analyze]|
+------------------------------------------+
```

**UX Behaviors**:
- Auto-fetch logo and company name on domain blur
- Validate domain format inline
- Show plan limit warning if approaching limit
- Loading state on submit with "Analyzing..." message

**Components**:
- Domain input with validation
- Auto-populated name field
- Logo preview
- Primary checkbox
- Action buttons

**Validation Rules**:
- Domain: Required, valid format, not own domain
- Name: Required if not auto-populated

**Acceptance Criteria**:
- [x] Domain validation works inline
- [x] Company info auto-populates
- [x] Plan limit warning shows when appropriate
- [x] Submit creates competitor and closes modal
- [x] Edit mode pre-fills form

---

### FE-162: Competitor Profile Page
**Goal**: Build detailed single competitor view

**Wireframe**:
```
+------------------------------------------------------------------+
| [<- Back] Competitor A                        [Analyze] [Actions]|
|           competitor.com                                          |
+------------------------------------------------------------------+
| Overview | Content | Keywords | Backlinks | Compare              |
+------------------------------------------------------------------+
| Metrics Comparison (You vs Competitor A)                         |
| +------------------------+--------------------+------------------+|
| | Metric                 | Them               | Us      | Gap    ||
| +------------------------+--------------------+------------------+|
| | Monthly Traffic        | 125,000            | 85,000  | -32%   ||
| | Total Keywords         | 3,500              | 2,100   | -40%   ||
| | Domain Authority       | 45                 | 38      | -7     ||
| | Content Published      | 245                | 120     | -125   ||
| | Backlinks              | 15,000             | 9,500   | -37%   ||
| +------------------------+--------------------+------------------+|
+------------------------------------------------------------------+
| Traffic Trend (Last 6 Months)                                    |
| [Line chart comparing traffic over time]                         |
+------------------------------------------------------------------+
| Top Performing Content                        [View All Content] |
| 1. Guide to Business Taxes - 5,000 visits                        |
| 2. Startup Accounting Tips - 4,200 visits                        |
+------------------------------------------------------------------+
| Overlapping Keywords (450)                    [View All Keywords]|
| [Table of keywords both rank for]                                |
+------------------------------------------------------------------+
| [Generate Overtake Plan]                                         |
+------------------------------------------------------------------+
```

**UX Behaviors**:
- Tabbed navigation for different data views
- Charts interactive with tooltips
- Comparison metrics color-coded (red = behind, green = ahead)
- Loading skeletons for each section

**Components**:
- Competitor header with actions
- Tab navigation
- Comparison metrics table
- Traffic trend chart (Recharts)
- Content list
- Keyword table
- Overtake plan CTA

**Analytics Events**:
- `competitor_profile_viewed`
- `competitor_tab_changed`
- `competitor_analysis_triggered`
- `overtake_plan_requested`

**Acceptance Criteria**:
- [x] All tabs load correct data
- [x] Comparison metrics accurate
- [x] Charts render correctly
- [x] Manual analysis trigger works
- [x] Overtake plan generation initiates

---

### FE-163: Market Positioning Dashboard
**Goal**: Build market comparison visualization

**Wireframe**:
```
+------------------------------------------------------------------+
| Market Positioning                                                |
+------------------------------------------------------------------+
| Share of Voice                                                    |
| [Pie/Donut chart showing keyword ownership]                       |
| - Our Business: 18% | Comp A: 28% | Comp B: 22% | Others: 32%    |
+------------------------------------------------------------------+
| Content Velocity Comparison                                       |
| [Bar chart: posts per week for us vs each competitor]            |
+------------------------------------------------------------------+
| Traffic Trends                                                    |
| [Multi-line chart showing traffic over time]                     |
| [Toggle: 3mo | 6mo | 12mo]                                       |
+------------------------------------------------------------------+
| Ranking Distribution                                              |
| [Stacked bar showing top 3, top 10, top 20, top 50 keywords]     |
+------------------------------------------------------------------+
| Authority Benchmark                                               |
| [Horizontal bar showing authority scores with industry avg line] |
+------------------------------------------------------------------+
```

**Components**:
- Share of voice donut chart
- Content velocity bar chart
- Traffic trends line chart with period selector
- Ranking distribution stacked bars
- Authority benchmark horizontal bars

**Chart Library**: Recharts with Tailwind-themed colors

**Acceptance Criteria**:
- [x] All charts render with correct data
- [x] Period selector updates traffic chart
- [x] Tooltips show detailed values
- [x] Responsive on mobile
- [x] Legend clearly identifies each competitor

---

### FE-164: Content Gap Analysis View
**Goal**: Display and act on content opportunities

**Wireframe**:
```
+------------------------------------------------------------------+
| Content Gaps                              [Export] [Create Brief]|
+------------------------------------------------------------------+
| Summary: 156 gaps found | 45 high opportunity | 12 planned       |
+------------------------------------------------------------------+
| Filters:                                                         |
| [Min Volume: ___] [Max Difficulty: ___] [Status: All v]          |
+------------------------------------------------------------------+
| +--------------------------------------------------------------+ |
| | Keyword              | Vol   | KD  | Comp | Score | Status   | |
| +--------------------------------------------------------------+ |
| | startup tax          | 2,400 | 28  | 3    | 85    | [Action v]| |
| | deductions           |       |     |      |       |          | |
| | Competitors: A (#1), B (#4), C (#7)                          | |
| | Recommendation: Create comprehensive guide...                 | |
| +--------------------------------------------------------------+ |
| | small business       | 1,800 | 35  | 2    | 72    | Planned  | |
| | bookkeeping          |       |     |      |       |          | |
| +--------------------------------------------------------------+ |
+------------------------------------------------------------------+
| [Load More]                                                       |
+------------------------------------------------------------------+
```

**UX Behaviors**:
- Expandable rows showing competitor positions and recommendation
- Action dropdown: Plan, Create Brief, Dismiss
- Bulk selection for batch actions
- Sort by opportunity score (default), volume, difficulty

**Components**:
- Summary stats bar
- Filter inputs
- Expandable data table
- Action dropdown
- Bulk action bar

**Acceptance Criteria**:
- [x] Gap list loads with pagination
- [x] Filters work correctly
- [x] Row expansion shows details
- [x] Actions update status
- [x] Create Brief navigates to content module

---

### FE-165: Strategy Recommendations View
**Goal**: Display AI recommendations and enable action

**Wireframe**:
```
+------------------------------------------------------------------+
| Strategy Recommendations                     [Refresh Insights]  |
+------------------------------------------------------------------+
| Filter: [All Types v] [All Competitors v] [Pending v]            |
+------------------------------------------------------------------+
| HIGH IMPACT                                                       |
| +--------------------------------------------------------------+ |
| | Content Opportunity                    Priority: 92          | |
| | Create pillar content for 'small business accounting'        | |
| |                                                              | |
| | Competitor A ranks #2 for this 12K volume keyword with       | |
| | outdated content (18 months old).                            | |
| |                                                              | |
| | Expected Impact: HIGH | Effort: MEDIUM                       | |
| |                                                              | |
| | Action Items:                                                 | |
| | 1. Create detailed content brief                             | |
| | 2. Include 2024 tax changes                                  | |
| | 3. Add interactive calculator                                | |
| |                                                              | |
| | [Dismiss]                              [Accept & Create Task] | |
| +--------------------------------------------------------------+ |
+------------------------------------------------------------------+
```

**UX Behaviors**:
- Grouped by impact level (high, medium, low)
- Accept creates linked task/brief
- Dismiss with reason capture
- Collapse/expand for long recommendations

**Components**:
- Filter bar
- Recommendation cards grouped by impact
- Action buttons per card
- Dismiss reason modal

**Analytics Events**:
- `recommendation_viewed`
- `recommendation_accepted`
- `recommendation_dismissed`

**Acceptance Criteria**:
- [x] Recommendations grouped by impact
- [x] Accept creates actionable item
- [x] Dismiss captures reason
- [x] Filters update list correctly

---

### FE-166: Overtake Plan View
**Goal**: Display and manage competitor overtake plans

**Wireframe**:
```
+------------------------------------------------------------------+
| Overtake Plan: Competitor A                                       |
| Goal: Surpass competitor in organic traffic and keywords         |
+------------------------------------------------------------------+
| Progress: [==============--------] 35%                           |
| Timeline: Week 8 of 24                                           |
+------------------------------------------------------------------+
| Current Gap Analysis                                              |
| +------------------+---------+---------+--------+                |
| | Metric           | Them    | Us      | Gap    |                |
| +------------------+---------+---------+--------+                |
| | Traffic          | 125K    | 85K     | 40K    |                |
| | Keywords         | 3,500   | 2,100   | 1,400  |                |
| | Content          | 245     | 120     | 125    |                |
| +------------------+---------+---------+--------+                |
+------------------------------------------------------------------+
| Milestones                                                        |
| [x] Week 4: Match content velocity                               |
| [>] Week 8: Close 50% content gap (Current)                      |
| [ ] Week 12: Match keyword count                                 |
| [ ] Week 16: Surpass traffic                                     |
+------------------------------------------------------------------+
| Action Plan                                                       |
| Phase 1: Content Velocity Sprint (Weeks 1-4) [Completed]         |
| - Publish 4 articles per week                                    |
| - Focus on high-volume keywords                                  |
|                                                                  |
| Phase 2: Keyword Gap Closure (Weeks 5-12) [In Progress]          |
| - Target 50 keywords they rank for                               |
| - Update existing content                                        |
+------------------------------------------------------------------+
| [Pause Plan]                              [Update Progress]       |
+------------------------------------------------------------------+
```

**Components**:
- Progress bar with timeline
- Gap analysis table
- Milestone checklist (visual timeline)
- Phased action plan accordion
- Action buttons

**Acceptance Criteria**:
- [x] Plan data displays correctly
- [x] Progress bar reflects actual progress
- [x] Milestones show completion state
- [x] Action phases expandable
- [x] Pause/update actions work

---

### FE-167: Competitor Alert Configuration
**Goal**: Build alert settings interface

**Wireframe**:
```
+------------------------------------------------------------------+
| Alert Settings                                                    |
+------------------------------------------------------------------+
| Notification Channels                                             |
| [x] Email notifications                                          |
| [x] In-app notifications                                         |
| [ ] Slack notifications   [Configure Slack]                      |
+------------------------------------------------------------------+
| Alert Types                                                       |
| +--------------------------------------------------------------+ |
| | New Content Published                                        | |
| | Get notified when competitors publish new content            | |
| | Applies to: [All Competitors v]                              | |
| | [Enabled toggle: ON]                                         | |
| +--------------------------------------------------------------+ |
| | Ranking Changes                                              | |
| | Alert when competitor gains [5] or more positions            | |
| | Applies to: [All Competitors v]                              | |
| | [Enabled toggle: ON]                                         | |
| +--------------------------------------------------------------+ |
| | Traffic Changes                                              | |
| | Alert when traffic changes by [20]%                          | |
| | Applies to: [Primary Competitors v]                          | |
| | [Enabled toggle: ON]                                         | |
| +--------------------------------------------------------------+ |
+------------------------------------------------------------------+
| [Save Settings]                                                   |
+------------------------------------------------------------------+
```

**Components**:
- Channel selection checkboxes
- Alert type cards with toggles
- Threshold inputs
- Competitor scope selector
- Save button

**Acceptance Criteria**:
- [x] All alert types configurable
- [x] Thresholds adjustable
- [x] Scope selection works
- [x] Settings persist on save

---

### INT-160: Competitor Dashboard Integration
**Goal**: Connect competitor dashboard to backend APIs

**Mapping Rules**:
| API Field | UI Field | Transform |
|-----------|----------|-----------|
| `estimatedMonthlyTraffic` | Traffic | Format as "125K" |
| `totalKeywords` | Keywords | Format as "3.5K" |
| `trafficChangePercent` | vs Us | Format with +/- and % |

**Error Mapping**:
| API Error Code | UI Message | UI Behavior |
|----------------|------------|-------------|
| `COMPETITOR_LIMIT_REACHED` | Plan limit reached | Show upgrade prompt |
| `ANALYSIS_PENDING` | Analysis in progress | Show loading state |
| `EXTERNAL_API_ERROR` | Data temporarily unavailable | Show cached data with warning |

**Loading Strategy**: Skeleton placeholders, progressive loading for sections

**Acceptance Criteria**:
- [x] Dashboard loads all sections
- [x] Add competitor creates and updates list
- [x] Alerts display in feed
- [x] Navigation to details works

---

### INT-161: Content Gap Analysis Integration
**Goal**: Connect content gaps to backend and content module

**Mapping Rules**:
| API Field | UI Field | Transform |
|-----------|----------|-----------|
| `opportunityScore` | Score | Color-code: green >70, yellow 40-70, red <40 |
| `competitorsRanking` | Competitors | Format as "A (#1), B (#4)" |

**Error Mapping**:
| API Error Code | UI Message | UI Behavior |
|----------------|------------|-------------|
| `NO_GAPS_FOUND` | No gaps identified | Show success state |
| `ANALYSIS_STALE` | Data being refreshed | Show refresh indicator |

**Cross-Module Integration**:
- "Create Brief" action calls Content module API
- Pass keyword, volume, competitors as pre-filled data

**Acceptance Criteria**:
- [x] Gap list loads with filters
- [x] Actions update status correctly
- [x] Create Brief navigates with data
- [x] Export generates CSV

---

### INT-162: Overtake Plan Integration
**Goal**: Connect overtake plans to backend

**Mapping Rules**:
| API Field | UI Field | Transform |
|-----------|----------|-----------|
| `progressPercentage` | Progress bar | Visual percentage |
| `milestones` | Timeline | Render checklist with states |
| `actionPlan` | Phases | Accordion sections |

**Loading Strategy**: Full page skeleton, then hydrate sections

**Acceptance Criteria**:
- [x] Plan loads correctly
- [x] Progress updates reflect in UI
- [x] Milestone completion visual
- [x] Pause/resume works

---

### QA-160: Competitor Intelligence Test Suite
**Goal**: Comprehensive testing for competitor module

**Test Types**:
- [x] Unit Tests (FE - Vitest)
- [x] Unit Tests (BE - JUnit 5)
- [x] Integration Tests (Testcontainers)
- [x] E2E Tests (Playwright)

**Test Cases**:
| ID | Type | Scenario | Expected Result | Priority |
|----|------|----------|-----------------|----------|
| TC-160-001 | Happy Path | Add competitor | Competitor created, analysis queued | P0 |
| TC-160-002 | Happy Path | View competitor details | Full profile with metrics displayed | P0 |
| TC-160-003 | Happy Path | Generate overtake plan | Plan created with milestones | P0 |
| TC-160-004 | Edge Case | Add competitor at plan limit | Error shown with upgrade prompt | P1 |
| TC-160-005 | Edge Case | Add duplicate domain | Duplicate error shown | P1 |
| TC-160-006 | Edge Case | Competitor with no data | Graceful empty state | P1 |
| TC-160-007 | Error Case | External API failure | Cached data shown with warning | P1 |
| TC-160-008 | Happy Path | Configure alerts | Settings saved, alerts triggered | P0 |
| TC-160-009 | Happy Path | View content gaps | Gaps listed with actions | P0 |
| TC-160-010 | Integration | Create brief from gap | Navigates to content with data | P1 |

**Test Data Setup**:
- 5 test competitors with varied metrics
- Historical metrics data for trend testing
- Content gap fixtures
- Alert configuration presets

**Mocking Strategy**:
- Mock external SEO data APIs (SEMrush, Clearbit)
- Mock AI recommendations for predictable tests
- Mock Slack webhook calls

**Acceptance Criteria**:
- [x] 85%+ code coverage
- [x] All P0 tests passing
- [x] All P1 tests passing
- [x] External API mocking stable

---

## Coverage Checklist

| PRD Section | Story IDs | Status |
|-------------|-----------|--------|
| Competitor Monitoring | BE-160, BE-161, FE-160, FE-162 | ✅ Complete |
| Strategy Cloning | BE-162, BE-163, FE-164, FE-165 | ✅ Complete |
| Market Positioning | FE-163, INT-160 | ✅ Complete |
| Competitor Alerts | BE-165, FE-167 | ✅ Complete |
| Overtake Calculator | BE-164, FE-166, INT-162 | ✅ Complete |
| Content Gap Analysis | BE-162, FE-164, INT-161 | ✅ Complete |
| Testing | QA-160 | ✅ Complete |

---

## Module Dependencies Graph

```
MOD-08 (Competitor Intelligence)
├── MOD-01 (Infrastructure) - Required
├── MOD-02 (Auth) - Required
├── MOD-05 (Content Intelligence) - For content brief creation
└── MOD-06 (SEO Engine) - For keyword/ranking data sharing
```

---

## Release Criteria for MOD-08

**MVP Requirements**:
- [x] Add and track up to 20 competitors
- [x] View competitor metrics and comparison
- [x] Basic content gap identification
- [x] In-app alerts for competitor activities

**Full Release Requirements**:
- [x] All plan limits enforced
- [x] Overtake plan generation
- [x] AI strategy recommendations
- [x] Market positioning dashboard
- [x] Email and Slack alert delivery
- [x] Export functionality
