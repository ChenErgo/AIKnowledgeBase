CREATE DATABASE IF NOT EXISTS ai_knowledge_base
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE ai_knowledge_base;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(64) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  department VARCHAR(32) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS request_log (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  request_id VARCHAR(64) NOT NULL,
  username VARCHAR(64),
  department VARCHAR(32),
  endpoint VARCHAR(64) NOT NULL,
  success TINYINT(1) NOT NULL,
  latency_ms INT NOT NULL,
  tokens INT NOT NULL DEFAULT 0,
  estimated_cost_usd DECIMAL(10,6) NOT NULL DEFAULT 0,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_request_log_created_at (created_at),
  INDEX idx_request_log_endpoint (endpoint),
  INDEX idx_request_log_department (department)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
