# 03 - Website Engine: Dual Website Generation

This document contains exhaustive implementation stories for MOD-04 (Website Generation Engine). This module delivers Growlyt's core value proposition: the dual website architecture with Company Site (conversion-focused) and Blog Site (traffic-focused).

---

## MOD-04: Website Generation Engine

**Purpose**: Generate and manage dual website architecture - Company site optimized for conversion and Blog site optimized for SEO/traffic generation.

**Outcomes**:
- Company websites generated with conversion-optimized pages
- Blog websites generated with SEO-optimized structure
- Customization studio for branding and design
- Preview and publishing workflow
- Custom domain support with auto-SSL

**Screens**: Website Dashboard, Company Site Builder, Blog Site Builder, Customization Studio, Page Editor, Template Gallery, Preview Mode, Publishing Controls
**APIs**: Website CRUD, Page Management, Theme Settings, Publishing, Domain Configuration
**Entities**: Website, WebsitePage, PageSection, Theme, ThemeSettings, MediaAsset, PublishHistory, DomainConfig
**Dependencies**: MOD-01, MOD-02, MOD-03
**Non-Functional Notes**: Website generation should complete in < 5 minutes, published sites must achieve 95+ Lighthouse score

---

### BE-060: Website Database Schema

**Goal**: Create database schema for websites, pages, themes, and publishing.

**Migration V4__create_website_schema.sql**:
```sql
-- Website types enum
CREATE TYPE website_type AS ENUM ('COMPANY', 'BLOG');
CREATE TYPE website_status AS ENUM ('DRAFT', 'GENERATING', 'PUBLISHED', 'PAUSED', 'ARCHIVED');
CREATE TYPE page_status AS ENUM ('DRAFT', 'PUBLISHED', 'ARCHIVED');
CREATE TYPE publish_status AS ENUM ('PENDING', 'IN_PROGRESS', 'COMPLETED', 'FAILED');

-- Websites table
CREATE TABLE websites (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    business_profile_id UUID REFERENCES business_profiles(id),

    -- Website Info
    name VARCHAR(255) NOT NULL,
    type website_type NOT NULL,
    description TEXT,

    -- Domain Configuration
    subdomain VARCHAR(255), -- e.g., "acme" for acme.growlyt.site
    custom_domain VARCHAR(255), -- e.g., "acme.com"
    ssl_status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, PROVISIONING, ACTIVE, FAILED
    ssl_expires_at TIMESTAMP WITH TIME ZONE,

    -- Theme & Branding
    theme_id UUID,
    theme_settings JSONB DEFAULT '{}',
    brand_colors JSONB DEFAULT '{}',
    typography JSONB DEFAULT '{}',
    custom_css TEXT,

    -- SEO Settings
    site_title VARCHAR(255),
    site_description TEXT,
    favicon_url TEXT,
    og_image_url TEXT,
    robots_txt TEXT,
    sitemap_url TEXT,

    -- Analytics & Tracking
    google_analytics_id VARCHAR(50),
    google_tag_manager_id VARCHAR(50),
    facebook_pixel_id VARCHAR(50),
    custom_head_scripts TEXT,
    custom_body_scripts TEXT,

    -- Generation
    generation_status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, IN_PROGRESS, COMPLETED, FAILED
    generation_task_id VARCHAR(255),
    generated_at TIMESTAMP WITH TIME ZONE,

    -- Status
    status website_status DEFAULT 'DRAFT',
    published_at TIMESTAMP WITH TIME ZONE,
    last_published_at TIMESTAMP WITH TIME ZONE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_websites_org ON websites(organization_id);
CREATE INDEX idx_websites_type ON websites(type);
CREATE INDEX idx_websites_status ON websites(status);
CREATE INDEX idx_websites_subdomain ON websites(subdomain);
CREATE INDEX idx_websites_custom_domain ON websites(custom_domain);

CREATE TRIGGER update_websites_updated_at
    BEFORE UPDATE ON websites
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Website pages table
CREATE TABLE website_pages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,

    -- Page Info
    title VARCHAR(255) NOT NULL,
    slug VARCHAR(255) NOT NULL,
    page_type VARCHAR(100) NOT NULL, -- HOME, ABOUT, SERVICES, CONTACT, BLOG_LIST, BLOG_POST, LANDING, CUSTOM
    description TEXT,

    -- Content
    content JSONB DEFAULT '{}', -- Structured content blocks
    html_content TEXT, -- Rendered HTML (cached)

    -- SEO
    meta_title VARCHAR(255),
    meta_description TEXT,
    og_title VARCHAR(255),
    og_description TEXT,
    og_image_url TEXT,
    canonical_url TEXT,
    no_index BOOLEAN DEFAULT FALSE,

    -- Template
    template_id UUID,
    template_settings JSONB DEFAULT '{}',

    -- Hierarchy
    parent_id UUID REFERENCES website_pages(id),
    sort_order INTEGER DEFAULT 0,
    is_in_navigation BOOLEAN DEFAULT TRUE,
    navigation_label VARCHAR(255),

    -- Status
    status page_status DEFAULT 'DRAFT',
    published_at TIMESTAMP WITH TIME ZONE,

    -- Version Control
    version INTEGER DEFAULT 1,
    published_version INTEGER,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(website_id, slug)
);

CREATE INDEX idx_website_pages_website ON website_pages(website_id);
CREATE INDEX idx_website_pages_slug ON website_pages(website_id, slug);
CREATE INDEX idx_website_pages_type ON website_pages(page_type);
CREATE INDEX idx_website_pages_parent ON website_pages(parent_id);

CREATE TRIGGER update_website_pages_updated_at
    BEFORE UPDATE ON website_pages
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Page sections/blocks table
CREATE TABLE page_sections (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    page_id UUID NOT NULL REFERENCES website_pages(id) ON DELETE CASCADE,

    -- Section Info
    section_type VARCHAR(100) NOT NULL, -- HERO, TEXT, IMAGE, CTA, TESTIMONIALS, FAQ, FORM, etc.
    name VARCHAR(255),

    -- Content
    content JSONB NOT NULL DEFAULT '{}',
    settings JSONB DEFAULT '{}',

    -- Layout
    sort_order INTEGER DEFAULT 0,
    is_visible BOOLEAN DEFAULT TRUE,

    -- Responsive
    desktop_settings JSONB DEFAULT '{}',
    tablet_settings JSONB DEFAULT '{}',
    mobile_settings JSONB DEFAULT '{}',

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_page_sections_page ON page_sections(page_id);
CREATE INDEX idx_page_sections_type ON page_sections(section_type);

-- Website themes table
CREATE TABLE website_themes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    -- Theme Info
    name VARCHAR(255) NOT NULL,
    slug VARCHAR(255) UNIQUE NOT NULL,
    description TEXT,
    preview_image_url TEXT,
    preview_url TEXT,

    -- Classification
    category VARCHAR(100), -- BUSINESS, PORTFOLIO, BLOG, ECOMMERCE, LANDING
    industries TEXT[], -- Recommended industries
    tags TEXT[],

    -- Theme Files
    css_url TEXT,
    js_url TEXT,
    assets_base_url TEXT,

    -- Defaults
    default_colors JSONB DEFAULT '{}',
    default_typography JSONB DEFAULT '{}',
    default_settings JSONB DEFAULT '{}',

    -- Templates included
    page_templates JSONB DEFAULT '[]', -- Array of template definitions

    -- Status
    is_active BOOLEAN DEFAULT TRUE,
    is_premium BOOLEAN DEFAULT FALSE,
    premium_price DECIMAL(10,2),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_website_themes_category ON website_themes(category);
CREATE INDEX idx_website_themes_active ON website_themes(is_active);

-- Seed default themes
INSERT INTO website_themes (name, slug, category, description, default_colors, default_typography) VALUES
    ('Modern Business', 'modern-business', 'BUSINESS', 'Clean and professional theme for service businesses',
     '{"primary": "#0ea5e9", "secondary": "#64748b", "accent": "#f59e0b"}',
     '{"headingFont": "Plus Jakarta Sans", "bodyFont": "Inter"}'),
    ('Minimal Blog', 'minimal-blog', 'BLOG', 'Clean typography-focused blog theme',
     '{"primary": "#18181b", "secondary": "#71717a", "accent": "#3b82f6"}',
     '{"headingFont": "Playfair Display", "bodyFont": "Source Sans Pro"}'),
    ('Bold Landing', 'bold-landing', 'LANDING', 'High-conversion landing page theme',
     '{"primary": "#7c3aed", "secondary": "#a78bfa", "accent": "#10b981"}',
     '{"headingFont": "Space Grotesk", "bodyFont": "Inter"}');

-- Media assets table
CREATE TABLE media_assets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID REFERENCES websites(id) ON DELETE SET NULL,

    -- File Info
    file_name VARCHAR(255) NOT NULL,
    original_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(100) NOT NULL, -- image, video, document
    mime_type VARCHAR(100) NOT NULL,
    file_size INTEGER NOT NULL, -- bytes

    -- Storage
    storage_url TEXT NOT NULL,
    cdn_url TEXT,
    thumbnail_url TEXT,

    -- Image Specific
    width INTEGER,
    height INTEGER,
    alt_text TEXT,

    -- Metadata
    metadata JSONB DEFAULT '{}',
    tags TEXT[],

    -- Usage tracking
    usage_count INTEGER DEFAULT 0,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_media_assets_org ON media_assets(organization_id);
CREATE INDEX idx_media_assets_website ON media_assets(website_id);
CREATE INDEX idx_media_assets_type ON media_assets(file_type);

-- Publish history table
CREATE TABLE publish_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,

    -- Publish Info
    version INTEGER NOT NULL,
    publish_type VARCHAR(50) NOT NULL, -- FULL, INCREMENTAL, PAGE_ONLY
    pages_published INTEGER DEFAULT 0,

    -- Status
    status publish_status DEFAULT 'PENDING',
    started_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    error_message TEXT,

    -- Details
    changes JSONB DEFAULT '[]', -- Array of {page, action, details}
    deployment_url TEXT,

    -- Actor
    published_by UUID REFERENCES users(id),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_publish_history_website ON publish_history(website_id);
CREATE INDEX idx_publish_history_status ON publish_history(status);

-- Domain configurations table
CREATE TABLE domain_configs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,

    -- Domain Info
    domain VARCHAR(255) NOT NULL UNIQUE,
    domain_type VARCHAR(50) NOT NULL, -- SUBDOMAIN, CUSTOM, ALIAS

    -- DNS
    dns_configured BOOLEAN DEFAULT FALSE,
    dns_records JSONB DEFAULT '[]', -- Required DNS records
    dns_verified_at TIMESTAMP WITH TIME ZONE,

    -- SSL
    ssl_status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, PROVISIONING, ACTIVE, EXPIRED, FAILED
    ssl_certificate_id VARCHAR(255),
    ssl_issued_at TIMESTAMP WITH TIME ZONE,
    ssl_expires_at TIMESTAMP WITH TIME ZONE,

    -- Status
    is_primary BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_domain_configs_website ON domain_configs(website_id);
CREATE INDEX idx_domain_configs_domain ON domain_configs(domain);

-- Page versions for history
CREATE TABLE page_versions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    page_id UUID NOT NULL REFERENCES website_pages(id) ON DELETE CASCADE,

    version INTEGER NOT NULL,
    content JSONB NOT NULL,
    meta_title VARCHAR(255),
    meta_description TEXT,

    -- Change tracking
    change_summary TEXT,
    changed_by UUID REFERENCES users(id),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(page_id, version)
);

CREATE INDEX idx_page_versions_page ON page_versions(page_id);
```

**Acceptance Criteria**:
- [ ] All tables created with correct constraints
- [ ] Default themes seeded
- [ ] Foreign key relationships established
- [ ] Indexes optimized for common queries
- [ ] Version history for pages supported
- [ ] Domain configuration with SSL tracking

---

### BE-061: Website CRUD API

**Goal**: Implement CRUD operations for websites.

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| /api/v1/websites | GET | Required | List organization's websites |
| /api/v1/websites | POST | Required | Create new website |
| /api/v1/websites/{id} | GET | Required | Get website details |
| /api/v1/websites/{id} | PUT | Required | Update website |
| /api/v1/websites/{id} | DELETE | Required | Delete website |

**List Websites Response (200 OK)**:
```json
{
  "items": [
    {
      "id": "723e4567-e89b-12d3-a456-426614174000",
      "name": "Acme Corp Website",
      "type": "COMPANY",
      "status": "PUBLISHED",
      "subdomain": "acme",
      "customDomain": "acme.com",
      "sslStatus": "ACTIVE",
      "publishedAt": "2024-12-20T10:00:00Z",
      "pageCount": 8,
      "previewUrl": "https://acme.growlyt.site",
      "liveUrl": "https://acme.com",
      "createdAt": "2024-12-15T10:00:00Z"
    },
    {
      "id": "823e4567-e89b-12d3-a456-426614174000",
      "name": "Acme Blog",
      "type": "BLOG",
      "status": "PUBLISHED",
      "subdomain": "acme-blog",
      "customDomain": "blog.acme.com",
      "sslStatus": "ACTIVE",
      "publishedAt": "2024-12-20T10:00:00Z",
      "pageCount": 25,
      "previewUrl": "https://acme-blog.growlyt.site",
      "liveUrl": "https://blog.acme.com",
      "createdAt": "2024-12-15T10:00:00Z"
    }
  ],
  "pagination": {
    "page": 1,
    "size": 20,
    "total": 2,
    "totalPages": 1
  }
}
```

**Create Website Request**:
```json
{
  "name": "Acme Corp Website",
  "type": "COMPANY",
  "subdomain": "acme",
  "businessProfileId": "123e4567-e89b-12d3-a456-426614174000",
  "themeId": "923e4567-e89b-12d3-a456-426614174000",
  "generateContent": true
}
```

**Create Website Response (201 Created)**:
```json
{
  "id": "723e4567-e89b-12d3-a456-426614174000",
  "name": "Acme Corp Website",
  "type": "COMPANY",
  "status": "GENERATING",
  "subdomain": "acme",
  "generationTaskId": "task_abc123",
  "estimatedGenerationTime": 180,
  "createdAt": "2024-12-20T10:00:00Z"
}
```

**Get Website Response (200 OK)**:
```json
{
  "id": "723e4567-e89b-12d3-a456-426614174000",
  "organizationId": "223e4567-e89b-12d3-a456-426614174000",
  "businessProfileId": "123e4567-e89b-12d3-a456-426614174000",
  "name": "Acme Corp Website",
  "type": "COMPANY",
  "description": "Professional website for Acme Corp",
  "subdomain": "acme",
  "customDomain": "acme.com",
  "sslStatus": "ACTIVE",
  "theme": {
    "id": "923e4567-e89b-12d3-a456-426614174000",
    "name": "Modern Business",
    "slug": "modern-business"
  },
  "themeSettings": {
    "headerStyle": "sticky",
    "footerStyle": "detailed",
    "ctaStyle": "rounded"
  },
  "brandColors": {
    "primary": "#0ea5e9",
    "secondary": "#64748b",
    "accent": "#f59e0b"
  },
  "typography": {
    "headingFont": "Plus Jakarta Sans",
    "bodyFont": "Inter",
    "headingWeight": 700,
    "bodyWeight": 400
  },
  "seo": {
    "siteTitle": "Acme Corp | Startup Accounting",
    "siteDescription": "Austin's premier startup accounting firm",
    "faviconUrl": "https://cdn.growlyt.com/acme/favicon.ico",
    "ogImageUrl": "https://cdn.growlyt.com/acme/og-image.jpg"
  },
  "analytics": {
    "googleAnalyticsId": "G-XXXXXXXXXX",
    "googleTagManagerId": null,
    "facebookPixelId": null
  },
  "pages": [
    {
      "id": "a23e4567-e89b-12d3-a456-426614174000",
      "title": "Home",
      "slug": "/",
      "pageType": "HOME",
      "status": "PUBLISHED",
      "isInNavigation": true
    },
    {
      "id": "b23e4567-e89b-12d3-a456-426614174000",
      "title": "Services",
      "slug": "/services",
      "pageType": "SERVICES",
      "status": "PUBLISHED",
      "isInNavigation": true
    }
  ],
  "status": "PUBLISHED",
  "publishedAt": "2024-12-20T10:00:00Z",
  "lastPublishedAt": "2024-12-20T10:00:00Z",
  "previewUrl": "https://acme.growlyt.site",
  "liveUrl": "https://acme.com",
  "createdAt": "2024-12-15T10:00:00Z",
  "updatedAt": "2024-12-20T10:00:00Z"
}
```

**Update Website Request**:
```json
{
  "name": "Acme Corporation Website",
  "brandColors": {
    "primary": "#3b82f6",
    "secondary": "#6366f1",
    "accent": "#10b981"
  },
  "seo": {
    "siteTitle": "Acme Corporation | Leading Startup Accounting",
    "siteDescription": "Expert accounting for startups and e-commerce"
  },
  "analytics": {
    "googleAnalyticsId": "G-NEWID12345"
  }
}
```

**Business Rules**:
- Maximum 2 websites per organization (1 COMPANY, 1 BLOG) on Starter/Growth
- Scale/Enterprise can have unlimited websites
- Subdomain must be unique across platform
- Custom domain requires DNS verification
- Deleting published website requires confirmation

**Acceptance Criteria**:
- [ ] Website CRUD operations work correctly
- [ ] Tier limits enforced on website count
- [ ] Subdomain uniqueness validated
- [ ] Theme settings applied correctly
- [ ] SEO fields validated and sanitized
- [ ] Changes logged in audit log

---

### BE-062: AI Website Generation Service

**Goal**: Implement AI-powered website content generation.

**Service Interface**:
```java
public interface WebsiteGenerationService {
    GenerationTask generateCompanySite(UUID businessProfileId, GenerationConfig config);
    GenerationTask generateBlogSite(UUID businessProfileId, GenerationConfig config);
    GenerationStatus getGenerationStatus(String taskId);
    void cancelGeneration(String taskId);
}

@Data
public class GenerationConfig {
    private UUID themeId;
    private List<String> pagesToGenerate; // If null, generate all
    private boolean generateImages;
    private String imageStyle; // STOCK, AI_GENERATED, ILLUSTRATIONS
    private boolean generateTestimonials;
    private int testimonialCount;
}

@Data
public class GenerationTask {
    private String taskId;
    private String status; // QUEUED, IN_PROGRESS, COMPLETED, FAILED
    private int progressPercent;
    private String currentStep;
    private List<String> stepsCompleted;
    private Instant startedAt;
    private Instant estimatedCompletion;
}
```

**Company Site Pages Generated**:
| Page Type | AI Content Generated |
|-----------|---------------------|
| HOME | Hero headline, subheadline, value props, CTA text |
| ABOUT | Company story, mission, team section, credentials |
| SERVICES | Service descriptions, benefits, pricing hints |
| PRICING | Pricing packages (if applicable) |
| CONTACT | Contact intro, form labels, map embed |
| FAQ | 10-15 common questions based on industry |
| TESTIMONIALS | Placeholder testimonials (or real if provided) |
| CASE_STUDIES | Template for case studies |

**Blog Site Structure Generated**:
| Element | AI Content Generated |
|---------|---------------------|
| HOME | Blog intro, featured posts area |
| CATEGORY_PAGES | Based on persona topics |
| AUTHOR_PAGE | From business profile |
| TOPIC_CLUSTERS | From keyword research |
| INITIAL_POSTS | 5 foundational articles |

**Generation Pipeline**:
1. Load business profile and personas
2. Select appropriate theme
3. Generate page structure
4. Generate content for each section
5. Generate/select images
6. Apply branding (colors, fonts)
7. Validate and optimize
8. Create preview deployment

**Acceptance Criteria**:
- [ ] Company site generation completes in < 3 minutes
- [ ] Blog site generation completes in < 5 minutes
- [ ] All pages populated with relevant content
- [ ] Images selected/generated appropriately
- [ ] Branding applied consistently
- [ ] Progress updates available via polling
- [ ] Failed generation provides error details

---

### BE-063: Website Page API

**Goal**: Implement CRUD operations for website pages.

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| /api/v1/websites/{id}/pages | GET | Required | List website pages |
| /api/v1/websites/{id}/pages | POST | Required | Create new page |
| /api/v1/websites/{id}/pages/{pageId} | GET | Required | Get page details |
| /api/v1/websites/{id}/pages/{pageId} | PUT | Required | Update page |
| /api/v1/websites/{id}/pages/{pageId} | DELETE | Required | Delete page |
| /api/v1/websites/{id}/pages/{pageId}/duplicate | POST | Required | Duplicate page |
| /api/v1/websites/{id}/pages/reorder | PUT | Required | Reorder pages |

**List Pages Response (200 OK)**:
```json
{
  "items": [
    {
      "id": "a23e4567-e89b-12d3-a456-426614174000",
      "title": "Home",
      "slug": "/",
      "pageType": "HOME",
      "status": "PUBLISHED",
      "isInNavigation": true,
      "navigationLabel": "Home",
      "sortOrder": 0,
      "sectionCount": 6,
      "version": 3,
      "publishedVersion": 3,
      "updatedAt": "2024-12-20T10:00:00Z"
    },
    {
      "id": "b23e4567-e89b-12d3-a456-426614174000",
      "title": "Our Services",
      "slug": "/services",
      "pageType": "SERVICES",
      "status": "PUBLISHED",
      "isInNavigation": true,
      "navigationLabel": "Services",
      "sortOrder": 1,
      "sectionCount": 8,
      "version": 2,
      "publishedVersion": 2,
      "updatedAt": "2024-12-19T10:00:00Z"
    }
  ],
  "pagination": {
    "page": 1,
    "size": 50,
    "total": 8,
    "totalPages": 1
  }
}
```

**Get Page Details Response (200 OK)**:
```json
{
  "id": "a23e4567-e89b-12d3-a456-426614174000",
  "websiteId": "723e4567-e89b-12d3-a456-426614174000",
  "title": "Home",
  "slug": "/",
  "pageType": "HOME",
  "description": "Main landing page for Acme Corp",
  "content": {
    "sections": [
      {
        "id": "sec-001",
        "type": "HERO",
        "content": {
          "headline": "The startup accountant who speaks founder, not finance",
          "subheadline": "Expert accounting for startups and e-commerce businesses",
          "ctaText": "Book a Free Consultation",
          "ctaUrl": "/contact",
          "backgroundImage": "https://cdn.growlyt.com/acme/hero-bg.jpg"
        },
        "settings": {
          "layout": "centered",
          "height": "full",
          "overlay": true,
          "overlayOpacity": 0.6
        }
      },
      {
        "id": "sec-002",
        "type": "VALUE_PROPS",
        "content": {
          "headline": "Why Choose Acme?",
          "items": [
            {
              "icon": "rocket",
              "title": "Startup Native",
              "description": "We've been in your shoes..."
            }
          ]
        }
      }
    ]
  },
  "seo": {
    "metaTitle": "Acme Corp | Startup Accounting Austin",
    "metaDescription": "Expert accounting for startups and e-commerce...",
    "ogTitle": "Acme Corp | Startup Accounting",
    "ogDescription": "Expert accounting for startups...",
    "ogImageUrl": "https://cdn.growlyt.com/acme/og-home.jpg",
    "canonicalUrl": "https://acme.com/",
    "noIndex": false
  },
  "template": {
    "id": "tpl-001",
    "name": "Homepage Classic"
  },
  "hierarchy": {
    "parentId": null,
    "children": []
  },
  "navigation": {
    "isInNavigation": true,
    "label": "Home",
    "sortOrder": 0
  },
  "status": "PUBLISHED",
  "version": 3,
  "publishedVersion": 3,
  "publishedAt": "2024-12-20T10:00:00Z",
  "createdAt": "2024-12-15T10:00:00Z",
  "updatedAt": "2024-12-20T10:00:00Z"
}
```

**Create Page Request**:
```json
{
  "title": "Case Studies",
  "slug": "/case-studies",
  "pageType": "CUSTOM",
  "templateId": "tpl-003",
  "isInNavigation": true,
  "navigationLabel": "Case Studies",
  "seo": {
    "metaTitle": "Case Studies | Acme Corp",
    "metaDescription": "See how we've helped startups..."
  }
}
```

**Update Page Request**:
```json
{
  "title": "Our Case Studies",
  "content": {
    "sections": [
      {
        "id": "sec-001",
        "type": "HERO",
        "content": {
          "headline": "Success Stories",
          "subheadline": "Real results from real clients"
        }
      }
    ]
  },
  "seo": {
    "metaTitle": "Case Studies - Real Client Results | Acme Corp"
  }
}
```

**Reorder Pages Request**:
```json
{
  "pageOrder": [
    { "id": "a23e4567-e89b-12d3-a456-426614174000", "sortOrder": 0 },
    { "id": "b23e4567-e89b-12d3-a456-426614174000", "sortOrder": 1 },
    { "id": "c23e4567-e89b-12d3-a456-426614174000", "sortOrder": 2 }
  ]
}
```

**Acceptance Criteria**:
- [ ] Page CRUD operations work correctly
- [ ] Slug uniqueness validated per website
- [ ] Content sections stored as JSONB
- [ ] Version incremented on each update
- [ ] Page hierarchy supported (parent/child)
- [ ] Navigation order maintained
- [ ] Duplicate creates new page with content copy

---

### BE-064: Page Section Types & Components

**Goal**: Define available section types for page building.

**Section Type Registry**:
```java
public enum SectionType {
    // Layout
    HERO,
    HEADER,
    FOOTER,
    DIVIDER,
    SPACER,

    // Content
    TEXT,
    TEXT_WITH_IMAGE,
    IMAGE,
    IMAGE_GALLERY,
    VIDEO,
    EMBED,

    // Marketing
    VALUE_PROPS,
    FEATURES,
    BENEFITS,
    STATS_COUNTER,
    COMPARISON_TABLE,
    PRICING_TABLE,

    // Social Proof
    TESTIMONIALS,
    TESTIMONIAL_SLIDER,
    CASE_STUDY_CARD,
    CLIENT_LOGOS,
    AWARDS,

    // Conversion
    CTA_BANNER,
    CTA_SECTION,
    CONTACT_FORM,
    NEWSLETTER_SIGNUP,
    BOOKING_WIDGET,
    CHAT_WIDGET,

    // Navigation
    NAVIGATION_MENU,
    BREADCRUMBS,
    SIDEBAR,
    TABLE_OF_CONTENTS,

    // Blog Specific
    BLOG_LIST,
    BLOG_GRID,
    RELATED_POSTS,
    AUTHOR_BIO,
    SHARE_BUTTONS,
    COMMENTS,

    // SEO
    FAQ_ACCORDION,
    SCHEMA_FAQ,

    // Custom
    HTML_BLOCK,
    CODE_BLOCK
}
```

**Section Schema Examples**:

**HERO Section**:
```json
{
  "type": "HERO",
  "schema": {
    "content": {
      "headline": { "type": "string", "maxLength": 100, "required": true },
      "subheadline": { "type": "string", "maxLength": 200 },
      "ctaText": { "type": "string", "maxLength": 50 },
      "ctaUrl": { "type": "string", "format": "uri" },
      "secondaryCtaText": { "type": "string", "maxLength": 50 },
      "secondaryCtaUrl": { "type": "string", "format": "uri" },
      "backgroundImage": { "type": "string", "format": "uri" },
      "backgroundVideo": { "type": "string", "format": "uri" }
    },
    "settings": {
      "layout": { "type": "enum", "values": ["left", "center", "right", "split"] },
      "height": { "type": "enum", "values": ["auto", "medium", "tall", "full"] },
      "overlay": { "type": "boolean", "default": false },
      "overlayColor": { "type": "string", "format": "color" },
      "overlayOpacity": { "type": "number", "min": 0, "max": 1 },
      "textColor": { "type": "enum", "values": ["light", "dark"] }
    }
  }
}
```

**TESTIMONIALS Section**:
```json
{
  "type": "TESTIMONIALS",
  "schema": {
    "content": {
      "headline": { "type": "string" },
      "items": {
        "type": "array",
        "items": {
          "quote": { "type": "string", "required": true },
          "authorName": { "type": "string", "required": true },
          "authorTitle": { "type": "string" },
          "authorCompany": { "type": "string" },
          "authorImage": { "type": "string", "format": "uri" },
          "rating": { "type": "integer", "min": 1, "max": 5 }
        }
      }
    },
    "settings": {
      "layout": { "type": "enum", "values": ["grid", "slider", "masonry"] },
      "columns": { "type": "integer", "min": 1, "max": 4 },
      "showRating": { "type": "boolean", "default": true },
      "showImage": { "type": "boolean", "default": true }
    }
  }
}
```

**Acceptance Criteria**:
- [ ] All section types defined with schemas
- [ ] Content validation against schema
- [ ] Default values applied for optional fields
- [ ] Responsive settings per breakpoint
- [ ] Section templates available for quick insertion

---

### BE-065: Website Publishing API

**Goal**: Implement website publishing and deployment.

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| /api/v1/websites/{id}/publish | POST | Required | Publish website |
| /api/v1/websites/{id}/unpublish | POST | Required | Unpublish website |
| /api/v1/websites/{id}/preview | GET | Required | Get preview URL |
| /api/v1/websites/{id}/publish-history | GET | Required | Get publish history |

**Publish Request**:
```json
{
  "publishType": "FULL",
  "includeUnpublishedPages": false,
  "purgeCache": true
}
```

**Publish Response (202 Accepted)**:
```json
{
  "publishId": "pub_abc123",
  "status": "IN_PROGRESS",
  "publishType": "FULL",
  "estimatedTimeSeconds": 30,
  "message": "Publishing 8 pages..."
}
```

**Poll Publish Status (GET /api/v1/websites/{id}/publish/{publishId})**:
```json
{
  "publishId": "pub_abc123",
  "status": "COMPLETED",
  "publishType": "FULL",
  "pagesPublished": 8,
  "deploymentUrl": "https://acme.growlyt.site",
  "completedAt": "2024-12-20T10:01:00Z",
  "changes": [
    { "page": "Home", "action": "UPDATED" },
    { "page": "Services", "action": "UPDATED" },
    { "page": "About", "action": "NO_CHANGE" }
  ]
}
```

**Publishing Pipeline**:
1. Validate all pages
2. Generate static HTML for each page
3. Optimize assets (images, CSS, JS)
4. Upload to CDN
5. Update DNS/routing
6. Purge edge cache
7. Verify deployment

**Acceptance Criteria**:
- [ ] Full publish deploys all pages
- [ ] Incremental publish only changed pages
- [ ] Preview URL available before publish
- [ ] Publish history tracked
- [ ] Rollback to previous version available
- [ ] Publishing status updates in real-time

---

### BE-066: Domain Configuration API

**Goal**: Implement custom domain management with SSL.

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| /api/v1/websites/{id}/domains | GET | Required | List domains |
| /api/v1/websites/{id}/domains | POST | Required | Add custom domain |
| /api/v1/websites/{id}/domains/{domainId} | DELETE | Required | Remove domain |
| /api/v1/websites/{id}/domains/{domainId}/verify | POST | Required | Verify DNS |
| /api/v1/websites/{id}/domains/{domainId}/ssl | POST | Required | Provision SSL |

**Add Domain Request**:
```json
{
  "domain": "www.acme.com",
  "isPrimary": true
}
```

**Add Domain Response (201 Created)**:
```json
{
  "id": "dom_abc123",
  "domain": "www.acme.com",
  "domainType": "CUSTOM",
  "isPrimary": true,
  "dnsConfigured": false,
  "dnsRecords": [
    {
      "type": "CNAME",
      "name": "www",
      "value": "custom.growlyt.site",
      "status": "PENDING"
    }
  ],
  "sslStatus": "PENDING",
  "createdAt": "2024-12-20T10:00:00Z"
}
```

**Verify DNS Response (200 OK)**:
```json
{
  "id": "dom_abc123",
  "domain": "www.acme.com",
  "dnsConfigured": true,
  "dnsVerifiedAt": "2024-12-20T10:05:00Z",
  "dnsRecords": [
    {
      "type": "CNAME",
      "name": "www",
      "value": "custom.growlyt.site",
      "status": "VERIFIED"
    }
  ],
  "sslStatus": "READY_TO_PROVISION"
}
```

**SSL Provision Response (202 Accepted)**:
```json
{
  "id": "dom_abc123",
  "domain": "www.acme.com",
  "sslStatus": "PROVISIONING",
  "estimatedTimeSeconds": 60,
  "message": "SSL certificate is being provisioned..."
}
```

**Acceptance Criteria**:
- [ ] Custom domain added with DNS instructions
- [ ] DNS verification checks records
- [ ] SSL auto-provisioned via Let's Encrypt
- [ ] Primary domain set for redirects
- [ ] Multiple domains supported (aliases)
- [ ] SSL renewal handled automatically

---

### BE-067: Theme & Customization API

**Goal**: Implement theme selection and customization.

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| /api/v1/themes | GET | Required | List available themes |
| /api/v1/themes/{id} | GET | Required | Get theme details |
| /api/v1/websites/{id}/theme | PUT | Required | Apply theme |
| /api/v1/websites/{id}/theme/settings | GET | Required | Get theme settings |
| /api/v1/websites/{id}/theme/settings | PUT | Required | Update settings |

**List Themes Response (200 OK)**:
```json
{
  "items": [
    {
      "id": "923e4567-e89b-12d3-a456-426614174000",
      "name": "Modern Business",
      "slug": "modern-business",
      "description": "Clean and professional theme for service businesses",
      "previewImageUrl": "https://cdn.growlyt.com/themes/modern-business/preview.jpg",
      "previewUrl": "https://themes.growlyt.com/modern-business",
      "category": "BUSINESS",
      "industries": ["professional-services", "saas-technology"],
      "isPremium": false,
      "defaultColors": {
        "primary": "#0ea5e9",
        "secondary": "#64748b",
        "accent": "#f59e0b"
      },
      "defaultTypography": {
        "headingFont": "Plus Jakarta Sans",
        "bodyFont": "Inter"
      }
    }
  ]
}
```

**Apply Theme Request**:
```json
{
  "themeId": "923e4567-e89b-12d3-a456-426614174000",
  "preserveContent": true,
  "applyDefaultSettings": true
}
```

**Theme Settings Response (200 OK)**:
```json
{
  "colors": {
    "primary": "#0ea5e9",
    "secondary": "#64748b",
    "accent": "#f59e0b",
    "background": "#ffffff",
    "text": "#1e293b",
    "mutedText": "#64748b"
  },
  "typography": {
    "headingFont": "Plus Jakarta Sans",
    "bodyFont": "Inter",
    "headingWeight": 700,
    "bodyWeight": 400,
    "baseFontSize": 16,
    "headingScale": 1.25
  },
  "layout": {
    "maxWidth": 1280,
    "headerStyle": "sticky",
    "footerStyle": "detailed",
    "sidebarPosition": "left"
  },
  "components": {
    "buttonStyle": "rounded",
    "buttonSize": "medium",
    "cardStyle": "shadow",
    "inputStyle": "outlined"
  },
  "animations": {
    "enabled": true,
    "speed": "normal",
    "scrollAnimations": true
  },
  "customCss": ""
}
```

**Update Theme Settings Request**:
```json
{
  "colors": {
    "primary": "#3b82f6"
  },
  "typography": {
    "headingFont": "Space Grotesk"
  },
  "customCss": ".hero-section { padding-top: 100px; }"
}
```

**Acceptance Criteria**:
- [ ] Themes listed with previews
- [ ] Theme can be applied/changed
- [ ] Settings merge with theme defaults
- [ ] Custom CSS supported
- [ ] Changes preview before publish
- [ ] Premium themes require appropriate tier

---

### BE-068: Media Asset API

**Goal**: Implement media upload and management.

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| /api/v1/media | GET | Required | List media assets |
| /api/v1/media | POST | Required | Upload media |
| /api/v1/media/{id} | GET | Required | Get media details |
| /api/v1/media/{id} | PUT | Required | Update media metadata |
| /api/v1/media/{id} | DELETE | Required | Delete media |
| /api/v1/media/bulk | POST | Required | Bulk upload |

**Upload Media Request (multipart/form-data)**:
```
file: [binary]
websiteId: 723e4567-e89b-12d3-a456-426614174000
altText: Team meeting photo
tags: ["team", "office", "meeting"]
```

**Upload Response (201 Created)**:
```json
{
  "id": "med_abc123",
  "fileName": "team-meeting.jpg",
  "originalName": "IMG_1234.jpg",
  "fileType": "image",
  "mimeType": "image/jpeg",
  "fileSize": 245678,
  "storageUrl": "https://storage.growlyt.com/acme/team-meeting.jpg",
  "cdnUrl": "https://cdn.growlyt.com/acme/team-meeting.jpg",
  "thumbnailUrl": "https://cdn.growlyt.com/acme/team-meeting-thumb.jpg",
  "width": 1920,
  "height": 1080,
  "altText": "Team meeting photo",
  "tags": ["team", "office", "meeting"],
  "createdAt": "2024-12-20T10:00:00Z"
}
```

**List Media Response (200 OK)**:
```json
{
  "items": [
    {
      "id": "med_abc123",
      "fileName": "team-meeting.jpg",
      "fileType": "image",
      "cdnUrl": "https://cdn.growlyt.com/acme/team-meeting.jpg",
      "thumbnailUrl": "https://cdn.growlyt.com/acme/team-meeting-thumb.jpg",
      "width": 1920,
      "height": 1080,
      "fileSize": 245678,
      "usageCount": 3,
      "createdAt": "2024-12-20T10:00:00Z"
    }
  ],
  "pagination": {
    "page": 1,
    "size": 24,
    "total": 45,
    "totalPages": 2
  }
}
```

**Image Processing Pipeline**:
1. Validate file type and size
2. Scan for malware
3. Upload to object storage
4. Generate thumbnails (150x150, 300x300, 600x600)
5. Optimize for web (compress, convert to WebP)
6. Upload to CDN
7. Extract metadata (EXIF, dimensions)

**Acceptance Criteria**:
- [ ] Image upload with validation (max 10MB)
- [ ] Video upload supported (max 100MB)
- [ ] Automatic thumbnail generation
- [ ] CDN URL returned for fast loading
- [ ] Alt text required for accessibility
- [ ] Tags for organization
- [ ] Usage tracking across pages

---

### FE-060: Website Dashboard

**Goal**: Create the main website management dashboard.

**Wireframe**:
```
+------------------------------------------------------------------+
| Your Websites                                                      |
+------------------------------------------------------------------+
|                                                                    |
| +-------------------------------+ +-------------------------------+|
| | [Screenshot]                  | | [Screenshot]                  ||
| |                               | |                               ||
| | Acme Corp Website             | | Acme Blog                     ||
| | acme.com                      | | blog.acme.com                 ||
| |                               | |                               ||
| | Status: Published             | | Status: Published             ||
| | 8 pages | Updated 2 hrs ago   | | 25 posts | Updated 1 hr ago  ||
| |                               | |                               ||
| | [Edit] [Preview] [...]        | | [Edit] [Preview] [...]        ||
| +-------------------------------+ +-------------------------------+|
|                                                                    |
| Quick Actions                                                      |
| +----------------------------------------------------------------+|
| | [+ Add Page]  [Upload Media]  [View Analytics]  [SEO Settings] ||
| +----------------------------------------------------------------+|
|                                                                    |
| Recent Activity                                                    |
| +----------------------------------------------------------------+|
| | Dec 20, 10:00 - Published "New Case Study" to Blog             ||
| | Dec 20, 09:30 - Updated Homepage hero section                  ||
| | Dec 19, 15:00 - Added new team member to About page            ||
| +----------------------------------------------------------------+|
|                                                                    |
+------------------------------------------------------------------+
```

**Components**:
- `WebsiteDashboard` - Main container
- `WebsiteCard` - Website preview card with actions
- `WebsiteStatus` - Status badge (Draft, Published, etc.)
- `QuickActions` - Common action shortcuts
- `ActivityFeed` - Recent website changes

**UX Behaviors**:
- Empty State: "Generate your first website" CTA
- Loading State: Skeleton cards while loading
- Error State: Error message with retry
- Website generating: Progress indicator

**Acceptance Criteria**:
- [ ] Both websites displayed as cards
- [ ] Preview screenshots updated periodically
- [ ] Quick actions accessible
- [ ] Activity feed shows recent changes
- [ ] Generation progress shown for new sites
- [ ] Mobile responsive grid

---

### FE-061: Page List & Navigation

**Goal**: Create page listing with drag-and-drop ordering.

**Wireframe**:
```
+------------------------------------------------------------------+
| Pages                                        [+ Add Page]         |
+------------------------------------------------------------------+
| [Drag] | Page                | Type     | Status    | Actions    |
+------------------------------------------------------------------+
| [=]    | Home               | Home     | Published | [Edit] [...|
| [=]    | Services           | Services | Published | [Edit] [...|
| [=]    |   > Bookkeeping    | Custom   | Published | [Edit] [...|
| [=]    |   > Tax Planning   | Custom   | Published | [Edit] [...|
| [=]    | About              | About    | Published | [Edit] [...|
| [=]    | Case Studies       | Custom   | Draft     | [Edit] [...|
| [=]    | Contact            | Contact  | Published | [Edit] [...|
| [=]    | Pricing            | Pricing  | Draft     | [Edit] [...|
+------------------------------------------------------------------+
|                                                                    |
| Navigation Preview                                                 |
| +----------------------------------------------------------------+|
| | Home | Services v | About | Contact                            ||
| |        - Bookkeeping                                            ||
| |        - Tax Planning                                           ||
| +----------------------------------------------------------------+|
|                                                                    |
+------------------------------------------------------------------+
```

**Components**:
- `PageList` - Table/list of pages
- `PageRow` - Individual page row with actions
- `PageTypeIcon` - Icon per page type
- `PageStatusBadge` - Draft/Published badge
- `NavigationPreview` - Live nav preview
- `AddPageModal` - Create new page dialog

**UX Behaviors**:
- Drag handle for reordering
- Indent for child pages
- Click to edit
- Right-click context menu
- Bulk actions (publish, delete)

**Acceptance Criteria**:
- [ ] All pages listed with hierarchy
- [ ] Drag-and-drop reordering
- [ ] Status badges accurate
- [ ] Navigation preview updates live
- [ ] Add page opens type selector
- [ ] Bulk select and actions

---

### FE-062: Visual Page Editor

**Goal**: Create a visual page editor with section blocks.

**Wireframe**:
```
+------------------------------------------------------------------+
| Edit: Home                       [Preview] [Save Draft] [Publish] |
+------------------------------------------------------------------+
| [Desktop] [Tablet] [Mobile]                                       |
+------------------------------------------------------------------+
|                     |                                              |
| Sections            |  Canvas                                     |
| +-------------+     |  +--------------------------------------+   |
| | [+] Add     |     |  |                                      |   |
| +-------------+     |  |  [Hero Section]                      |   |
| | HERO        |     |  |  +----------------------------------+|   |
| | +---------+ |     |  |  | The startup accountant who...   ||   |
| | |  HERO   | |     |  |  | [Edit] [Move] [Delete]          ||   |
| | +---------+ |     |  |  +----------------------------------+|   |
| +-------------+     |  |                                      |   |
| | VALUE_PROPS |     |  |  [Value Props Section]              |   |
| | +---------+ |     |  |  +----------------------------------+|   |
| | |  PROPS  | |     |  |  | Why Choose Acme?                ||   |
| | +---------+ |     |  |  | [Edit] [Move] [Delete]          ||   |
| +-------------+     |  |  +----------------------------------+|   |
| | CTA        |     |  |                                      |   |
| | +---------+ |     |  |  [CTA Section]                      |   |
| | |  CTA    | |     |  |  +----------------------------------+|   |
| | +---------+ |     |  |  | Ready to get started?           ||   |
| +-------------+     |  |  +----------------------------------+|   |
|                     |  |                                      |   |
| Settings            |  +--------------------------------------+   |
| +-------------+     |                                              |
| | SEO         |     |                                              |
| | Navigation  |     |                                              |
| | Advanced    |     |                                              |
| +-------------+     |                                              |
+------------------------------------------------------------------+
```

**Components**:
- `PageEditor` - Main editor container
- `SectionSidebar` - Section type picker
- `EditorCanvas` - Visual editing area
- `SectionBlock` - Individual section on canvas
- `SectionEditor` - Modal/drawer for editing section
- `ResponsiveToggle` - Device size switcher
- `EditorToolbar` - Save, preview, publish actions

**UX Behaviors**:
- Drag sections from sidebar to canvas
- Click section to edit content
- Drag to reorder sections
- Delete with confirmation
- Undo/redo support
- Auto-save every 30 seconds
- Preview in new tab

**Acceptance Criteria**:
- [ ] Section library with all types
- [ ] Drag-and-drop to add sections
- [ ] Inline editing for text
- [ ] Section settings in sidebar/modal
- [ ] Responsive preview modes
- [ ] Save draft vs publish
- [ ] Unsaved changes warning

---

### FE-063: Section Editor Modal

**Goal**: Create section-specific editing interface.

**Hero Section Editor Wireframe**:
```
+--------------------------------------------------+
| Edit Hero Section                            [X] |
+--------------------------------------------------+
|                                                  |
| Content                                          |
|                                                  |
| Headline *                                       |
| +----------------------------------------------+ |
| | The startup accountant who speaks founder   | |
| +----------------------------------------------+ |
|                                                  |
| Subheadline                                      |
| +----------------------------------------------+ |
| | Expert accounting for startups and e-comm...| |
| +----------------------------------------------+ |
|                                                  |
| Primary CTA                                      |
| +------------------+ +------------------------+  |
| | Button Text      | | Link                   |  |
| | Book a Call      | | /contact               |  |
| +------------------+ +------------------------+  |
|                                                  |
| Secondary CTA (optional)                         |
| +------------------+ +------------------------+  |
| | Button Text      | | Link                   |  |
| | Learn More       | | /services              |  |
| +------------------+ +------------------------+  |
|                                                  |
| Background                                       |
| +----------------------------------------------+ |
| | [Current Image]              [Change] [Remove]||
| +----------------------------------------------+ |
|                                                  |
| Settings                                         |
|                                                  |
| Layout:  ( ) Left  (x) Center  ( ) Right        |
| Height:  [ ) Auto  [x) Full Screen              |
| Overlay: [x]       Opacity: [=====----] 60%     |
|                                                  |
| [Cancel]                              [Apply]   |
|                                                  |
+--------------------------------------------------+
```

**Testimonials Section Editor**:
```
+--------------------------------------------------+
| Edit Testimonials Section                    [X] |
+--------------------------------------------------+
|                                                  |
| Section Headline                                 |
| +----------------------------------------------+ |
| | What Our Clients Say                         | |
| +----------------------------------------------+ |
|                                                  |
| Testimonials                                     |
| +----------------------------------------------+ |
| | [Avatar] "Great service!" - John D.  [Edit] | |
| | CEO, StartupABC                       [Del] | |
| +----------------------------------------------+ |
| | [Avatar] "Highly recommend!" - Jane S[Edit] | |
| | Founder, EcomBrand                    [Del] | |
| +----------------------------------------------+ |
| | [+ Add Testimonial]                          | |
| +----------------------------------------------+ |
|                                                  |
| Layout: [Grid v]  Columns: [3 v]                |
| [x] Show Rating Stars                           |
| [x] Show Photos                                 |
|                                                  |
| [Cancel]                              [Apply]   |
|                                                  |
+--------------------------------------------------+
```

**Acceptance Criteria**:
- [ ] Editor adapts to section type
- [ ] All content fields editable
- [ ] Image picker for media fields
- [ ] Settings update preview live
- [ ] Validation on required fields
- [ ] Apply saves changes

---

### FE-064: Theme Customization Studio

**Goal**: Create comprehensive theme customization interface.

**Wireframe**:
```
+------------------------------------------------------------------+
| Customize Theme                                     [Save] [Reset]|
+------------------------------------------------------------------+
| [Colors] [Typography] [Layout] [Components] [Custom CSS]          |
+------------------------------------------------------------------+
|                     |                                              |
| Colors              |  Live Preview                               |
| +-------------+     |  +--------------------------------------+   |
| | Primary     |     |  |                                      |   |
| | [#0ea5e9]   |     |  |  [Preview of website with           |   |
| +-------------+     |  |   current theme settings]            |   |
| | Secondary   |     |  |                                      |   |
| | [#64748b]   |     |  |                                      |   |
| +-------------+     |  |                                      |   |
| | Accent      |     |  |                                      |   |
| | [#f59e0b]   |     |  |                                      |   |
| +-------------+     |  |                                      |   |
| | Background  |     |  |                                      |   |
| | [#ffffff]   |     |  |                                      |   |
| +-------------+     |  |                                      |   |
| | Text        |     |  |                                      |   |
| | [#1e293b]   |     |  |                                      |   |
| +-------------+     |  |                                      |   |
|                     |  +--------------------------------------+   |
| [Reset to Default]  |                                              |
|                     |                                              |
+------------------------------------------------------------------+
```

**Typography Tab**:
```
| Typography          |
| +----------------+  |
| | Heading Font   |  |
| | [Plus Jakarta v]  |
| +----------------+  |
| | Body Font      |  |
| | [Inter       v]|  |
| +----------------+  |
| | Base Size      |  |
| | [16] px        |  |
| +----------------+  |
| | Scale Ratio    |  |
| | [1.25]         |  |
| +----------------+  |
```

**Custom CSS Tab**:
```
| Custom CSS          |
| +----------------+  |
| | /* Add custom  |  |
| |    styles */   |  |
| |                |  |
| | .hero-section {|  |
| |   padding-top: |  |
| |   100px;       |  |
| | }              |  |
| |                |  |
| +----------------+  |
```

**Components**:
- `ThemeStudio` - Main customization container
- `ColorPicker` - Color selection with presets
- `FontSelector` - Font family dropdown with preview
- `CSSEditor` - Code editor for custom CSS
- `ThemePreview` - Live preview iframe

**Acceptance Criteria**:
- [ ] Color pickers with hex/rgb input
- [ ] Font dropdown with preview text
- [ ] Layout options (max-width, spacing)
- [ ] Component style options
- [ ] Custom CSS with syntax highlighting
- [ ] Live preview updates immediately
- [ ] Reset to theme defaults

---

### FE-065: Media Library

**Goal**: Create media management interface with upload.

**Wireframe**:
```
+------------------------------------------------------------------+
| Media Library                              [Upload] [+ New Folder]|
+------------------------------------------------------------------+
| [All] [Images] [Videos] [Documents]     [Search...]              |
+------------------------------------------------------------------+
|                                                                    |
| +--------+ +--------+ +--------+ +--------+ +--------+ +--------+ |
| |[Image] | |[Image] | |[Image] | |[Image] | |[Image] | |[Image] | |
| |        | |        | |        | |        | |        | |        | |
| | hero.jp| | team.jp| | logo.pn| | offic..| | graph..| | produ..| |
| | 245 KB | | 180 KB | | 24 KB  | | 320 KB | | 95 KB  | | 210 KB | |
| +--------+ +--------+ +--------+ +--------+ +--------+ +--------+ |
|                                                                    |
| +--------+ +--------+ +--------+ +--------+                       |
| |[Image] | |[Video] | |[Image] | |[Image] |                       |
| |        | |[>Play] | |        | |        |                       |
| | icons..| | demo.m.| | banner.| | bg-pat.|                       |
| | 45 KB  | | 12 MB  | | 150 KB | | 30 KB  |                       |
| +--------+ +--------+ +--------+ +--------+                       |
|                                                                    |
| Showing 10 of 45 items                              [Load More]   |
|                                                                    |
+------------------------------------------------------------------+
```

**Upload Modal**:
```
+--------------------------------------------------+
| Upload Media                                 [X] |
+--------------------------------------------------+
|                                                  |
| +----------------------------------------------+ |
| |                                              | |
| |     [Cloud Icon]                             | |
| |                                              | |
| |     Drag and drop files here                | |
| |     or click to browse                       | |
| |                                              | |
| |     Max file size: 10MB for images          | |
| |                    100MB for videos          | |
| |                                              | |
| +----------------------------------------------+ |
|                                                  |
| Uploading...                                     |
| +----------------------------------------------+ |
| | hero-new.jpg    [=========---] 75%    [X]   | |
| | team-photo.jpg  [=============] Done  [OK]  | |
| +----------------------------------------------+ |
|                                                  |
+--------------------------------------------------+
```

**Media Details Panel**:
```
+------------------------------------------+
| Image Details                            |
+------------------------------------------+
|                                          |
| [Large Preview Image]                    |
|                                          |
| Filename: team-photo.jpg                 |
| Size: 245 KB                             |
| Dimensions: 1920 x 1080                  |
| Uploaded: Dec 20, 2024                   |
|                                          |
| Alt Text *                               |
| +--------------------------------------+ |
| | Team meeting in the Austin office   | |
| +--------------------------------------+ |
|                                          |
| Tags                                     |
| +--------------------------------------+ |
| | team, office, meeting [+]           | |
| +--------------------------------------+ |
|                                          |
| URL (click to copy)                      |
| https://cdn.growlyt.com/acme/team...    |
|                                          |
| Used in: 3 pages                         |
|                                          |
| [Delete]              [Update] [Insert] |
|                                          |
+------------------------------------------+
```

**Acceptance Criteria**:
- [ ] Grid/list view toggle
- [ ] Filter by type (images, videos, docs)
- [ ] Search by filename
- [ ] Drag-and-drop upload
- [ ] Bulk upload with progress
- [ ] Image preview with details
- [ ] Alt text editing
- [ ] Copy CDN URL
- [ ] Delete with usage warning

---

### FE-066: Website Preview Mode

**Goal**: Create website preview in multiple device sizes.

**Wireframe**:
```
+------------------------------------------------------------------+
| Preview: Acme Corp Website          [Desktop] [Tablet] [Mobile]   |
+------------------------------------------------------------------+
| URL: acme.growlyt.site/services                    [Copy] [Open]  |
+------------------------------------------------------------------+
|                                                                    |
|  +--------------------------------------------------------------+ |
|  | +----------------------------------------------------------+ | |
|  | |                                                          | | |
|  | |           [Website Preview iFrame]                       | | |
|  | |                                                          | | |
|  | |                                                          | | |
|  | |                                                          | | |
|  | |                                                          | | |
|  | |                                                          | | |
|  | +----------------------------------------------------------+ | |
|  +--------------------------------------------------------------+ |
|                                                                    |
|  Page: [Home v]                                    [< Prev] [Next>]|
|                                                                    |
+------------------------------------------------------------------+
```

**Components**:
- `PreviewContainer` - Preview wrapper with toolbar
- `DeviceSwitcher` - Desktop/Tablet/Mobile buttons
- `PreviewFrame` - Responsive iframe
- `PageNavigator` - Dropdown to switch pages
- `PreviewToolbar` - URL, copy, open actions

**Device Sizes**:
- Desktop: 1440px width
- Tablet: 768px width
- Mobile: 375px width

**Acceptance Criteria**:
- [ ] Preview loads published or draft content
- [ ] Device size changes resize iframe
- [ ] Navigate between pages
- [ ] Copy preview URL
- [ ] Open in new tab
- [ ] Loading indicator
- [ ] Error handling for failed loads

---

### FE-067: Domain Management

**Goal**: Create domain configuration interface.

**Wireframe**:
```
+------------------------------------------------------------------+
| Domain Settings                                                    |
+------------------------------------------------------------------+
|                                                                    |
| Primary Domain                                                     |
| +----------------------------------------------------------------+|
| | www.acme.com                              [Primary] [Active]   ||
| | SSL: Active (expires Dec 2025)                                 ||
| |                                                                ||
| | DNS Status: Verified                                           ||
| +----------------------------------------------------------------+|
|                                                                    |
| Additional Domains                                                 |
| +----------------------------------------------------------------+|
| | acme.growlyt.site (Growlyt subdomain)         [Active]         ||
| |                                                                ||
| +----------------------------------------------------------------+|
|                                                                    |
| [+ Add Custom Domain]                                             |
|                                                                    |
+------------------------------------------------------------------+
```

**Add Domain Modal**:
```
+--------------------------------------------------+
| Add Custom Domain                            [X] |
+--------------------------------------------------+
|                                                  |
| Enter your domain                                |
| +----------------------------------------------+ |
| | www.acme.com                                 | |
| +----------------------------------------------+ |
|                                                  |
| [x] Set as primary domain                       |
|                                                  |
| [Continue]                                       |
|                                                  |
+--------------------------------------------------+
```

**DNS Configuration Step**:
```
+--------------------------------------------------+
| Configure DNS                                [X] |
+--------------------------------------------------+
|                                                  |
| Add these DNS records at your domain registrar: |
|                                                  |
| +----------------------------------------------+ |
| | Type: CNAME                                  | |
| | Name: www                                    | |
| | Value: custom.growlyt.site                   | |
| |                                    [Copy]    | |
| +----------------------------------------------+ |
|                                                  |
| DNS changes can take up to 48 hours to          |
| propagate, but usually happen within minutes.   |
|                                                  |
| [Verify DNS]                                     |
|                                                  |
| Status: Waiting for DNS...                      |
|                                                  |
+--------------------------------------------------+
```

**Acceptance Criteria**:
- [ ] List all configured domains
- [ ] Add custom domain workflow
- [ ] DNS record instructions
- [ ] DNS verification with retry
- [ ] SSL provisioning status
- [ ] Set primary domain
- [ ] Remove domain with confirmation

---

### FE-068: Publishing Controls

**Goal**: Create publishing workflow interface.

**Wireframe**:
```
+------------------------------------------------------------------+
| Publishing                                                         |
+------------------------------------------------------------------+
|                                                                    |
| Current Status                                                     |
| +----------------------------------------------------------------+|
| | [Green Circle] Published                                       ||
| | Last published: Dec 20, 2024 at 10:00 AM                      ||
| | By: John Doe                                                   ||
| +----------------------------------------------------------------+|
|                                                                    |
| Unpublished Changes                                                |
| +----------------------------------------------------------------+|
| | [Warning] You have 3 unpublished changes:                      ||
| |                                                                ||
| | - Homepage: Updated hero headline                              ||
| | - Services: Added new service                                  ||
| | - About: Updated team section                                  ||
| |                                                                ||
| |                              [Preview Changes] [Publish Now]   ||
| +----------------------------------------------------------------+|
|                                                                    |
| Publishing History                                                 |
| +----------------------------------------------------------------+|
| | Dec 20, 10:00 | Full publish | 8 pages | John Doe   [Details] ||
| | Dec 19, 15:00 | Page only    | 1 page  | Jane Smith [Details] ||
| | Dec 18, 09:00 | Full publish | 8 pages | John Doe   [Details] ||
| +----------------------------------------------------------------+|
|                                                                    |
+------------------------------------------------------------------+
```

**Publish Confirmation Modal**:
```
+--------------------------------------------------+
| Publish Changes                              [X] |
+--------------------------------------------------+
|                                                  |
| You're about to publish 3 changes:              |
|                                                  |
| +----------------------------------------------+ |
| | [Check] Homepage - Hero headline updated     | |
| | [Check] Services - New service added         | |
| | [Check] About - Team section updated         | |
| +----------------------------------------------+ |
|                                                  |
| [x] Clear CDN cache after publish               |
|                                                  |
| [Cancel]                            [Publish]   |
|                                                  |
+--------------------------------------------------+
```

**Acceptance Criteria**:
- [ ] Show current publish status
- [ ] List unpublished changes
- [ ] Preview before publish
- [ ] Confirm publish dialog
- [ ] Progress during publish
- [ ] Success/error notification
- [ ] Publishing history with details

---

### INT-030: Website Generation Flow

**Goal**: Wire up website generation between frontend and backend.

**Integration Points**:
- Start generation from dashboard/onboarding
- Poll for generation status
- Display progress and steps
- Handle completion/failure
- Redirect to editor when ready

**Polling Implementation**:
```typescript
const useWebsiteGeneration = (taskId: string) => {
  return useQuery({
    queryKey: ['generation', taskId],
    queryFn: () => apiClient.get(`/websites/generate/${taskId}`),
    refetchInterval: (data) => {
      if (data?.status === 'COMPLETED' || data?.status === 'FAILED') {
        return false;
      }
      return 2000; // Poll every 2 seconds
    },
  });
};
```

**Acceptance Criteria**:
- [ ] Generation starts with loading UI
- [ ] Progress updates every 2 seconds
- [ ] Current step displayed
- [ ] Completion triggers redirect
- [ ] Failure shows error with retry

---

### INT-031: Page Editor Integration

**Goal**: Wire up page editor with content saving.

**Integration Points**:
- Load page content on editor mount
- Auto-save every 30 seconds
- Manual save on button click
- Publish with confirmation
- Handle concurrent edit conflicts

**Auto-Save Implementation**:
```typescript
const useAutoSave = (pageId: string, content: PageContent) => {
  const mutation = useMutation({
    mutationFn: (data) => apiClient.put(`/pages/${pageId}`, data),
  });

  useEffect(() => {
    const timer = setInterval(() => {
      if (hasUnsavedChanges) {
        mutation.mutate(content);
      }
    }, 30000);

    return () => clearInterval(timer);
  }, [content, hasUnsavedChanges]);

  return mutation;
};
```

**Acceptance Criteria**:
- [ ] Content loads in editor
- [ ] Auto-save shows indicator
- [ ] Manual save works
- [ ] Publish updates status
- [ ] Conflict detection alerts user

---

### QA-030: Website Engine Test Suite

**Goal**: Create comprehensive test coverage for website module.

**Test Types**:
- [ ] Unit Tests (FE - Vitest)
- [ ] Unit Tests (BE - JUnit 5)
- [ ] Integration Tests (Testcontainers)
- [ ] E2E Tests (Playwright)

**Test Cases**:
| ID | Type | Scenario | Expected Result | Priority |
|----|------|----------|-----------------|----------|
| TC-030 | E2E | Generate company website | Website created with pages | P0 |
| TC-031 | E2E | Generate blog website | Blog created with structure | P0 |
| TC-032 | E2E | Edit page content | Changes saved correctly | P0 |
| TC-033 | E2E | Add/remove sections | Section operations work | P0 |
| TC-034 | E2E | Publish website | Site deployed to CDN | P0 |
| TC-035 | E2E | Add custom domain | Domain configured with SSL | P1 |
| TC-036 | E2E | Upload media | File stored and accessible | P0 |
| TC-037 | Integration | Theme application | Styles applied correctly | P1 |
| TC-038 | E2E | Preview mode | Preview renders correctly | P1 |
| TC-039 | Unit | Section validation | Invalid content rejected | P1 |
| TC-040 | E2E | Page reordering | Navigation updates | P1 |
| TC-041 | E2E | Unpublish website | Site no longer accessible | P1 |

**Test Data Setup**:
- Sample business profiles
- Test themes
- Mock CDN responses
- Sample media files

**Acceptance Criteria**:
- [ ] 80% code coverage for website module
- [ ] All P0 tests passing
- [ ] All P1 tests passing
- [ ] Generation tests use mocked AI

---

## API Reference Summary

### MOD-04 APIs

| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| /api/v1/websites | GET | Required | List websites |
| /api/v1/websites | POST | Required | Create website |
| /api/v1/websites/{id} | GET | Required | Get website |
| /api/v1/websites/{id} | PUT | Required | Update website |
| /api/v1/websites/{id} | DELETE | Required | Delete website |
| /api/v1/websites/{id}/pages | GET | Required | List pages |
| /api/v1/websites/{id}/pages | POST | Required | Create page |
| /api/v1/websites/{id}/pages/{pageId} | GET | Required | Get page |
| /api/v1/websites/{id}/pages/{pageId} | PUT | Required | Update page |
| /api/v1/websites/{id}/pages/{pageId} | DELETE | Required | Delete page |
| /api/v1/websites/{id}/pages/{pageId}/duplicate | POST | Required | Duplicate page |
| /api/v1/websites/{id}/pages/reorder | PUT | Required | Reorder pages |
| /api/v1/websites/{id}/publish | POST | Required | Publish website |
| /api/v1/websites/{id}/unpublish | POST | Required | Unpublish website |
| /api/v1/websites/{id}/preview | GET | Required | Get preview URL |
| /api/v1/websites/{id}/publish-history | GET | Required | Publish history |
| /api/v1/websites/{id}/domains | GET | Required | List domains |
| /api/v1/websites/{id}/domains | POST | Required | Add domain |
| /api/v1/websites/{id}/domains/{domainId} | DELETE | Required | Remove domain |
| /api/v1/websites/{id}/domains/{domainId}/verify | POST | Required | Verify DNS |
| /api/v1/websites/{id}/domains/{domainId}/ssl | POST | Required | Provision SSL |
| /api/v1/themes | GET | Required | List themes |
| /api/v1/themes/{id} | GET | Required | Get theme |
| /api/v1/websites/{id}/theme | PUT | Required | Apply theme |
| /api/v1/websites/{id}/theme/settings | GET | Required | Get settings |
| /api/v1/websites/{id}/theme/settings | PUT | Required | Update settings |
| /api/v1/media | GET | Required | List media |
| /api/v1/media | POST | Required | Upload media |
| /api/v1/media/{id} | GET | Required | Get media |
| /api/v1/media/{id} | PUT | Required | Update media |
| /api/v1/media/{id} | DELETE | Required | Delete media |

---

## Database Schema Summary

### MOD-04 Tables
- `websites` - Website configurations
- `website_pages` - Individual pages
- `page_sections` - Page content blocks
- `website_themes` - Available themes
- `media_assets` - Uploaded media files
- `publish_history` - Publishing records
- `domain_configs` - Custom domain settings
- `page_versions` - Page version history

---

## Checklist

- [ ] BE-060: Website Database Schema
- [ ] BE-061: Website CRUD API
- [ ] BE-062: AI Website Generation Service
- [ ] BE-063: Website Page API
- [ ] BE-064: Page Section Types & Components
- [ ] BE-065: Website Publishing API
- [ ] BE-066: Domain Configuration API
- [ ] BE-067: Theme & Customization API
- [ ] BE-068: Media Asset API
- [ ] FE-060: Website Dashboard
- [ ] FE-061: Page List & Navigation
- [ ] FE-062: Visual Page Editor
- [ ] FE-063: Section Editor Modal
- [ ] FE-064: Theme Customization Studio
- [ ] FE-065: Media Library
- [ ] FE-066: Website Preview Mode
- [ ] FE-067: Domain Management
- [ ] FE-068: Publishing Controls
- [ ] INT-030: Website Generation Flow
- [ ] INT-031: Page Editor Integration
- [ ] QA-030: Website Engine Test Suite
