# Growlyt Manual Testing Guide

This document provides comprehensive manual testing instructions for the completed Foundation (01), Onboarding (02), Website Engine (03), Content Engine (04), SEO Engine (05), Lead Management (06), Competitor Intelligence (07), CRO Engine (08), Local SEO (09), Distribution (10), Reporting (11), AI-Assistant (12), Integration (13), and External Integration (17) stories.

---

## Table of Contents

1. [Quick Start - Running the Application](#1-quick-start---running-the-application)
2. [Foundation Story Testing](#2-foundation-story-testing)
3. [Onboarding Story Testing](#3-onboarding-story-testing)
4. [Test Checklists](#4-test-checklists)
5. [Troubleshooting](#5-troubleshooting)
6. [Service URLs & Credentials](#6-service-urls--credentials)
7. [Website Engine Story Testing](#7-website-engine-story-testing)
8. [Website Engine Test Checklist](#8-website-engine-test-checklist)
9. [Content Engine Story Testing](#9-content-engine-story-testing)
10. [Content Engine Test Checklist](#10-content-engine-test-checklist)
11. [SEO Engine Story Testing](#11-seo-engine-story-testing)
12. [SEO Engine Test Checklist](#12-seo-engine-test-checklist)
13. [Lead Management Story Testing](#13-lead-management-story-testing)
14. [Lead Management Test Checklist](#14-lead-management-test-checklist)
15. [Competitor Intelligence Story Testing](#15-competitor-intelligence-story-testing)
16. [Competitor Intelligence Test Checklist](#16-competitor-intelligence-test-checklist)
17. [CRO Engine Story Testing](#17-cro-engine-story-testing)
18. [CRO Engine Test Checklist](#18-cro-engine-test-checklist)
19. [Local SEO Story Testing](#19-local-seo-story-testing)
20. [Local SEO Test Checklist](#20-local-seo-test-checklist)
21. [Distribution Story Testing](#21-distribution-story-testing)
22. [Distribution Test Checklist](#22-distribution-test-checklist)
23. [Reporting Story Testing](#23-reporting-story-testing)
24. [Reporting Test Checklist](#24-reporting-test-checklist)
25. [AI-Assistant Story Testing](#25-ai-assistant-story-testing)
26. [AI-Assistant Test Checklist](#26-ai-assistant-test-checklist)
27. [Integration Story Testing](#27-integration-story-testing)
28. [Integration Test Checklist](#28-integration-test-checklist)
29. [External Integration Story Testing (MOD-17)](#29-external-integration-story-testing-mod-17)
30. [Influencer Toolkit Testing](#30-influencer-toolkit-testing)
31. [Embed Forms Testing](#31-embed-forms-testing)
32. [Unified Experience Testing](#32-unified-experience-testing)
33. [External Integration Seed Data](#33-external-integration-seed-data)
34. [External Integration Test Checklist](#34-external-integration-test-checklist)
35. [Configuration Requirements](#35-configuration-requirements)

---

## 1. Quick Start - Running the Application

### Prerequisites

Ensure you have the following installed:

| Software | Version | Verify Command |
|----------|---------|----------------|
| Java JDK | 21+ | `java --version` |
| Maven | 3.9+ | `mvn --version` |
| Node.js | 18+ | `node --version` |
| npm | 9+ | `npm --version` |
| Docker | Latest | `docker --version` |
| Docker Compose | Latest | `docker-compose --version` |

### Step 1: Start Infrastructure Services

Open a terminal and run:

```bash
# Navigate to project root
cd /Users/krishnanmariappan/0Ayphen/AI-APP/Growlyt

# Start all Docker services
docker-compose up -d

# Verify all services are running
docker-compose ps
```

**Expected Output:** All services should show status as "Up" or "Up (healthy)"

**Services Started:**

| Service | Port(s) | Purpose |
|---------|---------|---------|
| PostgreSQL | 5432 | Main database |
| Redis | 6379 | Cache & sessions |
| RabbitMQ | 5672, 15672 | Message queue |
| Elasticsearch | 9200 | Full-text search |
| MailHog | 1025, 8025 | Email testing (SMTP & Web UI) |
| MinIO | 9000, 9001 | S3-compatible storage |
| Prometheus | 9090 | Metrics collection |
| Grafana | 3001 | Monitoring dashboards |
| Loki | 3100 | Log aggregation |
| Jaeger | 16686 | Distributed tracing |

### Step 2: Start the Backend Server

Open a **new terminal**:

```bash
# Navigate to backend directory
cd /Users/krishnanmariappan/0Ayphen/AI-APP/Growlyt/growlyt-backend

# Start the backend server
./mvnw spring-boot:run
```

**Wait for:** `Started GrowlytApplication in X seconds`

**Verify:** Open http://localhost:8080/actuator/health - should return `{"status":"UP"}`

### Step 3: Start the Frontend Server

Open a **new terminal**:

```bash
# Navigate to frontend directory
cd /Users/krishnanmariappan/0Ayphen/AI-APP/Growlyt/growlyt-frontend

# Install dependencies (first time only)
npm install

# Start development server
npm run dev
```

**Wait for:** `Ready in X.Xs`

**Verify:** Open http://localhost:3000 - should redirect to login page

---

## 2. Foundation Story Testing

### 2.1 Infrastructure Verification

Before testing the application, verify all infrastructure services are working:

| Test | How to Verify | Expected Result |
|------|---------------|-----------------|
| PostgreSQL | `docker exec -it growlyt-postgres psql -U growlyt -d growlyt -c '\dt'` | Shows database tables |
| Redis | `docker exec -it growlyt-redis redis-cli ping` | Returns `PONG` |
| RabbitMQ | Open http://localhost:15672 | Login page loads |
| MailHog | Open http://localhost:8025 | Email inbox UI loads |
| Grafana | Open http://localhost:3001 | Dashboard login page |

### 2.2 User Registration Flow

**Test Objective:** Verify a new user can successfully register an account.

#### Steps:

1. **Navigate to Registration Page**
   - Open http://localhost:3000/register
   - **Expected:** Two-step registration form loads

2. **Fill Step 1 - Personal Information**
   ```
   First Name: Test
   Last Name: User
   Email: testuser@example.com
   Password: TestPassword123!
   ```
   - **Expected:** Form validates as you type
   - Click "Next"
   - **Expected:** Proceeds to Step 2

3. **Fill Step 2 - Business Information**
   ```
   Company Name: Test Company Inc
   Industry: Technology (select from dropdown)
   Company Size: 11-50 (select from dropdown)
   ```
   - Check "I agree to Terms of Service"
   - Click "Create Account"
   - **Expected:** Success message, redirect to email verification pending page

4. **Verify Email Received**
   - Open http://localhost:8025 (MailHog)
   - **Expected:** Email from Growlyt with verification link
   - Click the verification link in the email
   - **Expected:** Email verified successfully, redirect to login

#### Negative Tests:

| Test | Action | Expected Result |
|------|--------|-----------------|
| Invalid email | Enter "notanemail" | "Invalid email format" error |
| Weak password | Enter "123" | "Password must be at least 8 characters" |
| Existing email | Register with same email twice | "Email already registered" error |
| Missing fields | Leave required fields empty | Validation errors shown |

### 2.3 User Login Flow

**Test Objective:** Verify registered users can log in.md file .

#### Steps:

1. **Navigate to Login Page**
   - Open http://localhost:3000/login
   - **Expected:** Login form with email/password fields

2. **Enter Valid Credentials**
   ```
   Email: testuser@example.com
   Password: TestPassword123!
   ```
   - Click "Sign in"
   - **Expected:** Successful login, redirect to dashboard or onboarding

3. **Test Remember Me**
   - Check "Remember me" checkbox
   - Login successfully
   - Close browser, reopen
   - **Expected:** Still logged in (session persists)

#### Negative Tests:

| Test | Action | Expected Result |
|------|--------|-----------------|
| Wrong password | Enter incorrect password | "Invalid credentials" error |
| Non-existent email | Enter unregistered email | "Invalid credentials" error |
| Unverified email | Login before verifying | "Please verify your email" message |

### 2.4 Forgot Password Flow

**Test Objective:** Verify password reset functionality.

#### Steps:

1. **Request Password Reset**
   - Navigate to http://localhost:3000/login
   - Click "Forgot password?"
   - Enter registered email: `testuser@example.com`
   - Click "Send reset link"
   - **Expected:** Success message

2. **Check Reset Email**
   - Open http://localhost:8025 (MailHog)
   - **Expected:** Password reset email received
   - Click reset link in email

3. **Set New Password**
   - Enter new password: `NewPassword456!`
   - Confirm password
   - Click "Reset Password"
   - **Expected:** Password changed, redirect to login

4. **Login with New Password**
   - Login using new password
   - **Expected:** Successful login

### 2.5 Logout Flow

**Test Objective:** Verify users can log out properly.

#### Steps:

1. **Logout from Application**
   - While logged in, click user avatar/menu (top right)
   - Click "Logout"
   - **Expected:** Logged out, redirect to login page

2. **Verify Session Cleared**
   - Try accessing http://localhost:3000/dashboard directly
   - **Expected:** Redirected to login page

3. **Test Protected Routes**
   - While logged out, try accessing:
     - `/dashboard`
     - `/settings`
     - `/onboarding`
   - **Expected:** All redirect to login

---

## 3. Onboarding Story Testing

**Prerequisites:** Complete registration and login first.

### 3.1 Complete Onboarding Flow

**Test Objective:** Walk through the entire onboarding wizard successfully.

#### Step 1: Welcome Screen
- **Expected:** Welcome message with "Get Started" button
- Click "Get Started"
- **Expected:** Progress to next step

#### Step 2: Business Information
- Fill in:
  ```
  Business Name: Acme Technologies
  Website: https://acme-tech.example.com
  Description: We provide cloud-based solutions for small businesses
  ```
- **Expected:** Form validates inputs
- Click "Continue"

#### Step 3: Industry Selection
- Select industry from dropdown (e.g., "Technology - Software")
- Select sub-industry if applicable
- **Expected:** Selection is highlighted
- Click "Continue"

#### Step 4: Business Profile Review
- **Expected:** AI-generated business profile displayed
- Review the profile summary
- Option to edit if needed
- Click "Continue"

#### Step 5: Target Personas
- Click "Add Persona"
- Fill in persona details:
  ```
  Name: Tech Decision Maker
  Role: CTO / IT Director
  Age Range: 35-50
  Goals: Improve efficiency, reduce costs
  Challenges: Legacy systems, budget constraints
  ```
- **Expected:** Persona saved and displayed
- Add another persona if desired
- Click "Continue"

#### Step 6: Marketing Audit
- **Expected:** Marketing audit analysis displayed
- Review categories:
  - Website Analysis
  - SEO Status
  - Content Assessment
  - Social Media Presence
- Click "Continue"

#### Step 7: ROI Calculator
- **Expected:** ROI projections displayed
- Review projections for:
  - 3 months
  - 6 months
  - 12 months
- Click "Continue"

#### Step 8: Goals Selection
- Select marketing goals (checkboxes):
  - [ ] Increase website traffic
  - [ ] Generate more leads
  - [ ] Improve conversion rate
  - [ ] Build brand awareness
- Click "Continue"

#### Step 9: Completion
- **Expected:** Summary of completed onboarding
- Click "Go to Dashboard"
- **Expected:** Redirect to main dashboard

### 3.2 Progress Tracking Tests

| Test | Action | Expected Result |
|------|--------|-----------------|
| Progress bar | Navigate through steps | Bar fills progressively |
| Step indicators | Observe step numbers | Completed steps show checkmarks |
| Back navigation | Click "Back" button | Returns to previous step with data intact |
| Page refresh | Refresh browser mid-onboarding | Data persists, same step shown |
| Skip optional | Skip optional step | Can continue without error |

### 3.3 Business Profile Tests

| Test | Action | Expected Result |
|------|--------|-----------------|
| Create profile | Submit business info | Profile created successfully |
| Edit profile | Modify after creation | Changes saved |
| Required fields | Leave required fields empty | Validation errors shown |
| Website format | Enter invalid URL | "Invalid URL format" error |
| Long description | Enter 500+ characters | Accepts within limit |

### 3.4 Target Persona Tests

| Test | Action | Expected Result |
|------|--------|-----------------|
| Add persona | Click "Add Persona" | Form appears |
| Edit persona | Click edit icon on existing | Can modify details |
| Delete persona | Click delete icon | Persona removed (with confirmation) |
| Multiple personas | Add 3+ personas | All display correctly |
| Empty persona | Submit without filling | Validation errors |

### 3.5 Marketing Audit Tests

| Test | Action | Expected Result |
|------|--------|-----------------|
| View audit | Complete business profile | Audit data displayed |
| Categories | Check all sections | All audit categories present |
| Scores | Review scores | Numeric scores with explanations |
| Recommendations | Check recommendations | Action items listed |

### 3.6 ROI Calculator Tests

| Test | Action | Expected Result |
|------|--------|-----------------|
| View projections | Navigate to ROI step | Projections displayed |
| Time periods | Check all periods | 3, 6, 12 month data shown |
| Metrics | Review metrics | Traffic, leads, revenue projections |

---

## 4. Test Checklists

### Foundation Story Checklist

**Infrastructure:**
- [ ] Docker services start successfully
- [ ] All services show healthy status
- [ ] Backend starts without errors
- [ ] Frontend starts without errors
- [ ] Swagger UI loads (http://localhost:8080/swagger-ui.html)

**Registration:**
- [ ] Registration page loads
- [ ] Step 1 validates personal info
- [ ] Step 2 validates business info
- [ ] Account creates successfully
- [ ] Verification email sent
- [ ] Email verification works
- [ ] Invalid inputs show errors

**Login:**
- [ ] Login page loads
- [ ] Valid credentials login successfully
- [ ] Invalid credentials show error
- [ ] Remember me works
- [ ] Redirect to intended page works

**Password Reset:**
- [ ] Forgot password sends email
- [ ] Reset link works
- [ ] New password saves
- [ ] Can login with new password

**Session Management:**
- [ ] Logout clears session
- [ ] Protected routes redirect to login
- [ ] Token refresh works silently

---

### Onboarding Story Checklist

**Flow:**
- [ ] Onboarding starts after first login
- [ ] Welcome screen displays
- [ ] All steps load correctly
- [ ] Progress bar updates
- [ ] Back navigation works
- [ ] Completion redirects to dashboard

**Business Profile:**
- [ ] Form accepts valid input
- [ ] Validation errors display
- [ ] Profile saves successfully
- [ ] Industry dropdown populates
- [ ] Profile can be edited

**Target Personas:**
- [ ] Can add new persona
- [ ] Can edit existing persona
- [ ] Can delete persona
- [ ] Multiple personas supported

**Marketing Audit:**
- [ ] Audit generates
- [ ] All categories display
- [ ] Scores are visible
- [ ] Recommendations shown

**ROI Calculator:**
- [ ] Projections display
- [ ] Multiple time periods shown
- [ ] Numbers are reasonable

**Data Persistence:**
- [ ] Data persists on refresh
- [ ] Data persists on back/forward
- [ ] Completed steps remembered

---

## 5. Troubleshooting

### Common Issues and Solutions

| Issue | Cause | Solution |
|-------|-------|----------|
| Docker services won't start | Containers from previous run | `docker-compose down -v && docker-compose up -d` |
| Port 8080 already in use | Another process using port | `lsof -ti:8080 \| xargs kill -9` |
| Port 3000 already in use | Another process using port | `lsof -ti:3000 \| xargs kill -9` |
| Backend can't connect to DB | PostgreSQL not ready | Wait 30s, check `docker-compose ps postgres` |
| Emails not appearing | MailHog issue | Check http://localhost:8025 is running |
| Login fails after registration | Email not verified | Check MailHog for verification email |
| JWT token invalid | Token expired | Clear localStorage, re-login |
| CORS errors in browser | Backend CORS misconfigured | Check `application.yml` CORS settings |
| Frontend shows blank page | Build error | Check terminal for errors, run `npm run build` |

### Viewing Logs

**Backend Logs:**
```bash
# In the terminal running the backend
# Or start with logging to file:
./mvnw spring-boot:run 2>&1 | tee backend.log
```

**Frontend Logs:**
```bash
# In the terminal running the frontend
# Or check browser DevTools Console (F12)
```

**Docker Service Logs:**
```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f postgres
docker-compose logs -f redis
docker-compose logs -f rabbitmq
```

### Resetting the Environment

If you need a fresh start:

```bash
# Stop all services and remove data
docker-compose down -v

# Remove node_modules and reinstall
cd growlyt-frontend && rm -rf node_modules && npm install

# Start fresh
docker-compose up -d
```

---

## 6. Service URLs & Credentials

### Application URLs

| Service | URL | Notes |
|---------|-----|-------|
| **Frontend** | http://localhost:3000 | Main application |
| **Backend API** | http://localhost:8080 | REST API base |
| **Swagger UI** | http://localhost:8080/swagger-ui.html | API documentation |
| **Health Check** | http://localhost:8080/actuator/health | Backend health |

### Monitoring & Development Tools

| Tool | URL | Username | Password |
|------|-----|----------|----------|
| **Grafana** | http://localhost:3001 | admin | growlyt_dev_password |
| **Prometheus** | http://localhost:9090 | - | - |
| **Jaeger** | http://localhost:16686 | - | - |
| **RabbitMQ** | http://localhost:15672 | growlyt | growlyt_dev_password |
| **MinIO** | http://localhost:9001 | growlyt | growlyt_dev_password |
| **MailHog** | http://localhost:8025 | - | - |

### Database Access

```bash
# Connect to PostgreSQL
docker exec -it growlyt-postgres psql -U growlyt -d growlyt

# Common commands:
\dt                    # List tables
\d users               # Describe users table
SELECT * FROM users;   # View users
```

### API Testing with curl

**Register:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "curl-test@example.com",
    "password": "CurlTest123!",
    "firstName": "Curl",
    "lastName": "Test",
    "companyName": "Curl Test Co"
  }'
```

**Login:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "curl-test@example.com",
    "password": "CurlTest123!"
  }'
```

**Get Industries (no auth):**
```bash
curl http://localhost:8080/api/v1/onboarding/industries
```

**Authenticated Request (replace TOKEN):**
```bash
curl http://localhost:8080/api/v1/users/profile \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

---

## 7. Website Engine Story Testing

**Prerequisites:** Complete onboarding first (business profile required for website generation).

### 7.1 Website Dashboard Testing

**Test Objective:** Verify the website dashboard displays correctly.

#### Steps:

1. **Navigate to Website Dashboard**
   - Open http://localhost:3000/dashboard/websites
   - **Expected:** Dashboard loads with website list or empty state

2. **Check Empty State**
   - If no websites exist
   - **Expected:** "Generate Website" CTA button displayed

3. **View Website Cards** (if websites exist)
   - **Expected:** Each card shows name, type, status, preview thumbnail
   - **Expected:** Status badges (Draft, Published, Generating)

### 7.2 AI Website Generation Testing

**Test Objective:** Verify AI can generate complete websites.

#### Test Case: Generate Company Website

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Generate Website" button | Generation modal opens |
| 2 | Select "Company Website" type | Company option selected |
| 3 | Confirm business profile data | Pre-filled from onboarding |
| 4 | Click "Start Generation" | Generation begins |
| 5 | Watch progress indicator | Shows current step (Analyzing, Generating Pages, etc.) |
| 6 | Wait for completion (< 3 min) | Success message shown |
| 7 | Auto-redirect to editor | Website editor opens with generated pages |

#### Test Case: Generate Blog Website

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Generate Website" → "Blog Website" | Blog type selected |
| 2 | Click "Start Generation" | Generation begins |
| 3 | Wait for completion (< 5 min) | Blog with 5 initial articles created |
| 4 | Verify pages | HOME, CATEGORY pages, AUTHOR page, 5 BLOG_POST pages |

**Generation Progress States:**
- PENDING → ANALYZING → GENERATING_STRUCTURE → GENERATING_CONTENT → GENERATING_IMAGES → OPTIMIZING → COMPLETED

### 7.3 Page Management Testing

#### Test Case: View & Navigate Pages

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open website in editor | Page list sidebar visible |
| 2 | View page hierarchy | Parent/child pages shown with indentation |
| 3 | Click on a page | Page content loads in editor canvas |
| 4 | Check page types | Icons for HOME, ABOUT, SERVICES, etc. |
| 5 | View page status | Draft/Published badge on each page |

#### Test Case: Create New Page

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Add Page" button | Page type selector modal opens |
| 2 | Select page type (e.g., LANDING) | Type selected |
| 3 | Enter page title and slug | Form validates |
| 4 | Click "Create" | New page created and opens in editor |

#### Test Case: Reorder Pages

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Drag a page in the list | Visual feedback during drag |
| 2 | Drop in new position | Page reordered |
| 3 | Check navigation menu | Navigation order updated |

#### Test Case: Delete Page

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click page menu → Delete | Confirmation dialog |
| 2 | Confirm deletion | Page removed from list |
| 3 | Cannot delete HOME page | Delete disabled for HOME |

### 7.4 Visual Page Editor Testing

#### Test Case: Add Section to Page

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open page in editor | Section library sidebar visible |
| 2 | Browse section categories | Layout, Content, Marketing, Social Proof, Conversion |
| 3 | Drag HERO section to canvas | Section added to page |
| 4 | Drag CTA section below HERO | Second section added |

#### Test Case: Edit Section Content

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click on a section | Section editor panel opens |
| 2 | Edit headline text | Text updates in real-time preview |
| 3 | Change background image | Image picker opens, new image applied |
| 4 | Adjust button text/URL | CTA button updates |
| 5 | Click "Save" | Section content saved |

#### Test Case: Reorder Sections

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Drag section handle | Visual feedback |
| 2 | Drop in new position | Section reordered |

#### Test Case: Delete Section

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click section menu → Delete | Confirmation dialog |
| 2 | Confirm | Section removed |

#### Test Case: Responsive Preview

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click Desktop icon | Full-width preview (1440px) |
| 2 | Click Tablet icon | Tablet preview (768px) |
| 3 | Click Mobile icon | Mobile preview (375px) |

#### Test Case: Auto-Save

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Make changes to page | "Unsaved changes" indicator |
| 2 | Wait 30 seconds | Auto-save triggers, "Saved" indicator |
| 3 | Refresh page | Changes persisted |

### 7.5 Section Types Testing

**Test each of the 28 section types:**

| Category | Sections to Test |
|----------|-----------------|
| Layout | HERO, HEADER, FOOTER, DIVIDER, SPACER |
| Content | TEXT, TEXT_WITH_IMAGE, IMAGE, IMAGE_GALLERY, VIDEO |
| Marketing | VALUE_PROPS, FEATURES, BENEFITS, PRICING_TABLE |
| Social Proof | TESTIMONIALS, CLIENT_LOGOS, CASE_STUDY_CARD |
| Conversion | CTA_BANNER, CTA_SECTION, CONTACT_FORM, NEWSLETTER_SIGNUP |
| Blog | BLOG_LIST, BLOG_GRID, RELATED_POSTS, AUTHOR_BIO |
| SEO | FAQ_ACCORDION |

### 7.6 Theme Customization Testing

#### Test Case: Change Theme

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Theme" in editor toolbar | Theme panel opens |
| 2 | Browse available themes | 5 themes shown with previews |
| 3 | Click "Modern Business" | Theme applied to preview |
| 4 | Click "Apply Theme" | Theme saved to website |

#### Test Case: Customize Colors

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open Theme → Colors tab | Color pickers visible |
| 2 | Change Primary color | Preview updates instantly |
| 3 | Change Secondary color | Preview updates |
| 4 | Click "Save" | Colors saved |

#### Test Case: Customize Typography

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open Theme → Typography tab | Font dropdowns visible |
| 2 | Change Heading font | Font preview updates |
| 3 | Adjust font size scale | Text sizing updates |

#### Test Case: Custom CSS

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open Theme → Custom CSS tab | Code editor visible |
| 2 | Add custom CSS | Syntax highlighting works |
| 3 | Save and preview | CSS applied to site |

### 7.7 Media Library Testing

#### Test Case: Upload Media

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Media" in sidebar | Media library opens |
| 2 | Click "Upload" or drag files | Upload dialog/drop zone |
| 3 | Select image file (< 10MB) | Upload progress shown |
| 4 | Wait for processing | Thumbnails generated |
| 5 | Image appears in library | CDN URL available |

#### Test Case: Manage Media

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click on image | Details panel opens |
| 2 | Edit alt text | Alt text saved |
| 3 | Add tags | Tags saved |
| 4 | Copy CDN URL | URL copied to clipboard |
| 5 | Delete image | Confirmation, then removed |

#### Test Case: Use Media in Section

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Edit HERO section | Image picker button visible |
| 2 | Click "Choose Image" | Media library modal opens |
| 3 | Select image | Image applied to section |

### 7.8 Publishing Testing

#### Test Case: Preview Website

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Preview" button | Preview opens in new tab |
| 2 | Navigate preview pages | All pages accessible |
| 3 | Test responsive views | Preview device toggle works |

#### Test Case: Publish Website

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Publish" button | Publish confirmation modal |
| 2 | Select pages to publish | Checkboxes for each page |
| 3 | Click "Publish Now" | Publishing progress shown |
| 4 | Wait for completion | Success message with live URL |
| 5 | Visit live URL | Website accessible publicly |

#### Test Case: View Publish History

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open Publishing → History | List of previous publishes |
| 2 | View publish details | Pages, timestamp, author shown |
| 3 | Click "Rollback" on old version | Confirmation, then rollback |

### 7.9 Custom Domain Testing

#### Test Case: Add Custom Domain

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open Settings → Domains | Domain list shown |
| 2 | Click "Add Domain" | Domain input form |
| 3 | Enter domain (e.g., www.example.com) | Domain validated |
| 4 | Click "Add" | DNS instructions shown |
| 5 | View DNS records to configure | CNAME record displayed |

#### Test Case: Verify DNS

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Configure DNS at registrar | (External step) |
| 2 | Click "Verify DNS" | DNS check initiated |
| 3 | Wait for verification | Success or "Pending" status |
| 4 | SSL provisioning | SSL status shows "Active" |

### 7.10 Website Engine API Testing

```bash
# Get auth token first
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "your@email.com", "password": "yourpassword"}' | jq -r '.data.accessToken')

# === WEBSITE MANAGEMENT ===

# List websites
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/websites

# Create website
curl -X POST http://localhost:8080/api/v1/websites \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "My Company Site",
    "type": "COMPANY",
    "subdomain": "mycompany"
  }'

# Get website details
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/websites/{websiteId}

# Check subdomain availability
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/websites/check-subdomain?subdomain=mycompany"

# === AI GENERATION ===

# Start website generation
curl -X POST http://localhost:8080/api/v1/websites/generate \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "type": "COMPANY",
    "name": "Generated Site"
  }'

# Poll generation status
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/websites/generate/{taskId}

# === PAGE MANAGEMENT ===

# List pages
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/websites/{websiteId}/pages

# Create page
curl -X POST http://localhost:8080/api/v1/websites/{websiteId}/pages \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "New Landing Page",
    "slug": "new-landing",
    "pageType": "LANDING"
  }'

# Get page with content
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/websites/{websiteId}/pages/{pageId}

# Update page
curl -X PUT http://localhost:8080/api/v1/websites/{websiteId}/pages/{pageId} \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Updated Title",
    "seoTitle": "Updated SEO Title",
    "seoDescription": "Updated description"
  }'

# === SECTION MANAGEMENT ===

# List section types
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/section-types

# Get section types by category
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/section-types/category/MARKETING

# Add section to page
curl -X POST http://localhost:8080/api/v1/websites/{websiteId}/pages/{pageId}/sections \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "sectionType": "HERO",
    "content": {
      "headline": "Welcome to Our Site",
      "subheadline": "We help businesses grow"
    },
    "order": 0
  }'

# === THEMES ===

# List themes
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/themes

# Apply theme to website
curl -X PUT http://localhost:8080/api/v1/websites/{websiteId}/theme \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "themeId": "theme-uuid"
  }'

# Update theme settings
curl -X PUT http://localhost:8080/api/v1/websites/{websiteId}/theme/settings \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "brandColors": {
      "primary": "#0ea5e9",
      "secondary": "#64748b"
    }
  }'

# === MEDIA ===

# Upload media
curl -X POST http://localhost:8080/api/v1/media \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@/path/to/image.jpg"

# List media
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/media

# Get media details
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/media/{mediaId}

# === PUBLISHING ===

# Publish website
curl -X POST http://localhost:8080/api/v1/websites/{websiteId}/publish \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "publishType": "FULL"
  }'

# Get publish status
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/websites/{websiteId}/publish/{publishId}

# Get publish history
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/websites/{websiteId}/publish-history

# Rollback to version
curl -X POST http://localhost:8080/api/v1/websites/{websiteId}/rollback/{version} \
  -H "Authorization: Bearer $TOKEN"

# === DOMAINS ===

# List domains
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/websites/{websiteId}/domains

# Add custom domain
curl -X POST http://localhost:8080/api/v1/websites/{websiteId}/domains \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "domain": "www.example.com"
  }'

# Verify DNS
curl -X POST http://localhost:8080/api/v1/websites/{websiteId}/domains/{domainId}/verify-dns \
  -H "Authorization: Bearer $TOKEN"
```

---

## 8. Website Engine Test Checklist

### Website Management
- [ ] Website dashboard loads correctly
- [ ] Empty state shows "Generate Website" CTA
- [ ] Website cards display with status badges
- [ ] Can view website details

### AI Generation
- [ ] Can start Company website generation
- [ ] Can start Blog website generation
- [ ] Generation progress shows real-time updates
- [ ] Generation completes within expected time
- [ ] Generated pages have content
- [ ] Auto-redirect to editor on completion

### Page Management
- [ ] Page list shows all pages with hierarchy
- [ ] Can create new page with type selection
- [ ] Can reorder pages via drag-and-drop
- [ ] Can duplicate page
- [ ] Can delete page (except HOME)
- [ ] Navigation menu reflects page order

### Visual Editor
- [ ] Section library shows all 28 types
- [ ] Can drag sections to canvas
- [ ] Can edit section content
- [ ] Real-time preview updates
- [ ] Can reorder sections
- [ ] Can delete sections
- [ ] Responsive preview (Desktop/Tablet/Mobile)
- [ ] Auto-save works (every 30 seconds)
- [ ] Unsaved changes warning on navigate

### Theme Customization
- [ ] Can browse and apply themes
- [ ] Can customize brand colors
- [ ] Can customize typography
- [ ] Can add custom CSS
- [ ] Can reset to defaults
- [ ] Live preview updates

### Media Library
- [ ] Can upload images (< 10MB)
- [ ] Thumbnails generated
- [ ] Can edit alt text and tags
- [ ] Can copy CDN URL
- [ ] Can delete media
- [ ] Can use media in sections

### Publishing
- [ ] Preview shows all pages correctly
- [ ] Can publish full website
- [ ] Can publish selected pages
- [ ] Publish progress shows
- [ ] Live URL accessible after publish
- [ ] Publish history shows past versions
- [ ] Can rollback to previous version

### Custom Domains
- [ ] Can add custom domain
- [ ] DNS instructions displayed
- [ ] DNS verification works
- [ ] SSL provisioned automatically
- [ ] Can set primary domain
- [ ] Can remove domain

---

## 9. Content Engine Story Testing

**Prerequisites:** Complete onboarding first (business profile and website required for content creation).

### 9.1 Content Dashboard Testing

**Test Objective:** Verify the content dashboard displays correctly with article overview.

#### Steps:

1. **Navigate to Content Dashboard**
   - Open http://localhost:3000/dashboard/content
   - **Expected:** Dashboard loads with article list or empty state

2. **Check Empty State**
   - If no articles exist
   - **Expected:** "Create Article" or "Generate Content" CTA button displayed

3. **View Article Cards** (if articles exist)
   - **Expected:** Each card shows title, status, category, SEO score
   - **Expected:** Status badges (Draft, Review, Scheduled, Published, Archived)

4. **Filter Articles**
   - Use status filter dropdown
   - **Expected:** Articles filtered by selected status
   - Use category filter
   - **Expected:** Articles filtered by category
   - Use search box
   - **Expected:** Articles filtered by title/content match

### 9.2 Article Management Testing

#### Test Case: Create New Article

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "New Article" button | Article creation form opens |
| 2 | Enter title: "10 Tips for Business Growth" | Title field populated |
| 3 | Enter slug: "10-tips-business-growth" | Slug auto-generated or manual entry |
| 4 | Select content type: BLOG_POST | Content type selected |
| 5 | Select category: "Marketing" | Category assigned |
| 6 | Add tags: "business, growth, tips" | Tags added |
| 7 | Click "Create Draft" | Article created with DRAFT status |

#### Test Case: Edit Article Content

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click on existing article | Article editor opens |
| 2 | Edit title text | Title updates |
| 3 | Edit content in rich text editor | Content updates with formatting |
| 4 | Add excerpt/summary | Excerpt saved |
| 5 | Click "Save Draft" | Changes saved, version incremented |
| 6 | Check "Unsaved changes" indicator | Shows when changes pending |

#### Test Case: Add Featured Image

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Set Featured Image" | Media picker opens |
| 2 | Select or upload image | Image selected |
| 3 | Enter alt text: "Business growth chart" | Alt text saved |
| 4 | Save article | Featured image associated |

#### Test Case: Delete Article

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click article menu → Delete | Confirmation dialog |
| 2 | Confirm deletion | Article removed from list |
| 3 | Published articles | Require additional confirmation |

### 9.3 AI Content Generation Testing

**Test Objective:** Verify AI can generate article content.

#### Test Case: Generate Article from Brief

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Generate Content" | Content generation wizard opens |
| 2 | Select target keyword | Keyword selected from list |
| 3 | Configure parameters (tone, length, style) | Parameters set |
| 4 | Review content brief preview | Brief shows target structure |
| 5 | Click "Generate" | Generation begins |
| 6 | Watch progress indicator | Shows generation progress |
| 7 | Wait for completion (< 2 min) | Generated article displayed |
| 8 | Review generated content | Content matches brief requirements |
| 9 | Edit as needed | Can modify AI content |
| 10 | Save article | Article saved as draft |

#### Test Case: AI Content Enhancement

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open existing article | Article in editor |
| 2 | Click "AI Enhance" | Enhancement options shown |
| 3 | Select "Improve Readability" | AI processes content |
| 4 | Review suggestions | Suggestions displayed inline |
| 5 | Accept/reject changes | Changes applied selectively |

#### Test Case: Generate Content Brief

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "New Brief" | Brief creation form |
| 2 | Select target keyword | Keyword from research |
| 3 | Set content type and word count | Parameters configured |
| 4 | Generate brief outline | AI creates structure |
| 5 | View H2/H3 suggestions | Heading structure displayed |
| 6 | View competitor analysis | Top-ranking content analyzed |
| 7 | Save brief | Brief saved for article creation |

### 9.4 SEO Optimization Testing

#### Test Case: View SEO Score

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open article in editor | SEO panel visible |
| 2 | View overall SEO score | Score 0-100 displayed |
| 3 | View readability score | Score with grade displayed |
| 4 | View content score | Score based on completeness |
| 5 | View score breakdown | Individual factors listed |

#### Test Case: Edit SEO Meta Fields

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open SEO settings tab | Meta fields visible |
| 2 | Edit meta title | Character count shown (max 60) |
| 3 | Edit meta description | Character count shown (max 160) |
| 4 | Set focus keyphrase | Keyphrase field populated |
| 5 | Save changes | SEO score recalculates |

#### Test Case: SEO Recommendations

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | View SEO analysis panel | Recommendations listed |
| 2 | Check keyword density | Current vs optimal shown |
| 3 | Check heading structure | H1/H2/H3 analysis shown |
| 4 | Check internal links | Link suggestions shown |
| 5 | Check image alt texts | Missing alt texts flagged |
| 6 | Apply suggestion | Score improves |

### 9.5 Content Scheduling Testing

#### Test Case: Schedule Article

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open draft article | Article editor |
| 2 | Click "Schedule" button | Date/time picker opens |
| 3 | Select future date | Date selected |
| 4 | Select time | Time selected |
| 5 | Confirm schedule | Status changes to SCHEDULED |
| 6 | View scheduled time | Displayed on article card |

#### Test Case: Edit Scheduled Article

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open scheduled article | Editor with schedule info |
| 2 | Edit content | Content editable |
| 3 | Change schedule time | New time saved |
| 4 | Cancel scheduling | Returns to DRAFT status |

#### Test Case: Scheduled Auto-Publish

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Schedule article for near future | Article scheduled |
| 2 | Wait for scheduled time | Backend job triggers |
| 3 | Refresh article list | Status is PUBLISHED |
| 4 | Check published timestamp | Matches scheduled time |

### 9.6 Content Publishing Testing

#### Test Case: Publish Article

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open draft article with content | Article ready for publish |
| 2 | Click "Publish" button | Publish confirmation modal |
| 3 | Review SEO score | Score displayed (warning if low) |
| 4 | Confirm publish | Article published |
| 5 | Status updates to PUBLISHED | Badge changes |
| 6 | Published timestamp set | Time recorded |
| 7 | Published version tracked | Version number stored |

#### Test Case: Unpublish Article

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open published article | Article details |
| 2 | Click "Unpublish" | Confirmation dialog |
| 3 | Confirm | Status changes to ARCHIVED |
| 4 | Article removed from public site | No longer accessible |

#### Test Case: Submit for Review

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open draft article | Article editor |
| 2 | Click "Submit for Review" | Status changes to REVIEW |
| 3 | Notification sent (if configured) | Reviewer notified |
| 4 | Article appears in review queue | Filterable by REVIEW status |

### 9.7 Article Versioning Testing

#### Test Case: View Version History

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open article | Article editor |
| 2 | Click "Version History" | Version list displayed |
| 3 | View version entries | Version #, date, author shown |
| 4 | View change summary | Summary of changes displayed |

#### Test Case: Compare Versions

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Select two versions | Comparison mode |
| 2 | View diff | Changes highlighted (add/remove) |
| 3 | View side-by-side | Both versions visible |

#### Test Case: Restore Previous Version

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Select older version | Version selected |
| 2 | Click "Restore" | Confirmation dialog |
| 3 | Confirm restore | Content restored |
| 4 | New version created | Version incremented |
| 5 | Previous content preserved | In version history |

### 9.8 Keyword Management Testing

#### Test Case: Create Keyword

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to Keywords section | Keyword list displayed |
| 2 | Click "Add Keyword" | Keyword form opens |
| 3 | Enter keyword: "seo best practices" | Keyword entered |
| 4 | Enter search volume (optional) | Volume saved |
| 5 | Enter difficulty (optional) | Difficulty saved |
| 6 | Save keyword | Keyword added to list |

#### Test Case: Keyword Clusters

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to Keyword Clusters | Cluster list displayed |
| 2 | Create new cluster: "SEO Guide" | Cluster created |
| 3 | Add keywords to cluster | Keywords associated |
| 4 | View cluster hierarchy | Primary/secondary shown |
| 5 | Assign cluster to article | Article linked to cluster |

#### Test Case: Target Keyword Selection

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open article editor | SEO section visible |
| 2 | Click "Set Target Keyword" | Keyword picker opens |
| 3 | Search/select keyword | Keyword selected |
| 4 | Add secondary keywords | Multiple keywords added |
| 5 | Save article | Keywords associated |
| 6 | SEO analysis updates | Based on selected keywords |

### 9.9 Content Refresh Testing

#### Test Case: View Refresh Tasks

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to Content Refresh section | Task list displayed |
| 2 | View pending tasks | Status = PENDING shown |
| 3 | Filter by priority | High/Medium/Low filter works |
| 4 | Filter by trigger type | RANKING_DROP, TRAFFIC_DECLINE, etc. |

#### Test Case: Review Refresh Recommendations

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open refresh task | Task details displayed |
| 2 | View trigger details | Why refresh needed shown |
| 3 | View impact score | Urgency indicator |
| 4 | View recommendations | Actionable suggestions listed |
| 5 | View before metrics | Current performance data |

#### Test Case: Execute Content Refresh

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Start Refresh" on task | Task status → IN_PROGRESS |
| 2 | Open linked article | Article editor opens |
| 3 | Apply recommended changes | Content updated |
| 4 | Save article | Changes saved |
| 5 | Return to refresh task | Task still in progress |
| 6 | Click "Complete" | Enter after metrics |
| 7 | Task status → COMPLETED | Completion timestamp set |

#### Test Case: Skip Refresh Task

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open refresh task | Task details |
| 2 | Click "Skip" | Reason prompt appears |
| 3 | Enter skip reason | Reason saved |
| 4 | Confirm | Task status → SKIPPED |

### 9.10 Content Engine API Testing

```bash
# Get auth token first
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "your@email.com", "password": "yourpassword"}' | jq -r '.data.accessToken')

# === ARTICLE MANAGEMENT ===

# List articles
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/articles

# List articles with filters
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/articles?status=PUBLISHED&category=Marketing&page=0&size=20"

# Create article
curl -X POST http://localhost:8080/api/v1/articles \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "10 Tips for Business Growth",
    "slug": "10-tips-business-growth",
    "contentType": "BLOG_POST",
    "category": "Marketing",
    "tags": ["business", "growth", "tips"]
  }'

# Get article details
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/articles/{articleId}

# Update article
curl -X PUT http://localhost:8080/api/v1/articles/{articleId} \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Updated Title",
    "content": "<p>Updated content...</p>",
    "metaTitle": "Updated SEO Title",
    "metaDescription": "Updated meta description"
  }'

# Delete article
curl -X DELETE http://localhost:8080/api/v1/articles/{articleId} \
  -H "Authorization: Bearer $TOKEN"

# === ARTICLE WORKFLOW ===

# Save draft
curl -X POST http://localhost:8080/api/v1/articles/{articleId}/save-draft \
  -H "Authorization: Bearer $TOKEN"

# Submit for review
curl -X POST http://localhost:8080/api/v1/articles/{articleId}/submit-review \
  -H "Authorization: Bearer $TOKEN"

# Publish article
curl -X POST http://localhost:8080/api/v1/articles/{articleId}/publish \
  -H "Authorization: Bearer $TOKEN"

# Unpublish article
curl -X POST http://localhost:8080/api/v1/articles/{articleId}/unpublish \
  -H "Authorization: Bearer $TOKEN"

# Schedule article
curl -X POST http://localhost:8080/api/v1/articles/{articleId}/schedule \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "scheduledAt": "2025-01-15T10:00:00Z"
  }'

# === VERSION HISTORY ===

# Get version history
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/articles/{articleId}/versions

# Get specific version
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/articles/{articleId}/versions/{versionId}

# Restore version
curl -X POST http://localhost:8080/api/v1/articles/{articleId}/versions/{versionId}/restore \
  -H "Authorization: Bearer $TOKEN"

# === KEYWORDS ===

# List keywords
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/keywords

# Create keyword
curl -X POST http://localhost:8080/api/v1/keywords \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "keyword": "seo best practices",
    "searchVolume": 5000,
    "difficulty": 45
  }'

# === KEYWORD CLUSTERS ===

# List clusters
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/keyword-clusters

# Create cluster
curl -X POST http://localhost:8080/api/v1/keyword-clusters \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "SEO Guide",
    "primaryKeywordId": "keyword-uuid"
  }'

# Add keyword to cluster
curl -X POST http://localhost:8080/api/v1/keyword-clusters/{clusterId}/keywords \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "keywordId": "keyword-uuid"
  }'

# === CONTENT BRIEFS ===

# List briefs
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/content-briefs

# Create brief
curl -X POST http://localhost:8080/api/v1/content-briefs \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "targetKeywordId": "keyword-uuid",
    "contentType": "BLOG_POST",
    "targetWordCount": 2000
  }'

# Generate brief with AI
curl -X POST http://localhost:8080/api/v1/content-briefs/{briefId}/generate \
  -H "Authorization: Bearer $TOKEN"

# === AI CONTENT GENERATION ===

# Generate article from brief
curl -X POST http://localhost:8080/api/v1/articles/generate \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "briefId": "brief-uuid",
    "websiteId": "website-uuid"
  }'

# Check generation status
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/articles/generate/{taskId}

# === CONTENT REFRESH ===

# List refresh tasks
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/content-refresh

# List by status
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/content-refresh?status=PENDING&priority=HIGH"

# Get task details
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/content-refresh/{taskId}

# Start refresh task
curl -X POST http://localhost:8080/api/v1/content-refresh/{taskId}/start \
  -H "Authorization: Bearer $TOKEN"

# Complete refresh task
curl -X POST http://localhost:8080/api/v1/content-refresh/{taskId}/complete \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "afterMetrics": {
      "seoScore": 85,
      "ranking": 5
    }
  }'

# Skip refresh task
curl -X POST http://localhost:8080/api/v1/content-refresh/{taskId}/skip \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "reason": "Content is still relevant"
  }'

# === SEO ANALYSIS ===

# Analyze article SEO
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/articles/{articleId}/seo-analysis

# Recalculate SEO score
curl -X POST http://localhost:8080/api/v1/articles/{articleId}/recalculate-seo \
  -H "Authorization: Bearer $TOKEN"
```

---

## 10. Content Engine Test Checklist

### Content Dashboard
- [ ] Content dashboard loads correctly
- [ ] Empty state shows appropriate CTA
- [ ] Article cards display title, status, category
- [ ] Status badges render correctly (Draft, Review, Scheduled, Published, Archived)
- [ ] Filter by status works
- [ ] Filter by category works
- [ ] Search by title/content works
- [ ] Pagination works for large lists

### Article Management
- [ ] Can create new article with required fields
- [ ] Slug auto-generates from title
- [ ] Can edit article title and content
- [ ] Rich text editor functions (bold, italic, headings, lists, links)
- [ ] Can set featured image from media library
- [ ] Can enter featured image alt text
- [ ] Can assign category
- [ ] Can add/remove tags
- [ ] Can save as draft
- [ ] Can delete article with confirmation
- [ ] Word count calculates automatically
- [ ] Reading time estimates correctly

### AI Content Generation
- [ ] Can access content generation wizard
- [ ] Can select target keyword for generation
- [ ] Can configure generation parameters (tone, length)
- [ ] Generation progress displays
- [ ] Generated content appears in editor
- [ ] Can edit generated content
- [ ] AI-generated flag set correctly
- [ ] Can generate content brief from keyword
- [ ] Brief shows heading structure suggestions
- [ ] Brief shows competitor analysis

### SEO Optimization
- [ ] SEO score displays (0-100)
- [ ] Readability score displays
- [ ] Content score displays
- [ ] Can edit meta title (with character count)
- [ ] Can edit meta description (with character count)
- [ ] Can set focus keyphrase
- [ ] SEO recommendations display
- [ ] Keyword density analysis works
- [ ] Heading structure analysis works
- [ ] Internal link suggestions work
- [ ] Image alt text audit works
- [ ] Score recalculates on save

### Content Scheduling
- [ ] Can schedule article for future date/time
- [ ] Scheduled status displays correctly
- [ ] Scheduled time visible on article card
- [ ] Can edit scheduled article
- [ ] Can change schedule time
- [ ] Can cancel scheduling (return to draft)
- [ ] Auto-publish triggers at scheduled time
- [ ] Published timestamp matches scheduled time

### Content Publishing
- [ ] Can publish draft article
- [ ] Publish confirmation shows SEO score
- [ ] Status changes to PUBLISHED on publish
- [ ] Published timestamp recorded
- [ ] Published version tracked
- [ ] Can unpublish (archive) article
- [ ] Archived article not publicly accessible
- [ ] Can submit for review
- [ ] Review status displays correctly

### Article Versioning
- [ ] Version increments on save
- [ ] Version history accessible
- [ ] Version list shows version #, date, author
- [ ] Change summary displayed per version
- [ ] Can compare two versions
- [ ] Diff view highlights changes
- [ ] Can restore previous version
- [ ] Restore creates new version (non-destructive)

### Keyword Management
- [ ] Can create new keyword
- [ ] Can set search volume
- [ ] Can set difficulty score
- [ ] Keyword list displays correctly
- [ ] Can edit keyword
- [ ] Can delete keyword

### Keyword Clusters
- [ ] Can create keyword cluster
- [ ] Can set primary keyword for cluster
- [ ] Can add keywords to cluster
- [ ] Can remove keywords from cluster
- [ ] Cluster hierarchy displays
- [ ] Can assign cluster to article
- [ ] Can delete cluster

### Content Refresh
- [ ] Refresh task list displays
- [ ] Tasks show trigger type (RANKING_DROP, TRAFFIC_DECLINE, etc.)
- [ ] Tasks show priority (HIGH, MEDIUM, LOW)
- [ ] Tasks show impact score
- [ ] Can filter by status
- [ ] Can filter by priority
- [ ] Can view task details
- [ ] Recommendations display clearly
- [ ] Before metrics shown
- [ ] Can start refresh (IN_PROGRESS status)
- [ ] Can complete refresh with after metrics
- [ ] Can skip refresh with reason
- [ ] Completion timestamp recorded

### Author Management
- [ ] Can assign author to article
- [ ] Author name displays
- [ ] Author bio displays
- [ ] Author page links work (if blog site)

### Content Integration
- [ ] Articles link to correct website
- [ ] Articles link to correct page (if applicable)
- [ ] Published articles accessible on public site
- [ ] Article URL generates correctly
- [ ] Featured images display on public site
- [ ] Meta tags render in page head

---

## 11. SEO Engine Story Testing

**Prerequisites:** Complete onboarding first (business profile and website required for SEO monitoring).

### 11.1 SEO Health Dashboard Testing

**Test Objective:** Verify the SEO health dashboard displays correctly with health scores and issue summary.

#### Steps:

1. **Navigate to SEO Dashboard**
   - Open http://localhost:3000/websites/{websiteId}/seo
   - **Expected:** Dashboard loads with health score and category breakdown

2. **Check Health Score Display**
   - View overall SEO health score (0-100)
   - **Expected:** Score displayed with gauge visualization and color coding

3. **View Category Scores**
   - Check individual category scores:
     - Technical SEO
     - Content Quality
     - Performance
     - Mobile Friendliness
     - Security
   - **Expected:** Each category shows score and trend indicator

4. **View Top Issues**
   - Check top issues list
   - **Expected:** Issues displayed with severity badges (Critical, High, Medium, Low)

5. **Check Audit Status**
   - View last audit timestamp
   - **Expected:** Shows when last audit was completed

### 11.2 SEO Audit Testing

**Test Objective:** Verify SEO audit can be started and tracks progress.

#### Test Case: Start New Audit

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Start Audit" button | Audit begins, progress indicator shows |
| 2 | Watch progress states | PENDING → ANALYZING → CRAWLING → COMPLETED |
| 3 | Wait for completion (< 5 min) | Status changes to COMPLETED |
| 4 | View audit results | Issues created, health score updated |

#### Test Case: View Audit History

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Audit History" | List of past audits displayed |
| 2 | View audit details | Timestamp, pages crawled, issues found |
| 3 | Compare audits | Score changes between audits visible |

### 11.3 SEO Issues Management Testing

**Test Objective:** Verify issues can be viewed, filtered, and managed.

#### Test Case: View Issues List

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to Issues tab | Issues table loads with pagination |
| 2 | View issue details | Severity, category, URL, description visible |
| 3 | Sort by severity | Issues sorted correctly |
| 4 | Sort by status | Issues sorted correctly |

#### Test Case: Filter Issues

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Filter by CRITICAL severity | Only critical issues shown |
| 2 | Filter by OPEN status | Only open issues shown |
| 3 | Filter by category (TECHNICAL) | Only technical issues shown |
| 4 | Clear filters | All issues shown |

#### Test Case: Update Issue Status

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click on issue row | Issue detail panel opens |
| 2 | Change status to IN_PROGRESS | Status updated |
| 3 | Add note/comment | Note saved |
| 4 | Mark as FIXED | Status changes to FIXED |

#### Test Case: Bulk Update Issues

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Select multiple issues (checkboxes) | Issues selected |
| 2 | Click "Bulk Actions" | Action menu appears |
| 3 | Select "Mark as Fixed" | Confirmation dialog |
| 4 | Confirm | All selected issues updated |

#### Test Case: Auto-Fix Issues

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | View auto-fixable issues | Auto-fix badge visible |
| 2 | Click "Auto-Fix" button | Confirmation dialog |
| 3 | Confirm auto-fix | Issue fixed automatically |
| 4 | Verify fix applied | Status changes, issue resolved |

### 11.4 Core Web Vitals Testing

**Test Objective:** Verify Core Web Vitals measurement and display.

#### Test Case: View Vitals Dashboard

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to Vitals tab | Vitals overview cards load |
| 2 | View LCP (Largest Contentful Paint) | Value in ms with rating badge |
| 3 | View FID (First Input Delay) | Value in ms with rating badge |
| 4 | View CLS (Cumulative Layout Shift) | Score with rating badge |
| 5 | View INP (Interaction to Next Paint) | Value in ms with rating badge |
| 6 | View TTFB (Time to First Byte) | Value in ms with rating badge |

#### Test Case: Vitals Ratings

| Metric | Good | Needs Improvement | Poor |
|--------|------|-------------------|------|
| LCP | ≤ 2.5s | ≤ 4.0s | > 4.0s |
| FID | ≤ 100ms | ≤ 300ms | > 300ms |
| CLS | ≤ 0.1 | ≤ 0.25 | > 0.25 |
| INP | ≤ 200ms | ≤ 500ms | > 500ms |
| TTFB | ≤ 800ms | ≤ 1800ms | > 1800ms |

#### Test Case: Measure Vitals

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Measure Now" | Measurement starts |
| 2 | Wait for completion | Results displayed |
| 3 | View updated scores | New values shown |
| 4 | Check history chart | New data point added |

#### Test Case: View Vitals History

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | View history chart | Line chart with trend data |
| 2 | Select date range | Chart filters to range |
| 3 | Toggle Desktop/Mobile | Switches device type data |
| 4 | Hover on data point | Shows specific values |

### 11.5 Index Status Testing

**Test Objective:** Verify page indexation tracking and GSC sync.

#### Test Case: View Index Status

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to Indexing tab | Index status table loads |
| 2 | View status summary | Counts by state (Indexed, Not Indexed, etc.) |
| 3 | View URL list | Each URL shows index state |
| 4 | Filter by INDEXED | Only indexed pages shown |
| 5 | Filter by NOT_INDEXED | Only non-indexed pages shown |

#### Test Case: Request Indexing

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Select non-indexed pages | Pages selected |
| 2 | Click "Request Indexing" | Confirmation dialog |
| 3 | Confirm request | Request sent to GSC API |
| 4 | View pending status | Shows indexing request pending |

#### Test Case: Sync with GSC

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Sync with GSC" | Sync starts |
| 2 | Wait for completion | Statuses updated |
| 3 | View updated statuses | New index states from GSC |

### 11.6 GSC Integration Testing

**Test Objective:** Verify Google Search Console OAuth and data sync.

#### Test Case: Connect GSC

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to Integrations tab | GSC card shows "Not Connected" |
| 2 | Click "Connect Google Search Console" | Redirects to Google OAuth |
| 3 | Sign in to Google account | Google consent screen |
| 4 | Grant permissions | Redirects back to app |
| 5 | Select GSC property | Property list displayed |
| 6 | Confirm property | Connection established |

#### Test Case: View GSC Data

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | View GSC connection card | Shows "Connected" with property |
| 2 | Click "Sync Performance Data" | Sync starts |
| 3 | View performance metrics | Clicks, impressions, CTR, position |
| 4 | View top queries | Search queries list |
| 5 | View top pages | Top performing pages |

#### Test Case: Disconnect GSC

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Disconnect" | Confirmation dialog |
| 2 | Confirm disconnect | Connection removed |
| 3 | Tokens deleted | OAuth tokens cleared |

### 11.7 GA4 Integration Testing

**Test Objective:** Verify Google Analytics 4 OAuth and traffic data.

#### Test Case: Connect GA4

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to Integrations tab | GA4 card shows "Not Connected" |
| 2 | Click "Connect Google Analytics" | Redirects to Google OAuth |
| 3 | Sign in and grant permissions | Redirects back |
| 4 | Select GA4 property | Property list displayed |
| 5 | Confirm property | Connection established |

#### Test Case: View GA4 Traffic Data

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | View GA4 connection card | Shows "Connected" |
| 2 | Click "Sync Traffic Data" | Sync starts |
| 3 | View traffic metrics | Sessions, users, pageviews, bounce rate |
| 4 | View traffic sources | Source/medium breakdown |
| 5 | View top pages | Top pages by traffic |

### 11.8 SEO Engine API Testing

```bash
# Get auth token first
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "your@email.com", "password": "yourpassword"}' | jq -r '.data.accessToken')

# === SEO HEALTH ===

# Get SEO health for website
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/seo/health/{websiteId}

# Get health history
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/{orgId}/seo/health/{websiteId}/history?from=2025-01-01&to=2025-01-31"

# === SEO AUDITS ===

# Start new audit
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/seo/audits \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"websiteId": "website-uuid"}'

# Get audit status
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/seo/audits/{auditId}

# Get audit crawl results
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/seo/audits/{auditId}/crawl-results

# === SEO ISSUES ===

# List issues for website
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/{orgId}/seo/issues/website/{websiteId}?severity=CRITICAL&status=OPEN"

# Get issue details
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/seo/issues/{issueId}

# Update issue status
curl -X PATCH http://localhost:8080/api/v1/organizations/{orgId}/seo/issues/{issueId}/status \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"status": "FIXED"}'

# Bulk update issues
curl -X PUT http://localhost:8080/api/v1/organizations/{orgId}/seo/issues/bulk-update \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "issueIds": ["uuid1", "uuid2"],
    "status": "FIXED"
  }'

# Auto-fix issues
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/seo/issues/website/{websiteId}/auto-fix \
  -H "Authorization: Bearer $TOKEN"

# === CORE WEB VITALS ===

# Measure vitals for URL
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/seo/core-web-vitals/measure \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"url": "https://example.com", "device": "DESKTOP"}'

# Get latest vitals for website
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/seo/core-web-vitals/website/{websiteId}/latest

# Get vitals history
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/{orgId}/seo/core-web-vitals/website/{websiteId}/history?from=2025-01-01&to=2025-01-31"

# Get average vitals
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/seo/core-web-vitals/website/{websiteId}/average

# === INDEX STATUS ===

# Get index statuses for website
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/{orgId}/seo/index-status/website/{websiteId}?state=NOT_INDEXED"

# Get index summary
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/seo/index-status/website/{websiteId}/summary

# Request indexing
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/seo/index-status/website/{websiteId}/request-indexing \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"urls": ["https://example.com/page1", "https://example.com/page2"]}'

# Sync with GSC
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/seo/index-status/website/{websiteId}/sync \
  -H "Authorization: Bearer $TOKEN"

# === GSC INTEGRATION ===

# Generate OAuth URL
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/integrations/gsc/oauth/url \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"websiteId": "website-uuid", "redirectUri": "http://localhost:3000/callback"}'

# Handle OAuth callback
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/integrations/gsc/oauth/callback \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"code": "auth-code", "state": "state-token"}'

# Get GSC connection
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/integrations/gsc/website/{websiteId}

# Select GSC property
curl -X PUT http://localhost:8080/api/v1/organizations/{orgId}/integrations/gsc/website/{websiteId}/property \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"siteUrl": "https://example.com"}'

# Sync GSC performance data
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/integrations/gsc/website/{websiteId}/sync \
  -H "Authorization: Bearer $TOKEN"

# Get GSC performance data
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/{orgId}/integrations/gsc/website/{websiteId}/performance?from=2025-01-01&to=2025-01-31"

# Disconnect GSC
curl -X DELETE http://localhost:8080/api/v1/organizations/{orgId}/integrations/gsc/website/{websiteId} \
  -H "Authorization: Bearer $TOKEN"

# === GA4 INTEGRATION ===

# Generate OAuth URL
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/integrations/ga4/oauth/url \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"websiteId": "website-uuid", "redirectUri": "http://localhost:3000/callback"}'

# Handle OAuth callback
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/integrations/ga4/oauth/callback \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"code": "auth-code", "state": "state-token"}'

# Get GA4 connection
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/integrations/ga4/website/{websiteId}

# Sync GA4 traffic data
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/integrations/ga4/website/{websiteId}/sync \
  -H "Authorization: Bearer $TOKEN"

# Get GA4 traffic data
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/{orgId}/integrations/ga4/website/{websiteId}/traffic?from=2025-01-01&to=2025-01-31"

# Disconnect GA4
curl -X DELETE http://localhost:8080/api/v1/organizations/{orgId}/integrations/ga4/website/{websiteId} \
  -H "Authorization: Bearer $TOKEN"
```

---

## 12. SEO Engine Test Checklist

### SEO Health Dashboard
- [ ] Health dashboard loads correctly
- [ ] Overall health score displays (0-100)
- [ ] Health score gauge/visualization works
- [ ] Category scores display (Technical, Content, Performance, Mobile, Security)
- [ ] Score trend indicators show (+/-)
- [ ] Top issues list displays
- [ ] Issue severity badges render correctly
- [ ] Last audit timestamp shows
- [ ] Refresh updates data

### SEO Audits
- [ ] Can start new audit
- [ ] Audit progress indicator shows
- [ ] Audit states transition correctly (PENDING → ANALYZING → CRAWLING → COMPLETED)
- [ ] Audit completes within expected time (< 5 min)
- [ ] Audit results update health score
- [ ] Issues created from audit findings
- [ ] Audit history accessible
- [ ] Can view past audit details

### SEO Issues Management
- [ ] Issues table loads with pagination
- [ ] Issue details display (severity, category, URL, description)
- [ ] Sort by severity works
- [ ] Sort by status works
- [ ] Filter by severity (CRITICAL, HIGH, MEDIUM, LOW) works
- [ ] Filter by status (OPEN, IN_PROGRESS, FIXED, IGNORED) works
- [ ] Filter by category (TECHNICAL, CONTENT, PERFORMANCE, etc.) works
- [ ] Issue detail panel opens on click
- [ ] Can update issue status
- [ ] Can add notes to issues
- [ ] Bulk selection works
- [ ] Bulk update works
- [ ] Auto-fix badge shows on fixable issues
- [ ] Auto-fix functionality works

### Core Web Vitals
- [ ] Vitals overview cards load
- [ ] LCP metric displays with rating
- [ ] FID metric displays with rating
- [ ] CLS metric displays with rating
- [ ] INP metric displays with rating
- [ ] TTFB metric displays with rating
- [ ] Rating badges show correct colors (green/yellow/red)
- [ ] "Measure Now" button works
- [ ] New measurements update display
- [ ] Desktop/Mobile toggle works
- [ ] History chart renders
- [ ] Date range filter works
- [ ] Hover shows specific values

### Index Status
- [ ] Index status table loads
- [ ] Status summary counts display
- [ ] URL list shows index state
- [ ] Filter by INDEXED works
- [ ] Filter by NOT_INDEXED works
- [ ] Filter by other states works
- [ ] Can select pages for indexing
- [ ] "Request Indexing" works
- [ ] "Sync with GSC" works
- [ ] Status updates after sync
- [ ] Pagination works

### GSC Integration
- [ ] GSC card shows connection status
- [ ] "Connect" button works when not connected
- [ ] OAuth redirect to Google works
- [ ] OAuth callback handles correctly
- [ ] Property selection list displays
- [ ] Property selection saves
- [ ] Connection status shows "Connected"
- [ ] "Sync Performance Data" works
- [ ] Performance metrics display (clicks, impressions, CTR, position)
- [ ] Top queries list displays
- [ ] Top pages list displays
- [ ] "Disconnect" works
- [ ] Tokens cleared on disconnect

### GA4 Integration
- [ ] GA4 card shows connection status
- [ ] "Connect" button works when not connected
- [ ] OAuth redirect to Google works
- [ ] OAuth callback handles correctly
- [ ] Property selection list displays
- [ ] Property selection saves
- [ ] Connection status shows "Connected"
- [ ] "Sync Traffic Data" works
- [ ] Traffic metrics display (sessions, users, pageviews, bounce rate)
- [ ] Traffic sources breakdown displays
- [ ] Top pages by traffic displays
- [ ] "Disconnect" works
- [ ] Tokens cleared on disconnect

### Error Handling
- [ ] Shows error message when audit fails
- [ ] Shows error when GSC OAuth fails
- [ ] Shows error when GA4 OAuth fails
- [ ] Shows error when API calls fail
- [ ] Retry options available for failed operations
- [ ] Loading states display during operations

### Data Persistence
- [ ] Health scores persist correctly
- [ ] Issue status changes persist
- [ ] Audit history persists
- [ ] Vitals measurements persist
- [ ] Index statuses persist
- [ ] Integration connections persist

---

## 13. Lead Management Story Testing

**Prerequisites:** Complete onboarding first (business profile required for lead management).

### 13.1 Lead Dashboard Testing

**Test Objective:** Verify the lead dashboard displays correctly with statistics and lead overview.

#### Steps:

1. **Navigate to Lead Dashboard**
   - Open http://localhost:3000/leads
   - **Expected:** Dashboard loads with stats cards and lead overview

2. **Check Stats Cards**
   - View statistics:
     - Total Leads
     - Hot Leads (score >= 80)
     - Warm Leads (score >= 50)
     - Cold Leads (score < 50)
     - New Leads (this week)
     - Conversion Rate
   - **Expected:** All stats display with accurate counts

3. **View Recent Leads**
   - Check recent leads list
   - **Expected:** Shows most recent leads with status, score, and temperature badges

4. **Filter Leads**
   - Apply status filter (NEW, CONTACTED, ENGAGED, QUALIFIED, CONVERTED)
   - Apply source filter (ORGANIC, PAID_SEARCH, SOCIAL_MEDIA, REFERRAL, FORM)
   - Apply temperature filter (HOT, WARM, COLD)
   - Use search box
   - **Expected:** Leads filtered correctly

### 13.2 Lead Management Testing

#### Test Case: Create New Lead

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Add Lead" button | Create lead dialog opens |
| 2 | Enter email: test@example.com | Email validated |
| 3 | Enter first name, last name | Fields populated |
| 4 | Enter company name | Company saved |
| 5 | Select source: FORM | Source assigned |
| 6 | Click "Create" | Lead created, appears in list |

#### Test Case: View Lead Details

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click on lead row | Lead detail page opens |
| 2 | View lead profile | Name, email, company, score displayed |
| 3 | View activity timeline | Activities listed (emails, page views, etc.) |
| 4 | View notes section | Notes displayed with timestamps |
| 5 | View score breakdown | Score components shown |

#### Test Case: Update Lead

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open lead detail page | Lead info displayed |
| 2 | Click "Edit" | Edit mode enabled |
| 3 | Update company name | Field editable |
| 4 | Update job title | Field editable |
| 5 | Click "Save" | Changes persisted |

#### Test Case: Add Tags to Lead

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open lead detail page | Lead profile visible |
| 2 | Click "Add Tag" | Tag input appears |
| 3 | Enter tag: "enterprise" | Tag added |
| 4 | Add another tag: "decision-maker" | Multiple tags supported |
| 5 | Remove a tag | Tag removed |

#### Test Case: Update Lead Status

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open lead detail page | Current status visible |
| 2 | Click status dropdown | Status options shown |
| 3 | Select "CONTACTED" | Status updated |
| 4 | Activity logged | Status change recorded |

#### Test Case: Assign Lead

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open lead detail page | Assignment section visible |
| 2 | Click "Assign" | User selector opens |
| 3 | Select team member | Lead assigned |
| 4 | Assignment logged | Activity recorded |

#### Test Case: Add Note to Lead

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open lead detail page | Notes section visible |
| 2 | Click "Add Note" | Note input appears |
| 3 | Enter note text | Text entered |
| 4 | Click "Save" | Note saved with timestamp |

#### Test Case: Delete Lead

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Select lead(s) in table | Checkbox selected |
| 2 | Click "Delete" | Confirmation dialog |
| 3 | Confirm deletion | Lead(s) removed |

### 13.3 Lead Scoring Testing

#### Test Case: View Scoring Rules

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to /leads/scoring | Scoring rules page loads |
| 2 | View existing rules | Rules listed with categories |
| 3 | Check rule details | Name, points, condition, status visible |

#### Test Case: Create Scoring Rule

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Add Rule" | Rule creation form opens |
| 2 | Enter rule name: "Email Opened" | Name entered |
| 3 | Select category: ENGAGEMENT | Category selected |
| 4 | Select condition: EMAIL_OPENED | Condition selected |
| 5 | Enter points: 10 | Points set |
| 6 | Click "Create" | Rule created |

#### Test Case: Edit Scoring Rule

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click on existing rule | Rule editor opens |
| 2 | Change points value | Points updated |
| 3 | Save changes | Rule updated |

#### Test Case: Toggle Rule Active/Inactive

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Find rule in list | Rule status visible |
| 2 | Click toggle switch | Status changes |
| 3 | Verify scoring impact | Scores recalculate if needed |

#### Test Case: Recalculate All Scores

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Recalculate All" | Confirmation dialog |
| 2 | Confirm | Recalculation starts |
| 3 | Wait for completion | All lead scores updated |
| 4 | Verify temperature changes | HOT/WARM/COLD updated |

### 13.4 Capture Forms Testing

#### Test Case: View Forms List

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to /leads/forms | Forms list page loads |
| 2 | View existing forms | Forms listed with status, submissions count |
| 3 | Filter by active/inactive | Filtering works |

#### Test Case: Create Capture Form

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "New Form" | Form builder opens |
| 2 | Enter form name | Name saved |
| 3 | Select form type: INLINE | Type selected |
| 4 | Drag "Email" field to canvas | Field added |
| 5 | Drag "Name" field | Field added |
| 6 | Drag "Phone" field | Field added |
| 7 | Configure field properties | Properties saved |
| 8 | Set required fields | Validation configured |
| 9 | Preview form | Preview renders correctly |
| 10 | Save form | Form created |

#### Test Case: Configure Form Settings

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open form settings | Settings panel opens |
| 2 | Set success message | Message saved |
| 3 | Set redirect URL | URL saved |
| 4 | Enable double opt-in | Option enabled |
| 5 | Set auto-enrollment sequence | Sequence selected |
| 6 | Configure tag assignments | Tags configured |

#### Test Case: Get Embed Code

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open form | Form editor visible |
| 2 | Click "Get Embed Code" | Embed modal opens |
| 3 | Select embed type: HTML | HTML code displayed |
| 4 | Select embed type: JavaScript | JS code displayed |
| 5 | Select embed type: iFrame | iFrame code displayed |
| 6 | Copy code | Code copied to clipboard |

#### Test Case: Test Form Submission (Public)

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Embed form on test page | Form renders |
| 2 | Fill in email field | Email entered |
| 3 | Fill in name field | Name entered |
| 4 | Click submit | Form submits |
| 5 | Success message shows | Confirmation displayed |
| 6 | Lead created in system | New lead appears |
| 7 | Auto-enrollment triggers | If configured, lead enrolled |

### 13.5 Nurture Sequences Testing

#### Test Case: View Sequences List

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to /leads/sequences | Sequences page loads |
| 2 | View existing sequences | Sequences listed |
| 3 | See enrollment counts | Active enrollments displayed |
| 4 | See status (ACTIVE/PAUSED) | Status badges shown |

#### Test Case: Create Nurture Sequence

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "New Sequence" | Sequence builder opens |
| 2 | Enter sequence name | Name saved |
| 3 | Select trigger: FORM_SUBMISSION | Trigger configured |
| 4 | Add EMAIL step | Step added to workflow |
| 5 | Select email template | Template assigned |
| 6 | Add WAIT step (2 days) | Delay configured |
| 7 | Add CONDITION step | Branch logic added |
| 8 | Configure condition: EMAIL_OPENED | Condition set |
| 9 | Add branches for Yes/No | Workflow branches |
| 10 | Save sequence | Sequence created |

#### Test Case: Configure Sequence Settings

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open sequence settings | Settings panel |
| 2 | Set send window (9 AM - 5 PM) | Hours configured |
| 3 | Set send days (Mon-Fri) | Days configured |
| 4 | Set timezone | Timezone saved |
| 5 | Enable exit conditions | Conditions configured |

#### Test Case: Activate/Deactivate Sequence

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | View inactive sequence | Status shows DRAFT |
| 2 | Click "Activate" | Confirmation dialog |
| 3 | Confirm activation | Status changes to ACTIVE |
| 4 | Click "Pause" | Sequence paused |
| 5 | Enrollments preserved | No data loss |

#### Test Case: Enroll Lead in Sequence

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open lead detail page | Lead profile visible |
| 2 | Click "Enroll in Sequence" | Sequence selector opens |
| 3 | Select sequence | Sequence chosen |
| 4 | Confirm enrollment | Lead enrolled |
| 5 | View nurture status | Shows ACTIVE |
| 6 | View current step | Step position shown |

#### Test Case: Unenroll Lead from Sequence

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open enrolled lead | Enrollment visible |
| 2 | Click "Unenroll" | Reason prompt |
| 3 | Enter reason | Reason recorded |
| 4 | Confirm | Lead unenrolled |
| 5 | Status changes to EXITED | Status updated |

### 13.6 Email Templates Testing

#### Test Case: View Templates List

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to /leads/templates | Templates page loads |
| 2 | View existing templates | Templates listed |
| 3 | See template categories | Categories displayed |
| 4 | Filter by category | Filtering works |

#### Test Case: Create Email Template

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "New Template" | Template editor opens |
| 2 | Enter template name | Name saved |
| 3 | Enter subject line | Subject saved |
| 4 | Edit HTML content | WYSIWYG editor works |
| 5 | Add variables: {{firstName}} | Variables inserted |
| 6 | Add variable: {{companyName}} | Variable inserted |
| 7 | Preview template | Preview renders |
| 8 | Save template | Template created |

#### Test Case: Preview Template with Data

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open template | Template visible |
| 2 | Click "Preview" | Preview modal opens |
| 3 | Select sample lead | Lead data loaded |
| 4 | View rendered template | Variables replaced |
| 5 | Check all variables resolved | No {{}} visible |

#### Test Case: Send Test Email

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open template | Template visible |
| 2 | Click "Send Test" | Test dialog opens |
| 3 | Enter recipient email | Email entered |
| 4 | Click "Send" | Email sent |
| 5 | Check MailHog | Email received |
| 6 | Verify content | Variables resolved |

### 13.7 Lead Management API Testing

```bash
# Get auth token first
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "your@email.com", "password": "yourpassword"}' | jq -r '.data.accessToken')

# === LEAD MANAGEMENT ===

# List leads
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/{orgId}/leads?status=NEW&temperature=HOT"

# Get lead stats
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/leads/stats

# Create lead
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/leads \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "newlead@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "company": "Acme Corp",
    "source": "FORM"
  }'

# Get lead details
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/leads/{leadId}

# Update lead
curl -X PUT http://localhost:8080/api/v1/organizations/{orgId}/leads/{leadId} \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "company": "Updated Company",
    "jobTitle": "CTO"
  }'

# Add tag to lead
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/leads/{leadId}/tags \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"tag": "enterprise"}'

# Update lead status
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/leads/{leadId}/status \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"status": "CONTACTED"}'

# Assign lead
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/leads/{leadId}/assign \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"userId": "user-uuid"}'

# Get lead score breakdown
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/leads/{leadId}/score

# Get lead activities
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/leads/{leadId}/activities

# Add note to lead
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/leads/{leadId}/notes \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"content": "Had a great call with this lead."}'

# Delete lead
curl -X DELETE http://localhost:8080/api/v1/organizations/{orgId}/leads/{leadId} \
  -H "Authorization: Bearer $TOKEN"

# === SCORING RULES ===

# List scoring rules
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/scoring-rules

# Get active rules
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/scoring-rules/active

# Create scoring rule
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/scoring-rules \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Email Opened",
    "category": "ENGAGEMENT",
    "condition": "EMAIL_OPENED",
    "points": 10,
    "isActive": true
  }'

# Toggle rule
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/scoring-rules/{ruleId}/toggle \
  -H "Authorization: Bearer $TOKEN"

# Recalculate all scores
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/scoring-rules/recalculate \
  -H "Authorization: Bearer $TOKEN"

# === CAPTURE FORMS ===

# List forms
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/forms

# Create form
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/forms \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Contact Form",
    "type": "INLINE",
    "fields": [
      {"type": "EMAIL", "label": "Email", "required": true},
      {"type": "TEXT", "label": "Name", "required": true}
    ]
  }'

# Get embed code
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/forms/{formId}/embed

# Toggle form active
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/forms/{formId}/toggle \
  -H "Authorization: Bearer $TOKEN"

# Public form submission (NO AUTH)
curl -X POST http://localhost:8080/api/v1/leads/capture \
  -H "Content-Type: application/json" \
  -d '{
    "formId": "form-uuid",
    "data": {
      "email": "captured@example.com",
      "name": "Jane Doe"
    }
  }'

# === NURTURE SEQUENCES ===

# List sequences
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/sequences

# Get active sequences
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/sequences/active

# Create sequence
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/sequences \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Welcome Sequence",
    "trigger": "FORM_SUBMISSION"
  }'

# Add step to sequence
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/sequences/{seqId}/steps \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "type": "EMAIL",
    "templateId": "template-uuid",
    "order": 0
  }'

# Activate sequence
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/sequences/{seqId}/activate \
  -H "Authorization: Bearer $TOKEN"

# Enroll lead
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/sequences/{seqId}/enroll/{leadId} \
  -H "Authorization: Bearer $TOKEN"

# Unenroll lead
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/sequences/{seqId}/unenroll/{leadId} \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"reason": "Converted to customer"}'

# === EMAIL TEMPLATES ===

# List templates
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/email-templates

# Create template
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/email-templates \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Welcome Email",
    "subject": "Welcome {{firstName}}!",
    "htmlContent": "<h1>Welcome!</h1><p>Hello {{firstName}}, thank you for signing up.</p>"
  }'

# Preview template
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/email-templates/{templateId}/preview \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"leadId": "lead-uuid"}'

# Send test email
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/email-templates/{templateId}/test \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"email": "test@example.com"}'
```

---

## 14. Lead Management Test Checklist

### Lead Dashboard
- [ ] Dashboard loads correctly
- [ ] Total leads count accurate
- [ ] Hot leads count (score >= 80) accurate
- [ ] Warm leads count (score 50-79) accurate
- [ ] Cold leads count (score < 50) accurate
- [ ] New leads this week count accurate
- [ ] Conversion rate displays
- [ ] Recent leads list shows
- [ ] Filter by status works
- [ ] Filter by source works
- [ ] Filter by temperature works
- [ ] Search by name/email works
- [ ] Pagination works

### Lead Management
- [ ] Can create new lead
- [ ] Email validation works
- [ ] Lead details page loads
- [ ] Can edit lead information
- [ ] Can add tags to lead
- [ ] Can remove tags from lead
- [ ] Can update lead status
- [ ] Status history recorded
- [ ] Can assign lead to user
- [ ] Can add notes to lead
- [ ] Notes display with timestamps
- [ ] Activity timeline shows
- [ ] Can delete lead
- [ ] Bulk delete works
- [ ] Score breakdown displays
- [ ] Temperature badge shows correctly

### Lead Scoring
- [ ] Scoring rules page loads
- [ ] Can view all rules
- [ ] Can filter active rules
- [ ] Can create new rule
- [ ] Rule categories work (ENGAGEMENT, DEMOGRAPHIC, BEHAVIOR, etc.)
- [ ] Rule conditions work
- [ ] Points configuration works
- [ ] Can edit existing rule
- [ ] Can toggle rule active/inactive
- [ ] Can delete rule
- [ ] Recalculate all scores works
- [ ] Lead temperatures update correctly
- [ ] Score changes trigger temperature change

### Capture Forms
- [ ] Forms list page loads
- [ ] Can view form submissions count
- [ ] Can create new form
- [ ] Form types work (INLINE, POPUP, SLIDE_IN, FULL_PAGE, EMBEDDED)
- [ ] Drag-drop field builder works
- [ ] Can add email field
- [ ] Can add text field
- [ ] Can add phone field
- [ ] Can add textarea field
- [ ] Can add select field
- [ ] Field properties editable
- [ ] Required field validation works
- [ ] Form preview renders correctly
- [ ] Can edit existing form
- [ ] Can toggle form active/inactive
- [ ] Can get embed code (HTML)
- [ ] Can get embed code (JavaScript)
- [ ] Can get embed code (iFrame)
- [ ] Public form submission works (no auth)
- [ ] Lead created from form submission
- [ ] Success message displays
- [ ] Redirect URL works
- [ ] Auto-enrollment triggers
- [ ] Tag assignment works

### Nurture Sequences
- [ ] Sequences list page loads
- [ ] Can view enrollment counts
- [ ] Can filter active sequences
- [ ] Can create new sequence
- [ ] Trigger types work (MANUAL, FORM_SUBMISSION, TAG_ADDED, etc.)
- [ ] Can add EMAIL step
- [ ] Can add WAIT step
- [ ] Can add CONDITION step
- [ ] Can add ACTION step
- [ ] Step ordering works
- [ ] Condition branching works
- [ ] Can configure send window
- [ ] Can configure send days
- [ ] Timezone setting works
- [ ] Can edit sequence
- [ ] Can activate sequence
- [ ] Can pause sequence
- [ ] Can delete sequence
- [ ] Can manually enroll lead
- [ ] Can unenroll lead
- [ ] Enrollment status shows
- [ ] Current step position shows
- [ ] Exit conditions work

### Email Templates
- [ ] Templates list page loads
- [ ] Can filter by category
- [ ] Can create new template
- [ ] Subject line editable
- [ ] HTML content editable
- [ ] WYSIWYG editor works
- [ ] Variables insertion works ({{firstName}}, etc.)
- [ ] Template preview works
- [ ] Preview with sample lead works
- [ ] Variables resolve in preview
- [ ] Send test email works
- [ ] Test email received (check MailHog)
- [ ] Can edit template
- [ ] Can delete template

### Email Tracking (if emails actually send)
- [ ] Email sends recorded
- [ ] Open tracking works
- [ ] Click tracking works
- [ ] Bounce handling works
- [ ] Unsubscribe handling works

### Data Persistence
- [ ] Leads persist correctly
- [ ] Scoring rules persist
- [ ] Forms persist
- [ ] Sequences persist
- [ ] Templates persist
- [ ] Enrollments persist
- [ ] Activities logged correctly

---

## 15. Competitor Intelligence Story Testing

**Prerequisites:** Complete onboarding first (business profile required for competitor tracking).

### 15.1 Competitor Dashboard Testing

**Test Objective:** Verify the competitor dashboard displays correctly with overview statistics.

#### Steps:

1. **Navigate to Competitor Dashboard**
   - Open http://localhost:3000/competitors
   - **Expected:** Dashboard loads with stats cards and competitor overview

2. **Check Stats Cards**
   - View statistics:
     - Competitors Tracked
     - Content Opportunities
     - Pending Recommendations
     - Unread Alerts
   - **Expected:** All stats display with accurate counts

3. **View Dashboard Tabs**
   - Check tab navigation:
     - Overview
     - Content Gaps
     - Recommendations
     - Market Position
     - Overtake Plans
     - Alerts
   - **Expected:** Each tab loads correct content

4. **View Competitor Cards**
   - Check competitor grid/list
   - **Expected:** Shows competitor name, logo, metrics summary (traffic, DA, keywords, backlinks)

### 15.2 Competitor Management Testing

#### Test Case: Add New Competitor

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Add Competitor" | Add competitor modal opens |
| 2 | Enter competitor domain | Domain validated |
| 3 | Enter competitor name | Name saved |
| 4 | Click "Add" | Competitor created |
| 5 | Logo auto-fetched | Clearbit logo displayed |
| 6 | Initial analysis starts | Metrics collection begins |

#### Test Case: View Competitor Profile

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click on competitor card | Profile page opens |
| 2 | View quick stats | Traffic, DA, keywords, backlinks |
| 3 | View comparison banner | Shows AHEAD/BEHIND/TIED |
| 4 | View Overview tab | Traffic trends, keyword distribution |
| 5 | View Content tab | Discovered content list |
| 6 | View Keywords tab | Ranking keywords |
| 7 | View Backlinks tab | Backlink profile |

#### Test Case: Edit Competitor

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open competitor profile | Profile visible |
| 2 | Click "Edit" | Edit modal opens |
| 3 | Update competitor name | Name editable |
| 4 | Set as primary competitor | Primary flag set |
| 5 | Save changes | Changes persisted |

#### Test Case: Archive Competitor

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open competitor profile | Profile visible |
| 2 | Click "Archive" | Confirmation dialog |
| 3 | Confirm archive | Status changes to ARCHIVED |
| 4 | Competitor hidden from main list | Not in active view |

#### Test Case: Restore Competitor

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | View archived competitors | Archived list displayed |
| 2 | Click "Restore" on competitor | Confirmation dialog |
| 3 | Confirm restore | Status changes to ACTIVE |
| 4 | Competitor returns to main list | Visible in active view |

#### Test Case: Trigger Analysis

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open competitor profile | Profile visible |
| 2 | Click "Analyze Now" | Analysis starts |
| 3 | Progress indicator shows | Loading state |
| 4 | Analysis completes | Metrics updated |

### 15.3 Content Gaps Testing

#### Test Case: View Content Gaps

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to Content Gaps tab | Content gaps table loads |
| 2 | View gap details | Topic, competitors covering, opportunity score |
| 3 | Sort by opportunity score | Sorting works |
| 4 | Filter by status | Filtering works |

#### Test Case: Take Action on Gap

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Select a content gap | Gap row highlighted |
| 2 | Click "Target" | Status changes to TARGETED |
| 3 | Click "Dismiss" | Status changes to DISMISSED |
| 4 | View status badge | Badge color updates |

#### Test Case: View Top Opportunities

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | View top opportunities section | Highest scoring gaps |
| 2 | Check opportunity scores | 0-100 score displayed |
| 3 | View competitor coverage | Shows which competitors cover topic |

### 15.4 Recommendations Testing

#### Test Case: View Recommendations

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to Recommendations tab | Recommendations list loads |
| 2 | View recommendation details | Type, title, impact, status |
| 3 | Filter by type (CONTENT, SEO, BACKLINK, etc.) | Filtering works |
| 4 | Filter by impact (HIGH, MEDIUM, LOW) | Filtering works |

#### Test Case: Accept Recommendation

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open recommendation | Detail view |
| 2 | Click "Accept" | Status changes to ACCEPTED |
| 3 | Recommendation added to task list | Task created (if integrated) |

#### Test Case: Start Recommendation

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open accepted recommendation | Detail view |
| 2 | Click "Start Working" | Status changes to IN_PROGRESS |
| 3 | Track progress | Progress noted |

#### Test Case: Complete Recommendation

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open in-progress recommendation | Detail view |
| 2 | Click "Complete" | Status changes to COMPLETED |
| 3 | Completion timestamp set | Time recorded |

#### Test Case: Dismiss Recommendation

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open recommendation | Detail view |
| 2 | Click "Dismiss" | Reason prompt |
| 3 | Enter reason | Reason saved |
| 4 | Status changes to DISMISSED | Status updated |

### 15.5 Overtake Plans Testing

#### Test Case: Generate Overtake Plan

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open competitor profile | Profile visible |
| 2 | Click "Generate Overtake Plan" | Plan generation starts |
| 3 | Wait for AI generation | Progress indicator |
| 4 | Plan created | Multi-phase plan displayed |

#### Test Case: View Overtake Plan

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to Overtake Plans tab | Plans list |
| 2 | Click on plan | Plan detail view |
| 3 | View phases | Multiple phases displayed |
| 4 | View milestones | Milestone list |
| 5 | View progress percentage | Progress bar |

#### Test Case: Activate Overtake Plan

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open draft plan | Plan in DRAFT status |
| 2 | Click "Activate" | Confirmation dialog |
| 3 | Confirm | Status changes to ACTIVE |
| 4 | Start date set | Timestamp recorded |

#### Test Case: Update Plan Progress

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open active plan | Plan details |
| 2 | Mark milestone complete | Milestone checked |
| 3 | Progress percentage updates | Bar fills |
| 4 | Save progress | Changes persisted |

#### Test Case: Pause/Complete Plan

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open active plan | Plan details |
| 2 | Click "Pause" | Status changes to PAUSED |
| 3 | Click "Resume" | Status back to ACTIVE |
| 4 | Complete all milestones | 100% progress |
| 5 | Click "Complete" | Status changes to COMPLETED |

### 15.6 Alerts Testing

#### Test Case: View Alert Configurations

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to Alerts tab | Alert configs list |
| 2 | View existing alerts | Alert rules displayed |
| 3 | See alert types | Type badges shown |

#### Test Case: Create Alert

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Create Alert" | Alert form opens |
| 2 | Select alert type: CONTENT_PUBLISHED | Type selected |
| 3 | Select competitor(s) | Competitors assigned |
| 4 | Configure threshold (if applicable) | Threshold set |
| 5 | Select notification channels | Email, in-app, Slack |
| 6 | Save alert | Alert created |

#### Test Case: Edit Alert

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click on existing alert | Edit form opens |
| 2 | Change threshold value | Value updated |
| 3 | Change notification channel | Channel updated |
| 4 | Save changes | Changes persisted |

#### Test Case: Delete Alert

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click delete on alert | Confirmation dialog |
| 2 | Confirm deletion | Alert removed |

#### Test Case: View Alert History

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | View alert history section | Event list |
| 2 | See triggered alerts | Events with timestamps |
| 3 | See unread count | Badge count |

#### Test Case: Mark Alerts as Read

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | View unread alert | Unread indicator |
| 2 | Click alert | Alert details |
| 3 | Auto-marked as read | Unread count decreases |
| 4 | Click "Mark All Read" | All alerts marked read |

### 15.7 Market Position Testing

#### Test Case: View Market Position

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to Market Position tab | Market analysis loads |
| 2 | View position chart | Visualization renders |
| 3 | View share of voice | Percentage displayed |
| 4 | View ranking position | Position vs competitors |

#### Test Case: Compare Competitors

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Select competitor for comparison | Competitor chosen |
| 2 | View head-to-head comparison | Side-by-side metrics |
| 3 | See traffic comparison | Traffic graph |
| 4 | See keyword overlap | Overlap visualization |
| 5 | See backlink comparison | Backlink chart |

#### Test Case: View Position History

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Select date range | Range picker |
| 2 | View historical position | Trend line chart |
| 3 | See position changes | Movement indicators |

### 15.8 Competitor Intelligence API Testing

```bash
# Get auth token first
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "your@email.com", "password": "yourpassword"}' | jq -r '.data.accessToken')

# === COMPETITOR MANAGEMENT ===

# List competitors
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/competitors

# Get dashboard data
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/competitors/dashboard

# Get competitor limits
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/competitors/limits

# Create competitor
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/competitors \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "domain": "competitor.com",
    "name": "Competitor Inc",
    "isPrimary": false
  }'

# Get competitor details
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/competitors/{competitorId}

# Update competitor
curl -X PUT http://localhost:8080/api/v1/organizations/{orgId}/competitors/{competitorId} \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Updated Name",
    "isPrimary": true
  }'

# Archive competitor
curl -X DELETE http://localhost:8080/api/v1/organizations/{orgId}/competitors/{competitorId} \
  -H "Authorization: Bearer $TOKEN"

# Restore competitor
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/competitors/{competitorId}/restore \
  -H "Authorization: Bearer $TOKEN"

# === ANALYSIS ===

# Trigger analysis for single competitor
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/competitors/{competitorId}/analyze \
  -H "Authorization: Bearer $TOKEN"

# Analyze all competitors
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/competitors/analyze-all \
  -H "Authorization: Bearer $TOKEN"

# Get competitor metrics
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/competitors/{competitorId}/metrics

# Get competitor content
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/competitors/{competitorId}/content

# Get competitor keywords
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/competitors/{competitorId}/keywords

# Get competitor backlinks
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/competitors/{competitorId}/backlinks

# === CONTENT GAPS ===

# List content gaps
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/competitors/content-gaps

# Get top opportunities
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/{orgId}/competitors/content-gaps/top-opportunities?limit=10"

# Take action on gap
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/competitors/content-gaps/{gapId}/action \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"action": "TARGET"}'

# Refresh content gaps
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/competitors/content-gaps/refresh \
  -H "Authorization: Bearer $TOKEN"

# === RECOMMENDATIONS ===

# List recommendations
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/competitors/recommendations

# Get high impact recommendations
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/{orgId}/competitors/recommendations/high-impact?limit=5"

# Take action on recommendation
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/competitors/recommendations/{recId}/action \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"action": "ACCEPT"}'

# === OVERTAKE PLANS ===

# Generate overtake plan
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/competitors/{competitorId}/overtake-plan \
  -H "Authorization: Bearer $TOKEN"

# Get overtake plan for competitor
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/competitors/{competitorId}/overtake-plan

# Get active overtake plans
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/competitors/overtake-plans/active

# Activate plan
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/competitors/overtake-plans/{planId}/activate \
  -H "Authorization: Bearer $TOKEN"

# Pause plan
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/competitors/overtake-plans/{planId}/pause \
  -H "Authorization: Bearer $TOKEN"

# Update plan progress
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/competitors/overtake-plans/{planId}/progress \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"completedMilestones": ["milestone-1", "milestone-2"], "progressPercentage": 40}'

# === ALERTS ===

# Get alert configurations
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/competitors/alerts/config

# Create alert
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/competitors/alerts/config \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "type": "CONTENT_PUBLISHED",
    "competitorIds": ["competitor-uuid"],
    "notifyEmail": true,
    "notifyInApp": true
  }'

# Update alert
curl -X PUT http://localhost:8080/api/v1/organizations/{orgId}/competitors/alerts/config/{alertId} \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"notifySlack": true}'

# Delete alert
curl -X DELETE http://localhost:8080/api/v1/organizations/{orgId}/competitors/alerts/config/{alertId} \
  -H "Authorization: Bearer $TOKEN"

# Get alert history
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/competitors/alerts/history

# Get recent alerts
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/{orgId}/competitors/alerts/recent?limit=10"

# Get unread alerts
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/competitors/alerts/unread

# Get unread count
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/competitors/alerts/unread/count

# Mark alert as read
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/competitors/alerts/history/{historyId}/read \
  -H "Authorization: Bearer $TOKEN"

# Mark all as read
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/competitors/alerts/history/read-all \
  -H "Authorization: Bearer $TOKEN"

# === MARKET POSITION ===

# Get current market position
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/competitors/market-position

# Get market position history
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/{orgId}/competitors/market-position/history?startDate=2025-01-01&endDate=2025-01-31"

# Refresh market position
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/competitors/market-position/refresh \
  -H "Authorization: Bearer $TOKEN"

# Compare with competitor
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/v1/organizations/{orgId}/competitors/compare/{competitorId}

# Compare multiple competitors
curl -X POST http://localhost:8080/api/v1/organizations/{orgId}/competitors/compare \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"competitorIds": ["comp-uuid-1", "comp-uuid-2"]}'
```

---

## 16. Competitor Intelligence Test Checklist

### Competitor Dashboard
- [ ] Dashboard loads correctly
- [ ] Competitors tracked count accurate
- [ ] Content opportunities count accurate
- [ ] Pending recommendations count accurate
- [ ] Unread alerts count accurate
- [ ] Tab navigation works (Overview, Content Gaps, Recommendations, etc.)
- [ ] Competitor cards display correctly
- [ ] Competitor logos load (Clearbit)
- [ ] Metrics summary shows (traffic, DA, keywords, backlinks)

### Competitor Management
- [ ] Can add new competitor
- [ ] Domain validation works
- [ ] Auto logo fetching works
- [ ] Initial analysis triggers
- [ ] Competitor profile page loads
- [ ] Quick stats display
- [ ] Comparison banner shows (AHEAD/BEHIND/TIED)
- [ ] Can edit competitor
- [ ] Can set primary competitor
- [ ] Can archive competitor
- [ ] Can restore archived competitor
- [ ] Can trigger manual analysis
- [ ] Analysis updates metrics
- [ ] Competitor limits enforced (by subscription tier)

### Content Tabs
- [ ] Overview tab loads traffic trends
- [ ] Overview tab loads keyword distribution
- [ ] Content tab lists discovered content
- [ ] Content tab filters by type work
- [ ] Keywords tab shows ranking keywords
- [ ] Keywords tab shows position changes
- [ ] Backlinks tab shows backlink profile
- [ ] Backlinks tab shows opportunity scores

### Content Gaps
- [ ] Content gaps table loads
- [ ] Gap details display (topic, competitors, score)
- [ ] Sort by opportunity score works
- [ ] Filter by status works
- [ ] Can target a gap
- [ ] Can dismiss a gap
- [ ] Status badges update
- [ ] Top opportunities section shows highest scores
- [ ] Refresh content gaps works

### Recommendations
- [ ] Recommendations list loads
- [ ] Filter by type works (CONTENT, SEO, BACKLINK, TECHNICAL, STRATEGY)
- [ ] Filter by impact works (HIGH, MEDIUM, LOW)
- [ ] Can view recommendation details
- [ ] Can accept recommendation
- [ ] Can start working on recommendation
- [ ] Can complete recommendation
- [ ] Can dismiss recommendation with reason
- [ ] Status transitions correct
- [ ] High impact recommendations section shows top items
- [ ] Refresh recommendations works

### Overtake Plans
- [ ] Generate overtake plan works
- [ ] Plan generation shows progress
- [ ] Plan displays phases
- [ ] Plan displays milestones
- [ ] Plan displays progress percentage
- [ ] Can activate draft plan
- [ ] Can pause active plan
- [ ] Can resume paused plan
- [ ] Can mark milestones complete
- [ ] Progress percentage updates
- [ ] Can complete plan when 100%
- [ ] Active plans list displays

### Alerts
- [ ] Alert configurations list loads
- [ ] Can create new alert
- [ ] Alert types work:
  - [ ] CONTENT_PUBLISHED
  - [ ] RANKING_CHANGE
  - [ ] TRAFFIC_CHANGE
  - [ ] BACKLINK_ACQUIRED
  - [ ] NEW_COMPETITOR
- [ ] Can select competitors for alert
- [ ] Threshold configuration works (where applicable)
- [ ] Notification channels work:
  - [ ] Email notifications
  - [ ] In-app notifications
  - [ ] Slack notifications
- [ ] Can edit existing alert
- [ ] Can delete alert
- [ ] Alert history displays
- [ ] Unread count badge shows
- [ ] Mark single alert as read works
- [ ] Mark all alerts as read works
- [ ] Recent alerts section shows latest events

### Market Position
- [ ] Market position data loads
- [ ] Position chart renders
- [ ] Share of voice displays
- [ ] Ranking position shows
- [ ] Can compare with single competitor
- [ ] Head-to-head comparison displays
- [ ] Traffic comparison chart works
- [ ] Keyword overlap visualization works
- [ ] Backlink comparison chart works
- [ ] Position history date range picker works
- [ ] Historical trend line renders
- [ ] Can compare multiple competitors
- [ ] Refresh market position works

### Error Handling
- [ ] Shows error when competitor limit reached
- [ ] Shows error when analysis fails
- [ ] Shows error when API calls fail
- [ ] Loading states display during operations
- [ ] Retry options available

### Data Persistence
- [ ] Competitors persist correctly
- [ ] Analysis data persists
- [ ] Content gaps persist
- [ ] Recommendations persist
- [ ] Overtake plans persist
- [ ] Alert configurations persist
- [ ] Alert history persists
- [ ] Market position data persists

---

## 17. CRO Engine Story Testing

### 17.1 CRO Dashboard Testing

**Test Objective:** Verify the CRO dashboard displays key metrics and provides access to all CRO features.

#### Steps:

1. **Navigate to CRO Dashboard**
   - Open http://localhost:3000/cro
   - **Expected:** Dashboard loads with overview metrics

2. **Verify Dashboard Metrics**
   - Check Active Experiments count
   - Check Overall Conversion Rate
   - Check Tests Running indicator
   - Check Improvement metrics
   - **Expected:** All metrics display with real or placeholder data

3. **Verify Quick Actions**
   - Click "Create Experiment" button
   - **Expected:** Navigates to experiment creation page
   - Return to dashboard
   - Click "View Heatmaps" link
   - **Expected:** Navigates to heatmap viewer

### 17.2 A/B Experiment Testing

**Test Objective:** Verify complete experiment lifecycle from creation to winner declaration.

#### Steps:

1. **Create New Experiment**
   - Navigate to http://localhost:3000/cro/experiments/new
   - Fill in experiment details:
     ```
     Name: Homepage CTA Test
     Description: Testing button color variations
     Page URL: /landing
     Goal: Click on signup button
     ```
   - **Expected:** Form validates inputs

2. **Add Variants**
   - Control variant is pre-created
   - Click "Add Variant"
   - Configure variant:
     ```
     Name: Red Button
     Traffic Allocation: 50%
     Changes: {"selector": ".cta-button", "property": "backgroundColor", "value": "#ff0000"}
     ```
   - **Expected:** Variant added, traffic allocation adjusts

3. **Save as Draft**
   - Click "Save Draft"
   - **Expected:** Experiment saved with DRAFT status

4. **Start Experiment**
   - Click "Start Experiment"
   - **Expected:** Status changes to RUNNING, start date set

5. **View Running Experiment**
   - Navigate to experiment details
   - **Expected:** Shows variant performance, visitor counts, conversion rates

6. **Check Statistical Significance**
   - View results section
   - **Expected:** Shows significance percentage, confidence interval

7. **Declare Winner**
   - When significance reaches 95%+
   - Click "Declare Winner"
   - Select winning variant
   - **Expected:** Experiment status changes to COMPLETED

### 17.3 Heatmap Testing

**Test Objective:** Verify heatmap data collection and visualization.

#### Steps:

1. **Navigate to Heatmaps**
   - Open http://localhost:3000/cro/heatmaps
   - **Expected:** Page list with heatmap availability

2. **Select Page for Heatmap**
   - Choose a tracked page
   - **Expected:** Heatmap viewer loads

3. **View Click Heatmap**
   - Select "Click" heatmap type
   - **Expected:** Click density overlay displays on page

4. **View Scroll Heatmap**
   - Select "Scroll" heatmap type
   - **Expected:** Scroll depth gradient displays

5. **View Attention Heatmap**
   - Select "Attention" heatmap type
   - **Expected:** Time-on-element overlay displays

6. **Filter by Device**
   - Select "Desktop" filter
   - **Expected:** Heatmap updates for desktop visitors
   - Select "Mobile" filter
   - **Expected:** Heatmap updates for mobile visitors

7. **Filter by Date Range**
   - Select last 7 days
   - **Expected:** Heatmap data filters to date range

### 17.4 Session Recording Testing

**Test Objective:** Verify session recording capture and playback.

#### Steps:

1. **Navigate to Recordings**
   - Open http://localhost:3000/cro/recordings
   - **Expected:** Session list displays

2. **Filter Recordings**
   - Filter by date range
   - Filter by page
   - Filter by device
   - **Expected:** List filters correctly

3. **View Recording Details**
   - Click on a recording
   - **Expected:** Recording metadata displays (duration, pages viewed, events)

4. **Play Recording**
   - Click "Play" button
   - **Expected:** Session playback starts with DOM reconstruction

5. **Playback Controls**
   - Pause/Resume playback
   - Adjust playback speed (1x, 2x, 4x)
   - Skip to specific event
   - **Expected:** Controls work correctly

6. **View Frustration Events**
   - Check frustration indicators
   - **Expected:** Rage clicks, rapid navigation highlighted

### 17.5 Personalization Rules Testing

**Test Objective:** Verify personalization rule creation and evaluation.

#### Steps:

1. **Navigate to Personalization**
   - Open http://localhost:3000/cro/personalization
   - **Expected:** Rules list displays

2. **Create New Rule**
   - Click "Create Rule"
   - Fill in details:
     ```
     Name: Returning Visitor Welcome
     Segment: Returning Visitors
     Condition: visit_count > 1
     Action: Show personalized welcome message
     Priority: 10
     ```
   - **Expected:** Rule created successfully

3. **Configure Conditions**
   - Add multiple conditions:
     - Device type = Desktop
     - Referrer contains "google"
   - **Expected:** Conditions saved correctly

4. **Set Schedule**
   - Enable date-based scheduling
   - Set start and end dates
   - **Expected:** Schedule saved

5. **Activate Rule**
   - Toggle rule active
   - **Expected:** Rule status changes to active

6. **View Rule Performance**
   - Check impressions and conversions
   - **Expected:** Metrics display for active rules

### 17.6 Form Analytics Testing

**Test Objective:** Verify form performance tracking and analysis.

#### Steps:

1. **Navigate to Form Analytics**
   - Open http://localhost:3000/cro/forms
   - **Expected:** Forms list with metrics

2. **View Form Performance**
   - Select a form
   - **Expected:** Overall completion rate displays

3. **View Field Analysis**
   - Check per-field metrics
   - **Expected:** Shows:
     - Time spent per field
     - Drop-off rate per field
     - Error rate per field

4. **View Drop-off Funnel**
   - Check funnel visualization
   - **Expected:** Visual representation of form abandonment

5. **Identify Problem Fields**
   - View fields with high drop-off
   - **Expected:** Problem fields highlighted

### 17.7 CRO Recommendations Testing

**Test Objective:** Verify AI-generated CRO recommendations.

#### Steps:

1. **Navigate to Recommendations**
   - Open http://localhost:3000/cro/recommendations
   - **Expected:** Recommendations list displays

2. **Filter Recommendations**
   - Filter by impact level
   - Filter by type
   - **Expected:** List filters correctly

3. **View Recommendation Details**
   - Click on a recommendation
   - **Expected:** Shows:
     - Description
     - Evidence/data supporting it
     - Suggested changes
     - Expected impact

4. **Accept Recommendation**
   - Click "Accept"
   - **Expected:** Status changes, may create experiment

5. **Dismiss Recommendation**
   - Click "Dismiss"
   - Provide reason
   - **Expected:** Recommendation dismissed with reason

### 17.8 CRO API Testing Commands

```bash
# Set your auth token
TOKEN="your-jwt-token"
ORG_ID="your-org-id"
WEBSITE_ID="your-website-id"

# === EXPERIMENTS ===

# List experiments
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/websites/$WEBSITE_ID/experiments"

# Create experiment
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/websites/$WEBSITE_ID/experiments" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Homepage CTA Test",
    "description": "Testing button color variations",
    "pageUrl": "/landing",
    "goalType": "CLICK",
    "goalSelector": ".cta-button"
  }'

# Add variant
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/experiments/{expId}/variants" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Red Button",
    "trafficAllocation": 50,
    "changes": [{"selector": ".cta-button", "property": "backgroundColor", "value": "#ff0000"}]
  }'

# Start experiment
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/experiments/{expId}/start" \
  -H "Authorization: Bearer $TOKEN"

# Get experiment results
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/experiments/{expId}/results"

# Declare winner
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/experiments/{expId}/winner" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"winningVariantId": "variant-uuid"}'

# Pause experiment
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/experiments/{expId}/pause" \
  -H "Authorization: Bearer $TOKEN"

# === HEATMAPS ===

# Get heatmap data for page
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/websites/$WEBSITE_ID/heatmaps?pageUrl=/landing&type=CLICK"

# Get heatmap with filters
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/websites/$WEBSITE_ID/heatmaps?pageUrl=/landing&type=SCROLL&device=MOBILE&startDate=2024-01-01&endDate=2024-01-31"

# === SESSION RECORDINGS ===

# List recordings
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/websites/$WEBSITE_ID/recordings"

# Get recording details
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/recordings/{recordingId}"

# Get recording events
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/recordings/{recordingId}/events"

# === PERSONALIZATION ===

# List personalization rules
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/websites/$WEBSITE_ID/personalization/rules"

# Create rule
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/websites/$WEBSITE_ID/personalization/rules" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Returning Visitor Welcome",
    "segmentType": "RETURNING_VISITOR",
    "conditions": [{"field": "visit_count", "operator": "GREATER_THAN", "value": "1"}],
    "action": {"type": "SHOW_ELEMENT", "selector": ".welcome-back"},
    "priority": 10,
    "isActive": true
  }'

# Toggle rule
curl -X PATCH "http://localhost:8080/api/v1/organizations/$ORG_ID/personalization/rules/{ruleId}/toggle" \
  -H "Authorization: Bearer $TOKEN"

# === FORM ANALYTICS ===

# Get form analytics
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/websites/$WEBSITE_ID/forms/analytics"

# Get specific form analytics
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/forms/{formId}/analytics"

# Get field-level analytics
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/forms/{formId}/fields/analytics"

# === CRO RECOMMENDATIONS ===

# List recommendations
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/cro/recommendations"

# Get recommendation details
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/cro/recommendations/{recId}"

# Accept recommendation
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/cro/recommendations/{recId}/accept" \
  -H "Authorization: Bearer $TOKEN"

# Dismiss recommendation
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/cro/recommendations/{recId}/dismiss" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"reason": "Not applicable to our use case"}'

# === CRO DASHBOARD ===

# Get CRO dashboard overview
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/websites/$WEBSITE_ID/cro/dashboard"
```

---

## 18. CRO Engine Test Checklist

### Dashboard
- [ ] Dashboard loads correctly
- [ ] Active experiments count accurate
- [ ] Overall conversion rate displays
- [ ] Tests running indicator works
- [ ] Improvement percentage shows
- [ ] Quick action buttons work
- [ ] Recent experiments list displays
- [ ] Key metrics cards render

### Experiments
- [ ] Experiments list loads
- [ ] Can filter by status (DRAFT, RUNNING, PAUSED, COMPLETED)
- [ ] Can search experiments
- [ ] Can create new experiment
- [ ] Experiment name validation works
- [ ] Page URL selection works
- [ ] Goal type configuration works
- [ ] Can save as draft
- [ ] Can edit draft experiment
- [ ] Can delete draft experiment
- [ ] Can start experiment
- [ ] Start date recorded correctly
- [ ] Can pause running experiment
- [ ] Can resume paused experiment
- [ ] Can view experiment details
- [ ] Can view experiment results

### Variants
- [ ] Control variant created by default
- [ ] Can add new variant
- [ ] Can edit variant
- [ ] Can delete variant (not control)
- [ ] Traffic allocation configurable
- [ ] Traffic allocation sums to 100%
- [ ] Variant changes configurable
- [ ] CSS/JS changes work
- [ ] Element modifications work
- [ ] Can preview variant

### Experiment Results
- [ ] Visitor count per variant accurate
- [ ] Conversion count per variant accurate
- [ ] Conversion rate calculated correctly
- [ ] Statistical significance calculated
- [ ] Confidence interval displays
- [ ] Winner indicator shows at 95%+ significance
- [ ] Can declare winner manually
- [ ] Results chart renders
- [ ] Can export results

### Heatmaps
- [ ] Heatmap page loads
- [ ] Page list displays
- [ ] Click heatmap renders
- [ ] Scroll heatmap renders
- [ ] Move heatmap renders
- [ ] Attention heatmap renders
- [ ] Device filter works (Desktop/Mobile/Tablet)
- [ ] Date range filter works
- [ ] Heatmap legend displays
- [ ] Can toggle heatmap visibility
- [ ] Heatmap data aggregates correctly

### Session Recordings
- [ ] Recordings list loads
- [ ] Can filter by date
- [ ] Can filter by page
- [ ] Can filter by device
- [ ] Can filter by duration
- [ ] Recording metadata displays
- [ ] Player loads correctly
- [ ] Play/Pause works
- [ ] Playback speed adjustment works
- [ ] Timeline scrubbing works
- [ ] Event markers display
- [ ] Frustration events highlighted
- [ ] Rage clicks detected
- [ ] Dead clicks detected
- [ ] Can skip to event
- [ ] DOM reconstruction accurate

### Personalization Rules
- [ ] Rules list loads
- [ ] Can create new rule
- [ ] Rule name validation works
- [ ] Segment selection works
- [ ] Condition builder works
- [ ] Multiple conditions supported
- [ ] AND/OR logic works
- [ ] Action configuration works
- [ ] Priority setting works
- [ ] Schedule configuration works
- [ ] Can activate/deactivate rule
- [ ] Can edit existing rule
- [ ] Can delete rule
- [ ] Rule performance metrics display
- [ ] Impressions tracked
- [ ] Conversions tracked

### Form Analytics
- [ ] Forms list loads
- [ ] Overall completion rate displays
- [ ] Field-level metrics display
- [ ] Time per field tracked
- [ ] Drop-off rate per field calculated
- [ ] Error rate per field tracked
- [ ] Funnel visualization renders
- [ ] Problem fields highlighted
- [ ] Can filter by date range
- [ ] Can export form analytics

### CRO Recommendations
- [ ] Recommendations list loads
- [ ] Can filter by impact (HIGH/MEDIUM/LOW)
- [ ] Can filter by type
- [ ] Can filter by status
- [ ] Recommendation details display
- [ ] Evidence/data shown
- [ ] Suggested changes displayed
- [ ] Expected impact shown
- [ ] Can accept recommendation
- [ ] Can dismiss recommendation
- [ ] Dismiss requires reason
- [ ] Can implement recommendation

### Error Handling
- [ ] Shows error when experiment creation fails
- [ ] Shows error when variant invalid
- [ ] Shows error when heatmap data unavailable
- [ ] Shows error when recording playback fails
- [ ] Loading states display during operations
- [ ] Retry options available

### Data Persistence
- [ ] Experiments persist correctly
- [ ] Variants persist correctly
- [ ] Experiment results persist
- [ ] Heatmap data aggregates persist
- [ ] Recordings persist
- [ ] Personalization rules persist
- [ ] Form analytics persist
- [ ] Recommendations persist

---

## 19. Local SEO Story Testing

### 19.1 Local SEO Dashboard Testing

**Test Objective:** Verify the Local SEO dashboard displays key metrics and optimization score.

#### Steps:

1. **Navigate to Local SEO Dashboard**
   - Open http://localhost:3000/local-seo
   - **Expected:** Dashboard loads with overview metrics

2. **Verify Dashboard Metrics**
   - Check GBP Optimization Score
   - Check Total Reviews count
   - Check Average Rating
   - Check Citations count
   - Check NAP Consistency score
   - **Expected:** All metrics display correctly

3. **Verify Quick Actions**
   - Check GBP connection status
   - Check pending review responses
   - Check citation opportunities
   - **Expected:** Action items display with counts

### 19.2 Google Business Profile Testing

**Test Objective:** Verify GBP connection and profile management.

#### Steps:

1. **Connect GBP Account**
   - Navigate to http://localhost:3000/local-seo/gbp
   - Click "Connect Google Business Profile"
   - **Expected:** OAuth flow initiates

2. **Complete OAuth Flow**
   - Authorize Google account access
   - Select business location
   - **Expected:** Profile syncs successfully

3. **View Profile Information**
   - Check business name, address, phone
   - Check business hours
   - Check categories
   - Check description
   - **Expected:** All GBP data displays

4. **Update Profile**
   - Edit business description
   - Update business hours
   - Add/remove categories
   - Click "Save & Sync"
   - **Expected:** Changes sync to Google

5. **Manage Photos**
   - View existing photos
   - Upload new photo
   - Set cover photo
   - Delete photo
   - **Expected:** Photo operations work

6. **View Optimization Score**
   - Check profile completeness
   - View optimization suggestions
   - **Expected:** Score and suggestions display

### 19.3 GBP Posts Testing

**Test Objective:** Verify GBP post creation and publishing.

#### Steps:

1. **Navigate to GBP Posts**
   - Click "Posts" tab in GBP section
   - **Expected:** Posts list displays

2. **Create Update Post**
   - Click "Create Post"
   - Select type: "Update"
   - Add content and image
   - Click "Publish"
   - **Expected:** Post publishes to GBP

3. **Create Offer Post**
   - Click "Create Post"
   - Select type: "Offer"
   - Add offer details, dates, terms
   - Click "Publish"
   - **Expected:** Offer post publishes

4. **Create Event Post**
   - Click "Create Post"
   - Select type: "Event"
   - Add event name, dates, description
   - Click "Publish"
   - **Expected:** Event post publishes

5. **Schedule Post**
   - Create post
   - Set future publish date
   - Click "Schedule"
   - **Expected:** Post scheduled for future

6. **View Post Analytics**
   - Click on published post
   - View impressions, clicks
   - **Expected:** Analytics display

### 19.4 Q&A Management Testing

**Test Objective:** Verify Q&A monitoring and response.

#### Steps:

1. **View Questions**
   - Navigate to Q&A section
   - **Expected:** Questions list displays

2. **Filter Questions**
   - Filter by answered/unanswered
   - **Expected:** List filters correctly

3. **Answer Question**
   - Select unanswered question
   - Write answer
   - Click "Post Answer"
   - **Expected:** Answer posts to GBP

### 19.5 Review Management Testing

**Test Objective:** Verify multi-platform review aggregation and response.

#### Steps:

1. **Navigate to Reviews**
   - Open http://localhost:3000/local-seo/reviews
   - **Expected:** Reviews dashboard loads

2. **View Aggregated Reviews**
   - Check reviews from multiple platforms
   - **Expected:** Google, Yelp, Facebook reviews display

3. **Filter Reviews**
   - Filter by platform
   - Filter by rating (1-5 stars)
   - Filter by response status
   - Filter by date range
   - **Expected:** Filters work correctly

4. **View Sentiment Analysis**
   - Check sentiment indicator on reviews
   - **Expected:** Positive/Negative/Neutral labels

5. **Generate AI Response**
   - Select a review
   - Click "Generate Response"
   - **Expected:** AI suggests response based on review

6. **Edit AI Response**
   - Modify suggested response
   - **Expected:** Can edit before posting

7. **Post Response**
   - Click "Post Response"
   - **Expected:** Response posts to platform

8. **View Review Analytics**
   - Check average rating trend
   - Check review volume by platform
   - Check sentiment breakdown
   - **Expected:** Analytics display correctly

### 19.6 Citation Management Testing

**Test Objective:** Verify citation directory management and NAP audit.

#### Steps:

1. **Navigate to Citations**
   - Open http://localhost:3000/local-seo/citations
   - **Expected:** Citations dashboard loads

2. **View Citation Directories**
   - Check available directories list
   - **Expected:** 50+ directories display with authority scores

3. **View Existing Citations**
   - Check submitted citations
   - View citation status (Pending/Live/Error)
   - **Expected:** Citations list with status

4. **Run NAP Audit**
   - Click "Run NAP Audit"
   - **Expected:** Audit initiates

5. **View Audit Results**
   - Check NAP consistency score
   - View inconsistencies found
   - **Expected:** Issues listed with details

6. **Fix Inconsistency**
   - Select an inconsistency
   - Click "Fix"
   - **Expected:** Correction submitted or guidance provided

7. **Submit to New Directory**
   - Click "Submit to Directory"
   - Select directory
   - Verify NAP information
   - Click "Submit"
   - **Expected:** Submission queued

8. **View Submission Status**
   - Check pending submissions
   - Check completion status
   - **Expected:** Status updates correctly

### 19.7 Location Pages Testing

**Test Objective:** Verify local landing page creation.

#### Steps:

1. **Navigate to Location Pages**
   - Open http://localhost:3000/local-seo/locations
   - **Expected:** Location pages list

2. **Create Location Page**
   - Click "Create Location Page"
   - Fill in location details:
     ```
     City: San Francisco
     Neighborhood: Financial District
     Service Area: Downtown SF
     ```
   - **Expected:** Page created with local schema

3. **Add Local Content**
   - Add location-specific content
   - Add local keywords
   - Add local images
   - **Expected:** Content saves correctly

4. **Preview Schema**
   - View LocalBusiness schema
   - **Expected:** Valid JSON-LD schema displays

5. **Publish Location Page**
   - Click "Publish"
   - **Expected:** Page publishes to website

### 19.8 Local SEO API Testing Commands

```bash
# Set your auth token
TOKEN="your-jwt-token"
ORG_ID="your-org-id"

# === LOCAL SEO DASHBOARD ===

# Get dashboard overview
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/local-seo/dashboard"

# === GBP PROFILE ===

# Initiate GBP OAuth
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/gbp/connect" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"redirectUri": "http://localhost:3000/local-seo/gbp/callback"}'

# Get GBP profile
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/gbp/profile"

# Update GBP profile
curl -X PUT "http://localhost:8080/api/v1/organizations/$ORG_ID/gbp/profile" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Updated business description",
    "businessHours": {"monday": {"open": "09:00", "close": "17:00"}}
  }'

# Sync GBP profile
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/gbp/sync" \
  -H "Authorization: Bearer $TOKEN"

# === GBP POSTS ===

# List GBP posts
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/gbp/posts"

# Create GBP post
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/gbp/posts" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "type": "UPDATE",
    "content": "Check out our new services!",
    "callToAction": {"type": "LEARN_MORE", "url": "https://example.com"}
  }'

# Create offer post
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/gbp/posts" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "type": "OFFER",
    "content": "20% off this week!",
    "offerDetails": {"couponCode": "SAVE20", "redeemOnlineUrl": "https://example.com/offer"},
    "startDate": "2024-01-01",
    "endDate": "2024-01-31"
  }'

# === GBP Q&A ===

# List questions
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/gbp/qa"

# Answer question
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/gbp/qa/{questionId}/answer" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"answer": "Yes, we offer that service!"}'

# === REVIEWS ===

# List reviews
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/reviews"

# Get reviews with filters
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/reviews?platform=GOOGLE&rating=5&responded=false"

# Generate AI response
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/reviews/{reviewId}/generate-response" \
  -H "Authorization: Bearer $TOKEN"

# Post response
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/reviews/{reviewId}/respond" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"response": "Thank you for your wonderful review!"}'

# Get review analytics
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/reviews/analytics"

# === CITATIONS ===

# List citation directories
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/citations/directories"

# List citations
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/citations"

# Run NAP audit
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/citations/audit" \
  -H "Authorization: Bearer $TOKEN"

# Get audit results
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/citations/audit/results"

# Submit to directory
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/citations/submit" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "directoryId": "yelp",
    "businessName": "My Business",
    "address": "123 Main St",
    "city": "San Francisco",
    "state": "CA",
    "zip": "94105",
    "phone": "415-555-0123"
  }'

# === LOCATION PAGES ===

# List location pages
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/local-content/locations"

# Create location page
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/local-content/locations" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "city": "San Francisco",
    "neighborhood": "Financial District",
    "title": "Services in Financial District SF",
    "content": "We provide excellent services in the Financial District...",
    "localKeywords": ["financial district", "downtown sf", "fidi"]
  }'

# Get location page
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/local-content/locations/{pageId}"

# Publish location page
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/local-content/locations/{pageId}/publish" \
  -H "Authorization: Bearer $TOKEN"
```

---

## 20. Local SEO Test Checklist

### Dashboard
- [ ] Dashboard loads correctly
- [ ] GBP optimization score displays
- [ ] Total reviews count accurate
- [ ] Average rating displays
- [ ] Citations count accurate
- [ ] NAP consistency score displays
- [ ] Quick actions list pending items
- [ ] GBP connection status shows

### GBP Profile
- [ ] Can initiate OAuth connection
- [ ] OAuth flow completes
- [ ] Business location selection works
- [ ] Profile syncs from Google
- [ ] Business name displays
- [ ] Address displays correctly
- [ ] Phone number displays
- [ ] Business hours display
- [ ] Categories display
- [ ] Description displays
- [ ] Can edit description
- [ ] Can edit business hours
- [ ] Can add/remove categories
- [ ] Changes sync to Google
- [ ] Sync status indicator works
- [ ] Last sync time displays

### GBP Photos
- [ ] Photos list loads
- [ ] Can upload new photo
- [ ] Photo upload validates format
- [ ] Photo upload validates size
- [ ] Can set cover photo
- [ ] Can delete photo
- [ ] Photos sync to Google

### GBP Posts
- [ ] Posts list loads
- [ ] Can create Update post
- [ ] Can create Offer post
- [ ] Can create Event post
- [ ] Post content validation works
- [ ] Image upload works
- [ ] Can add call-to-action
- [ ] Can publish immediately
- [ ] Can schedule for later
- [ ] Scheduled posts display
- [ ] Post analytics display
- [ ] Can delete post

### GBP Q&A
- [ ] Questions list loads
- [ ] Can filter answered/unanswered
- [ ] Question details display
- [ ] Can write answer
- [ ] Answer posts successfully
- [ ] Answer displays after posting

### Reviews
- [ ] Reviews list loads
- [ ] Multi-platform aggregation works
- [ ] Google reviews display
- [ ] Yelp reviews display
- [ ] Facebook reviews display
- [ ] Can filter by platform
- [ ] Can filter by rating
- [ ] Can filter by response status
- [ ] Can filter by date range
- [ ] Sentiment analysis displays
- [ ] Positive sentiment labeled
- [ ] Negative sentiment labeled
- [ ] Neutral sentiment labeled
- [ ] Can generate AI response
- [ ] AI response quality acceptable
- [ ] Can edit AI response
- [ ] Can post response
- [ ] Response posts to correct platform
- [ ] Response history displays

### Review Analytics
- [ ] Analytics page loads
- [ ] Average rating trend chart works
- [ ] Review volume by platform displays
- [ ] Sentiment breakdown displays
- [ ] Response rate displays
- [ ] Date range filter works

### Citations
- [ ] Citations dashboard loads
- [ ] Directory list displays
- [ ] 50+ directories available
- [ ] Directory authority scores show
- [ ] Existing citations list
- [ ] Citation status displays (Pending/Live/Error)
- [ ] Can run NAP audit
- [ ] Audit progress displays
- [ ] Audit results display
- [ ] Inconsistencies listed
- [ ] Inconsistency severity shows
- [ ] Can view inconsistency details
- [ ] Fix suggestions provided
- [ ] Can submit to new directory
- [ ] Directory selection works
- [ ] NAP prefill works
- [ ] Submission confirmation displays
- [ ] Submission status updates

### NAP Audit
- [ ] Audit initiates correctly
- [ ] Progress indicator displays
- [ ] Consistency score calculates
- [ ] Score breakdown displays
- [ ] Inconsistencies categorized
- [ ] Name inconsistencies listed
- [ ] Address inconsistencies listed
- [ ] Phone inconsistencies listed
- [ ] Can mark as false positive
- [ ] Historical audit results available

### Location Pages
- [ ] Location pages list loads
- [ ] Can create new location page
- [ ] City field works
- [ ] Neighborhood field works
- [ ] Service area field works
- [ ] Title field works
- [ ] Content editor works
- [ ] Local keywords field works
- [ ] Local images upload works
- [ ] LocalBusiness schema generates
- [ ] Schema preview displays
- [ ] Schema validates correctly
- [ ] Can save draft
- [ ] Can publish page
- [ ] Published page accessible
- [ ] Can edit published page
- [ ] Can unpublish page

### Error Handling
- [ ] Shows error when OAuth fails
- [ ] Shows error when sync fails
- [ ] Shows error when post fails
- [ ] Shows error when response fails
- [ ] Shows error when audit fails
- [ ] Shows error when submission fails
- [ ] Loading states display
- [ ] Retry options available

### Data Persistence
- [ ] GBP connection persists
- [ ] Profile data syncs correctly
- [ ] Posts persist locally
- [ ] Reviews aggregate correctly
- [ ] Responses persist
- [ ] Citations persist
- [ ] Audit results persist
- [ ] Location pages persist

---

## 21. Distribution Story Testing

### 21.1 Distribution Dashboard Testing

**Test Objective:** Verify the distribution dashboard displays key metrics and scheduled content.

#### Steps:

1. **Navigate to Distribution Dashboard**
   - Open http://localhost:3000/distribution
   - **Expected:** Dashboard loads with overview metrics

2. **Verify Dashboard Metrics**
   - Check Scheduled Posts count
   - Check Sent Newsletters count
   - Check Total Reach
   - Check Engagement Rate
   - **Expected:** All metrics display correctly

3. **Verify Upcoming Posts**
   - Check scheduled posts preview
   - **Expected:** Next scheduled posts display

4. **Verify Recent Activity**
   - Check recent publications
   - Check newsletter sends
   - **Expected:** Activity list displays

### 21.2 Social Account Connection Testing

**Test Objective:** Verify OAuth connection for social platforms.

#### Steps:

1. **Navigate to Social Accounts**
   - Open http://localhost:3000/distribution/social
   - **Expected:** Accounts page loads

2. **Connect LinkedIn**
   - Click "Connect LinkedIn"
   - Complete OAuth flow
   - **Expected:** LinkedIn account connected

3. **Connect Twitter/X**
   - Click "Connect Twitter"
   - Complete OAuth PKCE flow
   - **Expected:** Twitter account connected

4. **Connect Facebook**
   - Click "Connect Facebook"
   - Complete OAuth flow
   - Select Facebook Page
   - **Expected:** Facebook Page connected

5. **Connect Instagram**
   - Via Facebook Business connection
   - Select Instagram account
   - **Expected:** Instagram connected

6. **View Connected Accounts**
   - Check all connected accounts
   - **Expected:** Account list with status

7. **Disconnect Account**
   - Click "Disconnect" on an account
   - Confirm disconnection
   - **Expected:** Account removed

### 21.3 Social Post Creation Testing

**Test Objective:** Verify post creation and scheduling.

#### Steps:

1. **Navigate to Post Composer**
   - Open http://localhost:3000/distribution/posts
   - **Expected:** Composer loads

2. **Create New Post**
   - Click "Create Post"
   - Select platforms (LinkedIn, Twitter)
   - Write post content
   - **Expected:** Character counters show per platform

3. **Add Media**
   - Upload image
   - **Expected:** Image preview displays

4. **Add Link**
   - Add URL
   - **Expected:** Link preview generates

5. **Get Hashtag Suggestions**
   - Click "Suggest Hashtags"
   - **Expected:** AI suggests relevant hashtags

6. **View Optimal Times**
   - Check optimal posting times
   - **Expected:** Suggested times per platform

7. **Publish Now**
   - Click "Publish Now"
   - **Expected:** Post publishes to selected platforms

8. **Schedule Post**
   - Create new post
   - Select future date/time
   - Click "Schedule"
   - **Expected:** Post scheduled

### 21.4 Social Calendar Testing

**Test Objective:** Verify calendar view of scheduled content.

#### Steps:

1. **Navigate to Calendar**
   - Open http://localhost:3000/distribution/calendar
   - **Expected:** Calendar view loads

2. **View Monthly Calendar**
   - Check scheduled posts on dates
   - **Expected:** Posts show on scheduled dates

3. **View Weekly Calendar**
   - Switch to week view
   - **Expected:** Detailed time slots show

4. **Filter by Platform**
   - Select LinkedIn filter
   - **Expected:** Only LinkedIn posts show

5. **Click on Post**
   - Click scheduled post
   - **Expected:** Post details modal opens

6. **Reschedule Post**
   - Drag post to new date
   - **Expected:** Post reschedules

7. **Edit Scheduled Post**
   - Open post details
   - Edit content
   - Save changes
   - **Expected:** Post updates

### 21.5 Content Repurposing Testing

**Test Objective:** Verify AI content repurposing from blog to social.

#### Steps:

1. **Navigate to Repurposing**
   - Open http://localhost:3000/distribution/repurpose
   - **Expected:** Repurposing page loads

2. **Select Source Content**
   - Choose a blog article
   - **Expected:** Article content loads

3. **Generate Social Posts**
   - Click "Generate Social Posts"
   - **Expected:** AI generates platform-specific posts:
     - LinkedIn post
     - Twitter thread
     - Instagram caption
     - Quote graphics suggestions

4. **Review Generated Content**
   - Review each generated post
   - **Expected:** Platform-appropriate formatting

5. **Edit Generated Post**
   - Modify AI-generated content
   - **Expected:** Editing works

6. **Approve and Schedule**
   - Approve posts
   - Set schedule
   - **Expected:** Posts scheduled for publishing

### 21.6 Email Marketing Integration Testing

**Test Objective:** Verify email platform connections and list sync.

#### Steps:

1. **Navigate to Email Integration**
   - Click on Email Marketing section
   - **Expected:** Integration options display

2. **Connect Mailchimp**
   - Click "Connect Mailchimp"
   - Enter API key
   - **Expected:** Mailchimp connected

3. **Sync Subscriber Lists**
   - View available lists
   - Sync selected list
   - **Expected:** Subscribers sync

4. **Connect ConvertKit**
   - Click "Connect ConvertKit"
   - Enter API credentials
   - **Expected:** ConvertKit connected

5. **View Integrated Platforms**
   - Check connected platforms
   - View sync status
   - **Expected:** All platforms display

### 21.7 Newsletter Testing

**Test Objective:** Verify newsletter creation and sending.

#### Steps:

1. **Navigate to Newsletters**
   - Open http://localhost:3000/distribution/newsletters
   - **Expected:** Newsletter list displays

2. **Create New Newsletter**
   - Click "Create Newsletter"
   - Enter subject line
   - **Expected:** Newsletter builder opens

3. **Build Newsletter Content**
   - Use block-based builder
   - Add text blocks
   - Add image blocks
   - Add button blocks
   - **Expected:** Blocks add correctly

4. **Add Dynamic Content**
   - Insert subscriber name variable
   - **Expected:** {{firstName}} inserted

5. **Preview Newsletter**
   - Click "Preview"
   - **Expected:** Rendered preview displays

6. **Send Test Email**
   - Click "Send Test"
   - Enter test email
   - **Expected:** Test email received

7. **Select Recipients**
   - Choose subscriber list
   - **Expected:** Recipient count shows

8. **Send Newsletter**
   - Click "Send"
   - Confirm sending
   - **Expected:** Newsletter sends to list

9. **View Send Analytics**
   - Check delivery rate
   - Check open rate
   - Check click rate
   - **Expected:** Analytics display

### 21.8 Syndication Testing

**Test Objective:** Verify content syndication to external platforms.

#### Steps:

1. **Navigate to Syndication**
   - Open http://localhost:3000/distribution/syndication
   - **Expected:** Syndication page loads

2. **View Available Channels**
   - Check syndication channels
   - **Expected:** Medium, LinkedIn Articles, etc. display

3. **Connect Medium**
   - Click "Connect Medium"
   - Complete authorization
   - **Expected:** Medium connected

4. **Submit to Medium**
   - Select article
   - Click "Syndicate to Medium"
   - Configure canonical URL
   - **Expected:** Submission initiated

5. **Track Submission Status**
   - View pending submissions
   - Check status updates
   - **Expected:** Status shows (Pending/Published/Failed)

6. **View Published URL**
   - For completed syndication
   - **Expected:** External URL displays

### 21.9 Distribution Analytics Testing

**Test Objective:** Verify cross-platform analytics.

#### Steps:

1. **Navigate to Analytics**
   - Open http://localhost:3000/distribution/analytics
   - **Expected:** Analytics dashboard loads

2. **View Overall Metrics**
   - Check total impressions
   - Check total engagement
   - Check total reach
   - **Expected:** Aggregated metrics display

3. **View Per-Platform Metrics**
   - Check LinkedIn performance
   - Check Twitter performance
   - Check Facebook performance
   - **Expected:** Platform breakdown displays

4. **View Post Performance**
   - Select individual post
   - **Expected:** Detailed post metrics show

5. **View Growth Metrics**
   - Check follower growth
   - Check engagement trends
   - **Expected:** Trend charts render

6. **Export Analytics**
   - Click "Export"
   - **Expected:** CSV/PDF downloads

### 21.10 Distribution API Testing Commands

```bash
# Set your auth token
TOKEN="your-jwt-token"
ORG_ID="your-org-id"

# === DISTRIBUTION DASHBOARD ===

# Get dashboard overview
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/distribution/dashboard"

# === SOCIAL ACCOUNTS ===

# List connected accounts
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/social/accounts"

# Initiate OAuth connection
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/social/accounts/connect" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "platform": "LINKEDIN",
    "redirectUri": "http://localhost:3000/distribution/callback/linkedin"
  }'

# Complete OAuth callback
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/social/accounts/callback" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "platform": "LINKEDIN",
    "code": "oauth-code",
    "state": "state-value"
  }'

# Disconnect account
curl -X DELETE "http://localhost:8080/api/v1/organizations/$ORG_ID/social/accounts/{accountId}" \
  -H "Authorization: Bearer $TOKEN"

# === SOCIAL POSTS ===

# List posts
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/social/posts"

# Create and publish post
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/social/posts" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "platforms": ["LINKEDIN", "TWITTER"],
    "content": "Exciting news! Check out our latest blog post.",
    "link": "https://example.com/blog/post",
    "publishNow": true
  }'

# Schedule post
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/social/posts" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "platforms": ["LINKEDIN"],
    "content": "Scheduled post content",
    "scheduledAt": "2024-01-15T10:00:00Z"
  }'

# Get hashtag suggestions
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/social/hashtags/suggest" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"content": "Digital marketing trends for 2024"}'

# Get optimal posting times
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/social/accounts/{accountId}/optimal-times"

# Update post
curl -X PUT "http://localhost:8080/api/v1/organizations/$ORG_ID/social/posts/{postId}" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"content": "Updated post content"}'

# Delete post
curl -X DELETE "http://localhost:8080/api/v1/organizations/$ORG_ID/social/posts/{postId}" \
  -H "Authorization: Bearer $TOKEN"

# === CONTENT REPURPOSING ===

# Repurpose content
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/social/repurpose" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "sourceContentId": "article-uuid",
    "platforms": ["LINKEDIN", "TWITTER", "INSTAGRAM"]
  }'

# Get repurposed suggestions
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/social/repurpose/{contentId}/suggestions"

# Approve repurposed content
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/social/repurpose/{suggestionId}/approve" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"scheduledAt": "2024-01-15T10:00:00Z"}'

# === SOCIAL ANALYTICS ===

# Get overall analytics
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/social/analytics"

# Get platform-specific analytics
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/social/analytics?platform=LINKEDIN"

# Get post analytics
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/social/posts/{postId}/analytics"

# === EMAIL INTEGRATION ===

# List integrations
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/email-marketing/integrations"

# Connect Mailchimp
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/email-marketing/integrations" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "platform": "MAILCHIMP",
    "apiKey": "your-mailchimp-api-key"
  }'

# Sync subscriber lists
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/email-marketing/integrations/{intId}/sync" \
  -H "Authorization: Bearer $TOKEN"

# Get subscriber lists
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/email-marketing/integrations/{intId}/lists"

# === NEWSLETTERS ===

# List newsletters
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/newsletters"

# Create newsletter
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/newsletters" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "subject": "Weekly Newsletter",
    "preheader": "This weeks top stories",
    "content": [
      {"type": "text", "content": "Hello {{firstName}}!"},
      {"type": "image", "url": "https://example.com/image.jpg"},
      {"type": "button", "text": "Read More", "url": "https://example.com"}
    ]
  }'

# Preview newsletter
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/newsletters/{newsletterId}/preview"

# Send test email
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/newsletters/{newsletterId}/test" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"email": "test@example.com"}'

# Send newsletter
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/newsletters/{newsletterId}/send" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"listId": "subscriber-list-id"}'

# Get newsletter analytics
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/newsletters/{newsletterId}/analytics"

# === SYNDICATION ===

# List syndication channels
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/syndication/channels"

# Connect syndication channel
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/syndication/channels/connect" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "channel": "MEDIUM",
    "credentials": {"integrationToken": "medium-token"}
  }'

# Submit for syndication
curl -X POST "http://localhost:8080/api/v1/organizations/$ORG_ID/syndication/submit" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "contentId": "article-uuid",
    "channel": "MEDIUM",
    "canonicalUrl": "https://example.com/blog/article"
  }'

# Get syndication status
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/syndication/submissions"

# Get submission details
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/organizations/$ORG_ID/syndication/submissions/{submissionId}"
```

---

## 22. Distribution Test Checklist

### Dashboard
- [ ] Dashboard loads correctly
- [ ] Scheduled posts count accurate
- [ ] Sent newsletters count accurate
- [ ] Total reach displays
- [ ] Engagement rate displays
- [ ] Upcoming posts preview works
- [ ] Recent activity list displays
- [ ] Quick action buttons work

### Social Accounts
- [ ] Accounts page loads
- [ ] Can initiate LinkedIn OAuth
- [ ] LinkedIn OAuth completes
- [ ] Can initiate Twitter OAuth
- [ ] Twitter PKCE OAuth completes
- [ ] Can initiate Facebook OAuth
- [ ] Facebook OAuth completes
- [ ] Can select Facebook Page
- [ ] Can connect Instagram via Facebook
- [ ] Connected accounts list displays
- [ ] Account status shows correctly
- [ ] Can disconnect account
- [ ] Disconnect confirmation works
- [ ] Token refresh works automatically
- [ ] Token expiry warning shows

### Social Posts
- [ ] Post composer loads
- [ ] Can select multiple platforms
- [ ] Character counter works per platform
- [ ] Twitter 280 char limit enforced
- [ ] LinkedIn 3000 char limit enforced
- [ ] Can upload image
- [ ] Image preview displays
- [ ] Can add link
- [ ] Link preview generates
- [ ] Hashtag suggestions work
- [ ] Can add suggested hashtags
- [ ] Optimal times display
- [ ] Can publish immediately
- [ ] Post publishes to all platforms
- [ ] Can schedule post
- [ ] Scheduled time saves correctly
- [ ] Can edit scheduled post
- [ ] Can delete scheduled post
- [ ] Post status updates correctly

### Social Calendar
- [ ] Calendar loads correctly
- [ ] Monthly view works
- [ ] Weekly view works
- [ ] Daily view works
- [ ] Scheduled posts appear on dates
- [ ] Post preview on hover/click
- [ ] Can filter by platform
- [ ] Platform colors distinguish posts
- [ ] Can drag to reschedule
- [ ] Reschedule confirms
- [ ] Can click to edit post
- [ ] Today indicator shows

### Content Repurposing
- [ ] Repurposing page loads
- [ ] Can select source content
- [ ] Blog articles list displays
- [ ] Generate button works
- [ ] AI generates LinkedIn post
- [ ] AI generates Twitter thread
- [ ] AI generates Instagram caption
- [ ] Quote graphics suggested
- [ ] Platform formatting correct
- [ ] Can edit generated content
- [ ] Can reject suggestion
- [ ] Can approve suggestion
- [ ] Can schedule approved content
- [ ] Multiple platforms work together

### Hashtags & Optimal Times
- [ ] Hashtag suggestions load
- [ ] Suggestions relevant to content
- [ ] Can select/deselect hashtags
- [ ] Hashtags added to post
- [ ] Optimal times load per account
- [ ] Time suggestions based on engagement
- [ ] Can apply suggested time
- [ ] Historical data used

### Email Integration
- [ ] Integration options display
- [ ] Can connect Mailchimp
- [ ] Mailchimp API key validates
- [ ] Can connect ConvertKit
- [ ] ConvertKit connects
- [ ] Can connect ActiveCampaign
- [ ] ActiveCampaign connects
- [ ] Can connect Klaviyo
- [ ] Klaviyo connects
- [ ] Subscriber lists sync
- [ ] List subscriber counts accurate
- [ ] Can disconnect integration
- [ ] Sync status displays

### Newsletters
- [ ] Newsletter list loads
- [ ] Can create new newsletter
- [ ] Subject line field works
- [ ] Preheader field works
- [ ] Block builder loads
- [ ] Can add text block
- [ ] Can add image block
- [ ] Can add button block
- [ ] Can add divider block
- [ ] Can reorder blocks
- [ ] Can delete blocks
- [ ] Dynamic variables work
- [ ] {{firstName}} inserts correctly
- [ ] Preview renders correctly
- [ ] Mobile preview works
- [ ] Can send test email
- [ ] Test email received
- [ ] Can select recipient list
- [ ] Recipient count shows
- [ ] Can send newsletter
- [ ] Send confirmation displays
- [ ] Delivery status updates
- [ ] Open rate tracks
- [ ] Click rate tracks
- [ ] Unsubscribe rate tracks

### Syndication
- [ ] Syndication page loads
- [ ] Available channels display
- [ ] Medium channel shows
- [ ] LinkedIn Articles channel shows
- [ ] Can connect Medium
- [ ] Medium authorization works
- [ ] Can connect LinkedIn Articles
- [ ] Can select content for syndication
- [ ] Canonical URL configurable
- [ ] Can submit to channel
- [ ] Submission status tracks
- [ ] Pending status shows
- [ ] Published status shows
- [ ] Failed status shows with error
- [ ] Published URL displays
- [ ] Can retry failed submission
- [ ] Submission history displays

### Distribution Analytics
- [ ] Analytics page loads
- [ ] Overall impressions display
- [ ] Overall engagement displays
- [ ] Overall reach displays
- [ ] Platform breakdown works
- [ ] LinkedIn metrics accurate
- [ ] Twitter metrics accurate
- [ ] Facebook metrics accurate
- [ ] Instagram metrics accurate
- [ ] Per-post analytics available
- [ ] Post impressions show
- [ ] Post engagement shows
- [ ] Post clicks show
- [ ] Follower growth chart works
- [ ] Engagement trend chart works
- [ ] Date range filter works
- [ ] Can export analytics
- [ ] CSV export works
- [ ] PDF export works

### Error Handling
- [ ] Shows error when OAuth fails
- [ ] Shows error when post fails
- [ ] Shows error when scheduling fails
- [ ] Shows error when repurposing fails
- [ ] Shows error when newsletter send fails
- [ ] Shows error when syndication fails
- [ ] Rate limit errors handled
- [ ] Token expiry errors handled
- [ ] Loading states display
- [ ] Retry options available

### Data Persistence
- [ ] Connected accounts persist
- [ ] Tokens stored securely
- [ ] Scheduled posts persist
- [ ] Post history persists
- [ ] Repurposed content persists
- [ ] Newsletter drafts persist
- [ ] Send history persists
- [ ] Syndication submissions persist
- [ ] Analytics data persists

---

## 23. Reporting Story Testing

### 23.1 Analytics Dashboard Testing

**Test Objective:** Verify the analytics dashboard displays comprehensive metrics and health scores.

#### Test Case: View Dashboard

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to /analytics | Dashboard page loads |
| 2 | View health score widget | Overall health score (0-100) displayed |
| 3 | Check traffic metrics | Visitors, page views, bounce rate visible |
| 4 | Check SEO metrics | Indexed pages, avg position, keywords visible |
| 5 | Check content metrics | Articles published, views, engagement visible |
| 6 | Check lead metrics | Total leads, conversions, pipeline value visible |
| 7 | View time series chart | Historical data trends displayed |

#### Test Case: Refresh Dashboard

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Refresh" button | Loading indicator appears |
| 2 | Wait for refresh | Dashboard updates with fresh data |
| 3 | Verify timestamp | "Last updated" time changes |

### 23.2 Goals Testing

#### Test Case: Create Goal

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to /analytics/goals | Goals page loads |
| 2 | Click "New Goal" | Goal creation form opens |
| 3 | Enter goal name: "Increase Traffic" | Name entered |
| 4 | Select type: TRAFFIC | Type selected |
| 5 | Set target: 10000 | Target value set |
| 6 | Set target date | Date selected |
| 7 | Click "Create" | Goal created successfully |

#### Test Case: Track Goal Progress

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Select existing goal | Goal details open |
| 2 | Click "Update Progress" | Progress form opens |
| 3 | Enter current value | Value entered |
| 4 | Add note | Note saved |
| 5 | View progress chart | Historical progress displayed |
| 6 | Check status | ON_TRACK/AT_RISK/BEHIND shown |

#### Test Case: Pause/Resume Goal

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Select active goal | Goal details open |
| 2 | Click "Pause" | Confirmation dialog |
| 3 | Confirm pause | Goal status changes to PAUSED |
| 4 | Click "Resume" | Goal resumes tracking |

### 23.3 Reports Testing

#### Test Case: Generate Report

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to /analytics/reports | Reports page loads |
| 2 | Click "Generate Report" | Report options open |
| 3 | Select report type: WEEKLY | Type selected |
| 4 | Select format: PDF | Format selected |
| 5 | Select date range | Range set |
| 6 | Click "Generate" | Report generation starts |
| 7 | Wait for completion | Download link appears |

#### Test Case: Schedule Report

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Schedule Report" | Schedule form opens |
| 2 | Select report template | Template selected |
| 3 | Set frequency: WEEKLY | Frequency set |
| 4 | Add recipients | Email addresses added |
| 5 | Click "Save Schedule" | Schedule created |

### 23.4 Revenue Attribution Testing

#### Test Case: View Revenue Attribution

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to /analytics/revenue | Revenue page loads |
| 2 | View attribution table | Content-to-revenue mappings shown |
| 3 | Select attribution model | First-touch/Last-touch/Linear options |
| 4 | View revenue timeline | Time-based revenue chart |

#### Test Case: Record Attribution

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Record Revenue" | Attribution form opens |
| 2 | Select lead | Lead selected |
| 3 | Enter revenue amount | Amount entered |
| 4 | Select content source | Content attribution set |
| 5 | Click "Save" | Attribution recorded |

### 23.5 Transparency Log Testing

#### Test Case: View Transparency Log

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to /analytics/transparency | Log page loads |
| 2 | View logged actions | List of automated actions displayed |
| 3 | Filter by action type | Filtered results shown |
| 4 | Filter by date range | Date-filtered results |
| 5 | View action details | Full reasoning and outcome visible |

### 23.6 AI Insights Testing

#### Test Case: View AI Insights

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | View insights panel | AI-generated insights displayed |
| 2 | Check insight categories | SEO, Content, Traffic insights shown |
| 3 | Click "Refresh Insights" | New insights generated |
| 4 | Dismiss an insight | Insight removed from list |

### 23.7 API Testing Commands

```bash
# Get Dashboard
curl -X GET "http://localhost:8080/api/v1/organizations/11111111-1111-1111-1111-111111111111/analytics/dashboard" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222"

# Get Quick Dashboard (30 days)
curl -X GET "http://localhost:8080/api/v1/organizations/11111111-1111-1111-1111-111111111111/analytics/dashboard/quick" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222"

# Create Goal
curl -X POST "http://localhost:8080/api/v1/organizations/11111111-1111-1111-1111-111111111111/goals" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Increase Monthly Traffic",
    "goalType": "TRAFFIC",
    "targetValue": 10000,
    "targetDate": "2025-03-31"
  }'

# Get Goals
curl -X GET "http://localhost:8080/api/v1/organizations/11111111-1111-1111-1111-111111111111/goals" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222"

# Update Goal Progress
curl -X POST "http://localhost:8080/api/v1/organizations/11111111-1111-1111-1111-111111111111/goals/{goalId}/progress" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222" \
  -H "Content-Type: application/json" \
  -d '{
    "currentValue": 5000,
    "note": "Mid-month checkpoint"
  }'

# Generate Report
curl -X POST "http://localhost:8080/api/v1/organizations/11111111-1111-1111-1111-111111111111/reports/generate" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222" \
  -H "Content-Type: application/json" \
  -d '{
    "reportType": "WEEKLY",
    "format": "PDF",
    "startDate": "2025-01-01",
    "endDate": "2025-01-07"
  }'

# Get Transparency Log
curl -X GET "http://localhost:8080/api/v1/organizations/11111111-1111-1111-1111-111111111111/transparency-log" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222"

# Get AI Insights
curl -X GET "http://localhost:8080/api/v1/organizations/11111111-1111-1111-1111-111111111111/analytics/insights" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222"

# Get Health Score
curl -X GET "http://localhost:8080/api/v1/organizations/11111111-1111-1111-1111-111111111111/analytics/health-score" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222"
```

---

## 24. Reporting Test Checklist

### Dashboard
- [ ] Dashboard page loads at /analytics
- [ ] Health score displays (0-100)
- [ ] Traffic metrics section visible
- [ ] SEO metrics section visible
- [ ] Content metrics section visible
- [ ] Lead metrics section visible
- [ ] Time series chart renders
- [ ] Date range selector works
- [ ] Refresh button updates data
- [ ] Loading states display properly
- [ ] Quick dashboard loads fast (<2s)

### Goals
- [ ] Goals page loads at /analytics/goals
- [ ] Existing goals listed
- [ ] Can create new goal
- [ ] Goal types: TRAFFIC, LEADS, REVENUE, CONTENT, SEO
- [ ] Target value configurable
- [ ] Target date selectable
- [ ] Progress can be updated
- [ ] Progress chart displays
- [ ] Status indicators: ON_TRACK, AT_RISK, BEHIND
- [ ] Can pause goal
- [ ] Can resume goal
- [ ] Can delete goal
- [ ] Active goals filter works
- [ ] At-risk goals highlighted

### Reports
- [ ] Reports page loads at /analytics/reports
- [ ] Report templates available
- [ ] Can generate on-demand report
- [ ] PDF format works
- [ ] HTML format works
- [ ] CSV format works
- [ ] Report download works
- [ ] Can schedule recurring report
- [ ] Schedule frequencies: DAILY, WEEKLY, MONTHLY
- [ ] Can add email recipients
- [ ] Can pause scheduled report
- [ ] Can resume scheduled report
- [ ] Delivery history visible

### Revenue Attribution
- [ ] Revenue page loads at /analytics/revenue
- [ ] Attribution table displays
- [ ] First-touch model works
- [ ] Last-touch model works
- [ ] Linear model works
- [ ] Time-decay model works
- [ ] Can record new attribution
- [ ] Revenue by content visible
- [ ] Revenue by lead visible
- [ ] Revenue timeline chart works

### Transparency Log
- [ ] Transparency page loads at /analytics/transparency
- [ ] Automated actions logged
- [ ] Action reasoning displayed
- [ ] Outcome status shown
- [ ] Filter by action type works
- [ ] Filter by date range works
- [ ] Filter by outcome status works
- [ ] Can update outcome
- [ ] Pending outcomes highlighted

### AI Insights
- [ ] Insights panel displays
- [ ] Insight categories: SEO, Content, Traffic, Leads
- [ ] Can refresh insights
- [ ] Can dismiss insight
- [ ] Can act on insight
- [ ] Priority scoring visible
- [ ] Expiration handled

### Error Handling
- [ ] Loading states display
- [ ] Error messages show
- [ ] Retry options available
- [ ] Empty states handled

---

## 25. AI-Assistant Story Testing

### 25.1 Chat Interface Testing

**Test Objective:** Verify the AI assistant chat interface works with streaming responses.

#### Test Case: Send Chat Message

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to /assistant | Chat interface loads |
| 2 | Type message in input | Message text entered |
| 3 | Press Enter or click Send | Message appears in chat |
| 4 | Observe streaming response | AI response streams in real-time |
| 5 | Response completes | Full response displayed with markdown |

#### Test Case: Streaming Response

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Send complex question | Request sent |
| 2 | Observe response | Text appears word-by-word |
| 3 | Wait for completion | Stop streaming indicator |
| 4 | View formatted response | Markdown renders properly |

### 25.2 Conversation Management Testing

#### Test Case: View Conversation History

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to /assistant/history | History page loads |
| 2 | View conversation list | Previous conversations shown |
| 3 | Click on conversation | Full conversation loads |
| 4 | Search conversations | Filtered results displayed |

#### Test Case: Star Conversation

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Select conversation | Conversation details open |
| 2 | Click star icon | Conversation starred |
| 3 | Filter by starred | Starred conversations shown |
| 4 | Unstar conversation | Star removed |

#### Test Case: Archive Conversation

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Select conversation | Conversation details open |
| 2 | Click archive button | Confirmation dialog |
| 3 | Confirm archive | Conversation archived |
| 4 | View archived | Archived list shows conversation |

#### Test Case: Delete Conversation

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Select conversation | Conversation details open |
| 2 | Click delete button | Confirmation dialog |
| 3 | Confirm deletion | Conversation removed |

### 25.3 Action Confirmation Testing

#### Test Case: View Pending Actions

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | AI suggests an action | Action request displayed |
| 2 | View action details | Risk level, description shown |
| 3 | See confirmation button | Confirm/Cancel buttons visible |

#### Test Case: Confirm Action

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | View pending action | Action details displayed |
| 2 | Click "Confirm" | Confirmation dialog |
| 3 | Confirm execution | Action executes |
| 4 | View result | Action result displayed |

#### Test Case: Cancel Action

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | View pending action | Action details displayed |
| 2 | Click "Cancel" | Confirmation dialog |
| 3 | Confirm cancellation | Action cancelled |
| 4 | Status updated | Action marked as cancelled |

### 25.4 Proactive Suggestions Testing

#### Test Case: View Suggestions

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open suggestions panel | Suggestions displayed |
| 2 | View suggestion types | Insight, Recommendation, Alert shown |
| 3 | Check categories | SEO, Content, Leads, Traffic |
| 4 | View priority scores | High priority items highlighted |

#### Test Case: Act on Suggestion

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Select suggestion | Details displayed |
| 2 | Click "Act" | Confirmation dialog |
| 3 | Confirm action | Suggestion marked as acted |
| 4 | Status updated | Suggestion removed from pending |

#### Test Case: Dismiss Suggestion

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Select suggestion | Details displayed |
| 2 | Click "Dismiss" | Dismiss dialog |
| 3 | Optionally add reason | Reason saved |
| 4 | Confirm dismiss | Suggestion removed |

### 25.5 Context Memory Testing

#### Test Case: Add Context

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to context settings | Context panel opens |
| 2 | Click "Add Context" | Context form opens |
| 3 | Enter context type: business_info | Type selected |
| 4 | Enter key-value data | Data entered |
| 5 | Save context | Context saved |

#### Test Case: View Context

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Open context panel | Active contexts listed |
| 2 | View context details | Key, value, source shown |
| 3 | Check confidence score | Score displayed |
| 4 | Check expiration | Expiry date if set |

#### Test Case: Delete Context

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Select context entry | Context details open |
| 2 | Click delete | Confirmation dialog |
| 3 | Confirm deletion | Context removed |

### 25.6 User Preferences Testing

#### Test Case: View Preferences

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to /assistant/settings | Settings page loads |
| 2 | View response style | Current style shown |
| 3 | View tone setting | Current tone shown |
| 4 | View auto-confirm setting | Current setting shown |

#### Test Case: Update Preferences

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Change response style | Style updated |
| 2 | Change tone | Tone updated |
| 3 | Toggle auto-confirm | Setting toggled |
| 4 | Save preferences | Changes saved |
| 5 | AI responses reflect changes | New style applied |

### 25.7 Feedback Testing

#### Test Case: Submit Feedback

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | View AI response | Response displayed |
| 2 | Click thumbs up/down | Feedback registered |
| 3 | Optionally add comment | Comment saved |
| 4 | Submit feedback | Confirmation shown |

### 25.8 API Testing Commands

```bash
# Send Chat Message (Non-streaming)
curl -X POST "http://localhost:8080/api/v1/organizations/11111111-1111-1111-1111-111111111111/assistant/chat" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222" \
  -H "Content-Type: application/json" \
  -d '{
    "message": "What are my top performing articles this month?",
    "conversationId": null
  }'

# Get Conversations
curl -X GET "http://localhost:8080/api/v1/organizations/11111111-1111-1111-1111-111111111111/assistant/conversations" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222"

# Get Conversation with Messages
curl -X GET "http://localhost:8080/api/v1/organizations/11111111-1111-1111-1111-111111111111/assistant/conversations/{conversationId}" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222"

# Star Conversation
curl -X POST "http://localhost:8080/api/v1/organizations/11111111-1111-1111-1111-111111111111/assistant/conversations/{conversationId}/star" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222"

# Get Pending Actions
curl -X GET "http://localhost:8080/api/v1/organizations/11111111-1111-1111-1111-111111111111/assistant/actions/pending" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222"

# Confirm Action
curl -X POST "http://localhost:8080/api/v1/organizations/11111111-1111-1111-1111-111111111111/assistant/actions/{actionId}/confirm" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222"

# Get Suggestions
curl -X GET "http://localhost:8080/api/v1/organizations/11111111-1111-1111-1111-111111111111/assistant/suggestions" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222"

# Get High-Priority Alerts
curl -X GET "http://localhost:8080/api/v1/organizations/11111111-1111-1111-1111-111111111111/assistant/suggestions/alerts" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222"

# Get Context
curl -X GET "http://localhost:8080/api/v1/organizations/11111111-1111-1111-1111-111111111111/assistant/context" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222"

# Add Context
curl -X POST "http://localhost:8080/api/v1/organizations/11111111-1111-1111-1111-111111111111/assistant/context" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222" \
  -H "Content-Type: application/json" \
  -d '{
    "contextType": "business_info",
    "key": "industry",
    "value": "SaaS Technology",
    "confidence": 1.0
  }'

# Get Preferences
curl -X GET "http://localhost:8080/api/v1/organizations/11111111-1111-1111-1111-111111111111/assistant/preferences" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222"

# Update Preferences
curl -X PUT "http://localhost:8080/api/v1/organizations/11111111-1111-1111-1111-111111111111/assistant/preferences" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222" \
  -H "Content-Type: application/json" \
  -d '{
    "responseStyle": "detailed",
    "tone": "professional",
    "autoConfirmLowRisk": true
  }'

# Submit Feedback
curl -X POST "http://localhost:8080/api/v1/organizations/11111111-1111-1111-1111-111111111111/assistant/feedback" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222" \
  -H "Content-Type: application/json" \
  -d '{
    "messageId": "{messageId}",
    "feedbackType": "helpful",
    "rating": 5,
    "comment": "Very helpful response!"
  }'
```

---

## 26. AI-Assistant Test Checklist

### Chat Interface
- [ ] Chat page loads at /assistant
- [ ] Message input field visible
- [ ] Can type message
- [ ] Send button works
- [ ] Enter key sends message
- [ ] User message displays
- [ ] AI response streams
- [ ] Streaming indicator visible
- [ ] Response completes
- [ ] Markdown renders properly
- [ ] Code blocks formatted
- [ ] Links clickable
- [ ] Loading state displays

### Conversations
- [ ] History page loads at /assistant/history
- [ ] Conversation list displays
- [ ] Can select conversation
- [ ] Full messages load
- [ ] Search conversations works
- [ ] Can star conversation
- [ ] Can unstar conversation
- [ ] Can archive conversation
- [ ] Can delete conversation
- [ ] Archived filter works
- [ ] Starred filter works
- [ ] Conversation title auto-generated

### Actions
- [ ] Pending actions visible
- [ ] Action details display
- [ ] Risk level shown (low, medium, high)
- [ ] Can confirm action
- [ ] Confirmation requires approval
- [ ] Can cancel action
- [ ] Action result displayed
- [ ] Action history tracked
- [ ] Failed actions show error
- [ ] Execution time recorded

### Suggestions
- [ ] Suggestions panel visible
- [ ] Suggestion types: insight, recommendation, alert, reminder
- [ ] Categories: seo, content, leads, traffic, competitor
- [ ] Priority scoring works
- [ ] Can act on suggestion
- [ ] Can dismiss suggestion
- [ ] Dismiss reason saved
- [ ] Expired suggestions removed
- [ ] High-priority alerts highlighted

### Context Memory
- [ ] Context panel accessible
- [ ] Active contexts listed
- [ ] Context types: business_info, preference, decision, outcome
- [ ] Can add context
- [ ] Context key-value stored
- [ ] Confidence score displayed
- [ ] Source tracked (user_stated, inferred, feedback)
- [ ] Can delete context
- [ ] Expiration honored

### Preferences
- [ ] Settings page loads at /assistant/settings
- [ ] Response style options: concise, balanced, detailed
- [ ] Tone options: casual, professional, formal
- [ ] Auto-confirm low-risk toggle
- [ ] Show token usage toggle
- [ ] Preferred metrics configurable
- [ ] Can save preferences
- [ ] Can reset to defaults
- [ ] Changes apply to responses

### Feedback
- [ ] Can rate response (1-5)
- [ ] Thumbs up/down works
- [ ] Can add comment
- [ ] Feedback types: helpful, not_helpful, incorrect, suggestion
- [ ] Can provide correction
- [ ] Feedback stats visible

### Error Handling
- [ ] API errors display
- [ ] Rate limit handled
- [ ] Token limit handled
- [ ] Network errors handled
- [ ] Retry options available
- [ ] Streaming reconnection works

---

## 27. Integration Story Testing

### 27.1 Integration Catalog Testing

**Test Objective:** Verify the integration catalog displays available integrations and connection status.

#### Test Case: View Integration Catalog

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to /integrations | Catalog page loads |
| 2 | View available integrations | List of integrations shown |
| 3 | Filter by category | Filtered results displayed |
| 4 | Search integrations | Search results shown |
| 5 | View connection status | Connected/Not connected indicated |

#### Test Case: View Integration Details

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click on integration | Details modal opens |
| 2 | View description | Integration description shown |
| 3 | View features | Supported features listed |
| 4 | View requirements | OAuth/API key requirements shown |

### 27.2 OAuth Connection Testing

#### Test Case: Connect via OAuth

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Connect" on OAuth integration | OAuth flow initiates |
| 2 | Redirect to provider | Provider login page loads |
| 3 | Authorize access | Permission granted |
| 4 | Callback received | Redirect back to app |
| 5 | Connection confirmed | Integration shows as connected |

#### Test Case: Disconnect Integration

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Select connected integration | Integration details open |
| 2 | Click "Disconnect" | Confirmation dialog |
| 3 | Confirm disconnection | Integration disconnected |
| 4 | Credentials removed | OAuth tokens deleted |

### 27.3 API Key Connection Testing

#### Test Case: Connect via API Key

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Connect" on API key integration | API key form opens |
| 2 | Enter API key | Key entered |
| 3 | Click "Connect" | Validation starts |
| 4 | Connection verified | Integration shows as connected |

### 27.4 API Keys Management Testing

#### Test Case: Create API Key

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to /integrations/api-keys | API keys page loads |
| 2 | Click "Create API Key" | Key creation form opens |
| 3 | Enter key name | Name entered |
| 4 | Select scopes | Permissions selected |
| 5 | Set expiration (optional) | Expiry date set |
| 6 | Click "Create" | API key generated |
| 7 | Copy key value | Key displayed once |

#### Test Case: Rotate API Key

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Select existing API key | Key details open |
| 2 | Click "Rotate" | Confirmation dialog |
| 3 | Confirm rotation | New key generated |
| 4 | Old key invalidated | Previous key no longer works |

#### Test Case: Revoke API Key

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Select API key | Key details open |
| 2 | Click "Revoke" | Confirmation dialog |
| 3 | Confirm revocation | Key revoked |
| 4 | Key status updated | Shows as revoked |

#### Test Case: View API Key Usage

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Select API key | Key details open |
| 2 | Click "View Usage" | Usage stats displayed |
| 3 | View request count | Total requests shown |
| 4 | View last used | Timestamp displayed |

### 27.5 Webhook Management Testing

#### Test Case: Create Webhook

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to /integrations/webhooks | Webhooks page loads |
| 2 | Click "Create Webhook" | Creation form opens |
| 3 | Enter webhook name | Name entered |
| 4 | Enter endpoint URL | URL entered |
| 5 | Select events | Event types selected |
| 6 | Click "Create" | Webhook created |

#### Test Case: Test Webhook

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Select webhook | Webhook details open |
| 2 | Click "Send Test" | Test event sent |
| 3 | View delivery status | Success/failure shown |
| 4 | View response | Response body displayed |

#### Test Case: View Webhook Logs

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Select webhook | Webhook details open |
| 2 | Click "View Logs" | Delivery logs displayed |
| 3 | View delivery details | Payload, status, response shown |
| 4 | Filter by status | Filtered results |

### 27.6 Import/Export Testing

#### Test Case: Import Data

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Navigate to /integrations/data | Import/Export page loads |
| 2 | Click "Import" | Import form opens |
| 3 | Select data type: LEADS | Type selected |
| 4 | Upload CSV file | File uploaded |
| 5 | Map fields | Field mapping shown |
| 6 | Start import | Import job starts |
| 7 | View progress | Progress bar updates |
| 8 | Import completes | Success message shown |

#### Test Case: Export Data

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Click "Export" | Export form opens |
| 2 | Select data type | Type selected |
| 3 | Select format: CSV | Format selected |
| 4 | Apply filters (optional) | Filters applied |
| 5 | Start export | Export job starts |
| 6 | Export completes | Download link appears |
| 7 | Download file | File downloads |

### 27.7 Sync Management Testing

#### Test Case: Trigger Sync

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Select connected integration | Integration details open |
| 2 | Click "Sync Now" | Sync initiates |
| 3 | View sync status | Progress displayed |
| 4 | Sync completes | Success message shown |

#### Test Case: View Sync Logs

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Select integration | Details open |
| 2 | View sync history | Previous syncs listed |
| 3 | View sync details | Records processed, errors shown |

### 27.8 API Testing Commands

```bash
# Get Integration Catalog
curl -X GET "http://localhost:8080/api/v1/integrations" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222" \
  -H "X-Org-Id: 11111111-1111-1111-1111-111111111111"

# Get Connected Integrations
curl -X GET "http://localhost:8080/api/v1/integrations/connected" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222" \
  -H "X-Org-Id: 11111111-1111-1111-1111-111111111111"

# Initiate OAuth Connection
curl -X POST "http://localhost:8080/api/v1/integrations/hubspot/connect" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222" \
  -H "X-Org-Id: 11111111-1111-1111-1111-111111111111" \
  -H "Content-Type: application/json" \
  -d '{
    "redirectUrl": "http://localhost:3000/integrations/callback"
  }'

# Connect via API Key
curl -X POST "http://localhost:8080/api/v1/integrations/mailchimp/connect-api-key" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222" \
  -H "X-Org-Id: 11111111-1111-1111-1111-111111111111" \
  -H "Content-Type: application/json" \
  -d '{
    "apiKey": "your-api-key-here"
  }'

# Create API Key
curl -X POST "http://localhost:8080/api/v1/api-keys" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222" \
  -H "X-Org-Id: 11111111-1111-1111-1111-111111111111" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Production API Key",
    "scopes": ["read:leads", "write:leads", "read:content"],
    "expiresAt": "2025-12-31T23:59:59Z"
  }'

# Get API Keys
curl -X GET "http://localhost:8080/api/v1/api-keys" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222" \
  -H "X-Org-Id: 11111111-1111-1111-1111-111111111111"

# Rotate API Key
curl -X POST "http://localhost:8080/api/v1/api-keys/{keyId}/rotate" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222" \
  -H "X-Org-Id: 11111111-1111-1111-1111-111111111111"

# Create Webhook
curl -X POST "http://localhost:8080/api/v1/webhooks" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222" \
  -H "X-Org-Id: 11111111-1111-1111-1111-111111111111" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Lead Created Webhook",
    "url": "https://your-endpoint.com/webhook",
    "events": ["lead.created", "lead.updated"],
    "secret": "your-webhook-secret"
  }'

# Send Test Webhook
curl -X POST "http://localhost:8080/api/v1/webhooks/{webhookId}/test" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222" \
  -H "X-Org-Id: 11111111-1111-1111-1111-111111111111"

# Get Webhook Delivery Logs
curl -X GET "http://localhost:8080/api/v1/webhooks/{webhookId}/logs" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222" \
  -H "X-Org-Id: 11111111-1111-1111-1111-111111111111"

# Start Import
curl -X POST "http://localhost:8080/api/v1/import/leads" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222" \
  -H "X-Org-Id: 11111111-1111-1111-1111-111111111111" \
  -F "file=@leads.csv" \
  -F "mapping={\"email\":\"email\",\"name\":\"fullName\"}"

# Get Import Job Status
curl -X GET "http://localhost:8080/api/v1/import/jobs/{jobId}" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222" \
  -H "X-Org-Id: 11111111-1111-1111-1111-111111111111"

# Start Export
curl -X POST "http://localhost:8080/api/v1/export/leads" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222" \
  -H "X-Org-Id: 11111111-1111-1111-1111-111111111111" \
  -H "Content-Type: application/json" \
  -d '{
    "format": "CSV",
    "filters": {"status": "QUALIFIED"}
  }'

# Trigger Sync
curl -X POST "http://localhost:8080/api/v1/integrations/{integrationId}/sync" \
  -H "X-User-Id: 22222222-2222-2222-2222-222222222222" \
  -H "X-Org-Id: 11111111-1111-1111-1111-111111111111"
```

---

## 28. Integration Test Checklist

### Integration Catalog
- [ ] Catalog page loads at /integrations
- [ ] Available integrations listed
- [ ] Connection status shown
- [ ] Category filter works
- [ ] Search works
- [ ] Integration details viewable
- [ ] Features/requirements listed

### OAuth Connections
- [ ] Can initiate OAuth flow
- [ ] Redirect to provider works
- [ ] Callback handled correctly
- [ ] Connection status updates
- [ ] Can disconnect integration
- [ ] Tokens securely stored
- [ ] Token refresh works
- [ ] Re-authorization handled

### API Key Connections
- [ ] Can connect via API key
- [ ] Key validation works
- [ ] Invalid key rejected
- [ ] Connection established
- [ ] Can disconnect

### API Keys Management
- [ ] API keys page loads at /integrations/api-keys
- [ ] Existing keys listed
- [ ] Can create new key
- [ ] Key name required
- [ ] Scopes configurable
- [ ] Expiration optional
- [ ] Key displayed once on creation
- [ ] Can rotate key
- [ ] Old key invalidated on rotation
- [ ] Can revoke key
- [ ] Can delete key
- [ ] Usage statistics visible
- [ ] Last used timestamp shown
- [ ] Rate limits displayed

### Webhooks
- [ ] Webhooks page loads at /integrations/webhooks
- [ ] Existing webhooks listed
- [ ] Can create webhook
- [ ] Name required
- [ ] URL required
- [ ] Events selectable
- [ ] Secret configurable
- [ ] Can update webhook
- [ ] Can delete webhook
- [ ] Can send test event
- [ ] Test result displayed
- [ ] Delivery logs viewable
- [ ] Retry configuration works
- [ ] Failed deliveries tracked

### Data Import
- [ ] Import page loads at /integrations/data
- [ ] Import types: LEADS, CONTENT, etc.
- [ ] File upload works
- [ ] CSV format supported
- [ ] Field mapping shown
- [ ] Can preview data
- [ ] Import job starts
- [ ] Progress tracking works
- [ ] Success count shown
- [ ] Failed records logged
- [ ] Can cancel import
- [ ] Import history viewable

### Data Export
- [ ] Export form accessible
- [ ] Export types available
- [ ] Format options: CSV, JSON, XLSX
- [ ] Filters applicable
- [ ] Fields selectable
- [ ] Export job starts
- [ ] Progress tracking works
- [ ] Download link generated
- [ ] File downloads correctly
- [ ] Export history viewable

### Sync Management
- [ ] Can trigger manual sync
- [ ] Sync progress displayed
- [ ] Sync status updates
- [ ] Records processed count
- [ ] Error details shown
- [ ] Sync logs accessible
- [ ] Last sync timestamp shown
- [ ] Scheduled sync configurable

### Error Handling
- [ ] OAuth failures handled
- [ ] API key validation errors shown
- [ ] Webhook delivery failures logged
- [ ] Import errors detailed
- [ ] Export errors handled
- [ ] Sync failures reported
- [ ] Retry options available
- [ ] Rate limits respected

---

## 29. External Integration Story Testing (MOD-17)

This section covers testing for external website integration including CMS connections (WordPress, Wix, Shopify), external SEO audits, influencer toolkit, and embed forms.

### 29.1 External Site Registration

**Test Objective:** Verify external websites can be registered and CMS auto-detected.

**Prerequisites:**
- User logged in with organization
- Backend running on localhost:8080
- Frontend running on localhost:3000

**Test Steps:**

1. **Navigate to Sites Dashboard**
   - Open http://localhost:3000/sites
   - Expected: Unified sites dashboard loads with filter tabs [All Sites] [Growlyt] [External]

2. **Register External WordPress Site**
   ```
   Click [+ Add Site] dropdown > [External Website]
   Site URL: https://demo.wp-api.org (or test WordPress site)
   Site Name: My WordPress Blog
   Site Type: WordPress
   ```
   - Expected: CMS auto-detection runs
   - Expected: WordPress version detected
   - Expected: Site appears in dashboard with [WP] badge

3. **Verify CMS Detection Response**
   ```json
   {
     "detectedCms": "wordpress",
     "version": "6.x",
     "apiEndpoint": "https://demo.wp-api.org/wp-json/wp/v2",
     "capabilities": {
       "restApi": true,
       "applicationPasswords": true
     }
   }
   ```

**UI Screen:**
```
+------------------------------------------------------------------+
| Sites                                    [+ Add Site v]           |
+------------------------------------------------------------------+
| [All Sites (3)] [Growlyt Hosted (2)] [External (1)]               |
+------------------------------------------------------------------+
| +---------------------------+ +---------------------------+        |
| | [G] My Growlyt Site       | | [WP] My WordPress Blog    |        |
| | mysite.growlyt.site       | | myblog.com                |        |
| | SEO: 85/100 | 12 Leads    | | CMS: Not Connected        |        |
| | [Edit] [Preview]          | | [Connect CMS] [Audit]     |        |
| +---------------------------+ +---------------------------+        |
+------------------------------------------------------------------+
```

---

### 29.2 WordPress CMS Connection

**Test Objective:** Verify WordPress Application Password connection.

**Prerequisites:**
- External WordPress site registered
- Access to WordPress admin panel for application password creation

**WordPress Configuration Steps:**
1. Log into WordPress Admin (https://yoursite.com/wp-admin)
2. Go to Users > Profile
3. Scroll to "Application Passwords" section
4. Enter Application Name: `Growlyt`
5. Click "Add New Application Password"
6. Copy the generated password (format: `xxxx xxxx xxxx xxxx xxxx xxxx`)

**Test Steps:**

1. **Initiate CMS Connection**
   ```
   From site card, click [Connect CMS]
   Connection Method: Application Password (Recommended)
   Username: [your-wordpress-username]
   Application Password: [paste-generated-password]
   ```

2. **Test Connection**
   - Click [Test Connection]
   - Expected: "Connection successful" message
   - Expected: Capabilities displayed (Posts, Pages, Media, Categories)

3. **Complete Connection**
   - Click [Connect]
   - Expected: Site card shows "CMS: Connected"
   - Expected: [Publish] action becomes available

**UI Screen - CMS Connection Manager:**
```
+------------------------------------------------------------------+
| Connect CMS - myblog.com                                          |
+------------------------------------------------------------------+
| Select Connection Method:                                          |
| +------------------------+ +------------------------+             |
| | [WP Icon]              | | [Key Icon]             |             |
| | Application Password   | | REST API Key           |             |
| | (Recommended)          | | For custom setups      |             |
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
| Password: [________________________]                               |
|                                                                    |
| [Test Connection]                               [Cancel] [Connect] |
+------------------------------------------------------------------+
```

---

### 29.3 External SEO Audit

**Test Objective:** Verify SEO auditing works for external websites.

**Test Steps:**

1. **Start SEO Audit**
   - Navigate to http://localhost:3000/seo
   - Use Site Selector dropdown, select external site
   - Click [Run New Audit]

2. **Configure Audit Options**
   ```
   Audit Type: Full Audit
   Max Pages: 100
   Respect robots.txt: Yes
   Check Performance: Yes
   Check Mobile: Yes
   Check Accessibility: Yes
   ```

3. **Monitor Progress**
   - Expected: Progress bar shows pages discovered/crawled
   - Expected: Current URL being crawled displayed
   - Expected: Estimated time remaining shown

4. **Review Results**
   - Expected: Overall score (0-100)
   - Expected: Score breakdown (Technical, Content, Performance, Mobile, Security, Accessibility)
   - Expected: Issues by severity (Critical, High, Medium, Low)
   - Expected: Top issues with recommendations

**UI Screen - SEO Audit Results:**
```
+------------------------------------------------------------------+
| SEO Dashboard                Site: [My WordPress Blog v]          |
+------------------------------------------------------------------+
| Overall Score: 72/100                           [Run New Audit]   |
+------------------------------------------------------------------+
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
| Issues: Critical: 2 | High: 8 | Medium: 32 | Low: 25              |
+------------------------------------------------------------------+
```

---

### 29.4 Publish Content to WordPress

**Test Objective:** Verify content can be published to connected WordPress site.

**Test Steps:**

1. **Create/Select Content**
   - Navigate to http://localhost:3000/content
   - Create or select an existing article

2. **Publish to External CMS**
   - Click [Publish] > [Publish to External CMS]
   - Select connected WordPress site
   - Configure publish options:
   ```
   Status: Publish (or Draft)
   Categories: [Select from synced categories]
   Tags: [Enter tags]
   Featured Image: [Upload or use existing]
   Slug: [auto-generated from title]
   ```

3. **Verify Publication**
   - Expected: "Publishing..." status
   - Expected: "Published successfully" message
   - Expected: Link to published post on WordPress

4. **Check on WordPress**
   - Visit WordPress site
   - Expected: Article appears with correct title, content, categories, tags
   - Expected: Featured image attached

---

### 29.5 Wix/Shopify OAuth Connection

**Test Objective:** Verify OAuth flows for Wix and Shopify.

**Wix OAuth Configuration:**
1. Create Wix Developer App at https://dev.wix.com/
2. Configure OAuth Redirect URL: `http://localhost:8080/api/v1/organizations/{orgId}/external/cms/{siteId}/oauth/callback`
3. Note App ID and App Secret Key

**Shopify OAuth Configuration:**
1. Create Shopify App at https://partners.shopify.com/
2. Configure App URL and Redirect URLs
3. Note API Key and API Secret

**Test Steps:**

1. **Initiate Wix Connection**
   - Register Wix site as external site
   - Click [Connect CMS]
   - Select OAuth 2.0

2. **Complete OAuth Flow**
   - Expected: Redirect to Wix authorization page
   - Authorize Growlyt access
   - Expected: Redirect back to Growlyt
   - Expected: Connection status shows "Connected"

---

### 29.6 API Testing Commands

```bash
# Register External Site
curl -X POST "http://localhost:8080/api/v1/organizations/{orgId}/external/sites" \
  -H "Content-Type: application/json" \
  -H "X-User-Id: {userId}" \
  -H "X-Org-Id: {orgId}" \
  -d '{
    "name": "My WordPress Blog",
    "siteUrl": "https://myblog.com",
    "siteType": "WORDPRESS"
  }'

# Detect CMS
curl -X POST "http://localhost:8080/api/v1/organizations/{orgId}/external/sites/{siteId}/detect" \
  -H "X-User-Id: {userId}" \
  -H "X-Org-Id: {orgId}"

# Connect WordPress CMS
curl -X POST "http://localhost:8080/api/v1/organizations/{orgId}/external/cms/{siteId}/connect" \
  -H "Content-Type: application/json" \
  -H "X-User-Id: {userId}" \
  -H "X-Org-Id: {orgId}" \
  -d '{
    "authType": "APPLICATION_PASSWORD",
    "credentials": {
      "username": "admin",
      "applicationPassword": "xxxx xxxx xxxx xxxx xxxx xxxx"
    }
  }'

# Test CMS Connection
curl -X POST "http://localhost:8080/api/v1/organizations/{orgId}/external/cms/{siteId}/verify" \
  -H "X-User-Id: {userId}" \
  -H "X-Org-Id: {orgId}"

# Start External SEO Audit
curl -X POST "http://localhost:8080/api/v1/organizations/{orgId}/external/seo/audit" \
  -H "Content-Type: application/json" \
  -H "X-User-Id: {userId}" \
  -H "X-Org-Id: {orgId}" \
  -d '{
    "externalSiteId": "{siteId}",
    "auditType": "FULL",
    "options": {
      "maxPages": 100,
      "respectRobotsTxt": true,
      "checkPerformance": true
    }
  }'

# Get Audit Results
curl -X GET "http://localhost:8080/api/v1/organizations/{orgId}/external/seo/audit/{auditId}" \
  -H "X-User-Id: {userId}" \
  -H "X-Org-Id: {orgId}"

# Publish to WordPress
curl -X POST "http://localhost:8080/api/v1/organizations/{orgId}/external/publish" \
  -H "Content-Type: application/json" \
  -H "X-User-Id: {userId}" \
  -H "X-Org-Id: {orgId}" \
  -d '{
    "externalSiteId": "{siteId}",
    "articleId": "{articleId}",
    "publishOptions": {
      "status": "publish",
      "categories": ["Blog"],
      "tags": ["SEO", "Marketing"]
    }
  }'
```

---

## 30. Influencer Toolkit Testing

### 30.1 Influencer Profile Setup

**Test Steps:**

1. **Access Influencer Toolkit**
   - Navigate to http://localhost:3000/influencer
   - Expected: Profile setup wizard if first time

2. **Configure Profile**
   ```
   Display Name: Your Creator Name
   Niche: Marketing
   Sub-niches: Social Media, Content Creation
   Primary Platform: Instagram
   ```

3. **Connect Social Accounts**
   - Connect extended platforms: YouTube, TikTok, Pinterest
   - Expected: OAuth flows complete successfully
   - Expected: Follower counts sync

**UI Screen - Influencer Dashboard:**
```
+------------------------------------------------------------------+
| Influencer Toolkit                                                 |
+------------------------------------------------------------------+
| Profile: @johndoe | Niche: Marketing | 15K followers              |
+------------------------------------------------------------------+
| +---------------------------+ +---------------------------+       |
| | Trending Now              | | Content Ideas             |       |
| | +-------------------------+ | +-------------------------+|       |
| | | #AImarketing    [Hot!] | | | [Reel] 5 IG Mistakes   ||       |
| | | #ContentCreator        | | | [Carousel] 2025 Trends ||       |
| | | #UGCTips       [Hot!]  | | | [Short] Quick Tips     ||       |
| | +-------------------------+ | [Generate More]          |       |
| +---------------------------+ +---------------------------+       |
+------------------------------------------------------------------+
```

---

### 30.2 Hashtag Research

**Test Steps:**

1. **Search Hashtags**
   ```
   Search: "marketing tips"
   Platforms: Instagram, TikTok
   ```

2. **Review Results**
   - Expected: Hashtag suggestions with metrics
   - Expected: Post count, engagement rate, difficulty level
   - Expected: Related hashtags shown

3. **Get AI Suggestions**
   ```
   Content: "Tips for growing your social media presence in 2025"
   Platforms: Instagram, TikTok
   Niche: Social Media Marketing
   ```
   - Expected: Relevant hashtags suggested based on content

---

### 30.3 Trending Topics

**Test Steps:**

1. **View Trending**
   - Navigate to Trending Topics section
   - Select platform and region

2. **Review Topics**
   - Expected: Current trending topics displayed
   - Expected: Volume and velocity metrics
   - Expected: Related hashtags for each topic

---

### 30.4 Extended Social Platform Connections

**OAuth Scopes Required:**

| Platform | Scopes |
|----------|--------|
| YouTube | youtube.upload, youtube.readonly, yt-analytics.readonly |
| TikTok | user.info.basic, video.list, video.upload |
| Pinterest | boards:read, boards:write, pins:read, pins:write |
| Threads | threads_basic, threads_publish |

**Test Steps:**

1. **Connect YouTube**
   - Click Connect YouTube button
   - Complete Google OAuth flow
   - Grant requested permissions
   - Expected: Channel info displayed

2. **Connect TikTok**
   - Click Connect TikTok button
   - Complete TikTok OAuth flow
   - Expected: Account info and follower count displayed

3. **Connect Pinterest**
   - Click Connect Pinterest button
   - Complete Pinterest OAuth flow
   - Expected: Boards and pins accessible

---

### 30.5 API Testing Commands

```bash
# Get Influencer Profile
curl -X GET "http://localhost:8080/api/v1/organizations/{orgId}/influencer/profile" \
  -H "X-User-Id: {userId}" \
  -H "X-Org-Id: {orgId}"

# Update Influencer Profile
curl -X PUT "http://localhost:8080/api/v1/organizations/{orgId}/influencer/profile" \
  -H "Content-Type: application/json" \
  -H "X-User-Id: {userId}" \
  -H "X-Org-Id: {orgId}" \
  -d '{
    "displayName": "Creator Name",
    "niche": "Marketing",
    "subNiches": ["Social Media", "Content Creation"],
    "primaryPlatform": "instagram"
  }'

# Search Hashtags
curl -X GET "http://localhost:8080/api/v1/organizations/{orgId}/influencer/hashtags?query=marketing&platform=instagram" \
  -H "X-User-Id: {userId}" \
  -H "X-Org-Id: {orgId}"

# Get Hashtag Suggestions
curl -X POST "http://localhost:8080/api/v1/organizations/{orgId}/influencer/hashtags/suggest" \
  -H "Content-Type: application/json" \
  -H "X-User-Id: {userId}" \
  -H "X-Org-Id: {orgId}" \
  -d '{
    "content": "Tips for growing your social media presence",
    "platforms": ["instagram", "tiktok"],
    "niche": "social media marketing"
  }'

# Get Trending Topics
curl -X GET "http://localhost:8080/api/v1/organizations/{orgId}/influencer/trends?platform=tiktok&region=US" \
  -H "X-User-Id: {userId}" \
  -H "X-Org-Id: {orgId}"

# Generate Content Ideas
curl -X POST "http://localhost:8080/api/v1/organizations/{orgId}/influencer/ideas" \
  -H "Content-Type: application/json" \
  -H "X-User-Id: {userId}" \
  -H "X-Org-Id: {orgId}" \
  -d '{
    "niche": "marketing",
    "platforms": ["instagram", "tiktok"],
    "contentTypes": ["reel", "carousel", "short"]
  }'

# Connect Extended Social Platform
curl -X POST "http://localhost:8080/api/v1/organizations/{orgId}/distribution/extended/connect/youtube" \
  -H "Content-Type: application/json" \
  -H "X-User-Id: {userId}" \
  -H "X-Org-Id: {orgId}" \
  -d '{
    "redirectUrl": "http://localhost:3000/oauth/callback/youtube",
    "scopes": ["youtube.upload", "youtube.readonly"]
  }'
```

---

## 31. Embed Forms Testing

### 31.1 Create Embed Form

**Test Steps:**

1. **Access Form Builder**
   - Navigate to http://localhost:3000/forms/embed
   - Click [Create New Form]

2. **Design Form**
   ```
   Form Name: Newsletter Signup
   Form Type: Lead Capture
   Fields:
   - Email (required)
   - First Name
   - Company (optional)
   Button Text: Subscribe
   ```

3. **Configure Styling**
   ```
   Theme: Light
   Primary Color: #4F46E5
   Border Radius: 8px
   ```

4. **Get Embed Code**
   - Click [Get Embed Code]
   - Expected: HTML/JavaScript snippet generated

**UI Screen - Embed Form Builder:**
```
+------------------------------------------------------------------+
| Embed Form Builder                                    [Save Form] |
+------------------------------------------------------------------+
| Form Name: [Newsletter Signup____________]                         |
+------------------------------------------------------------------+
| +--------------------+ +-------------------------------------+    |
| | Fields             | | Preview                             |    |
| | +----------------+ | | +----------------------------------+|    |
| | | [Drag] Email   | | | |    Newsletter Signup            ||    |
| | | [Drag] Name    | | | |                                  ||    |
| | | [Drag] Phone   | | | | Email *                          ||    |
| | +----------------+ | | | [____________________________]  ||    |
| |                    | | | First Name                       ||    |
| | + Add Custom Field | | | [____________________________]  ||    |
| +--------------------+ | |        [Subscribe]               ||    |
|                        | +----------------------------------+|    |
+------------------------------------------------------------------+
```

---

### 31.2 Test Form Submission

**Test Steps:**

1. **Create Test HTML Page**
   ```html
   <!DOCTYPE html>
   <html>
   <head><title>Test Form</title></head>
   <body>
     <h1>Newsletter Signup</h1>
     <div id="growlyt-form-{formId}"></div>
     <script src="http://localhost:3000/embed/form.js"></script>
   </body>
   </html>
   ```

2. **Submit Test Lead**
   ```
   Email: test@example.com
   First Name: Test User
   Company: Test Corp
   ```
   - Click Subscribe

3. **Verify Lead Capture**
   - Navigate to http://localhost:3000/leads
   - Expected: New lead appears with "Source: External Form"
   - Expected: Lead scored according to rules

---

### 31.3 API Testing Commands

```bash
# Create Embed Form
curl -X POST "http://localhost:8080/api/v1/organizations/{orgId}/external/forms" \
  -H "Content-Type: application/json" \
  -H "X-User-Id: {userId}" \
  -H "X-Org-Id: {orgId}" \
  -d '{
    "name": "Newsletter Signup",
    "formType": "LEAD_CAPTURE",
    "fields": [
      {"name": "email", "type": "email", "required": true},
      {"name": "firstName", "type": "text", "required": false},
      {"name": "company", "type": "text", "required": false}
    ],
    "styling": {
      "theme": "light",
      "primaryColor": "#4F46E5",
      "borderRadius": 8
    },
    "submitButtonText": "Subscribe",
    "successMessage": "Thanks for subscribing!"
  }'

# Get Embed Code
curl -X GET "http://localhost:8080/api/v1/organizations/{orgId}/external/forms/{formId}/embed-code" \
  -H "X-User-Id: {userId}" \
  -H "X-Org-Id: {orgId}"

# Submit Form (Public Endpoint)
curl -X POST "http://localhost:8080/api/v1/embed/form/{formId}" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "firstName": "Test User",
    "company": "Test Corp",
    "pageUrl": "https://example.com/landing",
    "utmParams": {
      "utm_source": "google",
      "utm_medium": "cpc"
    }
  }'

# List Form Submissions
curl -X GET "http://localhost:8080/api/v1/organizations/{orgId}/external/forms/{formId}/submissions" \
  -H "X-User-Id: {userId}" \
  -H "X-Org-Id: {orgId}"
```

---

## 32. Unified Experience Testing

### 32.1 Unified Sites Dashboard

**Test Objective:** Verify both Growlyt and External sites appear in unified dashboard.

**Test Steps:**

1. **Filter Tabs**
   - Navigate to http://localhost:3000/sites
   - Click [All Sites]: Shows both Growlyt and External sites
   - Click [Growlyt Hosted]: Shows only Growlyt sites
   - Click [External]: Shows only external sites

2. **Site Cards Verification**
   - Verify [G] badge for Growlyt sites
   - Verify [WP], [Shopify], [Wix] badges for external sites
   - Same metrics displayed for both types

---

### 32.2 Site Selector on Feature Pages

**Test Pages:**

| Page | URL | Expected Behavior |
|------|-----|-------------------|
| SEO | /seo | Site selector filters audits/issues |
| Leads | /leads | "Source Site" column and filter |
| Content | /content | Site selector for content targeting |
| Analytics | /analytics | Site breakdown view |
| Competitors | /competitors | Per-site competitor view |

**Test Steps:**

1. **SEO Page**
   - Navigate to /seo
   - Use site selector dropdown
   - Select external site
   - Expected: SEO data filtered to selected site

2. **Leads Page**
   - Navigate to /leads
   - Verify "Source Site" column visible
   - Filter by external site
   - Expected: Only leads from that site shown

---

### 32.3 Navigation Verification

**Test Steps:**

1. **Verify No /external-sites Route**
   - Navigate to http://localhost:3000/external-sites
   - Expected: 404 Not Found

2. **Verify Unified /sites Route**
   - Navigate to http://localhost:3000/sites
   - Expected: Unified dashboard loads with all sites

---

## 33. External Integration Seed Data

```sql
-- Replace YOUR_ORG_ID and YOUR_USER_ID with actual UUIDs

-- Insert test external sites
INSERT INTO external_sites (id, organization_id, name, site_url, site_type, detected_cms, has_ssl, is_active)
VALUES
  ('11111111-1111-1111-1111-111111111111', 'YOUR_ORG_ID', 'Test WordPress Blog', 'https://test-wp.example.com', 'WORDPRESS', 'wordpress', true, true),
  ('22222222-2222-2222-2222-222222222222', 'YOUR_ORG_ID', 'Test Shopify Store', 'https://test-store.myshopify.com', 'SHOPIFY', 'shopify', true, true),
  ('33333333-3333-3333-3333-333333333333', 'YOUR_ORG_ID', 'Test Wix Site', 'https://test-wix.wixsite.com', 'WIX', 'wix', true, true);

-- Insert test embed forms
INSERT INTO embed_forms (id, organization_id, external_site_id, name, form_type, fields, is_active)
VALUES
  ('44444444-4444-4444-4444-444444444444', 'YOUR_ORG_ID', '11111111-1111-1111-1111-111111111111', 'Newsletter Signup', 'LEAD_CAPTURE',
   '[{"name":"email","type":"email","required":true},{"name":"firstName","type":"text","required":false}]', true);

-- Insert test external leads
INSERT INTO external_leads (id, organization_id, external_site_id, embed_form_id, email, first_name, status)
VALUES
  ('55555555-5555-5555-5555-555555555555', 'YOUR_ORG_ID', '11111111-1111-1111-1111-111111111111', '44444444-4444-4444-4444-444444444444', 'test1@example.com', 'Test User 1', 'NEW'),
  ('66666666-6666-6666-6666-666666666666', 'YOUR_ORG_ID', '11111111-1111-1111-1111-111111111111', '44444444-4444-4444-4444-444444444444', 'test2@example.com', 'Test User 2', 'CONTACTED');

-- Insert test influencer profile
INSERT INTO influencer_profiles (id, organization_id, user_id, display_name, niche, total_followers, primary_platform)
VALUES
  ('77777777-7777-7777-7777-777777777777', 'YOUR_ORG_ID', 'YOUR_USER_ID', 'Test Influencer', 'Marketing', 15000, 'instagram');

-- Insert test hashtag research
INSERT INTO hashtag_research (id, organization_id, hashtag, platform, post_count, avg_engagement_rate, difficulty, trending)
VALUES
  ('88888888-8888-8888-8888-888888888888', 'YOUR_ORG_ID', '#marketing', 'instagram', 45000000, 3.2, 'HIGH', false),
  ('99999999-9999-9999-9999-999999999999', 'YOUR_ORG_ID', '#socialmedia', 'instagram', 30000000, 2.8, 'HIGH', true);
```

---

## 34. External Integration Test Checklist

### External Site Management
- [ ] Register WordPress external site
- [ ] Register Shopify external site
- [ ] Register Wix external site
- [ ] CMS auto-detection works
- [ ] Delete external site

### CMS Connections
- [ ] WordPress Application Password connection
- [ ] Test connection before saving
- [ ] Connection status displayed correctly
- [ ] Disconnect CMS
- [ ] Token refresh (for OAuth)

### Content Publishing
- [ ] Publish to WordPress
- [ ] Publish to Shopify
- [ ] Schedule publish
- [ ] Update published content
- [ ] Delete from CMS

### SEO Auditing
- [ ] Start external SEO audit
- [ ] Audit respects robots.txt
- [ ] Scores calculated correctly
- [ ] Issues categorized by severity
- [ ] Compare with previous audits

### Influencer Toolkit
- [ ] Create influencer profile
- [ ] Hashtag research
- [ ] Trending topics display
- [ ] Content ideas generation
- [ ] Cross-platform analytics

### Embed Forms
- [ ] Create embed form
- [ ] Customize styling
- [ ] Generate embed code
- [ ] Form submission works
- [ ] Lead captured in system

### Unified Experience
- [ ] /sites shows all sites
- [ ] Filter tabs work
- [ ] Site selector on /seo
- [ ] Site selector on /leads
- [ ] No /external-sites route (404)

### Extended Social Platforms
- [ ] YouTube OAuth connection
- [ ] TikTok OAuth connection
- [ ] Pinterest OAuth connection
- [ ] Threads OAuth connection
- [ ] Account stats refresh

---

## 35. Configuration Requirements

### WordPress Integration
| Requirement | Description |
|-------------|-------------|
| WordPress Version | 5.6+ (for Application Passwords) |
| REST API | Must be enabled |
| Permalinks | Must be enabled (not plain) |
| Application Password | Generate in Users > Profile |

### Wix Integration
| Requirement | Description |
|-------------|-------------|
| Wix Developer Account | Required for OAuth App |
| OAuth Redirect URL | `http://localhost:8080/api/v1/organizations/{orgId}/external/cms/{siteId}/oauth/callback` |
| Scopes | Manage Site, Manage Members |

### Shopify Integration
| Requirement | Description |
|-------------|-------------|
| Shopify Partner Account | Required for custom app |
| API Access | Admin API access token |
| Scopes | read_content, write_content |

### Social Platform OAuth Scopes
| Platform | Scopes Required |
|----------|-----------------|
| YouTube | youtube.upload, youtube.readonly, yt-analytics.readonly |
| TikTok | user.info.basic, video.list, video.upload |
| Pinterest | boards:read, boards:write, pins:read, pins:write |
| Threads | threads_basic, threads_publish |

---

## Summary

This testing guide covers:

1. **Environment Setup** - How to start Docker, backend, and frontend
2. **Foundation Testing** - Registration, login, password reset, logout
3. **Onboarding Testing** - Complete wizard flow, business profiles, personas, audits, ROI
4. **Checklists** - Quick verification lists for Foundation and Onboarding stories
5. **Troubleshooting** - Common issues and solutions
6. **Reference** - URLs, credentials, and API commands
7. **Website Engine Testing** - AI generation, page editor, themes, media, publishing, domains
8. **Website Engine Checklist** - Comprehensive checklist for all website features
9. **Content Engine Testing** - Article management, AI content generation, SEO optimization, scheduling, publishing, versioning, keyword management, content refresh
10. **Content Engine Checklist** - Comprehensive checklist for all content features
11. **SEO Engine Testing** - SEO health monitoring, audits, issue management, Core Web Vitals, index status, GSC/GA4 integrations
12. **SEO Engine Checklist** - Comprehensive checklist for all SEO features
13. **Lead Management Testing** - Lead dashboard, lead management, scoring rules, capture forms, nurture sequences, email templates
14. **Lead Management Checklist** - Comprehensive checklist for all lead management features
15. **Competitor Intelligence Testing** - Competitor tracking, content gaps, recommendations, overtake plans, alerts, market position
16. **Competitor Intelligence Checklist** - Comprehensive checklist for all competitor intelligence features
17. **CRO Engine Testing** - A/B experiments, heatmaps, session recordings, personalization rules, form analytics, AI recommendations
18. **CRO Engine Checklist** - Comprehensive checklist for all CRO features
19. **Local SEO Testing** - Google Business Profile, review management, citation management, NAP audit, location pages
20. **Local SEO Checklist** - Comprehensive checklist for all Local SEO features
21. **Distribution Testing** - Social media automation, post scheduling, content repurposing, newsletters, syndication, analytics
22. **Distribution Checklist** - Comprehensive checklist for all Distribution features
23. **Reporting Testing** - Analytics dashboard, goals, reports, revenue attribution, transparency log, AI insights
24. **Reporting Checklist** - Comprehensive checklist for all Reporting features
25. **AI-Assistant Testing** - Chat interface, conversations, actions, suggestions, context memory, preferences, feedback
26. **AI-Assistant Checklist** - Comprehensive checklist for all AI-Assistant features
27. **Integration Testing** - Integration catalog, OAuth connections, API keys, webhooks, import/export, sync management
28. **Integration Checklist** - Comprehensive checklist for all Integration features
29. **External Integration Testing (MOD-17)** - External site registration, CMS connections (WordPress, Wix, Shopify), external SEO audits, content publishing
30. **Influencer Toolkit Testing** - Influencer profile, hashtag research, trending topics, extended social platforms (YouTube, TikTok, Pinterest)
31. **Embed Forms Testing** - Form builder, form submission, lead capture
32. **Unified Experience Testing** - Unified sites dashboard, site selectors, navigation verification
33. **External Integration Seed Data** - SQL seed data for testing external integration features
34. **External Integration Checklist** - Comprehensive checklist for all external integration features
35. **Configuration Requirements** - WordPress, Wix, Shopify, and social platform OAuth configuration

Follow the checklists to ensure comprehensive coverage of all functionality.
# Testing Plan: Stories 14-AGENCY, 15-ENTERPRISE, 16-STRATEGIC-DIFFERENTIATION

## Table of Contents
1. [Overview](#overview)
2. [Test Execution Commands](#test-execution-commands)
3. [Story 14-AGENCY Test Cases](#story-14-agency-mod-15-agency-white-label-solution)
4. [Story 15-ENTERPRISE Test Cases](#story-15-enterprise-mod-16-enterprise--compliance-features)
5. [Story 16-STRATEGIC-DIFFERENTIATION Test Cases](#story-16-strategic-differentiation-strategic-differentiation-engine)
6. [Security Testing](#security-testing)
7. [Integration Testing](#integration-testing)
8. [Manual QA Checklist](#manual-qa-checklist)
9. [Test Data Setup](#test-data-setup)
10. [CI/CD Integration](#cicd-integration)

---

## Overview

This document provides comprehensive testing coverage for three major feature modules:

| Story | Module | Description |
|-------|--------|-------------|
| 14-AGENCY | MOD-15 | Agency White-Label Solution |
| 15-ENTERPRISE | MOD-16 | Enterprise & Compliance Features |
| 16-STRATEGIC-DIFFERENTIATION | MOD-16 | Strategic Differentiation Engine |

**Coverage Targets:**
- Backend: 85%+ code coverage
- Frontend: 80%+ code coverage
- E2E: All P0 scenarios passing
- Security: All critical paths tested

---

## Test Execution Commands

### Backend Tests (Java/Spring Boot)

```bash
# Navigate to backend directory
cd growlyt-backend

# Run all agency module tests
./mvnw test -Dtest="com.growlyt.module.agency.**"

# Run all enterprise module tests
./mvnw test -Dtest="com.growlyt.module.enterprise.**"

# Run all differentiation module tests
./mvnw test -Dtest="com.growlyt.module.differentiation.**"

# Run with coverage report
./mvnw test jacoco:report -Dtest="com.growlyt.module.agency.**"

# Run specific test class
./mvnw test -Dtest="AgencyServiceTest"

# Run integration tests with Testcontainers
./mvnw verify -P integration-tests
```

### Frontend Tests (Vitest)

```bash
# Navigate to frontend directory
cd growlyt-frontend

# Run all tests
npm run test

# Run tests with coverage
npm run test:coverage

# Run tests in watch mode
npm run test:watch

# Run specific test file
npm run test -- agency-dashboard.test.tsx

# Run E2E tests (Playwright)
npm run test:e2e

# Run E2E tests with UI
npm run test:e2e:ui
```

---

## Story 14-AGENCY (MOD-15): Agency White-Label Solution

### Scope
- Agency dashboard and multi-client management
- Client CRUD operations and impersonation
- White-label branding configuration
- Template library and application
- Bulk actions execution
- Reseller billing and margins

### Backend Unit Tests

| Test ID | Test Class | Test Method | Description | Priority |
|---------|------------|-------------|-------------|----------|
| AG-BE-001 | AgencyServiceTest | testGetDashboard | Verify dashboard metrics aggregate correctly | P0 |
| AG-BE-002 | AgencyServiceTest | testGetDashboard_EmptyAgency | Dashboard returns zeros for new agency | P1 |
| AG-BE-003 | AgencyServiceTest | testListClients | List clients with pagination | P0 |
| AG-BE-004 | AgencyServiceTest | testListClients_WithFilters | Filter clients by status/plan | P1 |
| AG-BE-005 | AgencyServiceTest | testCreateClient | Create new client successfully | P0 |
| AG-BE-006 | AgencyServiceTest | testCreateClient_MaxClientsReached | Reject when at plan limit | P0 |
| AG-BE-007 | AgencyServiceTest | testCreateClient_DuplicateSlug | Reject duplicate client slug | P1 |
| AG-BE-008 | AgencyServiceTest | testUpdateClient | Update client details | P0 |
| AG-BE-009 | AgencyServiceTest | testDeleteClient | Soft delete client | P0 |
| AG-BE-010 | AgencyServiceTest | testDeleteClient_WithActiveUsers | Handle active user migration | P1 |
| AG-BE-011 | ImpersonationServiceTest | testStartImpersonation | Create valid impersonation session | P0 |
| AG-BE-012 | ImpersonationServiceTest | testStartImpersonation_ExpiredSession | Reject expired sessions | P0 |
| AG-BE-013 | ImpersonationServiceTest | testStartImpersonation_InvalidClient | Reject non-agency client | P0 |
| AG-BE-014 | ImpersonationServiceTest | testExitImpersonation | End session and return to agency | P0 |
| AG-BE-015 | ImpersonationServiceTest | testGetImpersonationStatus | Return current session info | P1 |
| AG-BE-016 | ImpersonationServiceTest | testImpersonationAuditLog | All actions logged correctly | P0 |
| AG-BE-017 | WhiteLabelServiceTest | testGetSettings | Return white-label configuration | P0 |
| AG-BE-018 | WhiteLabelServiceTest | testUpdateSettings | Save branding changes | P0 |
| AG-BE-019 | WhiteLabelServiceTest | testUpdateSettings_InvalidColor | Reject invalid hex colors | P1 |
| AG-BE-020 | WhiteLabelServiceTest | testVerifyDomain | Domain DNS verification | P0 |
| AG-BE-021 | WhiteLabelServiceTest | testVerifyDomain_InvalidDNS | Handle failed verification | P1 |
| AG-BE-022 | WhiteLabelServiceTest | testProvisionSSL | SSL certificate provisioning | P1 |
| AG-BE-023 | TemplateServiceTest | testListTemplates | List agency templates | P0 |
| AG-BE-024 | TemplateServiceTest | testCreateTemplate | Create new template | P0 |
| AG-BE-025 | TemplateServiceTest | testApplyTemplate | Apply template to client | P0 |
| AG-BE-026 | TemplateServiceTest | testApplyTemplate_WithCustomizations | Apply with variable overrides | P1 |
| AG-BE-027 | BulkActionServiceTest | testExecuteBulkAction | Execute action on multiple clients | P0 |
| AG-BE-028 | BulkActionServiceTest | testExecuteBulkAction_PartialFailure | Handle partial failures | P1 |
| AG-BE-029 | BulkActionServiceTest | testGetBulkActionStatus | Track bulk action progress | P0 |
| AG-BE-030 | AgencyBillingServiceTest | testGetBilling | Return billing overview | P0 |
| AG-BE-031 | AgencyBillingServiceTest | testCalculateMargins | Wholesale/retail margin calculation | P0 |
| AG-BE-032 | AgencyBillingServiceTest | testUpdateClientPricing | Set client monthly fee | P0 |
| AG-BE-033 | AgencyBillingServiceTest | testGenerateInvoice | Monthly invoice generation | P1 |

### Frontend Component Tests

| Test ID | Test File | Component | Test Description | Priority |
|---------|-----------|-----------|------------------|----------|
| AG-FE-001 | agency-dashboard.test.tsx | AgencyDashboard | Renders stat cards correctly | P0 |
| AG-FE-002 | agency-dashboard.test.tsx | AgencyDashboard | Client list displays with status | P0 |
| AG-FE-003 | agency-dashboard.test.tsx | AgencyDashboard | Alerts show for at-risk clients | P1 |
| AG-FE-004 | agency-dashboard.test.tsx | AgencyDashboard | Quick actions buttons work | P1 |
| AG-FE-005 | client-management.test.tsx | ClientList | Pagination works correctly | P0 |
| AG-FE-006 | client-management.test.tsx | ClientList | Filter by status/plan | P1 |
| AG-FE-007 | client-management.test.tsx | CreateClientForm | Form validation works | P0 |
| AG-FE-008 | client-management.test.tsx | CreateClientForm | Submit creates client | P0 |
| AG-FE-009 | client-management.test.tsx | EditClientForm | Pre-fills existing data | P0 |
| AG-FE-010 | client-management.test.tsx | EditClientForm | Save updates client | P0 |
| AG-FE-011 | impersonation-banner.test.tsx | ImpersonationBanner | Banner visible when impersonating | P0 |
| AG-FE-012 | impersonation-banner.test.tsx | ImpersonationBanner | Shows client name | P0 |
| AG-FE-013 | impersonation-banner.test.tsx | ImpersonationBanner | Exit button returns to agency | P0 |
| AG-FE-014 | impersonation-banner.test.tsx | ImpersonationBanner | Timer shows remaining time | P1 |
| AG-FE-015 | white-label-settings.test.tsx | WhiteLabelSettings | Logo upload works | P0 |
| AG-FE-016 | white-label-settings.test.tsx | WhiteLabelSettings | Color picker updates preview | P0 |
| AG-FE-017 | white-label-settings.test.tsx | WhiteLabelSettings | Domain verification UI | P0 |
| AG-FE-018 | white-label-settings.test.tsx | WhiteLabelSettings | Save persists settings | P0 |
| AG-FE-019 | template-library.test.tsx | TemplateLibrary | Lists templates by type | P0 |
| AG-FE-020 | template-library.test.tsx | TemplateLibrary | Apply modal opens | P0 |
| AG-FE-021 | template-library.test.tsx | TemplateLibrary | Apply to client works | P0 |
| AG-FE-022 | billing-dashboard.test.tsx | AgencyBilling | Shows current month summary | P0 |
| AG-FE-023 | billing-dashboard.test.tsx | AgencyBilling | Client breakdown table | P0 |
| AG-FE-024 | billing-dashboard.test.tsx | AgencyBilling | Invoice history displays | P1 |

### E2E Test Scenarios

| Test ID | Scenario | Steps | Expected Result | Priority |
|---------|----------|-------|-----------------|----------|
| AG-E2E-001 | Create client and invite admin | 1. Login as agency admin<br>2. Click "Add Client"<br>3. Fill form with valid data<br>4. Submit | Client created, invitation email sent | P0 |
| AG-E2E-002 | Impersonate client and verify UI | 1. From client list, click "Manage"<br>2. Click "View as Client"<br>3. Verify banner appears<br>4. Navigate dashboard | See client's data, banner shows | P0 |
| AG-E2E-003 | Exit impersonation | 1. While impersonating, click "Exit Client View"<br>2. Verify return to agency | Returns to agency dashboard | P0 |
| AG-E2E-004 | Configure white-label branding | 1. Go to White-Label Settings<br>2. Upload logo<br>3. Change colors<br>4. Save | Branding applies to preview | P0 |
| AG-E2E-005 | Verify custom domain | 1. Enter custom domain<br>2. Add DNS records<br>3. Click "Verify Domain"<br>4. Wait for verification | Domain shows as verified | P1 |
| AG-E2E-006 | Apply template to client | 1. Go to Template Library<br>2. Select template<br>3. Choose client<br>4. Apply | Template applied, usage count increases | P0 |
| AG-E2E-007 | Execute bulk action | 1. Select multiple clients<br>2. Choose "Apply Template"<br>3. Confirm action | All selected clients updated | P1 |
| AG-E2E-008 | View billing and margins | 1. Go to Agency Billing<br>2. Verify current month data<br>3. Check client breakdown | Margins calculated correctly | P1 |

---

## Story 15-ENTERPRISE (MOD-16): Enterprise & Compliance Features

### Scope
- Team management and invitations
- Custom roles with granular permissions
- SSO/SAML integration
- Security settings (MFA, password policy, IP whitelist)
- Comprehensive audit logging
- GDPR compliance tools
- Collaboration features

### Backend Unit Tests

| Test ID | Test Class | Test Method | Description | Priority |
|---------|------------|-------------|-------------|----------|
| EN-BE-001 | TeamManagementServiceTest | testListMembers | Return team members with status | P0 |
| EN-BE-002 | TeamManagementServiceTest | testInviteMember | Send invitation email | P0 |
| EN-BE-003 | TeamManagementServiceTest | testInviteMember_SeatLimitReached | Reject when at seat limit | P0 |
| EN-BE-004 | TeamManagementServiceTest | testInviteMember_DuplicateEmail | Reject duplicate invites | P1 |
| EN-BE-005 | TeamManagementServiceTest | testAcceptInvitation | User joins organization | P0 |
| EN-BE-006 | TeamManagementServiceTest | testAcceptInvitation_Expired | Reject expired invitation | P0 |
| EN-BE-007 | TeamManagementServiceTest | testUpdateMemberRole | Change user role | P0 |
| EN-BE-008 | TeamManagementServiceTest | testRemoveMember | Remove from organization | P0 |
| EN-BE-009 | TeamManagementServiceTest | testRemoveMember_LastOwner | Prevent removing last owner | P0 |
| EN-BE-010 | CustomRoleServiceTest | testListRoles | Return built-in and custom roles | P0 |
| EN-BE-011 | CustomRoleServiceTest | testCreateRole | Create custom role | P0 |
| EN-BE-012 | CustomRoleServiceTest | testCreateRole_DuplicateName | Reject duplicate name | P1 |
| EN-BE-013 | CustomRoleServiceTest | testUpdateRole | Modify permissions | P0 |
| EN-BE-014 | CustomRoleServiceTest | testDeleteRole | Delete unused role | P0 |
| EN-BE-015 | CustomRoleServiceTest | testDeleteRole_InUse | Reject if users assigned | P0 |
| EN-BE-016 | CustomRoleServiceTest | testCheckPermission | Verify permission check | P0 |
| EN-BE-017 | SsoServiceTest | testGetSsoConfig | Return SSO configuration | P0 |
| EN-BE-018 | SsoServiceTest | testConfigureSaml | Save SAML settings | P0 |
| EN-BE-019 | SsoServiceTest | testConfigureOidc | Save OIDC settings | P0 |
| EN-BE-020 | SsoServiceTest | testValidateSamlAssertion | Process SAML response | P0 |
| EN-BE-021 | SsoServiceTest | testAutoProvisionUser | Create user on first SSO login | P0 |
| EN-BE-022 | SsoServiceTest | testEnforceSso | Block password login when enforced | P0 |
| EN-BE-023 | SecuritySettingsServiceTest | testGetSettings | Return security configuration | P0 |
| EN-BE-024 | SecuritySettingsServiceTest | testUpdateMfaSettings | Enable/disable MFA requirement | P0 |
| EN-BE-025 | SecuritySettingsServiceTest | testUpdatePasswordPolicy | Change password requirements | P0 |
| EN-BE-026 | SecuritySettingsServiceTest | testUpdateIpWhitelist | Add/remove IP addresses | P0 |
| EN-BE-027 | SecuritySettingsServiceTest | testCheckIpWhitelist | Block non-whitelisted IPs | P0 |
| EN-BE-028 | SecuritySettingsServiceTest | testSessionLimit | Terminate oldest session | P0 |
| EN-BE-029 | SecuritySettingsServiceTest | testLoginLockout | Lock after failed attempts | P0 |
| EN-BE-030 | EnterpriseAuditServiceTest | testLogAction | Create audit log entry | P0 |
| EN-BE-031 | EnterpriseAuditServiceTest | testQueryAuditLog | Filter and paginate logs | P0 |
| EN-BE-032 | EnterpriseAuditServiceTest | testExportAuditLog | Export to CSV/JSON | P0 |
| EN-BE-033 | EnterpriseAuditServiceTest | testRetentionPolicy | Enforce retention period | P1 |
| EN-BE-034 | GdprServiceTest | testCreateExportRequest | Submit data export request | P0 |
| EN-BE-035 | GdprServiceTest | testProcessExportRequest | Generate data export file | P0 |
| EN-BE-036 | GdprServiceTest | testCreateDeletionRequest | Submit deletion request | P0 |
| EN-BE-037 | GdprServiceTest | testProcessDeletionRequest | Delete user data | P0 |
| EN-BE-038 | GdprServiceTest | testDeadlineTracking | 30-day deadline enforcement | P0 |
| EN-BE-039 | CollaborationServiceTest | testAddComment | Add comment to resource | P1 |
| EN-BE-040 | CollaborationServiceTest | testResolveComment | Mark comment resolved | P1 |
| EN-BE-041 | CollaborationServiceTest | testMentionNotification | Send notification on @mention | P1 |
| EN-BE-042 | CollaborationServiceTest | testCreateTask | Create task assignment | P1 |
| EN-BE-043 | CollaborationServiceTest | testCompleteTask | Mark task complete | P1 |

### Frontend Component Tests

| Test ID | Test File | Component | Test Description | Priority |
|---------|-----------|-----------|------------------|----------|
| EN-FE-001 | team-page.test.tsx | TeamPage | Member list renders correctly | P0 |
| EN-FE-002 | team-page.test.tsx | TeamPage | Pending invitations section | P0 |
| EN-FE-003 | team-page.test.tsx | InviteMemberModal | Form validation | P0 |
| EN-FE-004 | team-page.test.tsx | InviteMemberModal | Submit sends invitation | P0 |
| EN-FE-005 | team-page.test.tsx | MemberRow | Role dropdown works | P0 |
| EN-FE-006 | team-page.test.tsx | MemberRow | Remove with confirmation | P0 |
| EN-FE-007 | roles-editor.test.tsx | RolesEditor | Lists all roles | P0 |
| EN-FE-008 | roles-editor.test.tsx | RolesEditor | Create role form | P0 |
| EN-FE-009 | roles-editor.test.tsx | RolesEditor | Permission checkboxes grouped | P0 |
| EN-FE-010 | roles-editor.test.tsx | RolesEditor | Delete role confirmation | P0 |
| EN-FE-011 | sso-configuration.test.tsx | SsoConfig | Provider selection | P0 |
| EN-FE-012 | sso-configuration.test.tsx | SsoConfig | SAML config form | P0 |
| EN-FE-013 | sso-configuration.test.tsx | SsoConfig | Metadata URL fetch | P1 |
| EN-FE-014 | sso-configuration.test.tsx | SsoConfig | SP metadata display | P0 |
| EN-FE-015 | sso-configuration.test.tsx | SsoConfig | Test login button | P0 |
| EN-FE-016 | security-settings.test.tsx | SecuritySettings | MFA toggle | P0 |
| EN-FE-017 | security-settings.test.tsx | SecuritySettings | Password policy form | P0 |
| EN-FE-018 | security-settings.test.tsx | SecuritySettings | IP whitelist manager | P0 |
| EN-FE-019 | security-settings.test.tsx | SecuritySettings | Session settings | P0 |
| EN-FE-020 | audit-log.test.tsx | AuditLog | Filter controls work | P0 |
| EN-FE-021 | audit-log.test.tsx | AuditLog | Log entries display | P0 |
| EN-FE-022 | audit-log.test.tsx | AuditLog | Pagination | P0 |
| EN-FE-023 | audit-log.test.tsx | AuditLog | Export button | P0 |
| EN-FE-024 | gdpr-dashboard.test.tsx | GdprDashboard | Request list by status | P0 |
| EN-FE-025 | gdpr-dashboard.test.tsx | GdprDashboard | Create request form | P0 |
| EN-FE-026 | gdpr-dashboard.test.tsx | GdprDashboard | Process request action | P0 |
| EN-FE-027 | gdpr-dashboard.test.tsx | GdprDashboard | Deadline indicators | P1 |

### E2E Test Scenarios

| Test ID | Scenario | Steps | Expected Result | Priority |
|---------|----------|-------|-----------------|----------|
| EN-E2E-001 | Invite and accept team member | 1. Go to Team settings<br>2. Click Invite Member<br>3. Enter email and role<br>4. Submit<br>5. Open email link<br>6. Complete signup | User joins with assigned role | P0 |
| EN-E2E-002 | Create custom role with permissions | 1. Go to Roles settings<br>2. Click Create Role<br>3. Set name and description<br>4. Select permissions<br>5. Save | Role available for assignment | P0 |
| EN-E2E-003 | Assign custom role to user | 1. Go to Team settings<br>2. Find user<br>3. Change role to custom role<br>4. Verify permissions | User has new permissions | P0 |
| EN-E2E-004 | Configure SSO with SAML | 1. Go to Security > SSO<br>2. Select SAML provider<br>3. Enter IdP metadata URL<br>4. Configure options<br>5. Save and test | SSO login works | P0 |
| EN-E2E-005 | Enforce MFA for organization | 1. Go to Security Settings<br>2. Enable "Require MFA"<br>3. Save<br>4. Login as another user | User prompted for MFA setup | P0 |
| EN-E2E-006 | View and filter audit log | 1. Go to Audit Log<br>2. Filter by user/action/date<br>3. Verify entries<br>4. Export filtered results | Correct entries shown and exported | P0 |
| EN-E2E-007 | Submit GDPR export request | 1. Go to Compliance > GDPR<br>2. Click New Export Request<br>3. Enter subject email<br>4. Submit | Request created with 30-day deadline | P0 |
| EN-E2E-008 | IP whitelist enforcement | 1. Enable IP whitelist<br>2. Add current IP<br>3. Save<br>4. Try login from different IP | Non-whitelisted IP blocked | P1 |
| EN-E2E-009 | Session limit enforcement | 1. Set max sessions to 2<br>2. Login on device 1<br>3. Login on device 2<br>4. Login on device 3 | Device 1 session terminated | P1 |
| EN-E2E-010 | Login lockout after failures | 1. Set lockout to 3 attempts<br>2. Fail login 3 times<br>3. Try again | Account locked, error shown | P0 |

---

## Story 16-STRATEGIC-DIFFERENTIATION: Strategic Differentiation Engine

### Scope
- Industry verticals and templates
- Content ROI attribution tracking
- Autopilot content generation
- Competitor content steal feature
- Agency partner program
- White-label configuration
- Industry benchmarks
- Free public tools

### Backend Unit Tests

| Test ID | Test Class | Test Method | Description | Priority |
|---------|------------|-------------|-------------|----------|
| SD-BE-001 | IndustryServiceTest | testListIndustries | Return all active industries | P0 |
| SD-BE-002 | IndustryServiceTest | testGetIndustry | Return industry with template count | P0 |
| SD-BE-003 | IndustryServiceTest | testListTemplates | List templates for industry | P0 |
| SD-BE-004 | IndustryServiceTest | testUseTemplate | Generate brief from template | P0 |
| SD-BE-005 | IndustryServiceTest | testUseTemplate_WithVariables | Substitute template variables | P0 |
| SD-BE-006 | IndustryServiceTest | testGetSeedKeywords | Return industry seed keywords | P1 |
| SD-BE-007 | ContentRoiServiceTest | testGetDashboard | Return ROI summary | P0 |
| SD-BE-008 | ContentRoiServiceTest | testGetArticleRoi | Return article-specific ROI | P0 |
| SD-BE-009 | ContentRoiServiceTest | testCalculateCosts | AI + time cost calculation | P0 |
| SD-BE-010 | ContentRoiServiceTest | testRecordAttribution | Log attribution event | P0 |
| SD-BE-011 | ContentRoiServiceTest | testFirstTouchAttribution | First touch model | P0 |
| SD-BE-012 | ContentRoiServiceTest | testLastTouchAttribution | Last touch model | P0 |
| SD-BE-013 | ContentRoiServiceTest | testLinearAttribution | Linear distribution model | P1 |
| SD-BE-014 | ContentRoiServiceTest | testRoiMultiplierCalculation | (Revenue - Cost) / Cost | P0 |
| SD-BE-015 | AutopilotServiceTest | testGetConfig | Return autopilot configuration | P0 |
| SD-BE-016 | AutopilotServiceTest | testUpdateConfig | Save autopilot settings | P0 |
| SD-BE-017 | AutopilotServiceTest | testEnableAutopilot | Enable with validation | P0 |
| SD-BE-018 | AutopilotServiceTest | testDisableAutopilot | Disable and stop scheduled | P0 |
| SD-BE-019 | AutopilotServiceTest | testSelectKeyword | Keyword selection from gaps | P0 |
| SD-BE-020 | AutopilotServiceTest | testQualityGate | Enforce minimum SEO score | P0 |
| SD-BE-021 | AutopilotServiceTest | testAutoPublish | Publish when score >= threshold | P0 |
| SD-BE-022 | AutopilotServiceTest | testBudgetEnforcement | Stop when budget exceeded | P0 |
| SD-BE-023 | AutopilotServiceTest | testCreateRule | Create conditional rule | P1 |
| SD-BE-024 | AutopilotServiceTest | testEvaluateRule | Rule condition evaluation | P1 |
| SD-BE-025 | CompetitorStealServiceTest | testAnalyzeUrl | Extract competitor content metrics | P0 |
| SD-BE-026 | CompetitorStealServiceTest | testIdentifyOpportunities | Find improvement areas | P0 |
| SD-BE-027 | CompetitorStealServiceTest | testGenerateImprovedContent | Create superior content | P0 |
| SD-BE-028 | CompetitorStealServiceTest | testUpdateYearReferences | Update outdated years | P1 |
| SD-BE-029 | CompetitorStealServiceTest | testAddMissingSections | Add identified gaps | P0 |
| SD-BE-030 | CompetitorStealServiceTest | testOriginalityCheck | Ensure no plagiarism | P0 |
| SD-BE-031 | AgencyPartnerServiceTest | testSubmitApplication | Submit partner application | P0 |
| SD-BE-032 | AgencyPartnerServiceTest | testApproveApplication | Approve and create portal | P0 |
| SD-BE-033 | AgencyPartnerServiceTest | testAddClient | Add client to agency | P0 |
| SD-BE-034 | AgencyPartnerServiceTest | testCalculateCommission | Monthly commission calculation | P0 |
| SD-BE-035 | AgencyPartnerServiceTest | testClientLimitEnforcement | Reject when at tier limit | P0 |
| SD-BE-036 | WhiteLabelServiceTest | testGetConfig | Return white-label config | P0 |
| SD-BE-037 | WhiteLabelServiceTest | testUpdateBranding | Save logo and colors | P0 |
| SD-BE-038 | WhiteLabelServiceTest | testVerifyDomain | DNS verification | P0 |
| SD-BE-039 | WhiteLabelServiceTest | testHidePoweredBy | Remove branding (premium) | P1 |
| SD-BE-040 | IndustryBenchmarkServiceTest | testGetBenchmarks | Return industry benchmarks | P0 |
| SD-BE-041 | IndustryBenchmarkServiceTest | testCompareMetrics | Calculate percentile ranking | P0 |
| SD-BE-042 | IndustryBenchmarkServiceTest | testGenerateRecommendations | Actionable recommendations | P0 |
| SD-BE-043 | FreeToolsServiceTest | testSeoAudit | Run SEO audit on URL | P0 |
| SD-BE-044 | FreeToolsServiceTest | testContentGrader | Grade content quality | P0 |
| SD-BE-045 | FreeToolsServiceTest | testHeadlineAnalyzer | Analyze headline effectiveness | P0 |
| SD-BE-046 | FreeToolsServiceTest | testRateLimiting | Limit requests per IP | P0 |
| SD-BE-047 | FreeToolsServiceTest | testEmailCapture | Capture email for full results | P0 |

### Frontend Component Tests

| Test ID | Test File | Component | Test Description | Priority |
|---------|-----------|-----------|------------------|----------|
| SD-FE-001 | industry-selector.test.tsx | IndustrySelector | Renders all industries | P0 |
| SD-FE-002 | industry-selector.test.tsx | IndustrySelector | Selection updates organization | P0 |
| SD-FE-003 | industry-selector.test.tsx | IndustrySelector | Template preview on hover | P1 |
| SD-FE-004 | roi-dashboard.test.tsx | RoiDashboard | Summary stats display | P0 |
| SD-FE-005 | roi-dashboard.test.tsx | RoiDashboard | ROI chart renders | P0 |
| SD-FE-006 | roi-dashboard.test.tsx | RoiDashboard | Top performers list | P0 |
| SD-FE-007 | roi-dashboard.test.tsx | RoiDashboard | Attribution events feed | P0 |
| SD-FE-008 | roi-dashboard.test.tsx | RoiDashboard | Article drill-down modal | P1 |
| SD-FE-009 | autopilot-config.test.tsx | AutopilotConfig | Enable/disable toggle | P0 |
| SD-FE-010 | autopilot-config.test.tsx | AutopilotConfig | Content settings form | P0 |
| SD-FE-011 | autopilot-config.test.tsx | AutopilotConfig | Keyword selection options | P0 |
| SD-FE-012 | autopilot-config.test.tsx | AutopilotConfig | Quality gates configuration | P0 |
| SD-FE-013 | autopilot-config.test.tsx | AutopilotConfig | Schedule settings | P0 |
| SD-FE-014 | autopilot-config.test.tsx | AutopilotConfig | Save configuration | P0 |
| SD-FE-015 | competitor-steal.test.tsx | CompetitorSteal | URL input and analyze | P0 |
| SD-FE-016 | competitor-steal.test.tsx | CompetitorSteal | Analysis results display | P0 |
| SD-FE-017 | competitor-steal.test.tsx | CompetitorSteal | Topic selection checkboxes | P0 |
| SD-FE-018 | competitor-steal.test.tsx | CompetitorSteal | Generation settings | P0 |
| SD-FE-019 | competitor-steal.test.tsx | CompetitorSteal | Execute steal action | P0 |
| SD-FE-020 | agency-portal.test.tsx | AgencyPortal | Dashboard stats | P0 |
| SD-FE-021 | agency-portal.test.tsx | AgencyPortal | Client list | P0 |
| SD-FE-022 | agency-portal.test.tsx | AgencyPortal | Add client modal | P0 |
| SD-FE-023 | agency-portal.test.tsx | AgencyPortal | Commission history | P0 |
| SD-FE-024 | benchmarks-dashboard.test.tsx | BenchmarksDashboard | Metrics comparison table | P0 |
| SD-FE-025 | benchmarks-dashboard.test.tsx | BenchmarksDashboard | Percentile visualization | P0 |
| SD-FE-026 | benchmarks-dashboard.test.tsx | BenchmarksDashboard | Recommendations list | P0 |
| SD-FE-027 | free-tools.test.tsx | SeoAuditTool | URL input | P0 |
| SD-FE-028 | free-tools.test.tsx | SeoAuditTool | Results display | P0 |
| SD-FE-029 | free-tools.test.tsx | SeoAuditTool | Email capture for full report | P0 |
| SD-FE-030 | free-tools.test.tsx | SeoAuditTool | Upgrade CTA | P0 |

### E2E Test Scenarios

| Test ID | Scenario | Steps | Expected Result | Priority |
|---------|----------|-------|-----------------|----------|
| SD-E2E-001 | Select industry during onboarding | 1. Start onboarding<br>2. Select industry<br>3. Complete onboarding | Industry saved to organization | P0 |
| SD-E2E-002 | Use industry template | 1. Go to Content<br>2. Browse templates<br>3. Select and use template<br>4. Fill variables | Brief created from template | P0 |
| SD-E2E-003 | View content ROI dashboard | 1. Go to Analytics > ROI<br>2. View summary stats<br>3. Check top performers<br>4. View attribution events | All metrics display correctly | P0 |
| SD-E2E-004 | Configure autopilot | 1. Go to Settings > Autopilot<br>2. Enable autopilot<br>3. Set target articles<br>4. Configure quality gates<br>5. Save | Autopilot enabled and scheduled | P0 |
| SD-E2E-005 | Analyze competitor content | 1. Go to Content > Steal<br>2. Enter competitor URL<br>3. Click Analyze | Analysis shows opportunities | P0 |
| SD-E2E-006 | Generate improved content | 1. From analysis results<br>2. Select topics to add<br>3. Set word count<br>4. Click "Steal This Ranking" | Content job started | P0 |
| SD-E2E-007 | Apply for agency partnership | 1. Go to agency signup page<br>2. Fill application form<br>3. Submit | Application submitted, confirmation shown | P1 |
| SD-E2E-008 | View industry benchmarks | 1. Go to Analytics > Benchmarks<br>2. View comparison table<br>3. Check percentile rankings<br>4. Read recommendations | Benchmarks display with insights | P1 |
| SD-E2E-009 | Use free SEO audit tool | 1. Go to public /tools/seo-audit<br>2. Enter URL<br>3. View results<br>4. Enter email for full report | Results shown, email captured | P0 |

---

## Security Testing

### Authentication & Authorization Tests

| Test ID | Category | Test Description | Priority |
|---------|----------|------------------|----------|
| SEC-001 | Auth | API endpoints reject unauthenticated requests | P0 |
| SEC-002 | Auth | Invalid JWT tokens are rejected | P0 |
| SEC-003 | Auth | Expired tokens are rejected | P0 |
| SEC-004 | Auth | Token refresh works correctly | P0 |
| SEC-005 | RBAC | Admin-only endpoints reject non-admin users | P0 |
| SEC-006 | RBAC | Owner-only endpoints reject non-owners | P0 |
| SEC-007 | RBAC | Custom role permissions are enforced | P0 |
| SEC-008 | RBAC | Impersonation is scoped to client data | P0 |

### Data Isolation Tests

| Test ID | Category | Test Description | Priority |
|---------|----------|------------------|----------|
| SEC-009 | Isolation | Agency A cannot access Agency B clients | P0 |
| SEC-010 | Isolation | Org A cannot access Org B data | P0 |
| SEC-011 | Isolation | Impersonation queries scoped to client org | P0 |
| SEC-012 | Isolation | API responses filter by organization | P0 |
| SEC-013 | Audit | All data access is logged | P0 |
| SEC-014 | Audit | Audit logs cannot be modified | P0 |

### Input Validation Tests

| Test ID | Category | Test Description | Priority |
|---------|----------|------------------|----------|
| SEC-015 | SQLi | SQL injection attempts are blocked | P0 |
| SEC-016 | XSS | Script injection is sanitized | P0 |
| SEC-017 | CSRF | CSRF tokens are validated | P0 |
| SEC-018 | RateLimit | Rate limiting prevents abuse | P0 |
| SEC-019 | FileUpload | Malicious file uploads rejected | P0 |
| SEC-020 | Path | Path traversal attempts blocked | P0 |

### SSO Security Tests

| Test ID | Category | Test Description | Priority |
|---------|----------|------------------|----------|
| SEC-021 | SSO | SAML assertions are validated | P0 |
| SEC-022 | SSO | Signature verification works | P0 |
| SEC-023 | SSO | Replay attacks are prevented | P0 |
| SEC-024 | SSO | SSO enforcement blocks password login | P0 |

---

## Integration Testing

### API Integration Tests

| Test ID | Integration | Test Description | Priority |
|---------|-------------|------------------|----------|
| INT-001 | Agency API | All CRUD endpoints work end-to-end | P0 |
| INT-002 | Enterprise API | All CRUD endpoints work end-to-end | P0 |
| INT-003 | ROI API | Attribution events flow correctly | P0 |
| INT-004 | Webhooks | Webhook events are delivered | P1 |
| INT-005 | Bulk Actions | Async processing completes | P0 |

### External Service Integration

| Test ID | Service | Test Description | Priority |
|---------|---------|------------------|----------|
| INT-006 | Email | Invitation emails are sent | P0 |
| INT-007 | Email | Custom sender domain works | P1 |
| INT-008 | Stripe | Billing sync is correct | P0 |
| INT-009 | Stripe | Invoice generation works | P1 |
| INT-010 | SSO | SAML IdP integration works | P0 |
| INT-011 | SSO | OIDC provider integration works | P0 |
| INT-012 | CDN | White-label assets are served | P1 |
| INT-013 | DNS | Custom domain verification works | P1 |

---

## Manual QA Checklist

### Story 14-AGENCY

- [ ] Agency dashboard displays correct client count
- [ ] Client list pagination works
- [ ] Client search/filter works
- [ ] Create client form validates all fields
- [ ] Client invitation email received
- [ ] Impersonation banner appears with client name
- [ ] Exit impersonation returns to agency
- [ ] White-label logo upload works
- [ ] Color picker updates preview
- [ ] Custom domain shows DNS instructions
- [ ] Template library loads templates
- [ ] Apply template to client works
- [ ] Bulk action executes on multiple clients
- [ ] Billing shows correct margins
- [ ] Invoice history displays

### Story 15-ENTERPRISE

- [ ] Team member list shows all users
- [ ] Invite member sends email
- [ ] Invitation acceptance works
- [ ] Role change takes effect immediately
- [ ] Remove member with confirmation
- [ ] Cannot remove last owner
- [ ] Create custom role with permissions
- [ ] Assign custom role to user
- [ ] Permission enforcement works
- [ ] SSO configuration saves
- [ ] SSO test login works
- [ ] Enforce SSO blocks password
- [ ] MFA requirement prompts setup
- [ ] Password policy enforced on change
- [ ] IP whitelist blocks outside IPs
- [ ] Session limit terminates old session
- [ ] Audit log filters work
- [ ] Audit log export generates file
- [ ] GDPR export request created
- [ ] GDPR deletion request created

### Story 16-STRATEGIC-DIFFERENTIATION

- [ ] Industry selection during onboarding
- [ ] Industry templates load
- [ ] Template use creates brief
- [ ] Variables substituted correctly
- [ ] ROI dashboard shows metrics
- [ ] ROI chart renders
- [ ] Attribution events display
- [ ] Autopilot toggle enables/disables
- [ ] Autopilot settings save
- [ ] Competitor URL analysis works
- [ ] Improvement opportunities shown
- [ ] Content steal job starts
- [ ] Agency portal dashboard loads
- [ ] Add client form works
- [ ] Commission calculation correct
- [ ] White-label branding applies
- [ ] Benchmarks comparison displays
- [ ] Recommendations actionable
- [ ] Free SEO tool works without login
- [ ] Email capture for full report

---

## Test Data Setup

### Database Fixtures

```sql
-- Agency Test Data
INSERT INTO agencies (id, organization_id, agency_name, agency_slug, max_clients)
VALUES ('test-agency-id', 'test-org-id', 'Test Agency', 'testagency', 50);

-- Agency Clients
INSERT INTO agency_clients (id, agency_id, client_organization_id, client_name, status, plan_tier)
VALUES
  ('client-1', 'test-agency-id', 'client-org-1', 'Client One', 'active', 'professional'),
  ('client-2', 'test-agency-id', 'client-org-2', 'Client Two', 'active', 'starter'),
  ('client-3', 'test-agency-id', 'client-org-3', 'Client Three', 'paused', 'professional');

-- White Label Settings
INSERT INTO white_label_settings (id, agency_id, brand_name, primary_color)
VALUES ('wl-1', 'test-agency-id', 'Test Brand', '#3b82f6');

-- Custom Roles
INSERT INTO custom_roles (id, organization_id, name, description, base_role)
VALUES ('role-1', 'test-org-id', 'Content Manager', 'Can manage content only', 'editor');

-- Role Permissions
INSERT INTO role_permissions (custom_role_id, permission, granted)
VALUES
  ('role-1', 'content.view', true),
  ('role-1', 'content.create', true),
  ('role-1', 'content.edit', true),
  ('role-1', 'leads.view', false);

-- Audit Log Entries
INSERT INTO audit_log (organization_id, user_id, action, resource_type, success)
VALUES
  ('test-org-id', 'user-1', 'content.publish', 'article', true),
  ('test-org-id', 'user-1', 'team.invite', 'user', true);

-- Industry Templates
INSERT INTO industry_templates (id, industry_id, name, template_type, outline_template)
VALUES ('template-1', 'accounting-id', 'Tax Guide Template', 'BLOG_POST', '{}');
```

### Mock Services

```javascript
// Mock SAML IdP
export const mockSamlIdp = {
  metadata: '<?xml version="1.0"?>...',
  ssoUrl: 'https://mock-idp.test/sso',
  certificate: '-----BEGIN CERTIFICATE-----...'
};

// Mock Email Service
export const mockEmailService = {
  sendInvitation: jest.fn().mockResolvedValue({ messageId: 'msg-123' }),
  sendNotification: jest.fn().mockResolvedValue({ messageId: 'msg-456' })
};

// Mock Stripe
export const mockStripe = {
  createCustomer: jest.fn().mockResolvedValue({ id: 'cus_123' }),
  createInvoice: jest.fn().mockResolvedValue({ id: 'inv_123' })
};
```

---

## CI/CD Integration

### GitHub Actions Workflow

```yaml
name: Test Suite

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]

jobs:
  backend-tests:
    runs-on: ubuntu-latest
    services:
      postgres:
        image: postgres:15
        env:
          POSTGRES_DB: growlyt_test
          POSTGRES_USER: test
          POSTGRES_PASSWORD: test
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: '21'
          distribution: 'temurin'
      - name: Run Backend Tests
        run: |
          cd growlyt-backend
          ./mvnw test -P test
      - name: Generate Coverage Report
        run: ./mvnw jacoco:report
      - name: Upload Coverage
        uses: codecov/codecov-action@v3

  frontend-tests:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: '20'
      - name: Install Dependencies
        run: |
          cd growlyt-frontend
          npm ci
      - name: Run Unit Tests
        run: npm run test:coverage
      - name: Upload Coverage
        uses: codecov/codecov-action@v3

  e2e-tests:
    runs-on: ubuntu-latest
    needs: [backend-tests, frontend-tests]
    steps:
      - uses: actions/checkout@v4
      - name: Setup Environment
        run: docker-compose -f docker-compose.test.yml up -d
      - name: Run E2E Tests
        run: |
          cd growlyt-frontend
          npm run test:e2e
      - name: Upload Test Results
        uses: actions/upload-artifact@v3
        with:
          name: playwright-report
          path: growlyt-frontend/playwright-report
```

### Coverage Requirements

| Module | Minimum Coverage |
|--------|------------------|
| Agency Services | 85% |
| Enterprise Services | 90% |
| Differentiation Services | 80% |
| Security Components | 95% |
| Frontend Components | 80% |

---

## Appendix: Test File Locations

### Backend Tests
```
growlyt-backend/src/test/java/com/growlyt/module/
├── agency/
│   ├── service/
│   │   ├── AgencyServiceTest.java
│   │   ├── ImpersonationServiceTest.java
│   │   ├── WhiteLabelServiceTest.java
│   │   ├── TemplateServiceTest.java
│   │   ├── BulkActionServiceTest.java
│   │   └── AgencyBillingServiceTest.java
│   └── controller/
│       └── AgencyControllerTest.java
├── enterprise/
│   ├── service/
│   │   ├── TeamManagementServiceTest.java
│   │   ├── CustomRoleServiceTest.java
│   │   ├── SsoServiceTest.java
│   │   ├── SecuritySettingsServiceTest.java
│   │   ├── EnterpriseAuditServiceTest.java
│   │   ├── GdprServiceTest.java
│   │   └── CollaborationServiceTest.java
│   └── security/
│       └── PermissionEnforcementTest.java
└── differentiation/
    ├── service/
    │   ├── IndustryServiceTest.java
    │   ├── ContentRoiServiceTest.java
    │   ├── AutopilotServiceTest.java
    │   ├── CompetitorStealServiceTest.java
    │   ├── AgencyPartnerServiceTest.java
    │   ├── IndustryBenchmarkServiceTest.java
    │   └── FreeToolsServiceTest.java
    └── controller/
        └── FreeToolsControllerTest.java
```

### Frontend Tests
```
growlyt-frontend/src/__tests__/
├── agency/
│   ├── agency-dashboard.test.tsx
│   ├── client-management.test.tsx
│   ├── impersonation-banner.test.tsx
│   ├── white-label-settings.test.tsx
│   ├── template-library.test.tsx
│   └── billing-dashboard.test.tsx
├── enterprise/
│   ├── team-page.test.tsx
│   ├── roles-editor.test.tsx
│   ├── sso-configuration.test.tsx
│   ├── security-settings.test.tsx
│   ├── audit-log.test.tsx
│   └── gdpr-dashboard.test.tsx
├── differentiation/
│   ├── industry-selector.test.tsx
│   ├── roi-dashboard.test.tsx
│   ├── autopilot-config.test.tsx
│   ├── competitor-steal.test.tsx
│   ├── agency-portal.test.tsx
│   ├── benchmarks-dashboard.test.tsx
│   └── free-tools.test.tsx
└── e2e/
    ├── agency.spec.ts
    ├── enterprise.spec.ts
    └── differentiation.spec.ts
```

---

## 36. MOD-18: AI Video Content Engine Testing

### 36.1 Executive Summary

| Component | Implementation | Status |
|-----------|---------------|--------|
| Backend API | 8 Controllers, 9 Services | 95% |
| Frontend UI | 7 Pages | 95% |
| Navigation | /video layout | Complete |
| Seed Data | Providers, Avatars, Voices, Templates | Complete |

**Missing:** Voice Studio page (`/video/voices/page.tsx`)

### 36.2 Backend API Tests

#### Video Projects API

| Test ID | Test Case | Endpoint | Expected Result |
|---------|-----------|----------|-----------------|
| VE-01 | List video projects | `GET /api/v1/organizations/{orgId}/video/projects` | 200 OK, paginated list |
| VE-02 | Create video project | `POST /api/v1/organizations/{orgId}/video/projects` | 201 Created |
| VE-03 | Get video project by ID | `GET /api/v1/organizations/{orgId}/video/projects/{id}` | 200 OK with project details |
| VE-04 | Update video project | `PUT /api/v1/organizations/{orgId}/video/projects/{id}` | 200 OK |
| VE-05 | Delete video project | `DELETE /api/v1/organizations/{orgId}/video/projects/{id}` | 204 No Content |

#### Avatars API

| Test ID | Test Case | Endpoint | Expected Result |
|---------|-----------|----------|-----------------|
| VE-06 | List stock avatars | `GET /api/v1/organizations/{orgId}/video/avatars` | Returns seeded stock avatars |
| VE-07 | Create custom avatar | `POST /api/v1/organizations/{orgId}/video/avatars` | 201 Created |
| VE-08 | Get avatar by ID | `GET /api/v1/organizations/{orgId}/video/avatars/{id}` | 200 OK |
| VE-09 | Update avatar | `PUT /api/v1/organizations/{orgId}/video/avatars/{id}` | 200 OK |
| VE-10 | Delete avatar | `DELETE /api/v1/organizations/{orgId}/video/avatars/{id}` | 204 No Content |

#### Voice Profiles API

| Test ID | Test Case | Endpoint | Expected Result |
|---------|-----------|----------|-----------------|
| VE-11 | List voice profiles | `GET /api/v1/organizations/{orgId}/video/voices` | Returns seeded voice profiles |
| VE-12 | Create voice profile | `POST /api/v1/organizations/{orgId}/video/voices` | 201 Created |
| VE-13 | Preview voice | `POST /api/v1/organizations/{orgId}/video/voices/{id}/preview` | 200 OK with audio URL |

#### AI Providers API

| Test ID | Test Case | Endpoint | Expected Result |
|---------|-----------|----------|-----------------|
| VE-14 | Get AI providers | `GET /api/v1/organizations/{orgId}/video/providers` | Returns configured providers |
| VE-15 | Update provider config | `PUT /api/v1/organizations/{orgId}/video/providers/{id}` | 200 OK |
| VE-16 | Check provider health | `GET /api/v1/organizations/{orgId}/video/providers/{id}/health` | 200 OK with health status |

#### Video Generation API

| Test ID | Test Case | Endpoint | Expected Result |
|---------|-----------|----------|-----------------|
| VE-17 | Trigger generation | `POST /api/v1/organizations/{orgId}/video/projects/{id}/generate` | 202 Accepted, async job |
| VE-18 | Get generation status | `GET /api/v1/organizations/{orgId}/video/projects/{id}/status` | 200 OK with status |
| VE-19 | Cancel generation | `POST /api/v1/organizations/{orgId}/video/projects/{id}/cancel` | 200 OK |

#### Short-Form Video API

| Test ID | Test Case | Endpoint | Expected Result |
|---------|-----------|----------|-----------------|
| VE-20 | Create short-form batch | `POST /api/v1/organizations/{orgId}/video/shorts/batch` | 200 OK with queue IDs |
| VE-21 | List shorts | `GET /api/v1/organizations/{orgId}/video/shorts` | 200 OK, paginated |
| VE-22 | Get short by ID | `GET /api/v1/organizations/{orgId}/video/shorts/{id}` | 200 OK |

#### Analytics API

| Test ID | Test Case | Endpoint | Expected Result |
|---------|-----------|----------|-----------------|
| VE-23 | Dashboard metrics | `GET /api/v1/organizations/{orgId}/video/analytics/dashboard` | 200 OK with metrics |
| VE-24 | Platform breakdown | `GET /api/v1/organizations/{orgId}/video/analytics/platforms` | 200 OK |
| VE-25 | Video performance | `GET /api/v1/organizations/{orgId}/video/analytics/{videoId}` | 200 OK |

### 36.3 Frontend UI Tests

| Test ID | Screen | Test Case | Steps |
|---------|--------|-----------|-------|
| VE-UI-01 | Dashboard | Load dashboard | Navigate to /video, verify stats cards, recent projects, quick actions |
| VE-UI-02 | Dashboard | Quick action navigation | Click each quick action button, verify navigation |
| VE-UI-03 | Create | Multi-step wizard | Complete video creation wizard (type→content→avatar→voice→settings) |
| VE-UI-04 | Editor | Load project | Open existing project, verify timeline, scenes, script panel |
| VE-UI-05 | Avatars | List stock avatars | Verify seeded avatars display with images/previews |
| VE-UI-06 | Avatars | Create custom avatar | Upload photo, verify avatar generation |
| VE-UI-07 | Shorts | Batch generation | Select multiple articles, generate shorts batch |
| VE-UI-08 | Analytics | Metrics display | Verify platform breakdown, time-series charts |
| VE-UI-09 | Settings | Provider configuration | Test provider tier selection, API key inputs |
| VE-UI-10 | Navigation | All sub-routes | Verify all /video/* routes load without errors |

### 36.4 Seed Data Verification

```sql
-- AI Video Providers (verify in database)
SELECT name, provider_type, provider_code, tier, is_enabled
FROM ai_video_providers WHERE organization_id IS NULL;
-- Expected: Chatterbox, Hallo3, LivePortrait, SadTalker, HeyGen, Fish Audio, ElevenLabs, Groq

-- Stock Avatars
SELECT name, avatar_type, gender, style FROM avatars WHERE is_stock = true;
-- Expected: Sarah, James, Emma, Michael, Lisa (5 avatars)

-- Stock Voice Profiles
SELECT name, gender, language, provider_code FROM voice_profiles WHERE is_stock = true;
-- Expected: 6 voices (EN-US, EN-GB, ES, DE)

-- Video Templates
SELECT name, video_type, video_format FROM video_templates WHERE is_stock = true;
-- Expected: 5 templates
```

---

## 37. MOD-20: AI-Powered Paid Ads Manager Testing

### 37.1 Executive Summary

| Component | Implementation | Status |
|-----------|---------------|--------|
| Backend API | 5 Controllers, 5 Services | 70% |
| Frontend UI | 8 Pages | 80% |
| Navigation | /ads layout | Complete |
| Seed Data | AI Providers, Platform configs | Complete |

**Missing Components:**
- Bid optimization engine (0%)
- Competitor ad intelligence service
- Platform OAuth full implementation
- AI campaign wizard

### 37.2 Backend API Tests

#### Campaign Management API

| Test ID | Test Case | Endpoint | Expected Result |
|---------|-----------|----------|-----------------|
| PA-01 | List campaigns | `GET /api/v1/organizations/{orgId}/ads/campaigns` | 200 OK, paginated list |
| PA-02 | Create campaign | `POST /api/v1/organizations/{orgId}/ads/campaigns` | 201 Created |
| PA-03 | Get campaign by ID | `GET /api/v1/organizations/{orgId}/ads/campaigns/{id}` | 200 OK with campaign details |
| PA-04 | Update campaign | `PUT /api/v1/organizations/{orgId}/ads/campaigns/{id}` | 200 OK |
| PA-05 | Delete campaign | `DELETE /api/v1/organizations/{orgId}/ads/campaigns/{id}` | 204 No Content |
| PA-06 | Launch campaign | `POST /api/v1/organizations/{orgId}/ads/campaigns/{id}/launch` | 200 OK, status=ACTIVE |
| PA-07 | Pause campaign | `POST /api/v1/organizations/{orgId}/ads/campaigns/{id}/pause` | 200 OK, status=PAUSED |

#### Creative Studio API

| Test ID | Test Case | Endpoint | Expected Result |
|---------|-----------|----------|-----------------|
| PA-08 | Generate ad copy | `POST /api/v1/organizations/{orgId}/ads/creatives/generate` | 200 OK with variations |
| PA-09 | Generate ad image | `POST /api/v1/organizations/{orgId}/ads/creatives/generate` (type=image) | 200 OK with image URLs |
| PA-10 | List creatives | `GET /api/v1/organizations/{orgId}/ads/creatives` | 200 OK, paginated |
| PA-11 | Get creative by ID | `GET /api/v1/organizations/{orgId}/ads/creatives/{id}` | 200 OK |
| PA-12 | Update creative | `PUT /api/v1/organizations/{orgId}/ads/creatives/{id}` | 200 OK |

#### Audience Builder API

| Test ID | Test Case | Endpoint | Expected Result |
|---------|-----------|----------|-----------------|
| PA-13 | List audiences | `GET /api/v1/organizations/{orgId}/ads/audiences` | 200 OK |
| PA-14 | Create audience | `POST /api/v1/organizations/{orgId}/ads/audiences` | 201 Created |
| PA-15 | Get audience by ID | `GET /api/v1/organizations/{orgId}/ads/audiences/{id}` | 200 OK |
| PA-16 | Update audience | `PUT /api/v1/organizations/{orgId}/ads/audiences/{id}` | 200 OK |

#### Analytics API

| Test ID | Test Case | Endpoint | Expected Result |
|---------|-----------|----------|-----------------|
| PA-17 | Dashboard metrics | `GET /api/v1/organizations/{orgId}/ads/dashboard` | 200 OK with stats |
| PA-18 | Campaign analytics | `GET /api/v1/organizations/{orgId}/ads/analytics/campaigns/{id}` | 200 OK |
| PA-19 | Platform breakdown | `GET /api/v1/organizations/{orgId}/ads/analytics/platforms` | 200 OK |

#### Platform Integration API

| Test ID | Test Case | Endpoint | Expected Result |
|---------|-----------|----------|-----------------|
| PA-20 | Get OAuth URL (Google) | `GET /api/v1/organizations/{orgId}/ads/platforms/google-ads/oauth/url` | 200 OK with auth URL |
| PA-21 | Get OAuth URL (Meta) | `GET /api/v1/organizations/{orgId}/ads/platforms/meta/oauth/url` | 200 OK with auth URL |
| PA-22 | List connections | `GET /api/v1/organizations/{orgId}/ads/platforms/connections` | 200 OK |
| PA-23 | Disconnect platform | `DELETE /api/v1/organizations/{orgId}/ads/platforms/connections/{id}` | 204 No Content |

### 37.3 Frontend UI Tests

| Test ID | Screen | Test Case | Steps |
|---------|--------|-----------|-------|
| PA-UI-01 | Dashboard | Load dashboard | Navigate to /ads, verify metrics cards, campaign list |
| PA-UI-02 | Campaigns | List campaigns | Verify campaign list with status, budget, metrics |
| PA-UI-03 | Campaigns | Create campaign | Complete campaign creation flow |
| PA-UI-04 | Creatives | Generate ad copy | Use AI to generate ad copy variations |
| PA-UI-05 | Creatives | Generate ad image | Use AI to generate ad images |
| PA-UI-06 | Audiences | Create audience | Create custom audience with targeting |
| PA-UI-07 | Optimizer | View recommendations | Verify budget optimization suggestions display |
| PA-UI-08 | Analytics | Metrics display | Verify charts, platform breakdown, ROAS |
| PA-UI-09 | Competitors | Ad spy gallery | Verify competitor ads display (if data exists) |
| PA-UI-10 | Settings | Platform connect | Test OAuth flow initiation for Google/Meta |

### 37.4 Seed Data Verification

```sql
-- AI Ad Providers (verify FREE tier providers)
SELECT name, provider_type, tier, quality_score, is_enabled
FROM ai_ad_providers WHERE tier IN ('FREE', 'FREE_CLOUD');
-- Expected: Groq (LLM), Pollinations (IMAGE), HuggingFace (UPSCALER)

-- Provider configurations
SELECT name, provider_type, tier, cost_per_request
FROM ai_ad_providers ORDER BY provider_type, tier;
```

---

## 38. MOD-21: AI Sales Engine Testing

### 38.1 Executive Summary

| Component | Implementation | Status |
|-----------|---------------|--------|
| Backend API | 8 Controllers, 7 Services | 80% |
| Frontend UI | 7 Pages + Types + API Client | 70% |
| Navigation | /sales layout | Complete |
| Seed Data | Providers | Complete |

**Missing Components:**
- ChatterboxTTS, OrpheusTTS, WhisperMLX provider implementations
- Twilio integration
- Real-time voice call engine
- SMS/WhatsApp outreach service
- WebSocket for live calls

### 38.2 Backend API Tests

#### Lead Management API

| Test ID | Test Case | Endpoint | Expected Result |
|---------|-----------|----------|-----------------|
| SE-01 | List leads | `GET /api/v1/organizations/{orgId}/sales/leads` | 200 OK, paginated |
| SE-02 | Import leads CSV | `POST /api/v1/organizations/{orgId}/sales/leads/import` | 200 OK with import stats |
| SE-03 | Create lead | `POST /api/v1/organizations/{orgId}/sales/leads` | 201 Created |
| SE-04 | Get lead by ID | `GET /api/v1/organizations/{orgId}/sales/leads/{id}` | 200 OK |
| SE-05 | Update lead | `PUT /api/v1/organizations/{orgId}/sales/leads/{id}` | 200 OK |
| SE-06 | Delete lead | `DELETE /api/v1/organizations/{orgId}/sales/leads/{id}` | 204 No Content |
| SE-07 | Validate lead | `POST /api/v1/organizations/{orgId}/sales/leads/{id}/validate` | 200 OK with validation |
| SE-08 | Enrich lead | `POST /api/v1/organizations/{orgId}/sales/leads/{id}/enrich` | 200 OK with enrichment |
| SE-09 | Score lead | `POST /api/v1/organizations/{orgId}/sales/leads/{id}/score` | 200 OK with score |
| SE-10 | Get hot leads | `GET /api/v1/organizations/{orgId}/sales/leads/hot` | 200 OK, priority=HOT |

#### Voice Agents API

| Test ID | Test Case | Endpoint | Expected Result |
|---------|-----------|----------|-----------------|
| SE-11 | List voice agents | `GET /api/v1/organizations/{orgId}/sales/voice-agents` | 200 OK |
| SE-12 | Create voice agent | `POST /api/v1/organizations/{orgId}/sales/voice-agents` | 201 Created |
| SE-13 | Get voice agent | `GET /api/v1/organizations/{orgId}/sales/voice-agents/{id}` | 200 OK |
| SE-14 | Update voice agent | `PUT /api/v1/organizations/{orgId}/sales/voice-agents/{id}` | 200 OK |
| SE-15 | Preview voice | `POST /api/v1/organizations/{orgId}/sales/voice-agents/{id}/preview` | 200 OK with audio URL |

#### Voice Calls API

| Test ID | Test Case | Endpoint | Expected Result |
|---------|-----------|----------|-----------------|
| SE-16 | List calls | `GET /api/v1/organizations/{orgId}/sales/calls` | 200 OK, paginated |
| SE-17 | Initiate call | `POST /api/v1/organizations/{orgId}/sales/calls` | 201 Created/202 Accepted |
| SE-18 | Get call details | `GET /api/v1/organizations/{orgId}/sales/calls/{id}` | 200 OK with transcript |
| SE-19 | End call | `POST /api/v1/organizations/{orgId}/sales/calls/{id}/end` | 200 OK |
| SE-20 | Get call queue | `GET /api/v1/organizations/{orgId}/sales/calls/queue` | 200 OK |

#### Sales Scripts API

| Test ID | Test Case | Endpoint | Expected Result |
|---------|-----------|----------|-----------------|
| SE-21 | List scripts | `GET /api/v1/organizations/{orgId}/sales/scripts` | 200 OK |
| SE-22 | Create script | `POST /api/v1/organizations/{orgId}/sales/scripts` | 201 Created |
| SE-23 | Update script | `PUT /api/v1/organizations/{orgId}/sales/scripts/{id}` | 200 OK |

#### Compliance API

| Test ID | Test Case | Endpoint | Expected Result |
|---------|-----------|----------|-----------------|
| SE-24 | Check DNC | `POST /api/v1/organizations/{orgId}/sales/compliance/check` | 200 OK with DNC status |
| SE-25 | List DNC entries | `GET /api/v1/organizations/{orgId}/sales/compliance/dnc` | 200 OK |
| SE-26 | Add to DNC | `POST /api/v1/organizations/{orgId}/sales/compliance/dnc` | 201 Created |

#### Email Outreach API

| Test ID | Test Case | Endpoint | Expected Result |
|---------|-----------|----------|-----------------|
| SE-27 | List sequences | `GET /api/v1/organizations/{orgId}/sales/email-sequences` | 200 OK |
| SE-28 | Create sequence | `POST /api/v1/organizations/{orgId}/sales/email-sequences` | 201 Created |
| SE-29 | Start sequence | `POST /api/v1/organizations/{orgId}/sales/email-sequences/{id}/start` | 200 OK |

#### Analytics API

| Test ID | Test Case | Endpoint | Expected Result |
|---------|-----------|----------|-----------------|
| SE-30 | Dashboard analytics | `GET /api/v1/organizations/{orgId}/sales/analytics/dashboard` | 200 OK with metrics |
| SE-31 | Call analytics | `GET /api/v1/organizations/{orgId}/sales/analytics/calls` | 200 OK |
| SE-32 | Conversion funnel | `GET /api/v1/organizations/{orgId}/sales/analytics/funnel` | 200 OK |

### 38.3 Frontend UI Tests

| Test ID | Screen | Test Case | Steps |
|---------|--------|-----------|-------|
| SE-UI-01 | Dashboard | Load dashboard | Navigate to /sales, verify funnel, metrics |
| SE-UI-02 | Lead Intelligence | Import CSV | Upload leads CSV, verify import results |
| SE-UI-03 | Lead Intelligence | Lead scoring display | Verify score breakdown (fit, intent, timing) |
| SE-UI-04 | Voice Agents | List agents | Verify voice agents list with performance stats |
| SE-UI-05 | Voice Agents | Create agent | Create new voice agent with settings |
| SE-UI-06 | Call Center | View call queue | Verify queued calls display with priority |
| SE-UI-07 | Email Sequences | Create sequence | Create multi-step email sequence |
| SE-UI-08 | Meeting Scheduler | View meetings | Verify upcoming meetings calendar |
| SE-UI-09 | Compliance | DNC check | Test phone number compliance check |
| SE-UI-10 | Navigation | All sub-routes | Verify all /sales/* routes load without errors |

### 38.4 Seed Data Verification

```sql
-- Sales AI Providers
SELECT provider_code, provider_type, name, tier, quality_score, is_enabled
FROM sales_ai_providers ORDER BY provider_type;
-- Expected:
-- CHATTERBOX | TTS | Chatterbox TTS | LOCAL_DEV | 95
-- ORPHEUS | TTS | Orpheus TTS | LOCAL_DEV | 93
-- WHISPER_MLX | STT | Whisper MLX | LOCAL_DEV | 95
-- GROQ | CONVERSATION | Groq LLM | FREE | 92
-- TWILIO | TELEPHONY | Twilio | PAY_PER_USE | 99
```

---

## 39. Integration Tests (MOD-18, MOD-20, MOD-21)

### 39.1 Cross-Module Integration Tests

| Test ID | Integration | Test Case | Expected Result |
|---------|-------------|-----------|-----------------|
| INT-01 | Video→Content | Create video from article | Article content populates video script |
| INT-02 | Ads→Video | Video ad creative | Video engine provides video for ad creative |
| INT-03 | Sales→Leads | Lead sync | Sales leads sync with MOD-06 lead management |
| INT-04 | Video→Analytics | Video metrics | Video performance feeds unified analytics |
| INT-05 | Ads→Analytics | Ad metrics | Campaign performance feeds unified analytics |
| INT-06 | Sales→Analytics | Sales metrics | Call/conversion metrics feed analytics |
| INT-07 | Sales→Email | Email sequences | Email engine integration for outreach |

### 39.2 Test Execution Order

1. **Database Verification** - Run seed data queries
2. **Backend API Smoke Tests** - Test all endpoints return expected status codes
3. **Frontend Navigation** - Verify all routes load without errors
4. **CRUD Operations** - Test create/read/update/delete for each entity
5. **AI Generation Features** - Test video/ad copy/image generation
6. **Integration Points** - Test cross-module features

---

## 40. Test Results

### Test Execution Status: 2026-01-19

**BLOCKER**: Backend compilation errors prevent API testing. The following issues must be resolved:

#### MOD-18 Video Engine Compilation Issues
| File | Issue |
|------|-------|
| ShortFormService.java | Missing `getVideoFormat()`, `getTargetDurationSeconds()` in GenerateShortsFromArticleRequest |
| ShortFormService.java | Missing `message()` method in VideoGenerationStatusResponse builder |

#### MOD-21 AI Sales Engine Compilation Issues
| File | Issue |
|------|-------|
| VoiceAgentService.java | UUID vs Long type mismatches (OrganizationRepository.findById returns UUID) |
| SalesMeetingService.java | Missing `getOrganizationId()`, `setOrganizationId()` on entities |
| SalesMeetingService.java | Missing `getStartTime()`, `getEndTime()` - entity uses `scheduledAt` + `durationMinutes` |
| SalesMeetingService.java | Missing `setBookedByCallId()` method |
| SalesMeetingService.java | Missing `findByFilters()` in repository |
| RescheduleMeetingRequest.java | Missing `getNewStartTime()`, `getNewEndTime()` methods |

### Fixes Applied During Testing Session

The following DTO/Entity fixes were applied but additional fixes are required:

1. ✅ Added `EmailValidationResult`, `PhoneValidationResult` to ValidateLeadResponse
2. ✅ Added `LeadMetrics`, `CallMetrics`, `EmailMetrics`, `MeetingMetrics`, `DailyMetric`, `TopPerformer` to SalesDashboardResponse
3. ✅ Added `SummaryMetrics`, `DataPoint` to SalesAnalyticsResponse
4. ✅ Added `PhoneStatus`, `EmailStatus`, `ConsentStatus`, `ConsentInfo`, `AllowedActions` to ComplianceCheckResponse
5. ✅ Added `VoiceOption` record to TTSProvider interface
6. ✅ Created SalesComplianceResponse DTO
7. ✅ Fixed CreateSalesScriptRequest structure
8. ✅ Fixed EmailOutreachMapper to match entity structure
9. ✅ Fixed VoicePreviewRequest and VoicePreviewResponse DTOs
10. ✅ Fixed CreateMeetingRequest with getLeadId() method
11. ✅ Updated VoiceAgentService to use Organization relationship

### 40.1 MOD-18 Video Engine Test Results

| Test ID | Status | Notes | Date |
|---------|--------|-------|------|
| VE-01 to VE-25 | 🚫 Blocked | Compilation errors in ShortFormService | 2026-01-19 |

### 40.2 MOD-20 Paid Ads Engine Test Results

| Test ID | Status | Notes | Date |
|---------|--------|-------|------|
| PA-01 to PA-23 | 🚫 Blocked | Depends on shared modules with compilation errors | 2026-01-19 |

### 40.3 MOD-21 AI Sales Engine Test Results

| Test ID | Status | Notes | Date |
|---------|--------|-------|------|
| SE-01 to SE-32 | 🚫 Blocked | Multiple compilation errors in service layer | 2026-01-19 |

---

## 41. Known Issues and Gaps

### 41.1 MOD-18 Video Engine
1. **Voice Studio page missing** - `/video/voices/page.tsx` needs to be created
2. **External provider integrations** - HeyGen, Synthesia, ElevenLabs need actual API implementations
3. **Video composition** - FFmpeg integration for scene stitching not fully implemented
4. **Unit tests** - No test coverage

### 41.2 MOD-20 Paid Ads Engine
1. **Bid optimization engine** - Not implemented (0%)
2. **Competitor ad intelligence** - Service not implemented
3. **Platform sync** - OAuth skeleton only, actual sync incomplete
4. **AI campaign wizard** - Not implemented
5. **Unit tests** - No test coverage

### 41.3 MOD-21 AI Sales Engine
1. **Provider implementations** - ChatterboxTTS, OrpheusTTS, WhisperMLX, Twilio not coded
2. **Real-time voice call engine** - Not implemented
3. **SMS/WhatsApp outreach** - API defined but service missing
4. **WebSocket for live calls** - Not implemented
5. **Unit tests** - No test coverage
