package com.aiknowledgebase.metrics;

import java.math.BigDecimal;

public interface MetricsAggregation {
  Long getTotalCalls();

  Long getSuccessCalls();

  Double getAvgLatencyMs();

  Long getTotalTokens();

  BigDecimal getTotalCostUsd();
}
