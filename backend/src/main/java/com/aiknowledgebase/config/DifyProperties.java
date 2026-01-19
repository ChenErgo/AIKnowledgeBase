package com.aiknowledgebase.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "dify")
public class DifyProperties {
  private String baseUrl;
  private String apiKey;
  private String chatAppIdHr;
  private String chatAppIdSupport;
  private String ticketWorkflowId;
  private boolean mock;
}
