package com.codereview.diff;

import com.codereview.common.dto.ApiResponse;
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
public class DiffController {

    private final DiffService diffService;
    private final UserService userService;

    @GetMapping("/api/review-requests/{id}/diff")
    public ApiResponse<List<DiffFile>> diff(@PathVariable Long id, Authentication authentication) {
        User actor = userService.getByEmail(authentication.getName());
        return ApiResponse.ok(diffService.filesFor(id, actor));
    }
}