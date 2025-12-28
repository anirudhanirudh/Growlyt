/**
 * Lead Management Hooks with Seed Data Fallback - MOD-06
 *
 * SAMPLE DATA INTEGRATION
 * These hooks wrap the original Lead hooks and provide seed data fallback
 * when the backend returns empty/error responses.
 *
 * Usage: Import these hooks instead of the original useLeads hooks when
 * you want seed data fallback for visualization.
 */

import { useQuery } from '@tanstack/react-query';
import { useAuthStore } from '@/stores/authStore';
import {
  leadApi,
  scoringRuleApi,
  captureFormApi,
  nurtureSequenceApi,
  emailTemplateApi,
  type LeadFilterParams,
} from '@/lib/api/leads';
import { leadSeedData } from '@/lib/seed-data/lead-seed-data';
import { leadQueryKeys } from './useLeads';
import type {
  Lead,
  LeadListItem,
  LeadStats,
  LeadActivity,
  LeadNote,
  LeadScoringRule,
  ScoreBreakdown,
  CaptureForm,
  NurtureSequence,
  NurtureStep,
  EmailTemplate,
  EmbedCode,
} from '@/types/lead';

// ============================================
// Seed Data Configuration
// ============================================

/** Check if we should use seed data (can be controlled via localStorage) */
const shouldUseSeedData = () => {
  if (typeof window !== 'undefined') {
    const stored = localStorage.getItem('growlyt_use_seed_data');
    return stored === null || stored === 'true';
  }
  return true;
};

// ============================================
// Types
// ============================================

export interface SeedDataResult<T> {
  data: T;
  isFromSeedData: boolean;
}

// ============================================
// Lead Stats Hook with Seed Data
// ============================================

export function useLeadStatsWithSeedData() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: [...leadQueryKeys.leads.stats(organization?.id || ''), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<LeadStats>> => {
      if (!organization?.id) throw new Error('No organization');

      try {
        const stats = await leadApi.getStats(organization.id);
        if (stats) {
          return { data: stats, isFromSeedData: false };
        }
        throw new Error('No stats');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedStats = leadSeedData.createStats();
          return { data: seedStats, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!organization?.id,
    staleTime: 60000,
  });
}

// ============================================
// Leads List Hook with Seed Data
// ============================================

export function useLeadsWithSeedData(params?: LeadFilterParams) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: [...leadQueryKeys.leads.list(organization?.id || '', params), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: LeadListItem[]; totalElements: number }>> => {
      if (!organization?.id) throw new Error('No organization');

      try {
        const result = await leadApi.list(organization.id, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty leads');
      } catch (error) {
        if (shouldUseSeedData()) {
          let seedLeads = leadSeedData.createLeadListItems(30);

          // Apply filters
          if (params?.status) {
            seedLeads = seedLeads.filter((l) => l.status === params.status);
          }
          if (params?.source) {
            seedLeads = seedLeads.filter((l) => l.source === params.source);
          }
          if (params?.temperature) {
            seedLeads = seedLeads.filter((l) => l.temperature === params.temperature);
          }
          if (params?.search) {
            const search = params.search.toLowerCase();
            seedLeads = seedLeads.filter(
              (l) =>
                l.email.toLowerCase().includes(search) ||
                l.firstName?.toLowerCase().includes(search) ||
                l.lastName?.toLowerCase().includes(search) ||
                l.company?.toLowerCase().includes(search)
            );
          }

          // Apply pagination
          const page = params?.page || 0;
          const size = params?.size || 20;
          const paginatedLeads = seedLeads.slice(page * size, (page + 1) * size);

          return {
            data: { content: paginatedLeads, totalElements: seedLeads.length },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!organization?.id,
    staleTime: 30000,
  });
}

// ============================================
// Single Lead Hook with Seed Data
// ============================================

export function useLeadWithSeedData(leadId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: [...leadQueryKeys.leads.detail(organization?.id || '', leadId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<Lead>> => {
      if (!organization?.id) throw new Error('No organization');

      try {
        const lead = await leadApi.get(organization.id, leadId);
        if (lead) {
          return { data: lead, isFromSeedData: false };
        }
        throw new Error('Lead not found');
      } catch (error) {
        if (shouldUseSeedData()) {
          // Extract index from leadId or use 0
          const index = parseInt(leadId.replace('lead-', '')) || 0;
          const seedLead = leadSeedData.createLead(index);
          seedLead.id = leadId;
          return { data: seedLead, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!organization?.id && !!leadId,
  });
}

// ============================================
// Lead Score Breakdown Hook with Seed Data
// ============================================

export function useLeadScoreBreakdownWithSeedData(leadId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: [...leadQueryKeys.leads.scoreBreakdown(organization?.id || '', leadId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<ScoreBreakdown>> => {
      if (!organization?.id) throw new Error('No organization');

      try {
        const breakdown = await leadApi.getScoreBreakdown(organization.id, leadId);
        if (breakdown) {
          return { data: breakdown, isFromSeedData: false };
        }
        throw new Error('No breakdown');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedBreakdown = leadSeedData.createScoreBreakdown(leadId);
          return { data: seedBreakdown, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!organization?.id && !!leadId,
  });
}

// ============================================
// Lead Activities Hook with Seed Data
// ============================================

export function useLeadActivitiesWithSeedData(leadId: string, params?: { page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: [...leadQueryKeys.leads.activities(organization?.id || '', leadId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: LeadActivity[]; totalElements: number }>> => {
      if (!organization?.id) throw new Error('No organization');

      try {
        const result = await leadApi.getActivities(organization.id, leadId, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty activities');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedActivities = leadSeedData.createActivities(leadId);
          const page = params?.page || 0;
          const size = params?.size || 20;
          const paginatedActivities = seedActivities.slice(page * size, (page + 1) * size);
          return {
            data: { content: paginatedActivities, totalElements: seedActivities.length },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!organization?.id && !!leadId,
  });
}

// ============================================
// Lead Notes Hook with Seed Data
// ============================================

export function useLeadNotesWithSeedData(leadId: string, params?: { page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: [...leadQueryKeys.leads.notes(organization?.id || '', leadId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: LeadNote[]; totalElements: number }>> => {
      if (!organization?.id) throw new Error('No organization');

      try {
        const result = await leadApi.getNotes(organization.id, leadId, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty notes');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedNotes = leadSeedData.createNotes(leadId);
          return {
            data: { content: seedNotes, totalElements: seedNotes.length },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!organization?.id && !!leadId,
  });
}

// ============================================
// Scoring Rules Hooks with Seed Data
// ============================================

export function useScoringRulesWithSeedData(params?: { page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: [...leadQueryKeys.scoringRules.list(organization?.id || ''), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: LeadScoringRule[]; totalElements: number }>> => {
      if (!organization?.id) throw new Error('No organization');

      try {
        const result = await scoringRuleApi.list(organization.id, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty rules');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedRules = leadSeedData.createScoringRules();
          const page = params?.page || 0;
          const size = params?.size || 20;
          const paginatedRules = seedRules.slice(page * size, (page + 1) * size);
          return {
            data: { content: paginatedRules, totalElements: seedRules.length },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!organization?.id,
  });
}

export function useActiveScoringRulesWithSeedData() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: [...leadQueryKeys.scoringRules.active(organization?.id || ''), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<LeadScoringRule[]>> => {
      if (!organization?.id) throw new Error('No organization');

      try {
        const rules = await scoringRuleApi.getActive(organization.id);
        if (rules && rules.length > 0) {
          return { data: rules, isFromSeedData: false };
        }
        throw new Error('Empty rules');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedRules = leadSeedData.createScoringRules().filter((r) => r.isActive);
          return { data: seedRules, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!organization?.id,
  });
}

// ============================================
// Capture Forms Hooks with Seed Data
// ============================================

export function useCaptureFormsWithSeedData(params?: { page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: [...leadQueryKeys.captureForms.list(organization?.id || ''), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: CaptureForm[]; totalElements: number }>> => {
      if (!organization?.id) throw new Error('No organization');

      try {
        const result = await captureFormApi.list(organization.id, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty forms');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedForms = leadSeedData.createCaptureForms();
          return {
            data: { content: seedForms, totalElements: seedForms.length },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!organization?.id,
  });
}

export function useCaptureFormWithSeedData(formId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: [...leadQueryKeys.captureForms.detail(organization?.id || '', formId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<CaptureForm>> => {
      if (!organization?.id) throw new Error('No organization');

      try {
        const form = await captureFormApi.get(organization.id, formId);
        if (form) {
          return { data: form, isFromSeedData: false };
        }
        throw new Error('Form not found');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedForms = leadSeedData.createCaptureForms();
          const form = seedForms.find((f) => f.id === formId) || seedForms[0];
          return { data: { ...form, id: formId }, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!organization?.id && !!formId,
  });
}

export function useFormEmbedCodeWithSeedData(formId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: [...leadQueryKeys.captureForms.embed(organization?.id || '', formId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<EmbedCode>> => {
      if (!organization?.id) throw new Error('No organization');

      try {
        const embedCode = await captureFormApi.getEmbedCode(organization.id, formId);
        if (embedCode) {
          return { data: embedCode, isFromSeedData: false };
        }
        throw new Error('No embed code');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedEmbedCode = leadSeedData.createEmbedCode(formId);
          return { data: seedEmbedCode, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!organization?.id && !!formId,
  });
}

// ============================================
// Nurture Sequences Hooks with Seed Data
// ============================================

export function useNurtureSequencesWithSeedData(params?: { page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: [...leadQueryKeys.nurtureSequences.list(organization?.id || ''), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: NurtureSequence[]; totalElements: number }>> => {
      if (!organization?.id) throw new Error('No organization');

      try {
        const result = await nurtureSequenceApi.list(organization.id, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty sequences');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedSequences = leadSeedData.createNurtureSequences();
          return {
            data: { content: seedSequences, totalElements: seedSequences.length },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!organization?.id,
  });
}

export function useNurtureSequenceWithSeedData(sequenceId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: [...leadQueryKeys.nurtureSequences.detail(organization?.id || '', sequenceId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<NurtureSequence & { steps: NurtureStep[] }>> => {
      if (!organization?.id) throw new Error('No organization');

      try {
        const sequence = await nurtureSequenceApi.get(organization.id, sequenceId);
        if (sequence) {
          // Ensure steps array exists
          const sequenceWithSteps = {
            ...sequence,
            steps: sequence.steps || [],
          };
          return { data: sequenceWithSteps, isFromSeedData: false };
        }
        throw new Error('Sequence not found');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedSequences = leadSeedData.createNurtureSequences();
          const sequence = seedSequences.find((s) => s.id === sequenceId) || seedSequences[0];
          const steps = leadSeedData.createNurtureSteps(sequenceId);
          return {
            data: { ...sequence, id: sequenceId, steps },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!organization?.id && !!sequenceId,
  });
}

export function useActiveNurtureSequencesWithSeedData() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: [...leadQueryKeys.nurtureSequences.active(organization?.id || ''), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<NurtureSequence[]>> => {
      if (!organization?.id) throw new Error('No organization');

      try {
        const sequences = await nurtureSequenceApi.getActive(organization.id);
        if (sequences && sequences.length > 0) {
          return { data: sequences, isFromSeedData: false };
        }
        throw new Error('Empty sequences');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedSequences = leadSeedData.createNurtureSequences().filter((s) => s.isActive);
          return { data: seedSequences, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!organization?.id,
  });
}

// ============================================
// Email Templates Hooks with Seed Data
// ============================================

export function useEmailTemplatesWithSeedData(params?: { page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: [...leadQueryKeys.emailTemplates.list(organization?.id || ''), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: EmailTemplate[]; totalElements: number }>> => {
      if (!organization?.id) throw new Error('No organization');

      try {
        const result = await emailTemplateApi.list(organization.id, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty templates');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedTemplates = leadSeedData.createEmailTemplates();
          return {
            data: { content: seedTemplates, totalElements: seedTemplates.length },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!organization?.id,
  });
}

export function useEmailTemplateWithSeedData(templateId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: [...leadQueryKeys.emailTemplates.detail(organization?.id || '', templateId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<EmailTemplate>> => {
      if (!organization?.id) throw new Error('No organization');

      try {
        const template = await emailTemplateApi.get(organization.id, templateId);
        if (template) {
          return { data: template, isFromSeedData: false };
        }
        throw new Error('Template not found');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedTemplates = leadSeedData.createEmailTemplates();
          const template = seedTemplates.find((t) => t.id === templateId) || seedTemplates[0];
          return { data: { ...template, id: templateId }, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!organization?.id && !!templateId,
  });
}

export function useActiveEmailTemplatesWithSeedData() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: [...leadQueryKeys.emailTemplates.active(organization?.id || ''), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<EmailTemplate[]>> => {
      if (!organization?.id) throw new Error('No organization');

      try {
        const templates = await emailTemplateApi.getActive(organization.id);
        if (templates && templates.length > 0) {
          return { data: templates, isFromSeedData: false };
        }
        throw new Error('Empty templates');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedTemplates = leadSeedData.createEmailTemplates().filter((t) => t.isActive);
          return { data: seedTemplates, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!organization?.id,
  });
}

// ============================================
// Export all hooks
// ============================================

export const leadHooksWithSeedData = {
  useLeadStatsWithSeedData,
  useLeadsWithSeedData,
  useLeadWithSeedData,
  useLeadScoreBreakdownWithSeedData,
  useLeadActivitiesWithSeedData,
  useLeadNotesWithSeedData,
  useScoringRulesWithSeedData,
  useActiveScoringRulesWithSeedData,
  useCaptureFormsWithSeedData,
  useCaptureFormWithSeedData,
  useFormEmbedCodeWithSeedData,
  useNurtureSequencesWithSeedData,
  useNurtureSequenceWithSeedData,
  useActiveNurtureSequencesWithSeedData,
  useEmailTemplatesWithSeedData,
  useEmailTemplateWithSeedData,
  useActiveEmailTemplatesWithSeedData,
};
