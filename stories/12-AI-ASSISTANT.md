# MOD-13: AI Marketing Assistant

## Module Overview

**Purpose**: Provide an intelligent chat-based interface for users to interact with their marketing platform, get insights, execute actions, and receive strategic guidance using natural language.

**Outcomes**:
- Users can query their marketing data conversationally
- AI can execute actions on behalf of users
- Strategic marketing advice personalized to business context
- Platform learns user preferences over time
- Reduces complexity of platform navigation

**Screens**:
- AI Assistant Chat Interface
- Conversation History
- Quick Actions Panel
- AI Settings & Preferences
- Learning & Feedback

**APIs**:
- `POST /api/v1/assistant/chat` - Send message to assistant
- `GET /api/v1/assistant/conversations` - List conversations
- `GET /api/v1/assistant/conversations/{id}` - Get conversation
- `DELETE /api/v1/assistant/conversations/{id}` - Delete conversation
- `POST /api/v1/assistant/actions/{id}/confirm` - Confirm action
- `POST /api/v1/assistant/actions/{id}/cancel` - Cancel action
- `GET /api/v1/assistant/suggestions` - Get proactive suggestions
- `PUT /api/v1/assistant/preferences` - Update preferences
- `POST /api/v1/assistant/feedback` - Submit feedback

**Entities**:
- `assistant_conversations` - Chat conversation threads
- `assistant_messages` - Individual messages
- `assistant_actions` - Actions pending/completed
- `assistant_context` - User context memory
- `assistant_preferences` - User preferences
- `assistant_feedback` - User feedback for learning

**Dependencies**: MOD-01 (Infrastructure), MOD-02 (Auth), All other modules (for action execution)

**Non-Functional Notes**:
- Response time target: <3 seconds for queries, <10 seconds for complex analysis
- Support streaming responses for better UX
- Maintain conversation context within session
- Learn from user corrections and feedback

---

## Database Schema

```sql
-- Migration: V13.001__ai_assistant_tables.sql

-- Conversation threads
CREATE TABLE assistant_conversations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(255),
    summary TEXT,
    message_count INTEGER DEFAULT 0,
    last_message_at TIMESTAMP,
    is_pinned BOOLEAN DEFAULT FALSE,
    status VARCHAR(30) DEFAULT 'active', -- active, archived
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_assistant_conversations_org ON assistant_conversations(organization_id);
CREATE INDEX idx_assistant_conversations_user ON assistant_conversations(user_id);
CREATE INDEX idx_assistant_conversations_recent ON assistant_conversations(user_id, last_message_at DESC);

-- Individual messages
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
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_assistant_messages_conversation ON assistant_messages(conversation_id);
CREATE INDEX idx_assistant_messages_created ON assistant_messages(conversation_id, created_at);

-- Actions requested/executed by assistant
CREATE TABLE assistant_actions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    conversation_id UUID NOT NULL REFERENCES assistant_conversations(id) ON DELETE CASCADE,
    message_id UUID REFERENCES assistant_messages(id),
    action_type VARCHAR(100) NOT NULL, -- create_content, schedule_post, run_report, etc.
    action_description TEXT NOT NULL,
    parameters JSONB NOT NULL,
    requires_confirmation BOOLEAN DEFAULT TRUE,
    status VARCHAR(30) DEFAULT 'pending', -- pending, confirmed, executing, completed, failed, cancelled
    result JSONB,
    error_message TEXT,
    confirmed_at TIMESTAMP,
    executed_at TIMESTAMP,
    completed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_assistant_actions_conversation ON assistant_actions(conversation_id);
CREATE INDEX idx_assistant_actions_status ON assistant_actions(status);
CREATE INDEX idx_assistant_actions_pending ON assistant_actions(conversation_id, status) WHERE status = 'pending';

-- User context memory (business context learned over time)
CREATE TABLE assistant_context (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    context_type VARCHAR(50) NOT NULL, -- business_info, preference, decision, outcome
    context_key VARCHAR(255) NOT NULL,
    context_value TEXT NOT NULL,
    confidence DECIMAL(3,2) DEFAULT 1.0, -- how confident we are in this context
    source VARCHAR(50), -- user_stated, inferred, feedback
    expires_at TIMESTAMP, -- for temporary context
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    UNIQUE(organization_id, context_type, context_key)
);

CREATE INDEX idx_assistant_context_org ON assistant_context(organization_id);
CREATE INDEX idx_assistant_context_type ON assistant_context(organization_id, context_type);

-- User preferences for assistant behavior
CREATE TABLE assistant_preferences (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    response_style VARCHAR(30) DEFAULT 'balanced', -- concise, balanced, detailed
    tone VARCHAR(30) DEFAULT 'professional', -- casual, professional, formal
    auto_confirm_low_risk BOOLEAN DEFAULT FALSE,
    show_reasoning BOOLEAN DEFAULT TRUE,
    preferred_metrics JSONB DEFAULT '[]', -- metrics user cares most about
    notification_triggers JSONB DEFAULT '[]', -- what should trigger proactive messages
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    UNIQUE(user_id, organization_id)
);

CREATE INDEX idx_assistant_preferences_user ON assistant_preferences(user_id);

-- Feedback for learning
CREATE TABLE assistant_feedback (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    conversation_id UUID REFERENCES assistant_conversations(id) ON DELETE SET NULL,
    message_id UUID REFERENCES assistant_messages(id) ON DELETE SET NULL,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    feedback_type VARCHAR(30) NOT NULL, -- helpful, not_helpful, incorrect, suggestion
    rating INTEGER, -- 1-5 if applicable
    comment TEXT,
    correction TEXT, -- user's correction if incorrect
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_assistant_feedback_conversation ON assistant_feedback(conversation_id);
CREATE INDEX idx_assistant_feedback_type ON assistant_feedback(feedback_type);

-- Proactive suggestions queue
CREATE TABLE assistant_suggestions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    suggestion_type VARCHAR(50) NOT NULL, -- insight, recommendation, alert, reminder
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    priority INTEGER DEFAULT 50, -- 0-100
    trigger_data JSONB, -- data that triggered this suggestion
    status VARCHAR(30) DEFAULT 'pending', -- pending, shown, acted, dismissed
    shown_at TIMESTAMP,
    acted_at TIMESTAMP,
    dismissed_at TIMESTAMP,
    expires_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_assistant_suggestions_org ON assistant_suggestions(organization_id);
CREATE INDEX idx_assistant_suggestions_pending ON assistant_suggestions(organization_id, status) WHERE status = 'pending';
CREATE INDEX idx_assistant_suggestions_expires ON assistant_suggestions(expires_at) WHERE status = 'pending';

-- Update triggers
CREATE TRIGGER update_assistant_conversations_timestamp
    BEFORE UPDATE ON assistant_conversations
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_assistant_context_timestamp
    BEFORE UPDATE ON assistant_context
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_assistant_preferences_timestamp
    BEFORE UPDATE ON assistant_preferences
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
```

---

## API Specifications

### Send Chat Message
**Endpoint**: `POST /api/v1/assistant/chat`
**Auth**: Bearer Token (Viewer+)
**Description**: Send a message to the AI assistant

**Request Body**:
```json
{
  "conversationId": "uuid",
  "message": "How is my SEO doing?",
  "attachments": []
}
```

**Response (200)** - Streamed or complete:
```json
{
  "conversationId": "uuid",
  "messageId": "uuid",
  "response": {
    "content": "Your SEO is performing well! Here's a summary:\n\n**Key Metrics (Last 30 Days)**\n- Organic traffic: 32,000 visitors (+8.2%)\n- Keywords ranking: 2,100 total\n- Top 10 rankings: 180 keywords (+15)\n- Average position: 18.5 (improved by 2.3)\n\n**Highlights**\n- Your article \"Complete Guide to Business Taxes 2024\" reached position #2\n- You gained 150 new keyword rankings\n\n**Areas to Watch**\n- 3 keywords dropped out of top 10 - consider content refresh\n\nWould you like me to show you the detailed keyword rankings or create a content refresh task?",
    "contentType": "text",
    "charts": [
      {
        "type": "line",
        "title": "Organic Traffic Trend",
        "data": {
          "labels": ["Week 1", "Week 2", "Week 3", "Week 4"],
          "datasets": [{"label": "Visitors", "data": [7500, 7800, 8200, 8500]}]
        }
      }
    ],
    "suggestedActions": [
      {"label": "Show keyword rankings", "action": "show_keywords"},
      {"label": "Create content refresh task", "action": "create_task"}
    ]
  },
  "tokensUsed": 450,
  "responseTimeMs": 2100
}
```

### Query with Data Request
**Request Body**:
```json
{
  "message": "Show me my top performing content this month"
}
```

**Response (200)**:
```json
{
  "conversationId": "uuid",
  "messageId": "uuid",
  "response": {
    "content": "Here's your top performing content for January 2024:",
    "contentType": "table",
    "table": {
      "headers": ["Title", "Views", "Leads", "Time on Page", "Trend"],
      "rows": [
        ["Complete Guide to Business Taxes 2024", "5,200", "23", "4:05", "up"],
        ["Startup Financial Planning 101", "3,100", "15", "3:45", "up"],
        ["Tax Deductions for Founders", "2,800", "12", "3:20", "stable"]
      ]
    },
    "suggestedActions": [
      {"label": "Repurpose top content for social", "action": "repurpose_content"},
      {"label": "See detailed analytics", "action": "show_analytics"}
    ]
  }
}
```

### Action Request & Confirmation
**Request Body**:
```json
{
  "message": "Write an article about startup tax deductions"
}
```

**Response (200)**:
```json
{
  "conversationId": "uuid",
  "messageId": "uuid",
  "response": {
    "content": "I'll create a content brief for an article on startup tax deductions. Based on my research:\n\n**Proposed Article:**\n- Title: \"10 Tax Deductions Every Startup Founder Should Know in 2024\"\n- Target Keyword: \"startup tax deductions\" (2,400 monthly searches, KD: 28)\n- Estimated Length: 3,000-3,500 words\n- Content Type: Comprehensive Guide\n\n**Outline:**\n1. Introduction to startup tax deductions\n2. Home office deduction\n3. Vehicle expenses\n4. Professional development\n5. Health insurance premiums\n6. Retirement contributions\n7. Business equipment\n8. Software and subscriptions\n9. Marketing expenses\n10. Common mistakes to avoid\n\nShall I create this content brief and add it to your content calendar?",
    "contentType": "action_request",
    "pendingAction": {
      "id": "action-uuid",
      "type": "create_content_brief",
      "description": "Create content brief for 'startup tax deductions' article",
      "parameters": {
        "title": "10 Tax Deductions Every Startup Founder Should Know in 2024",
        "targetKeyword": "startup tax deductions",
        "estimatedLength": 3500,
        "outline": ["..."]
      },
      "requiresConfirmation": true
    }
  }
}
```

### Confirm Action
**Endpoint**: `POST /api/v1/assistant/actions/{id}/confirm`
**Auth**: Bearer Token (Editor+)
**Description**: Confirm a pending action

**Request Body**:
```json
{
  "modifications": {
    "title": "12 Tax Deductions Every Startup Founder Should Know in 2024"
  }
}
```

**Response (200)**:
```json
{
  "actionId": "uuid",
  "status": "executing",
  "message": "Creating your content brief...",
  "estimatedTime": "5 seconds"
}
```

**Follow-up Response (via WebSocket or polling)**:
```json
{
  "actionId": "uuid",
  "status": "completed",
  "result": {
    "contentBriefId": "uuid",
    "message": "Content brief created successfully! I've added it to your content calendar for next week.",
    "links": [
      {"label": "View Content Brief", "url": "/content/briefs/uuid"},
      {"label": "View Calendar", "url": "/content/calendar"}
    ]
  }
}
```

### Strategic Advisor Query
**Request Body**:
```json
{
  "message": "What should we focus on next?"
}
```

**Response (200)**:
```json
{
  "conversationId": "uuid",
  "messageId": "uuid",
  "response": {
    "content": "Based on your current performance and market opportunity, here are my top 3 recommendations:\n\n**1. Target \"startup tax deductions\" keyword (High Priority)**\n- Search volume: 2,400/month\n- Keyword difficulty: 28 (achievable)\n- Competitor content is 2 years old\n- Aligns with tax season timing\n- **Expected impact:** 500+ monthly visitors in 60 days\n\n**2. Refresh \"Business Formation Guide\" (Medium Priority)**\n- Currently ranking #8, was #4 last month\n- Content is 14 months old\n- Quick win to regain rankings\n- **Expected impact:** Recover 300 monthly visitors\n\n**3. Build backlinks for \"Complete Guide to Business Taxes\" (Medium Priority)**\n- Currently ranking #2, close to #1\n- Competitor has 12 more referring domains\n- Could push to #1 with targeted outreach\n- **Expected impact:** 800+ additional monthly visitors\n\nWould you like me to create action items for any of these recommendations?",
    "contentType": "text",
    "suggestedActions": [
      {"label": "Create content brief for #1", "action": "create_brief_tax"},
      {"label": "Create refresh task for #2", "action": "create_refresh"},
      {"label": "Show backlink opportunities for #3", "action": "show_backlinks"}
    ]
  }
}
```

### Get Proactive Suggestions
**Endpoint**: `GET /api/v1/assistant/suggestions`
**Auth**: Bearer Token (Viewer+)
**Description**: Get pending proactive suggestions

**Response (200)**:
```json
{
  "suggestions": [
    {
      "id": "uuid",
      "type": "insight",
      "priority": 85,
      "title": "Your article just hit page 1!",
      "content": "\"Complete Guide to Business Taxes 2024\" moved from #12 to #8 for \"business taxes guide\". This keyword has 8,100 monthly searches. A few optimizations could push it to top 5.",
      "suggestedActions": [
        {"label": "Show optimization tips", "action": "show_tips"},
        {"label": "Dismiss", "action": "dismiss"}
      ],
      "createdAt": "2024-01-15T10:00:00Z"
    },
    {
      "id": "uuid",
      "type": "alert",
      "priority": 75,
      "title": "Competitor published similar content",
      "content": "Your competitor (competitor.com) just published \"Ultimate Tax Guide for Startups 2024\". This targets similar keywords to your content. Consider refreshing your article to maintain rankings.",
      "suggestedActions": [
        {"label": "Compare content", "action": "compare"},
        {"label": "Create refresh task", "action": "create_refresh"},
        {"label": "Dismiss", "action": "dismiss"}
      ],
      "createdAt": "2024-01-15T09:00:00Z"
    }
  ]
}
```

### Update Preferences
**Endpoint**: `PUT /api/v1/assistant/preferences`
**Auth**: Bearer Token (Viewer+)
**Description**: Update assistant preferences

**Request Body**:
```json
{
  "responseStyle": "concise",
  "tone": "professional",
  "autoConfirmLowRisk": true,
  "showReasoning": false,
  "preferredMetrics": ["organic_traffic", "keyword_rankings", "leads"],
  "notificationTriggers": ["ranking_change", "competitor_activity", "goal_progress"]
}
```

**Response (200)**:
```json
{
  "message": "Preferences updated. I'll adjust my responses to be more concise and will auto-confirm low-risk actions.",
  "preferences": {
    "responseStyle": "concise",
    "tone": "professional",
    "autoConfirmLowRisk": true,
    "showReasoning": false
  }
}
```

---

## Story Breakdown

### BE-210: AI Chat Engine Service
**Goal**: Implement core chat functionality with LLM integration

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/assistant/chat` | POST | Viewer+ | Send message |
| `/api/v1/assistant/conversations` | GET | Viewer+ | List conversations |
| `/api/v1/assistant/conversations/{id}` | GET | Viewer+ | Get conversation |
| `/api/v1/assistant/conversations/{id}` | DELETE | Viewer+ | Delete conversation |

**LLM Integration**:
- Primary: Anthropic Claude 3.5 Sonnet
- Fallback: OpenAI GPT-4
- Streaming responses via SSE
- Context window management

**Prompt Engineering**:
- System prompt with business context
- Tool/function definitions for actions
- Response format instructions
- Safety guardrails

**Business Rules**:
- Maintain conversation context (last 10 messages)
- Include relevant business context in prompts
- Track token usage per user/org
- Rate limit: 100 messages/hour

**Acceptance Criteria**:
- [ ] Chat messages processed correctly
- [ ] Streaming responses work
- [ ] Context maintained in conversation
- [ ] Rate limiting enforced
- [ ] Tokens tracked

---

### BE-211: AI Function Calling Service
**Goal**: Enable AI to call platform functions

**Available Functions**:
```json
{
  "functions": [
    {
      "name": "get_analytics_summary",
      "description": "Get summary of key marketing metrics",
      "parameters": {"period": "string", "metrics": "array"}
    },
    {
      "name": "get_keyword_rankings",
      "description": "Get current keyword ranking positions",
      "parameters": {"limit": "integer", "filter": "string"}
    },
    {
      "name": "get_content_performance",
      "description": "Get performance metrics for content",
      "parameters": {"limit": "integer", "sortBy": "string"}
    },
    {
      "name": "create_content_brief",
      "description": "Create a new content brief",
      "parameters": {"title": "string", "keyword": "string", "outline": "array"}
    },
    {
      "name": "schedule_social_post",
      "description": "Schedule a social media post",
      "parameters": {"platform": "string", "content": "string", "scheduledAt": "datetime"}
    },
    {
      "name": "run_report",
      "description": "Generate a marketing report",
      "parameters": {"reportType": "string", "dateRange": "object"}
    }
  ]
}
```

**Business Rules**:
- High-risk actions require confirmation
- Low-risk queries execute immediately
- Log all action executions
- Rollback capability for reversible actions

**Action Risk Levels**:
- **Low (auto-execute)**: Queries, reports, analytics
- **Medium (confirm)**: Create drafts, schedule posts
- **High (confirm + reason)**: Publish content, delete items, settings changes

**Acceptance Criteria**:
- [ ] Functions call correctly
- [ ] Parameters validated
- [ ] Confirmation flow works
- [ ] Actions execute successfully
- [ ] Errors handled gracefully

---

### BE-212: AI Context Memory Service
**Goal**: Maintain and utilize business context for personalized responses

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/assistant/context` | GET | Admin+ | View context |
| `/api/v1/assistant/context` | POST | Admin+ | Add context |
| `/api/v1/assistant/context/{id}` | DELETE | Admin+ | Remove context |

**Context Types**:
- `business_info` - Industry, size, target audience
- `preference` - User preferences learned
- `decision` - Past decisions and outcomes
- `outcome` - Results of past recommendations

**Context Sources**:
- Business profile (onboarding)
- User statements ("We focus on startups")
- Inferred from behavior
- Feedback corrections

**Business Rules**:
- Context included in system prompt
- Update confidence based on feedback
- Expire temporary context
- Allow manual context management

**Acceptance Criteria**:
- [ ] Context persists correctly
- [ ] Context influences responses
- [ ] Confidence scoring works
- [ ] Expiration handled
- [ ] Manual management works

---

### BE-213: Proactive Suggestions Engine
**Goal**: Generate proactive AI suggestions based on data triggers

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/assistant/suggestions` | GET | Viewer+ | Get suggestions |
| `/api/v1/assistant/suggestions/{id}/act` | POST | Editor+ | Act on suggestion |
| `/api/v1/assistant/suggestions/{id}/dismiss` | POST | Viewer+ | Dismiss |

**Suggestion Triggers**:
- Ranking changes (significant improvements or drops)
- Competitor activity (new content, ranking changes)
- Goal progress (on track, at risk, achieved)
- Opportunities detected (content gaps, quick wins)
- Anomalies (traffic spikes or drops)

**Generation**:
- Background job runs hourly
- Evaluate trigger conditions
- Generate suggestion via AI
- Queue for delivery

**Business Rules**:
- Max 5 pending suggestions per org
- Priority scoring for relevance
- Auto-expire after 7 days
- Don't repeat dismissed suggestions

**Acceptance Criteria**:
- [ ] Triggers fire correctly
- [ ] Suggestions generated relevantly
- [ ] Priority scoring works
- [ ] Act/dismiss updates status
- [ ] Expiration works

---

### BE-214: AI Feedback & Learning Service
**Goal**: Collect feedback and improve AI responses

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/assistant/feedback` | POST | Viewer+ | Submit feedback |
| `/api/v1/assistant/feedback/stats` | GET | Admin+ | Feedback stats |

**Feedback Types**:
- `helpful` - Response was useful
- `not_helpful` - Response wasn't useful
- `incorrect` - Response contained errors
- `suggestion` - User has improvement suggestion

**Learning Application**:
- Update context based on corrections
- Adjust response style based on ratings
- Identify common issues for improvement
- Feed into prompt refinement

**Acceptance Criteria**:
- [ ] Feedback collected
- [ ] Corrections update context
- [ ] Stats tracked
- [ ] Learning applied

---

### FE-210: AI Chat Interface
**Goal**: Build main chat interface for AI assistant

**Wireframe**:
```
+------------------------------------------------------------------+
| AI Marketing Assistant                          [New Chat] [...]  |
+------------------------------------------------------------------+
| Recent Conversations                  | Chat                      |
| +------------------------+            | +-----------------------+ |
| | Q1 Strategy Discussion |            | | Hi! I'm your AI      | |
| | Jan 15, 2024           |            | | marketing assistant. | |
| +------------------------+            | | How can I help today?| |
| | SEO Analysis           |            | +-----------------------+ |
| | Jan 14, 2024           |            |                         |
| +------------------------+            | +-----------------------+ |
| | Content Planning       |            | | [User] How is my SEO | |
| | Jan 12, 2024           |            | | doing?                | |
| +------------------------+            | +-----------------------+ |
|                                       |                         |
|                                       | +-----------------------+ |
|                                       | | [AI] Your SEO is     | |
|                                       | | performing well!     | |
|                                       | |                      | |
|                                       | | [Chart: Traffic]     | |
|                                       | |                      | |
|                                       | | Key Metrics:         | |
|                                       | | - Traffic: 32K (+8%) | |
|                                       | | - Keywords: 2,100    | |
|                                       | |                      | |
|                                       | | [Show Rankings]      | |
|                                       | | [Create Task]        | |
|                                       | +-----------------------+ |
|                                       |                         |
|                                       | +---------------------+ |
|                                       | | Type a message...   | |
|                                       | | [Attach] [Send]     | |
|                                       | +---------------------+ |
+------------------------------------------------------------------+
```

**Components**:
- Conversation sidebar
- Chat message area
- Message input with send
- Rich message rendering (text, charts, tables)
- Suggested action buttons
- Typing indicator

**UX Behaviors**:
- Streaming response display
- Auto-scroll to new messages
- Message reactions (helpful/not helpful)
- Copy message content
- Markdown rendering

**Acceptance Criteria**:
- [ ] Messages send and receive
- [ ] Streaming display works
- [ ] Rich content renders
- [ ] Actions clickable
- [ ] History navigable

---

### FE-211: Action Confirmation Modal
**Goal**: Confirm or modify AI-proposed actions

**Wireframe**:
```
+--------------------------------------------------+
| Confirm Action                               [X] |
+--------------------------------------------------+
| The AI wants to:                                 |
|                                                  |
| Create Content Brief                             |
| ------------------------------------------------|
| Title:                                           |
| [10 Tax Deductions Every Startup Founder...]     |
|                                                  |
| Target Keyword:                                  |
| [startup tax deductions]                         |
|                                                  |
| Estimated Length:                                |
| [3,500 words]                                    |
|                                                  |
| Outline:                                         |
| +----------------------------------------------+ |
| | 1. Introduction                              | |
| | 2. Home office deduction                     | |
| | 3. Vehicle expenses                          | |
| | ... (editable list)                          | |
| +----------------------------------------------+ |
|                                                  |
| [Cancel]                    [Modify] [Confirm]   |
+--------------------------------------------------+
```

**Components**:
- Action description
- Editable parameters
- Confirm/Cancel buttons
- Modification option

**Acceptance Criteria**:
- [ ] Action details shown
- [ ] Parameters editable
- [ ] Confirm executes action
- [ ] Cancel returns to chat
- [ ] Modifications applied

---

### FE-212: AI Suggestions Panel
**Goal**: Display proactive suggestions

**Wireframe**:
```
+------------------------------------------------------------------+
| +------------------------------------------------------------+   |
| | [!] Your article just hit page 1!                     [X]  |   |
| |                                                            |   |
| | "Complete Guide to Business Taxes 2024" moved to #8 for   |   |
| | "business taxes guide" (8,100 monthly searches).          |   |
| |                                                            |   |
| | [Show Optimization Tips] [Dismiss]                         |   |
| +------------------------------------------------------------+   |
+------------------------------------------------------------------+
```

**Components**:
- Suggestion card
- Priority indicator
- Action buttons
- Dismiss button

**Display Locations**:
- Dashboard sidebar
- Chat interface header
- Notification center

**Acceptance Criteria**:
- [ ] Suggestions display
- [ ] Priority ordering works
- [ ] Actions execute
- [ ] Dismiss removes

---

### FE-213: AI Preferences Settings
**Goal**: Configure assistant behavior

**Wireframe**:
```
+------------------------------------------------------------------+
| AI Assistant Preferences                                          |
+------------------------------------------------------------------+
| Response Style                                                    |
| [Concise] [Balanced] [Detailed]                                  |
|                                                                  |
| Tone                                                              |
| [Casual] [Professional] [Formal]                                 |
|                                                                  |
| Actions                                                           |
| [ ] Auto-confirm low-risk actions (queries, reports)             |
| [x] Show reasoning behind recommendations                         |
|                                                                  |
| Preferred Metrics (shown first in summaries)                      |
| [x] Organic Traffic                                               |
| [x] Keyword Rankings                                              |
| [x] Leads Generated                                               |
| [ ] Revenue                                                       |
| [ ] Social Engagement                                             |
|                                                                  |
| Proactive Suggestions                                             |
| Notify me about:                                                  |
| [x] Significant ranking changes                                   |
| [x] Competitor activity                                           |
| [x] Goal progress updates                                         |
| [ ] Content opportunities                                         |
|                                                                  |
| [Save Preferences]                                                |
+------------------------------------------------------------------+
```

**Components**:
- Style/tone selectors
- Toggle switches
- Checkbox groups
- Save button

**Acceptance Criteria**:
- [ ] All preferences editable
- [ ] Settings persist
- [ ] Changes affect responses
- [ ] Defaults sensible

---

### FE-214: Conversation History
**Goal**: Browse and manage past conversations

**Wireframe**:
```
+------------------------------------------------------------------+
| Conversation History                     [Search] [Export]        |
+------------------------------------------------------------------+
| Filter: [All v] [This Month v]                                   |
+------------------------------------------------------------------+
| +------------------------------------------------------------+   |
| | Q1 Strategy Discussion                         Jan 15      |   |
| | "Based on your performance, I recommend..."                |   |
| | [Star] [Archive] [Delete]                                  |   |
| +------------------------------------------------------------+   |
| | SEO Analysis                                   Jan 14      |   |
| | "Your SEO is performing well..."                           |   |
| | [Star] [Archive] [Delete]                                  |   |
| +------------------------------------------------------------+   |
| | Content Planning                               Jan 12      |   |
| | "I've created a content calendar..."                       |   |
| | [Star] [Archive] [Delete]                                  |   |
| +------------------------------------------------------------+   |
+------------------------------------------------------------------+
```

**Components**:
- Conversation list
- Search and filter
- Star/archive/delete actions
- Conversation preview

**Acceptance Criteria**:
- [ ] History displays
- [ ] Search works
- [ ] Filtering works
- [ ] Actions work
- [ ] Click opens conversation

---

### INT-210: AI Chat Integration
**Goal**: Connect chat UI to AI backend

**Technical Requirements**:
- SSE (Server-Sent Events) for streaming
- WebSocket fallback
- Token display for transparency
- Error recovery

**Message Flow**:
1. User sends message
2. FE shows "thinking" state
3. BE processes, calls LLM
4. Response streams back
5. FE renders progressively
6. Actions render after complete

**Acceptance Criteria**:
- [ ] Streaming works
- [ ] Actions render correctly
- [ ] Errors handled
- [ ] Retry on failure

---

### INT-211: AI Action Execution Integration
**Goal**: Connect action confirmation to execution

**Action Flow**:
1. AI proposes action
2. Modal shows with parameters
3. User confirms (with optional mods)
4. BE executes action
5. Result returned and displayed
6. Logged in transparency log

**Acceptance Criteria**:
- [ ] Confirmation flow works
- [ ] Modifications apply
- [ ] Execution succeeds
- [ ] Results display
- [ ] Errors handled

---

### QA-210: AI Assistant Test Suite
**Goal**: Comprehensive testing for AI assistant

**Test Types**:
- [x] Unit Tests (FE - Vitest)
- [x] Unit Tests (BE - JUnit 5)
- [x] Integration Tests
- [x] E2E Tests (Playwright)

**Test Cases**:
| ID | Type | Scenario | Expected Result | Priority |
|----|------|----------|-----------------|----------|
| TC-210-001 | Happy Path | Send message | Response received | P0 |
| TC-210-002 | Happy Path | Query analytics | Data displayed | P0 |
| TC-210-003 | Happy Path | Request action | Confirmation shown | P0 |
| TC-210-004 | Happy Path | Confirm action | Action executes | P0 |
| TC-210-005 | Happy Path | View suggestions | Suggestions display | P0 |
| TC-210-006 | Edge Case | Rate limit hit | Error message shown | P1 |
| TC-210-007 | Edge Case | LLM timeout | Retry with fallback | P1 |
| TC-210-008 | Happy Path | Update preferences | Behavior changes | P1 |
| TC-210-009 | Happy Path | Submit feedback | Feedback recorded | P1 |
| TC-210-010 | Integration | Context in prompt | Relevant responses | P1 |

**Test Data Setup**:
- Mock LLM responses
- Sample conversation threads
- Action fixtures
- Context entries

**Acceptance Criteria**:
- [ ] 80%+ code coverage
- [ ] All P0 tests passing
- [ ] LLM mocking works
- [ ] Streaming testable

---

## Coverage Checklist

| PRD Section | Story IDs | Status |
|-------------|-----------|--------|
| Natural Language Control | BE-210, BE-211, FE-210 | Covered |
| Strategic Advisor | BE-212, BE-213 | Covered |
| Learning & Customization | BE-214, FE-213 | Covered |
| Chat Interface | FE-210, FE-211, FE-214 | Covered |
| Proactive Suggestions | BE-213, FE-212 | Covered |
| Integration | INT-210, INT-211 | Covered |
| Testing | QA-210 | Covered |

---

## Module Dependencies Graph

```
MOD-13 (AI Marketing Assistant)
├── MOD-01 (Infrastructure) - Required
├── MOD-02 (Auth) - Required
└── All Other Modules - For action execution
```

---

## Release Criteria for MOD-13

**MVP Requirements**:
- [ ] Basic chat interface
- [ ] Analytics queries work
- [ ] Simple actions (create brief, run report)
- [ ] Conversation history

**Full Release Requirements**:
- [ ] All platform actions available
- [ ] Proactive suggestions
- [ ] Context memory
- [ ] Learning from feedback
- [ ] Streaming responses
- [ ] Preferences customization
