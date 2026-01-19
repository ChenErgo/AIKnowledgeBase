# AI Knowledge Base & Ticket Assistant

这是一个**AI 应用工程**示例项目，演示企业知识库问答（RAG）与工单助手的端到端链路。所有 LLM 能力通过 Dify + 云模型 API 调用，后端 Java 作为唯一入口，负责认证、审计、租户隔离、缓存、降级等治理能力。

## 架构概览

Frontend (Next.js) → Java Gateway (Spring Boot) → Dify → Cloud LLM

- Frontend：只调用 Java Gateway
- Java Gateway：JWT 认证、部门隔离、审计日志、缓存与指标
- Dify：RAG 数据集与 Workflow 编排

## 前端体验

- 中英文切换，默认英文
- AI 回答支持基础 Markdown（标题/列表/代码/链接/加粗/斜体）
- 回答支持“流式/即时”切换（前端模拟逐字展示）
- 每个面板独立滚动，不再依赖整页滚动

## 目录结构

- `backend/` Spring Boot 3 网关
- `frontend/` Next.js 前端
- `infra/` docker-compose、MySQL/Redis 初始化

## 快速开始

### 1) 准备环境变量

已提供根目录 `.env`，请至少完成以下字段：

- `DIFY_BASE_URL`
- `DIFY_API_KEY`
- `DIFY_CHAT_APP_ID_HR`
- `DIFY_CHAT_APP_ID_SUPPORT`
- `DIFY_TICKET_WORKFLOW_ID`
- `JWT_SECRET`（建议长度 >= 32）

如果你暂时不接 Dify，可保持：

- `DIFY_MOCK=true`

### 2) 启动依赖服务

```bash
docker compose -f infra/docker-compose.yml --env-file .env up -d
```

### 3) 启动后端

```bash
mvn -f backend/pom.xml spring-boot:run
```

### 4) 启动前端

```bash
cp frontend/.env.example frontend/.env.local
npm --prefix frontend install
npm --prefix frontend run dev
```

前端默认访问 `http://localhost:8080`，如有调整请改 `frontend/.env.local`。

## API 一览

- `POST /api/auth/login` 登录，返回 JWT
- `POST /api/chat` 知识库问答（按部门路由 Dify Chat App，5 分钟缓存）
- `POST /api/ticket/draft` 工单助手（Dify Workflow）
- `GET /api/metrics` 汇总指标（调用量、成功率、平均耗时、Token、成本）

统一返回结构：

```json
{ "request_id": "...", "data": { ... }, "error": null }
```

错误响应包含双语字段（便于前端按语言直接展示）：

```json
{
  "request_id": "...",
  "data": null,
  "error": {
    "code": "AUTH_FAILED",
    "message": "Invalid username or password",
    "message_en": "Invalid username or password",
    "message_zh": "用户名或密码错误"
  }
}
```

## Demo 脚本

可使用 `demo.sh` 快速跑通 API：

```bash
bash demo.sh
```

脚本会：
1. 登录获取 JWT
2. 调用 `/api/chat`
3. 调用 `/api/ticket/draft`
4. 拉取 `/api/metrics`

> 默认使用 `.env` 中的 demo 用户（`hr_user` / `123456`）。

## 注意事项

- 前端**不会**直连 Dify。
- 如果未启动 Redis 或 MySQL，接口会失败（请先启动 docker-compose）。
- `DIFY_MOCK=true` 时返回静态 mock 数据，便于演示。

## Troubleshooting

- **后端启动失败（数据库连接）**：确认 `docker-compose` 已启动且 `.env` 中的 `MYSQL_*`、`SPRING_DATASOURCE_*` 配置一致；本地 MySQL 端口占用时可修改 `MYSQL_PORT`。
- **Redis 连接失败**：检查 `SPRING_REDIS_HOST/SPRING_REDIS_PORT` 与 `docker-compose` 端口一致；Redis 未启动时 `/api/chat` 会报缓存相关错误。
- **JWT 报错或 401**：确保 `JWT_SECRET` 长度足够（建议 >= 32），并使用最新的登录 Token；注意前端本地缓存的 Token 可能过期。
- **Dify 请求失败**：确认 `DIFY_BASE_URL` 是否带 `/v1`，以及 `DIFY_API_KEY` 与 App/Workflow ID 正确；必要时先启用 `DIFY_MOCK=true`。
- **前端无法调用后端**：检查 `NEXT_PUBLIC_API_BASE_URL` 与后端地址一致；跨域问题可查看后端 CORS 配置与浏览器控制台。
- **`.env` 未生效**：Spring Boot 默认不会读取根目录 `.env`。本项目已在启动时自动加载 `.env`（优先当前目录，其次 `../.env`），如需覆盖请使用系统环境变量或 IDE 运行配置。
