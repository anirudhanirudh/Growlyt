# Growlyt Master Dogfooding and E2E Test Plan

**Version:** 1.0.0
**Date:** 2026-01-06
**Author:** Growlyt QA Team
**Document Type:** Comprehensive Quality Assurance Plan

---

## Table of Contents

0. [Executive Summary](#0-executive-summary)
1. [Prerequisites and Environment Setup](#1-prerequisites-and-environment-setup)
2. [System Inventory](#2-system-inventory)
3. [The Canonical Dogfooding Journey](#3-the-canonical-dogfooding-journey)
4. [Full Feature-by-Feature E2E Test Scripts](#4-full-feature-by-feature-e2e-test-scripts)
5. [Integrations and Webhooks Certification](#5-integrations-and-webhooks-certification)
6. [Observability/Monitoring/Analytics Validation](#6-observabilitymonitoringanalytics-validation)
7. [Security, Permissions, and Compliance Checks](#7-security-permissions-and-compliance-checks)
8. [Performance and Scale Smoke Tests](#8-performance-and-scale-smoke-tests)
9. [Final Release Readiness Checklist](#9-final-release-readiness-checklist)
10. [Appendix](#10-appendix)

---

## 0) Executive Summary

### What This Document Does

This document serves as the authoritative, comprehensive testing and quality assurance plan for the Growlyt platform. It provides:

1. **Complete System Inventory** - Every feature, route, API, and database entity derived from actual codebase scanning
2. **Dogfooding Protocol** - Using Growlyt to market Growlyt, validating the full product journey
3. **E2E Test Scripts** - Click-by-click test procedures for every feature
4. **Integration Certification** - Validation of all external system connections
5. **Security and Compliance Verification** - RBAC, audit, GDPR compliance testing

### Definition of "Done"

A module/feature is considered DONE when:

- [ ] All UI flows execute without errors
- [ ] All API calls return expected responses with proper status codes
- [ ] Database state reflects expected changes
- [ ] Background jobs complete successfully (where applicable)
- [ ] Audit logs are written for sensitive operations
- [ ] Error states are handled gracefully
- [ ] Performance meets acceptable thresholds (<3s page load, <500ms API response)
- [ ] Mobile/responsive layouts render correctly
- [ ] Accessibility requirements pass (keyboard nav, ARIA)

### Environments Supported

| Environment | Backend URL | Frontend URL | Database |
|-------------|-------------|--------------|----------|
| Local Development | `http://localhost:8080` | `http://localhost:3000` | PostgreSQL localhost:5432 |
| Staging | TBD | TBD | TBD |
| Production | TBD | TBD | TBD |

### Safety Notes

- **NEVER run destructive tests on production data**
- **Always verify you are on the correct environment before executing tests**
- **Create test accounts with identifiable naming (e.g., test-qa-*, e2e-*)**
- **Back up database before running bulk/stress tests**
- **Use feature flags to isolate test scenarios**

---

## 1) Prerequisites and Environment Setup

### 1.1 Required Services

| Service | Purpose | Default Port | Version Required |
|---------|---------|--------------|------------------|
| PostgreSQL | Primary Database | 5432 | 15+ |
| Redis (optional) | Caching/Sessions | 6379 | 7+ |
| Java JDK | Backend Runtime | N/A | 21+ |
| Node.js | Frontend Build/Run | N/A | 20+ |
| Docker | Containerization | N/A | 24+ |

### 1.2 Starting the Backend

```bash
# Navigate to backend directory
cd growlyt-backend

# Set environment variables
export SPRING_PROFILES_ACTIVE=local
export DATABASE_URL=jdbc:postgresql://localhost:5432/growlyt
export DATABASE_USERNAME=postgres
export DATABASE_PASSWORD=postgres

# Run with Maven
./mvnw spring-boot:run

# OR build and run JAR
./mvnw clean package -DskipTests
java -jar target/growlyt-*.jar
```

**Expected Output:**
- Application starts on port 8080
- Flyway migrations run automatically
- Console shows: `Started GrowlytApplication in X.XXX seconds`

**Verify Backend Health:**
```bash
curl http://localhost:8080/actuator/health
# Expected: {"status":"UP"}
```

### 1.3 Starting the Frontend

```bash
# Navigate to frontend directory
cd growlyt-frontend

# Install dependencies
npm install

# Set environment variables
export NEXT_PUBLIC_API_URL=http://localhost:8080/api/v1

# Run development server
npm run dev

# OR build and run production
npm run build && npm start
```

**Expected Output:**
- Next.js starts on port 3000
- Console shows: `Ready in X.Xs`

**Verify Frontend:**
- Navigate to `http://localhost:3000`
- Login page should render

### 1.4 Required Environment Variables

**Backend (.env or application-local.yml):**
```yaml
# Database
DATABASE_URL=jdbc:postgresql://localhost:5432/growlyt
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=postgres

# JWT
JWT_SECRET=your-256-bit-secret-key-minimum-32-chars
JWT_EXPIRATION=3600000
JWT_REFRESH_EXPIRATION=604800000

# OpenAI (for content generation)
OPENAI_API_KEY=sk-...

# Stripe (for billing)
STRIPE_API_KEY=sk_test_...
STRIPE_WEBHOOK_SECRET=whsec_...

# Email (for notifications)
SMTP_HOST=smtp.example.com
SMTP_PORT=587
SMTP_USERNAME=...
SMTP_PASSWORD=...
```

**Frontend (.env.local):**
```env
NEXT_PUBLIC_API_URL=http://localhost:8080/api/v1
NEXT_PUBLIC_APP_NAME=Growlyt
NEXT_PUBLIC_SUPPORT_EMAIL=support@growlyt.com
```

### 1.5 Database Migrations Applied

The following migrations should run automatically:

| Version | Description | Tables Created |
|---------|-------------|----------------|
| V1 | Base Schema | `system_config`, `feature_flags`, `audit_log` |
| V2 | User Schema | `users`, `organizations`, `organization_members`, `roles` |
| V3 | Onboarding Schema | `business_profiles`, `target_personas`, `marketing_audits` |
| V4 | Website Schema | `websites`, `pages`, `sections`, `domains` |
| V5 | Content Schema | `articles`, `content_briefs`, `keywords`, `clusters` |
| V6 | SEO Schema | `seo_audits`, `keyword_rankings`, `backlinks` |
| V7 | Lead Schema | `leads`, `capture_forms`, `nurture_sequences`, `email_templates` |
| V8 | Competitor Schema | `competitors`, `competitor_content`, `competitor_keywords` |
| V11 | CRO Engine | `experiments`, `session_recordings`, `heatmaps` |
| V12 | Local SEO | `locations`, `citations`, `reviews`, `gbp_posts` |
| V13 | Distribution | `social_accounts`, `scheduled_posts`, `newsletters` |
| V17 | Reporting | `reports`, `report_templates`, `report_schedules` |
| V18 | AI Assistant | `conversations`, `messages`, `ai_tasks` |
| V19 | Integration Hub | `integrations`, `api_keys`, `webhooks` |
| V23 | Agency Tables | `agencies`, `agency_clients`, `white_label_settings`, `agency_templates`, `impersonation_sessions`, `bulk_action_jobs` |
| V24 | Enterprise Tables | `team_invitations`, `custom_roles`, `role_permissions`, `sso_configurations`, `security_settings`, `enterprise_audit_log`, `gdpr_requests`, `session_logs`, `user_mfa_settings` |
| V25 | Strategic Differentiation | `industry_verticals`, `industry_templates`, `content_roi`, `autopilot_configs`, `content_steal_jobs`, `agency_partners`, `agency_white_label_configs`, `free_tool_usage` |

**Verify Migrations:**
```sql
SELECT version, description, success, installed_on
FROM flyway_schema_history
ORDER BY installed_rank;
```

### 1.6 Seed Data Instructions

```bash
# Run seed SQL files (executed automatically by migrations V27, V30, V32)
# Or manually via:
psql -U postgres -d growlyt -f growlyt-backend/src/main/resources/db/migration/V27__agency_seed_data.sql
psql -U postgres -d growlyt -f growlyt-backend/src/main/resources/db/migration/V30__enterprise_seed_data.sql
psql -U postgres -d growlyt -f growlyt-backend/src/main/resources/db/migration/V32__strategic_differentiation_seed_data.sql
```

### 1.7 Test Accounts

| Role | Email | Password | Organization | Purpose |
|------|-------|----------|--------------|---------|
| Super Admin | admin@growlyt.test | TestPass123! | System | Full system access |
| Org Owner | owner@testorg.com | TestPass123! | TestOrg | Owner-level testing |
| Org Admin | admin@testorg.com | TestPass123! | TestOrg | Admin role testing |
| Org Editor | editor@testorg.com | TestPass123! | TestOrg | Editor role testing |
| Org Viewer | viewer@testorg.com | TestPass123! | TestOrg | Viewer role testing |
| Agency Admin | agency@growlyt.test | TestPass123! | TestAgency | Agency portal testing |
| Agency Client | client@testagency.com | TestPass123! | ClientOrg | Client perspective testing |

**Create via SQL:**
```sql
-- See V31__test_users_with_roles.sql for complete seed data
```

### 1.8 How to Reset to Clean State

```bash
# Drop and recreate database
psql -U postgres -c "DROP DATABASE IF EXISTS growlyt;"
psql -U postgres -c "CREATE DATABASE growlyt;"

# Run backend to apply migrations
cd growlyt-backend && ./mvnw spring-boot:run

# Or just clear data while preserving schema
psql -U postgres -d growlyt -c "TRUNCATE TABLE users, organizations, agencies CASCADE;"
```

---

## 2) System Inventory

### 2.1 Frontend Routes Inventory

#### Core Navigation Routes

| Module | UI Route | Menu Path | Page Component | Status |
|--------|----------|-----------|----------------|--------|
| **Dashboard** | `/dashboard` | Dashboard | `app/dashboard/page.tsx` | [ ] |
| **Websites** | `/websites` | Websites | `app/websites/page.tsx` | [ ] |
| Website Detail | `/websites/[websiteId]` | - | `app/websites/[websiteId]/page.tsx` | [ ] |
| Website Theme | `/websites/[websiteId]/theme` | - | `app/websites/[websiteId]/theme/page.tsx` | [ ] |
| Website Media | `/websites/[websiteId]/media` | - | `app/websites/[websiteId]/media/page.tsx` | [ ] |
| Website Preview | `/websites/[websiteId]/preview` | - | `app/websites/[websiteId]/preview/page.tsx` | [ ] |
| Website Domains | `/websites/[websiteId]/domains` | - | `app/websites/[websiteId]/domains/page.tsx` | [ ] |
| Website Publish | `/websites/[websiteId]/publish` | - | `app/websites/[websiteId]/publish/page.tsx` | [ ] |
| Website SEO | `/websites/[websiteId]/seo` | - | `app/websites/[websiteId]/seo/page.tsx` | [ ] |
| Website Generate | `/websites/generate` | - | `app/websites/generate/page.tsx` | [ ] |
| **Content** | `/content` | Content | `app/content/page.tsx` | [ ] |
| Content Strategy | `/content/strategy` | Content > Strategy | `app/content/strategy/page.tsx` | [ ] |
| Content Calendar | `/content/calendar` | Content > Calendar | `app/content/calendar/page.tsx` | [ ] |
| Content Library | `/content/library` | Content > Library | `app/content/library/page.tsx` | [ ] |
| Content Keywords | `/content/keywords` | Content > Keywords | `app/content/keywords/page.tsx` | [ ] |
| Content Create | `/content/create` | Content > Create | `app/content/create/page.tsx` | [ ] |
| Content Refresh | `/content/refresh` | Content > Refresh | `app/content/refresh/page.tsx` | [ ] |
| Article Edit | `/content/articles/[articleId]/edit` | - | `app/content/articles/[articleId]/edit/page.tsx` | [ ] |
| New Article | `/content/articles/new` | - | `app/content/articles/new/page.tsx` | [ ] |
| **SEO** | `/seo` | SEO | `app/seo/page.tsx` | [ ] |
| **CRO Engine** | `/cro` | CRO Engine | `app/cro/page.tsx` | [ ] |
| CRO Experiments | `/cro/experiments` | CRO > Experiments | `app/cro/experiments/page.tsx` | [ ] |
| CRO Sessions | `/cro/sessions` | CRO > Sessions | `app/cro/sessions/page.tsx` | [ ] |
| CRO Heatmaps | `/cro/heatmaps` | CRO > Heatmaps | `app/cro/heatmaps/page.tsx` | [ ] |
| CRO Forms | `/cro/forms` | CRO > Forms | `app/cro/forms/page.tsx` | [ ] |
| CRO Personalization | `/cro/personalization` | CRO > Personalization | `app/cro/personalization/page.tsx` | [ ] |
| CRO Recommendations | `/cro/recommendations` | CRO > Recommendations | `app/cro/recommendations/page.tsx` | [ ] |
| **Local SEO** | `/local-seo` | Local SEO | `app/local-seo/page.tsx` | [ ] |
| Local Locations | `/local-seo/locations` | Local SEO > Locations | `app/local-seo/locations/page.tsx` | [ ] |
| Local GBP | `/local-seo/gbp` | Local SEO > GBP | `app/local-seo/gbp/page.tsx` | [ ] |
| Local Citations | `/local-seo/citations` | Local SEO > Citations | `app/local-seo/citations/page.tsx` | [ ] |
| Local Reviews | `/local-seo/reviews` | Local SEO > Reviews | `app/local-seo/reviews/page.tsx` | [ ] |
| **Distribution** | `/distribution` | Distribution | `app/distribution/page.tsx` | [ ] |
| Distribution Accounts | `/distribution/accounts` | Distribution > Accounts | `app/distribution/accounts/page.tsx` | [ ] |
| Distribution Compose | `/distribution/compose` | Distribution > Compose | `app/distribution/compose/page.tsx` | [ ] |
| Distribution Calendar | `/distribution/calendar` | Distribution > Calendar | `app/distribution/calendar/page.tsx` | [ ] |
| Distribution Repurpose | `/distribution/repurpose` | Distribution > Repurpose | `app/distribution/repurpose/page.tsx` | [ ] |
| Distribution Syndication | `/distribution/syndication` | Distribution > Syndication | `app/distribution/syndication/page.tsx` | [ ] |
| Distribution Newsletters | `/distribution/newsletters` | Distribution > Newsletters | `app/distribution/newsletters/page.tsx` | [ ] |
| Distribution Analytics | `/distribution/analytics` | Distribution > Analytics | `app/distribution/analytics/page.tsx` | [ ] |
| **Leads** | `/leads` | Leads | `app/leads/page.tsx` | [ ] |
| All Leads | `/leads/all` | Leads > All | `app/leads/all/page.tsx` | [ ] |
| Lead Detail | `/leads/[leadId]` | - | `app/leads/[leadId]/page.tsx` | [ ] |
| Lead Forms | `/leads/forms` | Leads > Forms | `app/leads/forms/page.tsx` | [ ] |
| Lead Sequences | `/leads/sequences` | Leads > Sequences | `app/leads/sequences/page.tsx` | [ ] |
| Lead Templates | `/leads/templates` | Leads > Templates | `app/leads/templates/page.tsx` | [ ] |
| Lead Scoring | `/leads/scoring` | Leads > Scoring | `app/leads/scoring/page.tsx` | [ ] |
| **Competitors** | `/competitors` | Competitors | `app/competitors/page.tsx` | [ ] |
| Competitor Detail | `/competitors/[competitorId]` | - | `app/competitors/[competitorId]/page.tsx` | [ ] |
| **Analytics** | `/analytics` | Analytics | `app/analytics/page.tsx` | [ ] |
| Traffic Analytics | `/analytics/traffic` | Analytics > Traffic | `app/analytics/traffic/page.tsx` | [ ] |
| Revenue Analytics | `/analytics/revenue` | Analytics > Revenue | `app/analytics/revenue/page.tsx` | [ ] |
| Goals Analytics | `/analytics/goals` | Analytics > Goals | `app/analytics/goals/page.tsx` | [ ] |
| Reports | `/analytics/reports` | Analytics > Reports | `app/analytics/reports/page.tsx` | [ ] |
| Transparency | `/analytics/transparency` | Analytics > Transparency | `app/analytics/transparency/page.tsx` | [ ] |
| **AI Assistant** | `/assistant` | AI Assistant | `app/assistant/page.tsx` | [ ] |
| Assistant History | `/assistant/history` | AI Assistant > History | `app/assistant/history/page.tsx` | [ ] |
| Assistant Settings | `/assistant/settings` | AI Assistant > Settings | `app/assistant/settings/page.tsx` | [ ] |
| **Integrations** | `/integrations` | Integrations | `app/integrations/page.tsx` | [ ] |
| API Keys | `/integrations/api-keys` | Integrations > API Keys | `app/integrations/api-keys/page.tsx` | [ ] |
| Webhooks | `/integrations/webhooks` | Integrations > Webhooks | `app/integrations/webhooks/page.tsx` | [ ] |
| Data | `/integrations/data` | Integrations > Data | `app/integrations/data/page.tsx` | [ ] |
| **Free Tools** | `/tools` | Free Tools | `app/tools/page.tsx` (if exists) | [ ] |

#### Agency Module Routes (MOD-14)

| Route | Description | Page Component | Status |
|-------|-------------|----------------|--------|
| `/agency` | Agency Dashboard | `app/agency/page.tsx` | [ ] |
| `/agency/clients` | Client Management | `app/agency/clients/page.tsx` | [ ] |
| `/agency/templates` | Reusable Templates | `app/agency/templates/page.tsx` | [ ] |
| `/agency/white-label` | White-Label Settings | `app/agency/white-label/page.tsx` | [ ] |

#### Enterprise/Settings Routes (MOD-16)

| Route | Description | Page Component | Status |
|-------|-------------|----------------|--------|
| `/settings` | Settings Overview | `app/settings/page.tsx` | [ ] |
| `/settings/profile` | User Profile | `app/settings/profile/page.tsx` | [ ] |
| `/settings/organization` | Org Settings | `app/settings/organization/page.tsx` | [ ] |
| `/settings/billing` | Billing & Plans | `app/settings/billing/page.tsx` | [ ] |
| `/settings/team/roles` | Custom Roles | `app/settings/team/roles/page.tsx` | [ ] |
| `/settings/security` | Security Settings | `app/settings/security/page.tsx` | [ ] |
| `/settings/audit-log` | Audit Log Viewer | `app/settings/audit-log/page.tsx` | [ ] |
| `/settings/compliance` | GDPR Compliance | `app/settings/compliance/page.tsx` | [ ] |
| `/settings/industry` | Industry Settings | `app/settings/industry/page.tsx` | [ ] |

#### Auth Routes

| Route | Description | Page Component | Status |
|-------|-------------|----------------|--------|
| `/login` | Login Page | `app/login/page.tsx` | [ ] |
| `/register` | Registration | `app/register/page.tsx` | [ ] |
| `/forgot-password` | Password Reset Request | `app/forgot-password/page.tsx` | [ ] |
| `/reset-password` | Password Reset | `app/reset-password/page.tsx` | [ ] |
| `/verify-email` | Email Verification | `app/verify-email/page.tsx` | [ ] |
| `/verify-email/pending` | Verification Pending | `app/verify-email/pending/page.tsx` | [ ] |
| `/onboarding` | Onboarding Flow | `app/onboarding/page.tsx` | [ ] |

### 2.2 Backend API Endpoints Inventory

#### Authentication APIs (`/api/v1/auth/*`)

| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/auth/login` | POST | No | User login |
| `/auth/register` | POST | No | New user registration |
| `/auth/logout` | POST | Yes | Logout current session |
| `/auth/logout-all` | POST | Yes | Logout all sessions |
| `/auth/refresh` | POST | No | Refresh access token |
| `/auth/forgot-password` | POST | No | Request password reset |
| `/auth/reset-password` | POST | No | Reset password with token |
| `/auth/verify-email` | POST | No | Verify email address |
| `/auth/resend-verification` | POST | No | Resend verification email |
| `/auth/check-email` | GET | No | Check email availability |

#### User APIs (`/api/v1/users/*`)

| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/users/me` | GET | Yes | Get current user profile |
| `/users/me` | PUT | Yes | Update profile |
| `/users/me/password` | PUT | Yes | Change password |
| `/users/me/avatar` | POST | Yes | Upload avatar |
| `/users/me/avatar` | DELETE | Yes | Delete avatar |

#### Organization APIs (`/api/v1/organizations/*`)

| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/organizations` | GET | Yes | List user's organizations |
| `/organizations` | POST | Yes | Create organization |
| `/organizations/{id}` | GET | Yes | Get organization |
| `/organizations/{id}` | PUT | Yes | Update organization |
| `/organizations/{id}/members` | GET | Yes | List members |
| `/organizations/{id}/invite` | POST | Yes | Invite member |

#### Content Engine APIs (`/api/v1/organizations/{orgId}/*`)

| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/keywords` | GET | Yes | List keywords |
| `/keywords` | POST | Yes | Create keyword |
| `/keywords/{id}` | GET/PUT/DELETE | Yes | Keyword CRUD |
| `/keywords/research` | POST | Yes | Start keyword research |
| `/keywords/quick-wins` | GET | Yes | Get quick win keywords |
| `/clusters` | GET/POST | Yes | Keyword clusters |
| `/clusters/{id}` | GET/PUT/DELETE | Yes | Cluster CRUD |
| `/briefs` | GET/POST | Yes | Content briefs |
| `/briefs/generate` | POST | Yes | AI generate brief |
| `/articles` | GET/POST | Yes | Articles |
| `/articles/{id}` | GET/PUT/DELETE | Yes | Article CRUD |
| `/articles/generate` | POST | Yes | AI generate article |
| `/articles/{id}/publish` | POST | Yes | Publish article |
| `/articles/{id}/analyze-seo` | POST | Yes | SEO analysis |
| `/calendar` | GET/POST | Yes | Content calendar |
| `/refresh` | GET | Yes | Content refresh tasks |
| `/refresh/scan` | POST | Yes | Scan for refresh needs |

#### Lead Management APIs (`/api/v1/organizations/{orgId}/*`)

| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/leads` | GET/POST | Yes | Leads CRUD |
| `/leads/{id}` | GET/PUT/DELETE | Yes | Lead management |
| `/leads/{id}/tags` | POST/DELETE | Yes | Manage tags |
| `/leads/{id}/status` | POST | Yes | Update status |
| `/leads/{id}/score` | GET | Yes | Score breakdown |
| `/leads/{id}/activities` | GET | Yes | Lead activities |
| `/leads/{id}/notes` | GET/POST | Yes | Lead notes |
| `/leads/capture` | POST | **No** | Public lead capture |
| `/forms` | GET/POST | Yes | Capture forms |
| `/forms/{id}` | GET/PUT/DELETE | Yes | Form management |
| `/forms/{id}/embed` | GET | Yes | Get embed code |
| `/sequences` | GET/POST | Yes | Nurture sequences |
| `/sequences/{id}/activate` | POST | Yes | Activate sequence |
| `/sequences/{id}/enroll/{leadId}` | POST | Yes | Enroll lead |
| `/scoring-rules` | GET/POST | Yes | Scoring rules |
| `/email-templates` | GET/POST | Yes | Email templates |

#### Agency APIs (`/api/v1/agency/*`) - MOD-14

| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/agency/dashboard` | GET | Yes | Agency dashboard |
| `/agency/clients` | GET/POST | Yes | Client list/create |
| `/agency/clients/{id}` | GET/PUT/DELETE | Yes | Client CRUD |
| `/agency/clients/{id}/impersonate` | POST | Yes | Start impersonation |
| `/agency/impersonation/exit` | POST | Yes | Exit impersonation |
| `/agency/impersonation/status` | GET | Yes | Check impersonation |
| `/agency/white-label` | GET/PUT | Yes | White-label settings |
| `/agency/white-label/verify-domain` | POST | Yes | Verify custom domain |
| `/agency/templates` | GET/POST | Yes | Agency templates |
| `/agency/templates/{id}/apply` | POST | Yes | Apply template to clients |
| `/agency/bulk-action` | POST | Yes | Start bulk action |
| `/agency/bulk-action/{id}` | GET | Yes | Check bulk action status |
| `/agency/billing` | GET | Yes | Billing overview |
| `/agency/billing/history` | GET | Yes | Billing history |

#### Enterprise APIs (`/api/v1/*`) - MOD-16

| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/team/members` | GET/POST | Yes | Team members |
| `/team/members/{id}` | GET/PUT/DELETE | Yes | Member management |
| `/team/invitations/{id}/resend` | POST | Yes | Resend invitation |
| `/team/roles` | GET/POST | Yes | Custom roles |
| `/team/roles/{id}` | GET/PUT/DELETE | Yes | Role CRUD |
| `/team/roles/permissions` | GET | Yes | Available permissions |
| `/security/sso` | GET/PUT | Yes | SSO configuration |
| `/security/sso/test` | POST | Yes | Test SSO config |
| `/security/settings` | GET/PUT | Yes | Security settings |
| `/security/sessions` | GET | Yes | Active sessions |
| `/security/sessions/{id}/terminate` | POST | Yes | Terminate session |
| `/audit-log` | GET | Yes | Audit log entries |
| `/audit-log/export` | POST | Yes | Export audit data |
| `/audit-log/retention` | PUT | Yes | Set retention |
| `/compliance/gdpr` | GET | Yes | GDPR dashboard |
| `/compliance/gdpr/requests` | GET | Yes | GDPR requests list |
| `/compliance/gdpr/export` | POST | Yes | Data export request |
| `/compliance/gdpr/delete` | POST | Yes | Data deletion request |

#### Strategic Differentiation APIs (`/api/v1/*`) - MOD-17

| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/industries` | GET | Yes | List industry verticals |
| `/industries/{id}/templates` | GET | Yes | Industry templates |
| `/industries/{id}/templates/{tid}/use` | POST | Yes | Use template |
| `/industries/{id}/keywords` | GET | Yes | Industry keywords |
| `/organizations/{orgId}/roi/dashboard` | GET | Yes | Content ROI dashboard |
| `/organizations/{orgId}/roi/articles/{id}` | GET | Yes | Article ROI |
| `/organizations/{orgId}/roi/recalculate` | POST | Yes | Force recalculate |
| `/organizations/{orgId}/autopilot/config` | GET/PUT | Yes | Autopilot config |
| `/organizations/{orgId}/autopilot/rules` | GET/POST | Yes | Autopilot rules |
| `/organizations/{orgId}/autopilot/trigger` | POST | Yes | Manual trigger |
| `/organizations/{orgId}/autopilot/executions` | GET | Yes | Execution history |
| `/organizations/{orgId}/content-steal/analyze` | POST | Yes | Analyze competitor |
| `/organizations/{orgId}/content-steal/execute` | POST | Yes | Execute steal |
| `/organizations/{orgId}/benchmarks` | GET | Yes | Industry benchmarks |
| `/organizations/{orgId}/benchmarks/comparison` | GET | Yes | Benchmark comparison |
| `/partner/apply` | POST | Yes | Agency partner app |
| `/partner/dashboard` | GET | Yes | Partner dashboard |
| `/partner/clients` | GET/POST | Yes | Partner clients |
| `/partner/white-label` | GET/PUT | Yes | White-label config |

#### Free Tools APIs (Public)

| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/tools/seo-audit` | POST | No | Free SEO audit |
| `/tools/content-grader` | POST | No | Free content grader |
| `/tools/headline-analyzer` | POST | No | Free headline analyzer |
| `/tools/keyword-checker` | POST | No | Free keyword checker |

### 2.3 Database Entities Inventory

#### Core Tables

| Table | Module | Description |
|-------|--------|-------------|
| `users` | Auth | User accounts |
| `organizations` | Core | Organization/tenants |
| `organization_members` | Core | User-org relationships |
| `roles` | Auth | System roles |
| `email_verification_tokens` | Auth | Email verification |
| `password_reset_tokens` | Auth | Password resets |

#### Agency Module Tables (V23)

| Table | Description |
|-------|-------------|
| `agencies` | Agency accounts |
| `agency_clients` | Client relationships |
| `white_label_settings` | Branding config |
| `agency_templates` | Reusable templates |
| `template_applications` | Template usage tracking |
| `agency_billing` | Monthly billing |
| `client_seats` | User seats per client |
| `agency_audit_log` | Agency actions audit |
| `impersonation_sessions` | Client impersonation |
| `bulk_action_jobs` | Bulk operations |
| `domain_verifications` | Domain verification |
| `agency_plan_pricing` | Plan pricing reference |

#### Enterprise Module Tables (V24)

| Table | Description |
|-------|-------------|
| `team_invitations` | Team invites |
| `custom_roles` | Custom role definitions |
| `role_permissions` | Permission mappings |
| `sso_configurations` | SSO/SAML config |
| `security_settings` | Security policies |
| `enterprise_audit_log` | Detailed audit trail |
| `gdpr_requests` | Data subject requests |
| `cookie_consents` | Cookie consent records |
| `session_logs` | Session tracking |
| `activity_comments` | Collaboration comments |
| `task_assignments` | Task assignments |
| `audit_log_retention` | Retention config |
| `user_mfa_settings` | MFA configuration |
| `permission_categories` | Permission categories |
| `permissions` | Permission definitions |

#### Differentiation Module Tables (V25)

| Table | Description |
|-------|-------------|
| `industry_verticals` | Industry categories |
| `industry_templates` | Industry content templates |
| `industry_keywords` | Pre-researched keywords |
| `content_roi` | ROI tracking per article |
| `roi_attribution_events` | Attribution events |
| `autopilot_configs` | Autopilot settings |
| `autopilot_rules` | Conditional rules |
| `autopilot_executions` | Execution history |
| `content_steal_jobs` | Competitor content jobs |
| `agency_partners` | Partner program |
| `agency_partner_clients` | Partner clients |
| `agency_partner_commissions` | Commission payouts |
| `agency_white_label_configs` | Partner white-label |
| `industry_vertical_benchmarks` | Industry benchmarks |
| `aggregated_insights` | Cross-customer insights |
| `free_tool_usage` | Free tool tracking |

### 2.4 Feature Flags

| Flag Key | Name | Default | Description |
|----------|------|---------|-------------|
| `white_label` | White Label | true | Agency white-label features |
| `strategic_differentiation` | Strategic Differentiation | true | Differentiation module |
| `content_roi_tracking` | Content ROI Tracking | true | ROI tracking |
| `autopilot_mode` | Autopilot Mode | true | Automated content |
| `competitor_steal` | Competitor Steal | true | Competitor analysis |
| `industry_benchmarks` | Industry Benchmarks | true | Benchmark comparisons |
| `free_tools` | Free Public Tools | true | Lead gen tools |
| `agency_partner_program` | Agency Partner Program | true | Partner program |

### 2.5 Background Jobs

| Job Name | Schedule | Description |
|----------|----------|-------------|
| `KeywordRankingJob` | Daily 2 AM | Update keyword rankings |
| `ContentRefreshScanJob` | Weekly | Scan for stale content |
| `AutopilotExecutionJob` | Configurable | Run autopilot generation |
| `RoiCalculationJob` | Daily | Recalculate content ROI |
| `SessionCleanupJob` | Hourly | Clean expired sessions |
| `AuditLogRetentionJob` | Daily | Purge old audit logs |
| `ImpersonationExpiryJob` | Every 15 min | Expire impersonation sessions |
| `BulkActionProcessorJob` | On-demand | Process bulk actions |

---

## 3) The Canonical Dogfooding Journey

### Mission: Use Growlyt to Market Growlyt

This section defines the exact workflow to set up Growlyt to market itself, validating every major feature through real usage.

### Journey Overview

```
1. Register/Login -> 2. Onboarding -> 3. Brand Setup -> 4. ICP Definition ->
5. Offer Definition -> 6. Funnel Creation -> 7. Landing Page -> 8. SEO Setup ->
9. Content Engine -> 10. Distribution -> 11. Lead Capture -> 12. Analytics
```

---

### Step 1: User Registration and Login

**Purpose:** Validate authentication flow and account creation

**Where to Click:**
1. Navigate to `http://localhost:3000/register`
2. Fill registration form

**What to Enter:**
```
First Name: Growlyt
Last Name: Test
Email: growlyt-test@growlyt.com
Password: GrowlytTest2024!
Organization Name: Growlyt Marketing
Industry: SaaS & Technology
Agree to Terms: Check
```

**What to Click:**
- Click "Create Account" button

**Expected Output:**
- Success message: "Account created! Please check your email to verify."
- Redirect to `/verify-email/pending`
- Email sent (check SMTP logs or mailbox)

**How to Verify:**
- **UI:** See pending verification page
- **API:** `POST /auth/register` returned 201
- **DB:** `SELECT * FROM users WHERE email = 'growlyt-test@growlyt.com';`
- **DB:** `SELECT * FROM email_verification_tokens WHERE user_id = '<user_id>';`

**Failure Modes:**
- Email already exists (409 Conflict)
- Password too weak (400 Bad Request)
- Terms not agreed (400 Bad Request)
- SMTP failure (email not sent, but account created)

**Artifacts Produced:**
- User record in `users` table
- Organization record in `organizations` table
- Email verification token
- Verification email sent

---

### Step 2: Email Verification

**Purpose:** Complete email verification flow

**Where to Click:**
1. Open verification email
2. Click verification link (or copy token)
3. Navigate to `/verify-email?token=<token>`

**What to Enter:**
- Token from email (auto-filled from URL)

**Expected Output:**
- Success message: "Email verified successfully!"
- Redirect to `/login`

**How to Verify:**
- **UI:** Success toast displayed
- **API:** `POST /auth/verify-email` returned 200
- **DB:** `SELECT email_verified_at FROM users WHERE email = 'growlyt-test@growlyt.com';` (not null)

---

### Step 3: Login

**Purpose:** Validate login and JWT token generation

**Where to Click:**
1. Navigate to `http://localhost:3000/login`
2. Fill login form

**What to Enter:**
```
Email: growlyt-test@growlyt.com
Password: GrowlytTest2024!
Remember me: Check
```

**What to Click:**
- Click "Sign In" button

**Expected Output:**
- Redirect to `/dashboard` (or `/onboarding` if first login)
- User name displayed in header
- Access token stored in localStorage/cookies

**How to Verify:**
- **UI:** Dashboard loads, user avatar/name visible
- **API:** `POST /auth/login` returned 200 with `accessToken`
- **Browser:** Check localStorage for `accessToken`
- **DB:** Optional session log created

---

### Step 4: Onboarding - Business Profile

**Purpose:** Complete onboarding and generate business profile

**Where to Click:**
1. Navigate to `/onboarding` (or auto-redirect)
2. Click "Get Started"

**What to Enter (Step 1 - Business Info):**
```
Company Name: Growlyt
Website URL: https://growlyt.com
Industry: SaaS & Technology
Company Size: 11-50 employees
Business Model: B2B
What do you sell: AI-powered marketing automation platform
```

**What to Click:**
- Click "Analyze My Business" or "Generate Profile"

**Expected Output:**
- Loading spinner while AI analyzes
- Business profile generated with:
  - Value proposition
  - Key differentiators
  - Target audience summary
  - Recommended marketing channels

**How to Verify:**
- **UI:** Business profile card displayed with generated content
- **API:** `POST /business-profile/generate` returned 202
- **API:** Poll `GET /business-profile/generate/{taskId}` until complete
- **DB:** `SELECT * FROM business_profiles WHERE organization_id = '<org_id>';`

---

### Step 5: Onboarding - Target Personas

**Purpose:** Define and AI-generate target personas

**Where to Click:**
1. Continue onboarding flow
2. Click "Generate Personas" or add manually

**What to Enter:**
```
(AI Generation option)
Number of personas: 3
Base on: Business Profile

(Manual option)
Persona Name: Marketing Manager Mary
Job Title: VP of Marketing
Company Size: Mid-market (100-500 employees)
Pain Points: Manual content creation, poor SEO, low lead quality
Goals: Increase organic traffic, generate qualified leads, prove ROI
```

**Expected Output:**
- 3 detailed persona cards generated:
  - Marketing Manager Mary
  - Startup Founder Sam
  - Agency Owner Alex

**How to Verify:**
- **UI:** Persona cards displayed with demographics, pain points, goals
- **API:** `POST /personas/generate` or `POST /personas`
- **DB:** `SELECT * FROM target_personas WHERE organization_id = '<org_id>';`

---

### Step 6: Website Creation

**Purpose:** Create a marketing website for Growlyt

**Where to Click:**
1. Navigate to `/websites`
2. Click "Create New Website" or "Generate Website"

**What to Enter:**
```
Website Name: Growlyt Marketing Site
Subdomain: growlyt (growlyt.yourapp.com)
Website Type: Marketing / Landing Page
Primary Goal: Lead Generation
```

**What to Click:**
- Click "Generate Website" for AI-generated pages
- OR "Start from Scratch" for manual

**Expected Output:**
- Website created with:
  - Home page
  - Features page
  - Pricing page
  - Contact page
  - Blog (optional)

**How to Verify:**
- **UI:** Website appears in `/websites` list
- **API:** `POST /websites` returned 201
- **DB:** `SELECT * FROM websites WHERE organization_id = '<org_id>';`
- **DB:** `SELECT * FROM pages WHERE website_id = '<website_id>';`

---

### Step 7: Content Strategy Setup

**Purpose:** Define keyword strategy and content clusters

**Where to Click:**
1. Navigate to `/content/strategy`
2. Click "Start Keyword Research"

**What to Enter:**
```
Seed Keywords:
- marketing automation
- ai content generation
- seo tools
- lead capture software
- content marketing platform

Competitor URLs:
- https://hubspot.com
- https://semrush.com
- https://jasper.ai
```

**What to Click:**
- Click "Research Keywords"

**Expected Output:**
- 50-200 keyword opportunities discovered
- Keywords grouped by:
  - Intent (informational, transactional, etc.)
  - Search volume
  - Difficulty
- Quick win opportunities highlighted

**How to Verify:**
- **UI:** Keywords displayed in table with metrics
- **API:** `POST /organizations/{orgId}/keywords/research` returned task
- **API:** Poll status until complete
- **DB:** `SELECT COUNT(*) FROM keywords WHERE organization_id = '<org_id>';`

---

### Step 8: Content Calendar Setup

**Purpose:** Plan content publishing schedule

**Where to Click:**
1. Navigate to `/content/calendar`
2. Click "Add Entry" or "Auto-Schedule"

**What to Enter:**
```
(Auto-schedule)
Target posts per week: 2
Preferred days: Tuesday, Thursday
Preferred time: 9:00 AM
Topic mix: 60% informational, 30% commercial, 10% seasonal
```

**Expected Output:**
- Calendar populated with scheduled content slots
- Each entry shows:
  - Target keyword
  - Content type
  - Status (planned/in-progress/published)

**How to Verify:**
- **UI:** Calendar view shows upcoming content
- **API:** `POST /organizations/{orgId}/calendar/optimize`
- **DB:** `SELECT * FROM content_calendar WHERE organization_id = '<org_id>';`

---

### Step 9: AI Content Generation

**Purpose:** Generate blog article using AI

**Where to Click:**
1. Navigate to `/content/create` or click "Generate Article" from calendar
2. Select a keyword or brief

**What to Enter:**
```
Target Keyword: "marketing automation for small business"
Content Type: Blog Post
Target Word Count: 2000
Tone: Professional but friendly
Include FAQ: Yes
Include Statistics: Yes
```

**What to Click:**
- Click "Generate Article"

**Expected Output:**
- Article generated with:
  - SEO-optimized title
  - Meta description
  - 2000+ word content
  - Proper heading structure (H2, H3)
  - Internal link suggestions
  - FAQ section

**How to Verify:**
- **UI:** Article appears in editor with generated content
- **API:** `POST /organizations/{orgId}/articles/generate` returned task
- **API:** Poll status, then view article
- **DB:** `SELECT * FROM articles WHERE organization_id = '<org_id>' ORDER BY created_at DESC LIMIT 1;`

**Performance Check:**
- Generation should complete in < 60 seconds for standard article
- Quality: SEO score > 75

---

### Step 10: Lead Capture Form Setup

**Purpose:** Create lead capture form for website

**Where to Click:**
1. Navigate to `/leads/forms`
2. Click "Create Form"

**What to Enter:**
```
Form Name: Growlyt Demo Request
Form Type: Contact Form
Fields:
  - First Name (required)
  - Last Name (required)
  - Email (required)
  - Company Name (required)
  - Company Size (dropdown)
  - Message (textarea, optional)

Submit Button Text: Request Demo
Thank You Message: Thanks! We'll be in touch within 24 hours.
Auto-assign to: [Select user]
Tags to add: demo-request, inbound
```

**What to Click:**
- Click "Create Form"

**Expected Output:**
- Form created and ready for embedding
- Embed code available (JavaScript snippet)

**How to Verify:**
- **UI:** Form appears in forms list with "Active" status
- **API:** `POST /organizations/{orgId}/forms` returned 201
- **DB:** `SELECT * FROM capture_forms WHERE organization_id = '<org_id>';`

---

### Step 11: Lead Capture Test

**Purpose:** Submit a test lead through the form

**Where to Click:**
1. Navigate to form preview or embed on test page
2. Fill and submit form

**What to Enter:**
```
First Name: Test
Last Name: Lead
Email: testlead@example.com
Company: Example Corp
Company Size: 11-50
Message: I'd like a demo of the platform
```

**What to Click:**
- Click "Request Demo" (submit button)

**Expected Output:**
- Thank you message displayed
- Lead captured in system

**How to Verify:**
- **UI:** Navigate to `/leads/all`, see new lead
- **API:** `POST /leads/capture` returned 201
- **DB:** `SELECT * FROM leads WHERE email = 'testlead@example.com';`
- **DB:** Lead should have:
  - Status: NEW
  - Source: FORM
  - Tags: demo-request, inbound
  - Attribution: form_id

---

### Step 12: Analytics Verification

**Purpose:** Verify analytics and attribution are working

**Where to Click:**
1. Navigate to `/analytics`
2. Review dashboard metrics

**What to Verify:**
- Traffic metrics updating (if tracking installed)
- Lead count showing 1
- Source attribution correct

**How to Verify:**
- **UI:** Dashboard shows updated metrics
- **API:** `GET /sites/{siteId}/analytics/overview`
- **DB:** Lead has proper attribution fields populated

---

### Dogfooding Journey Completion Checklist

| Step | Feature | Status | Notes |
|------|---------|--------|-------|
| 1 | User Registration | [ ] | |
| 2 | Email Verification | [ ] | |
| 3 | Login | [ ] | |
| 4 | Business Profile | [ ] | |
| 5 | Target Personas | [ ] | |
| 6 | Website Creation | [ ] | |
| 7 | Content Strategy | [ ] | |
| 8 | Content Calendar | [ ] | |
| 9 | AI Content Generation | [ ] | |
| 10 | Lead Form Setup | [ ] | |
| 11 | Lead Capture | [ ] | |
| 12 | Analytics | [ ] | |

**End State:**
- Organization fully set up
- Website created with pages
- At least 1 article generated and published
- Lead form active
- 1 lead captured with proper attribution

---

## 4) Full Feature-by-Feature E2E Test Scripts

### 4.1 Authentication Module Tests

#### TEST-AUTH-001: User Registration

**Purpose:** Validate complete user registration flow

**Preconditions:**
- Clean database or unique email
- SMTP configured (or logs checked)
- Frontend and backend running

**Test Data:**
```json
{
  "firstName": "Test",
  "lastName": "User",
  "email": "test-auth-001@test.com",
  "password": "SecurePass123!",
  "organizationName": "Test Org Auth",
  "industry": "Technology",
  "agreedToTerms": true
}
```

**UI Steps:**
1. Navigate to `/register`
2. Enter First Name: "Test"
3. Enter Last Name: "User"
4. Enter Email: "test-auth-001@test.com"
5. Enter Password: "SecurePass123!"
6. Select Industry: "Technology"
7. Enter Organization: "Test Org Auth"
8. Check "I agree to terms"
9. Click "Create Account"

**API Verification:**
```bash
# Expected: 201 Created
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Test","lastName":"User","email":"test-auth-001@test.com","password":"SecurePass123!","organizationName":"Test Org Auth","agreedToTerms":true}'
```

**DB Verification:**
```sql
-- User created
SELECT id, email, email_verified_at, status FROM users
WHERE email = 'test-auth-001@test.com';
-- Expected: email_verified_at IS NULL, status = 'PENDING_VERIFICATION'

-- Organization created
SELECT id, name FROM organizations
WHERE id = (SELECT organization_id FROM organization_members WHERE user_id = '<user_id>');

-- Verification token created
SELECT id, expires_at FROM email_verification_tokens WHERE user_id = '<user_id>';
```

**Negative Tests:**
1. Submit with existing email -> 409 Conflict
2. Submit with weak password -> 400 Bad Request
3. Submit without agreeing to terms -> 400 Bad Request
4. Submit with invalid email format -> 400 Bad Request

**Edge Cases:**
- Very long name (255 chars) -> Should accept
- Special characters in name (O'Brien) -> Should accept
- Unicode characters in name -> Should accept

**Pass Criteria:**
- [ ] User record created with correct data
- [ ] Organization created and linked
- [ ] Verification token created
- [ ] Email sent (check SMTP)
- [ ] UI shows success message
- [ ] Redirect to verification pending

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

**Evidence:**
```
// Paste screenshot or API response here
```

---

#### TEST-AUTH-002: Email Verification

**Purpose:** Validate email verification flow

**Preconditions:**
- User from TEST-AUTH-001 exists
- Verification token available

**Test Data:**
```json
{
  "token": "<verification_token_from_db_or_email>"
}
```

**UI Steps:**
1. Click link from verification email OR
2. Navigate to `/verify-email?token=<token>`
3. Observe result

**API Verification:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/verify-email \
  -H "Content-Type: application/json" \
  -d '{"token":"<token>"}'
```

**DB Verification:**
```sql
-- User verified
SELECT email_verified_at, status FROM users WHERE email = 'test-auth-001@test.com';
-- Expected: email_verified_at NOT NULL, status = 'ACTIVE'

-- Token consumed
SELECT used_at FROM email_verification_tokens WHERE token_hash = '<hash>';
```

**Negative Tests:**
1. Invalid token -> 400 Bad Request
2. Expired token -> 400 Bad Request
3. Already used token -> 400 Bad Request

**Pass Criteria:**
- [ ] User status updated to ACTIVE
- [ ] email_verified_at set
- [ ] Token marked as used
- [ ] UI shows success
- [ ] Redirect to login

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

---

#### TEST-AUTH-003: Login

**Purpose:** Validate login flow

**Preconditions:**
- Verified user exists

**Test Data:**
```json
{
  "email": "test-auth-001@test.com",
  "password": "SecurePass123!",
  "rememberMe": true
}
```

**UI Steps:**
1. Navigate to `/login`
2. Enter email
3. Enter password
4. Check "Remember me"
5. Click "Sign In"

**API Verification:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test-auth-001@test.com","password":"SecurePass123!","rememberMe":true}'
```

**Expected Response:**
```json
{
  "accessToken": "eyJ...",
  "refreshToken": "eyJ...",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "user": {...},
  "organization": {...}
}
```

**Negative Tests:**
1. Wrong password -> 401 Unauthorized
2. Non-existent email -> 401 Unauthorized
3. Unverified user -> 403 Forbidden
4. Disabled user -> 403 Forbidden

**Pass Criteria:**
- [ ] Access token returned
- [ ] Refresh token returned
- [ ] User data returned
- [ ] Organization data returned
- [ ] UI redirects to dashboard
- [ ] Session stored in browser

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

---

#### TEST-AUTH-004: Password Reset Flow

**Purpose:** Validate forgot password and reset flow

**Preconditions:**
- Active user exists
- SMTP configured

**Test Data:**
```json
{
  "email": "test-auth-001@test.com"
}
```

**UI Steps (Request Reset):**
1. Navigate to `/forgot-password`
2. Enter email
3. Click "Send Reset Link"

**UI Steps (Reset Password):**
1. Click link from email OR navigate to `/reset-password?token=<token>`
2. Enter new password: "NewSecurePass123!"
3. Confirm password
4. Click "Reset Password"

**API Verification:**
```bash
# Request reset
curl -X POST http://localhost:8080/api/v1/auth/forgot-password \
  -H "Content-Type: application/json" \
  -d '{"email":"test-auth-001@test.com"}'

# Reset password
curl -X POST http://localhost:8080/api/v1/auth/reset-password \
  -H "Content-Type: application/json" \
  -d '{"token":"<token>","password":"NewSecurePass123!"}'
```

**DB Verification:**
```sql
-- Reset token created
SELECT id, expires_at FROM password_reset_tokens WHERE user_id = '<user_id>';

-- Password updated (verify by logging in)
```

**Negative Tests:**
1. Non-existent email -> 200 OK (security: don't reveal)
2. Invalid reset token -> 400 Bad Request
3. Expired token -> 400 Bad Request
4. Weak new password -> 400 Bad Request

**Pass Criteria:**
- [ ] Reset email sent
- [ ] Token created in DB
- [ ] Password updated successfully
- [ ] Can login with new password
- [ ] Old password no longer works

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

---

### 4.2 Agency Module Tests (MOD-14)

#### TEST-AGENCY-001: Agency Dashboard Access

**Purpose:** Validate agency dashboard loads with correct data

**Preconditions:**
- User with AGENCY_ADMIN role
- Agency linked to organization
- At least 1 client exists

**Test Data:**
- Login as: `agency@growlyt.test`

**UI Steps:**
1. Login as agency admin
2. Navigate to `/agency`
3. Verify dashboard components

**API Verification:**
```bash
curl -X GET http://localhost:8080/api/v1/agency/dashboard \
  -H "Authorization: Bearer <token>"
```

**Expected Response:**
```json
{
  "agency": {
    "id": "uuid",
    "name": "Test Agency",
    "slug": "test-agency",
    "maxClients": 10,
    "currentClients": 3,
    "isVerified": true
  },
  "summary": {
    "totalClients": 3,
    "activeClients": 2,
    "pausedClients": 1,
    "churnedClients": 0,
    "totalSeats": 15,
    "usedSeats": 8
  },
  "metrics": {...},
  "billing": {...},
  "clients": [...],
  "alerts": [...]
}
```

**DB Verification:**
```sql
SELECT a.*, COUNT(ac.id) as client_count
FROM agencies a
LEFT JOIN agency_clients ac ON ac.agency_id = a.id
WHERE a.organization_id = '<org_id>'
GROUP BY a.id;
```

**Pass Criteria:**
- [ ] Dashboard loads without errors
- [ ] Client count accurate
- [ ] Billing summary accurate
- [ ] Metrics displayed
- [ ] Alerts shown (if any)

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

---

#### TEST-AGENCY-002: Create Client

**Purpose:** Validate agency can onboard new client

**Preconditions:**
- Agency admin logged in
- Client slots available (currentClients < maxClients)

**Test Data:**
```json
{
  "name": "New Client Corp",
  "slug": "new-client-corp",
  "plan": "professional",
  "monthlyFee": 499.00,
  "seatsAllocated": 3,
  "notes": "Referred by Partner X",
  "tags": ["referral", "saas"],
  "adminUser": {
    "email": "admin@newclient.com",
    "name": "Client Admin"
  },
  "sendWelcomeEmail": true
}
```

**UI Steps:**
1. Navigate to `/agency/clients`
2. Click "Add Client"
3. Fill form with test data
4. Click "Create Client"

**API Verification:**
```bash
curl -X POST http://localhost:8080/api/v1/agency/clients \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '<test_data>'
```

**DB Verification:**
```sql
-- Client created
SELECT * FROM agency_clients WHERE client_slug = 'new-client-corp';

-- Client organization created
SELECT * FROM organizations WHERE id = '<client_organization_id>';

-- Client user created
SELECT * FROM users WHERE email = 'admin@newclient.com';

-- Agency client count updated
SELECT current_clients FROM agencies WHERE id = '<agency_id>';
```

**Pass Criteria:**
- [ ] Client record created
- [ ] Client organization created
- [ ] Admin user created
- [ ] Welcome email sent
- [ ] Agency client count incremented
- [ ] Client appears in list

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

---

#### TEST-AGENCY-003: Client Impersonation

**Purpose:** Validate agency can impersonate client safely

**Preconditions:**
- Agency admin logged in
- At least 1 active client exists

**Test Data:**
- Client ID: `<existing_client_id>`

**UI Steps:**
1. Navigate to `/agency/clients`
2. Find client row
3. Click "Impersonate" button
4. Confirm impersonation dialog
5. Verify impersonation banner shows
6. Navigate to client dashboard
7. Click "Exit Impersonation"

**API Verification:**
```bash
# Start impersonation
curl -X POST http://localhost:8080/api/v1/agency/clients/<client_id>/impersonate \
  -H "Authorization: Bearer <token>"

# Expected response
{
  "sessionId": "uuid",
  "impersonationToken": "temp_token",
  "clientId": "uuid",
  "clientName": "Client Corp",
  "organizationId": "uuid",
  "expiresIn": 7200,
  "expiresAt": "2024-01-01T12:00:00Z"
}

# Check status
curl -X GET http://localhost:8080/api/v1/agency/impersonation/status \
  -H "Authorization: Bearer <token>"

# Exit impersonation
curl -X POST http://localhost:8080/api/v1/agency/impersonation/exit \
  -H "Authorization: Bearer <token>"
```

**DB Verification:**
```sql
-- Impersonation session created
SELECT * FROM impersonation_sessions
WHERE agency_user_id = '<user_id>'
  AND client_id = '<client_id>'
ORDER BY started_at DESC LIMIT 1;

-- Audit log entry
SELECT * FROM agency_audit_log
WHERE action = 'CLIENT_IMPERSONATION_START'
ORDER BY created_at DESC LIMIT 1;
```

**Pass Criteria:**
- [ ] Impersonation session created
- [ ] Token returned
- [ ] UI shows impersonation banner
- [ ] Client data accessible
- [ ] Cannot access other clients' data
- [ ] Exit returns to agency context
- [ ] Session recorded in audit log
- [ ] Session expires after 2 hours

**Security Checks:**
- [ ] Cannot impersonate without permission
- [ ] Cannot impersonate inactive clients
- [ ] All actions logged with impersonation context

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

---

#### TEST-AGENCY-004: White-Label Settings

**Purpose:** Validate white-label branding configuration

**Preconditions:**
- Agency admin logged in
- White-label feature enabled

**Test Data:**
```json
{
  "companyName": "MyAgency Platform",
  "logoUrl": "https://cdn.example.com/logo.png",
  "primaryColor": "#FF5733",
  "secondaryColor": "#33FF57",
  "customDomain": "app.myagency.com",
  "supportEmail": "support@myagency.com",
  "hidePoweredBy": true
}
```

**UI Steps:**
1. Navigate to `/agency/white-label`
2. Upload logo
3. Set brand colors
4. Enter custom domain
5. Click "Save Settings"
6. Click "Verify Domain"

**API Verification:**
```bash
# Get settings
curl -X GET http://localhost:8080/api/v1/agency/white-label \
  -H "Authorization: Bearer <token>"

# Update settings
curl -X PUT http://localhost:8080/api/v1/agency/white-label \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '<test_data>'

# Verify domain
curl -X POST http://localhost:8080/api/v1/agency/white-label/verify-domain \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"domain":"app.myagency.com"}'
```

**DB Verification:**
```sql
SELECT * FROM white_label_settings WHERE agency_id = '<agency_id>';
SELECT * FROM domain_verifications WHERE agency_id = '<agency_id>';
```

**Pass Criteria:**
- [ ] Settings saved successfully
- [ ] Colors applied to preview
- [ ] Domain verification initiated
- [ ] DNS instructions provided
- [ ] Logo uploaded/stored

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

---

#### TEST-AGENCY-005: Bulk Actions

**Purpose:** Validate bulk operations across clients

**Preconditions:**
- Agency admin logged in
- Multiple active clients exist

**Test Data:**
```json
{
  "actionType": "apply_template",
  "clientIds": ["uuid1", "uuid2", "uuid3"],
  "parameters": {
    "templateId": "<template_id>"
  }
}
```

**UI Steps:**
1. Navigate to `/agency/clients`
2. Select multiple clients (checkboxes)
3. Click "Bulk Actions"
4. Select "Apply Template"
5. Choose template
6. Click "Apply"
7. Monitor progress

**API Verification:**
```bash
# Create bulk action
curl -X POST http://localhost:8080/api/v1/agency/bulk-action \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '<test_data>'

# Check status (poll)
curl -X GET http://localhost:8080/api/v1/agency/bulk-action/<job_id> \
  -H "Authorization: Bearer <token>"
```

**DB Verification:**
```sql
SELECT * FROM bulk_action_jobs WHERE id = '<job_id>';
-- Check progress_current, progress_total, results JSONB
```

**Pass Criteria:**
- [ ] Job created with pending status
- [ ] Progress updates correctly
- [ ] Each client processed
- [ ] Results tracked per client
- [ ] Completion notification
- [ ] Failed items reported

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

---

### 4.3 Enterprise Module Tests (MOD-16)

#### TEST-ENT-001: Custom Role Creation

**Purpose:** Validate custom role creation with granular permissions

**Preconditions:**
- User with team.manage permission
- Enterprise plan active

**Test Data:**
```json
{
  "name": "Content Editor",
  "description": "Can create and edit content, but not publish",
  "baseRole": "EDITOR",
  "permissions": {
    "content.view": true,
    "content.create": true,
    "content.edit": true,
    "content.delete": false,
    "content.publish": false,
    "leads.view": true,
    "leads.create": false
  }
}
```

**UI Steps:**
1. Navigate to `/settings/team/roles`
2. Click "Create Role"
3. Enter role name and description
4. Toggle permissions
5. Click "Save Role"

**API Verification:**
```bash
# Get available permissions
curl -X GET http://localhost:8080/api/v1/team/roles/permissions \
  -H "Authorization: Bearer <token>"

# Create role
curl -X POST http://localhost:8080/api/v1/team/roles \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '<test_data>'
```

**DB Verification:**
```sql
-- Role created
SELECT * FROM custom_roles WHERE name = 'Content Editor';

-- Permissions mapped
SELECT * FROM role_permissions WHERE custom_role_id = '<role_id>';
```

**Pass Criteria:**
- [ ] Role created successfully
- [ ] Permissions correctly saved
- [ ] Role appears in role list
- [ ] Can assign role to users

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

---

#### TEST-ENT-002: Permission Enforcement

**Purpose:** Validate @RequiresPermission AOP enforcement

**Preconditions:**
- User with limited custom role
- Know which endpoints require which permissions

**Test Data:**
- User with "Content Editor" role (no publish permission)

**UI Steps:**
1. Login as user with custom role
2. Navigate to content list (should work)
3. Try to publish article (should fail)

**API Verification:**
```bash
# Should succeed (content.view)
curl -X GET http://localhost:8080/api/v1/organizations/<org>/articles \
  -H "Authorization: Bearer <limited_user_token>"

# Should fail (content.publish not granted)
curl -X POST http://localhost:8080/api/v1/organizations/<org>/articles/<id>/publish \
  -H "Authorization: Bearer <limited_user_token>"
# Expected: 403 Forbidden
```

**Pass Criteria:**
- [ ] Allowed actions succeed
- [ ] Denied actions return 403
- [ ] UI hides/disables unavailable actions
- [ ] Audit log records denied attempts

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

---

#### TEST-ENT-003: SSO Configuration

**Purpose:** Validate SSO/SAML setup flow

**Preconditions:**
- Enterprise plan active
- Test IdP available (Okta, Azure AD, etc.)

**Test Data:**
```json
{
  "provider": "saml",
  "isEnabled": true,
  "isEnforced": false,
  "metadataUrl": "https://idp.example.com/metadata.xml",
  "entityId": "growlyt-test",
  "ssoUrl": "https://idp.example.com/sso",
  "autoProvisionUsers": true,
  "allowedDomains": ["example.com"],
  "attributeMapping": {
    "email": "email",
    "firstName": "givenName",
    "lastName": "surname"
  }
}
```

**UI Steps:**
1. Navigate to `/settings/security`
2. Click "Configure SSO"
3. Select provider (SAML)
4. Enter IdP metadata URL or manual config
5. Map attributes
6. Click "Save Configuration"
7. Click "Test SSO"

**API Verification:**
```bash
# Get SP metadata (for IdP config)
curl -X GET http://localhost:8080/api/v1/security/sso/metadata \
  -H "Authorization: Bearer <token>"

# Update config
curl -X PUT http://localhost:8080/api/v1/security/sso \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '<test_data>'

# Test config
curl -X POST http://localhost:8080/api/v1/security/sso/test \
  -H "Authorization: Bearer <token>"
```

**DB Verification:**
```sql
SELECT * FROM sso_configurations WHERE organization_id = '<org_id>';
```

**Pass Criteria:**
- [ ] Configuration saved
- [ ] SP metadata accessible
- [ ] Test SSO initiates flow
- [ ] Users can login via SSO
- [ ] Auto-provisioning works
- [ ] Attribute mapping correct

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

---

#### TEST-ENT-004: Audit Log

**Purpose:** Validate comprehensive audit logging

**Preconditions:**
- Various actions performed in system
- User with compliance.view permission

**UI Steps:**
1. Navigate to `/settings/audit-log`
2. Review recent entries
3. Filter by action type
4. Filter by user
5. Filter by date range
6. Export logs

**API Verification:**
```bash
# Get logs
curl -X GET "http://localhost:8080/api/v1/audit-log?page=0&size=50" \
  -H "Authorization: Bearer <token>"

# Get with filters
curl -X GET "http://localhost:8080/api/v1/audit-log?action=LOGIN&startDate=2024-01-01" \
  -H "Authorization: Bearer <token>"

# Export
curl -X POST http://localhost:8080/api/v1/audit-log/export \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"startDate":"2024-01-01","endDate":"2024-12-31","format":"csv"}'
```

**DB Verification:**
```sql
SELECT action, COUNT(*)
FROM enterprise_audit_log
WHERE organization_id = '<org_id>'
GROUP BY action;
```

**Audit Events to Verify:**
- [ ] LOGIN - User login
- [ ] LOGOUT - User logout
- [ ] PASSWORD_CHANGE - Password changed
- [ ] ROLE_ASSIGNED - Role assigned to user
- [ ] ARTICLE_CREATED - Content created
- [ ] ARTICLE_PUBLISHED - Content published
- [ ] LEAD_EXPORTED - Leads exported
- [ ] SETTINGS_CHANGED - Org settings changed
- [ ] IMPERSONATION_START - Client impersonation

**Pass Criteria:**
- [ ] All sensitive actions logged
- [ ] User info captured
- [ ] IP address captured
- [ ] Changes tracked (before/after)
- [ ] Filtering works correctly
- [ ] Export generates valid file

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

---

#### TEST-ENT-005: GDPR Data Export

**Purpose:** Validate GDPR data subject access request

**Preconditions:**
- User with compliance.manage permission
- Subject data exists in system

**Test Data:**
```json
{
  "subjectEmail": "datasubject@example.com",
  "subjectName": "Data Subject",
  "includeAllData": true,
  "notes": "DSAR received via email on 2024-01-15"
}
```

**UI Steps:**
1. Navigate to `/settings/compliance`
2. Click "New GDPR Request"
3. Select "Data Export"
4. Enter subject email
5. Click "Create Request"
6. Process request
7. Download export file

**API Verification:**
```bash
# Create export request
curl -X POST http://localhost:8080/api/v1/compliance/gdpr/export \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '<test_data>'

# Get requests
curl -X GET http://localhost:8080/api/v1/compliance/gdpr/requests \
  -H "Authorization: Bearer <token>"

# Update request status
curl -X PUT "http://localhost:8080/api/v1/compliance/gdpr/requests/<id>?status=completed" \
  -H "Authorization: Bearer <token>"
```

**DB Verification:**
```sql
SELECT * FROM gdpr_requests
WHERE subject_email = 'datasubject@example.com';
```

**Pass Criteria:**
- [ ] Request created with 30-day deadline
- [ ] Request appears in dashboard
- [ ] Export file generated
- [ ] All subject data included
- [ ] Request can be marked complete
- [ ] Audit trail maintained

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

---

### 4.4 Strategic Differentiation Tests (MOD-17)

#### TEST-DIFF-001: Industry Templates

**Purpose:** Validate industry-specific templates usage

**Preconditions:**
- Organization has industry set
- Templates seeded for industry

**UI Steps:**
1. Navigate to `/settings/industry`
2. Select industry: "SaaS & Technology"
3. View available templates
4. Select a template
5. Click "Use Template"

**API Verification:**
```bash
# List industries
curl -X GET http://localhost:8080/api/v1/industries \
  -H "Authorization: Bearer <token>"

# Get templates for industry
curl -X GET http://localhost:8080/api/v1/industries/<industry_id>/templates \
  -H "Authorization: Bearer <token>"

# Use template
curl -X POST http://localhost:8080/api/v1/industries/<industry_id>/templates/<template_id>/use \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"websiteId":"<website_id>","targetKeyword":"marketing automation","generateImmediately":true}'
```

**Pass Criteria:**
- [ ] Industries list loads
- [ ] Templates show for selected industry
- [ ] Template can be applied
- [ ] Content generated from template
- [ ] Template usage count incremented

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

---

#### TEST-DIFF-002: Content ROI Dashboard

**Purpose:** Validate content ROI tracking

**Preconditions:**
- Published articles exist
- Some traffic/lead data (or mock)

**UI Steps:**
1. Navigate to `/analytics/revenue` or ROI section
2. View ROI dashboard
3. Check top/bottom performers
4. View individual article ROI

**API Verification:**
```bash
# Get ROI dashboard
curl -X GET http://localhost:8080/api/v1/organizations/<org_id>/roi/dashboard \
  -H "Authorization: Bearer <token>"

# Get article ROI
curl -X GET http://localhost:8080/api/v1/organizations/<org_id>/roi/articles/<article_id> \
  -H "Authorization: Bearer <token>"
```

**DB Verification:**
```sql
SELECT
  a.title,
  cr.total_cost,
  cr.revenue_attributed,
  cr.roi_multiplier,
  cr.leads_captured
FROM content_roi cr
JOIN articles a ON a.id = cr.article_id
WHERE cr.organization_id = '<org_id>'
ORDER BY cr.roi_multiplier DESC;
```

**Pass Criteria:**
- [ ] Dashboard loads with metrics
- [ ] Top performers identified
- [ ] ROI calculated correctly
- [ ] Attribution events tracked
- [ ] Trend data accurate

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

---

#### TEST-DIFF-003: Autopilot Mode

**Purpose:** Validate automated content generation

**Preconditions:**
- Autopilot feature enabled
- Keywords available
- Content calendar set up

**Test Data:**
```json
{
  "isEnabled": true,
  "name": "Weekly Blog Autopilot",
  "targetArticlesPerMonth": 4,
  "contentTypes": ["BLOG_POST"],
  "minWordCount": 1500,
  "maxWordCount": 2500,
  "tone": "professional",
  "keywordSource": "gaps",
  "minSearchVolume": 500,
  "maxKeywordDifficulty": 40,
  "minSeoScore": 80,
  "requireHumanReview": true,
  "autoPublishThreshold": 90,
  "preferredPublishDays": ["TUESDAY", "THURSDAY"],
  "preferredPublishTime": "09:00",
  "notifyOnDraft": true
}
```

**UI Steps:**
1. Navigate to autopilot settings (content/settings or similar)
2. Enable autopilot
3. Configure settings
4. Set up rules (optional)
5. Trigger manual run
6. Review generated content

**API Verification:**
```bash
# Get config
curl -X GET http://localhost:8080/api/v1/organizations/<org_id>/autopilot/config \
  -H "Authorization: Bearer <token>"

# Update config
curl -X PUT http://localhost:8080/api/v1/organizations/<org_id>/autopilot/config \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '<test_data>'

# Manual trigger
curl -X POST http://localhost:8080/api/v1/organizations/<org_id>/autopilot/trigger \
  -H "Authorization: Bearer <token>"

# Get executions
curl -X GET http://localhost:8080/api/v1/organizations/<org_id>/autopilot/executions \
  -H "Authorization: Bearer <token>"
```

**DB Verification:**
```sql
SELECT * FROM autopilot_configs WHERE organization_id = '<org_id>';
SELECT * FROM autopilot_executions
WHERE organization_id = '<org_id>'
ORDER BY created_at DESC;
```

**Pass Criteria:**
- [ ] Config saved successfully
- [ ] Manual trigger creates execution
- [ ] Keyword selected automatically
- [ ] Article generated
- [ ] Quality gates checked
- [ ] Notification sent (if configured)
- [ ] Execution history tracked

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

---

#### TEST-DIFF-004: Competitor Content Steal

**Purpose:** Validate competitor content analysis and improvement

**Preconditions:**
- Valid competitor URL
- Content generation capabilities

**Test Data:**
```json
{
  "sourceUrl": "https://competitor.com/blog/marketing-automation-guide",
  "targetKeyword": "marketing automation guide"
}
```

**UI Steps:**
1. Navigate to competitors or content steal section
2. Enter competitor URL
3. Click "Analyze"
4. Review analysis (gaps, opportunities)
5. Configure improvements
6. Click "Generate Better Version"
7. Review and edit generated content

**API Verification:**
```bash
# Analyze competitor content
curl -X POST http://localhost:8080/api/v1/organizations/<org_id>/content-steal/analyze \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"sourceUrl":"https://competitor.com/blog/article"}'

# Execute steal (generate improved version)
curl -X POST http://localhost:8080/api/v1/organizations/<org_id>/content-steal/execute \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"jobId":"<analysis_job_id>","improvementStrategy":"comprehensive","targetWordCount":3000}'
```

**DB Verification:**
```sql
SELECT * FROM content_steal_jobs
WHERE organization_id = '<org_id>'
ORDER BY created_at DESC;
```

**Pass Criteria:**
- [ ] Analysis extracts content structure
- [ ] Gaps identified
- [ ] Improvement suggestions provided
- [ ] Generated content longer/better
- [ ] SEO score improved
- [ ] Original not plagiarized

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

---

#### TEST-DIFF-005: Free Tools (Lead Gen)

**Purpose:** Validate public free tools for lead generation

**Preconditions:**
- Free tools feature enabled
- No authentication required

**Test Data (SEO Audit):**
```json
{
  "url": "https://example.com",
  "email": "prospect@company.com"
}
```

**UI Steps:**
1. Navigate to `/tools` (public)
2. Select "Free SEO Audit"
3. Enter URL
4. Enter email (optional)
5. Click "Run Audit"
6. View results
7. See upgrade prompt

**API Verification:**
```bash
# SEO Audit (no auth)
curl -X POST http://localhost:8080/api/v1/tools/seo-audit \
  -H "Content-Type: application/json" \
  -d '{"url":"https://example.com","email":"prospect@company.com"}'

# Content Grader
curl -X POST http://localhost:8080/api/v1/tools/content-grader \
  -H "Content-Type: application/json" \
  -d '{"content":"Your blog post content here...","targetKeyword":"seo tips"}'

# Headline Analyzer
curl -X POST http://localhost:8080/api/v1/tools/headline-analyzer \
  -H "Content-Type: application/json" \
  -d '{"headline":"10 Amazing SEO Tips That Will Blow Your Mind"}'

# Keyword Checker
curl -X POST http://localhost:8080/api/v1/tools/keyword-checker \
  -H "Content-Type: application/json" \
  -d '{"keyword":"marketing automation"}'
```

**DB Verification:**
```sql
SELECT * FROM free_tool_usage
WHERE email = 'prospect@company.com'
ORDER BY created_at DESC;
```

**Pass Criteria:**
- [ ] Tools accessible without login
- [ ] Results returned quickly (<10s)
- [ ] Useful insights provided
- [ ] Email captured (if provided)
- [ ] Usage tracked
- [ ] Upgrade prompt shown
- [ ] Conversion tracked if clicked

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

---

### 4.5 Content Engine Tests

#### TEST-CONTENT-001: Keyword Research

**Purpose:** Validate keyword research workflow

**Test Data:**
```json
{
  "seedKeywords": ["content marketing", "seo strategy", "blog optimization"],
  "competitorUrls": ["https://ahrefs.com/blog"],
  "includeQuestions": true,
  "maxKeywords": 100
}
```

**UI Steps:**
1. Navigate to `/content/keywords`
2. Click "Research Keywords"
3. Enter seed keywords
4. Add competitor URLs
5. Start research
6. Monitor progress
7. Review results

**API Verification:**
```bash
# Start research
curl -X POST http://localhost:8080/api/v1/organizations/<org_id>/keywords/research \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '<test_data>'

# Poll status
curl -X GET http://localhost:8080/api/v1/organizations/<org_id>/keywords/research/<task_id> \
  -H "Authorization: Bearer <token>"

# Get quick wins
curl -X GET http://localhost:8080/api/v1/organizations/<org_id>/keywords/quick-wins \
  -H "Authorization: Bearer <token>"
```

**Pass Criteria:**
- [ ] Research task created
- [ ] Progress updates shown
- [ ] Keywords discovered with metrics
- [ ] Intent classified
- [ ] Quick wins identified
- [ ] Can add keywords to tracking

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

---

#### TEST-CONTENT-002: Article Generation

**Purpose:** Validate AI article generation

**Test Data:**
```json
{
  "targetKeywordId": "<keyword_id>",
  "contentType": "BLOG_POST",
  "options": {
    "tone": "professional",
    "targetWordCount": 2000,
    "includeImages": false,
    "includeFaq": true,
    "faqCount": 5,
    "includeStats": true
  }
}
```

**UI Steps:**
1. Navigate to `/content/create`
2. Select target keyword
3. Choose content type
4. Configure options
5. Click "Generate"
6. Monitor generation
7. Review and edit result

**API Verification:**
```bash
# Generate article
curl -X POST http://localhost:8080/api/v1/organizations/<org_id>/articles/generate \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '<test_data>'

# Poll status
curl -X GET http://localhost:8080/api/v1/organizations/<org_id>/articles/generate/<task_id>/status \
  -H "Authorization: Bearer <token>"
```

**Pass Criteria:**
- [ ] Generation task created
- [ ] Progress updates shown
- [ ] Article generated with all sections
- [ ] Word count meets target
- [ ] FAQ included if requested
- [ ] SEO score calculated
- [ ] Can edit and save

**Performance:**
- Generation should complete in <90 seconds

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

---

#### TEST-CONTENT-003: Article Publishing

**Purpose:** Validate publish workflow

**Preconditions:**
- Article in DRAFT status
- Website configured

**UI Steps:**
1. Navigate to article detail
2. Click "Publish"
3. Select target website
4. Confirm publish

**API Verification:**
```bash
# Publish
curl -X POST http://localhost:8080/api/v1/organizations/<org_id>/articles/<article_id>/publish \
  -H "Authorization: Bearer <token>"
```

**DB Verification:**
```sql
SELECT status, published_at, published_url FROM articles WHERE id = '<article_id>';
```

**Pass Criteria:**
- [ ] Status changed to PUBLISHED
- [ ] published_at set
- [ ] URL generated
- [ ] Article accessible on website
- [ ] Audit log created

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

---

### 4.6 Lead Management Tests

#### TEST-LEAD-001: Lead Capture via Form

**Purpose:** Validate form-based lead capture

**Preconditions:**
- Active capture form exists
- Form embedded or accessed directly

**Test Data:**
```json
{
  "formId": "<form_id>",
  "email": "newlead@prospect.com",
  "data": {
    "firstName": "New",
    "lastName": "Lead",
    "company": "Prospect Corp",
    "phone": "+1-555-123-4567"
  },
  "pageUrl": "https://growlyt.com/demo",
  "utmSource": "google",
  "utmMedium": "cpc",
  "utmCampaign": "demo-campaign"
}
```

**UI Steps:**
1. Access form (embed or preview)
2. Fill all fields
3. Submit form
4. Verify thank you message
5. Check lead in dashboard

**API Verification:**
```bash
# Capture lead (public endpoint)
curl -X POST http://localhost:8080/api/v1/leads/capture \
  -H "Content-Type: application/json" \
  -d '<test_data>'
```

**DB Verification:**
```sql
SELECT * FROM leads WHERE email = 'newlead@prospect.com';
-- Check: status, source, tags, custom_fields, utm_*
```

**Pass Criteria:**
- [ ] Lead created
- [ ] Source = FORM
- [ ] UTM params captured
- [ ] Page URL captured
- [ ] Tags applied (from form config)
- [ ] Score calculated
- [ ] Auto-assign works (if configured)
- [ ] Nurture enrollment (if configured)
- [ ] Notification sent

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

---

#### TEST-LEAD-002: Lead Scoring

**Purpose:** Validate lead scoring rules

**Preconditions:**
- Scoring rules configured
- Leads exist with various attributes

**Test Data (Scoring Rule):**
```json
{
  "name": "High-Value Company",
  "category": "DEMOGRAPHIC",
  "condition": "company_size",
  "conditionConfig": {"operator": ">=", "value": 100},
  "points": 20,
  "isActive": true
}
```

**UI Steps:**
1. Navigate to `/leads/scoring`
2. Create scoring rule
3. View lead scores
4. Verify score breakdown

**API Verification:**
```bash
# Create rule
curl -X POST http://localhost:8080/api/v1/organizations/<org_id>/scoring-rules \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '<test_data>'

# Get lead score breakdown
curl -X GET http://localhost:8080/api/v1/organizations/<org_id>/leads/<lead_id>/score \
  -H "Authorization: Bearer <token>"

# Recalculate all
curl -X POST http://localhost:8080/api/v1/organizations/<org_id>/scoring-rules/recalculate \
  -H "Authorization: Bearer <token>"
```

**Pass Criteria:**
- [ ] Rules created successfully
- [ ] Scores calculated on lead create
- [ ] Score breakdown accurate
- [ ] Recalculate updates all leads
- [ ] Temperature derived from score

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

---

#### TEST-LEAD-003: Nurture Sequence

**Purpose:** Validate email nurture automation

**Preconditions:**
- Email templates exist
- SMTP configured

**Test Data:**
```json
{
  "name": "Welcome Sequence",
  "triggerType": "FORM_SUBMISSION",
  "triggerConfig": {"formId": "<form_id>"},
  "steps": [
    {
      "stepNumber": 1,
      "stepType": "EMAIL",
      "delayDays": 0,
      "emailSubject": "Welcome to Growlyt!",
      "emailContent": "<html>...</html>"
    },
    {
      "stepNumber": 2,
      "stepType": "DELAY",
      "delayDays": 3
    },
    {
      "stepNumber": 3,
      "stepType": "EMAIL",
      "delayDays": 0,
      "emailSubject": "Getting started guide",
      "emailContent": "<html>...</html>"
    }
  ]
}
```

**UI Steps:**
1. Navigate to `/leads/sequences`
2. Create sequence
3. Add steps (emails, delays, conditions)
4. Activate sequence
5. Submit test lead
6. Verify enrollment and email delivery

**API Verification:**
```bash
# Create sequence
curl -X POST http://localhost:8080/api/v1/organizations/<org_id>/sequences \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '<test_data>'

# Activate
curl -X POST http://localhost:8080/api/v1/organizations/<org_id>/sequences/<seq_id>/activate \
  -H "Authorization: Bearer <token>"

# Enroll lead manually
curl -X POST http://localhost:8080/api/v1/organizations/<org_id>/sequences/<seq_id>/enroll/<lead_id> \
  -H "Authorization: Bearer <token>"
```

**Pass Criteria:**
- [ ] Sequence created with steps
- [ ] Activation validates steps
- [ ] Auto-enrollment on trigger
- [ ] Emails sent on schedule
- [ ] Delays respected
- [ ] Can unenroll leads
- [ ] Metrics tracked (sent, opened, clicked)

**Status:** [ ] Not Tested / [ ] Pass / [ ] Fail / [ ] Blocked

---

## 5) Integrations and Webhooks Certification

### 5.1 OAuth/API Key Handshakes

#### Google Search Console Integration

**Test Steps:**
1. Navigate to `/integrations`
2. Find "Google Search Console"
3. Click "Connect"
4. Complete OAuth flow
5. Verify connection status

**Verification:**
- [ ] OAuth redirect works
- [ ] Tokens stored securely
- [ ] Connection status shown
- [ ] Can fetch data
- [ ] Token refresh works

#### Stripe Integration (Billing)

**Test Steps:**
1. Configure Stripe keys in backend
2. Create subscription
3. Verify webhook receives events

**Verification:**
- [ ] API key validates
- [ ] Checkout session creates
- [ ] Webhooks received and verified
- [ ] Subscription status updates

### 5.2 Webhook Receive and Signature Verification

**Test Endpoint:** `POST /webhooks/stripe`

**Test Steps:**
1. Configure webhook secret
2. Send test event from Stripe dashboard
3. Verify signature validation
4. Verify event processing

```bash
# Simulate Stripe webhook
curl -X POST http://localhost:8080/webhooks/stripe \
  -H "Content-Type: application/json" \
  -H "Stripe-Signature: t=timestamp,v1=signature" \
  -d '{"type":"checkout.session.completed",...}'
```

**Verification:**
- [ ] Invalid signature rejected (401)
- [ ] Valid signature accepted
- [ ] Event processed idempotently
- [ ] Duplicate events handled
- [ ] Failed processing retried

### 5.3 Idempotency Testing

**Test Steps:**
1. Send same webhook event twice
2. Verify only processed once

```sql
SELECT * FROM stripe_events WHERE event_id = '<event_id>';
-- Should have processed = true after first, second should be skipped
```

---

## 6) Observability/Monitoring/Analytics Validation

### 6.1 Event Tracking Verification

Events that should be tracked:

| Event | Trigger | Data |
|-------|---------|------|
| page_view | Page load | url, referrer, user_id |
| lead_captured | Form submit | lead_id, form_id, source |
| article_published | Publish action | article_id, user_id |
| login | Successful login | user_id, method |
| feature_used | Feature interaction | feature_name, user_id |

**Verification:**
- [ ] Events fire correctly
- [ ] Data payload accurate
- [ ] Timestamps correct
- [ ] User attribution correct

### 6.2 Dashboard Accuracy

**Test Steps:**
1. Perform known actions (3 leads, 2 articles)
2. Check dashboard metrics
3. Verify counts match

**Verification:**
- [ ] Lead count accurate
- [ ] Article count accurate
- [ ] Traffic metrics align with reality
- [ ] Conversion rates calculated correctly

### 6.3 Attribution Logic

**Test Steps:**
1. Create lead with UTM params
2. Lead converts to customer
3. Verify attribution chain

```sql
SELECT
  l.id,
  l.utm_source,
  l.utm_campaign,
  e.event_type,
  e.attributed_value
FROM leads l
JOIN roi_attribution_events e ON e.lead_id = l.id
WHERE l.email = 'test@example.com';
```

**Verification:**
- [ ] First-touch attribution correct
- [ ] Last-touch attribution correct
- [ ] Multi-touch attribution calculated
- [ ] Revenue properly attributed

---

## 7) Security, Permissions, and Compliance Checks

### 7.1 Authentication Flow Security

| Test | Expected | Status |
|------|----------|--------|
| Brute force login | Account locked after 5 attempts | [ ] |
| JWT expiration | Token rejected after expiry | [ ] |
| Refresh token rotation | Old refresh token invalidated | [ ] |
| Logout | Token blacklisted | [ ] |
| Password requirements | Weak passwords rejected | [ ] |
| Email verification required | Unverified users cannot access | [ ] |

### 7.2 Authorization/RBAC

| Test | Expected | Status |
|------|----------|--------|
| Viewer cannot edit | 403 Forbidden | [ ] |
| Editor cannot delete | 403 Forbidden | [ ] |
| Admin can manage team | 200 OK | [ ] |
| Owner can delete org | 200 OK | [ ] |
| Custom role enforcement | Permissions honored | [ ] |

### 7.3 Tenant Isolation

**Test Steps:**
1. Login as User A (Org A)
2. Try to access Org B resources via API
3. Should receive 404 or 403

```bash
# User A trying to access Org B data
curl -X GET http://localhost:8080/api/v1/organizations/<org_b_id>/articles \
  -H "Authorization: Bearer <user_a_token>"
# Expected: 403 Forbidden
```

**Verification:**
- [ ] Cannot access other org's data
- [ ] Cannot modify other org's data
- [ ] API returns 403/404, not data
- [ ] Audit log records attempt

### 7.4 Audit Log Completeness

Actions that MUST be logged:

| Action | Logged | Status |
|--------|--------|--------|
| User login | [ ] | [ ] |
| User logout | [ ] | [ ] |
| Password change | [ ] | [ ] |
| Profile update | [ ] | [ ] |
| Role assignment | [ ] | [ ] |
| Team member invite | [ ] | [ ] |
| Team member removal | [ ] | [ ] |
| Content publish | [ ] | [ ] |
| Content delete | [ ] | [ ] |
| Lead export | [ ] | [ ] |
| Settings change | [ ] | [ ] |
| Impersonation start | [ ] | [ ] |
| Impersonation end | [ ] | [ ] |
| GDPR request created | [ ] | [ ] |
| API key created | [ ] | [ ] |

### 7.5 GDPR Compliance

| Requirement | Implementation | Status |
|-------------|----------------|--------|
| Right to access | Data export request | [ ] |
| Right to erasure | Data deletion request | [ ] |
| Right to rectification | Edit profile/data | [ ] |
| Data portability | Export in standard format | [ ] |
| Consent management | Cookie consent | [ ] |
| Data retention | Auto-cleanup jobs | [ ] |
| Breach notification | Alert system | [ ] |

---

## 8) Performance and Scale Smoke Tests

### 8.1 Bulk Content Generation

**Test:** Generate 10 articles in parallel

```bash
# Submit 10 generation requests
for i in {1..10}; do
  curl -X POST http://localhost:8080/api/v1/organizations/<org_id>/articles/generate \
    -H "Authorization: Bearer <token>" \
    -H "Content-Type: application/json" \
    -d '{"targetKeywordId":"<keyword_'$i'_id>"}' &
done
wait
```

**Pass Criteria:**
- [ ] All 10 jobs created
- [ ] All complete within 10 minutes
- [ ] System remains responsive
- [ ] No OOM errors

### 8.2 Bulk Lead Import

**Test:** Import 10,000 leads via CSV

**Pass Criteria:**
- [ ] Import completes
- [ ] All leads created
- [ ] Scoring runs
- [ ] Time < 5 minutes

### 8.3 Concurrent User Load

**Test:** 50 concurrent users performing typical actions

**Pass Criteria:**
- [ ] Response times < 500ms (95th percentile)
- [ ] No errors
- [ ] Database connections stable
- [ ] Memory usage stable

### 8.4 API Rate Limiting

**Test:** Exceed rate limits

```bash
# Rapid fire 1000 requests
for i in {1..1000}; do
  curl -X GET http://localhost:8080/api/v1/users/me \
    -H "Authorization: Bearer <token>" &
done
```

**Pass Criteria:**
- [ ] Rate limit enforced (429 returned)
- [ ] System remains stable
- [ ] Legitimate requests still work

---

## 9) Final Release Readiness Checklist

### Critical Path

- [ ] User can register and verify email
- [ ] User can login and access dashboard
- [ ] User can complete onboarding
- [ ] User can create website
- [ ] User can generate content
- [ ] User can capture leads
- [ ] User can view analytics
- [ ] User can manage billing

### Security

- [ ] All endpoints require authentication (except public)
- [ ] Passwords hashed with bcrypt
- [ ] JWT tokens expire and refresh
- [ ] SQL injection protected (parameterized queries)
- [ ] XSS protected (input sanitization)
- [ ] CSRF protection enabled
- [ ] Rate limiting active
- [ ] Audit logging complete

### Performance

- [ ] Page load < 3 seconds
- [ ] API response < 500ms (95th)
- [ ] Content generation < 90 seconds
- [ ] No memory leaks identified
- [ ] Database queries optimized

### Data Integrity

- [ ] All migrations run successfully
- [ ] Foreign keys enforced
- [ ] Unique constraints working
- [ ] Cascade deletes working correctly
- [ ] Data export complete and accurate

### Agency Module

- [ ] Agency dashboard loads
- [ ] Client management works
- [ ] Impersonation secure and logged
- [ ] White-label branding applies
- [ ] Bulk actions process correctly
- [ ] Billing calculations accurate

### Enterprise Module

- [ ] Custom roles enforceable
- [ ] SSO integration works
- [ ] MFA enforcement works
- [ ] Audit log complete
- [ ] GDPR requests processable
- [ ] Session management works

### Differentiation Module

- [ ] Industry templates usable
- [ ] Content ROI tracking accurate
- [ ] Autopilot generates content
- [ ] Competitor steal works
- [ ] Benchmarks calculate correctly
- [ ] Free tools capture leads

### Documentation

- [ ] API documentation complete (OpenAPI)
- [ ] User guides available
- [ ] Admin documentation ready
- [ ] Error messages helpful

---

## 10) Appendix

### A.1 Sample Test Data

#### Test Users JSON
```json
[
  {"email": "admin@test.com", "role": "ADMIN", "org": "TestOrg"},
  {"email": "editor@test.com", "role": "EDITOR", "org": "TestOrg"},
  {"email": "viewer@test.com", "role": "VIEWER", "org": "TestOrg"},
  {"email": "agency@test.com", "role": "AGENCY_ADMIN", "org": "TestAgency"}
]
```

#### Test Keywords JSON
```json
[
  {"keyword": "marketing automation", "volume": 12000, "difficulty": 45},
  {"keyword": "seo tools", "volume": 8500, "difficulty": 55},
  {"keyword": "content marketing software", "volume": 3200, "difficulty": 38}
]
```

#### Test Lead JSON
```json
{
  "email": "lead@prospect.com",
  "firstName": "Test",
  "lastName": "Lead",
  "company": "Prospect Corp",
  "source": "FORM",
  "tags": ["inbound", "demo-request"]
}
```

### A.2 Known Issues

| Issue | Severity | Workaround | Ticket |
|-------|----------|------------|--------|
| TBD | - | - | - |

### A.3 Useful Commands

```bash
# Start backend
cd growlyt-backend && ./mvnw spring-boot:run

# Start frontend
cd growlyt-frontend && npm run dev

# Run backend tests
cd growlyt-backend && ./mvnw test

# Run frontend tests
cd growlyt-frontend && npm test

# Check database
psql -U postgres -d growlyt -c "SELECT * FROM users LIMIT 5;"

# View logs
tail -f growlyt-backend/logs/application.log

# Check migrations
psql -U postgres -d growlyt -c "SELECT * FROM flyway_schema_history;"
```

### A.4 Key File Paths

#### Backend
- Controllers: `growlyt-backend/src/main/java/com/growlyt/module/*/controller/`
- Services: `growlyt-backend/src/main/java/com/growlyt/module/*/service/`
- Entities: `growlyt-backend/src/main/java/com/growlyt/module/*/entity/`
- Migrations: `growlyt-backend/src/main/resources/db/migration/`
- Config: `growlyt-backend/src/main/resources/application.yml`

#### Frontend
- Pages: `growlyt-frontend/src/app/`
- Components: `growlyt-frontend/src/components/`
- API Clients: `growlyt-frontend/src/lib/api/`
- Stores: `growlyt-frontend/src/stores/`

#### Agency Module
- Backend: `growlyt-backend/src/main/java/com/growlyt/module/agency/`
- Frontend: `growlyt-frontend/src/app/agency/`
- API: `growlyt-frontend/src/lib/api/agency.ts`
- Migration: `growlyt-backend/src/main/resources/db/migration/V23__agency_tables.sql`

#### Enterprise Module
- Backend: `growlyt-backend/src/main/java/com/growlyt/module/enterprise/`
- Frontend: `growlyt-frontend/src/app/settings/`
- API: `growlyt-frontend/src/lib/api/enterprise.ts`
- Migration: `growlyt-backend/src/main/resources/db/migration/V24__enterprise_tables.sql`

#### Differentiation Module
- Backend: `growlyt-backend/src/main/java/com/growlyt/module/differentiation/`
- Frontend: `growlyt-frontend/src/app/settings/industry/`
- API: `growlyt-frontend/src/lib/api/differentiation.ts`
- Migration: `growlyt-backend/src/main/resources/db/migration/V25__strategic_differentiation.sql`

### A.5 Test Execution Log Template

```markdown
## Test Execution: [DATE]

**Tester:** [Name]
**Environment:** [Local/Staging/Production]
**Build Version:** [Git commit hash]

### Tests Executed

| Test ID | Description | Result | Notes |
|---------|-------------|--------|-------|
| TEST-AUTH-001 | User Registration | PASS | - |
| TEST-AUTH-002 | Email Verification | PASS | - |
| TEST-AGENCY-001 | Agency Dashboard | FAIL | Metrics not loading |

### Issues Found

1. **Issue:** Agency metrics endpoint timeout
   - **Severity:** High
   - **Steps to reproduce:** Login as agency, navigate to dashboard
   - **Expected:** Metrics load within 3 seconds
   - **Actual:** Request times out after 30 seconds
   - **Ticket:** #123

### Summary

- Total tests: 50
- Passed: 45
- Failed: 3
- Blocked: 2
- Pass rate: 90%
```

---

**Document End**

*Last Updated: 2026-01-06*
*Generated from codebase scan of Growlyt repository*
