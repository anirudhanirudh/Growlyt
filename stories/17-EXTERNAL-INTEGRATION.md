# 17 - External Website Integration Engine

This document contains exhaustive implementation stories for MOD-17 (External Website Integration Engine). This module enables Growlyt to work with existing external websites (WordPress, Wix, Shopify, custom-built websites) and provide full digital marketing capabilities to businesses that already have websites.

---

## CRITICAL IMPLEMENTATION RULES - READ BEFORE DEVELOPMENT

**STOP! Every developer MUST read and understand these rules before writing ANY code for MOD-17.**

### RULE 1: NO SEPARATE PAGES FOR EXTERNAL SITES

| DO NOT | INSTEAD DO |
|--------|------------|
| Create `/external-sites/*` routes | Extend existing pages with site selector |
| Create `/external-seo/*` routes | Add site selector to `/seo` page |
| Create separate dashboards for external vs Growlyt | Use unified `/sites` dashboard |
| Create `/external-leads/*` routes | Add "Source Site" filter to `/leads` page |
| Create `/external-analytics/*` routes | Add site breakdown to `/analytics` page |

### RULE 2: ONE COMPONENT FOR BOTH SITE TYPES

| DO NOT | INSTEAD DO |
|--------|------------|
| Create `ExternalSiteCard` separate from `SiteCard` | Create ONE `UnifiedSiteCard` that handles both via `hostingType` prop |
| Create `ExternalSeoAuditView` separate from `SeoAuditView` | Create ONE `SeoAuditView` that works for both types |
| Create `ExternalLeadsTable` separate from `LeadsTable` | Use ONE `LeadsTable` with "Source Site" column |
| Create `ExternalContentCalendar` separate from `ContentCalendar` | Use ONE `ContentCalendar` with site filter |

### RULE 3: UNIFIED DATA FETCHING

| DO NOT | INSTEAD DO |
|--------|------------|
| Call separate APIs for external vs Growlyt data | Use `UnifiedSiteService` which returns BOTH types |
| Create `/api/v1/external-sites/seo/audits` | Use `/api/v1/organizations/{orgId}/seo/audits?siteId=X` |
| Fetch leads separately by source type | Filter client-side or via query param `hostingType=ALL|GROWLYT|EXTERNAL` |

### RULE 4: SAME DATABASE PATTERNS AND ALGORITHMS

| Requirement | Implementation |
|-------------|----------------|
| External site SEO scoring | Uses SAME scoring algorithms as Growlyt sites |
| External SEO issue types | Uses SAME issue types and severities |
| External lead scoring | Uses SAME scoring rules as Growlyt leads |
| External site competitors | Uses SAME analysis algorithms |
| External site reporting | Uses SAME metrics and aggregation |

**VIOLATION OF THESE RULES WILL RESULT IN PR REJECTION.**

---

## Quick Reference Card

**Print this and keep it visible while developing MOD-17:**

```
+------------------------------------------------------------------+
|                  MOD-17 UNIFIED DESIGN QUICK REFERENCE            |
+------------------------------------------------------------------+
|                                                                    |
|  ROUTE RULES:                                                      |
|  USE: /sites (unified)     DO NOT USE: /external-sites            |
|  USE: /seo?siteId=X        DO NOT USE: /external-seo              |
|  USE: /leads?siteId=X      DO NOT USE: /external-leads            |
|                                                                    |
|  COMPONENT RULES:                                                  |
|  USE: <UnifiedSiteCard>    DO NOT USE: <ExternalSiteCard>         |
|  USE: <SeoAuditCard>       DO NOT USE: <ExternalSeoAuditCard>     |
|  USE: <SiteSelector>       DO NOT USE: separate dropdowns         |
|                                                                    |
|  API RULES:                                                        |
|  USE: /sites?hostingType=ALL    (returns both types)              |
|  USE: /seo/audits?siteId=X      (works for both types)            |
|  USE: /leads?sourceSiteId=X     (works for both types)            |
|                                                                    |
|  BEFORE EVERY PR, CHECK:                                           |
|  [ ] No /external-* routes created                                |
|  [ ] No separate External* components created                      |
|  [ ] Site selector added to modified pages                         |
|  [ ] Same component handles both site types                        |
|                                                                    |
+------------------------------------------------------------------+
```

---

## Unified Component Mapping

This table shows exactly which components handle both site types. **There are NO separate components for external sites.**

| Feature | Component Name | Handles Both Types | Props |
|---------|---------------|-------------------|-------|
| Site Card | `<UnifiedSiteCard>` | YES | `site: UnifiedSite` |
| Site List | `<UnifiedSitesList>` | YES | `sites: UnifiedSite[]`, `filter: HostingType` |
| SEO Dashboard | `<SeoDashboard>` | YES | `siteId?: UUID` (optional = all sites) |
| SEO Audit Card | `<SeoAuditCard>` | YES | `audit: SeoAudit` (works with both audit types) |
| SEO Issues List | `<SeoIssuesList>` | YES | `issues: SeoIssue[]` |
| Lead Table | `<LeadsTable>` | YES | `leads: Lead[]` (includes source site info) |
| Lead Card | `<LeadCard>` | YES | `lead: Lead` |
| Content Calendar | `<ContentCalendar>` | YES | `siteId?: UUID` (optional = all sites) |
| Competitor Card | `<CompetitorCard>` | YES | `competitor: Competitor` |
| Analytics Dashboard | `<AnalyticsDashboard>` | YES | `siteId?: UUID` |
| Report Generator | `<ReportGenerator>` | YES | `siteId?: UUID` |
| Site Selector | `<SiteSelector>` | YES | `onSelect: (siteId) => void` |

---

## Route Structure (FINAL)

### EXISTING ROUTES (to be MODIFIED with site selector)

These routes ALREADY EXIST. Add the site selector component to filter by site:

| Route | Modification Required |
|-------|----------------------|
| `/seo` | Add site selector, show audits for selected/all sites |
| `/leads` | Add "Source Site" column and filter |
| `/content` | Add site selector for content targeting |
| `/content/calendar` | Add site selector for calendar filtering |
| `/analytics` | Add site breakdown view |
| `/competitors` | Add per-site competitor view |
| `/distribution` | Already multi-platform, add site context |
| `/reports` | Add site filter for report generation |

### NEW UNIFIED ROUTES

These are the ONLY new routes to create:

| Route | Purpose |
|-------|---------|
| `/sites` | REPLACES both `/websites` AND would-be `/external-sites` |
| `/sites/[siteId]` | Unified site detail (works for both types) |
| `/sites/[siteId]/seo` | Site-specific SEO (unified component) |
| `/sites/[siteId]/content` | Site-specific content |
| `/sites/[siteId]/settings` | Site settings (type-specific options) |

### FORBIDDEN ROUTES (NEVER CREATE THESE)

**If you create any of these routes, your PR will be rejected:**

```
/external-sites
/external-sites/*
/external-seo/*
/external-leads/*
/external-analytics/*
/external-content/*
/external-competitors/*
/external-reports/*
```

---

## API Endpoint Unification

### Unified Endpoints (NEW)

| Endpoint | Returns | Filter |
|----------|---------|--------|
| `GET /api/v1/organizations/{orgId}/sites` | All sites (Growlyt + External) | `?hostingType=ALL\|GROWLYT\|EXTERNAL` |
| `GET /api/v1/organizations/{orgId}/sites/{siteId}` | Single site (either type) | Auto-detects type |
| `GET /api/v1/organizations/{orgId}/sites/selector` | Site selector dropdown data | - |
| `GET /api/v1/organizations/{orgId}/seo/audits` | All SEO audits | `?siteId=X` or all |
| `GET /api/v1/organizations/{orgId}/leads` | All leads | `?sourceSiteId=X` or all |

### How Existing Endpoints Change

| Endpoint | Current Behavior | New Behavior |
|----------|-----------------|--------------|
| `/api/v1/organizations/{orgId}/websites` | Returns Growlyt only | STILL WORKS (backwards compatible) |
| `/api/v1/organizations/{orgId}/external/sites` | Returns External only | STILL WORKS (for specific queries) |
| `/api/v1/organizations/{orgId}/sites` | **NEW** | Returns BOTH types unified |

**Frontend should prefer `/sites` endpoint for unified views.**

---

## Unified Architecture Diagram

```
+-------------------------------------------------------------------------+
|                        UNIFIED ARCHITECTURE                              |
+-------------------------------------------------------------------------+
|                                                                          |
|   +-------------+     +-------------+     +-------------+     +--------+ |
|   |   Growlyt   |     |  WordPress  |     |   Shopify   |     |  Wix   | |
|   |   Website   |     |    Site     |     |    Store    |     |  Site  | |
|   +------+------+     +------+------+     +------+------+     +---+----+ |
|          |                   |                   |                |      |
|          +-------------------+-------------------+----------------+      |
|                              |                                           |
|                              v                                           |
|               +------------------------------+                           |
|               |    UnifiedSiteService        |                           |
|               |   (Abstracts both types)     |                           |
|               +------------------------------+                           |
|                              |                                           |
|          +-------------------+-------------------+                       |
|          |                   |                   |                       |
|          v                   v                   v                       |
|   +------------+      +------------+      +------------+                 |
|   |   /sites   |      |    /seo    |      |   /leads   |                 |
|   | Dashboard  |      | Dashboard  |      | Dashboard  |                 |
|   | (UNIFIED)  |      | (UNIFIED)  |      | (UNIFIED)  |                 |
|   +------------+      +------------+      +------------+                 |
|                                                                          |
|   ALL DASHBOARDS SHOW ALL SITES WITH FILTER TABS                        |
|   [All Sites] [Growlyt Hosted] [External]                               |
|                                                                          |
+-------------------------------------------------------------------------+
```

### Data Flow

```
User selects site in SiteSelector
            |
            v
    +------------------+
    | URL updates with |
    | ?siteId=XXX      |
    +------------------+
            |
            v
    +------------------+
    | API call with    |
    | siteId param     |
    +------------------+
            |
            v
    +------------------+
    | Backend detects  |
    | site type auto   |
    +------------------+
            |
            v
    +------------------+
    | Returns unified  |
    | response format  |
    +------------------+
            |
            v
    +------------------+
    | Same component   |
    | renders both     |
    +------------------+
```

---

## Developer Checklist Before Submitting PR

**Every PR for MOD-17 must pass this checklist:**

### Architecture Compliance
- [ ] NO new `/external-*` routes created
- [ ] NO separate components created for external sites (e.g., no `ExternalSiteCard`)
- [ ] Same component handles both Growlyt and External sites
- [ ] API calls use unified `/sites` endpoint where applicable

### UI/UX Compliance
- [ ] Site selector added to modified pages (SEO, Leads, Content, etc.)
- [ ] Filter tabs work: All | Growlyt | External
- [ ] External sites appear in existing dashboards (not new pages)
- [ ] Same fields/columns shown for both site types
- [ ] Hosting type badge visible on site cards (`[G]` or `[WP]`/`[Shopify]`/etc.)
- [ ] Navigation uses `/sites` not `/websites`

### Data Compliance
- [ ] Same scoring algorithms used for external sites as Growlyt sites
- [ ] Same issue types and severities for external SEO audits
- [ ] Same lead scoring rules applied to external leads
- [ ] External site data visible in unified views when "All Sites" selected

### Code Quality
- [ ] TypeScript interfaces use `UnifiedSite` type
- [ ] Props include `hostingType` where needed for conditional rendering
- [ ] No hardcoded paths to `/external-sites/*`
- [ ] Tests cover both Growlyt and External site scenarios

---

## Implementation Alignment

**This module follows existing Growlyt codebase patterns exactly:**

### Database Patterns (per V9__convert_enums_to_varchar.sql)
- Uses **VARCHAR** instead of PostgreSQL ENUMs for all type columns
- UUID primary keys with `gen_random_uuid()`
- `organization_id` with CASCADE delete
- JSONB for flexible fields with `DEFAULT '{}'`
- Indexes prefixed with `idx_<table>_<field>`
- Update triggers using `update_updated_at_column()`

### API Patterns (per SocialPostController.java, IntegrationController.java)
- Organization-scoped paths: `/api/v1/organizations/{organizationId}/...`
- `@PreAuthorize("@authz.hasOrgAccess(#organizationId, 'PERMISSION_NAME')")`
- Swagger annotations with `@Operation` and `@Tag`
- `ResponseEntity<>` return types
- Standard pagination with `page`, `size`, `sortBy`, `sortDir` params

### Service Patterns (per SocialPostService.java, IntegrationService.java)
- `@Slf4j`, `@Service`, `@RequiredArgsConstructor`
- `@Transactional` for writes, `@Transactional(readOnly = true)` for reads
- `@Scheduled(fixedRate = ...)` for background tasks
- Exception types: `ResourceNotFoundException`, `BusinessException`, `ValidationException`
- `AuditService` for audit logging

### Entity Patterns (per SocialAccount.java, Website.java)
- `@Entity`, `@Table`, `@Getter`, `@Setter`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`
- `@GeneratedValue(strategy = GenerationType.UUID)`
- `@JdbcTypeCode(SqlTypes.JSON)` for JSONB fields
- `@Builder.Default` for default values
- `@PreUpdate` for timestamp management

### Permission Integration
- Reuses existing permissions where applicable (SEO_READ, SEO_WRITE, DISTRIBUTION_READ, etc.)
- Adds new EXTERNAL_READ, EXTERNAL_WRITE permissions for site management

### Existing Module Integration

MOD-17 integrates with these existing modules for 100% FEATURE PARITY:

| Module | Integration Point | Details |
|--------|------------------|---------|
| MOD-05 Content | `ArticleService` | Source articles for external publishing |
| MOD-05 Content | `ContentGenerationService` | Generate content for external sites |
| MOD-05 Content | `ContentCalendarService` | Schedule content for external sites |
| MOD-05 Content | `ContentBriefService` | Create briefs targeting external site keywords |
| MOD-05 Content | `ContentRefreshService` | Identify and refresh old external content |
| MOD-05 Content | `KeywordService` | Keyword research for external sites |
| MOD-05 Content | `KeywordClusterService` | Organize keywords for external sites |
| MOD-06 SEO | `SeoAuditService` patterns | External SEO audit follows same scoring |
| MOD-06 SEO | `SeoIssue` severity/status | Reuse existing issue classifications |
| MOD-06 SEO | `SeoHealthService` | Track SEO health history for external sites |
| MOD-06 SEO | `IndexStatusService` | Check/request indexing for external pages |
| MOD-06 SEO | `CoreWebVitalsService` | Measure and track CWV for external sites |
| MOD-06 SEO | `GscIntegrationService` | Connect GSC for external site analytics |
| MOD-06 SEO | `Ga4IntegrationService` | Connect GA4 for external site traffic |
| MOD-07 Lead | `LeadService` | Sync external leads to main lead system |
| MOD-07 Lead | `CaptureFormService` patterns | External embed forms follow same patterns |
| MOD-07 Lead | `LeadScoringService` | Score external leads with same rules |
| MOD-07 Lead | `NurtureService` | Enroll external leads in nurture sequences |
| MOD-07 Lead | `EmailTemplateService` | Email templates for external lead nurturing |
| MOD-08 Competitor | `CompetitorService` | Track competitors for external site's niche |
| MOD-08 Competitor | `ContentGapService` | Identify content gaps for external sites |
| MOD-08 Competitor | `StrategyRecommendationService` | Generate strategies for external sites |
| MOD-10 CRO | `CroRecommendationService` | CRO recommendations for external sites |
| MOD-10 CRO | `FormAnalyticsService` | Analytics for external embed forms |
| MOD-11 Distribution | `SocialAccountService` | Extended platforms added alongside existing |
| MOD-11 Distribution | `SocialPostService` patterns | Cross-platform posting follows same patterns |
| MOD-11 Distribution | `SocialAnalyticsService` | Analytics for external site social posts |
| MOD-11 Distribution | `NewsletterService` | Newsletters with external site content |
| MOD-11 Distribution | `SyndicationService` | Syndicate external site content |
| MOD-11 Distribution | `ContentRepurposingService` | Repurpose external content |
| MOD-12 Local SEO | `GbpProfileService` | GBP for businesses with external sites |
| MOD-12 Local SEO | `ReviewService` | Review management for external businesses |
| MOD-12 Local SEO | `CitationService` | Citation management for external sites |
| MOD-13 Reporting | `AnalyticsAggregationService` | Aggregate analytics for external sites |
| MOD-13 Reporting | `GoalTrackingService` | Track goals for external sites |
| MOD-13 Reporting | `ReportGenerationService` | Generate reports for external sites |
| MOD-13 Reporting | `RevenueAttributionService` | Attribute revenue for external sites |
| MOD-14 Integration | `IntegrationService` patterns | OAuth flows follow same encryption/storage |

### Reused Services and Utilities
- `EncryptionService` - For CMS credentials encryption
- `AuditService` - For action logging
- `WebhookService` - For external notifications
- `SchedulerService` - For scheduled publishing
- `ValidationException`, `BusinessException`, `ResourceNotFoundException` - Error handling

### Feature Parity Guarantee
**CRITICAL**: External sites MUST have access to 100% of the features available to Growlyt-hosted sites. The only difference is HOW content gets published (via CMS API vs Growlyt's built-in hosting). All marketing intelligence, SEO monitoring, lead management, competitor analysis, CRO recommendations, and reporting features must work identically for external sites.

---

## Unified Experience Architecture

**CRITICAL**: Growlyt provides ONE SEAMLESS EXPERIENCE for managing ALL sites - both Growlyt-hosted and external. Users should NOT feel like they are jumping between different sections when managing 3 Growlyt sites and 2 WordPress sites. Everything is unified.

### Unified Design Principles

1. **Single Sites Dashboard**: ONE `/sites` page showing ALL sites together (Growlyt + External)
2. **Type Filtering**: Filter tabs allow viewing "All Sites", "Growlyt Hosted", or "External"
3. **Same Card Component**: Unified `SiteCard` component works for both types with hosting type badge
4. **Site Selector Pattern**: All feature pages support site selection dropdown showing ALL sites
5. **No Parallel Pages**: Features extend existing pages, NOT create separate `/external-sites/*` pages

### Navigation Changes

**Before (Separate)**:
```
- Websites       -> /websites       (Growlyt sites only)
- External Sites -> /external-sites (External sites only)
```

**After (Unified)**:
```
- Sites -> /sites (ALL sites unified with type filter)
```

### Unified Feature Access

| Feature | Unified Behavior | Route |
|---------|-----------------|-------|
| **Sites Dashboard** | ONE page showing ALL sites, filter by type (All/Growlyt/External) | `/sites` |
| **SEO Audits** | ONE page with site selector dropdown, shows audits for any selected site | `/seo` |
| **Competitor Analysis** | Per-site competitors viewable from unified dashboard with site context | `/competitors` |
| **Lead Management** | ONE page with "Source Site" column and filter | `/leads` |
| **Content Calendar** | ONE calendar, filter by target site | `/content/calendar` |
| **Social Distribution** | ONE page, post to any site's connected social accounts | `/distribution` |
| **Analytics** | ONE page with site breakdown view | `/analytics` |
| **Reporting** | Generate reports for individual sites or combined | `/reports` |

### Unified Sites Dashboard Wireframe

```
+------------------------------------------------------------------+
| Sites                                    [+ Add Site v]           |
+------------------------------------------------------------------+
| [All Sites (5)] [Growlyt Hosted (3)] [External (2)]               |
+------------------------------------------------------------------+
|                                                                    |
| +---------------------------+ +---------------------------+        |
| | [G] My Main Website       | | [WP] Company Blog         |        |
| | mysite.growlyt.site       | | blog.company.com          |        |
| | SEO: 85/100 | 12 Leads    | | SEO: 72/100 | 8 Leads     |        |
| | [SEO] [Content] [Leads]   | | [SEO] [Content] [Leads]   |        |
| +---------------------------+ +---------------------------+        |
|                                                                    |
| +---------------------------+ +---------------------------+        |
| | [G] Landing Page          | | [Shopify] E-commerce      |        |
| | landing.growlyt.site      | | mystore.myshopify.com     |        |
| | SEO: 91/100 | 45 Leads    | | SEO: 68/100 | 23 Leads    |        |
| | [SEO] [Content] [Leads]   | | [SEO] [Content] [Leads]   |        |
| +---------------------------+ +---------------------------+        |
|                                                                    |
| +---------------------------+                                      |
| | [G] Product Showcase      |  Legend:                             |
| | products.growlyt.site     |  [G] = Growlyt Hosted                |
| | SEO: 88/100 | 28 Leads    |  [WP] = WordPress                    |
| | [SEO] [Content] [Leads]   |  [Shopify] = Shopify                 |
| +---------------------------+                                      |
+------------------------------------------------------------------+
```

### Unified Site Card Component

```typescript
interface UnifiedSite {
  id: string;
  name: string;
  url: string;
  hostingType: 'GROWLYT' | 'EXTERNAL';
  platformType?: 'WORDPRESS' | 'WIX' | 'SHOPIFY' | 'WEBFLOW' | 'SQUARESPACE' | 'GHOST' | 'CUSTOM' | 'HEADLESS';
  seoScore?: number;
  leadCount?: number;
  lastAuditAt?: string;
  isActive: boolean;
}

// Same card component for both types
<SiteCard site={site} />
  - Shows hosting type badge
  - Same action buttons
  - Same metrics display
  - Click navigates to unified site detail
```

### Site Selector Pattern

All feature pages include a site selector that shows ALL sites:

```
+------------------------------------------------------------------+
| SEO Dashboard                                                      |
+------------------------------------------------------------------+
| Site: [All Sites v] or [Specific Site Name v]                      |
|       +------------------+                                         |
|       | All Sites        |                                         |
|       |------------------|                                         |
|       | Growlyt Hosted   |                                         |
|       |   My Main Site   |                                         |
|       |   Landing Page   |                                         |
|       | External         |                                         |
|       |   Company Blog   |                                         |
|       |   E-commerce     |                                         |
|       +------------------+                                         |
+------------------------------------------------------------------+
```

### Unified Experience Checklist

| Requirement | Story | Status |
|-------------|-------|--------|
| UnifiedSiteService backend abstraction | BE-356 | [ ] |
| Unified `/sites` dashboard page | FE-347 | [ ] |
| UnifiedSiteCard component | FE-347 | [ ] |
| SiteTypeFilterTabs component | FE-347 | [ ] |
| HostingTypeBadge component | FE-347 | [ ] |
| AddSiteDropdown (both types) | FE-347 | [ ] |
| SiteSelector reusable component | FE-348 | [ ] |
| `/seo` page with site selector | FE-349 | [ ] |
| `/leads` page with site selector | FE-349 | [ ] |
| `/content` page with site selector | FE-349 | [ ] |
| `/analytics` page with site selector | FE-349 | [ ] |
| `/distribution` page with site selector | FE-349 | [ ] |
| `/competitors` page with site selector | FE-349 | [ ] |
| `/reports` page with site selector | FE-349 | [ ] |
| Navigation updated: "Sites" not "Websites" | FE-347 | [ ] |

---

## MOD-17: External Website Integration Engine

**Purpose**: Enable Growlyt to serve businesses with existing websites by providing CMS publishing, external SEO auditing, enhanced social media distribution, content syndication, and influencer/creator support tools.

**Outcomes**:
- Connect and publish content to external CMS platforms (WordPress, Wix, Shopify, custom)
- Perform SEO audits and monitoring on external URLs (not just Growlyt-hosted sites)
- Full social media publishing to Facebook, Instagram, Twitter/X, LinkedIn, YouTube, TikTok, Pinterest
- Content generation and keyword research for external websites
- Influencer/Creator toolkit with hashtag research, trending topics, audience analytics
- Embeddable lead capture forms for external sites
- Unified analytics dashboard combining all external data sources

**Screens**: External Sites Dashboard, CMS Connection Manager, External SEO Audit, Social Publishing Hub, Influencer Toolkit, External Lead Forms, Unified Analytics
**APIs**: External Site Management, CMS Publishing, External SEO Crawler, Enhanced Social Distribution, Influencer Tools, Embeddable Forms
**Entities**: ExternalSite, CmsConnection, ExternalSeoAudit, ExternalPage, SocialPlatformAccount, InfluencerProfile, EmbedForm, ExternalLead
**Dependencies**: MOD-01, MOD-02, MOD-05, MOD-06, MOD-07, MOD-11, MOD-14
**Non-Functional Notes**: External site crawls should respect robots.txt and rate limits, CMS publishing should handle OAuth token refresh, social posting should support platform-specific media requirements

---

## Database Schema

### BE-340: External Integration Database Schema

**Goal**: Create database schema for external website integration, CMS connections, external SEO, and enhanced social distribution.

**Migration V33__create_external_integration_schema.sql**:
```sql
-- =====================================================
-- MOD-17: External Website Integration Schema
-- Author: Growlyt System
-- Date: 2025-01-08
-- Note: Using VARCHAR for enums per V9 pattern (no PostgreSQL ENUMs)
-- =====================================================

-- =====================================================
-- EXTERNAL SITE MANAGEMENT
-- =====================================================

-- External sites table - represents websites not hosted by Growlyt
-- site_type: WORDPRESS, WIX, SHOPIFY, WEBFLOW, SQUARESPACE, GHOST, CUSTOM, HEADLESS
CREATE TABLE external_sites (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Site Information
    name VARCHAR(255) NOT NULL,
    site_url TEXT NOT NULL,
    site_type VARCHAR(30) NOT NULL, -- WORDPRESS, WIX, SHOPIFY, WEBFLOW, SQUARESPACE, GHOST, CUSTOM, HEADLESS

    -- Technical Details
    detected_cms VARCHAR(100),
    detected_cms_version VARCHAR(50),
    has_ssl BOOLEAN DEFAULT FALSE,
    is_mobile_friendly BOOLEAN,

    -- Analytics Integration
    ga4_property_id VARCHAR(50),
    gsc_property_url TEXT,
    ga4_connected BOOLEAN DEFAULT FALSE,
    gsc_connected BOOLEAN DEFAULT FALSE,

    -- Status
    is_active BOOLEAN DEFAULT TRUE,
    last_crawl_at TIMESTAMP WITH TIME ZONE,
    last_publish_at TIMESTAMP WITH TIME ZONE,

    -- Metadata
    settings JSONB DEFAULT '{}',
    metadata JSONB DEFAULT '{}',

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by UUID REFERENCES users(id),

    UNIQUE(organization_id, site_url)
);

CREATE INDEX idx_external_sites_org ON external_sites(organization_id);
CREATE INDEX idx_external_sites_type ON external_sites(site_type);
CREATE INDEX idx_external_sites_active ON external_sites(is_active);

CREATE TRIGGER update_external_sites_updated_at
    BEFORE UPDATE ON external_sites
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- =====================================================
-- CMS CONNECTIONS
-- =====================================================

-- CMS connections table - OAuth/API credentials for external CMS
-- status: CONNECTED, DISCONNECTED, ERROR, EXPIRED, PENDING
CREATE TABLE cms_connections (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,

    -- Connection Type
    cms_type VARCHAR(30) NOT NULL, -- WORDPRESS, WIX, SHOPIFY, WEBFLOW, SQUARESPACE, GHOST, CUSTOM, HEADLESS
    auth_type VARCHAR(50) NOT NULL, -- oauth2, api_key, application_password, webhook

    -- Credentials (encrypted)
    credentials JSONB NOT NULL DEFAULT '{}',

    -- OAuth Tokens
    access_token TEXT,
    refresh_token TEXT,
    token_expires_at TIMESTAMP WITH TIME ZONE,
    scopes TEXT[],

    -- API Endpoint
    api_base_url TEXT,
    api_version VARCHAR(20),

    -- Status
    status VARCHAR(30) DEFAULT 'PENDING', -- CONNECTED, DISCONNECTED, ERROR, EXPIRED, PENDING
    last_verified_at TIMESTAMP WITH TIME ZONE,
    error_message TEXT,
    error_count INTEGER DEFAULT 0,

    -- Sync Settings
    sync_posts BOOLEAN DEFAULT TRUE,
    sync_pages BOOLEAN DEFAULT TRUE,
    sync_media BOOLEAN DEFAULT TRUE,
    sync_categories BOOLEAN DEFAULT TRUE,
    auto_publish BOOLEAN DEFAULT FALSE,

    -- Metadata
    connection_metadata JSONB DEFAULT '{}',

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    connected_by UUID REFERENCES users(id),

    UNIQUE(external_site_id)
);

CREATE INDEX idx_cms_connections_org ON cms_connections(organization_id);
CREATE INDEX idx_cms_connections_site ON cms_connections(external_site_id);
CREATE INDEX idx_cms_connections_status ON cms_connections(status);

CREATE TRIGGER update_cms_connections_updated_at
    BEFORE UPDATE ON cms_connections
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- =====================================================
-- EXTERNAL SEO AUDITING
-- =====================================================

-- External SEO audits table
CREATE TABLE external_seo_audits (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,

    -- Audit Configuration
    audit_type VARCHAR(50) DEFAULT 'FULL', -- FULL, QUICK, SCHEDULED, TARGETED
    max_pages INTEGER DEFAULT 100,
    respect_robots_txt BOOLEAN DEFAULT TRUE,
    crawl_delay_ms INTEGER DEFAULT 1000,

    -- Scores (0-100)
    overall_score INTEGER,
    technical_score INTEGER,
    content_score INTEGER,
    performance_score INTEGER,
    mobile_score INTEGER,
    security_score INTEGER,
    accessibility_score INTEGER,

    -- Crawl Stats
    pages_discovered INTEGER DEFAULT 0,
    pages_crawled INTEGER DEFAULT 0,
    pages_with_issues INTEGER DEFAULT 0,
    total_issues INTEGER DEFAULT 0,
    critical_issues INTEGER DEFAULT 0,
    high_issues INTEGER DEFAULT 0,
    medium_issues INTEGER DEFAULT 0,
    low_issues INTEGER DEFAULT 0,

    -- Results
    sitemap_found BOOLEAN,
    robots_txt_found BOOLEAN,
    ssl_valid BOOLEAN,
    crawl_data JSONB DEFAULT '{}',
    summary JSONB DEFAULT '{}',

    -- Status
    status VARCHAR(30) DEFAULT 'PENDING', -- PENDING, IN_PROGRESS, COMPLETED, FAILED, PAUSED
    started_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    error_message TEXT,
    processing_time_ms INTEGER,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    triggered_by UUID REFERENCES users(id)
);

CREATE INDEX idx_ext_seo_audits_org ON external_seo_audits(organization_id);
CREATE INDEX idx_ext_seo_audits_site ON external_seo_audits(external_site_id);
CREATE INDEX idx_ext_seo_audits_status ON external_seo_audits(status);
CREATE INDEX idx_ext_seo_audits_created ON external_seo_audits(created_at DESC);

-- External pages table - crawled pages from external sites
CREATE TABLE external_pages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,
    audit_id UUID REFERENCES external_seo_audits(id) ON DELETE SET NULL,

    -- Page URL
    url TEXT NOT NULL,
    path TEXT,

    -- HTTP Response
    status_code INTEGER,
    content_type VARCHAR(100),
    response_time_ms INTEGER,
    page_size_bytes INTEGER,

    -- SEO Elements
    title VARCHAR(500),
    title_length INTEGER,
    meta_description TEXT,
    meta_description_length INTEGER,
    canonical_url TEXT,
    robots_directives TEXT[],

    -- Heading Structure
    h1_text TEXT,
    h1_count INTEGER DEFAULT 0,
    h2_count INTEGER DEFAULT 0,
    h3_count INTEGER DEFAULT 0,
    heading_structure JSONB DEFAULT '{}',

    -- Content Analysis
    word_count INTEGER,
    reading_time_minutes INTEGER,
    content_hash VARCHAR(64),

    -- Links
    internal_links INTEGER DEFAULT 0,
    external_links INTEGER DEFAULT 0,
    broken_links INTEGER DEFAULT 0,

    -- Images
    images_count INTEGER DEFAULT 0,
    images_without_alt INTEGER DEFAULT 0,

    -- Technical
    is_indexable BOOLEAN DEFAULT TRUE,
    is_mobile_friendly BOOLEAN,
    has_structured_data BOOLEAN DEFAULT FALSE,
    structured_data_types TEXT[],

    -- Core Web Vitals (if measurable)
    lcp_value DECIMAL(10,2),
    fid_value DECIMAL(10,2),
    cls_value DECIMAL(10,4),

    -- Issues on this page
    issues JSONB DEFAULT '[]',
    issue_count INTEGER DEFAULT 0,

    -- Tracking
    first_crawled_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    last_crawled_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    crawl_count INTEGER DEFAULT 1,

    UNIQUE(external_site_id, url)
);

CREATE INDEX idx_ext_pages_org ON external_pages(organization_id);
CREATE INDEX idx_ext_pages_site ON external_pages(external_site_id);
CREATE INDEX idx_ext_pages_audit ON external_pages(audit_id);
CREATE INDEX idx_ext_pages_url ON external_pages(url);
CREATE INDEX idx_ext_pages_issues ON external_pages(issue_count DESC);

-- External SEO issues table
CREATE TABLE external_seo_issues (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,
    audit_id UUID REFERENCES external_seo_audits(id) ON DELETE SET NULL,
    page_id UUID REFERENCES external_pages(id) ON DELETE CASCADE,

    -- Issue Details
    issue_type VARCHAR(100) NOT NULL,
    category VARCHAR(100) NOT NULL,
    severity VARCHAR(20) NOT NULL, -- CRITICAL, HIGH, MEDIUM, LOW (matches existing seo_issues pattern)
    title VARCHAR(500) NOT NULL,
    description TEXT,

    -- Affected Resource
    affected_url TEXT,
    affected_element TEXT,

    -- Recommendation
    recommendation TEXT,
    fix_effort VARCHAR(50),
    fix_impact VARCHAR(50),

    -- Status (external issues can only be tracked, not auto-fixed)
    status VARCHAR(20) DEFAULT 'OPEN', -- OPEN, ACKNOWLEDGED, IN_PROGRESS, FIXED, WONT_FIX (matches existing seo_issues pattern)
    acknowledged_at TIMESTAMP WITH TIME ZONE,
    acknowledged_by UUID REFERENCES users(id),
    notes TEXT,

    -- Tracking
    first_detected_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    last_detected_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    occurrences INTEGER DEFAULT 1,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_ext_seo_issues_org ON external_seo_issues(organization_id);
CREATE INDEX idx_ext_seo_issues_site ON external_seo_issues(external_site_id);
CREATE INDEX idx_ext_seo_issues_severity ON external_seo_issues(severity);
CREATE INDEX idx_ext_seo_issues_status ON external_seo_issues(status);
CREATE INDEX idx_ext_seo_issues_page ON external_seo_issues(page_id);

CREATE TRIGGER update_ext_seo_issues_updated_at
    BEFORE UPDATE ON external_seo_issues
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- =====================================================
-- ENHANCED SOCIAL MEDIA PLATFORMS
-- =====================================================

-- Extended social platform accounts (adds YouTube, TikTok, Pinterest to existing)
CREATE TABLE extended_social_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Platform
    platform VARCHAR(50) NOT NULL, -- youtube, tiktok, pinterest, threads
    platform_user_id VARCHAR(255),

    -- Account Info
    account_name VARCHAR(255),
    account_handle VARCHAR(255),
    profile_image_url TEXT,

    -- OAuth Credentials (encrypted)
    access_token TEXT,
    refresh_token TEXT,
    token_expires_at TIMESTAMP WITH TIME ZONE,
    api_key TEXT,
    scopes TEXT[],

    -- Platform-Specific Data
    youtube_channel_id VARCHAR(100),
    youtube_upload_playlist_id VARCHAR(100),
    tiktok_open_id VARCHAR(100),
    pinterest_board_ids TEXT[],

    -- Status
    is_active BOOLEAN DEFAULT TRUE,
    is_verified BOOLEAN DEFAULT FALSE,
    last_verified_at TIMESTAMP WITH TIME ZONE,
    error_message TEXT,

    -- Stats
    follower_count INTEGER,
    following_count INTEGER,
    post_count INTEGER,
    stats_updated_at TIMESTAMP WITH TIME ZONE,

    -- Metadata
    metadata JSONB DEFAULT '{}',

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    connected_by UUID REFERENCES users(id),

    UNIQUE(organization_id, platform, platform_user_id)
);

CREATE INDEX idx_ext_social_org ON extended_social_accounts(organization_id);
CREATE INDEX idx_ext_social_platform ON extended_social_accounts(platform);
CREATE INDEX idx_ext_social_active ON extended_social_accounts(is_active);

CREATE TRIGGER update_ext_social_updated_at
    BEFORE UPDATE ON extended_social_accounts
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- =====================================================
-- INFLUENCER/CREATOR TOOLKIT
-- =====================================================

-- Influencer profiles table
CREATE TABLE influencer_profiles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,

    -- Profile Info
    display_name VARCHAR(255),
    bio TEXT,
    niche VARCHAR(100),
    sub_niches TEXT[],

    -- Connected Platforms (aggregate)
    total_followers INTEGER DEFAULT 0,
    primary_platform VARCHAR(50),
    platforms_connected TEXT[],

    -- Content Strategy
    content_pillars TEXT[],
    posting_frequency VARCHAR(50),
    best_posting_times JSONB DEFAULT '{}',

    -- Performance Metrics
    avg_engagement_rate DECIMAL(5,2),
    avg_reach INTEGER,
    avg_impressions INTEGER,
    growth_rate_30d DECIMAL(5,2),

    -- Goals
    follower_goal INTEGER,
    engagement_goal DECIMAL(5,2),
    content_goal_weekly INTEGER,

    -- Settings
    settings JSONB DEFAULT '{}',

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(organization_id, user_id)
);

CREATE INDEX idx_influencer_org ON influencer_profiles(organization_id);
CREATE INDEX idx_influencer_user ON influencer_profiles(user_id);
CREATE INDEX idx_influencer_niche ON influencer_profiles(niche);

CREATE TRIGGER update_influencer_updated_at
    BEFORE UPDATE ON influencer_profiles
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Hashtag research table
CREATE TABLE hashtag_research (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Hashtag Info
    hashtag VARCHAR(255) NOT NULL,
    platform VARCHAR(50) NOT NULL,

    -- Metrics
    post_count BIGINT,
    avg_likes INTEGER,
    avg_comments INTEGER,
    avg_engagement_rate DECIMAL(5,2),

    -- Classification
    category VARCHAR(100),
    difficulty VARCHAR(20), -- LOW, MEDIUM, HIGH, VERY_HIGH
    trending BOOLEAN DEFAULT FALSE,
    trending_score INTEGER,

    -- Related
    related_hashtags TEXT[],

    -- Tracking
    last_updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(organization_id, hashtag, platform)
);

CREATE INDEX idx_hashtag_org ON hashtag_research(organization_id);
CREATE INDEX idx_hashtag_platform ON hashtag_research(platform);
CREATE INDEX idx_hashtag_trending ON hashtag_research(trending);
CREATE INDEX idx_hashtag_category ON hashtag_research(category);

-- Trending topics table
CREATE TABLE trending_topics (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    -- Topic Info
    topic VARCHAR(500) NOT NULL,
    platform VARCHAR(50) NOT NULL,
    region VARCHAR(10) DEFAULT 'US',

    -- Metrics
    volume INTEGER,
    velocity INTEGER,
    trend_score INTEGER,

    -- Related Content
    related_hashtags TEXT[],
    sample_posts JSONB DEFAULT '[]',

    -- Tracking
    first_seen_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    last_seen_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    peak_at TIMESTAMP WITH TIME ZONE,
    is_active BOOLEAN DEFAULT TRUE,

    UNIQUE(topic, platform, region)
);

CREATE INDEX idx_trending_platform ON trending_topics(platform);
CREATE INDEX idx_trending_region ON trending_topics(region);
CREATE INDEX idx_trending_active ON trending_topics(is_active);
CREATE INDEX idx_trending_score ON trending_topics(trend_score DESC);

-- =====================================================
-- EMBEDDABLE FORMS FOR EXTERNAL SITES
-- =====================================================

-- Embed forms table
CREATE TABLE embed_forms (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID REFERENCES external_sites(id) ON DELETE SET NULL,

    -- Form Details
    name VARCHAR(255) NOT NULL,
    form_type VARCHAR(50) DEFAULT 'LEAD_CAPTURE', -- LEAD_CAPTURE, NEWSLETTER, CONTACT, SURVEY

    -- Form Configuration
    fields JSONB NOT NULL DEFAULT '[]',
    styling JSONB DEFAULT '{}',
    settings JSONB DEFAULT '{}',

    -- Embed Code
    embed_code TEXT,
    embed_script_url TEXT,
    allowed_domains TEXT[],

    -- Tracking
    is_active BOOLEAN DEFAULT TRUE,
    submission_count INTEGER DEFAULT 0,
    view_count INTEGER DEFAULT 0,
    conversion_rate DECIMAL(5,2),

    -- Integration
    webhook_url TEXT,
    crm_integration_id UUID,
    email_notification BOOLEAN DEFAULT TRUE,
    notification_emails TEXT[],

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by UUID REFERENCES users(id)
);

CREATE INDEX idx_embed_forms_org ON embed_forms(organization_id);
CREATE INDEX idx_embed_forms_site ON embed_forms(external_site_id);
CREATE INDEX idx_embed_forms_active ON embed_forms(is_active);

CREATE TRIGGER update_embed_forms_updated_at
    BEFORE UPDATE ON embed_forms
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- External leads table (leads captured from embed forms on external sites)
CREATE TABLE external_leads (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID REFERENCES external_sites(id) ON DELETE SET NULL,
    embed_form_id UUID REFERENCES embed_forms(id) ON DELETE SET NULL,

    -- Lead Info
    email VARCHAR(255),
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    phone VARCHAR(50),
    company VARCHAR(255),

    -- Capture Details
    source_url TEXT,
    source_page TEXT,
    referrer TEXT,
    utm_source VARCHAR(100),
    utm_medium VARCHAR(100),
    utm_campaign VARCHAR(100),

    -- Form Data
    form_data JSONB DEFAULT '{}',

    -- Tracking
    ip_address VARCHAR(45),
    user_agent TEXT,
    device_type VARCHAR(50),
    country VARCHAR(10),
    city VARCHAR(100),

    -- Status
    status VARCHAR(50) DEFAULT 'NEW', -- NEW, CONTACTED, QUALIFIED, CONVERTED, LOST
    score INTEGER,

    -- Sync
    synced_to_crm BOOLEAN DEFAULT FALSE,
    crm_lead_id VARCHAR(255),
    synced_to_main_leads BOOLEAN DEFAULT FALSE,
    main_lead_id UUID REFERENCES leads(id),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_ext_leads_org ON external_leads(organization_id);
CREATE INDEX idx_ext_leads_site ON external_leads(external_site_id);
CREATE INDEX idx_ext_leads_form ON external_leads(embed_form_id);
CREATE INDEX idx_ext_leads_email ON external_leads(email);
CREATE INDEX idx_ext_leads_status ON external_leads(status);
CREATE INDEX idx_ext_leads_created ON external_leads(created_at DESC);

CREATE TRIGGER update_ext_leads_updated_at
    BEFORE UPDATE ON external_leads
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- =====================================================
-- CMS PUBLISHING LOG
-- =====================================================

-- CMS publish log table
CREATE TABLE cms_publish_log (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,
    cms_connection_id UUID NOT NULL REFERENCES cms_connections(id) ON DELETE CASCADE,

    -- Content Reference
    source_article_id UUID REFERENCES articles(id) ON DELETE SET NULL,
    source_type VARCHAR(50), -- ARTICLE, PAGE, MEDIA

    -- Published Content
    title VARCHAR(500),
    published_url TEXT,
    external_post_id VARCHAR(255),

    -- Status
    status VARCHAR(50) NOT NULL, -- PENDING, PUBLISHING, PUBLISHED, FAILED, UPDATED, DELETED

    -- Response
    response_code INTEGER,
    response_data JSONB DEFAULT '{}',
    error_message TEXT,

    -- Timing
    scheduled_at TIMESTAMP WITH TIME ZONE,
    published_at TIMESTAMP WITH TIME ZONE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by UUID REFERENCES users(id)
);

CREATE INDEX idx_cms_publish_org ON cms_publish_log(organization_id);
CREATE INDEX idx_cms_publish_site ON cms_publish_log(external_site_id);
CREATE INDEX idx_cms_publish_article ON cms_publish_log(source_article_id);
CREATE INDEX idx_cms_publish_status ON cms_publish_log(status);
CREATE INDEX idx_cms_publish_created ON cms_publish_log(created_at DESC);

-- =====================================================
-- CONTENT IDEAS FOR INFLUENCERS
-- =====================================================

-- Content ideas table
CREATE TABLE content_ideas (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    influencer_profile_id UUID REFERENCES influencer_profiles(id) ON DELETE CASCADE,

    -- Idea Details
    title VARCHAR(500) NOT NULL,
    description TEXT,
    content_type VARCHAR(50), -- VIDEO, IMAGE, CAROUSEL, STORY, REEL, SHORT, POST

    -- Target Platforms
    target_platforms TEXT[],

    -- Classification
    pillar VARCHAR(100),
    category VARCHAR(100),
    tags TEXT[],

    -- Trending/Relevance
    is_trending BOOLEAN DEFAULT FALSE,
    trend_score INTEGER,
    relevance_score INTEGER,

    -- Suggested Details
    suggested_hashtags TEXT[],
    suggested_caption TEXT,
    suggested_cta TEXT,

    -- Status
    status VARCHAR(50) DEFAULT 'SUGGESTED', -- SUGGESTED, SAVED, IN_PROGRESS, PUBLISHED, ARCHIVED

    -- Tracking
    source VARCHAR(50), -- AI_GENERATED, TREND_BASED, USER_CREATED, COMPETITOR_INSPIRED

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_content_ideas_org ON content_ideas(organization_id);
CREATE INDEX idx_content_ideas_profile ON content_ideas(influencer_profile_id);
CREATE INDEX idx_content_ideas_status ON content_ideas(status);
CREATE INDEX idx_content_ideas_trending ON content_ideas(is_trending);
CREATE INDEX idx_content_ideas_type ON content_ideas(content_type);

CREATE TRIGGER update_content_ideas_updated_at
    BEFORE UPDATE ON content_ideas
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
```

**Acceptance Criteria**:
- [x] All tables created with correct constraints and indexes
- [x] External site management enabled
- [x] CMS connection credentials securely stored
- [x] External SEO audit tracking
- [x] Extended social platform support
- [x] Influencer/creator profile management
- [x] Embeddable form system
- [x] External lead capture

**Implementation Files**:
- `/growlyt-backend/src/main/resources/db/migration/V33__create_external_integration_schema.sql`

---

## API Specifications

### BE-341: External Sites Management API

**Goal**: Implement external website registration and management.

**APIs Implemented**:
| Endpoint | Method | Auth | Permission | Description |
|----------|--------|------|------------|-------------|
| /api/v1/organizations/{organizationId}/external/sites | GET | Required | EXTERNAL_READ | List external sites |
| /api/v1/organizations/{organizationId}/external/sites | POST | Required | EXTERNAL_WRITE | Register external site |
| /api/v1/organizations/{organizationId}/external/sites/{siteId} | GET | Required | EXTERNAL_READ | Get site details |
| /api/v1/organizations/{organizationId}/external/sites/{siteId} | PUT | Required | EXTERNAL_WRITE | Update site settings |
| /api/v1/organizations/{organizationId}/external/sites/{siteId} | DELETE | Required | EXTERNAL_WRITE | Remove site |
| /api/v1/organizations/{organizationId}/external/sites/{siteId}/detect | POST | Required | EXTERNAL_WRITE | Detect CMS type |
| /api/v1/organizations/{organizationId}/external/sites/{siteId}/verify | POST | Required | EXTERNAL_WRITE | Verify site ownership |

**Register External Site Request**:
```json
{
  "name": "My WordPress Blog",
  "siteUrl": "https://myblog.com",
  "siteType": "WORDPRESS"
}
```

**Register External Site Response (201 Created)**:
```json
{
  "id": "ext_site_abc123",
  "name": "My WordPress Blog",
  "siteUrl": "https://myblog.com",
  "siteType": "WORDPRESS",
  "detectedCms": "wordpress",
  "detectedCmsVersion": "6.4",
  "hasSsl": true,
  "isMobileFriendly": true,
  "isActive": true,
  "ga4Connected": false,
  "gscConnected": false,
  "cmsConnected": false,
  "lastCrawlAt": null,
  "createdAt": "2025-01-08T10:00:00Z"
}
```

**Detect CMS Response (200 OK)**:
```json
{
  "detectedCms": "wordpress",
  "version": "6.4",
  "generator": "WordPress 6.4",
  "apiEndpoint": "https://myblog.com/wp-json/wp/v2",
  "capabilities": {
    "restApi": true,
    "xmlRpc": true,
    "applicationPasswords": true
  },
  "recommendations": [
    "Use REST API with Application Passwords for secure publishing"
  ]
}
```

**Acceptance Criteria**:
- [x] External sites can be registered
- [x] CMS auto-detection works
- [x] SSL status checked
- [x] Mobile-friendliness detected
- [x] Site ownership verification via meta tag or DNS

**Implementation Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/external/controller/ExternalSiteController.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/ExternalSiteService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/CmsDetectionService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/dto/ExternalSiteDto.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/entity/ExternalSite.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/entity/ExternalSiteType.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/repository/ExternalSiteRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/mapper/ExternalSiteMapper.java`

---

### BE-342: CMS Connection API

**Goal**: Implement CMS connection management with OAuth and API key support.

**APIs Implemented**:
| Endpoint | Method | Auth | Permission | Description |
|----------|--------|------|------------|-------------|
| /api/v1/organizations/{organizationId}/external/cms | GET | Required | EXTERNAL_READ | List connections |
| /api/v1/organizations/{organizationId}/external/cms/{siteId}/connect | POST | Required | EXTERNAL_WRITE | Initiate connection |
| /api/v1/organizations/{organizationId}/external/cms/{siteId}/oauth/callback | GET | Public | - | OAuth callback |
| /api/v1/organizations/{organizationId}/external/cms/{siteId}/verify | POST | Required | EXTERNAL_READ | Verify connection |
| /api/v1/organizations/{organizationId}/external/cms/{siteId}/disconnect | POST | Required | EXTERNAL_WRITE | Disconnect |
| /api/v1/organizations/{organizationId}/external/cms/{siteId}/refresh | POST | Required | EXTERNAL_WRITE | Refresh tokens |

**Connect WordPress Request (Application Password)**:
```json
{
  "cmsType": "WORDPRESS",
  "authType": "application_password",
  "credentials": {
    "username": "admin",
    "applicationPassword": "xxxx xxxx xxxx xxxx xxxx xxxx"
  },
  "apiBaseUrl": "https://myblog.com/wp-json/wp/v2"
}
```

**Connect Wix Request (OAuth)**:
```json
{
  "cmsType": "WIX",
  "authType": "oauth2",
  "redirectUrl": "https://app.growlyt.site/oauth/callback/wix"
}
```

**OAuth Initiate Response (200 OK)**:
```json
{
  "authorizationUrl": "https://www.wix.com/oauth/authorize?...",
  "state": "state_abc123",
  "expiresIn": 300
}
```

**Connection Status Response (200 OK)**:
```json
{
  "id": "conn_abc123",
  "externalSiteId": "ext_site_abc123",
  "cmsType": "WORDPRESS",
  "authType": "application_password",
  "status": "CONNECTED",
  "lastVerifiedAt": "2025-01-08T10:00:00Z",
  "capabilities": {
    "canPublishPosts": true,
    "canPublishPages": true,
    "canUploadMedia": true,
    "canManageCategories": true
  },
  "syncSettings": {
    "syncPosts": true,
    "syncPages": true,
    "syncMedia": true,
    "autoPublish": false
  }
}
```

**Supported CMS Platforms**:
| Platform | Auth Method | Capabilities |
|----------|-------------|--------------|
| WordPress | Application Password, OAuth | Posts, Pages, Media, Categories, Tags |
| Wix | OAuth 2.0 | Blog Posts, Site Pages, Media |
| Shopify | OAuth 2.0 / API Key | Blog Articles, Pages |
| Webflow | OAuth 2.0 | CMS Items, Pages |
| Ghost | Admin API Key | Posts, Pages, Tags |
| Custom | Webhook / API Key | Configurable |

**Acceptance Criteria**:
- [x] WordPress Application Password auth works
- [x] Wix OAuth 2.0 flow works
- [x] Shopify OAuth/API key works
- [x] Connection verification checks actual API access
- [x] Token refresh handled automatically
- [x] Credentials encrypted at rest

**Implementation Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/external/controller/CmsConnectionController.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/CmsConnectionService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/cms/WordPressClient.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/cms/WixClient.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/cms/ShopifyClient.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/cms/GhostClient.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/cms/CustomWebhookClient.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/dto/CmsConnectionDto.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/entity/CmsConnection.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/repository/CmsConnectionRepository.java`

---

### BE-343: CMS Publishing API

**Goal**: Implement content publishing to external CMS platforms.

**APIs Implemented**:
| Endpoint | Method | Auth | Permission | Description |
|----------|--------|------|------------|-------------|
| /api/v1/organizations/{organizationId}/external/publish | POST | Required | EXTERNAL_WRITE | Publish content to CMS |
| /api/v1/organizations/{organizationId}/external/publish/{publishId} | GET | Required | EXTERNAL_READ | Get publish status |
| /api/v1/organizations/{organizationId}/external/publish/{publishId}/update | POST | Required | EXTERNAL_WRITE | Update published content |
| /api/v1/organizations/{organizationId}/external/publish/{publishId}/delete | POST | Required | EXTERNAL_WRITE | Delete from CMS |
| /api/v1/organizations/{organizationId}/external/publish/schedule | POST | Required | EXTERNAL_WRITE | Schedule publishing |
| /api/v1/organizations/{organizationId}/external/publish/history | GET | Required | EXTERNAL_READ | Get publish history |

**Publish to WordPress Request**:
```json
{
  "externalSiteId": "ext_site_abc123",
  "sourceArticleId": "article_xyz789",
  "publishOptions": {
    "status": "publish",
    "categories": ["Marketing", "SEO"],
    "tags": ["growth", "digital marketing"],
    "featuredImageUrl": "https://example.com/image.jpg",
    "excerpt": "A comprehensive guide to...",
    "slug": "growth-marketing-guide"
  }
}
```

**Publish Response (202 Accepted)**:
```json
{
  "publishId": "pub_abc123",
  "status": "PUBLISHING",
  "externalSiteId": "ext_site_abc123",
  "sourceArticleId": "article_xyz789",
  "message": "Publishing to WordPress..."
}
```

**Publish Completed Response (200 OK)**:
```json
{
  "publishId": "pub_abc123",
  "status": "PUBLISHED",
  "publishedUrl": "https://myblog.com/growth-marketing-guide",
  "externalPostId": "12345",
  "publishedAt": "2025-01-08T10:05:00Z",
  "responseData": {
    "id": 12345,
    "link": "https://myblog.com/growth-marketing-guide",
    "status": "publish"
  }
}
```

**Schedule Publishing Request**:
```json
{
  "externalSiteId": "ext_site_abc123",
  "sourceArticleId": "article_xyz789",
  "scheduledAt": "2025-01-10T09:00:00Z",
  "publishOptions": {
    "status": "publish"
  }
}
```

**Acceptance Criteria**:
- [x] Content published to WordPress successfully
- [x] Content published to Wix successfully
- [x] Content published to Shopify blog successfully
- [x] Media uploaded and attached
- [x] Categories/tags mapped
- [x] Scheduled publishing works
- [x] Update and delete operations work

**Implementation Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/external/controller/CmsPublishController.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/CmsPublishService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/CmsPublishScheduler.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/dto/CmsPublishDto.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/entity/CmsPublishLog.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/repository/CmsPublishLogRepository.java`

---

## Custom/Native Website Integration Guide

This section explains how Growlyt works with websites built using native programming languages and frameworks (React, Vue, Angular, Next.js, Django, Rails, Laravel, etc.) that do not have a standard CMS like WordPress or Shopify.

### Understanding Custom Site Types

Growlyt supports two site types for custom-built websites:

| Site Type | Description | Best For |
|-----------|-------------|----------|
| `CUSTOM` | Websites with custom backend but willing to receive webhook pushes | Any custom site with API endpoint capability |
| `HEADLESS` | Websites using headless CMS (Contentful, Strapi, Sanity, etc.) | JAMstack sites, decoupled architectures |

### How Content Publishing Works for Custom Sites

Unlike WordPress or Shopify where Growlyt can directly call their APIs, custom-built websites require a **developer-implemented receiving endpoint**. Growlyt provides three integration patterns:

---

#### Option 1: Webhook Publishing (Recommended)

Growlyt sends content to a webhook URL that the developer provides and implements.

**How it works:**
1. Developer registers their site in Growlyt as type `CUSTOM`
2. Developer provides a webhook URL (e.g., `https://mysite.com/api/growlyt-webhook`)
3. Developer receives a webhook secret for signature verification
4. When content is published in Growlyt, it POSTs to the webhook URL
5. Developer's backend receives, validates, and deploys the content

**Webhook Payload Structure:**
```json
{
  "event": "content.publish",
  "timestamp": "2025-01-08T10:00:00Z",
  "webhookId": "wh_abc123",
  "signature": "sha256=a1b2c3d4e5f6...",
  "data": {
    "publishId": "pub_xyz789",
    "action": "CREATE",
    "content": {
      "id": "article_123",
      "title": "10 Growth Marketing Strategies for 2025",
      "slug": "growth-marketing-strategies-2025",
      "body": "<article><h1>10 Growth Marketing Strategies...</h1>...</article>",
      "bodyMarkdown": "# 10 Growth Marketing Strategies...",
      "bodyPlainText": "10 Growth Marketing Strategies for 2025...",
      "excerpt": "Discover the most effective growth marketing strategies...",
      "meta": {
        "title": "10 Growth Marketing Strategies for 2025 | MyBrand",
        "description": "Discover the most effective growth marketing strategies for 2025...",
        "keywords": ["growth marketing", "marketing strategies", "2025"],
        "ogImage": "https://cdn.growlyt.site/images/abc123.jpg",
        "canonicalUrl": "https://myblog.com/growth-marketing-strategies-2025"
      },
      "author": {
        "name": "John Doe",
        "email": "john@company.com"
      },
      "categories": ["Marketing", "Growth"],
      "tags": ["growth", "marketing", "strategy"],
      "featuredImage": {
        "url": "https://cdn.growlyt.site/images/abc123.jpg",
        "alt": "Growth marketing strategies illustration",
        "width": 1200,
        "height": 630
      },
      "publishAt": "2025-01-08T10:00:00Z",
      "status": "PUBLISH"
    },
    "siteId": "ext_site_abc123",
    "organizationId": "org_def456"
  }
}
```

**Signature Verification (HMAC-SHA256):**
```javascript
// Node.js example
const crypto = require('crypto');

function verifyGrowlytSignature(payload, signature, secret) {
  const expectedSignature = 'sha256=' +
    crypto.createHmac('sha256', secret)
          .update(JSON.stringify(payload))
          .digest('hex');

  return crypto.timingSafeEqual(
    Buffer.from(signature),
    Buffer.from(expectedSignature)
  );
}

// In your webhook handler:
app.post('/api/growlyt-webhook', (req, res) => {
  const signature = req.headers['x-growlyt-signature'];
  const webhookSecret = process.env.GROWLYT_WEBHOOK_SECRET;

  if (!verifyGrowlytSignature(req.body, signature, webhookSecret)) {
    return res.status(401).json({ error: 'Invalid signature' });
  }

  // Process the content
  const { action, content } = req.body.data;

  switch (action) {
    case 'CREATE':
      // Create new content in your system
      await createBlogPost(content);
      break;
    case 'UPDATE':
      // Update existing content
      await updateBlogPost(content.id, content);
      break;
    case 'DELETE':
      // Delete content
      await deleteBlogPost(content.id);
      break;
  }

  // Return success with deployed URL
  res.status(200).json({
    success: true,
    deployedUrl: `https://myblog.com/${content.slug}`,
    message: 'Content deployed successfully'
  });
});
```

**Django/Python Example:**
```python
import hmac
import hashlib
import json
from django.http import JsonResponse
from django.views.decorators.csrf import csrf_exempt

def verify_growlyt_signature(payload, signature, secret):
    expected = 'sha256=' + hmac.new(
        secret.encode(),
        json.dumps(payload).encode(),
        hashlib.sha256
    ).hexdigest()
    return hmac.compare_digest(signature, expected)

@csrf_exempt
def growlyt_webhook(request):
    signature = request.headers.get('X-Growlyt-Signature')
    payload = json.loads(request.body)

    if not verify_growlyt_signature(payload, signature, settings.GROWLYT_WEBHOOK_SECRET):
        return JsonResponse({'error': 'Invalid signature'}, status=401)

    data = payload['data']
    action = data['action']
    content = data['content']

    if action == 'CREATE':
        BlogPost.objects.create(
            title=content['title'],
            slug=content['slug'],
            body=content['body'],
            meta_description=content['meta']['description'],
            published_at=content['publishAt']
        )

    return JsonResponse({
        'success': True,
        'deployedUrl': f"https://myblog.com/{content['slug']}"
    })
```

**Webhook Retry Policy:**
- Initial delivery attempt immediately
- Retry 1: After 1 minute
- Retry 2: After 5 minutes
- Retry 3: After 30 minutes
- Retry 4: After 2 hours
- Retry 5: After 12 hours
- After 5 failed retries, webhook marked as failed and admin notified

---

#### Option 2: Pull API (Developer Fetches Content)

For sites that prefer to pull content rather than receive pushes.

**How it works:**
1. Developer's site periodically calls Growlyt API to check for pending content
2. Developer fetches and deploys content to their site
3. Developer confirms deployment via callback

**API Endpoints:**
```
GET /api/v1/external/content/pending?siteId={siteId}
GET /api/v1/external/content/{contentId}
POST /api/v1/external/content/{contentId}/deployed
```

**Fetch Pending Content:**
```javascript
// Your scheduled job (e.g., cron, serverless function)
async function syncGrowlytContent() {
  const response = await fetch(
    `https://api.growlyt.site/api/v1/external/content/pending?siteId=${SITE_ID}`,
    {
      headers: {
        'Authorization': `Bearer ${GROWLYT_API_KEY}`,
        'Content-Type': 'application/json'
      }
    }
  );

  const { items } = await response.json();

  for (const item of items) {
    // Deploy content to your site
    await deployContent(item);

    // Mark as deployed in Growlyt
    await fetch(
      `https://api.growlyt.site/api/v1/external/content/${item.id}/deployed`,
      {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${GROWLYT_API_KEY}`,
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({
          deployedUrl: `https://myblog.com/${item.slug}`,
          deployedAt: new Date().toISOString()
        })
      }
    );
  }
}
```

---

#### Option 3: Headless CMS Bridge

If the custom site uses a headless CMS (Contentful, Strapi, Sanity, Prismic, etc.), Growlyt can push directly to that CMS.

**Supported Headless CMS Platforms:**
| Platform | Auth Method | Capabilities |
|----------|-------------|--------------|
| Contentful | Management API Token | Entries, Assets, Content Types |
| Strapi | API Token / JWT | Content Types, Media |
| Sanity | API Token | Documents, Assets |
| Prismic | Repository API | Documents, Slices |
| DatoCMS | API Token | Records, Uploads |

**Setup Flow:**
1. Register site as type `HEADLESS`
2. Select headless CMS platform
3. Provide API credentials
4. Map Growlyt content fields to CMS content model
5. Growlyt publishes directly to CMS
6. Your frontend fetches from CMS as usual

---

#### Option 4: Manual Export

For developers who prefer to manually copy content.

**Features:**
- Export content as HTML, Markdown, or JSON
- Download all assets (images) as ZIP
- Copy-paste ready meta tags
- Structured data (JSON-LD) included

This option is available in the Growlyt UI for any content item.

---

### How SEO Crawling Works for Custom Sites

**Critical Point: SEO crawling works IDENTICALLY for ALL site types.**

Growlyt's external SEO crawler visits the **public URLs** of your website. It does not matter what technology generates the HTML:

| Technology | SEO Crawling | How It Works |
|------------|--------------|--------------|
| React (CSR) | Works | Crawler renders JavaScript, analyzes output |
| React (SSR/Next.js) | Works | Crawler analyzes server-rendered HTML |
| Vue/Nuxt | Works | Same as React |
| Angular/Angular Universal | Works | Same as React |
| Django + Templates | Works | Crawler analyzes rendered HTML |
| Rails + ERB | Works | Crawler analyzes rendered HTML |
| Laravel + Blade | Works | Crawler analyzes rendered HTML |
| Static HTML | Works | Crawler analyzes HTML directly |

**What the Crawler Analyzes:**
- Page titles and meta descriptions
- Heading structure (H1, H2, etc.)
- Image alt attributes
- Internal and external links
- Page load performance (via PageSpeed API)
- Mobile responsiveness
- Core Web Vitals (LCP, FID, CLS)
- Structured data (JSON-LD, Schema.org)
- Open Graph and Twitter Card meta tags
- robots.txt and sitemap.xml
- SSL certificate validity
- Security headers

**The crawler visits your public URL, waits for JavaScript to execute (for SPAs), and analyzes the final rendered DOM.**

---

### Developer Setup Checklist

For developers integrating a custom/native website with Growlyt:

**1. Register Your Site**
- Go to Sites > Add Site > External Website
- Enter your site URL
- Select site type: `CUSTOM` or `HEADLESS`

**2. Configure Publishing (Choose One)**

**For Webhook (Recommended):**
- [ ] Provide webhook endpoint URL
- [ ] Copy webhook secret from Growlyt
- [ ] Implement signature verification in your endpoint
- [ ] Return success response with deployed URL
- [ ] Handle CREATE, UPDATE, DELETE actions

**For Pull API:**
- [ ] Generate API key in Growlyt
- [ ] Set up scheduled job to poll for content
- [ ] Implement deployment confirmation callback

**For Headless CMS:**
- [ ] Select your headless CMS platform
- [ ] Provide API credentials
- [ ] Configure field mapping

**3. Verify SEO Crawling**
- [ ] Ensure your site is publicly accessible
- [ ] If SPA, ensure proper SSR/pre-rendering for SEO
- [ ] Have valid sitemap.xml at `/sitemap.xml`
- [ ] Have valid robots.txt at `/robots.txt`
- [ ] Run first SEO audit from Growlyt

**4. Optional Integrations**
- [ ] Connect Google Analytics 4
- [ ] Connect Google Search Console
- [ ] Set up embed lead capture forms

---

### BE-357: Custom Website Webhook Integration

**Goal**: Implement robust webhook-based content delivery for custom-built websites.

**APIs Implemented**:
| Endpoint | Method | Auth | Permission | Description |
|----------|--------|------|------------|-------------|
| /api/v1/organizations/{organizationId}/external/webhooks | GET | Required | EXTERNAL_READ | List webhook configs |
| /api/v1/organizations/{organizationId}/external/webhooks/{siteId} | POST | Required | EXTERNAL_WRITE | Configure webhook |
| /api/v1/organizations/{organizationId}/external/webhooks/{siteId} | PUT | Required | EXTERNAL_WRITE | Update webhook config |
| /api/v1/organizations/{organizationId}/external/webhooks/{siteId}/test | POST | Required | EXTERNAL_WRITE | Send test webhook |
| /api/v1/organizations/{organizationId}/external/webhooks/{siteId}/secret/rotate | POST | Required | EXTERNAL_WRITE | Rotate webhook secret |
| /api/v1/organizations/{organizationId}/external/webhooks/deliveries | GET | Required | EXTERNAL_READ | List delivery history |
| /api/v1/organizations/{organizationId}/external/webhooks/deliveries/{deliveryId} | GET | Required | EXTERNAL_READ | Get delivery details |
| /api/v1/organizations/{organizationId}/external/webhooks/deliveries/{deliveryId}/retry | POST | Required | EXTERNAL_WRITE | Retry failed delivery |

**Configure Webhook Request**:
```json
{
  "webhookUrl": "https://mysite.com/api/growlyt-webhook",
  "events": ["content.publish", "content.update", "content.delete"],
  "contentFormat": "html",
  "includeAssets": true,
  "customHeaders": {
    "X-Custom-Header": "value"
  },
  "retryPolicy": {
    "maxRetries": 5,
    "retryIntervals": [60, 300, 1800, 7200, 43200]
  }
}
```

**Webhook Configuration Response (200 OK)**:
```json
{
  "id": "webhook_abc123",
  "siteId": "ext_site_abc123",
  "webhookUrl": "https://mysite.com/api/growlyt-webhook",
  "secret": "whsec_a1b2c3d4e5f6...",
  "events": ["content.publish", "content.update", "content.delete"],
  "status": "ACTIVE",
  "lastDeliveryAt": null,
  "successRate": null,
  "createdAt": "2025-01-08T10:00:00Z"
}
```

**Test Webhook Request**:
```json
{
  "eventType": "content.publish"
}
```

**Delivery History Response**:
```json
{
  "deliveries": [
    {
      "id": "del_abc123",
      "webhookId": "webhook_abc123",
      "event": "content.publish",
      "status": "SUCCESS",
      "statusCode": 200,
      "responseTime": 245,
      "attemptCount": 1,
      "deliveredAt": "2025-01-08T10:00:00Z",
      "responseBody": {
        "success": true,
        "deployedUrl": "https://myblog.com/my-post"
      }
    },
    {
      "id": "del_def456",
      "webhookId": "webhook_abc123",
      "event": "content.publish",
      "status": "FAILED",
      "statusCode": 500,
      "responseTime": 1200,
      "attemptCount": 5,
      "lastAttemptAt": "2025-01-08T22:00:00Z",
      "errorMessage": "Internal Server Error",
      "nextRetryAt": null
    }
  ],
  "pagination": {
    "page": 0,
    "size": 20,
    "total": 45
  }
}
```

**Database Schema Addition**:
```sql
-- Custom webhook configurations
CREATE TABLE custom_webhook_configs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,

    -- Webhook Configuration
    webhook_url TEXT NOT NULL,
    webhook_secret TEXT NOT NULL,
    events TEXT[] DEFAULT ARRAY['content.publish', 'content.update', 'content.delete'],

    -- Content Format
    content_format VARCHAR(20) DEFAULT 'html', -- html, markdown, json
    include_assets BOOLEAN DEFAULT TRUE,
    custom_headers JSONB DEFAULT '{}',

    -- Retry Policy
    max_retries INTEGER DEFAULT 5,
    retry_intervals INTEGER[] DEFAULT ARRAY[60, 300, 1800, 7200, 43200],

    -- Status
    status VARCHAR(30) DEFAULT 'ACTIVE', -- ACTIVE, PAUSED, ERROR
    last_delivery_at TIMESTAMP WITH TIME ZONE,
    success_count INTEGER DEFAULT 0,
    failure_count INTEGER DEFAULT 0,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(external_site_id)
);

-- Webhook delivery log
CREATE TABLE webhook_deliveries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    webhook_config_id UUID NOT NULL REFERENCES custom_webhook_configs(id) ON DELETE CASCADE,

    -- Event Details
    event_type VARCHAR(50) NOT NULL,
    content_id UUID,
    payload JSONB NOT NULL,

    -- Delivery Status
    status VARCHAR(30) NOT NULL, -- PENDING, SUCCESS, FAILED, RETRYING
    status_code INTEGER,
    response_body JSONB,
    response_time_ms INTEGER,
    error_message TEXT,

    -- Retry Tracking
    attempt_count INTEGER DEFAULT 0,
    next_retry_at TIMESTAMP WITH TIME ZONE,

    -- Timestamps
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    delivered_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_webhook_deliveries_config ON webhook_deliveries(webhook_config_id);
CREATE INDEX idx_webhook_deliveries_status ON webhook_deliveries(status);
CREATE INDEX idx_webhook_deliveries_retry ON webhook_deliveries(next_retry_at) WHERE status = 'RETRYING';
```

**Acceptance Criteria**:
- [ ] Webhook URL configuration with validation
- [ ] HMAC-SHA256 signature generation for all deliveries
- [ ] Configurable retry policy with exponential backoff
- [ ] Delivery history with full request/response logging
- [ ] Manual retry capability for failed deliveries
- [ ] Webhook secret rotation without downtime
- [ ] Test webhook sends sample payload
- [ ] Event filtering (subscribe to specific events only)
- [ ] Custom headers support for additional authentication
- [ ] Delivery status dashboard showing success rate

**Implementation Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/external/controller/CustomWebhookController.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/CustomWebhookService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/WebhookDeliveryService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/WebhookSignatureService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/cms/CustomWebhookClient.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/dto/CustomWebhookConfigDto.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/dto/WebhookDeliveryDto.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/entity/CustomWebhookConfig.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/entity/WebhookDelivery.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/repository/CustomWebhookConfigRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/repository/WebhookDeliveryRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/scheduler/WebhookRetryScheduler.java`

---

### BE-344: External SEO Crawler API

**Goal**: Implement SEO crawling and auditing for external websites.

**APIs Implemented**:
| Endpoint | Method | Auth | Permission | Description |
|----------|--------|------|------------|-------------|
| /api/v1/organizations/{organizationId}/external/seo/audit | POST | Required | SEO_WRITE | Start SEO audit |
| /api/v1/organizations/{organizationId}/external/seo/audit/{auditId} | GET | Required | SEO_READ | Get audit results |
| /api/v1/organizations/{organizationId}/external/seo/audits | GET | Required | SEO_READ | List audits |
| /api/v1/organizations/{organizationId}/external/seo/issues | GET | Required | SEO_READ | List SEO issues |
| /api/v1/organizations/{organizationId}/external/seo/issues/{issueId} | PUT | Required | SEO_WRITE | Update issue status |
| /api/v1/organizations/{organizationId}/external/seo/pages | GET | Required | SEO_READ | List crawled pages |
| /api/v1/organizations/{organizationId}/external/seo/pages/{pageId} | GET | Required | SEO_READ | Get page details |

**Start External SEO Audit Request**:
```json
{
  "externalSiteId": "ext_site_abc123",
  "auditType": "FULL",
  "options": {
    "maxPages": 100,
    "respectRobotsTxt": true,
    "crawlDelayMs": 1000,
    "checkPerformance": true,
    "checkMobile": true,
    "checkAccessibility": true
  }
}
```

**Audit Progress Response (200 OK)**:
```json
{
  "id": "audit_abc123",
  "externalSiteId": "ext_site_abc123",
  "status": "IN_PROGRESS",
  "progress": {
    "pagesDiscovered": 45,
    "pagesCrawled": 32,
    "currentUrl": "https://myblog.com/contact"
  },
  "estimatedTimeRemaining": 180
}
```

**Audit Complete Response (200 OK)**:
```json
{
  "id": "audit_abc123",
  "externalSiteId": "ext_site_abc123",
  "status": "COMPLETED",
  "scores": {
    "overall": 72,
    "technical": 78,
    "content": 68,
    "performance": 65,
    "mobile": 82,
    "security": 90,
    "accessibility": 58
  },
  "stats": {
    "pagesDiscovered": 45,
    "pagesCrawled": 45,
    "pagesWithIssues": 28,
    "totalIssues": 67,
    "criticalIssues": 2,
    "highIssues": 8,
    "mediumIssues": 32,
    "lowIssues": 25
  },
  "siteInfo": {
    "sitemapFound": true,
    "robotsTxtFound": true,
    "sslValid": true,
    "sslExpiresAt": "2025-12-15T00:00:00Z"
  },
  "topIssues": [
    {
      "type": "MISSING_META_DESCRIPTION",
      "severity": "HIGH",
      "count": 12,
      "recommendation": "Add unique meta descriptions to affected pages"
    },
    {
      "type": "SLOW_PAGE_LOAD",
      "severity": "HIGH",
      "count": 5,
      "recommendation": "Optimize images and enable caching"
    }
  ],
  "processingTimeMs": 285000,
  "completedAt": "2025-01-08T10:15:00Z"
}
```

**External SEO Issue Types**:
| Category | Issue Types |
|----------|-------------|
| Technical | Missing sitemap, Broken links, Redirect chains, Duplicate content, Missing canonical |
| Content | Missing title, Missing meta description, Multiple H1, Missing H1, Thin content |
| Performance | Slow page load, Large images, No compression, No caching |
| Mobile | Not mobile-friendly, Small tap targets, Viewport issues |
| Security | Mixed content, Expired SSL, Missing security headers |
| Accessibility | Missing alt text, Low contrast, Missing form labels |

**Acceptance Criteria**:
- [x] External URLs crawled successfully
- [x] Respects robots.txt
- [x] Rate limiting to avoid overloading target site
- [x] All SEO checks performed
- [x] Core Web Vitals measured via PageSpeed API
- [x] Issues categorized and prioritized
- [x] Historical comparison available

**Implementation Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/external/controller/ExternalSeoController.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/ExternalSeoCrawlerService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/ExternalSeoAuditService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/ExternalSeoIssueService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/PageSpeedApiClient.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/dto/ExternalSeoAuditDto.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/dto/ExternalSeoIssueDto.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/dto/ExternalPageDto.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/entity/ExternalSeoAudit.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/entity/ExternalPage.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/entity/ExternalSeoIssue.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/repository/ExternalSeoAuditRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/repository/ExternalPageRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/repository/ExternalSeoIssueRepository.java`

---

### BE-345: Extended Social Platforms API

**Goal**: Implement connections for YouTube, TikTok, Pinterest, and Threads.

**APIs Implemented**:
| Endpoint | Method | Auth | Permission | Description |
|----------|--------|------|------------|-------------|
| /api/v1/organizations/{organizationId}/distribution/extended | GET | Required | DISTRIBUTION_READ | List extended accounts |
| /api/v1/organizations/{organizationId}/distribution/extended/connect/{platform} | POST | Required | DISTRIBUTION_WRITE | Connect platform |
| /api/v1/organizations/{organizationId}/distribution/extended/callback/{platform} | GET | Public | - | OAuth callback |
| /api/v1/organizations/{organizationId}/distribution/extended/{accountId} | GET | Required | DISTRIBUTION_READ | Get account details |
| /api/v1/organizations/{organizationId}/distribution/extended/{accountId}/disconnect | POST | Required | DISTRIBUTION_WRITE | Disconnect |
| /api/v1/organizations/{organizationId}/distribution/extended/{accountId}/refresh | POST | Required | DISTRIBUTION_WRITE | Refresh stats |

**Connect YouTube Request**:
```json
{
  "redirectUrl": "https://app.growlyt.site/oauth/callback/youtube",
  "scopes": ["youtube.upload", "youtube.readonly"]
}
```

**YouTube Connection Response (200 OK)**:
```json
{
  "id": "ext_social_abc123",
  "platform": "youtube",
  "accountName": "My Channel",
  "accountHandle": "@mychannel",
  "profileImageUrl": "https://yt3.ggpht.com/...",
  "isActive": true,
  "isVerified": true,
  "youtubeChannelId": "UC1234567890",
  "followerCount": 15000,
  "postCount": 250,
  "capabilities": {
    "canUploadVideo": true,
    "canPostCommunity": false,
    "canReadAnalytics": true
  },
  "connectedAt": "2025-01-08T10:00:00Z"
}
```

**Platform-Specific Capabilities**:
| Platform | Post Types | Analytics | Special Features |
|----------|-----------|-----------|------------------|
| YouTube | Video uploads, Shorts descriptions | Views, Subscribers, Watch time | Playlists, Thumbnails |
| TikTok | Video posts | Views, Likes, Shares | Sounds, Effects |
| Pinterest | Pins, Idea Pins | Impressions, Saves, Clicks | Boards, Rich Pins |
| Threads | Text posts, Image posts | Likes, Replies, Reposts | Quote posts |

**Acceptance Criteria**:
- [x] YouTube OAuth 2.0 connection works
- [x] TikTok OAuth connection works
- [x] Pinterest OAuth connection works
- [x] Threads OAuth connection works
- [x] Account stats refreshed
- [x] Token refresh handled

**Implementation Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/external/controller/ExtendedSocialController.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/ExtendedSocialService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/social/YouTubeClient.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/social/TikTokClient.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/social/PinterestClient.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/social/ThreadsClient.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/dto/ExtendedSocialAccountDto.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/entity/ExtendedSocialAccount.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/repository/ExtendedSocialAccountRepository.java`

---

### BE-346: Influencer Toolkit API

**Goal**: Implement influencer profile management, hashtag research, and content ideas.

**APIs Implemented**:
| Endpoint | Method | Auth | Permission | Description |
|----------|--------|------|------------|-------------|
| /api/v1/organizations/{organizationId}/influencer/profile | GET | Required | DISTRIBUTION_READ | Get influencer profile |
| /api/v1/organizations/{organizationId}/influencer/profile | PUT | Required | DISTRIBUTION_WRITE | Update profile |
| /api/v1/organizations/{organizationId}/influencer/hashtags | GET | Required | DISTRIBUTION_READ | Search hashtags |
| /api/v1/organizations/{organizationId}/influencer/hashtags/suggest | POST | Required | DISTRIBUTION_READ | Get hashtag suggestions |
| /api/v1/organizations/{organizationId}/influencer/trends | GET | Required | DISTRIBUTION_READ | Get trending topics |
| /api/v1/organizations/{organizationId}/influencer/ideas | GET | Required | DISTRIBUTION_READ | List content ideas |
| /api/v1/organizations/{organizationId}/influencer/ideas | POST | Required | DISTRIBUTION_WRITE | Generate content ideas |
| /api/v1/organizations/{organizationId}/influencer/ideas/{ideaId} | PUT | Required | DISTRIBUTION_WRITE | Update idea status |
| /api/v1/organizations/{organizationId}/influencer/analytics | GET | Required | DISTRIBUTION_READ | Get cross-platform analytics |

**Get Hashtag Suggestions Request**:
```json
{
  "content": "Tips for growing your social media presence in 2025",
  "platforms": ["instagram", "tiktok"],
  "niche": "social media marketing"
}
```

**Hashtag Suggestions Response (200 OK)**:
```json
{
  "suggestions": [
    {
      "hashtag": "#socialmediamarketing",
      "platform": "instagram",
      "postCount": 45000000,
      "avgEngagementRate": 3.2,
      "difficulty": "HIGH",
      "trending": false,
      "category": "marketing"
    },
    {
      "hashtag": "#growthhacks",
      "platform": "instagram",
      "postCount": 2500000,
      "avgEngagementRate": 4.1,
      "difficulty": "MEDIUM",
      "trending": true,
      "trendScore": 78,
      "category": "marketing"
    }
  ],
  "recommended": [
    "#socialmediamarketing",
    "#growthhacks",
    "#contentcreator",
    "#marketingtips",
    "#digitalmarketing"
  ],
  "hashtagSets": [
    {
      "name": "High Reach",
      "hashtags": ["#socialmediamarketing", "#digitalmarketing", "#marketing"]
    },
    {
      "name": "Trending Mix",
      "hashtags": ["#growthhacks", "#contentcreator", "#2025marketing"]
    },
    {
      "name": "Niche Specific",
      "hashtags": ["#socialmediastrategy", "#contentmarketing", "#brandgrowth"]
    }
  ]
}
```

**Generate Content Ideas Request**:
```json
{
  "niche": "social media marketing",
  "contentPillars": ["education", "behind-the-scenes", "tips"],
  "platforms": ["instagram", "tiktok", "youtube"],
  "count": 10
}
```

**Content Ideas Response (200 OK)**:
```json
{
  "ideas": [
    {
      "id": "idea_abc123",
      "title": "5 Instagram Mistakes Killing Your Engagement",
      "description": "Create a Reel breaking down common mistakes and how to fix them",
      "contentType": "REEL",
      "targetPlatforms": ["instagram", "tiktok"],
      "pillar": "education",
      "isTrending": true,
      "trendScore": 85,
      "relevanceScore": 92,
      "suggestedHashtags": ["#instagramtips", "#socialmediatips", "#reelsmarketing"],
      "suggestedCaption": "Are you making these mistakes? \n\nHere are 5 things killing your engagement...",
      "suggestedCta": "Save this for later and follow for more tips!",
      "source": "TREND_BASED"
    }
  ],
  "trends": [
    {
      "topic": "Instagram algorithm changes 2025",
      "platform": "instagram",
      "trendScore": 92,
      "relatedHashtags": ["#instagramupdate", "#algorithm2025"]
    }
  ]
}
```

**Get Trending Topics Response (200 OK)**:
```json
{
  "trends": {
    "instagram": [
      {
        "topic": "Carousel posts outperforming Reels",
        "volume": 125000,
        "velocity": 15,
        "trendScore": 88,
        "relatedHashtags": ["#carousels", "#instagramstrategy"],
        "firstSeenAt": "2025-01-07T08:00:00Z",
        "isActive": true
      }
    ],
    "tiktok": [
      {
        "topic": "UGC creator tips",
        "volume": 890000,
        "velocity": 25,
        "trendScore": 95,
        "relatedHashtags": ["#ugccreator", "#ugctips"],
        "isActive": true
      }
    ]
  },
  "crossPlatform": [
    {
      "topic": "AI content creation tools",
      "platforms": ["instagram", "tiktok", "youtube"],
      "combinedTrendScore": 91
    }
  ]
}
```

**Acceptance Criteria**:
- [x] Influencer profile management
- [x] Hashtag research with difficulty scoring
- [x] Trending topics across platforms
- [x] AI-powered content idea generation
- [x] Cross-platform analytics aggregation
- [x] Content pillar tracking

**Implementation Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/external/controller/InfluencerController.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/InfluencerService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/HashtagResearchService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/TrendingTopicsService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/ContentIdeaService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/dto/InfluencerProfileDto.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/dto/HashtagResearchDto.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/dto/ContentIdeaDto.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/entity/InfluencerProfile.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/entity/HashtagResearch.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/entity/TrendingTopic.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/entity/ContentIdea.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/repository/InfluencerProfileRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/repository/HashtagResearchRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/repository/TrendingTopicRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/repository/ContentIdeaRepository.java`

---

### BE-347: Embeddable Forms API

**Goal**: Implement embeddable lead capture forms for external websites.

**APIs Implemented**:
| Endpoint | Method | Auth | Permission | Description |
|----------|--------|------|------------|-------------|
| /api/v1/organizations/{organizationId}/external/forms | GET | Required | LEAD_READ | List forms |
| /api/v1/organizations/{organizationId}/external/forms | POST | Required | LEAD_WRITE | Create form |
| /api/v1/organizations/{organizationId}/external/forms/{formId} | GET | Required | LEAD_READ | Get form details |
| /api/v1/organizations/{organizationId}/external/forms/{formId} | PUT | Required | LEAD_WRITE | Update form |
| /api/v1/organizations/{organizationId}/external/forms/{formId} | DELETE | Required | LEAD_WRITE | Delete form |
| /api/v1/organizations/{organizationId}/external/forms/{formId}/embed-code | GET | Required | LEAD_READ | Get embed code |
| /api/v1/organizations/{organizationId}/external/forms/{formId}/preview | GET | Required | LEAD_READ | Preview form |
| /api/v1/embed/form/{formId} | POST | Public | - | Submit form (public) |
| /api/v1/embed/form/{formId}/script.js | GET | Public | - | Get form script |

**Create Embed Form Request**:
```json
{
  "name": "Newsletter Signup",
  "formType": "NEWSLETTER",
  "externalSiteId": "ext_site_abc123",
  "fields": [
    {
      "name": "email",
      "type": "email",
      "label": "Email Address",
      "required": true,
      "placeholder": "Enter your email"
    },
    {
      "name": "firstName",
      "type": "text",
      "label": "First Name",
      "required": false
    }
  ],
  "styling": {
    "theme": "light",
    "primaryColor": "#4F46E5",
    "borderRadius": "8px",
    "fontFamily": "Inter, sans-serif"
  },
  "settings": {
    "submitButtonText": "Subscribe",
    "successMessage": "Thanks for subscribing!",
    "redirectUrl": null,
    "honeypot": true,
    "recaptcha": false
  },
  "allowedDomains": ["myblog.com", "www.myblog.com"],
  "webhookUrl": "https://myblog.com/webhook/newsletter"
}
```

**Embed Code Response (200 OK)**:
```json
{
  "formId": "form_abc123",
  "embedCode": {
    "html": "<div id=\"growlyt-form-abc123\"></div>",
    "script": "<script src=\"https://embed.growlyt.site/forms/form_abc123/script.js\" async></script>",
    "combined": "<div id=\"growlyt-form-abc123\"></div><script src=\"https://embed.growlyt.site/forms/form_abc123/script.js\" async></script>"
  },
  "iframeEmbed": {
    "url": "https://embed.growlyt.site/forms/form_abc123",
    "html": "<iframe src=\"https://embed.growlyt.site/forms/form_abc123\" width=\"100%\" height=\"300\" frameborder=\"0\"></iframe>"
  }
}
```

**Form Submission (Public Endpoint) Request**:
```json
{
  "email": "user@example.com",
  "firstName": "John",
  "_honeypot": "",
  "_sourceUrl": "https://myblog.com/blog/article",
  "_referrer": "https://google.com"
}
```

**Form Submission Response (200 OK)**:
```json
{
  "success": true,
  "message": "Thanks for subscribing!",
  "leadId": "ext_lead_abc123"
}
```

**Acceptance Criteria**:
- [x] Embed forms created with custom fields
- [x] JavaScript embed code generated
- [x] iFrame embed option available
- [x] Domain allowlist enforced
- [x] Honeypot spam protection
- [x] Form submissions captured
- [x] Webhook notifications sent
- [x] Leads synced to main system

**Implementation Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/external/controller/EmbedFormController.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/controller/EmbedFormPublicController.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/EmbedFormService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/ExternalLeadService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/dto/EmbedFormDto.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/dto/ExternalLeadDto.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/entity/EmbedForm.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/entity/ExternalLead.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/repository/EmbedFormRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/repository/ExternalLeadRepository.java`

---

## Frontend Stories

---

### UNIFIED DESIGN MANDATE FOR ALL FE STORIES

```
+-------------------------------------------------------------------------+
|                                                                          |
|   WARNING: UNIFIED DESIGN IS MANDATORY FOR ALL FRONTEND STORIES          |
|                                                                          |
|   Before implementing ANY FE story, re-read:                             |
|   - "CRITICAL IMPLEMENTATION RULES" section at top of document           |
|   - "Route Structure (FINAL)" section                                    |
|   - "Developer Checklist Before Submitting PR" section                   |
|                                                                          |
+-------------------------------------------------------------------------+
```

> **MANDATORY - Unified Experience Implementation**
>
> The stories FE-340 through FE-345 were originally written for a SEPARATE external sites experience.
> Per the "Unified Experience Architecture" section, these should be implemented as PART OF the
> unified `/sites` dashboard (FE-347) rather than as separate `/external-sites/*` pages.
>
> The functionality described in FE-340-FE-345 still applies - the components and features are
> still needed. But they should be integrated into the unified experience, NOT as parallel pages.
>
> **IMPLEMENTATION MAPPING:**
> | Original Intent | CORRECT Implementation |
> |-----------------|----------------------|
> | FE-340's `/external-sites/page.tsx` | Merge into unified `/sites/page.tsx` (FE-347) |
> | FE-342's `/external-sites/[siteId]/seo/page.tsx` | Add site selector to `/seo` page (FE-349) |
> | FE-343's Social Hub | Already unified, ensure site context works |
> | FE-344's Influencer Toolkit | Standalone feature, no site-specific concerns |
> | FE-345's Form Builder | Works with external sites, no separate page needed |
>
> **All external site components must work within unified pages, NOT as parallel pages.**

---

### FE-340: External Sites Dashboard

**Goal**: Create dashboard for managing external websites.

> **UNIFIED EXPERIENCE UPDATE - CRITICAL**
>
> This story's functionality is now part of the unified `/sites` dashboard (FE-347).
>
> **DO NOT CREATE:**
> - `/external-sites/page.tsx`
> - `ExternalSitesDashboard.tsx` (separate from unified)
> - `ExternalSiteCard.tsx` (separate from `UnifiedSiteCard.tsx`)
>
> **INSTEAD:**
> - Build `AddSiteModal.tsx` that works within `/sites` page
> - Build `CmsConnectionWizard.tsx` as reusable component
> - Build `SiteSettingsModal.tsx` that works for both site types
> - Use `UnifiedSiteCard.tsx` from FE-347 for ALL site cards

**Wireframe**:
```
+------------------------------------------------------------------+
| External Sites                                      [+ Add Site]  |
+------------------------------------------------------------------+
| You have 3 external sites connected                               |
+------------------------------------------------------------------+
|                                                                    |
| +-----------------------------+ +-----------------------------+   |
| | [WP Icon] My WordPress Blog | | [Wix Icon] Company Website  |   |
| | myblog.com                  | | company.wixsite.com         |   |
| | CMS: Connected              | | CMS: Not Connected          |   |
| | SEO Score: 78/100           | | SEO Score: --               |   |
| | Last Crawl: 2 hours ago     | | Last Crawl: Never           |   |
| | [View] [Audit] [Settings]   | | [Connect CMS] [Audit]       |   |
| +-----------------------------+ +-----------------------------+   |
|                                                                    |
| +-----------------------------+                                   |
| | [Shopify Icon] My Store     |                                   |
| | mystore.myshopify.com       |                                   |
| | CMS: Connected              |                                   |
| | SEO Score: 65/100           |                                   |
| | Last Publish: 1 day ago     |                                   |
| | [View] [Audit] [Settings]   |                                   |
| +-----------------------------+                                   |
|                                                                    |
+------------------------------------------------------------------+
```

**Components**:
- `ExternalSiteCard` - Site summary with actions
- `AddSiteModal` - Register new external site
- `CmsConnectionWizard` - Connect CMS with OAuth/API key
- `SiteSettingsModal` - Configure site settings

**Acceptance Criteria**:
- [x] List all external sites
- [x] Show connection status
- [x] Show SEO score if audited
- [x] Quick actions available
- [x] Add new site flow works

**UNIFIED DESIGN Acceptance Criteria** (MANDATORY):
- [ ] Works for both Growlyt and External sites (via UnifiedSiteCard)
- [ ] Uses unified component (not separate ExternalSiteCard)
- [ ] Appears in unified `/sites` dashboard (not separate `/external-sites` page)
- [ ] Same fields/layout for both site types
- [ ] Hosting type badge visible on cards ([G] for Growlyt, [WP]/[Shopify]/etc for external)

**Implementation Files** (CORRECTED for Unified Design):
- `/growlyt-frontend/src/components/sites/AddExternalSiteModal.tsx` (NOT in /external/ folder)
- `/growlyt-frontend/src/components/sites/CmsConnectionWizard.tsx`
- `/growlyt-frontend/src/components/sites/SiteSettingsModal.tsx` (works for both types)
- `/growlyt-frontend/src/lib/api/external-sites.ts`

**FORBIDDEN Files** (DO NOT CREATE):
- `/growlyt-frontend/src/app/external-sites/page.tsx`
- `/growlyt-frontend/src/components/external/ExternalSitesDashboard.tsx`
- `/growlyt-frontend/src/components/external/ExternalSiteCard.tsx`
- `/growlyt-frontend/src/lib/stores/external-sites-store.ts` (use unified-sites-store instead)

---

### FE-341: CMS Connection Manager

**Goal**: Create interface for managing CMS connections with OAuth flows.

**Wireframe**:
```
+------------------------------------------------------------------+
| Connect CMS - myblog.com                                          |
+------------------------------------------------------------------+
|                                                                    |
| Select Connection Method:                                          |
|                                                                    |
| +------------------------+ +------------------------+             |
| | [WP Icon]              | | [Key Icon]             |             |
| | Application Password   | | REST API Key           |             |
| | Recommended            | | For custom setups      |             |
| | (o)                    | | ( )                    |             |
| +------------------------+ +------------------------+             |
|                                                                    |
| Application Password Setup:                                        |
| +----------------------------------------------------------------+|
| | 1. Go to Users > Profile in WordPress admin                    ||
| | 2. Scroll to "Application Passwords"                           ||
| | 3. Enter "Growlyt" as the application name                     ||
| | 4. Click "Add New Application Password"                        ||
| | 5. Copy the password below                                     ||
| +----------------------------------------------------------------+|
|                                                                    |
| Username: [admin_______________]                                   |
| Password: [________________________] (paste app password)          |
|                                                                    |
| [Test Connection]                               [Cancel] [Connect] |
|                                                                    |
+------------------------------------------------------------------+
```

**Acceptance Criteria**:
- [x] WordPress Application Password flow works
- [x] Wix OAuth popup flow works
- [x] Shopify OAuth flow works
- [x] Connection test before saving
- [x] Clear error messages

**Implementation Files**:
- `/growlyt-frontend/src/components/external/CmsConnectionManager.tsx`
- `/growlyt-frontend/src/components/external/WordPressConnect.tsx`
- `/growlyt-frontend/src/components/external/WixConnect.tsx`
- `/growlyt-frontend/src/components/external/ShopifyConnect.tsx`
- `/growlyt-frontend/src/components/external/ConnectionTestResult.tsx`

---

### FE-342: External SEO Audit

**Goal**: Create SEO audit interface for external websites.

> **UNIFIED EXPERIENCE UPDATE - CRITICAL**
>
> This story's functionality should be integrated into the existing `/seo` page (FE-349).
>
> **DO NOT CREATE:**
> - `/external-sites/[siteId]/seo/page.tsx`
> - `ExternalSeoAudit.tsx` (separate component)
> - `ExternalSeoScoreCard.tsx`
> - `ExternalSeoIssuesList.tsx`
>
> **INSTEAD:**
> - Use the existing `/seo` page with site selector
> - Extend existing `SeoAuditCard` to work with both audit types
> - Extend existing `SeoIssuesList` to show issues from any site
> - Use same scoring visualization for both site types

**Wireframe**:
```
+------------------------------------------------------------------+
| SEO Audit - myblog.com                           [Run New Audit]  |
+------------------------------------------------------------------+
|                                                                    |
| Overall Score                                                      |
| +----------------------------------------------------------------+|
| |     +---------------+                                          ||
| |     |      72       |     Last audit: 2 hours ago              ||
| |     |     /100      |     45 pages crawled                     ||
| |     +---------------+     67 issues found                      ||
| +----------------------------------------------------------------+|
|                                                                    |
| Score Breakdown                                                    |
| +----------------------------------------------------------------+|
| | Technical    [=============---] 78                             ||
| | Content      [===========-----] 68                             ||
| | Performance  [==========------] 65                             ||
| | Mobile       [==============--] 82                             ||
| | Security     [================] 90                             ||
| | Accessibility[========--------] 58                             ||
| +----------------------------------------------------------------+|
|                                                                    |
| Issues by Severity                                                 |
| +----------------------------------------------------------------+|
| | Critical: 2  | High: 8  | Medium: 32  | Low: 25               ||
| +----------------------------------------------------------------+|
|                                                                    |
| Top Issues                                                         |
| +----------------------------------------------------------------+|
| | [!] Missing meta descriptions (12 pages)          HIGH  [View] ||
| | [!] Slow page load > 3s (5 pages)                 HIGH  [View] ||
| | [X] SSL certificate expires in 30 days        CRITICAL  [View] ||
| | [~] Images missing alt text (45 images)          MED   [View] ||
| +----------------------------------------------------------------+|
|                                                                    |
+------------------------------------------------------------------+
```

**Acceptance Criteria**:
- [x] Audit results displayed clearly
- [x] Score breakdown by category
- [x] Issues listed by severity
- [x] Issue drill-down available
- [x] Comparison with previous audits
- [x] Export report option

**UNIFIED DESIGN Acceptance Criteria** (MANDATORY):
- [ ] Works for both Growlyt and External site audits
- [ ] Uses same scoring visualization component for both types
- [ ] Appears in existing `/seo` page with site selector (not separate page)
- [ ] Same issue types and severity badges for both site types
- [ ] Site selector dropdown shows all sites (Growlyt + External)

**Implementation Files** (CORRECTED for Unified Design):
- `/growlyt-frontend/src/app/seo/page.tsx` (MODIFY existing, add site selector)
- `/growlyt-frontend/src/components/seo/SeoAuditCard.tsx` (EXTEND to handle both types)
- `/growlyt-frontend/src/components/seo/SeoIssuesList.tsx` (EXTEND to handle both types)
- `/growlyt-frontend/src/lib/api/external-seo.ts` (API client for external audits)

**FORBIDDEN Files** (DO NOT CREATE):
- `/growlyt-frontend/src/app/external-sites/[siteId]/seo/page.tsx`
- `/growlyt-frontend/src/components/external/ExternalSeoAudit.tsx`
- `/growlyt-frontend/src/components/external/ExternalSeoScoreCard.tsx`
- `/growlyt-frontend/src/components/external/ExternalSeoIssuesList.tsx`
- `/growlyt-frontend/src/components/external/ExternalPagesList.tsx`

---

### FE-343: Social Publishing Hub

**Goal**: Create unified social publishing interface with all platforms.

> **UNIFIED EXPERIENCE NOTE**
>
> This story is already designed as a unified experience. Ensure:
> - Site selector allows choosing content source from ANY site (Growlyt or External)
> - Posts can be created from external site articles (via externalPageId reference)
> - Same social platforms available for all site types
> - Analytics show social performance for all sites combined or filtered

**Wireframe**:
```
+------------------------------------------------------------------+
| Social Publishing Hub                              [Create Post]  |
+------------------------------------------------------------------+
| Connected Accounts:                                                |
| [FB] [IG] [X] [LI] [YT] [TikTok] [Pinterest] [+ Connect]          |
+------------------------------------------------------------------+
|                                                                    |
| Upcoming Posts                                                     |
| +----------------------------------------------------------------+|
| | Today                                                          ||
| | +----------------------------------------------------------+  ||
| | | 10:00 AM  [IG] [FB]  "5 Tips for..."       [Edit] [View]  |  ||
| | | 2:00 PM   [LI]       "Announcing our..."  [Edit] [View]  |  ||
| | +----------------------------------------------------------+  ||
| |                                                                ||
| | Tomorrow                                                       ||
| | +----------------------------------------------------------+  ||
| | | 9:00 AM   [X] [TikTok] "Quick tip..."     [Edit] [View]  |  ||
| | +----------------------------------------------------------+  ||
| +----------------------------------------------------------------+|
|                                                                    |
| Calendar View                                                      |
| +----------------------------------------------------------------+|
| |  Mon    Tue    Wed    Thu    Fri    Sat    Sun               ||
| | +----+ +----+ +----+ +----+ +----+ +----+ +----+             ||
| | | 2  | | 3  | | 4  | | 5  | | 6  | | 7  | | 8  |             ||
| | |[IG]| |    | |[X] | |[LI]| |    | |    | |    |             ||
| | |[FB]| |    | |    | |    | |    | |    | |    |             ||
| | +----+ +----+ +----+ +----+ +----+ +----+ +----+             ||
| +----------------------------------------------------------------+|
|                                                                    |
+------------------------------------------------------------------+
```

**Acceptance Criteria**:
- [x] All connected platforms shown
- [x] Cross-platform posting
- [x] Calendar view with drag-drop
- [x] Post preview per platform
- [x] Optimal time suggestions

**UNIFIED DESIGN Acceptance Criteria** (MANDATORY):
- [ ] Works with content from both Growlyt and External sites
- [ ] Site selector in Create Post modal for content source
- [ ] Same platforms available regardless of content source
- [ ] Analytics aggregated across all sites when "All Sites" selected

**Implementation Files**:
- `/growlyt-frontend/src/app/social/hub/page.tsx`
- `/growlyt-frontend/src/components/social/SocialPublishingHub.tsx`
- `/growlyt-frontend/src/components/social/ConnectedAccountsBar.tsx`
- `/growlyt-frontend/src/components/social/UpcomingPostsList.tsx`
- `/growlyt-frontend/src/components/social/SocialCalendarView.tsx`
- `/growlyt-frontend/src/components/social/CreatePostModal.tsx`

---

### FE-344: Influencer Toolkit

**Goal**: Create influencer dashboard with content ideas and hashtag research.

**Wireframe**:
```
+------------------------------------------------------------------+
| Influencer Toolkit                                                 |
+------------------------------------------------------------------+
| Profile: @johndoe | Niche: Marketing | 15K followers              |
+------------------------------------------------------------------+
|                                                                    |
| +---------------------------+ +---------------------------+       |
| | Trending Now              | | Content Ideas             |       |
| | +-------------------------+ | +-------------------------+|       |
| | | #AImarketing    [Hot!] | | | [Reel] 5 IG Mistakes   ||       |
| | | #ContentCreator        | | | [Carousel] 2025 Trends ||       |
| | | #UGCTips       [Hot!]  | | | [Short] Quick Tips     ||       |
| | | #BrandDeals            | | |                        ||       |
| | +-------------------------+ | [Generate More]          |       |
| +---------------------------+ +---------------------------+       |
|                                                                    |
| Hashtag Research                                                   |
| +----------------------------------------------------------------+|
| | Search: [marketing tips___________] [Search]                   ||
| |                                                                ||
| | Results:                                                       ||
| | | Hashtag              | Posts    | Engagement | Difficulty   ||
| | | #marketingtips       | 12.5M    | 3.2%       | High         ||
| | | #marketingdigital    | 8.2M     | 2.8%       | High         ||
| | | #marketingonline     | 4.1M     | 3.5%       | Medium       ||
| | | #marketingstrategy   | 2.8M     | 4.1%       | Medium       ||
| +----------------------------------------------------------------+|
|                                                                    |
| Performance This Week                                              |
| +----------------------------------------------------------------+|
| | Followers: +245 (+1.6%)  | Engagement: 4.2% | Reach: 45K      ||
| +----------------------------------------------------------------+|
|                                                                    |
+------------------------------------------------------------------+
```

**Acceptance Criteria**:
- [x] Profile overview with stats
- [x] Trending topics displayed
- [x] Content ideas generated
- [x] Hashtag research functional
- [x] Cross-platform analytics

**Implementation Files**:
- `/growlyt-frontend/src/app/influencer/page.tsx`
- `/growlyt-frontend/src/components/influencer/InfluencerDashboard.tsx`
- `/growlyt-frontend/src/components/influencer/TrendingTopics.tsx`
- `/growlyt-frontend/src/components/influencer/ContentIdeas.tsx`
- `/growlyt-frontend/src/components/influencer/HashtagResearch.tsx`
- `/growlyt-frontend/src/components/influencer/PerformanceMetrics.tsx`
- `/growlyt-frontend/src/lib/api/influencer.ts`
- `/growlyt-frontend/src/lib/stores/influencer-store.ts`

---

### FE-345: Embed Form Builder

**Goal**: Create drag-and-drop form builder for embeddable forms.

> **UNIFIED EXPERIENCE NOTE**
>
> Embed forms work primarily with external sites, but leads captured flow into the unified
> lead management system. Ensure:
> - Forms can be associated with ANY site (external or Growlyt) via site selector
> - Leads captured appear in unified `/leads` page with "Source Site" column
> - Same lead scoring rules applied regardless of form source
> - Form analytics visible in unified analytics dashboard

**Wireframe**:
```
+------------------------------------------------------------------+
| Embed Form Builder                                    [Save Form] |
+------------------------------------------------------------------+
| Form Name: [Newsletter Signup____________]                         |
+------------------------------------------------------------------+
|                                                                    |
| +--------------------+ +-------------------------------------+    |
| | Fields             | | Preview                             |    |
| | +----------------+ | | +----------------------------------+|    |
| | | [Drag] Email   | | | |    Newsletter Signup            ||    |
| | | [Drag] Name    | | | |                                  ||    |
| | | [Drag] Phone   | | | | Email *                          ||    |
| | | [Drag] Company | | | | [____________________________]  ||    |
| | | [Drag] Message | | | |                                  ||    |
| | | [Drag] Select  | | | | First Name                       ||    |
| | | [Drag] Checkbox| | | | [____________________________]  ||    |
| | +----------------+ | | |                                  ||    |
| |                    | | |        [Subscribe]               ||    |
| | + Add Custom Field | | |                                  ||    |
| +--------------------+ | +----------------------------------+|    |
|                        |                                      |    |
| Styling                | Embed Code                           |    |
| +--------------------+ | +----------------------------------+ |    |
| | Theme: [Light v]   | | | <div id="growlyt-form-abc">     | |    |
| | Primary: [#4F46E5] | | | </div>                           | |    |
| | Border: [8px____]  | | | <script src="..."></script>      | |    |
| +--------------------+ | | [Copy Code]                      | |    |
|                        | +----------------------------------+ |    |
+------------------------------------------------------------------+
```

**Acceptance Criteria**:
- [x] Drag-and-drop field builder
- [x] Custom field types supported
- [x] Real-time preview
- [x] Styling customization
- [x] Embed code generation
- [x] Domain allowlist configuration

**UNIFIED DESIGN Acceptance Criteria** (MANDATORY):
- [ ] Site selector allows associating form with any site (Growlyt or External)
- [ ] Leads from forms appear in unified `/leads` page
- [ ] Same lead scoring applied to form submissions
- [ ] Form analytics visible in unified analytics with site filter

**Implementation Files**:
- `/growlyt-frontend/src/app/forms/embed/page.tsx`
- `/growlyt-frontend/src/app/forms/embed/[formId]/page.tsx`
- `/growlyt-frontend/src/components/forms/EmbedFormBuilder.tsx`
- `/growlyt-frontend/src/components/forms/FormFieldPalette.tsx`
- `/growlyt-frontend/src/components/forms/FormPreview.tsx`
- `/growlyt-frontend/src/components/forms/FormStyling.tsx`
- `/growlyt-frontend/src/components/forms/EmbedCodePanel.tsx`
- `/growlyt-frontend/src/lib/api/embed-forms.ts`

---

## Integration Stories

### INT-160: WordPress REST API Integration

**Goal**: Complete WordPress REST API integration with Application Passwords.

**Integration Points**:
- Application Password authentication
- Posts, Pages, Media endpoints
- Categories, Tags sync
- Featured image upload

**WordPress API Endpoints Used**:
```
POST /wp-json/wp/v2/posts          - Create post
PUT  /wp-json/wp/v2/posts/{id}     - Update post
GET  /wp-json/wp/v2/posts/{id}     - Get post
DELETE /wp-json/wp/v2/posts/{id}   - Delete post
POST /wp-json/wp/v2/media          - Upload media
GET  /wp-json/wp/v2/categories     - List categories
GET  /wp-json/wp/v2/tags           - List tags
```

**Acceptance Criteria**:
- [x] Application Password auth works
- [x] Posts published successfully
- [x] Pages published successfully
- [x] Media uploaded and attached
- [x] Categories/tags synced
- [x] Error handling for API failures

**Implementation Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/cms/WordPressClient.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/integration/CmsIntegrationService.java`

**Test Files**:
- `/growlyt-backend/src/test/java/com/growlyt/integration/external/CmsIntegrationServiceTest.java`

---

### INT-161: Wix Headless CMS Integration

**Goal**: Complete Wix API integration with OAuth 2.0.

**Integration Points**:
- OAuth 2.0 flow with token refresh
- Blog posts via Wix CMS API
- Media upload via Wix Media Manager
- Site pages (if applicable)

**Wix API Endpoints Used**:
```
POST /oauth/access                  - Get access token
POST /wix-data/v2/items             - Create CMS item
PUT  /wix-data/v2/items/{id}        - Update CMS item
POST /site-media/v1/files/upload    - Upload media
```

**Acceptance Criteria**:
- [x] OAuth flow completes
- [x] Token refresh works
- [x] Blog posts created
- [x] Media uploaded
- [x] Error handling

**Implementation Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/cms/WixClient.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/integration/CmsIntegrationService.java`

**Test Files**:
- `/growlyt-backend/src/test/java/com/growlyt/integration/external/CmsIntegrationServiceTest.java`

---

### INT-162: Shopify Content API Integration

**Goal**: Complete Shopify integration for blog articles.

**Integration Points**:
- OAuth 2.0 or Private App API key
- Blog articles via Admin API (REST or GraphQL)
- Pages management
- Asset upload

**Note**: Shopify is transitioning to GraphQL-only for new apps as of April 2025. Implementation should support both REST (legacy) and GraphQL (recommended).

**Acceptance Criteria**:
- [x] OAuth/API key auth works
- [x] Blog articles created
- [x] Pages created
- [x] GraphQL mutations work
- [x] REST fallback for older stores

**Implementation Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/cms/ShopifyClient.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/integration/CmsIntegrationService.java`

**Test Files**:
- `/growlyt-backend/src/test/java/com/growlyt/integration/external/CmsIntegrationServiceTest.java`

---

### INT-163: Extended Social Platform OAuth

**Goal**: Implement OAuth for YouTube, TikTok, Pinterest.

**Platform OAuth Scopes**:

**YouTube (Google OAuth)**:
```
https://www.googleapis.com/auth/youtube.upload
https://www.googleapis.com/auth/youtube.readonly
https://www.googleapis.com/auth/yt-analytics.readonly
```

**TikTok**:
```
user.info.basic
video.list
video.upload
```

**Pinterest**:
```
boards:read
boards:write
pins:read
pins:write
```

**Acceptance Criteria**:
- [x] YouTube OAuth works
- [x] TikTok OAuth works
- [x] Pinterest OAuth works
- [x] Token refresh for all platforms
- [x] Account stats retrieved

**Implementation Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/integration/ExtendedSocialOAuthService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/social/YouTubeClient.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/social/TikTokClient.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/social/PinterestClient.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/social/ThreadsClient.java`

**Test Files**:
- `/growlyt-backend/src/test/java/com/growlyt/integration/external/ExtendedSocialOAuthServiceTest.java`

---

### INT-164: External SEO Crawler Integration

**Goal**: Wire up external site crawler with PageSpeed API.

**Integration Points**:
- HTTP client for crawling
- robots.txt parser
- Sitemap XML parser
- PageSpeed Insights API for Core Web Vitals
- Structured data parser

**PageSpeed API**:
```
GET https://www.googleapis.com/pagespeedonline/v5/runPagespeed
?url={url}
&strategy={desktop|mobile}
&category=PERFORMANCE,ACCESSIBILITY,SEO,BEST_PRACTICES
```

**Acceptance Criteria**:
- [x] Crawler respects robots.txt
- [x] Rate limiting enforced
- [x] PageSpeed API integrated
- [x] Core Web Vitals retrieved
- [x] Structured data detected

**Implementation Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/integration/PageSpeedIntegrationService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/ExternalSeoCrawlerService.java`

**Test Files**:
- `/growlyt-backend/src/test/java/com/growlyt/integration/external/PageSpeedIntegrationServiceTest.java`

---

### INT-165: Embed Form JavaScript Widget

**Goal**: Create lightweight JavaScript widget for embed forms.

**Widget Features**:
- Standalone JavaScript file
- No jQuery dependency
- CSS-in-JS styling
- XHR form submission
- Domain validation
- Spam protection

**Widget API**:
```javascript
// Auto-initialization
<div id="growlyt-form-{formId}"></div>
<script src="https://embed.growlyt.site/forms/{formId}/script.js" async></script>

// Manual initialization
GrowlytForm.init({
  formId: 'abc123',
  container: '#my-container',
  onSuccess: (data) => { ... },
  onError: (error) => { ... }
});
```

**Acceptance Criteria**:
- [x] Widget loads asynchronously
- [x] Form renders correctly
- [x] Submission works cross-origin
- [x] Domain validation enforced
- [x] Callbacks work
- [x] Mobile responsive

**Implementation Files**:
- `/growlyt-backend/src/main/resources/static/embed/growlyt-embed.js`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/EmbedFormService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/controller/EmbedFormController.java`

---

## QA Stories

### QA-160: External Integration Test Suite

**Goal**: Comprehensive test coverage for external integration module.

> **UNIFIED DESIGN TEST REQUIREMENTS**
>
> Tests MUST verify:
> - NO `/external-sites/*` routes exist in the application
> - Same components render both Growlyt and External site data
> - Site selector works on all feature pages (SEO, Leads, Content, etc.)
> - Same scoring algorithms produce same results for both site types
> - Unified API endpoints return both site types when `hostingType=ALL`

**Test Types**:
- [x] Unit Tests (BE - JUnit 5)
- [x] Unit Tests (FE - Vitest)
- [x] Integration Tests (Testcontainers)
- [x] E2E Tests (Playwright)
- [x] API Contract Tests

**Test Cases**:
| ID | Type | Scenario | Expected Result | Priority |
|----|------|----------|-----------------|----------|
| TC-160 | E2E | Register external site | Site registered with CMS detection | P0 |
| TC-161 | E2E | Connect WordPress CMS | Connection established | P0 |
| TC-162 | E2E | Publish to WordPress | Content published successfully | P0 |
| TC-163 | E2E | Run external SEO audit | Audit completes with issues | P0 |
| TC-164 | E2E | Connect YouTube account | OAuth completes | P0 |
| TC-165 | E2E | Create embed form | Form created with embed code | P0 |
| TC-166 | E2E | Submit embed form | Lead captured | P0 |
| TC-167 | Integration | WordPress API calls | Correct request/response | P1 |
| TC-168 | Integration | Wix OAuth flow | Token exchange works | P1 |
| TC-169 | Integration | External crawler | Pages crawled correctly | P1 |
| TC-170 | Unit | CMS detection | Correct CMS identified | P0 |
| TC-171 | Unit | Hashtag research | Suggestions generated | P1 |
| TC-172 | Unit | Content idea generation | Ideas match niche | P1 |
| TC-173 | E2E | Influencer dashboard | Stats displayed correctly | P1 |
| TC-174 | E2E | Social calendar | Posts scheduled correctly | P1 |
| **UNIFIED DESIGN TESTS** | | | | |
| TC-175 | E2E | Unified /sites page | Shows both Growlyt and External sites | P0 |
| TC-176 | E2E | Site filter tabs | All/Growlyt/External filters work | P0 |
| TC-177 | E2E | Site selector on /seo | Filters audits by selected site | P0 |
| TC-178 | E2E | Site selector on /leads | Filters leads by source site | P0 |
| TC-179 | E2E | UnifiedSiteCard | Same component renders both types | P0 |
| TC-180 | E2E | No /external-sites route | 404 for /external-sites/* | P0 |
| TC-181 | Integration | Unified API | /sites returns both types | P0 |
| TC-182 | Unit | Same scoring | External audits use same scoring algorithm | P0 |

**Test Mock Servers**:
- Mock WordPress REST API server
- Mock Wix OAuth server
- Mock Shopify GraphQL server
- Mock external site for crawling

**Acceptance Criteria**:
- [x] 80% code coverage
- [x] All P0 tests passing
- [x] OAuth flows mocked correctly
- [x] External APIs mocked
- [x] Crawler tests use mock sites

**Test Files**:
- `/growlyt-backend/src/test/java/com/growlyt/unit/external/ExternalSiteServiceTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/unit/external/CmsConnectionServiceTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/unit/external/CmsPublishServiceTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/unit/external/ExternalSeoCrawlerServiceTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/unit/external/InfluencerServiceTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/unit/external/EmbedFormServiceTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/integration/external/WordPressClientTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/integration/external/WixClientTest.java`
- `/growlyt-frontend/src/components/external/__tests__/ExternalSiteCard.test.tsx`
- `/growlyt-frontend/src/components/influencer/__tests__/HashtagResearch.test.tsx`

---

## API Reference Summary

### MOD-17 APIs

All APIs follow the organization-scoped pattern: `/api/v1/organizations/{organizationId}/...`

| Endpoint | Method | Permission | Description |
|----------|--------|------------|-------------|
| .../external/sites | GET | EXTERNAL_READ | List external sites |
| .../external/sites | POST | EXTERNAL_WRITE | Register external site |
| .../external/sites/{siteId} | GET | EXTERNAL_READ | Get site details |
| .../external/sites/{siteId} | PUT | EXTERNAL_WRITE | Update site |
| .../external/sites/{siteId} | DELETE | EXTERNAL_WRITE | Remove site |
| .../external/sites/{siteId}/detect | POST | EXTERNAL_WRITE | Detect CMS |
| .../external/cms/{siteId}/connect | POST | EXTERNAL_WRITE | Connect CMS |
| .../external/cms/{siteId}/disconnect | POST | EXTERNAL_WRITE | Disconnect CMS |
| .../external/publish | POST | EXTERNAL_WRITE | Publish to CMS |
| .../external/publish/schedule | POST | EXTERNAL_WRITE | Schedule publish |
| .../external/seo/audit | POST | SEO_WRITE | Start audit |
| .../external/seo/audit/{auditId} | GET | SEO_READ | Get audit |
| .../external/seo/issues | GET | SEO_READ | List issues |
| .../external/seo/pages | GET | SEO_READ | List pages |
| .../distribution/extended | GET | DISTRIBUTION_READ | Extended accounts |
| .../distribution/extended/connect/{platform} | POST | DISTRIBUTION_WRITE | Connect platform |
| .../influencer/profile | GET | DISTRIBUTION_READ | Get profile |
| .../influencer/hashtags | GET | DISTRIBUTION_READ | Search hashtags |
| .../influencer/trends | GET | DISTRIBUTION_READ | Get trends |
| .../influencer/ideas | GET | DISTRIBUTION_READ | List ideas |
| .../influencer/ideas | POST | DISTRIBUTION_WRITE | Generate ideas |
| .../external/forms | GET | LEAD_READ | List forms |
| .../external/forms | POST | LEAD_WRITE | Create form |
| .../external/forms/{formId}/embed-code | GET | LEAD_READ | Get embed code |
| /api/v1/embed/form/{formId} | POST | Public | Submit form |

---

## Database Schema Summary

### MOD-17 Tables
- `external_sites` - External website registrations
- `cms_connections` - CMS OAuth/API credentials
- `external_seo_audits` - SEO audit records
- `external_pages` - Crawled page data
- `external_seo_issues` - Detected SEO issues
- `extended_social_accounts` - YouTube, TikTok, Pinterest, Threads
- `influencer_profiles` - Influencer/creator profiles
- `hashtag_research` - Hashtag data
- `trending_topics` - Trending topic cache
- `content_ideas` - Generated content ideas
- `embed_forms` - Embeddable form definitions
- `external_leads` - Leads from embed forms
- `cms_publish_log` - Publishing history

---

## Checklist

- [x] BE-340: External Integration Database Schema
- [x] BE-341: External Sites Management API
- [x] BE-342: CMS Connection API
- [x] BE-343: CMS Publishing API
- [x] BE-357: Custom Website Webhook Integration
- [x] BE-344: External SEO Crawler API
- [x] BE-345: Extended Social Platforms API
- [x] BE-346: Influencer Toolkit API
- [x] BE-347: Embeddable Forms API
- [x] FE-340: External Sites Dashboard
- [x] FE-341: CMS Connection Manager
- [x] FE-342: External SEO Audit
- [x] FE-343: Social Publishing Hub
- [x] FE-344: Influencer Toolkit
- [x] FE-345: Embed Form Builder
- [x] INT-160: WordPress REST API Integration
- [x] INT-161: Wix Headless CMS Integration
- [x] INT-162: Shopify Content API Integration
- [x] INT-163: Extended Social Platform OAuth
- [x] INT-164: External SEO Crawler Integration
- [x] INT-165: Embed Form JavaScript Widget
- [x] QA-160: External Integration Test Suite

---

## Feature Parity Stories (Added for PRD Completeness)

These additional stories ensure 100% feature parity between Growlyt-hosted sites and external sites. External site users must have access to every capability that Growlyt site users have.

---

### BE-348: External Site Content Integration Service

**Goal**: Enable full content intelligence features for external sites including generation, calendar, briefs, and keyword research.

**Acceptance Criteria**:
- [ ] Content generation works for external sites (same as Growlyt sites)
- [ ] Content calendar supports scheduling for external site publishing
- [ ] Content briefs can target external site keywords
- [ ] Keyword research available for external site domains
- [ ] Keyword clustering works for external sites
- [ ] Content refresh identifies outdated external content

**Implementation Pattern**:
```java
@Service
@RequiredArgsConstructor
public class ExternalContentIntegrationService {

    private final ContentGenerationService contentGenerationService;
    private final ContentCalendarService contentCalendarService;
    private final ContentBriefRepository contentBriefRepository;
    private final KeywordService keywordService;
    private final ExternalSiteRepository externalSiteRepository;
    private final CmsPublishingService cmsPublishingService;

    /**
     * Generate content for external site with auto-publish option.
     */
    @Transactional
    public GenerationStatusResponse generateForExternalSite(
            UUID organizationId,
            UUID externalSiteId,
            GenerateArticleRequest request,
            boolean autoPublish) {

        ExternalSite site = externalSiteRepository.findByOrganizationIdAndId(organizationId, externalSiteId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));

        // Use existing content generation
        GenerationStatusResponse response = contentGenerationService.startGeneration(organizationId, request);

        if (autoPublish) {
            // Schedule auto-publish when generation completes
            scheduleAutoPublish(response.getTaskId(), externalSiteId);
        }

        return response;
    }

    /**
     * Create content brief targeting external site keywords.
     */
    @Transactional
    public ContentBrief createBriefForExternalSite(
            UUID organizationId,
            UUID externalSiteId,
            CreateContentBriefRequest request) {

        ExternalSite site = externalSiteRepository.findByOrganizationIdAndId(organizationId, externalSiteId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));

        ContentBrief brief = ContentBrief.builder()
                .organizationId(organizationId)
                .externalSiteId(externalSiteId)
                .title(request.getTitle())
                .targetKeywordId(request.getTargetKeywordId())
                .contentType(request.getContentType())
                .status("DRAFT")
                .build();

        return contentBriefRepository.save(brief);
    }

    /**
     * Get content calendar for external site.
     */
    @Transactional(readOnly = true)
    public ContentCalendarResponse getExternalSiteCalendar(
            UUID organizationId,
            UUID externalSiteId,
            YearMonth month) {

        return contentCalendarService.getCalendar(organizationId, month);
    }

    /**
     * Perform keyword research for external site domain.
     */
    @Transactional(readOnly = true)
    public KeywordResearchResponse researchKeywordsForSite(
            UUID organizationId,
            UUID externalSiteId,
            String seedKeyword) {

        ExternalSite site = externalSiteRepository.findByOrganizationIdAndId(organizationId, externalSiteId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));

        // Use existing keyword service with site context
        return keywordService.researchKeywords(organizationId, seedKeyword, site.getDomain());
    }
}
```

**API Endpoints**:
```
POST /api/v1/organizations/{orgId}/external-sites/{siteId}/content/generate
POST /api/v1/organizations/{orgId}/external-sites/{siteId}/content/briefs
GET  /api/v1/organizations/{orgId}/external-sites/{siteId}/content/calendar
POST /api/v1/organizations/{orgId}/external-sites/{siteId}/keywords/research
GET  /api/v1/organizations/{orgId}/external-sites/{siteId}/keywords/clusters
POST /api/v1/organizations/{orgId}/external-sites/{siteId}/content/refresh-analysis
```

---

### BE-349: External Site Advanced SEO Service

**Goal**: Enable advanced SEO features for external sites including health tracking, GSC integration, GA4 integration, index status, and Core Web Vitals.

**Acceptance Criteria**:
- [ ] SEO health history tracked over time for external sites
- [ ] GSC integration available for external sites (verify ownership)
- [ ] GA4 integration available for external site traffic analytics
- [ ] Index status checking via GSC API for external pages
- [ ] Core Web Vitals measured and tracked via PageSpeed API
- [ ] Crawl results stored and historized (not just snapshots)

**Database Addition**:
```sql
-- Add to V33 migration
CREATE TABLE external_seo_health_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,

    -- Health metrics (same as seo_health_history)
    overall_score INTEGER,
    technical_score INTEGER,
    content_score INTEGER,
    performance_score INTEGER,
    mobile_score INTEGER,

    -- Issue counts
    critical_issues INTEGER DEFAULT 0,
    warning_issues INTEGER DEFAULT 0,
    info_issues INTEGER DEFAULT 0,

    -- Core Web Vitals
    lcp_score DECIMAL(5,2),
    fid_score DECIMAL(5,2),
    cls_score DECIMAL(5,2),

    -- Tracking
    snapshot_date DATE NOT NULL,
    created_at TIMESTAMPTZ DEFAULT NOW(),

    UNIQUE(external_site_id, snapshot_date)
);

CREATE TABLE external_gsc_connections (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,

    -- GSC Property
    property_url VARCHAR(500) NOT NULL,
    property_type VARCHAR(50) NOT NULL, -- 'URL_PREFIX' or 'DOMAIN'
    verification_status VARCHAR(50) DEFAULT 'PENDING',

    -- OAuth Tokens (encrypted)
    access_token_encrypted TEXT,
    refresh_token_encrypted TEXT,
    token_expires_at TIMESTAMPTZ,

    -- Sync Status
    last_sync_at TIMESTAMPTZ,
    sync_status VARCHAR(50) DEFAULT 'PENDING',

    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE external_ga4_connections (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,

    -- GA4 Property
    property_id VARCHAR(100) NOT NULL,
    property_name VARCHAR(255),

    -- OAuth Tokens (encrypted)
    access_token_encrypted TEXT,
    refresh_token_encrypted TEXT,
    token_expires_at TIMESTAMPTZ,

    -- Sync Status
    last_sync_at TIMESTAMPTZ,
    sync_status VARCHAR(50) DEFAULT 'PENDING',

    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE external_index_status (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,
    page_url VARCHAR(2000) NOT NULL,

    -- Index status
    coverage_state VARCHAR(100), -- 'Submitted and indexed', 'Crawled - currently not indexed', etc.
    indexing_state VARCHAR(100), -- 'INDEXING_ALLOWED', 'BLOCKED_BY_ROBOTS_TXT', etc.
    page_fetch_state VARCHAR(100),
    robots_txt_state VARCHAR(100),

    -- Last check
    last_checked_at TIMESTAMPTZ,
    last_crawled_at TIMESTAMPTZ,

    -- Request indexing
    indexing_requested_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_external_seo_health_site ON external_seo_health_history(external_site_id);
CREATE INDEX idx_external_seo_health_date ON external_seo_health_history(snapshot_date);
CREATE INDEX idx_external_gsc_site ON external_gsc_connections(external_site_id);
CREATE INDEX idx_external_ga4_site ON external_ga4_connections(external_site_id);
CREATE INDEX idx_external_index_site ON external_index_status(external_site_id);
```

**API Endpoints**:
```
GET  /api/v1/organizations/{orgId}/external-sites/{siteId}/seo/health-history
POST /api/v1/organizations/{orgId}/external-sites/{siteId}/seo/gsc/connect
GET  /api/v1/organizations/{orgId}/external-sites/{siteId}/seo/gsc/properties
POST /api/v1/organizations/{orgId}/external-sites/{siteId}/seo/ga4/connect
GET  /api/v1/organizations/{orgId}/external-sites/{siteId}/seo/ga4/traffic
GET  /api/v1/organizations/{orgId}/external-sites/{siteId}/seo/index-status
POST /api/v1/organizations/{orgId}/external-sites/{siteId}/seo/request-indexing
GET  /api/v1/organizations/{orgId}/external-sites/{siteId}/seo/core-web-vitals
```

---

### BE-350: External Site Lead Management Integration

**Goal**: Enable full lead management capabilities for external sites including lead scoring, nurture sequences, activities, and email templates.

**Acceptance Criteria**:
- [ ] External form leads scored using same rules as Growlyt leads
- [ ] External leads can be enrolled in nurture sequences
- [ ] Lead activities tracked for external leads
- [ ] Notes can be added to external leads
- [ ] Email templates available for external lead nurturing

**Implementation Pattern**:
```java
@Service
@RequiredArgsConstructor
public class ExternalLeadIntegrationService {

    private final LeadService leadService;
    private final LeadScoringService scoringService;
    private final NurtureService nurtureService;
    private final ExternalLeadRepository externalLeadRepository;

    /**
     * Process external form submission with full lead management.
     */
    @Transactional
    public ExternalLeadResponse processExternalFormSubmission(
            UUID organizationId,
            UUID formId,
            ExternalFormSubmission submission) {

        // Find or create lead (uses existing LeadService)
        Lead lead = leadService.findOrCreateLead(
                organizationId,
                submission.getEmail(),
                submission.getData()
        );

        // Create external lead record linking to main lead
        ExternalLead externalLead = ExternalLead.builder()
                .organizationId(organizationId)
                .leadId(lead.getId())
                .embedFormId(formId)
                .sourceUrl(submission.getPageUrl())
                .utmParams(submission.getUtmParams())
                .build();

        externalLeadRepository.save(externalLead);

        // Apply scoring (uses existing LeadScoringService)
        int scoreDelta = scoringService.applyActivityScore(
                lead.getId(),
                organizationId,
                "FORM_SUBMIT",
                Map.of("form_type", "EXTERNAL_EMBED")
        );

        // Check for auto-enrollment in nurture sequence
        EmbedForm form = embedFormRepository.findById(formId).orElse(null);
        if (form != null && form.getNurtureSequenceId() != null) {
            nurtureService.enrollLead(lead.getId(), form.getNurtureSequenceId(), organizationId);
        }

        // Record activity
        leadService.recordActivity(
                lead.getId(),
                organizationId,
                "EXTERNAL_FORM_SUBMIT",
                Map.of("formId", formId.toString(), "sourceUrl", submission.getPageUrl()),
                null
        );

        return mapToResponse(externalLead, lead);
    }

    /**
     * Get external leads with full lead details.
     */
    @Transactional(readOnly = true)
    public Page<ExternalLeadResponse> getExternalLeads(
            UUID organizationId,
            UUID externalSiteId,
            Pageable pageable) {

        Page<ExternalLead> externalLeads = externalLeadRepository
                .findByOrganizationIdAndExternalSiteId(organizationId, externalSiteId, pageable);

        return externalLeads.map(el -> {
            Lead lead = leadService.getLead(el.getLeadId(), organizationId);
            return mapToResponse(el, lead);
        });
    }
}
```

**Database Addition**:
```sql
-- Extend embed_forms table
ALTER TABLE embed_forms ADD COLUMN nurture_sequence_id UUID REFERENCES nurture_sequences(id);
ALTER TABLE embed_forms ADD COLUMN scoring_bonus INTEGER DEFAULT 10;

-- Add lead source tracking
ALTER TABLE external_leads ADD COLUMN lead_id UUID REFERENCES leads(id);
ALTER TABLE external_leads ADD COLUMN external_site_id UUID REFERENCES external_sites(id);
```

---

### BE-351: External Site Competitor Analysis Integration

**Goal**: Enable competitor analysis features for external sites including competitor tracking, content gaps, and strategy recommendations.

**Acceptance Criteria**:
- [ ] Competitors can be tracked relative to external site's niche
- [ ] Content gaps identified for external site vs competitors
- [ ] Strategy recommendations generated for external sites
- [ ] Market position tracking for external sites
- [ ] Overtake plans can target external site rankings

**Implementation Pattern**:
```java
@Service
@RequiredArgsConstructor
public class ExternalCompetitorIntegrationService {

    private final CompetitorService competitorService;
    private final ContentGapService contentGapService;
    private final StrategyRecommendationService strategyService;
    private final MarketPositionService marketPositionService;
    private final ExternalSiteRepository externalSiteRepository;

    /**
     * Add competitor for external site analysis.
     */
    @Transactional
    public CompetitorResponse addCompetitorForExternalSite(
            UUID organizationId,
            UUID externalSiteId,
            CompetitorRequest request) {

        ExternalSite site = externalSiteRepository.findByOrganizationIdAndId(organizationId, externalSiteId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));

        // Use existing competitor service with external site context
        request.setTargetDomain(site.getDomain());
        request.setExternalSiteId(externalSiteId);

        return competitorService.addCompetitor(organizationId, request);
    }

    /**
     * Get content gaps for external site.
     */
    @Transactional(readOnly = true)
    public List<ContentGapResponse> getContentGapsForExternalSite(
            UUID organizationId,
            UUID externalSiteId) {

        ExternalSite site = externalSiteRepository.findByOrganizationIdAndId(organizationId, externalSiteId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));

        return contentGapService.analyzeContentGaps(organizationId, site.getDomain());
    }

    /**
     * Generate strategy recommendations for external site.
     */
    @Transactional(readOnly = true)
    public List<StrategyRecommendationResponse> getStrategiesForExternalSite(
            UUID organizationId,
            UUID externalSiteId) {

        return strategyService.getRecommendations(organizationId, externalSiteId);
    }
}
```

**API Endpoints**:
```
POST /api/v1/organizations/{orgId}/external-sites/{siteId}/competitors
GET  /api/v1/organizations/{orgId}/external-sites/{siteId}/competitors
GET  /api/v1/organizations/{orgId}/external-sites/{siteId}/content-gaps
GET  /api/v1/organizations/{orgId}/external-sites/{siteId}/strategy-recommendations
GET  /api/v1/organizations/{orgId}/external-sites/{siteId}/market-position
```

---

### BE-352: External Site CRO Integration

**Goal**: Enable CRO features for external sites including recommendations, form analytics, and basic behavior tracking via embed script.

**Acceptance Criteria**:
- [ ] CRO recommendations generated for external sites based on SEO audit
- [ ] Form analytics tracked for external embed forms
- [ ] Optional behavior tracking script can be embedded
- [ ] Conversion tracking for external sites

**Implementation Pattern**:
```java
@Service
@RequiredArgsConstructor
public class ExternalCroIntegrationService {

    private final CroRecommendationService croService;
    private final FormAnalyticsService formAnalyticsService;
    private final ExternalSiteRepository externalSiteRepository;
    private final ExternalSeoAuditRepository auditRepository;

    /**
     * Generate CRO recommendations based on external site audit.
     */
    @Transactional(readOnly = true)
    public List<CroRecommendationResponse> getCroRecommendations(
            UUID organizationId,
            UUID externalSiteId) {

        // Get latest audit
        ExternalSeoAudit audit = auditRepository
                .findLatestByExternalSiteId(externalSiteId)
                .orElse(null);

        if (audit == null) {
            return List.of();
        }

        // Generate recommendations based on audit findings
        return croService.generateRecommendationsFromAudit(organizationId, audit);
    }

    /**
     * Get form analytics for external embed form.
     */
    @Transactional(readOnly = true)
    public FormAnalyticsResponse getFormAnalytics(
            UUID organizationId,
            UUID embedFormId) {

        return formAnalyticsService.getFormAnalytics(organizationId, embedFormId);
    }

    /**
     * Generate tracking script for external site.
     */
    public String generateTrackingScript(UUID externalSiteId) {
        // Generate lightweight tracking script
        return String.format("""
            (function() {
                var s = document.createElement('script');
                s.src = 'https://cdn.growlyt.io/track.js';
                s.setAttribute('data-site-id', '%s');
                s.async = true;
                document.head.appendChild(s);
            })();
            """, externalSiteId);
    }
}
```

**Database Addition**:
```sql
CREATE TABLE external_cro_recommendations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,

    -- Recommendation details
    type VARCHAR(100) NOT NULL,
    category VARCHAR(100),
    title VARCHAR(500) NOT NULL,
    description TEXT,
    impact_level VARCHAR(50), -- 'HIGH', 'MEDIUM', 'LOW'
    effort_level VARCHAR(50),

    -- Status
    status VARCHAR(50) DEFAULT 'PENDING',
    implemented_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE external_conversion_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,

    -- Event details
    event_type VARCHAR(100) NOT NULL,
    event_name VARCHAR(255),
    page_url VARCHAR(2000),

    -- Visitor
    visitor_id VARCHAR(255),
    session_id VARCHAR(255),

    -- Value
    conversion_value DECIMAL(12,2),
    currency VARCHAR(10),

    -- Metadata
    metadata JSONB DEFAULT '{}',

    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_external_cro_site ON external_cro_recommendations(external_site_id);
CREATE INDEX idx_external_conv_site ON external_conversion_events(external_site_id);
CREATE INDEX idx_external_conv_created ON external_conversion_events(created_at);
```

**API Endpoints**:
```
GET  /api/v1/organizations/{orgId}/external-sites/{siteId}/cro/recommendations
POST /api/v1/organizations/{orgId}/external-sites/{siteId}/cro/recommendations/{id}/implement
GET  /api/v1/organizations/{orgId}/external-sites/{siteId}/cro/form-analytics
GET  /api/v1/organizations/{orgId}/external-sites/{siteId}/cro/tracking-script
POST /api/v1/organizations/{orgId}/external-sites/{siteId}/cro/track-conversion (public)
```

---

### BE-353: External Site Local SEO Integration

**Goal**: Enable Local SEO features for external sites including GBP management, review management, and citation tracking.

**Acceptance Criteria**:
- [ ] GBP profile can be linked to external site
- [ ] Reviews can be managed for external site's business
- [ ] Citations can be tracked and managed
- [ ] Location pages guidance provided for external sites

**Implementation Pattern**:
```java
@Service
@RequiredArgsConstructor
public class ExternalLocalSeoIntegrationService {

    private final GbpProfileService gbpService;
    private final ReviewService reviewService;
    private final CitationService citationService;
    private final ExternalSiteRepository externalSiteRepository;

    /**
     * Link GBP profile to external site.
     */
    @Transactional
    public GbpProfileResponse linkGbpProfile(
            UUID organizationId,
            UUID externalSiteId,
            UUID gbpProfileId) {

        ExternalSite site = externalSiteRepository.findByOrganizationIdAndId(organizationId, externalSiteId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));

        site.setGbpProfileId(gbpProfileId);
        externalSiteRepository.save(site);

        return gbpService.getProfile(organizationId, gbpProfileId);
    }

    /**
     * Get reviews for external site's linked GBP.
     */
    @Transactional(readOnly = true)
    public ReviewListResponse getReviews(
            UUID organizationId,
            UUID externalSiteId,
            Pageable pageable) {

        ExternalSite site = externalSiteRepository.findByOrganizationIdAndId(organizationId, externalSiteId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));

        if (site.getGbpProfileId() == null) {
            return ReviewListResponse.empty();
        }

        return reviewService.getReviews(organizationId, site.getGbpProfileId(), pageable);
    }

    /**
     * Get citations for external site domain.
     */
    @Transactional(readOnly = true)
    public CitationListResponse getCitations(
            UUID organizationId,
            UUID externalSiteId) {

        ExternalSite site = externalSiteRepository.findByOrganizationIdAndId(organizationId, externalSiteId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));

        return citationService.getCitationsForDomain(organizationId, site.getDomain());
    }
}
```

**Database Addition**:
```sql
-- Add GBP link to external sites
ALTER TABLE external_sites ADD COLUMN gbp_profile_id UUID REFERENCES gbp_profiles(id);
```

**API Endpoints**:
```
POST /api/v1/organizations/{orgId}/external-sites/{siteId}/local-seo/gbp/link
GET  /api/v1/organizations/{orgId}/external-sites/{siteId}/local-seo/reviews
POST /api/v1/organizations/{orgId}/external-sites/{siteId}/local-seo/reviews/{id}/respond
GET  /api/v1/organizations/{orgId}/external-sites/{siteId}/local-seo/citations
POST /api/v1/organizations/{orgId}/external-sites/{siteId}/local-seo/citations
```

---

### BE-354: External Site Reporting Integration

**Goal**: Enable full reporting capabilities for external sites including analytics aggregation, goal tracking, report generation, and revenue attribution.

**Acceptance Criteria**:
- [ ] Analytics aggregated from GA4, GSC for external sites
- [ ] Goals can be created and tracked for external sites
- [ ] Reports can be generated for external site performance
- [ ] Revenue attribution available for external sites
- [ ] AI insights generated for external sites

**Implementation Pattern**:
```java
@Service
@RequiredArgsConstructor
public class ExternalReportingIntegrationService {

    private final AnalyticsAggregationService analyticsService;
    private final GoalTrackingService goalService;
    private final ReportGenerationService reportService;
    private final RevenueAttributionService revenueService;
    private final ExternalSiteRepository externalSiteRepository;

    /**
     * Get aggregated analytics for external site.
     */
    @Transactional(readOnly = true)
    public DashboardResponse getExternalSiteDashboard(
            UUID organizationId,
            UUID externalSiteId,
            LocalDate startDate,
            LocalDate endDate) {

        ExternalSite site = externalSiteRepository.findByOrganizationIdAndId(organizationId, externalSiteId)
                .orElseThrow(() -> new ResourceNotFoundException("External site not found"));

        // Aggregate from GSC, GA4 connections
        return analyticsService.aggregateForExternalSite(
                organizationId, externalSiteId, startDate, endDate);
    }

    /**
     * Create goal for external site.
     */
    @Transactional
    public GoalResponse createGoal(
            UUID organizationId,
            UUID externalSiteId,
            GoalRequest request) {

        request.setExternalSiteId(externalSiteId);
        return goalService.createGoal(organizationId, request);
    }

    /**
     * Generate report for external site.
     */
    @Transactional
    public ReportResponse generateReport(
            UUID organizationId,
            UUID externalSiteId,
            GenerateReportRequest request) {

        request.setExternalSiteId(externalSiteId);
        return reportService.generateReport(organizationId, request);
    }

    /**
     * Get revenue attribution for external site.
     */
    @Transactional(readOnly = true)
    public RevenueOverviewResponse getRevenueAttribution(
            UUID organizationId,
            UUID externalSiteId,
            LocalDate startDate,
            LocalDate endDate) {

        return revenueService.getOverviewForExternalSite(
                organizationId, externalSiteId, startDate, endDate);
    }
}
```

**Database Addition**:
```sql
-- Add external site reference to goals
ALTER TABLE goals ADD COLUMN external_site_id UUID REFERENCES external_sites(id);

-- Add external site reference to reports
ALTER TABLE reports ADD COLUMN external_site_id UUID REFERENCES external_sites(id);

-- Add external site reference to revenue attribution
ALTER TABLE revenue_attributions ADD COLUMN external_site_id UUID REFERENCES external_sites(id);

-- External site analytics snapshot
CREATE TABLE external_analytics_snapshots (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,

    snapshot_date DATE NOT NULL,

    -- Traffic metrics (from GA4)
    sessions INTEGER DEFAULT 0,
    users INTEGER DEFAULT 0,
    page_views INTEGER DEFAULT 0,
    bounce_rate DECIMAL(5,2),
    avg_session_duration INTEGER,

    -- Search metrics (from GSC)
    impressions INTEGER DEFAULT 0,
    clicks INTEGER DEFAULT 0,
    average_position DECIMAL(5,2),
    ctr DECIMAL(5,2),

    -- Conversion metrics
    conversions INTEGER DEFAULT 0,
    conversion_rate DECIMAL(5,2),
    revenue DECIMAL(12,2),

    -- Content metrics
    articles_published INTEGER DEFAULT 0,
    social_posts INTEGER DEFAULT 0,
    leads_captured INTEGER DEFAULT 0,

    created_at TIMESTAMPTZ DEFAULT NOW(),

    UNIQUE(external_site_id, snapshot_date)
);

CREATE INDEX idx_ext_analytics_site ON external_analytics_snapshots(external_site_id);
CREATE INDEX idx_ext_analytics_date ON external_analytics_snapshots(snapshot_date);
```

**API Endpoints**:
```
GET  /api/v1/organizations/{orgId}/external-sites/{siteId}/reporting/dashboard
POST /api/v1/organizations/{orgId}/external-sites/{siteId}/reporting/goals
GET  /api/v1/organizations/{orgId}/external-sites/{siteId}/reporting/goals
GET  /api/v1/organizations/{orgId}/external-sites/{siteId}/reporting/goals/{id}/progress
POST /api/v1/organizations/{orgId}/external-sites/{siteId}/reporting/generate
GET  /api/v1/organizations/{orgId}/external-sites/{siteId}/reporting/reports
GET  /api/v1/organizations/{orgId}/external-sites/{siteId}/reporting/revenue
GET  /api/v1/organizations/{orgId}/external-sites/{siteId}/reporting/insights
```

---

### BE-355: External Site Social Distribution Integration

**Goal**: Enable full social distribution features for external sites including all platforms, newsletters, syndication, and content repurposing.

**Acceptance Criteria**:
- [ ] All social platforms (existing + extended) available for external sites
- [ ] Social analytics tracked for external site content posts
- [ ] Newsletter distribution with external site content
- [ ] Content syndication for external site articles
- [ ] Content repurposing from external site articles

**Implementation Pattern**:
```java
@Service
@RequiredArgsConstructor
public class ExternalDistributionIntegrationService {

    private final SocialPostService socialPostService;
    private final SocialAnalyticsService analyticsService;
    private final NewsletterService newsletterService;
    private final SyndicationService syndicationService;
    private final ContentRepurposingService repurposingService;
    private final ExternalSiteRepository externalSiteRepository;

    /**
     * Create social post from external site content.
     */
    @Transactional
    public SocialPostDto.Response createPostFromExternalContent(
            UUID organizationId,
            UUID externalSiteId,
            UUID externalPageId,
            SocialPostDto.CreateRequest request) {

        // Link to external page as source
        request.setExternalPageId(externalPageId);

        return socialPostService.createPost(organizationId, request, getCurrentUserId());
    }

    /**
     * Get social analytics for external site posts.
     */
    @Transactional(readOnly = true)
    public SocialAnalyticsResponse getSocialAnalytics(
            UUID organizationId,
            UUID externalSiteId,
            LocalDate startDate,
            LocalDate endDate) {

        return analyticsService.getAnalyticsForExternalSite(
                organizationId, externalSiteId, startDate, endDate);
    }

    /**
     * Create newsletter with external site content.
     */
    @Transactional
    public NewsletterResponse createNewsletterFromExternalContent(
            UUID organizationId,
            UUID externalSiteId,
            CreateNewsletterRequest request) {

        request.setExternalSiteId(externalSiteId);
        return newsletterService.createNewsletter(organizationId, request);
    }

    /**
     * Syndicate external site article.
     */
    @Transactional
    public SyndicationResponse syndicateExternalArticle(
            UUID organizationId,
            UUID externalSiteId,
            UUID externalPageId,
            SyndicateRequest request) {

        return syndicationService.syndicateFromExternal(
                organizationId, externalSiteId, externalPageId, request);
    }

    /**
     * Generate repurposed content from external article.
     */
    @Transactional
    public RepurposedContentResponse repurposeExternalContent(
            UUID organizationId,
            UUID externalSiteId,
            UUID externalPageId,
            RepurposeRequest request) {

        return repurposingService.repurposeFromExternal(
                organizationId, externalSiteId, externalPageId, request);
    }
}
```

**Database Addition**:
```sql
-- Add external page reference to social posts
ALTER TABLE social_posts ADD COLUMN external_page_id UUID REFERENCES external_pages(id);
ALTER TABLE social_posts ADD COLUMN external_site_id UUID REFERENCES external_sites(id);

-- External content syndication tracking
CREATE TABLE external_syndications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    external_site_id UUID NOT NULL REFERENCES external_sites(id) ON DELETE CASCADE,
    external_page_id UUID NOT NULL REFERENCES external_pages(id) ON DELETE CASCADE,

    -- Syndication details
    target_platform VARCHAR(100) NOT NULL,
    target_url VARCHAR(2000),
    syndication_status VARCHAR(50) DEFAULT 'PENDING',

    -- Tracking
    syndicated_at TIMESTAMPTZ,
    views INTEGER DEFAULT 0,
    clicks INTEGER DEFAULT 0,

    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_ext_synd_site ON external_syndications(external_site_id);
CREATE INDEX idx_ext_synd_page ON external_syndications(external_page_id);
```

**API Endpoints**:
```
POST /api/v1/organizations/{orgId}/external-sites/{siteId}/distribution/posts
GET  /api/v1/organizations/{orgId}/external-sites/{siteId}/distribution/analytics
POST /api/v1/organizations/{orgId}/external-sites/{siteId}/distribution/newsletter
POST /api/v1/organizations/{orgId}/external-sites/{siteId}/distribution/syndicate
POST /api/v1/organizations/{orgId}/external-sites/{siteId}/distribution/repurpose
```

---

### BE-356: Unified Site Abstraction Layer

**Goal**: Create a unified abstraction layer that provides consistent access to both Growlyt-hosted websites and external websites, enabling the unified `/sites` dashboard experience.

**Acceptance Criteria**:
- [ ] `UnifiedSiteService` provides single interface for all site types
- [ ] `UnifiedSite` interface abstracts both `Website` and `ExternalSite` entities
- [ ] Unified listing with type filter (ALL, GROWLYT, EXTERNAL)
- [ ] Unified metrics aggregation (SEO score, lead count, etc.)
- [ ] Site selector dropdown data supports all features

**UnifiedSite Interface**:
```java
public interface UnifiedSite {
    UUID getId();
    String getName();
    String getUrl();
    String getDomain();
    String getHostingType(); // "GROWLYT" or "EXTERNAL"
    String getPlatformType(); // null for Growlyt, "WORDPRESS"/"WIX"/etc for external
    Integer getSeoScore();
    Integer getLeadCount();
    LocalDateTime getLastAuditAt();
    boolean isActive();
    boolean isCmsConnected(); // Always true for Growlyt, depends on connection for external
    Map<String, Object> getMetadata();
}
```

**UnifiedSiteService Implementation**:
```java
@Service
@Slf4j
@RequiredArgsConstructor
public class UnifiedSiteService {

    private final WebsiteRepository websiteRepository;
    private final ExternalSiteRepository externalSiteRepository;
    private final SeoAuditRepository seoAuditRepository;
    private final ExternalSeoAuditRepository externalSeoAuditRepository;
    private final LeadRepository leadRepository;
    private final ExternalLeadRepository externalLeadRepository;

    /**
     * Get all sites (both Growlyt and External) for an organization.
     */
    @Transactional(readOnly = true)
    public Page<UnifiedSiteDto> getAllSites(
            UUID organizationId,
            String hostingTypeFilter, // ALL, GROWLYT, EXTERNAL
            Pageable pageable) {

        List<UnifiedSiteDto> allSites = new ArrayList<>();

        // Get Growlyt sites if not filtering to external only
        if (!"EXTERNAL".equals(hostingTypeFilter)) {
            List<Website> growlytSites = websiteRepository.findByOrganizationId(organizationId);
            allSites.addAll(growlytSites.stream()
                    .map(this::mapGrowlytSite)
                    .toList());
        }

        // Get External sites if not filtering to Growlyt only
        if (!"GROWLYT".equals(hostingTypeFilter)) {
            List<ExternalSite> externalSites = externalSiteRepository.findByOrganizationId(organizationId);
            allSites.addAll(externalSites.stream()
                    .map(this::mapExternalSite)
                    .toList());
        }

        // Sort and paginate
        allSites.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), allSites.size());
        List<UnifiedSiteDto> pageContent = allSites.subList(start, end);

        return new PageImpl<>(pageContent, pageable, allSites.size());
    }

    /**
     * Get unified site by ID (works for both types).
     */
    @Transactional(readOnly = true)
    public UnifiedSiteDto getSite(UUID organizationId, UUID siteId) {
        // Try Growlyt site first
        Optional<Website> website = websiteRepository.findByOrganizationIdAndId(organizationId, siteId);
        if (website.isPresent()) {
            return mapGrowlytSite(website.get());
        }

        // Try External site
        Optional<ExternalSite> externalSite = externalSiteRepository.findByOrganizationIdAndId(organizationId, siteId);
        if (externalSite.isPresent()) {
            return mapExternalSite(externalSite.get());
        }

        throw new ResourceNotFoundException("Site not found: " + siteId);
    }

    /**
     * Get site selector dropdown data for all features.
     */
    @Transactional(readOnly = true)
    public SiteSelectorData getSiteSelectorData(UUID organizationId) {
        List<UnifiedSiteDto> allSites = getAllSites(organizationId, "ALL", Pageable.unpaged()).getContent();

        List<UnifiedSiteDto> growlytSites = allSites.stream()
                .filter(s -> "GROWLYT".equals(s.getHostingType()))
                .toList();

        List<UnifiedSiteDto> externalSites = allSites.stream()
                .filter(s -> "EXTERNAL".equals(s.getHostingType()))
                .toList();

        return SiteSelectorData.builder()
                .totalCount(allSites.size())
                .growlytCount(growlytSites.size())
                .externalCount(externalSites.size())
                .sites(allSites)
                .growlytSites(growlytSites)
                .externalSites(externalSites)
                .build();
    }

    private UnifiedSiteDto mapGrowlytSite(Website website) {
        Integer seoScore = seoAuditRepository.findLatestScoreByWebsiteId(website.getId()).orElse(null);
        Long leadCount = leadRepository.countByWebsiteId(website.getId());

        return UnifiedSiteDto.builder()
                .id(website.getId())
                .name(website.getName())
                .url(website.getFullUrl())
                .domain(website.getSubdomain() + ".growlyt.site")
                .hostingType("GROWLYT")
                .platformType(null)
                .seoScore(seoScore)
                .leadCount(leadCount.intValue())
                .lastAuditAt(website.getLastAuditAt())
                .isActive(website.isPublished())
                .isCmsConnected(true) // Always connected for Growlyt sites
                .createdAt(website.getCreatedAt())
                .build();
    }

    private UnifiedSiteDto mapExternalSite(ExternalSite site) {
        Integer seoScore = externalSeoAuditRepository.findLatestScoreBySiteId(site.getId()).orElse(null);
        Long leadCount = externalLeadRepository.countByExternalSiteId(site.getId());

        return UnifiedSiteDto.builder()
                .id(site.getId())
                .name(site.getName())
                .url(site.getSiteUrl())
                .domain(extractDomain(site.getSiteUrl()))
                .hostingType("EXTERNAL")
                .platformType(site.getSiteType())
                .seoScore(seoScore)
                .leadCount(leadCount.intValue())
                .lastAuditAt(site.getLastCrawlAt())
                .isActive(site.isActive())
                .isCmsConnected(site.getCmsConnection() != null && "CONNECTED".equals(site.getCmsConnection().getStatus()))
                .createdAt(site.getCreatedAt())
                .build();
    }
}
```

**API Endpoints**:
```
GET  /api/v1/organizations/{orgId}/sites                    - List all sites (unified)
GET  /api/v1/organizations/{orgId}/sites/{siteId}           - Get site (works for both types)
GET  /api/v1/organizations/{orgId}/sites/selector           - Get site selector dropdown data
GET  /api/v1/organizations/{orgId}/sites/summary            - Get counts by type
```

**Implementation Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/sites/controller/UnifiedSiteController.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/sites/service/UnifiedSiteService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/sites/dto/UnifiedSiteDto.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/sites/dto/SiteSelectorData.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/sites/mapper/UnifiedSiteMapper.java`

---

### FE-346: External Site Feature Parity Dashboard

**Goal**: Frontend screens ensuring external sites have access to all Growlyt features through the External Sites Dashboard.

**Acceptance Criteria**:
- [ ] Content section with generation, calendar, briefs, keywords
- [ ] SEO section with health history, GSC/GA4 connections, index status
- [ ] Leads section showing external leads with scoring and nurture status
- [ ] Competitors section with analysis, gaps, recommendations
- [ ] CRO section with recommendations and form analytics
- [ ] Local SEO section with GBP, reviews, citations
- [ ] Reporting section with dashboard, goals, reports
- [ ] Distribution section with all social platforms, newsletters, syndication

**Screen Layout**:
```
External Site Dashboard (similar to main site dashboard)
├── Overview Tab
│   ├── Health Score Card
│   ├── Traffic Chart (from GA4)
│   ├── Rankings Chart (from GSC)
│   ├── Leads Chart
│   └── Quick Actions
├── Content Tab
│   ├── Generate Content
│   ├── Content Calendar
│   ├── Content Briefs
│   ├── Keywords
│   └── Content Refresh
├── SEO Tab
│   ├── Audit Results
│   ├── Health History
│   ├── GSC Connection
│   ├── GA4 Connection
│   ├── Index Status
│   └── Core Web Vitals
├── Leads Tab
│   ├── External Leads List
│   ├── Lead Scoring Rules
│   ├── Nurture Sequences
│   └── Embed Forms
├── Competitors Tab
│   ├── Competitor List
│   ├── Content Gaps
│   ├── Strategy Recommendations
│   └── Market Position
├── CRO Tab
│   ├── Recommendations
│   ├── Form Analytics
│   └── Tracking Script
├── Local SEO Tab
│   ├── GBP Profile
│   ├── Reviews
│   └── Citations
├── Distribution Tab
│   ├── Social Posts
│   ├── Social Calendar
│   ├── Newsletter
│   ├── Syndication
│   └── Repurposing
└── Reports Tab
    ├── Dashboard
    ├── Goals
    ├── Reports
    └── Revenue Attribution
```

---

### FE-347: Unified Sites Dashboard

**THIS IS THE CRITICAL UNIFICATION STORY - IMPLEMENT THIS FIRST**

**Goal**: Replace separate dashboards (`/websites` and `/external-sites`) with ONE unified `/sites` page showing ALL sites (Growlyt + External) together with type filtering.

> **IMPLEMENTATION PRIORITY: HIGH**
>
> This story creates the foundation for the unified experience. It MUST be implemented
> before FE-340, FE-342, or any story that would otherwise create separate pages.
>
> **This story creates:**
> - `UnifiedSiteCard` component (used by ALL site displays)
> - `SiteTypeFilterTabs` component (All | Growlyt | External)
> - `HostingTypeBadge` component ([G] or [WP]/[Shopify]/etc)
> - `AddSiteDropdown` (single dropdown for both types)
> - `/sites` route (replaces `/websites`)

**Acceptance Criteria**:
- [ ] Single `/sites` route replaces both `/websites` and `/external-sites`
- [ ] Filter tabs: "All Sites" | "Growlyt Hosted" | "External"
- [ ] Same `UnifiedSiteCard` component for both site types
- [ ] Hosting type badge shows [G] for Growlyt, [WP]/[Wix]/[Shopify] etc for external
- [ ] Add Site dropdown: "Add Growlyt Site" or "Add External Site"
- [ ] Quick actions: SEO, Content, Leads work for both types
- [ ] Empty states for each filter tab
- [ ] Real-time site counts in tab labels

**Wireframe**:
```
+------------------------------------------------------------------+
| Sites                                    [+ Add Site v]           |
|                                          +------------------+     |
|                                          | Add Growlyt Site |     |
|                                          | Add External Site|     |
|                                          +------------------+     |
+------------------------------------------------------------------+
| [All Sites (5)] [Growlyt Hosted (3)] [External (2)]   [Search...] |
+------------------------------------------------------------------+
|                                                                    |
| +---------------------------+ +---------------------------+        |
| | [G] My Main Website       | | [WP] Company Blog         |        |
| | mysite.growlyt.site       | | blog.company.com          |        |
| | SEO: 85/100 | 12 Leads    | | SEO: 72/100 | 8 Leads     |        |
| | Status: Published         | | CMS: Connected            |        |
| | [SEO] [Content] [Leads]   | | [SEO] [Content] [Leads]   |        |
| +---------------------------+ +---------------------------+        |
|                                                                    |
| +---------------------------+ +---------------------------+        |
| | [G] Landing Page          | | [Shopify] E-commerce      |        |
| | landing.growlyt.site      | | mystore.myshopify.com     |        |
| | SEO: 91/100 | 45 Leads    | | SEO: 68/100 | 23 Leads    |        |
| | Status: Published         | | CMS: Connected            |        |
| | [SEO] [Content] [Leads]   | | [SEO] [Content] [Leads]   |        |
| +---------------------------+ +---------------------------+        |
|                                                                    |
| +---------------------------+                                      |
| | [G] Product Showcase      |                                      |
| | products.growlyt.site     |                                      |
| | SEO: 88/100 | 28 Leads    |                                      |
| | Status: Published         |                                      |
| | [SEO] [Content] [Leads]   |                                      |
| +---------------------------+                                      |
+------------------------------------------------------------------+
```

**Components**:
- `UnifiedSitesDashboard` - Main dashboard with filter tabs
- `UnifiedSiteCard` - Shared card component for both types
- `SiteTypeFilterTabs` - Tab component with counts
- `AddSiteDropdown` - Dropdown to add either type
- `SiteSearchBar` - Search across all sites
- `SiteQuickActions` - Action buttons that route correctly based on site type

**UnifiedSiteCard Component**:
```typescript
interface UnifiedSiteCardProps {
  site: UnifiedSite;
  onSeoClick: () => void;
  onContentClick: () => void;
  onLeadsClick: () => void;
}

function UnifiedSiteCard({ site, ...actions }: UnifiedSiteCardProps) {
  return (
    <Card>
      <CardHeader>
        <HostingTypeBadge type={site.hostingType} platform={site.platformType} />
        <CardTitle>{site.name}</CardTitle>
        <CardDescription>{site.url}</CardDescription>
      </CardHeader>
      <CardContent>
        <div className="flex gap-4">
          <Metric label="SEO" value={site.seoScore ? `${site.seoScore}/100` : '--'} />
          <Metric label="Leads" value={site.leadCount} />
        </div>
        <StatusBadge
          label={site.hostingType === 'GROWLYT' ? 'Status' : 'CMS'}
          value={site.hostingType === 'GROWLYT' ? (site.isActive ? 'Published' : 'Draft') : (site.isCmsConnected ? 'Connected' : 'Not Connected')}
        />
      </CardContent>
      <CardFooter>
        <QuickActionButtons
          onSeo={actions.onSeoClick}
          onContent={actions.onContentClick}
          onLeads={actions.onLeadsClick}
        />
      </CardFooter>
    </Card>
  );
}
```

**Routing**:
```typescript
// Navigation clicks route based on site type
const handleSeoClick = (site: UnifiedSite) => {
  // Both types go to unified SEO page with site context
  router.push(`/seo?siteId=${site.id}`);
};

const handleContentClick = (site: UnifiedSite) => {
  router.push(`/content?siteId=${site.id}`);
};

const handleLeadsClick = (site: UnifiedSite) => {
  router.push(`/leads?siteId=${site.id}`);
};
```

**Implementation Files**:
- `/growlyt-frontend/src/app/sites/page.tsx`
- `/growlyt-frontend/src/components/sites/UnifiedSitesDashboard.tsx`
- `/growlyt-frontend/src/components/sites/UnifiedSiteCard.tsx`
- `/growlyt-frontend/src/components/sites/SiteTypeFilterTabs.tsx`
- `/growlyt-frontend/src/components/sites/AddSiteDropdown.tsx`
- `/growlyt-frontend/src/components/sites/SiteSearchBar.tsx`
- `/growlyt-frontend/src/components/sites/HostingTypeBadge.tsx`
- `/growlyt-frontend/src/lib/api/unified-sites.ts`
- `/growlyt-frontend/src/lib/stores/unified-sites-store.ts`
- `/growlyt-frontend/src/lib/hooks/useUnifiedSites.ts`

---

### FE-348: Site Selector Component for Unified Feature Pages

**THIS COMPONENT ENABLES THE UNIFIED EXPERIENCE ACROSS ALL PAGES**

**Goal**: Create a reusable site selector component that appears on all feature pages (SEO, Leads, Content, etc.) showing ALL sites with grouped display.

> **IMPLEMENTATION PRIORITY: HIGH**
>
> This component is the KEY to the unified experience. It appears on EVERY feature page
> and enables users to filter data by site without navigating to different pages.
>
> **Used by:**
> - `/seo` page (FE-349)
> - `/leads` page (FE-349)
> - `/content` page (FE-349)
> - `/analytics` page (FE-349)
> - `/distribution` page (FE-349)
> - `/competitors` page (FE-349)
> - `/reports` page (FE-349)

**Acceptance Criteria**:
- [ ] Site selector dropdown shows all sites grouped by type
- [ ] Works on SEO, Leads, Content, Analytics, Distribution pages
- [ ] Persists selection in URL query param (?siteId=xxx)
- [ ] Shows "All Sites" option for aggregate views where applicable
- [ ] Keyboard navigable and accessible

**Wireframe**:
```
+------------------------------------------------------------------+
| SEO Dashboard                                                      |
+------------------------------------------------------------------+
| Site: [My Main Website (Growlyt)    v]                             |
|       +------------------------------------+                       |
|       | All Sites                          |                       |
|       |------------------------------------|                       |
|       | GROWLYT HOSTED                     |                       |
|       |   My Main Website                  |                       |
|       |   Landing Page                     |                       |
|       |   Product Showcase                 |                       |
|       |------------------------------------|                       |
|       | EXTERNAL                           |                       |
|       |   [WP] Company Blog                |                       |
|       |   [Shopify] E-commerce             |                       |
|       +------------------------------------+                       |
+------------------------------------------------------------------+
| [SEO content filtered to selected site]                            |
+------------------------------------------------------------------+
```

**Component**:
```typescript
interface SiteSelectorProps {
  selectedSiteId?: string | null;
  onSiteChange: (siteId: string | null) => void;
  showAllSitesOption?: boolean;
  className?: string;
}

function SiteSelector({ selectedSiteId, onSiteChange, showAllSitesOption = true }: SiteSelectorProps) {
  const { data: selectorData } = useSiteSelectorData();

  return (
    <Select value={selectedSiteId || 'all'} onValueChange={(v) => onSiteChange(v === 'all' ? null : v)}>
      <SelectTrigger>
        <SelectValue placeholder="Select site..." />
      </SelectTrigger>
      <SelectContent>
        {showAllSitesOption && (
          <SelectItem value="all">All Sites ({selectorData?.totalCount})</SelectItem>
        )}

        <SelectGroup>
          <SelectLabel>Growlyt Hosted</SelectLabel>
          {selectorData?.growlytSites.map(site => (
            <SelectItem key={site.id} value={site.id}>
              <HostingTypeBadge type="GROWLYT" size="sm" />
              {site.name}
            </SelectItem>
          ))}
        </SelectGroup>

        <SelectGroup>
          <SelectLabel>External</SelectLabel>
          {selectorData?.externalSites.map(site => (
            <SelectItem key={site.id} value={site.id}>
              <HostingTypeBadge type="EXTERNAL" platform={site.platformType} size="sm" />
              {site.name}
            </SelectItem>
          ))}
        </SelectGroup>
      </SelectContent>
    </Select>
  );
}
```

**Implementation Files**:
- `/growlyt-frontend/src/components/sites/SiteSelector.tsx`
- `/growlyt-frontend/src/lib/hooks/useSiteSelectorData.ts`
- `/growlyt-frontend/src/lib/hooks/useSelectedSite.ts`

---

### FE-349: Update Existing Pages with Site Selector

**THIS STORY COMPLETES THE UNIFIED EXPERIENCE - NO NEW PAGES, ONLY MODIFICATIONS**

**Goal**: Update all existing feature pages (SEO, Leads, Content, Analytics, Distribution) to include the unified site selector and filter data accordingly.

> **CRITICAL: This story MODIFIES existing pages. It does NOT create new pages.**
>
> Every change in this story should:
> 1. Add `<SiteSelector>` component to the page header
> 2. Update data fetching to include `siteId` filter
> 3. Show data for ALL sites when "All Sites" is selected
> 4. Filter to specific site when selected
>
> **DO NOT create any `/external-*` routes in this story.**

**Acceptance Criteria**:
- [ ] `/seo` page shows site selector, filters audits by selected site
- [ ] `/leads` page shows site selector + "Source Site" column, filters by site
- [ ] `/content` page shows site selector, filters content by target site
- [ ] `/content/calendar` shows site selector, filters calendar by site
- [ ] `/analytics` page shows site selector with site breakdown view
- [ ] `/distribution` page shows site selector, filters posts by site
- [ ] `/competitors` page shows site selector for per-site competitor tracking
- [ ] `/reports` page allows generating reports for individual or combined sites

**Page Updates Required**:

| Page | Current Behavior | Unified Behavior |
|------|------------------|------------------|
| `/seo` | Shows Growlyt site audits only | Site selector dropdown, shows all site audits |
| `/leads` | Shows Growlyt leads only | Site selector + "Source Site" column filter |
| `/content` | Targets Growlyt sites only | Site selector for content targeting |
| `/content/calendar` | Growlyt only | Site selector for calendar filtering |
| `/analytics` | Aggregates Growlyt only | Site selector with breakdown by site |
| `/distribution` | Growlyt social only | Site selector for any site's social posts |
| `/competitors` | Not site-specific | Per-site competitor tracking |
| `/reports` | Growlyt only | Individual or combined site reports |

**Implementation Files**:
- `/growlyt-frontend/src/app/seo/page.tsx` (add site selector)
- `/growlyt-frontend/src/app/leads/page.tsx` (add site selector + column)
- `/growlyt-frontend/src/app/content/page.tsx` (add site selector)
- `/growlyt-frontend/src/app/content/calendar/page.tsx` (add site selector)
- `/growlyt-frontend/src/app/analytics/page.tsx` (add site selector)
- `/growlyt-frontend/src/app/distribution/page.tsx` (add site selector)
- `/growlyt-frontend/src/app/competitors/page.tsx` (add site selector)
- `/growlyt-frontend/src/app/reports/page.tsx` (add site selector)

---

### INT-166: External Site Feature Integration Services

**Goal**: Integration layer ensuring external sites properly connect to existing module services.

**Acceptance Criteria**:
- [x] ContentGenerationService extended to support external site context
- [x] SeoHealthService extended to track external site health
- [x] LeadService extended with external site attribution
- [x] CompetitorService extended with external site domain context
- [x] ReportingService extended with external site data sources

**Implementation Notes**:
- Extend existing services rather than creating parallel implementations
- Use external_site_id as context parameter throughout
- Ensure audit logging includes external site context
- GSC/GA4 OAuth follows existing IntegrationService patterns

**Implementation Files**:
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/integration/ExternalFeatureIntegrationService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/integration/CmsIntegrationService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/integration/PageSpeedIntegrationService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/external/service/integration/ExtendedSocialOAuthService.java`

**Test Files**:
- `/growlyt-backend/src/test/java/com/growlyt/integration/external/ExternalFeatureIntegrationServiceTest.java`

---

### QA-161: Feature Parity Verification Test Suite

**Goal**: Comprehensive tests verifying external sites have identical capabilities to Growlyt sites.

> **UNIFIED DESIGN VERIFICATION**
>
> This test suite MUST include tests that verify:
> - Same UI components render both site types
> - Same scoring algorithms applied
> - Same API response structures
> - No separate pages exist for external sites
> - Site selector appears on all feature pages

**Test Cases**:
```java
@SpringBootTest
class ExternalSiteFeatureParityTest {

    @Test
    void contentGeneration_WorksIdentically() {
        // Test content generation for external site
        // Compare output structure to Growlyt site generation
    }

    @Test
    void seoAudit_UsesIdenticalScoring() {
        // Test SEO audit for external site
        // Verify same scoring algorithm as Growlyt sites
    }

    @Test
    void leadCapture_AppliesSameScoring() {
        // Test lead capture from external form
        // Verify same scoring rules applied
    }

    @Test
    void competitorAnalysis_WorksWithExternalDomain() {
        // Test competitor analysis for external site
        // Verify content gaps identified correctly
    }

    @Test
    void reporting_AggregatesExternalData() {
        // Test reporting for external site
        // Verify GA4/GSC data aggregated correctly
    }

    @Test
    void socialDistribution_AllPlatformsAvailable() {
        // Test all social platforms available for external site
        // Including extended platforms (YouTube, TikTok, etc.)
    }

    @Test
    void localSeo_WorksWithExternalBusiness() {
        // Test GBP, reviews, citations for external business
    }

    @Test
    void cro_RecommendationsGenerated() {
        // Test CRO recommendations for external site
    }

    // ========== UNIFIED DESIGN TESTS ==========

    @Test
    void unifiedSites_ReturnsAllSiteTypes() {
        // GET /api/v1/organizations/{orgId}/sites?hostingType=ALL
        // Must return both Growlyt and External sites in same response
    }

    @Test
    void unifiedSiteCard_SameStructureForBothTypes() {
        // Verify UnifiedSiteDto has same fields regardless of source
    }

    @Test
    void seoAudit_SameScoringAlgorithm() {
        // Same SEO issues on same content should produce same scores
        // regardless of whether site is Growlyt or External
    }

    @Test
    void leadScoring_SameRulesApplied() {
        // Same lead data should produce same scores
        // regardless of whether lead came from Growlyt or External site
    }

    @Test
    void noExternalSitesEndpoint() {
        // Verify /api/v1/organizations/{orgId}/external-sites/* routes
        // are NOT the primary way to access external site data
        // Frontend should use /api/v1/organizations/{orgId}/sites instead
    }
}
```

---

## Updated Story Checklist

### Core Stories (Original)
- [x] BE-340: External Integration Database Schema
- [x] BE-341: External Sites Management API
- [x] BE-342: CMS Connection API
- [x] BE-343: CMS Publishing API
- [x] BE-357: Custom Website Webhook Integration
- [x] BE-344: External SEO Crawler API
- [x] BE-345: Extended Social Platforms API
- [x] BE-346: Influencer Toolkit API
- [x] BE-347: Embeddable Forms API
- [x] FE-340: External Sites Dashboard
- [x] FE-341: CMS Connection Manager
- [x] FE-342: External SEO Audit
- [x] FE-343: Social Publishing Hub
- [x] FE-344: Influencer Toolkit
- [x] FE-345: Embed Form Builder
- [x] INT-160: WordPress REST API Integration
- [x] INT-161: Wix Headless CMS Integration
- [x] INT-162: Shopify Content API Integration
- [x] INT-163: Extended Social Platform OAuth
- [x] INT-164: External SEO Crawler Integration
- [x] INT-165: Embed Form JavaScript Widget
- [x] QA-160: External Integration Test Suite

### Feature Parity Stories (Added for PRD Completeness)
- [x] BE-348: External Site Content Integration Service
- [x] BE-349: External Site Advanced SEO Service
- [x] BE-350: External Site Lead Management Integration
- [x] BE-351: External Site Competitor Analysis Integration
- [x] BE-352: External Site CRO Integration
- [x] BE-353: External Site Local SEO Integration
- [x] BE-354: External Site Reporting Integration
- [x] BE-355: External Site Social Distribution Integration
- [x] BE-356: Unified Site Abstraction Layer
- [x] FE-346: External Site Feature Parity Dashboard
- [x] FE-347: Unified Sites Dashboard
- [x] FE-348: Site Selector Component for Unified Feature Pages
- [x] FE-349: Update Existing Pages with Site Selector
- [x] INT-166: External Site Feature Integration Services
- [x] QA-161: Feature Parity Verification Test Suite

---

## Module Dependencies

```
MOD-17 External Integration
├── MOD-01 Infrastructure (foundation)
├── MOD-02 Authentication (user context)
├── MOD-05 Content Intelligence
│   ├── Content generation for external sites
│   ├── Content calendar for external publishing
│   ├── Content briefs for external keywords
│   └── Keyword research for external domains
├── MOD-06 Technical SEO
│   ├── SEO auditing with same scoring algorithms
│   ├── SEO health history tracking
│   ├── GSC/GA4 integration
│   ├── Index status checking
│   └── Core Web Vitals monitoring
├── MOD-07 Lead Management
│   ├── Lead sync from external forms
│   ├── Lead scoring rules application
│   ├── Nurture sequence enrollment
│   └── Lead activity tracking
├── MOD-08 Competitor Analysis
│   ├── Competitor tracking for external domains
│   ├── Content gap analysis
│   ├── Strategy recommendations
│   └── Market position tracking
├── MOD-10 CRO
│   ├── CRO recommendations from audits
│   ├── Form analytics for embed forms
│   └── Conversion tracking
├── MOD-11 Content Distribution
│   ├── All social platforms (existing + extended)
│   ├── Social analytics
│   ├── Newsletter distribution
│   ├── Content syndication
│   └── Content repurposing
├── MOD-12 Local SEO
│   ├── GBP profile linking
│   ├── Review management
│   └── Citation management
├── MOD-13 Reporting
│   ├── Analytics aggregation
│   ├── Goal tracking
│   ├── Report generation
│   ├── Revenue attribution
│   └── AI insights
└── MOD-14 Integration Hub (OAuth patterns, webhook patterns)
```

**Feature Parity Principle**: External sites must have access to 100% of features available to Growlyt-hosted sites. The only difference is HOW content gets published (via CMS API vs Growlyt's built-in hosting).

---

## Release Criteria

### MOD-17 Ready Criteria

#### UNIFIED EXPERIENCE REQUIREMENTS (BLOCKING - MUST PASS BEFORE RELEASE)

**These requirements are NON-NEGOTIABLE. Module cannot be released without ALL of these passing:**

| # | Requirement | Verification Method |
|---|-------------|-------------------|
| 1 | Single `/sites` page shows ALL sites (Growlyt + External) together | E2E test TC-175 |
| 2 | Filter tabs work: "All Sites" / "Growlyt Hosted" / "External" | E2E test TC-176 |
| 3 | Same `UnifiedSiteCard` component renders both site types | E2E test TC-179 |
| 4 | Site selector appears on `/seo`, `/leads`, `/content`, `/analytics`, `/distribution`, `/competitors`, `/reports` | E2E tests TC-177, TC-178 |
| 5 | NO `/external-sites/*` routes exist (must return 404) | E2E test TC-180 |
| 6 | Unified API `/sites` returns both types | Integration test TC-181 |
| 7 | Same scoring algorithms for both site types | Unit test TC-182 |
| 8 | Same SEO issue types and severities | Unit test verification |
| 9 | Navigation shows "Sites" not "Websites" | Visual QA |
| 10 | Hosting type badge visible on all site cards | Visual QA |

**Release Blocker**: If ANY of these requirements fail, the module CANNOT be released.

#### Core Functionality Requirements
| # | Requirement | Status |
|---|-------------|--------|
| 11 | External Site Management: Sites can be registered and CMS detected | [ ] |
| 12 | CMS Connections: WordPress, Wix, Shopify connections work | [ ] |
| 13 | Content Publishing: Content publishes to external CMS successfully | [ ] |
| 14 | External SEO: Audits complete with issues detected (same scoring as Growlyt sites) | [ ] |
| 15 | Extended Social: YouTube, TikTok, Pinterest connected | [ ] |
| 16 | Influencer Tools: Hashtag research and content ideas work | [ ] |
| 17 | Embed Forms: Forms embeddable and capturing leads | [ ] |

#### Feature Parity Requirements (100% MATCH WITH GROWLYT SITES)
| # | Requirement | Status |
|---|-------------|--------|
| 18 | Content Intelligence: Content generation, calendar, briefs, keywords all work for external sites | [ ] |
| 19 | Advanced SEO: SEO health history, GSC/GA4 integration, index status, Core Web Vitals all available | [ ] |
| 20 | Lead Management: Lead scoring, nurture sequences, activities all apply to external leads | [ ] |
| 21 | Competitor Analysis: Competitors can be tracked and analyzed for external site domains | [ ] |
| 22 | CRO: Recommendations generated, form analytics tracked for external sites | [ ] |
| 23 | Local SEO: GBP linking, reviews, citations available for external businesses | [ ] |
| 24 | Reporting: Full dashboard, goals, reports, revenue attribution for external sites | [ ] |
| 25 | Social Distribution: All platforms, newsletters, syndication, repurposing for external content | [ ] |

#### Quality Requirements
| # | Requirement | Status |
|---|-------------|--------|
| 26 | Test Coverage: > 80% unit, > 60% integration, feature parity tests passing | [ ] |
| 27 | Performance: Crawler respects rate limits, API response < 500ms | [ ] |
| 28 | Security: OAuth tokens encrypted, credentials secure, rate limiting on public endpoints | [ ] |

---

## Research Sources

### WordPress REST API
- [WordPress REST API Authentication Guide 2025](https://oddjar.com/wordpress-rest-api-authentication-guide-2025/)
- [REST API Handbook | Developer.WordPress.org](https://developer.wordpress.org/rest-api/)
- [WordPress REST API: How to Access, Enable, & Use It](https://jetpack.com/resources/wordpress-rest-api/)

### Wix API
- [Wix API Documentation](https://dev.wix.com/docs/api-reference)
- [About OAuth | Wix Developers](https://dev.wix.com/docs/build-apps/develop-your-app/access/authentication/about-oauth)
- [Make REST API Calls Using OAuth](https://dev.wix.com/docs/go-headless/develop-your-project/authentication/oauth/make-rest-api-calls-using-oauth)

### Shopify API
- [Shopify Admin REST API - Blog](https://shopify.dev/docs/api/admin-rest/latest/resources/blog)
- [Shopify Admin REST API - Article](https://shopify.dev/docs/api/admin-rest/latest/resources/article)
- [Shopify REST API Deprecation Notice](https://www.rixxo.com/blog/shopify-rest-api-deprecation-what-you-need-to-know-and-how-to-prepare/)

### Meta (Facebook/Instagram) Graph API
- [Instagram Graph API: Developer Guide 2025](https://elfsight.com/blog/instagram-graph-api-complete-developer-guide-for-2025/)
- [Meta Graph API Considerations](https://data365.co/blog/meta-graph-api)

### YouTube Data API
- [YouTube Data API Reference](https://developers.google.com/youtube/v3/docs)
- [Implementing OAuth 2.0 for YouTube](https://developers.google.com/youtube/v3/guides/authentication)
- [YouTube Upload API Guide 2025](https://getlate.dev/blog/youtube-upload-api)

### X (Twitter) API
- [X API v2 Authentication Mapping](https://docs.x.com/fundamentals/authentication/guides/v2-authentication-mapping)
- [X (Twitter) API Guide 2025](https://getlate.dev/blog/x-api)
- [Create Tweets With X API v2](https://mydeveloperplanet.com/2024/05/01/create-tweets-with-x-api-v2/)

---

## Module Completion Report

**Module**: MOD-17 External Website Integration Engine
**Status**: PENDING IMPLEMENTATION
**Target Completion**: TBD

### Summary
This module enables Growlyt to serve businesses with existing websites through a UNIFIED EXPERIENCE - ONE platform for managing ALL sites (Growlyt-hosted and external) with 100% FEATURE PARITY.

### UNIFIED DESIGN COMPLIANCE CHECKLIST (MANDATORY FOR COMPLETION)

Before marking this module complete, verify:

| Requirement | Verified |
|-------------|----------|
| `/sites` page exists and shows ALL sites | [ ] |
| `/external-sites` route returns 404 | [ ] |
| `UnifiedSiteCard` component used for all site cards | [ ] |
| Site selector present on SEO, Leads, Content, Analytics, Distribution, Competitors, Reports pages | [ ] |
| Filter tabs (All/Growlyt/External) work correctly | [ ] |
| Same scoring algorithms for both site types | [ ] |
| Navigation shows "Sites" label | [ ] |
| Hosting type badges visible | [ ] |
| E2E tests TC-175 through TC-182 passing | [ ] |

**Module completion requires ALL items checked.**

#### Unified Experience (CRITICAL)
- Single `/sites` dashboard showing ALL sites (Growlyt + External) together
- Filter tabs: "All Sites" | "Growlyt Hosted" | "External"
- Same card component with hosting type badge for both types
- Site selector on all feature pages (SEO, Leads, Content, Analytics, etc.)
- NO parallel pages - everything is unified

#### Core Capabilities
- External CMS publishing (WordPress, Wix, Shopify, Ghost, custom)
- External website SEO auditing and monitoring
- Extended social platform support (YouTube, TikTok, Pinterest, Threads)
- Influencer/creator toolkit with hashtag research and content ideas
- Embeddable lead capture forms for external sites
- Unified cross-platform analytics

#### Feature Parity Capabilities (Same as Growlyt Sites)
- Content generation, calendar, briefs, keyword research
- SEO health history, GSC/GA4 integration, index status, Core Web Vitals
- Lead scoring, nurture sequences, lead activities
- Competitor tracking, content gap analysis, strategy recommendations
- CRO recommendations, form analytics, conversion tracking
- GBP linking, review management, citation management
- Full analytics dashboard, goal tracking, report generation, revenue attribution
- All social platforms, newsletters, syndication, content repurposing

### Stories Count

#### Core Stories (Original)
- **Backend Stories**: 8 (BE-340 to BE-347)
- **Frontend Stories**: 6 (FE-340 to FE-345)
- **Integration Stories**: 6 (INT-160 to INT-165)
- **QA Stories**: 1 (QA-160)
- **Subtotal**: 21 stories

#### Unified Experience Stories (Added)
- **Backend Stories**: 1 (BE-356 Unified Site Abstraction Layer)
- **Frontend Stories**: 3 (FE-347 Unified Sites Dashboard, FE-348 Site Selector, FE-349 Page Updates)
- **Subtotal**: 4 stories

#### Feature Parity Stories (Added for PRD Completeness)
- **Backend Stories**: 8 (BE-348 to BE-355)
- **Frontend Stories**: 1 (FE-346)
- **Integration Stories**: 1 (INT-166)
- **QA Stories**: 1 (QA-161)
- **Subtotal**: 11 stories

#### Custom/Native Website Integration (Added)
- **Backend Stories**: 1 (BE-357 Custom Website Webhook Integration)
- **Subtotal**: 1 story

**TOTAL**: 37 stories
