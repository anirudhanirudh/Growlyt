# Section Documentation Traces

This file documents the source files used to create each manual section.

---

## 01-DASHBOARD.md

**Source File**: `/src/app/dashboard/page.tsx`

**Elements Documented**:
- StatCardGrid with 4 cards (Total Visitors, Content Published, New Leads, Conversion Rate)
- Quick Actions section (Create Content, Track Keywords, Add Lead, Run SEO Audit)
- Traffic Overview chart
- Lead Sources pie chart
- Recent Activity feed
- Content Performance graph

---

## 02-WEBSITES.md

**Source File**: `/src/app/websites/page.tsx`

**Elements Documented**:
- Website creation with AI
- Website types (Company, Blog)
- Status states (Draft, Published, Under Review)
- Website cards displaying name, type, URL, status, pages
- Edit and Settings buttons
- Tabs (Sites, Domains, Themes)

---

## 03-CONTENT.md

**Source File**: `/src/app/content/page.tsx`

**Elements Documented**:
- StatCards (Total Articles, Published, Drafts, Avg SEO Score)
- Generate Content button
- Quick Actions (Create Article, Keyword Research, Content Strategy, View Library)
- Content sections (Keywords, Strategy, Create, Library, Calendar, Refresh)
- Content Creation Workflow guide

---

## 04-SEO.md

**Source File**: `/src/app/seo/page.tsx`

**Elements Documented**:
- Website selection cards
- Website features (Health Monitoring, Issue Tracking, Core Web Vitals, GSC)
- Run Audit functionality
- Keyword tracking
- Issues list
- Core Web Vitals metrics

---

## 05-CRO.md

**Source File**: `/src/app/cro/page.tsx`

**Elements Documented**:
- StatCards (Running Experiments, Total Sessions, Session Conversion, Frustrated Sessions, Pending Actions)
- Website selector dropdown
- 7 tabs (Overview, Experiments, Heatmaps, Sessions, Personalize, Forms, Actions)
- A/B testing creation
- Session recordings
- Heatmap types
- Form analytics
- AI recommendations

---

## 06-LOCAL-SEO.md

**Source File**: `/src/app/local-seo/page.tsx`

**Elements Documented**:
- StatCards (GBP Optimization, Average Rating, Citation Score, Local Rankings)
- Sync GBP and Manage GBP buttons
- Google Business Profile status
- Recent Reviews list
- Citations summary
- Location Pages
- Quick Actions

---

## 07-DISTRIBUTION.md

**Source File**: `/src/app/distribution/page.tsx`

**Elements Documented**:
- StatCards (Total Followers, Posts This Month, Total Impressions, Engagement Rate)
- Manage Accounts and Create Post buttons
- Connected Platforms (LinkedIn, Twitter/X, Facebook, Instagram)
- Quick Actions (Create Post, Social Calendar, Repurpose Content, Create Newsletter)
- Upcoming Posts list
- AI Suggestions

---

## 08-LEADS.md

**Source File**: `/src/app/leads/page.tsx`

**Elements Documented**:
- StatCards (Total Leads, Hot Leads, Conversions, This Month)
- Add Lead button
- Quick Actions (Add Lead, Create Form, New Sequence, Email Template)
- Recent Leads list with temperature badges (Hot, Warm, Cold)
- Lead Sections (All Leads, Capture Forms, Nurture Sequences, Email Templates, Lead Scoring)
- Lead Management Workflow guide

---

## 09-COMPETITORS.md

**Source File**: `/src/app/competitors/page.tsx`

**Elements Documented**:
- StatCards (Competitors Tracked, Content Opportunities, Pending Recommendations, Unread Alerts)
- Analyze All and Add Competitor buttons
- 6 tabs (Overview, Content Gaps, Recommendations, Market Position, Overtake, Alerts)
- Search and filter
- Competitor cards (name, domain, status, metrics)
- Top Opportunities list
- High Impact Actions list

---

## 10-ANALYTICS.md

**Source File**: `/src/app/analytics/page.tsx`

**Elements Documented**:
- Health Score hero section
- Date range selector (7d, 30d, 90d, quarter)
- StatCards (Total Visitors, Avg Position, New Leads, Content Published)
- Traffic Trend chart (area chart)
- Traffic Sources chart (pie chart)
- AI Insights panel
- Goal Progress section
- Top Content list
- Quick Actions

---

## 11-ASSISTANT.md

**Source File**: `/src/app/assistant/page.tsx`

**Elements Documented**:
- Sidebar with conversation list
- New Conversation button
- Search conversations
- Starred and archived conversations
- Main chat area
- Welcome screen with suggestion cards
- Message bubbles (user and assistant)
- Streaming responses
- Feedback buttons (thumbs up/down)
- Input area with send button
- View History and Preferences links

---

## 12-FREE-TOOLS.md

**Source File**: `/src/app/tools/page.tsx`

**Elements Documented**:
- Tools grid (4 tools)
- SEO Audit tool (blue)
- Content Grader tool (green)
- Headline Analyzer tool (purple)
- Keyword Difficulty Checker tool (amber)
- Feature lists for each tool

---

## 13-INTEGRATIONS.md

**Source File**: `/src/app/integrations/page.tsx`

**Elements Documented**:
- Connected Integrations summary card
- Search and category filter tabs
- Integration cards (icon, name, description, features)
- Premium badge
- Connected badge
- Connect and Configure buttons
- IntegrationConfigModal
- ConnectIntegrationModal

---

## 14-AGENCY.md

**Source File**: `/src/app/agency/page.tsx`

**Elements Documented**:
- Verification banner (if not verified)
- StatCards (Active Clients, Monthly Revenue, Total Seats, Avg Health Score)
- View Billing and Add Client buttons
- Recent Clients list (name, status, plan, last activity)
- Billing Summary card
- Alerts card
- Quick Actions (Apply Templates, Customize Branding)

---

## 15-SETTINGS.md

**Source Files**:
- `/src/app/settings/page.tsx` (redirects to profile)
- `/src/app/settings/profile/page.tsx`
- `/src/app/settings/organization/page.tsx`
- `/src/app/settings/billing/page.tsx`

**Elements Documented**:
- Profile settings (photo, name, email, phone, timezone, language)
- Change Password dialog
- Organization settings (logo, name, website, industry, company size)
- Delete Organization (danger zone)
- Billing settings (current plan, usage bars, payment method, billing history)
- Change Plan modal
- Cancel Subscription dialog

---

## 16-HELP.md

**Source File**: `/src/app/help/page.tsx`

**Elements Documented**:
- Search bar
- Quick Links (Documentation, Video Tutorials, Blog)
- FAQ Categories sidebar
- FAQ accordion list
- Contact Support cards (Live Chat, Email, Phone)
- FAQ content from faqs array
