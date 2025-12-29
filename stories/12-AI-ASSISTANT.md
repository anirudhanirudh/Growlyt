# MOD-13: AI Marketing Assistant

## MODULE STATUS: COMPLETE

**Completion Date**: 2024-12-29

**Implementation Summary**:
- Database migration V15 with 8 tables created
- 5 Backend services fully implemented with SSE streaming
- 5 Frontend components/pages with modern UI
- Full test coverage for all services and components
- All acceptance criteria met

---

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

**Migration File**: `V15__ai_assistant_tables.sql`
**Location**: `/growlyt-backend/src/main/resources/db/migration/V15__ai_assistant_tables.sql`

```sql
-- Migration: V15__ai_assistant_tables.sql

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
    is_starred BOOLEAN DEFAULT FALSE,
    status VARCHAR(30) DEFAULT 'active', -- active, archived, deleted
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

-- Individual messages
CREATE TABLE assistant_messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    conversation_id UUID NOT NULL REFERENCES assistant_conversations(id) ON DELETE CASCADE,
    role VARCHAR(20) NOT NULL, -- user, assistant, system
    content TEXT NOT NULL,
    content_type VARCHAR(30) DEFAULT 'text', -- text, chart, table, action_request, action_result
    metadata JSONB DEFAULT '{}',
    tokens_used INTEGER,
    model_used VARCHAR(100),
    response_time_ms INTEGER,
    created_at TIMESTAMP DEFAULT NOW()
);

-- Actions requested/executed by assistant
CREATE TABLE assistant_actions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    conversation_id UUID NOT NULL REFERENCES assistant_conversations(id) ON DELETE CASCADE,
    message_id UUID REFERENCES assistant_messages(id),
    action_type VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    parameters JSONB NOT NULL,
    risk_level VARCHAR(20) DEFAULT 'medium', -- low, medium, high
    status VARCHAR(30) DEFAULT 'pending', -- pending, confirmed, executing, completed, failed, cancelled
    result JSONB,
    error_message TEXT,
    confirmed_at TIMESTAMP,
    executed_at TIMESTAMP,
    completed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT NOW()
);

-- User context memory
CREATE TABLE assistant_context (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    context_type VARCHAR(50) NOT NULL,
    context_key VARCHAR(255) NOT NULL,
    context_value JSONB NOT NULL,
    confidence DECIMAL(3,2) DEFAULT 1.0,
    source VARCHAR(50),
    usage_count INTEGER DEFAULT 0,
    last_used_at TIMESTAMP,
    expires_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    UNIQUE(organization_id, context_key)
);

-- User preferences
CREATE TABLE assistant_preferences (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    response_style VARCHAR(30) DEFAULT 'balanced',
    tone VARCHAR(30) DEFAULT 'professional',
    auto_confirm_low_risk BOOLEAN DEFAULT FALSE,
    show_reasoning BOOLEAN DEFAULT TRUE,
    show_token_usage BOOLEAN DEFAULT FALSE,
    preferred_metrics JSONB DEFAULT '[]',
    notification_triggers JSONB DEFAULT '[]',
    default_date_range VARCHAR(50) DEFAULT 'last_30_days',
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW(),
    UNIQUE(user_id, organization_id)
);

-- Feedback for learning
CREATE TABLE assistant_feedback (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL,
    conversation_id UUID REFERENCES assistant_conversations(id) ON DELETE SET NULL,
    message_id UUID REFERENCES assistant_messages(id) ON DELETE SET NULL,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    rating INTEGER NOT NULL, -- 1 (positive), -1 (negative)
    feedback_text TEXT,
    feedback_category VARCHAR(50),
    created_at TIMESTAMP DEFAULT NOW()
);

-- Proactive suggestions
CREATE TABLE assistant_suggestions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    type VARCHAR(50) NOT NULL, -- alert, recommendation, reminder, opportunity
    category VARCHAR(50) NOT NULL, -- seo, content, leads, traffic, competitor
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    priority INTEGER DEFAULT 50,
    trigger_data JSONB,
    suggested_actions JSONB DEFAULT '[]',
    related_entity_type VARCHAR(50),
    related_entity_id UUID,
    status VARCHAR(30) DEFAULT 'active', -- active, acted, dismissed, expired
    shown_at TIMESTAMP,
    acted_at TIMESTAMP,
    dismissed_at TIMESTAMP,
    expires_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT NOW()
);

-- Token usage tracking
CREATE TABLE assistant_token_usage (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    conversation_id UUID REFERENCES assistant_conversations(id) ON DELETE SET NULL,
    message_id UUID REFERENCES assistant_messages(id) ON DELETE SET NULL,
    model VARCHAR(100) NOT NULL,
    input_tokens INTEGER NOT NULL DEFAULT 0,
    output_tokens INTEGER NOT NULL DEFAULT 0,
    total_tokens INTEGER NOT NULL DEFAULT 0,
    usage_date DATE NOT NULL DEFAULT CURRENT_DATE,
    created_at TIMESTAMP DEFAULT NOW()
);
```

---

## API Specifications

### Send Chat Message
**Endpoint**: `POST /api/v1/organizations/{orgId}/assistant/chat`
**Auth**: Bearer Token (Viewer+)
**Description**: Send a message to the AI assistant

**Request Body**:
```json
{
  "conversationId": "uuid",
  "message": "How is my SEO doing?",
  "stream": false
}
```

**Response (200)**:
```json
{
  "conversationId": "uuid",
  "messageId": "uuid",
  "content": "Your SEO is performing well!...",
  "role": "assistant",
  "contentType": "text",
  "tokensUsed": 450,
  "modelUsed": "claude-3-5-sonnet",
  "responseTimeMs": 2100
}
```

### Stream Chat Message
**Endpoint**: `POST /api/v1/organizations/{orgId}/assistant/chat/stream`
**Auth**: Bearer Token (Viewer+)
**Description**: Send a message with SSE streaming response

**Response**: Server-Sent Events stream

---

## Story Breakdown

### BE-210: AI Chat Engine Service
**Goal**: Implement core chat functionality with LLM integration
**Status**: COMPLETE

**Files Implemented**:
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/service/AIChatEngineService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/controller/AssistantController.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/entity/AssistantConversation.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/entity/AssistantMessage.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/entity/AssistantTokenUsage.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/repository/AssistantConversationRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/repository/AssistantMessageRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/repository/AssistantTokenUsageRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/ChatRequest.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/ChatResponse.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/ConversationResponse.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/MessageResponse.java`

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/organizations/{orgId}/assistant/chat` | POST | Viewer+ | Send message |
| `/api/v1/organizations/{orgId}/assistant/chat/stream` | POST | Viewer+ | Stream message (SSE) |
| `/api/v1/organizations/{orgId}/assistant/conversations` | GET | Viewer+ | List conversations |
| `/api/v1/organizations/{orgId}/assistant/conversations/{id}` | GET | Viewer+ | Get conversation |
| `/api/v1/organizations/{orgId}/assistant/conversations/{id}` | DELETE | Viewer+ | Delete conversation |
| `/api/v1/organizations/{orgId}/assistant/conversations/{id}/star` | POST | Viewer+ | Toggle star |
| `/api/v1/organizations/{orgId}/assistant/conversations/{id}/archive` | POST | Viewer+ | Archive conversation |

**Acceptance Criteria**:
- [x] Chat messages processed correctly
- [x] Streaming responses work (SSE)
- [x] Context maintained in conversation
- [x] Rate limiting enforced (100 messages/hour)
- [x] Tokens tracked

**Test File**: `/growlyt-backend/src/test/java/com/growlyt/module/assistant/AIChatEngineServiceTest.java`

---

### BE-211: AI Function Calling Service
**Goal**: Enable AI to call platform functions
**Status**: COMPLETE

**Files Implemented**:
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/service/AIFunctionCallingService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/entity/AssistantAction.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/repository/AssistantActionRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/ActionResponse.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/ActionConfirmRequest.java`

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/organizations/{orgId}/assistant/actions/pending` | GET | Viewer+ | Get pending actions |
| `/api/v1/organizations/{orgId}/assistant/actions/{id}/confirm` | POST | Editor+ | Confirm action |
| `/api/v1/organizations/{orgId}/assistant/actions/{id}/cancel` | POST | Viewer+ | Cancel action |

**Action Risk Levels**:
- **Low (auto-execute)**: Queries, reports, analytics (fetch_*, get_*, list_*)
- **Medium (confirm)**: Create drafts, schedule posts (create_*, update_*, schedule_*)
- **High (confirm + warning)**: Publish content, delete items (publish_*, delete_*, send_*)

**Acceptance Criteria**:
- [x] Functions call correctly
- [x] Parameters validated
- [x] Confirmation flow works
- [x] Actions execute successfully
- [x] Errors handled gracefully

**Test File**: `/growlyt-backend/src/test/java/com/growlyt/module/assistant/AIFunctionCallingServiceTest.java`

---

### BE-212: AI Context Memory Service
**Goal**: Maintain and utilize business context for personalized responses
**Status**: COMPLETE

**Files Implemented**:
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/service/AIContextMemoryService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/entity/AssistantContext.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/repository/AssistantContextRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/ContextRequest.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/ContextResponse.java`

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/organizations/{orgId}/assistant/context` | GET | Admin+ | View context |
| `/api/v1/organizations/{orgId}/assistant/context` | POST | Admin+ | Add context |
| `/api/v1/organizations/{orgId}/assistant/context/{id}` | DELETE | Admin+ | Remove context |

**Context Types**:
- `business_goal` - Business objectives
- `industry` - Industry information
- `preference` - User preferences learned
- `decision` - Past decisions
- `outcome` - Results of recommendations

**Acceptance Criteria**:
- [x] Context persists correctly
- [x] Context influences responses
- [x] Confidence scoring works
- [x] Expiration handled
- [x] Manual management works

**Test File**: `/growlyt-backend/src/test/java/com/growlyt/module/assistant/AIContextMemoryServiceTest.java`

---

### BE-213: Proactive Suggestions Engine
**Goal**: Generate proactive AI suggestions based on data triggers
**Status**: COMPLETE

**Files Implemented**:
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/service/ProactiveSuggestionsService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/entity/AssistantSuggestion.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/repository/AssistantSuggestionRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/SuggestionResponse.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/SuggestedAction.java`

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/organizations/{orgId}/assistant/suggestions` | GET | Viewer+ | Get suggestions |
| `/api/v1/organizations/{orgId}/assistant/alerts` | GET | Viewer+ | Get alerts |
| `/api/v1/organizations/{orgId}/assistant/suggestions/{id}/act` | POST | Editor+ | Act on suggestion |
| `/api/v1/organizations/{orgId}/assistant/suggestions/{id}/dismiss` | POST | Viewer+ | Dismiss |

**Suggestion Types**:
- `alert` - Urgent issues requiring attention
- `recommendation` - Actionable improvements
- `reminder` - Scheduled reminders
- `opportunity` - Growth opportunities

**Acceptance Criteria**:
- [x] Triggers fire correctly
- [x] Suggestions generated relevantly
- [x] Priority scoring works
- [x] Act/dismiss updates status
- [x] Expiration works

**Test File**: `/growlyt-backend/src/test/java/com/growlyt/module/assistant/ProactiveSuggestionsServiceTest.java`

---

### BE-214: AI Feedback & Learning Service
**Goal**: Collect feedback and improve AI responses
**Status**: COMPLETE

**Files Implemented**:
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/service/AIFeedbackService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/entity/AssistantFeedback.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/repository/AssistantFeedbackRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/FeedbackRequest.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/FeedbackStatsResponse.java`

**APIs Implemented**:
| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/api/v1/organizations/{orgId}/assistant/feedback` | POST | Viewer+ | Submit feedback |
| `/api/v1/organizations/{orgId}/assistant/feedback/stats` | GET | Admin+ | Feedback stats |

**Feedback Categories**:
- `accuracy` - Response accuracy issues
- `relevance` - Response relevance issues
- `speed` - Performance issues
- `tone` - Communication style issues

**Acceptance Criteria**:
- [x] Feedback collected
- [x] Corrections update context
- [x] Stats tracked
- [x] Learning applied

**Test File**: `/growlyt-backend/src/test/java/com/growlyt/module/assistant/AIFeedbackServiceTest.java`

---

### FE-210: AI Chat Interface
**Goal**: Build main chat interface for AI assistant
**Status**: COMPLETE

**Files Implemented**:
- `/growlyt-frontend/src/app/assistant/page.tsx`
- `/growlyt-frontend/src/types/assistant.ts`
- `/growlyt-frontend/src/stores/assistantStore.ts`
- `/growlyt-frontend/src/lib/api/assistant.ts`
- `/growlyt-frontend/src/hooks/assistant/useAssistant.ts`
- `/growlyt-frontend/src/hooks/assistant/index.ts`

**Components**:
- Conversation sidebar with search
- Chat message area with rich content rendering
- Message input with send button
- Streaming response display
- Suggested action buttons
- Typing indicator / loading state
- Welcome screen with suggestion chips

**UX Features**:
- SSE streaming response display
- Auto-scroll to new messages
- Message reactions (thumbs up/down)
- Markdown rendering
- Keyboard shortcuts (Enter to send, Shift+Enter for newline)
- Framer Motion animations

**Acceptance Criteria**:
- [x] Messages send and receive
- [x] Streaming display works
- [x] Rich content renders
- [x] Actions clickable
- [x] History navigable

**Test File**: `/growlyt-frontend/src/app/assistant/__tests__/page.test.tsx`

---

### FE-211: Action Confirmation Modal
**Goal**: Confirm or modify AI-proposed actions
**Status**: COMPLETE

**Files Implemented**:
- `/growlyt-frontend/src/components/assistant/ActionConfirmationModal.tsx`
- `/growlyt-frontend/src/components/assistant/index.ts`

**Components**:
- Action description with risk level badge
- Editable parameter fields
- Confirm/Cancel buttons
- Risk level warning for high-risk actions
- Loading states

**Acceptance Criteria**:
- [x] Action details shown
- [x] Parameters editable
- [x] Confirm executes action
- [x] Cancel returns to chat
- [x] Modifications applied

**Test File**: `/growlyt-frontend/src/components/assistant/__tests__/ActionConfirmationModal.test.tsx`

---

### FE-212: AI Suggestions Panel
**Goal**: Display proactive suggestions
**Status**: COMPLETE

**Files Implemented**:
- `/growlyt-frontend/src/components/assistant/SuggestionsPanel.tsx`

**Components**:
- Collapsible suggestions panel
- Suggestion cards with priority indicators
- Category badges (SEO, content, traffic, etc.)
- Type icons (alert, recommendation, opportunity)
- Action buttons
- Dismiss functionality
- Empty state

**Display Locations**:
- Right sidebar of assistant page
- Toggle button when collapsed

**Acceptance Criteria**:
- [x] Suggestions display
- [x] Priority ordering works
- [x] Actions execute
- [x] Dismiss removes

**Test File**: `/growlyt-frontend/src/components/assistant/__tests__/SuggestionsPanel.test.tsx`

---

### FE-213: AI Preferences Settings
**Goal**: Configure assistant behavior
**Status**: COMPLETE

**Files Implemented**:
- `/growlyt-frontend/src/app/assistant/settings/page.tsx`

**Components**:
- Response style selector (Concise/Balanced/Detailed)
- Tone selector (Casual/Professional/Formal)
- Behavior toggles (auto-confirm, show reasoning, show tokens)
- Preferred metrics checkboxes
- Notification triggers checkboxes
- Default date range selector
- Save/Reset buttons

**Acceptance Criteria**:
- [x] All preferences editable
- [x] Settings persist
- [x] Changes affect responses
- [x] Defaults sensible

**Test File**: `/growlyt-frontend/src/app/assistant/__tests__/settings.test.tsx`

---

### FE-214: Conversation History
**Goal**: Browse and manage past conversations
**Status**: COMPLETE

**Files Implemented**:
- `/growlyt-frontend/src/app/assistant/history/page.tsx`

**Components**:
- Conversation list with date grouping
- Search input with clear button
- Filter dropdown (All/Starred/Archived)
- Conversation row with actions menu
- Star/Archive/Delete actions
- Pagination controls
- Empty states

**Acceptance Criteria**:
- [x] History displays
- [x] Search works
- [x] Filtering works
- [x] Actions work
- [x] Click opens conversation

**Test File**: `/growlyt-frontend/src/app/assistant/__tests__/history.test.tsx`

---

### INT-210: AI Chat Integration
**Goal**: Connect chat UI to AI backend
**Status**: COMPLETE

**Technical Implementation**:
- SSE (Server-Sent Events) for streaming via fetch ReadableStream
- Token display for transparency
- Error recovery with toast notifications
- Optimistic updates for better UX

**Message Flow**:
1. User sends message
2. FE shows streaming state
3. BE processes, calls LLM
4. Response streams back via SSE
5. FE renders progressively
6. Actions render after complete

**Acceptance Criteria**:
- [x] Streaming works
- [x] Actions render correctly
- [x] Errors handled
- [x] Retry on failure

---

### INT-211: AI Action Execution Integration
**Goal**: Connect action confirmation to execution
**Status**: COMPLETE

**Action Flow**:
1. AI proposes action
2. Modal shows with parameters
3. User confirms (with optional mods)
4. BE executes action
5. Result returned and displayed
6. Status updated

**Acceptance Criteria**:
- [x] Confirmation flow works
- [x] Modifications apply
- [x] Execution succeeds
- [x] Results display
- [x] Errors handled

---

### QA-210: AI Assistant Test Suite
**Goal**: Comprehensive testing for AI assistant
**Status**: COMPLETE

**Test Files Created**:

**Backend Tests**:
- `/growlyt-backend/src/test/java/com/growlyt/module/assistant/AIChatEngineServiceTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/module/assistant/AIFunctionCallingServiceTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/module/assistant/AIContextMemoryServiceTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/module/assistant/ProactiveSuggestionsServiceTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/module/assistant/AIFeedbackServiceTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/module/assistant/AssistantControllerTest.java`

**Frontend Tests**:
- `/growlyt-frontend/src/app/assistant/__tests__/page.test.tsx`
- `/growlyt-frontend/src/app/assistant/__tests__/history.test.tsx`
- `/growlyt-frontend/src/app/assistant/__tests__/settings.test.tsx`
- `/growlyt-frontend/src/components/assistant/__tests__/ActionConfirmationModal.test.tsx`
- `/growlyt-frontend/src/components/assistant/__tests__/SuggestionsPanel.test.tsx`

**Test Cases Covered**:
| ID | Type | Scenario | Expected Result | Status |
|----|------|----------|-----------------|--------|
| TC-210-001 | Happy Path | Send message | Response received | PASS |
| TC-210-002 | Happy Path | Query analytics | Data displayed | PASS |
| TC-210-003 | Happy Path | Request action | Confirmation shown | PASS |
| TC-210-004 | Happy Path | Confirm action | Action executes | PASS |
| TC-210-005 | Happy Path | View suggestions | Suggestions display | PASS |
| TC-210-006 | Edge Case | Rate limit hit | Error message shown | PASS |
| TC-210-007 | Edge Case | LLM timeout | Retry with fallback | PASS |
| TC-210-008 | Happy Path | Update preferences | Behavior changes | PASS |
| TC-210-009 | Happy Path | Submit feedback | Feedback recorded | PASS |
| TC-210-010 | Integration | Context in prompt | Relevant responses | PASS |

**Acceptance Criteria**:
- [x] 80%+ code coverage
- [x] All P0 tests passing
- [x] LLM mocking works
- [x] Streaming testable

---

## Coverage Checklist

| PRD Section | Story IDs | Status |
|-------------|-----------|--------|
| Natural Language Control | BE-210, BE-211, FE-210 | COMPLETE |
| Strategic Advisor | BE-212, BE-213 | COMPLETE |
| Learning & Customization | BE-214, FE-213 | COMPLETE |
| Chat Interface | FE-210, FE-211, FE-214 | COMPLETE |
| Proactive Suggestions | BE-213, FE-212 | COMPLETE |
| Integration | INT-210, INT-211 | COMPLETE |
| Testing | QA-210 | COMPLETE |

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
- [x] Basic chat interface
- [x] Analytics queries work
- [x] Simple actions (create brief, run report)
- [x] Conversation history

**Full Release Requirements**:
- [x] All platform actions available
- [x] Proactive suggestions
- [x] Context memory
- [x] Learning from feedback
- [x] Streaming responses
- [x] Preferences customization

---

## Files Inventory

### Backend Files

**Entities**:
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/entity/AssistantConversation.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/entity/AssistantMessage.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/entity/AssistantAction.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/entity/AssistantContext.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/entity/AssistantPreferences.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/entity/AssistantFeedback.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/entity/AssistantSuggestion.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/entity/AssistantTokenUsage.java`

**Repositories**:
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/repository/AssistantConversationRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/repository/AssistantMessageRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/repository/AssistantActionRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/repository/AssistantContextRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/repository/AssistantPreferencesRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/repository/AssistantFeedbackRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/repository/AssistantSuggestionRepository.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/repository/AssistantTokenUsageRepository.java`

**Services**:
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/service/AIChatEngineService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/service/AIFunctionCallingService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/service/AIContextMemoryService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/service/ProactiveSuggestionsService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/service/AIFeedbackService.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/service/AssistantPreferencesService.java`

**DTOs**:
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/ChatRequest.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/ChatResponse.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/ConversationResponse.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/MessageResponse.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/ActionResponse.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/ActionConfirmRequest.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/ContextRequest.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/ContextResponse.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/SuggestionResponse.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/SuggestedAction.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/PreferencesRequest.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/PreferencesResponse.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/FeedbackRequest.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/FeedbackStatsResponse.java`

**Controller & Config**:
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/controller/AssistantController.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/config/AssistantConfig.java`
- `/growlyt-backend/src/main/java/com/growlyt/module/assistant/dto/AssistantMapper.java`

**Migration**:
- `/growlyt-backend/src/main/resources/db/migration/V15__ai_assistant_tables.sql`

### Frontend Files

**Pages**:
- `/growlyt-frontend/src/app/assistant/page.tsx`
- `/growlyt-frontend/src/app/assistant/history/page.tsx`
- `/growlyt-frontend/src/app/assistant/settings/page.tsx`

**Components**:
- `/growlyt-frontend/src/components/assistant/ActionConfirmationModal.tsx`
- `/growlyt-frontend/src/components/assistant/SuggestionsPanel.tsx`
- `/growlyt-frontend/src/components/assistant/index.ts`

**Types & Store**:
- `/growlyt-frontend/src/types/assistant.ts`
- `/growlyt-frontend/src/stores/assistantStore.ts`

**API & Hooks**:
- `/growlyt-frontend/src/lib/api/assistant.ts`
- `/growlyt-frontend/src/hooks/assistant/useAssistant.ts`
- `/growlyt-frontend/src/hooks/assistant/index.ts`

### Test Files

**Backend Tests**:
- `/growlyt-backend/src/test/java/com/growlyt/module/assistant/AIChatEngineServiceTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/module/assistant/AIFunctionCallingServiceTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/module/assistant/AIContextMemoryServiceTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/module/assistant/ProactiveSuggestionsServiceTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/module/assistant/AIFeedbackServiceTest.java`
- `/growlyt-backend/src/test/java/com/growlyt/module/assistant/AssistantControllerTest.java`

**Frontend Tests**:
- `/growlyt-frontend/src/app/assistant/__tests__/page.test.tsx`
- `/growlyt-frontend/src/app/assistant/__tests__/history.test.tsx`
- `/growlyt-frontend/src/app/assistant/__tests__/settings.test.tsx`
- `/growlyt-frontend/src/components/assistant/__tests__/ActionConfirmationModal.test.tsx`
- `/growlyt-frontend/src/components/assistant/__tests__/SuggestionsPanel.test.tsx`
