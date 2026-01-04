# Growlyt - Roles & Permissions Guide

## Test User Credentials

> **Password for ALL test users:** `password`

---

## User Accounts

| # | Email | Password | System Role | Custom Role | Full Name |
|---|-------|----------|-------------|-------------|-----------|
| 1 | `demo@growlyt.com` | `password` | OWNER | - | Demo User |
| 2 | `admin@demo.growlyt.com` | `password` | ADMIN | - | Admin User |
| 3 | `editor@demo.growlyt.com` | `password` | EDITOR | - | Editor User |
| 4 | `viewer@demo.growlyt.com` | `password` | VIEWER | - | Viewer User |
| 5 | `marketing@demo.growlyt.com` | `password` | EDITOR | Marketing Manager | Marketing Manager |
| 6 | `seo@demo.growlyt.com` | `password` | EDITOR | SEO Specialist | SEO Specialist |

---

## System Roles

### 1. OWNER
**Description:** Full access to all features and settings

**Permissions:** `*` (All permissions)

**Access:**
- All modules and features
- Organization management
- Billing management
- Team management
- Security settings
- Agency portal

---

### 2. ADMIN
**Description:** Administrative access to organization settings and users

**Permissions:**
```
org:read, org:update
billing:read
users:read, users:create, users:update, users:delete
content:read, content:create, content:update, content:delete, content:publish
sites:read, sites:create, sites:update, sites:delete
reports:read
leads:read, leads:update
```

**Access:**
- Most modules (read/write)
- Team management
- Billing (read-only)
- Security settings

---

### 3. EDITOR
**Description:** Content creation and editing capabilities

**Permissions:**
```
content:read, content:create, content:update, content:publish
sites:read
reports:read
leads:read
```

**Access:**
- Content creation and editing
- Read access to most modules
- Cannot delete content
- Cannot manage team or billing

---

### 4. VIEWER
**Description:** Read-only access to content and reports

**Permissions:**
```
content:read
sites:read
reports:read
```

**Access:**
- View content and reports only
- No editing capabilities
- No access to leads, integrations, or settings

---

## Custom Roles

### Marketing Manager
| Property | Value |
|----------|-------|
| Base Role | EDITOR |
| Permissions | `content.create`, `content.edit`, `content.delete`, `content.publish`, `seo.view`, `seo.edit`, `leads.view`, `leads.edit`, `reports.view`, `websites.view` |
| Use Case | Marketing team leads who need full content control and lead management |

### SEO Specialist
| Property | Value |
|----------|-------|
| Base Role | EDITOR |
| Permissions | `seo.view`, `seo.edit`, `seo.audit`, `content.view`, `content.edit`, `reports.view`, `websites.view` |
| Use Case | SEO professionals who need full SEO tools access and content editing |

---

## Screen Access by Role

### Main Navigation

| Screen | Path | OWNER | ADMIN | EDITOR | VIEWER |
|--------|------|:-----:|:-----:|:------:|:------:|
| Dashboard | `/dashboard` | ✅ | ✅ | ✅ | ✅ |
| Websites | `/websites` | ✅ | ✅ | 👁️ | 👁️ |
| Content | `/content` | ✅ | ✅ | ✅ | 👁️ |
| SEO | `/seo` | ✅ | 👁️ | 👁️ | 👁️ |
| CRO Engine | `/cro` | ✅ | ✅ | 👁️ | 👁️ |
| Local SEO | `/local-seo` | ✅ | ✅ | 👁️ | 👁️ |
| Distribution | `/distribution` | ✅ | ✅ | 👁️ | 👁️ |
| Leads | `/leads` | ✅ | ✅ | 👁️ | ❌ |
| Competitors | `/competitors` | ✅ | ✅ | 👁️ | 👁️ |
| Analytics | `/analytics` | ✅ | ✅ | ✅ | 👁️ |
| AI Assistant | `/assistant` | ✅ | ✅ | ✅ | ⚠️ |
| Integrations | `/integrations` | ✅ | ✅ | 👁️ | ❌ |
| Free Tools | `/tools` | ✅ | ✅ | ✅ | ✅ |
| Agency Portal | `/agency` | ✅ | ⚠️ | ❌ | ❌ |

**Legend:** ✅ Full Access | 👁️ Read Only | ⚠️ Limited | ❌ No Access

---

### Content Module

| Screen | Path | OWNER | ADMIN | EDITOR | VIEWER |
|--------|------|:-----:|:-----:|:------:|:------:|
| Overview | `/content` | ✅ | ✅ | ✅ | 👁️ |
| Keywords | `/content/keywords` | ✅ | ✅ | ✅ | 👁️ |
| Strategy | `/content/strategy` | ✅ | ✅ | ✅ | 👁️ |
| Create | `/content/create` | ✅ | ✅ | ✅ | ❌ |
| Library | `/content/library` | ✅ | ✅ | ✅ | 👁️ |
| Calendar | `/content/calendar` | ✅ | ✅ | ✅ | 👁️ |
| Refresh | `/content/refresh` | ✅ | ✅ | ✅ | ❌ |
| Steal | `/content/steal` | ✅ | ✅ | ✅ | ❌ |

---

### Analytics Module

| Screen | Path | OWNER | ADMIN | EDITOR | VIEWER |
|--------|------|:-----:|:-----:|:------:|:------:|
| Dashboard | `/analytics` | ✅ | ✅ | ✅ | 👁️ |
| Reports | `/analytics/reports` | ✅ | ✅ | ✅ | 👁️ |
| Goals | `/analytics/goals` | ✅ | ✅ | ✅ | 👁️ |
| Traffic | `/analytics/traffic` | ✅ | ✅ | ✅ | 👁️ |
| Revenue | `/analytics/revenue` | ✅ | ✅ | ✅ | 👁️ |
| Transparency | `/analytics/transparency` | ✅ | ✅ | ✅ | 👁️ |
| Benchmarks | `/analytics/benchmarks` | ✅ | ✅ | ✅ | 👁️ |

---

### Settings Module

| Screen | Path | OWNER | ADMIN | EDITOR | VIEWER |
|--------|------|:-----:|:-----:|:------:|:------:|
| Profile | `/settings/profile` | ✅ | ✅ | ✅ | ✅ |
| Organization | `/settings/organization` | ✅ | ✅ | 👁️ | 👁️ |
| Team | `/settings/team` | ✅ | ✅ | 👁️ | ❌ |
| Security | `/settings/security` | ✅ | ✅ | ❌ | ❌ |
| Audit Log | `/settings/audit-log` | ✅ | ✅ | ❌ | ❌ |
| Compliance | `/settings/compliance` | ✅ | ✅ | ❌ | ❌ |
| Billing | `/settings/billing` | ✅ | 👁️ | ❌ | ❌ |
| ROI Dashboard | `/settings/roi` | ✅ | ✅ | 👁️ | 👁️ |
| Autopilot | `/settings/autopilot` | ✅ | ✅ | 👁️ | ❌ |

---

### Free Tools Module

| Screen | Path | OWNER | ADMIN | EDITOR | VIEWER |
|--------|------|:-----:|:-----:|:------:|:------:|
| Overview | `/tools` | ✅ | ✅ | ✅ | ✅ |
| SEO Audit | `/tools/seo-audit` | ✅ | ✅ | ✅ | ✅ |
| Content Grader | `/tools/content-grader` | ✅ | ✅ | ✅ | ✅ |
| Headline Analyzer | `/tools/headline-analyzer` | ✅ | ✅ | ✅ | ✅ |
| Keyword Checker | `/tools/keyword-checker` | ✅ | ✅ | ✅ | ✅ |

---

## Permission Quick Reference

| Action | Permission Required | Minimum Role |
|--------|---------------------|--------------|
| View content | `content:read` | VIEWER |
| Create content | `content:create` | EDITOR |
| Edit content | `content:update` | EDITOR |
| Delete content | `content:delete` | ADMIN |
| Publish content | `content:publish` | EDITOR |
| View websites | `sites:read` | VIEWER |
| Create websites | `sites:create` | ADMIN |
| Edit websites | `sites:update` | ADMIN |
| Delete websites | `sites:delete` | ADMIN |
| View reports | `reports:read` | VIEWER |
| View leads | `leads:read` | EDITOR |
| Manage leads | `leads:update` | ADMIN |
| View users | `users:read` | ADMIN |
| Manage users | `users:create`, `users:update`, `users:delete` | ADMIN |
| View billing | `billing:read` | ADMIN |
| Manage billing | `billing:update` | OWNER |
| View organization | `org:read` | ADMIN |
| Manage organization | `org:update` | ADMIN |
| Access Agency | `agency:read` | OWNER |

---

## Testing Scenarios

### Test Case 1: OWNER Access
1. Login with `demo@growlyt.com` / `password`
2. Verify access to all navigation items
3. Verify can manage team in Settings > Team
4. Verify can edit billing in Settings > Billing
5. Verify can access Agency Portal

### Test Case 2: ADMIN Access
1. Login with `admin@demo.growlyt.com` / `password`
2. Verify access to most navigation items
3. Verify can manage team members
4. Verify billing is read-only
5. Verify limited agency access

### Test Case 3: EDITOR Access
1. Login with `editor@demo.growlyt.com` / `password`
2. Verify can create and edit content
3. Verify cannot delete content
4. Verify cannot access billing
5. Verify cannot manage team
6. Verify no Agency Portal access

### Test Case 4: VIEWER Access
1. Login with `viewer@demo.growlyt.com` / `password`
2. Verify read-only access to content
3. Verify cannot create or edit
4. Verify no leads access
5. Verify only profile settings accessible

### Test Case 5: Custom Role - Marketing Manager
1. Login with `marketing@demo.growlyt.com` / `password`
2. Verify full content access including delete
3. Verify SEO edit access
4. Verify leads edit access

### Test Case 6: Custom Role - SEO Specialist
1. Login with `seo@demo.growlyt.com` / `password`
2. Verify full SEO access including audit
3. Verify content edit access (not delete)
4. Verify reports access

---

## Notes

- All users belong to the Demo Organization (`11111111-1111-1111-1111-111111111111`)
- Passwords were updated in the database to `password` for testing convenience
- Custom roles extend base system roles with additional permissions
- The `*` permission grants access to everything (OWNER only)
