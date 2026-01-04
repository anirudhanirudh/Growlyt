# Growlyt - Roles & Permissions Testing Guide

## Test User Credentials

> **Password for ALL test users:** `password`

| Email | Password | Role | Custom Role | Description |
|-------|----------|------|-------------|-------------|
| `demo@growlyt.com` | `password` | OWNER | - | Organization owner with full access |
| `admin@demo.growlyt.com` | `password` | ADMIN | - | Administrative access |
| `editor@demo.growlyt.com` | `password` | EDITOR | - | Content creation & editing |
| `viewer@demo.growlyt.com` | `password` | VIEWER | - | Read-only access |
| `marketing@demo.growlyt.com` | `password` | EDITOR | Marketing Manager | Marketing-focused permissions |
| `seo@demo.growlyt.com` | `password` | EDITOR | SEO Specialist | SEO-focused permissions |

---

## System Roles & Permissions

### 1. OWNER (Full Access)
**Permission:** `*` (wildcard - all permissions)

| Module | Access Level |
|--------|--------------|
| Dashboard | Full |
| Websites | Full CRUD |
| Content | Full CRUD + Publish |
| SEO | Full CRUD + Audit |
| CRO Engine | Full |
| Local SEO | Full |
| Distribution | Full |
| Leads | Full CRUD |
| Competitors | Full |
| Analytics | Full |
| AI Assistant | Full |
| Integrations | Full |
| Free Tools | Full |
| Agency Portal | Full |
| Settings | Full (including Billing, Security, Team) |

---

### 2. ADMIN
**Permissions:**
- `org:read`, `org:update`
- `billing:read`
- `users:read`, `users:create`, `users:update`, `users:delete`
- `content:read`, `content:create`, `content:update`, `content:delete`, `content:publish`
- `sites:read`, `sites:create`, `sites:update`, `sites:delete`
- `reports:read`
- `leads:read`, `leads:update`

| Module | Access Level | Notes |
|--------|--------------|-------|
| Dashboard | Full | |
| Websites | Full CRUD | Can create, edit, delete |
| Content | Full CRUD + Publish | All content operations |
| SEO | Read | Limited SEO access |
| CRO Engine | Read | |
| Local SEO | Read | |
| Distribution | Read | |
| Leads | Read + Update | Cannot delete leads |
| Competitors | Read | |
| Analytics | Full | All reports |
| AI Assistant | Full | |
| Integrations | Full | |
| Free Tools | Full | |
| Agency Portal | Limited | Based on agency permissions |
| Settings - Profile | Full | |
| Settings - Organization | Full | |
| Settings - Team | Full | Can manage team members |
| Settings - Security | Full | |
| Settings - Billing | Read Only | |
| Settings - ROI | Full | |
| Settings - Autopilot | Full | |

---

### 3. EDITOR
**Permissions:**
- `content:read`, `content:create`, `content:update`, `content:publish`
- `sites:read`
- `reports:read`
- `leads:read`

| Module | Access Level | Notes |
|--------|--------------|-------|
| Dashboard | Full | |
| Websites | Read Only | Cannot create/edit websites |
| Content | Create, Edit, Publish | Cannot delete |
| SEO | Read | View only |
| CRO Engine | Read | |
| Local SEO | Read | |
| Distribution | Read | |
| Leads | Read Only | |
| Competitors | Read | |
| Analytics | Read | Reports only |
| AI Assistant | Full | |
| Integrations | Read | |
| Free Tools | Full | |
| Agency Portal | No Access | |
| Settings - Profile | Full | Own profile only |
| Settings - Organization | Read | |
| Settings - Team | Read | Cannot manage team |
| Settings - Security | No Access | |
| Settings - Billing | No Access | |
| Settings - ROI | Read | |
| Settings - Autopilot | Read | |

---

### 4. VIEWER
**Permissions:**
- `content:read`
- `sites:read`
- `reports:read`

| Module | Access Level | Notes |
|--------|--------------|-------|
| Dashboard | Read | |
| Websites | Read Only | |
| Content | Read Only | |
| SEO | Read | |
| CRO Engine | Read | |
| Local SEO | Read | |
| Distribution | Read | |
| Leads | No Access | |
| Competitors | Read | |
| Analytics | Read | Reports only |
| AI Assistant | Limited | |
| Integrations | No Access | |
| Free Tools | Full | |
| Agency Portal | No Access | |
| Settings - Profile | Full | Own profile only |
| Settings - Organization | Read | |
| Settings - Team | No Access | |
| Settings - Security | No Access | |
| Settings - Billing | No Access | |
| Settings - ROI | Read | |
| Settings - Autopilot | No Access | |

---

## Custom Roles (Demo Organization)

### Marketing Manager
**Base Role:** EDITOR
**Additional Permissions:**
- `content.create`, `content.edit`, `content.delete`, `content.publish`
- `seo.view`, `seo.edit`
- `leads.view`, `leads.edit`
- `reports.view`
- `websites.view`

**Use Case:** Marketing team leads who need full content control and lead management.

---

### SEO Specialist
**Base Role:** EDITOR
**Additional Permissions:**
- `seo.view`, `seo.edit`, `seo.audit`
- `content.view`, `content.edit`
- `reports.view`
- `websites.view`

**Use Case:** SEO professionals who need full SEO tools access and content editing.

---

### Content Writer (Not assigned to any test user)
**Base Role:** EDITOR
**Additional Permissions:**
- `content.create`, `content.edit`, `content.view`

**Use Case:** Writers who only create and edit content without publishing rights.

---

### Analytics Viewer (Not assigned to any test user)
**Base Role:** VIEWER
**Additional Permissions:**
- `reports.view`
- `content.view`
- `seo.view`

**Use Case:** Stakeholders who need analytics access without editing capabilities.

---

## Screen Access Matrix

### Main Navigation Screens

| Screen | Path | OWNER | ADMIN | EDITOR | VIEWER |
|--------|------|-------|-------|--------|--------|
| Dashboard | `/dashboard` | ✅ | ✅ | ✅ | ✅ |
| Websites | `/websites` | ✅ | ✅ | ✅ (Read) | ✅ (Read) |
| Content | `/content` | ✅ | ✅ | ✅ | ✅ (Read) |
| SEO | `/seo` | ✅ | ✅ (Read) | ✅ (Read) | ✅ (Read) |
| CRO Engine | `/cro` | ✅ | ✅ | ✅ (Read) | ✅ (Read) |
| Local SEO | `/local-seo` | ✅ | ✅ | ✅ (Read) | ✅ (Read) |
| Distribution | `/distribution` | ✅ | ✅ | ✅ (Read) | ✅ (Read) |
| Leads | `/leads` | ✅ | ✅ | ✅ (Read) | ❌ |
| Competitors | `/competitors` | ✅ | ✅ | ✅ (Read) | ✅ (Read) |
| Analytics | `/analytics` | ✅ | ✅ | ✅ | ✅ (Read) |
| AI Assistant | `/assistant` | ✅ | ✅ | ✅ | ⚠️ Limited |
| Integrations | `/integrations` | ✅ | ✅ | ✅ (Read) | ❌ |
| Free Tools | `/tools` | ✅ | ✅ | ✅ | ✅ |
| Agency Portal | `/agency` | ✅ | ⚠️ Limited | ❌ | ❌ |

### Content Sub-Screens

| Screen | Path | OWNER | ADMIN | EDITOR | VIEWER |
|--------|------|-------|-------|--------|--------|
| Overview | `/content` | ✅ | ✅ | ✅ | ✅ |
| Keywords | `/content/keywords` | ✅ | ✅ | ✅ | ✅ |
| Strategy | `/content/strategy` | ✅ | ✅ | ✅ | ✅ |
| Create | `/content/create` | ✅ | ✅ | ✅ | ❌ |
| Library | `/content/library` | ✅ | ✅ | ✅ | ✅ |
| Calendar | `/content/calendar` | ✅ | ✅ | ✅ | ✅ |
| Refresh | `/content/refresh` | ✅ | ✅ | ✅ | ❌ |
| Steal | `/content/steal` | ✅ | ✅ | ✅ | ❌ |

### Analytics Sub-Screens

| Screen | Path | OWNER | ADMIN | EDITOR | VIEWER |
|--------|------|-------|-------|--------|--------|
| Dashboard | `/analytics` | ✅ | ✅ | ✅ | ✅ |
| Reports | `/analytics/reports` | ✅ | ✅ | ✅ | ✅ |
| Goals | `/analytics/goals` | ✅ | ✅ | ✅ | ✅ |
| Traffic | `/analytics/traffic` | ✅ | ✅ | ✅ | ✅ |
| Revenue | `/analytics/revenue` | ✅ | ✅ | ✅ | ✅ |
| Transparency | `/analytics/transparency` | ✅ | ✅ | ✅ | ✅ |
| Benchmarks | `/analytics/benchmarks` | ✅ | ✅ | ✅ | ✅ |

### Settings Sub-Screens

| Screen | Path | OWNER | ADMIN | EDITOR | VIEWER |
|--------|------|-------|-------|--------|--------|
| Profile | `/settings/profile` | ✅ | ✅ | ✅ | ✅ |
| Organization | `/settings/organization` | ✅ | ✅ | ✅ (Read) | ✅ (Read) |
| Team | `/settings/team` | ✅ | ✅ | ✅ (Read) | ❌ |
| Security | `/settings/security` | ✅ | ✅ | ❌ | ❌ |
| Audit Log | `/settings/audit-log` | ✅ | ✅ | ❌ | ❌ |
| Compliance | `/settings/compliance` | ✅ | ✅ | ❌ | ❌ |
| Billing | `/settings/billing` | ✅ | ✅ (Read) | ❌ | ❌ |
| ROI Dashboard | `/settings/roi` | ✅ | ✅ | ✅ (Read) | ✅ (Read) |
| Autopilot | `/settings/autopilot` | ✅ | ✅ | ✅ (Read) | ❌ |

### Free Tools Sub-Screens

| Screen | Path | OWNER | ADMIN | EDITOR | VIEWER |
|--------|------|-------|-------|--------|--------|
| Overview | `/tools` | ✅ | ✅ | ✅ | ✅ |
| SEO Audit | `/tools/seo-audit` | ✅ | ✅ | ✅ | ✅ |
| Content Grader | `/tools/content-grader` | ✅ | ✅ | ✅ | ✅ |
| Headline Analyzer | `/tools/headline-analyzer` | ✅ | ✅ | ✅ | ✅ |
| Keyword Checker | `/tools/keyword-checker` | ✅ | ✅ | ✅ | ✅ |

---

## Testing Checklist

### Basic Authentication Tests
- [ ] Login with OWNER account (`demo@growlyt.com`)
- [ ] Login with ADMIN account (`admin@demo.growlyt.com`)
- [ ] Login with EDITOR account (`editor@demo.growlyt.com`)
- [ ] Login with VIEWER account (`viewer@demo.growlyt.com`)
- [ ] Login with Marketing Manager (`marketing@demo.growlyt.com`)
- [ ] Login with SEO Specialist (`seo@demo.growlyt.com`)

### Role-Based Access Tests

#### As OWNER
- [ ] Can access all navigation items
- [ ] Can manage team members in Settings > Team
- [ ] Can view and edit billing in Settings > Billing
- [ ] Can configure security settings
- [ ] Can access Agency Portal

#### As ADMIN
- [ ] Can access most navigation items
- [ ] Can manage team members
- [ ] Can view billing (read-only)
- [ ] Can configure security settings
- [ ] Limited agency access

#### As EDITOR
- [ ] Can create and edit content
- [ ] Cannot delete content
- [ ] Cannot access billing
- [ ] Cannot manage team
- [ ] Cannot access Agency Portal

#### As VIEWER
- [ ] Can only view content and reports
- [ ] Cannot create or edit anything
- [ ] Cannot access leads
- [ ] Cannot access settings (except profile)

---

## API Permission Enforcement

The backend enforces permissions using the `@RequiresPermission` annotation:

```java
@RequiresPermission("content:create")
public ResponseEntity<Article> createArticle(...) { }
```

Frontend should check permissions before displaying actions:
- Hide "Create" buttons for users without `content:create`
- Hide "Delete" buttons for users without `content:delete`
- Disable form fields for read-only users

---

## Best Practices

1. **Least Privilege Principle**: Assign users the minimum permissions needed for their role
2. **Custom Roles**: Use custom roles for specialized team members (Marketing Manager, SEO Specialist)
3. **Regular Audits**: Review user permissions periodically via Settings > Audit Log
4. **Testing**: Test all user flows with different role accounts before release

---

## Quick Reference

| Need to... | Required Permission | Minimum Role |
|------------|---------------------|--------------|
| View content | `content:read` | VIEWER |
| Create content | `content:create` | EDITOR |
| Edit content | `content:update` | EDITOR |
| Delete content | `content:delete` | ADMIN |
| Publish content | `content:publish` | EDITOR |
| Manage team | `users:create`, `users:update` | ADMIN |
| View billing | `billing:read` | ADMIN |
| Manage billing | `billing:update` | OWNER |
| Configure SEO | `seo:edit` | Custom Role |
| Run SEO audits | `seo:audit` | Custom Role |
| Manage leads | `leads:update` | ADMIN |
| Access Agency | `agency:read` | OWNER |
