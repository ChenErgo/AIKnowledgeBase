package com.aiknowledgebase.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ApiError {
  private final String code;
  private final String message;

  @JsonProperty("message_en")
  private final String messageEn;

  @JsonProperty("message_zh")
  private final String messageZh;
}
