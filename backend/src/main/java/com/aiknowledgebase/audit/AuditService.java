package com.aiknowledgebase.audit;

import com.aiknowledgebase.common.RequestIdHolder;
import com.aiknowledgebase.user.Department;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditService {
  private static final Logger log = LoggerFactory.getLogger(AuditService.class);

  private final RequestLogRepository requestLogRepository;

  public void log(
      String endpoint,
      String username,
      Department department,
      boolean success,
      long latencyMs,
      int tokens,
      BigDecimal estimatedCostUsd
  ) {
    try {
      RequestLog entry = RequestLog.builder()
          .requestId(RequestIdHolder.getOrCreate())
          .username(username)
          .department(department)
          .endpoint(endpoint)
          .success(success)
          .latencyMs((int) latencyMs)
          .tokens(tokens)
          .estimatedCostUsd(estimatedCostUsd == null ? BigDecimal.ZERO : estimatedCostUsd)
          .build();
      requestLogRepository.save(entry);
    } catch (Exception ex) {
      log.warn("Failed to write audit log", ex);
    }
  }
}
