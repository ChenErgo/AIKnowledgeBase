package com.aiknowledgebase.audit;

import com.aiknowledgebase.user.Department;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "request_log")
public class RequestLog {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "request_id", nullable = false)
  private String requestId;

  @Column
  private String username;

  @Enumerated(EnumType.STRING)
  @Column
  private Department department;

  @Column(nullable = false)
  private String endpoint;

  @Column(nullable = false)
  private boolean success;

  @Column(name = "latency_ms", nullable = false)
  private int latencyMs;

  @Column(nullable = false)
  private int tokens;

  @Column(name = "estimated_cost_usd", nullable = false)
  private BigDecimal estimatedCostUsd;

  @Column(name = "created_at", insertable = false, updatable = false)
  private Instant createdAt;
}
