-- Growlyt Onboarding & Business Analysis Schema Migration
-- V3: Create tables for business profiles, personas, audits, and onboarding
-- Author: Growlyt System
-- Date: 2024-12-24

-- ============================================
-- Custom Enum Types for Onboarding Module
-- ============================================
-- Drop types if they exist (for idempotency in development)
DROP TYPE IF EXISTS business_model CASCADE;
DROP TYPE IF EXISTS company_stage CASCADE;
DROP TYPE IF EXISTS profile_status CASCADE;
DROP TYPE IF EXISTS profile_source_type CASCADE;
DROP TYPE IF EXISTS audit_type CASCADE;
DROP TYPE IF EXISTS audit_status CASCADE;
DROP TYPE IF EXISTS onboarding_step CASCADE;

CREATE TYPE business_model AS ENUM ('B2B', 'B2C', 'B2B2C', 'D2C', 'MARKETPLACE', 'HYBRID');
CREATE TYPE company_stage AS ENUM ('IDEA', 'STARTUP', 'GROWTH', 'ESTABLISHED', 'ENTERPRISE');
CREATE TYPE profile_status AS ENUM ('DRAFT', 'ACTIVE', 'ARCHIVED');
CREATE TYPE profile_source_type AS ENUM ('MANUAL', 'URL_ANALYSIS', 'DOCUMENT', 'AI_GENERATED');
CREATE TYPE audit_type AS ENUM ('FULL', 'SEO_ONLY', 'CONTENT_ONLY', 'TECHNICAL_ONLY');
CREATE TYPE audit_status AS ENUM ('PENDING', 'IN_PROGRESS', 'COMPLETED', 'FAILED');
CREATE TYPE onboarding_step AS ENUM ('WELCOME', 'BUSINESS_INFO', 'BUSINESS_PROFILE', 'PERSONAS', 'AUDIT', 'ROI', 'GOALS', 'COMPLETE');

-- ============================================
-- Industry Reference Table
-- ============================================
CREATE TABLE industries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    slug VARCHAR(255) UNIQUE NOT NULL,
    parent_id UUID REFERENCES industries(id) ON DELETE SET NULL,
    icon VARCHAR(100),
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    display_order INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_industries_slug ON industries(slug);
CREATE INDEX idx_industries_parent ON industries(parent_id);
CREATE INDEX idx_industries_active ON industries(is_active) WHERE is_active = TRUE;

COMMENT ON TABLE industries IS 'Hierarchical industry classification for business profiles';
COMMENT ON COLUMN industries.slug IS 'URL-friendly identifier';
COMMENT ON COLUMN industries.parent_id IS 'Parent industry for hierarchical classification';

-- ============================================
-- Seed Common Industries
-- ============================================
INSERT INTO industries (name, slug, icon, display_order) VALUES
    ('Professional Services', 'professional-services', 'briefcase', 1),
    ('Healthcare', 'healthcare', 'heart-pulse', 2),
    ('Home Services', 'home-services', 'home', 3),
    ('E-commerce', 'ecommerce', 'shopping-cart', 4),
    ('SaaS & Technology', 'saas-technology', 'laptop', 5),
    ('Real Estate', 'real-estate', 'building', 6),
    ('Fitness & Wellness', 'fitness-wellness', 'dumbbell', 7),
    ('Restaurants & Food', 'restaurants-food', 'utensils', 8),
    ('Education', 'education', 'graduation-cap', 9),
    ('Finance & Insurance', 'finance-insurance', 'landmark', 10),
    ('Legal Services', 'legal-services', 'scale', 11),
    ('Marketing & Advertising', 'marketing-advertising', 'megaphone', 12),
    ('Manufacturing', 'manufacturing', 'factory', 13),
    ('Retail', 'retail', 'store', 14),
    ('Travel & Hospitality', 'travel-hospitality', 'plane', 15);

-- Insert sub-industries for Professional Services
INSERT INTO industries (name, slug, parent_id, display_order)
SELECT 'Accounting', 'accounting', id, 1 FROM industries WHERE slug = 'professional-services'
UNION ALL
SELECT 'Consulting', 'consulting', id, 2 FROM industries WHERE slug = 'professional-services'
UNION ALL
SELECT 'Financial Advisory', 'financial-advisory', id, 3 FROM industries WHERE slug = 'professional-services';

-- Insert sub-industries for Healthcare
INSERT INTO industries (name, slug, parent_id, display_order)
SELECT 'Dental', 'dental', id, 1 FROM industries WHERE slug = 'healthcare'
UNION ALL
SELECT 'Mental Health', 'mental-health', id, 2 FROM industries WHERE slug = 'healthcare'
UNION ALL
SELECT 'Chiropractic', 'chiropractic', id, 3 FROM industries WHERE slug = 'healthcare'
UNION ALL
SELECT 'Medical Practice', 'medical-practice', id, 4 FROM industries WHERE slug = 'healthcare';

-- Insert sub-industries for Home Services
INSERT INTO industries (name, slug, parent_id, display_order)
SELECT 'HVAC', 'hvac', id, 1 FROM industries WHERE slug = 'home-services'
UNION ALL
SELECT 'Plumbing', 'plumbing', id, 2 FROM industries WHERE slug = 'home-services'
UNION ALL
SELECT 'Electrical', 'electrical', id, 3 FROM industries WHERE slug = 'home-services'
UNION ALL
SELECT 'Roofing', 'roofing', id, 4 FROM industries WHERE slug = 'home-services'
UNION ALL
SELECT 'Landscaping', 'landscaping', id, 5 FROM industries WHERE slug = 'home-services';

-- ============================================
-- Business Profiles Table
-- ============================================
CREATE TABLE business_profiles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Basic Information
    business_name VARCHAR(255) NOT NULL,
    business_description TEXT,
    tagline VARCHAR(500),
    founding_year INTEGER CHECK (founding_year >= 1800 AND founding_year <= 2100),

    -- Classification
    industry_id UUID REFERENCES industries(id) ON DELETE SET NULL,
    niche VARCHAR(255),
    business_model business_model,
    company_stage company_stage DEFAULT 'STARTUP',

    -- Location
    headquarters_country VARCHAR(100),
    headquarters_city VARCHAR(255),
    service_areas JSONB DEFAULT '[]',
    is_local_business BOOLEAN DEFAULT FALSE,

    -- Contact & Social
    website_url TEXT,
    email VARCHAR(255),
    phone VARCHAR(50),
    social_profiles JSONB DEFAULT '{}',

    -- Products & Services
    products_services JSONB DEFAULT '[]',

    -- Value Proposition
    value_proposition TEXT,
    unique_selling_points TEXT[],
    key_differentiators TEXT[],

    -- Brand Voice
    brand_voice JSONB DEFAULT '{}',
    brand_colors JSONB DEFAULT '{}',

    -- Business Metrics (optional)
    annual_revenue_range VARCHAR(100),
    employee_count_range VARCHAR(100),
    monthly_traffic_estimate INTEGER,
    current_lead_volume INTEGER,
    average_customer_value DECIMAL(12,2),

    -- Goals
    marketing_goals JSONB DEFAULT '{}',
    target_monthly_traffic INTEGER,
    target_monthly_leads INTEGER,
    target_monthly_revenue DECIMAL(12,2),

    -- AI Generated Fields
    ai_generated_at TIMESTAMP WITH TIME ZONE,
    ai_confidence_score DECIMAL(3,2) CHECK (ai_confidence_score >= 0 AND ai_confidence_score <= 1),
    ai_warnings TEXT[],

    -- Source
    source_type profile_source_type DEFAULT 'MANUAL',
    source_url TEXT,
    source_documents TEXT[],

    -- Status
    status profile_status DEFAULT 'DRAFT',
    onboarding_completed BOOLEAN DEFAULT FALSE,
    onboarding_step INTEGER DEFAULT 1,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_business_profiles_org ON business_profiles(organization_id);
CREATE INDEX idx_business_profiles_industry ON business_profiles(industry_id);
CREATE INDEX idx_business_profiles_status ON business_profiles(status);
CREATE INDEX idx_business_profiles_onboarding ON business_profiles(onboarding_completed);
CREATE UNIQUE INDEX idx_business_profiles_org_active ON business_profiles(organization_id)
    WHERE status = 'ACTIVE';

CREATE TRIGGER update_business_profiles_updated_at
    BEFORE UPDATE ON business_profiles
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE business_profiles IS 'Business profile information for marketing strategy';
COMMENT ON COLUMN business_profiles.service_areas IS 'JSON array of regions/cities served';
COMMENT ON COLUMN business_profiles.social_profiles IS 'JSON object with linkedin, twitter, facebook, instagram URLs';
COMMENT ON COLUMN business_profiles.products_services IS 'JSON array of {name, description, price_range}';
COMMENT ON COLUMN business_profiles.brand_voice IS 'JSON object with tone, personality, adjectives, avoid_words';
COMMENT ON COLUMN business_profiles.ai_confidence_score IS 'AI confidence score from 0.00 to 1.00';
COMMENT ON COLUMN business_profiles.marketing_goals IS 'JSON object with traffic, leads, revenue goals';

-- ============================================
-- Target Personas Table
-- ============================================
CREATE TABLE target_personas (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    business_profile_id UUID NOT NULL REFERENCES business_profiles(id) ON DELETE CASCADE,

    -- Identity
    name VARCHAR(255) NOT NULL,
    role_title VARCHAR(255),
    avatar_url TEXT,

    -- Demographics
    age_range VARCHAR(50),
    gender VARCHAR(50),
    income_range VARCHAR(100),
    education_level VARCHAR(100),
    location_type VARCHAR(100),

    -- Professional (B2B)
    company_size VARCHAR(100),
    industry VARCHAR(255),
    decision_making_role VARCHAR(100),

    -- Psychographics
    goals TEXT[],
    pain_points TEXT[],
    motivations TEXT[],
    objections TEXT[],

    -- Behavior
    information_sources TEXT[],
    preferred_content_types TEXT[],
    buying_journey_stage VARCHAR(100),
    purchase_triggers TEXT[],

    -- Keywords & Topics
    search_terms TEXT[],
    topics_of_interest TEXT[],

    -- AI Generated
    ai_generated BOOLEAN DEFAULT FALSE,
    ai_confidence_score DECIMAL(3,2) CHECK (ai_confidence_score >= 0 AND ai_confidence_score <= 1),

    priority INTEGER DEFAULT 1 CHECK (priority >= 1 AND priority <= 10),
    is_active BOOLEAN DEFAULT TRUE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_target_personas_profile ON target_personas(business_profile_id);
CREATE INDEX idx_target_personas_active ON target_personas(business_profile_id, is_active) WHERE is_active = TRUE;
CREATE INDEX idx_target_personas_priority ON target_personas(business_profile_id, priority);

CREATE TRIGGER update_target_personas_updated_at
    BEFORE UPDATE ON target_personas
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE target_personas IS 'Target customer personas for content and marketing strategy';
COMMENT ON COLUMN target_personas.priority IS 'Priority ranking 1-10, where 1 is primary persona';
COMMENT ON COLUMN target_personas.search_terms IS 'Keywords and phrases this persona searches for';

-- ============================================
-- Marketing Audits Table
-- ============================================
CREATE TABLE marketing_audits (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    business_profile_id UUID REFERENCES business_profiles(id) ON DELETE SET NULL,

    -- Audit Target
    audit_url TEXT NOT NULL,
    audit_type audit_type DEFAULT 'FULL',

    -- Overall Scores (0-100)
    overall_score INTEGER CHECK (overall_score >= 0 AND overall_score <= 100),

    -- Category Scores
    seo_score INTEGER CHECK (seo_score >= 0 AND seo_score <= 100),
    content_score INTEGER CHECK (content_score >= 0 AND content_score <= 100),
    technical_score INTEGER CHECK (technical_score >= 0 AND technical_score <= 100),
    mobile_score INTEGER CHECK (mobile_score >= 0 AND mobile_score <= 100),
    performance_score INTEGER CHECK (performance_score >= 0 AND performance_score <= 100),
    ux_score INTEGER CHECK (ux_score >= 0 AND ux_score <= 100),
    conversion_score INTEGER CHECK (conversion_score >= 0 AND conversion_score <= 100),
    social_score INTEGER CHECK (social_score >= 0 AND social_score <= 100),
    local_seo_score INTEGER CHECK (local_seo_score >= 0 AND local_seo_score <= 100),

    -- Detailed Results (JSONB for flexibility)
    seo_results JSONB DEFAULT '{}',
    content_results JSONB DEFAULT '{}',
    technical_results JSONB DEFAULT '{}',
    mobile_results JSONB DEFAULT '{}',
    performance_results JSONB DEFAULT '{}',
    ux_results JSONB DEFAULT '{}',
    conversion_results JSONB DEFAULT '{}',
    social_results JSONB DEFAULT '{}',
    local_seo_results JSONB DEFAULT '{}',

    -- Recommendations
    recommendations JSONB DEFAULT '[]',
    quick_wins JSONB DEFAULT '[]',
    long_term_improvements JSONB DEFAULT '[]',

    -- Competitor Data
    competitors_analyzed JSONB DEFAULT '[]',
    benchmark_comparison JSONB DEFAULT '{}',

    -- Meta
    crawl_data JSONB DEFAULT '{}',
    pages_analyzed INTEGER DEFAULT 0,

    -- Status
    status audit_status DEFAULT 'PENDING',
    error_message TEXT,
    processing_time_ms INTEGER,

    -- Cache control
    cached_until TIMESTAMP WITH TIME ZONE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    completed_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_marketing_audits_org ON marketing_audits(organization_id);
CREATE INDEX idx_marketing_audits_profile ON marketing_audits(business_profile_id);
CREATE INDEX idx_marketing_audits_status ON marketing_audits(status);
CREATE INDEX idx_marketing_audits_url ON marketing_audits(audit_url);
CREATE INDEX idx_marketing_audits_cached ON marketing_audits(audit_url, cached_until);

COMMENT ON TABLE marketing_audits IS 'Website marketing audit results and recommendations';
COMMENT ON COLUMN marketing_audits.recommendations IS 'JSON array of {priority, category, issue, recommendation, impact, effort}';
COMMENT ON COLUMN marketing_audits.quick_wins IS 'JSON array of quick improvements with estimated time';
COMMENT ON COLUMN marketing_audits.cached_until IS 'Audit results valid until this timestamp (24 hour cache)';

-- ============================================
-- ROI Projections Table
-- ============================================
CREATE TABLE roi_projections (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    business_profile_id UUID REFERENCES business_profiles(id) ON DELETE SET NULL,

    -- Current State Inputs
    current_monthly_spend DECIMAL(12,2),
    current_monthly_traffic INTEGER,
    current_monthly_leads INTEGER,
    current_conversion_rate DECIMAL(5,4),
    average_customer_value DECIMAL(12,2),
    customer_lifetime_value DECIMAL(12,2),

    -- Industry Benchmarks Used
    industry_benchmarks JSONB DEFAULT '{}',

    -- Projections (3, 6, 12 months)
    projections JSONB DEFAULT '{}',

    -- Cost Comparison
    agency_cost_monthly JSONB DEFAULT '{}',
    growlyt_cost_monthly DECIMAL(12,2),
    annual_savings_low DECIMAL(12,2),
    annual_savings_high DECIMAL(12,2),

    -- ROI Metrics
    estimated_roi_percent DECIMAL(10,2),
    payback_period_months INTEGER,
    break_even_month INTEGER,
    year1_value DECIMAL(12,2),
    year1_cost DECIMAL(12,2),
    net_gain DECIMAL(12,2),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_roi_projections_org ON roi_projections(organization_id);
CREATE INDEX idx_roi_projections_profile ON roi_projections(business_profile_id);

CREATE TRIGGER update_roi_projections_updated_at
    BEFORE UPDATE ON roi_projections
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE roi_projections IS 'ROI calculator results for marketing investment';
COMMENT ON COLUMN roi_projections.projections IS 'JSON with month_3, month_6, month_12 projections';
COMMENT ON COLUMN roi_projections.agency_cost_monthly IS 'JSON with web_agency, seo_agency, content_writers, coordinator costs';

-- ============================================
-- Competitor Snapshots Table
-- ============================================
CREATE TABLE competitor_snapshots (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    business_profile_id UUID NOT NULL REFERENCES business_profiles(id) ON DELETE CASCADE,

    -- Competitor Info
    name VARCHAR(255) NOT NULL,
    url TEXT NOT NULL,
    description TEXT,
    logo_url TEXT,

    -- Estimated Metrics
    estimated_traffic INTEGER,
    estimated_keywords INTEGER,
    estimated_backlinks INTEGER,
    domain_authority INTEGER CHECK (domain_authority >= 0 AND domain_authority <= 100),

    -- Content Analysis
    content_count INTEGER,
    content_topics TEXT[],
    publishing_frequency VARCHAR(100),

    -- Social Presence
    social_followers JSONB DEFAULT '{}',

    -- Strengths & Weaknesses
    strengths TEXT[],
    weaknesses TEXT[],

    -- Analysis Data
    analysis_data JSONB DEFAULT '{}',

    -- Ranking relative to business
    rank_position INTEGER DEFAULT 1,
    is_active BOOLEAN DEFAULT TRUE,

    analyzed_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_competitor_snapshots_profile ON competitor_snapshots(business_profile_id);
CREATE INDEX idx_competitor_snapshots_active ON competitor_snapshots(business_profile_id, is_active) WHERE is_active = TRUE;
CREATE INDEX idx_competitor_snapshots_url ON competitor_snapshots(url);

COMMENT ON TABLE competitor_snapshots IS 'Competitor analysis data for business positioning';
COMMENT ON COLUMN competitor_snapshots.social_followers IS 'JSON with follower counts per platform';
COMMENT ON COLUMN competitor_snapshots.rank_position IS 'Ranking among tracked competitors';

-- ============================================
-- Onboarding Progress Table
-- ============================================
CREATE TABLE onboarding_progress (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Steps completed
    steps_completed onboarding_step[] DEFAULT '{}',
    current_step onboarding_step DEFAULT 'WELCOME',

    -- Step-specific data
    step_data JSONB DEFAULT '{}',

    -- Completion
    completed_at TIMESTAMP WITH TIME ZONE,
    skipped_steps onboarding_step[] DEFAULT '{}',

    -- Optional resumption
    last_active_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(organization_id)
);

CREATE INDEX idx_onboarding_progress_org ON onboarding_progress(organization_id);
CREATE INDEX idx_onboarding_progress_completed ON onboarding_progress(completed_at) WHERE completed_at IS NOT NULL;
CREATE INDEX idx_onboarding_progress_current ON onboarding_progress(current_step);

CREATE TRIGGER update_onboarding_progress_updated_at
    BEFORE UPDATE ON onboarding_progress
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE onboarding_progress IS 'Tracks user progress through onboarding wizard';
COMMENT ON COLUMN onboarding_progress.steps_completed IS 'Array of completed step enums';
COMMENT ON COLUMN onboarding_progress.step_data IS 'JSON object with step-specific completion data';
COMMENT ON COLUMN onboarding_progress.skipped_steps IS 'Array of skipped optional steps';

-- ============================================
-- AI Generation Tasks Table (for async processing)
-- ============================================
CREATE TABLE ai_generation_tasks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Task Type
    task_type VARCHAR(100) NOT NULL,
    task_input JSONB NOT NULL,

    -- Status
    status VARCHAR(50) DEFAULT 'PENDING',
    progress INTEGER DEFAULT 0 CHECK (progress >= 0 AND progress <= 100),
    error_message TEXT,

    -- Result
    result JSONB,
    result_type VARCHAR(100),

    -- Timing
    started_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    estimated_duration_seconds INTEGER,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    expires_at TIMESTAMP WITH TIME ZONE DEFAULT NOW() + INTERVAL '24 hours'
);

CREATE INDEX idx_ai_tasks_org ON ai_generation_tasks(organization_id);
CREATE INDEX idx_ai_tasks_status ON ai_generation_tasks(status);
CREATE INDEX idx_ai_tasks_expires ON ai_generation_tasks(expires_at);
CREATE INDEX idx_ai_tasks_type ON ai_generation_tasks(task_type, status);

COMMENT ON TABLE ai_generation_tasks IS 'Async AI generation task tracking';
COMMENT ON COLUMN ai_generation_tasks.task_type IS 'Type of generation: PROFILE, PERSONAS, AUDIT, etc.';
COMMENT ON COLUMN ai_generation_tasks.progress IS 'Task progress percentage 0-100';

-- ============================================
-- Industry Benchmarks Table
-- ============================================
CREATE TABLE industry_benchmarks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    industry_id UUID NOT NULL REFERENCES industries(id) ON DELETE CASCADE,

    -- Traffic & Conversion
    avg_monthly_traffic INTEGER,
    avg_conversion_rate DECIMAL(5,4),
    avg_bounce_rate DECIMAL(5,4),
    avg_pages_per_session DECIMAL(5,2),
    avg_session_duration_seconds INTEGER,

    -- Lead Generation
    avg_monthly_leads INTEGER,
    avg_cost_per_lead DECIMAL(12,2),
    avg_lead_to_customer_rate DECIMAL(5,4),

    -- Customer Value
    avg_customer_value DECIMAL(12,2),
    avg_customer_lifetime_value DECIMAL(12,2),

    -- Content Metrics
    avg_content_pieces INTEGER,
    optimal_publishing_frequency VARCHAR(50),

    -- Growlyt Performance Data
    growlyt_avg_traffic_growth DECIMAL(5,4),
    growlyt_avg_lead_growth DECIMAL(5,4),
    growlyt_avg_time_to_results_days INTEGER,

    -- Agency Cost Ranges
    web_agency_cost_low DECIMAL(12,2),
    web_agency_cost_high DECIMAL(12,2),
    seo_agency_cost_low DECIMAL(12,2),
    seo_agency_cost_high DECIMAL(12,2),
    content_cost_low DECIMAL(12,2),
    content_cost_high DECIMAL(12,2),
    coordinator_cost_low DECIMAL(12,2),
    coordinator_cost_high DECIMAL(12,2),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(industry_id)
);

CREATE INDEX idx_industry_benchmarks_industry ON industry_benchmarks(industry_id);

CREATE TRIGGER update_industry_benchmarks_updated_at
    BEFORE UPDATE ON industry_benchmarks
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE industry_benchmarks IS 'Industry-specific benchmarks for ROI calculations';

-- ============================================
-- Seed Default Industry Benchmarks
-- ============================================
INSERT INTO industry_benchmarks (
    industry_id,
    avg_monthly_traffic, avg_conversion_rate, avg_bounce_rate, avg_pages_per_session, avg_session_duration_seconds,
    avg_monthly_leads, avg_cost_per_lead, avg_lead_to_customer_rate,
    avg_customer_value, avg_customer_lifetime_value,
    avg_content_pieces, optimal_publishing_frequency,
    growlyt_avg_traffic_growth, growlyt_avg_lead_growth, growlyt_avg_time_to_results_days,
    web_agency_cost_low, web_agency_cost_high, seo_agency_cost_low, seo_agency_cost_high,
    content_cost_low, content_cost_high, coordinator_cost_low, coordinator_cost_high
)
SELECT
    id,
    5000, 0.025, 0.55, 2.5, 180,
    50, 150.00, 0.20,
    3000.00, 9000.00,
    20, 'weekly',
    0.45, 0.60, 90,
    5000.00, 20000.00, 2000.00, 10000.00,
    3000.00, 8000.00, 4000.00, 7000.00
FROM industries WHERE slug = 'professional-services';

INSERT INTO industry_benchmarks (
    industry_id,
    avg_monthly_traffic, avg_conversion_rate, avg_bounce_rate, avg_pages_per_session, avg_session_duration_seconds,
    avg_monthly_leads, avg_cost_per_lead, avg_lead_to_customer_rate,
    avg_customer_value, avg_customer_lifetime_value,
    avg_content_pieces, optimal_publishing_frequency,
    growlyt_avg_traffic_growth, growlyt_avg_lead_growth, growlyt_avg_time_to_results_days,
    web_agency_cost_low, web_agency_cost_high, seo_agency_cost_low, seo_agency_cost_high,
    content_cost_low, content_cost_high, coordinator_cost_low, coordinator_cost_high
)
SELECT
    id,
    3000, 0.030, 0.50, 3.0, 200,
    30, 200.00, 0.25,
    5000.00, 15000.00,
    15, 'weekly',
    0.40, 0.55, 120,
    5000.00, 15000.00, 2000.00, 8000.00,
    2500.00, 6000.00, 4000.00, 7000.00
FROM industries WHERE slug = 'healthcare';

INSERT INTO industry_benchmarks (
    industry_id,
    avg_monthly_traffic, avg_conversion_rate, avg_bounce_rate, avg_pages_per_session, avg_session_duration_seconds,
    avg_monthly_leads, avg_cost_per_lead, avg_lead_to_customer_rate,
    avg_customer_value, avg_customer_lifetime_value,
    avg_content_pieces, optimal_publishing_frequency,
    growlyt_avg_traffic_growth, growlyt_avg_lead_growth, growlyt_avg_time_to_results_days,
    web_agency_cost_low, web_agency_cost_high, seo_agency_cost_low, seo_agency_cost_high,
    content_cost_low, content_cost_high, coordinator_cost_low, coordinator_cost_high
)
SELECT
    id,
    2500, 0.035, 0.45, 2.2, 150,
    40, 80.00, 0.30,
    800.00, 4000.00,
    25, 'twice-weekly',
    0.50, 0.70, 60,
    3000.00, 10000.00, 1500.00, 6000.00,
    2000.00, 5000.00, 3500.00, 6000.00
FROM industries WHERE slug = 'home-services';

INSERT INTO industry_benchmarks (
    industry_id,
    avg_monthly_traffic, avg_conversion_rate, avg_bounce_rate, avg_pages_per_session, avg_session_duration_seconds,
    avg_monthly_leads, avg_cost_per_lead, avg_lead_to_customer_rate,
    avg_customer_value, avg_customer_lifetime_value,
    avg_content_pieces, optimal_publishing_frequency,
    growlyt_avg_traffic_growth, growlyt_avg_lead_growth, growlyt_avg_time_to_results_days,
    web_agency_cost_low, web_agency_cost_high, seo_agency_cost_low, seo_agency_cost_high,
    content_cost_low, content_cost_high, coordinator_cost_low, coordinator_cost_high
)
SELECT
    id,
    10000, 0.020, 0.60, 4.0, 240,
    150, 25.00, 0.05,
    150.00, 600.00,
    30, 'daily',
    0.55, 0.80, 45,
    8000.00, 25000.00, 3000.00, 12000.00,
    4000.00, 10000.00, 5000.00, 8000.00
FROM industries WHERE slug = 'ecommerce';

INSERT INTO industry_benchmarks (
    industry_id,
    avg_monthly_traffic, avg_conversion_rate, avg_bounce_rate, avg_pages_per_session, avg_session_duration_seconds,
    avg_monthly_leads, avg_cost_per_lead, avg_lead_to_customer_rate,
    avg_customer_value, avg_customer_lifetime_value,
    avg_content_pieces, optimal_publishing_frequency,
    growlyt_avg_traffic_growth, growlyt_avg_lead_growth, growlyt_avg_time_to_results_days,
    web_agency_cost_low, web_agency_cost_high, seo_agency_cost_low, seo_agency_cost_high,
    content_cost_low, content_cost_high, coordinator_cost_low, coordinator_cost_high
)
SELECT
    id,
    8000, 0.018, 0.55, 3.5, 300,
    80, 100.00, 0.15,
    2400.00, 28800.00,
    25, 'twice-weekly',
    0.50, 0.65, 75,
    10000.00, 30000.00, 4000.00, 15000.00,
    5000.00, 12000.00, 6000.00, 10000.00
FROM industries WHERE slug = 'saas-technology';
