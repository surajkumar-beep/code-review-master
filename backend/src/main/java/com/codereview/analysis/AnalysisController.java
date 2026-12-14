package com.codereview.analysis;

import com.codereview.common.dto.ApiResponse;
import com.codereview.user.User;
import com.codereview.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/review-requests/{id}/analysis")
@RequiredArgsConstructor
public class AnalysisController {

    private final AnalysisService analysisService;
    private final UserService userService;

    @PostMapping("/rules")
    public ApiResponse<List<AnalysisFindingResponse>> runRules(@PathVariable Long id, Authentication authentication) {
        return ApiResponse.ok("Rule scan complete", analysisService.runRules(id, actor(authentication)));
    }

    @PostMapping("/ai")
    public ApiResponse<List<AnalysisFindingResponse>> runAi(@PathVariable Long id, Authentication authentication) {
        return ApiResponse.ok("AI review complete", analysisService.runAi(id, actor(authentication)));
    }

    @GetMapping
    public ApiResponse<List<AnalysisFindingResponse>> list(@PathVariable Long id, Authentication authentication) {
        return ApiResponse.ok(analysisService.list(id, actor(authentication)));
    }

    private User actor(Authentication authentication) {
        return userService.getByEmail(authentication.getName());
    }
}