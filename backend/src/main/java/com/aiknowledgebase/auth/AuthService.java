package com.aiknowledgebase.auth;

import com.aiknowledgebase.user.User;
import com.aiknowledgebase.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  public LoginResponse login(LoginRequest request) {
    User user = userRepository.findByUsername(request.getUsername())
        .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

    if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
      throw new BadCredentialsException("Invalid username or password");
    }

    String token = jwtService.generateToken(user);
    return new LoginResponse(
        token,
        "Bearer",
        jwtService.getExpiresInSeconds(),
        user.getUsername(),
        user.getDepartment().name()
    );
  }
}
