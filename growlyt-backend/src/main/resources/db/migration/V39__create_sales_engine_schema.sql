-- V39__create_sales_engine_schema.sql
-- MOD-21: AI Sales Engine - Database Schema
-- Creates all tables for sales automation, voice agents, and analytics

-- Sales leads (extends base leads)
CREATE TABLE sales_leads (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    base_lead_id UUID REFERENCES leads(id),

    -- Contact Info
    email VARCHAR(255) NOT NULL,
    phone VARCHAR(50),
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    company VARCHAR(255),
    job_title VARCHAR(255),

    -- Validation
    email_validation VARCHAR(50) DEFAULT 'PENDING',
    email_validation_details JSONB DEFAULT '{}',
    phone_validation VARCHAR(50) DEFAULT 'PENDING',
    phone_validation_details JSONB DEFAULT '{}',
    phone_type VARCHAR(50),

    -- Enrichment
    enrichment_status VARCHAR(50) DEFAULT 'PENDING',
    enriched_data JSONB DEFAULT '{}',
    company_size VARCHAR(50),
    company_revenue VARCHAR(100),
    company_industry VARCHAR(100),
    linkedin_url TEXT,
    decision_maker_score INTEGER,

    -- Scoring
    fit_score INTEGER DEFAULT 0,
    intent_score INTEGER DEFAULT 0,
    timing_score INTEGER DEFAULT 0,
    total_score INTEGER DEFAULT 0,
    priority VARCHAR(20) DEFAULT 'COLD',

    -- Conversion Prediction
    conversion_probability DECIMAL(5,4),
    predicted_deal_value DECIMAL(12,2),
    best_contact_time VARCHAR(50),
    best_contact_channel VARCHAR(50),

    -- Status
    status VARCHAR(50) DEFAULT 'NEW',
    status_changed_at TIMESTAMP WITH TIME ZONE,

    -- Outreach Tracking
    call_attempts INTEGER DEFAULT 0,
    email_attempts INTEGER DEFAULT 0,
    sms_attempts INTEGER DEFAULT 0,
    last_contacted_at TIMESTAMP WITH TIME ZONE,
    next_contact_at TIMESTAMP WITH TIME ZONE,

    -- Assignment
    assigned_agent_id UUID,
    assigned_user_id UUID REFERENCES users(id),

    -- Source
    source VARCHAR(100),
    source_details JSONB DEFAULT '{}',

    -- Custom Fields
    custom_fields JSONB DEFAULT '{}',
    tags TEXT[],

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_sales_leads_org ON sales_leads(organization_id);
CREATE INDEX idx_sales_leads_email ON sales_leads(email);
CREATE INDEX idx_sales_leads_status ON sales_leads(status);
CREATE INDEX idx_sales_leads_score ON sales_leads(total_score DESC);
CREATE INDEX idx_sales_leads_priority ON sales_leads(priority);
CREATE INDEX idx_sales_leads_base_lead ON sales_leads(base_lead_id);

-- Voice agents configuration
CREATE TABLE voice_agents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Agent Info
    name VARCHAR(255) NOT NULL,
    description TEXT,
    persona VARCHAR(100),

    -- Voice Settings
    voice_provider VARCHAR(100) NOT NULL,
    voice_id VARCHAR(255) NOT NULL,
    voice_name VARCHAR(255),
    voice_gender VARCHAR(50),
    voice_language VARCHAR(50) DEFAULT 'en-US',
    voice_accent VARCHAR(100),

    -- Speech Settings
    speech_rate DECIMAL(3,2) DEFAULT 1.0,
    pitch DECIMAL(3,2) DEFAULT 1.0,
    emotion VARCHAR(100) DEFAULT 'PROFESSIONAL',

    -- Behavior
    interruption_sensitivity DECIMAL(3,2) DEFAULT 0.5,
    response_delay_ms INTEGER DEFAULT 300,
    filler_words_enabled BOOLEAN DEFAULT TRUE,
    backchannel_enabled BOOLEAN DEFAULT TRUE,
    natural_fillers_enabled BOOLEAN DEFAULT TRUE,
    emotion_control_enabled BOOLEAN DEFAULT TRUE,

    -- Default Script
    default_script_id UUID,

    -- Status
    is_active BOOLEAN DEFAULT TRUE,
    calls_made INTEGER DEFAULT 0,
    meetings_booked INTEGER DEFAULT 0,
    conversion_rate DECIMAL(5,4),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_voice_agents_org ON voice_agents(organization_id);
CREATE INDEX idx_voice_agents_active ON voice_agents(is_active);

-- Sales scripts
CREATE TABLE sales_scripts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Script Info
    name VARCHAR(255) NOT NULL,
    description TEXT,
    script_type VARCHAR(100) NOT NULL,

    -- Script Content
    opening_lines JSONB NOT NULL DEFAULT '[]',
    discovery_questions JSONB DEFAULT '[]',
    value_propositions JSONB DEFAULT '[]',
    objection_handlers JSONB DEFAULT '{}',
    closing_lines JSONB DEFAULT '[]',
    voicemail_script TEXT,

    -- Personalization
    personalization_fields TEXT[],
    industry_variants JSONB DEFAULT '{}',

    -- Performance
    use_count INTEGER DEFAULT 0,
    avg_call_duration_seconds INTEGER,
    meeting_conversion_rate DECIMAL(5,4),

    -- Status
    is_active BOOLEAN DEFAULT TRUE,
    is_default BOOLEAN DEFAULT FALSE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_sales_scripts_org ON sales_scripts(organization_id);
CREATE INDEX idx_sales_scripts_type ON sales_scripts(script_type);
CREATE INDEX idx_sales_scripts_default ON sales_scripts(is_default);

-- Add foreign key for default_script_id
ALTER TABLE voice_agents ADD CONSTRAINT fk_voice_agents_default_script FOREIGN KEY (default_script_id) REFERENCES sales_scripts(id);

-- Voice calls
CREATE TABLE voice_calls (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    sales_lead_id UUID NOT NULL REFERENCES sales_leads(id) ON DELETE CASCADE,

    -- Call Info
    agent_id UUID REFERENCES voice_agents(id),
    script_id UUID REFERENCES sales_scripts(id),

    -- Phone Numbers
    from_number VARCHAR(50) NOT NULL,
    to_number VARCHAR(50) NOT NULL,

    -- Timing
    scheduled_at TIMESTAMP WITH TIME ZONE,
    started_at TIMESTAMP WITH TIME ZONE,
    answered_at TIMESTAMP WITH TIME ZONE,
    ended_at TIMESTAMP WITH TIME ZONE,
    duration_seconds INTEGER,

    -- Status
    status VARCHAR(50) DEFAULT 'QUEUED',
    outcome VARCHAR(50),
    outcome_details JSONB DEFAULT '{}',

    -- Recording
    recording_url TEXT,
    recording_duration_seconds INTEGER,

    -- Transcription
    transcript TEXT,
    transcript_segments JSONB DEFAULT '[]',

    -- Analysis
    sentiment_score DECIMAL(3,2),
    talk_ratio DECIMAL(3,2),
    objections_raised JSONB DEFAULT '[]',
    key_moments JSONB DEFAULT '[]',
    qualification_score INTEGER,

    -- Meeting Info (if booked)
    meeting_id UUID,
    meeting_scheduled_at TIMESTAMP WITH TIME ZONE,

    -- Provider Info
    provider VARCHAR(100),
    provider_call_id VARCHAR(255),
    provider_cost DECIMAL(10,4),

    -- Compliance
    recording_consent_given BOOLEAN,
    dnc_requested BOOLEAN DEFAULT FALSE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_voice_calls_org ON voice_calls(organization_id);
CREATE INDEX idx_voice_calls_lead ON voice_calls(sales_lead_id);
CREATE INDEX idx_voice_calls_status ON voice_calls(status);
CREATE INDEX idx_voice_calls_outcome ON voice_calls(outcome);
CREATE INDEX idx_voice_calls_date ON voice_calls(started_at);
CREATE INDEX idx_voice_calls_agent ON voice_calls(agent_id);

-- Email sequences
CREATE TABLE email_sequences (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Sequence Info
    name VARCHAR(255) NOT NULL,
    description TEXT,
    sequence_type VARCHAR(100) DEFAULT 'COLD_OUTREACH',

    -- Steps (stored as JSONB array)
    steps JSONB NOT NULL DEFAULT '[]',

    -- Settings
    send_window JSONB DEFAULT '{}',
    timezone VARCHAR(100) DEFAULT 'America/New_York',
    stop_on_reply BOOLEAN DEFAULT TRUE,
    stop_on_meeting_booked BOOLEAN DEFAULT TRUE,

    -- Status
    is_active BOOLEAN DEFAULT TRUE,

    -- Performance
    enrollments_count INTEGER DEFAULT 0,
    emails_sent INTEGER DEFAULT 0,
    open_rate DECIMAL(5,4),
    reply_rate DECIMAL(5,4),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_email_sequences_org ON email_sequences(organization_id);

-- Email outreach
CREATE TABLE email_outreach (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    sales_lead_id UUID NOT NULL REFERENCES sales_leads(id) ON DELETE CASCADE,

    -- Email Info
    sequence_id UUID REFERENCES email_sequences(id),
    step_number INTEGER,

    -- Content
    from_email VARCHAR(255) NOT NULL,
    from_name VARCHAR(255),
    to_email VARCHAR(255) NOT NULL,
    subject VARCHAR(500) NOT NULL,
    body_html TEXT NOT NULL,
    body_text TEXT,

    -- Personalization
    personalization_data JSONB DEFAULT '{}',

    -- Timing
    scheduled_at TIMESTAMP WITH TIME ZONE,
    sent_at TIMESTAMP WITH TIME ZONE,

    -- Status
    status VARCHAR(50) DEFAULT 'QUEUED',

    -- Tracking
    delivered_at TIMESTAMP WITH TIME ZONE,
    opened_at TIMESTAMP WITH TIME ZONE,
    open_count INTEGER DEFAULT 0,
    clicked_at TIMESTAMP WITH TIME ZONE,
    click_count INTEGER DEFAULT 0,
    clicked_links JSONB DEFAULT '[]',
    replied_at TIMESTAMP WITH TIME ZONE,
    reply_sentiment VARCHAR(50),

    -- Provider
    provider VARCHAR(100),
    provider_message_id VARCHAR(255),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_email_outreach_org ON email_outreach(organization_id);
CREATE INDEX idx_email_outreach_lead ON email_outreach(sales_lead_id);
CREATE INDEX idx_email_outreach_status ON email_outreach(status);
CREATE INDEX idx_email_outreach_sequence ON email_outreach(sequence_id);

-- SMS outreach
CREATE TABLE sms_outreach (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    sales_lead_id UUID NOT NULL REFERENCES sales_leads(id) ON DELETE CASCADE,

    -- SMS Info
    from_number VARCHAR(50) NOT NULL,
    to_number VARCHAR(50) NOT NULL,
    message TEXT NOT NULL,

    -- Timing
    scheduled_at TIMESTAMP WITH TIME ZONE,
    sent_at TIMESTAMP WITH TIME ZONE,

    -- Status
    status VARCHAR(50) DEFAULT 'QUEUED',
    delivered_at TIMESTAMP WITH TIME ZONE,

    -- Provider
    provider VARCHAR(100),
    provider_message_id VARCHAR(255),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_sms_outreach_org ON sms_outreach(organization_id);
CREATE INDEX idx_sms_outreach_lead ON sms_outreach(sales_lead_id);

-- Meetings
CREATE TABLE sales_meetings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    sales_lead_id UUID NOT NULL REFERENCES sales_leads(id),

    -- Meeting Info
    title VARCHAR(500) NOT NULL,
    meeting_type VARCHAR(100),
    description TEXT,

    -- Timing
    scheduled_at TIMESTAMP WITH TIME ZONE NOT NULL,
    duration_minutes INTEGER DEFAULT 30,
    timezone VARCHAR(100),

    -- Location
    location_type VARCHAR(50),
    meeting_url TEXT,
    phone_number VARCHAR(50),
    address TEXT,

    -- Participants
    host_user_id UUID REFERENCES users(id),
    host_email VARCHAR(255),
    attendee_email VARCHAR(255),
    attendee_name VARCHAR(255),

    -- Calendar Integration
    calendar_event_id VARCHAR(255),
    calendar_provider VARCHAR(100),

    -- Status
    status VARCHAR(50) DEFAULT 'SCHEDULED',
    confirmed_at TIMESTAMP WITH TIME ZONE,
    cancelled_at TIMESTAMP WITH TIME ZONE,
    cancellation_reason TEXT,

    -- Reminders
    reminder_sent_24h BOOLEAN DEFAULT FALSE,
    reminder_sent_1h BOOLEAN DEFAULT FALSE,

    -- Outcome
    attended BOOLEAN,
    outcome VARCHAR(100),
    notes TEXT,
    next_steps TEXT,

    -- Booked By
    booked_by VARCHAR(100),
    source_call_id UUID REFERENCES voice_calls(id),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_sales_meetings_org ON sales_meetings(organization_id);
CREATE INDEX idx_sales_meetings_lead ON sales_meetings(sales_lead_id);
CREATE INDEX idx_sales_meetings_date ON sales_meetings(scheduled_at);
CREATE INDEX idx_sales_meetings_status ON sales_meetings(status);

-- Add foreign key for meeting_id in voice_calls
ALTER TABLE voice_calls ADD CONSTRAINT fk_voice_calls_meeting FOREIGN KEY (meeting_id) REFERENCES sales_meetings(id);

-- Compliance (DNC, consent)
CREATE TABLE sales_compliance (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Contact Info
    phone VARCHAR(50),
    email VARCHAR(255),

    -- DNC Status
    dnc_phone BOOLEAN DEFAULT FALSE,
    dnc_phone_added_at TIMESTAMP WITH TIME ZONE,
    dnc_phone_source VARCHAR(100),

    dnc_email BOOLEAN DEFAULT FALSE,
    dnc_email_added_at TIMESTAMP WITH TIME ZONE,
    dnc_email_source VARCHAR(100),

    -- Consent
    call_consent BOOLEAN,
    call_consent_at TIMESTAMP WITH TIME ZONE,
    sms_consent BOOLEAN,
    sms_consent_at TIMESTAMP WITH TIME ZONE,
    email_consent BOOLEAN,
    email_consent_at TIMESTAMP WITH TIME ZONE,

    -- TCPA
    tcpa_consent BOOLEAN,
    tcpa_consent_text TEXT,
    tcpa_consent_at TIMESTAMP WITH TIME ZONE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_compliance_org ON sales_compliance(organization_id);
CREATE INDEX idx_compliance_phone ON sales_compliance(phone);
CREATE INDEX idx_compliance_email ON sales_compliance(email);
CREATE UNIQUE INDEX idx_compliance_org_phone ON sales_compliance(organization_id, phone) WHERE phone IS NOT NULL;
CREATE UNIQUE INDEX idx_compliance_org_email ON sales_compliance(organization_id, email) WHERE email IS NOT NULL;

-- Call queue
CREATE TABLE call_queue (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    sales_lead_id UUID NOT NULL REFERENCES sales_leads(id),

    -- Queue Info
    priority INTEGER DEFAULT 0,
    scheduled_at TIMESTAMP WITH TIME ZONE,

    -- Configuration
    agent_id UUID REFERENCES voice_agents(id),
    script_id UUID REFERENCES sales_scripts(id),
    max_attempts INTEGER DEFAULT 3,
    attempt_number INTEGER DEFAULT 0,

    -- Status
    status VARCHAR(50) DEFAULT 'PENDING',
    last_attempt_at TIMESTAMP WITH TIME ZONE,
    next_attempt_at TIMESTAMP WITH TIME ZONE,

    -- Result
    result_call_id UUID REFERENCES voice_calls(id),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_call_queue_org ON call_queue(organization_id);
CREATE INDEX idx_call_queue_status ON call_queue(status);
CREATE INDEX idx_call_queue_scheduled ON call_queue(scheduled_at);
CREATE INDEX idx_call_queue_priority ON call_queue(priority DESC);

-- Sales analytics daily
CREATE TABLE sales_analytics_daily (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    date DATE NOT NULL,

    -- Lead Metrics
    leads_imported INTEGER DEFAULT 0,
    leads_validated INTEGER DEFAULT 0,
    leads_enriched INTEGER DEFAULT 0,

    -- Call Metrics
    calls_made INTEGER DEFAULT 0,
    calls_answered INTEGER DEFAULT 0,
    calls_duration_seconds INTEGER DEFAULT 0,
    voicemails_left INTEGER DEFAULT 0,

    -- Email Metrics
    emails_sent INTEGER DEFAULT 0,
    emails_opened INTEGER DEFAULT 0,
    emails_clicked INTEGER DEFAULT 0,
    emails_replied INTEGER DEFAULT 0,

    -- SMS Metrics
    sms_sent INTEGER DEFAULT 0,
    sms_delivered INTEGER DEFAULT 0,

    -- Meeting Metrics
    meetings_booked INTEGER DEFAULT 0,
    meetings_held INTEGER DEFAULT 0,
    meetings_no_show INTEGER DEFAULT 0,

    -- Conversion
    opportunities_created INTEGER DEFAULT 0,
    deals_won INTEGER DEFAULT 0,
    revenue_generated DECIMAL(12,2) DEFAULT 0,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(organization_id, date)
);

CREATE INDEX idx_sales_analytics_org ON sales_analytics_daily(organization_id);
CREATE INDEX idx_sales_analytics_date ON sales_analytics_daily(date);

-- AI Provider configuration for sales (shared with video module)
CREATE TABLE sales_ai_providers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Provider Info
    provider_code VARCHAR(100) NOT NULL,
    provider_type VARCHAR(100) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,

    -- Configuration
    tier VARCHAR(50) DEFAULT 'LOCAL_DEV',
    api_key_encrypted TEXT,
    api_url TEXT,
    model_id VARCHAR(255),
    config JSONB DEFAULT '{}',

    -- Status
    is_active BOOLEAN DEFAULT TRUE,
    is_default BOOLEAN DEFAULT FALSE,

    -- Quality & Performance
    quality_score INTEGER,
    latency_ms INTEGER,
    cost_per_unit DECIMAL(10,6),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(organization_id, provider_code, provider_type)
);

CREATE INDEX idx_sales_providers_org ON sales_ai_providers(organization_id);
CREATE INDEX idx_sales_providers_type ON sales_ai_providers(provider_type);
CREATE INDEX idx_sales_providers_default ON sales_ai_providers(is_default);

-- Lead import tracking
CREATE TABLE lead_imports (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Import Info
    file_name VARCHAR(500),
    file_url TEXT,
    source VARCHAR(100) NOT NULL,

    -- Mapping
    column_mapping JSONB DEFAULT '{}',
    options JSONB DEFAULT '{}',

    -- Progress
    status VARCHAR(50) DEFAULT 'PENDING',
    total_rows INTEGER DEFAULT 0,
    processed_rows INTEGER DEFAULT 0,
    valid_rows INTEGER DEFAULT 0,
    invalid_rows INTEGER DEFAULT 0,
    duplicate_rows INTEGER DEFAULT 0,

    -- Errors
    errors JSONB DEFAULT '[]',

    -- Timing
    started_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_lead_imports_org ON lead_imports(organization_id);
CREATE INDEX idx_lead_imports_status ON lead_imports(status);

-- Voicemail drops
CREATE TABLE voicemail_drops (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    voice_call_id UUID NOT NULL REFERENCES voice_calls(id) ON DELETE CASCADE,

    -- Content
    script_text TEXT NOT NULL,
    audio_url TEXT,
    duration_seconds INTEGER,

    -- Status
    status VARCHAR(50) DEFAULT 'PENDING',
    dropped_at TIMESTAMP WITH TIME ZONE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_voicemail_drops_org ON voicemail_drops(organization_id);
CREATE INDEX idx_voicemail_drops_call ON voicemail_drops(voice_call_id);

-- Insert default provider configurations
INSERT INTO sales_ai_providers (organization_id, provider_code, provider_type, name, description, tier, is_active, is_default, quality_score, latency_ms)
SELECT id, 'CHATTERBOX', 'TTS', 'Chatterbox TTS', '95/100 quality - beats ElevenLabs in blind tests. 5-second voice cloning. Mac M3 Pro optimized.', 'LOCAL_DEV', true, true, 95, 150
FROM organizations
ON CONFLICT DO NOTHING;

INSERT INTO sales_ai_providers (organization_id, provider_code, provider_type, name, description, tier, is_active, is_default, quality_score, latency_ms)
SELECT id, 'ORPHEUS', 'TTS', 'Orpheus TTS', '93/100 quality - lowest latency (~100ms). Best for real-time conversations. Streaming support.', 'LOCAL_DEV', true, false, 93, 100
FROM organizations
ON CONFLICT DO NOTHING;

INSERT INTO sales_ai_providers (organization_id, provider_code, provider_type, name, description, tier, is_active, is_default, quality_score, latency_ms)
SELECT id, 'WHISPER_MLX', 'STT', 'Whisper MLX', 'Apple Silicon optimized speech recognition. 95% accuracy. Real-time transcription.', 'LOCAL_DEV', true, true, 95, 100
FROM organizations
ON CONFLICT DO NOTHING;

INSERT INTO sales_ai_providers (organization_id, provider_code, provider_type, name, description, tier, is_active, is_default, quality_score, latency_ms)
SELECT id, 'GROQ', 'CONVERSATION', 'Groq LLM', 'FREE 30 req/min using Llama 3.2 70B. Excellent for sales conversations.', 'FREE', true, true, 92, 100
FROM organizations
ON CONFLICT DO NOTHING;

INSERT INTO sales_ai_providers (organization_id, provider_code, provider_type, name, description, tier, is_active, is_default, quality_score, latency_ms)
SELECT id, 'TWILIO', 'TELEPHONY', 'Twilio', 'Industry standard telephony provider. $0.01/min calls.', 'PAY_PER_USE', true, true, 99, 50
FROM organizations
ON CONFLICT DO NOTHING;
