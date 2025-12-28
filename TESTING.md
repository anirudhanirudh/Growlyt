# Growlyt Manual Testing Guide

This document provides comprehensive manual testing instructions for the completed Foundation (01), Onboarding (02), Website Engine (03), Content Engine (04), SEO Engine (05), Lead Management (06), and Competitor Intelligence (07) stories.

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

**Test Objective:** Verify registered users can log in.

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

Follow the checklists to ensure comprehensive coverage of all functionality.
