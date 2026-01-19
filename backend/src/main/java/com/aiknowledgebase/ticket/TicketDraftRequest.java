package com.aiknowledgebase.ticket;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TicketDraftRequest {
  private String subject;

  @NotBlank(message = "content is required")
  private String content;
}
