package com.codereview.dashboard;

import com.codereview.common.dto.ApiResponse;
import com.codereview.user.User;
import com.codereview.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MetricsController {

    private final MetricsService metricsService;
    private final UserService userService;

    @GetMapping("/api/dashboard/metrics")
    public ApiResponse<MetricsResponse> metrics(Authentication authentication) {
        User actor = userService.getByEmail(authentication.getName());
        return ApiResponse.ok(metricsService.metrics(actor));
    }
}