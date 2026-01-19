package com.aiknowledgebase.chat;

import com.aiknowledgebase.audit.AuditService;
import com.aiknowledgebase.config.DifyProperties;
import com.aiknowledgebase.dify.DifyClient;
import com.aiknowledgebase.user.Department;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class ChatService {
  private static final String CACHE_NAME = "chat";

  private final DifyClient difyClient;
  private final DifyProperties difyProperties;
  private final CacheManager cacheManager;
  private final AuditService auditService;

  public ChatResponse chat(String username, Department department, String question) {
    String normalizedQuestion = normalizeQuestion(question);
    String cacheKey = department.name() + "|" + normalizedQuestion;
    Cache cache = cacheManager.getCache(CACHE_NAME);
    long start = System.currentTimeMillis();

    if (cache != null) {
      ChatResponse cached = cache.get(cacheKey, ChatResponse.class);
      if (cached != null) {
        auditService.log("/api/chat", username, department, true,
            System.currentTimeMillis() - start, 0, null);
        return cached;
      }
    }

    try {
      String appId = resolveAppId(department);
      DifyClient.DifyChatResult result = difyClient.chat(appId, normalizedQuestion, username);
      ChatResponse response = new ChatResponse(result.getAnswer(), result.getCitations());
      if (cache != null) {
        cache.put(cacheKey, response);
      }
      auditService.log("/api/chat", username, department, true,
          System.currentTimeMillis() - start, result.getTokens(), result.getEstimatedCostUsd());
      return response;
    } catch (RuntimeException ex) {
      auditService.log("/api/chat", username, department, false,
          System.currentTimeMillis() - start, 0, null);
      throw ex;
    }
  }

  private String resolveAppId(Department department) {
    String appId = department == Department.HR
        ? difyProperties.getChatAppIdHr()
        : difyProperties.getChatAppIdSupport();
    if (!StringUtils.hasText(appId)) {
      throw new IllegalArgumentException("Dify app id is not configured for "
          + department.name().toLowerCase(Locale.ROOT));
    }
    return appId;
  }

  private String normalizeQuestion(String question) {
    if (question == null) {
      return "";
    }
    return question.trim();
  }
}
