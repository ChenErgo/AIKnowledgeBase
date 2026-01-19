package com.aiknowledgebase.dify;

import com.aiknowledgebase.chat.ChatCitation;
import com.aiknowledgebase.config.DifyProperties;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
public class DifyClientImpl implements DifyClient {
  private static final String CHAT_PATH = "/chat-messages";
  private static final String WORKFLOW_PATH = "/workflows/run";

  private final DifyProperties properties;
  private final RestClient restClient;

  public DifyClientImpl(DifyProperties properties) {
    this.properties = properties;
    SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
    requestFactory.setConnectTimeout(10000);
    requestFactory.setReadTimeout(30000);
    this.restClient = RestClient.builder()
        .baseUrl(properties.getBaseUrl())
        .requestFactory(requestFactory)
        .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getApiKey())
        .build();
  }

  @Override
  public DifyChatResult chat(String appId, String query, String user) {
    if (properties.isMock()) {
      return mockResponse(query);
    }

    Map<String, Object> payload = new HashMap<>();
    payload.put("inputs", Map.of());
    payload.put("query", query);
    payload.put("response_mode", "blocking");
    payload.put("user", user);
    payload.put("app_id", appId);

    try {
      @SuppressWarnings("unchecked")
      Map<String, Object> response = restClient.post()
          .uri(CHAT_PATH)
          .contentType(MediaType.APPLICATION_JSON)
          .body(payload)
          .retrieve()
          .body(Map.class);

      return parseResponse(response);
    } catch (RestClientResponseException ex) {
      throw new IllegalStateException("Dify request failed");
    }
  }

  @Override
  public DifyWorkflowResult runWorkflow(String workflowId, Map<String, Object> inputs, String user) {
    if (properties.isMock()) {
      return mockWorkflowResponse(inputs);
    }

    Map<String, Object> payload = new HashMap<>();
    payload.put("inputs", inputs == null ? Map.of() : inputs);
    payload.put("response_mode", "blocking");
    payload.put("user", user);
    payload.put("workflow_id", workflowId);

    try {
      @SuppressWarnings("unchecked")
      Map<String, Object> response = restClient.post()
          .uri(WORKFLOW_PATH)
          .contentType(MediaType.APPLICATION_JSON)
          .body(payload)
          .retrieve()
          .body(Map.class);

      return parseWorkflowResponse(response);
    } catch (RestClientResponseException ex) {
      throw new IllegalStateException("Dify workflow request failed");
    }
  }

  private DifyChatResult parseResponse(Map<String, Object> response) {
    if (response == null) {
      throw new IllegalStateException("Empty Dify response");
    }
    String answer = toStringValue(response.get("answer"));
    List<ChatCitation> citations = parseCitations(response);
    Map<String, Object> usage = extractUsage(response);
    int tokens = toInt(usage != null ? usage.get("total_tokens") : null);
    BigDecimal cost = toBigDecimal(usage != null ? usage.get("total_price") : null);

    return DifyChatResult.builder()
        .answer(answer)
        .citations(citations)
        .tokens(tokens)
        .estimatedCostUsd(cost)
        .build();
  }

  private DifyWorkflowResult parseWorkflowResponse(Map<String, Object> response) {
    if (response == null) {
      throw new IllegalStateException("Empty Dify workflow response");
    }
    Map<String, Object> outputs = extractWorkflowOutputs(response);
    Map<String, Object> usage = extractUsage(response);
    int tokens = toInt(usage != null ? usage.get("total_tokens") : null);
    BigDecimal cost = toBigDecimal(usage != null ? usage.get("total_price") : null);

    return DifyWorkflowResult.builder()
        .outputs(outputs)
        .tokens(tokens)
        .estimatedCostUsd(cost)
        .build();
  }

  @SuppressWarnings("unchecked")
  private List<ChatCitation> parseCitations(Map<String, Object> response) {
    Object metadata = response.get("metadata");
    if (!(metadata instanceof Map<?, ?> metadataMap)) {
      return List.of();
    }
    Object resources = metadataMap.get("retriever_resources");
    if (!(resources instanceof List<?> resourceList)) {
      return List.of();
    }
    List<ChatCitation> citations = new ArrayList<>();
    for (Object item : resourceList) {
      if (!(item instanceof Map<?, ?> resource)) {
        continue;
      }
      String documentName = toStringValue(resource.get("document_name"));
      if (!StringUtils.hasText(documentName)) {
        documentName = toStringValue(resource.get("document_id"));
      }
      String content = toStringValue(resource.get("content"));
      double score = toDouble(resource.get("score"));
      citations.add(new ChatCitation(documentName, content, score));
    }
    return citations;
  }

  @SuppressWarnings("unchecked")
  private Map<String, Object> extractUsage(Map<String, Object> response) {
    Object usage = response.get("usage");
    if (usage instanceof Map<?, ?> usageMap) {
      return (Map<String, Object>) usageMap;
    }
    Object data = response.get("data");
    if (data instanceof Map<?, ?> dataMap) {
      Object dataUsage = dataMap.get("usage");
      if (dataUsage instanceof Map<?, ?> usageMap) {
        return (Map<String, Object>) usageMap;
      }
    }
    Object metadata = response.get("metadata");
    if (metadata instanceof Map<?, ?> metadataMap) {
      Object metadataUsage = metadataMap.get("usage");
      if (metadataUsage instanceof Map<?, ?> usageMap) {
        return (Map<String, Object>) usageMap;
      }
    }
    return null;
  }

  private DifyChatResult mockResponse(String query) {
    List<ChatCitation> citations = List.of(
        new ChatCitation("HR-Handbook", "Mocked policy snippet for: " + query, 0.82)
    );
    return DifyChatResult.builder()
        .answer("Mock response for: " + query)
        .citations(citations)
        .tokens(0)
        .estimatedCostUsd(BigDecimal.ZERO)
        .build();
  }

  private DifyWorkflowResult mockWorkflowResponse(Map<String, Object> inputs) {
    Map<String, Object> outputs = new HashMap<>();
    outputs.put("category", "GENERAL");
    outputs.put("summary", "Mock summary based on ticket input.");
    outputs.put("reply_draft", "Mock reply draft. We will follow up shortly.");
    outputs.put("suggested_articles", List.of("Getting Started Guide", "FAQ - Common Issues"));
    outputs.put("missing_info", List.of("Order ID", "Error screenshot"));

    return DifyWorkflowResult.builder()
        .outputs(outputs)
        .tokens(0)
        .estimatedCostUsd(BigDecimal.ZERO)
        .build();
  }

  @SuppressWarnings("unchecked")
  private Map<String, Object> extractWorkflowOutputs(Map<String, Object> response) {
    Object outputs = response.get("outputs");
    if (outputs instanceof Map<?, ?> outputMap) {
      return (Map<String, Object>) outputMap;
    }
    Object data = response.get("data");
    if (data instanceof Map<?, ?> dataMap) {
      Object dataOutputs = dataMap.get("outputs");
      if (dataOutputs instanceof Map<?, ?> outputMap) {
        return (Map<String, Object>) outputMap;
      }
    }
    return Map.of();
  }

  private String toStringValue(Object value) {
    return value == null ? "" : String.valueOf(value);
  }

  private int toInt(Object value) {
    if (value instanceof Number number) {
      return number.intValue();
    }
    if (value == null) {
      return 0;
    }
    try {
      return Integer.parseInt(value.toString());
    } catch (NumberFormatException ex) {
      return 0;
    }
  }

  private double toDouble(Object value) {
    if (value instanceof Number number) {
      return number.doubleValue();
    }
    if (value == null) {
      return 0.0;
    }
    try {
      return Double.parseDouble(value.toString());
    } catch (NumberFormatException ex) {
      return 0.0;
    }
  }

  private BigDecimal toBigDecimal(Object value) {
    if (value instanceof BigDecimal decimal) {
      return decimal;
    }
    if (value instanceof Number number) {
      return BigDecimal.valueOf(number.doubleValue());
    }
    if (value == null) {
      return BigDecimal.ZERO;
    }
    try {
      return new BigDecimal(value.toString());
    } catch (NumberFormatException ex) {
      return BigDecimal.ZERO;
    }
  }
}
