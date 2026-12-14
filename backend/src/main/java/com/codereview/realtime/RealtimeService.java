package com.codereview.realtime;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RealtimeService {

    private final SimpMessagingTemplate messagingTemplate;

    public void publish(Long reviewRequestId, String type, Object payload) {
        messagingTemplate.convertAndSend(destination(reviewRequestId), RealtimeEvent.of(type, payload));
    }

    public static String destination(Long reviewRequestId) {
        return "/topic/review-requests/" + reviewRequestId;
    }
}