package com.codereview.history;

import com.codereview.common.dto.ApiResponse;
import com.codereview.history.dto.HistoryEntryResponse;
import com.codereview.user.User;
import com.codereview.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class HistoryController {

    private final HistoryService historyService;
    private final UserService userService;

    @GetMapping("/api/review-requests/{id}/history")
    public ApiResponse<List<HistoryEntryResponse>> timeline(@PathVariable Long id, Authentication authentication) {
        User actor = userService.getByEmail(authentication.getName());
        return ApiResponse.ok(historyService.timeline(id, actor));
    }
}