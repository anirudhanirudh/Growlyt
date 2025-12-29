import { api, apiClient } from './client';
import type { PagedResponse } from '@/types/api';
import type {
  Integration,
  IntegrationCatalog,
  OAuthConnectResponse,
  SyncStatusResponse,
  ConnectIntegrationRequest,
  UpdateIntegrationConfigRequest,
  TriggerSyncRequest,
  ApiKey,
  CreateApiKeyRequest,
  ApiKeyUsage,
  Webhook,
  CreateWebhookRequest,
  UpdateWebhookRequest,
  WebhookDelivery,
  WebhookEventTypes,
  ImportJob,
  StartImportRequest,
  ExportJob,
  StartExportRequest,
} from '@/types/integrations';

/**
 * Integration Hub API service
 */
export const integrationsApi = {
  // ============================================
  // Integration Management
  // ============================================

  /**
   * Get integration catalog with connection status
   */
  getCatalog: async (organizationId: string): Promise<IntegrationCatalog> => {
    return api.get<IntegrationCatalog>('/integrations', {
      params: { organizationId },
    });
  },

  /**
   * Get connected integrations
   */
  getConnected: async (organizationId: string): Promise<Integration[]> => {
    return api.get<Integration[]>('/integrations/connected', {
      params: { organizationId },
    });
  },

  /**
   * Get integration by ID
   */
  getIntegration: async (id: string, organizationId: string): Promise<Integration> => {
    return api.get<Integration>(`/integrations/${id}`, {
      params: { organizationId },
    });
  },

  /**
   * Initiate OAuth connection
   */
  initiateOAuthConnect: async (
    type: string,
    organizationId: string,
    data: ConnectIntegrationRequest
  ): Promise<OAuthConnectResponse> => {
    return api.post<OAuthConnectResponse>(`/integrations/${type}/connect`, data, {
      params: { organizationId },
    });
  },

  /**
   * Connect with API key
   */
  connectWithApiKey: async (
    type: string,
    organizationId: string,
    data: ConnectIntegrationRequest
  ): Promise<Integration> => {
    return api.post<Integration>(`/integrations/${type}/connect-api-key`, data, {
      params: { organizationId },
    });
  },

  /**
   * Disconnect integration
   */
  disconnect: async (id: string, organizationId: string): Promise<void> => {
    await api.delete(`/integrations/${id}`, {
      params: { organizationId },
    });
  },

  /**
   * Update integration config
   */
  updateConfig: async (
    id: string,
    organizationId: string,
    data: UpdateIntegrationConfigRequest
  ): Promise<Integration> => {
    return api.put<Integration>(`/integrations/${id}/config`, data, {
      params: { organizationId },
    });
  },

  /**
   * Trigger sync
   */
  triggerSync: async (
    id: string,
    organizationId: string,
    data?: TriggerSyncRequest
  ): Promise<SyncStatusResponse> => {
    return api.post<SyncStatusResponse>(
      `/integrations/${id}/sync`,
      data || {},
      { params: { organizationId } }
    );
  },

  /**
   * Get sync status
   */
  getSyncStatus: async (id: string, organizationId: string): Promise<SyncStatusResponse> => {
    return api.get<SyncStatusResponse>(`/integrations/${id}/status`, {
      params: { organizationId },
    });
  },

  // ============================================
  // API Key Management
  // ============================================

  /**
   * List API keys
   */
  listApiKeys: async (
    organizationId: string,
    page = 0,
    size = 20
  ): Promise<PagedResponse<ApiKey>> => {
    const response = await apiClient.get<{ data: PagedResponse<ApiKey> }>('/api-keys', {
      params: { organizationId, page, size },
    });
    return response.data.data;
  },

  /**
   * Get API key by ID
   */
  getApiKey: async (id: string, organizationId: string): Promise<ApiKey> => {
    return api.get<ApiKey>(`/api-keys/${id}`, {
      params: { organizationId },
    });
  },

  /**
   * Create API key
   */
  createApiKey: async (organizationId: string, data: CreateApiKeyRequest): Promise<ApiKey> => {
    return api.post<ApiKey>('/api-keys', data, {
      params: { organizationId },
    });
  },

  /**
   * Rotate API key
   */
  rotateApiKey: async (id: string, organizationId: string): Promise<ApiKey> => {
    return api.post<ApiKey>(`/api-keys/${id}/rotate`, null, {
      params: { organizationId },
    });
  },

  /**
   * Revoke API key
   */
  revokeApiKey: async (id: string, organizationId: string): Promise<void> => {
    await api.post(`/api-keys/${id}/revoke`, null, {
      params: { organizationId },
    });
  },

  /**
   * Delete API key
   */
  deleteApiKey: async (id: string, organizationId: string): Promise<void> => {
    await api.delete(`/api-keys/${id}`, {
      params: { organizationId },
    });
  },

  /**
   * Get API key usage
   */
  getApiKeyUsage: async (
    id: string,
    organizationId: string,
    days = 30
  ): Promise<ApiKeyUsage> => {
    return api.get<ApiKeyUsage>(`/api-keys/${id}/usage`, {
      params: { organizationId, days },
    });
  },

  // ============================================
  // Webhook Management
  // ============================================

  /**
   * List webhooks
   */
  listWebhooks: async (
    organizationId: string,
    page = 0,
    size = 20
  ): Promise<PagedResponse<Webhook>> => {
    const response = await apiClient.get<{ data: PagedResponse<Webhook> }>('/webhooks', {
      params: { organizationId, page, size },
    });
    return response.data.data;
  },

  /**
   * Get webhook by ID
   */
  getWebhook: async (id: string, organizationId: string): Promise<Webhook> => {
    return api.get<Webhook>(`/webhooks/${id}`, {
      params: { organizationId },
    });
  },

  /**
   * Create webhook
   */
  createWebhook: async (organizationId: string, data: CreateWebhookRequest): Promise<Webhook> => {
    return api.post<Webhook>('/webhooks', data, {
      params: { organizationId },
    });
  },

  /**
   * Update webhook
   */
  updateWebhook: async (
    id: string,
    organizationId: string,
    data: UpdateWebhookRequest
  ): Promise<Webhook> => {
    return api.put<Webhook>(`/webhooks/${id}`, data, {
      params: { organizationId },
    });
  },

  /**
   * Delete webhook
   */
  deleteWebhook: async (id: string, organizationId: string): Promise<void> => {
    await api.delete(`/webhooks/${id}`, {
      params: { organizationId },
    });
  },

  /**
   * Send test event
   */
  sendTestEvent: async (id: string, organizationId: string): Promise<WebhookDelivery> => {
    return api.post<WebhookDelivery>(`/webhooks/${id}/test`, null, {
      params: { organizationId },
    });
  },

  /**
   * Get delivery logs
   */
  getDeliveryLogs: async (
    id: string,
    organizationId: string,
    page = 0,
    size = 20
  ): Promise<PagedResponse<WebhookDelivery>> => {
    const response = await apiClient.get<{ data: PagedResponse<WebhookDelivery> }>(
      `/webhooks/${id}/logs`,
      { params: { organizationId, page, size } }
    );
    return response.data.data;
  },

  /**
   * Get available event types
   */
  getEventTypes: async (): Promise<WebhookEventTypes> => {
    return api.get<WebhookEventTypes>('/webhooks/event-types');
  },

  // ============================================
  // Import Management
  // ============================================

  /**
   * Start import from file
   */
  startImport: async (
    type: string,
    organizationId: string,
    file: File,
    config?: StartImportRequest
  ): Promise<ImportJob> => {
    const formData = new FormData();
    formData.append('file', file);
    if (config) {
      formData.append('config', new Blob([JSON.stringify(config)], { type: 'application/json' }));
    }

    const response = await apiClient.post<{ data: ImportJob }>(
      `/import/${type}`,
      formData,
      {
        params: { organizationId },
        headers: { 'Content-Type': 'multipart/form-data' },
      }
    );
    return response.data.data;
  },

  /**
   * Get import job status
   */
  getImportJob: async (id: string, organizationId: string): Promise<ImportJob> => {
    return api.get<ImportJob>(`/import/jobs/${id}`, {
      params: { organizationId },
    });
  },

  /**
   * List import jobs
   */
  listImportJobs: async (
    organizationId: string,
    page = 0,
    size = 20
  ): Promise<PagedResponse<ImportJob>> => {
    const response = await apiClient.get<{ data: PagedResponse<ImportJob> }>('/import/jobs', {
      params: { organizationId, page, size },
    });
    return response.data.data;
  },

  /**
   * Cancel import job
   */
  cancelImport: async (id: string, organizationId: string): Promise<void> => {
    await api.post(`/import/jobs/${id}/cancel`, null, {
      params: { organizationId },
    });
  },

  // ============================================
  // Export Management
  // ============================================

  /**
   * Start export
   */
  startExport: async (
    type: string,
    organizationId: string,
    data?: StartExportRequest
  ): Promise<ExportJob> => {
    return api.post<ExportJob>(`/export/${type}`, data || {}, {
      params: { organizationId },
    });
  },

  /**
   * Get export job status
   */
  getExportJob: async (id: string, organizationId: string): Promise<ExportJob> => {
    return api.get<ExportJob>(`/export/jobs/${id}`, {
      params: { organizationId },
    });
  },

  /**
   * List export jobs
   */
  listExportJobs: async (
    organizationId: string,
    page = 0,
    size = 20
  ): Promise<PagedResponse<ExportJob>> => {
    const response = await apiClient.get<{ data: PagedResponse<ExportJob> }>('/export/jobs', {
      params: { organizationId, page, size },
    });
    return response.data.data;
  },

  /**
   * Get downloadable exports
   */
  getDownloadableExports: async (organizationId: string): Promise<ExportJob[]> => {
    return api.get<ExportJob[]>('/export/downloads', {
      params: { organizationId },
    });
  },
};

export default integrationsApi;
