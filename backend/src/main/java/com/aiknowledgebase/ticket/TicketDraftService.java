package com.aiknowledgebase.ticket;

import com.aiknowledgebase.audit.AuditService;
import com.aiknowledgebase.config.DifyProperties;
import com.aiknowledgebase.dify.DifyClient;
import com.aiknowledgebase.user.Department;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class TicketDraftService {
  private final DifyClient difyClient;
  private final DifyProperties difyProperties;
  private final AuditService auditService;
  private final ObjectMapper objectMapper;

  public TicketDraftResponse draft(String username, Department department, TicketDraftRequest request) {
    String workflowId = resolveWorkflowId();
    Map<String, Object> inputs = buildInputs(request);
    long start = System.currentTimeMillis();

    try {
      DifyClient.DifyWorkflowResult result = difyClient.runWorkflow(workflowId, inputs, username);
      TicketDraftResponse response = mapResponse(result.getOutputs());
      auditService.log("/api/ticket/draft", username, department, true,
          System.currentTimeMillis() - start, result.getTokens(), result.getEstimatedCostUsd());
      return response;
    } catch (RuntimeException ex) {
      auditService.log("/api/ticket/draft", username, department, false,
          System.currentTimeMillis() - start, 0, null);
      throw ex;
    }
  }

  private String resolveWorkflowId() {
    String workflowId = difyProperties.getTicketWorkflowId();
    if (!StringUtils.hasText(workflowId)) {
      throw new IllegalArgumentException("Dify ticket workflow id is not configured");
    }
    return workflowId;
  }

  private Map<String, Object> buildInputs(TicketDraftRequest request) {
    Map<String, Object> inputs = new HashMap<>();
    if (StringUtils.hasText(request.getSubject())) {
      inputs.put("subject", request.getSubject());
    }
    inputs.put("content", request.getContent());
    return inputs;
  }

  private TicketDraftResponse mapResponse(Map<String, Object> outputs) {
    TicketDraftResponse response = new TicketDraftResponse();
    response.setCategory(getString(outputs, "category"));
    response.setSummary(getString(outputs, "summary"));
    response.setReplyDraft(getString(outputs, "reply_draft", "replyDraft"));
    response.setSuggestedArticles(getStringList(outputs.get("suggested_articles")));
    response.setMissingInfo(getStringList(outputs.get("missing_info")));
    return response;
  }

  private String getString(Map<String, Object> outputs, String... keys) {
    if (outputs == null) {
      return "";
    }
    for (String key : keys) {
      Object value = outputs.get(key);
      if (value != null) {
        return String.valueOf(value);
      }
    }
    return "";
  }

  private List<String> getStringList(Object value) {
    if (value == null) {
      return List.of();
    }
    if (value instanceof List<?> list) {
      return list.stream().map(item -> item == null ? "" : String.valueOf(item)).toList();
    }
    String text = String.valueOf(value).trim();
    if (text.isEmpty()) {
      return List.of();
    }
    if (text.startsWith("[")) {
      try {
        return objectMapper.readValue(text, new TypeReference<>() {});
      } catch (Exception ex) {
        return List.of(text);
      }
    }
    return List.of(text);
  }
}
