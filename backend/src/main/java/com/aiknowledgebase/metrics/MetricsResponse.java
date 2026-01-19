package com.aiknowledgebase.metrics;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MetricsResponse {
  @JsonProperty("total_calls")
  private long totalCalls;

  @JsonProperty("success_rate")
  private double successRate;

  @JsonProperty("average_latency_ms")
  private double averageLatencyMs;

  @JsonProperty("total_tokens")
  private long totalTokens;

  @JsonProperty("estimated_cost_usd")
  private BigDecimal estimatedCostUsd;
}
