package com.aiknowledgebase.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Locale;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.util.StringUtils;

@Getter
@AllArgsConstructor
public class ApiResponse<T> {
  @JsonProperty("request_id")
  private final String requestId;
  private final T data;
  private final ApiError error;

  public static <T> ApiResponse<T> success(T data) {
    return new ApiResponse<>(RequestIdHolder.getOrCreate(), data, null);
  }

  public static <T> ApiResponse<T> error(String code, String message) {
    ErrorMessageCatalog.ErrorMessage resolved = ErrorMessageCatalog.resolve(code);
    String messageEn = resolved != null ? resolved.en() : null;
    String messageZh = resolved != null ? resolved.zh() : null;
    String finalMessage = message;
    if (!StringUtils.hasText(finalMessage)) {
      finalMessage = resolveByLocale(messageEn, messageZh);
    }
    return new ApiResponse<>(
        RequestIdHolder.getOrCreate(),
        null,
        new ApiError(code, finalMessage, messageEn, messageZh)
    );
  }

  private static String resolveByLocale(String messageEn, String messageZh) {
    Locale locale = LocaleContextHolder.getLocale();
    boolean preferZh = locale != null && locale.getLanguage().startsWith("zh");
    if (preferZh && StringUtils.hasText(messageZh)) {
      return messageZh;
    }
    if (StringUtils.hasText(messageEn)) {
      return messageEn;
    }
    if (StringUtils.hasText(messageZh)) {
      return messageZh;
    }
    return "";
  }
}
