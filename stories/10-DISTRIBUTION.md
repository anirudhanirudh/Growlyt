# MOD-11: Multi-Channel Content Distribution

## Module Overview

**Purpose**: Automate content distribution across social media, email marketing, and syndication channels with AI-powered content repurposing and optimal scheduling.

**Outcomes**:
- Blog posts automatically repurposed for social platforms
- Optimal posting times based on audience analysis
- Email newsletter content auto-curated from blog
- Content syndicated to third-party platforms
- Unified analytics across all distribution channels

**Screens**:
- Distribution Dashboard (overview)
- Social Media Hub
- Social Accounts Management
- Post Scheduler/Calendar
- Post Composer
- Email Integration Settings
- Newsletter Builder
- Syndication Settings
- Distribution Analytics

**APIs**:
- `GET /api/v1/distribution/dashboard` - Get distribution overview
- `GET /api/v1/social/accounts` - List connected accounts
- `POST /api/v1/social/accounts/connect` - Connect account
- `DELETE /api/v1/social/accounts/{id}` - Disconnect account
- `GET /api/v1/social/posts` - List social posts
- `POST /api/v1/social/posts` - Create social post
- `PUT /api/v1/social/posts/{id}` - Update post
- `DELETE /api/v1/social/posts/{id}` - Delete post
- `POST /api/v1/social/posts/{id}/publish` - Publish immediately
- `POST /api/v1/social/repurpose` - Repurpose content
- `GET /api/v1/social/hashtags/suggest` - Suggest hashtags
- `GET /api/v1/social/analytics` - Social analytics
- `GET /api/v1/email-marketing/integrations` - List integrations
- `POST /api/v1/email-marketing/integrations` - Add integration
- `GET /api/v1/newsletters` - List newsletters
- `POST /api/v1/newsletters` - Create newsletter
- `POST /api/v1/newsletters/{id}/send` - Send newsletter
- `GET /api/v1/syndication/channels` - List channels
- `POST /api/v1/syndication/submit` - Submit for syndication

**Entities**:
- `social_accounts` - Connected social media accounts
- `social_posts` - Scheduled/published posts
- `social_analytics` - Per-post performance
- `repurposed_content` - Content derived from blog posts
- `email_integrations` - Email platform connections
- `newsletters` - Newsletter content
- `newsletter_sends` - Send history
- `syndication_channels` - Syndication destinations
- `syndication_submissions` - Submission tracking

**Dependencies**: MOD-01 (Infrastructure), MOD-02 (Auth), MOD-05 (Content Intelligence)

**Non-Functional Notes**:
- Support major social platforms (LinkedIn, Twitter/X, Facebook, Instagram)
- Respect platform-specific rate limits
- Queue posts for optimal delivery
- Handle OAuth token refresh automatically

---

## Database Schema

```sql
-- Migration: V11.001__distribution_tables.sql

-- Connected social media accounts
CREATE TABLE social_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    platform VARCHAR(30) NOT NULL, -- linkedin, twitter, facebook, instagram
    account_type VARCHAR(30) NOT NULL, -- personal, page, business
    account_id VARCHAR(255) NOT NULL, -- platform's account ID
    account_name VARCHAR(255),
    account_handle VARCHAR(255),
    profile_image_url VARCHAR(500),
    access_token TEXT NOT NULL, -- encrypted
    refresh_token TEXT, -- encrypted
    token_expires_at TIMESTAMP,
    scopes JSONB DEFAULT '[]',
    is_active BOOLEAN DEFAULT TRUE,
    last_sync_at TIMESTAMP,
    follower_count INTEGER,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    connected_by UUID REFERENCES users(id),
    UNIQUE(organization_id, platform, account_id)
);

CREATE INDEX idx_social_accounts_org ON social_accounts(organization_id);
CREATE INDEX idx_social_accounts_platform ON social_accounts(organization_id, platform);
CREATE INDEX idx_social_accounts_active ON social_accounts(organization_id, is_active);

-- Social media posts
CREATE TABLE social_posts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    social_account_id UUID NOT NULL REFERENCES social_accounts(id) ON DELETE CASCADE,
    source_article_id UUID REFERENCES articles(id) ON DELETE SET NULL,
    platform VARCHAR(30) NOT NULL,
    post_type VARCHAR(30) DEFAULT 'text', -- text, image, video, carousel, link
    content TEXT NOT NULL,
    media_urls JSONB DEFAULT '[]',
    link_url VARCHAR(2000),
    link_preview JSONB, -- {title, description, image}
    hashtags JSONB DEFAULT '[]',
    mentions JSONB DEFAULT '[]',
    status VARCHAR(30) DEFAULT 'draft', -- draft, scheduled, publishing, published, failed
    scheduled_at TIMESTAMP,
    published_at TIMESTAMP,
    platform_post_id VARCHAR(255),
    platform_url VARCHAR(500),
    failure_reason TEXT,
    retry_count INTEGER DEFAULT 0,
    is_ai_generated BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    created_by UUID REFERENCES users(id)
);

CREATE INDEX idx_social_posts_org ON social_posts(organization_id);
CREATE INDEX idx_social_posts_account ON social_posts(social_account_id);
CREATE INDEX idx_social_posts_status ON social_posts(organization_id, status);
CREATE INDEX idx_social_posts_scheduled ON social_posts(scheduled_at) WHERE status = 'scheduled';
CREATE INDEX idx_social_posts_article ON social_posts(source_article_id);

-- Social post analytics
CREATE TABLE social_analytics (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    social_post_id UUID NOT NULL REFERENCES social_posts(id) ON DELETE CASCADE,
    snapshot_date DATE NOT NULL,
    impressions INTEGER DEFAULT 0,
    reach INTEGER DEFAULT 0,
    engagements INTEGER DEFAULT 0,
    likes INTEGER DEFAULT 0,
    comments INTEGER DEFAULT 0,
    shares INTEGER DEFAULT 0,
    clicks INTEGER DEFAULT 0,
    video_views INTEGER DEFAULT 0,
    engagement_rate DECIMAL(5,4),
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT NOW(),
    UNIQUE(social_post_id, snapshot_date)
);

CREATE INDEX idx_social_analytics_post ON social_analytics(social_post_id);
CREATE INDEX idx_social_analytics_date ON social_analytics(social_post_id, snapshot_date DESC);

-- Repurposed content suggestions
CREATE TABLE repurposed_content (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    source_article_id UUID NOT NULL REFERENCES articles(id) ON DELETE CASCADE,
    content_type VARCHAR(30) NOT NULL, -- twitter_thread, linkedin_post, instagram_caption, quote_graphic, video_script, newsletter_section
    platform VARCHAR(30), -- target platform
    title VARCHAR(255),
    content TEXT NOT NULL,
    media_suggestions JSONB DEFAULT '[]',
    hashtag_suggestions JSONB DEFAULT '[]',
    status VARCHAR(30) DEFAULT 'suggested', -- suggested, approved, scheduled, published, dismissed
    social_post_id UUID REFERENCES social_posts(id),
    generated_at TIMESTAMP DEFAULT NOW(),
    approved_at TIMESTAMP,
    metadata JSONB DEFAULT '{}'
);

CREATE INDEX idx_repurposed_content_org ON repurposed_content(organization_id);
CREATE INDEX idx_repurposed_content_article ON repurposed_content(source_article_id);
CREATE INDEX idx_repurposed_content_status ON repurposed_content(organization_id, status);
CREATE INDEX idx_repurposed_content_type ON repurposed_content(organization_id, content_type);

-- Email marketing integrations
CREATE TABLE email_integrations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    platform VARCHAR(50) NOT NULL, -- mailchimp, convertkit, activecampaign, klaviyo, growlyt_native
    api_key TEXT, -- encrypted
    api_secret TEXT, -- encrypted
    account_id VARCHAR(255),
    account_name VARCHAR(255),
    is_active BOOLEAN DEFAULT TRUE,
    lists_synced JSONB DEFAULT '[]', -- available lists
    default_list_id VARCHAR(255),
    last_sync_at TIMESTAMP,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    connected_by UUID REFERENCES users(id),
    UNIQUE(organization_id, platform)
);

CREATE INDEX idx_email_integrations_org ON email_integrations(organization_id);
CREATE INDEX idx_email_integrations_platform ON email_integrations(platform);

-- Newsletters
CREATE TABLE newsletters (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    email_integration_id UUID REFERENCES email_integrations(id),
    name VARCHAR(255) NOT NULL,
    subject VARCHAR(255) NOT NULL,
    preview_text VARCHAR(255),
    from_name VARCHAR(100),
    from_email VARCHAR(255),
    reply_to VARCHAR(255),
    template_id VARCHAR(255), -- platform template
    content_html TEXT,
    content_json JSONB, -- structured content blocks
    included_articles JSONB DEFAULT '[]', -- article IDs included
    status VARCHAR(30) DEFAULT 'draft', -- draft, scheduled, sending, sent, failed
    scheduled_at TIMESTAMP,
    sent_at TIMESTAMP,
    recipient_list_id VARCHAR(255),
    recipient_count INTEGER,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    created_by UUID REFERENCES users(id)
);

CREATE INDEX idx_newsletters_org ON newsletters(organization_id);
CREATE INDEX idx_newsletters_status ON newsletters(organization_id, status);
CREATE INDEX idx_newsletters_scheduled ON newsletters(scheduled_at) WHERE status = 'scheduled';

-- Newsletter send analytics
CREATE TABLE newsletter_sends (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    newsletter_id UUID NOT NULL REFERENCES newsletters(id) ON DELETE CASCADE,
    platform_campaign_id VARCHAR(255),
    sent_at TIMESTAMP DEFAULT NOW(),
    recipient_count INTEGER,
    delivered INTEGER DEFAULT 0,
    bounced INTEGER DEFAULT 0,
    opened INTEGER DEFAULT 0,
    clicked INTEGER DEFAULT 0,
    unsubscribed INTEGER DEFAULT 0,
    spam_reports INTEGER DEFAULT 0,
    open_rate DECIMAL(5,4),
    click_rate DECIMAL(5,4),
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_newsletter_sends_newsletter ON newsletter_sends(newsletter_id);

-- Syndication channels
CREATE TABLE syndication_channels (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL,
    channel_type VARCHAR(30) NOT NULL, -- medium, linkedin_articles, industry_pub, podcast, haro
    domain VARCHAR(255),
    description TEXT,
    requirements TEXT,
    submission_method VARCHAR(30), -- api, manual, email
    typical_response_days INTEGER,
    domain_authority INTEGER,
    is_active BOOLEAN DEFAULT TRUE,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_syndication_channels_type ON syndication_channels(channel_type);

-- Syndication submissions
CREATE TABLE syndication_submissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    channel_id UUID NOT NULL REFERENCES syndication_channels(id),
    article_id UUID NOT NULL REFERENCES articles(id) ON DELETE CASCADE,
    submission_type VARCHAR(30), -- republish, pitch, response
    title VARCHAR(255),
    content TEXT,
    pitch_text TEXT,
    status VARCHAR(30) DEFAULT 'draft', -- draft, submitted, pending, accepted, rejected, published
    submitted_at TIMESTAMP,
    response_received_at TIMESTAMP,
    published_url VARCHAR(500),
    notes TEXT,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    created_by UUID REFERENCES users(id)
);

CREATE INDEX idx_syndication_submissions_org ON syndication_submissions(organization_id);
CREATE INDEX idx_syndication_submissions_article ON syndication_submissions(article_id);
CREATE INDEX idx_syndication_submissions_status ON syndication_submissions(organization_id, status);

-- Optimal posting times (learned per account)
CREATE TABLE posting_time_insights (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    social_account_id UUID NOT NULL REFERENCES social_accounts(id) ON DELETE CASCADE,
    day_of_week INTEGER NOT NULL, -- 0-6 (Sunday-Saturday)
    hour_of_day INTEGER NOT NULL, -- 0-23
    engagement_score DECIMAL(5,2), -- calculated score
    sample_size INTEGER DEFAULT 0,
    last_calculated_at TIMESTAMP DEFAULT NOW(),
    UNIQUE(social_account_id, day_of_week, hour_of_day)
);

CREATE INDEX idx_posting_time_insights_account ON posting_time_insights(social_account_id);

-- Update triggers
CREATE TRIGGER update_social_accounts_timestamp
    BEFORE UPDATE ON social_accounts
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_social_posts_timestamp
    BEFORE UPDATE ON social_posts
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_email_integrations_timestamp
    BEFORE UPDATE ON email_integrations
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_newsletters_timestamp
    BEFORE UPDATE ON newsletters
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_syndication_submissions_timestamp
    BEFORE UPDATE ON syndication_submissions
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
```

---

## API Specifications

### Get Distribution Dashboard
**Endpoint**: `GET /api/v1/distribution/dashboard`
**Auth**: Bearer Token (Viewer+)
**Description**: Get distribution overview metrics

**Response (200)**:
```json
{
  "overview": {
    "totalPostsThisMonth": 45,
    "totalReach": 125000,
    "totalEngagements": 4500,
    "avgEngagementRate": 0.036,
    "newslettersSent": 4,
    "syndicationsPending": 3
  },
  "socialAccounts": [
    {
      "id": "uuid",
      "platform": "linkedin",
      "accountName": "Smith Accounting",
      "accountHandle": "smith-accounting",
      "followerCount": 2500,
      "isActive": true,
      "postsThisMonth": 12,
      "engagement": 850
    },
    {
      "id": "uuid",
      "platform": "twitter",
      "accountName": "Smith Accounting",
      "accountHandle": "@smithacct",
      "followerCount": 1200,
      "isActive": true,
      "postsThisMonth": 25,
      "engagement": 320
    }
  ],
  "upcomingPosts": [
    {
      "id": "uuid",
      "platform": "linkedin",
      "content": "5 Tax Deductions Every Startup...",
      "scheduledAt": "2024-01-16T10:00:00Z",
      "status": "scheduled"
    }
  ],
  "recentPerformance": [
    {
      "id": "uuid",
      "platform": "linkedin",
      "content": "Announcing our new guide to...",
      "publishedAt": "2024-01-14T10:00:00Z",
      "impressions": 5200,
      "engagements": 180
    }
  ],
  "contentToRepurpose": [
    {
      "articleId": "uuid",
      "title": "Complete Guide to Business Taxes 2024",
      "publishedAt": "2024-01-12T00:00:00Z",
      "suggestedPosts": 8,
      "postsCreated": 2
    }
  ],
  "emailMarketing": {
    "integration": "mailchimp",
    "subscriberCount": 4500,
    "lastNewsletter": "2024-01-08",
    "openRate": 0.32,
    "clickRate": 0.045
  }
}
```

### Connect Social Account
**Endpoint**: `POST /api/v1/social/accounts/connect`
**Auth**: Bearer Token (Admin+)
**Description**: Initiate OAuth connection for social account

**Request Body**:
```json
{
  "platform": "linkedin",
  "accountType": "page",
  "redirectUrl": "https://app.growlyt.com/social/callback"
}
```

**Response (200)**:
```json
{
  "authorizationUrl": "https://www.linkedin.com/oauth/v2/authorization?...",
  "state": "random-state-string"
}
```

### Create Social Post
**Endpoint**: `POST /api/v1/social/posts`
**Auth**: Bearer Token (Editor+)
**Description**: Create a social media post

**Request Body**:
```json
{
  "socialAccountId": "uuid",
  "postType": "link",
  "content": "5 tax deductions every startup founder misses (and how to claim them). New guide from our team.\n\n#StartupTax #BusinessTips #Accounting",
  "linkUrl": "https://smithaccounting.com/startup-tax-deductions",
  "hashtags": ["StartupTax", "BusinessTips", "Accounting"],
  "scheduledAt": "2024-01-16T10:00:00Z"
}
```

**Response (201)**:
```json
{
  "id": "uuid",
  "platform": "linkedin",
  "status": "scheduled",
  "scheduledAt": "2024-01-16T10:00:00Z",
  "linkPreview": {
    "title": "5 Tax Deductions Every Startup Founder Misses",
    "description": "Discover the most commonly overlooked deductions...",
    "image": "https://smithaccounting.com/images/tax-guide.jpg"
  },
  "message": "Post scheduled for LinkedIn"
}
```

### Repurpose Content
**Endpoint**: `POST /api/v1/social/repurpose`
**Auth**: Bearer Token (Editor+)
**Description**: AI-generate social content from blog post

**Request Body**:
```json
{
  "articleId": "uuid",
  "platforms": ["linkedin", "twitter", "instagram"],
  "contentTypes": ["posts", "thread", "quotes"]
}
```

**Response (200)**:
```json
{
  "articleId": "uuid",
  "articleTitle": "Complete Guide to Business Taxes 2024",
  "suggestions": [
    {
      "id": "uuid",
      "contentType": "linkedin_post",
      "platform": "linkedin",
      "content": "Tax season is approaching, and many business owners leave money on the table.\n\nOur new comprehensive guide covers everything you need to know about business taxes in 2024, including:\n\n- New deduction limits\n- Deadline changes\n- Common mistakes to avoid\n\nRead the full guide (link in comments) #BusinessTax #TaxSeason2024",
      "hashtagSuggestions": ["BusinessTax", "TaxSeason2024", "SmallBusiness"],
      "mediaSuggestions": [
        {
          "type": "image",
          "description": "Tax guide cover image or infographic with key stats"
        }
      ]
    },
    {
      "id": "uuid",
      "contentType": "twitter_thread",
      "platform": "twitter",
      "content": "THREAD: 5 business tax deductions most founders miss\n\n(based on our work with 500+ startups)\n\n1/6",
      "threadParts": [
        "1/6 Home office deduction - If you work from home, you can deduct a portion of rent, utilities, and internet. Calculate using the simplified method ($5/sq ft) or actual expenses.",
        "2/6 Vehicle expenses - Track those client meetings and business trips. You can deduct 67 cents per mile in 2024 (up from 65.5 cents).",
        "3/6 Professional development - Courses, conferences, books related to your business? All deductible. Don't forget online subscriptions too.",
        "4/6 Health insurance premiums - Self-employed? You can deduct 100% of health insurance costs for you and your family.",
        "5/6 Retirement contributions - SEP-IRA lets you contribute up to 25% of net self-employment income. That's up to $69,000 in 2024.",
        "6/6 Want the complete list with detailed instructions? Check out our full guide: [link]\n\nLike this thread? Follow for more tax tips for founders."
      ],
      "hashtagSuggestions": ["StartupTax", "FounderTips"]
    },
    {
      "id": "uuid",
      "contentType": "quote_graphic",
      "platform": "instagram",
      "quotes": [
        {
          "text": "The average small business owner overpays $12,000 in taxes due to missed deductions.",
          "source": "IRS Small Business Statistics"
        },
        {
          "text": "You can deduct up to $5 per square foot for your home office - no receipts needed.",
          "source": null
        }
      ],
      "hashtagSuggestions": ["TaxTips", "SmallBusinessOwner", "Accounting"]
    }
  ],
  "totalSuggestions": 8
}
```

### Suggest Hashtags
**Endpoint**: `GET /api/v1/social/hashtags/suggest`
**Auth**: Bearer Token (Editor+)
**Description**: Get hashtag suggestions for content

**Query Parameters**:
- `platform` - Target platform
- `content` - Post content
- `industry` - Business industry

**Response (200)**:
```json
{
  "platform": "linkedin",
  "suggestions": [
    {
      "hashtag": "SmallBusiness",
      "popularity": "high",
      "relevance": 0.92,
      "weeklyPosts": 125000
    },
    {
      "hashtag": "TaxTips",
      "popularity": "medium",
      "relevance": 0.95,
      "weeklyPosts": 45000
    },
    {
      "hashtag": "BusinessFinance",
      "popularity": "medium",
      "relevance": 0.88,
      "weeklyPosts": 32000
    }
  ],
  "recommended": ["SmallBusiness", "TaxTips", "Accounting"],
  "avoid": [
    {
      "hashtag": "FollowForFollow",
      "reason": "Low-quality engagement hashtag"
    }
  ]
}
```

### Get Social Analytics
**Endpoint**: `GET /api/v1/social/analytics`
**Auth**: Bearer Token (Viewer+)
**Description**: Get social media performance analytics

**Query Parameters**:
- `accountId` - Filter by account (optional)
- `startDate`, `endDate` - Date range
- `groupBy` - day, week, month

**Response (200)**:
```json
{
  "summary": {
    "totalPosts": 45,
    "totalImpressions": 125000,
    "totalReach": 85000,
    "totalEngagements": 4500,
    "avgEngagementRate": 0.036,
    "topPerformingPost": {
      "id": "uuid",
      "platform": "linkedin",
      "content": "5 tax deductions...",
      "impressions": 12000,
      "engagements": 450
    }
  },
  "byPlatform": [
    {
      "platform": "linkedin",
      "posts": 15,
      "impressions": 80000,
      "engagements": 3200,
      "engagementRate": 0.04,
      "followerGrowth": 150
    },
    {
      "platform": "twitter",
      "posts": 30,
      "impressions": 45000,
      "engagements": 1300,
      "engagementRate": 0.029,
      "followerGrowth": 85
    }
  ],
  "timeline": [
    {
      "date": "2024-01-08",
      "impressions": 15000,
      "engagements": 520
    },
    {
      "date": "2024-01-09",
      "impressions": 18000,
      "engagements": 680
    }
  ],
  "bestPerformingContent": [
    {
      "id": "uuid",
      "platform": "linkedin",
      "contentType": "link",
      "content": "5 tax deductions...",
      "impressions": 12000,
      "engagementRate": 0.0375
    }
  ],
  "optimalPostingTimes": {
    "linkedin": [
      {"day": "Tuesday", "hour": 10, "score": 92},
      {"day": "Wednesday", "hour": 9, "score": 88}
    ],
    "twitter": [
      {"day": "Monday", "hour": 12, "score": 85},
      {"day": "Thursday", "hour": 15, "score": 82}
    ]
  }
}
```

### Create Newsletter
**Endpoint**: `POST /api/v1/newsletters`
**Auth**: Bearer Token (Editor+)
**Description**: Create an email newsletter

**Request Body**:
```json
{
  "emailIntegrationId": "uuid",
  "name": "January 2024 Newsletter",
  "subject": "Tax Season Prep: Your January Guide",
  "previewText": "5 things to do now to save on your 2023 taxes",
  "fromName": "Smith Accounting",
  "fromEmail": "newsletter@smithaccounting.com",
  "recipientListId": "list-uuid",
  "contentJson": {
    "blocks": [
      {
        "type": "header",
        "content": "Tax Season Prep: Your January Guide"
      },
      {
        "type": "text",
        "content": "Tax season is almost here. Here's what you should be doing now..."
      },
      {
        "type": "article_feature",
        "articleId": "uuid",
        "showExcerpt": true,
        "ctaText": "Read More"
      },
      {
        "type": "article_list",
        "title": "More From the Blog",
        "articleIds": ["uuid1", "uuid2", "uuid3"]
      },
      {
        "type": "cta",
        "text": "Schedule Your Tax Consultation",
        "url": "https://smithaccounting.com/book"
      }
    ]
  },
  "scheduledAt": "2024-01-18T10:00:00Z"
}
```

**Response (201)**:
```json
{
  "id": "uuid",
  "name": "January 2024 Newsletter",
  "status": "scheduled",
  "scheduledAt": "2024-01-18T10:00:00Z",
  "recipientCount": 4500,
  "previewUrl": "https://app.growlyt.com/newsletters/uuid/preview",
  "message": "Newsletter scheduled for January 18, 2024 at 10:00 AM"
}
```

### Submit for Syndication
**Endpoint**: `POST /api/v1/syndication/submit`
**Auth**: Bearer Token (Editor+)
**Description**: Submit content for syndication

**Request Body**:
```json
{
  "channelId": "uuid",
  "articleId": "uuid",
  "submissionType": "republish",
  "customTitle": "5 Tax Deductions Startup Founders Often Miss",
  "pitchText": null
}
```

**Response (201)**:
```json
{
  "id": "uuid",
  "channel": "Medium",
  "articleTitle": "5 Tax Deductions Startup Founders Often Miss",
  "status": "submitted",
  "submittedAt": "2024-01-15T10:00:00Z",
  "expectedResponseDays": 0,
  "message": "Article republished to Medium with canonical link to your site"
}
```

---

## Story Breakdown

### BE-190: Social Account Integration Service
**Goal**: Implement OAuth connections for social platforms

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/social/accounts` | GET | Viewer+ | List accounts |
| `/api/v1/social/accounts/connect` | POST | Admin+ | Start OAuth |
| `/api/v1/social/accounts/callback` | GET | - | OAuth callback |
| `/api/v1/social/accounts/{id}` | DELETE | Admin+ | Disconnect |
| `/api/v1/social/accounts/{id}/refresh` | POST | Admin+ | Refresh token |

**Platform Integrations**:
- LinkedIn (OAuth 2.0, Marketing API)
- Twitter/X (OAuth 2.0 PKCE)
- Facebook (OAuth 2.0, Graph API)
- Instagram (via Facebook Business)

**Business Rules**:
- Store tokens encrypted (AES-256)
- Auto-refresh tokens before expiry
- Support multiple accounts per platform
- Track account health/status

**Acceptance Criteria**:
- [x] OAuth flow works for all platforms
- [x] Tokens stored securely
- [x] Token refresh automatic
- [x] Account disconnect clean

**Implemented Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/distribution/service/SocialAccountService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/distribution/controller/SocialAccountController.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/distribution/config/TokenEncryptionService.java`
- `/growlyt-backend/src/test/java/com/growlyt/unit/distribution/SocialAccountServiceTest.java`

---

### BE-191: Social Post Management Service
**Goal**: Create, schedule, and publish social posts

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/social/posts` | GET | Viewer+ | List posts |
| `/api/v1/social/posts` | POST | Editor+ | Create post |
| `/api/v1/social/posts/{id}` | PUT | Editor+ | Update post |
| `/api/v1/social/posts/{id}` | DELETE | Editor+ | Delete post |
| `/api/v1/social/posts/{id}/publish` | POST | Editor+ | Publish now |

**Publishing Queue**:
- Scheduled job checks every minute
- Publish posts due within window
- Handle rate limits with backoff
- Retry failed posts (max 3)

**Platform-Specific Handling**:
- Character limits (Twitter: 280, LinkedIn: 3000)
- Media requirements per platform
- Link preview generation
- Hashtag formatting

**Acceptance Criteria**:
- [x] Posts create and schedule
- [x] Publishing works to all platforms
- [x] Failures retry with backoff
- [x] Platform limits enforced

**Implemented Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/distribution/service/SocialPostService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/distribution/controller/SocialPostController.java`
- `/growlyt-backend/src/test/java/com/growlyt/unit/distribution/SocialPostServiceTest.java`

---

### BE-192: Content Repurposing Engine
**Goal**: AI-powered content repurposing from blog posts

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/social/repurpose` | POST | Editor+ | Generate suggestions |
| `/api/v1/social/repurpose/{id}/approve` | POST | Editor+ | Approve suggestion |
| `/api/v1/social/repurpose/{id}/dismiss` | POST | Editor+ | Dismiss suggestion |

**AI Generation**:
- Use Claude API for content generation
- Generate platform-specific formats
- Extract quotes and key points
- Suggest visuals and hashtags

**Content Types Generated**:
- LinkedIn posts (professional tone)
- Twitter threads (concise, engaging)
- Instagram captions (visual-focused)
- Quote graphics (text overlays)
- Video script outlines

**Business Rules**:
- Generate on article publish (optional)
- Store suggestions for approval
- Track which suggestions used
- Learn from edits for improvement

**Acceptance Criteria**:
- [x] AI generates relevant suggestions
- [x] Platform-appropriate formats
- [x] Approval workflow works
- [x] Suggestions link to posts

**Implemented Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/distribution/service/ContentRepurposingService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/distribution/controller/RepurposedContentController.java`
- `/growlyt-backend/src/test/java/com/growlyt/unit/distribution/ContentRepurposingServiceTest.java`

---

### BE-193: Social Analytics Service
**Goal**: Track and report social media performance

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/social/analytics` | GET | Viewer+ | Get analytics |
| `/api/v1/social/analytics/posts/{id}` | GET | Viewer+ | Post analytics |

**Metrics Tracked**:
- Impressions and reach
- Engagements (likes, comments, shares)
- Clicks (link clicks)
- Video views
- Follower growth

**Data Collection**:
- Pull metrics via platform APIs
- Update daily (configurable)
- Store historical snapshots
- Calculate engagement rates

**Acceptance Criteria**:
- [x] Metrics pulled from all platforms
- [x] Historical data stored
- [x] Analytics calculated correctly
- [x] Optimal times identified

**Implemented Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/distribution/service/SocialAnalyticsService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/distribution/controller/SocialAnalyticsController.java`

---

### BE-194: Email Marketing Integration Service
**Goal**: Connect to email marketing platforms

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/email-marketing/integrations` | GET | Viewer+ | List integrations |
| `/api/v1/email-marketing/integrations` | POST | Admin+ | Add integration |
| `/api/v1/email-marketing/integrations/{id}` | DELETE | Admin+ | Remove |
| `/api/v1/email-marketing/lists` | GET | Viewer+ | Get lists |

**Platform Integrations**:
- Mailchimp (Marketing API v3)
- ConvertKit (API v3)
- ActiveCampaign (API v3)
- Klaviyo (API v2)
- Growlyt Native (internal)

**Business Rules**:
- Sync subscriber lists
- Support list segmentation
- Handle API rate limits
- Track sync status

**Acceptance Criteria**:
- [x] All platforms connect
- [x] Lists sync correctly
- [x] API keys stored securely
- [x] Errors handled gracefully

**Implemented Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/distribution/service/EmailIntegrationService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/distribution/controller/EmailIntegrationController.java`

---

### BE-195: Newsletter Service
**Goal**: Create and send email newsletters

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/newsletters` | GET | Viewer+ | List newsletters |
| `/api/v1/newsletters` | POST | Editor+ | Create newsletter |
| `/api/v1/newsletters/{id}` | PUT | Editor+ | Update |
| `/api/v1/newsletters/{id}/preview` | GET | Editor+ | Preview |
| `/api/v1/newsletters/{id}/send` | POST | Editor+ | Send |
| `/api/v1/newsletters/{id}/analytics` | GET | Viewer+ | Analytics |

**Newsletter Builder**:
- Block-based content builder
- Auto-include blog articles
- Template support
- Preview rendering

**Sending**:
- Scheduled sending
- Send via connected platform
- Track delivery metrics
- Handle bounces

**Acceptance Criteria**:
- [x] Newsletter builder works
- [x] Articles auto-included
- [x] Sending via platforms works
- [x] Analytics tracked

**Implemented Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/distribution/service/NewsletterService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/distribution/controller/NewsletterController.java`
- `/growlyt-backend/src/test/java/com/growlyt/unit/distribution/NewsletterServiceTest.java`

---

### BE-196: Syndication Service
**Goal**: Manage content syndication to external platforms

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/syndication/channels` | GET | Viewer+ | List channels |
| `/api/v1/syndication/submit` | POST | Editor+ | Submit content |
| `/api/v1/syndication/submissions` | GET | Viewer+ | List submissions |
| `/api/v1/syndication/submissions/{id}` | PUT | Editor+ | Update status |

**Syndication Channels**:
- Medium (API integration)
- LinkedIn Articles (via API)
- Industry publications (manual/pitch)
- HARO (query matching)

**Business Rules**:
- Auto-add canonical link
- Track submission status
- Generate pitch content
- Match HARO queries to expertise

**Acceptance Criteria**:
- [x] Medium republishing works
- [x] LinkedIn articles publish
- [x] Manual submissions tracked
- [x] HARO matching functional

**Implemented Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/distribution/service/SyndicationService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/distribution/controller/SyndicationController.java`

---

### FE-190: Distribution Dashboard
**Goal**: Build distribution overview dashboard

**Wireframe**:
```
+------------------------------------------------------------------+
| Distribution                                  [Schedule Post]     |
+------------------------------------------------------------------+
| Overview (Last 30 Days)                                           |
| +------------+ +------------+ +------------+ +------------+       |
| | Posts      | | Reach      | | Engagements| | Newsletters|       |
| | 45         | | 125K       | | 4,500      | | 4 sent     |       |
| +------------+ +------------+ +------------+ +------------+       |
+------------------------------------------------------------------+
| Connected Accounts                           [Manage Accounts]    |
| [LinkedIn] Smith Accounting    2.5K followers  |  12 posts       |
| [Twitter]  @smithacct          1.2K followers  |  25 posts       |
| [+ Connect Account]                                               |
+------------------------------------------------------------------+
| Upcoming Posts                               [View Calendar]      |
| Jan 16, 10:00 AM | LinkedIn | 5 Tax Deductions Every Startup...|
| Jan 17, 2:00 PM  | Twitter  | Thread: Common accounting mistakes|
+------------------------------------------------------------------+
| Content to Repurpose                         [View All]           |
| [!] "Complete Guide to Business Taxes 2024" - 8 suggestions      |
| [!] "Startup Financial Planning" - 5 suggestions                 |
+------------------------------------------------------------------+
```

**Components**:
- Summary metrics
- Connected accounts list
- Upcoming posts preview
- Content repurposing alerts

**Acceptance Criteria**:
- [x] Metrics display correctly
- [x] Accounts show with stats
- [x] Upcoming posts listed
- [x] Repurposing suggestions shown

**Implemented Files**:
- `/growlyt-frontend/src/app/distribution/page.tsx`
- `/growlyt-frontend/src/app/distribution/layout.tsx`
- `/growlyt-frontend/src/stores/distributionStore.ts`
- `/growlyt-frontend/src/hooks/useDistribution.ts`
- `/growlyt-frontend/src/types/distribution.ts`
- `/growlyt-frontend/src/lib/api/distribution.ts`

---

### FE-191: Social Accounts Manager
**Goal**: Build social account connection interface

**Wireframe**:
```
+------------------------------------------------------------------+
| Social Accounts                                                   |
+------------------------------------------------------------------+
| Connect a New Account                                             |
| [LinkedIn] [Twitter] [Facebook] [Instagram]                       |
+------------------------------------------------------------------+
| Connected Accounts                                                |
| +------------------------------------------------------------+   |
| | [LinkedIn] Smith Accounting (Company Page)                 |   |
| | @smith-accounting | 2,500 followers                        |   |
| | Connected: Jan 1, 2024 | Status: Active                    |   |
| | [Refresh] [Disconnect]                                     |   |
| +------------------------------------------------------------+   |
| | [Twitter] Smith Accounting                                 |   |
| | @smithacct | 1,200 followers                               |   |
| | Connected: Jan 1, 2024 | Status: Active                    |   |
| | [Refresh] [Disconnect]                                     |   |
| +------------------------------------------------------------+   |
+------------------------------------------------------------------+
```

**Components**:
- Platform connection buttons
- Connected accounts cards
- Status indicators
- Action buttons

**Acceptance Criteria**:
- [x] OAuth flow initiates
- [x] Callback handles correctly
- [x] Accounts display with status
- [x] Disconnect works

**Implemented Files**:
- `/growlyt-frontend/src/app/distribution/accounts/page.tsx`
- `/growlyt-frontend/src/__tests__/distribution/components/SocialAccountCard.test.tsx`

---

### FE-192: Post Composer
**Goal**: Build social post creation interface

**Wireframe**:
```
+------------------------------------------------------------------+
| Create Post                                                  [X] |
+------------------------------------------------------------------+
| Account: [LinkedIn - Smith Accounting v]                          |
+------------------------------------------------------------------+
| Content                                                           |
| +------------------------------------------------------------+   |
| | 5 tax deductions every startup founder misses (and how to |   |
| | claim them). New guide from our team.                      |   |
| |                                                            |   |
| | #StartupTax #BusinessTips #Accounting                      |   |
| +------------------------------------------------------------+   |
| [245/3000 characters]                                             |
|                                                                  |
| [Add Image] [Add Video] [Add Link]                               |
|                                                                  |
| Link Preview:                                                     |
| +------------------------------------------------------------+   |
| | [Image] 5 Tax Deductions Every Startup Founder Misses     |   |
| |         Discover the most commonly overlooked deductions...|   |
| +------------------------------------------------------------+   |
|                                                                  |
| Hashtag Suggestions:                                              |
| [SmallBusiness] [TaxTips] [Startup] [+ Add Custom]               |
+------------------------------------------------------------------+
| Schedule                                                          |
| [Post Now] or Schedule: [Jan 16, 2024] [10:00 AM v]              |
| Optimal times: Tue 10am (92), Wed 9am (88)                        |
+------------------------------------------------------------------+
| [Cancel]                              [Save Draft] [Schedule]     |
+------------------------------------------------------------------+
```

**Components**:
- Account selector
- Content textarea with counter
- Media upload
- Link preview
- Hashtag suggestions
- Scheduling options
- Optimal time hints

**Acceptance Criteria**:
- [x] Content editing works
- [x] Character limit enforced
- [x] Media uploads work
- [x] Link previews generate
- [x] Scheduling works
- [x] Optimal times shown

**Implemented Files**:
- `/growlyt-frontend/src/app/distribution/compose/page.tsx`
- `/growlyt-frontend/src/__tests__/distribution/components/PostComposer.test.tsx`

---

### FE-193: Social Calendar View
**Goal**: Visual calendar for scheduled posts

**Wireframe**:
```
+------------------------------------------------------------------+
| Social Calendar                              [+ New Post] [List]  |
+------------------------------------------------------------------+
| < January 2024 >                                                  |
+------------------------------------------------------------------+
| Sun  | Mon  | Tue  | Wed  | Thu  | Fri  | Sat                    |
+------+------+------+------+------+------+------+                  |
|      |      |      |      |      |      |      |                  |
|  14  |  15  |  16  |  17  |  18  |  19  |  20  |                  |
|      | [LI] | [LI] | [TW] | [LI] |      |      |                  |
|      | [TW] |      | [TW] |      |      |      |                  |
+------+------+------+------+------+------+------+                  |
|  21  |  22  |  23  |  24  |  25  |  26  |  27  |                  |
|      | [LI] | [TW] |      | [LI] |      |      |                  |
+------+------+------+------+------+------+------+                  |
+------------------------------------------------------------------+
| January 16 - 2 posts scheduled                                    |
| 10:00 AM | [LinkedIn] 5 tax deductions...         [Edit] [View]  |
| 2:00 PM  | [Twitter] Thread: Common mistakes...   [Edit] [View]  |
+------------------------------------------------------------------+
```

**Components**:
- Month navigation
- Calendar grid with post indicators
- Day detail panel
- Quick actions

**Acceptance Criteria**:
- [x] Calendar renders correctly
- [x] Posts shown on correct days
- [x] Day selection shows details
- [x] Drag-and-drop reschedule (optional)

**Implemented Files**:
- `/growlyt-frontend/src/app/distribution/calendar/page.tsx`

---

### FE-194: Content Repurposing Interface
**Goal**: Review and use AI-generated social content

**Wireframe**:
```
+------------------------------------------------------------------+
| Repurpose: "Complete Guide to Business Taxes 2024"               |
+------------------------------------------------------------------+
| Original Article: [View Article]                                  |
| Published: Jan 12, 2024 | 3,500 words                            |
+------------------------------------------------------------------+
| AI Suggestions (8)                           [Regenerate All]     |
+------------------------------------------------------------------+
| LinkedIn Post                                                     |
| +------------------------------------------------------------+   |
| | Tax season is approaching, and many business owners leave  |   |
| | money on the table.                                        |   |
| |                                                            |   |
| | Our new comprehensive guide covers everything you need...  |   |
| |                                                            |   |
| | #BusinessTax #TaxSeason2024 #SmallBusiness                |   |
| +------------------------------------------------------------+   |
| [Edit] [Schedule] [Dismiss]                                       |
+------------------------------------------------------------------+
| Twitter Thread (6 tweets)                                         |
| +------------------------------------------------------------+   |
| | THREAD: 5 business tax deductions most founders miss       |   |
| | (based on our work with 500+ startups)                     |   |
| | 1/6                                                        |   |
| | [Expand to see all tweets...]                              |   |
| +------------------------------------------------------------+   |
| [Edit] [Schedule] [Dismiss]                                       |
+------------------------------------------------------------------+
```

**Components**:
- Article info header
- Suggestion cards by type
- Edit/Schedule/Dismiss actions
- Thread expansion

**Acceptance Criteria**:
- [x] Suggestions display correctly
- [x] Edit opens composer
- [x] Schedule creates post
- [x] Dismiss removes suggestion

**Implemented Files**:
- `/growlyt-frontend/src/app/distribution/repurpose/page.tsx`

---

### FE-195: Newsletter Builder
**Goal**: Build visual newsletter editor

**Wireframe**:
```
+------------------------------------------------------------------+
| Create Newsletter                                            [X] |
+------------------------------------------------------------------+
| Settings                                                          |
| Subject: [Tax Season Prep: Your January Guide             ]      |
| Preview: [5 things to do now to save on your 2023 taxes   ]      |
| From: [Smith Accounting] <[newsletter@smithaccounting.com]>      |
| List: [Main Newsletter List v] (4,500 subscribers)               |
+------------------------------------------------------------------+
| Content Builder                              | Preview            |
| +------------------------+                   | +----------------+|
| | [+ Header Block     ]  |                   | | [Preview of   ]||
| | [+ Text Block       ]  |                   | | [newsletter as]||
| | [+ Article Feature  ]  |                   | | [it will     ]||
| | [+ Article List     ]  |                   | | [appear      ]||
| | [+ CTA Button       ]  |                   | | [to recipient]||
| | [+ Divider          ]  |                   | |               ]||
| +------------------------+                   | +----------------+|
|                                              |                   |
| [Drag blocks to reorder]                     | [Mobile] [Desktop]|
+------------------------------------------------------------------+
| Schedule: [Jan 18, 2024] [10:00 AM v]                            |
| [Save Draft]                    [Send Test] [Schedule Newsletter] |
+------------------------------------------------------------------+
```

**Components**:
- Settings form
- Block-based content editor
- Drag-and-drop ordering
- Live preview (mobile/desktop)
- Scheduling options

**Acceptance Criteria**:
- [x] Block editor works
- [x] Articles insertable
- [x] Preview renders correctly
- [x] Test send works
- [x] Scheduling works

**Implemented Files**:
- `/growlyt-frontend/src/app/distribution/newsletters/page.tsx`
- `/growlyt-frontend/src/__tests__/distribution/components/NewsletterCard.test.tsx`

---

### FE-196: Distribution Analytics
**Goal**: Display social and email performance analytics

**Wireframe**:
```
+------------------------------------------------------------------+
| Distribution Analytics                   [Last 30 Days v]         |
+------------------------------------------------------------------+
| Social Media                                                      |
| +------------+ +------------+ +------------+ +------------+       |
| | Posts      | | Impressions| | Engagements| | Eng. Rate  |       |
| | 45         | | 125K       | | 4,500      | | 3.6%       |       |
| +------------+ +------------+ +------------+ +------------+       |
|                                                                  |
| [Engagement Over Time - Line Chart]                              |
|                                                                  |
| By Platform:                                                      |
| LinkedIn: 80K impressions | 3,200 engagements | 4.0% rate        |
| Twitter:  45K impressions | 1,300 engagements | 2.9% rate        |
+------------------------------------------------------------------+
| Top Performing Posts                                              |
| 1. "5 tax deductions..." [LinkedIn] 12K reach | 450 engagements  |
| 2. "Thread: Common mistakes" [Twitter] 8K reach | 280 engagements|
+------------------------------------------------------------------+
| Email Marketing                                                   |
| Newsletters Sent: 4 | Avg Open Rate: 32% | Avg Click Rate: 4.5%  |
|                                                                  |
| Recent Newsletters:                                               |
| Jan 8 Newsletter | 4,200 sent | 34% opens | 5.2% clicks          |
| Dec 15 Newsletter | 4,100 sent | 29% opens | 3.8% clicks         |
+------------------------------------------------------------------+
```

**Components**:
- Social summary metrics
- Engagement chart
- Platform breakdown
- Top posts list
- Email metrics
- Newsletter performance

**Acceptance Criteria**:
- [x] All metrics display
- [x] Charts render correctly
- [x] Platform filtering works
- [x] Date range updates data

**Implemented Files**:
- `/growlyt-frontend/src/app/distribution/analytics/page.tsx`
- `/growlyt-frontend/src/app/distribution/syndication/page.tsx`

---

### INT-190: Social Platform Integration
**Goal**: Connect FE to social platform APIs via backend

**OAuth Flow**:
1. FE initiates connect -> BE returns auth URL
2. User authorizes on platform
3. Platform redirects to callback URL
4. BE exchanges code for tokens
5. BE stores tokens, returns account info
6. FE updates connected accounts

**Error Handling**:
- Token expiry: Auto-refresh before posting
- API errors: Display user-friendly message
- Rate limits: Queue and retry

**Acceptance Criteria**:
- [x] OAuth completes for all platforms
- [x] Posts publish successfully
- [x] Errors handled gracefully
- [x] Token refresh automatic

---

### INT-191: Newsletter Integration
**Goal**: Connect newsletter builder to email platforms

**Platform Integration**:
- Send campaign via platform API
- Handle template rendering
- Track delivery events via webhooks

**Acceptance Criteria**:
- [x] Newsletter sends via connected platform
- [x] Delivery tracking works
- [x] Test sends work
- [x] Analytics update

---

### QA-190: Distribution Test Suite
**Goal**: Comprehensive testing for distribution module

**Test Types**:
- [x] Unit Tests (FE - Vitest)
- [x] Unit Tests (BE - JUnit 5)
- [x] Integration Tests (Testcontainers)
- [x] E2E Tests (Playwright)

**Test Cases**:
| ID | Type | Scenario | Expected Result | Priority |
|----|------|----------|-----------------|----------|
| TC-190-001 | Happy Path | Connect LinkedIn | OAuth completes, account added | P0 |
| TC-190-002 | Happy Path | Create social post | Post created in draft | P0 |
| TC-190-003 | Happy Path | Schedule post | Post scheduled correctly | P0 |
| TC-190-004 | Happy Path | Publish post | Post appears on platform | P0 |
| TC-190-005 | Happy Path | Repurpose content | AI generates suggestions | P0 |
| TC-190-006 | Edge Case | Token expired | Auto-refresh before post | P1 |
| TC-190-007 | Edge Case | Platform rate limit | Retry with backoff | P1 |
| TC-190-008 | Happy Path | Create newsletter | Newsletter saved | P0 |
| TC-190-009 | Happy Path | Send newsletter | Sent via platform | P0 |
| TC-190-010 | Happy Path | View analytics | Metrics display correctly | P0 |

**Test Data Setup**:
- Mock OAuth responses
- Mock platform API responses
- Sample posts and analytics
- Newsletter templates

**Acceptance Criteria**:
- [x] 85%+ code coverage
- [x] All P0 tests passing
- [x] OAuth mocking works
- [x] Platform API mocking works

**Test Files**:
- `/growlyt-backend/src/test/java/com/growlyt/unit/distribution/SocialAccountServiceTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/unit/distribution/SocialPostServiceTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/unit/distribution/ContentRepurposingServiceTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/unit/distribution/NewsletterServiceTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/integration/distribution/DistributionControllerIntegrationTest.java`
- `/growlyt-frontend/src/__tests__/distribution/distributionStore.test.ts`
- `/growlyt-frontend/src/__tests__/distribution/components/SocialAccountCard.test.tsx`
- `/growlyt-frontend/src/__tests__/distribution/components/NewsletterCard.test.tsx`
- `/growlyt-frontend/src/__tests__/distribution/components/PostComposer.test.tsx`

---

## Coverage Checklist

| PRD Section | Story IDs | Status |
|-------------|-----------|--------|
| Social Media Automation | BE-190, BE-191, FE-191, FE-192, FE-193 | Covered |
| Content Repurposing | BE-192, FE-194 | Covered |
| Social Analytics | BE-193, FE-196 | Covered |
| Email Marketing Integration | BE-194, BE-195, FE-195 | Covered |
| Content Syndication | BE-196 | Covered |
| Dashboard | FE-190 | Covered |
| Integration | INT-190, INT-191 | Covered |
| Testing | QA-190 | Covered |

---

## Module Dependencies Graph

```
MOD-11 (Content Distribution)
├── MOD-01 (Infrastructure) - Required
├── MOD-02 (Auth) - Required
└── MOD-05 (Content Intelligence) - For article content
```

---

## Release Criteria for MOD-11

**MVP Requirements**:
- [x] Connect 2+ social platforms
- [x] Create and schedule posts
- [x] Basic analytics (impressions, engagements)
- [x] Manual content repurposing

**Full Release Requirements**:
- [x] All 4 major platforms supported
- [x] AI content repurposing
- [x] Optimal posting time suggestions
- [x] Email marketing integration
- [x] Newsletter builder
- [x] Content syndication
- [x] Comprehensive analytics

---

## Module Implementation Summary

**Completion Date**: 2024-12-28

**Database Migration**:
- `/growlyt-backend/src/main/resources/db/migration/V13__distribution_tables.sql` - 10 tables created

**Backend Services** (7 services):
- SocialAccountService - OAuth, token management, account health
- SocialPostService - Post CRUD, scheduling, publishing queue
- ContentRepurposingService - AI content generation, approval workflow
- SocialAnalyticsService - Metrics collection, engagement tracking
- EmailIntegrationService - Platform connections, list sync
- NewsletterService - Block editor, scheduling, sending
- SyndicationService - Channel management, HARO integration

**Backend Controllers** (8 controllers):
- SocialAccountController
- SocialPostController
- RepurposedContentController
- SocialAnalyticsController
- EmailIntegrationController
- NewsletterController
- SyndicationController
- DistributionDashboardController

**Frontend Pages** (9 pages):
- Distribution Dashboard (`/distribution`)
- Social Accounts (`/distribution/accounts`)
- Post Composer (`/distribution/compose`)
- Social Calendar (`/distribution/calendar`)
- Content Repurposing (`/distribution/repurpose`)
- Newsletters (`/distribution/newsletters`)
- Syndication (`/distribution/syndication`)
- Analytics (`/distribution/analytics`)

**Frontend Infrastructure**:
- Types: `/growlyt-frontend/src/types/distribution.ts`
- API Client: `/growlyt-frontend/src/lib/api/distribution.ts`
- Hooks: `/growlyt-frontend/src/hooks/useDistribution.ts` (50+ hooks)
- Store: `/growlyt-frontend/src/stores/distributionStore.ts`

**Tests**:
- 4 Backend unit test files
- 1 Backend integration test file
- 4 Frontend test files
