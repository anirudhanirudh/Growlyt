/**
 * Lead Management Seed Data - MOD-06
 *
 * SAMPLE DATA FOR VISUALIZATION PURPOSES
 * This data is for UI testing and demonstration only.
 * Will be removed once backend integration is complete.
 *
 * All data marked with [SAMPLE] indicator in UI
 */

import type {
  Lead,
  LeadListItem,
  LeadStats,
  LeadActivity,
  LeadNote,
  LeadScoringRule,
  ScoreBreakdown,
  CaptureForm,
  FormField,
  NurtureSequence,
  NurtureStep,
  NurtureEnrollment,
  EmailTemplate,
  EmbedCode,
  LeadStatus,
  LeadSourceType,
  LeadTemperature,
  NurtureStatus,
  ScoringCategory,
  FormType,
  TriggerType,
  StepType,
} from '@/types/lead';

// ============================================
// Helper to generate dates
// ============================================

const now = new Date();
const daysAgo = (days: number) => new Date(now.getTime() - days * 24 * 60 * 60 * 1000).toISOString();
const hoursAgo = (hours: number) => new Date(now.getTime() - hours * 60 * 60 * 1000).toISOString();
const daysFromNow = (days: number) => new Date(now.getTime() + days * 24 * 60 * 60 * 1000).toISOString();

// ============================================
// Lead Stats Seed Data
// ============================================

export function createSeedLeadStats(): LeadStats {
  return {
    totalLeads: 247,
    newLeads: 42,
    hotLeads: 35,
    warmLeads: 89,
    coldLeads: 123,
    convertedLeads: 28,
    avgScore: 52,
    leadsThisWeek: 18,
    leadsThisMonth: 67,
    conversionRate: 11.3,
  };
}

// ============================================
// Lead Seed Data
// ============================================

const firstNames = ['John', 'Sarah', 'Michael', 'Emily', 'David', 'Jessica', 'Christopher', 'Amanda', 'Daniel', 'Ashley'];
const lastNames = ['Smith', 'Johnson', 'Williams', 'Brown', 'Jones', 'Garcia', 'Miller', 'Davis', 'Rodriguez', 'Martinez'];
const companies = ['Acme Corp', 'TechStart Inc', 'Global Solutions', 'Innovation Labs', 'Digital Dynamics', 'Cloud Nine', 'NextGen Systems', 'Peak Performance', 'Stellar Enterprises', 'Quantum Industries'];
const jobTitles = ['CEO', 'CTO', 'Marketing Director', 'Sales Manager', 'Product Manager', 'VP of Engineering', 'Head of Growth', 'CMO', 'Founder', 'Business Development'];

const statuses: LeadStatus[] = ['NEW', 'CONTACTED', 'ENGAGED', 'QUALIFIED', 'CONVERTED', 'LOST'];
const sources: LeadSourceType[] = ['ORGANIC', 'PAID_SEARCH', 'SOCIAL_MEDIA', 'REFERRAL', 'EMAIL', 'DIRECT', 'FORM'];
const tags = ['enterprise', 'decision-maker', 'high-value', 'demo-requested', 'pricing-viewed', 'blog-subscriber', 'webinar-attended'];

function getTemperature(score: number): LeadTemperature {
  if (score >= 80) return 'HOT';
  if (score >= 50) return 'WARM';
  return 'COLD';
}

export function createSeedLead(index: number): Lead {
  const firstName = firstNames[index % firstNames.length];
  const lastName = lastNames[index % lastNames.length];
  const company = companies[index % companies.length];
  const status = statuses[index % statuses.length];
  const source = sources[index % sources.length];
  const score = Math.max(10, Math.min(100, 30 + Math.floor(Math.random() * 70)));
  const daysOld = Math.floor(Math.random() * 60);
  const nurtureStatuses: NurtureStatus[] = ['NONE', 'ACTIVE', 'PAUSED', 'COMPLETED', 'NONE'];

  return {
    id: `lead-${index}`,
    organizationId: 'seed-org-id',
    email: `${firstName.toLowerCase()}.${lastName.toLowerCase()}@${company.toLowerCase().replace(/\s+/g, '')}.com`,
    firstName,
    lastName,
    phone: `+1-555-${String(Math.floor(Math.random() * 900) + 100)}-${String(Math.floor(Math.random() * 9000) + 1000)}`,
    company,
    jobTitle: jobTitles[index % jobTitles.length],
    website: `https://www.${company.toLowerCase().replace(/\s+/g, '')}.com`,
    city: ['San Francisco', 'New York', 'Los Angeles', 'Chicago', 'Austin'][index % 5],
    state: ['CA', 'NY', 'CA', 'IL', 'TX'][index % 5],
    country: 'United States',
    status,
    source,
    sourceDetail: source === 'FORM' ? 'Contact Form' : undefined,
    utmSource: source === 'PAID_SEARCH' ? 'google' : undefined,
    utmMedium: source === 'PAID_SEARCH' ? 'cpc' : undefined,
    utmCampaign: source === 'PAID_SEARCH' ? 'brand-awareness' : undefined,
    score,
    temperature: getTemperature(score),
    tags: tags.slice(0, Math.floor(Math.random() * 3) + 1),
    nurtureStatus: nurtureStatuses[index % nurtureStatuses.length],
    nurtureSequenceId: nurtureStatuses[index % nurtureStatuses.length] !== 'NONE' ? 'seq-1' : undefined,
    nurtureStep: nurtureStatuses[index % nurtureStatuses.length] === 'ACTIVE' ? Math.floor(Math.random() * 4) + 1 : undefined,
    lastActivityAt: hoursAgo(Math.floor(Math.random() * 72)),
    createdAt: daysAgo(daysOld),
    updatedAt: daysAgo(Math.floor(daysOld / 2)),
  };
}

export function createSeedLeads(count: number = 20): Lead[] {
  return Array.from({ length: count }, (_, i) => createSeedLead(i));
}

export function createSeedLeadListItems(count: number = 20): LeadListItem[] {
  return createSeedLeads(count).map((lead) => ({
    id: lead.id,
    email: lead.email,
    firstName: lead.firstName,
    lastName: lead.lastName,
    fullName: `${lead.firstName} ${lead.lastName}`,
    company: lead.company,
    status: lead.status,
    source: lead.source,
    score: lead.score,
    temperature: lead.temperature,
    tags: lead.tags,
    nurtureStatus: lead.nurtureStatus,
    lastActivityAt: lead.lastActivityAt,
    createdAt: lead.createdAt,
  }));
}

// ============================================
// Lead Activity Seed Data
// ============================================

const activityTypes = [
  'PAGE_VIEW',
  'EMAIL_OPENED',
  'EMAIL_CLICKED',
  'FORM_SUBMITTED',
  'STATUS_CHANGED',
  'SCORE_UPDATED',
  'NOTE_ADDED',
  'TAG_ADDED',
];

export function createSeedLeadActivities(leadId: string): LeadActivity[] {
  return Array.from({ length: 15 }, (_, i) => ({
    id: `activity-${leadId}-${i}`,
    leadId,
    activityType: activityTypes[i % activityTypes.length],
    activityData: {
      pageUrl: i % 3 === 0 ? '/pricing' : i % 3 === 1 ? '/features' : '/blog/seo-tips',
      emailSubject: 'Welcome to Growlyt!',
    },
    ipAddress: '192.168.1.1',
    userAgent: 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7)',
    pageUrl: 'https://growlyt.com/pricing',
    createdAt: hoursAgo(i * 6),
  }));
}

// ============================================
// Lead Notes Seed Data
// ============================================

export function createSeedLeadNotes(leadId: string): LeadNote[] {
  return [
    {
      id: `note-${leadId}-1`,
      leadId,
      content: 'Had a great initial call. Very interested in our enterprise features. Follow up next week.',
      createdBy: 'user-1',
      createdByName: 'John Doe',
      createdAt: daysAgo(5),
    },
    {
      id: `note-${leadId}-2`,
      leadId,
      content: 'Sent over the pricing proposal. They mentioned budget approval needed from their CFO.',
      createdBy: 'user-1',
      createdByName: 'John Doe',
      createdAt: daysAgo(3),
    },
    {
      id: `note-${leadId}-3`,
      leadId,
      content: 'Attended our webinar on content marketing. Very engaged during Q&A.',
      createdBy: 'user-2',
      createdByName: 'Sarah Smith',
      createdAt: daysAgo(1),
    },
  ];
}

// ============================================
// Score Breakdown Seed Data
// ============================================

export function createSeedScoreBreakdown(leadId: string): ScoreBreakdown {
  return {
    leadId,
    totalScore: 75,
    temperature: 'WARM',
    breakdown: [
      {
        ruleId: 'rule-1',
        ruleName: 'Email Opened',
        category: 'ENGAGEMENT',
        points: 10,
        reason: 'Opened 3 emails in the last 30 days',
      },
      {
        ruleId: 'rule-2',
        ruleName: 'Website Visited',
        category: 'BEHAVIOR',
        points: 15,
        reason: 'Visited pricing page 2 times',
      },
      {
        ruleId: 'rule-3',
        ruleName: 'Company Size',
        category: 'FIRMOGRAPHIC',
        points: 20,
        reason: 'Company has 100+ employees',
      },
      {
        ruleId: 'rule-4',
        ruleName: 'Job Title',
        category: 'DEMOGRAPHIC',
        points: 15,
        reason: 'Decision maker role (VP or above)',
      },
      {
        ruleId: 'rule-5',
        ruleName: 'Form Submission',
        category: 'ENGAGEMENT',
        points: 15,
        reason: 'Submitted contact form',
      },
    ],
  };
}

// ============================================
// Scoring Rules Seed Data
// ============================================

export function createSeedScoringRules(): LeadScoringRule[] {
  const rules: Partial<LeadScoringRule>[] = [
    { name: 'Email Opened', category: 'ENGAGEMENT', condition: 'EMAIL_OPENED', points: 10, isActive: true },
    { name: 'Email Clicked', category: 'ENGAGEMENT', condition: 'EMAIL_CLICKED', points: 15, isActive: true },
    { name: 'Website Visit', category: 'BEHAVIOR', condition: 'PAGE_VIEW', points: 5, isActive: true },
    { name: 'Pricing Page Viewed', category: 'BEHAVIOR', condition: 'PAGE_VIEW_PRICING', points: 20, isActive: true },
    { name: 'Form Submitted', category: 'ENGAGEMENT', condition: 'FORM_SUBMITTED', points: 25, isActive: true },
    { name: 'Company Size 50+', category: 'FIRMOGRAPHIC', condition: 'COMPANY_SIZE_50_PLUS', points: 15, isActive: true },
    { name: 'Company Size 100+', category: 'FIRMOGRAPHIC', condition: 'COMPANY_SIZE_100_PLUS', points: 25, isActive: true },
    { name: 'Decision Maker', category: 'DEMOGRAPHIC', condition: 'JOB_TITLE_EXECUTIVE', points: 20, isActive: true },
    { name: 'US Based', category: 'DEMOGRAPHIC', condition: 'COUNTRY_US', points: 10, isActive: false },
    { name: 'Demo Requested', category: 'ENGAGEMENT', condition: 'DEMO_REQUESTED', points: 30, isActive: true },
  ];

  return rules.map((rule, i) => ({
    id: `rule-${i + 1}`,
    organizationId: 'seed-org-id',
    name: rule.name!,
    description: `Award ${rule.points} points when ${rule.condition?.toLowerCase().replace(/_/g, ' ')}`,
    category: rule.category as ScoringCategory,
    condition: rule.condition!,
    points: rule.points!,
    isActive: rule.isActive!,
    priority: i + 1,
    createdAt: daysAgo(30),
    updatedAt: daysAgo(5),
  }));
}

// ============================================
// Capture Forms Seed Data
// ============================================

const sampleFields: FormField[] = [
  { id: 'field-1', name: 'email', label: 'Email Address', type: 'email', required: true, sortOrder: 0 },
  { id: 'field-2', name: 'firstName', label: 'First Name', type: 'text', required: true, sortOrder: 1 },
  { id: 'field-3', name: 'lastName', label: 'Last Name', type: 'text', required: false, sortOrder: 2 },
  { id: 'field-4', name: 'company', label: 'Company', type: 'text', required: false, sortOrder: 3 },
  { id: 'field-5', name: 'phone', label: 'Phone Number', type: 'phone', required: false, sortOrder: 4 },
];

export function createSeedCaptureForms(): CaptureForm[] {
  const formTypes: FormType[] = ['CONTACT', 'NEWSLETTER', 'LEAD_MAGNET', 'BOOKING', 'SURVEY', 'CUSTOM'];

  return [
    {
      id: 'form-1',
      organizationId: 'seed-org-id',
      name: 'Website Contact Form',
      description: 'Main contact form on the website footer',
      formType: 'CONTACT',
      fields: sampleFields.slice(0, 4),
      styling: { buttonColor: '#3B82F6', buttonText: 'white' },
      settings: {
        submitButtonText: 'Get Started',
        successMessage: 'Thanks! We\'ll be in touch soon.',
        doubleOptIn: false,
        addTags: ['website-lead'],
        enrollSequence: 'seq-1',
      },
      isActive: true,
      submissionCount: 156,
      conversionRate: 3.2,
      createdAt: daysAgo(60),
      updatedAt: daysAgo(5),
    },
    {
      id: 'form-2',
      organizationId: 'seed-org-id',
      name: 'Newsletter Signup',
      description: 'Blog newsletter subscription form',
      formType: 'NEWSLETTER',
      fields: sampleFields.slice(0, 2),
      styling: { buttonColor: '#10B981', buttonText: 'white' },
      settings: {
        submitButtonText: 'Subscribe',
        successMessage: 'You\'re subscribed!',
        doubleOptIn: true,
        addTags: ['newsletter', 'blog-subscriber'],
      },
      isActive: true,
      submissionCount: 423,
      conversionRate: 5.8,
      createdAt: daysAgo(45),
      updatedAt: daysAgo(2),
    },
    {
      id: 'form-3',
      organizationId: 'seed-org-id',
      name: 'Demo Request Form',
      description: 'Schedule a demo with our team',
      formType: 'BOOKING',
      fields: sampleFields,
      styling: { buttonColor: '#F59E0B', buttonText: 'white' },
      settings: {
        submitButtonText: 'Request Demo',
        successMessage: 'Demo scheduled! Check your email.',
        redirectUrl: '/thank-you',
        addTags: ['demo-requested', 'high-intent'],
        enrollSequence: 'seq-2',
      },
      isActive: true,
      submissionCount: 89,
      conversionRate: 12.4,
      createdAt: daysAgo(30),
      updatedAt: daysAgo(1),
    },
    {
      id: 'form-4',
      organizationId: 'seed-org-id',
      name: 'Lead Magnet Download',
      description: 'Capture leads with a free resource',
      formType: 'LEAD_MAGNET',
      fields: sampleFields.slice(0, 2),
      styling: { buttonColor: '#EF4444', buttonText: 'white' },
      settings: {
        submitButtonText: 'Get My Free Guide',
        successMessage: 'Check your email for the download link!',
        addTags: ['lead-magnet', 'ebook-download'],
      },
      isActive: false,
      submissionCount: 67,
      conversionRate: 2.1,
      createdAt: daysAgo(20),
      updatedAt: daysAgo(10),
    },
  ];
}

// ============================================
// Embed Code Seed Data
// ============================================

export function createSeedEmbedCode(formId: string): EmbedCode {
  return {
    html: `<div id="growlyt-form-${formId}"></div>\n<script src="https://forms.growlyt.com/embed.js" data-form-id="${formId}"></script>`,
    javascript: `<script>\n  window.GrowlytForms = window.GrowlytForms || [];\n  GrowlytForms.push({ formId: '${formId}' });\n</script>\n<script async src="https://forms.growlyt.com/v1/embed.js"></script>`,
    iframe: `<iframe src="https://forms.growlyt.com/embed/${formId}" width="100%" height="400" frameborder="0"></iframe>`,
  };
}

// ============================================
// Nurture Sequences Seed Data
// ============================================

export function createSeedNurtureSequences(): NurtureSequence[] {
  return [
    {
      id: 'seq-1',
      organizationId: 'seed-org-id',
      name: 'Welcome Sequence',
      description: 'Onboard new leads with a series of welcome emails',
      triggerType: 'FORM_SUBMISSION',
      sendWindow: {
        days: ['MON', 'TUE', 'WED', 'THU', 'FRI'],
        hours: { start: 9, end: 17 },
      },
      timezone: 'America/Los_Angeles',
      fromEmail: 'hello@growlyt.com',
      fromName: 'Growlyt Team',
      isActive: true,
      stepCount: 5,
      enrolledCount: 89,
      completedCount: 34,
      createdAt: daysAgo(60),
      updatedAt: daysAgo(5),
    },
    {
      id: 'seq-2',
      organizationId: 'seed-org-id',
      name: 'Demo Follow-up',
      description: 'Follow up with leads who requested a demo',
      triggerType: 'TAG_ADDED',
      triggerConfig: { tag: 'demo-requested' },
      sendWindow: {
        days: ['MON', 'TUE', 'WED', 'THU', 'FRI'],
        hours: { start: 10, end: 16 },
      },
      timezone: 'America/New_York',
      fromEmail: 'sales@growlyt.com',
      fromName: 'Sales Team',
      isActive: true,
      stepCount: 4,
      enrolledCount: 45,
      completedCount: 28,
      createdAt: daysAgo(45),
      updatedAt: daysAgo(3),
    },
    {
      id: 'seq-3',
      organizationId: 'seed-org-id',
      name: 'Re-engagement Campaign',
      description: 'Win back cold leads who haven\'t engaged recently',
      triggerType: 'SCORE_REACHED',
      triggerConfig: { scoreBelow: 30 },
      isActive: false,
      stepCount: 3,
      enrolledCount: 120,
      completedCount: 95,
      createdAt: daysAgo(30),
      updatedAt: daysAgo(15),
    },
  ];
}

// ============================================
// Nurture Steps Seed Data
// ============================================

export function createSeedNurtureSteps(sequenceId: string): NurtureStep[] {
  const steps: Partial<NurtureStep>[] = [
    { stepType: 'EMAIL', name: 'Welcome Email', delayDays: 0, delayHours: 0, emailSubject: 'Welcome to Growlyt!' },
    { stepType: 'WAIT', name: 'Wait 2 days', delayDays: 2, delayHours: 0 },
    { stepType: 'EMAIL', name: 'Feature Introduction', delayDays: 0, delayHours: 0, emailSubject: 'Discover what Growlyt can do' },
    { stepType: 'CONDITION', name: 'Check Email Opened', conditionType: 'EMAIL_OPENED' },
    { stepType: 'EMAIL', name: 'Case Study', delayDays: 3, delayHours: 0, emailSubject: 'See how others succeed with Growlyt' },
  ];

  return steps.map((step, i) => ({
    id: `step-${sequenceId}-${i + 1}`,
    sequenceId,
    stepNumber: i + 1,
    name: step.name,
    stepType: step.stepType as StepType,
    delayDays: step.delayDays || 0,
    delayHours: step.delayHours || 0,
    delayMinutes: 0,
    totalDelayHours: (step.delayDays || 0) * 24 + (step.delayHours || 0),
    emailTemplateId: step.stepType === 'EMAIL' ? `template-${i + 1}` : undefined,
    emailSubject: step.emailSubject,
    conditionType: step.conditionType,
    isActive: true,
    createdAt: daysAgo(30),
    updatedAt: daysAgo(5),
  }));
}

// ============================================
// Email Templates Seed Data
// ============================================

export function createSeedEmailTemplates(): EmailTemplate[] {
  return [
    {
      id: 'template-1',
      organizationId: 'seed-org-id',
      name: 'Welcome Email',
      description: 'Initial welcome email for new leads',
      subject: 'Welcome to Growlyt, {{firstName}}!',
      htmlContent: '<h1>Welcome, {{firstName}}!</h1><p>We\'re excited to have you join us.</p>',
      textContent: 'Welcome, {{firstName}}! We\'re excited to have you join us.',
      variables: ['firstName', 'lastName', 'company'],
      category: 'Welcome',
      isActive: true,
      isDefault: true,
      sendCount: 1250,
      openRate: 45.2,
      clickRate: 12.8,
      createdAt: daysAgo(90),
      updatedAt: daysAgo(10),
    },
    {
      id: 'template-2',
      organizationId: 'seed-org-id',
      name: 'Feature Introduction',
      description: 'Introduce key features to new users',
      subject: '5 features you\'ll love in Growlyt',
      htmlContent: '<h1>Discover Growlyt\'s Best Features</h1><p>Here are 5 features that will transform your workflow...</p>',
      textContent: 'Discover Growlyt\'s Best Features...',
      variables: ['firstName'],
      category: 'Onboarding',
      isActive: true,
      isDefault: false,
      sendCount: 890,
      openRate: 38.5,
      clickRate: 15.2,
      createdAt: daysAgo(60),
      updatedAt: daysAgo(5),
    },
    {
      id: 'template-3',
      organizationId: 'seed-org-id',
      name: 'Case Study',
      description: 'Share customer success story',
      subject: 'How {{company}} achieved 300% growth',
      htmlContent: '<h1>Success Story</h1><p>Learn how companies like yours are succeeding...</p>',
      textContent: 'Success Story: Learn how companies like yours are succeeding...',
      variables: ['firstName', 'company'],
      category: 'Nurture',
      isActive: true,
      isDefault: false,
      sendCount: 650,
      openRate: 42.1,
      clickRate: 18.5,
      createdAt: daysAgo(45),
      updatedAt: daysAgo(3),
    },
    {
      id: 'template-4',
      organizationId: 'seed-org-id',
      name: 'Demo Follow-up',
      description: 'Follow up after demo request',
      subject: 'Your demo with Growlyt is confirmed',
      htmlContent: '<h1>Demo Confirmed!</h1><p>Hi {{firstName}}, your demo is scheduled...</p>',
      textContent: 'Hi {{firstName}}, your demo is scheduled...',
      variables: ['firstName', 'demoDate', 'demoTime'],
      category: 'Sales',
      isActive: true,
      isDefault: false,
      sendCount: 234,
      openRate: 72.3,
      clickRate: 25.8,
      createdAt: daysAgo(30),
      updatedAt: daysAgo(1),
    },
  ];
}

// ============================================
// Export all seed data creators
// ============================================

export const leadSeedData = {
  createStats: createSeedLeadStats,
  createLead: createSeedLead,
  createLeads: createSeedLeads,
  createLeadListItems: createSeedLeadListItems,
  createActivities: createSeedLeadActivities,
  createNotes: createSeedLeadNotes,
  createScoreBreakdown: createSeedScoreBreakdown,
  createScoringRules: createSeedScoringRules,
  createCaptureForms: createSeedCaptureForms,
  createEmbedCode: createSeedEmbedCode,
  createNurtureSequences: createSeedNurtureSequences,
  createNurtureSteps: createSeedNurtureSteps,
  createEmailTemplates: createSeedEmailTemplates,
};

export default leadSeedData;
