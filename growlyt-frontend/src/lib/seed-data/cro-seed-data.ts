/**
 * CRO Engine Seed Data - MOD-08
 *
 * SAMPLE DATA FOR VISUALIZATION PURPOSES
 * This data is for UI testing and demonstration only.
 * Will be removed once backend integration is complete.
 *
 * All data marked with [SAMPLE] indicator in UI
 */

import type {
  Experiment,
  ExperimentVariant,
  ExperimentResult,
  ExperimentStatus,
  ExperimentType,
  HeatmapData,
  HeatmapPoint,
  HeatmapType,
  DeviceType,
  SessionRecording,
  SessionRecordingResponse,
  SessionEvent,
  SessionEventType,
  PersonalizationRule,
  PersonalizationSegment,
  SegmentType,
  FormAnalytics,
  FormAnalyticsResponse,
  FieldAnalytics,
  CroRecommendation,
  CroRecommendationResponse,
  CroRecommendationType,
  RecommendationStatus,
  ImpactLevel,
  CroDashboard,
  CroSummaryMetrics,
  ExperimentStats,
  RecommendationStats,
} from '@/types/cro';

// ============================================
// Helper to generate dates
// ============================================

const now = new Date();
const daysAgo = (days: number) => new Date(now.getTime() - days * 24 * 60 * 60 * 1000).toISOString();
const hoursAgo = (hours: number) => new Date(now.getTime() - hours * 60 * 60 * 1000).toISOString();
const minutesAgo = (minutes: number) => new Date(now.getTime() - minutes * 60 * 1000).toISOString();
const daysFromNow = (days: number) => new Date(now.getTime() + days * 24 * 60 * 60 * 1000).toISOString();

// ============================================
// Experiment Seed Data
// ============================================

const experimentTemplates = [
  {
    name: 'Homepage Hero CTA Test',
    description: 'Testing different call-to-action buttons on the homepage hero section',
    hypothesis: 'A more action-oriented CTA will increase sign-up conversions',
    type: 'AB_TEST' as ExperimentType,
    targetUrls: ['https://example.com/', 'https://example.com/home'],
    primaryGoal: 'sign_up_click',
    status: 'RUNNING' as ExperimentStatus,
  },
  {
    name: 'Pricing Page Layout Test',
    description: 'Testing horizontal vs vertical pricing layout',
    hypothesis: 'Horizontal layout will improve plan comparison and conversions',
    type: 'AB_TEST' as ExperimentType,
    targetUrls: ['https://example.com/pricing'],
    primaryGoal: 'checkout_start',
    status: 'RUNNING' as ExperimentStatus,
  },
  {
    name: 'Checkout Flow Multi-Step Test',
    description: 'Testing single page vs multi-step checkout',
    hypothesis: 'Multi-step checkout with progress indicator will reduce abandonment',
    type: 'SPLIT_URL' as ExperimentType,
    targetUrls: ['https://example.com/checkout'],
    primaryGoal: 'purchase_complete',
    status: 'COMPLETED' as ExperimentStatus,
  },
  {
    name: 'Product Page Image Gallery',
    description: 'Testing different image gallery layouts',
    hypothesis: 'Larger images with zoom will increase add-to-cart rate',
    type: 'AB_TEST' as ExperimentType,
    targetUrls: ['https://example.com/products/*'],
    primaryGoal: 'add_to_cart',
    status: 'DRAFT' as ExperimentStatus,
  },
  {
    name: 'Navigation Menu Structure',
    description: 'Testing mega menu vs dropdown navigation',
    hypothesis: 'Mega menu will improve navigation efficiency and reduce bounce rate',
    type: 'MULTIVARIATE' as ExperimentType,
    targetUrls: ['https://example.com/*'],
    primaryGoal: 'page_depth',
    status: 'PAUSED' as ExperimentStatus,
  },
];

function createVariants(experimentId: string, isControl: boolean, index: number): ExperimentVariant {
  const variantNames = isControl
    ? 'Control'
    : ['Variant A', 'Variant B', 'Variant C'][index % 3];

  const baseVisitors = isControl ? 1500 : 1200 + Math.floor(Math.random() * 600);
  const baseConversions = Math.floor(baseVisitors * (0.03 + Math.random() * 0.04));

  return {
    id: `variant-${experimentId}-${index}`,
    experimentId,
    name: variantNames,
    isControl,
    trafficWeight: isControl ? 50 : 50,
    changes: isControl ? [] : [
      {
        selector: '.cta-button',
        changeType: 'text',
        value: index % 2 === 0 ? 'Get Started Free' : 'Start Your Trial',
      },
      {
        selector: '.cta-button',
        changeType: 'style',
        value: 'background-color: #10b981;',
      },
    ],
    visitors: baseVisitors,
    conversions: baseConversions,
    conversionRate: (baseConversions / baseVisitors) * 100,
    revenue: baseConversions * (49 + Math.random() * 100),
    createdAt: daysAgo(30),
    updatedAt: hoursAgo(2),
  };
}

export function createSeedExperiment(index: number): Experiment {
  const template = experimentTemplates[index % experimentTemplates.length];
  const experimentId = `exp-${index + 1}`;

  return {
    id: experimentId,
    organizationId: 'org-1',
    websiteId: 'website-1',
    name: template.name,
    description: template.description,
    hypothesis: template.hypothesis,
    experimentType: template.type,
    targetUrls: template.targetUrls,
    trafficPercentage: 100,
    status: template.status,
    primaryGoal: template.primaryGoal,
    secondaryGoals: ['engagement', 'scroll_depth'],
    variants: [
      createVariants(experimentId, true, 0),
      createVariants(experimentId, false, 1),
    ],
    startedAt: template.status !== 'DRAFT' ? daysAgo(14) : undefined,
    endedAt: template.status === 'COMPLETED' ? daysAgo(2) : undefined,
    createdAt: daysAgo(30),
    updatedAt: hoursAgo(1),
    createdBy: 'user-1',
    winningVariantId: template.status === 'COMPLETED' ? `variant-${experimentId}-1` : undefined,
  };
}

export function createSeedExperiments(count: number = 5): Experiment[] {
  return Array.from({ length: Math.min(count, experimentTemplates.length) }, (_, i) => createSeedExperiment(i));
}

export function createSeedExperimentResults(experimentId: string): ExperimentResult[] {
  return [0, 1].map((i) => {
    const isControl = i === 0;
    const visitors = isControl ? 1500 : 1450;
    const conversions = isControl ? 52 : 73;
    const conversionRate = (conversions / visitors) * 100;

    return {
      id: `result-${experimentId}-${i}`,
      experimentId,
      variantId: `variant-${experimentId}-${i}`,
      variantName: isControl ? 'Control' : 'Variant A',
      isControl,
      visitors,
      conversions,
      conversionRate,
      revenue: conversions * 79,
      avgRevenuePerVisitor: (conversions * 79) / visitors,
      uplift: isControl ? 0 : 40.5,
      confidence: isControl ? undefined : 97.2,
      isSignificant: !isControl && i === 1,
      isWinner: !isControl && i === 1,
      chiSquared: 5.42,
      pValue: 0.02,
      createdAt: hoursAgo(1),
    };
  });
}

export function createSeedExperimentStats(experimentId: string): ExperimentStats {
  return {
    experimentId,
    totalVisitors: 2950,
    totalConversions: 125,
    overallConversionRate: 4.24,
    isSignificant: true,
    confidence: 97.2,
    runtime: 14,
    estimatedDaysToSignificance: 0,
    variantStats: [
      {
        variantId: `variant-${experimentId}-0`,
        variantName: 'Control',
        isControl: true,
        visitors: 1500,
        conversions: 52,
        conversionRate: 3.47,
        uplift: 0,
        confidence: undefined,
        isSignificant: false,
        isWinner: false,
      },
      {
        variantId: `variant-${experimentId}-1`,
        variantName: 'Variant A',
        isControl: false,
        visitors: 1450,
        conversions: 73,
        conversionRate: 5.03,
        uplift: 45.1,
        confidence: 97.2,
        isSignificant: true,
        isWinner: true,
      },
    ],
  };
}

// ============================================
// Heatmap Seed Data
// ============================================

function generateHeatmapPoints(count: number, heatmapType: HeatmapType): HeatmapPoint[] {
  const points: HeatmapPoint[] = [];

  for (let i = 0; i < count; i++) {
    const x = Math.floor(Math.random() * 1200);
    const y = heatmapType === 'SCROLL'
      ? Math.floor(Math.random() * 3000)
      : Math.floor(Math.random() * 800);

    points.push({
      x,
      y,
      value: Math.floor(Math.random() * 100) + 1,
      element: i % 5 === 0 ? '.cta-button' : undefined,
    });
  }

  return points;
}

export function createSeedHeatmapData(pageUrl: string, type: HeatmapType, device: DeviceType): HeatmapData {
  return {
    id: `heatmap-${type}-${device}`,
    websiteId: 'website-1',
    pageUrl,
    pageUrlHash: btoa(pageUrl).slice(0, 10),
    heatmapType: type,
    deviceType: device,
    viewportWidth: device === 'DESKTOP' ? 1440 : device === 'TABLET' ? 768 : 375,
    dateBucket: daysAgo(0).split('T')[0],
    dataPoints: generateHeatmapPoints(type === 'CLICK' ? 200 : 150, type),
    scrollDepthData: type === 'SCROLL' ? {
      depths: [25, 50, 75, 100],
      percentages: [95, 72, 48, 23],
      avgScrollDepth: 62,
      foldLocation: 800,
    } : undefined,
    attentionData: type === 'ATTENTION' ? {
      sections: [
        { yStart: 0, yEnd: 400, avgTime: 12.5, viewPercentage: 98 },
        { yStart: 400, yEnd: 800, avgTime: 8.2, viewPercentage: 85 },
        { yStart: 800, yEnd: 1200, avgTime: 5.1, viewPercentage: 62 },
        { yStart: 1200, yEnd: 1600, avgTime: 3.8, viewPercentage: 45 },
      ],
      avgTimeOnPage: 45.2,
    } : undefined,
    totalSessions: 1250,
    createdAt: daysAgo(7),
    updatedAt: hoursAgo(4),
  };
}

export function createSeedHeatmaps(pageUrl: string): HeatmapData[] {
  const types: HeatmapType[] = ['CLICK', 'SCROLL', 'MOVE', 'ATTENTION'];
  const devices: DeviceType[] = ['DESKTOP', 'TABLET', 'MOBILE'];

  const heatmaps: HeatmapData[] = [];
  types.forEach(type => {
    devices.forEach(device => {
      heatmaps.push(createSeedHeatmapData(pageUrl, type, device));
    });
  });

  return heatmaps;
}

// ============================================
// Session Recording Seed Data
// ============================================

const sessionPages = [
  '/home',
  '/pricing',
  '/features',
  '/checkout',
  '/product/laptop-pro',
  '/blog/getting-started',
];

const browsers = ['Chrome', 'Firefox', 'Safari', 'Edge'];
const oses = ['Windows 10', 'macOS Sonoma', 'iOS 17', 'Android 14'];
const countries = ['United States', 'United Kingdom', 'Germany', 'Canada', 'Australia'];
const cities = ['New York', 'London', 'Berlin', 'Toronto', 'Sydney'];

export function createSeedSessionRecording(index: number): SessionRecording {
  const duration = Math.floor(Math.random() * 300) + 30;
  const frustrationScore = Math.floor(Math.random() * 100);
  const converted = Math.random() > 0.7;
  const deviceTypes: DeviceType[] = ['DESKTOP', 'TABLET', 'MOBILE'];

  return {
    id: `session-${index + 1}`,
    websiteId: 'website-1',
    visitorId: `visitor-${1000 + index}`,
    sessionId: `sess-${Date.now()}-${index}`,
    startedAt: hoursAgo(index * 2),
    endedAt: hoursAgo(index * 2 - 0.5),
    durationSeconds: duration,
    pageCount: Math.floor(Math.random() * 8) + 1,
    entryPage: sessionPages[Math.floor(Math.random() * sessionPages.length)],
    exitPage: sessionPages[Math.floor(Math.random() * sessionPages.length)],
    deviceType: deviceTypes[Math.floor(Math.random() * deviceTypes.length)],
    browser: browsers[Math.floor(Math.random() * browsers.length)],
    os: oses[Math.floor(Math.random() * oses.length)],
    country: countries[Math.floor(Math.random() * countries.length)],
    city: cities[Math.floor(Math.random() * cities.length)],
    converted,
    conversionValue: converted ? Math.floor(Math.random() * 200) + 50 : undefined,
    frustrationScore,
    isStarred: Math.random() > 0.85,
    tags: frustrationScore > 70 ? ['rage-click', 'needs-review'] : [],
    metadata: {},
    eventCount: Math.floor(duration / 2),
  };
}

export function createSeedSessionRecordings(count: number = 20): SessionRecording[] {
  return Array.from({ length: count }, (_, i) => createSeedSessionRecording(i));
}

export function createSeedSessionEvents(recordingId: string): SessionEvent[] {
  const eventTypes: SessionEventType[] = ['CLICK', 'SCROLL', 'MOUSE_MOVE', 'KEY_PRESS', 'NAVIGATION'];
  const events: SessionEvent[] = [];

  for (let i = 0; i < 50; i++) {
    const eventType = eventTypes[Math.floor(Math.random() * eventTypes.length)];

    events.push({
      id: `event-${recordingId}-${i}`,
      recordingId,
      timestamp: minutesAgo(50 - i),
      eventType,
      pageUrl: sessionPages[Math.floor(i / 10) % sessionPages.length],
      x: eventType !== 'SCROLL' ? Math.floor(Math.random() * 1200) : undefined,
      y: eventType !== 'SCROLL' ? Math.floor(Math.random() * 800) : undefined,
      scrollTop: eventType === 'SCROLL' ? Math.floor(Math.random() * 2000) : undefined,
      viewportWidth: 1440,
      viewportHeight: 900,
      targetElement: eventType === 'CLICK' ? '.btn-primary' : undefined,
      targetText: eventType === 'CLICK' ? 'Sign Up' : undefined,
    });
  }

  return events;
}

export function createSeedSessionRecordingResponse(index: number): SessionRecordingResponse {
  const recording = createSeedSessionRecording(index);
  return {
    ...recording,
    events: createSeedSessionEvents(recording.id),
  };
}

// ============================================
// Personalization Seed Data
// ============================================

const personalizationTemplates = [
  {
    name: 'Returning Visitor Welcome',
    description: 'Show personalized welcome message to returning visitors',
    targetPages: ['/', '/home'],
  },
  {
    name: 'Mobile User Experience',
    description: 'Optimize CTA placement for mobile users',
    targetPages: ['/*'],
  },
  {
    name: 'Enterprise Pricing Highlight',
    description: 'Highlight enterprise plan for visitors from large companies',
    targetPages: ['/pricing'],
  },
  {
    name: 'Blog Reader Upsell',
    description: 'Show newsletter signup to engaged blog readers',
    targetPages: ['/blog/*'],
  },
];

export function createSeedPersonalizationRule(index: number): PersonalizationRule {
  const template = personalizationTemplates[index % personalizationTemplates.length];
  const impressions = Math.floor(Math.random() * 5000) + 1000;
  const conversions = Math.floor(impressions * (0.02 + Math.random() * 0.05));

  return {
    id: `rule-${index + 1}`,
    organizationId: 'org-1',
    websiteId: 'website-1',
    name: template.name,
    description: template.description,
    isEnabled: index < 2,
    priority: index + 1,
    conditions: [
      {
        type: index % 2 === 0 ? 'visitor_type' : 'device_type',
        operator: 'equals',
        value: index % 2 === 0 ? 'returning' : 'mobile',
      },
    ],
    targetPages: template.targetPages,
    changes: [
      {
        changeType: 'text',
        selector: '.hero-heading',
        value: 'Welcome Back!',
      },
    ],
    startDate: daysAgo(30),
    endDate: daysFromNow(60),
    impressions,
    conversions,
    conversionRate: (conversions / impressions) * 100,
    createdAt: daysAgo(45),
    updatedAt: daysAgo(5),
    createdBy: 'user-1',
  };
}

export function createSeedPersonalizationRules(count: number = 4): PersonalizationRule[] {
  return Array.from({ length: Math.min(count, personalizationTemplates.length) }, (_, i) =>
    createSeedPersonalizationRule(i)
  );
}

export function createSeedPersonalizationSegment(index: number): PersonalizationSegment {
  const segmentTypes: SegmentType[] = ['BEHAVIOR', 'DEMOGRAPHIC', 'TECHNOGRAPHIC', 'SOURCE'];
  const segmentNames = [
    'High-Value Prospects',
    'Mobile Power Users',
    'Enterprise Visitors',
    'Organic Traffic',
    'Engaged Readers',
  ];

  return {
    id: `segment-${index + 1}`,
    organizationId: 'org-1',
    name: segmentNames[index % segmentNames.length],
    description: `Auto-generated segment for ${segmentNames[index % segmentNames.length].toLowerCase()}`,
    segmentType: segmentTypes[index % segmentTypes.length],
    conditions: [
      {
        type: 'page_views',
        operator: 'greater_than',
        value: 5,
      },
    ],
    estimatedSize: Math.floor(Math.random() * 5000) + 500,
    createdAt: daysAgo(60),
    updatedAt: daysAgo(10),
  };
}

export function createSeedPersonalizationSegments(count: number = 5): PersonalizationSegment[] {
  return Array.from({ length: count }, (_, i) => createSeedPersonalizationSegment(i));
}

// ============================================
// Form Analytics Seed Data
// ============================================

const formTemplates = [
  { formId: 'signup-form', pageUrl: '/signup' },
  { formId: 'contact-form', pageUrl: '/contact' },
  { formId: 'checkout-form', pageUrl: '/checkout' },
  { formId: 'newsletter-form', pageUrl: '/blog' },
  { formId: 'demo-request-form', pageUrl: '/demo' },
];

const formFields: FieldAnalytics[] = [
  { name: 'email', type: 'email', interactionRate: 98, errorRate: 5.2, avgTime: 4.5 },
  { name: 'password', type: 'password', interactionRate: 95, errorRate: 12.8, avgTime: 6.2 },
  { name: 'name', type: 'text', interactionRate: 97, errorRate: 2.1, avgTime: 3.8 },
  { name: 'company', type: 'text', interactionRate: 88, errorRate: 1.5, avgTime: 4.2 },
  { name: 'phone', type: 'tel', interactionRate: 72, errorRate: 8.5, avgTime: 5.1 },
];

export function createSeedFormAnalytics(index: number): FormAnalytics {
  const template = formTemplates[index % formTemplates.length];
  const totalViews = Math.floor(Math.random() * 5000) + 1000;
  const totalStarts = Math.floor(totalViews * 0.65);
  const totalSubmissions = Math.floor(totalStarts * 0.45);
  const totalAbandons = totalStarts - totalSubmissions;

  return {
    id: `form-analytics-${index + 1}`,
    websiteId: 'website-1',
    formId: template.formId,
    pageUrl: template.pageUrl,
    startDate: daysAgo(30),
    endDate: daysAgo(0),
    totalViews,
    totalStarts,
    totalSubmissions,
    totalAbandons,
    startRate: (totalStarts / totalViews) * 100,
    conversionRate: (totalSubmissions / totalViews) * 100,
    abandonmentRate: (totalAbandons / totalStarts) * 100,
    avgTimeToComplete: Math.floor(Math.random() * 60) + 30,
    fieldAnalytics: formFields.slice(0, Math.floor(Math.random() * 3) + 3),
    dropOffPoints: [
      { afterField: 'email', count: Math.floor(totalAbandons * 0.3), percentage: 30 },
      { afterField: 'password', count: Math.floor(totalAbandons * 0.45), percentage: 45 },
      { afterField: 'phone', count: Math.floor(totalAbandons * 0.25), percentage: 25 },
    ],
  };
}

export function createSeedFormAnalyticsResponse(index: number): FormAnalyticsResponse {
  const analytics = createSeedFormAnalytics(index);
  return { ...analytics };
}

export function createSeedFormAnalyticsList(count: number = 5): FormAnalytics[] {
  return Array.from({ length: Math.min(count, formTemplates.length) }, (_, i) =>
    createSeedFormAnalytics(i)
  );
}

// ============================================
// CRO Recommendations Seed Data
// ============================================

const recommendationTemplates = [
  {
    type: 'CTA' as CroRecommendationType,
    title: 'Increase CTA Button Size',
    description: 'The primary CTA button is 20% smaller than industry best practices. Larger buttons typically increase click-through rates.',
    evidence: 'Heatmap analysis shows low engagement in CTA area',
    expectedImpact: 'HIGH' as ImpactLevel,
    effortLevel: 'LOW' as ImpactLevel,
  },
  {
    type: 'FORM' as CroRecommendationType,
    title: 'Reduce Form Fields',
    description: 'The signup form has 7 fields. Reducing to 4 essential fields could improve completion rate by 30%.',
    evidence: 'Form analytics show 45% drop-off at phone field',
    expectedImpact: 'HIGH' as ImpactLevel,
    effortLevel: 'MEDIUM' as ImpactLevel,
  },
  {
    type: 'LAYOUT' as CroRecommendationType,
    title: 'Move Pricing Above Fold',
    description: 'Only 35% of visitors scroll to see pricing. Moving it above the fold could increase conversions.',
    evidence: 'Scroll depth data shows 65% never see pricing',
    expectedImpact: 'MEDIUM' as ImpactLevel,
    effortLevel: 'LOW' as ImpactLevel,
  },
  {
    type: 'COPY' as CroRecommendationType,
    title: 'Add Social Proof',
    description: 'Adding customer testimonials near the CTA could increase trust and conversions.',
    evidence: 'Pages with testimonials have 23% higher conversion',
    expectedImpact: 'MEDIUM' as ImpactLevel,
    effortLevel: 'LOW' as ImpactLevel,
  },
  {
    type: 'MOBILE' as CroRecommendationType,
    title: 'Optimize Mobile Navigation',
    description: 'Mobile users have 40% lower conversion. Simplifying navigation could help.',
    evidence: 'Session recordings show navigation struggles on mobile',
    expectedImpact: 'HIGH' as ImpactLevel,
    effortLevel: 'HIGH' as ImpactLevel,
  },
  {
    type: 'SPEED' as CroRecommendationType,
    title: 'Improve Page Load Time',
    description: 'Product pages load in 4.2s average. Reducing to under 2s could improve conversions.',
    evidence: 'Bounce rate increases 32% on pages over 3s load time',
    expectedImpact: 'HIGH' as ImpactLevel,
    effortLevel: 'HIGH' as ImpactLevel,
  },
];

export function createSeedCroRecommendation(index: number): CroRecommendation {
  const template = recommendationTemplates[index % recommendationTemplates.length];
  const statuses: RecommendationStatus[] = ['PENDING', 'TESTING', 'IMPLEMENTED', 'DISMISSED'];
  const status = statuses[index % statuses.length];

  return {
    id: `cro-rec-${index + 1}`,
    websiteId: 'website-1',
    pageUrl: index % 2 === 0 ? '/pricing' : '/checkout',
    recommendationType: template.type,
    title: template.title,
    description: template.description,
    evidence: template.evidence,
    suggestedChanges: [
      {
        element: '.cta-button',
        currentValue: 'font-size: 14px',
        suggestedValue: 'font-size: 18px',
        rationale: 'Larger text improves readability and click-through',
      },
    ],
    expectedImpact: template.expectedImpact,
    effortLevel: template.effortLevel,
    priority: index + 1,
    status,
    relatedExperimentId: status === 'TESTING' ? `exp-${index + 1}` : undefined,
    generatedAt: daysAgo(14),
    actionedAt: status !== 'PENDING' ? daysAgo(7) : undefined,
    dismissedReason: status === 'DISMISSED' ? 'Already implemented differently' : undefined,
  };
}

export function createSeedCroRecommendations(count: number = 6): CroRecommendation[] {
  return Array.from({ length: Math.min(count, recommendationTemplates.length) }, (_, i) =>
    createSeedCroRecommendation(i)
  );
}

export function createSeedRecommendationStats(): RecommendationStats {
  return {
    pending: 4,
    testing: 2,
    implemented: 8,
    highImpactPending: 2,
    byType: {
      CTA: 3,
      LAYOUT: 2,
      COPY: 2,
      FORM: 3,
      NAVIGATION: 1,
      MOBILE: 2,
      SPEED: 1,
      TRUST: 0,
      OTHER: 0,
    },
  };
}

// ============================================
// CRO Dashboard Seed Data
// ============================================

export function createSeedCroSummaryMetrics(): CroSummaryMetrics {
  return {
    runningExperiments: 2,
    experimentVisitors: 5840,
    totalSessions: 12450,
    avgSessionDuration: 185,
    sessionConversionRate: 4.2,
    frustratedSessions: 842,
    activePersonalizationRules: 3,
    pendingRecommendations: 4,
    highImpactRecommendations: 2,
    formConversionRate: 28.5,
  };
}

export function createSeedCroDashboard(): CroDashboard {
  const experiments = createSeedExperiments(5);
  const sessions = createSeedSessionRecordings(5);
  const recommendations = createSeedCroRecommendations(3);
  const forms = createSeedFormAnalyticsList(3);

  return {
    summary: createSeedCroSummaryMetrics(),
    activeExperiments: experiments.filter(e => e.status === 'RUNNING'),
    recentSessions: sessions.map(s => ({ ...s, events: [] })),
    topRecommendations: recommendations.filter(r => r.status === 'PENDING'),
    formPerformance: forms,
  };
}

// ============================================
// Export all seed data creators
// ============================================

export const croSeedData = {
  createExperiment: createSeedExperiment,
  createExperiments: createSeedExperiments,
  createExperimentResults: createSeedExperimentResults,
  createExperimentStats: createSeedExperimentStats,
  createHeatmapData: createSeedHeatmapData,
  createHeatmaps: createSeedHeatmaps,
  createSessionRecording: createSeedSessionRecording,
  createSessionRecordings: createSeedSessionRecordings,
  createSessionEvents: createSeedSessionEvents,
  createSessionRecordingResponse: createSeedSessionRecordingResponse,
  createPersonalizationRule: createSeedPersonalizationRule,
  createPersonalizationRules: createSeedPersonalizationRules,
  createPersonalizationSegment: createSeedPersonalizationSegment,
  createPersonalizationSegments: createSeedPersonalizationSegments,
  createFormAnalytics: createSeedFormAnalytics,
  createFormAnalyticsList: createSeedFormAnalyticsList,
  createCroRecommendation: createSeedCroRecommendation,
  createCroRecommendations: createSeedCroRecommendations,
  createRecommendationStats: createSeedRecommendationStats,
  createSummaryMetrics: createSeedCroSummaryMetrics,
  createDashboard: createSeedCroDashboard,
};

export default croSeedData;
