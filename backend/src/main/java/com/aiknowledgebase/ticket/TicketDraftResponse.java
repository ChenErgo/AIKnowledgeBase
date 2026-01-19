package com.aiknowledgebase.ticket;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TicketDraftResponse {
  private String category;
  private String summary;

  @JsonProperty("reply_draft")
  private String replyDraft;

  @JsonProperty("suggested_articles")
  private List<String> suggestedArticles;

  @JsonProperty("missing_info")
  private List<String> missingInfo;
}
