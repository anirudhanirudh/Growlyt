-- =====================================================
-- MOD-18: AI Video Content Engine - Database Schema
-- =====================================================
-- This migration creates all tables required for the video engine module
-- including AI providers, avatars, voice profiles, video projects, and analytics

-- Video status enum (using VARCHAR as per codebase convention)
-- Status values: DRAFT, GENERATING, READY, PUBLISHED, ARCHIVED, FAILED

-- Video format enum
-- Format values: LANDSCAPE, PORTRAIT, SQUARE

-- Video type enum
-- Type values: FULL_VIDEO, SHORT_FORM, TESTIMONIAL, EXPLAINER, TUTORIAL, PROMOTIONAL

-- Avatar type enum
-- Type values: STOCK, CUSTOM, PHOTO_AVATAR, INSTANT_PHOTO, VOICE_ONLY

-- Platform type enum
-- Platform values: YOUTUBE, TIKTOK, INSTAGRAM, LINKEDIN, FACEBOOK, TWITTER

-- Provider tier enum
-- Tier values: LOCAL_DEV, FREE_CLOUD, PAY_PER_USE, SELF_HOSTED

-- =====================================================
-- AI Provider Configuration Table
-- =====================================================
CREATE TABLE IF NOT EXISTS ai_video_providers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID REFERENCES organizations(id) ON DELETE CASCADE,

    -- Provider Info
    name VARCHAR(255) NOT NULL,
    provider_type VARCHAR(50) NOT NULL, -- AVATAR, TTS, STT, LLM, LIPSYNC
    provider_code VARCHAR(100) NOT NULL, -- HEYGEN, SYNTHESIA, CHATTERBOX, HALLO3, etc.

    -- Tier & Pricing
    tier VARCHAR(50) NOT NULL DEFAULT 'FREE_CLOUD', -- LOCAL_DEV, FREE_CLOUD, PAY_PER_USE, SELF_HOSTED
    cost_per_minute DECIMAL(10,4),
    cost_per_character DECIMAL(10,6),
    free_credits_monthly INTEGER DEFAULT 0,
    credits_used_this_month INTEGER DEFAULT 0,
    credits_reset_at TIMESTAMP WITH TIME ZONE,

    -- API Configuration
    api_key_encrypted TEXT,
    api_endpoint TEXT,
    webhook_url TEXT,
    additional_config JSONB DEFAULT '{}',

    -- Self-Hosted Configuration
    is_self_hosted BOOLEAN DEFAULT FALSE,
    self_hosted_endpoint TEXT,
    gpu_requirements TEXT,
    docker_image TEXT,
    health_check_endpoint TEXT,

    -- Provider Capabilities
    max_video_length_seconds INTEGER DEFAULT 600,
    supported_languages TEXT[] DEFAULT ARRAY['en'],
    supports_4k BOOLEAN DEFAULT FALSE,
    supports_gestures BOOLEAN DEFAULT FALSE,
    supports_emotions BOOLEAN DEFAULT FALSE,
    supports_instant_photo BOOLEAN DEFAULT FALSE,
    supports_voice_cloning BOOLEAN DEFAULT FALSE,
    supports_streaming BOOLEAN DEFAULT FALSE,
    avg_generation_time_seconds INTEGER,
    quality_score INTEGER DEFAULT 80, -- 0-100 quality rating
    latency_ms INTEGER,

    -- Failover Configuration
    priority INTEGER DEFAULT 1, -- Lower = higher priority
    is_enabled BOOLEAN DEFAULT TRUE,
    is_fallback BOOLEAN DEFAULT FALSE,
    fallback_provider_id UUID REFERENCES ai_video_providers(id),

    -- Usage Tracking
    total_requests INTEGER DEFAULT 0,
    total_videos_generated INTEGER DEFAULT 0,
    total_audio_generated_seconds DECIMAL(10,2) DEFAULT 0,
    total_cost_usd DECIMAL(10,2) DEFAULT 0,
    last_used_at TIMESTAMP WITH TIME ZONE,
    last_error TEXT,
    error_count INTEGER DEFAULT 0,
    last_health_check_at TIMESTAMP WITH TIME ZONE,
    health_status VARCHAR(50) DEFAULT 'UNKNOWN', -- HEALTHY, DEGRADED, UNHEALTHY, UNKNOWN

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_ai_video_providers_org ON ai_video_providers(organization_id);
CREATE INDEX idx_ai_video_providers_type ON ai_video_providers(provider_type);
CREATE INDEX idx_ai_video_providers_code ON ai_video_providers(provider_code);
CREATE INDEX idx_ai_video_providers_tier ON ai_video_providers(tier);
CREATE INDEX idx_ai_video_providers_priority ON ai_video_providers(priority);
CREATE INDEX idx_ai_video_providers_enabled ON ai_video_providers(is_enabled);

-- =====================================================
-- Voice Profiles Table
-- =====================================================
CREATE TABLE IF NOT EXISTS voice_profiles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID REFERENCES organizations(id) ON DELETE CASCADE,

    -- Voice Info
    name VARCHAR(255) NOT NULL,
    description TEXT,

    -- Characteristics
    gender VARCHAR(50),
    age_range VARCHAR(50),
    accent VARCHAR(100),
    language VARCHAR(50) NOT NULL DEFAULT 'en-US',

    -- Provider Info
    provider_id UUID REFERENCES ai_video_providers(id),
    provider_code VARCHAR(100) NOT NULL, -- ELEVENLABS, CHATTERBOX, OPENAI_TTS, etc.
    provider_voice_id VARCHAR(255),

    -- Settings
    default_speed DECIMAL(3,2) DEFAULT 1.0,
    default_pitch DECIMAL(3,2) DEFAULT 1.0,
    default_stability DECIMAL(3,2) DEFAULT 0.75,
    default_similarity_boost DECIMAL(3,2) DEFAULT 0.75,
    emotion_exaggeration DECIMAL(3,2) DEFAULT 0.5,
    cfg_weight DECIMAL(3,2) DEFAULT 0.5,

    -- Voice Cloning (for cloned voices)
    is_cloned BOOLEAN DEFAULT FALSE,
    reference_audio_url TEXT,
    reference_audio_duration_seconds INTEGER,
    clone_status VARCHAR(50), -- PENDING, PROCESSING, READY, FAILED

    -- Sample
    sample_audio_url TEXT,
    sample_text TEXT,

    -- Status
    is_stock BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    use_count INTEGER DEFAULT 0,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_voice_profiles_org ON voice_profiles(organization_id);
CREATE INDEX idx_voice_profiles_provider ON voice_profiles(provider_code);
CREATE INDEX idx_voice_profiles_language ON voice_profiles(language);
CREATE INDEX idx_voice_profiles_is_stock ON voice_profiles(is_stock);

-- =====================================================
-- Avatars Table (Enhanced for 100% Realistic Generation)
-- =====================================================
CREATE TABLE IF NOT EXISTS avatars (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID REFERENCES organizations(id) ON DELETE CASCADE,

    -- Avatar Info
    name VARCHAR(255) NOT NULL,
    avatar_type VARCHAR(50) NOT NULL, -- STOCK, CUSTOM, PHOTO_AVATAR, INSTANT_PHOTO, VOICE_ONLY
    description TEXT,

    -- Source Photo (for INSTANT_PHOTO and PHOTO_AVATAR types)
    source_photo_url TEXT,
    source_photo_key TEXT, -- MinIO storage key
    source_photo_quality_score INTEGER, -- AI-assessed quality 0-100
    photo_requirements_met JSONB DEFAULT '{"frontFacing": false, "goodLighting": false, "neutralExpression": false, "highResolution": false, "singleFace": false, "noOcclusion": false}',

    -- Appearance
    thumbnail_url TEXT,
    preview_video_url TEXT,
    gender VARCHAR(50),
    age_range VARCHAR(50),
    ethnicity VARCHAR(100),
    style VARCHAR(100), -- PROFESSIONAL, CASUAL, FORMAL, FRIENDLY

    -- Provider Info
    provider_id UUID REFERENCES ai_video_providers(id),
    provider_code VARCHAR(100) NOT NULL, -- HEYGEN, HALLO3, LIVEPORTRAIT, etc.
    provider_avatar_id VARCHAR(255),
    provider_model_version VARCHAR(100),

    -- Realism Features (100% Human-Like)
    realism_config JSONB DEFAULT '{
        "naturalBlinking": true,
        "breathingAnimation": true,
        "eyeMovement": true,
        "facialMicroExpressions": true,
        "lipSyncAccuracy": "high",
        "headMovement": true,
        "shoulderMovement": true,
        "handGestures": true,
        "emotionalExpressions": true
    }',

    -- Configuration
    default_voice_id UUID REFERENCES voice_profiles(id),
    gestures_enabled BOOLEAN DEFAULT TRUE,
    background_removal BOOLEAN DEFAULT TRUE,

    -- Advanced Settings
    emotion_style VARCHAR(50) DEFAULT 'NATURAL', -- NATURAL, ENTHUSIASTIC, PROFESSIONAL, FRIENDLY, SERIOUS
    gesture_intensity VARCHAR(50) DEFAULT 'MEDIUM', -- SUBTLE, MEDIUM, EXPRESSIVE
    eye_contact_mode VARCHAR(50) DEFAULT 'CAMERA', -- CAMERA, NATURAL, SCRIPT_FOLLOWING

    -- Status
    is_stock BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    generation_status VARCHAR(50) DEFAULT 'READY', -- PENDING, PROCESSING, READY, FAILED
    training_progress INTEGER DEFAULT 100,
    error_message TEXT,
    use_count INTEGER DEFAULT 0,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_avatars_org ON avatars(organization_id);
CREATE INDEX idx_avatars_type ON avatars(avatar_type);
CREATE INDEX idx_avatars_provider ON avatars(provider_code);
CREATE INDEX idx_avatars_is_stock ON avatars(is_stock);

-- =====================================================
-- Video Templates Table
-- =====================================================
CREATE TABLE IF NOT EXISTS video_templates (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID REFERENCES organizations(id) ON DELETE CASCADE,

    -- Template Info
    name VARCHAR(255) NOT NULL,
    description TEXT,
    thumbnail_url TEXT,
    preview_url TEXT,

    -- Configuration
    video_type VARCHAR(50) NOT NULL, -- FULL_VIDEO, SHORT_FORM, TESTIMONIAL, EXPLAINER, TUTORIAL, PROMOTIONAL
    video_format VARCHAR(50) NOT NULL, -- LANDSCAPE, PORTRAIT, SQUARE
    duration_seconds INTEGER,

    -- Style
    style_config JSONB DEFAULT '{}', -- colors, fonts, transitions
    scene_config JSONB DEFAULT '[]', -- scene templates

    -- Elements
    has_avatar BOOLEAN DEFAULT TRUE,
    has_background_music BOOLEAN DEFAULT TRUE,
    has_captions BOOLEAN DEFAULT TRUE,
    has_logo BOOLEAN DEFAULT TRUE,
    has_cta BOOLEAN DEFAULT TRUE,

    -- Status
    is_stock BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    use_count INTEGER DEFAULT 0,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_video_templates_org ON video_templates(organization_id);
CREATE INDEX idx_video_templates_type ON video_templates(video_type);

-- =====================================================
-- Video Projects Table
-- =====================================================
CREATE TABLE IF NOT EXISTS video_projects (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Project Info
    title VARCHAR(500) NOT NULL,
    description TEXT,

    -- Source Content
    source_type VARCHAR(100), -- ARTICLE, SCRIPT, BLOG_POST, MANUAL
    source_article_id UUID REFERENCES articles(id),
    source_content TEXT,

    -- Configuration
    video_type VARCHAR(50) NOT NULL, -- FULL_VIDEO, SHORT_FORM, etc.
    video_format VARCHAR(50) NOT NULL, -- LANDSCAPE, PORTRAIT, SQUARE
    target_duration_seconds INTEGER,
    language VARCHAR(50) DEFAULT 'en-US',

    -- Assets
    avatar_id UUID REFERENCES avatars(id),
    voice_id UUID REFERENCES voice_profiles(id),
    template_id UUID REFERENCES video_templates(id),

    -- Style
    style_config JSONB DEFAULT '{}',
    brand_config JSONB DEFAULT '{}', -- logo, colors, fonts

    -- Script
    script TEXT,
    script_sections JSONB DEFAULT '[]',

    -- Generation Options
    quality VARCHAR(50) DEFAULT 'HIGH', -- DRAFT, STANDARD, HIGH, 4K
    generate_captions BOOLEAN DEFAULT TRUE,
    caption_style VARCHAR(50) DEFAULT 'BURNED_IN', -- BURNED_IN, SRT_FILE, BOTH
    include_background_music BOOLEAN DEFAULT TRUE,
    background_music_volume DECIMAL(3,2) DEFAULT 0.2,

    -- Provider Used
    provider_id UUID REFERENCES ai_video_providers(id),
    provider_code VARCHAR(100),

    -- Status
    status VARCHAR(50) DEFAULT 'DRAFT', -- DRAFT, GENERATING, READY, PUBLISHED, ARCHIVED, FAILED
    progress INTEGER DEFAULT 0,
    current_step VARCHAR(255),
    error_message TEXT,

    -- Output
    output_url TEXT,
    output_url_webm TEXT,
    output_thumbnail_url TEXT,
    output_thumbnails JSONB DEFAULT '[]',
    output_captions_srt_url TEXT,
    output_duration_seconds INTEGER,
    output_file_size_bytes BIGINT,
    output_resolution VARCHAR(50),

    -- Quality Scores
    lip_sync_score INTEGER,
    realism_score INTEGER,
    overall_quality_score INTEGER,

    -- Cost Tracking
    generation_cost_usd DECIMAL(10,4),
    credits_used INTEGER,

    -- Timestamps
    generation_started_at TIMESTAMP WITH TIME ZONE,
    generation_completed_at TIMESTAMP WITH TIME ZONE,
    processing_time_seconds INTEGER,

    created_by UUID REFERENCES users(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_video_projects_org ON video_projects(organization_id);
CREATE INDEX idx_video_projects_status ON video_projects(status);
CREATE INDEX idx_video_projects_type ON video_projects(video_type);
CREATE INDEX idx_video_projects_source ON video_projects(source_article_id);
CREATE INDEX idx_video_projects_created_by ON video_projects(created_by);

-- =====================================================
-- Video Scenes Table
-- =====================================================
CREATE TABLE IF NOT EXISTS video_scenes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id UUID NOT NULL REFERENCES video_projects(id) ON DELETE CASCADE,

    -- Scene Info
    scene_number INTEGER NOT NULL,
    scene_type VARCHAR(100) NOT NULL, -- INTRO, CONTENT, TRANSITION, OUTRO, B_ROLL

    -- Content
    script_text TEXT,
    duration_seconds DECIMAL(10,2),

    -- Visual
    avatar_id UUID REFERENCES avatars(id),
    background_type VARCHAR(100), -- SOLID, IMAGE, VIDEO, SCREEN_RECORD, BLUR, TRANSPARENT
    background_asset_url TEXT,
    background_config JSONB DEFAULT '{}',

    -- Audio
    voice_id UUID REFERENCES voice_profiles(id),
    audio_url TEXT,
    background_music_url TEXT,
    background_music_volume DECIMAL(3,2) DEFAULT 0.2,

    -- Text Overlays
    text_overlays JSONB DEFAULT '[]', -- [{text, position, style, timing}]

    -- Media
    media_assets JSONB DEFAULT '[]', -- [{type, url, position, timing}]

    -- Transitions
    transition_in VARCHAR(100),
    transition_out VARCHAR(100),
    transition_duration_ms INTEGER DEFAULT 500,

    -- Status
    is_generated BOOLEAN DEFAULT FALSE,
    scene_url TEXT,
    generation_status VARCHAR(50), -- PENDING, GENERATING, READY, FAILED
    error_message TEXT,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(project_id, scene_number)
);

CREATE INDEX idx_video_scenes_project ON video_scenes(project_id);
CREATE INDEX idx_video_scenes_type ON video_scenes(scene_type);

-- =====================================================
-- Video Platform Connections Table
-- =====================================================
CREATE TABLE IF NOT EXISTS video_platform_connections (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Platform Info
    platform VARCHAR(50) NOT NULL, -- YOUTUBE, TIKTOK, INSTAGRAM, LINKEDIN, FACEBOOK, TWITTER
    account_name VARCHAR(255),
    account_id VARCHAR(255),
    channel_id VARCHAR(255),
    channel_name VARCHAR(255),
    channel_thumbnail_url TEXT,

    -- Authentication
    access_token TEXT,
    refresh_token TEXT,
    token_expires_at TIMESTAMP WITH TIME ZONE,
    scopes TEXT[],

    -- Settings
    default_visibility VARCHAR(50) DEFAULT 'PUBLIC', -- PUBLIC, PRIVATE, UNLISTED
    auto_publish BOOLEAN DEFAULT FALSE,
    default_playlist_id VARCHAR(255),
    default_category VARCHAR(100),

    -- Status
    is_connected BOOLEAN DEFAULT TRUE,
    last_used_at TIMESTAMP WITH TIME ZONE,
    last_sync_at TIMESTAMP WITH TIME ZONE,
    connection_error TEXT,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(organization_id, platform)
);

CREATE INDEX idx_video_platform_connections_org ON video_platform_connections(organization_id);
CREATE INDEX idx_video_platform_connections_platform ON video_platform_connections(platform);

-- =====================================================
-- Published Videos Table
-- =====================================================
CREATE TABLE IF NOT EXISTS published_videos (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id UUID NOT NULL REFERENCES video_projects(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    connection_id UUID REFERENCES video_platform_connections(id),

    -- Publish Info
    platform VARCHAR(50) NOT NULL, -- YOUTUBE, TIKTOK, INSTAGRAM, etc.
    platform_video_id VARCHAR(255),
    platform_url TEXT,

    -- Metadata
    title VARCHAR(500) NOT NULL,
    description TEXT,
    tags TEXT[],
    thumbnail_url TEXT,

    -- SEO (YouTube specific)
    seo_title VARCHAR(255),
    seo_description TEXT,
    category VARCHAR(100),
    playlist_id VARCHAR(255),

    -- Settings
    visibility VARCHAR(50) DEFAULT 'PUBLIC', -- PUBLIC, PRIVATE, UNLISTED
    scheduled_at TIMESTAMP WITH TIME ZONE,

    -- Status
    status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, UPLOADING, PROCESSING, PUBLISHED, FAILED, REMOVED
    upload_progress INTEGER DEFAULT 0,
    published_at TIMESTAMP WITH TIME ZONE,
    error_message TEXT,

    -- Analytics (synced from platform)
    view_count INTEGER DEFAULT 0,
    like_count INTEGER DEFAULT 0,
    dislike_count INTEGER DEFAULT 0,
    comment_count INTEGER DEFAULT 0,
    share_count INTEGER DEFAULT 0,
    watch_time_seconds BIGINT DEFAULT 0,
    avg_view_duration_seconds INTEGER,
    avg_view_percentage DECIMAL(5,2),
    click_through_rate DECIMAL(5,4),
    impressions INTEGER DEFAULT 0,

    -- Engagement
    subscribers_gained INTEGER DEFAULT 0,
    subscribers_lost INTEGER DEFAULT 0,

    last_synced_at TIMESTAMP WITH TIME ZONE,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(project_id, platform)
);

CREATE INDEX idx_published_videos_org ON published_videos(organization_id);
CREATE INDEX idx_published_videos_project ON published_videos(project_id);
CREATE INDEX idx_published_videos_platform ON published_videos(platform);
CREATE INDEX idx_published_videos_status ON published_videos(status);

-- =====================================================
-- Video Assets Library Table
-- =====================================================
CREATE TABLE IF NOT EXISTS video_assets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Asset Info
    name VARCHAR(255) NOT NULL,
    asset_type VARCHAR(100) NOT NULL, -- VIDEO, IMAGE, AUDIO, MUSIC, LOGO, BACKGROUND
    description TEXT,

    -- File Info
    file_url TEXT NOT NULL,
    file_key TEXT, -- MinIO storage key
    file_size_bytes BIGINT,
    mime_type VARCHAR(100),
    duration_seconds DECIMAL(10,2), -- for audio/video
    dimensions VARCHAR(50), -- WxH for images/video

    -- Metadata
    tags TEXT[],
    is_stock BOOLEAN DEFAULT FALSE,
    source VARCHAR(255), -- UPLOAD, STOCK_LIBRARY, GENERATED, PEXELS, PIXABAY
    license_type VARCHAR(100),
    attribution TEXT,

    -- Usage
    use_count INTEGER DEFAULT 0,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_video_assets_org ON video_assets(organization_id);
CREATE INDEX idx_video_assets_type ON video_assets(asset_type);

-- =====================================================
-- Short-Form Content Queue Table
-- =====================================================
CREATE TABLE IF NOT EXISTS short_form_queue (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    project_id UUID REFERENCES video_projects(id) ON DELETE CASCADE,

    -- Content
    source_article_id UUID REFERENCES articles(id),
    hook_text TEXT NOT NULL,
    script TEXT NOT NULL,

    -- Configuration
    target_platforms TEXT[] NOT NULL, -- ['TIKTOK', 'INSTAGRAM', 'YOUTUBE']
    video_format VARCHAR(50) DEFAULT 'PORTRAIT', -- PORTRAIT, SQUARE
    target_duration_seconds INTEGER DEFAULT 60,

    -- Assets
    avatar_id UUID REFERENCES avatars(id),
    voice_id UUID REFERENCES voice_profiles(id),

    -- Style
    caption_style VARCHAR(50) DEFAULT 'ANIMATED', -- ANIMATED, STATIC, KARAOKE
    music_style VARCHAR(50), -- UPBEAT, CALM, ENERGETIC, DRAMATIC

    -- Status
    status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, GENERATING, READY, PUBLISHED, FAILED
    progress INTEGER DEFAULT 0,
    error_message TEXT,

    -- Output
    video_url TEXT,
    thumbnail_url TEXT,

    -- Scheduling
    scheduled_at TIMESTAMP WITH TIME ZONE,

    -- Quality
    hook_score INTEGER, -- AI-assessed hook effectiveness
    engagement_prediction INTEGER, -- Predicted engagement score

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_short_form_queue_org ON short_form_queue(organization_id);
CREATE INDEX idx_short_form_queue_status ON short_form_queue(status);
CREATE INDEX idx_short_form_queue_source ON short_form_queue(source_article_id);

-- =====================================================
-- Video Generation Tasks Table (for async processing)
-- =====================================================
CREATE TABLE IF NOT EXISTS video_generation_tasks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,

    -- Task Info
    task_type VARCHAR(50) NOT NULL, -- FULL_VIDEO, SCENE, SHORT_FORM, AVATAR_PREVIEW, VOICE_SYNTHESIS, LIPSYNC
    entity_id UUID NOT NULL, -- project_id, scene_id, etc.
    entity_type VARCHAR(50) NOT NULL, -- VIDEO_PROJECT, VIDEO_SCENE, SHORT_FORM, etc.

    -- Provider
    provider_id UUID REFERENCES ai_video_providers(id),
    provider_code VARCHAR(100),
    provider_task_id VARCHAR(255), -- External task ID from provider

    -- Status
    status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, QUEUED, PROCESSING, COMPLETED, FAILED, CANCELLED
    progress INTEGER DEFAULT 0,
    current_step VARCHAR(255),

    -- Input
    input_data JSONB,

    -- Output
    output_data JSONB,
    output_url TEXT,

    -- Error Handling
    error_message TEXT,
    error_code VARCHAR(100),
    retry_count INTEGER DEFAULT 0,
    max_retries INTEGER DEFAULT 3,

    -- Timing
    queued_at TIMESTAMP WITH TIME ZONE,
    started_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    estimated_completion_at TIMESTAMP WITH TIME ZONE,
    processing_time_seconds INTEGER,

    -- Cost
    estimated_cost_usd DECIMAL(10,4),
    actual_cost_usd DECIMAL(10,4),
    credits_estimated INTEGER,
    credits_used INTEGER,

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_video_gen_tasks_org ON video_generation_tasks(organization_id);
CREATE INDEX idx_video_gen_tasks_status ON video_generation_tasks(status);
CREATE INDEX idx_video_gen_tasks_entity ON video_generation_tasks(entity_id, entity_type);
CREATE INDEX idx_video_gen_tasks_provider ON video_generation_tasks(provider_code);

-- =====================================================
-- Video Analytics Snapshots Table
-- =====================================================
CREATE TABLE IF NOT EXISTS video_analytics_snapshots (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    published_video_id UUID REFERENCES published_videos(id) ON DELETE CASCADE,

    -- Snapshot Date
    snapshot_date DATE NOT NULL,

    -- Metrics
    views INTEGER DEFAULT 0,
    watch_time_seconds BIGINT DEFAULT 0,
    avg_view_duration_seconds INTEGER,
    avg_view_percentage DECIMAL(5,2),
    likes INTEGER DEFAULT 0,
    dislikes INTEGER DEFAULT 0,
    comments INTEGER DEFAULT 0,
    shares INTEGER DEFAULT 0,
    subscribers_gained INTEGER DEFAULT 0,
    subscribers_lost INTEGER DEFAULT 0,
    impressions INTEGER DEFAULT 0,
    click_through_rate DECIMAL(5,4),

    -- Traffic Sources (for YouTube)
    traffic_sources JSONB DEFAULT '{}', -- {browse: 30, search: 25, suggested: 20, external: 15, other: 10}

    -- Demographics
    demographics JSONB DEFAULT '{}', -- {age: {...}, gender: {...}, geography: {...}}

    -- Device Types
    devices JSONB DEFAULT '{}', -- {mobile: 60, desktop: 30, tablet: 8, tv: 2}

    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    UNIQUE(published_video_id, snapshot_date)
);

CREATE INDEX idx_video_analytics_org ON video_analytics_snapshots(organization_id);
CREATE INDEX idx_video_analytics_published ON video_analytics_snapshots(published_video_id);
CREATE INDEX idx_video_analytics_date ON video_analytics_snapshots(snapshot_date);

-- =====================================================
-- Seed Default Providers (System-wide)
-- =====================================================
INSERT INTO ai_video_providers (
    id, organization_id, name, provider_type, provider_code, tier,
    cost_per_minute, is_self_hosted, max_video_length_seconds,
    supported_languages, supports_4k, supports_gestures, supports_emotions,
    supports_instant_photo, quality_score, avg_generation_time_seconds,
    priority, is_enabled, is_fallback
) VALUES
-- TTS Providers
(gen_random_uuid(), NULL, 'Chatterbox Turbo', 'TTS', 'CHATTERBOX', 'LOCAL_DEV',
    0, FALSE, NULL, ARRAY['en', 'es', 'fr', 'de', 'it', 'pt', 'zh', 'ja', 'ko'],
    FALSE, FALSE, TRUE, FALSE, 95, 2, 1, TRUE, FALSE),

(gen_random_uuid(), NULL, 'Orpheus TTS', 'TTS', 'ORPHEUS', 'LOCAL_DEV',
    0, FALSE, NULL, ARRAY['en'], FALSE, FALSE, TRUE, FALSE, 93, 1, 2, TRUE, FALSE),

(gen_random_uuid(), NULL, 'Fish Audio S1', 'TTS', 'FISH_AUDIO', 'LOCAL_DEV',
    0, FALSE, NULL, ARRAY['en', 'zh', 'ja'], FALSE, FALSE, TRUE, FALSE, 96, 3, 3, TRUE, FALSE),

(gen_random_uuid(), NULL, 'Edge TTS', 'TTS', 'EDGE_TTS', 'FREE_CLOUD',
    0, FALSE, NULL, ARRAY['en', 'es', 'fr', 'de', 'it', 'pt', 'zh', 'ja', 'ko', 'ar', 'hi'],
    FALSE, FALSE, FALSE, FALSE, 75, 1, 10, TRUE, TRUE),

(gen_random_uuid(), NULL, 'ElevenLabs', 'TTS', 'ELEVENLABS', 'PAY_PER_USE',
    NULL, FALSE, NULL, ARRAY['en', 'es', 'fr', 'de', 'it', 'pt', 'zh', 'ja', 'ko', 'ar', 'hi', 'pl', 'nl'],
    FALSE, FALSE, TRUE, FALSE, 95, 2, 20, TRUE, FALSE),

-- Avatar Providers
(gen_random_uuid(), NULL, 'Hallo3', 'AVATAR', 'HALLO3', 'FREE_CLOUD',
    0, FALSE, 300, ARRAY['en'], TRUE, FALSE, TRUE, TRUE, 90, 120, 1, TRUE, FALSE),

(gen_random_uuid(), NULL, 'HunyuanVideo Avatar', 'AVATAR', 'HUNYUANVIDEO', 'FREE_CLOUD',
    0, FALSE, 300, ARRAY['en', 'zh'], TRUE, FALSE, TRUE, TRUE, 88, 180, 2, TRUE, FALSE),

(gen_random_uuid(), NULL, 'LivePortrait', 'AVATAR', 'LIVEPORTRAIT', 'FREE_CLOUD',
    0, FALSE, 600, ARRAY['en'], TRUE, FALSE, TRUE, TRUE, 85, 30, 3, TRUE, FALSE),

(gen_random_uuid(), NULL, 'SadTalker', 'AVATAR', 'SADTALKER', 'FREE_CLOUD',
    0, FALSE, 300, ARRAY['en'], FALSE, FALSE, FALSE, TRUE, 70, 60, 10, TRUE, TRUE),

(gen_random_uuid(), NULL, 'HeyGen Avatar IV', 'AVATAR', 'HEYGEN', 'PAY_PER_USE',
    0.10, FALSE, 600, ARRAY['en', 'es', 'fr', 'de', 'it', 'pt', 'zh', 'ja', 'ko', 'ar', 'hi'],
    TRUE, TRUE, TRUE, TRUE, 98, 60, 20, TRUE, FALSE),

-- STT Providers
(gen_random_uuid(), NULL, 'Whisper MLX', 'STT', 'WHISPER_MLX', 'LOCAL_DEV',
    0, FALSE, NULL, ARRAY['en', 'es', 'fr', 'de', 'it', 'pt', 'zh', 'ja', 'ko', 'ar', 'hi'],
    FALSE, FALSE, FALSE, FALSE, 95, 10, 1, TRUE, FALSE),

(gen_random_uuid(), NULL, 'HuggingFace Whisper', 'STT', 'HF_WHISPER', 'FREE_CLOUD',
    0, FALSE, NULL, ARRAY['en', 'es', 'fr', 'de', 'it', 'pt', 'zh', 'ja', 'ko', 'ar', 'hi'],
    FALSE, FALSE, FALSE, FALSE, 95, 30, 2, TRUE, TRUE),

-- LLM Providers
(gen_random_uuid(), NULL, 'Groq LLM', 'LLM', 'GROQ', 'FREE_CLOUD',
    0, FALSE, NULL, ARRAY['en'], FALSE, FALSE, FALSE, FALSE, 90, 2, 1, TRUE, FALSE),

(gen_random_uuid(), NULL, 'Ollama', 'LLM', 'OLLAMA', 'LOCAL_DEV',
    0, TRUE, NULL, ARRAY['en'], FALSE, FALSE, FALSE, FALSE, 85, 5, 2, TRUE, TRUE),

-- Lip-Sync Providers
(gen_random_uuid(), NULL, 'Sync.so', 'LIPSYNC', 'SYNC_SO', 'PAY_PER_USE',
    0.05, FALSE, 600, ARRAY['en'], TRUE, FALSE, TRUE, FALSE, 98, 60, 1, TRUE, FALSE),

(gen_random_uuid(), NULL, 'Wav2Lip', 'LIPSYNC', 'WAV2LIP', 'SELF_HOSTED',
    0, TRUE, NULL, ARRAY['en'], FALSE, FALSE, FALSE, FALSE, 88, 30, 2, TRUE, TRUE)

ON CONFLICT DO NOTHING;

-- =====================================================
-- Seed Stock Avatars
-- =====================================================
INSERT INTO avatars (
    id, organization_id, name, avatar_type, description,
    gender, age_range, style, provider_code, is_stock, is_active
) VALUES
(gen_random_uuid(), NULL, 'Sarah - Professional', 'STOCK', 'Professional female presenter, ideal for corporate and educational content',
    'Female', '30-40', 'PROFESSIONAL', 'LIVEPORTRAIT', TRUE, TRUE),
(gen_random_uuid(), NULL, 'James - Executive', 'STOCK', 'Executive male presenter, perfect for business and financial content',
    'Male', '40-50', 'PROFESSIONAL', 'LIVEPORTRAIT', TRUE, TRUE),
(gen_random_uuid(), NULL, 'Emma - Friendly', 'STOCK', 'Friendly female presenter, great for lifestyle and wellness content',
    'Female', '25-35', 'FRIENDLY', 'LIVEPORTRAIT', TRUE, TRUE),
(gen_random_uuid(), NULL, 'Michael - Tech Expert', 'STOCK', 'Tech-savvy male presenter, ideal for software and technology content',
    'Male', '30-40', 'CASUAL', 'LIVEPORTRAIT', TRUE, TRUE),
(gen_random_uuid(), NULL, 'Lisa - Educator', 'STOCK', 'Warm female presenter, excellent for educational and training content',
    'Female', '35-45', 'FRIENDLY', 'LIVEPORTRAIT', TRUE, TRUE)
ON CONFLICT DO NOTHING;

-- =====================================================
-- Seed Stock Voice Profiles
-- =====================================================
INSERT INTO voice_profiles (
    id, organization_id, name, description, gender, age_range, accent, language,
    provider_code, is_stock, is_active
) VALUES
(gen_random_uuid(), NULL, 'Sarah - American Professional', 'Clear, professional American female voice', 'Female', '30-40', 'American', 'en-US', 'CHATTERBOX', TRUE, TRUE),
(gen_random_uuid(), NULL, 'James - British Executive', 'Authoritative British male voice', 'Male', '40-50', 'British', 'en-GB', 'CHATTERBOX', TRUE, TRUE),
(gen_random_uuid(), NULL, 'Emma - Friendly American', 'Warm, friendly American female voice', 'Female', '25-35', 'American', 'en-US', 'CHATTERBOX', TRUE, TRUE),
(gen_random_uuid(), NULL, 'Michael - Tech American', 'Energetic American male voice', 'Male', '30-40', 'American', 'en-US', 'CHATTERBOX', TRUE, TRUE),
(gen_random_uuid(), NULL, 'Sofia - Spanish', 'Clear Spanish female voice', 'Female', '30-40', 'Castilian', 'es-ES', 'CHATTERBOX', TRUE, TRUE),
(gen_random_uuid(), NULL, 'Hans - German', 'Professional German male voice', 'Male', '35-45', 'German', 'de-DE', 'CHATTERBOX', TRUE, TRUE)
ON CONFLICT DO NOTHING;

-- =====================================================
-- Seed Video Templates
-- =====================================================
INSERT INTO video_templates (
    id, organization_id, name, description, video_type, video_format,
    duration_seconds, has_avatar, has_background_music, has_captions,
    has_logo, has_cta, is_stock, is_active,
    style_config
) VALUES
(gen_random_uuid(), NULL, 'Corporate Explainer', 'Professional template for business explanations', 'EXPLAINER', 'LANDSCAPE',
    180, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE,
    '{"primaryColor": "#0ea5e9", "secondaryColor": "#1e293b", "fontFamily": "Inter", "transitionStyle": "fade"}'),
(gen_random_uuid(), NULL, 'Tutorial Guide', 'Step-by-step tutorial template', 'TUTORIAL', 'LANDSCAPE',
    300, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE,
    '{"primaryColor": "#10b981", "secondaryColor": "#064e3b", "fontFamily": "Inter", "transitionStyle": "slide"}'),
(gen_random_uuid(), NULL, 'TikTok Hook', 'Attention-grabbing short-form template', 'SHORT_FORM', 'PORTRAIT',
    60, TRUE, TRUE, TRUE, FALSE, TRUE, TRUE, TRUE,
    '{"primaryColor": "#f43f5e", "secondaryColor": "#1c1917", "fontFamily": "Poppins", "captionStyle": "animated"}'),
(gen_random_uuid(), NULL, 'Product Demo', 'Product showcase template', 'PROMOTIONAL', 'LANDSCAPE',
    120, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE,
    '{"primaryColor": "#8b5cf6", "secondaryColor": "#1e1b4b", "fontFamily": "Inter", "transitionStyle": "zoom"}'),
(gen_random_uuid(), NULL, 'Testimonial Spotlight', 'Customer testimonial template', 'TESTIMONIAL', 'LANDSCAPE',
    90, TRUE, TRUE, TRUE, TRUE, FALSE, TRUE, TRUE,
    '{"primaryColor": "#f59e0b", "secondaryColor": "#451a03", "fontFamily": "Inter", "transitionStyle": "fade"}')
ON CONFLICT DO NOTHING;

-- Add trigger for updated_at
CREATE OR REPLACE FUNCTION update_video_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER update_video_projects_updated_at
    BEFORE UPDATE ON video_projects
    FOR EACH ROW EXECUTE FUNCTION update_video_updated_at();

CREATE TRIGGER update_video_scenes_updated_at
    BEFORE UPDATE ON video_scenes
    FOR EACH ROW EXECUTE FUNCTION update_video_updated_at();

CREATE TRIGGER update_avatars_updated_at
    BEFORE UPDATE ON avatars
    FOR EACH ROW EXECUTE FUNCTION update_video_updated_at();

CREATE TRIGGER update_voice_profiles_updated_at
    BEFORE UPDATE ON voice_profiles
    FOR EACH ROW EXECUTE FUNCTION update_video_updated_at();

CREATE TRIGGER update_video_templates_updated_at
    BEFORE UPDATE ON video_templates
    FOR EACH ROW EXECUTE FUNCTION update_video_updated_at();

CREATE TRIGGER update_ai_video_providers_updated_at
    BEFORE UPDATE ON ai_video_providers
    FOR EACH ROW EXECUTE FUNCTION update_video_updated_at();

CREATE TRIGGER update_video_platform_connections_updated_at
    BEFORE UPDATE ON video_platform_connections
    FOR EACH ROW EXECUTE FUNCTION update_video_updated_at();

CREATE TRIGGER update_published_videos_updated_at
    BEFORE UPDATE ON published_videos
    FOR EACH ROW EXECUTE FUNCTION update_video_updated_at();

CREATE TRIGGER update_video_generation_tasks_updated_at
    BEFORE UPDATE ON video_generation_tasks
    FOR EACH ROW EXECUTE FUNCTION update_video_updated_at();

-- =====================================================
-- End of MOD-18 Video Engine Schema
-- =====================================================
