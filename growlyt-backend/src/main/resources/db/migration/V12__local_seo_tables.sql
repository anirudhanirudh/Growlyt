-- V12: Local SEO Mastery Schema
-- MOD-10: Comprehensive local SEO tools including GBP management, review management, citation building, and local content strategy
-- Author: Growlyt System
-- Date: 2024-12-28

-- ============================================
-- Google Business Profile (GBP) Profiles Table
-- ============================================
CREATE TABLE gbp_profiles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    location_id UUID, -- for multi-location businesses
    google_account_id VARCHAR(255),
    google_location_id VARCHAR(255),
    business_name VARCHAR(255) NOT NULL,
    category_primary VARCHAR(255),
    categories_secondary JSONB DEFAULT '[]',
    address JSONB NOT NULL DEFAULT '{}', -- {street, city, state, zip, country}
    phone VARCHAR(50),
    website VARCHAR(500),
    description TEXT,
    short_description VARCHAR(750),
    hours JSONB DEFAULT '{}', -- {monday: {open: "09:00", close: "17:00"}, ...}
    special_hours JSONB DEFAULT '[]',
    attributes JSONB DEFAULT '{}', -- business attributes
    services JSONB DEFAULT '[]',
    products JSONB DEFAULT '[]',
    photos JSONB DEFAULT '[]', -- [{url, type, isPrimary}]
    logo_url VARCHAR(500),
    cover_url VARCHAR(500),
    verification_status VARCHAR(30) DEFAULT 'pending', -- pending, verified, suspended
    last_synced_at TIMESTAMP WITH TIME ZONE,
    optimization_score INTEGER DEFAULT 0, -- 0-100
    optimization_issues JSONB DEFAULT '[]', -- [{field, issue, recommendation}]
    google_access_token TEXT,
    google_refresh_token TEXT,
    google_token_expires_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_gbp_profiles_org ON gbp_profiles(organization_id);
CREATE INDEX idx_gbp_profiles_location ON gbp_profiles(location_id);
CREATE INDEX idx_gbp_profiles_verification ON gbp_profiles(organization_id, verification_status);

CREATE TRIGGER update_gbp_profiles_timestamp
    BEFORE UPDATE ON gbp_profiles
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE gbp_profiles IS 'Google Business Profile data for local SEO management';
COMMENT ON COLUMN gbp_profiles.optimization_score IS '0-100 score based on profile completeness';
COMMENT ON COLUMN gbp_profiles.verification_status IS 'pending, verified, or suspended';

-- ============================================
-- GBP Posts Table (offers, updates, events)
-- ============================================
CREATE TABLE gbp_posts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    gbp_profile_id UUID NOT NULL REFERENCES gbp_profiles(id) ON DELETE CASCADE,
    google_post_id VARCHAR(255),
    post_type VARCHAR(30) NOT NULL, -- update, offer, event, product
    title VARCHAR(255),
    content TEXT NOT NULL,
    cta_type VARCHAR(30), -- learn_more, book, order, shop, sign_up, call
    cta_url VARCHAR(500),
    media_url VARCHAR(500),
    media_type VARCHAR(30), -- image, video
    event_start_date TIMESTAMP WITH TIME ZONE,
    event_end_date TIMESTAMP WITH TIME ZONE,
    offer_code VARCHAR(100),
    offer_terms TEXT,
    status VARCHAR(30) DEFAULT 'draft', -- draft, scheduled, published, expired, failed
    scheduled_at TIMESTAMP WITH TIME ZONE,
    published_at TIMESTAMP WITH TIME ZONE,
    expires_at TIMESTAMP WITH TIME ZONE,
    views INTEGER DEFAULT 0,
    clicks INTEGER DEFAULT 0,
    error_message TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by UUID REFERENCES users(id) ON DELETE SET NULL
);

CREATE INDEX idx_gbp_posts_profile ON gbp_posts(gbp_profile_id);
CREATE INDEX idx_gbp_posts_status ON gbp_posts(gbp_profile_id, status);
CREATE INDEX idx_gbp_posts_scheduled ON gbp_posts(scheduled_at) WHERE status = 'scheduled';
CREATE INDEX idx_gbp_posts_type ON gbp_posts(gbp_profile_id, post_type);

CREATE TRIGGER update_gbp_posts_timestamp
    BEFORE UPDATE ON gbp_posts
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE gbp_posts IS 'Google Business Profile posts (updates, offers, events)';
COMMENT ON COLUMN gbp_posts.post_type IS 'update, offer, event, or product';
COMMENT ON COLUMN gbp_posts.cta_type IS 'Call-to-action type: learn_more, book, order, shop, sign_up, call';

-- ============================================
-- GBP Q&A Table
-- ============================================
CREATE TABLE gbp_qa (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    gbp_profile_id UUID NOT NULL REFERENCES gbp_profiles(id) ON DELETE CASCADE,
    google_qa_id VARCHAR(255),
    question TEXT NOT NULL,
    question_author VARCHAR(255),
    question_date TIMESTAMP WITH TIME ZONE,
    answer TEXT,
    answer_author VARCHAR(255),
    answer_date TIMESTAMP WITH TIME ZONE,
    is_owner_answer BOOLEAN DEFAULT FALSE,
    upvotes INTEGER DEFAULT 0,
    status VARCHAR(30) DEFAULT 'unanswered', -- unanswered, answered, flagged
    suggested_answer TEXT,
    suggested_answer_generated_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_gbp_qa_profile ON gbp_qa(gbp_profile_id);
CREATE INDEX idx_gbp_qa_status ON gbp_qa(gbp_profile_id, status);
CREATE INDEX idx_gbp_qa_unanswered ON gbp_qa(gbp_profile_id, status) WHERE status = 'unanswered';

CREATE TRIGGER update_gbp_qa_timestamp
    BEFORE UPDATE ON gbp_qa
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE gbp_qa IS 'Questions and answers from Google Business Profile';
COMMENT ON COLUMN gbp_qa.is_owner_answer IS 'Whether the answer was provided by the business owner';

-- ============================================
-- Reviews Table (all platforms)
-- ============================================
CREATE TABLE reviews (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    gbp_profile_id UUID REFERENCES gbp_profiles(id) ON DELETE SET NULL,
    platform VARCHAR(50) NOT NULL, -- google, yelp, facebook, tripadvisor, trustpilot, industry_specific
    platform_review_id VARCHAR(255),
    reviewer_name VARCHAR(255),
    reviewer_avatar_url VARCHAR(500),
    reviewer_profile_url VARCHAR(500),
    rating DECIMAL(2,1) NOT NULL, -- 1.0 to 5.0
    review_text TEXT,
    review_date TIMESTAMP WITH TIME ZONE,
    photos JSONB DEFAULT '[]',
    response_text TEXT,
    response_date TIMESTAMP WITH TIME ZONE,
    response_author VARCHAR(255),
    sentiment VARCHAR(20), -- positive, neutral, negative
    sentiment_score DECIMAL(4,3), -- -1.000 to 1.000
    keywords JSONB DEFAULT '[]', -- extracted topics
    is_featured BOOLEAN DEFAULT FALSE,
    is_flagged BOOLEAN DEFAULT FALSE,
    flag_reason VARCHAR(255),
    status VARCHAR(30) DEFAULT 'new', -- new, read, responded, ignored
    response_drafted BOOLEAN DEFAULT FALSE,
    drafted_response TEXT,
    drafted_response_tone VARCHAR(30),
    drafted_response_generated_at TIMESTAMP WITH TIME ZONE,
    needs_attention BOOLEAN DEFAULT FALSE,
    attention_reason VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_reviews_org ON reviews(organization_id);
CREATE INDEX idx_reviews_gbp ON reviews(gbp_profile_id);
CREATE INDEX idx_reviews_platform ON reviews(organization_id, platform);
CREATE INDEX idx_reviews_rating ON reviews(organization_id, rating);
CREATE INDEX idx_reviews_status ON reviews(organization_id, status);
CREATE INDEX idx_reviews_date ON reviews(organization_id, review_date DESC);
CREATE INDEX idx_reviews_sentiment ON reviews(organization_id, sentiment);
CREATE INDEX idx_reviews_attention ON reviews(organization_id, needs_attention) WHERE needs_attention = TRUE;
CREATE INDEX idx_reviews_platform_id ON reviews(platform, platform_review_id);

CREATE TRIGGER update_reviews_timestamp
    BEFORE UPDATE ON reviews
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE reviews IS 'Reviews aggregated from multiple platforms (Google, Yelp, Facebook, etc.)';
COMMENT ON COLUMN reviews.sentiment IS 'AI-determined sentiment: positive, neutral, negative';
COMMENT ON COLUMN reviews.sentiment_score IS 'Sentiment score from -1.0 (negative) to 1.0 (positive)';

-- ============================================
-- Review Responses History Table
-- ============================================
CREATE TABLE review_responses (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    review_id UUID NOT NULL REFERENCES reviews(id) ON DELETE CASCADE,
    response_type VARCHAR(30) NOT NULL, -- draft, published, updated
    response_text TEXT NOT NULL,
    tone VARCHAR(30), -- professional, friendly, apologetic, empathetic
    is_ai_generated BOOLEAN DEFAULT FALSE,
    ai_prompt_used TEXT,
    published_at TIMESTAMP WITH TIME ZONE,
    published_to_platform BOOLEAN DEFAULT FALSE,
    platform_response_id VARCHAR(255),
    error_message TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by UUID REFERENCES users(id) ON DELETE SET NULL
);

CREATE INDEX idx_review_responses_review ON review_responses(review_id);
CREATE INDEX idx_review_responses_type ON review_responses(review_id, response_type);
CREATE INDEX idx_review_responses_created ON review_responses(review_id, created_at DESC);

COMMENT ON TABLE review_responses IS 'History of responses to reviews including drafts and published versions';
COMMENT ON COLUMN review_responses.response_type IS 'draft for saved drafts, published for posted responses';

-- ============================================
-- Citation Directories Table (Reference Data)
-- ============================================
CREATE TABLE citation_directories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    domain VARCHAR(255) NOT NULL UNIQUE,
    description TEXT,
    category VARCHAR(100), -- general, industry_specific, local
    industry VARCHAR(100),
    country VARCHAR(2), -- ISO country code
    domain_authority INTEGER, -- 0-100
    is_free BOOLEAN DEFAULT TRUE,
    submission_url VARCHAR(500),
    submission_type VARCHAR(30), -- manual, api, automated
    avg_indexing_days INTEGER,
    requires_verification BOOLEAN DEFAULT FALSE,
    supports_images BOOLEAN DEFAULT FALSE,
    supports_hours BOOLEAN DEFAULT FALSE,
    supports_description BOOLEAN DEFAULT TRUE,
    logo_url VARCHAR(500),
    priority INTEGER DEFAULT 50, -- 0-100, higher is more important
    is_active BOOLEAN DEFAULT TRUE,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_citation_directories_category ON citation_directories(category);
CREATE INDEX idx_citation_directories_industry ON citation_directories(industry);
CREATE INDEX idx_citation_directories_country ON citation_directories(country);
CREATE INDEX idx_citation_directories_priority ON citation_directories(priority DESC);
CREATE INDEX idx_citation_directories_active ON citation_directories(is_active) WHERE is_active = TRUE;

COMMENT ON TABLE citation_directories IS 'Reference list of citation directories (Yelp, YP, BBB, etc.)';
COMMENT ON COLUMN citation_directories.domain_authority IS 'Domain authority score 0-100';
COMMENT ON COLUMN citation_directories.submission_type IS 'manual, api, or automated submission';

-- ============================================
-- Citations Table (Business Listings)
-- ============================================
CREATE TABLE citations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    gbp_profile_id UUID REFERENCES gbp_profiles(id) ON DELETE SET NULL,
    directory_id UUID REFERENCES citation_directories(id) ON DELETE SET NULL,
    directory_name VARCHAR(255) NOT NULL,
    directory_domain VARCHAR(255) NOT NULL,
    listing_url VARCHAR(500),
    business_name VARCHAR(255),
    address_line1 VARCHAR(255),
    address_line2 VARCHAR(255),
    city VARCHAR(100),
    state VARCHAR(50),
    zip VARCHAR(20),
    country VARCHAR(2),
    phone VARCHAR(50),
    website VARCHAR(500),
    description TEXT,
    categories JSONB DEFAULT '[]',
    nap_match_score INTEGER, -- 0-100 consistency score
    nap_issues JSONB DEFAULT '[]', -- [{field: "phone", expected: "...", found: "...", severity: "..."}]
    status VARCHAR(30) DEFAULT 'pending', -- pending, submitted, live, error, not_found, needs_update
    submission_type VARCHAR(30), -- manual, automated
    submitted_at TIMESTAMP WITH TIME ZONE,
    verified_at TIMESTAMP WITH TIME ZONE,
    last_checked_at TIMESTAMP WITH TIME ZONE,
    last_check_result VARCHAR(30),
    error_message TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_citations_org ON citations(organization_id);
CREATE INDEX idx_citations_gbp ON citations(gbp_profile_id);
CREATE INDEX idx_citations_directory ON citations(directory_id);
CREATE INDEX idx_citations_status ON citations(organization_id, status);
CREATE INDEX idx_citations_nap ON citations(organization_id, nap_match_score);
CREATE INDEX idx_citations_domain ON citations(directory_domain);

CREATE TRIGGER update_citations_timestamp
    BEFORE UPDATE ON citations
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE citations IS 'Business citations across various directories';
COMMENT ON COLUMN citations.nap_match_score IS 'NAP (Name, Address, Phone) consistency score 0-100';
COMMENT ON COLUMN citations.status IS 'pending, submitted, live, error, not_found, needs_update';

-- ============================================
-- NAP Audit Results Table
-- ============================================
CREATE TABLE nap_audit_results (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    gbp_profile_id UUID REFERENCES gbp_profiles(id) ON DELETE SET NULL,
    audit_date TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    overall_score INTEGER NOT NULL, -- 0-100
    total_citations_checked INTEGER DEFAULT 0,
    consistent_citations INTEGER DEFAULT 0,
    inconsistent_citations INTEGER DEFAULT 0,
    missing_citations INTEGER DEFAULT 0,
    canonical_name VARCHAR(255),
    canonical_address TEXT,
    canonical_phone VARCHAR(50),
    canonical_website VARCHAR(500),
    issues JSONB DEFAULT '[]', -- detailed issues list
    recommendations JSONB DEFAULT '[]',
    previous_score INTEGER,
    score_change INTEGER,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_nap_audit_org ON nap_audit_results(organization_id);
CREATE INDEX idx_nap_audit_gbp ON nap_audit_results(gbp_profile_id);
CREATE INDEX idx_nap_audit_date ON nap_audit_results(organization_id, audit_date DESC);

COMMENT ON TABLE nap_audit_results IS 'NAP consistency audit results over time';
COMMENT ON COLUMN nap_audit_results.overall_score IS 'NAP consistency score 0-100';

-- ============================================
-- Location Pages Table (Local Landing Pages)
-- ============================================
CREATE TABLE location_pages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID REFERENCES websites(id) ON DELETE SET NULL,
    gbp_profile_id UUID REFERENCES gbp_profiles(id) ON DELETE SET NULL,
    page_type VARCHAR(30) NOT NULL, -- city, neighborhood, service_area, store
    title VARCHAR(255) NOT NULL,
    slug VARCHAR(255) NOT NULL,
    location_name VARCHAR(255) NOT NULL,
    city VARCHAR(100),
    state VARCHAR(50),
    zip VARCHAR(20),
    country VARCHAR(2),
    latitude DECIMAL(10,8),
    longitude DECIMAL(11,8),
    content_sections JSONB DEFAULT '[]', -- page content blocks
    local_schema JSONB DEFAULT '{}', -- LocalBusiness schema
    meta_title VARCHAR(255),
    meta_description VARCHAR(500),
    target_keywords JSONB DEFAULT '[]',
    hero_image_url VARCHAR(500),
    gallery_images JSONB DEFAULT '[]',
    testimonials JSONB DEFAULT '[]',
    faqs JSONB DEFAULT '[]',
    nearby_locations JSONB DEFAULT '[]',
    status VARCHAR(30) DEFAULT 'draft', -- draft, published, archived
    published_at TIMESTAMP WITH TIME ZONE,
    published_url VARCHAR(500),
    traffic_last_30_days INTEGER DEFAULT 0,
    rankings JSONB DEFAULT '[]', -- [{keyword, position, change}]
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by UUID REFERENCES users(id) ON DELETE SET NULL,
    UNIQUE(website_id, slug)
);

CREATE INDEX idx_location_pages_org ON location_pages(organization_id);
CREATE INDEX idx_location_pages_website ON location_pages(website_id);
CREATE INDEX idx_location_pages_gbp ON location_pages(gbp_profile_id);
CREATE INDEX idx_location_pages_type ON location_pages(organization_id, page_type);
CREATE INDEX idx_location_pages_status ON location_pages(organization_id, status);
CREATE INDEX idx_location_pages_city ON location_pages(city, state);
CREATE INDEX idx_location_pages_slug ON location_pages(website_id, slug);

CREATE TRIGGER update_location_pages_timestamp
    BEFORE UPDATE ON location_pages
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE location_pages IS 'Location-specific landing pages for local SEO';
COMMENT ON COLUMN location_pages.page_type IS 'city, neighborhood, service_area, or store';
COMMENT ON COLUMN location_pages.local_schema IS 'LocalBusiness JSON-LD schema data';

-- ============================================
-- Review Request Campaigns Table
-- ============================================
CREATE TABLE review_request_campaigns (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    gbp_profile_id UUID REFERENCES gbp_profiles(id) ON DELETE SET NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    template_type VARCHAR(30) NOT NULL, -- email, sms, both
    email_subject VARCHAR(255),
    email_template TEXT,
    sms_template VARCHAR(500),
    target_platforms JSONB DEFAULT '["google"]', -- platforms to request reviews for
    delay_after_service_hours INTEGER DEFAULT 24, -- hours to wait after service
    follow_up_enabled BOOLEAN DEFAULT FALSE,
    follow_up_delay_hours INTEGER DEFAULT 72,
    follow_up_template TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    total_sent INTEGER DEFAULT 0,
    total_opened INTEGER DEFAULT 0,
    total_clicked INTEGER DEFAULT 0,
    total_reviews INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    created_by UUID REFERENCES users(id) ON DELETE SET NULL
);

CREATE INDEX idx_review_campaigns_org ON review_request_campaigns(organization_id);
CREATE INDEX idx_review_campaigns_gbp ON review_request_campaigns(gbp_profile_id);
CREATE INDEX idx_review_campaigns_active ON review_request_campaigns(organization_id, is_active);

CREATE TRIGGER update_review_campaigns_timestamp
    BEFORE UPDATE ON review_request_campaigns
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE review_request_campaigns IS 'Automated review request campaigns';

-- ============================================
-- Review Requests Table (Individual Requests)
-- ============================================
CREATE TABLE review_requests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    campaign_id UUID REFERENCES review_request_campaigns(id) ON DELETE SET NULL,
    customer_email VARCHAR(255),
    customer_phone VARCHAR(50),
    customer_name VARCHAR(255),
    service_date TIMESTAMP WITH TIME ZONE,
    service_description VARCHAR(500),
    status VARCHAR(30) DEFAULT 'pending', -- pending, sent, opened, clicked, reviewed, failed
    sent_at TIMESTAMP WITH TIME ZONE,
    opened_at TIMESTAMP WITH TIME ZONE,
    clicked_at TIMESTAMP WITH TIME ZONE,
    review_received_at TIMESTAMP WITH TIME ZONE,
    review_id UUID REFERENCES reviews(id) ON DELETE SET NULL,
    follow_up_sent BOOLEAN DEFAULT FALSE,
    follow_up_sent_at TIMESTAMP WITH TIME ZONE,
    error_message TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_review_requests_org ON review_requests(organization_id);
CREATE INDEX idx_review_requests_campaign ON review_requests(campaign_id);
CREATE INDEX idx_review_requests_status ON review_requests(organization_id, status);
CREATE INDEX idx_review_requests_email ON review_requests(customer_email);

CREATE TRIGGER update_review_requests_timestamp
    BEFORE UPDATE ON review_requests
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE review_requests IS 'Individual review request tracking';

-- ============================================
-- Local SEO Metrics Table (Daily Aggregates)
-- ============================================
CREATE TABLE local_seo_metrics (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    gbp_profile_id UUID REFERENCES gbp_profiles(id) ON DELETE SET NULL,
    metric_date DATE NOT NULL,
    -- GBP Metrics
    gbp_views INTEGER DEFAULT 0,
    gbp_searches INTEGER DEFAULT 0,
    gbp_direction_requests INTEGER DEFAULT 0,
    gbp_phone_calls INTEGER DEFAULT 0,
    gbp_website_clicks INTEGER DEFAULT 0,
    gbp_photo_views INTEGER DEFAULT 0,
    -- Review Metrics
    new_reviews INTEGER DEFAULT 0,
    review_responses INTEGER DEFAULT 0,
    average_rating DECIMAL(2,1),
    total_reviews INTEGER DEFAULT 0,
    -- Citation Metrics
    nap_score INTEGER,
    active_citations INTEGER DEFAULT 0,
    -- Local Ranking Metrics
    local_pack_appearances INTEGER DEFAULT 0,
    avg_local_position DECIMAL(4,2),
    keywords_in_top_3 INTEGER DEFAULT 0,
    keywords_in_top_10 INTEGER DEFAULT 0,
    -- Location Page Metrics
    location_page_views INTEGER DEFAULT 0,
    location_page_conversions INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(organization_id, gbp_profile_id, metric_date)
);

CREATE INDEX idx_local_seo_metrics_org ON local_seo_metrics(organization_id);
CREATE INDEX idx_local_seo_metrics_gbp ON local_seo_metrics(gbp_profile_id);
CREATE INDEX idx_local_seo_metrics_date ON local_seo_metrics(organization_id, metric_date DESC);

COMMENT ON TABLE local_seo_metrics IS 'Daily aggregated local SEO performance metrics';

-- ============================================
-- Insert Default Citation Directories
-- ============================================
INSERT INTO citation_directories (name, domain, description, category, domain_authority, is_free, submission_type, priority) VALUES
('Google Business Profile', 'business.google.com', 'Primary Google business listing', 'general', 100, TRUE, 'api', 100),
('Yelp', 'yelp.com', 'Popular local business review platform', 'general', 94, TRUE, 'manual', 95),
('Facebook Business', 'facebook.com', 'Facebook business page', 'general', 96, TRUE, 'manual', 90),
('Apple Maps', 'mapsconnect.apple.com', 'Apple Maps business listing', 'general', 100, TRUE, 'manual', 88),
('Bing Places', 'bingplaces.com', 'Microsoft Bing business listing', 'general', 93, TRUE, 'api', 85),
('Yellow Pages', 'yellowpages.com', 'Traditional business directory', 'general', 91, TRUE, 'manual', 80),
('Better Business Bureau', 'bbb.org', 'Business accreditation and reviews', 'general', 93, FALSE, 'manual', 85),
('TripAdvisor', 'tripadvisor.com', 'Travel and hospitality reviews', 'industry_specific', 93, TRUE, 'manual', 75),
('Foursquare', 'foursquare.com', 'Location-based social network', 'general', 92, TRUE, 'api', 70),
('Citysearch', 'citysearch.com', 'Local search and reviews', 'general', 73, TRUE, 'manual', 60),
('Manta', 'manta.com', 'Small business directory', 'general', 77, TRUE, 'manual', 55),
('Superpages', 'superpages.com', 'Yellow pages online directory', 'general', 76, TRUE, 'manual', 50),
('Angi', 'angi.com', 'Home services directory (formerly Angies List)', 'industry_specific', 91, FALSE, 'manual', 80),
('HomeAdvisor', 'homeadvisor.com', 'Home improvement directory', 'industry_specific', 90, FALSE, 'manual', 75),
('Thumbtack', 'thumbtack.com', 'Local services marketplace', 'industry_specific', 92, TRUE, 'manual', 70),
('Nextdoor', 'nextdoor.com', 'Neighborhood social network', 'local', 92, TRUE, 'manual', 75),
('Hotfrog', 'hotfrog.com', 'Global business directory', 'general', 66, TRUE, 'manual', 40),
('Brownbook', 'brownbook.net', 'Global business listings', 'general', 60, TRUE, 'manual', 35),
('Cylex', 'cylex.us.com', 'Business directory network', 'general', 55, TRUE, 'manual', 30),
('EZLocal', 'ezlocal.com', 'Local business directory', 'general', 52, TRUE, 'manual', 30),
('Merchantcircle', 'merchantcircle.com', 'Local business social network', 'general', 62, TRUE, 'manual', 35),
('Chamberofcommerce.com', 'chamberofcommerce.com', 'Chamber of commerce directory', 'general', 65, TRUE, 'manual', 45),
('Showmelocal', 'showmelocal.com', 'Local business search', 'general', 50, TRUE, 'manual', 25),
('Tupalo', 'tupalo.co', 'Business reviews platform', 'general', 48, TRUE, 'manual', 25),
('Yext', 'yext.com', 'Digital knowledge management platform', 'general', 85, FALSE, 'automated', 65),
('Yelp', 'yelp.com', 'Business reviews and discovery', 'general', 94, TRUE, 'manual', 95),
('DexKnows', 'dexknows.com', 'Yellow pages directory', 'general', 70, TRUE, 'manual', 45),
('YellowBot', 'yellowbot.com', 'Local business search', 'general', 55, TRUE, 'manual', 30),
('Local.com', 'local.com', 'Local search engine', 'general', 68, TRUE, 'manual', 40),
('Trustpilot', 'trustpilot.com', 'Consumer review platform', 'general', 93, TRUE, 'manual', 70),
('2findlocal', '2findlocal.com', 'Local business directory', 'general', 45, TRUE, 'manual', 20),
('Spoke', 'spoke.com', 'Business information platform', 'general', 62, TRUE, 'manual', 30),
('Mapquest', 'mapquest.com', 'Online mapping service', 'general', 89, TRUE, 'manual', 55),
('Yellowpages.com', 'yellowpages.com', 'Online yellow pages', 'general', 91, TRUE, 'manual', 65),
('Whitepages', 'whitepages.com', 'People and business search', 'general', 90, TRUE, 'manual', 55),
('Yasabe', 'yasabe.com', 'Hispanic business directory', 'local', 55, TRUE, 'manual', 35),
('Justlanded', 'justlanded.com', 'Expat services directory', 'local', 70, TRUE, 'manual', 40),
('N49', 'n49.com', 'Local business listings', 'general', 52, TRUE, 'manual', 25),
('Kudzu', 'kudzu.com', 'Home services directory', 'industry_specific', 68, TRUE, 'manual', 45),
('InsiderPages', 'insiderpages.com', 'Local business reviews', 'general', 58, TRUE, 'manual', 30),
('Judys Book', 'judysbook.com', 'Consumer reviews', 'general', 55, TRUE, 'manual', 25),
('Hub.biz', 'hub.biz', 'Business networking', 'general', 45, TRUE, 'manual', 20),
('Opendi', 'opendi.us', 'Business directory', 'general', 50, TRUE, 'manual', 25),
('Yalwa', 'yalwa.com', 'Global business directory', 'general', 52, TRUE, 'manual', 25),
('Zomato', 'zomato.com', 'Restaurant discovery platform', 'industry_specific', 91, TRUE, 'manual', 70),
('OpenTable', 'opentable.com', 'Restaurant reservations', 'industry_specific', 92, TRUE, 'manual', 75),
('Healthgrades', 'healthgrades.com', 'Healthcare provider directory', 'industry_specific', 90, TRUE, 'manual', 75),
('Zocdoc', 'zocdoc.com', 'Healthcare appointment booking', 'industry_specific', 88, TRUE, 'manual', 70),
('Avvo', 'avvo.com', 'Legal services directory', 'industry_specific', 88, TRUE, 'manual', 70),
('FindLaw', 'findlaw.com', 'Legal directory', 'industry_specific', 90, TRUE, 'manual', 75);
