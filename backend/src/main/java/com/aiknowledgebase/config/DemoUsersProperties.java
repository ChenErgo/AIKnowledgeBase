package com.aiknowledgebase.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "demo-users")
public class DemoUsersProperties {
  private DemoUser hr = new DemoUser();
  private DemoUser support = new DemoUser();

  @Getter
  @Setter
  public static class DemoUser {
    private String username;
    private String password;
  }
}
