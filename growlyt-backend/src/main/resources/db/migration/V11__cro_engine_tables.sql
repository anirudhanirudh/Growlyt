-- V11: Conversion Rate Optimization (CRO) Engine Schema
-- MOD-09: Comprehensive CRO tools including A/B testing, heatmaps, session recordings, and personalization
-- Author: Growlyt System
-- Date: 2024-12-28

-- ============================================
-- A/B Test Experiments Table
-- ============================================
CREATE TABLE experiments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    hypothesis TEXT,
    experiment_type VARCHAR(30) NOT NULL DEFAULT 'ab', -- ab, multivariate, redirect
    target_pages JSONB NOT NULL DEFAULT '[]',
    target_element VARCHAR(500),
    traffic_allocation INTEGER DEFAULT 100,
    status VARCHAR(30) DEFAULT 'draft', -- draft, running, paused, completed, archived
    start_date TIMESTAMP WITH TIME ZONE,
    end_date TIMESTAMP WITH TIME ZONE,
    min_sample_size INTEGER DEFAULT 1000,
    confidence_level DECIMAL(5,4) DEFAULT 0.95,
    primary_metric VARCHAR(50) NOT NULL DEFAULT 'conversions',
    secondary_metrics JSONB DEFAULT '[]',
    winner_variant_id UUID,
    auto_winner BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by UUID REFERENCES users(id) ON DELETE SET NULL
);

CREATE INDEX idx_experiments_org ON experiments(organization_id);
CREATE INDEX idx_experiments_website ON experiments(website_id);
CREATE INDEX idx_experiments_status ON experiments(organization_id, status);
CREATE INDEX idx_experiments_running ON experiments(organization_id, status) WHERE status = 'running';

CREATE TRIGGER update_experiments_timestamp
    BEFORE UPDATE ON experiments
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE experiments IS 'A/B test experiment configurations';
COMMENT ON COLUMN experiments.experiment_type IS 'ab for A/B tests, multivariate for MVT, redirect for URL split tests';
COMMENT ON COLUMN experiments.target_pages IS 'JSON array of page paths to include in the experiment';
COMMENT ON COLUMN experiments.traffic_allocation IS 'Percentage of traffic to include in the experiment (1-100)';

-- ============================================
-- Experiment Variants Table
-- ============================================
CREATE TABLE experiment_variants (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    experiment_id UUID NOT NULL REFERENCES experiments(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    is_control BOOLEAN DEFAULT FALSE,
    traffic_weight INTEGER DEFAULT 50,
    changes JSONB NOT NULL DEFAULT '[]',
    redirect_url VARCHAR(2000),
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_experiment_variants_experiment ON experiment_variants(experiment_id);
CREATE INDEX idx_experiment_variants_control ON experiment_variants(experiment_id, is_control) WHERE is_control = TRUE;

COMMENT ON TABLE experiment_variants IS 'Variants within an A/B test experiment';
COMMENT ON COLUMN experiment_variants.changes IS 'JSON array of DOM changes: [{selector, property, value}]';
COMMENT ON COLUMN experiment_variants.traffic_weight IS 'Percentage of experiment traffic to send to this variant';

-- ============================================
-- Experiment Events Table (High-Volume)
-- ============================================
CREATE TABLE experiment_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    experiment_id UUID NOT NULL REFERENCES experiments(id) ON DELETE CASCADE,
    variant_id UUID NOT NULL REFERENCES experiment_variants(id) ON DELETE CASCADE,
    visitor_id VARCHAR(100) NOT NULL,
    session_id VARCHAR(100),
    event_type VARCHAR(50) NOT NULL, -- impression, click, conversion, goal_1, goal_2
    event_value DECIMAL(12,2),
    page_url VARCHAR(2000),
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_experiment_events_experiment ON experiment_events(experiment_id);
CREATE INDEX idx_experiment_events_variant ON experiment_events(variant_id);
CREATE INDEX idx_experiment_events_visitor ON experiment_events(visitor_id);
CREATE INDEX idx_experiment_events_created ON experiment_events(experiment_id, created_at);
CREATE INDEX idx_experiment_events_type ON experiment_events(experiment_id, event_type);

COMMENT ON TABLE experiment_events IS 'High-volume event tracking for experiments';
COMMENT ON COLUMN experiment_events.visitor_id IS 'Anonymous visitor ID for consistent variant assignment';
COMMENT ON COLUMN experiment_events.event_value IS 'Revenue or metric value for the event';

-- ============================================
-- Experiment Results Table (Calculated)
-- ============================================
CREATE TABLE experiment_results (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    experiment_id UUID NOT NULL REFERENCES experiments(id) ON DELETE CASCADE,
    variant_id UUID NOT NULL REFERENCES experiment_variants(id) ON DELETE CASCADE,
    calculated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    impressions INTEGER DEFAULT 0,
    conversions INTEGER DEFAULT 0,
    conversion_rate DECIMAL(10,6),
    revenue DECIMAL(12,2) DEFAULT 0,
    avg_revenue_per_visitor DECIMAL(10,4),
    confidence DECIMAL(5,4),
    uplift DECIMAL(10,4),
    is_significant BOOLEAN DEFAULT FALSE,
    is_winner BOOLEAN DEFAULT FALSE,
    metadata JSONB DEFAULT '{}'
);

CREATE INDEX idx_experiment_results_experiment ON experiment_results(experiment_id);
CREATE INDEX idx_experiment_results_variant ON experiment_results(variant_id);
CREATE INDEX idx_experiment_results_latest ON experiment_results(experiment_id, variant_id, calculated_at DESC);

COMMENT ON TABLE experiment_results IS 'Pre-calculated statistical results for experiment variants';
COMMENT ON COLUMN experiment_results.confidence IS 'Statistical confidence level (0.0 to 1.0)';
COMMENT ON COLUMN experiment_results.uplift IS 'Percentage improvement vs control variant';

-- ============================================
-- Heatmap Data Table
-- ============================================
CREATE TABLE heatmap_data (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,
    page_url VARCHAR(2000) NOT NULL,
    page_url_hash VARCHAR(64) NOT NULL,
    heatmap_type VARCHAR(30) NOT NULL, -- click, scroll, move, attention
    device_type VARCHAR(20) DEFAULT 'desktop', -- desktop, tablet, mobile
    date_bucket DATE NOT NULL,
    data_points JSONB NOT NULL DEFAULT '[]',
    total_sessions INTEGER DEFAULT 0,
    viewport_width INTEGER,
    viewport_height INTEGER,
    page_height INTEGER,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(website_id, page_url_hash, heatmap_type, device_type, date_bucket)
);

CREATE INDEX idx_heatmap_data_org ON heatmap_data(organization_id);
CREATE INDEX idx_heatmap_data_page ON heatmap_data(website_id, page_url_hash);
CREATE INDEX idx_heatmap_data_date ON heatmap_data(website_id, date_bucket DESC);
CREATE INDEX idx_heatmap_data_type ON heatmap_data(website_id, heatmap_type);

COMMENT ON TABLE heatmap_data IS 'Aggregated heatmap data for user behavior visualization';
COMMENT ON COLUMN heatmap_data.page_url_hash IS 'SHA-256 hash of page URL for faster lookups';
COMMENT ON COLUMN heatmap_data.data_points IS 'JSON array of aggregated interaction points: [{x, y, count, element}]';

-- ============================================
-- Session Recordings Table
-- ============================================
CREATE TABLE session_recordings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,
    visitor_id VARCHAR(100) NOT NULL,
    session_id VARCHAR(100) NOT NULL,
    started_at TIMESTAMP WITH TIME ZONE NOT NULL,
    ended_at TIMESTAMP WITH TIME ZONE,
    duration_seconds INTEGER,
    page_count INTEGER DEFAULT 1,
    entry_page VARCHAR(2000),
    exit_page VARCHAR(2000),
    device_type VARCHAR(20),
    browser VARCHAR(50),
    os VARCHAR(50),
    country VARCHAR(2),
    city VARCHAR(100),
    converted BOOLEAN DEFAULT FALSE,
    conversion_value DECIMAL(12,2),
    frustration_score INTEGER DEFAULT 0,
    is_starred BOOLEAN DEFAULT FALSE,
    tags JSONB DEFAULT '[]',
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_session_recordings_org ON session_recordings(organization_id);
CREATE INDEX idx_session_recordings_website ON session_recordings(website_id);
CREATE INDEX idx_session_recordings_visitor ON session_recordings(visitor_id);
CREATE INDEX idx_session_recordings_started ON session_recordings(website_id, started_at DESC);
CREATE INDEX idx_session_recordings_converted ON session_recordings(website_id, converted);
CREATE INDEX idx_session_recordings_frustrated ON session_recordings(website_id, frustration_score DESC);
CREATE INDEX idx_session_recordings_starred ON session_recordings(website_id, is_starred) WHERE is_starred = TRUE;

COMMENT ON TABLE session_recordings IS 'User session recordings for behavior analysis';
COMMENT ON COLUMN session_recordings.frustration_score IS '0-100 score based on rage clicks, errors, rapid navigation';
COMMENT ON COLUMN session_recordings.tags IS 'JSON array of tags for filtering and organization';

-- ============================================
-- Session Events Table (Compressed Storage)
-- ============================================
CREATE TABLE session_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    recording_id UUID NOT NULL REFERENCES session_recordings(id) ON DELETE CASCADE,
    sequence_number INTEGER NOT NULL,
    timestamp_offset INTEGER NOT NULL,
    event_type VARCHAR(30) NOT NULL, -- dom, scroll, click, resize, input, error
    event_data JSONB NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_session_events_recording ON session_events(recording_id, sequence_number);
CREATE INDEX idx_session_events_type ON session_events(recording_id, event_type);

COMMENT ON TABLE session_events IS 'Individual events within a session recording';
COMMENT ON COLUMN session_events.timestamp_offset IS 'Milliseconds from session start';
COMMENT ON COLUMN session_events.event_data IS 'Compressed event payload with masked sensitive data';

-- ============================================
-- Personalization Rules Table
-- ============================================
CREATE TABLE personalization_rules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    is_enabled BOOLEAN DEFAULT TRUE,
    priority INTEGER DEFAULT 50,
    conditions JSONB NOT NULL DEFAULT '[]',
    target_pages JSONB DEFAULT '["*"]',
    changes JSONB NOT NULL DEFAULT '[]',
    start_date TIMESTAMP WITH TIME ZONE,
    end_date TIMESTAMP WITH TIME ZONE,
    impressions INTEGER DEFAULT 0,
    conversions INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by UUID REFERENCES users(id) ON DELETE SET NULL
);

CREATE INDEX idx_personalization_rules_org ON personalization_rules(organization_id);
CREATE INDEX idx_personalization_rules_website ON personalization_rules(website_id);
CREATE INDEX idx_personalization_rules_enabled ON personalization_rules(website_id, is_enabled);
CREATE INDEX idx_personalization_rules_priority ON personalization_rules(website_id, priority DESC);

CREATE TRIGGER update_personalization_rules_timestamp
    BEFORE UPDATE ON personalization_rules
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE personalization_rules IS 'Dynamic content personalization rules';
COMMENT ON COLUMN personalization_rules.conditions IS 'JSON array of conditions: [{type, operator, value}]';
COMMENT ON COLUMN personalization_rules.priority IS 'Higher priority rules are evaluated first';

-- ============================================
-- Personalization Segments Table
-- ============================================
CREATE TABLE personalization_segments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    segment_type VARCHAR(30) NOT NULL, -- behavioral, demographic, source, custom
    conditions JSONB NOT NULL DEFAULT '[]',
    estimated_size INTEGER,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_personalization_segments_org ON personalization_segments(organization_id);
CREATE INDEX idx_personalization_segments_type ON personalization_segments(organization_id, segment_type);

CREATE TRIGGER update_personalization_segments_timestamp
    BEFORE UPDATE ON personalization_segments
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE personalization_segments IS 'Visitor segments for targeting personalization';
COMMENT ON COLUMN personalization_segments.estimated_size IS 'Estimated percentage of traffic matching this segment';

-- ============================================
-- Form Analytics Table
-- ============================================
CREATE TABLE form_analytics (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,
    form_id VARCHAR(255) NOT NULL,
    page_url VARCHAR(2000),
    date_bucket DATE NOT NULL,
    total_views INTEGER DEFAULT 0,
    total_starts INTEGER DEFAULT 0,
    total_submissions INTEGER DEFAULT 0,
    total_abandons INTEGER DEFAULT 0,
    avg_time_to_complete INTEGER,
    field_analytics JSONB DEFAULT '[]',
    drop_off_points JSONB DEFAULT '[]',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(website_id, form_id, date_bucket)
);

CREATE INDEX idx_form_analytics_org ON form_analytics(organization_id);
CREATE INDEX idx_form_analytics_website ON form_analytics(website_id);
CREATE INDEX idx_form_analytics_form ON form_analytics(website_id, form_id);
CREATE INDEX idx_form_analytics_date ON form_analytics(website_id, date_bucket DESC);

COMMENT ON TABLE form_analytics IS 'Aggregated form performance analytics';
COMMENT ON COLUMN form_analytics.field_analytics IS 'Per-field metrics: [{name, type, interactionRate, avgTime, errorRate, dropOffRate}]';
COMMENT ON COLUMN form_analytics.drop_off_points IS 'Field-level abandonment: [{afterField, percentage}]';

-- ============================================
-- CRO Recommendations Table
-- ============================================
CREATE TABLE cro_recommendations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,
    page_url VARCHAR(2000),
    recommendation_type VARCHAR(50) NOT NULL, -- cta, form, layout, copy, speed
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    evidence TEXT,
    suggested_changes JSONB,
    expected_impact VARCHAR(20), -- low, medium, high
    effort_level VARCHAR(20), -- low, medium, high
    priority INTEGER DEFAULT 50,
    status VARCHAR(30) DEFAULT 'pending', -- pending, testing, implemented, dismissed
    related_experiment_id UUID REFERENCES experiments(id) ON DELETE SET NULL,
    generated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    actioned_at TIMESTAMP WITH TIME ZONE,
    actioned_by UUID REFERENCES users(id) ON DELETE SET NULL,
    dismissed_reason TEXT,
    metadata JSONB DEFAULT '{}'
);

CREATE INDEX idx_cro_recommendations_org ON cro_recommendations(organization_id);
CREATE INDEX idx_cro_recommendations_website ON cro_recommendations(website_id);
CREATE INDEX idx_cro_recommendations_status ON cro_recommendations(website_id, status);
CREATE INDEX idx_cro_recommendations_priority ON cro_recommendations(website_id, priority DESC);
CREATE INDEX idx_cro_recommendations_type ON cro_recommendations(website_id, recommendation_type);

COMMENT ON TABLE cro_recommendations IS 'AI-generated conversion rate optimization recommendations';
COMMENT ON COLUMN cro_recommendations.evidence IS 'Data supporting the recommendation';
COMMENT ON COLUMN cro_recommendations.priority IS '0-100 score based on expected impact and effort';

-- ============================================
-- Visitor Variant Assignments Table (for consistent bucketing)
-- ============================================
CREATE TABLE visitor_variant_assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    experiment_id UUID NOT NULL REFERENCES experiments(id) ON DELETE CASCADE,
    visitor_id VARCHAR(100) NOT NULL,
    variant_id UUID NOT NULL REFERENCES experiment_variants(id) ON DELETE CASCADE,
    assigned_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(experiment_id, visitor_id)
);

CREATE INDEX idx_visitor_assignments_experiment ON visitor_variant_assignments(experiment_id);
CREATE INDEX idx_visitor_assignments_visitor ON visitor_variant_assignments(visitor_id);
CREATE INDEX idx_visitor_assignments_lookup ON visitor_variant_assignments(experiment_id, visitor_id);

COMMENT ON TABLE visitor_variant_assignments IS 'Tracks which variant each visitor is assigned to for consistent experience';

-- ============================================
-- Form Events Table (for detailed form tracking)
-- ============================================
CREATE TABLE form_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,
    form_id VARCHAR(255) NOT NULL,
    visitor_id VARCHAR(100) NOT NULL,
    session_id VARCHAR(100),
    event_type VARCHAR(30) NOT NULL, -- view, start, field_focus, field_blur, field_error, submit, abandon
    field_name VARCHAR(100),
    field_type VARCHAR(50),
    time_spent INTEGER, -- milliseconds on field
    error_message TEXT,
    page_url VARCHAR(2000),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_form_events_org ON form_events(organization_id);
CREATE INDEX idx_form_events_form ON form_events(website_id, form_id);
CREATE INDEX idx_form_events_visitor ON form_events(visitor_id);
CREATE INDEX idx_form_events_type ON form_events(form_id, event_type);
CREATE INDEX idx_form_events_created ON form_events(form_id, created_at);

COMMENT ON TABLE form_events IS 'Granular form interaction events for detailed analytics';

-- ============================================
-- Heatmap Raw Events Table (for aggregation)
-- ============================================
CREATE TABLE heatmap_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,
    page_url VARCHAR(2000) NOT NULL,
    page_url_hash VARCHAR(64) NOT NULL,
    visitor_id VARCHAR(100) NOT NULL,
    session_id VARCHAR(100),
    event_type VARCHAR(30) NOT NULL, -- click, scroll, move
    x_position INTEGER,
    y_position INTEGER,
    viewport_width INTEGER,
    viewport_height INTEGER,
    page_height INTEGER,
    element_selector VARCHAR(500),
    device_type VARCHAR(20) DEFAULT 'desktop',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_heatmap_events_org ON heatmap_events(organization_id);
CREATE INDEX idx_heatmap_events_page ON heatmap_events(website_id, page_url_hash);
CREATE INDEX idx_heatmap_events_created ON heatmap_events(website_id, created_at);
CREATE INDEX idx_heatmap_events_type ON heatmap_events(website_id, event_type);

COMMENT ON TABLE heatmap_events IS 'Raw heatmap events before aggregation';
COMMENT ON COLUMN heatmap_events.page_url_hash IS 'SHA-256 hash for efficient lookups';

-- ============================================
-- Helper function to hash URLs
-- ============================================
CREATE OR REPLACE FUNCTION hash_url(url VARCHAR)
RETURNS VARCHAR(64) AS $$
BEGIN
    RETURN encode(sha256(url::bytea), 'hex');
END;
$$ LANGUAGE plpgsql IMMUTABLE;

COMMENT ON FUNCTION hash_url IS 'Creates SHA-256 hash of URL for efficient indexing';

-- ============================================
-- Function to calculate chi-squared statistic
-- ============================================
CREATE OR REPLACE FUNCTION calculate_chi_squared(
    control_visitors INTEGER,
    control_conversions INTEGER,
    variant_visitors INTEGER,
    variant_conversions INTEGER
) RETURNS DECIMAL AS $$
DECLARE
    total_visitors INTEGER;
    total_conversions INTEGER;
    expected_control_conversions DECIMAL;
    expected_variant_conversions DECIMAL;
    expected_control_non DECIMAL;
    expected_variant_non DECIMAL;
    chi_squared DECIMAL;
BEGIN
    total_visitors := control_visitors + variant_visitors;
    total_conversions := control_conversions + variant_conversions;

    IF total_visitors = 0 OR total_conversions = 0 THEN
        RETURN 0;
    END IF;

    expected_control_conversions := (control_visitors::DECIMAL * total_conversions) / total_visitors;
    expected_variant_conversions := (variant_visitors::DECIMAL * total_conversions) / total_visitors;
    expected_control_non := control_visitors - expected_control_conversions;
    expected_variant_non := variant_visitors - expected_variant_conversions;

    IF expected_control_conversions = 0 OR expected_variant_conversions = 0
       OR expected_control_non = 0 OR expected_variant_non = 0 THEN
        RETURN 0;
    END IF;

    chi_squared :=
        POWER(control_conversions - expected_control_conversions, 2) / expected_control_conversions +
        POWER(variant_conversions - expected_variant_conversions, 2) / expected_variant_conversions +
        POWER((control_visitors - control_conversions) - expected_control_non, 2) / expected_control_non +
        POWER((variant_visitors - variant_conversions) - expected_variant_non, 2) / expected_variant_non;

    RETURN chi_squared;
END;
$$ LANGUAGE plpgsql IMMUTABLE;

COMMENT ON FUNCTION calculate_chi_squared IS 'Calculates chi-squared statistic for A/B test significance';

-- ============================================
-- Function to calculate conversion rate confidence
-- ============================================
CREATE OR REPLACE FUNCTION calculate_confidence(chi_squared DECIMAL)
RETURNS DECIMAL AS $$
BEGIN
    -- Simplified confidence based on chi-squared critical values
    -- 1 degree of freedom: 95% = 3.84, 99% = 6.63
    IF chi_squared >= 10.83 THEN
        RETURN 0.999;
    ELSIF chi_squared >= 6.63 THEN
        RETURN 0.99;
    ELSIF chi_squared >= 3.84 THEN
        RETURN 0.95;
    ELSIF chi_squared >= 2.71 THEN
        RETURN 0.90;
    ELSIF chi_squared >= 1.64 THEN
        RETURN 0.80;
    ELSE
        RETURN chi_squared / 3.84 * 0.95;
    END IF;
END;
$$ LANGUAGE plpgsql IMMUTABLE;

COMMENT ON FUNCTION calculate_confidence IS 'Converts chi-squared to confidence level';
