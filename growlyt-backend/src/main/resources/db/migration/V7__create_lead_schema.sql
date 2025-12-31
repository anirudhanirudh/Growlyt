-- V7: Lead Management & Nurturing Schema
-- MOD-07: Unified lead capture, intelligent scoring, automated email nurturing
-- Author: Growlyt System
-- Date: 2024-12-26

-- ============================================
-- Custom Enum Types for Lead Module
-- ============================================
-- Drop types if they exist (for idempotency in development)
DROP TYPE IF EXISTS lead_status CASCADE;
DROP TYPE IF EXISTS lead_source_type CASCADE;
DROP TYPE IF EXISTS lead_temperature CASCADE;
DROP TYPE IF EXISTS nurture_status CASCADE;
DROP TYPE IF EXISTS step_type CASCADE;
DROP TYPE IF EXISTS email_send_status CASCADE;
DROP TYPE IF EXISTS form_type CASCADE;
DROP TYPE IF EXISTS trigger_type CASCADE;
DROP TYPE IF EXISTS condition_type CASCADE;
DROP TYPE IF EXISTS action_type CASCADE;
DROP TYPE IF EXISTS scoring_category CASCADE;

CREATE TYPE lead_status AS ENUM ('NEW', 'CONTACTED', 'QUALIFIED', 'PROPOSAL', 'NEGOTIATION', 'WON', 'LOST', 'UNQUALIFIED');
CREATE TYPE lead_source_type AS ENUM ('ORGANIC', 'DIRECT', 'REFERRAL', 'PAID', 'SOCIAL', 'EMAIL', 'OTHER');
CREATE TYPE lead_temperature AS ENUM ('HOT', 'WARM', 'COLD');
CREATE TYPE nurture_status AS ENUM ('ACTIVE', 'PAUSED', 'COMPLETED', 'UNSUBSCRIBED', 'EXITED');
CREATE TYPE step_type AS ENUM ('EMAIL', 'WAIT', 'CONDITION', 'ACTION');
CREATE TYPE email_send_status AS ENUM ('PENDING', 'SENT', 'DELIVERED', 'OPENED', 'CLICKED', 'BOUNCED', 'SPAM', 'FAILED');
CREATE TYPE form_type AS ENUM ('CONTACT', 'NEWSLETTER', 'LEAD_MAGNET', 'BOOKING', 'SURVEY', 'CUSTOM');
CREATE TYPE trigger_type AS ENUM ('FORM_SUBMIT', 'MANUAL', 'TAG_ADDED', 'SCORE_THRESHOLD', 'STATUS_CHANGE', 'API');
CREATE TYPE condition_type AS ENUM ('EMAIL_OPENED', 'EMAIL_CLICKED', 'SCORE_ABOVE', 'SCORE_BELOW', 'TAG_EXISTS', 'STATUS_EQUALS', 'CUSTOM');
CREATE TYPE action_type AS ENUM ('ADD_TAG', 'REMOVE_TAG', 'UPDATE_SCORE', 'NOTIFY_USER', 'ASSIGN_TO', 'UPDATE_STATUS', 'WEBHOOK');
CREATE TYPE scoring_category AS ENUM ('DEMOGRAPHIC', 'BEHAVIORAL', 'ENGAGEMENT', 'FIT');

-- ============================================
-- Leads Table
-- ============================================
CREATE TABLE leads (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Contact Info
    email VARCHAR(255) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    phone VARCHAR(50),
    company VARCHAR(255),
    job_title VARCHAR(255),

    -- Location
    city VARCHAR(255),
    state VARCHAR(100),
    country VARCHAR(100),
    timezone VARCHAR(100),

    -- Source Attribution
    source_type lead_source_type DEFAULT 'OTHER',
    source_detail VARCHAR(255),
    source_url TEXT,
    utm_source VARCHAR(255),
    utm_medium VARCHAR(255),
    utm_campaign VARCHAR(255),
    utm_content VARCHAR(255),
    utm_term VARCHAR(255),
    referrer_url TEXT,

    -- First Touch
    first_page_url TEXT,
    first_form_id UUID,
    landing_page_id UUID REFERENCES website_pages(id) ON DELETE SET NULL,

    -- Scoring
    score INTEGER DEFAULT 0,
    temperature lead_temperature DEFAULT 'COLD',
    fit_score INTEGER DEFAULT 0,
    engagement_score INTEGER DEFAULT 0,

    -- Status
    status lead_status DEFAULT 'NEW',
    status_changed_at TIMESTAMP WITH TIME ZONE,

    -- Assignment
    assigned_to UUID REFERENCES users(id) ON DELETE SET NULL,
    assigned_at TIMESTAMP WITH TIME ZONE,

    -- CRM Sync
    crm_id VARCHAR(255),
    crm_type VARCHAR(100),
    last_synced_at TIMESTAMP WITH TIME ZONE,

    -- Nurturing
    nurture_sequence_id UUID,
    nurture_step INTEGER,
    nurture_status nurture_status,
    nurture_enrolled_at TIMESTAMP WITH TIME ZONE,
    nurture_next_step_at TIMESTAMP WITH TIME ZONE,

    -- Custom Fields
    custom_fields JSONB DEFAULT '{}',
    tags TEXT[] DEFAULT '{}',

    -- Timestamps
    last_activity_at TIMESTAMP WITH TIME ZONE,
    converted_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(organization_id, email)
);

CREATE INDEX idx_leads_org ON leads(organization_id);
CREATE INDEX idx_leads_email ON leads(email);
CREATE INDEX idx_leads_status ON leads(status);
CREATE INDEX idx_leads_score ON leads(score DESC);
CREATE INDEX idx_leads_temperature ON leads(temperature);
CREATE INDEX idx_leads_assigned ON leads(assigned_to);
CREATE INDEX idx_leads_created ON leads(created_at DESC);
CREATE INDEX idx_leads_nurture_sequence ON leads(nurture_sequence_id);
CREATE INDEX idx_leads_nurture_next_step ON leads(nurture_next_step_at) WHERE nurture_status = 'ACTIVE';
CREATE INDEX idx_leads_tags ON leads USING GIN(tags);

CREATE TRIGGER update_leads_updated_at
    BEFORE UPDATE ON leads
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE leads IS 'Lead records with scoring, status, and nurturing information';
COMMENT ON COLUMN leads.temperature IS 'Calculated from score: HOT >= 80, WARM >= 50, COLD < 50';
COMMENT ON COLUMN leads.fit_score IS 'Demographic/firmographic fit score component';
COMMENT ON COLUMN leads.engagement_score IS 'Behavioral engagement score component';

-- ============================================
-- Lead Activities Table
-- ============================================
CREATE TABLE lead_activities (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    lead_id UUID NOT NULL REFERENCES leads(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Activity Info
    activity_type VARCHAR(100) NOT NULL,
    activity_data JSONB DEFAULT '{}',

    -- Page/Content
    page_url TEXT,
    page_title VARCHAR(500),
    content_id UUID,
    content_type VARCHAR(100),

    -- Session
    session_id VARCHAR(255),
    ip_address INET,
    user_agent TEXT,
    device_type VARCHAR(50),

    -- Score Impact
    score_delta INTEGER DEFAULT 0,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_lead_activities_lead ON lead_activities(lead_id);
CREATE INDEX idx_lead_activities_org ON lead_activities(organization_id);
CREATE INDEX idx_lead_activities_type ON lead_activities(activity_type);
CREATE INDEX idx_lead_activities_created ON lead_activities(created_at DESC);

COMMENT ON TABLE lead_activities IS 'Activity tracking for leads: page views, form submits, email interactions';
COMMENT ON COLUMN lead_activities.activity_type IS 'Activity type: PAGE_VIEW, FORM_SUBMIT, EMAIL_OPEN, EMAIL_CLICK, etc.';

-- ============================================
-- Lead Scoring Rules Table
-- ============================================
CREATE TABLE lead_scoring_rules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID REFERENCES organizations(id) ON DELETE CASCADE,

    -- Rule Info
    name VARCHAR(255) NOT NULL,
    description TEXT,
    category scoring_category NOT NULL,

    -- Conditions
    rule_type VARCHAR(100) NOT NULL,
    conditions JSONB NOT NULL,

    -- Score
    score_delta INTEGER NOT NULL,
    max_occurrences INTEGER,

    -- Status
    is_active BOOLEAN DEFAULT TRUE,
    is_default BOOLEAN DEFAULT FALSE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_scoring_rules_org ON lead_scoring_rules(organization_id);
CREATE INDEX idx_scoring_rules_active ON lead_scoring_rules(is_active) WHERE is_active = TRUE;
CREATE INDEX idx_scoring_rules_type ON lead_scoring_rules(rule_type);

CREATE TRIGGER update_scoring_rules_updated_at
    BEFORE UPDATE ON lead_scoring_rules
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE lead_scoring_rules IS 'Configurable lead scoring rules';
COMMENT ON COLUMN lead_scoring_rules.conditions IS 'JSON conditions: {"field": "page_url", "operator": "contains", "value": "/pricing"}';
COMMENT ON COLUMN lead_scoring_rules.is_default IS 'Default rules have NULL organization_id and are shared across all orgs';

-- Seed default scoring rules (organization_id = NULL means global default)
INSERT INTO lead_scoring_rules (organization_id, name, description, category, rule_type, conditions, score_delta, max_occurrences, is_default) VALUES
    (NULL, 'Pricing page view', 'Lead viewed the pricing page', 'BEHAVIORAL', 'PAGE_VIEW', '{"page_url": {"operator": "contains", "value": "/pricing"}}', 10, 3, TRUE),
    (NULL, 'Contact form submit', 'Lead submitted a contact form', 'BEHAVIORAL', 'FORM_SUBMIT', '{"form_type": {"operator": "equals", "value": "CONTACT"}}', 25, 1, TRUE),
    (NULL, 'Multiple page views', 'Lead viewed 5+ pages in a session', 'ENGAGEMENT', 'SESSION_PAGES', '{"page_count": {"operator": "gte", "value": 5}}', 5, 10, TRUE),
    (NULL, 'Email opened', 'Lead opened a nurture email', 'ENGAGEMENT', 'EMAIL_OPEN', '{}', 3, 20, TRUE),
    (NULL, 'Email link clicked', 'Lead clicked a link in email', 'ENGAGEMENT', 'EMAIL_CLICK', '{}', 5, 20, TRUE),
    (NULL, 'Demo page view', 'Lead viewed the demo or booking page', 'BEHAVIORAL', 'PAGE_VIEW', '{"page_url": {"operator": "contains", "value": "/demo"}}', 15, 2, TRUE),
    (NULL, 'Case study view', 'Lead viewed a case study', 'BEHAVIORAL', 'PAGE_VIEW', '{"page_url": {"operator": "contains", "value": "/case-stud"}}', 8, 5, TRUE),
    (NULL, 'Blog engagement', 'Lead read 3+ blog posts', 'ENGAGEMENT', 'BLOG_VIEWS', '{"blog_count": {"operator": "gte", "value": 3}}', 5, 5, TRUE),
    (NULL, 'Return visitor', 'Lead returned to site within 7 days', 'ENGAGEMENT', 'RETURN_VISIT', '{"within_days": 7}', 5, 10, TRUE),
    (NULL, 'Company size fit', 'Lead company has 10+ employees', 'FIT', 'COMPANY_SIZE', '{"size": {"operator": "gte", "value": 10}}', 10, 1, TRUE);

-- ============================================
-- Capture Forms Table
-- ============================================
CREATE TABLE capture_forms (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID REFERENCES websites(id) ON DELETE SET NULL,

    -- Form Info
    name VARCHAR(255) NOT NULL,
    form_type form_type DEFAULT 'CONTACT',
    description TEXT,

    -- Fields
    fields JSONB NOT NULL DEFAULT '[]',
    submit_button_text VARCHAR(100) DEFAULT 'Submit',

    -- Settings
    settings JSONB DEFAULT '{}',
    styling JSONB DEFAULT '{}',

    -- Lead Magnet
    lead_magnet_id UUID,
    lead_magnet_url TEXT,

    -- Automation
    auto_assign_to UUID REFERENCES users(id) ON DELETE SET NULL,
    nurture_sequence_id UUID,
    tags_to_add TEXT[] DEFAULT '{}',

    -- Notifications
    notify_emails TEXT[] DEFAULT '{}',
    notify_slack_webhook TEXT,

    -- Status
    is_active BOOLEAN DEFAULT TRUE,
    submission_count INTEGER DEFAULT 0,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_capture_forms_org ON capture_forms(organization_id);
CREATE INDEX idx_capture_forms_website ON capture_forms(website_id);
CREATE INDEX idx_capture_forms_active ON capture_forms(is_active) WHERE is_active = TRUE;

CREATE TRIGGER update_capture_forms_updated_at
    BEFORE UPDATE ON capture_forms
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE capture_forms IS 'Lead capture form definitions with field configuration';
COMMENT ON COLUMN capture_forms.fields IS 'JSON array of field definitions with type, label, validation';
COMMENT ON COLUMN capture_forms.settings IS 'Form settings: success_message, redirect_url, show_thank_you';
COMMENT ON COLUMN capture_forms.styling IS 'Custom styling options: theme, colors, border_radius';

-- ============================================
-- Form Submissions Table
-- ============================================
CREATE TABLE form_submissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    form_id UUID NOT NULL REFERENCES capture_forms(id) ON DELETE CASCADE,
    lead_id UUID REFERENCES leads(id) ON DELETE SET NULL,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Submission Data
    data JSONB NOT NULL,

    -- Context
    page_url TEXT,
    referrer_url TEXT,
    ip_address INET,
    user_agent TEXT,

    -- UTM
    utm_source VARCHAR(255),
    utm_medium VARCHAR(255),
    utm_campaign VARCHAR(255),
    utm_content VARCHAR(255),
    utm_term VARCHAR(255),

    -- Processing
    is_processed BOOLEAN DEFAULT FALSE,
    processed_at TIMESTAMP WITH TIME ZONE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_form_submissions_form ON form_submissions(form_id);
CREATE INDEX idx_form_submissions_lead ON form_submissions(lead_id);
CREATE INDEX idx_form_submissions_org ON form_submissions(organization_id);
CREATE INDEX idx_form_submissions_created ON form_submissions(created_at DESC);
CREATE INDEX idx_form_submissions_unprocessed ON form_submissions(is_processed) WHERE is_processed = FALSE;

COMMENT ON TABLE form_submissions IS 'Form submission records with submitted data';

-- ============================================
-- Nurture Sequences Table
-- ============================================
CREATE TABLE nurture_sequences (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Sequence Info
    name VARCHAR(255) NOT NULL,
    description TEXT,
    goal VARCHAR(255),

    -- Targeting
    trigger_type trigger_type NOT NULL DEFAULT 'MANUAL',
    trigger_conditions JSONB DEFAULT '{}',

    -- Settings
    send_window JSONB DEFAULT '{"days": ["monday","tuesday","wednesday","thursday","friday"], "hours": {"start": 9, "end": 17}}',
    timezone VARCHAR(100) DEFAULT 'UTC',
    exit_conditions JSONB DEFAULT '[]',

    -- Email Settings
    from_name VARCHAR(255),
    from_email VARCHAR(255),
    reply_to_email VARCHAR(255),

    -- Status
    is_active BOOLEAN DEFAULT FALSE,
    step_count INTEGER DEFAULT 0,
    enrolled_count INTEGER DEFAULT 0,
    completed_count INTEGER DEFAULT 0,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_nurture_sequences_org ON nurture_sequences(organization_id);
CREATE INDEX idx_nurture_sequences_active ON nurture_sequences(is_active) WHERE is_active = TRUE;
CREATE INDEX idx_nurture_sequences_trigger ON nurture_sequences(trigger_type);

CREATE TRIGGER update_nurture_sequences_updated_at
    BEFORE UPDATE ON nurture_sequences
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE nurture_sequences IS 'Email nurture sequence definitions';
COMMENT ON COLUMN nurture_sequences.send_window IS 'JSON: {"days": ["monday","tuesday"], "hours": {"start": 9, "end": 17}}';
COMMENT ON COLUMN nurture_sequences.exit_conditions IS 'JSON array: [{"type": "STATUS_CHANGE", "value": "WON"}, {"type": "UNSUBSCRIBE"}]';

-- ============================================
-- Nurture Steps Table
-- ============================================
CREATE TABLE nurture_steps (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    sequence_id UUID NOT NULL REFERENCES nurture_sequences(id) ON DELETE CASCADE,

    -- Step Info
    step_number INTEGER NOT NULL,
    step_type step_type NOT NULL,
    name VARCHAR(255),

    -- Delay
    delay_days INTEGER DEFAULT 0,
    delay_hours INTEGER DEFAULT 0,

    -- Email (if EMAIL type)
    email_template_id UUID,
    email_subject VARCHAR(500),
    email_preview_text VARCHAR(255),
    email_content TEXT,

    -- Condition (if CONDITION type)
    condition_type condition_type,
    condition_config JSONB DEFAULT '{}',
    true_next_step INTEGER,
    false_next_step INTEGER,

    -- Action (if ACTION type)
    action_type action_type,
    action_config JSONB DEFAULT '{}',

    -- Status
    is_active BOOLEAN DEFAULT TRUE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(sequence_id, step_number)
);

CREATE INDEX idx_nurture_steps_sequence ON nurture_steps(sequence_id);
CREATE INDEX idx_nurture_steps_type ON nurture_steps(step_type);

CREATE TRIGGER update_nurture_steps_updated_at
    BEFORE UPDATE ON nurture_steps
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE nurture_steps IS 'Steps within a nurture sequence';
COMMENT ON COLUMN nurture_steps.step_type IS 'Step type: EMAIL, WAIT, CONDITION, ACTION';
COMMENT ON COLUMN nurture_steps.condition_config IS 'Condition config: {"step_id": "uuid", "threshold": 80}';
COMMENT ON COLUMN nurture_steps.action_config IS 'Action config: {"tag": "hot-lead", "score_delta": 10}';

-- ============================================
-- Email Templates Table
-- ============================================
CREATE TABLE email_templates (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Template Info
    name VARCHAR(255) NOT NULL,
    subject VARCHAR(500) NOT NULL,
    preview_text VARCHAR(255),

    -- Content
    html_content TEXT NOT NULL,
    text_content TEXT,

    -- Template Type
    template_type VARCHAR(100) DEFAULT 'CUSTOM',

    -- Variables
    available_variables TEXT[] DEFAULT '{first_name,last_name,email,company,job_title,unsubscribe_link,view_in_browser_link,current_year,organization_name}',

    -- Testing
    test_email_sent_to VARCHAR(255),
    test_email_sent_at TIMESTAMP WITH TIME ZONE,

    -- Stats
    send_count INTEGER DEFAULT 0,
    open_count INTEGER DEFAULT 0,
    click_count INTEGER DEFAULT 0,
    open_rate DECIMAL(5,4),
    click_rate DECIMAL(5,4),

    -- Status
    is_active BOOLEAN DEFAULT TRUE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_email_templates_org ON email_templates(organization_id);
CREATE INDEX idx_email_templates_type ON email_templates(template_type);
CREATE INDEX idx_email_templates_active ON email_templates(is_active) WHERE is_active = TRUE;

CREATE TRIGGER update_email_templates_updated_at
    BEFORE UPDATE ON email_templates
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE email_templates IS 'Email templates with variable substitution support';
COMMENT ON COLUMN email_templates.available_variables IS 'List of supported template variables';

-- ============================================
-- Email Sends Table
-- ============================================
CREATE TABLE email_sends (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    lead_id UUID NOT NULL REFERENCES leads(id) ON DELETE CASCADE,
    template_id UUID REFERENCES email_templates(id) ON DELETE SET NULL,
    sequence_id UUID REFERENCES nurture_sequences(id) ON DELETE SET NULL,
    step_id UUID REFERENCES nurture_steps(id) ON DELETE SET NULL,

    -- Email Details
    to_email VARCHAR(255) NOT NULL,
    subject VARCHAR(500) NOT NULL,
    from_email VARCHAR(255),
    from_name VARCHAR(255),
    reply_to VARCHAR(255),

    -- Content (rendered)
    html_content TEXT,
    text_content TEXT,

    -- Status
    status email_send_status DEFAULT 'PENDING',
    scheduled_at TIMESTAMP WITH TIME ZONE,
    sent_at TIMESTAMP WITH TIME ZONE,
    delivered_at TIMESTAMP WITH TIME ZONE,
    opened_at TIMESTAMP WITH TIME ZONE,
    clicked_at TIMESTAMP WITH TIME ZONE,
    bounced_at TIMESTAMP WITH TIME ZONE,
    failed_at TIMESTAMP WITH TIME ZONE,

    -- Tracking
    open_count INTEGER DEFAULT 0,
    click_count INTEGER DEFAULT 0,
    clicked_links JSONB DEFAULT '[]',

    -- Error
    error_message TEXT,
    retry_count INTEGER DEFAULT 0,

    -- Provider
    provider VARCHAR(100),
    provider_id VARCHAR(255),
    provider_response JSONB,

    -- Tracking IDs
    tracking_id UUID DEFAULT gen_random_uuid(),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_email_sends_org ON email_sends(organization_id);
CREATE INDEX idx_email_sends_lead ON email_sends(lead_id);
CREATE INDEX idx_email_sends_template ON email_sends(template_id);
CREATE INDEX idx_email_sends_sequence ON email_sends(sequence_id);
CREATE INDEX idx_email_sends_status ON email_sends(status);
CREATE INDEX idx_email_sends_sent ON email_sends(sent_at DESC);
CREATE INDEX idx_email_sends_scheduled ON email_sends(scheduled_at) WHERE status = 'PENDING';
CREATE INDEX idx_email_sends_tracking ON email_sends(tracking_id);

COMMENT ON TABLE email_sends IS 'Email send records with tracking information';
COMMENT ON COLUMN email_sends.tracking_id IS 'Unique ID for open/click tracking';

-- ============================================
-- Lead Notes Table
-- ============================================
CREATE TABLE lead_notes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    lead_id UUID NOT NULL REFERENCES leads(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,

    content TEXT NOT NULL,
    is_private BOOLEAN DEFAULT FALSE,

    -- Mentions
    mentioned_user_ids UUID[] DEFAULT '{}',

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_lead_notes_lead ON lead_notes(lead_id);
CREATE INDEX idx_lead_notes_org ON lead_notes(organization_id);
CREATE INDEX idx_lead_notes_user ON lead_notes(user_id);
CREATE INDEX idx_lead_notes_created ON lead_notes(created_at DESC);

CREATE TRIGGER update_lead_notes_updated_at
    BEFORE UPDATE ON lead_notes
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE lead_notes IS 'Notes and comments on leads';

-- ============================================
-- Lead Score History (for trend tracking)
-- ============================================
CREATE TABLE lead_score_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    lead_id UUID NOT NULL REFERENCES leads(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Scores
    score INTEGER NOT NULL,
    fit_score INTEGER,
    engagement_score INTEGER,
    temperature lead_temperature,

    -- Change Info
    score_delta INTEGER DEFAULT 0,
    trigger_activity_id UUID REFERENCES lead_activities(id) ON DELETE SET NULL,
    trigger_rule_id UUID REFERENCES lead_scoring_rules(id) ON DELETE SET NULL,

    recorded_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_lead_score_history_lead ON lead_score_history(lead_id);
CREATE INDEX idx_lead_score_history_org ON lead_score_history(organization_id);
CREATE INDEX idx_lead_score_history_recorded ON lead_score_history(recorded_at DESC);

COMMENT ON TABLE lead_score_history IS 'Historical lead score changes for trend analysis';

-- ============================================
-- Nurture Enrollments (for tracking lead progress)
-- ============================================
CREATE TABLE nurture_enrollments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    lead_id UUID NOT NULL REFERENCES leads(id) ON DELETE CASCADE,
    sequence_id UUID NOT NULL REFERENCES nurture_sequences(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Progress
    current_step INTEGER DEFAULT 1,
    status nurture_status DEFAULT 'ACTIVE',

    -- Scheduling
    next_step_at TIMESTAMP WITH TIME ZONE,
    last_step_completed_at TIMESTAMP WITH TIME ZONE,

    -- Stats
    emails_sent INTEGER DEFAULT 0,
    emails_opened INTEGER DEFAULT 0,
    emails_clicked INTEGER DEFAULT 0,

    -- Exit
    exit_reason VARCHAR(255),
    exited_at TIMESTAMP WITH TIME ZONE,

    enrolled_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    completed_at TIMESTAMP WITH TIME ZONE,

    UNIQUE(lead_id, sequence_id)
);

CREATE INDEX idx_nurture_enrollments_lead ON nurture_enrollments(lead_id);
CREATE INDEX idx_nurture_enrollments_sequence ON nurture_enrollments(sequence_id);
CREATE INDEX idx_nurture_enrollments_org ON nurture_enrollments(organization_id);
CREATE INDEX idx_nurture_enrollments_status ON nurture_enrollments(status);
CREATE INDEX idx_nurture_enrollments_next_step ON nurture_enrollments(next_step_at) WHERE status = 'ACTIVE';

COMMENT ON TABLE nurture_enrollments IS 'Lead enrollment and progress in nurture sequences';

-- ============================================
-- Lead Status History (for tracking changes)
-- ============================================
CREATE TABLE lead_status_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    lead_id UUID NOT NULL REFERENCES leads(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    old_status lead_status,
    new_status lead_status NOT NULL,
    changed_by UUID REFERENCES users(id) ON DELETE SET NULL,
    change_reason TEXT,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_lead_status_history_lead ON lead_status_history(lead_id);
CREATE INDEX idx_lead_status_history_created ON lead_status_history(created_at DESC);

COMMENT ON TABLE lead_status_history IS 'Lead status change audit trail';

-- ============================================
-- Add Foreign Key Constraints (deferred due to circular references)
-- ============================================
ALTER TABLE leads
    ADD CONSTRAINT fk_leads_first_form FOREIGN KEY (first_form_id) REFERENCES capture_forms(id) ON DELETE SET NULL,
    ADD CONSTRAINT fk_leads_nurture_sequence FOREIGN KEY (nurture_sequence_id) REFERENCES nurture_sequences(id) ON DELETE SET NULL;

ALTER TABLE capture_forms
    ADD CONSTRAINT fk_capture_forms_nurture_sequence FOREIGN KEY (nurture_sequence_id) REFERENCES nurture_sequences(id) ON DELETE SET NULL;

ALTER TABLE nurture_steps
    ADD CONSTRAINT fk_nurture_steps_email_template FOREIGN KEY (email_template_id) REFERENCES email_templates(id) ON DELETE SET NULL;
