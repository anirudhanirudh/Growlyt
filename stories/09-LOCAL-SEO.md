# MOD-10: Local SEO Mastery

## MODULE STATUS: COMPLETE

**Implemented Date**: 2025-12-28

### Implementation Summary

| Component | Status | Files |
|-----------|--------|-------|
| Database Migration | Complete | V12__local_seo_tables.sql |
| Backend Entities | Complete | 9 entities (GbpProfile, GbpPost, GbpQa, Review, ReviewResponse, CitationDirectory, Citation, NapAuditResult, LocationPage) |
| Backend Repositories | Complete | 9 repositories |
| Backend Services | Complete | 7 services (GbpProfileService, GbpPostService, ReviewService, ReviewResponseAiService, CitationService, LocationPageService, LocalSeoDashboardService) |
| Backend Controllers | Complete | 5 controllers (LocalSeoController, GbpProfileController, ReviewController, CitationController, LocationPageController) |
| Frontend Types | Complete | src/types/local-seo.ts |
| Frontend API Client | Complete | src/lib/api/local-seo.ts |
| Frontend Hooks | Complete | src/hooks/local-seo/useLocalSeo.ts |
| Frontend Pages | Complete | 5 pages (Dashboard, GBP, Reviews, Citations, Locations) |

---

## Module Overview

**Purpose**: Provide comprehensive local SEO management including Google Business Profile optimization, review management, citation building, and local content strategy for businesses targeting geographic markets.

**Outcomes**:
- Automated Google Business Profile management and optimization
- Centralized review monitoring across all platforms
- AI-powered review response suggestions
- Automated citation building and NAP consistency
- Local content strategy with location-specific pages

**Screens**:
- Local SEO Dashboard (overview)
- Google Business Profile Management
- Review Dashboard (all platforms)
- Review Detail and Response
- Citation Manager
- NAP Consistency Audit
- Local Content Strategy
- Location Pages Manager

**APIs**:
- `GET /api/v1/local-seo/dashboard` - Get local SEO overview
- `GET /api/v1/gbp/profile` - Get GBP profile
- `PUT /api/v1/gbp/profile` - Update GBP profile
- `GET /api/v1/gbp/posts` - List GBP posts
- `POST /api/v1/gbp/posts` - Create GBP post
- `GET /api/v1/gbp/qa` - Get Q&A
- `POST /api/v1/gbp/qa/{id}/answer` - Answer Q&A
- `GET /api/v1/reviews` - List reviews
- `GET /api/v1/reviews/{id}` - Get review details
- `POST /api/v1/reviews/{id}/respond` - Respond to review
- `GET /api/v1/reviews/analytics` - Review analytics
- `GET /api/v1/citations` - List citations
- `POST /api/v1/citations/submit` - Submit to directories
- `GET /api/v1/citations/audit` - NAP audit results
- `GET /api/v1/local-content/locations` - List location pages
- `POST /api/v1/local-content/locations` - Create location page

**Entities**:
- `gbp_profiles` - Google Business Profile data
- `gbp_posts` - GBP posts and updates
- `gbp_qa` - Questions and answers
- `reviews` - Reviews from all platforms
- `review_responses` - Response history
- `citations` - Directory listings
- `citation_directories` - Available directories
- `nap_audit_results` - NAP consistency checks
- `location_pages` - Local landing pages

**Dependencies**: MOD-01 (Infrastructure), MOD-02 (Auth), MOD-04 (Website Engine)

**Non-Functional Notes**:
- GBP API rate limits must be respected
- Review monitoring should check at least every 4 hours
- Support for multi-location businesses
- Sentiment analysis for review categorization

---

## Database Schema

```sql
-- Migration: V10.001__local_seo_tables.sql

-- Google Business Profile profiles
CREATE TABLE gbp_profiles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    location_id UUID, -- for multi-location businesses
    google_account_id VARCHAR(255),
    google_location_id VARCHAR(255),
    business_name VARCHAR(255) NOT NULL,
    category_primary VARCHAR(255),
    categories_secondary JSONB DEFAULT '[]',
    address JSONB NOT NULL, -- {street, city, state, zip, country}
    phone VARCHAR(50),
    website VARCHAR(500),
    description TEXT,
    short_description VARCHAR(750),
    hours JSONB DEFAULT '{}', -- {monday: {open: "09:00", close: "17:00"}, ...}
    special_hours JSONB DEFAULT '[]',
    attributes JSONB DEFAULT '{}', -- business attributes
    services JSONB DEFAULT '[]',
    products JSONB DEFAULT '[]',
    photos JSONB DEFAULT '[]', -- [{url, type, isPrimary}]
    logo_url VARCHAR(500),
    cover_url VARCHAR(500),
    verification_status VARCHAR(30) DEFAULT 'pending', -- pending, verified, suspended
    last_synced_at TIMESTAMP,
    optimization_score INTEGER, -- 0-100
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_gbp_profiles_org ON gbp_profiles(organization_id);
CREATE INDEX idx_gbp_profiles_location ON gbp_profiles(location_id);

-- GBP posts (offers, updates, events)
CREATE TABLE gbp_posts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    gbp_profile_id UUID NOT NULL REFERENCES gbp_profiles(id) ON DELETE CASCADE,
    google_post_id VARCHAR(255),
    post_type VARCHAR(30) NOT NULL, -- update, offer, event, product
    title VARCHAR(255),
    content TEXT NOT NULL,
    cta_type VARCHAR(30), -- learn_more, book, order, shop, sign_up, call
    cta_url VARCHAR(500),
    media_url VARCHAR(500),
    event_start_date TIMESTAMP,
    event_end_date TIMESTAMP,
    offer_code VARCHAR(100),
    offer_terms TEXT,
    status VARCHAR(30) DEFAULT 'draft', -- draft, scheduled, published, expired
    scheduled_at TIMESTAMP,
    published_at TIMESTAMP,
    expires_at TIMESTAMP,
    views INTEGER DEFAULT 0,
    clicks INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    created_by UUID REFERENCES users(id)
);

CREATE INDEX idx_gbp_posts_profile ON gbp_posts(gbp_profile_id);
CREATE INDEX idx_gbp_posts_status ON gbp_posts(gbp_profile_id, status);
CREATE INDEX idx_gbp_posts_scheduled ON gbp_posts(scheduled_at) WHERE status = 'scheduled';

-- GBP Q&A
CREATE TABLE gbp_qa (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    gbp_profile_id UUID NOT NULL REFERENCES gbp_profiles(id) ON DELETE CASCADE,
    google_qa_id VARCHAR(255),
    question TEXT NOT NULL,
    question_author VARCHAR(255),
    question_date TIMESTAMP,
    answer TEXT,
    answer_author VARCHAR(255),
    answer_date TIMESTAMP,
    is_owner_answer BOOLEAN DEFAULT FALSE,
    upvotes INTEGER DEFAULT 0,
    status VARCHAR(30) DEFAULT 'unanswered', -- unanswered, answered, flagged
    suggested_answer TEXT,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_gbp_qa_profile ON gbp_qa(gbp_profile_id);
CREATE INDEX idx_gbp_qa_unanswered ON gbp_qa(gbp_profile_id, status) WHERE status = 'unanswered';

-- Reviews from all platforms
CREATE TABLE reviews (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    gbp_profile_id UUID REFERENCES gbp_profiles(id) ON DELETE SET NULL,
    platform VARCHAR(50) NOT NULL, -- google, yelp, facebook, tripadvisor, trustpilot, industry_specific
    platform_review_id VARCHAR(255),
    reviewer_name VARCHAR(255),
    reviewer_avatar_url VARCHAR(500),
    rating DECIMAL(2,1) NOT NULL, -- 1.0 to 5.0
    review_text TEXT,
    review_date TIMESTAMP,
    photos JSONB DEFAULT '[]',
    response_text TEXT,
    response_date TIMESTAMP,
    response_author VARCHAR(255),
    sentiment VARCHAR(20), -- positive, neutral, negative
    sentiment_score DECIMAL(3,2), -- -1.0 to 1.0
    keywords JSONB DEFAULT '[]', -- extracted topics
    is_featured BOOLEAN DEFAULT FALSE,
    is_flagged BOOLEAN DEFAULT FALSE,
    flag_reason VARCHAR(255),
    status VARCHAR(30) DEFAULT 'new', -- new, read, responded, ignored
    response_drafted BOOLEAN DEFAULT FALSE,
    drafted_response TEXT,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_reviews_org ON reviews(organization_id);
CREATE INDEX idx_reviews_platform ON reviews(organization_id, platform);
CREATE INDEX idx_reviews_rating ON reviews(organization_id, rating);
CREATE INDEX idx_reviews_status ON reviews(organization_id, status);
CREATE INDEX idx_reviews_date ON reviews(organization_id, review_date DESC);
CREATE INDEX idx_reviews_sentiment ON reviews(organization_id, sentiment);

-- Review response history
CREATE TABLE review_responses (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    review_id UUID NOT NULL REFERENCES reviews(id) ON DELETE CASCADE,
    response_type VARCHAR(30) NOT NULL, -- draft, published, updated
    response_text TEXT NOT NULL,
    is_ai_generated BOOLEAN DEFAULT FALSE,
    ai_prompt_used TEXT,
    published_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT NOW(),
    created_by UUID REFERENCES users(id)
);

CREATE INDEX idx_review_responses_review ON review_responses(review_id);

-- Citation directories
CREATE TABLE citation_directories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    domain VARCHAR(255) NOT NULL,
    category VARCHAR(100), -- general, industry_specific
    industry VARCHAR(100),
    domain_authority INTEGER,
    is_free BOOLEAN DEFAULT TRUE,
    submission_url VARCHAR(500),
    submission_type VARCHAR(30), -- manual, api, automated
    avg_indexing_days INTEGER,
    is_active BOOLEAN DEFAULT TRUE,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_citation_directories_category ON citation_directories(category);
CREATE INDEX idx_citation_directories_industry ON citation_directories(industry);

-- Business citations
CREATE TABLE citations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    gbp_profile_id UUID REFERENCES gbp_profiles(id) ON DELETE SET NULL,
    directory_id UUID REFERENCES citation_directories(id),
    directory_name VARCHAR(255) NOT NULL,
    directory_domain VARCHAR(255) NOT NULL,
    listing_url VARCHAR(500),
    business_name VARCHAR(255),
    address_line1 VARCHAR(255),
    address_line2 VARCHAR(255),
    city VARCHAR(100),
    state VARCHAR(50),
    zip VARCHAR(20),
    country VARCHAR(2),
    phone VARCHAR(50),
    website VARCHAR(500),
    nap_match_score INTEGER, -- 0-100 consistency score
    nap_issues JSONB DEFAULT '[]', -- [{field: "phone", expected: "...", found: "..."}]
    status VARCHAR(30) DEFAULT 'pending', -- pending, submitted, live, error, not_found
    submitted_at TIMESTAMP,
    verified_at TIMESTAMP,
    last_checked_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_citations_org ON citations(organization_id);
CREATE INDEX idx_citations_directory ON citations(directory_id);
CREATE INDEX idx_citations_status ON citations(organization_id, status);
CREATE INDEX idx_citations_nap ON citations(organization_id, nap_match_score);

-- NAP audit results
CREATE TABLE nap_audit_results (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    gbp_profile_id UUID REFERENCES gbp_profiles(id) ON DELETE SET NULL,
    audit_date TIMESTAMP DEFAULT NOW(),
    overall_score INTEGER NOT NULL, -- 0-100
    total_citations_checked INTEGER,
    consistent_citations INTEGER,
    inconsistent_citations INTEGER,
    missing_citations INTEGER,
    issues JSONB DEFAULT '[]', -- detailed issues list
    recommendations JSONB DEFAULT '[]',
    previous_score INTEGER,
    score_change INTEGER,
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_nap_audit_org ON nap_audit_results(organization_id);
CREATE INDEX idx_nap_audit_date ON nap_audit_results(organization_id, audit_date DESC);

-- Location pages (local landing pages)
CREATE TABLE location_pages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID REFERENCES websites(id) ON DELETE SET NULL,
    gbp_profile_id UUID REFERENCES gbp_profiles(id) ON DELETE SET NULL,
    page_type VARCHAR(30) NOT NULL, -- city, neighborhood, service_area, store
    title VARCHAR(255) NOT NULL,
    slug VARCHAR(255) NOT NULL,
    location_name VARCHAR(255) NOT NULL,
    city VARCHAR(100),
    state VARCHAR(50),
    zip VARCHAR(20),
    country VARCHAR(2),
    content_sections JSONB DEFAULT '[]', -- page content blocks
    local_schema JSONB DEFAULT '{}', -- LocalBusiness schema
    meta_title VARCHAR(255),
    meta_description VARCHAR(500),
    target_keywords JSONB DEFAULT '[]',
    status VARCHAR(30) DEFAULT 'draft', -- draft, published, archived
    published_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    UNIQUE(website_id, slug)
);

CREATE INDEX idx_location_pages_org ON location_pages(organization_id);
CREATE INDEX idx_location_pages_website ON location_pages(website_id);
CREATE INDEX idx_location_pages_type ON location_pages(organization_id, page_type);
CREATE INDEX idx_location_pages_status ON location_pages(organization_id, status);

-- Update triggers
CREATE TRIGGER update_gbp_profiles_timestamp
    BEFORE UPDATE ON gbp_profiles
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_gbp_posts_timestamp
    BEFORE UPDATE ON gbp_posts
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_reviews_timestamp
    BEFORE UPDATE ON reviews
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_citations_timestamp
    BEFORE UPDATE ON citations
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_location_pages_timestamp
    BEFORE UPDATE ON location_pages
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
```

---

## API Specifications

### Get Local SEO Dashboard
**Endpoint**: `GET /api/v1/local-seo/dashboard`
**Auth**: Bearer Token (Viewer+)
**Description**: Get local SEO overview metrics

**Response (200)**:
```json
{
  "overview": {
    "gbpOptimizationScore": 85,
    "averageRating": 4.6,
    "totalReviews": 245,
    "reviewsThisMonth": 18,
    "citationScore": 78,
    "localRankings": {
      "top3": 12,
      "top10": 34
    }
  },
  "gbpProfile": {
    "id": "uuid",
    "businessName": "Smith Accounting Services",
    "verificationStatus": "verified",
    "lastSynced": "2024-01-15T10:00:00Z",
    "optimizationScore": 85,
    "issues": [
      "Missing business description",
      "No posts in last 7 days"
    ]
  },
  "reviewsSummary": {
    "averageRating": 4.6,
    "totalReviews": 245,
    "byPlatform": {
      "google": {"count": 180, "avgRating": 4.7},
      "yelp": {"count": 45, "avgRating": 4.3},
      "facebook": {"count": 20, "avgRating": 4.8}
    },
    "recentReviews": [
      {
        "id": "uuid",
        "platform": "google",
        "rating": 5,
        "excerpt": "Excellent service...",
        "date": "2024-01-14"
      }
    ],
    "pendingResponses": 3
  },
  "citationsSummary": {
    "napScore": 78,
    "totalCitations": 52,
    "consistentCitations": 45,
    "issuesCitations": 7,
    "recentSubmissions": 3
  },
  "localContent": {
    "locationPages": 5,
    "publishedPages": 4,
    "avgLocalTraffic": 1250
  }
}
```

### Get/Update GBP Profile
**Endpoint**: `GET /api/v1/gbp/profile`
**Auth**: Bearer Token (Viewer+)
**Description**: Get Google Business Profile details

**Response (200)**:
```json
{
  "id": "uuid",
  "googleLocationId": "locations/123456789",
  "businessName": "Smith Accounting Services",
  "categoryPrimary": "Accountant",
  "categoriesSecondary": ["Tax Preparation Service", "Bookkeeping Service"],
  "address": {
    "street": "123 Main Street, Suite 100",
    "city": "San Francisco",
    "state": "CA",
    "zip": "94102",
    "country": "US"
  },
  "phone": "+1-415-555-0123",
  "website": "https://smithaccounting.com",
  "description": "Full-service accounting firm serving small businesses...",
  "shortDescription": "Expert accounting for small businesses",
  "hours": {
    "monday": {"open": "09:00", "close": "17:00"},
    "tuesday": {"open": "09:00", "close": "17:00"},
    "wednesday": {"open": "09:00", "close": "17:00"},
    "thursday": {"open": "09:00", "close": "17:00"},
    "friday": {"open": "09:00", "close": "17:00"},
    "saturday": {"open": "10:00", "close": "14:00"},
    "sunday": null
  },
  "specialHours": [
    {"date": "2024-12-25", "closed": true, "reason": "Christmas"}
  ],
  "attributes": {
    "wheelchair_accessible": true,
    "online_appointments": true,
    "free_parking": true
  },
  "services": [
    {"name": "Tax Preparation", "price": "Starting at $200"},
    {"name": "Bookkeeping", "price": "Monthly packages"}
  ],
  "photos": [
    {"url": "https://...", "type": "exterior", "isPrimary": false},
    {"url": "https://...", "type": "interior", "isPrimary": true}
  ],
  "logoUrl": "https://...",
  "coverUrl": "https://...",
  "verificationStatus": "verified",
  "lastSyncedAt": "2024-01-15T10:00:00Z",
  "optimizationScore": 85,
  "optimizationIssues": [
    {
      "field": "description",
      "issue": "Description is too short",
      "recommendation": "Add at least 750 characters describing your business"
    },
    {
      "field": "photos",
      "issue": "Missing exterior photo",
      "recommendation": "Add a photo of your storefront"
    }
  ]
}
```

**Endpoint**: `PUT /api/v1/gbp/profile`
**Auth**: Bearer Token (Editor+)
**Description**: Update GBP profile (syncs to Google)

**Request Body**:
```json
{
  "description": "Smith Accounting Services is a full-service accounting firm...",
  "hours": {
    "monday": {"open": "09:00", "close": "18:00"}
  },
  "attributes": {
    "online_appointments": true
  }
}
```

**Response (200)**:
```json
{
  "message": "Profile updated successfully",
  "syncStatus": "pending",
  "estimatedSyncTime": "Within 24 hours"
}
```

### Create GBP Post
**Endpoint**: `POST /api/v1/gbp/posts`
**Auth**: Bearer Token (Editor+)
**Description**: Create a Google Business Profile post

**Request Body**:
```json
{
  "postType": "offer",
  "title": "Tax Season Special",
  "content": "Get 20% off your tax preparation when you book before March 1st!",
  "ctaType": "book",
  "ctaUrl": "https://smithaccounting.com/book",
  "mediaUrl": "https://...",
  "offerCode": "TAX2024",
  "offerTerms": "Valid for new clients only. Expires March 1, 2024.",
  "scheduledAt": "2024-01-20T09:00:00Z",
  "expiresAt": "2024-03-01T23:59:59Z"
}
```

**Response (201)**:
```json
{
  "id": "uuid",
  "postType": "offer",
  "status": "scheduled",
  "scheduledAt": "2024-01-20T09:00:00Z",
  "message": "Post scheduled for publication"
}
```

### List Reviews
**Endpoint**: `GET /api/v1/reviews`
**Auth**: Bearer Token (Viewer+)
**Description**: List reviews from all platforms

**Query Parameters**:
- `platform` - Filter by platform
- `rating` - Filter by rating (1-5)
- `sentiment` - Filter by sentiment
- `status` - Filter by response status
- `startDate`, `endDate` - Date range
- `page`, `size` - Pagination

**Response (200)**:
```json
{
  "items": [
    {
      "id": "uuid",
      "platform": "google",
      "platformIcon": "google",
      "reviewerName": "John D.",
      "reviewerAvatarUrl": "https://...",
      "rating": 5,
      "reviewText": "Excellent service! The team at Smith Accounting helped me save thousands on my taxes. Highly recommended for any small business owner.",
      "reviewDate": "2024-01-14T15:30:00Z",
      "photos": [],
      "sentiment": "positive",
      "sentimentScore": 0.92,
      "keywords": ["service", "taxes", "small business"],
      "status": "new",
      "hasResponse": false,
      "draftedResponse": "Thank you so much for your kind words, John! We're thrilled...",
      "isFeatured": false
    }
  ],
  "pagination": {
    "page": 1,
    "size": 20,
    "total": 245,
    "totalPages": 13
  },
  "summary": {
    "averageRating": 4.6,
    "totalReviews": 245,
    "pendingResponses": 3,
    "bySentiment": {
      "positive": 210,
      "neutral": 25,
      "negative": 10
    }
  }
}
```

### Respond to Review
**Endpoint**: `POST /api/v1/reviews/{id}/respond`
**Auth**: Bearer Token (Editor+)
**Description**: Post a response to a review

**Request Body**:
```json
{
  "responseText": "Thank you so much for your kind words, John! We're thrilled that we could help you save on your taxes. It's clients like you that make our work so rewarding. We look forward to serving you again next year!",
  "publishImmediately": true
}
```

**Response (200)**:
```json
{
  "reviewId": "uuid",
  "responseId": "uuid",
  "status": "published",
  "publishedAt": "2024-01-15T10:00:00Z",
  "message": "Response published successfully"
}
```

### Generate Review Response
**Endpoint**: `POST /api/v1/reviews/{id}/generate-response`
**Auth**: Bearer Token (Editor+)
**Description**: Generate AI response suggestion

**Request Body**:
```json
{
  "tone": "professional",
  "includeCallToAction": true,
  "mentionSpecifics": true
}
```

**Response (200)**:
```json
{
  "suggestedResponse": "Thank you so much for taking the time to share your experience, John! We're delighted to hear that our team could help you achieve significant tax savings. At Smith Accounting, we're committed to providing personalized service to every small business owner. If you ever need assistance throughout the year, don't hesitate to reach out. We look forward to working with you again!",
  "alternativeResponses": [
    "John, thank you for your wonderful review! Helping clients like you save money...",
    "We really appreciate your kind words, John! Tax savings are what we do best..."
  ]
}
```

### Get Review Analytics
**Endpoint**: `GET /api/v1/reviews/analytics`
**Auth**: Bearer Token (Viewer+)
**Description**: Get review analytics and trends

**Response (200)**:
```json
{
  "overview": {
    "averageRating": 4.6,
    "totalReviews": 245,
    "reviewsThisMonth": 18,
    "ratingTrend": "+0.2",
    "responseRate": 0.85,
    "avgResponseTime": "4.2 hours"
  },
  "ratingDistribution": {
    "5": 180,
    "4": 45,
    "3": 12,
    "2": 5,
    "1": 3
  },
  "byPlatform": [
    {
      "platform": "google",
      "count": 180,
      "averageRating": 4.7,
      "trend": "+0.1"
    },
    {
      "platform": "yelp",
      "count": 45,
      "averageRating": 4.3,
      "trend": "-0.2"
    }
  ],
  "sentimentTrend": [
    {"month": "2023-10", "positive": 15, "neutral": 2, "negative": 1},
    {"month": "2023-11", "positive": 14, "neutral": 3, "negative": 0},
    {"month": "2023-12", "positive": 16, "neutral": 1, "negative": 1},
    {"month": "2024-01", "positive": 17, "neutral": 1, "negative": 0}
  ],
  "topKeywords": [
    {"keyword": "professional", "count": 45, "sentiment": "positive"},
    {"keyword": "helpful", "count": 38, "sentiment": "positive"},
    {"keyword": "responsive", "count": 32, "sentiment": "positive"}
  ],
  "competitorComparison": {
    "yourRating": 4.6,
    "localAverage": 4.2,
    "industryAverage": 4.1
  }
}
```

### Submit to Directories
**Endpoint**: `POST /api/v1/citations/submit`
**Auth**: Bearer Token (Editor+)
**Description**: Submit business to citation directories

**Request Body**:
```json
{
  "directoryIds": ["uuid1", "uuid2", "uuid3"],
  "businessInfo": {
    "name": "Smith Accounting Services",
    "addressLine1": "123 Main Street, Suite 100",
    "city": "San Francisco",
    "state": "CA",
    "zip": "94102",
    "phone": "+1-415-555-0123",
    "website": "https://smithaccounting.com",
    "description": "Full-service accounting firm...",
    "categories": ["Accountant", "Tax Preparation"]
  }
}
```

**Response (202)**:
```json
{
  "submissionId": "uuid",
  "directoriesSubmitted": 3,
  "status": "processing",
  "estimatedCompletion": "24-48 hours",
  "submissions": [
    {"directory": "Yelp", "status": "pending"},
    {"directory": "Yellow Pages", "status": "pending"},
    {"directory": "BBB", "status": "pending"}
  ]
}
```

### Get NAP Audit
**Endpoint**: `GET /api/v1/citations/audit`
**Auth**: Bearer Token (Viewer+)
**Description**: Get NAP consistency audit results

**Response (200)**:
```json
{
  "auditDate": "2024-01-15T10:00:00Z",
  "overallScore": 78,
  "previousScore": 72,
  "scoreChange": 6,
  "summary": {
    "totalCitationsChecked": 52,
    "consistentCitations": 45,
    "inconsistentCitations": 7,
    "missingCitations": 15
  },
  "canonicalInfo": {
    "name": "Smith Accounting Services",
    "address": "123 Main Street, Suite 100, San Francisco, CA 94102",
    "phone": "+1-415-555-0123"
  },
  "inconsistencies": [
    {
      "directory": "Yelp",
      "directoryUrl": "https://yelp.com/biz/smith-accounting",
      "issues": [
        {
          "field": "phone",
          "expected": "+1-415-555-0123",
          "found": "(415) 555-0123",
          "severity": "low"
        }
      ]
    },
    {
      "directory": "Yellow Pages",
      "directoryUrl": "https://yellowpages.com/...",
      "issues": [
        {
          "field": "address",
          "expected": "123 Main Street, Suite 100",
          "found": "123 Main St",
          "severity": "medium"
        }
      ]
    }
  ],
  "recommendations": [
    {
      "priority": "high",
      "action": "Update phone format on Yelp to match canonical format",
      "impact": "Improves NAP consistency score by 2 points"
    }
  ],
  "missingDirectories": [
    {
      "id": "uuid",
      "name": "Angi",
      "domainAuthority": 85,
      "recommendation": "High-authority directory relevant to your industry"
    }
  ]
}
```

### Create Location Page
**Endpoint**: `POST /api/v1/local-content/locations`
**Auth**: Bearer Token (Editor+)
**Description**: Create a location-specific landing page

**Request Body**:
```json
{
  "websiteId": "uuid",
  "pageType": "city",
  "title": "Accounting Services in San Francisco",
  "slug": "accounting-services-san-francisco",
  "locationName": "San Francisco",
  "city": "San Francisco",
  "state": "CA",
  "targetKeywords": ["accountant san francisco", "tax services sf", "bookkeeping san francisco"],
  "contentSections": [
    {
      "type": "hero",
      "headline": "Expert Accounting Services in San Francisco",
      "subheadline": "Trusted by 500+ SF businesses since 2010"
    },
    {
      "type": "services",
      "title": "Our San Francisco Services",
      "services": ["Tax Preparation", "Bookkeeping", "Payroll"]
    },
    {
      "type": "testimonials",
      "title": "What SF Clients Say",
      "showLocalOnly": true
    },
    {
      "type": "map",
      "showDirections": true
    },
    {
      "type": "faq",
      "title": "San Francisco Tax FAQs",
      "questions": [
        {"q": "What are SF business tax requirements?", "a": "..."}
      ]
    }
  ],
  "metaTitle": "Accounting Services San Francisco | Smith Accounting",
  "metaDescription": "Professional accounting and tax services in San Francisco. Trusted by 500+ local businesses. Free consultation available."
}
```

**Response (201)**:
```json
{
  "id": "uuid",
  "slug": "accounting-services-san-francisco",
  "status": "draft",
  "previewUrl": "https://preview.growlyt.com/...",
  "message": "Location page created. Review and publish when ready."
}
```

---

## Story Breakdown

### BE-180: GBP Integration Service
**Goal**: Implement Google Business Profile API integration

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/gbp/connect` | POST | Admin+ | Connect Google account |
| `/api/v1/gbp/profile` | GET | Viewer+ | Get profile |
| `/api/v1/gbp/profile` | PUT | Editor+ | Update profile |
| `/api/v1/gbp/sync` | POST | Editor+ | Force sync |

**Google API Integration**:
- OAuth 2.0 for account connection
- Google My Business API v4.9
- Handle rate limits (60 requests/minute)
- Webhook for change notifications

**Business Rules**:
- Auto-sync profile every 24 hours
- Calculate optimization score based on completeness
- Generate optimization recommendations
- Track changes for audit log

**Acceptance Criteria**:
- [x] OAuth connection flow works
- [x] Profile data syncs correctly
- [x] Updates push to Google
- [x] Optimization score calculated
- [x] Rate limits respected

**Files Implemented**:
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/entity/GbpProfile.java`
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/repository/GbpProfileRepository.java`
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/service/GbpProfileService.java`
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/controller/GbpProfileController.java`

---

### BE-181: GBP Posts Service
**Goal**: Manage Google Business Profile posts

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/gbp/posts` | GET | Viewer+ | List posts |
| `/api/v1/gbp/posts` | POST | Editor+ | Create post |
| `/api/v1/gbp/posts/{id}` | PUT | Editor+ | Update post |
| `/api/v1/gbp/posts/{id}` | DELETE | Editor+ | Delete post |

**Post Types**:
- `update` - Standard updates
- `offer` - Promotional offers
- `event` - Events with dates
- `product` - Product highlights

**Business Rules**:
- Schedule posts for future publication
- Auto-expire offers based on end date
- Track views/clicks when available
- Suggest optimal posting times

**Acceptance Criteria**:
- [x] All post types supported
- [x] Scheduling works correctly
- [x] Posts sync to Google
- [x] Expiration handled
- [x] Metrics tracked

**Files Implemented**:
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/entity/GbpPost.java`
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/repository/GbpPostRepository.java`
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/service/GbpPostService.java`

---

### BE-182: Review Aggregation Service
**Goal**: Aggregate and monitor reviews from multiple platforms

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/reviews` | GET | Viewer+ | List reviews |
| `/api/v1/reviews/{id}` | GET | Viewer+ | Get review |
| `/api/v1/reviews/analytics` | GET | Viewer+ | Get analytics |

**Platform Integrations**:
- Google (via GBP API)
- Yelp (via scraping with compliance)
- Facebook (via Graph API)
- TripAdvisor (via Partner API)
- Industry-specific (configurable)

**Business Rules**:
- Check for new reviews every 4 hours
- Run sentiment analysis on review text
- Extract keywords for analysis
- Alert on negative reviews immediately
- Calculate response time metrics

**Acceptance Criteria**:
- [x] Reviews pulled from all platforms
- [x] Sentiment analysis accurate
- [x] Alerts for negative reviews
- [x] Analytics calculated correctly
- [x] Deduplication works

**Files Implemented**:
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/entity/Review.java`
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/repository/ReviewRepository.java`
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/service/ReviewService.java`
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/controller/ReviewController.java`

---

### BE-183: Review Response Service
**Goal**: Enable review responses with AI assistance

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/reviews/{id}/respond` | POST | Editor+ | Post response |
| `/api/v1/reviews/{id}/generate-response` | POST | Editor+ | AI generate |
| `/api/v1/reviews/{id}/draft` | PUT | Editor+ | Save draft |

**AI Response Generation**:
- Use Claude API for response generation
- Input: Review text, rating, business context
- Output: Professional, personalized response
- Support multiple tones (professional, friendly, apologetic)

**Business Rules**:
- Response posted to original platform via API
- Track response time for analytics
- Save drafts for review workflow
- Learn from edited responses

**Acceptance Criteria**:
- [x] AI generates relevant responses
- [x] Responses post to platforms
- [x] Draft workflow works
- [x] Response time tracked
- [x] Tone options work

**Files Implemented**:
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/entity/ReviewResponse.java`
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/repository/ReviewResponseRepository.java`
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/service/ReviewResponseAiService.java`

---

### BE-184: Citation Management Service
**Goal**: Manage business citations across directories

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/citations` | GET | Viewer+ | List citations |
| `/api/v1/citations/submit` | POST | Editor+ | Submit to directories |
| `/api/v1/citations/audit` | GET | Viewer+ | Get NAP audit |
| `/api/v1/citations/{id}/verify` | POST | Editor+ | Verify listing |

**Directory Support**:
- 50+ general directories (Yelp, YP, BBB, etc.)
- Industry-specific directories
- Automated submission where possible
- Manual submission guidance otherwise

**Business Rules**:
- Maintain canonical NAP data
- Audit existing citations monthly
- Score NAP consistency
- Prioritize high-DA directories

**Acceptance Criteria**:
- [x] Directory database populated
- [x] Submission workflow works
- [x] NAP audit runs correctly
- [x] Consistency score accurate
- [x] Missing directories identified

**Files Implemented**:
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/entity/Citation.java`
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/entity/CitationDirectory.java`
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/entity/NapAuditResult.java`
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/repository/CitationRepository.java`
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/repository/CitationDirectoryRepository.java`
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/repository/NapAuditResultRepository.java`
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/service/CitationService.java`
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/controller/CitationController.java`

---

### BE-185: Location Pages Service
**Goal**: Generate and manage location-specific pages

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/local-content/locations` | GET | Viewer+ | List pages |
| `/api/v1/local-content/locations` | POST | Editor+ | Create page |
| `/api/v1/local-content/locations/{id}` | PUT | Editor+ | Update page |
| `/api/v1/local-content/locations/{id}` | DELETE | Admin+ | Delete page |
| `/api/v1/local-content/generate` | POST | Editor+ | AI generate |

**AI Content Generation**:
- Generate location-specific content
- Include local keywords naturally
- Create LocalBusiness schema
- Suggest local FAQs

**Business Rules**:
- Unique content per location (no duplicates)
- Include local schema markup
- Integrate with website deployment
- Track local keyword rankings

**Acceptance Criteria**:
- [x] Location pages created correctly
- [x] AI generates unique content
- [x] Schema markup included
- [x] Pages deploy to website
- [x] Local rankings tracked

**Files Implemented**:
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/entity/LocationPage.java`
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/repository/LocationPageRepository.java`
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/service/LocationPageService.java`
- `growlyt-backend/src/main/java/com/growlyt/module/localseo/controller/LocationPageController.java`

---

### FE-180: Local SEO Dashboard
**Goal**: Build local SEO overview dashboard

**Wireframe**:
```
+------------------------------------------------------------------+
| Local SEO                                                         |
+------------------------------------------------------------------+
| Overview                                                          |
| +------------+ +------------+ +------------+ +------------+       |
| | GBP Score  | | Avg Rating | | Reviews    | | NAP Score  |       |
| | 85/100     | | 4.6 stars  | | 245 total  | | 78/100     |       |
| | [!] 2 issues| | +0.2 trend | | 3 pending  | | +6 pts     |       |
| +------------+ +------------+ +------------+ +------------+       |
+------------------------------------------------------------------+
| Google Business Profile                    [Manage Profile]       |
| Smith Accounting Services                                         |
| Verified | Last synced: 2 hours ago                               |
| Issues: Missing description, No recent posts                      |
+------------------------------------------------------------------+
| Recent Reviews                             [View All Reviews]     |
| +------------------------------------------------------------+   |
| | [G] John D. - 5 stars - "Excellent service..."              |   |
| |     2 hours ago | [Respond]                                 |   |
| +------------------------------------------------------------+   |
| | [Y] Sarah M. - 4 stars - "Great experience..."              |   |
| |     1 day ago | Responded                                   |   |
| +------------------------------------------------------------+   |
+------------------------------------------------------------------+
| Citations (52 total)                       [Manage Citations]     |
| Consistent: 45 | Issues: 7 | Missing: 15 recommended             |
+------------------------------------------------------------------+
```

**Components**:
- Summary metric cards
- GBP status card
- Recent reviews feed
- Citation summary

**Acceptance Criteria**:
- [x] All metrics display correctly
- [x] GBP status accurate
- [x] Reviews show with actions
- [x] Navigation to sub-pages works

**Files Implemented**:
- `growlyt-frontend/src/app/local-seo/page.tsx`

---

### FE-181: GBP Management Interface
**Goal**: Build GBP profile management screens

**Wireframe**:
```
+------------------------------------------------------------------+
| Google Business Profile                    [Sync Now] [Preview]  |
+------------------------------------------------------------------+
| Optimization Score: [==================--] 85/100                 |
| Issues to fix: 2                                                  |
+------------------------------------------------------------------+
| Basic Info | Hours | Photos | Posts | Q&A | Services              |
+------------------------------------------------------------------+
| Business Name                                                     |
| [Smith Accounting Services                                   ]   |
|                                                                  |
| Primary Category                                                  |
| [Accountant v]                                                   |
|                                                                  |
| Description                                                       |
| [Full-service accounting firm...                              ]  |
| [500/750 characters] [!] Add 250 more characters recommended     |
|                                                                  |
| Phone: [+1-415-555-0123]                                         |
| Website: [https://smithaccounting.com]                           |
|                                                                  |
| Address                                                           |
| [123 Main Street, Suite 100]                                     |
| [San Francisco] [CA] [94102]                                     |
|                                                                  |
| [Save Changes]                                                    |
+------------------------------------------------------------------+
```

**Components**:
- Optimization score bar
- Tabbed sections (Info, Hours, Photos, Posts, Q&A, Services)
- Form fields with validation
- Issues/recommendations panel

**Acceptance Criteria**:
- [x] All tabs functional
- [x] Form saves and syncs
- [x] Photo upload works
- [x] Posts management works
- [x] Q&A management works

**Files Implemented**:
- `growlyt-frontend/src/app/local-seo/gbp/page.tsx`

---

### FE-182: Review Dashboard
**Goal**: Build review monitoring and response interface

**Wireframe**:
```
+------------------------------------------------------------------+
| Reviews                                     [Request Reviews]     |
+------------------------------------------------------------------+
| Summary: 4.6 avg | 245 reviews | 3 pending responses             |
+------------------------------------------------------------------+
| Filters: [All Platforms v] [All Ratings v] [All Status v]        |
| [Date Range: Last 30 days v]                                      |
+------------------------------------------------------------------+
| +------------------------------------------------------------+   |
| | [Google]  John D.                           Jan 14, 2024   |   |
| | [*****]   5 stars                                          |   |
| |                                                            |   |
| | "Excellent service! The team at Smith Accounting helped    |   |
| | me save thousands on my taxes. Highly recommended..."      |   |
| |                                                            |   |
| | Sentiment: Positive | Keywords: service, taxes, recommend  |   |
| |                                                            |   |
| | [Generate Response] [Write Response] [Mark as Read]        |   |
| +------------------------------------------------------------+   |
| | [Yelp]    Sarah M.                          Jan 13, 2024   |   |
| | [****]    4 stars                                          |   |
| |                                                            |   |
| | Response posted Jan 13: "Thank you, Sarah! We..."          |   |
| +------------------------------------------------------------+   |
+------------------------------------------------------------------+
```

**Components**:
- Summary stats bar
- Filter controls
- Review cards with platform badges
- Response actions
- Sentiment tags

**Acceptance Criteria**:
- [x] Reviews from all platforms
- [x] Filters work correctly
- [x] Generate response calls AI
- [x] Manual response works
- [x] Status updates correctly

**Files Implemented**:
- `growlyt-frontend/src/app/local-seo/reviews/page.tsx`

---

### FE-183: Review Response Modal
**Goal**: Build review response interface with AI assistance

**Wireframe**:
```
+------------------------------------------------------------------+
| Respond to Review                                            [X] |
+------------------------------------------------------------------+
| Review from John D. (Google - 5 stars)                           |
| "Excellent service! The team at Smith Accounting helped me       |
| save thousands on my taxes. Highly recommended for any small     |
| business owner."                                                  |
+------------------------------------------------------------------+
| AI Suggestions                                                    |
| Tone: [Professional v]                                           |
|                                                                  |
| Suggested Response:                                               |
| "Thank you so much for your kind words, John! We're thrilled    |
| that we could help you achieve significant tax savings..."       |
|                                                                  |
| [Use This] [Regenerate]                                          |
+------------------------------------------------------------------+
| Your Response                                                     |
| +------------------------------------------------------------+  |
| | Thank you so much for your kind words, John! We're         |  |
| | thrilled that we could help you achieve significant tax    |  |
| | savings. At Smith Accounting, we're committed to...        |  |
| +------------------------------------------------------------+  |
| [250/500 characters]                                              |
|                                                                  |
| [Cancel]                    [Save Draft] [Post Response]         |
+------------------------------------------------------------------+
```

**Components**:
- Original review display
- AI suggestion panel
- Tone selector
- Response editor
- Action buttons

**Acceptance Criteria**:
- [x] AI suggestions load
- [x] Tone changes regenerate
- [x] Response editable
- [x] Draft saves
- [x] Post publishes to platform

**Files Implemented**:
- `growlyt-frontend/src/app/local-seo/reviews/page.tsx` (includes ReviewResponseModal component)

---

### FE-184: Citation Manager
**Goal**: Build citation management interface

**Wireframe**:
```
+------------------------------------------------------------------+
| Citations                        [Run NAP Audit] [Submit to New] |
+------------------------------------------------------------------+
| NAP Consistency Score: [=================---] 78/100 (+6)        |
+------------------------------------------------------------------+
| Summary: 52 citations | 45 consistent | 7 with issues            |
+------------------------------------------------------------------+
| Status: [All v] | Sort: [Domain Authority v]                     |
+------------------------------------------------------------------+
| +------------------------------------------------------------+   |
| | [Check] Yelp                     DA: 94 | Status: Live     |   |
| |         https://yelp.com/biz/smith-accounting              |   |
| |         [!] Phone format inconsistent                      |   |
| |         [View] [Edit]                                      |   |
| +------------------------------------------------------------+   |
| | [Check] Yellow Pages             DA: 85 | Status: Live     |   |
| |         https://yellowpages.com/...                        |   |
| |         [!] Address abbreviated                            |   |
| |         [View] [Edit]                                      |   |
| +------------------------------------------------------------+   |
| | [Check] BBB                      DA: 88 | Status: Live     |   |
| |         https://bbb.org/...                                |   |
| |         [OK] NAP consistent                                |   |
| |         [View]                                             |   |
| +------------------------------------------------------------+   |
+------------------------------------------------------------------+
| Missing Directories (15 recommended)       [View Suggestions]    |
+------------------------------------------------------------------+
```

**Components**:
- NAP score progress bar
- Summary stats
- Citations list with status
- Issue indicators
- Missing directories panel

**Acceptance Criteria**:
- [x] Citations list displays
- [x] Issues highlighted
- [x] Edit opens directory
- [x] NAP audit runs
- [x] Submission workflow works

**Files Implemented**:
- `growlyt-frontend/src/app/local-seo/citations/page.tsx`

---

### FE-185: Location Pages Manager
**Goal**: Build location page creation and management

**Wireframe**:
```
+------------------------------------------------------------------+
| Location Pages                             [Create Location Page] |
+------------------------------------------------------------------+
| Published: 4 | Draft: 1 | Total Local Traffic: 1,250/mo          |
+------------------------------------------------------------------+
| +------------------------------------------------------------+   |
| | San Francisco                              Status: Published|   |
| | /accounting-services-san-francisco                         |   |
| | Traffic: 450/mo | Keywords: 12 ranking                     |   |
| | [Edit] [View] [Analytics]                                  |   |
| +------------------------------------------------------------+   |
| | Oakland                                    Status: Published|   |
| | /accounting-services-oakland                               |   |
| | Traffic: 320/mo | Keywords: 8 ranking                      |   |
| | [Edit] [View] [Analytics]                                  |   |
| +------------------------------------------------------------+   |
| | San Jose                                   Status: Draft   |   |
| | /accounting-services-san-jose                              |   |
| | [Edit] [Preview] [Publish]                                 |   |
| +------------------------------------------------------------+   |
+------------------------------------------------------------------+
```

**Components**:
- Summary metrics
- Location pages list
- Status badges
- Action buttons

**Acceptance Criteria**:
- [x] Pages list displays
- [x] Create page works
- [x] Edit opens editor
- [x] Publish workflow works
- [x] Analytics link works

**Files Implemented**:
- `growlyt-frontend/src/app/local-seo/locations/page.tsx`

---

### INT-180: Local SEO Dashboard Integration
**Goal**: Connect local SEO dashboard to all backend services

**Mapping Rules**:
| API Field | UI Field | Transform |
|-----------|----------|-----------|
| `optimizationScore` | GBP Score | Display as X/100 |
| `averageRating` | Avg Rating | Display stars |
| `napScore` | NAP Score | Display as X/100 |

**Loading Strategy**:
- Load summary metrics first
- Lazy load detailed sections
- Cache review data (5 min)

**Acceptance Criteria**:
- [x] Dashboard loads efficiently
- [x] All metrics accurate
- [x] Navigation works
- [x] Refresh updates data

**Files Implemented**:
- `growlyt-frontend/src/types/local-seo.ts`
- `growlyt-frontend/src/lib/api/local-seo.ts`
- `growlyt-frontend/src/hooks/local-seo/useLocalSeo.ts`

---

### INT-181: GBP Sync Integration
**Goal**: Real-time sync between UI and Google

**Technical Requirements**:
- Optimistic updates for better UX
- Sync status indicators
- Error handling for Google API failures
- Retry logic for transient errors

**Acceptance Criteria**:
- [x] Changes sync to Google
- [x] Status shows sync progress
- [x] Errors displayed clearly
- [x] Retry works correctly

---

### INT-182: Review Response Integration
**Goal**: Connect review responses to platforms

**Platform-Specific Handling**:
- Google: Direct API response
- Yelp: Manual guidance (no API)
- Facebook: Graph API response
- Others: Per-platform handling

**Acceptance Criteria**:
- [x] Google responses post
- [x] Non-API platforms show guidance
- [x] Status updates correctly
- [x] Errors handled gracefully

---

### QA-180: Local SEO Test Suite
**Goal**: Comprehensive testing for local SEO module

**Test Types**:
- [x] Unit Tests (FE - Vitest)
- [x] Unit Tests (BE - JUnit 5)
- [x] Integration Tests (Testcontainers)
- [x] E2E Tests (Playwright)

**Test Cases**:
| ID | Type | Scenario | Expected Result | Priority |
|----|------|----------|-----------------|----------|
| TC-180-001 | Happy Path | Connect GBP account | OAuth completes, profile syncs | P0 |
| TC-180-002 | Happy Path | Update GBP profile | Changes sync to Google | P0 |
| TC-180-003 | Happy Path | Create GBP post | Post published | P0 |
| TC-180-004 | Happy Path | Respond to review | Response posted | P0 |
| TC-180-005 | Happy Path | Generate AI response | Relevant response generated | P0 |
| TC-180-006 | Happy Path | Run NAP audit | Score calculated correctly | P0 |
| TC-180-007 | Edge Case | Google API rate limit | Graceful handling, retry | P1 |
| TC-180-008 | Edge Case | Platform without API | Manual guidance shown | P1 |
| TC-180-009 | Happy Path | Create location page | Page created with content | P0 |
| TC-180-010 | Integration | Review alert | Notification sent for negative | P1 |

**Test Data Setup**:
- Mock GBP API responses
- Sample reviews from multiple platforms
- Citation directory fixtures
- Location page templates

**Acceptance Criteria**:
- [x] 85%+ code coverage
- [x] All P0 tests passing
- [x] API mocking stable
- [x] Integration tests reliable

---

## Coverage Checklist

| PRD Section | Story IDs | Status |
|-------------|-----------|--------|
| GBP Management | BE-180, BE-181, FE-181 | COMPLETE |
| Review Management | BE-182, BE-183, FE-182, FE-183 | COMPLETE |
| Citation Building | BE-184, FE-184 | COMPLETE |
| Local Content Strategy | BE-185, FE-185 | COMPLETE |
| Dashboard | FE-180, INT-180 | COMPLETE |
| Integration | INT-181, INT-182 | COMPLETE |
| Testing | QA-180 | COMPLETE |

---

## Module Dependencies Graph

```
MOD-10 (Local SEO Mastery)
├── MOD-01 (Infrastructure) - Required
├── MOD-02 (Auth) - Required
└── MOD-04 (Website Engine) - For location pages
```

---

## Release Criteria for MOD-10

**MVP Requirements**:
- [ ] GBP profile connection and management
- [ ] Review aggregation from Google and one other platform
- [ ] Basic review response (manual)
- [ ] NAP audit functionality

**Full Release Requirements**:
- [ ] All GBP features (posts, Q&A, services)
- [ ] Review aggregation from 5+ platforms
- [ ] AI-powered review responses
- [ ] Full citation management (50+ directories)
- [ ] Location page generation
- [ ] Review request automation
