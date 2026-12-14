package com.codereview.realtime;

import com.codereview.common.exception.ResourceNotFoundException;
import com.codereview.project.ProjectService;
import com.codereview.review.ReviewRequestRepository;
import com.codereview.user.User;
import com.codereview.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class RealtimePresenceController {

    private final PresenceService presenceService;
    private final ReviewRequestRepository reviewRequestRepository;
    private final ProjectService projectService;
    private final UserService userService;

    @MessageMapping("/review-requests/{id}/join")
    public void join(@DestinationVariable Long id, Principal principal, SimpMessageHeaderAccessor headers) {
        User user = authorize(id, principal);
        presenceService.join(headers.getSessionId(), id, user.getId(), user.getFullName());
    }

    @MessageMapping("/review-requests/{id}/leave")
    public void leave(@DestinationVariable Long id, SimpMessageHeaderAccessor headers) {
        presenceService.leave(headers.getSessionId());
    }

    private User authorize(Long id, Principal principal) {
        Long projectId = reviewRequestRepository.findProjectIdByRequestId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review request", id));
        User user = userService.getByEmail(principal.getName());
        projectService.findAccessible(projectId, user);
        return user;
    }
}