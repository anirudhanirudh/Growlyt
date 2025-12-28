/**
 * Distribution Module Store - MOD-11 State Management
 */
import { create } from 'zustand';
import type {
  SocialAccount,
  SocialPost,
  RepurposedContent,
  EmailIntegration,
  Newsletter,
  SyndicationChannel,
  SyndicationSubmission,
  DistributionDashboard,
  PostCalendarResponse,
  SocialPlatform,
  SocialPostStatus,
  RepurposedContentStatus,
  NewsletterStatus,
} from '@/types/distribution';

// ============================================
// Filters Types
// ============================================

export interface PostFilters {
  search: string;
  status?: SocialPostStatus;
  platform?: SocialPlatform;
  accountId?: string;
}

export interface RepurposingFilters {
  status?: RepurposedContentStatus;
  platform?: SocialPlatform;
  contentType?: string;
}

export interface NewsletterFilters {
  search: string;
  status?: NewsletterStatus;
  integrationId?: string;
}

export interface SyndicationFilters {
  status?: string;
  channelId?: string;
}

// ============================================
// Store State Interface
// ============================================

interface DistributionState {
  // Dashboard
  dashboard: DistributionDashboard | null;
  dashboardLoading: boolean;

  // Social Accounts
  socialAccounts: SocialAccount[];
  selectedAccount: SocialAccount | null;
  accountsLoading: boolean;

  // Social Posts
  socialPosts: SocialPost[];
  selectedPost: SocialPost | null;
  postFilters: PostFilters;
  postsLoading: boolean;
  postsTotalCount: number;

  // Calendar
  calendarData: PostCalendarResponse | null;
  calendarLoading: boolean;
  selectedDate: string | null;

  // Repurposed Content
  repurposedContent: RepurposedContent[];
  selectedRepurposedContent: RepurposedContent | null;
  repurposingFilters: RepurposingFilters;
  repurposingLoading: boolean;

  // Email Integrations
  emailIntegrations: EmailIntegration[];
  selectedIntegration: EmailIntegration | null;
  integrationsLoading: boolean;

  // Newsletters
  newsletters: Newsletter[];
  selectedNewsletter: Newsletter | null;
  newsletterFilters: NewsletterFilters;
  newslettersLoading: boolean;
  newslettersTotalCount: number;

  // Syndication
  syndicationChannels: SyndicationChannel[];
  syndicationSubmissions: SyndicationSubmission[];
  selectedSubmission: SyndicationSubmission | null;
  syndicationFilters: SyndicationFilters;
  syndicationLoading: boolean;

  // UI State
  activeTab: string;
  isComposerOpen: boolean;
  composerMode: 'create' | 'edit' | 'schedule';
  selectedPlatforms: SocialPlatform[];
}

interface DistributionActions {
  // Dashboard Actions
  setDashboard: (dashboard: DistributionDashboard) => void;
  setDashboardLoading: (loading: boolean) => void;

  // Social Account Actions
  setSocialAccounts: (accounts: SocialAccount[]) => void;
  addSocialAccount: (account: SocialAccount) => void;
  updateSocialAccount: (account: SocialAccount) => void;
  removeSocialAccount: (accountId: string) => void;
  setSelectedAccount: (account: SocialAccount | null) => void;
  setAccountsLoading: (loading: boolean) => void;

  // Social Post Actions
  setSocialPosts: (posts: SocialPost[]) => void;
  addPost: (post: SocialPost) => void;
  updatePost: (post: SocialPost) => void;
  removePost: (postId: string) => void;
  setSelectedPost: (post: SocialPost | null) => void;
  setPostFilters: (filters: Partial<PostFilters>) => void;
  clearPostFilters: () => void;
  setPostsLoading: (loading: boolean) => void;
  setPostsTotalCount: (count: number) => void;

  // Calendar Actions
  setCalendarData: (data: PostCalendarResponse) => void;
  setSelectedDate: (date: string | null) => void;
  setCalendarLoading: (loading: boolean) => void;

  // Repurposed Content Actions
  setRepurposedContent: (content: RepurposedContent[]) => void;
  addRepurposedContent: (content: RepurposedContent) => void;
  updateRepurposedContent: (content: RepurposedContent) => void;
  removeRepurposedContent: (contentId: string) => void;
  setSelectedRepurposedContent: (content: RepurposedContent | null) => void;
  setRepurposingFilters: (filters: Partial<RepurposingFilters>) => void;
  clearRepurposingFilters: () => void;
  setRepurposingLoading: (loading: boolean) => void;

  // Email Integration Actions
  setEmailIntegrations: (integrations: EmailIntegration[]) => void;
  addEmailIntegration: (integration: EmailIntegration) => void;
  updateEmailIntegration: (integration: EmailIntegration) => void;
  removeEmailIntegration: (integrationId: string) => void;
  setSelectedIntegration: (integration: EmailIntegration | null) => void;
  setIntegrationsLoading: (loading: boolean) => void;

  // Newsletter Actions
  setNewsletters: (newsletters: Newsletter[]) => void;
  addNewsletter: (newsletter: Newsletter) => void;
  updateNewsletter: (newsletter: Newsletter) => void;
  removeNewsletter: (newsletterId: string) => void;
  setSelectedNewsletter: (newsletter: Newsletter | null) => void;
  setNewsletterFilters: (filters: Partial<NewsletterFilters>) => void;
  clearNewsletterFilters: () => void;
  setNewslettersLoading: (loading: boolean) => void;
  setNewslettersTotalCount: (count: number) => void;

  // Syndication Actions
  setSyndicationChannels: (channels: SyndicationChannel[]) => void;
  addSyndicationChannel: (channel: SyndicationChannel) => void;
  updateSyndicationChannel: (channel: SyndicationChannel) => void;
  removeSyndicationChannel: (channelId: string) => void;
  setSyndicationSubmissions: (submissions: SyndicationSubmission[]) => void;
  addSyndicationSubmission: (submission: SyndicationSubmission) => void;
  updateSyndicationSubmission: (submission: SyndicationSubmission) => void;
  removeSyndicationSubmission: (submissionId: string) => void;
  setSelectedSubmission: (submission: SyndicationSubmission | null) => void;
  setSyndicationFilters: (filters: Partial<SyndicationFilters>) => void;
  clearSyndicationFilters: () => void;
  setSyndicationLoading: (loading: boolean) => void;

  // UI Actions
  setActiveTab: (tab: string) => void;
  openComposer: (mode: 'create' | 'edit' | 'schedule', post?: SocialPost) => void;
  closeComposer: () => void;
  setSelectedPlatforms: (platforms: SocialPlatform[]) => void;
  togglePlatform: (platform: SocialPlatform) => void;

  // Reset
  reset: () => void;
}

// ============================================
// Initial State
// ============================================

const initialState: DistributionState = {
  // Dashboard
  dashboard: null,
  dashboardLoading: false,

  // Social Accounts
  socialAccounts: [],
  selectedAccount: null,
  accountsLoading: false,

  // Social Posts
  socialPosts: [],
  selectedPost: null,
  postFilters: { search: '' },
  postsLoading: false,
  postsTotalCount: 0,

  // Calendar
  calendarData: null,
  calendarLoading: false,
  selectedDate: null,

  // Repurposed Content
  repurposedContent: [],
  selectedRepurposedContent: null,
  repurposingFilters: {},
  repurposingLoading: false,

  // Email Integrations
  emailIntegrations: [],
  selectedIntegration: null,
  integrationsLoading: false,

  // Newsletters
  newsletters: [],
  selectedNewsletter: null,
  newsletterFilters: { search: '' },
  newslettersLoading: false,
  newslettersTotalCount: 0,

  // Syndication
  syndicationChannels: [],
  syndicationSubmissions: [],
  selectedSubmission: null,
  syndicationFilters: {},
  syndicationLoading: false,

  // UI State
  activeTab: 'dashboard',
  isComposerOpen: false,
  composerMode: 'create',
  selectedPlatforms: [],
};

// ============================================
// Store Implementation
// ============================================

export const useDistributionStore = create<DistributionState & DistributionActions>((set) => ({
  ...initialState,

  // Dashboard Actions
  setDashboard: (dashboard) => set({ dashboard }),
  setDashboardLoading: (loading) => set({ dashboardLoading: loading }),

  // Social Account Actions
  setSocialAccounts: (accounts) => set({ socialAccounts: accounts }),
  addSocialAccount: (account) =>
    set((state) => ({ socialAccounts: [...state.socialAccounts, account] })),
  updateSocialAccount: (account) =>
    set((state) => ({
      socialAccounts: state.socialAccounts.map((a) => (a.id === account.id ? account : a)),
      selectedAccount: state.selectedAccount?.id === account.id ? account : state.selectedAccount,
    })),
  removeSocialAccount: (accountId) =>
    set((state) => ({
      socialAccounts: state.socialAccounts.filter((a) => a.id !== accountId),
      selectedAccount: state.selectedAccount?.id === accountId ? null : state.selectedAccount,
    })),
  setSelectedAccount: (account) => set({ selectedAccount: account }),
  setAccountsLoading: (loading) => set({ accountsLoading: loading }),

  // Social Post Actions
  setSocialPosts: (posts) => set({ socialPosts: posts }),
  addPost: (post) => set((state) => ({ socialPosts: [post, ...state.socialPosts] })),
  updatePost: (post) =>
    set((state) => ({
      socialPosts: state.socialPosts.map((p) => (p.id === post.id ? post : p)),
      selectedPost: state.selectedPost?.id === post.id ? post : state.selectedPost,
    })),
  removePost: (postId) =>
    set((state) => ({
      socialPosts: state.socialPosts.filter((p) => p.id !== postId),
      selectedPost: state.selectedPost?.id === postId ? null : state.selectedPost,
    })),
  setSelectedPost: (post) => set({ selectedPost: post }),
  setPostFilters: (filters) =>
    set((state) => ({ postFilters: { ...state.postFilters, ...filters } })),
  clearPostFilters: () => set({ postFilters: { search: '' } }),
  setPostsLoading: (loading) => set({ postsLoading: loading }),
  setPostsTotalCount: (count) => set({ postsTotalCount: count }),

  // Calendar Actions
  setCalendarData: (data) => set({ calendarData: data }),
  setSelectedDate: (date) => set({ selectedDate: date }),
  setCalendarLoading: (loading) => set({ calendarLoading: loading }),

  // Repurposed Content Actions
  setRepurposedContent: (content) => set({ repurposedContent: content }),
  addRepurposedContent: (content) =>
    set((state) => ({ repurposedContent: [content, ...state.repurposedContent] })),
  updateRepurposedContent: (content) =>
    set((state) => ({
      repurposedContent: state.repurposedContent.map((c) => (c.id === content.id ? content : c)),
      selectedRepurposedContent:
        state.selectedRepurposedContent?.id === content.id ? content : state.selectedRepurposedContent,
    })),
  removeRepurposedContent: (contentId) =>
    set((state) => ({
      repurposedContent: state.repurposedContent.filter((c) => c.id !== contentId),
      selectedRepurposedContent:
        state.selectedRepurposedContent?.id === contentId ? null : state.selectedRepurposedContent,
    })),
  setSelectedRepurposedContent: (content) => set({ selectedRepurposedContent: content }),
  setRepurposingFilters: (filters) =>
    set((state) => ({ repurposingFilters: { ...state.repurposingFilters, ...filters } })),
  clearRepurposingFilters: () => set({ repurposingFilters: {} }),
  setRepurposingLoading: (loading) => set({ repurposingLoading: loading }),

  // Email Integration Actions
  setEmailIntegrations: (integrations) => set({ emailIntegrations: integrations }),
  addEmailIntegration: (integration) =>
    set((state) => ({ emailIntegrations: [...state.emailIntegrations, integration] })),
  updateEmailIntegration: (integration) =>
    set((state) => ({
      emailIntegrations: state.emailIntegrations.map((i) =>
        i.id === integration.id ? integration : i
      ),
      selectedIntegration:
        state.selectedIntegration?.id === integration.id ? integration : state.selectedIntegration,
    })),
  removeEmailIntegration: (integrationId) =>
    set((state) => ({
      emailIntegrations: state.emailIntegrations.filter((i) => i.id !== integrationId),
      selectedIntegration:
        state.selectedIntegration?.id === integrationId ? null : state.selectedIntegration,
    })),
  setSelectedIntegration: (integration) => set({ selectedIntegration: integration }),
  setIntegrationsLoading: (loading) => set({ integrationsLoading: loading }),

  // Newsletter Actions
  setNewsletters: (newsletters) => set({ newsletters }),
  addNewsletter: (newsletter) =>
    set((state) => ({ newsletters: [newsletter, ...state.newsletters] })),
  updateNewsletter: (newsletter) =>
    set((state) => ({
      newsletters: state.newsletters.map((n) => (n.id === newsletter.id ? newsletter : n)),
      selectedNewsletter:
        state.selectedNewsletter?.id === newsletter.id ? newsletter : state.selectedNewsletter,
    })),
  removeNewsletter: (newsletterId) =>
    set((state) => ({
      newsletters: state.newsletters.filter((n) => n.id !== newsletterId),
      selectedNewsletter:
        state.selectedNewsletter?.id === newsletterId ? null : state.selectedNewsletter,
    })),
  setSelectedNewsletter: (newsletter) => set({ selectedNewsletter: newsletter }),
  setNewsletterFilters: (filters) =>
    set((state) => ({ newsletterFilters: { ...state.newsletterFilters, ...filters } })),
  clearNewsletterFilters: () => set({ newsletterFilters: { search: '' } }),
  setNewslettersLoading: (loading) => set({ newslettersLoading: loading }),
  setNewslettersTotalCount: (count) => set({ newslettersTotalCount: count }),

  // Syndication Actions
  setSyndicationChannels: (channels) => set({ syndicationChannels: channels }),
  addSyndicationChannel: (channel) =>
    set((state) => ({ syndicationChannels: [...state.syndicationChannels, channel] })),
  updateSyndicationChannel: (channel) =>
    set((state) => ({
      syndicationChannels: state.syndicationChannels.map((c) =>
        c.id === channel.id ? channel : c
      ),
    })),
  removeSyndicationChannel: (channelId) =>
    set((state) => ({
      syndicationChannels: state.syndicationChannels.filter((c) => c.id !== channelId),
    })),
  setSyndicationSubmissions: (submissions) => set({ syndicationSubmissions: submissions }),
  addSyndicationSubmission: (submission) =>
    set((state) => ({ syndicationSubmissions: [submission, ...state.syndicationSubmissions] })),
  updateSyndicationSubmission: (submission) =>
    set((state) => ({
      syndicationSubmissions: state.syndicationSubmissions.map((s) =>
        s.id === submission.id ? submission : s
      ),
      selectedSubmission:
        state.selectedSubmission?.id === submission.id ? submission : state.selectedSubmission,
    })),
  removeSyndicationSubmission: (submissionId) =>
    set((state) => ({
      syndicationSubmissions: state.syndicationSubmissions.filter((s) => s.id !== submissionId),
      selectedSubmission:
        state.selectedSubmission?.id === submissionId ? null : state.selectedSubmission,
    })),
  setSelectedSubmission: (submission) => set({ selectedSubmission: submission }),
  setSyndicationFilters: (filters) =>
    set((state) => ({ syndicationFilters: { ...state.syndicationFilters, ...filters } })),
  clearSyndicationFilters: () => set({ syndicationFilters: {} }),
  setSyndicationLoading: (loading) => set({ syndicationLoading: loading }),

  // UI Actions
  setActiveTab: (tab) => set({ activeTab: tab }),
  openComposer: (mode, post) =>
    set({
      isComposerOpen: true,
      composerMode: mode,
      selectedPost: post || null,
    }),
  closeComposer: () =>
    set({
      isComposerOpen: false,
      composerMode: 'create',
      selectedPost: null,
      selectedPlatforms: [],
    }),
  setSelectedPlatforms: (platforms) => set({ selectedPlatforms: platforms }),
  togglePlatform: (platform) =>
    set((state) => ({
      selectedPlatforms: state.selectedPlatforms.includes(platform)
        ? state.selectedPlatforms.filter((p) => p !== platform)
        : [...state.selectedPlatforms, platform],
    })),

  // Reset
  reset: () => set(initialState),
}));

// ============================================
// Selectors
// ============================================

export const selectActiveAccounts = (state: DistributionState) =>
  state.socialAccounts.filter((a) => a.isActive);

export const selectAccountsByPlatform = (state: DistributionState, platform: SocialPlatform) =>
  state.socialAccounts.filter((a) => a.platform === platform);

export const selectScheduledPosts = (state: DistributionState) =>
  state.socialPosts.filter((p) => p.status === 'scheduled');

export const selectPublishedPosts = (state: DistributionState) =>
  state.socialPosts.filter((p) => p.status === 'published');

export const selectFailedPosts = (state: DistributionState) =>
  state.socialPosts.filter((p) => p.status === 'failed');

export const selectPendingSuggestions = (state: DistributionState) =>
  state.repurposedContent.filter((c) => c.status === 'suggested');

export const selectApprovedSuggestions = (state: DistributionState) =>
  state.repurposedContent.filter((c) => c.status === 'approved');

export const selectActiveEmailIntegrations = (state: DistributionState) =>
  state.emailIntegrations.filter((i) => i.isActive);

export const selectDraftNewsletters = (state: DistributionState) =>
  state.newsletters.filter((n) => n.status === 'draft');

export const selectScheduledNewsletters = (state: DistributionState) =>
  state.newsletters.filter((n) => n.status === 'scheduled');

export const selectSentNewsletters = (state: DistributionState) =>
  state.newsletters.filter((n) => n.status === 'sent');

export const selectActiveChannels = (state: DistributionState) =>
  state.syndicationChannels.filter((c) => c.isActive);

export const selectPendingSubmissions = (state: DistributionState) =>
  state.syndicationSubmissions.filter((s) => s.status === 'pending');

export const selectPublishedSubmissions = (state: DistributionState) =>
  state.syndicationSubmissions.filter((s) => s.status === 'published');
