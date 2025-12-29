/**
 * Integration Hub TypeScript Types
 */

// ============================================
// Integration Types
// ============================================

export type IntegrationType = 'crm' | 'email' | 'payment' | 'scheduling' | 'analytics' | 'social' | 'communication';

export type IntegrationProvider =
  | 'hubspot'
  | 'salesforce'
  | 'pipedrive'
  | 'zoho'
  | 'close'
  | 'mailchimp'
  | 'stripe'
  | 'calendly'
  | 'slack';

export type IntegrationStatus = 'active' | 'paused' | 'error' | 'disconnected' | 'pending_auth';

export type SyncDirection = 'inbound' | 'outbound' | 'bidirectional';

export type SyncFrequency = 'realtime' | 'hourly' | 'daily' | 'weekly' | 'manual';

export type SyncStatus = 'started' | 'completed' | 'failed' | 'partial' | 'cancelled' | 'never_synced';

export interface Integration {
  id: string;
  integrationType: string;
  provider: string;
  name: string;
  status: IntegrationStatus;
  syncConfig: SyncConfig;
  config: Record<string, unknown>;
  lastSyncAt?: string;
  lastSyncStatus?: SyncStatus;
  lastSyncError?: string;
  metadata: Record<string, unknown>;
  createdAt: string;
  updatedAt: string;
  connectedBy?: string;
}

export interface SyncConfig {
  syncLeads?: boolean;
  syncCompanies?: boolean;
  syncDeals?: boolean;
  syncActivities?: boolean;
  direction?: SyncDirection;
  frequency?: SyncFrequency;
  fieldMapping?: Record<string, string>;
}

export interface IntegrationInfo {
  provider: string;
  name: string;
  description: string;
  logo: string;
  features: string[];
  authType: 'oauth2' | 'api_key';
  isConnected: boolean;
  isPremium: boolean;
}

export interface IntegrationCategory {
  name: string;
  key: string;
  integrations: IntegrationInfo[];
}

export interface IntegrationCatalog {
  categories: IntegrationCategory[];
}

export interface OAuthConnectResponse {
  authorizationUrl: string;
  state: string;
}

export interface SyncStatusResponse {
  syncLogId?: string;
  status: SyncStatus;
  syncType?: string;
  direction?: string;
  startedAt?: string;
  completedAt?: string;
  recordsProcessed?: number;
  recordsCreated?: number;
  recordsUpdated?: number;
  recordsFailed?: number;
  errorDetails?: Array<Record<string, unknown>>;
  durationMs?: number;
  message?: string;
}

// ============================================
// API Key Types
// ============================================

export type ApiKeyScope = 'read' | 'write' | 'admin';

export interface ApiKey {
  id: string;
  name: string;
  keyPrefix: string;
  key?: string; // Only present on creation
  scopes: ApiKeyScope[];
  rateLimit: number;
  lastUsedAt?: string;
  usageCount: number;
  expiresAt?: string;
  isActive: boolean;
  createdAt: string;
  createdBy?: string;
  message?: string;
}

export interface CreateApiKeyRequest {
  name: string;
  scopes?: ApiKeyScope[];
  rateLimit?: number;
  expiresAt?: string;
  environment?: 'live' | 'test';
}

export interface ApiKeyUsage {
  apiKeyId: string;
  totalRequests: number;
  successfulRequests: number;
  failedRequests: number;
  averageResponseTimeMs: number;
  errorRate: number;
  endpointUsage: Array<{ endpoint: string; count: number }>;
  dailyUsage: Array<{ date: string; count: number }>;
}

// ============================================
// Webhook Types
// ============================================

export type WebhookDeliveryStatus = 'pending' | 'success' | 'failed' | 'retrying';

export interface Webhook {
  id: string;
  name: string;
  url: string;
  secret?: string; // Only present on creation
  events: string[];
  headers: Record<string, string>;
  isActive: boolean;
  retryCount: number;
  timeoutSeconds: number;
  consecutiveFailures: number;
  lastTriggeredAt?: string;
  lastSuccessAt?: string;
  createdAt: string;
  updatedAt: string;
  createdBy?: string;
  message?: string;
}

export interface CreateWebhookRequest {
  name: string;
  url: string;
  events: string[];
  headers?: Record<string, string>;
  secret?: string;
  retryCount?: number;
  timeoutSeconds?: number;
}

export interface UpdateWebhookRequest {
  name?: string;
  url?: string;
  events?: string[];
  headers?: Record<string, string>;
  isActive?: boolean;
  retryCount?: number;
  timeoutSeconds?: number;
}

export interface WebhookDelivery {
  id: string;
  eventType: string;
  eventId: string;
  status: WebhookDeliveryStatus;
  attemptNumber: number;
  responseStatusCode?: number;
  responseTimeMs?: number;
  errorMessage?: string;
  nextRetryAt?: string;
  deliveredAt?: string;
  createdAt: string;
}

export interface EventType {
  key: string;
  name: string;
  description: string;
}

export interface EventCategory {
  name: string;
  key: string;
  events: EventType[];
}

export interface WebhookEventTypes {
  categories: EventCategory[];
}

// ============================================
// Import/Export Types
// ============================================

export type ImportExportStatus = 'pending' | 'processing' | 'completed' | 'failed' | 'cancelled';

export type ImportType = 'leads' | 'content' | 'keywords' | 'contacts';

export type ExportType = 'leads' | 'content' | 'analytics' | 'keywords' | 'full_backup';

export type ExportFormat = 'csv' | 'json' | 'xlsx';

export interface ImportJob {
  id: string;
  importType: ImportType;
  sourceType: string;
  fileName?: string;
  fileSize?: number;
  status: ImportExportStatus;
  totalRecords?: number;
  processedRecords: number;
  successfulRecords: number;
  failedRecords: number;
  progressPercentage: number;
  errorLog: Array<{ row: number; error: string; value?: unknown }>;
  fieldMapping?: Record<string, string>;
  startedAt?: string;
  completedAt?: string;
  durationMs?: number;
  createdAt: string;
  createdBy?: string;
  message?: string;
}

export interface StartImportRequest {
  importType: ImportType;
  fieldMapping?: Record<string, string>;
  options?: {
    skipDuplicates?: boolean;
    updateExisting?: boolean;
    duplicateField?: string;
  };
}

export interface ExportJob {
  id: string;
  exportType: ExportType;
  format: ExportFormat;
  status: ImportExportStatus;
  totalRecords?: number;
  fileUrl?: string;
  fileSize?: number;
  fileSizeFormatted?: string;
  fileName?: string;
  expiresAt?: string;
  startedAt?: string;
  completedAt?: string;
  durationMs?: number;
  createdAt: string;
  createdBy?: string;
  message?: string;
}

export interface StartExportRequest {
  exportType: ExportType;
  format?: ExportFormat;
  filters?: {
    dateFrom?: string;
    dateTo?: string;
    status?: string;
    source?: string;
    additionalFilters?: Record<string, unknown>;
  };
  fields?: string[];
}

// ============================================
// Request/Response Types
// ============================================

export interface ConnectIntegrationRequest {
  provider: string;
  redirectUrl?: string;
  credentials?: Record<string, string>;
  name?: string;
}

export interface UpdateIntegrationConfigRequest {
  syncConfig?: SyncConfig;
  config?: Record<string, unknown>;
}

export interface TriggerSyncRequest {
  syncType?: 'full' | 'incremental';
  direction?: SyncDirection;
}
