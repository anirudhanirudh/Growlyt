/**
 * API endpoint constants for type-safe API calls
 */
export const ENDPOINTS = {
  // Auth
  AUTH: {
    LOGIN: '/auth/login',
    REGISTER: '/auth/register',
    LOGOUT: '/auth/logout',
    REFRESH: '/auth/refresh',
    FORGOT_PASSWORD: '/auth/forgot-password',
    RESET_PASSWORD: '/auth/reset-password',
    VERIFY_EMAIL: '/auth/verify-email',
    RESEND_VERIFICATION: '/auth/resend-verification',
    ME: '/auth/me',
  },

  // Users
  USERS: {
    BASE: '/users',
    BY_ID: (id: string) => `/users/${id}`,
    ME: '/users/me',
    PROFILE: '/users/me/profile',
    PASSWORD: '/users/me/password',
    AVATAR: '/users/me/avatar',
    PREFERENCES: '/users/me/preferences',
  },

  // Organizations
  ORGANIZATIONS: {
    BASE: '/organizations',
    BY_ID: (id: string) => `/organizations/${id}`,
    CURRENT: '/organizations/current',
    MEMBERS: (id: string) => `/organizations/${id}/members`,
    INVITE: (id: string) => `/organizations/${id}/invite`,
    SETTINGS: (id: string) => `/organizations/${id}/settings`,
  },

  // Sites
  SITES: {
    BASE: '/sites',
    BY_ID: (id: string) => `/sites/${id}`,
    BY_SLUG: (slug: string) => `/sites/slug/${slug}`,
    SETTINGS: (id: string) => `/sites/${id}/settings`,
    VERIFY: (id: string) => `/sites/${id}/verify`,
    ANALYTICS: (id: string) => `/sites/${id}/analytics`,
  },

  // Content
  CONTENT: {
    BASE: '/content',
    BY_ID: (id: string) => `/content/${id}`,
    BY_SITE: (siteId: string) => `/sites/${siteId}/content`,
    GENERATE: '/content/generate',
    PUBLISH: (id: string) => `/content/${id}/publish`,
    UNPUBLISH: (id: string) => `/content/${id}/unpublish`,
    SCHEDULE: (id: string) => `/content/${id}/schedule`,
    VERSIONS: (id: string) => `/content/${id}/versions`,
  },

  // SEO
  SEO: {
    AUDIT: (siteId: string) => `/sites/${siteId}/seo/audit`,
    KEYWORDS: (siteId: string) => `/sites/${siteId}/seo/keywords`,
    SUGGESTIONS: (siteId: string) => `/sites/${siteId}/seo/suggestions`,
    COMPETITORS: (siteId: string) => `/sites/${siteId}/seo/competitors`,
    RANK_TRACKING: (siteId: string) => `/sites/${siteId}/seo/rankings`,
  },

  // Leads
  LEADS: {
    BASE: '/leads',
    BY_ID: (id: string) => `/leads/${id}`,
    BY_SITE: (siteId: string) => `/sites/${siteId}/leads`,
    EXPORT: (siteId: string) => `/sites/${siteId}/leads/export`,
    FORMS: (siteId: string) => `/sites/${siteId}/forms`,
    FORM_BY_ID: (siteId: string, formId: string) => `/sites/${siteId}/forms/${formId}`,
  },

  // Analytics
  ANALYTICS: {
    OVERVIEW: (siteId: string) => `/sites/${siteId}/analytics/overview`,
    TRAFFIC: (siteId: string) => `/sites/${siteId}/analytics/traffic`,
    CONTENT: (siteId: string) => `/sites/${siteId}/analytics/content`,
    LEADS: (siteId: string) => `/sites/${siteId}/analytics/leads`,
    EXPORT: (siteId: string) => `/sites/${siteId}/analytics/export`,
  },

  // Integrations
  INTEGRATIONS: {
    BASE: '/integrations',
    BY_ID: (id: string) => `/integrations/${id}`,
    CONNECT: (provider: string) => `/integrations/${provider}/connect`,
    DISCONNECT: (provider: string) => `/integrations/${provider}/disconnect`,
    CALLBACK: (provider: string) => `/integrations/${provider}/callback`,
    STATUS: (provider: string) => `/integrations/${provider}/status`,
  },

  // System
  SYSTEM: {
    STATUS: '/system/status',
    VERSION: '/system/version',
    PING: '/system/ping',
    HEALTH: '/actuator/health',
    FEATURE_FLAGS: '/system/features',
  },

  // Notifications
  NOTIFICATIONS: {
    BASE: '/notifications',
    BY_ID: (id: string) => `/notifications/${id}`,
    UNREAD: '/notifications/unread',
    MARK_READ: (id: string) => `/notifications/${id}/read`,
    MARK_ALL_READ: '/notifications/read-all',
    PREFERENCES: '/notifications/preferences',
  },

  // Subscriptions
  SUBSCRIPTIONS: {
    CURRENT: '/subscriptions/current',
    PLANS: '/subscriptions/plans',
    UPGRADE: '/subscriptions/upgrade',
    DOWNGRADE: '/subscriptions/downgrade',
    CANCEL: '/subscriptions/cancel',
    INVOICES: '/subscriptions/invoices',
    PAYMENT_METHODS: '/subscriptions/payment-methods',
    PORTAL: '/subscriptions/portal',
  },

  // Onboarding
  ONBOARDING: {
    PROGRESS: '/onboarding/progress',
    STATUS: '/onboarding/status',
    COMPLETE: '/onboarding/complete',
    STEP_COMPLETE: (step: string) => `/onboarding/steps/${step}/complete`,
    STEP_SKIP: (step: string) => `/onboarding/steps/${step}/skip`,
    STEP_GOTO: (step: string) => `/onboarding/steps/${step}/goto`,
  },

  // Business Profiles
  BUSINESS_PROFILE: {
    BASE: '/business-profile',
    GENERATE: '/business-profile/generate',
    GENERATE_STATUS: (taskId: string) => `/business-profile/generate/${taskId}`,
  },

  // Target Personas
  PERSONAS: {
    BASE: '/personas',
    BY_ID: (id: string) => `/personas/${id}`,
    GENERATE: '/personas/generate',
  },

  // Marketing Audits
  AUDITS: {
    BASE: '/audits',
    BY_ID: (id: string) => `/audits/${id}`,
    RECOMMENDATIONS: (id: string) => `/audits/${id}/recommendations`,
  },

  // ROI Calculator
  ROI: {
    CALCULATE: '/roi/calculate',
    LATEST: '/roi/latest',
    BENCHMARKS: (industryId: string) => `/roi/benchmarks/${industryId}`,
  },

  // Industries
  INDUSTRIES: {
    BASE: '/industries',
    BY_ID: (id: string) => `/industries/${id}`,
  },

  // Websites
  WEBSITES: {
    BASE: '/websites',
    BY_ID: (id: string) => `/websites/${id}`,
    ALL: '/websites/all',
    CHECK_SUBDOMAIN: '/websites/check-subdomain',
    COUNT: '/websites/count',
    // Pages
    PAGES: (websiteId: string) => `/websites/${websiteId}/pages`,
    PAGE: (websiteId: string, pageId: string) => `/websites/${websiteId}/pages/${pageId}`,
    PAGES_REORDER: (websiteId: string) => `/websites/${websiteId}/pages/reorder`,
    PAGE_DUPLICATE: (websiteId: string, pageId: string) => `/websites/${websiteId}/pages/${pageId}/duplicate`,
    PAGE_PUBLISH: (websiteId: string, pageId: string) => `/websites/${websiteId}/pages/${pageId}/publish`,
    PAGE_UNPUBLISH: (websiteId: string, pageId: string) => `/websites/${websiteId}/pages/${pageId}/unpublish`,
    PAGES_NAVIGATION: (websiteId: string) => `/websites/${websiteId}/pages/navigation`,
    PAGES_UNPUBLISHED: (websiteId: string) => `/websites/${websiteId}/pages/unpublished`,
    // Sections
    SECTIONS: (websiteId: string, pageId: string) => `/websites/${websiteId}/pages/${pageId}/sections`,
    SECTION: (websiteId: string, pageId: string, sectionId: string) => `/websites/${websiteId}/pages/${pageId}/sections/${sectionId}`,
    SECTIONS_REORDER: (websiteId: string, pageId: string) => `/websites/${websiteId}/pages/${pageId}/sections/reorder`,
    // Publishing
    PUBLISH: (websiteId: string) => `/websites/${websiteId}/publish`,
    PUBLISH_STATUS: (websiteId: string, publishId: string) => `/websites/${websiteId}/publish/${publishId}`,
    UNPUBLISH: (websiteId: string) => `/websites/${websiteId}/unpublish`,
    PREVIEW: (websiteId: string) => `/websites/${websiteId}/preview`,
    PUBLISH_HISTORY: (websiteId: string) => `/websites/${websiteId}/publish-history`,
    PUBLISH_HISTORY_RECENT: (websiteId: string) => `/websites/${websiteId}/publish-history/recent`,
    ROLLBACK: (websiteId: string, version: number) => `/websites/${websiteId}/rollback/${version}`,
    // Domains
    DOMAINS: (websiteId: string) => `/websites/${websiteId}/domains`,
    DOMAIN: (websiteId: string, domainId: string) => `/websites/${websiteId}/domains/${domainId}`,
    DOMAIN_VERIFY_DNS: (websiteId: string, domainId: string) => `/websites/${websiteId}/domains/${domainId}/verify-dns`,
    DOMAIN_SET_PRIMARY: (websiteId: string, domainId: string) => `/websites/${websiteId}/domains/${domainId}/set-primary`,
    DOMAINS_CHECK_AVAILABILITY: (websiteId: string) => `/websites/${websiteId}/domains/check-availability`,
    // Theme
    THEME: (websiteId: string) => `/websites/${websiteId}/theme`,
    THEME_SETTINGS: (websiteId: string) => `/websites/${websiteId}/theme/settings`,
    THEME_RESET: (websiteId: string) => `/websites/${websiteId}/theme/reset`,
  },

  // Website Generation
  GENERATION: {
    START: '/websites/generate',
    STATUS: (taskId: string) => `/websites/generate/${taskId}`,
    CANCEL: (taskId: string) => `/websites/generate/${taskId}/cancel`,
  },

  // Themes
  THEMES: {
    BASE: '/themes',
    BY_ID: (id: string) => `/themes/${id}`,
    BY_SLUG: (slug: string) => `/themes/slug/${slug}`,
  },

  // Section Types
  SECTION_TYPES: {
    BASE: '/section-types',
    BY_KEY: (typeKey: string) => `/section-types/${typeKey}`,
    GROUPED: '/section-types/grouped',
    BY_CATEGORY: (category: string) => `/section-types/category/${category}`,
    BY_PAGE_TYPE: (pageType: string) => `/section-types/page-type/${pageType}`,
    CATEGORIES: '/section-types/categories',
  },

  // Media Assets
  MEDIA: {
    BASE: '/media',
    BY_ID: (id: string) => `/media/${id}`,
    BY_WEBSITE: (websiteId: string) => `/media/website/${websiteId}`,
    STATS: '/media/stats',
    FOLDERS: '/media/folders',
    TAGS: '/media/tags',
  },
} as const;

export default ENDPOINTS;
