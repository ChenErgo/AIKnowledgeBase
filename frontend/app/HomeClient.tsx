'use client';

import { useEffect, useMemo, useState } from 'react';
import type { ReactNode } from 'react';

const API_BASE =
  process.env.NEXT_PUBLIC_API_BASE_URL ?? 'http://localhost:8080';

const copy = {
  en: {
    language: 'Language',
    languageEn: 'English',
    languageZh: '中文',
    eyebrow: 'AI Gateway Demo',
    title: 'AI Knowledge Base + Ticket Assistant',
    lead:
      'Authenticate once, then route HR and Support requests into Dify while keeping audit, caching, and metrics in the gateway.',
    statusAuthenticated: 'Authenticated',
    statusNotLoggedIn: 'Not logged in',
    statusSessionPrefix: 'Session: ',
    statusUseDemo: 'Use your assigned demo account.',
    signOut: 'Sign out',
    loginTitle: 'Login',
    usernameLabel: 'Username',
    passwordLabel: 'Password',
    signingIn: 'Signing in...',
    signIn: 'Sign in',
    gatewayTitle: 'Gateway posture',
    gatewayBullet1: 'Department routing (HR / SUPPORT)',
    gatewayBullet2: 'JWT authentication and CORS',
    gatewayBullet3: 'Audit logging + cost estimation',
    gatewayBullet4: 'Redis cache for frequent questions',
    gatewayTip: 'Tip: update .env to switch Dify from mock mode.',
    chatTitle: 'Knowledge Base Chat',
    questionLabel: 'Question',
    questionPlaceholder: 'Ask about policies, benefits, or SOPs...',
    thinking: 'Thinking...',
    ask: 'Ask',
    answer: 'Answer',
    score: 'score',
    streamingOn: 'Streaming',
    streamingOff: 'Instant',
    ticketTitle: 'Ticket Assistant',
    subjectLabel: 'Subject',
    subjectPlaceholder: 'Payroll access issue',
    contentLabel: 'Content',
    contentPlaceholder: 'Describe the user issue, environment, and impact.',
    drafting: 'Drafting...',
    generateDraft: 'Generate draft',
    category: 'Category',
    summary: 'Summary',
    replyDraft: 'Reply draft',
    suggestedArticles: 'Suggested articles',
    missingInfo: 'Missing info',
    metricsTitle: 'Gateway Metrics',
    refreshing: 'Refreshing...',
    refreshMetrics: 'Refresh metrics',
    totalCalls: 'Total calls',
    successRate: 'Success rate',
    avgLatency: 'Avg latency',
    totalTokens: 'Total tokens',
    estimatedCost: 'Estimated cost',
    errorLoginRequired: 'Login required',
    errorChatFailed: 'Chat request failed',
    errorTicketFailed: 'Ticket draft failed',
    errorMetricsFailed: 'Metrics request failed',
    errorLoginUnexpected: 'Login failed unexpectedly',
    errorRequestFailed: 'Request failed',
    errorNoData: 'No data in response',
    errorInvalidJson: 'Invalid JSON response',
    errorEmptyResponse: 'Empty response from server'
  },
  zh: {
    language: '语言',
    languageEn: 'English',
    languageZh: '中文',
    eyebrow: 'AI 网关演示',
    title: 'AI 知识库 + 工单助手',
    lead:
      '只需登录一次，HR 与 Support 的请求由网关路由到 Dify，同时保留审计、缓存与指标。',
    statusAuthenticated: '已登录',
    statusNotLoggedIn: '未登录',
    statusSessionPrefix: '会话：',
    statusUseDemo: '使用分配的演示账号登录。',
    signOut: '退出登录',
    loginTitle: '登录',
    usernameLabel: '用户名',
    passwordLabel: '密码',
    signingIn: '登录中...',
    signIn: '登录',
    gatewayTitle: '网关能力',
    gatewayBullet1: '部门路由（HR / SUPPORT）',
    gatewayBullet2: 'JWT 认证与 CORS',
    gatewayBullet3: '审计日志与成本估算',
    gatewayBullet4: '高频问题 Redis 缓存',
    gatewayTip: '提示：修改 .env 可切换 Dify mock 模式。',
    chatTitle: '知识库问答',
    questionLabel: '问题',
    questionPlaceholder: '咨询制度、福利或 SOP...',
    thinking: '思考中...',
    ask: '提问',
    answer: '回答',
    score: '相似度',
    streamingOn: '流式',
    streamingOff: '即时',
    ticketTitle: '工单助手',
    subjectLabel: '主题',
    subjectPlaceholder: '薪资系统访问问题',
    contentLabel: '内容',
    contentPlaceholder: '描述用户问题、环境与影响范围。',
    drafting: '生成中...',
    generateDraft: '生成草稿',
    category: '分类',
    summary: '摘要',
    replyDraft: '回复草稿',
    suggestedArticles: '推荐文章',
    missingInfo: '缺失信息',
    metricsTitle: '网关指标',
    refreshing: '刷新中...',
    refreshMetrics: '刷新指标',
    totalCalls: '总调用量',
    successRate: '成功率',
    avgLatency: '平均耗时',
    totalTokens: '总 Tokens',
    estimatedCost: '预计成本',
    errorLoginRequired: '请先登录',
    errorChatFailed: '问答请求失败',
    errorTicketFailed: '工单草稿生成失败',
    errorMetricsFailed: '指标请求失败',
    errorLoginUnexpected: '登录失败',
    errorRequestFailed: '请求失败',
    errorNoData: '响应数据为空',
    errorInvalidJson: '响应 JSON 格式错误',
    errorEmptyResponse: '服务端返回空响应'
  }
} as const;

type Locale = keyof typeof copy;
type CopyKey = keyof (typeof copy)['en'];

type ApiError = {
  code: string;
  message: string;
  message_en?: string;
  message_zh?: string;
};

class ApiRequestError extends Error {
  apiError: ApiError | null;

  constructor(message: string, apiError: ApiError | null) {
    super(message);
    this.name = 'ApiRequestError';
    this.apiError = apiError;
  }
}

type ApiResponse<T> = {
  request_id: string;
  data: T | null;
  error: ApiError | null;
};

type LoginResponse = {
  accessToken: string;
  tokenType: string;
  expiresInSeconds: number;
  username: string;
  department: string;
};

type ChatCitation = {
  documentName: string;
  content: string;
  score: number;
};

type ChatResponse = {
  answer: string;
  citations: ChatCitation[];
};

type TicketDraftResponse = {
  category: string;
  summary: string;
  reply_draft: string;
  suggested_articles: string[];
  missing_info: string[];
};

type MetricsResponse = {
  total_calls: number;
  success_rate: number;
  average_latency_ms: number;
  total_tokens: number;
  estimated_cost_usd: number;
};

type MarkdownBlock =
  | { type: 'heading'; level: 1 | 2 | 3; content: string }
  | { type: 'paragraph'; content: string }
  | { type: 'list'; items: string[] }
  | { type: 'code'; content: string };

const parseMarkdown = (text: string): MarkdownBlock[] => {
  if (!text) {
    return [];
  }
  const lines = text.split(/\r?\n/);
  const blocks: MarkdownBlock[] = [];
  let inCode = false;
  let codeLines: string[] = [];
  let paragraphLines: string[] = [];
  let listItems: string[] = [];

  const flushParagraph = () => {
    if (paragraphLines.length > 0) {
      blocks.push({
        type: 'paragraph',
        content: paragraphLines.join(' ')
      });
      paragraphLines = [];
    }
  };

  const flushList = () => {
    if (listItems.length > 0) {
      blocks.push({ type: 'list', items: listItems });
      listItems = [];
    }
  };

  const flushCode = () => {
    if (codeLines.length > 0) {
      blocks.push({ type: 'code', content: codeLines.join('\n') });
      codeLines = [];
    }
  };

  for (const rawLine of lines) {
    const line = rawLine.replace(/\s+$/, '');
    if (line.startsWith('```')) {
      if (inCode) {
        flushCode();
        inCode = false;
      } else {
        flushParagraph();
        flushList();
        inCode = true;
      }
      continue;
    }

    if (inCode) {
      codeLines.push(rawLine);
      continue;
    }

    const headingMatch = line.match(/^(#{1,3})\s+(.*)$/);
    if (headingMatch) {
      flushParagraph();
      flushList();
      const level = headingMatch[1].length as 1 | 2 | 3;
      blocks.push({ type: 'heading', level, content: headingMatch[2].trim() });
      continue;
    }

    const listMatch = line.match(/^[-*]\s+(.*)$/);
    if (listMatch) {
      flushParagraph();
      listItems.push(listMatch[1].trim());
      continue;
    }

    if (!line.trim()) {
      flushParagraph();
      flushList();
      continue;
    }

    if (listItems.length > 0) {
      flushList();
    }
    paragraphLines.push(line.trim());
  }

  if (inCode) {
    flushCode();
  }
  flushParagraph();
  flushList();

  return blocks;
};

const renderInline = (text: string) => {
  const patterns: Array<{
    regex: RegExp;
    render: (match: RegExpExecArray, key: number) => ReactNode;
  }> = [
    {
      regex: /`([^`]+)`/,
      render: (match, key) => <code key={key}>{match[1]}</code>
    },
    {
      regex: /\*\*([^*]+)\*\*/,
      render: (match, key) => <strong key={key}>{match[1]}</strong>
    },
    {
      regex: /\*([^*]+)\*/,
      render: (match, key) => <em key={key}>{match[1]}</em>
    },
    {
      regex: /\[([^\]]+)\]\((https?:\/\/[^)]+)\)/,
      render: (match, key) => (
        <a key={key} href={match[2]} target="_blank" rel="noreferrer">
          {match[1]}
        </a>
      )
    }
  ];

  const nodes: React.ReactNode[] = [];
  let remaining = text;
  let key = 0;

  while (remaining.length > 0) {
    let earliestMatch: { match: RegExpExecArray; index: number; patternIndex: number } | null =
      null;

    patterns.forEach((pattern, index) => {
      const result = pattern.regex.exec(remaining);
      if (result && (earliestMatch === null || result.index < earliestMatch.index)) {
        earliestMatch = { match: result, index: result.index, patternIndex: index };
      }
    });

    if (!earliestMatch) {
      nodes.push(remaining);
      break;
    }

    if (earliestMatch.index > 0) {
      nodes.push(remaining.slice(0, earliestMatch.index));
    }

    const pattern = patterns[earliestMatch.patternIndex];
    nodes.push(pattern.render(earliestMatch.match, key++));

    remaining = remaining.slice(
      earliestMatch.index + earliestMatch.match[0].length
    );
  }

  return nodes;
};

const renderMarkdown = (text: string) => {
  const blocks = parseMarkdown(text);
  return blocks.map((block, index) => {
    if (block.type === 'code') {
      return (
        <pre key={`code-${index}`}>
          <code>{block.content}</code>
        </pre>
      );
    }
    if (block.type === 'list') {
      return (
        <ul key={`list-${index}`}>
          {block.items.map((item, itemIndex) => (
            <li key={`item-${index}-${itemIndex}`}>{renderInline(item)}</li>
          ))}
        </ul>
      );
    }
    if (block.type === 'heading') {
      if (block.level === 1) {
        return <h2 key={`heading-${index}`}>{renderInline(block.content)}</h2>;
      }
      if (block.level === 2) {
        return <h3 key={`heading-${index}`}>{renderInline(block.content)}</h3>;
      }
      return <h4 key={`heading-${index}`}>{renderInline(block.content)}</h4>;
    }
    return (
      <p key={`p-${index}`} className="markdown-paragraph">
        {renderInline(block.content)}
      </p>
    );
  });
};

async function parseJson<T>(response: Response): Promise<ApiResponse<T>> {
  const text = await response.text();
  if (!text) {
    throw new Error('Empty response from server');
  }
  try {
    return JSON.parse(text) as ApiResponse<T>;
  } catch (error) {
    throw new Error('Invalid JSON response');
  }
}

async function apiRequest<T>(
  path: string,
  options: RequestInit,
  token?: string
): Promise<{ data: T; requestId: string }> {
  const headers = new Headers(options.headers ?? {});
  headers.set('Content-Type', 'application/json');
  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers
  });

  const payload = await parseJson<T>(response);
  if (!response.ok || payload.error) {
    const error = payload.error ?? null;
    const message = payload.error?.message ?? 'Request failed';
    throw new ApiRequestError(message, error);
  }

  if (!payload.data) {
    throw new Error('No data in response');
  }

  return { data: payload.data, requestId: payload.request_id };
}

export default function HomeClient() {
  const [locale, setLocale] = useState<Locale>('en');
  const [loginForm, setLoginForm] = useState({ username: '', password: '' });
  const [token, setToken] = useState<string | null>(null);
  const [userLabel, setUserLabel] = useState<string>('');
  const [loginError, setLoginError] = useState('');
  const [loginRequestId, setLoginRequestId] = useState('');
  const [loginLoading, setLoginLoading] = useState(false);
  const [streamingEnabled, setStreamingEnabled] = useState(false);

  const [question, setQuestion] = useState('');
  const [chatResponse, setChatResponse] = useState<ChatResponse | null>(null);
  const [displayedAnswer, setDisplayedAnswer] = useState('');
  const [chatError, setChatError] = useState('');
  const [chatRequestId, setChatRequestId] = useState('');
  const [chatLoading, setChatLoading] = useState(false);

  const [ticketForm, setTicketForm] = useState({ subject: '', content: '' });
  const [ticketResponse, setTicketResponse] =
    useState<TicketDraftResponse | null>(null);
  const [ticketError, setTicketError] = useState('');
  const [ticketRequestId, setTicketRequestId] = useState('');
  const [ticketLoading, setTicketLoading] = useState(false);

  const [metrics, setMetrics] = useState<MetricsResponse | null>(null);
  const [metricsError, setMetricsError] = useState('');
  const [metricsRequestId, setMetricsRequestId] = useState('');
  const [metricsLoading, setMetricsLoading] = useState(false);

  useEffect(() => {
    const storedToken = window.localStorage.getItem('akb_token');
    const storedUser = window.localStorage.getItem('akb_user');
    const storedLocale = window.localStorage.getItem('akb_locale');
    if (storedToken) {
      setToken(storedToken);
    }
    if (storedUser) {
      setUserLabel(storedUser);
    }
    if (storedLocale === 'en' || storedLocale === 'zh') {
      setLocale(storedLocale);
    }
  }, []);

  useEffect(() => {
    window.localStorage.setItem('akb_locale', locale);
  }, [locale]);

  const t = (key: CopyKey) => copy[locale][key];

  const resolveApiErrorMessage = (error: ApiError | null) => {
    if (!error) {
      return t('errorRequestFailed');
    }
    const preferred =
      locale === 'zh' ? error.message_zh : error.message_en;
    if (preferred) {
      return preferred;
    }
    if (error.message) {
      return error.message;
    }
    return t('errorRequestFailed');
  };

  const fallbackMessageMap: Record<string, CopyKey> = {
    'Request failed': 'errorRequestFailed',
    'No data in response': 'errorNoData',
    'Invalid JSON response': 'errorInvalidJson',
    'Empty response from server': 'errorEmptyResponse'
  };

  const resolveErrorMessage = (error: unknown, fallbackKey: CopyKey) => {
    if (error instanceof ApiRequestError) {
      return resolveApiErrorMessage(error.apiError);
    }
    if (error instanceof Error) {
      const mapped = fallbackMessageMap[error.message];
      return mapped ? t(mapped) : error.message;
    }
    return t(fallbackKey);
  };

  const isAuthenticated = useMemo(() => Boolean(token), [token]);

  useEffect(() => {
    if (!chatResponse) {
      setDisplayedAnswer('');
      return;
    }
    if (!streamingEnabled) {
      setDisplayedAnswer(chatResponse.answer);
      return;
    }
    let index = 0;
    setDisplayedAnswer('');
    const text = chatResponse.answer;
    const timer = window.setInterval(() => {
      index = Math.min(text.length, index + 6);
      setDisplayedAnswer(text.slice(0, index));
      if (index >= text.length) {
        window.clearInterval(timer);
      }
    }, 20);
    return () => window.clearInterval(timer);
  }, [chatResponse, streamingEnabled]);

  const handleLogin = async (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setLoginError('');
    setLoginLoading(true);

    try {
      const { data, requestId } = await apiRequest<LoginResponse>(
        '/api/auth/login',
        {
          method: 'POST',
          body: JSON.stringify(loginForm)
        }
      );
      setLoginRequestId(requestId);
      setToken(data.accessToken);
      const label = `${data.username} (${data.department})`;
      setUserLabel(label);
      window.localStorage.setItem('akb_token', data.accessToken);
      window.localStorage.setItem('akb_user', label);
    } catch (error) {
      setLoginError(resolveErrorMessage(error, 'errorLoginUnexpected'));
    } finally {
      setLoginLoading(false);
    }
  };

  const handleLogout = () => {
    setToken(null);
    setUserLabel('');
    window.localStorage.removeItem('akb_token');
    window.localStorage.removeItem('akb_user');
  };

  const handleChat = async () => {
    setChatError('');
    setChatLoading(true);
    if (!token) {
      setChatError(t('errorLoginRequired'));
      setChatLoading(false);
      return;
    }

    try {
      const { data, requestId } = await apiRequest<ChatResponse>(
        '/api/chat',
        {
          method: 'POST',
          body: JSON.stringify({ question })
        },
        token
      );
      setChatResponse(data);
      setChatRequestId(requestId);
    } catch (error) {
      setChatError(resolveErrorMessage(error, 'errorChatFailed'));
    } finally {
      setChatLoading(false);
    }
  };

  const handleTicketDraft = async () => {
    setTicketError('');
    setTicketLoading(true);
    if (!token) {
      setTicketError(t('errorLoginRequired'));
      setTicketLoading(false);
      return;
    }

    try {
      const { data, requestId } = await apiRequest<TicketDraftResponse>(
        '/api/ticket/draft',
        {
          method: 'POST',
          body: JSON.stringify(ticketForm)
        },
        token
      );
      setTicketResponse(data);
      setTicketRequestId(requestId);
    } catch (error) {
      setTicketError(resolveErrorMessage(error, 'errorTicketFailed'));
    } finally {
      setTicketLoading(false);
    }
  };

  const handleMetrics = async () => {
    setMetricsError('');
    setMetricsLoading(true);
    if (!token) {
      setMetricsError(t('errorLoginRequired'));
      setMetricsLoading(false);
      return;
    }

    try {
      const { data, requestId } = await apiRequest<MetricsResponse>(
        '/api/metrics',
        { method: 'GET' },
        token
      );
      setMetrics(data);
      setMetricsRequestId(requestId);
    } catch (error) {
      setMetricsError(resolveErrorMessage(error, 'errorMetricsFailed'));
    } finally {
      setMetricsLoading(false);
    }
  };

  return (
    <div className="app-shell">
      <header className="app-header">
        <div>
          <p className="eyebrow">{t('eyebrow')}</p>
          <h1>{t('title')}</h1>
          <p className="lead">{t('lead')}</p>
        </div>
        <div className="status-card">
          <div className="lang-toggle">
            <span>{t('language')}</span>
            <button
              type="button"
              aria-pressed={locale === 'en'}
              onClick={() => setLocale('en')}
            >
              {t('languageEn')}
            </button>
            <button
              type="button"
              aria-pressed={locale === 'zh'}
              onClick={() => setLocale('zh')}
            >
              {t('languageZh')}
            </button>
          </div>
          <div className="status-line">
            <span className="status-dot" />
            <span>
              {isAuthenticated ? t('statusAuthenticated') : t('statusNotLoggedIn')}
            </span>
          </div>
          <p className="status-meta">
            {isAuthenticated
              ? `${t('statusSessionPrefix')}${userLabel}`
              : t('statusUseDemo')}
          </p>
          {isAuthenticated && (
            <button className="ghost" type="button" onClick={handleLogout}>
              {t('signOut')}
            </button>
          )}
        </div>
      </header>

      <section className="hero-grid">
        <form className="panel" onSubmit={handleLogin}>
          <div className="panel-header">
            <h2>{t('loginTitle')}</h2>
            <span className="tag">JWT</span>
          </div>
          <div className="panel-scroll">
            <label>
              {t('usernameLabel')}
              <input
                type="text"
                value={loginForm.username}
                onChange={(event) =>
                  setLoginForm((prev) => ({
                    ...prev,
                    username: event.target.value
                  }))
                }
                placeholder="hr_user"
              />
            </label>
            <label>
              {t('passwordLabel')}
              <input
                type="password"
                value={loginForm.password}
                onChange={(event) =>
                  setLoginForm((prev) => ({
                    ...prev,
                    password: event.target.value
                  }))
                }
                placeholder="••••••"
              />
            </label>
            <button type="submit" disabled={loginLoading}>
              {loginLoading ? t('signingIn') : t('signIn')}
            </button>
            {loginError && <p className="error">{loginError}</p>}
            {loginRequestId && (
              <p className="meta">request_id: {loginRequestId}</p>
            )}
          </div>
        </form>

        <div className="panel highlight">
          <h2>{t('gatewayTitle')}</h2>
          <div className="panel-scroll">
            <ul>
              <li>{t('gatewayBullet1')}</li>
              <li>{t('gatewayBullet2')}</li>
              <li>{t('gatewayBullet3')}</li>
              <li>{t('gatewayBullet4')}</li>
            </ul>
            <p className="note">
              {t('gatewayTip').split('.env')[0]}
              <code>.env</code>
              {t('gatewayTip').split('.env')[1] ?? ''}
            </p>
          </div>
        </div>
      </section>

      <section className="workspace">
        <div className="panel chat">
          <div className="panel-header">
            <h2>{t('chatTitle')}</h2>
            <span className="tag alt">/api/chat</span>
          </div>
          <div className="panel-scroll">
            <label>
              {t('questionLabel')}
              <textarea
                rows={4}
                value={question}
                onChange={(event) => setQuestion(event.target.value)}
                placeholder={t('questionPlaceholder')}
              />
            </label>
            <div className="toolbar">
              <button type="button" onClick={handleChat} disabled={chatLoading}>
                {chatLoading ? t('thinking') : t('ask')}
              </button>
              <label className="toggle">
                <input
                  type="checkbox"
                  checked={streamingEnabled}
                  onChange={(event) => setStreamingEnabled(event.target.checked)}
                />
                <span>
                  {streamingEnabled ? t('streamingOn') : t('streamingOff')}
                </span>
              </label>
            </div>
            {chatError && <p className="error">{chatError}</p>}
            {chatRequestId && (
              <p className="meta">request_id: {chatRequestId}</p>
            )}
            {chatResponse && (
              <div className="result">
                <h3>{t('answer')}</h3>
                <div className="markdown">{renderMarkdown(displayedAnswer)}</div>
                <div className="citation-grid">
                  {chatResponse.citations?.map((citation, index) => (
                    <div className="citation" key={index}>
                      <strong>{citation.documentName}</strong>
                      <p>{citation.content}</p>
                      <span>
                        {t('score')}: {citation.score.toFixed(2)}
                      </span>
                    </div>
                  ))}
                </div>
              </div>
            )}
          </div>
        </div>

        <div className="panel ticket">
          <div className="panel-header">
            <h2>{t('ticketTitle')}</h2>
            <span className="tag alt">/api/ticket/draft</span>
          </div>
          <div className="panel-scroll">
            <label>
              {t('subjectLabel')}
              <input
                type="text"
                value={ticketForm.subject}
                onChange={(event) =>
                  setTicketForm((prev) => ({
                    ...prev,
                    subject: event.target.value
                  }))
                }
                placeholder={t('subjectPlaceholder')}
              />
            </label>
            <label>
              {t('contentLabel')}
              <textarea
                rows={5}
                value={ticketForm.content}
                onChange={(event) =>
                  setTicketForm((prev) => ({
                    ...prev,
                    content: event.target.value
                  }))
                }
                placeholder={t('contentPlaceholder')}
              />
            </label>
            <button
              type="button"
              onClick={handleTicketDraft}
              disabled={ticketLoading}
            >
              {ticketLoading ? t('drafting') : t('generateDraft')}
            </button>
            {ticketError && <p className="error">{ticketError}</p>}
            {ticketRequestId && (
              <p className="meta">request_id: {ticketRequestId}</p>
            )}
            {ticketResponse && (
              <div className="result">
                <div className="result-grid">
                  <div>
                    <h3>{t('category')}</h3>
                    <p>{ticketResponse.category}</p>
                  </div>
                  <div>
                    <h3>{t('summary')}</h3>
                    <p>{ticketResponse.summary}</p>
                  </div>
                </div>
                <h3>{t('replyDraft')}</h3>
                <div className="markdown">
                  {renderMarkdown(ticketResponse.reply_draft)}
                </div>
                <div className="result-grid">
                  <div>
                    <h3>{t('suggestedArticles')}</h3>
                    <ul>
                      {ticketResponse.suggested_articles?.map((item, index) => (
                        <li key={index}>{item}</li>
                      ))}
                    </ul>
                  </div>
                  <div>
                    <h3>{t('missingInfo')}</h3>
                    <ul>
                      {ticketResponse.missing_info?.map((item, index) => (
                        <li key={index}>{item}</li>
                      ))}
                    </ul>
                  </div>
                </div>
              </div>
            )}
          </div>
        </div>

        <div className="panel metrics">
          <div className="panel-header">
            <h2>{t('metricsTitle')}</h2>
            <span className="tag alt">/api/metrics</span>
          </div>
          <div className="panel-scroll">
            <button type="button" onClick={handleMetrics}>
              {metricsLoading ? t('refreshing') : t('refreshMetrics')}
            </button>
            {metricsError && <p className="error">{metricsError}</p>}
            {metricsRequestId && (
              <p className="meta">request_id: {metricsRequestId}</p>
            )}
            {metrics && (
              <div className="metrics-grid">
                <div>
                  <span>{t('totalCalls')}</span>
                  <strong>{metrics.total_calls}</strong>
                </div>
                <div>
                  <span>{t('successRate')}</span>
                  <strong>{(metrics.success_rate * 100).toFixed(1)}%</strong>
                </div>
                <div>
                  <span>{t('avgLatency')}</span>
                  <strong>{metrics.average_latency_ms.toFixed(0)} ms</strong>
                </div>
                <div>
                  <span>{t('totalTokens')}</span>
                  <strong>{metrics.total_tokens}</strong>
                </div>
                <div>
                  <span>{t('estimatedCost')}</span>
                  <strong>${metrics.estimated_cost_usd.toFixed(4)}</strong>
                </div>
              </div>
            )}
          </div>
        </div>
      </section>
    </div>
  );
}
