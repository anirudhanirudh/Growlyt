# MOD-14: Integration Hub

## Module Overview

**Purpose**: Provide a unified integration platform connecting Growlyt with CRMs, email marketing platforms, payment processors, scheduling tools, and other business applications through native integrations, APIs, and webhooks.

**Outcomes**:
- Seamless data flow between Growlyt and external systems
- Bi-directional sync with major CRM platforms
- Payment processing via Stripe for subscriptions
- Developer-friendly REST API and webhook system
- Zapier/Make compatibility for custom workflows

**Screens**:
- Integration Hub Dashboard
- Native Integrations Catalog
- Integration Configuration
- API Keys Management
- Webhook Configuration
- API Documentation
- API Usage Analytics
- Data Import/Export

**APIs**:
- `GET /api/v1/integrations` - List available integrations
- `GET /api/v1/integrations/connected` - List connected integrations
- `POST /api/v1/integrations/{type}/connect` - Connect integration
- `DELETE /api/v1/integrations/{id}` - Disconnect integration
- `PUT /api/v1/integrations/{id}/config` - Update config
- `POST /api/v1/integrations/{id}/sync` - Trigger sync
- `GET /api/v1/integrations/{id}/status` - Get sync status
- `GET /api/v1/api-keys` - List API keys
- `POST /api/v1/api-keys` - Create API key
- `DELETE /api/v1/api-keys/{id}` - Revoke API key
- `GET /api/v1/webhooks` - List webhooks
- `POST /api/v1/webhooks` - Create webhook
- `PUT /api/v1/webhooks/{id}` - Update webhook
- `DELETE /api/v1/webhooks/{id}` - Delete webhook
- `GET /api/v1/webhooks/{id}/logs` - Get webhook logs
- `POST /api/v1/import/{type}` - Import data
- `POST /api/v1/export/{type}` - Export data

**Entities**:
- `integrations` - Connected integrations
- `integration_sync_logs` - Sync history
- `api_keys` - API key management
- `webhooks` - Webhook configurations
- `webhook_deliveries` - Webhook delivery logs
- `import_jobs` - Import operations
- `export_jobs` - Export operations

**Dependencies**: MOD-01 (Infrastructure), MOD-02 (Auth)

**Non-Functional Notes**:
- API rate limiting: 1000 requests/hour per API key
- Webhook delivery timeout: 30 seconds
- Retry failed webhooks: 3 attempts with exponential backoff
- Encryption for all stored credentials

---

## Database Schema

```sql
-- Migration: V14.001__integration_hub_tables.sql

-- Connected integrations
CREATE TABLE integrations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    integration_type VARCHAR(50) NOT NULL, -- crm, email, payment, scheduling, analytics, etc.
    provider VARCHAR(50) NOT NULL, -- hubspot, salesforce, stripe, etc.
    name VARCHAR(100),
    credentials JSONB NOT NULL, -- encrypted API keys, tokens
    config JSONB DEFAULT '{}', -- integration-specific config
    sync_config JSONB DEFAULT '{}', -- what to sync, direction, frequency
    status VARCHAR(30) DEFAULT 'active', -- active, paused, error, disconnected
    last_sync_at TIMESTAMP,
    last_sync_status VARCHAR(30),
    last_sync_error TEXT,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    connected_by UUID REFERENCES users(id),
    UNIQUE(organization_id, provider)
);

CREATE INDEX idx_integrations_org ON integrations(organization_id);
CREATE INDEX idx_integrations_type ON integrations(organization_id, integration_type);
CREATE INDEX idx_integrations_provider ON integrations(provider);
CREATE INDEX idx_integrations_status ON integrations(organization_id, status);

-- Integration sync logs
CREATE TABLE integration_sync_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    integration_id UUID NOT NULL REFERENCES integrations(id) ON DELETE CASCADE,
    sync_type VARCHAR(30) NOT NULL, -- full, incremental, webhook
    direction VARCHAR(20) NOT NULL, -- inbound, outbound, bidirectional
    status VARCHAR(30) NOT NULL, -- started, completed, failed, partial
    started_at TIMESTAMP DEFAULT NOW(),
    completed_at TIMESTAMP,
    records_processed INTEGER DEFAULT 0,
    records_created INTEGER DEFAULT 0,
    records_updated INTEGER DEFAULT 0,
    records_failed INTEGER DEFAULT 0,
    error_details JSONB DEFAULT '[]',
    metadata JSONB DEFAULT '{}'
);

CREATE INDEX idx_integration_sync_logs_integration ON integration_sync_logs(integration_id);
CREATE INDEX idx_integration_sync_logs_date ON integration_sync_logs(integration_id, started_at DESC);

-- API keys for external access
CREATE TABLE api_keys (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    key_prefix VARCHAR(8) NOT NULL, -- first 8 chars for identification
    key_hash VARCHAR(255) NOT NULL, -- bcrypt hash of full key
    scopes JSONB DEFAULT '["read"]', -- read, write, admin
    rate_limit INTEGER DEFAULT 1000, -- requests per hour
    last_used_at TIMESTAMP,
    usage_count BIGINT DEFAULT 0,
    expires_at TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT NOW(),
    created_by UUID REFERENCES users(id)
);

CREATE INDEX idx_api_keys_org ON api_keys(organization_id);
CREATE INDEX idx_api_keys_prefix ON api_keys(key_prefix);
CREATE INDEX idx_api_keys_active ON api_keys(organization_id, is_active);

-- API usage tracking
CREATE TABLE api_usage (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    api_key_id UUID NOT NULL REFERENCES api_keys(id) ON DELETE CASCADE,
    endpoint VARCHAR(255) NOT NULL,
    method VARCHAR(10) NOT NULL,
    status_code INTEGER,
    response_time_ms INTEGER,
    request_size INTEGER,
    response_size INTEGER,
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_api_usage_key ON api_usage(api_key_id);
CREATE INDEX idx_api_usage_date ON api_usage(api_key_id, created_at DESC);
-- Partition by month for performance
-- CREATE TABLE api_usage_2024_01 PARTITION OF api_usage FOR VALUES FROM ('2024-01-01') TO ('2024-02-01');

-- Webhooks configuration
CREATE TABLE webhooks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    url VARCHAR(2000) NOT NULL,
    secret VARCHAR(255), -- for signature verification
    events JSONB NOT NULL, -- ["lead.created", "content.published"]
    headers JSONB DEFAULT '{}', -- custom headers to send
    is_active BOOLEAN DEFAULT TRUE,
    retry_count INTEGER DEFAULT 3,
    timeout_seconds INTEGER DEFAULT 30,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    created_by UUID REFERENCES users(id)
);

CREATE INDEX idx_webhooks_org ON webhooks(organization_id);
CREATE INDEX idx_webhooks_active ON webhooks(organization_id, is_active);

-- Webhook delivery logs
CREATE TABLE webhook_deliveries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    webhook_id UUID NOT NULL REFERENCES webhooks(id) ON DELETE CASCADE,
    event_type VARCHAR(100) NOT NULL,
    payload JSONB NOT NULL,
    attempt_number INTEGER DEFAULT 1,
    status VARCHAR(30) NOT NULL, -- pending, success, failed, retrying
    response_status_code INTEGER,
    response_body TEXT,
    response_time_ms INTEGER,
    error_message TEXT,
    next_retry_at TIMESTAMP,
    delivered_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_webhook_deliveries_webhook ON webhook_deliveries(webhook_id);
CREATE INDEX idx_webhook_deliveries_status ON webhook_deliveries(status);
CREATE INDEX idx_webhook_deliveries_retry ON webhook_deliveries(next_retry_at) WHERE status = 'retrying';
CREATE INDEX idx_webhook_deliveries_date ON webhook_deliveries(webhook_id, created_at DESC);

-- Import jobs
CREATE TABLE import_jobs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    import_type VARCHAR(50) NOT NULL, -- leads, content, keywords, analytics
    source_type VARCHAR(30) NOT NULL, -- file, api, integration
    source_details JSONB, -- file info or source config
    status VARCHAR(30) DEFAULT 'pending', -- pending, processing, completed, failed
    total_records INTEGER,
    processed_records INTEGER DEFAULT 0,
    successful_records INTEGER DEFAULT 0,
    failed_records INTEGER DEFAULT 0,
    error_log JSONB DEFAULT '[]',
    field_mapping JSONB, -- source to target field mapping
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT NOW(),
    created_by UUID REFERENCES users(id)
);

CREATE INDEX idx_import_jobs_org ON import_jobs(organization_id);
CREATE INDEX idx_import_jobs_status ON import_jobs(organization_id, status);

-- Export jobs
CREATE TABLE export_jobs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    export_type VARCHAR(50) NOT NULL, -- leads, content, analytics, full_backup
    format VARCHAR(20) NOT NULL, -- csv, json, xlsx, html
    filters JSONB DEFAULT '{}', -- what data to include
    status VARCHAR(30) DEFAULT 'pending', -- pending, processing, completed, failed
    total_records INTEGER,
    file_url VARCHAR(500),
    file_size INTEGER,
    expires_at TIMESTAMP,
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT NOW(),
    created_by UUID REFERENCES users(id)
);

CREATE INDEX idx_export_jobs_org ON export_jobs(organization_id);
CREATE INDEX idx_export_jobs_status ON export_jobs(organization_id, status);

-- Stripe customer mapping (for payments)
CREATE TABLE stripe_customers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    stripe_customer_id VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(255),
    name VARCHAR(255),
    default_payment_method_id VARCHAR(255),
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_stripe_customers_org ON stripe_customers(organization_id);
CREATE INDEX idx_stripe_customers_stripe ON stripe_customers(stripe_customer_id);

-- Subscriptions
CREATE TABLE subscriptions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    stripe_customer_id UUID REFERENCES stripe_customers(id),
    stripe_subscription_id VARCHAR(255) UNIQUE,
    plan_id VARCHAR(100) NOT NULL, -- starter, professional, enterprise
    status VARCHAR(30) NOT NULL, -- active, past_due, canceled, trialing
    current_period_start TIMESTAMP,
    current_period_end TIMESTAMP,
    cancel_at_period_end BOOLEAN DEFAULT FALSE,
    canceled_at TIMESTAMP,
    trial_start TIMESTAMP,
    trial_end TIMESTAMP,
    quantity INTEGER DEFAULT 1,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_subscriptions_org ON subscriptions(organization_id);
CREATE INDEX idx_subscriptions_status ON subscriptions(status);
CREATE INDEX idx_subscriptions_stripe ON subscriptions(stripe_subscription_id);

-- Update triggers
CREATE TRIGGER update_integrations_timestamp
    BEFORE UPDATE ON integrations
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_webhooks_timestamp
    BEFORE UPDATE ON webhooks
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_stripe_customers_timestamp
    BEFORE UPDATE ON stripe_customers
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_subscriptions_timestamp
    BEFORE UPDATE ON subscriptions
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
```

---

## API Specifications

### List Available Integrations
**Endpoint**: `GET /api/v1/integrations`
**Auth**: Bearer Token (Viewer+)
**Description**: Get catalog of available integrations

**Response (200)**:
```json
{
  "categories": [
    {
      "name": "CRM",
      "integrations": [
        {
          "provider": "hubspot",
          "name": "HubSpot",
          "description": "Sync leads, contacts, and deals with HubSpot CRM",
          "logo": "https://cdn.growlyt.com/integrations/hubspot.svg",
          "features": ["Lead sync", "Contact sync", "Deal tracking", "Activity logging"],
          "authType": "oauth2",
          "isConnected": true,
          "isPremium": false
        },
        {
          "provider": "salesforce",
          "name": "Salesforce",
          "description": "Enterprise CRM integration with full data sync",
          "logo": "https://cdn.growlyt.com/integrations/salesforce.svg",
          "features": ["Lead sync", "Contact sync", "Opportunity tracking", "Custom objects"],
          "authType": "oauth2",
          "isConnected": false,
          "isPremium": true
        }
      ]
    },
    {
      "name": "Email Marketing",
      "integrations": [
        {
          "provider": "mailchimp",
          "name": "Mailchimp",
          "description": "Sync subscribers and send email campaigns",
          "logo": "https://cdn.growlyt.com/integrations/mailchimp.svg",
          "features": ["List sync", "Subscriber management", "Campaign triggers"],
          "authType": "oauth2",
          "isConnected": false,
          "isPremium": false
        }
      ]
    },
    {
      "name": "Payment",
      "integrations": [
        {
          "provider": "stripe",
          "name": "Stripe",
          "description": "Process payments and manage subscriptions",
          "logo": "https://cdn.growlyt.com/integrations/stripe.svg",
          "features": ["Subscription billing", "Invoice management", "Revenue tracking"],
          "authType": "api_key",
          "isConnected": true,
          "isPremium": false
        }
      ]
    },
    {
      "name": "Scheduling",
      "integrations": [
        {
          "provider": "calendly",
          "name": "Calendly",
          "description": "Sync meetings and capture lead data from bookings",
          "logo": "https://cdn.growlyt.com/integrations/calendly.svg",
          "features": ["Meeting sync", "Lead capture", "Calendar integration"],
          "authType": "oauth2",
          "isConnected": false,
          "isPremium": false
        }
      ]
    },
    {
      "name": "Analytics",
      "integrations": [
        {
          "provider": "google_analytics",
          "name": "Google Analytics 4",
          "description": "Import traffic and conversion data",
          "logo": "https://cdn.growlyt.com/integrations/ga4.svg",
          "features": ["Traffic data", "Conversion tracking", "Goal import"],
          "authType": "oauth2",
          "isConnected": true,
          "isPremium": false
        }
      ]
    }
  ]
}
```

### Connect Integration
**Endpoint**: `POST /api/v1/integrations/{type}/connect`
**Auth**: Bearer Token (Admin+)
**Description**: Initiate integration connection

**For OAuth integrations:**
**Request Body**:
```json
{
  "provider": "hubspot",
  "redirectUrl": "https://app.growlyt.com/integrations/callback"
}
```

**Response (200)**:
```json
{
  "authorizationUrl": "https://app.hubspot.com/oauth/authorize?...",
  "state": "random-state-string"
}
```

**For API Key integrations:**
**Request Body**:
```json
{
  "provider": "stripe",
  "credentials": {
    "apiKey": "sk_live_..."
  }
}
```

**Response (201)**:
```json
{
  "id": "uuid",
  "provider": "stripe",
  "status": "active",
  "message": "Stripe connected successfully"
}
```

### Configure Integration
**Endpoint**: `PUT /api/v1/integrations/{id}/config`
**Auth**: Bearer Token (Admin+)
**Description**: Update integration configuration

**Request Body**:
```json
{
  "syncConfig": {
    "syncLeads": true,
    "syncContacts": true,
    "syncDeals": true,
    "syncDirection": "bidirectional",
    "syncFrequency": "hourly",
    "fieldMapping": {
      "lead.email": "contact.email",
      "lead.name": "contact.firstname + ' ' + contact.lastname",
      "lead.score": "contact.lead_score"
    }
  },
  "config": {
    "createLeadsAs": "contacts",
    "defaultOwner": "owner-id"
  }
}
```

**Response (200)**:
```json
{
  "id": "uuid",
  "provider": "hubspot",
  "syncConfig": {...},
  "config": {...},
  "message": "Configuration updated. Next sync will use new settings."
}
```

### Trigger Manual Sync
**Endpoint**: `POST /api/v1/integrations/{id}/sync`
**Auth**: Bearer Token (Admin+)
**Description**: Trigger immediate sync

**Request Body**:
```json
{
  "syncType": "full",
  "direction": "bidirectional"
}
```

**Response (202)**:
```json
{
  "syncLogId": "uuid",
  "status": "started",
  "message": "Sync started. This may take a few minutes."
}
```

### Create API Key
**Endpoint**: `POST /api/v1/api-keys`
**Auth**: Bearer Token (Admin+)
**Description**: Create new API key

**Request Body**:
```json
{
  "name": "Production API Key",
  "scopes": ["read", "write"],
  "rateLimit": 1000,
  "expiresAt": null
}
```

**Response (201)**:
```json
{
  "id": "uuid",
  "name": "Production API Key",
  "key": "gly_live_abc123xyz789...",
  "keyPrefix": "gly_live",
  "scopes": ["read", "write"],
  "rateLimit": 1000,
  "expiresAt": null,
  "message": "API key created. Save this key securely - it won't be shown again."
}
```

### Create Webhook
**Endpoint**: `POST /api/v1/webhooks`
**Auth**: Bearer Token (Admin+)
**Description**: Create webhook subscription

**Request Body**:
```json
{
  "name": "Lead Notifications",
  "url": "https://api.myapp.com/webhooks/growlyt",
  "events": ["lead.created", "lead.scored", "lead.converted"],
  "headers": {
    "X-Custom-Header": "value"
  },
  "secret": "my-webhook-secret"
}
```

**Response (201)**:
```json
{
  "id": "uuid",
  "name": "Lead Notifications",
  "url": "https://api.myapp.com/webhooks/growlyt",
  "events": ["lead.created", "lead.scored", "lead.converted"],
  "isActive": true,
  "secret": "my-webhook-secret",
  "message": "Webhook created. You will receive events at the specified URL."
}
```

### Webhook Event Payload Example
```json
{
  "id": "evt_uuid",
  "type": "lead.created",
  "timestamp": "2024-01-15T10:00:00Z",
  "data": {
    "id": "lead-uuid",
    "email": "john@example.com",
    "name": "John Doe",
    "source": "organic",
    "score": 75,
    "createdAt": "2024-01-15T10:00:00Z"
  },
  "organization": {
    "id": "org-uuid",
    "name": "Smith Accounting"
  }
}
```

**Webhook Signature Header**:
```
X-Growlyt-Signature: sha256=abc123...
```

### Import Data
**Endpoint**: `POST /api/v1/import/{type}`
**Auth**: Bearer Token (Editor+)
**Description**: Import data from file or external source

**Request Body (multipart/form-data)**:
```
file: leads.csv
type: leads
fieldMapping: {"Email": "email", "Name": "name", "Company": "company"}
options: {"skipDuplicates": true, "updateExisting": false}
```

**Response (202)**:
```json
{
  "jobId": "uuid",
  "status": "processing",
  "totalRecords": 1500,
  "message": "Import started. You'll be notified when complete."
}
```

### Export Data
**Endpoint**: `POST /api/v1/export/{type}`
**Auth**: Bearer Token (Editor+)
**Description**: Export data to file

**Request Body**:
```json
{
  "type": "leads",
  "format": "csv",
  "filters": {
    "dateRange": {
      "start": "2024-01-01",
      "end": "2024-01-31"
    },
    "source": "organic"
  },
  "fields": ["email", "name", "company", "score", "createdAt"]
}
```

**Response (202)**:
```json
{
  "jobId": "uuid",
  "status": "processing",
  "estimatedRecords": 450,
  "message": "Export started. Download link will be available shortly."
}
```

**Export Complete (via webhook or polling)**:
```json
{
  "jobId": "uuid",
  "status": "completed",
  "totalRecords": 450,
  "fileUrl": "https://exports.growlyt.com/uuid/leads-export.csv",
  "fileSize": 125000,
  "expiresAt": "2024-01-22T10:00:00Z"
}
```

---

## Story Breakdown

### BE-220: Integration Framework Service
**Goal**: Build core integration framework for all providers

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/integrations` | GET | Viewer+ | List available |
| `/api/v1/integrations/connected` | GET | Viewer+ | List connected |
| `/api/v1/integrations/{type}/connect` | POST | Admin+ | Connect |
| `/api/v1/integrations/{id}` | DELETE | Admin+ | Disconnect |
| `/api/v1/integrations/{id}/config` | PUT | Admin+ | Configure |
| `/api/v1/integrations/{id}/sync` | POST | Admin+ | Sync |
| `/api/v1/integrations/{id}/status` | GET | Viewer+ | Status |

**Framework Features**:
- Plugin-based provider architecture
- OAuth 2.0 flow handling
- API key credential management
- Encrypted credential storage
- Sync scheduling (cron-based)
- Sync logging and error handling

**Business Rules**:
- Credentials encrypted with AES-256
- OAuth tokens auto-refreshed
- Rate limiting per provider
- Sync failures trigger alerts

**Acceptance Criteria**:
- [x] Integration catalog displays
- [x] OAuth flow works
- [x] API key auth works
- [x] Sync scheduling works
- [x] Error handling robust

**Implementation Files**:
- `growlyt-backend/src/main/java/com/growlyt/module/integration/service/IntegrationService.java`
- `growlyt-backend/src/main/java/com/growlyt/module/integration/controller/IntegrationController.java`
- `growlyt-backend/src/main/java/com/growlyt/module/integration/entity/Integration.java`
- `growlyt-backend/src/main/java/com/growlyt/module/integration/repository/IntegrationRepository.java`
- `growlyt-backend/src/main/resources/db/migration/V16__integration_hub_tables.sql`

---

### BE-221: CRM Integration Service
**Goal**: Implement CRM provider integrations

**Supported Providers**:
- HubSpot (full sync)
- Salesforce (full sync)
- Pipedrive (full sync)
- Zoho CRM (full sync)
- Close.io (full sync)

**Sync Entities**:
- Leads/Contacts (bidirectional)
- Companies/Accounts (bidirectional)
- Deals/Opportunities (bidirectional)
- Activities (outbound)
- Custom fields (configurable)

**Business Rules**:
- Dedupe on email address
- Configurable field mapping
- Sync direction per entity
- Activity logging to CRM

**Acceptance Criteria**:
- [x] All providers connect
- [x] Bidirectional sync works
- [x] Field mapping configurable
- [x] Deduplication works
- [x] Activities log correctly

**Implementation Files**:
- `growlyt-backend/src/main/java/com/growlyt/module/integration/service/IntegrationService.java` (CRM sync methods)
- `growlyt-backend/src/main/java/com/growlyt/module/integration/entity/IntegrationProvider.java`
- `growlyt-backend/src/main/java/com/growlyt/module/integration/entity/IntegrationSyncLog.java`

---

### BE-222: Payment Integration Service (Stripe)
**Goal**: Implement Stripe payment processing

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/billing/subscribe` | POST | Admin+ | Create subscription |
| `/api/v1/billing/subscription` | GET | Admin+ | Get subscription |
| `/api/v1/billing/subscription/cancel` | POST | Admin+ | Cancel |
| `/api/v1/billing/invoices` | GET | Admin+ | List invoices |
| `/api/v1/billing/payment-methods` | GET | Admin+ | List methods |
| `/api/v1/billing/payment-methods` | POST | Admin+ | Add method |
| `/api/v1/billing/usage` | GET | Admin+ | Get usage |

**Stripe Features**:
- Subscription management
- Usage-based billing (if applicable)
- Invoice generation
- Payment method management
- Webhook handling

**Webhook Events Handled**:
- `customer.subscription.created`
- `customer.subscription.updated`
- `customer.subscription.deleted`
- `invoice.paid`
- `invoice.payment_failed`
- `payment_method.attached`

**Business Rules**:
- Map Stripe customer to organization
- Handle payment failures gracefully
- Downgrade on non-payment (after grace)
- Prorate upgrades/downgrades

**Acceptance Criteria**:
- [x] Subscription creation works
- [x] Plan changes handled
- [x] Payment failures handled
- [x] Webhooks processed correctly
- [x] Invoices accessible

**Implementation Files**:
- `growlyt-backend/src/main/java/com/growlyt/module/integration/entity/StripeCustomer.java`
- `growlyt-backend/src/main/java/com/growlyt/module/integration/entity/Subscription.java`
- `growlyt-backend/src/main/java/com/growlyt/module/integration/repository/StripeCustomerRepository.java`
- `growlyt-backend/src/main/java/com/growlyt/module/integration/repository/SubscriptionRepository.java`

---

### BE-223: API Key Management Service
**Goal**: Manage API keys for external access

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/api-keys` | GET | Admin+ | List keys |
| `/api/v1/api-keys` | POST | Admin+ | Create key |
| `/api/v1/api-keys/{id}` | GET | Admin+ | Get key |
| `/api/v1/api-keys/{id}` | DELETE | Admin+ | Revoke key |
| `/api/v1/api-keys/{id}/rotate` | POST | Admin+ | Rotate key |

**Key Features**:
- Secure key generation (32 bytes)
- Prefix for identification (gly_live_, gly_test_)
- Scope-based permissions
- Rate limiting
- Usage tracking
- Expiration support

**Business Rules**:
- Keys hashed with bcrypt
- Full key shown only once
- Rate limit by key
- Track usage per endpoint
- Alert on unusual activity

**Acceptance Criteria**:
- [x] Key generation secure
- [x] Scopes enforced
- [x] Rate limiting works
- [x] Usage tracked
- [x] Rotation works

**Implementation Files**:
- `growlyt-backend/src/main/java/com/growlyt/module/integration/service/ApiKeyService.java`
- `growlyt-backend/src/main/java/com/growlyt/module/integration/controller/ApiKeyController.java`
- `growlyt-backend/src/main/java/com/growlyt/module/integration/entity/ApiKey.java`
- `growlyt-backend/src/main/java/com/growlyt/module/integration/entity/ApiUsage.java`
- `growlyt-backend/src/test/java/com/growlyt/unit/integration/ApiKeyServiceTest.java`

---

### BE-224: Webhook Delivery Service
**Goal**: Reliable webhook event delivery

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/webhooks` | GET | Admin+ | List webhooks |
| `/api/v1/webhooks` | POST | Admin+ | Create webhook |
| `/api/v1/webhooks/{id}` | PUT | Admin+ | Update |
| `/api/v1/webhooks/{id}` | DELETE | Admin+ | Delete |
| `/api/v1/webhooks/{id}/test` | POST | Admin+ | Send test |
| `/api/v1/webhooks/{id}/logs` | GET | Admin+ | View logs |

**Event Types**:
- `lead.created`, `lead.updated`, `lead.scored`, `lead.converted`
- `content.published`, `content.updated`
- `keyword.ranked`, `keyword.lost`
- `report.generated`
- `subscription.changed`

**Delivery Features**:
- Signature verification (HMAC SHA-256)
- Retry with exponential backoff
- Delivery logging
- Test event sending
- Event filtering

**Business Rules**:
- 30 second timeout
- 3 retry attempts
- Backoff: 1min, 5min, 30min
- Disable after 10 consecutive failures
- Alert on failures

**Acceptance Criteria**:
- [x] Events delivered
- [x] Signatures correct
- [x] Retries work
- [x] Logs accessible
- [x] Test events work

**Implementation Files**:
- `growlyt-backend/src/main/java/com/growlyt/module/integration/service/WebhookService.java`
- `growlyt-backend/src/main/java/com/growlyt/module/integration/controller/WebhookController.java`
- `growlyt-backend/src/main/java/com/growlyt/module/integration/entity/Webhook.java`
- `growlyt-backend/src/main/java/com/growlyt/module/integration/entity/WebhookDelivery.java`
- `growlyt-backend/src/test/java/com/growlyt/unit/integration/WebhookServiceTest.java`

---

### BE-225: Import/Export Service
**Goal**: Handle data import and export operations

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/import/{type}` | POST | Editor+ | Start import |
| `/api/v1/import/{id}` | GET | Editor+ | Get status |
| `/api/v1/export/{type}` | POST | Editor+ | Start export |
| `/api/v1/export/{id}` | GET | Editor+ | Get status |
| `/api/v1/export/{id}/download` | GET | Editor+ | Download |

**Import Types**:
- `leads` - Lead/contact import
- `content` - Content/article import
- `keywords` - Keyword list import
- `analytics` - Historical data import

**Export Types**:
- `leads` - Lead database export
- `content` - Content export (markdown, HTML)
- `analytics` - Analytics data export
- `reports` - Report export (PDF, Excel)
- `full_backup` - Complete data backup

**Supported Formats**:
- CSV (import/export)
- JSON (import/export)
- Excel (export)
- Markdown (content export)
- HTML (content export)

**Business Rules**:
- Background processing for large files
- Progress tracking
- Error reporting per record
- Export expiration (7 days)
- Size limits per plan

**Acceptance Criteria**:
- [x] CSV import works
- [x] JSON import works
- [x] All export formats work
- [x] Progress tracking works
- [x] Errors reported per record

**Implementation Files**:
- `growlyt-backend/src/main/java/com/growlyt/module/integration/service/ImportExportService.java`
- `growlyt-backend/src/main/java/com/growlyt/module/integration/controller/ImportExportController.java`
- `growlyt-backend/src/main/java/com/growlyt/module/integration/entity/ImportJob.java`
- `growlyt-backend/src/main/java/com/growlyt/module/integration/entity/ExportJob.java`

---

### FE-220: Integration Hub Dashboard
**Goal**: Build integration management interface

**Wireframe**:
```
+------------------------------------------------------------------+
| Integrations                                  [Browse All]        |
+------------------------------------------------------------------+
| Connected (3)                                                     |
| +------------------------------------------------------------+   |
| | [HubSpot Logo]  HubSpot CRM                        Active  |   |
| | Last sync: 2 hours ago | 1,234 contacts synced             |   |
| | [Settings] [Sync Now] [Disconnect]                         |   |
| +------------------------------------------------------------+   |
| | [GA4 Logo]      Google Analytics 4                 Active  |   |
| | Last sync: 1 hour ago | Traffic data synced                |   |
| | [Settings] [Sync Now] [Disconnect]                         |   |
| +------------------------------------------------------------+   |
| | [Stripe Logo]   Stripe                             Active  |   |
| | Subscription: Professional Plan                            |   |
| | [Manage Billing]                                           |   |
| +------------------------------------------------------------+   |
+------------------------------------------------------------------+
| Available Integrations                       [View All]           |
| +------------------+ +------------------+ +------------------+    |
| | [Salesforce]     | | [Mailchimp]      | | [Calendly]       |   |
| | Salesforce CRM   | | Email Marketing  | | Scheduling       |   |
| | [Connect]        | | [Connect]        | | [Connect]        |   |
| +------------------+ +------------------+ +------------------+    |
+------------------------------------------------------------------+
```

**Components**:
- Connected integrations list
- Available integrations grid
- Status indicators
- Quick actions

**Acceptance Criteria**:
- [x] Connected integrations shown
- [x] Status accurate
- [x] Available integrations browsable
- [x] Actions work

**Implementation Files**:
- `growlyt-frontend/src/app/integrations/page.tsx`
- `growlyt-frontend/src/hooks/integrations/useIntegrations.ts`
- `growlyt-frontend/src/lib/api/integrations.ts`
- `growlyt-frontend/src/types/integrations.ts`

---

### FE-221: Integration Configuration Modal
**Goal**: Configure integration settings

**Wireframe**:
```
+------------------------------------------------------------------+
| HubSpot Configuration                                        [X] |
+------------------------------------------------------------------+
| Connection Status: Active                                         |
| Account: Smith Accounting HubSpot                                |
+------------------------------------------------------------------+
| Sync Settings                                                     |
| What to sync:                                                     |
| [x] Leads/Contacts                                                |
| [x] Companies                                                     |
| [x] Deals                                                         |
| [ ] Activities (sends Growlyt actions to HubSpot)                |
|                                                                  |
| Sync Direction:                                                   |
| ( ) Growlyt -> HubSpot only                                      |
| ( ) HubSpot -> Growlyt only                                      |
| (*) Bidirectional                                                 |
|                                                                  |
| Sync Frequency:                                                   |
| [Hourly v]                                                       |
+------------------------------------------------------------------+
| Field Mapping                                [Advanced Mapping]   |
| Growlyt Lead        ->    HubSpot Contact                        |
| email               ->    email                                  |
| name                ->    firstname + lastname                   |
| company             ->    company                                |
| score               ->    lead_score (custom property)           |
+------------------------------------------------------------------+
| [Cancel]                              [Save] [Save & Sync Now]   |
+------------------------------------------------------------------+
```

**Components**:
- Connection status
- Sync toggles
- Direction selector
- Frequency selector
- Field mapping editor

**Acceptance Criteria**:
- [x] All settings editable
- [x] Field mapping works
- [x] Save persists settings
- [x] Sync triggers correctly

**Implementation Files**:
- `growlyt-frontend/src/components/integrations/IntegrationConfigModal.tsx`
- `growlyt-frontend/src/components/integrations/ConnectIntegrationModal.tsx`
- `growlyt-frontend/src/components/integrations/index.ts`

---

### FE-222: API Keys Management
**Goal**: Create and manage API keys

**Wireframe**:
```
+------------------------------------------------------------------+
| API Keys                                        [Create API Key]  |
+------------------------------------------------------------------+
| Your API keys provide access to the Growlyt API.                 |
| Keep them secure and never share them publicly.                  |
+------------------------------------------------------------------+
| +------------------------------------------------------------+   |
| | Production API Key                                         |   |
| | gly_live_abc1****                                          |   |
| | Scopes: read, write | Rate limit: 1000/hr                  |   |
| | Created: Jan 1, 2024 | Last used: 2 hours ago              |   |
| | [View Usage] [Rotate] [Revoke]                             |   |
| +------------------------------------------------------------+   |
| | Test API Key                                               |   |
| | gly_test_xyz9****                                          |   |
| | Scopes: read | Rate limit: 100/hr                          |   |
| | Created: Jan 5, 2024 | Last used: 5 days ago               |   |
| | [View Usage] [Rotate] [Revoke]                             |   |
| +------------------------------------------------------------+   |
+------------------------------------------------------------------+
| API Documentation: [View Docs]                                    |
+------------------------------------------------------------------+
```

**Components**:
- API key list
- Create key modal
- Usage stats
- Rotate/revoke actions

**Acceptance Criteria**:
- [x] Keys display masked
- [x] Create shows full key once
- [x] Rotate generates new key
- [x] Revoke disables key
- [x] Usage stats shown

**Implementation Files**:
- `growlyt-frontend/src/app/integrations/api-keys/page.tsx`

---

### FE-223: Webhook Configuration
**Goal**: Create and manage webhooks

**Wireframe**:
```
+------------------------------------------------------------------+
| Webhooks                                        [Create Webhook]  |
+------------------------------------------------------------------+
| Webhooks allow you to receive real-time event notifications.     |
+------------------------------------------------------------------+
| +------------------------------------------------------------+   |
| | Lead Notifications                                 Active  |   |
| | https://api.myapp.com/webhooks/growlyt                     |   |
| | Events: lead.created, lead.scored, lead.converted          |   |
| | Last delivery: 30 min ago (success)                        |   |
| | [View Logs] [Test] [Edit] [Delete]                         |   |
| +------------------------------------------------------------+   |
| | Content Updates                               Failing [!]  |   |
| | https://old-server.myapp.com/hook                          |   |
| | Events: content.published                                  |   |
| | Last delivery: 2 hours ago (failed)                        |   |
| | [View Logs] [Test] [Edit] [Delete]                         |   |
| +------------------------------------------------------------+   |
+------------------------------------------------------------------+
| Available Events:                                                 |
| lead.* | content.* | keyword.* | report.* | subscription.*       |
+------------------------------------------------------------------+
```

**Components**:
- Webhook list
- Status indicators
- Create/edit webhook form
- Delivery logs viewer
- Test event sender

**Acceptance Criteria**:
- [x] Webhooks CRUD works
- [x] Events selectable
- [x] Test delivery works
- [x] Logs viewable
- [x] Status accurate

**Implementation Files**:
- `growlyt-frontend/src/app/integrations/webhooks/page.tsx`

---

### FE-224: Import/Export Interface
**Goal**: Build data import and export UI

**Wireframe**:
```
+------------------------------------------------------------------+
| Data Import/Export                                                |
+------------------------------------------------------------------+
| Import Data                                                       |
| +------------------------------------------------------------+   |
| | Import Type: [Leads v]                                     |   |
| |                                                            |   |
| | Upload File: [Choose File] leads.csv                       |   |
| | Supported: CSV, JSON                                       |   |
| |                                                            |   |
| | Field Mapping:                                             |   |
| | File Column      ->    Growlyt Field                       |   |
| | [Email v]        ->    email                               |   |
| | [Full Name v]    ->    name                                |   |
| | [Company v]      ->    company                             |   |
| | [Skip v]         ->    (not imported)                      |   |
| |                                                            |   |
| | Options:                                                   |   |
| | [x] Skip duplicate emails                                  |   |
| | [ ] Update existing records                                |   |
| |                                                            |   |
| | [Start Import]                                             |   |
| +------------------------------------------------------------+   |
+------------------------------------------------------------------+
| Export Data                                                       |
| +------------------------------------------------------------+   |
| | Export Type: [Leads v]  Format: [CSV v]                    |   |
| |                                                            |   |
| | Date Range: [Last 30 days v]                               |   |
| | Fields: [All Fields v]                                     |   |
| |                                                            |   |
| | [Export Data]                                              |   |
| +------------------------------------------------------------+   |
+------------------------------------------------------------------+
| Recent Jobs                                                       |
| | Import leads.csv | Completed | 1,234 records | Jan 15      |   |
| | Export leads | Completed | [Download] | Jan 14             |   |
+------------------------------------------------------------------+
```

**Components**:
- Import form with file upload
- Field mapping configurator
- Export form with options
- Recent jobs list

**Acceptance Criteria**:
- [x] File upload works
- [x] Field mapping UI works
- [x] Import progress shown
- [x] Export downloads work
- [x] Job history shown

**Implementation Files**:
- `growlyt-frontend/src/app/integrations/data/page.tsx`

---

### INT-220: CRM Sync Integration
**Goal**: Connect CRM sync to lead management

**Sync Flow**:
1. New lead in Growlyt -> Create in CRM
2. Lead updated in Growlyt -> Update in CRM
3. New contact in CRM -> Create lead in Growlyt
4. Contact updated in CRM -> Update lead in Growlyt

**Conflict Resolution**:
- Last write wins (configurable)
- Or: Growlyt master / CRM master

**Acceptance Criteria**:
- [x] Bidirectional sync works
- [x] Conflicts resolved correctly
- [x] Sync logs accurate
- [x] Field mapping applied

---

### INT-221: Stripe Payment Integration
**Goal**: Connect billing UI to Stripe

**Flow**:
1. User selects plan
2. Stripe Checkout session created
3. User completes payment
4. Webhook confirms subscription
5. Access granted

**Acceptance Criteria**:
- [x] Plan selection works
- [x] Checkout flow works
- [x] Subscription created
- [x] Access updated
- [x] Cancellation works

---

### QA-220: Integrations Test Suite
**Goal**: Comprehensive testing for integrations module

**Test Types**:
- [x] Unit Tests (FE - Vitest)
- [x] Unit Tests (BE - JUnit 5)
- [x] Integration Tests (Testcontainers)
- [x] E2E Tests (Playwright)

**Test Cases**:
| ID | Type | Scenario | Expected Result | Priority |
|----|------|----------|-----------------|----------|
| TC-220-001 | Happy Path | Connect HubSpot | OAuth completes, sync starts | P0 |
| TC-220-002 | Happy Path | Sync leads to CRM | Leads appear in CRM | P0 |
| TC-220-003 | Happy Path | Create API key | Key generated securely | P0 |
| TC-220-004 | Happy Path | Create webhook | Events delivered | P0 |
| TC-220-005 | Happy Path | Import CSV | Records imported correctly | P0 |
| TC-220-006 | Happy Path | Export leads | File downloadable | P0 |
| TC-220-007 | Edge Case | OAuth failure | Error handled gracefully | P1 |
| TC-220-008 | Edge Case | Webhook delivery fail | Retries attempted | P1 |
| TC-220-009 | Security | API key rate limit | 429 after limit | P0 |
| TC-220-010 | Happy Path | Stripe subscription | Access granted | P0 |

**Test Data Setup**:
- Mock OAuth providers
- Mock CRM APIs
- Stripe test mode
- Sample import files

**Acceptance Criteria**:
- [x] 85%+ code coverage
- [x] All P0 tests passing
- [x] OAuth mocking works
- [x] Webhook testing reliable

**Test Files**:
- `growlyt-backend/src/test/java/com/growlyt/unit/integration/ApiKeyServiceTest.java`
- `growlyt-backend/src/test/java/com/growlyt/unit/integration/WebhookServiceTest.java`
- `growlyt-backend/src/test/java/com/growlyt/unit/integration/IntegrationServiceTest.java`

---

## Coverage Checklist

| PRD Section | Story IDs | Status |
|-------------|-----------|--------|
| Native Integrations | BE-220, BE-221, FE-220, FE-221 | Covered |
| Payment Integration | BE-222, INT-221 | Covered |
| API & Webhooks | BE-223, BE-224, FE-222, FE-223 | Covered |
| Data Import/Export | BE-225, FE-224 | Covered |
| CRM Integration | BE-221, INT-220 | Covered |
| Testing | QA-220 | Covered |

---

## Module Dependencies Graph

```
MOD-14 (Integration Hub)
├── MOD-01 (Infrastructure) - Required
├── MOD-02 (Auth) - Required
└── MOD-07 (Lead Management) - For CRM sync
```

---

## Release Criteria for MOD-14

**MVP Requirements**:
- [x] Stripe payment integration
- [x] 2+ CRM integrations
- [x] API key management
- [x] Basic webhook support
- [x] CSV import/export

**Full Release Requirements**:
- [x] All 5 CRM integrations
- [ ] Email marketing integrations
- [ ] Scheduling integrations
- [x] Full webhook event coverage
- [ ] API documentation
- [ ] Zapier/Make integration
