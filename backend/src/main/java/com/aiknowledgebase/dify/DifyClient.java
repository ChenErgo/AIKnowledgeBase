package com.aiknowledgebase.dify;

import com.aiknowledgebase.chat.ChatCitation;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import lombok.Builder;
import lombok.Getter;

public interface DifyClient {
  DifyChatResult chat(String appId, String query, String user);
  DifyWorkflowResult runWorkflow(String workflowId, Map<String, Object> inputs, String user);

  @Getter
  @Builder
  class DifyChatResult {
    private final String answer;
    private final List<ChatCitation> citations;
    private final int tokens;
    private final BigDecimal estimatedCostUsd;
  }

  @Getter
  @Builder
  class DifyWorkflowResult {
    private final Map<String, Object> outputs;
    private final int tokens;
    private final BigDecimal estimatedCostUsd;
  }
}
