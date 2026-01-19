package com.aiknowledgebase.common;

import java.util.Map;

public final class ErrorMessageCatalog {
  private static final Map<String, ErrorMessage> MESSAGES = Map.of(
      "VALIDATION_ERROR", new ErrorMessage("Validation failed", "参数校验失败"),
      "AUTH_FAILED", new ErrorMessage("Invalid username or password", "用户名或密码错误"),
      "UNAUTHORIZED", new ErrorMessage("Authentication required", "需要登录认证"),
      "FORBIDDEN", new ErrorMessage("Access denied", "无访问权限"),
      "BAD_REQUEST", new ErrorMessage("Bad request", "请求参数错误"),
      "INTERNAL_ERROR", new ErrorMessage("Unexpected error", "服务内部错误")
  );

  private ErrorMessageCatalog() {
  }

  public static ErrorMessage resolve(String code) {
    return MESSAGES.get(code);
  }

  public record ErrorMessage(String en, String zh) {
  }
}
