package com.codereview.review;

import com.codereview.common.exception.BusinessException;
import com.codereview.common.exception.ResourceNotFoundException;
import com.codereview.notification.NotificationService;
import com.codereview.project.ProjectService;
import com.codereview.realtime.RealtimeService;
import com.codereview.review.dto.ChatMessageResponse;
import com.codereview.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final ReviewRequestRepository reviewRequestRepository;
    private final ProjectService projectService;
    private final RealtimeService realtimeService;
    private final NotificationService notificationService;

    @Transactional
    public ChatMessageResponse send(Long reviewRequestId, String rawBody, User actor) {
        ReviewRequest request = findRequest(reviewRequestId);
        projectService.findAccessible(request.getRepository().getProject().getId(), actor);

        String body = rawBody == null ? "" : rawBody.trim();
        if (body.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Message cannot be empty");
        }
        if (body.length() > 1000) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Message is too long");
        }

        ChatMessage saved = chatMessageRepository.save(new ChatMessage(request, actor, body));
        ChatMessageResponse response = ChatMessageResponse.from(saved);
        realtimeService.publish(reviewRequestId, "CHAT_MESSAGE", response);
        notificationService.notifyMentions(request, body, actor);
        return response;
    }

    @Transactional(readOnly = true)
    public List<ChatMessageResponse> history(Long reviewRequestId, User actor) {
        ReviewRequest request = findRequest(reviewRequestId);
        projectService.findAccessible(request.getRepository().getProject().getId(), actor);

        List<ChatMessageResponse> messages = new ArrayList<>();
        for (ChatMessage message : chatMessageRepository.findTop50ByReviewRequestIdOrderByIdDesc(reviewRequestId)) {
            messages.add(ChatMessageResponse.from(message));
        }
        Collections.reverse(messages);
        return messages;
    }

    private ReviewRequest findRequest(Long id) {
        return reviewRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review request", id));
    }
}