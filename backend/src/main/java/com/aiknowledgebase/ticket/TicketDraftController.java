package com.aiknowledgebase.ticket;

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
@RequestMapping("/api/ticket/draft")
@RequiredArgsConstructor
public class TicketDraftController {
  private final TicketDraftService ticketDraftService;

  @PostMapping
  public ApiResponse<TicketDraftResponse> draft(
      @AuthenticationPrincipal UserPrincipal principal,
      @Valid @RequestBody TicketDraftRequest request
  ) {
    return ApiResponse.success(ticketDraftService.draft(
        principal.getUsername(),
        principal.getUser().getDepartment(),
        request
    ));
  }
}
