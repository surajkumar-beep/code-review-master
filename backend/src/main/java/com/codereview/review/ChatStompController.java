package com.codereview.review;

import com.codereview.review.dto.SendChatRequest;
import com.codereview.user.User;
import com.codereview.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class ChatStompController {

    private final ChatService chatService;
    private final UserService userService;

    @MessageMapping("/review-requests/{id}/chat")
    public void send(@DestinationVariable Long id, @Payload SendChatRequest request, Principal principal) {
        User actor = userService.getByEmail(principal.getName());
        chatService.send(id, request.body(), actor);
    }
}