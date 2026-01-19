package com.aiknowledgebase;

import com.aiknowledgebase.config.DemoUsersProperties;
import com.aiknowledgebase.config.DifyProperties;
import com.aiknowledgebase.config.EnvFileLoader;
import com.aiknowledgebase.config.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
@EnableConfigurationProperties({JwtProperties.class, DemoUsersProperties.class, DifyProperties.class})
public class AiKnowledgeBaseApplication {
  public static void main(String[] args) {
    EnvFileLoader.loadIfPresent();
    SpringApplication.run(AiKnowledgeBaseApplication.class, args);
  }
}
