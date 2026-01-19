package com.aiknowledgebase.chat;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatRequest {
  @NotBlank(message = "question is required")
  private String question;
}
