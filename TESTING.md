# Growlyt Manual Testing Guide

This document provides comprehensive manual testing instructions for the completed Foundation (01), Onboarding (02), and Website Engine (03) stories.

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

Follow the checklists to ensure comprehensive coverage of all functionality.
