/**
 * Lead Management React Query Hooks - MOD-07
 */
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { toast } from 'sonner';
import { useAuthStore } from '@/stores/authStore';
import {
  leadApi,
  scoringRuleApi,
  captureFormApi,
  nurtureSequenceApi,
  emailTemplateApi,
  type CreateLeadRequest,
  type UpdateLeadRequest,
  type CreateLeadNoteRequest,
  type LeadFilterParams,
  type CreateScoringRuleRequest,
  type CreateCaptureFormRequest,
  type CreateNurtureSequenceRequest,
  type CreateNurtureStepRequest,
  type CreateEmailTemplateRequest,
  type EmailPreviewRequest,
  type SendTestEmailRequest,
} from '@/lib/api/leads';
import type { LeadStatus } from '@/types/lead';

// ============================================
// Query Keys
// ============================================

export const leadQueryKeys = {
  leads: {
    all: (orgId: string) => ['leads', orgId] as const,
    list: (orgId: string, filters?: LeadFilterParams) => ['leads', orgId, 'list', filters] as const,
    detail: (orgId: string, id: string) => ['leads', orgId, id] as const,
    stats: (orgId: string) => ['leads', orgId, 'stats'] as const,
    activities: (orgId: string, id: string) => ['leads', orgId, id, 'activities'] as const,
    notes: (orgId: string, id: string) => ['leads', orgId, id, 'notes'] as const,
    scoreBreakdown: (orgId: string, id: string) => ['leads', orgId, id, 'score'] as const,
  },
  scoringRules: {
    all: (orgId: string) => ['scoring-rules', orgId] as const,
    list: (orgId: string) => ['scoring-rules', orgId, 'list'] as const,
    active: (orgId: string) => ['scoring-rules', orgId, 'active'] as const,
    detail: (orgId: string, id: string) => ['scoring-rules', orgId, id] as const,
  },
  captureForms: {
    all: (orgId: string) => ['capture-forms', orgId] as const,
    list: (orgId: string) => ['capture-forms', orgId, 'list'] as const,
    active: (orgId: string) => ['capture-forms', orgId, 'active'] as const,
    detail: (orgId: string, id: string) => ['capture-forms', orgId, id] as const,
    embed: (orgId: string, id: string) => ['capture-forms', orgId, id, 'embed'] as const,
  },
  nurtureSequences: {
    all: (orgId: string) => ['nurture-sequences', orgId] as const,
    list: (orgId: string) => ['nurture-sequences', orgId, 'list'] as const,
    active: (orgId: string) => ['nurture-sequences', orgId, 'active'] as const,
    detail: (orgId: string, id: string) => ['nurture-sequences', orgId, id] as const,
  },
  emailTemplates: {
    all: (orgId: string) => ['email-templates', orgId] as const,
    list: (orgId: string) => ['email-templates', orgId, 'list'] as const,
    active: (orgId: string) => ['email-templates', orgId, 'active'] as const,
    detail: (orgId: string, id: string) => ['email-templates', orgId, id] as const,
  },
};

// ============================================
// Lead Hooks
// ============================================

export function useLeads(params?: LeadFilterParams) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: leadQueryKeys.leads.list(organization?.id || '', params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return leadApi.list(organization.id, params);
    },
    enabled: !!organization?.id,
    staleTime: 30000,
  });
}

export function useLead(leadId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: leadQueryKeys.leads.detail(organization?.id || '', leadId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return leadApi.get(organization.id, leadId);
    },
    enabled: !!organization?.id && !!leadId,
  });
}

export function useLeadStats() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: leadQueryKeys.leads.stats(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return leadApi.getStats(organization.id);
    },
    enabled: !!organization?.id,
    staleTime: 60000,
  });
}

export function useCreateLead() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: CreateLeadRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return leadApi.create(organization.id, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.leads.all(organization?.id || '') });
      toast.success('Lead created successfully');
    },
    onError: () => {
      toast.error('Failed to create lead');
    },
  });
}

export function useUpdateLead() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ leadId, data }: { leadId: string; data: UpdateLeadRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return leadApi.update(organization.id, leadId, data);
    },
    onSuccess: (_, { leadId }) => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.leads.all(organization?.id || '') });
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.leads.detail(organization?.id || '', leadId) });
      toast.success('Lead updated successfully');
    },
    onError: () => {
      toast.error('Failed to update lead');
    },
  });
}

export function useDeleteLead() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (leadId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await leadApi.delete(organization.id, leadId);
      return leadId;
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.leads.all(organization?.id || '') });
      toast.success('Lead deleted');
    },
    onError: () => {
      toast.error('Failed to delete lead');
    },
  });
}

export function useAddLeadTag() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ leadId, tag }: { leadId: string; tag: string }) => {
      if (!organization?.id) throw new Error('No organization');
      return leadApi.addTag(organization.id, leadId, tag);
    },
    onSuccess: (_, { leadId }) => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.leads.detail(organization?.id || '', leadId) });
      toast.success('Tag added');
    },
    onError: () => {
      toast.error('Failed to add tag');
    },
  });
}

export function useRemoveLeadTag() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ leadId, tag }: { leadId: string; tag: string }) => {
      if (!organization?.id) throw new Error('No organization');
      return leadApi.removeTag(organization.id, leadId, tag);
    },
    onSuccess: (_, { leadId }) => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.leads.detail(organization?.id || '', leadId) });
      toast.success('Tag removed');
    },
    onError: () => {
      toast.error('Failed to remove tag');
    },
  });
}

export function useUpdateLeadStatus() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ leadId, status }: { leadId: string; status: LeadStatus }) => {
      if (!organization?.id) throw new Error('No organization');
      return leadApi.updateStatus(organization.id, leadId, status);
    },
    onSuccess: (_, { leadId }) => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.leads.all(organization?.id || '') });
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.leads.detail(organization?.id || '', leadId) });
      toast.success('Status updated');
    },
    onError: () => {
      toast.error('Failed to update status');
    },
  });
}

export function useAssignLead() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ leadId, userId }: { leadId: string; userId?: string }) => {
      if (!organization?.id) throw new Error('No organization');
      return leadApi.assign(organization.id, leadId, userId);
    },
    onSuccess: (_, { leadId }) => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.leads.detail(organization?.id || '', leadId) });
      toast.success('Lead assigned');
    },
    onError: () => {
      toast.error('Failed to assign lead');
    },
  });
}

export function useLeadScoreBreakdown(leadId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: leadQueryKeys.leads.scoreBreakdown(organization?.id || '', leadId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return leadApi.getScoreBreakdown(organization.id, leadId);
    },
    enabled: !!organization?.id && !!leadId,
  });
}

export function useLeadActivities(leadId: string, params?: { page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: leadQueryKeys.leads.activities(organization?.id || '', leadId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return leadApi.getActivities(organization.id, leadId, params);
    },
    enabled: !!organization?.id && !!leadId,
  });
}

export function useLeadNotes(leadId: string, params?: { page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: leadQueryKeys.leads.notes(organization?.id || '', leadId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return leadApi.getNotes(organization.id, leadId, params);
    },
    enabled: !!organization?.id && !!leadId,
  });
}

export function useAddLeadNote() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ leadId, data }: { leadId: string; data: CreateLeadNoteRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return leadApi.addNote(organization.id, leadId, data);
    },
    onSuccess: (_, { leadId }) => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.leads.notes(organization?.id || '', leadId) });
      toast.success('Note added');
    },
    onError: () => {
      toast.error('Failed to add note');
    },
  });
}

// ============================================
// Scoring Rule Hooks
// ============================================

export function useScoringRules(params?: { page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: leadQueryKeys.scoringRules.list(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return scoringRuleApi.list(organization.id, params);
    },
    enabled: !!organization?.id,
  });
}

export function useActiveScoringRules() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: leadQueryKeys.scoringRules.active(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return scoringRuleApi.getActive(organization.id);
    },
    enabled: !!organization?.id,
  });
}

export function useScoringRule(ruleId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: leadQueryKeys.scoringRules.detail(organization?.id || '', ruleId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return scoringRuleApi.get(organization.id, ruleId);
    },
    enabled: !!organization?.id && !!ruleId,
  });
}

export function useCreateScoringRule() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: CreateScoringRuleRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return scoringRuleApi.create(organization.id, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.scoringRules.all(organization?.id || '') });
      toast.success('Scoring rule created');
    },
    onError: () => {
      toast.error('Failed to create scoring rule');
    },
  });
}

export function useUpdateScoringRule() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ ruleId, data }: { ruleId: string; data: CreateScoringRuleRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return scoringRuleApi.update(organization.id, ruleId, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.scoringRules.all(organization?.id || '') });
      toast.success('Scoring rule updated');
    },
    onError: () => {
      toast.error('Failed to update scoring rule');
    },
  });
}

export function useDeleteScoringRule() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (ruleId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await scoringRuleApi.delete(organization.id, ruleId);
      return ruleId;
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.scoringRules.all(organization?.id || '') });
      toast.success('Scoring rule deleted');
    },
    onError: () => {
      toast.error('Failed to delete scoring rule');
    },
  });
}

export function useToggleScoringRule() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (ruleId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return scoringRuleApi.toggle(organization.id, ruleId);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.scoringRules.all(organization?.id || '') });
      toast.success('Rule status updated');
    },
    onError: () => {
      toast.error('Failed to toggle rule');
    },
  });
}

export function useRecalculateScores() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return scoringRuleApi.recalculateAll(organization.id);
    },
    onSuccess: (result) => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.leads.all(organization?.id || '') });
      toast.success(`Recalculated scores for ${result.leadsUpdated} leads`);
    },
    onError: () => {
      toast.error('Failed to recalculate scores');
    },
  });
}

// ============================================
// Capture Form Hooks
// ============================================

export function useCaptureForms(params?: { page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: leadQueryKeys.captureForms.list(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return captureFormApi.list(organization.id, params);
    },
    enabled: !!organization?.id,
  });
}

export function useActiveCaptureForms() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: leadQueryKeys.captureForms.active(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return captureFormApi.getActive(organization.id);
    },
    enabled: !!organization?.id,
  });
}

export function useCaptureForm(formId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: leadQueryKeys.captureForms.detail(organization?.id || '', formId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return captureFormApi.get(organization.id, formId);
    },
    enabled: !!organization?.id && !!formId,
  });
}

export function useCreateCaptureForm() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: CreateCaptureFormRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return captureFormApi.create(organization.id, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.captureForms.all(organization?.id || '') });
      toast.success('Form created successfully');
    },
    onError: () => {
      toast.error('Failed to create form');
    },
  });
}

export function useUpdateCaptureForm() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ formId, data }: { formId: string; data: CreateCaptureFormRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return captureFormApi.update(organization.id, formId, data);
    },
    onSuccess: (_, { formId }) => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.captureForms.all(organization?.id || '') });
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.captureForms.detail(organization?.id || '', formId) });
      toast.success('Form updated successfully');
    },
    onError: () => {
      toast.error('Failed to update form');
    },
  });
}

export function useDeleteCaptureForm() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (formId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await captureFormApi.delete(organization.id, formId);
      return formId;
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.captureForms.all(organization?.id || '') });
      toast.success('Form deleted');
    },
    onError: () => {
      toast.error('Failed to delete form');
    },
  });
}

export function useToggleCaptureForm() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (formId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return captureFormApi.toggle(organization.id, formId);
    },
    onSuccess: (_, formId) => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.captureForms.all(organization?.id || '') });
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.captureForms.detail(organization?.id || '', formId) });
      toast.success('Form status updated');
    },
    onError: () => {
      toast.error('Failed to toggle form');
    },
  });
}

export function useFormEmbedCode(formId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: leadQueryKeys.captureForms.embed(organization?.id || '', formId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return captureFormApi.getEmbedCode(organization.id, formId);
    },
    enabled: !!organization?.id && !!formId,
  });
}

// ============================================
// Nurture Sequence Hooks
// ============================================

export function useNurtureSequences(params?: { page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: leadQueryKeys.nurtureSequences.list(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return nurtureSequenceApi.list(organization.id, params);
    },
    enabled: !!organization?.id,
  });
}

export function useActiveNurtureSequences() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: leadQueryKeys.nurtureSequences.active(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return nurtureSequenceApi.getActive(organization.id);
    },
    enabled: !!organization?.id,
  });
}

export function useNurtureSequence(sequenceId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: leadQueryKeys.nurtureSequences.detail(organization?.id || '', sequenceId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return nurtureSequenceApi.get(organization.id, sequenceId);
    },
    enabled: !!organization?.id && !!sequenceId,
  });
}

export function useCreateNurtureSequence() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: CreateNurtureSequenceRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return nurtureSequenceApi.create(organization.id, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.nurtureSequences.all(organization?.id || '') });
      toast.success('Sequence created successfully');
    },
    onError: () => {
      toast.error('Failed to create sequence');
    },
  });
}

export function useUpdateNurtureSequence() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ sequenceId, data }: { sequenceId: string; data: CreateNurtureSequenceRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return nurtureSequenceApi.update(organization.id, sequenceId, data);
    },
    onSuccess: (_, { sequenceId }) => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.nurtureSequences.all(organization?.id || '') });
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.nurtureSequences.detail(organization?.id || '', sequenceId) });
      toast.success('Sequence updated successfully');
    },
    onError: () => {
      toast.error('Failed to update sequence');
    },
  });
}

export function useDeleteNurtureSequence() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (sequenceId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await nurtureSequenceApi.delete(organization.id, sequenceId);
      return sequenceId;
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.nurtureSequences.all(organization?.id || '') });
      toast.success('Sequence deleted');
    },
    onError: () => {
      toast.error('Failed to delete sequence');
    },
  });
}

export function useActivateNurtureSequence() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (sequenceId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return nurtureSequenceApi.activate(organization.id, sequenceId);
    },
    onSuccess: (_, sequenceId) => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.nurtureSequences.all(organization?.id || '') });
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.nurtureSequences.detail(organization?.id || '', sequenceId) });
      toast.success('Sequence activated');
    },
    onError: () => {
      toast.error('Failed to activate sequence');
    },
  });
}

export function useDeactivateNurtureSequence() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (sequenceId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return nurtureSequenceApi.deactivate(organization.id, sequenceId);
    },
    onSuccess: (_, sequenceId) => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.nurtureSequences.all(organization?.id || '') });
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.nurtureSequences.detail(organization?.id || '', sequenceId) });
      toast.success('Sequence deactivated');
    },
    onError: () => {
      toast.error('Failed to deactivate sequence');
    },
  });
}

export function useCreateNurtureStep() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ sequenceId, data }: { sequenceId: string; data: CreateNurtureStepRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return nurtureSequenceApi.createStep(organization.id, sequenceId, data);
    },
    onSuccess: (_, { sequenceId }) => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.nurtureSequences.detail(organization?.id || '', sequenceId) });
      toast.success('Step added');
    },
    onError: () => {
      toast.error('Failed to add step');
    },
  });
}

export function useUpdateNurtureStep() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ sequenceId, stepId, data }: { sequenceId: string; stepId: string; data: CreateNurtureStepRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return nurtureSequenceApi.updateStep(organization.id, sequenceId, stepId, data);
    },
    onSuccess: (_, { sequenceId }) => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.nurtureSequences.detail(organization?.id || '', sequenceId) });
      toast.success('Step updated');
    },
    onError: () => {
      toast.error('Failed to update step');
    },
  });
}

export function useDeleteNurtureStep() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ sequenceId, stepId }: { sequenceId: string; stepId: string }) => {
      if (!organization?.id) throw new Error('No organization');
      await nurtureSequenceApi.deleteStep(organization.id, sequenceId, stepId);
      return { sequenceId, stepId };
    },
    onSuccess: (_, { sequenceId }) => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.nurtureSequences.detail(organization?.id || '', sequenceId) });
      toast.success('Step deleted');
    },
    onError: () => {
      toast.error('Failed to delete step');
    },
  });
}

export function useEnrollLeadInSequence() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ sequenceId, leadId }: { sequenceId: string; leadId: string }) => {
      if (!organization?.id) throw new Error('No organization');
      return nurtureSequenceApi.enrollLead(organization.id, sequenceId, leadId);
    },
    onSuccess: (_, { leadId }) => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.leads.detail(organization?.id || '', leadId) });
      toast.success('Lead enrolled in sequence');
    },
    onError: () => {
      toast.error('Failed to enroll lead');
    },
  });
}

export function useUnenrollLeadFromSequence() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ sequenceId, leadId, reason }: { sequenceId: string; leadId: string; reason?: string }) => {
      if (!organization?.id) throw new Error('No organization');
      return nurtureSequenceApi.unenrollLead(organization.id, sequenceId, leadId, reason);
    },
    onSuccess: (_, { leadId }) => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.leads.detail(organization?.id || '', leadId) });
      toast.success('Lead removed from sequence');
    },
    onError: () => {
      toast.error('Failed to unenroll lead');
    },
  });
}

// ============================================
// Email Template Hooks
// ============================================

export function useEmailTemplates(params?: { page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: leadQueryKeys.emailTemplates.list(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return emailTemplateApi.list(organization.id, params);
    },
    enabled: !!organization?.id,
  });
}

export function useActiveEmailTemplates() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: leadQueryKeys.emailTemplates.active(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return emailTemplateApi.getActive(organization.id);
    },
    enabled: !!organization?.id,
  });
}

export function useEmailTemplate(templateId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: leadQueryKeys.emailTemplates.detail(organization?.id || '', templateId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return emailTemplateApi.get(organization.id, templateId);
    },
    enabled: !!organization?.id && !!templateId,
  });
}

export function useCreateEmailTemplate() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: CreateEmailTemplateRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return emailTemplateApi.create(organization.id, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.emailTemplates.all(organization?.id || '') });
      toast.success('Template created successfully');
    },
    onError: () => {
      toast.error('Failed to create template');
    },
  });
}

export function useUpdateEmailTemplate() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ templateId, data }: { templateId: string; data: CreateEmailTemplateRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return emailTemplateApi.update(organization.id, templateId, data);
    },
    onSuccess: (_, { templateId }) => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.emailTemplates.all(organization?.id || '') });
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.emailTemplates.detail(organization?.id || '', templateId) });
      toast.success('Template updated successfully');
    },
    onError: () => {
      toast.error('Failed to update template');
    },
  });
}

export function useDeleteEmailTemplate() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (templateId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await emailTemplateApi.delete(organization.id, templateId);
      return templateId;
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: leadQueryKeys.emailTemplates.all(organization?.id || '') });
      toast.success('Template deleted');
    },
    onError: () => {
      toast.error('Failed to delete template');
    },
  });
}

export function usePreviewEmailTemplate() {
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ templateId, data }: { templateId: string; data?: EmailPreviewRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return emailTemplateApi.preview(organization.id, templateId, data);
    },
    onError: () => {
      toast.error('Failed to preview template');
    },
  });
}

export function useSendTestEmail() {
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ templateId, data }: { templateId: string; data: SendTestEmailRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return emailTemplateApi.sendTest(organization.id, templateId, data);
    },
    onSuccess: () => {
      toast.success('Test email sent');
    },
    onError: () => {
      toast.error('Failed to send test email');
    },
  });
}
