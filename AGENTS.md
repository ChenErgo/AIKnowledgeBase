# Project Init: AI Knowledge Base & Ticket Assistant

## 1. Project Goal

Build a production-style AI application that demonstrates **AI Application Engineering**, not model training.

The system provides:
- Enterprise Knowledge Base Q&A (RAG)
- Ticket Assistant (classification, summary, reply draft)
- Engineering gateway with auth, tenant isolation, audit, caching, degradation
- All LLM capabilities are provided via **Dify + cloud model APIs (ModelScope / 魔搭)**

No local model inference is allowed.

---

## 2. High-level Architecture

- Frontend: Web (Next.js + TypeScript)
- Backend Gateway: Java Spring Boot 3
- AI Orchestration: Dify (Chat App + Workflow)
- Model Provider: ModelScope API via Dify
- Storage: MySQL + Redis
- Deployment: docker-compose

Frontend → Java Gateway → Dify → Cloud LLM

The Java service is the **single entry point** for frontend requests.

---

## 3. Core Design Principles

1. The backend is an **AI Gateway**, not a thin proxy.
2. All requests must pass through:
   - JWT Authentication
   - Department-based tenant isolation (HR / SUPPORT)
   - Audit logging
   - Timeout & fallback
   - Cost & token tracking (estimated)
3. Frontend must NEVER call Dify directly.
4. Dify handles:
   - RAG (dataset, embedding, retrieval)
   - Workflow orchestration
5. Java handles:
   - User system
   - Tenant routing
   - Stability, observability, governance

---

## 4. Functional Scope

### 4.1 Authentication
- JWT-based login
- Two built-in users for demo:
  - hr_user / 123456 (dept=HR)
  - support_user / 123456 (dept=SUPPORT)

### 4.2 Knowledge Base Chat
- Endpoint: POST /api/chat
- Behavior:
  - Identify user department
  - Route to corresponding Dify Chat App / Dataset
  - Return answer with citations
  - Cache (dept + question) for 5 minutes
  - Log audit record

### 4.3 Ticket Assistant
- Endpoint: POST /api/ticket/draft
- Use Dify Workflow
- Output structured JSON:
  - category
  - summary
  - reply_draft
  - suggested_articles
  - missing_info

### 4.4 Metrics
- Endpoint: GET /api/metrics
- Aggregated statistics from MySQL:
  - total calls
  - success rate
  - average latency
  - total tokens
  - estimated cost

---

## 5. Dify Integration Rules

- All Dify API calls must be wrapped in a `DifyClient`
- Dify configuration is injected via environment variables:
  - DIFY_BASE_URL
  - DIFY_API_KEY
  - DIFY_CHAT_APP_ID_HR
  - DIFY_CHAT_APP_ID_SUPPORT
  - DIFY_TICKET_WORKFLOW_ID
- Support mock mode:
  - If `DIFY_MOCK=true`, return static fake responses

---

## 6. Repository Structure (Monorepo)

- backend/
- frontend/
- infra/
- README.md

---

## 7. Implementation Order (Strict)

Step 1. Project structure
Step 2. docker-compose + env + schema.sql
Step 3. Spring Boot base project
Step 4. JWT login & users
Step 5. /api/chat
Step 6. /api/ticket/draft
Step 7. /api/metrics
Step 8. Frontend pages
Step 9. README & demo script
Step 10. Troubleshooting

Each step must produce runnable code.

---

## 8. Coding Conventions

- Java: Spring Boot 3, JPA, Lombok
- Unified API response:
  `{ request_id, data, error }`
- All secrets from env vars
- CORS enabled
- No hardcoded credentials

