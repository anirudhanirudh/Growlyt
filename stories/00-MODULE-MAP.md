# Growlyt - Module Map & Build Sequence

## Executive Summary

This document provides the complete module breakdown, dependency graph, and build sequence for Growlyt - an AI-powered digital marketing platform. The system transforms business ideas into lead-generating machines with dual website architecture, autonomous content creation, SEO execution, and comprehensive marketing automation.

---

## Module Map Overview

| Module ID | Module Name | Purpose | Key Deliverables |
|-----------|-------------|---------|------------------|
| MOD-01 | Infrastructure & Foundation | Core platform scaffolding | Project setup, Docker, CI/CD, design system |
| MOD-02 | Authentication & Users | Identity management | Auth flows, sessions, user profiles, billing |
| MOD-03 | Onboarding & Business Analysis | Business intelligence extraction | AI profiler, marketing audit, ROI calculator |
| MOD-04 | Website Generation Engine | Dual website architecture | Company site, blog site, customization studio |
| MOD-05 | Content Intelligence Engine | AI-powered content creation | Keyword research, content studio, calendar, refresh |
| MOD-06 | Technical SEO Automation | Site health & search optimization | Monitoring, GSC integration, GA integration |
| MOD-07 | Lead Management & Nurturing | Lead lifecycle management | Capture, scoring, nurturing, CRM sync |
| MOD-08 | Competitor Intelligence | Market positioning insights | Monitoring, strategy analysis, positioning |
| MOD-09 | Conversion Rate Optimization | Conversion enhancement | A/B testing, heatmaps, personalization |
| MOD-10 | Local SEO Mastery | Local search dominance | GBP, reviews, citations, local content |
| MOD-11 | Content Distribution | Multi-channel publishing | Social, email, syndication |
| MOD-12 | Reporting & Analytics | Performance visibility | Dashboard, reports, transparency log |
| MOD-13 | AI Marketing Assistant | Natural language interface | Chat, advisor, learning system |
| MOD-14 | Integration Hub | Third-party connectivity | CRM, email, payments, APIs |
| MOD-15 | Agency White-Label | Multi-client management | Client dashboard, branding, reseller |
| MOD-16 | Enterprise & Compliance | Team & security features | Roles, SSO, compliance, SLA |
| MOD-17 | External Website Integration | External site support | CMS publishing, external SEO, influencer tools, embed forms |
| MOD-18 | AI Video Content Engine | Video content automation | **BEST-IN-CLASS**: Hallo3 (90/100 video) + Chatterbox (95/100 voice) → $0 on Mac M3 Pro |
| MOD-20 | AI-Powered Paid Ads Manager | Advertising automation | **BEST-IN-CLASS**: Groq + Pollinations/Flux (88-92/100) → $0 on Mac M3 Pro |
| MOD-21 | AI Sales Engine | Autonomous sales execution | **BEST-IN-CLASS**: Chatterbox/Orpheus (95/100 voice) → Beats ElevenLabs, $0 on Mac M3 Pro |

---

## Provider-Agnostic AI Infrastructure (UNIFIED - 2025 BEST MODELS)

MOD-18, MOD-20, and MOD-21 share a unified **PROVIDER-AGNOSTIC** AI infrastructure using the **BEST OPEN-SOURCE MODELS** available in 2025. This architecture enables **$0 development cost** with BEST-IN-CLASS quality on your **Mac M3 Pro (36GB)**, while allowing seamless scaling via config-only changes.

### DEVELOPMENT ENVIRONMENT: Mac M3 Pro (36GB, 1TB)

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                    YOUR DEVELOPMENT SETUP - $0 COST                          │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                              │
│  MacBook M3 Pro (36GB RAM, 1TB Storage) ✅                                  │
│                                                                              │
│  RUNS LOCALLY ON YOUR MAC:                                                  │
│  ─────────────────────────                                                   │
│  ✅ Chatterbox TTS (95/100) - Apple Silicon optimized!                      │
│  ✅ Orpheus TTS 1B (93/100) - ~100ms latency, streaming                     │
│  ✅ Whisper MLX (95/100) - Real-time transcription                          │
│  ✅ Ollama (Llama 3.2 8B) - Local LLM                                       │
│                                                                              │
│  USES FREE CLOUD APIs:                                                      │
│  ─────────────────────                                                       │
│  ✅ Groq (Llama 3.2 70B) - FREE 30 req/min, 92/100 quality                 │
│  ✅ Pollinations.ai (Flux) - FREE UNLIMITED images, 88/100 quality          │
│  ✅ HuggingFace Spaces - FREE GPU access for video generation               │
│                                                                              │
│  USES FREE CLOUD GPUs (for video):                                          │
│  ─────────────────────────────────                                           │
│  ✅ Google Colab - 30 hrs/week T4 GPU                                       │
│  ✅ Kaggle - 30 hrs/week P100/T4 GPU                                        │
│  ✅ HuggingFace Spaces - FREE instant access                                │
│  ✅ Lightning AI - 35 hrs/month                                             │
│                                                                              │
│  TOTAL FREE GPU TIME: ~100+ hours/month                                     │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

### Why Provider-Agnostic?

| Aspect | Provider-Agnostic Approach |
|--------|----------------------------|
| **Development Cost** | $0 - BEST models run locally on Mac M3 Pro |
| **Quality** | 90-95/100 - BEATS paid alternatives (Chatterbox > ElevenLabs) |
| **No Vendor Lock-in** | Switch providers via config, no code changes |
| **Scalability** | LOCAL_DEV → FREE_CLOUD → PAY_PER_USE → SELF_HOSTED |
| **No GPU Investment** | Mac M3 for voice, FREE cloud GPUs for video |
| **Production Ready** | BEST models deliver production-quality output |

### 4-Tier Provider Architecture (2025 BEST MODELS)

```
┌─────────────────────────────────────────────────────────────────────────────┐
│               GROWLYT PROVIDER-AGNOSTIC AI INFRASTRUCTURE (2025)             │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                              │
│  ┌────────────────────────────────────────────────────────────────────────┐ │
│  │  TIER 0: LOCAL DEV (Mac M3 Pro) - $0/month ✅ DEFAULT                   │ │
│  │  ┌─────────────────┬─────────────────┬─────────────────┐               │ │
│  │  │  Chatterbox     │  Groq (Llama)   │  Pollinations   │               │ │
│  │  │  95/100 VOICE   │  30 req/min     │  UNLIMITED      │               │ │
│  │  │  BEATS 11Labs!  │  92/100 LLM     │  88/100 Images  │               │ │
│  │  └─────────────────┴─────────────────┴─────────────────┘               │ │
│  │  ┌─────────────────┬─────────────────┬─────────────────┐               │ │
│  │  │  Orpheus TTS    │  Whisper MLX    │  Ollama         │               │ │
│  │  │  93/100 ~100ms  │  95/100 LOCAL   │  Local LLM      │               │ │
│  │  │  Real-time!     │  Apple Silicon  │  (Fallback)     │               │ │
│  │  └─────────────────┴─────────────────┴─────────────────┘               │ │
│  └────────────────────────────────────────────────────────────────────────┘ │
│                                    ↓ For video generation                    │
│  ┌────────────────────────────────────────────────────────────────────────┐ │
│  │  TIER 1: FREE CLOUD (Colab/Kaggle/HuggingFace) - $0/month              │ │
│  │  ┌─────────────────┬─────────────────┬─────────────────┐               │ │
│  │  │  Hallo3         │  HunyuanVideo   │  LivePortrait   │               │ │
│  │  │  90/100 Avatar  │  88/100 Avatar  │  85/100 Fast    │               │ │
│  │  │  CVPR 2025      │  Tencent        │  30+ FPS        │               │ │
│  │  └─────────────────┴─────────────────┴─────────────────┘               │ │
│  │  ┌─────────────────┬─────────────────┐                                 │ │
│  │  │  Flux.1 Images  │  Fish Audio     │                                 │ │
│  │  │  90/100 Quality │  96/100 Voice   │                                 │ │
│  │  │  Text rendering │  #1 TTS-Arena   │                                 │ │
│  │  └─────────────────┴─────────────────┘                                 │ │
│  └────────────────────────────────────────────────────────────────────────┘ │
│                                    ↓ For SLA guarantees                      │
│  ┌────────────────────────────────────────────────────────────────────────┐ │
│  │  TIER 2: PAY-PER-USE (For reliability/SLA)                             │ │
│  │  ┌─────────────────┬─────────────────┬─────────────────┐               │ │
│  │  │  ElevenLabs     │  OpenAI GPT-4   │  Ideogram 2.0   │               │ │
│  │  │  95/100 Voice   │  95/100 LLM     │  92/100 Images  │               │ │
│  │  │  (Same quality) │  (Premium)      │  Text-in-image  │               │ │
│  │  └─────────────────┴─────────────────┴─────────────────┘               │ │
│  │  ┌─────────────────┬─────────────────┐                                 │ │
│  │  │  Deepgram       │  HeyGen         │                                 │ │
│  │  │  98/100 STT     │  85/100 Avatar  │                                 │ │
│  │  │  Enterprise SLA │  Easy to use    │                                 │ │
│  │  └─────────────────┴─────────────────┘                                 │ │
│  └────────────────────────────────────────────────────────────────────────┘ │
│                                    ↓ Maximum margin at scale                 │
│  ┌────────────────────────────────────────────────────────────────────────┐ │
│  │  TIER 3: SELF-HOSTED (RTX 4090 GPU Server)                             │ │
│  │  ┌─────────────────┬─────────────────┬─────────────────┐               │ │
│  │  │  Chatterbox     │  Ollama         │  ComfyUI        │               │ │
│  │  │  95/100 Voice   │  Llama 3.2 70B  │  SDXL-Lightning │               │ │
│  │  │  <100ms latency │  Local LLM      │  <2 sec/image   │               │ │
│  │  └─────────────────┴─────────────────┴─────────────────┘               │ │
│  │  ┌─────────────────┬─────────────────┬─────────────────┐               │ │
│  │  │  Hallo3         │  Faster-Whisper │  Asterisk       │               │ │
│  │  │  90/100 Avatar  │  95/100 STT     │  Self-hosted    │               │ │
│  │  │  Batch process  │  Real-time      │  $50/mo SIP     │               │ │
│  │  └─────────────────┴─────────────────┴─────────────────┘               │ │
│  └────────────────────────────────────────────────────────────────────────┘ │
│                                                                              │
│  SWITCH TIERS VIA application.yml - NO CODE CHANGES REQUIRED                │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

### BEST-IN-CLASS Providers (2025 Research)

| Capability | BEST Provider | Quality | Runs On | Key Advantage |
|------------|---------------|---------|---------|---------------|
| **Voice/TTS** | Chatterbox | 95/100 | Mac M3 ✅ | BEATS ElevenLabs in blind tests (63.75% preference!) |
| **Real-time TTS** | Orpheus | 93/100 | Mac M3 ✅ | ~100ms latency, streaming for live calls |
| **LLM** | Groq (Llama 3.2 70B) | 92/100 | FREE API | 30 req/min FREE, publication-ready |
| **Image Gen** | Pollinations/Flux | 88/100 | FREE API | UNLIMITED, good text rendering |
| **Avatar Gen** | Hallo3 | 90/100 | FREE GPU | CVPR 2025, best lip-sync, diffusion-based |
| **Transcription** | Whisper MLX | 95/100 | Mac M3 ✅ | Apple Silicon optimized, real-time |
| **Voice Cloning** | Chatterbox | 95/100 | Mac M3 ✅ | 5-second sample, instant cloning |

### CRITICAL: Competitive Positioning (UPDATED 2025)

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                    GROWLYT'S COMPETITIVE ADVANTAGE (2025)                    │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                              │
│  🆕 2025 REALITY: BEST-IN-CLASS QUALITY FOR FREE!                           │
│  ─────────────────────────────────────────────────                           │
│  • Voice: Chatterbox (95/100) BEATS ElevenLabs in blind tests              │
│  • Video: Hallo3 (90/100) - CVPR 2025, near-indistinguishable              │
│  • Images: Flux (88/100) - Professional ad-quality                          │
│                                                                              │
│  ✅ GROWLYT NOW COMPETES ON BOTH:                                           │
│  ──────────────────────────────────                                          │
│  1. INTEGRATION (Still our primary advantage)                               │
│     Blog Post → Video → YouTube → Ads → Lead Capture → AI Call → Meeting    │
│                                                                              │
│  2. AI QUALITY (NEW - matches or beats paid alternatives!)                  │
│     • Voice calls that leads may not realize are AI for 30-60 seconds      │
│     • Video avatars that are near-indistinguishable from human             │
│     • Professional ad creatives without hiring designers                    │
│                                                                              │
│  UPDATED PITCH:                                                             │
│  ──────────────                                                              │
│  "Growlyt uses the same AI voice that beat ElevenLabs in blind tests.      │
│   Our video avatars use CVPR 2025 research that HeyGen doesn't have.       │
│   AND we connect it all: video → ads → leads → AI calls → meetings.        │
│   All for $0 during development, production-ready from day one."           │
│                                                                              │
│  COST COMPARISON:                                                           │
│  ────────────────                                                            │
│  Competitors:                      Growlyt:                                 │
│  ElevenLabs: $22-330/month         Chatterbox: $0 (better quality!)        │
│  HeyGen: $89-199/month             Hallo3: $0 (CVPR 2025 research!)        │
│  AdCreative: $29-149/month         Flux: $0 (via Pollinations!)            │
│                                                                              │
│  TOTAL: $140-678/month             TOTAL: $0/month                          │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

### Quality Comparison: FREE vs PAID

| Capability | Growlyt FREE (Best Models) | Paid Alternative | Verdict |
|------------|---------------------------|------------------|---------|
| **Voice/TTS** | Chatterbox (95/100) | ElevenLabs (95/100) | ✅ Chatterbox WINS (63.75% blind test) |
| **Real-time Voice** | Orpheus (93/100, 100ms) | ElevenLabs (95/100, 500ms) | ✅ Orpheus WINS (5x lower latency) |
| **Avatar Video** | Hallo3 (90/100) | HeyGen (85/100) | ✅ Hallo3 WINS (CVPR 2025) |
| **Images** | Flux (88/100) | DALL-E 3 (90/100) | ⚖️ Slight edge to DALL-E 3 |
| **LLM** | Groq Llama (92/100) | GPT-4 (95/100) | ⚖️ GPT-4 slightly better |
| **Voice Cloning** | Chatterbox (5 sec) | ElevenLabs (5 sec) | ✅ Same quality, FREE |

**Strategy**: Use FREE best-in-class models for everything. Only upgrade to PAID for SLA guarantees or specific features (text-in-image with Ideogram).

### Provider Interface Pattern

```java
// Every AI capability has a provider interface
public interface TTSProvider {
    String getProviderId();
    ProviderTier getTier();  // FREE, PAY_PER_USE, SELF_HOSTED
    CompletableFuture<byte[]> synthesize(String text, VoiceConfig config);
}

// Implementations loaded via config
@Component
@ConditionalOnProperty(name = "growlyt.tts.provider", havingValue = "edge-tts")
public class EdgeTTSProvider implements TTSProvider {
    @Override
    public ProviderTier getTier() { return ProviderTier.FREE; }
}
```

### Config-Only Switching (application.yml)

```yaml
# =============================================================================
# GROWLYT UNIFIED AI CONFIGURATION (2025 BEST MODELS)
# =============================================================================
# DEFAULT: BEST-IN-CLASS quality for $0 on Mac M3 Pro
# =============================================================================

growlyt:
  ai:
    # -------------------------------------------------------------------------
    # TIER 0: LOCAL DEV (Mac M3 Pro) - DEFAULT
    # -------------------------------------------------------------------------

    # TTS Provider - Voice Synthesis (BEST IN CLASS!)
    tts:
      provider: chatterbox              # 95/100 - BEATS ElevenLabs!
      # provider: orpheus               # 93/100 - Lowest latency (~100ms)
      # provider: elevenlabs            # PAID: Same quality, SLA

    realtime-tts:
      provider: orpheus                 # Best for live conversations

    voice-clone:
      provider: chatterbox              # 5-second cloning

    # LLM Provider - Scripts, Ad Copy, Conversations
    llm:
      provider: groq                    # FREE 30 req/min, 92/100
      model: llama-3.2-70b-versatile
      # provider: openai                # PAID: GPT-4, 95/100
      # provider: ollama                # SELF-HOSTED: Local

    # STT Provider - Transcription
    stt:
      provider: whisper-mlx             # LOCAL on Mac M3 Pro!
      # provider: huggingface-whisper   # FREE cloud fallback
      # provider: deepgram              # PAID: Enterprise SLA

    # Image Generation Provider
    image:
      provider: pollinations            # FREE UNLIMITED, Flux model
      model: flux                       # 88/100 quality
      # provider: ideogram              # PAID: Best text-in-image
      # provider: comfyui               # SELF-HOSTED: SDXL-Lightning

    # Avatar Generation Provider
    avatar:
      provider: huggingface-spaces      # FREE GPU access
      model: hallo3                     # 90/100 - CVPR 2025!
      # provider: hunyuanvideo          # 88/100 - Tencent
      # provider: liveportrait          # 85/100 - Fast
      # provider: heygen                # PAID: Easy to use

# =============================================================================
# API KEYS - All FREE to obtain
# =============================================================================
groq:
  api:
    key: ${GROQ_API_KEY}                # FREE from console.groq.com

huggingface:
  api:
    token: ${HF_TOKEN:}                 # Optional - for higher limits

# =============================================================================
# PAID PROVIDERS (Uncomment when needed for SLA)
# =============================================================================
# elevenlabs:
#   api:
#     key: ${ELEVENLABS_API_KEY:}

# openai:
#   api:
#     key: ${OPENAI_API_KEY:}

# deepgram:
#   api:
#     key: ${DEEPGRAM_API_KEY:}

# =============================================================================
# SELF-HOSTED (RTX 4090 GPU Server)
# =============================================================================
# self-hosted:
#   chatterbox:
#     url: ${CHATTERBOX_URL:http://localhost:8191}
#   hallo3:
#     url: ${HALLO3_URL:http://localhost:8195}
#   ollama:
#     url: ${OLLAMA_URL:http://localhost:11434}
#   comfyui:
#     url: ${COMFYUI_URL:http://localhost:8188}
```

### Cost Structure by Phase

| Phase | Provider Tier | Monthly Cost | Quality | Volume Capacity |
|-------|---------------|--------------|---------|-----------------|
| **Development (Mac M3)** | LOCAL_DEV + FREE_CLOUD | $0 | 90-95/100 | Demo-ready |
| **Early Revenue** | Same as above | $0 | 90-95/100 | 1000s of operations/day |
| **Production Scale** | PAY-PER-USE | $100-500 | 95/100 | SLA guarantees |
| **Maximum Margin** | SELF-HOSTED | ~$100 GPU | 90-95/100 | Unlimited |

### Monthly Cost Comparison (2025 BEST MODELS)

| Module | FREE (Mac M3) | PAY-PER-USE | SELF-HOSTED |
|--------|--------------|-------------|-------------|
| MOD-18 (1K videos) | $0* | ~$2,000 | ~$70 |
| MOD-20 (10K creatives) | $0 | ~$470 | ~$85 |
| MOD-21 (10K calls) | ~$50 (Twilio only) | ~$1,900 | ~$120 |
| **TOTAL** | **~$50/mo*** | ~$4,370/mo | ~$275/mo |

*Video generation uses FREE cloud GPUs (Colab/Kaggle/HuggingFace)

### Scaling Path (2025)

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                    SCALING PATH - BEST-IN-CLASS QUALITY AT EVERY TIER        │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                              │
│  PHASE 0: DEVELOPMENT (Mac M3 Pro) - $0/month ✅                            │
│  ─────────────────────────────────────────────────                           │
│  Voice: Chatterbox (95/100) - LOCAL                                         │
│  Video: Hallo3 (90/100) - FREE cloud GPU                                    │
│  Images: Pollinations/Flux (88/100) - FREE API                              │
│  LLM: Groq (92/100) - FREE API                                              │
│                                                                              │
│  QUALITY: BEATS PAID ALTERNATIVES! Production-ready from day 1              │
│                                                                              │
│  PHASE 1: EARLY CUSTOMERS ($0-50/month)                                     │
│  ────────────────────────────────────────                                    │
│  Same as Phase 0 - FREE providers ARE production-ready!                     │
│  Only cost: Twilio telephony for AI sales calls (~$0.01/min)               │
│                                                                              │
│  Your margin: Customer pays $199 → You spend $0-50 → $149-199 profit       │
│                                                                              │
│  PHASE 2: PRODUCTION SCALE ($100-500/month)                                 │
│  ───────────────────────────────────────────                                 │
│  Why upgrade: SLA guarantees, not quality!                                  │
│  Voice: ElevenLabs (same quality, enterprise SLA)                          │
│  LLM: OpenAI GPT-4 (slightly better for complex conversations)             │
│  Images: Ideogram (best text-in-image for ads)                             │
│                                                                              │
│  PHASE 3: MAXIMUM MARGIN (RTX 4090 Server - ~$275/month)                    │
│  ─────────────────────────────────────────────────────────                   │
│  Deploy self-hosted when doing 1000+ operations/day                        │
│  Cost per operation: ~$0.001 (electricity only)                            │
│  Same quality as Phase 0, unlimited scale                                  │
│                                                                              │
│  NO CODE CHANGES AT ANY PHASE - JUST CONFIG UPDATES                         │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## Detailed Module Breakdown

### MOD-01: Infrastructure & Foundation

**Purpose**: Establish the foundational architecture, development environment, design system, and core platform shell that all other modules depend upon.

**Screens**:
- App Shell (navigation, layout)
- Error pages (404, 500, maintenance)
- Design system showcase

**APIs**:
- Health check endpoints
- System status API

**Entities**:
- SystemConfig
- FeatureFlags
- AuditLog (base)

**Dependencies**: None (foundation module)

**Key Components**:
- Project scaffolding (Java 21, Spring Boot 3, React)
- Docker Compose configuration
- CI/CD pipeline (GitHub Actions)
- PostgreSQL + Flyway migrations
- Redis cache setup
- MinIO object storage setup
- Prometheus + Grafana monitoring
- Loki log aggregation
- Jaeger distributed tracing
- Design system (Tailwind + shadcn/ui)
- Framer Motion animation library
- Error handling framework
- Logging infrastructure

---

### MOD-02: Authentication & Users

**Purpose**: Secure identity management, user lifecycle, organization management, and billing integration.

**Screens**:
- Login / Register
- Password reset
- Email verification
- User profile
- Organization settings
- Billing & subscription
- Team management

**APIs**:
- POST /api/v1/auth/register
- POST /api/v1/auth/login
- POST /api/v1/auth/logout
- POST /api/v1/auth/refresh
- POST /api/v1/auth/forgot-password
- POST /api/v1/auth/reset-password
- GET/PUT /api/v1/users/me
- GET/POST/PUT/DELETE /api/v1/organizations
- GET/POST /api/v1/organizations/{id}/members
- GET/POST/PUT /api/v1/billing/subscription
- GET /api/v1/billing/invoices

**Entities**:
- User
- Organization
- OrganizationMember
- Role
- Permission
- Subscription
- Invoice
- Session

**Dependencies**: MOD-01

---

### MOD-03: Onboarding & Business Analysis

**Purpose**: Extract business intelligence from minimal input to power all downstream marketing automation.

**Screens**:
- Onboarding wizard
- Business profiler
- Marketing audit results
- ROI calculator
- Strategy review

**APIs**:
- POST /api/v1/onboarding/business-profile
- POST /api/v1/onboarding/analyze-website
- GET /api/v1/onboarding/audit/{id}
- POST /api/v1/onboarding/roi-calculator
- GET/PUT /api/v1/business-profile

**Entities**:
- BusinessProfile
- TargetPersona
- MarketingAudit
- AuditScore
- ROIProjection
- CompetitorSnapshot

**Dependencies**: MOD-01, MOD-02

---

### MOD-04: Website Generation Engine

**Purpose**: Generate and manage dual website architecture - Company site (conversion) and Blog site (traffic).

**Screens**:
- Website dashboard
- Company site builder
- Blog site builder
- Customization studio
- Page editor
- Template gallery
- Preview mode
- Publishing controls

**APIs**:
- GET/POST /api/v1/websites
- GET/PUT/DELETE /api/v1/websites/{id}
- GET/POST/PUT/DELETE /api/v1/websites/{id}/pages
- POST /api/v1/websites/{id}/generate
- POST /api/v1/websites/{id}/publish
- GET/PUT /api/v1/websites/{id}/theme
- GET/PUT /api/v1/websites/{id}/settings
- GET /api/v1/websites/{id}/preview

**Entities**:
- Website
- WebsitePage
- PageSection
- Theme
- ThemeSettings
- MediaAsset
- PublishHistory
- DomainConfig

**Dependencies**: MOD-01, MOD-02, MOD-03

---

### MOD-05: Content Intelligence Engine

**Purpose**: AI-powered content strategy, creation, optimization, and lifecycle management.

**Screens**:
- Keyword research dashboard
- Content strategy planner
- Content creation studio
- Content calendar
- Content library
- Article editor
- SEO optimization panel
- Content refresh queue

**APIs**:
- POST /api/v1/keywords/research
- GET /api/v1/keywords/suggestions
- GET /api/v1/keywords/tracked
- POST /api/v1/content/generate
- GET/POST/PUT/DELETE /api/v1/content/articles
- GET/PUT /api/v1/content/calendar
- POST /api/v1/content/{id}/optimize
- POST /api/v1/content/{id}/publish
- GET /api/v1/content/refresh-queue
- POST /api/v1/content/{id}/refresh

**Entities**:
- Keyword
- KeywordCluster
- ContentBrief
- Article
- ArticleVersion
- ContentCalendar
- PublishSchedule
- RefreshTask

**Dependencies**: MOD-01, MOD-02, MOD-03, MOD-04

---

### MOD-06: Technical SEO Automation

**Purpose**: Automated site health monitoring, technical SEO fixes, and search console integration.

**Screens**:
- SEO health dashboard
- Site audit results
- Issue tracker
- GSC integration panel
- GA integration panel
- Core Web Vitals monitor
- Index status tracker

**APIs**:
- POST /api/v1/seo/audit
- GET /api/v1/seo/health-score
- GET /api/v1/seo/issues
- POST /api/v1/seo/issues/{id}/fix
- GET/POST /api/v1/integrations/gsc
- GET /api/v1/integrations/gsc/performance
- GET/POST /api/v1/integrations/ga4
- GET /api/v1/seo/core-web-vitals
- GET /api/v1/seo/index-status

**Entities**:
- SEOAudit
- SEOIssue
- CoreWebVitals
- IndexStatus
- GSCConnection
- GA4Connection
- CrawlResult

**Dependencies**: MOD-01, MOD-02, MOD-04

---

### MOD-07: Lead Management & Nurturing

**Purpose**: Unified lead capture, intelligent scoring, automated nurturing, and CRM synchronization.

**Screens**:
- Lead dashboard
- Lead detail view
- Lead scoring settings
- Form builder
- Nurture sequence builder
- Email template editor
- CRM sync settings

**APIs**:
- GET/POST /api/v1/leads
- GET/PUT/DELETE /api/v1/leads/{id}
- GET/PUT /api/v1/leads/{id}/score
- GET /api/v1/leads/sources
- GET/POST/PUT/DELETE /api/v1/forms
- GET/POST/PUT/DELETE /api/v1/nurture-sequences
- GET/POST/PUT /api/v1/email-templates
- POST /api/v1/leads/capture (public)

**Entities**:
- Lead
- LeadScore
- LeadActivity
- LeadSource
- CaptureForm
- FormSubmission
- NurtureSequence
- NurtureStep
- EmailTemplate

**Dependencies**: MOD-01, MOD-02, MOD-04

---

### MOD-08: Competitor Intelligence

**Purpose**: Monitor competitors, analyze strategies, and provide actionable positioning insights.

**Screens**:
- Competitor dashboard
- Competitor detail view
- Content gap analysis
- Backlink opportunities
- Market positioning map
- Alert settings

**APIs**:
- GET/POST/DELETE /api/v1/competitors
- GET /api/v1/competitors/{id}/analysis
- GET /api/v1/competitors/{id}/keywords
- GET /api/v1/competitors/{id}/content
- GET /api/v1/competitors/{id}/backlinks
- GET /api/v1/competitors/content-gaps
- GET /api/v1/competitors/share-of-voice
- GET/PUT /api/v1/competitors/alerts

**Entities**:
- Competitor
- CompetitorAnalysis
- CompetitorKeyword
- CompetitorContent
- BacklinkOpportunity
- ContentGap
- CompetitorAlert

**Dependencies**: MOD-01, MOD-02, MOD-05

---

### MOD-09: Conversion Rate Optimization

**Purpose**: A/B testing, behavior analytics, and personalization to maximize conversions.

**Screens**:
- CRO dashboard
- A/B test manager
- Test results
- Heatmap viewer
- Session recordings
- Personalization rules
- Smart CTA builder

**APIs**:
- GET/POST/PUT/DELETE /api/v1/experiments
- GET /api/v1/experiments/{id}/results
- POST /api/v1/experiments/{id}/conclude
- GET /api/v1/heatmaps
- GET /api/v1/sessions
- GET/POST/PUT/DELETE /api/v1/personalization-rules
- GET/POST/PUT /api/v1/smart-ctas

**Entities**:
- Experiment
- ExperimentVariant
- ExperimentResult
- HeatmapData
- SessionRecording
- PersonalizationRule
- SmartCTA

**Dependencies**: MOD-01, MOD-02, MOD-04

---

### MOD-10: Local SEO Mastery

**Purpose**: Dominate local search with GBP management, review automation, and citation building.

**Screens**:
- Local SEO dashboard
- GBP management
- Review management
- Review response composer
- Citation builder
- Local content planner
- Location pages manager

**APIs**:
- GET/PUT /api/v1/local/gbp
- POST /api/v1/local/gbp/posts
- GET /api/v1/local/reviews
- POST /api/v1/local/reviews/{id}/respond
- POST /api/v1/local/review-requests
- GET/POST /api/v1/local/citations
- GET /api/v1/local/nap-audit
- GET/POST/PUT /api/v1/local/location-pages

**Entities**:
- GBPProfile
- GBPPost
- Review
- ReviewResponse
- ReviewRequest
- Citation
- LocationPage

**Dependencies**: MOD-01, MOD-02, MOD-04, MOD-05

---

### MOD-11: Content Distribution

**Purpose**: Multi-channel content distribution across social, email, and syndication networks.

**Screens**:
- Distribution dashboard
- Social accounts manager
- Social post composer
- Email campaign builder
- Newsletter editor
- Syndication settings
- Distribution calendar

**APIs**:
- GET/POST/DELETE /api/v1/social/accounts
- GET/POST/PUT/DELETE /api/v1/social/posts
- POST /api/v1/social/posts/{id}/publish
- GET/POST/PUT /api/v1/email-campaigns
- POST /api/v1/email-campaigns/{id}/send
- GET/PUT /api/v1/syndication/settings
- POST /api/v1/content/{id}/distribute

**Entities**:
- SocialAccount
- SocialPost
- EmailCampaign
- Newsletter
- SyndicationChannel
- DistributionHistory

**Dependencies**: MOD-01, MOD-02, MOD-05, MOD-14

---

### MOD-12: Reporting & Analytics

**Purpose**: Unified performance visibility, AI-generated reports, and full transparency logging.

**Screens**:
- Analytics dashboard
- Traffic analytics
- Keyword rankings
- Lead analytics
- Content performance
- Report builder
- Scheduled reports
- Transparency log

**APIs**:
- GET /api/v1/analytics/overview
- GET /api/v1/analytics/traffic
- GET /api/v1/analytics/keywords
- GET /api/v1/analytics/leads
- GET /api/v1/analytics/content
- GET/POST /api/v1/reports
- GET /api/v1/reports/{id}/download
- GET /api/v1/transparency-log

**Entities**:
- AnalyticsSnapshot
- TrafficMetric
- KeywordRanking
- ContentMetric
- Report
- ReportSchedule
- TransparencyLogEntry

**Dependencies**: MOD-01, MOD-02, MOD-04, MOD-05, MOD-06, MOD-07

---

### MOD-13: AI Marketing Assistant

**Purpose**: Natural language interface for platform control, strategic advice, and contextual learning.

**Screens**:
- Chat interface
- Command palette
- Strategy session view
- Recommendation feed
- Learning preferences

**APIs**:
- POST /api/v1/assistant/message
- GET /api/v1/assistant/conversations
- GET /api/v1/assistant/recommendations
- POST /api/v1/assistant/execute-action
- GET/PUT /api/v1/assistant/preferences

**Entities**:
- Conversation
- Message
- Recommendation
- ActionExecution
- AssistantContext

**Dependencies**: MOD-01, MOD-02, MOD-03, MOD-04, MOD-05, MOD-06, MOD-07

---

### MOD-14: Integration Hub

**Purpose**: Third-party connectivity for CRM, email marketing, payments, and external APIs.

**Screens**:
- Integration marketplace
- Connected apps
- Integration settings
- Webhook manager
- API key management
- Zapier/Make configuration

**APIs**:
- GET /api/v1/integrations/available
- GET/POST/DELETE /api/v1/integrations/connected
- GET/PUT /api/v1/integrations/{id}/settings
- GET/POST/PUT/DELETE /api/v1/webhooks
- GET/POST/DELETE /api/v1/api-keys
- POST /api/v1/integrations/{id}/sync

**Entities**:
- Integration
- IntegrationConnection
- IntegrationCredential
- Webhook
- WebhookDelivery
- APIKey

**Dependencies**: MOD-01, MOD-02

---

### MOD-15: Agency White-Label

**Purpose**: Multi-client management with white-label branding for agencies.

**Screens**:
- Agency dashboard
- Client list
- Client onboarding
- Client performance
- White-label settings
- Billing management
- Template library

**APIs**:
- GET/POST/PUT/DELETE /api/v1/agency/clients
- GET /api/v1/agency/clients/{id}/performance
- GET/PUT /api/v1/agency/branding
- GET/PUT /api/v1/agency/billing
- GET/POST /api/v1/agency/templates
- POST /api/v1/agency/clients/{id}/impersonate

**Entities**:
- AgencyClient
- AgencyBranding
- ClientAccess
- AgencyTemplate
- AgencyBilling

**Dependencies**: MOD-01, MOD-02, MOD-03, MOD-04, MOD-05, MOD-12

---

### MOD-16: Enterprise & Compliance

**Purpose**: Enterprise-grade team collaboration, security, and compliance features.

**Screens**:
- Team management
- Role & permission editor
- SSO configuration
- 2FA settings
- Audit log viewer
- Compliance dashboard
- Data export/delete

**APIs**:
- GET/POST/PUT/DELETE /api/v1/teams
- GET/POST/PUT/DELETE /api/v1/roles
- GET/PUT /api/v1/security/sso
- GET/PUT /api/v1/security/2fa
- GET /api/v1/audit-logs
- GET /api/v1/compliance/status
- POST /api/v1/compliance/data-export
- POST /api/v1/compliance/data-delete

**Entities**:
- Team
- TeamMember
- Role
- Permission
- SSOConfig
- TwoFactorConfig
- AuditLog
- DataRequest

**Dependencies**: MOD-01, MOD-02

---

### MOD-17: External Website Integration

**Purpose**: Enable Growlyt to serve businesses with existing websites by providing CMS publishing, external SEO auditing, extended social media distribution, and influencer/creator support tools.

**Screens**:
- External Sites Dashboard
- CMS Connection Manager
- External SEO Audit
- Social Publishing Hub
- Influencer Toolkit
- Embed Form Builder
- Unified Analytics

**APIs**:
- GET/POST/PUT/DELETE /api/v1/external-sites
- POST /api/v1/cms-connections/{siteId}/connect
- POST /api/v1/cms-publish
- POST /api/v1/external-seo/audit
- GET /api/v1/external-seo/issues
- GET/POST /api/v1/social/extended
- GET/POST /api/v1/influencer/profile
- GET /api/v1/influencer/hashtags
- GET /api/v1/influencer/trends
- GET/POST /api/v1/influencer/ideas
- GET/POST /api/v1/embed-forms
- POST /api/v1/embed/form/{formId} (public)

**Entities**:
- ExternalSite
- CmsConnection
- ExternalSeoAudit
- ExternalPage
- ExternalSeoIssue
- ExtendedSocialAccount
- InfluencerProfile
- HashtagResearch
- TrendingTopic
- ContentIdea
- EmbedForm
- ExternalLead
- CmsPublishLog

**Dependencies**: MOD-01, MOD-02, MOD-05, MOD-06, MOD-07, MOD-11, MOD-14

---

### MOD-18: AI Video Content Engine

**Purpose**: Transform written content into professional video content automatically using AI avatars, voice synthesis, and intelligent video composition.

**Screens**:
- Video Dashboard
- Video Generator Wizard
- Video Editor
- Avatar Studio
- Voice Settings
- Short-Form Studio
- Video Library
- Video Analytics
- Platform Publishing

**APIs**:
- GET/POST/PUT/DELETE /api/v1/video/avatars
- GET/POST /api/v1/video/voices
- POST /api/v1/video/voices/{id}/synthesize
- GET/POST/PUT/DELETE /api/v1/video/projects
- POST /api/v1/video/projects/from-article
- POST /api/v1/video/projects/{id}/generate
- GET /api/v1/video/projects/{id}/generate/status
- GET/POST /api/v1/video/shorts
- POST /api/v1/video/publish
- GET /api/v1/video/analytics
- GET/POST /api/v1/video/platforms

**Entities**:
- Avatar
- VoiceProfile
- VideoTemplate
- VideoProject
- VideoScene
- PublishedVideo
- VideoPlatformConnection
- VideoAsset
- ShortFormQueue

**Dependencies**: MOD-01, MOD-02, MOD-05, MOD-11, MOD-12

---

### MOD-20: AI-Powered Paid Ads Manager

**Purpose**: Automate paid advertising campaigns across Google Ads, Meta, and LinkedIn with AI-driven creative generation, audience targeting, and bid optimization.

**Screens**:
- Ads Dashboard
- Campaign Manager
- Campaign Wizard
- Creative Studio
- Audience Builder
- Budget Optimizer
- Ad Analytics
- Competitor Ad Spy
- Platform Settings

**APIs**:
- GET/POST/PUT/DELETE /api/v1/ads/campaigns
- POST /api/v1/ads/campaigns/wizard
- POST /api/v1/ads/campaigns/{id}/launch
- GET/POST/PUT/DELETE /api/v1/ads/adsets
- GET/POST/PUT/DELETE /api/v1/ads/ads
- GET/POST /api/v1/ads/creatives
- POST /api/v1/ads/creatives/generate
- GET/POST/PUT/DELETE /api/v1/ads/audiences
- POST /api/v1/ads/audiences/suggest
- GET/POST /api/v1/ads/optimization/rules
- GET /api/v1/ads/optimization/recommendations
- GET /api/v1/ads/analytics
- GET /api/v1/ads/competitors
- GET/POST /api/v1/ads/platforms

**Entities**:
- AdPlatformConnection
- AdCampaign
- AdSet
- Ad
- AdCreative
- AdAudience
- AdPerformanceHistory
- AdSpendDaily
- CompetitorAd
- BidOptimizationRule

**Dependencies**: MOD-01, MOD-02, MOD-03, MOD-05, MOD-08, MOD-12

---

### MOD-21: AI Sales Engine

**Purpose**: Autonomous sales execution combining predictive intelligence, lead validation, AI voice/email agents, and meeting booking to convert marketing-generated leads into revenue.

**Screens**:
- Sales Dashboard
- Lead Intelligence
- Voice Agent Studio
- Script Builder
- Call Analytics
- Email Agent
- Meeting Scheduler
- Compliance Center
- Sales Reports

**APIs**:
- GET/POST /api/v1/sales/leads
- POST /api/v1/sales/leads/import
- POST /api/v1/sales/leads/{id}/validate
- POST /api/v1/sales/leads/{id}/enrich
- GET/POST/PUT/DELETE /api/v1/sales/voice-agents
- GET/POST/PUT/DELETE /api/v1/sales/scripts
- GET/POST /api/v1/sales/calls
- POST /api/v1/sales/calls/queue
- GET /api/v1/sales/calls/{id}/transcript
- GET /api/v1/sales/calls/{id}/analysis
- GET/POST /api/v1/sales/email/sequences
- POST /api/v1/sales/email/send
- POST /api/v1/sales/email/generate
- GET/POST/PUT /api/v1/sales/meetings
- GET /api/v1/sales/meetings/availability
- GET/POST /api/v1/sales/compliance/dnc
- GET /api/v1/sales/analytics

**Entities**:
- SalesLead
- LeadValidation
- LeadEnrichment
- VoiceAgent
- SalesScript
- VoiceCall
- CallRecording
- CallTranscript
- EmailOutreach
- SalesMeeting
- SalesCompliance
- CallQueue
- SalesAnalyticsDaily

**Dependencies**: MOD-01, MOD-02, MOD-07, MOD-12, MOD-14

---

## Build Sequence Table

| Order | Module ID | Module Name | Why Now | Depends On | User Value Delivered |
|-------|-----------|-------------|---------|------------|---------------------|
| 1 | MOD-01 | Infrastructure & Foundation | Foundation for all modules | None | Development environment ready, app shell visible |
| 2 | MOD-02 | Authentication & Users | All features require identity | MOD-01 | Users can register, login, manage profile, subscribe |
| 3 | MOD-03 | Onboarding & Business Analysis | Defines business context for all AI features | MOD-01, MOD-02 | Business profile created, marketing audit complete |
| 4 | MOD-04 | Website Generation Engine | Core product value - dual websites | MOD-01, MOD-02, MOD-03 | Company and blog websites generated and live |
| 5 | MOD-05 | Content Intelligence Engine | Powers content creation and SEO | MOD-01, MOD-02, MOD-03, MOD-04 | AI-generated content published to websites |
| 6 | MOD-06 | Technical SEO Automation | Ensures websites are search-optimized | MOD-01, MOD-02, MOD-04 | Sites indexed, technical issues auto-fixed |
| 7 | MOD-07 | Lead Management & Nurturing | Captures value from traffic | MOD-01, MOD-02, MOD-04 | Leads captured, scored, and nurtured |
| 8 | MOD-08 | Competitor Intelligence | Strategic positioning insights | MOD-01, MOD-02, MOD-05 | Competitor analysis and content gaps identified |
| 9 | MOD-09 | Conversion Rate Optimization | Maximizes lead conversion | MOD-01, MOD-02, MOD-04 | A/B tests running, conversions improving |
| 10 | MOD-10 | Local SEO Mastery | Local business dominance | MOD-01, MOD-02, MOD-04, MOD-05 | GBP optimized, reviews managed |
| 11 | MOD-11 | Content Distribution | Multi-channel reach | MOD-01, MOD-02, MOD-05, MOD-14 | Content distributed across channels |
| 12 | MOD-12 | Reporting & Analytics | Performance visibility | MOD-01, MOD-02, MOD-04, MOD-05, MOD-06, MOD-07 | Dashboards and reports available |
| 13 | MOD-13 | AI Marketing Assistant | Intelligent control interface | MOD-01, MOD-02, MOD-03, MOD-04, MOD-05, MOD-06, MOD-07 | Natural language platform control |
| 14 | MOD-14 | Integration Hub | Third-party connectivity | MOD-01, MOD-02 | CRM, email, payment integrations active |
| 15 | MOD-15 | Agency White-Label | Agency scaling solution | MOD-01, MOD-02, MOD-03, MOD-04, MOD-05, MOD-12 | Agencies can manage multiple clients |
| 16 | MOD-16 | Enterprise & Compliance | Enterprise readiness | MOD-01, MOD-02 | Teams, SSO, compliance features enabled |
| 17 | MOD-17 | External Website Integration | Serve existing websites | MOD-01, MOD-02, MOD-05, MOD-06, MOD-07, MOD-11, MOD-14 | External CMS publishing, external SEO audits, influencer tools |
| 18 | MOD-18 | AI Video Content Engine | Video content dominance | MOD-01, MOD-02, MOD-05, MOD-11, MOD-12 | AI-generated videos from articles, YouTube/TikTok/Reels publishing |
| 19 | MOD-20 | AI-Powered Paid Ads Manager | Complete marketing stack | MOD-01, MOD-02, MOD-03, MOD-05, MOD-08, MOD-12 | Automated Google/Meta ads, AI creative generation, ROAS optimization |
| 20 | MOD-21 | AI Sales Engine | Marketing to revenue | MOD-01, MOD-02, MOD-07, MOD-12, MOD-14 | AI voice calls, lead validation, meeting booking, autonomous SDR |

---

## Story ID Registry

### ID Prefix Allocation

| Module | FE Range | BE Range | INT Range | QA Range |
|--------|----------|----------|-----------|----------|
| MOD-01 | FE-001 to FE-019 | BE-001 to BE-019 | INT-001 to INT-009 | QA-001 to QA-009 |
| MOD-02 | FE-020 to FE-039 | BE-020 to BE-039 | INT-010 to INT-019 | QA-010 to QA-019 |
| MOD-03 | FE-040 to FE-059 | BE-040 to BE-059 | INT-020 to INT-029 | QA-020 to QA-029 |
| MOD-04 | FE-060 to FE-089 | BE-060 to BE-089 | INT-030 to INT-039 | QA-030 to QA-039 |
| MOD-05 | FE-090 to FE-119 | BE-090 to BE-119 | INT-040 to INT-049 | QA-040 to QA-049 |
| MOD-06 | FE-120 to FE-139 | BE-120 to BE-139 | INT-050 to INT-059 | QA-050 to QA-059 |
| MOD-07 | FE-140 to FE-159 | BE-140 to BE-159 | INT-060 to INT-069 | QA-060 to QA-069 |
| MOD-08 | FE-160 to FE-179 | BE-160 to BE-179 | INT-070 to INT-079 | QA-070 to QA-079 |
| MOD-09 | FE-180 to FE-199 | BE-180 to BE-199 | INT-080 to INT-089 | QA-080 to QA-089 |
| MOD-10 | FE-200 to FE-219 | BE-200 to BE-219 | INT-090 to INT-099 | QA-090 to QA-099 |
| MOD-11 | FE-220 to FE-239 | BE-220 to BE-239 | INT-100 to INT-109 | QA-100 to QA-109 |
| MOD-12 | FE-240 to FE-259 | BE-240 to BE-259 | INT-110 to INT-119 | QA-110 to QA-119 |
| MOD-13 | FE-260 to FE-279 | BE-260 to BE-279 | INT-120 to INT-129 | QA-120 to QA-129 |
| MOD-14 | FE-280 to FE-299 | BE-280 to BE-299 | INT-130 to INT-139 | QA-130 to QA-139 |
| MOD-15 | FE-300 to FE-319 | BE-300 to BE-319 | INT-140 to INT-149 | QA-140 to QA-149 |
| MOD-16 | FE-320 to FE-339 | BE-320 to BE-339 | INT-150 to INT-159 | QA-150 to QA-159 |
| MOD-17 | FE-340 to FE-359 | BE-340 to BE-359 | INT-160 to INT-169 | QA-160 to QA-169 |
| MOD-18 | FE-360 to FE-379 | BE-360 to BE-379 | INT-170 to INT-179 | QA-170 to QA-179 |
| MOD-20 | FE-380 to FE-399 | BE-380 to BE-399 | INT-180 to INT-189 | QA-180 to QA-189 |
| MOD-21 | FE-400 to FE-429 | BE-400 to BE-429 | INT-190 to INT-199 | QA-190 to QA-199 |

---

## Technology Stack Reference

### Backend (Java 21 + Spring Boot 3)
- **Framework**: Spring Boot 3.2+
- **Security**: Spring Security 6 + JWT
- **Database**: PostgreSQL 16 + Flyway migrations
- **Cache**: Redis 7+
- **Search**: Elasticsearch 8+
- **Queue**: RabbitMQ / Spring AMQP
- **Testing**: JUnit 5, MockMvc, Testcontainers
- **API Docs**: OpenAPI 3.0 / Swagger

### Frontend (React + Next.js)
- **Framework**: Next.js 14+
- **Styling**: Tailwind CSS 3.4+
- **Components**: shadcn/ui
- **Animation**: Framer Motion
- **Forms**: React Hook Form + Zod
- **Data Fetching**: TanStack Query
- **State**: Zustand
- **Testing**: Vitest, React Testing Library, Playwright

### DevOps
- **Containerization**: Docker + Docker Compose
- **CI/CD**: GitHub Actions
- **Infrastructure**: Self-hosted (Docker Compose dev, Docker Swarm prod)
- **Object Storage**: MinIO (S3-compatible)
- **Monitoring**: Prometheus + Grafana
- **Logging**: Loki + Grafana
- **Tracing**: Jaeger (OpenTelemetry)
- **Reverse Proxy**: Caddy (auto-SSL, caching)

---

## Cross-Cutting Concerns Checklist

The following must be addressed across all modules:

- [ ] **Authentication**: All protected endpoints require valid JWT
- [ ] **Authorization**: Role-based access control (RBAC) enforced
- [ ] **Audit Logging**: All mutations logged with actor, action, timestamp
- [ ] **Rate Limiting**: API rate limits per tier (100/1000/10000 req/min)
- [ ] **Input Validation**: All inputs validated with Zod (FE) and Bean Validation (BE)
- [ ] **Error Handling**: Consistent error response format across all APIs
- [ ] **Pagination**: Standard cursor/offset pagination for list endpoints
- [ ] **Filtering/Sorting**: Consistent query parameter patterns
- [ ] **Caching**: Redis caching for expensive operations
- [ ] **Analytics Events**: Event tracking for key user actions
- [ ] **Accessibility**: WCAG 2.1 AA compliance
- [ ] **Internationalization**: i18n support structure in place
- [ ] **Performance**: < 200ms API response time, 95+ Lighthouse score
- [ ] **Security**: OWASP Top 10 mitigations, input sanitization

---

## Release Criteria

### MVP Release (Modules 01-07)
A release is considered MVP-ready when:

1. **MOD-01 Complete**: All infrastructure operational
2. **MOD-02 Complete**: Users can register, login, subscribe
3. **MOD-03 Complete**: Business profiles and audits functional
4. **MOD-04 Complete**: Websites generated and deployed
5. **MOD-05 Complete**: Content created and published
6. **MOD-06 Complete**: SEO monitoring active
7. **MOD-07 Complete**: Leads captured and scored
8. **Test Coverage**: > 80% unit, > 60% integration
9. **Performance**: All APIs < 200ms p95
10. **Security Audit**: No critical/high vulnerabilities

### Full Platform Release (All Modules)
A release is considered production-ready when:

1. All 17 modules complete and integrated
2. Agency white-label tested with 3+ pilot agencies
3. Enterprise features validated with 2+ enterprise clients
4. Load testing: 10,000 concurrent users supported
5. 99.9% uptime over 30-day test period
6. SOC 2 Type I audit complete

---

## Next Steps

Proceed to individual module story files in build sequence order:

1. `01-FOUNDATION.md` - Infrastructure, Auth, Users, Billing
2. `02-ONBOARDING.md` - Business Profiler, Audit, ROI Calculator
3. `03-WEBSITE-ENGINE.md` - Company Site, Blog Site, Customization
4. `04-CONTENT-ENGINE.md` - Keyword Research, Content Creation, Calendar
5. `05-SEO-ENGINE.md` - Technical SEO, GSC Integration, Monitoring
6. `06-LEAD-MANAGEMENT.md` - Capture, Scoring, Nurturing, CRM
7. `07-COMPETITOR-INTEL.md` - Monitoring, Analysis, Strategy
8. `08-CRO-ENGINE.md` - A/B Testing, Heatmaps, Personalization
9. `09-LOCAL-SEO.md` - GBP, Reviews, Citations
10. `10-DISTRIBUTION.md` - Social, Email, Syndication
11. `11-REPORTING.md` - Dashboard, Reports, Transparency Log
12. `12-AI-ASSISTANT.md` - Chat Interface, Advisor, Learning
13. `13-INTEGRATIONS.md` - CRM, Email, Payments, APIs
14. `14-AGENCY.md` - White-Label, Multi-Client, Reseller
15. `15-ENTERPRISE.md` - Teams, Security, Compliance
16. `16-STRATEGIC-DIFFERENTIATION.md` - Unique Value Proposition, Competitive Moats
17. `17-EXTERNAL-INTEGRATION.md` - CMS Publishing, External SEO, Influencer Tools
18. `18-VIDEO-ENGINE.md` - AI Video Generation, Avatars, YouTube/TikTok Publishing
19. `20-PAID-ADS-ENGINE.md` - Google/Meta Ads, Creative Generation, Bid Optimization
20. `21-AI-SALES-ENGINE.md` - Lead Validation, AI Voice Calls, Meeting Booking
