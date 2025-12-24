import { api, apiClient } from './client';
import type { SubscriptionTier, SubscriptionStatus } from '@/types/models';

/**
 * Subscription types
 */
export interface Subscription {
  id: string;
  organizationId: string;
  tier: SubscriptionTier;
  status: SubscriptionStatus;
  currentPeriodStart: string;
  currentPeriodEnd: string;
  cancelAtPeriodEnd: boolean;
  trialEnd?: string;
  features: SubscriptionFeatures;
}

export interface SubscriptionFeatures {
  maxArticles: number;
  maxPageViews: number;
  maxLeads: number;
  maxKeywords: number;
  maxTeamMembers: number;
  maxSites: number;
  aiCredits: number;
  customIntegrations: boolean;
  prioritySupport: boolean;
  apiAccess: boolean;
}

export interface Usage {
  articles: { used: number; limit: number };
  pageViews: { used: number; limit: number };
  leads: { used: number; limit: number };
  keywords: { used: number; limit: number };
  aiCredits: { used: number; limit: number };
}

export interface PaymentMethod {
  id: string;
  type: 'card' | 'bank_account';
  brand?: string;
  last4: string;
  expiryMonth?: number;
  expiryYear?: number;
  isDefault: boolean;
}

export interface Invoice {
  id: string;
  number: string;
  amount: number;
  currency: string;
  status: 'draft' | 'open' | 'paid' | 'void' | 'uncollectible';
  description: string;
  createdAt: string;
  paidAt?: string;
  invoiceUrl?: string;
  pdfUrl?: string;
}

export interface Plan {
  id: string;
  tier: SubscriptionTier;
  name: string;
  description: string;
  monthlyPrice: number;
  yearlyPrice: number;
  features: SubscriptionFeatures;
  highlighted?: boolean;
}

export interface CreateSubscriptionRequest {
  tier: SubscriptionTier;
  billingPeriod: 'monthly' | 'yearly';
  paymentMethodId?: string;
}

export interface UpdateSubscriptionRequest {
  tier: SubscriptionTier;
}

/**
 * Billing API service
 */
export const billingApi = {
  /**
   * Get current subscription
   */
  getSubscription: async (): Promise<Subscription | null> => {
    try {
      return await api.get<Subscription>('/billing/subscription');
    } catch {
      return null;
    }
  },

  /**
   * Get current usage
   */
  getUsage: async (): Promise<Usage> => {
    return api.get<Usage>('/billing/usage');
  },

  /**
   * Get available plans
   */
  getPlans: async (): Promise<Plan[]> => {
    return api.get<Plan[]>('/billing/plans');
  },

  /**
   * Create subscription
   */
  createSubscription: async (data: CreateSubscriptionRequest): Promise<Subscription> => {
    return api.post<Subscription>('/billing/subscription', data);
  },

  /**
   * Update subscription (upgrade/downgrade)
   */
  updateSubscription: async (data: UpdateSubscriptionRequest): Promise<Subscription> => {
    return api.put<Subscription>('/billing/subscription', data);
  },

  /**
   * Cancel subscription
   */
  cancelSubscription: async (): Promise<Subscription> => {
    return api.post<Subscription>('/billing/subscription/cancel');
  },

  /**
   * Resume cancelled subscription
   */
  resumeSubscription: async (): Promise<Subscription> => {
    return api.post<Subscription>('/billing/subscription/resume');
  },

  /**
   * Get payment methods
   */
  getPaymentMethods: async (): Promise<PaymentMethod[]> => {
    return api.get<PaymentMethod[]>('/billing/payment-methods');
  },

  /**
   * Add payment method
   */
  addPaymentMethod: async (paymentMethodId: string): Promise<PaymentMethod> => {
    return api.post<PaymentMethod>('/billing/payment-methods', { paymentMethodId });
  },

  /**
   * Set default payment method
   */
  setDefaultPaymentMethod: async (paymentMethodId: string): Promise<void> => {
    await api.put(`/billing/payment-methods/${paymentMethodId}/default`);
  },

  /**
   * Remove payment method
   */
  removePaymentMethod: async (paymentMethodId: string): Promise<void> => {
    await api.delete(`/billing/payment-methods/${paymentMethodId}`);
  },

  /**
   * Get invoices
   */
  getInvoices: async (page = 0, size = 20): Promise<Invoice[]> => {
    const response = await apiClient.get<{ data: { content: Invoice[] } }>('/billing/invoices', {
      params: { page, size },
    });
    return response.data.data.content;
  },

  /**
   * Get Stripe billing portal URL
   */
  getBillingPortalUrl: async (): Promise<{ url: string }> => {
    return api.post<{ url: string }>('/billing/portal');
  },
};

// Static plan data (fallback)
export const PLANS: Plan[] = [
  {
    id: 'starter',
    tier: 'STARTER',
    name: 'Starter',
    description: 'Perfect for small businesses getting started',
    monthlyPrice: 97,
    yearlyPrice: 970,
    features: {
      maxArticles: 10,
      maxPageViews: 5000,
      maxLeads: 100,
      maxKeywords: 10,
      maxTeamMembers: 1,
      maxSites: 1,
      aiCredits: 100,
      customIntegrations: false,
      prioritySupport: false,
      apiAccess: false,
    },
  },
  {
    id: 'growth',
    tier: 'GROWTH',
    name: 'Growth',
    description: 'For growing businesses that need more power',
    monthlyPrice: 297,
    yearlyPrice: 2970,
    highlighted: true,
    features: {
      maxArticles: 30,
      maxPageViews: 50000,
      maxLeads: 1000,
      maxKeywords: 50,
      maxTeamMembers: 5,
      maxSites: 3,
      aiCredits: 500,
      customIntegrations: true,
      prioritySupport: false,
      apiAccess: true,
    },
  },
  {
    id: 'scale',
    tier: 'SCALE',
    name: 'Scale',
    description: 'For established businesses ready to scale',
    monthlyPrice: 697,
    yearlyPrice: 6970,
    features: {
      maxArticles: -1, // Unlimited
      maxPageViews: 200000,
      maxLeads: 5000,
      maxKeywords: 200,
      maxTeamMembers: 15,
      maxSites: 10,
      aiCredits: 2000,
      customIntegrations: true,
      prioritySupport: true,
      apiAccess: true,
    },
  },
];

export default billingApi;
