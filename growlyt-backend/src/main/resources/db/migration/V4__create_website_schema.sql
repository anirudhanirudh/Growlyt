-- Growlyt Website Engine Schema Migration
-- V4: Create tables for websites, pages, sections, themes, media, domains, and publishing
-- Author: Growlyt System
-- Date: 2024-12-24

-- ============================================
-- Custom Enum Types for Website Module
-- ============================================
-- Drop types if they exist (for idempotency in development)
DROP TYPE IF EXISTS website_type CASCADE;
DROP TYPE IF EXISTS website_status CASCADE;
DROP TYPE IF EXISTS page_status CASCADE;
DROP TYPE IF EXISTS publish_status CASCADE;
DROP TYPE IF EXISTS domain_type CASCADE;
DROP TYPE IF EXISTS ssl_status CASCADE;
DROP TYPE IF EXISTS generation_status CASCADE;

CREATE TYPE website_type AS ENUM ('COMPANY', 'BLOG');
CREATE TYPE website_status AS ENUM ('DRAFT', 'GENERATING', 'PUBLISHED', 'PAUSED', 'ARCHIVED');
CREATE TYPE page_status AS ENUM ('DRAFT', 'PUBLISHED', 'ARCHIVED');
CREATE TYPE publish_status AS ENUM ('PENDING', 'IN_PROGRESS', 'COMPLETED', 'FAILED');
CREATE TYPE domain_type AS ENUM ('SUBDOMAIN', 'CUSTOM', 'ALIAS');
CREATE TYPE ssl_status AS ENUM ('PENDING', 'PROVISIONING', 'ACTIVE', 'EXPIRED', 'FAILED');
CREATE TYPE generation_status AS ENUM ('PENDING', 'QUEUED', 'IN_PROGRESS', 'COMPLETED', 'FAILED', 'CANCELLED');

-- ============================================
-- Website Themes Table
-- ============================================
CREATE TABLE website_themes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    -- Theme Info
    name VARCHAR(255) NOT NULL,
    slug VARCHAR(255) UNIQUE NOT NULL,
    description TEXT,
    preview_image_url TEXT,
    preview_url TEXT,

    -- Classification
    category VARCHAR(100), -- BUSINESS, PORTFOLIO, BLOG, ECOMMERCE, LANDING
    industries TEXT[], -- Recommended industries
    tags TEXT[],

    -- Theme Files
    css_url TEXT,
    js_url TEXT,
    assets_base_url TEXT,

    -- Defaults
    default_colors JSONB DEFAULT '{}',
    default_typography JSONB DEFAULT '{}',
    default_settings JSONB DEFAULT '{}',

    -- Templates included
    page_templates JSONB DEFAULT '[]', -- Array of template definitions

    -- Status
    is_active BOOLEAN DEFAULT TRUE,
    is_premium BOOLEAN DEFAULT FALSE,
    premium_price DECIMAL(10,2),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_website_themes_slug ON website_themes(slug);
CREATE INDEX idx_website_themes_category ON website_themes(category);
CREATE INDEX idx_website_themes_active ON website_themes(is_active) WHERE is_active = TRUE;

CREATE TRIGGER update_website_themes_updated_at
    BEFORE UPDATE ON website_themes
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE website_themes IS 'Available website themes for customization';
COMMENT ON COLUMN website_themes.slug IS 'URL-friendly unique identifier';
COMMENT ON COLUMN website_themes.category IS 'Theme category: BUSINESS, PORTFOLIO, BLOG, ECOMMERCE, LANDING';
COMMENT ON COLUMN website_themes.page_templates IS 'JSON array of page template definitions';
COMMENT ON COLUMN website_themes.default_colors IS 'JSON object with primary, secondary, accent, background, text colors';
COMMENT ON COLUMN website_themes.default_typography IS 'JSON object with headingFont, bodyFont, and size settings';

-- ============================================
-- Seed Default Themes
-- ============================================
INSERT INTO website_themes (name, slug, category, description, default_colors, default_typography, default_settings) VALUES
    ('Modern Business', 'modern-business', 'BUSINESS', 'Clean and professional theme for service businesses',
     '{"primary": "#0ea5e9", "secondary": "#64748b", "accent": "#f59e0b", "background": "#ffffff", "text": "#1e293b", "mutedText": "#64748b"}',
     '{"headingFont": "Plus Jakarta Sans", "bodyFont": "Inter", "headingWeight": 700, "bodyWeight": 400, "baseFontSize": 16, "headingScale": 1.25}',
     '{"headerStyle": "sticky", "footerStyle": "detailed", "buttonStyle": "rounded", "cardStyle": "shadow", "maxWidth": 1280}'),
    ('Minimal Blog', 'minimal-blog', 'BLOG', 'Clean typography-focused blog theme',
     '{"primary": "#18181b", "secondary": "#71717a", "accent": "#3b82f6", "background": "#ffffff", "text": "#18181b", "mutedText": "#71717a"}',
     '{"headingFont": "Playfair Display", "bodyFont": "Source Sans Pro", "headingWeight": 700, "bodyWeight": 400, "baseFontSize": 18, "headingScale": 1.333}',
     '{"headerStyle": "simple", "footerStyle": "minimal", "buttonStyle": "underline", "cardStyle": "flat", "maxWidth": 720}'),
    ('Bold Landing', 'bold-landing', 'LANDING', 'High-conversion landing page theme',
     '{"primary": "#7c3aed", "secondary": "#a78bfa", "accent": "#10b981", "background": "#ffffff", "text": "#1e293b", "mutedText": "#64748b"}',
     '{"headingFont": "Space Grotesk", "bodyFont": "Inter", "headingWeight": 800, "bodyWeight": 400, "baseFontSize": 16, "headingScale": 1.5}',
     '{"headerStyle": "sticky", "footerStyle": "simple", "buttonStyle": "rounded", "cardStyle": "gradient", "maxWidth": 1440}'),
    ('Professional Services', 'professional-services', 'BUSINESS', 'Elegant theme for law firms, consultants, and professional services',
     '{"primary": "#0f172a", "secondary": "#475569", "accent": "#ca8a04", "background": "#ffffff", "text": "#0f172a", "mutedText": "#475569"}',
     '{"headingFont": "Merriweather", "bodyFont": "Open Sans", "headingWeight": 700, "bodyWeight": 400, "baseFontSize": 16, "headingScale": 1.25}',
     '{"headerStyle": "sticky", "footerStyle": "detailed", "buttonStyle": "square", "cardStyle": "bordered", "maxWidth": 1200}'),
    ('Startup Modern', 'startup-modern', 'BUSINESS', 'Bold and dynamic theme for startups and tech companies',
     '{"primary": "#6366f1", "secondary": "#8b5cf6", "accent": "#22d3ee", "background": "#fafafa", "text": "#18181b", "mutedText": "#71717a"}',
     '{"headingFont": "Sora", "bodyFont": "Inter", "headingWeight": 700, "bodyWeight": 400, "baseFontSize": 16, "headingScale": 1.333}',
     '{"headerStyle": "sticky", "footerStyle": "detailed", "buttonStyle": "rounded", "cardStyle": "shadow", "maxWidth": 1280}');

-- ============================================
-- Websites Table
-- ============================================
CREATE TABLE websites (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    business_profile_id UUID REFERENCES business_profiles(id) ON DELETE SET NULL,

    -- Website Info
    name VARCHAR(255) NOT NULL,
    type website_type NOT NULL,
    description TEXT,

    -- Domain Configuration
    subdomain VARCHAR(255) UNIQUE, -- e.g., "acme" for acme.growlyt.site
    custom_domain VARCHAR(255), -- e.g., "acme.com"

    -- Theme & Branding
    theme_id UUID REFERENCES website_themes(id) ON DELETE SET NULL,
    theme_settings JSONB DEFAULT '{}',
    brand_colors JSONB DEFAULT '{}',
    typography JSONB DEFAULT '{}',
    custom_css TEXT,

    -- SEO Settings
    site_title VARCHAR(255),
    site_description TEXT,
    favicon_url TEXT,
    og_image_url TEXT,
    robots_txt TEXT,
    sitemap_url TEXT,

    -- Analytics & Tracking
    google_analytics_id VARCHAR(50),
    google_tag_manager_id VARCHAR(50),
    facebook_pixel_id VARCHAR(50),
    custom_head_scripts TEXT,
    custom_body_scripts TEXT,

    -- Generation
    generation_status generation_status DEFAULT 'PENDING',
    generation_task_id VARCHAR(255),
    generation_progress INTEGER DEFAULT 0 CHECK (generation_progress >= 0 AND generation_progress <= 100),
    generation_current_step VARCHAR(255),
    generated_at TIMESTAMP WITH TIME ZONE,

    -- Status
    status website_status DEFAULT 'DRAFT',
    published_at TIMESTAMP WITH TIME ZONE,
    last_published_at TIMESTAMP WITH TIME ZONE,
    published_version INTEGER DEFAULT 0,

    -- Caching
    preview_url TEXT,
    live_url TEXT,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_websites_org ON websites(organization_id);
CREATE INDEX idx_websites_type ON websites(type);
CREATE INDEX idx_websites_status ON websites(status);
CREATE INDEX idx_websites_subdomain ON websites(subdomain);
CREATE INDEX idx_websites_custom_domain ON websites(custom_domain) WHERE custom_domain IS NOT NULL;
CREATE INDEX idx_websites_theme ON websites(theme_id);
CREATE INDEX idx_websites_generation_status ON websites(generation_status);

-- Ensure maximum 2 websites per organization on Starter/Growth (enforced at application level)
-- Ensure unique subdomain across platform (already UNIQUE constraint)

CREATE TRIGGER update_websites_updated_at
    BEFORE UPDATE ON websites
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE websites IS 'User websites with configuration and branding';
COMMENT ON COLUMN websites.subdomain IS 'Unique subdomain for acme.growlyt.site pattern';
COMMENT ON COLUMN websites.type IS 'Website type: COMPANY (conversion) or BLOG (SEO)';
COMMENT ON COLUMN websites.theme_settings IS 'Custom overrides for theme defaults';
COMMENT ON COLUMN websites.brand_colors IS 'Brand color palette overrides';
COMMENT ON COLUMN websites.typography IS 'Typography settings overrides';

-- ============================================
-- Website Pages Table
-- ============================================
CREATE TABLE website_pages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,

    -- Page Info
    title VARCHAR(255) NOT NULL,
    slug VARCHAR(255) NOT NULL,
    page_type VARCHAR(100) NOT NULL, -- HOME, ABOUT, SERVICES, CONTACT, BLOG_LIST, BLOG_POST, LANDING, PRICING, FAQ, CASE_STUDIES, TESTIMONIALS, CUSTOM
    description TEXT,

    -- Content
    content JSONB DEFAULT '{}', -- Structured content blocks (sections array)
    html_content TEXT, -- Rendered HTML (cached for publishing)

    -- SEO
    meta_title VARCHAR(255),
    meta_description TEXT,
    og_title VARCHAR(255),
    og_description TEXT,
    og_image_url TEXT,
    canonical_url TEXT,
    no_index BOOLEAN DEFAULT FALSE,

    -- Template
    template_id VARCHAR(100),
    template_settings JSONB DEFAULT '{}',

    -- Hierarchy
    parent_id UUID REFERENCES website_pages(id) ON DELETE SET NULL,
    sort_order INTEGER DEFAULT 0,
    is_in_navigation BOOLEAN DEFAULT TRUE,
    navigation_label VARCHAR(255),

    -- Status
    status page_status DEFAULT 'DRAFT',
    published_at TIMESTAMP WITH TIME ZONE,

    -- Version Control
    version INTEGER DEFAULT 1,
    published_version INTEGER,
    has_unpublished_changes BOOLEAN DEFAULT FALSE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(website_id, slug)
);

CREATE INDEX idx_website_pages_website ON website_pages(website_id);
CREATE INDEX idx_website_pages_slug ON website_pages(website_id, slug);
CREATE INDEX idx_website_pages_type ON website_pages(page_type);
CREATE INDEX idx_website_pages_parent ON website_pages(parent_id);
CREATE INDEX idx_website_pages_status ON website_pages(status);
CREATE INDEX idx_website_pages_navigation ON website_pages(website_id, is_in_navigation, sort_order) WHERE is_in_navigation = TRUE;

CREATE TRIGGER update_website_pages_updated_at
    BEFORE UPDATE ON website_pages
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE website_pages IS 'Individual pages belonging to a website';
COMMENT ON COLUMN website_pages.page_type IS 'Page type: HOME, ABOUT, SERVICES, CONTACT, BLOG_LIST, BLOG_POST, LANDING, PRICING, FAQ, CASE_STUDIES, TESTIMONIALS, CUSTOM';
COMMENT ON COLUMN website_pages.content IS 'JSON structure containing sections array with type, content, and settings';
COMMENT ON COLUMN website_pages.slug IS 'URL path for the page, must be unique per website';
COMMENT ON COLUMN website_pages.version IS 'Incremented on each content update';
COMMENT ON COLUMN website_pages.published_version IS 'Version that is currently published';

-- ============================================
-- Page Sections Table
-- ============================================
CREATE TABLE page_sections (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    page_id UUID NOT NULL REFERENCES website_pages(id) ON DELETE CASCADE,

    -- Section Info
    section_type VARCHAR(100) NOT NULL, -- HERO, HEADER, FOOTER, TEXT, TEXT_WITH_IMAGE, IMAGE, etc.
    name VARCHAR(255),
    section_key VARCHAR(100), -- Unique key within the page for referencing

    -- Content
    content JSONB NOT NULL DEFAULT '{}',
    settings JSONB DEFAULT '{}',

    -- Layout
    sort_order INTEGER DEFAULT 0,
    is_visible BOOLEAN DEFAULT TRUE,

    -- Responsive
    desktop_settings JSONB DEFAULT '{}',
    tablet_settings JSONB DEFAULT '{}',
    mobile_settings JSONB DEFAULT '{}',

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_page_sections_page ON page_sections(page_id);
CREATE INDEX idx_page_sections_type ON page_sections(section_type);
CREATE INDEX idx_page_sections_order ON page_sections(page_id, sort_order);
CREATE INDEX idx_page_sections_visible ON page_sections(page_id, is_visible) WHERE is_visible = TRUE;

CREATE TRIGGER update_page_sections_updated_at
    BEFORE UPDATE ON page_sections
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE page_sections IS 'Content sections/blocks within a page';
COMMENT ON COLUMN page_sections.section_type IS 'Section type: HERO, HEADER, FOOTER, TEXT, IMAGE, CTA, TESTIMONIALS, FAQ, etc.';
COMMENT ON COLUMN page_sections.content IS 'Section-specific content (headline, text, images, etc.)';
COMMENT ON COLUMN page_sections.settings IS 'Section-specific display settings (layout, colors, etc.)';

-- ============================================
-- Media Assets Table
-- ============================================
CREATE TABLE media_assets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID REFERENCES websites(id) ON DELETE SET NULL,

    -- File Info
    file_name VARCHAR(255) NOT NULL,
    original_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(100) NOT NULL, -- image, video, document, audio
    mime_type VARCHAR(100) NOT NULL,
    file_size INTEGER NOT NULL, -- bytes

    -- Storage
    storage_bucket VARCHAR(255) NOT NULL,
    storage_key VARCHAR(500) NOT NULL,
    storage_url TEXT NOT NULL,
    cdn_url TEXT,
    thumbnail_url TEXT,

    -- Image Specific
    width INTEGER,
    height INTEGER,
    alt_text TEXT,

    -- Metadata
    metadata JSONB DEFAULT '{}',
    tags TEXT[],
    folder VARCHAR(255),

    -- Usage tracking
    usage_count INTEGER DEFAULT 0,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_media_assets_org ON media_assets(organization_id);
CREATE INDEX idx_media_assets_website ON media_assets(website_id);
CREATE INDEX idx_media_assets_type ON media_assets(file_type);
CREATE INDEX idx_media_assets_folder ON media_assets(organization_id, folder);
CREATE INDEX idx_media_assets_tags ON media_assets USING GIN(tags);

CREATE TRIGGER update_media_assets_updated_at
    BEFORE UPDATE ON media_assets
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE media_assets IS 'Uploaded media files (images, videos, documents)';
COMMENT ON COLUMN media_assets.file_type IS 'File category: image, video, document, audio';
COMMENT ON COLUMN media_assets.storage_key IS 'Object key in storage bucket';
COMMENT ON COLUMN media_assets.thumbnail_url IS 'URL to generated thumbnail (for images/videos)';
COMMENT ON COLUMN media_assets.usage_count IS 'Number of times this asset is used across pages';

-- ============================================
-- Publish History Table
-- ============================================
CREATE TABLE publish_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,

    -- Publish Info
    version INTEGER NOT NULL,
    publish_type VARCHAR(50) NOT NULL, -- FULL, INCREMENTAL, PAGE_ONLY
    pages_published INTEGER DEFAULT 0,

    -- Status
    status publish_status DEFAULT 'PENDING',
    started_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    error_message TEXT,

    -- Details
    changes JSONB DEFAULT '[]', -- Array of {pageId, page, action, details}
    deployment_url TEXT,
    snapshot_url TEXT, -- URL to archived snapshot

    -- Actor
    published_by UUID REFERENCES users(id) ON DELETE SET NULL,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_publish_history_website ON publish_history(website_id);
CREATE INDEX idx_publish_history_status ON publish_history(status);
CREATE INDEX idx_publish_history_created ON publish_history(website_id, created_at DESC);

COMMENT ON TABLE publish_history IS 'History of website publishing events';
COMMENT ON COLUMN publish_history.publish_type IS 'Type of publish: FULL (all pages), INCREMENTAL (changed pages), PAGE_ONLY (specific pages)';
COMMENT ON COLUMN publish_history.changes IS 'JSON array of page changes: [{pageId, page, action, details}]';

-- ============================================
-- Domain Configurations Table
-- ============================================
CREATE TABLE domain_configs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    website_id UUID NOT NULL REFERENCES websites(id) ON DELETE CASCADE,

    -- Domain Info
    domain VARCHAR(255) NOT NULL,
    domain_type domain_type NOT NULL, -- SUBDOMAIN, CUSTOM, ALIAS

    -- DNS
    dns_configured BOOLEAN DEFAULT FALSE,
    dns_records JSONB DEFAULT '[]', -- Required DNS records
    dns_verified_at TIMESTAMP WITH TIME ZONE,
    dns_check_count INTEGER DEFAULT 0,
    last_dns_check_at TIMESTAMP WITH TIME ZONE,

    -- SSL
    ssl_status ssl_status DEFAULT 'PENDING',
    ssl_certificate_id VARCHAR(255),
    ssl_issued_at TIMESTAMP WITH TIME ZONE,
    ssl_expires_at TIMESTAMP WITH TIME ZONE,
    ssl_auto_renew BOOLEAN DEFAULT TRUE,

    -- Status
    is_primary BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    verification_token VARCHAR(255),

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE UNIQUE INDEX idx_domain_configs_domain ON domain_configs(domain);
CREATE INDEX idx_domain_configs_website ON domain_configs(website_id);
CREATE INDEX idx_domain_configs_ssl_expires ON domain_configs(ssl_expires_at) WHERE ssl_status = 'ACTIVE';
CREATE INDEX idx_domain_configs_primary ON domain_configs(website_id, is_primary) WHERE is_primary = TRUE;

CREATE TRIGGER update_domain_configs_updated_at
    BEFORE UPDATE ON domain_configs
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TABLE domain_configs IS 'Custom domain configurations for websites';
COMMENT ON COLUMN domain_configs.domain_type IS 'Domain type: SUBDOMAIN (growlyt.site), CUSTOM (user domain), ALIAS (additional domain)';
COMMENT ON COLUMN domain_configs.dns_records IS 'JSON array of required DNS records: [{type, name, value, status}]';
COMMENT ON COLUMN domain_configs.ssl_status IS 'SSL certificate status: PENDING, PROVISIONING, ACTIVE, EXPIRED, FAILED';
COMMENT ON COLUMN domain_configs.verification_token IS 'Token for domain ownership verification';

-- ============================================
-- Page Versions Table (History)
-- ============================================
CREATE TABLE page_versions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    page_id UUID NOT NULL REFERENCES website_pages(id) ON DELETE CASCADE,

    version INTEGER NOT NULL,
    content JSONB NOT NULL,
    meta_title VARCHAR(255),
    meta_description TEXT,

    -- Change tracking
    change_summary TEXT,
    changed_by UUID REFERENCES users(id) ON DELETE SET NULL,

    -- Snapshot
    is_published_snapshot BOOLEAN DEFAULT FALSE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(page_id, version)
);

CREATE INDEX idx_page_versions_page ON page_versions(page_id);
CREATE INDEX idx_page_versions_page_version ON page_versions(page_id, version DESC);
CREATE INDEX idx_page_versions_published ON page_versions(page_id, is_published_snapshot) WHERE is_published_snapshot = TRUE;

COMMENT ON TABLE page_versions IS 'Version history for page content';
COMMENT ON COLUMN page_versions.version IS 'Version number matching website_pages.version at time of save';
COMMENT ON COLUMN page_versions.is_published_snapshot IS 'True if this version was published';

-- ============================================
-- Website Generation Tasks Table
-- ============================================
CREATE TABLE website_generation_tasks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    website_id UUID REFERENCES websites(id) ON DELETE SET NULL,
    business_profile_id UUID REFERENCES business_profiles(id) ON DELETE SET NULL,

    -- Task Info
    task_type VARCHAR(100) NOT NULL, -- COMPANY_SITE, BLOG_SITE, REGENERATE_PAGE, REGENERATE_SECTION
    config JSONB DEFAULT '{}',

    -- Status
    status generation_status DEFAULT 'PENDING',
    progress INTEGER DEFAULT 0 CHECK (progress >= 0 AND progress <= 100),
    current_step VARCHAR(255),
    steps_completed TEXT[],
    error_message TEXT,
    error_details JSONB,

    -- Result
    result JSONB,

    -- Timing
    started_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    estimated_completion TIMESTAMP WITH TIME ZONE,
    estimated_duration_seconds INTEGER,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    expires_at TIMESTAMP WITH TIME ZONE DEFAULT NOW() + INTERVAL '24 hours'
);

CREATE INDEX idx_website_gen_tasks_org ON website_generation_tasks(organization_id);
CREATE INDEX idx_website_gen_tasks_website ON website_generation_tasks(website_id);
CREATE INDEX idx_website_gen_tasks_status ON website_generation_tasks(status);
CREATE INDEX idx_website_gen_tasks_type ON website_generation_tasks(task_type, status);
CREATE INDEX idx_website_gen_tasks_expires ON website_generation_tasks(expires_at);

COMMENT ON TABLE website_generation_tasks IS 'Async website generation task tracking';
COMMENT ON COLUMN website_generation_tasks.task_type IS 'Type of generation: COMPANY_SITE, BLOG_SITE, REGENERATE_PAGE, REGENERATE_SECTION';
COMMENT ON COLUMN website_generation_tasks.config IS 'Generation configuration: themeId, pagesToGenerate, generateImages, imageStyle, etc.';
COMMENT ON COLUMN website_generation_tasks.progress IS 'Task progress percentage 0-100';
COMMENT ON COLUMN website_generation_tasks.steps_completed IS 'Array of completed step names';

-- ============================================
-- Section Type Registry (Reference Data)
-- ============================================
CREATE TABLE section_types (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    type_key VARCHAR(100) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    category VARCHAR(100) NOT NULL, -- LAYOUT, CONTENT, MARKETING, SOCIAL_PROOF, CONVERSION, NAVIGATION, BLOG, SEO, CUSTOM
    icon VARCHAR(100),

    -- Schema
    content_schema JSONB NOT NULL DEFAULT '{}', -- JSON Schema for content validation
    settings_schema JSONB NOT NULL DEFAULT '{}', -- JSON Schema for settings validation
    default_content JSONB DEFAULT '{}',
    default_settings JSONB DEFAULT '{}',

    -- Preview
    preview_image_url TEXT,

    -- Availability
    is_active BOOLEAN DEFAULT TRUE,
    is_premium BOOLEAN DEFAULT FALSE,
    allowed_page_types TEXT[], -- NULL means all page types

    display_order INTEGER DEFAULT 0,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_section_types_key ON section_types(type_key);
CREATE INDEX idx_section_types_category ON section_types(category);
CREATE INDEX idx_section_types_active ON section_types(is_active) WHERE is_active = TRUE;

COMMENT ON TABLE section_types IS 'Registry of available section types for page building';
COMMENT ON COLUMN section_types.content_schema IS 'JSON Schema defining valid content structure';
COMMENT ON COLUMN section_types.settings_schema IS 'JSON Schema defining valid settings structure';

-- ============================================
-- Seed Section Types
-- ============================================
INSERT INTO section_types (type_key, name, category, description, icon, content_schema, settings_schema, default_content, default_settings, display_order) VALUES
-- Layout Sections
('HERO', 'Hero Section', 'LAYOUT', 'Full-width hero banner with headline, subheadline, and CTAs', 'layout-template',
 '{"type":"object","properties":{"headline":{"type":"string","maxLength":100},"subheadline":{"type":"string","maxLength":200},"ctaText":{"type":"string","maxLength":50},"ctaUrl":{"type":"string"},"secondaryCtaText":{"type":"string","maxLength":50},"secondaryCtaUrl":{"type":"string"},"backgroundImage":{"type":"string"},"backgroundVideo":{"type":"string"}},"required":["headline"]}',
 '{"type":"object","properties":{"layout":{"type":"string","enum":["left","center","right","split"]},"height":{"type":"string","enum":["auto","medium","tall","full"]},"overlay":{"type":"boolean"},"overlayColor":{"type":"string"},"overlayOpacity":{"type":"number","minimum":0,"maximum":1},"textColor":{"type":"string","enum":["light","dark"]}}}',
 '{"headline":"Your Compelling Headline Here","subheadline":"Supporting text that explains your value proposition","ctaText":"Get Started","ctaUrl":"/contact"}',
 '{"layout":"center","height":"full","overlay":true,"overlayOpacity":0.5,"textColor":"light"}', 1),

('HEADER', 'Header Navigation', 'LAYOUT', 'Site header with logo and navigation', 'navigation',
 '{"type":"object","properties":{"logoUrl":{"type":"string"},"logoAlt":{"type":"string"},"ctaText":{"type":"string"},"ctaUrl":{"type":"string"}}}',
 '{"type":"object","properties":{"style":{"type":"string","enum":["sticky","fixed","static"]},"transparent":{"type":"boolean"},"showCta":{"type":"boolean"}}}',
 '{}', '{"style":"sticky","transparent":false,"showCta":true}', 2),

('FOOTER', 'Footer Section', 'LAYOUT', 'Site footer with links and contact info', 'square-bottom-dashed-scissors',
 '{"type":"object","properties":{"companyName":{"type":"string"},"description":{"type":"string"},"copyright":{"type":"string"},"links":{"type":"array","items":{"type":"object","properties":{"label":{"type":"string"},"url":{"type":"string"}}}},"socialLinks":{"type":"object"}}}',
 '{"type":"object","properties":{"style":{"type":"string","enum":["simple","detailed","minimal"]},"columns":{"type":"integer","minimum":1,"maximum":5},"showSocial":{"type":"boolean"},"showNewsletter":{"type":"boolean"}}}',
 '{"companyName":"Company Name","copyright":"2024 Company Name. All rights reserved."}',
 '{"style":"detailed","columns":4,"showSocial":true,"showNewsletter":false}', 3),

-- Content Sections
('TEXT', 'Text Block', 'CONTENT', 'Rich text content block', 'text',
 '{"type":"object","properties":{"headline":{"type":"string"},"content":{"type":"string"}}}',
 '{"type":"object","properties":{"maxWidth":{"type":"string","enum":["narrow","medium","wide","full"]},"alignment":{"type":"string","enum":["left","center","right"]},"backgroundColor":{"type":"string"}}}',
 '{"content":"<p>Add your content here...</p>"}',
 '{"maxWidth":"medium","alignment":"left"}', 10),

('TEXT_WITH_IMAGE', 'Text with Image', 'CONTENT', 'Text content alongside an image', 'layout-panel-left',
 '{"type":"object","properties":{"headline":{"type":"string"},"content":{"type":"string"},"imageUrl":{"type":"string"},"imageAlt":{"type":"string"},"ctaText":{"type":"string"},"ctaUrl":{"type":"string"}}}',
 '{"type":"object","properties":{"imagePosition":{"type":"string","enum":["left","right"]},"imageSize":{"type":"string","enum":["small","medium","large"]},"verticalAlign":{"type":"string","enum":["top","center","bottom"]}}}',
 '{"headline":"Section Title","content":"<p>Your content here...</p>"}',
 '{"imagePosition":"right","imageSize":"medium","verticalAlign":"center"}', 11),

('IMAGE', 'Image', 'CONTENT', 'Single image display', 'image',
 '{"type":"object","properties":{"imageUrl":{"type":"string"},"alt":{"type":"string"},"caption":{"type":"string"},"linkUrl":{"type":"string"}},"required":["imageUrl"]}',
 '{"type":"object","properties":{"size":{"type":"string","enum":["small","medium","large","full"]},"rounded":{"type":"boolean"},"shadow":{"type":"boolean"}}}',
 '{}', '{"size":"large","rounded":false,"shadow":false}', 12),

('IMAGE_GALLERY', 'Image Gallery', 'CONTENT', 'Grid or carousel of images', 'images',
 '{"type":"object","properties":{"images":{"type":"array","items":{"type":"object","properties":{"url":{"type":"string"},"alt":{"type":"string"},"caption":{"type":"string"}}}}}}',
 '{"type":"object","properties":{"layout":{"type":"string","enum":["grid","masonry","carousel"]},"columns":{"type":"integer","minimum":2,"maximum":6},"gap":{"type":"string","enum":["small","medium","large"]},"lightbox":{"type":"boolean"}}}',
 '{"images":[]}', '{"layout":"grid","columns":3,"gap":"medium","lightbox":true}', 13),

('VIDEO', 'Video', 'CONTENT', 'Video embed (YouTube, Vimeo, or direct)', 'video',
 '{"type":"object","properties":{"videoUrl":{"type":"string"},"videoType":{"type":"string","enum":["youtube","vimeo","direct"]},"posterUrl":{"type":"string"},"title":{"type":"string"}},"required":["videoUrl"]}',
 '{"type":"object","properties":{"autoplay":{"type":"boolean"},"loop":{"type":"boolean"},"muted":{"type":"boolean"},"controls":{"type":"boolean"},"aspectRatio":{"type":"string","enum":["16:9","4:3","1:1"]}}}',
 '{}', '{"autoplay":false,"loop":false,"muted":false,"controls":true,"aspectRatio":"16:9"}', 14),

-- Marketing Sections
('VALUE_PROPS', 'Value Propositions', 'MARKETING', 'Grid of value propositions with icons', 'sparkles',
 '{"type":"object","properties":{"headline":{"type":"string"},"subheadline":{"type":"string"},"items":{"type":"array","items":{"type":"object","properties":{"icon":{"type":"string"},"title":{"type":"string"},"description":{"type":"string"}}}}}}',
 '{"type":"object","properties":{"columns":{"type":"integer","minimum":2,"maximum":4},"iconStyle":{"type":"string","enum":["outline","filled","circle"]},"alignment":{"type":"string","enum":["left","center"]}}}',
 '{"headline":"Why Choose Us","items":[]}',
 '{"columns":3,"iconStyle":"circle","alignment":"center"}', 20),

('FEATURES', 'Features List', 'MARKETING', 'Detailed feature showcase', 'list-checks',
 '{"type":"object","properties":{"headline":{"type":"string"},"subheadline":{"type":"string"},"features":{"type":"array","items":{"type":"object","properties":{"icon":{"type":"string"},"title":{"type":"string"},"description":{"type":"string"},"imageUrl":{"type":"string"}}}}}}',
 '{"type":"object","properties":{"layout":{"type":"string","enum":["grid","list","alternating"]},"columns":{"type":"integer","minimum":1,"maximum":3},"showImages":{"type":"boolean"}}}',
 '{"headline":"Our Features","features":[]}',
 '{"layout":"alternating","columns":2,"showImages":true}', 21),

('BENEFITS', 'Benefits', 'MARKETING', 'Benefits with checkmarks or icons', 'check-circle',
 '{"type":"object","properties":{"headline":{"type":"string"},"benefits":{"type":"array","items":{"type":"string"}},"imageUrl":{"type":"string"}}}',
 '{"type":"object","properties":{"layout":{"type":"string","enum":["list","grid","with-image"]},"checkStyle":{"type":"string","enum":["checkmark","bullet","number"]}}}',
 '{"headline":"Benefits","benefits":[]}',
 '{"layout":"list","checkStyle":"checkmark"}', 22),

('STATS_COUNTER', 'Statistics Counter', 'MARKETING', 'Animated number counters', 'bar-chart-2',
 '{"type":"object","properties":{"headline":{"type":"string"},"stats":{"type":"array","items":{"type":"object","properties":{"value":{"type":"string"},"label":{"type":"string"},"prefix":{"type":"string"},"suffix":{"type":"string"}}}}}}',
 '{"type":"object","properties":{"columns":{"type":"integer","minimum":2,"maximum":5},"animated":{"type":"boolean"},"backgroundColor":{"type":"string"}}}',
 '{"stats":[]}',
 '{"columns":4,"animated":true}', 23),

('PRICING_TABLE', 'Pricing Table', 'MARKETING', 'Pricing plans comparison', 'credit-card',
 '{"type":"object","properties":{"headline":{"type":"string"},"subheadline":{"type":"string"},"plans":{"type":"array","items":{"type":"object","properties":{"name":{"type":"string"},"price":{"type":"string"},"period":{"type":"string"},"description":{"type":"string"},"features":{"type":"array","items":{"type":"string"}},"ctaText":{"type":"string"},"ctaUrl":{"type":"string"},"highlighted":{"type":"boolean"}}}}}}',
 '{"type":"object","properties":{"columns":{"type":"integer","minimum":2,"maximum":4},"showToggle":{"type":"boolean"}}}',
 '{"headline":"Pricing Plans","plans":[]}',
 '{"columns":3,"showToggle":false}', 24),

-- Social Proof Sections
('TESTIMONIALS', 'Testimonials', 'SOCIAL_PROOF', 'Customer testimonials display', 'message-square',
 '{"type":"object","properties":{"headline":{"type":"string"},"testimonials":{"type":"array","items":{"type":"object","properties":{"quote":{"type":"string"},"authorName":{"type":"string"},"authorTitle":{"type":"string"},"authorCompany":{"type":"string"},"authorImage":{"type":"string"},"rating":{"type":"integer","minimum":1,"maximum":5}}}}}}',
 '{"type":"object","properties":{"layout":{"type":"string","enum":["grid","slider","masonry"]},"columns":{"type":"integer","minimum":1,"maximum":4},"showRating":{"type":"boolean"},"showImage":{"type":"boolean"}}}',
 '{"headline":"What Our Clients Say","testimonials":[]}',
 '{"layout":"slider","columns":3,"showRating":true,"showImage":true}', 30),

('CLIENT_LOGOS', 'Client Logos', 'SOCIAL_PROOF', 'Logo carousel of clients', 'building-2',
 '{"type":"object","properties":{"headline":{"type":"string"},"logos":{"type":"array","items":{"type":"object","properties":{"imageUrl":{"type":"string"},"alt":{"type":"string"},"linkUrl":{"type":"string"}}}}}}',
 '{"type":"object","properties":{"layout":{"type":"string","enum":["static","carousel"]},"grayscale":{"type":"boolean"},"maxWidth":{"type":"integer"}}}',
 '{"headline":"Trusted By","logos":[]}',
 '{"layout":"carousel","grayscale":true,"maxWidth":120}', 31),

('CASE_STUDY_CARD', 'Case Study Card', 'SOCIAL_PROOF', 'Featured case study preview', 'file-text',
 '{"type":"object","properties":{"title":{"type":"string"},"client":{"type":"string"},"industry":{"type":"string"},"summary":{"type":"string"},"metrics":{"type":"array","items":{"type":"object","properties":{"label":{"type":"string"},"value":{"type":"string"}}}},"imageUrl":{"type":"string"},"linkUrl":{"type":"string"}}}',
 '{"type":"object","properties":{"layout":{"type":"string","enum":["horizontal","vertical"]},"showMetrics":{"type":"boolean"}}}',
 '{}', '{"layout":"horizontal","showMetrics":true}', 32),

-- Conversion Sections
('CTA_BANNER', 'CTA Banner', 'CONVERSION', 'Call-to-action banner', 'megaphone',
 '{"type":"object","properties":{"headline":{"type":"string"},"subheadline":{"type":"string"},"ctaText":{"type":"string"},"ctaUrl":{"type":"string"},"secondaryCtaText":{"type":"string"},"secondaryCtaUrl":{"type":"string"}}}',
 '{"type":"object","properties":{"backgroundColor":{"type":"string"},"textColor":{"type":"string"},"pattern":{"type":"string","enum":["none","dots","lines","gradient"]},"centered":{"type":"boolean"}}}',
 '{"headline":"Ready to Get Started?","ctaText":"Contact Us","ctaUrl":"/contact"}',
 '{"centered":true,"pattern":"none"}', 40),

('CTA_SECTION', 'CTA Section', 'CONVERSION', 'Larger call-to-action section', 'arrow-right-circle',
 '{"type":"object","properties":{"headline":{"type":"string"},"description":{"type":"string"},"ctaText":{"type":"string"},"ctaUrl":{"type":"string"},"imageUrl":{"type":"string"}}}',
 '{"type":"object","properties":{"layout":{"type":"string","enum":["centered","split"]},"backgroundColor":{"type":"string"}}}',
 '{"headline":"Take the Next Step","ctaText":"Get Started"}',
 '{"layout":"centered"}', 41),

('CONTACT_FORM', 'Contact Form', 'CONVERSION', 'Contact form with customizable fields', 'mail',
 '{"type":"object","properties":{"headline":{"type":"string"},"description":{"type":"string"},"submitText":{"type":"string"},"successMessage":{"type":"string"},"fields":{"type":"array","items":{"type":"object","properties":{"type":{"type":"string","enum":["text","email","phone","textarea","select"]},"label":{"type":"string"},"name":{"type":"string"},"required":{"type":"boolean"},"placeholder":{"type":"string"},"options":{"type":"array","items":{"type":"string"}}}}}}}',
 '{"type":"object","properties":{"layout":{"type":"string","enum":["stacked","inline","split"]},"showLabels":{"type":"boolean"}}}',
 '{"headline":"Get in Touch","submitText":"Send Message","fields":[{"type":"text","label":"Name","name":"name","required":true},{"type":"email","label":"Email","name":"email","required":true},{"type":"textarea","label":"Message","name":"message","required":true}]}',
 '{"layout":"stacked","showLabels":true}', 42),

('NEWSLETTER_SIGNUP', 'Newsletter Signup', 'CONVERSION', 'Email subscription form', 'send',
 '{"type":"object","properties":{"headline":{"type":"string"},"description":{"type":"string"},"placeholder":{"type":"string"},"buttonText":{"type":"string"},"successMessage":{"type":"string"}}}',
 '{"type":"object","properties":{"layout":{"type":"string","enum":["inline","stacked"]},"showName":{"type":"boolean"}}}',
 '{"headline":"Subscribe to Our Newsletter","buttonText":"Subscribe","placeholder":"Enter your email"}',
 '{"layout":"inline","showName":false}', 43),

-- FAQ Section
('FAQ_ACCORDION', 'FAQ Accordion', 'SEO', 'Frequently asked questions with expandable answers', 'help-circle',
 '{"type":"object","properties":{"headline":{"type":"string"},"description":{"type":"string"},"faqs":{"type":"array","items":{"type":"object","properties":{"question":{"type":"string"},"answer":{"type":"string"}}}}}}',
 '{"type":"object","properties":{"allowMultiple":{"type":"boolean"},"defaultOpen":{"type":"integer"},"showSchema":{"type":"boolean"}}}',
 '{"headline":"Frequently Asked Questions","faqs":[]}',
 '{"allowMultiple":false,"defaultOpen":0,"showSchema":true}', 50),

-- Blog Sections
('BLOG_LIST', 'Blog List', 'BLOG', 'List of blog posts', 'file-text',
 '{"type":"object","properties":{"headline":{"type":"string"},"showFilters":{"type":"boolean"}}}',
 '{"type":"object","properties":{"layout":{"type":"string","enum":["list","grid"]},"columns":{"type":"integer","minimum":1,"maximum":4},"postsPerPage":{"type":"integer"},"showExcerpt":{"type":"boolean"},"showAuthor":{"type":"boolean"},"showDate":{"type":"boolean"},"showCategory":{"type":"boolean"}}}',
 '{}', '{"layout":"grid","columns":3,"postsPerPage":9,"showExcerpt":true,"showAuthor":true,"showDate":true,"showCategory":true}', 60),

('BLOG_GRID', 'Blog Grid', 'BLOG', 'Grid of featured blog posts', 'grid-2x2',
 '{"type":"object","properties":{"headline":{"type":"string"},"postIds":{"type":"array","items":{"type":"string"}},"count":{"type":"integer"}}}',
 '{"type":"object","properties":{"columns":{"type":"integer","minimum":2,"maximum":4},"showExcerpt":{"type":"boolean"}}}',
 '{"headline":"Latest Articles"}',
 '{"columns":3,"showExcerpt":true}', 61),

('RELATED_POSTS', 'Related Posts', 'BLOG', 'Related blog posts section', 'link',
 '{"type":"object","properties":{"headline":{"type":"string"},"count":{"type":"integer"}}}',
 '{"type":"object","properties":{"layout":{"type":"string","enum":["grid","list"]},"columns":{"type":"integer","minimum":2,"maximum":4}}}',
 '{"headline":"Related Articles","count":3}',
 '{"layout":"grid","columns":3}', 62),

('AUTHOR_BIO', 'Author Bio', 'BLOG', 'Author biography section', 'user',
 '{"type":"object","properties":{"showSocial":{"type":"boolean"},"showMorePosts":{"type":"boolean"}}}',
 '{"type":"object","properties":{"layout":{"type":"string","enum":["horizontal","vertical"]}}}',
 '{}', '{"layout":"horizontal"}', 63),

-- Custom/Advanced
('HTML_BLOCK', 'Custom HTML', 'CUSTOM', 'Raw HTML content block', 'code',
 '{"type":"object","properties":{"html":{"type":"string"}}}',
 '{"type":"object","properties":{"containerClass":{"type":"string"},"fullWidth":{"type":"boolean"}}}',
 '{}', '{"fullWidth":false}', 90),

('EMBED', 'Embed', 'CONTENT', 'Embed external content (maps, widgets, etc.)', 'frame',
 '{"type":"object","properties":{"embedCode":{"type":"string"},"embedUrl":{"type":"string"},"title":{"type":"string"}}}',
 '{"type":"object","properties":{"aspectRatio":{"type":"string","enum":["16:9","4:3","1:1","auto"]},"maxWidth":{"type":"string"}}}',
 '{}', '{"aspectRatio":"16:9"}', 91),

('DIVIDER', 'Divider', 'LAYOUT', 'Visual section divider', 'minus',
 '{"type":"object","properties":{"style":{"type":"string","enum":["line","dots","space"]}}}',
 '{"type":"object","properties":{"height":{"type":"string","enum":["small","medium","large"]},"lineColor":{"type":"string"}}}',
 '{"style":"line"}', '{"height":"medium"}', 5),

('SPACER', 'Spacer', 'LAYOUT', 'Vertical spacing block', 'move-vertical',
 '{}',
 '{"type":"object","properties":{"height":{"type":"string","enum":["small","medium","large","xlarge"]},"mobileHeight":{"type":"string","enum":["small","medium","large","xlarge"]}}}',
 '{}', '{"height":"medium","mobileHeight":"small"}', 6);

-- ============================================
-- Functions for website management
-- ============================================

-- Function to increment page version on update
CREATE OR REPLACE FUNCTION increment_page_version()
RETURNS TRIGGER AS $$
BEGIN
    IF OLD.content IS DISTINCT FROM NEW.content OR
       OLD.meta_title IS DISTINCT FROM NEW.meta_title OR
       OLD.meta_description IS DISTINCT FROM NEW.meta_description THEN
        NEW.version := OLD.version + 1;
        NEW.has_unpublished_changes := TRUE;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_increment_page_version
    BEFORE UPDATE ON website_pages
    FOR EACH ROW EXECUTE FUNCTION increment_page_version();

-- Function to update website timestamp when pages change
CREATE OR REPLACE FUNCTION update_website_on_page_change()
RETURNS TRIGGER AS $$
BEGIN
    UPDATE websites SET updated_at = NOW()
    WHERE id = COALESCE(NEW.website_id, OLD.website_id);
    RETURN COALESCE(NEW, OLD);
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_update_website_on_page_change
    AFTER INSERT OR UPDATE OR DELETE ON website_pages
    FOR EACH ROW EXECUTE FUNCTION update_website_on_page_change();
