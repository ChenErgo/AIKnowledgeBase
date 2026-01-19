package com.aiknowledgebase.chat;

import com.aiknowledgebase.auth.UserPrincipal;
import com.aiknowledgebase.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {
  private final ChatService chatService;

  @PostMapping
  public ApiResponse<ChatResponse> chat(
      @AuthenticationPrincipal UserPrincipal principal,
      @Valid @RequestBody ChatRequest request
  ) {
    return ApiResponse.success(chatService.chat(
        principal.getUsername(),
        principal.getUser().getDepartment(),
        request.getQuestion()
    ));
  }
}
