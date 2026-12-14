package com.codereview.realtime;

import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class PresenceService {

    public record PresenceUser(Long userId, String fullName) {
    }

    private record Entry(Long reviewRequestId, Long userId, String fullName) {
    }

    private final Map<String, Entry> sessions = new ConcurrentHashMap<>();
    private final RealtimeService realtimeService;

    public void join(String sessionId, Long reviewRequestId, Long userId, String fullName) {
        sessions.put(sessionId, new Entry(reviewRequestId, userId, fullName));
        publish(reviewRequestId);
    }

    public void leave(String sessionId) {
        Entry removed = sessions.remove(sessionId);
        if (removed != null) {
            publish(removed.reviewRequestId());
        }
    }

    public List<PresenceUser> activeUsers(Long reviewRequestId) {
        return sessions.values().stream()
                .filter(entry -> entry.reviewRequestId().equals(reviewRequestId))
                .map(entry -> new PresenceUser(entry.userId(), entry.fullName()))
                .distinct()
                .toList();
    }

    @EventListener
    public void onDisconnect(SessionDisconnectEvent event) {
        leave(event.getSessionId());
    }

    private void publish(Long reviewRequestId) {
        realtimeService.publish(reviewRequestId, "PRESENCE", activeUsers(reviewRequestId));
    }
}