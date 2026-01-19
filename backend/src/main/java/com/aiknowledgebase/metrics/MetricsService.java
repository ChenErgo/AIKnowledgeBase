package com.aiknowledgebase.metrics;

import com.aiknowledgebase.audit.RequestLogRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MetricsService {
  private final RequestLogRepository requestLogRepository;

  public MetricsResponse getMetrics() {
    MetricsAggregation aggregation = requestLogRepository.aggregateMetrics();
    long totalCalls = valueOrZero(aggregation.getTotalCalls());
    long successCalls = valueOrZero(aggregation.getSuccessCalls());
    double successRate = totalCalls == 0 ? 0.0 : (double) successCalls / totalCalls;
    double avgLatency = aggregation.getAvgLatencyMs() == null ? 0.0 : aggregation.getAvgLatencyMs();
    long totalTokens = valueOrZero(aggregation.getTotalTokens());
    BigDecimal totalCost = aggregation.getTotalCostUsd() == null
        ? BigDecimal.ZERO
        : aggregation.getTotalCostUsd();

    return new MetricsResponse(totalCalls, successRate, avgLatency, totalTokens, totalCost);
  }

  private long valueOrZero(Long value) {
    return value == null ? 0L : value;
  }
}
