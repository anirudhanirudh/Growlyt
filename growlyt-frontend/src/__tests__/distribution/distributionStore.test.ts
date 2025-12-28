/**
 * Distribution Store Tests
 */
import { describe, it, expect, beforeEach } from 'vitest';
import { useDistributionStore } from '@/stores/distributionStore';
import type { SocialAccount, SocialPost, RepurposedContent, Newsletter, SyndicationChannel } from '@/types/distribution';

// Reset store before each test
const resetStore = () => {
  const store = useDistributionStore.getState();
  store.reset();
};

describe('distributionStore', () => {
  beforeEach(() => {
    resetStore();
  });

  describe('Social Accounts', () => {
    const mockAccount: SocialAccount = {
      id: 'account-1',
      platform: 'linkedin',
      accountType: 'personal',
      accountId: 'linkedin_123',
      accountName: 'Test Account',
      accountHandle: '@testaccount',
      profileImageUrl: 'https://example.com/avatar.jpg',
      isActive: true,
      tokenExpiresAt: new Date(Date.now() + 30 * 24 * 60 * 60 * 1000).toISOString(),
      followerCount: 5000,
      scopes: ['read', 'write'],
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
    };

    it('should set social accounts', () => {
      const store = useDistributionStore.getState();
      store.setSocialAccounts([mockAccount]);

      expect(store.socialAccounts).toHaveLength(1);
      expect(store.socialAccounts[0].id).toBe('account-1');
    });

    it('should add social account', () => {
      const store = useDistributionStore.getState();
      store.addSocialAccount(mockAccount);

      expect(store.socialAccounts).toHaveLength(1);
    });

    it('should update social account', () => {
      const store = useDistributionStore.getState();
      store.setSocialAccounts([mockAccount]);
      store.updateSocialAccount('account-1', { accountName: 'Updated Account' });

      expect(store.socialAccounts[0].accountName).toBe('Updated Account');
    });

    it('should remove social account', () => {
      const store = useDistributionStore.getState();
      store.setSocialAccounts([mockAccount]);
      store.removeSocialAccount('account-1');

      expect(store.socialAccounts).toHaveLength(0);
    });

    it('should set selected account', () => {
      const store = useDistributionStore.getState();
      store.setSelectedAccount(mockAccount);

      expect(store.selectedAccount).toEqual(mockAccount);
    });
  });

  describe('Social Posts', () => {
    const mockPost: SocialPost = {
      id: 'post-1',
      socialAccountId: 'account-1',
      platform: 'linkedin',
      platformIcon: 'linkedin',
      postType: 'text',
      content: 'Test post content',
      contentLength: 18,
      characterLimit: 3000,
      mediaUrls: [],
      hashtags: ['#test'],
      mentions: [],
      status: 'draft',
      isAiGenerated: false,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
    };

    it('should set social posts', () => {
      const store = useDistributionStore.getState();
      store.setSocialPosts([mockPost]);

      expect(store.socialPosts).toHaveLength(1);
      expect(store.socialPosts[0].id).toBe('post-1');
    });

    it('should add social post', () => {
      const store = useDistributionStore.getState();
      store.addSocialPost(mockPost);

      expect(store.socialPosts).toHaveLength(1);
    });

    it('should update social post', () => {
      const store = useDistributionStore.getState();
      store.setSocialPosts([mockPost]);
      store.updateSocialPost('post-1', { content: 'Updated content' });

      expect(store.socialPosts[0].content).toBe('Updated content');
    });

    it('should remove social post', () => {
      const store = useDistributionStore.getState();
      store.setSocialPosts([mockPost]);
      store.removeSocialPost('post-1');

      expect(store.socialPosts).toHaveLength(0);
    });

    it('should set selected post', () => {
      const store = useDistributionStore.getState();
      store.setSelectedPost(mockPost);

      expect(store.selectedPost).toEqual(mockPost);
    });
  });

  describe('Repurposed Content', () => {
    const mockSuggestion: RepurposedContent = {
      id: 'suggestion-1',
      sourceArticleId: 'article-1',
      articleTitle: 'Test Article',
      contentType: 'linkedin_post',
      contentTypeLabel: 'LinkedIn Post',
      platform: 'linkedin',
      platformIcon: 'linkedin',
      title: 'Generated LinkedIn Post',
      content: 'Professional content for LinkedIn',
      hashtagSuggestions: ['#ContentMarketing'],
      status: 'suggested',
      generatedAt: new Date().toISOString(),
    };

    it('should set repurposed suggestions', () => {
      const store = useDistributionStore.getState();
      store.setRepurposedSuggestions([mockSuggestion]);

      expect(store.repurposedSuggestions).toHaveLength(1);
    });

    it('should add repurposed suggestion', () => {
      const store = useDistributionStore.getState();
      store.addRepurposedSuggestion(mockSuggestion);

      expect(store.repurposedSuggestions).toHaveLength(1);
    });

    it('should update repurposed suggestion', () => {
      const store = useDistributionStore.getState();
      store.setRepurposedSuggestions([mockSuggestion]);
      store.updateRepurposedSuggestion('suggestion-1', { status: 'approved' });

      expect(store.repurposedSuggestions[0].status).toBe('approved');
    });

    it('should remove repurposed suggestion', () => {
      const store = useDistributionStore.getState();
      store.setRepurposedSuggestions([mockSuggestion]);
      store.removeRepurposedSuggestion('suggestion-1');

      expect(store.repurposedSuggestions).toHaveLength(0);
    });
  });

  describe('Newsletters', () => {
    const mockNewsletter: Newsletter = {
      id: 'newsletter-1',
      emailIntegrationId: 'integration-1',
      platformName: 'Mailchimp',
      name: 'Weekly Newsletter',
      subject: 'Your Weekly Update',
      status: 'draft',
      contentBlocks: [],
      includedArticles: [],
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
    };

    it('should set newsletters', () => {
      const store = useDistributionStore.getState();
      store.setNewsletters([mockNewsletter]);

      expect(store.newsletters).toHaveLength(1);
    });

    it('should add newsletter', () => {
      const store = useDistributionStore.getState();
      store.addNewsletter(mockNewsletter);

      expect(store.newsletters).toHaveLength(1);
    });

    it('should update newsletter', () => {
      const store = useDistributionStore.getState();
      store.setNewsletters([mockNewsletter]);
      store.updateNewsletter('newsletter-1', { name: 'Updated Newsletter' });

      expect(store.newsletters[0].name).toBe('Updated Newsletter');
    });

    it('should remove newsletter', () => {
      const store = useDistributionStore.getState();
      store.setNewsletters([mockNewsletter]);
      store.removeNewsletter('newsletter-1');

      expect(store.newsletters).toHaveLength(0);
    });

    it('should set selected newsletter', () => {
      const store = useDistributionStore.getState();
      store.setSelectedNewsletter(mockNewsletter);

      expect(store.selectedNewsletter).toEqual(mockNewsletter);
    });
  });

  describe('Syndication Channels', () => {
    const mockChannel: SyndicationChannel = {
      id: 'channel-1',
      platform: 'medium',
      channelName: 'Test Publication',
      channelType: 'publication',
      isActive: true,
      submissionsCount: 5,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
    };

    it('should set syndication channels', () => {
      const store = useDistributionStore.getState();
      store.setSyndicationChannels([mockChannel]);

      expect(store.syndicationChannels).toHaveLength(1);
    });

    it('should add syndication channel', () => {
      const store = useDistributionStore.getState();
      store.addSyndicationChannel(mockChannel);

      expect(store.syndicationChannels).toHaveLength(1);
    });

    it('should update syndication channel', () => {
      const store = useDistributionStore.getState();
      store.setSyndicationChannels([mockChannel]);
      store.updateSyndicationChannel('channel-1', { channelName: 'Updated Channel' });

      expect(store.syndicationChannels[0].channelName).toBe('Updated Channel');
    });

    it('should remove syndication channel', () => {
      const store = useDistributionStore.getState();
      store.setSyndicationChannels([mockChannel]);
      store.removeSyndicationChannel('channel-1');

      expect(store.syndicationChannels).toHaveLength(0);
    });
  });

  describe('UI State', () => {
    it('should toggle compose modal', () => {
      const store = useDistributionStore.getState();

      expect(store.isComposeModalOpen).toBe(false);

      store.toggleComposeModal();
      expect(store.isComposeModalOpen).toBe(true);

      store.toggleComposeModal();
      expect(store.isComposeModalOpen).toBe(false);
    });

    it('should set active tab', () => {
      const store = useDistributionStore.getState();
      store.setActiveTab('newsletters');

      expect(store.activeTab).toBe('newsletters');
    });

    it('should set calendar view', () => {
      const store = useDistributionStore.getState();
      store.setCalendarView('month');

      expect(store.calendarView).toBe('month');
    });

    it('should set date range', () => {
      const store = useDistributionStore.getState();
      const startDate = '2024-01-01';
      const endDate = '2024-01-31';

      store.setDateRange(startDate, endDate);

      expect(store.dateRange.startDate).toBe(startDate);
      expect(store.dateRange.endDate).toBe(endDate);
    });
  });

  describe('Loading and Error States', () => {
    it('should set loading state', () => {
      const store = useDistributionStore.getState();
      store.setLoading('accounts', true);

      expect(store.loading.accounts).toBe(true);
    });

    it('should set error state', () => {
      const store = useDistributionStore.getState();
      store.setError('posts', 'Failed to load posts');

      expect(store.errors.posts).toBe('Failed to load posts');
    });

    it('should clear error state', () => {
      const store = useDistributionStore.getState();
      store.setError('posts', 'Failed to load posts');
      store.clearError('posts');

      expect(store.errors.posts).toBeNull();
    });

    it('should clear all errors', () => {
      const store = useDistributionStore.getState();
      store.setError('posts', 'Error 1');
      store.setError('accounts', 'Error 2');
      store.clearAllErrors();

      expect(store.errors.posts).toBeNull();
      expect(store.errors.accounts).toBeNull();
    });
  });

  describe('Reset', () => {
    it('should reset store to initial state', () => {
      const store = useDistributionStore.getState();

      // Add some data
      store.setSocialAccounts([{ id: 'account-1' } as SocialAccount]);
      store.setSocialPosts([{ id: 'post-1' } as SocialPost]);
      store.setActiveTab('newsletters');

      // Reset
      store.reset();

      expect(store.socialAccounts).toHaveLength(0);
      expect(store.socialPosts).toHaveLength(0);
      expect(store.activeTab).toBe('overview');
    });
  });
});
