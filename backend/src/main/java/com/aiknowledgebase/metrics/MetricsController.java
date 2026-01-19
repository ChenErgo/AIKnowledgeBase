package com.aiknowledgebase.metrics;

import com.aiknowledgebase.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/metrics")
@RequiredArgsConstructor
public class MetricsController {
  private final MetricsService metricsService;

  @GetMapping
  public ApiResponse<MetricsResponse> getMetrics() {
    return ApiResponse.success(metricsService.getMetrics());
  }
}
