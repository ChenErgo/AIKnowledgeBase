package com.aiknowledgebase.user;

import com.aiknowledgebase.config.DemoUsersProperties;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class DemoUserInitializer implements ApplicationRunner {
  private static final Logger log = LoggerFactory.getLogger(DemoUserInitializer.class);

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final DemoUsersProperties demoUsersProperties;

  @Override
  public void run(ApplicationArguments args) {
    ensureDemoUser(demoUsersProperties.getHr(), Department.HR);
    ensureDemoUser(demoUsersProperties.getSupport(), Department.SUPPORT);
  }

  private void ensureDemoUser(DemoUsersProperties.DemoUser demoUser, Department department) {
    if (demoUser == null || !StringUtils.hasText(demoUser.getUsername())
        || !StringUtils.hasText(demoUser.getPassword())) {
      log.warn("Demo user for {} is not configured; skipping", department);
      return;
    }

    userRepository.findByUsername(demoUser.getUsername())
        .ifPresentOrElse(existing -> log.info("Demo user {} already exists", demoUser.getUsername()),
            () -> {
              User user = User.builder()
                  .username(demoUser.getUsername())
                  .passwordHash(passwordEncoder.encode(demoUser.getPassword()))
                  .department(department)
                  .build();
              userRepository.save(user);
              log.info("Created demo user {} for {}", demoUser.getUsername(), department);
            });
  }
}
