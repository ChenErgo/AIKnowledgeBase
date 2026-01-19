package com.aiknowledgebase.audit;

import com.aiknowledgebase.metrics.MetricsAggregation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface RequestLogRepository extends JpaRepository<RequestLog, Long> {
  @Query(value = """
      SELECT
        COUNT(*) AS totalCalls,
        SUM(CASE WHEN success THEN 1 ELSE 0 END) AS successCalls,
        AVG(latency_ms) AS avgLatencyMs,
        COALESCE(SUM(tokens), 0) AS totalTokens,
        COALESCE(SUM(estimated_cost_usd), 0) AS totalCostUsd
      FROM request_log
      """, nativeQuery = true)
  MetricsAggregation aggregateMetrics();
}
