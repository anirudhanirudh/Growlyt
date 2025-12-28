-- V13: Multi-Channel Content Distribution Schema
-- MOD-11: Social media automation, email marketing integration, newsletter builder, content syndication
-- Author: Growlyt System
-- Date: 2024-12-28

-- ============================================
-- Social Media Accounts Table
-- ============================================
CREATE TABLE social_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    platform VARCHAR(30) NOT NULL, -- linkedin, twitter, facebook, instagram
    account_type VARCHAR(30) NOT NULL, -- personal, page, business
    account_id VARCHAR(255) NOT NULL, -- platform's account ID
    account_name VARCHAR(255),
    account_handle VARCHAR(255),
    profile_image_url VARCHAR(500),
    access_token TEXT NOT NULL, -- encrypted (AES-256)
    refresh_token TEXT, -- encrypted (AES-256)
    token_expires_at TIMESTAMP WITH TIME ZONE,
    scopes JSONB DEFAULT '[]',
    is_active BOOLEAN DEFAULT TRUE,
    last_sync_at TIMESTAMP WITH TIME ZONE,
    follower_count INTEGER,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    connected_by UUID REFERENCES users(id) ON DELETE SET NULL,
    UNIQUE(organization_id, platform, account_id)
);

CREATE INDEX idx_social_accounts_org ON social_accounts(organization_id);
CREATE INDEX idx_social_accounts_platform ON social_accounts(organization_id, platform);
CREATE INDEX idx_social_accounts_active ON social_accounts(organization_id, is_active);
CREATE INDEX idx_social_accounts_token_expiry ON social_accounts(token_expires_at) WHERE is_active = TRUE;

CREATE TRIGGER update_social_accounts_timestamp
    BEFORE UPDATE ON social_accounts
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE social_accounts IS 'Connected social media accounts with OAuth tokens';
COMMENT ON COLUMN social_accounts.platform IS 'linkedin, twitter, facebook, instagram';
COMMENT ON COLUMN social_accounts.account_type IS 'personal, page, business';
COMMENT ON COLUMN social_accounts.access_token IS 'AES-256 encrypted OAuth access token';
COMMENT ON COLUMN social_accounts.refresh_token IS 'AES-256 encrypted OAuth refresh token';

-- ============================================
-- Social Media Posts Table
-- ============================================
CREATE TABLE social_posts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    social_account_id UUID NOT NULL REFERENCES social_accounts(id) ON DELETE CASCADE,
    source_article_id UUID REFERENCES articles(id) ON DELETE SET NULL,
    platform VARCHAR(30) NOT NULL,
    post_type VARCHAR(30) DEFAULT 'text', -- text, image, video, carousel, link
    content TEXT NOT NULL,
    media_urls JSONB DEFAULT '[]',
    link_url VARCHAR(2000),
    link_preview JSONB, -- {title, description, image}
    hashtags JSONB DEFAULT '[]',
    mentions JSONB DEFAULT '[]',
    status VARCHAR(30) DEFAULT 'draft', -- draft, scheduled, publishing, published, failed
    scheduled_at TIMESTAMP WITH TIME ZONE,
    published_at TIMESTAMP WITH TIME ZONE,
    platform_post_id VARCHAR(255),
    platform_url VARCHAR(500),
    failure_reason TEXT,
    retry_count INTEGER DEFAULT 0,
    is_ai_generated BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by UUID REFERENCES users(id) ON DELETE SET NULL
);

CREATE INDEX idx_social_posts_org ON social_posts(organization_id);
CREATE INDEX idx_social_posts_account ON social_posts(social_account_id);
CREATE INDEX idx_social_posts_status ON social_posts(organization_id, status);
CREATE INDEX idx_social_posts_scheduled ON social_posts(scheduled_at) WHERE status = 'scheduled';
CREATE INDEX idx_social_posts_article ON social_posts(source_article_id);
CREATE INDEX idx_social_posts_platform ON social_posts(organization_id, platform);
CREATE INDEX idx_social_posts_published ON social_posts(organization_id, published_at DESC);

CREATE TRIGGER update_social_posts_timestamp
    BEFORE UPDATE ON social_posts
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE social_posts IS 'Social media posts - scheduled and published';
COMMENT ON COLUMN social_posts.post_type IS 'text, image, video, carousel, link';
COMMENT ON COLUMN social_posts.status IS 'draft, scheduled, publishing, published, failed';
COMMENT ON COLUMN social_posts.retry_count IS 'Number of publishing retry attempts (max 3)';

-- ============================================
-- Social Post Analytics Table
-- ============================================
CREATE TABLE social_analytics (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    social_post_id UUID NOT NULL REFERENCES social_posts(id) ON DELETE CASCADE,
    snapshot_date DATE NOT NULL,
    impressions INTEGER DEFAULT 0,
    reach INTEGER DEFAULT 0,
    engagements INTEGER DEFAULT 0,
    likes INTEGER DEFAULT 0,
    comments INTEGER DEFAULT 0,
    shares INTEGER DEFAULT 0,
    clicks INTEGER DEFAULT 0,
    video_views INTEGER DEFAULT 0,
    engagement_rate DECIMAL(5,4),
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(social_post_id, snapshot_date)
);

CREATE INDEX idx_social_analytics_post ON social_analytics(social_post_id);
CREATE INDEX idx_social_analytics_date ON social_analytics(social_post_id, snapshot_date DESC);

COMMENT ON TABLE social_analytics IS 'Per-post performance metrics from social platforms';
COMMENT ON COLUMN social_analytics.engagement_rate IS 'Engagements / Impressions ratio';

-- ============================================
-- Repurposed Content Suggestions Table
-- ============================================
CREATE TABLE repurposed_content (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    source_article_id UUID NOT NULL REFERENCES articles(id) ON DELETE CASCADE,
    content_type VARCHAR(30) NOT NULL, -- twitter_thread, linkedin_post, instagram_caption, quote_graphic, video_script, newsletter_section
    platform VARCHAR(30), -- target platform
    title VARCHAR(255),
    content TEXT NOT NULL,
    thread_parts JSONB DEFAULT '[]', -- for Twitter threads
    media_suggestions JSONB DEFAULT '[]',
    hashtag_suggestions JSONB DEFAULT '[]',
    status VARCHAR(30) DEFAULT 'suggested', -- suggested, approved, scheduled, published, dismissed
    social_post_id UUID REFERENCES social_posts(id) ON DELETE SET NULL,
    generated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    approved_at TIMESTAMP WITH TIME ZONE,
    dismissed_at TIMESTAMP WITH TIME ZONE,
    dismissed_reason TEXT,
    metadata JSONB DEFAULT '{}'
);

CREATE INDEX idx_repurposed_content_org ON repurposed_content(organization_id);
CREATE INDEX idx_repurposed_content_article ON repurposed_content(source_article_id);
CREATE INDEX idx_repurposed_content_status ON repurposed_content(organization_id, status);
CREATE INDEX idx_repurposed_content_type ON repurposed_content(organization_id, content_type);
CREATE INDEX idx_repurposed_content_platform ON repurposed_content(organization_id, platform);

COMMENT ON TABLE repurposed_content IS 'AI-generated content suggestions derived from blog posts';
COMMENT ON COLUMN repurposed_content.content_type IS 'twitter_thread, linkedin_post, instagram_caption, quote_graphic, video_script, newsletter_section';
COMMENT ON COLUMN repurposed_content.status IS 'suggested, approved, scheduled, published, dismissed';
COMMENT ON COLUMN repurposed_content.thread_parts IS 'For Twitter threads - array of tweet content parts';

-- ============================================
-- Email Marketing Integrations Table
-- ============================================
CREATE TABLE email_integrations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    platform VARCHAR(50) NOT NULL, -- mailchimp, convertkit, activecampaign, klaviyo, growlyt_native
    api_key TEXT, -- encrypted (AES-256)
    api_secret TEXT, -- encrypted (AES-256)
    account_id VARCHAR(255),
    account_name VARCHAR(255),
    server_prefix VARCHAR(50), -- for Mailchimp (e.g., us14)
    is_active BOOLEAN DEFAULT TRUE,
    lists_synced JSONB DEFAULT '[]', -- available lists [{id, name, memberCount}]
    default_list_id VARCHAR(255),
    last_sync_at TIMESTAMP WITH TIME ZONE,
    sync_status VARCHAR(30) DEFAULT 'pending', -- pending, syncing, synced, error
    sync_error TEXT,
    webhook_url VARCHAR(500),
    webhook_secret TEXT,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    connected_by UUID REFERENCES users(id) ON DELETE SET NULL,
    UNIQUE(organization_id, platform)
);

CREATE INDEX idx_email_integrations_org ON email_integrations(organization_id);
CREATE INDEX idx_email_integrations_platform ON email_integrations(platform);
CREATE INDEX idx_email_integrations_active ON email_integrations(organization_id, is_active);

CREATE TRIGGER update_email_integrations_timestamp
    BEFORE UPDATE ON email_integrations
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE email_integrations IS 'Email marketing platform integrations';
COMMENT ON COLUMN email_integrations.platform IS 'mailchimp, convertkit, activecampaign, klaviyo, growlyt_native';
COMMENT ON COLUMN email_integrations.api_key IS 'AES-256 encrypted API key';
COMMENT ON COLUMN email_integrations.lists_synced IS 'Available mailing lists from the platform';

-- ============================================
-- Newsletters Table
-- ============================================
CREATE TABLE newsletters (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    email_integration_id UUID REFERENCES email_integrations(id) ON DELETE SET NULL,
    name VARCHAR(255) NOT NULL,
    subject VARCHAR(255) NOT NULL,
    preview_text VARCHAR(255),
    from_name VARCHAR(100),
    from_email VARCHAR(255),
    reply_to VARCHAR(255),
    template_id VARCHAR(255), -- platform template ID
    content_html TEXT,
    content_json JSONB, -- structured content blocks
    included_articles JSONB DEFAULT '[]', -- article IDs included
    status VARCHAR(30) DEFAULT 'draft', -- draft, scheduled, sending, sent, failed
    scheduled_at TIMESTAMP WITH TIME ZONE,
    sent_at TIMESTAMP WITH TIME ZONE,
    recipient_list_id VARCHAR(255),
    recipient_segment_id VARCHAR(255),
    recipient_count INTEGER,
    test_sent_at TIMESTAMP WITH TIME ZONE,
    test_recipients JSONB DEFAULT '[]',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by UUID REFERENCES users(id) ON DELETE SET NULL
);

CREATE INDEX idx_newsletters_org ON newsletters(organization_id);
CREATE INDEX idx_newsletters_status ON newsletters(organization_id, status);
CREATE INDEX idx_newsletters_scheduled ON newsletters(scheduled_at) WHERE status = 'scheduled';
CREATE INDEX idx_newsletters_sent ON newsletters(organization_id, sent_at DESC);
CREATE INDEX idx_newsletters_integration ON newsletters(email_integration_id);

CREATE TRIGGER update_newsletters_timestamp
    BEFORE UPDATE ON newsletters
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE newsletters IS 'Email newsletters with block-based content';
COMMENT ON COLUMN newsletters.content_json IS 'Block-based content structure: [{type, content, settings}]';
COMMENT ON COLUMN newsletters.status IS 'draft, scheduled, sending, sent, failed';

-- ============================================
-- Newsletter Sends Table (Analytics)
-- ============================================
CREATE TABLE newsletter_sends (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    newsletter_id UUID NOT NULL REFERENCES newsletters(id) ON DELETE CASCADE,
    platform_campaign_id VARCHAR(255),
    sent_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    recipient_count INTEGER,
    delivered INTEGER DEFAULT 0,
    bounced INTEGER DEFAULT 0,
    opened INTEGER DEFAULT 0,
    unique_opens INTEGER DEFAULT 0,
    clicked INTEGER DEFAULT 0,
    unique_clicks INTEGER DEFAULT 0,
    unsubscribed INTEGER DEFAULT 0,
    spam_reports INTEGER DEFAULT 0,
    open_rate DECIMAL(5,4),
    click_rate DECIMAL(5,4),
    click_to_open_rate DECIMAL(5,4),
    bounce_rate DECIMAL(5,4),
    unsubscribe_rate DECIMAL(5,4),
    link_clicks JSONB DEFAULT '[]', -- [{url, clicks}]
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_newsletter_sends_newsletter ON newsletter_sends(newsletter_id);
CREATE INDEX idx_newsletter_sends_date ON newsletter_sends(sent_at DESC);
CREATE INDEX idx_newsletter_sends_campaign ON newsletter_sends(platform_campaign_id);

CREATE TRIGGER update_newsletter_sends_timestamp
    BEFORE UPDATE ON newsletter_sends
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE newsletter_sends IS 'Newsletter send history with delivery and engagement analytics';
COMMENT ON COLUMN newsletter_sends.click_to_open_rate IS 'Clicks / Opens ratio';

-- ============================================
-- Syndication Channels Table (Reference Data)
-- ============================================
CREATE TABLE syndication_channels (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL,
    channel_type VARCHAR(30) NOT NULL, -- medium, linkedin_articles, industry_pub, podcast, haro
    domain VARCHAR(255),
    description TEXT,
    requirements TEXT,
    submission_method VARCHAR(30), -- api, manual, email, pitch
    typical_response_days INTEGER,
    domain_authority INTEGER, -- 0-100
    is_active BOOLEAN DEFAULT TRUE,
    supports_canonical BOOLEAN DEFAULT TRUE,
    api_endpoint VARCHAR(500),
    logo_url VARCHAR(500),
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_syndication_channels_type ON syndication_channels(channel_type);
CREATE INDEX idx_syndication_channels_active ON syndication_channels(is_active) WHERE is_active = TRUE;

COMMENT ON TABLE syndication_channels IS 'Available syndication destinations (Medium, LinkedIn Articles, etc.)';
COMMENT ON COLUMN syndication_channels.channel_type IS 'medium, linkedin_articles, industry_pub, podcast, haro';
COMMENT ON COLUMN syndication_channels.submission_method IS 'api, manual, email, pitch';

-- ============================================
-- Syndication Submissions Table
-- ============================================
CREATE TABLE syndication_submissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    channel_id UUID NOT NULL REFERENCES syndication_channels(id) ON DELETE CASCADE,
    article_id UUID NOT NULL REFERENCES articles(id) ON DELETE CASCADE,
    submission_type VARCHAR(30), -- republish, pitch, response
    title VARCHAR(255),
    content TEXT,
    pitch_text TEXT,
    canonical_url VARCHAR(500),
    status VARCHAR(30) DEFAULT 'draft', -- draft, submitted, pending, accepted, rejected, published
    submitted_at TIMESTAMP WITH TIME ZONE,
    response_received_at TIMESTAMP WITH TIME ZONE,
    published_at TIMESTAMP WITH TIME ZONE,
    published_url VARCHAR(500),
    platform_content_id VARCHAR(255),
    notes TEXT,
    rejection_reason TEXT,
    traffic_generated INTEGER DEFAULT 0,
    backlinks_gained INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by UUID REFERENCES users(id) ON DELETE SET NULL
);

CREATE INDEX idx_syndication_submissions_org ON syndication_submissions(organization_id);
CREATE INDEX idx_syndication_submissions_channel ON syndication_submissions(channel_id);
CREATE INDEX idx_syndication_submissions_article ON syndication_submissions(article_id);
CREATE INDEX idx_syndication_submissions_status ON syndication_submissions(organization_id, status);
CREATE INDEX idx_syndication_submissions_date ON syndication_submissions(organization_id, submitted_at DESC);

CREATE TRIGGER update_syndication_submissions_timestamp
    BEFORE UPDATE ON syndication_submissions
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE syndication_submissions IS 'Content syndication submissions tracking';
COMMENT ON COLUMN syndication_submissions.submission_type IS 'republish, pitch, response (for HARO)';
COMMENT ON COLUMN syndication_submissions.status IS 'draft, submitted, pending, accepted, rejected, published';

-- ============================================
-- Posting Time Insights Table
-- ============================================
CREATE TABLE posting_time_insights (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    social_account_id UUID NOT NULL REFERENCES social_accounts(id) ON DELETE CASCADE,
    day_of_week INTEGER NOT NULL, -- 0-6 (Sunday-Saturday)
    hour_of_day INTEGER NOT NULL, -- 0-23
    engagement_score DECIMAL(5,2), -- calculated score based on historical performance
    sample_size INTEGER DEFAULT 0, -- number of posts analyzed
    avg_impressions INTEGER DEFAULT 0,
    avg_engagements INTEGER DEFAULT 0,
    avg_engagement_rate DECIMAL(5,4),
    last_calculated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(social_account_id, day_of_week, hour_of_day)
);

CREATE INDEX idx_posting_time_insights_account ON posting_time_insights(social_account_id);
CREATE INDEX idx_posting_time_insights_score ON posting_time_insights(social_account_id, engagement_score DESC);

COMMENT ON TABLE posting_time_insights IS 'Optimal posting times learned from historical performance';
COMMENT ON COLUMN posting_time_insights.day_of_week IS '0=Sunday, 1=Monday, ..., 6=Saturday';
COMMENT ON COLUMN posting_time_insights.hour_of_day IS '0-23 in UTC';
COMMENT ON COLUMN posting_time_insights.engagement_score IS 'Calculated score 0-100';

-- ============================================
-- Insert Default Syndication Channels
-- ============================================
INSERT INTO syndication_channels (name, channel_type, domain, description, submission_method, typical_response_days, domain_authority, supports_canonical) VALUES
('Medium', 'medium', 'medium.com', 'Popular blogging platform with built-in audience', 'api', 0, 96, TRUE),
('LinkedIn Articles', 'linkedin_articles', 'linkedin.com', 'Professional articles on LinkedIn', 'api', 0, 98, TRUE),
('Dev.to', 'industry_pub', 'dev.to', 'Developer community blog platform', 'api', 0, 91, TRUE),
('Hashnode', 'industry_pub', 'hashnode.com', 'Developer blogging platform', 'api', 0, 85, TRUE),
('HARO', 'haro', 'helpareporter.com', 'Help A Reporter Out - journalist queries', 'email', 1, 90, FALSE),
('SourceBottle', 'haro', 'sourcebottle.com', 'Similar to HARO - PR opportunities', 'email', 1, 65, FALSE),
('Qwoted', 'haro', 'qwoted.com', 'Expert sourcing platform', 'email', 1, 70, FALSE),
('Business Insider', 'industry_pub', 'businessinsider.com', 'Business news and analysis', 'pitch', 14, 94, FALSE),
('Forbes', 'industry_pub', 'forbes.com', 'Business and finance publication', 'pitch', 14, 95, FALSE),
('Entrepreneur', 'industry_pub', 'entrepreneur.com', 'Entrepreneurship and small business', 'pitch', 7, 93, FALSE),
('Inc.', 'industry_pub', 'inc.com', 'Business magazine for entrepreneurs', 'pitch', 7, 93, FALSE),
('HubSpot Blog', 'industry_pub', 'blog.hubspot.com', 'Marketing and sales blog', 'pitch', 14, 93, FALSE),
('Moz Blog', 'industry_pub', 'moz.com/blog', 'SEO and inbound marketing', 'pitch', 14, 91, FALSE),
('Search Engine Journal', 'industry_pub', 'searchenginejournal.com', 'SEO and digital marketing news', 'pitch', 7, 92, FALSE),
('Marketing Land', 'industry_pub', 'martech.org', 'Marketing technology news', 'pitch', 7, 90, FALSE);
