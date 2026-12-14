package com.codereview.notification;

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
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final UserService userService;

    @GetMapping
    public ApiResponse<List<NotificationResponse>> list(Authentication authentication) {
        return ApiResponse.ok(notificationService.list(actor(authentication)));
    }

    @GetMapping("/unread-count")
    public ApiResponse<Long> unreadCount(Authentication authentication) {
        return ApiResponse.ok(notificationService.unreadCount(actor(authentication)));
    }

    @PostMapping("/{id}/read")
    public ApiResponse<NotificationResponse> markRead(@PathVariable Long id, Authentication authentication) {
        return ApiResponse.ok("Notification marked as read", notificationService.markRead(id, actor(authentication)));
    }

    @PostMapping("/read-all")
    public ApiResponse<Integer> markAllRead(Authentication authentication) {
        return ApiResponse.ok("All notifications marked as read", notificationService.markAllRead(actor(authentication)));
    }

    private User actor(Authentication authentication) {
        return userService.getByEmail(authentication.getName());
    }
}