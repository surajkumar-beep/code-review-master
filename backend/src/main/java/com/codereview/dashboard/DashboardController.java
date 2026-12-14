package com.codereview.dashboard;

import com.codereview.common.dto.ApiResponse;
import com.codereview.history.dto.DashboardResponse;
import com.codereview.history.dto.ProjectStatsResponse;
import com.codereview.user.User;
import com.codereview.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final UserService userService;

    @GetMapping("/api/dashboard")
    public ApiResponse<DashboardResponse> dashboard(Authentication authentication) {
        User actor = userService.getByEmail(authentication.getName());
        return ApiResponse.ok(dashboardService.dashboard(actor));
    }

    @GetMapping("/api/projects/{id}/stats")
    public ApiResponse<ProjectStatsResponse> stats(@PathVariable Long id, Authentication authentication) {
        User actor = userService.getByEmail(authentication.getName());
        return ApiResponse.ok(dashboardService.projectStats(id, actor));
    }
}