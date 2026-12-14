package com.codereview.review;

import com.codereview.common.dto.ApiResponse;
import com.codereview.review.dto.ChatMessageResponse;
import com.codereview.review.dto.SendChatRequest;
import com.codereview.user.User;
import com.codereview.user.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/review-requests/{id}/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final UserService userService;

    @GetMapping
    public ApiResponse<List<ChatMessageResponse>> history(@PathVariable Long id, Authentication authentication) {
        return ApiResponse.ok(chatService.history(id, actor(authentication)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ChatMessageResponse>> send(@PathVariable Long id,
                                                                 @Valid @RequestBody SendChatRequest request,
                                                                 Authentication authentication) {
        ChatMessageResponse data = chatService.send(id, request.body(), actor(authentication));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Message sent", data));
    }

    private User actor(Authentication authentication) {
        return userService.getByEmail(authentication.getName());
    }
}