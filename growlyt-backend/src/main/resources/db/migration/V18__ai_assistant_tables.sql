-- V15: AI Marketing Assistant Schema
-- MOD-13: Chat-based AI assistant with function calling, context memory, and proactive suggestions
-- Author: Growlyt System
-- Date: 2024-12-29

-- ============================================
-- Conversation Threads
-- ============================================
CREATE TABLE assistant_conversations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(255),
    summary TEXT,
    message_count INTEGER DEFAULT 0,
    last_message_at TIMESTAMP WITH TIME ZONE,
    is_pinned BOOLEAN DEFAULT FALSE,
    is_starred BOOLEAN DEFAULT FALSE,
    status VARCHAR(30) DEFAULT 'active', -- active, archived, deleted
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_assistant_conversations_org ON assistant_conversations(organization_id);
CREATE INDEX idx_assistant_conversations_user ON assistant_conversations(user_id);
CREATE INDEX idx_assistant_conversations_recent ON assistant_conversations(user_id, last_message_at DESC);
CREATE INDEX idx_assistant_conversations_status ON assistant_conversations(user_id, status);
CREATE INDEX idx_assistant_conversations_starred ON assistant_conversations(user_id, is_starred) WHERE is_starred = TRUE;

CREATE TRIGGER update_assistant_conversations_timestamp
    BEFORE UPDATE ON assistant_conversations
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE assistant_conversations IS 'AI assistant chat conversation threads';
COMMENT ON COLUMN assistant_conversations.status IS 'Conversation status: active, archived, deleted';

-- ============================================
-- Individual Messages
-- ============================================
CREATE TABLE assistant_messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    conversation_id UUID NOT NULL REFERENCES assistant_conversations(id) ON DELETE CASCADE,
    role VARCHAR(20) NOT NULL, -- user, assistant, system
    content TEXT NOT NULL,
    content_type VARCHAR(30) DEFAULT 'text', -- text, chart, table, action_request, action_result
    metadata JSONB DEFAULT '{}', -- charts, tables, action details
    tokens_used INTEGER,
    model_used VARCHAR(100),
    response_time_ms INTEGER,
    is_streaming_complete BOOLEAN DEFAULT TRUE,
    parent_message_id UUID REFERENCES assistant_messages(id),
    feedback_rating INTEGER, -- 1-5
    feedback_type VARCHAR(30), -- helpful, not_helpful, incorrect
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_assistant_messages_conversation ON assistant_messages(conversation_id);
CREATE INDEX idx_assistant_messages_created ON assistant_messages(conversation_id, created_at);
CREATE INDEX idx_assistant_messages_role ON assistant_messages(conversation_id, role);

COMMENT ON TABLE assistant_messages IS 'Individual messages in assistant conversations';
COMMENT ON COLUMN assistant_messages.role IS 'Message role: user, assistant, or system';
COMMENT ON COLUMN assistant_messages.content_type IS 'Content type: text, chart, table, action_request, action_result';
COMMENT ON COLUMN assistant_messages.metadata IS 'Rich content data: charts, tables, suggested actions';

-- ============================================
-- Actions Requested/Executed by Assistant
-- ============================================
CREATE TABLE assistant_actions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    conversation_id UUID NOT NULL REFERENCES assistant_conversations(id) ON DELETE CASCADE,
    message_id UUID REFERENCES assistant_messages(id),
    action_type VARCHAR(100) NOT NULL, -- get_analytics, create_content, schedule_post, run_report, etc.
    action_name VARCHAR(255) NOT NULL,
    action_description TEXT NOT NULL,
    parameters JSONB NOT NULL DEFAULT '{}',
    risk_level VARCHAR(20) DEFAULT 'low', -- low, medium, high
    requires_confirmation BOOLEAN DEFAULT FALSE,
    status VARCHAR(30) DEFAULT 'pending', -- pending, confirmed, executing, completed, failed, cancelled
    result JSONB,
    error_message TEXT,
    confirmed_by UUID REFERENCES users(id),
    confirmed_at TIMESTAMP WITH TIME ZONE,
    executed_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    execution_time_ms INTEGER,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_assistant_actions_org ON assistant_actions(organization_id);
CREATE INDEX idx_assistant_actions_conversation ON assistant_actions(conversation_id);
CREATE INDEX idx_assistant_actions_status ON assistant_actions(status);
CREATE INDEX idx_assistant_actions_pending ON assistant_actions(conversation_id, status) WHERE status = 'pending';
CREATE INDEX idx_assistant_actions_type ON assistant_actions(action_type);

COMMENT ON TABLE assistant_actions IS 'Actions requested or executed by the AI assistant';
COMMENT ON COLUMN assistant_actions.risk_level IS 'Action risk level: low (auto), medium (confirm), high (confirm+reason)';
COMMENT ON COLUMN assistant_actions.status IS 'Action status: pending, confirmed, executing, completed, failed, cancelled';

-- ============================================
-- User Context Memory
-- ============================================
CREATE TABLE assistant_context (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    context_type VARCHAR(50) NOT NULL, -- business_info, preference, decision, outcome
    context_key VARCHAR(255) NOT NULL,
    context_value TEXT NOT NULL,
    confidence DECIMAL(3,2) DEFAULT 1.0, -- 0.00-1.00
    source VARCHAR(50) NOT NULL, -- user_stated, inferred, feedback
    related_conversation_id UUID REFERENCES assistant_conversations(id) ON DELETE SET NULL,
    expires_at TIMESTAMP WITH TIME ZONE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(organization_id, context_type, context_key)
);

CREATE INDEX idx_assistant_context_org ON assistant_context(organization_id);
CREATE INDEX idx_assistant_context_type ON assistant_context(organization_id, context_type);
CREATE INDEX idx_assistant_context_active ON assistant_context(organization_id, is_active) WHERE is_active = TRUE;
CREATE INDEX idx_assistant_context_expires ON assistant_context(expires_at) WHERE expires_at IS NOT NULL;

CREATE TRIGGER update_assistant_context_timestamp
    BEFORE UPDATE ON assistant_context
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE assistant_context IS 'Business context memory learned over time';
COMMENT ON COLUMN assistant_context.context_type IS 'Context type: business_info, preference, decision, outcome';
COMMENT ON COLUMN assistant_context.source IS 'How context was obtained: user_stated, inferred, feedback';
COMMENT ON COLUMN assistant_context.confidence IS 'Confidence score from 0.00 to 1.00';

-- ============================================
-- User Preferences for Assistant Behavior
-- ============================================
CREATE TABLE assistant_preferences (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    response_style VARCHAR(30) DEFAULT 'balanced', -- concise, balanced, detailed
    tone VARCHAR(30) DEFAULT 'professional', -- casual, professional, formal
    auto_confirm_low_risk BOOLEAN DEFAULT FALSE,
    show_reasoning BOOLEAN DEFAULT TRUE,
    show_token_usage BOOLEAN DEFAULT FALSE,
    preferred_metrics JSONB DEFAULT '[]', -- ["organic_traffic", "keyword_rankings", "leads"]
    notification_triggers JSONB DEFAULT '[]', -- ["ranking_change", "competitor_activity", "goal_progress"]
    default_date_range VARCHAR(30) DEFAULT 'last_30_days',
    language VARCHAR(10) DEFAULT 'en',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(user_id, organization_id)
);

CREATE INDEX idx_assistant_preferences_user ON assistant_preferences(user_id);
CREATE INDEX idx_assistant_preferences_org ON assistant_preferences(organization_id);

CREATE TRIGGER update_assistant_preferences_timestamp
    BEFORE UPDATE ON assistant_preferences
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE assistant_preferences IS 'User preferences for AI assistant behavior';
COMMENT ON COLUMN assistant_preferences.response_style IS 'Response verbosity: concise, balanced, detailed';
COMMENT ON COLUMN assistant_preferences.tone IS 'Response tone: casual, professional, formal';

-- ============================================
-- Feedback for Learning
-- ============================================
CREATE TABLE assistant_feedback (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    conversation_id UUID REFERENCES assistant_conversations(id) ON DELETE SET NULL,
    message_id UUID REFERENCES assistant_messages(id) ON DELETE SET NULL,
    feedback_type VARCHAR(30) NOT NULL, -- helpful, not_helpful, incorrect, suggestion
    rating INTEGER CHECK (rating >= 1 AND rating <= 5),
    comment TEXT,
    correction TEXT,
    context_updates JSONB DEFAULT '[]', -- Context updates based on feedback
    is_processed BOOLEAN DEFAULT FALSE,
    processed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_assistant_feedback_org ON assistant_feedback(organization_id);
CREATE INDEX idx_assistant_feedback_user ON assistant_feedback(user_id);
CREATE INDEX idx_assistant_feedback_conversation ON assistant_feedback(conversation_id);
CREATE INDEX idx_assistant_feedback_message ON assistant_feedback(message_id);
CREATE INDEX idx_assistant_feedback_type ON assistant_feedback(feedback_type);
CREATE INDEX idx_assistant_feedback_unprocessed ON assistant_feedback(is_processed) WHERE is_processed = FALSE;

COMMENT ON TABLE assistant_feedback IS 'User feedback for AI learning and improvement';
COMMENT ON COLUMN assistant_feedback.feedback_type IS 'Feedback type: helpful, not_helpful, incorrect, suggestion';
COMMENT ON COLUMN assistant_feedback.correction IS 'User correction if response was incorrect';

-- ============================================
-- Proactive Suggestions Queue
-- ============================================
CREATE TABLE assistant_suggestions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    suggestion_type VARCHAR(50) NOT NULL, -- insight, recommendation, alert, reminder
    category VARCHAR(50) NOT NULL, -- seo, content, leads, traffic, competitor
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    priority INTEGER DEFAULT 50 CHECK (priority >= 0 AND priority <= 100),
    trigger_type VARCHAR(100), -- ranking_change, competitor_activity, traffic_anomaly, etc.
    trigger_data JSONB DEFAULT '{}',
    suggested_actions JSONB DEFAULT '[]', -- [{label, action, params}]
    status VARCHAR(30) DEFAULT 'pending', -- pending, shown, acted, dismissed
    shown_at TIMESTAMP WITH TIME ZONE,
    acted_at TIMESTAMP WITH TIME ZONE,
    dismissed_at TIMESTAMP WITH TIME ZONE,
    dismissed_by UUID REFERENCES users(id),
    expires_at TIMESTAMP WITH TIME ZONE,
    related_entity_type VARCHAR(50),
    related_entity_id UUID,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_assistant_suggestions_org ON assistant_suggestions(organization_id);
CREATE INDEX idx_assistant_suggestions_status ON assistant_suggestions(organization_id, status);
CREATE INDEX idx_assistant_suggestions_pending ON assistant_suggestions(organization_id, status, priority DESC) WHERE status = 'pending';
CREATE INDEX idx_assistant_suggestions_type ON assistant_suggestions(suggestion_type);
CREATE INDEX idx_assistant_suggestions_category ON assistant_suggestions(category);
CREATE INDEX idx_assistant_suggestions_expires ON assistant_suggestions(expires_at) WHERE status = 'pending';

COMMENT ON TABLE assistant_suggestions IS 'Proactive AI suggestions queue';
COMMENT ON COLUMN assistant_suggestions.suggestion_type IS 'Type: insight, recommendation, alert, reminder';
COMMENT ON COLUMN assistant_suggestions.priority IS 'Priority score 0-100, higher = more important';
COMMENT ON COLUMN assistant_suggestions.status IS 'Status: pending, shown, acted, dismissed';

-- ============================================
-- Token Usage Tracking
-- ============================================
CREATE TABLE assistant_token_usage (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    usage_date DATE NOT NULL,
    model VARCHAR(100) NOT NULL,
    input_tokens INTEGER DEFAULT 0,
    output_tokens INTEGER DEFAULT 0,
    total_tokens INTEGER DEFAULT 0,
    message_count INTEGER DEFAULT 0,
    estimated_cost_usd DECIMAL(10,6) DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(organization_id, user_id, usage_date, model)
);

CREATE INDEX idx_assistant_token_usage_org ON assistant_token_usage(organization_id);
CREATE INDEX idx_assistant_token_usage_user ON assistant_token_usage(user_id);
CREATE INDEX idx_assistant_token_usage_date ON assistant_token_usage(organization_id, usage_date DESC);

CREATE TRIGGER update_assistant_token_usage_timestamp
    BEFORE UPDATE ON assistant_token_usage
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE assistant_token_usage IS 'Daily token usage tracking per user and model';

-- ============================================
-- Rate Limit Tracking
-- ============================================
CREATE TABLE assistant_rate_limits (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    window_start TIMESTAMP WITH TIME ZONE NOT NULL,
    window_end TIMESTAMP WITH TIME ZONE NOT NULL,
    message_count INTEGER DEFAULT 0,
    limit_max INTEGER DEFAULT 100,
    is_exceeded BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_assistant_rate_limits_org ON assistant_rate_limits(organization_id);
CREATE INDEX idx_assistant_rate_limits_user ON assistant_rate_limits(user_id);
CREATE INDEX idx_assistant_rate_limits_window ON assistant_rate_limits(user_id, window_start, window_end);

CREATE TRIGGER update_assistant_rate_limits_timestamp
    BEFORE UPDATE ON assistant_rate_limits
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE assistant_rate_limits IS 'Rate limiting tracking for AI assistant usage';

-- ============================================
-- Function to Update Conversation Stats
-- ============================================
CREATE OR REPLACE FUNCTION update_conversation_stats()
RETURNS TRIGGER AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        UPDATE assistant_conversations
        SET
            message_count = message_count + 1,
            last_message_at = NEW.created_at,
            updated_at = NOW()
        WHERE id = NEW.conversation_id;
    ELSIF TG_OP = 'DELETE' THEN
        UPDATE assistant_conversations
        SET
            message_count = GREATEST(message_count - 1, 0),
            updated_at = NOW()
        WHERE id = OLD.conversation_id;
    END IF;
    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_update_conversation_stats
    AFTER INSERT OR DELETE ON assistant_messages
    FOR EACH ROW EXECUTE FUNCTION update_conversation_stats();

-- ============================================
-- Function to Auto-Generate Conversation Title
-- ============================================
CREATE OR REPLACE FUNCTION generate_conversation_title()
RETURNS TRIGGER AS $$
DECLARE
    first_message TEXT;
    title_text VARCHAR(255);
BEGIN
    -- Only update title if it's null and this is the first user message
    IF NEW.role = 'user' THEN
        SELECT title INTO title_text
        FROM assistant_conversations
        WHERE id = NEW.conversation_id;

        IF title_text IS NULL THEN
            -- Use first 100 chars of first message as title
            title_text := LEFT(NEW.content, 100);
            IF LENGTH(NEW.content) > 100 THEN
                title_text := title_text || '...';
            END IF;

            UPDATE assistant_conversations
            SET title = title_text, updated_at = NOW()
            WHERE id = NEW.conversation_id;
        END IF;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_generate_conversation_title
    AFTER INSERT ON assistant_messages
    FOR EACH ROW EXECUTE FUNCTION generate_conversation_title();

-- ============================================
-- Cleanup Function for Expired Data
-- ============================================
CREATE OR REPLACE FUNCTION cleanup_assistant_expired_data()
RETURNS INTEGER AS $$
DECLARE
    deleted_count INTEGER := 0;
    temp_count INTEGER;
BEGIN
    -- Delete expired context entries
    DELETE FROM assistant_context
    WHERE expires_at IS NOT NULL AND expires_at < NOW();
    GET DIAGNOSTICS temp_count = ROW_COUNT;
    deleted_count := deleted_count + temp_count;

    -- Delete expired pending suggestions (7 days)
    DELETE FROM assistant_suggestions
    WHERE status = 'pending'
      AND (expires_at < NOW() OR created_at < NOW() - INTERVAL '7 days');
    GET DIAGNOSTICS temp_count = ROW_COUNT;
    deleted_count := deleted_count + temp_count;

    -- Delete old rate limit records (older than 24 hours)
    DELETE FROM assistant_rate_limits
    WHERE window_end < NOW() - INTERVAL '24 hours';
    GET DIAGNOSTICS temp_count = ROW_COUNT;
    deleted_count := deleted_count + temp_count;

    RETURN deleted_count;
END;
$$ LANGUAGE plpgsql;

COMMENT ON FUNCTION cleanup_assistant_expired_data IS 'Cleanup expired assistant data - run periodically';
