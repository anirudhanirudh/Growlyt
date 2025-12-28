# MOD-09: Conversion Rate Optimization Engine

## Module Overview

**Purpose**: Provide comprehensive conversion optimization tools including A/B testing, behavior analytics, personalization, and AI-driven recommendations to maximize website conversions.

**Outcomes**:
- Users can run A/B tests on any page element
- Heatmaps and session recordings reveal user behavior
- Personalization engine adapts content to visitor context
- AI automatically generates and implements winning variations
- Clear attribution of conversion improvements

**Screens**:
- CRO Dashboard (overview and active experiments)
- Experiments List (all A/B tests)
- Create/Edit Experiment
- Experiment Results
- Heatmaps Dashboard
- Session Recordings List
- Session Recording Player
- Personalization Rules
- Form Analytics
- CRO Recommendations

**APIs**:
- `POST /api/v1/experiments` - Create A/B test
- `GET /api/v1/experiments` - List experiments
- `GET /api/v1/experiments/{id}` - Get experiment details
- `PUT /api/v1/experiments/{id}` - Update experiment
- `POST /api/v1/experiments/{id}/start` - Start experiment
- `POST /api/v1/experiments/{id}/stop` - Stop experiment
- `POST /api/v1/experiments/{id}/winner` - Declare winner
- `GET /api/v1/experiments/{id}/results` - Get results
- `GET /api/v1/heatmaps` - List heatmaps
- `GET /api/v1/heatmaps/{pageId}` - Get page heatmap data
- `GET /api/v1/sessions` - List session recordings
- `GET /api/v1/sessions/{id}` - Get recording data
- `GET /api/v1/personalization/rules` - List rules
- `POST /api/v1/personalization/rules` - Create rule
- `PUT /api/v1/personalization/rules/{id}` - Update rule
- `GET /api/v1/forms/analytics` - Get form analytics
- `GET /api/v1/cro/recommendations` - Get AI recommendations

**Entities**:
- `experiments` - A/B test configurations
- `experiment_variants` - Test variations
- `experiment_events` - Conversion events
- `experiment_results` - Statistical results
- `heatmap_data` - Click/scroll heatmap data
- `session_recordings` - User session records
- `session_events` - Events within sessions
- `personalization_rules` - Personalization configurations
- `personalization_segments` - User segments
- `form_analytics` - Form field analytics
- `cro_recommendations` - AI-generated suggestions

**Dependencies**: MOD-01 (Infrastructure), MOD-02 (Auth), MOD-04 (Website Engine)

**Non-Functional Notes**:
- Minimize impact on page load (script <20KB gzipped)
- Session recording privacy compliance (mask sensitive fields)
- Statistical significance threshold: 95% confidence
- Real-time event ingestion capability
- Retention: Heatmaps 90 days, Sessions 30 days (configurable)

---

## Database Schema

```sql
-- Migration: V9.001__cro_engine_tables.sql

-- A/B Test experiments
CREATE TABLE experiments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    hypothesis TEXT, -- what we expect to prove
    experiment_type VARCHAR(30) NOT NULL DEFAULT 'ab', -- ab, multivariate, redirect
    target_pages JSONB NOT NULL, -- ["/pricing", "/contact"] or ["*"]
    target_element VARCHAR(500), -- CSS selector for element tests
    traffic_allocation INTEGER DEFAULT 100, -- percentage of traffic to include
    status VARCHAR(30) DEFAULT 'draft', -- draft, running, paused, completed, archived
    start_date TIMESTAMP,
    end_date TIMESTAMP,
    min_sample_size INTEGER DEFAULT 1000,
    confidence_level DECIMAL(5,4) DEFAULT 0.95,
    primary_metric VARCHAR(50) NOT NULL, -- conversions, clicks, time_on_page, scroll_depth
    secondary_metrics JSONB DEFAULT '[]',
    winner_variant_id UUID,
    auto_winner BOOLEAN DEFAULT FALSE, -- automatically implement winner
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    created_by UUID REFERENCES users(id)
);

CREATE INDEX idx_experiments_org ON experiments(organization_id);
CREATE INDEX idx_experiments_website ON experiments(website_id);
CREATE INDEX idx_experiments_status ON experiments(organization_id, status);

-- Experiment variants
CREATE TABLE experiment_variants (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    experiment_id UUID NOT NULL REFERENCES experiments(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL, -- "Control", "Variant A", "Variant B"
    is_control BOOLEAN DEFAULT FALSE,
    traffic_weight INTEGER DEFAULT 50, -- percentage allocation
    changes JSONB NOT NULL, -- [{selector: ".cta", property: "text", value: "Get Started Now"}]
    redirect_url VARCHAR(2000), -- for redirect tests
    description TEXT,
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_experiment_variants_experiment ON experiment_variants(experiment_id);

-- Experiment events (high-volume table)
CREATE TABLE experiment_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    experiment_id UUID NOT NULL REFERENCES experiments(id) ON DELETE CASCADE,
    variant_id UUID NOT NULL REFERENCES experiment_variants(id) ON DELETE CASCADE,
    visitor_id VARCHAR(100) NOT NULL, -- anonymous visitor ID
    session_id VARCHAR(100),
    event_type VARCHAR(50) NOT NULL, -- impression, click, conversion, goal_1, goal_2
    event_value DECIMAL(12,2), -- for revenue tracking
    page_url VARCHAR(2000),
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_experiment_events_experiment ON experiment_events(experiment_id);
CREATE INDEX idx_experiment_events_variant ON experiment_events(variant_id);
CREATE INDEX idx_experiment_events_visitor ON experiment_events(visitor_id);
CREATE INDEX idx_experiment_events_created ON experiment_events(experiment_id, created_at);

-- Partition by month for performance
-- CREATE TABLE experiment_events_2024_01 PARTITION OF experiment_events
--     FOR VALUES FROM ('2024-01-01') TO ('2024-02-01');

-- Experiment results (calculated periodically)
CREATE TABLE experiment_results (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    experiment_id UUID NOT NULL REFERENCES experiments(id) ON DELETE CASCADE,
    variant_id UUID NOT NULL REFERENCES experiment_variants(id) ON DELETE CASCADE,
    calculated_at TIMESTAMP DEFAULT NOW(),
    impressions INTEGER DEFAULT 0,
    conversions INTEGER DEFAULT 0,
    conversion_rate DECIMAL(10,6),
    revenue DECIMAL(12,2) DEFAULT 0,
    avg_revenue_per_visitor DECIMAL(10,4),
    confidence DECIMAL(5,4), -- statistical confidence vs control
    uplift DECIMAL(10,4), -- percentage improvement vs control
    is_significant BOOLEAN DEFAULT FALSE,
    is_winner BOOLEAN DEFAULT FALSE,
    metadata JSONB DEFAULT '{}'
);

CREATE INDEX idx_experiment_results_experiment ON experiment_results(experiment_id);
CREATE UNIQUE INDEX idx_experiment_results_latest ON experiment_results(experiment_id, variant_id, calculated_at DESC);

-- Heatmap data aggregation
CREATE TABLE heatmap_data (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,
    page_url VARCHAR(2000) NOT NULL,
    page_url_hash VARCHAR(64) NOT NULL, -- for faster lookups
    heatmap_type VARCHAR(30) NOT NULL, -- click, scroll, move, attention
    device_type VARCHAR(20) DEFAULT 'desktop', -- desktop, tablet, mobile
    date_bucket DATE NOT NULL,
    data_points JSONB NOT NULL, -- [{x: 100, y: 200, count: 45}, ...]
    total_sessions INTEGER DEFAULT 0,
    viewport_width INTEGER,
    viewport_height INTEGER,
    page_height INTEGER,
    created_at TIMESTAMP DEFAULT NOW(),
    UNIQUE(website_id, page_url_hash, heatmap_type, device_type, date_bucket)
);

CREATE INDEX idx_heatmap_data_page ON heatmap_data(website_id, page_url_hash);
CREATE INDEX idx_heatmap_data_date ON heatmap_data(website_id, date_bucket DESC);

-- Session recordings
CREATE TABLE session_recordings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,
    visitor_id VARCHAR(100) NOT NULL,
    session_id VARCHAR(100) NOT NULL,
    started_at TIMESTAMP NOT NULL,
    ended_at TIMESTAMP,
    duration_seconds INTEGER,
    page_count INTEGER DEFAULT 1,
    entry_page VARCHAR(2000),
    exit_page VARCHAR(2000),
    device_type VARCHAR(20),
    browser VARCHAR(50),
    os VARCHAR(50),
    country VARCHAR(2),
    city VARCHAR(100),
    converted BOOLEAN DEFAULT FALSE,
    conversion_value DECIMAL(12,2),
    frustration_score INTEGER, -- 0-100 based on rage clicks, errors
    is_starred BOOLEAN DEFAULT FALSE,
    tags JSONB DEFAULT '[]',
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_session_recordings_org ON session_recordings(organization_id);
CREATE INDEX idx_session_recordings_website ON session_recordings(website_id);
CREATE INDEX idx_session_recordings_visitor ON session_recordings(visitor_id);
CREATE INDEX idx_session_recordings_started ON session_recordings(website_id, started_at DESC);
CREATE INDEX idx_session_recordings_converted ON session_recordings(website_id, converted);
CREATE INDEX idx_session_recordings_frustrated ON session_recordings(website_id, frustration_score DESC);

-- Session events (stored in compressed format)
CREATE TABLE session_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    recording_id UUID NOT NULL REFERENCES session_recordings(id) ON DELETE CASCADE,
    sequence_number INTEGER NOT NULL,
    timestamp_offset INTEGER NOT NULL, -- ms from session start
    event_type VARCHAR(30) NOT NULL, -- dom, scroll, click, resize, input, error
    event_data JSONB NOT NULL, -- compressed event payload
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_session_events_recording ON session_events(recording_id, sequence_number);

-- Personalization rules
CREATE TABLE personalization_rules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    is_enabled BOOLEAN DEFAULT TRUE,
    priority INTEGER DEFAULT 50, -- higher = evaluated first
    conditions JSONB NOT NULL, -- [{type: "visitor_type", operator: "eq", value: "returning"}]
    target_pages JSONB DEFAULT '["*"]',
    changes JSONB NOT NULL, -- [{selector: ".hero-cta", property: "text", value: "Welcome Back!"}]
    start_date TIMESTAMP,
    end_date TIMESTAMP,
    impressions INTEGER DEFAULT 0,
    conversions INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    created_by UUID REFERENCES users(id)
);

CREATE INDEX idx_personalization_rules_org ON personalization_rules(organization_id);
CREATE INDEX idx_personalization_rules_website ON personalization_rules(website_id);
CREATE INDEX idx_personalization_rules_enabled ON personalization_rules(website_id, is_enabled);

-- Personalization segments
CREATE TABLE personalization_segments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    segment_type VARCHAR(30) NOT NULL, -- behavioral, demographic, source, custom
    conditions JSONB NOT NULL,
    estimated_size INTEGER, -- estimated % of traffic
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_personalization_segments_org ON personalization_segments(organization_id);

-- Form analytics
CREATE TABLE form_analytics (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,
    form_id VARCHAR(255) NOT NULL,
    page_url VARCHAR(2000),
    date_bucket DATE NOT NULL,
    total_views INTEGER DEFAULT 0,
    total_starts INTEGER DEFAULT 0,
    total_submissions INTEGER DEFAULT 0,
    total_abandons INTEGER DEFAULT 0,
    avg_time_to_complete INTEGER, -- seconds
    field_analytics JSONB DEFAULT '[]', -- per-field metrics
    drop_off_points JSONB DEFAULT '[]', -- where users abandon
    created_at TIMESTAMP DEFAULT NOW(),
    UNIQUE(website_id, form_id, date_bucket)
);

CREATE INDEX idx_form_analytics_website ON form_analytics(website_id);
CREATE INDEX idx_form_analytics_form ON form_analytics(website_id, form_id);
CREATE INDEX idx_form_analytics_date ON form_analytics(website_id, date_bucket DESC);

-- CRO AI recommendations
CREATE TABLE cro_recommendations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,
    page_url VARCHAR(2000),
    recommendation_type VARCHAR(50) NOT NULL, -- cta, form, layout, copy, speed
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    evidence TEXT, -- data supporting the recommendation
    suggested_changes JSONB, -- specific changes to implement
    expected_impact VARCHAR(20), -- low, medium, high
    effort_level VARCHAR(20),
    priority INTEGER DEFAULT 50,
    status VARCHAR(30) DEFAULT 'pending', -- pending, testing, implemented, dismissed
    related_experiment_id UUID REFERENCES experiments(id),
    generated_at TIMESTAMP DEFAULT NOW(),
    actioned_at TIMESTAMP,
    metadata JSONB DEFAULT '{}'
);

CREATE INDEX idx_cro_recommendations_org ON cro_recommendations(organization_id);
CREATE INDEX idx_cro_recommendations_website ON cro_recommendations(website_id);
CREATE INDEX idx_cro_recommendations_status ON cro_recommendations(website_id, status);

-- Update triggers
CREATE TRIGGER update_experiments_timestamp
    BEFORE UPDATE ON experiments
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_personalization_rules_timestamp
    BEFORE UPDATE ON personalization_rules
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
```

---

## API Specifications

### Create Experiment
**Endpoint**: `POST /api/v1/experiments`
**Auth**: Bearer Token (Editor+)
**Description**: Create a new A/B test experiment

**Request Body**:
```json
{
  "name": "Homepage CTA Test",
  "description": "Testing different CTA button text",
  "hypothesis": "A more action-oriented CTA will increase conversions",
  "experimentType": "ab",
  "websiteId": "website-uuid",
  "targetPages": ["/", "/pricing"],
  "targetElement": ".hero-cta",
  "trafficAllocation": 100,
  "primaryMetric": "conversions",
  "secondaryMetrics": ["clicks", "time_on_page"],
  "minSampleSize": 1000,
  "confidenceLevel": 0.95,
  "autoWinner": false,
  "variants": [
    {
      "name": "Control",
      "isControl": true,
      "trafficWeight": 50,
      "changes": []
    },
    {
      "name": "Variant A",
      "isControl": false,
      "trafficWeight": 50,
      "changes": [
        {
          "selector": ".hero-cta",
          "property": "text",
          "value": "Start Free Trial"
        },
        {
          "selector": ".hero-cta",
          "property": "backgroundColor",
          "value": "#22c55e"
        }
      ]
    }
  ]
}
```

**Response (201 Created)**:
```json
{
  "id": "uuid",
  "name": "Homepage CTA Test",
  "status": "draft",
  "variants": [
    {"id": "uuid", "name": "Control", "isControl": true, "trafficWeight": 50},
    {"id": "uuid", "name": "Variant A", "isControl": false, "trafficWeight": 50}
  ],
  "createdAt": "2024-01-15T10:00:00Z",
  "message": "Experiment created. Start when ready."
}
```

**Error Response (400)**:
```json
{
  "code": "VALIDATION_ERROR",
  "message": "Invalid experiment configuration",
  "details": [
    {"field": "variants", "error": "At least 2 variants required"},
    {"field": "trafficWeight", "error": "Weights must sum to 100"}
  ]
}
```

### Start Experiment
**Endpoint**: `POST /api/v1/experiments/{id}/start`
**Auth**: Bearer Token (Editor+)
**Description**: Start running an experiment

**Response (200)**:
```json
{
  "id": "uuid",
  "status": "running",
  "startDate": "2024-01-15T10:00:00Z",
  "message": "Experiment started. Tracking will begin immediately."
}
```

**Error Response (400)**:
```json
{
  "code": "EXPERIMENT_NOT_READY",
  "message": "Experiment cannot be started",
  "details": {
    "reason": "At least one variant must have changes defined"
  }
}
```

### Get Experiment Results
**Endpoint**: `GET /api/v1/experiments/{id}/results`
**Auth**: Bearer Token (Viewer+)
**Description**: Get current experiment results

**Response (200)**:
```json
{
  "experimentId": "uuid",
  "name": "Homepage CTA Test",
  "status": "running",
  "startDate": "2024-01-15T10:00:00Z",
  "runtime": {
    "days": 7,
    "hours": 3
  },
  "summary": {
    "totalVisitors": 4520,
    "totalConversions": 312,
    "overallConversionRate": 0.069,
    "statisticalPower": 0.82,
    "estimatedTimeToSignificance": "3 days"
  },
  "variants": [
    {
      "id": "uuid",
      "name": "Control",
      "isControl": true,
      "impressions": 2245,
      "conversions": 145,
      "conversionRate": 0.0646,
      "revenue": 14500,
      "avgRevenuePerVisitor": 6.46,
      "confidence": null,
      "uplift": null,
      "isSignificant": false,
      "isWinner": false
    },
    {
      "id": "uuid",
      "name": "Variant A",
      "isControl": false,
      "impressions": 2275,
      "conversions": 167,
      "conversionRate": 0.0734,
      "revenue": 16700,
      "avgRevenuePerVisitor": 7.34,
      "confidence": 0.912,
      "uplift": 0.136,
      "isSignificant": false,
      "isWinner": false
    }
  ],
  "timeline": [
    {
      "date": "2024-01-15",
      "control": {"impressions": 320, "conversions": 21},
      "variantA": {"impressions": 325, "conversions": 24}
    }
  ],
  "recommendations": {
    "action": "continue",
    "reason": "Approaching statistical significance. Continue for 3 more days.",
    "variantLeading": "Variant A",
    "leadingUplift": "13.6%"
  }
}
```

### Declare Winner
**Endpoint**: `POST /api/v1/experiments/{id}/winner`
**Auth**: Bearer Token (Editor+)
**Description**: Manually declare a winning variant

**Request Body**:
```json
{
  "variantId": "uuid",
  "implementImmediately": true
}
```

**Response (200)**:
```json
{
  "experimentId": "uuid",
  "status": "completed",
  "winnerVariantId": "uuid",
  "winnerName": "Variant A",
  "implementedAt": "2024-01-22T10:00:00Z",
  "message": "Variant A declared winner and changes implemented."
}
```

### Get Heatmap Data
**Endpoint**: `GET /api/v1/heatmaps/{pageId}`
**Auth**: Bearer Token (Viewer+)
**Description**: Get heatmap data for a page

**Query Parameters**:
- `type` - Heatmap type (click, scroll, move, attention)
- `device` - Device type (desktop, tablet, mobile)
- `startDate`, `endDate` - Date range

**Response (200)**:
```json
{
  "pageUrl": "/pricing",
  "heatmapType": "click",
  "deviceType": "desktop",
  "dateRange": {
    "start": "2024-01-08",
    "end": "2024-01-15"
  },
  "totalSessions": 1250,
  "viewportWidth": 1920,
  "viewportHeight": 1080,
  "pageHeight": 4500,
  "dataPoints": [
    {"x": 960, "y": 350, "count": 245, "element": ".cta-primary"},
    {"x": 150, "y": 200, "count": 180, "element": ".nav-link"},
    {"x": 800, "y": 1200, "count": 120, "element": ".pricing-card"}
  ],
  "scrollDepth": {
    "25": 98,
    "50": 82,
    "75": 54,
    "100": 28
  },
  "topClickedElements": [
    {"selector": ".cta-primary", "clicks": 245, "percentage": 19.6},
    {"selector": ".nav-link", "clicks": 180, "percentage": 14.4},
    {"selector": ".pricing-card", "clicks": 120, "percentage": 9.6}
  ]
}
```

### List Session Recordings
**Endpoint**: `GET /api/v1/sessions`
**Auth**: Bearer Token (Viewer+)
**Description**: List session recordings with filters

**Query Parameters**:
- `websiteId` - Filter by website
- `converted` - Filter by conversion (true/false)
- `minDuration` - Minimum duration in seconds
- `minFrustration` - Minimum frustration score
- `device` - Device type filter
- `startDate`, `endDate` - Date range
- `page`, `size` - Pagination

**Response (200)**:
```json
{
  "items": [
    {
      "id": "uuid",
      "visitorId": "v_abc123",
      "startedAt": "2024-01-15T10:00:00Z",
      "duration": 245,
      "pageCount": 5,
      "entryPage": "/",
      "exitPage": "/pricing",
      "deviceType": "desktop",
      "browser": "Chrome",
      "country": "US",
      "converted": true,
      "conversionValue": 99.00,
      "frustrationScore": 15,
      "tags": ["converted", "viewed-pricing"],
      "isStarred": false
    }
  ],
  "pagination": {
    "page": 1,
    "size": 20,
    "total": 1250,
    "totalPages": 63
  },
  "summary": {
    "totalRecordings": 1250,
    "avgDuration": 180,
    "conversionRate": 0.068,
    "highFrustration": 45
  }
}
```

### Get Session Recording
**Endpoint**: `GET /api/v1/sessions/{id}`
**Auth**: Bearer Token (Viewer+)
**Description**: Get full session recording data for playback

**Response (200)**:
```json
{
  "id": "uuid",
  "visitorId": "v_abc123",
  "startedAt": "2024-01-15T10:00:00Z",
  "duration": 245,
  "pages": [
    {
      "url": "/",
      "title": "Home",
      "enterTime": 0,
      "exitTime": 45000,
      "scrollDepth": 80
    },
    {
      "url": "/pricing",
      "title": "Pricing",
      "enterTime": 45000,
      "exitTime": 120000,
      "scrollDepth": 100
    }
  ],
  "events": [
    {
      "timestamp": 0,
      "type": "dom",
      "data": {"html": "...", "width": 1920, "height": 1080}
    },
    {
      "timestamp": 1500,
      "type": "scroll",
      "data": {"x": 0, "y": 350}
    },
    {
      "timestamp": 3200,
      "type": "click",
      "data": {"x": 960, "y": 400, "target": ".cta-primary"}
    }
  ],
  "frustrationEvents": [
    {
      "timestamp": 85000,
      "type": "rage_click",
      "location": {"x": 500, "y": 600},
      "element": ".dropdown-menu"
    }
  ],
  "metadata": {
    "browser": "Chrome 120",
    "os": "Windows 11",
    "device": "desktop",
    "screenSize": "1920x1080",
    "country": "US",
    "city": "New York"
  }
}
```

### Create Personalization Rule
**Endpoint**: `POST /api/v1/personalization/rules`
**Auth**: Bearer Token (Editor+)
**Description**: Create a personalization rule

**Request Body**:
```json
{
  "websiteId": "uuid",
  "name": "Returning Visitor Welcome",
  "description": "Show personalized welcome for returning visitors",
  "priority": 60,
  "conditions": [
    {"type": "visitor_type", "operator": "eq", "value": "returning"},
    {"type": "visit_count", "operator": "gte", "value": 3}
  ],
  "targetPages": ["/"],
  "changes": [
    {
      "selector": ".hero-title",
      "property": "text",
      "value": "Welcome Back!"
    },
    {
      "selector": ".hero-cta",
      "property": "text",
      "value": "Continue Where You Left Off"
    }
  ],
  "startDate": "2024-01-15T00:00:00Z",
  "endDate": null
}
```

**Response (201 Created)**:
```json
{
  "id": "uuid",
  "name": "Returning Visitor Welcome",
  "isEnabled": true,
  "priority": 60,
  "estimatedReach": "~15% of visitors",
  "createdAt": "2024-01-15T10:00:00Z"
}
```

### Get Form Analytics
**Endpoint**: `GET /api/v1/forms/analytics`
**Auth**: Bearer Token (Viewer+)
**Description**: Get form performance analytics

**Query Parameters**:
- `websiteId` - Website filter
- `formId` - Specific form filter
- `startDate`, `endDate` - Date range

**Response (200)**:
```json
{
  "forms": [
    {
      "formId": "contact-form",
      "pageUrl": "/contact",
      "metrics": {
        "views": 1200,
        "starts": 450,
        "submissions": 180,
        "abandons": 270,
        "conversionRate": 0.40,
        "avgTimeToComplete": 85
      },
      "fieldAnalytics": [
        {
          "fieldName": "name",
          "fieldType": "text",
          "interactionRate": 0.95,
          "avgTimeSpent": 8,
          "errorRate": 0.02,
          "dropOffRate": 0.05
        },
        {
          "fieldName": "email",
          "fieldType": "email",
          "interactionRate": 0.92,
          "avgTimeSpent": 12,
          "errorRate": 0.08,
          "dropOffRate": 0.10
        },
        {
          "fieldName": "phone",
          "fieldType": "tel",
          "interactionRate": 0.75,
          "avgTimeSpent": 15,
          "errorRate": 0.15,
          "dropOffRate": 0.25
        }
      ],
      "dropOffPoints": [
        {"afterField": "email", "percentage": 0.15},
        {"afterField": "phone", "percentage": 0.35}
      ],
      "recommendations": [
        "Phone field has highest drop-off. Consider making it optional.",
        "Email validation errors are high. Improve inline validation."
      ]
    }
  ]
}
```

### Get CRO Recommendations
**Endpoint**: `GET /api/v1/cro/recommendations`
**Auth**: Bearer Token (Viewer+)
**Description**: Get AI-generated CRO recommendations

**Response (200)**:
```json
{
  "items": [
    {
      "id": "uuid",
      "pageUrl": "/pricing",
      "type": "cta",
      "title": "Move CTA above the fold",
      "description": "67% of users scroll past the primary CTA before seeing it. Moving it higher could increase visibility and conversions.",
      "evidence": "Based on scroll depth data from 1,250 sessions, 67% of users don't reach the current CTA position before leaving.",
      "suggestedChanges": [
        {
          "selector": ".pricing-cta",
          "action": "move",
          "target": "after:.pricing-header"
        }
      ],
      "expectedImpact": "high",
      "effortLevel": "low",
      "priority": 92,
      "status": "pending"
    },
    {
      "id": "uuid",
      "pageUrl": "/contact",
      "type": "form",
      "title": "Simplify contact form",
      "description": "Phone field causes 25% drop-off. Making it optional or removing it could reduce friction.",
      "evidence": "Form analytics show 25% of users abandon after reaching phone field.",
      "expectedImpact": "medium",
      "effortLevel": "low",
      "priority": 78,
      "status": "pending"
    }
  ],
  "summary": {
    "total": 12,
    "highImpact": 4,
    "implemented": 2
  }
}
```

---

## Story Breakdown

### BE-170: Experiment Management Service
**Goal**: Implement A/B testing experiment CRUD and lifecycle

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/experiments` | POST | Editor+ | Create experiment |
| `/api/v1/experiments` | GET | Viewer+ | List experiments |
| `/api/v1/experiments/{id}` | GET | Viewer+ | Get experiment |
| `/api/v1/experiments/{id}` | PUT | Editor+ | Update experiment |
| `/api/v1/experiments/{id}` | DELETE | Admin+ | Delete experiment |
| `/api/v1/experiments/{id}/start` | POST | Editor+ | Start experiment |
| `/api/v1/experiments/{id}/stop` | POST | Editor+ | Stop experiment |
| `/api/v1/experiments/{id}/winner` | POST | Editor+ | Declare winner |

**Business Rules**:
- Variants must have traffic weights summing to 100
- At least 2 variants required (including control)
- Cannot modify running experiment's core settings
- Auto-stop after reaching statistical significance if configured
- Implement winner changes to live site on declaration

**Validation Rules**:
- `name`: Required, 1-255 characters
- `variants`: Minimum 2, one must be control
- `trafficAllocation`: 1-100 percentage
- `confidenceLevel`: 0.80-0.99

**Acceptance Criteria**:
- [x] Create experiment with variants
- [x] Start/stop lifecycle works
- [x] Winner declaration implements changes
- [x] Cannot edit running experiment core config
- [x] Validation errors return detailed messages

**Implemented Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/service/ExperimentService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/controller/CroController.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/entity/Experiment.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/entity/ExperimentVariant.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/repository/ExperimentRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/repository/ExperimentVariantRepository.java`
- `/growlyt-backend/src/test/java/com/growlyt/unit/cro/ExperimentServiceTest.java`

---

### BE-171: Experiment Event Tracking Service
**Goal**: High-performance event ingestion for experiments

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/experiments/track` | POST | API Key | Track experiment event |
| `/api/v1/experiments/{id}/results` | GET | Viewer+ | Get results |

**Event Types**:
- `impression` - Variant shown to visitor
- `click` - Click on tested element
- `conversion` - Goal completed
- `revenue` - Revenue attributed

**Business Rules**:
- Consistent variant assignment per visitor (cookie-based)
- Deduplicate impressions per session
- Attribute conversions to experiment within session window
- Calculate results every 5 minutes (configurable)

**Performance Considerations**:
- Batch event inserts (flush every 1 second or 100 events)
- Use connection pooling for high throughput
- Partition events table by month
- Redis for visitor-variant assignment cache

**Statistical Calculations**:
- Chi-squared test for significance
- Bayesian probability for winner determination
- Minimum detectable effect calculation

**Acceptance Criteria**:
- [x] Events tracked at high volume (1000/sec)
- [x] Visitor-variant assignment consistent
- [x] Results calculated correctly
- [x] Statistical significance accurate

**Implemented Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/service/ExperimentEventService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/entity/ExperimentEvent.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/entity/ExperimentResult.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/entity/VisitorVariantAssignment.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/repository/ExperimentEventRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/repository/ExperimentResultRepository.java`

---

### BE-172: Heatmap Data Service
**Goal**: Collect and aggregate user behavior data for heatmaps

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/heatmaps/track` | POST | API Key | Track behavior event |
| `/api/v1/heatmaps` | GET | Viewer+ | List available heatmaps |
| `/api/v1/heatmaps/{pageId}` | GET | Viewer+ | Get heatmap data |

**Heatmap Types**:
- `click` - Click locations
- `scroll` - Scroll depth distribution
- `move` - Mouse movement paths
- `attention` - Time spent looking at areas

**Business Rules**:
- Aggregate data by page, device type, and date
- Sample high-traffic pages (configurable sampling rate)
- Normalize coordinates to percentage for responsive display
- Retain 90 days of data (configurable)

**Performance Considerations**:
- Pre-aggregate data hourly
- Compress coordinate data
- Use materialized views for common queries

**Acceptance Criteria**:
- [x] Click data collected and aggregated
- [x] Scroll depth tracked accurately
- [x] Device-specific heatmaps available
- [x] Date range filtering works
- [x] Data retention enforced

**Implemented Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/service/HeatmapService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/entity/HeatmapData.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/entity/HeatmapEvent.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/repository/HeatmapDataRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/repository/HeatmapEventRepository.java`
- `/growlyt-backend/src/test/java/com/growlyt/unit/cro/HeatmapServiceTest.java`

---

### BE-173: Session Recording Service
**Goal**: Capture and playback user sessions

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/sessions/track` | POST | API Key | Stream session events |
| `/api/v1/sessions` | GET | Viewer+ | List recordings |
| `/api/v1/sessions/{id}` | GET | Viewer+ | Get recording |
| `/api/v1/sessions/{id}/star` | POST | Viewer+ | Star recording |
| `/api/v1/sessions/{id}/tag` | POST | Viewer+ | Add tag |

**Event Types Captured**:
- `dom` - DOM snapshots (incremental)
- `scroll` - Scroll position
- `click` - Click events
- `input` - Form input (masked)
- `resize` - Viewport resize
- `error` - JavaScript errors

**Privacy Compliance**:
- Mask sensitive fields (password, credit card, SSN patterns)
- Exclude configured elements (.no-record class)
- Honor Do Not Track
- GDPR-compliant data handling

**Business Rules**:
- Compress event data (typically 90% compression)
- Calculate frustration score from rage clicks, errors, rapid back/forth
- Auto-tag converted sessions
- Retention: 30 days default (configurable)

**Acceptance Criteria**:
- [x] Sessions captured with all events
- [x] Sensitive data properly masked
- [x] Playback reconstructs session accurately
- [x] Frustration detection works
- [x] Storage efficient (< 100KB per session avg)

**Implemented Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/service/SessionRecordingService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/entity/SessionRecording.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/entity/SessionEvent.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/repository/SessionRecordingRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/repository/SessionEventRepository.java`
- `/growlyt-backend/src/test/java/com/growlyt/unit/cro/SessionRecordingServiceTest.java`

---

### BE-174: Personalization Engine Service
**Goal**: Deliver personalized content based on visitor segments

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/personalization/evaluate` | POST | API Key | Evaluate rules for visitor |
| `/api/v1/personalization/rules` | GET | Viewer+ | List rules |
| `/api/v1/personalization/rules` | POST | Editor+ | Create rule |
| `/api/v1/personalization/rules/{id}` | PUT | Editor+ | Update rule |
| `/api/v1/personalization/rules/{id}` | DELETE | Admin+ | Delete rule |
| `/api/v1/personalization/segments` | GET | Viewer+ | List segments |

**Condition Types**:
- `visitor_type` - new, returning
- `visit_count` - number of visits
- `referrer` - traffic source
- `geo_country`, `geo_city` - location
- `device` - desktop, mobile, tablet
- `time_of_day` - morning, afternoon, evening
- `page_history` - pages visited this session
- `custom_property` - custom data layer values

**Business Rules**:
- Evaluate rules by priority order
- First matching rule wins
- Track impressions and conversions per rule
- Rules can have start/end dates

**Acceptance Criteria**:
- [x] Rules evaluated correctly
- [x] Priority ordering works
- [x] All condition types functional
- [x] Metrics tracked per rule
- [x] Date scheduling works

**Implemented Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/service/PersonalizationService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/entity/PersonalizationRule.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/entity/PersonalizationSegment.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/repository/PersonalizationRuleRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/repository/PersonalizationSegmentRepository.java`
- `/growlyt-backend/src/test/java/com/growlyt/unit/cro/PersonalizationServiceTest.java`

---

### BE-175: Form Analytics Service
**Goal**: Track and analyze form performance

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/forms/track` | POST | API Key | Track form event |
| `/api/v1/forms/analytics` | GET | Viewer+ | Get form analytics |

**Tracked Events**:
- `form_view` - Form rendered
- `field_focus` - User enters field
- `field_blur` - User leaves field
- `field_error` - Validation error
- `form_submit` - Successful submission
- `form_abandon` - User leaves without submitting

**Calculated Metrics**:
- Conversion rate (submissions / views)
- Field completion rate
- Average time per field
- Error rate per field
- Drop-off rate per field

**Acceptance Criteria**:
- [x] All form events tracked
- [x] Per-field analytics calculated
- [x] Drop-off points identified
- [x] Time metrics accurate
- [x] Error tracking works

**Implemented Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/service/FormAnalyticsService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/entity/FormAnalytics.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/entity/FormEvent.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/repository/FormAnalyticsRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/repository/FormEventRepository.java`
- `/growlyt-backend/src/test/java/com/growlyt/unit/cro/FormAnalyticsServiceTest.java`

---

### BE-176: CRO Recommendations Engine
**Goal**: Generate AI-powered conversion recommendations

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/cro/recommendations` | GET | Viewer+ | Get recommendations |
| `/api/v1/cro/recommendations/{id}/action` | POST | Editor+ | Act on recommendation |

**AI Analysis Inputs**:
- Heatmap data patterns
- Session recording insights (frustration events)
- Form analytics (drop-offs, errors)
- A/B test results history
- Industry benchmarks

**Recommendation Types**:
- `cta` - Call-to-action improvements
- `form` - Form optimization
- `layout` - Page layout changes
- `copy` - Text/content improvements
- `speed` - Performance optimization

**Business Rules**:
- Generate recommendations weekly
- Prioritize by expected impact and effort
- Link recommendations to experiment creation
- Track acceptance/dismissal

**Acceptance Criteria**:
- [x] AI generates relevant recommendations
- [x] Priority scoring accurate
- [x] Create experiment from recommendation works
- [x] Dismissal with reason captured

**Implemented Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/service/CroRecommendationService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/service/CroDashboardService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/entity/CroRecommendation.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/cro/repository/CroRecommendationRepository.java`

---

### FE-170: CRO Dashboard
**Goal**: Build main CRO overview dashboard

**Wireframe**:
```
+------------------------------------------------------------------+
| Conversion Optimization                     [Create Experiment]  |
+------------------------------------------------------------------+
| Summary (Last 30 Days)                                           |
| +------------+ +------------+ +------------+ +------------+      |
| | Experiments| | Avg Uplift | | Sessions   | | Conversions|      |
| | Running    | | Winner     | | Recorded   | | Tracked    |      |
| | 3          | | +14.2%     | | 12,450     | | 845        |      |
| +------------+ +------------+ +------------+ +------------+      |
+------------------------------------------------------------------+
| Active Experiments                           [View All]          |
| +------------------------------------------------------------+  |
| | Homepage CTA Test                 Running 7 days            |  |
| | Variant A leading +13.6% | 91% confidence | [View Results] |  |
| +------------------------------------------------------------+  |
| | Pricing Page Layout               Running 3 days            |  |
| | Control leading +2.1% | 45% confidence   | [View Results]  |  |
| +------------------------------------------------------------+  |
+------------------------------------------------------------------+
| CRO Insights                                 [View All]          |
| +------------------------------------------------------------+  |
| | [!] HIGH IMPACT: Move pricing CTA above fold               |  |
| |     67% of users miss current position         [Test This] |  |
| +------------------------------------------------------------+  |
+------------------------------------------------------------------+
| Quick Actions                                                    |
| [View Heatmaps] [Session Recordings] [Form Analytics]            |
+------------------------------------------------------------------+
```

**UX Behaviors**:
- Empty State: "Start optimizing your conversions"
- Loading State: Skeleton metrics and experiment cards
- Real-time updates for running experiments

**Components**:
- Summary metric cards
- Active experiments list
- CRO insights/recommendations
- Quick action buttons

**Analytics Events**:
- `cro_dashboard_viewed`
- `experiment_created_initiated`
- `experiment_results_clicked`
- `recommendation_clicked`

**Acceptance Criteria**:
- [x] Summary metrics display correctly
- [x] Active experiments show status and results
- [x] Recommendations display with actions
- [x] Navigation to sub-pages works

**Implemented Files**:
- `/growlyt-frontend/src/app/cro/page.tsx`
- `/growlyt-frontend/src/types/cro.ts`
- `/growlyt-frontend/src/hooks/useCro.ts`
- `/growlyt-frontend/src/lib/api/cro.ts`
- `/growlyt-frontend/src/stores/croStore.ts`

---

### FE-171: Experiment Builder
**Goal**: Build experiment creation and configuration interface

**Wireframe**:
```
+------------------------------------------------------------------+
| Create Experiment                                            [X] |
+------------------------------------------------------------------+
| Step 1: Basic Info                                               |
| Name *                                                           |
| [Homepage CTA Test                                          ]    |
|                                                                  |
| Hypothesis                                                       |
| [A more action-oriented CTA will increase conversions       ]    |
|                                                                  |
| Primary Metric: [Conversions v]                                  |
| Secondary Metrics: [ ] Clicks [ ] Time on Page [ ] Revenue       |
+------------------------------------------------------------------+
| Step 2: Targeting                                                |
| Target Pages: [/ v] [+ Add Page]                                 |
| Target Element: [.hero-cta                                  ]    |
|                 [Click to select on page]                        |
| Traffic Allocation: [100]%                                       |
+------------------------------------------------------------------+
| Step 3: Variants                                                 |
| +------------------------------------------------------------+  |
| | Control (Original)                            Weight: 50%   |  |
| | [Preview]                                                   |  |
| +------------------------------------------------------------+  |
| | Variant A                                     Weight: 50%   |  |
| | Changes:                                                    |  |
| | - Text: "Get Started" -> "Start Free Trial"                |  |
| | - Background: #3b82f6 -> #22c55e                           |  |
| | [Edit Changes] [Preview] [Remove]                          |  |
| +------------------------------------------------------------+  |
| [+ Add Variant]                                                  |
+------------------------------------------------------------------+
| [Cancel]                              [Save Draft] [Start Test]  |
+------------------------------------------------------------------+
```

**UX Behaviors**:
- Visual element selector overlay
- Live preview of variants
- Validation on each step
- Auto-save drafts

**Components**:
- Multi-step form wizard
- Page/element selector
- Variant editor with changes list
- Preview pane
- Traffic weight sliders

**Acceptance Criteria**:
- [x] Multi-step wizard navigable
- [x] Element selector works visually
- [x] Variants configurable with changes
- [x] Traffic weights adjust dynamically
- [x] Preview shows variant correctly

**Implemented Files**:
- `/growlyt-frontend/src/app/cro/experiments/new/page.tsx`

---

### FE-172: Experiment Results Dashboard
**Goal**: Display experiment results with statistical analysis

**Wireframe**:
```
+------------------------------------------------------------------+
| Homepage CTA Test                          [Stop] [Declare Winner]|
| Status: Running | Day 7 of estimated 10                          |
+------------------------------------------------------------------+
| Summary                                                           |
| [======================-------] 72% to statistical significance  |
| Total Visitors: 4,520 | Conversions: 312 | CR: 6.9%             |
+------------------------------------------------------------------+
| Variant Performance                                               |
| +-------------------+----------+-------+--------+-------+-------+|
| | Variant           | Visitors | Conv. | Rate   | Uplift| Conf. ||
| +-------------------+----------+-------+--------+-------+-------+|
| | Control           | 2,245    | 145   | 6.46%  | -     | -     ||
| | Variant A [Lead]  | 2,275    | 167   | 7.34%  | +13.6%| 91%   ||
| +-------------------+----------+-------+--------+-------+-------+|
+------------------------------------------------------------------+
| Conversion Over Time                                              |
| [Line chart: Control vs Variant A daily conversion rates]        |
+------------------------------------------------------------------+
| Segment Analysis                                                  |
| By Device:                                                        |
| - Desktop: Variant A +18.2% | Mobile: Control +3.1%              |
| By Traffic Source:                                                |
| - Organic: Variant A +15.4% | Direct: Variant A +11.2%           |
+------------------------------------------------------------------+
| AI Recommendation                                                 |
| "Variant A is performing 13.6% better. Continue for 3 more days  |
| to reach 95% confidence. Current confidence: 91%."               |
+------------------------------------------------------------------+
```

**Components**:
- Progress indicator to significance
- Results comparison table
- Conversion timeline chart
- Segment breakdown
- AI recommendation panel
- Action buttons (stop, declare winner)

**Acceptance Criteria**:
- [x] Results display accurately
- [x] Chart shows timeline correctly
- [x] Segment analysis available
- [x] Winner declaration modal works
- [x] Stop experiment confirms action

**Implemented Files**:
- `/growlyt-frontend/src/app/cro/experiments/[experimentId]/page.tsx`

---

### FE-173: Heatmap Viewer
**Goal**: Interactive heatmap visualization

**Wireframe**:
```
+------------------------------------------------------------------+
| Heatmaps                                                          |
+------------------------------------------------------------------+
| Page: [/pricing v] Device: [Desktop v] Type: [Clicks v]          |
| Date Range: [Last 7 days v]                                       |
+------------------------------------------------------------------+
| Sessions: 1,250 | Clicks: 3,420                                   |
+------------------------------------------------------------------+
| +------------------------------------------------------------+   |
| |                                                            |   |
| |   [Semi-transparent page screenshot with heatmap overlay]  |   |
| |                                                            |   |
| |   [Hot spots shown as colored circles with opacity]        |   |
| |                                                            |   |
| |                                                            |   |
| +------------------------------------------------------------+   |
|                                                                  |
| Scroll Depth: [Visual bar showing 25/50/75/100% reached]         |
|                                                                  |
| Top Clicked Elements:                                            |
| 1. .cta-primary - 245 clicks (19.6%)                            |
| 2. .nav-link - 180 clicks (14.4%)                               |
| 3. .pricing-card - 120 clicks (9.6%)                            |
+------------------------------------------------------------------+
```

**Components**:
- Page/device/type selectors
- Heatmap canvas overlay
- Scroll depth visualization
- Top elements list
- Zoom/pan controls

**Libraries**: Canvas-based rendering for performance

**Acceptance Criteria**:
- [x] Heatmap renders correctly over page
- [x] Device switching updates visualization
- [x] Type switching (click/scroll/move) works
- [x] Element list clickable to highlight
- [x] Export as image available

**Implemented Files**:
- `/growlyt-frontend/src/app/cro/heatmaps/page.tsx`

---

### FE-174: Session Recording Player
**Goal**: Playback session recordings with controls

**Wireframe**:
```
+------------------------------------------------------------------+
| Session: v_abc123                           Jan 15, 2024 10:00 AM|
| Duration: 4:05 | Pages: 5 | Device: Desktop | Converted: Yes     |
+------------------------------------------------------------------+
| [Tags: converted, viewed-pricing]           [Star] [Add Tag]     |
+------------------------------------------------------------------+
| +------------------------------------------------------------+   |
| |                                                            |   |
| |   [Reconstructed page view showing user interactions]      |   |
| |                                                            |   |
| |   [Mouse cursor position, clicks, scrolling visible]       |   |
| |                                                            |   |
| +------------------------------------------------------------+   |
|                                                                  |
| [|<] [<] [>] [Play/Pause] [>>] [>|]    [0:45 / 4:05] [1x v]     |
| [========----------------------] Timeline with event markers     |
|                                                                  |
| Events:                                                          |
| - 0:00 Page load: /                                             |
| - 0:45 Click: .nav-pricing                                      |
| - 0:46 Page load: /pricing                                      |
| - 1:20 Scroll: 75%                                              |
| - 2:15 [!] Rage click: .dropdown-menu                           |
+------------------------------------------------------------------+
```

**Components**:
- Session metadata header
- Recording viewport (reconstructed page)
- Playback controls (play/pause, speed, skip)
- Timeline with event markers
- Event log sidebar
- Tag management

**Acceptance Criteria**:
- [x] Session reconstructs accurately
- [x] Playback controls work
- [x] Speed adjustment (0.5x to 4x)
- [x] Jump to event works
- [x] Frustration events highlighted
- [x] Star and tag functionality works

**Implemented Files**:
- `/growlyt-frontend/src/app/cro/sessions/[sessionId]/page.tsx`

---

### FE-175: Form Analytics Dashboard
**Goal**: Display form performance analytics

**Wireframe**:
```
+------------------------------------------------------------------+
| Form Analytics                                                    |
+------------------------------------------------------------------+
| Form: [Contact Form v]  Page: /contact  Period: [Last 30 days v] |
+------------------------------------------------------------------+
| Overview                                                          |
| +------------+ +------------+ +------------+ +------------+       |
| | Views      | | Starts     | | Submits    | | Conv. Rate |       |
| | 1,200      | | 450 (38%)  | | 180 (15%)  | | 40%        |       |
| +------------+ +------------+ +------------+ +------------+       |
+------------------------------------------------------------------+
| Funnel Visualization                                              |
| [Funnel chart showing drop-off at each field]                    |
| Form View (1200) -> Name (1140) -> Email (950) -> Phone (712)    |
|                                                      -> Submit (180)
+------------------------------------------------------------------+
| Field Performance                                                 |
| +-------------+--------+----------+--------+----------+           |
| | Field       | Starts | Time(avg)| Errors | Drop-off |           |
| +-------------+--------+----------+--------+----------+           |
| | Name        | 95%    | 8s       | 2%     | 5%       |           |
| | Email       | 92%    | 12s      | 8%     | 10%      |           |
| | Phone [!]   | 75%    | 15s      | 15%    | 25%      |           |
| | Message     | 65%    | 45s      | 1%     | 5%       |           |
| +-------------+--------+----------+--------+----------+           |
+------------------------------------------------------------------+
| AI Recommendations                                                |
| [!] Phone field has highest drop-off. Consider making optional.  |
| [i] Email validation errors high. Improve inline validation.     |
+------------------------------------------------------------------+
```

**Components**:
- Form selector
- Overview metrics
- Funnel visualization
- Field performance table
- Recommendations panel

**Acceptance Criteria**:
- [x] Form data loads correctly
- [x] Funnel shows drop-offs visually
- [x] Field table highlights problems
- [x] Recommendations actionable
- [x] Time period filtering works

**Implemented Files**:
- `/growlyt-frontend/src/app/cro/forms/page.tsx`

---

### FE-176: Personalization Rules Manager
**Goal**: Create and manage personalization rules

**Wireframe**:
```
+------------------------------------------------------------------+
| Personalization                              [Create Rule]        |
+------------------------------------------------------------------+
| Active Rules (5)                            [Segments]            |
+------------------------------------------------------------------+
| Priority | Rule                    | Reach    | Conv. | Status   |
| 60       | Returning Visitor CTA   | ~15%     | 8.2%  | [On/Off] |
| 50       | Mobile Layout           | ~35%     | 5.4%  | [On/Off] |
| 45       | Geo: US Pricing         | ~40%     | 6.1%  | [On/Off] |
+------------------------------------------------------------------+
| Create/Edit Rule                                                  |
| +------------------------------------------------------------+   |
| | Name: [Returning Visitor Welcome                        ]  |   |
| |                                                            |   |
| | Conditions (ALL must match):                               |   |
| | [Visitor Type] [equals] [Returning] [x]                    |   |
| | [Visit Count] [>=] [3] [x]                                 |   |
| | [+ Add Condition]                                          |   |
| |                                                            |   |
| | Target Pages: [Home v] [+ Add]                             |   |
| |                                                            |   |
| | Changes:                                                   |   |
| | Element: [.hero-title] Property: [text]                    |   |
| | Value: [Welcome Back!]                                     |   |
| | [+ Add Change]                                             |   |
| |                                                            |   |
| | [Preview] [Cancel] [Save Rule]                             |   |
| +------------------------------------------------------------+   |
+------------------------------------------------------------------+
```

**Components**:
- Rules list with toggle
- Condition builder
- Change editor
- Preview pane
- Priority reordering

**Acceptance Criteria**:
- [x] Rules list with metrics
- [x] Create rule with conditions
- [x] Changes configurable
- [x] Preview shows result
- [x] Priority drag-and-drop

**Implemented Files**:
- `/growlyt-frontend/src/app/cro/personalization/page.tsx`

---

### INT-170: CRO Tracking Script Integration
**Goal**: Implement client-side tracking for CRO features

**Script Requirements**:
- Lightweight (<20KB gzipped)
- Load async, non-blocking
- Automatic experiment variant assignment
- Heatmap data collection
- Session recording
- Form analytics tracking

**Implementation**:
```javascript
// Example script initialization
<script>
  (function(w,d,s,l,i){
    w['GrowlytCRO']=w['GrowlytCRO']||{};
    w['GrowlytCRO'].init({
      siteId: 'uuid',
      experiments: true,
      heatmaps: true,
      recordings: true,
      forms: true,
      privacy: {
        maskInputs: true,
        excludeElements: ['.no-record']
      }
    });
  })(window,document,'script','growlyt-cro','//cdn.growlyt.com/cro.js');
</script>
```

**Acceptance Criteria**:
- [ ] Script loads without blocking
- [ ] Experiments variant assignment works
- [ ] Heatmap data collected
- [ ] Sessions recorded (with privacy)
- [ ] Forms tracked automatically
- [ ] Events sent to backend reliably

---

### INT-171: Experiment Results Integration
**Goal**: Connect experiment UI to backend results API

**Mapping Rules**:
| API Field | UI Field | Transform |
|-----------|----------|-----------|
| `conversionRate` | Rate | Format as percentage |
| `confidence` | Conf. | Format as percentage with color |
| `uplift` | Uplift | Format with +/- sign |

**Loading Strategy**:
- Initial load with skeleton
- Auto-refresh every 30 seconds for running experiments
- WebSocket for real-time updates (optional)

**Acceptance Criteria**:
- [ ] Results display correctly
- [ ] Auto-refresh works
- [ ] Winner declaration updates UI
- [ ] Error states handled

---

### INT-172: Heatmap Canvas Integration
**Goal**: Render heatmap data on page canvas

**Technical Requirements**:
- Canvas overlay matching page dimensions
- Coordinate normalization for responsive
- Color gradient rendering (blue -> red)
- Click density visualization
- Performance optimization for large datasets

**Acceptance Criteria**:
- [ ] Heatmap renders accurately
- [ ] Colors represent density correctly
- [ ] Responsive to page size
- [ ] Performance acceptable (<16ms render)
- [ ] Export to image works

---

### QA-170: CRO Engine Test Suite
**Goal**: Comprehensive testing for CRO module

**Test Types**:
- [x] Unit Tests (FE - Vitest)
- [x] Unit Tests (BE - JUnit 5)
- [x] Integration Tests (Testcontainers)
- [x] E2E Tests (Playwright)
- [x] Performance Tests

**Test Cases**:
| ID | Type | Scenario | Expected Result | Priority |
|----|------|----------|-----------------|----------|
| TC-170-001 | Happy Path | Create experiment | Experiment created with variants | P0 |
| TC-170-002 | Happy Path | Start experiment | Status changes, tracking begins | P0 |
| TC-170-003 | Happy Path | View results | Accurate statistics displayed | P0 |
| TC-170-004 | Happy Path | Declare winner | Changes implemented | P0 |
| TC-170-005 | Edge Case | Insufficient sample | Correct "needs more data" message | P1 |
| TC-170-006 | Edge Case | Concurrent experiments same page | Warning shown | P1 |
| TC-170-007 | Integration | Tracking script events | Events reach backend | P0 |
| TC-170-008 | Happy Path | View heatmap | Data visualized correctly | P0 |
| TC-170-009 | Happy Path | Play session recording | Playback works | P0 |
| TC-170-010 | Privacy | Sensitive fields masked | Data not captured | P0 |
| TC-170-011 | Performance | High event volume | No data loss at 1000 events/sec | P1 |

**Test Data Setup**:
- Test website with tracking script
- Sample experiment with pre-populated events
- Heatmap data fixtures
- Session recording samples

**Acceptance Criteria**:
- [x] 85%+ code coverage
- [x] All P0 tests passing
- [x] Performance tests meet SLA
- [x] Privacy tests verify masking

**Test Files**:
- `/growlyt-backend/src/test/java/com/growlyt/unit/cro/ExperimentServiceTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/unit/cro/HeatmapServiceTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/unit/cro/SessionRecordingServiceTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/unit/cro/PersonalizationServiceTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/unit/cro/FormAnalyticsServiceTest.java`

---

## Coverage Checklist

| PRD Section | Story IDs | Status |
|-------------|-----------|--------|
| Automatic A/B Testing | BE-170, BE-171, FE-170, FE-171, FE-172 | Covered |
| Heatmap & Session Recording | BE-172, BE-173, FE-173, FE-174 | Covered |
| Personalization Engine | BE-174, FE-176 | Covered |
| Form Analytics | BE-175, FE-175 | Covered |
| AI Recommendations | BE-176 | Covered |
| Integration | INT-170, INT-171, INT-172 | Covered |
| Testing | QA-170 | Covered |

---

## Module Dependencies Graph

```
MOD-09 (CRO Engine)
├── MOD-01 (Infrastructure) - Required
├── MOD-02 (Auth) - Required
└── MOD-04 (Website Engine) - For page targeting
```

---

## Release Criteria for MOD-09

**MVP Requirements**:
- [x] Create and run A/B tests
- [x] View experiment results with statistics
- [x] Basic click heatmaps
- [x] Session recording playback

**Full Release Requirements**:
- [x] All heatmap types (click, scroll, move, attention)
- [x] Personalization engine with rules
- [x] Form analytics with field-level data
- [x] AI-generated recommendations
- [x] Auto-winner declaration
- [ ] Tracking script optimized and documented
