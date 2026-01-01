'use client';

import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { integrationsApi } from '@/lib/api/integrations';
import { useAuthStore } from '@/stores/authStore';
import { toast } from 'sonner';
import type {
  ConnectIntegrationRequest,
  UpdateIntegrationConfigRequest,
  TriggerSyncRequest,
  CreateApiKeyRequest,
  CreateWebhookRequest,
  UpdateWebhookRequest,
  StartImportRequest,
  StartExportRequest,
} from '@/types/integrations';

// ============================================
// Integration Hooks
// ============================================

export const useIntegrationCatalog = () => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;

  return useQuery({
    queryKey: ['integrations', 'catalog', organizationId],
    queryFn: () => integrationsApi.getCatalog(organizationId!),
    enabled: !!organizationId,
    staleTime: 5 * 60 * 1000, // 5 minutes
  });
};

export const useConnectedIntegrations = () => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;

  return useQuery({
    queryKey: ['integrations', 'connected', organizationId],
    queryFn: () => integrationsApi.getConnected(organizationId!),
    enabled: !!organizationId,
  });
};

export const useIntegration = (id: string) => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;

  return useQuery({
    queryKey: ['integrations', id, organizationId],
    queryFn: () => integrationsApi.getIntegration(id, organizationId!),
    enabled: !!organizationId && !!id,
  });
};

export const useConnectIntegration = () => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ type, data }: { type: string; data: ConnectIntegrationRequest }) =>
      integrationsApi.connectWithApiKey(type, organizationId!, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['integrations'] });
      toast.success('Integration connected successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to connect integration');
    },
  });
};

export const useDisconnectIntegration = () => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: string) => integrationsApi.disconnect(id, organizationId!),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['integrations'] });
      toast.success('Integration disconnected');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to disconnect integration');
    },
  });
};

export const useUpdateIntegrationConfig = () => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ id, data }: { id: string; data: UpdateIntegrationConfigRequest }) =>
      integrationsApi.updateConfig(id, organizationId!, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['integrations'] });
      toast.success('Configuration updated');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to update configuration');
    },
  });
};

export const useTriggerSync = () => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ id, data }: { id: string; data?: TriggerSyncRequest }) =>
      integrationsApi.triggerSync(id, organizationId!, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['integrations'] });
      toast.success('Sync started');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to start sync');
    },
  });
};

export const useSyncStatus = (integrationId: string) => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;

  return useQuery({
    queryKey: ['integrations', integrationId, 'sync-status', organizationId],
    queryFn: () => integrationsApi.getSyncStatus(integrationId, organizationId!),
    enabled: !!organizationId && !!integrationId,
    refetchInterval: 5000, // Poll every 5 seconds
  });
};

// ============================================
// API Key Hooks
// ============================================

export const useApiKeys = (page = 0, size = 20) => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;

  return useQuery({
    queryKey: ['api-keys', organizationId, page, size],
    queryFn: () => integrationsApi.listApiKeys(organizationId!, page, size),
    enabled: !!organizationId,
  });
};

export const useApiKey = (id: string) => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;

  return useQuery({
    queryKey: ['api-keys', id, organizationId],
    queryFn: () => integrationsApi.getApiKey(id, organizationId!),
    enabled: !!organizationId && !!id,
  });
};

export const useCreateApiKey = () => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: CreateApiKeyRequest) => integrationsApi.createApiKey(organizationId!, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['api-keys'] });
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to create API key');
    },
  });
};

export const useRotateApiKey = () => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: string) => integrationsApi.rotateApiKey(id, organizationId!),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['api-keys'] });
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to rotate API key');
    },
  });
};

export const useRevokeApiKey = () => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: string) => integrationsApi.revokeApiKey(id, organizationId!),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['api-keys'] });
      toast.success('API key revoked');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to revoke API key');
    },
  });
};

export const useDeleteApiKey = () => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: string) => integrationsApi.deleteApiKey(id, organizationId!),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['api-keys'] });
      toast.success('API key deleted');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to delete API key');
    },
  });
};

export const useApiKeyUsage = (id: string, days = 30) => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;

  return useQuery({
    queryKey: ['api-keys', id, 'usage', organizationId, days],
    queryFn: () => integrationsApi.getApiKeyUsage(id, organizationId!, days),
    enabled: !!organizationId && !!id,
  });
};

// ============================================
// Webhook Hooks
// ============================================

export const useWebhooks = (page = 0, size = 20) => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;

  return useQuery({
    queryKey: ['webhooks', organizationId, page, size],
    queryFn: () => integrationsApi.listWebhooks(organizationId!, page, size),
    enabled: !!organizationId,
  });
};

export const useWebhook = (id: string) => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;

  return useQuery({
    queryKey: ['webhooks', id, organizationId],
    queryFn: () => integrationsApi.getWebhook(id, organizationId!),
    enabled: !!organizationId && !!id,
  });
};

export const useCreateWebhook = () => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: CreateWebhookRequest) => integrationsApi.createWebhook(organizationId!, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['webhooks'] });
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to create webhook');
    },
  });
};

export const useUpdateWebhook = () => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ id, data }: { id: string; data: UpdateWebhookRequest }) =>
      integrationsApi.updateWebhook(id, organizationId!, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['webhooks'] });
      toast.success('Webhook updated');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to update webhook');
    },
  });
};

export const useDeleteWebhook = () => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: string) => integrationsApi.deleteWebhook(id, organizationId!),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['webhooks'] });
      toast.success('Webhook deleted');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to delete webhook');
    },
  });
};

export const useSendTestEvent = () => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: string) => integrationsApi.sendTestEvent(id, organizationId!),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['webhooks'] });
      toast.success('Test event sent');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to send test event');
    },
  });
};

export const useWebhookDeliveryLogs = (webhookId: string, page = 0, size = 20) => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;

  return useQuery({
    queryKey: ['webhooks', webhookId, 'logs', organizationId, page, size],
    queryFn: () => integrationsApi.getDeliveryLogs(webhookId, organizationId!, page, size),
    enabled: !!organizationId && !!webhookId,
  });
};

export const useWebhookEventTypes = () => {
  return useQuery({
    queryKey: ['webhooks', 'event-types'],
    queryFn: () => integrationsApi.getEventTypes(),
    staleTime: 30 * 60 * 1000, // 30 minutes
  });
};

// ============================================
// Import/Export Hooks
// ============================================

export const useStartImport = () => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({
      type,
      file,
      config,
    }: {
      type: string;
      file: File;
      config?: StartImportRequest;
    }) => integrationsApi.startImport(type, organizationId!, file, config),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['import-jobs'] });
      toast.success('Import started');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to start import');
    },
  });
};

export const useImportJob = (id: string) => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;

  return useQuery({
    queryKey: ['import-jobs', id, organizationId],
    queryFn: () => integrationsApi.getImportJob(id, organizationId!),
    enabled: !!organizationId && !!id,
    refetchInterval: (query) =>
      query.state.data?.status === 'processing' || query.state.data?.status === 'pending' ? 2000 : false,
  });
};

export const useImportJobs = (page = 0, size = 20) => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;

  return useQuery({
    queryKey: ['import-jobs', organizationId, page, size],
    queryFn: () => integrationsApi.listImportJobs(organizationId!, page, size),
    enabled: !!organizationId,
  });
};

export const useCancelImport = () => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: string) => integrationsApi.cancelImport(id, organizationId!),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['import-jobs'] });
      toast.success('Import cancelled');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to cancel import');
    },
  });
};

export const useStartExport = () => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ type, data }: { type: string; data?: StartExportRequest }) =>
      integrationsApi.startExport(type, organizationId!, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['export-jobs'] });
      toast.success('Export started');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to start export');
    },
  });
};

export const useExportJob = (id: string) => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;

  return useQuery({
    queryKey: ['export-jobs', id, organizationId],
    queryFn: () => integrationsApi.getExportJob(id, organizationId!),
    enabled: !!organizationId && !!id,
    refetchInterval: (query) =>
      query.state.data?.status === 'processing' || query.state.data?.status === 'pending' ? 2000 : false,
  });
};

export const useExportJobs = (page = 0, size = 20) => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;

  return useQuery({
    queryKey: ['export-jobs', organizationId, page, size],
    queryFn: () => integrationsApi.listExportJobs(organizationId!, page, size),
    enabled: !!organizationId,
  });
};

export const useDownloadableExports = () => {
  const { user } = useAuthStore();
  const organizationId = user?.organizationId;

  return useQuery({
    queryKey: ['export-jobs', 'downloadable', organizationId],
    queryFn: () => integrationsApi.getDownloadableExports(organizationId!),
    enabled: !!organizationId,
  });
};
