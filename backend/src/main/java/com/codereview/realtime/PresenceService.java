package com.codereview.realtime;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class PresenceService {

    public record PresenceUser(Long userId, String fullName) {
    }

    private record Entry(Long reviewRequestId, Long userId, String fullName, Instant lastSeen) {
    }

    private static final Duration STALE_AFTER = Duration.ofSeconds(12);

    private final Map<String, Entry> sessions = new ConcurrentHashMap<>();
    private final ScheduledExecutorService sweeper = Executors.newSingleThreadScheduledExecutor();
    private final RealtimeService realtimeService;

    @PostConstruct
    void startSweeper() {
        sweeper.scheduleAtFixedRate(this::sweep, 3, 3, TimeUnit.SECONDS);
    }

    @PreDestroy
    void stopSweeper() {
        sweeper.shutdownNow();
    }

    public void join(String sessionId, Long reviewRequestId, Long userId, String fullName) {
        sessions.put(sessionId, new Entry(reviewRequestId, userId, fullName, Instant.now()));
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

    private void sweep() {
        try {
            Instant cutoff = Instant.now().minus(STALE_AFTER);
            Set<Long> changed = ConcurrentHashMap.newKeySet();
            sessions.entrySet().removeIf(e -> {
                if (e.getValue().lastSeen().isBefore(cutoff)) {
                    changed.add(e.getValue().reviewRequestId());
                    return true;
                }
                return false;
            });
            changed.forEach(this::publish);
        } catch (RuntimeException ignored) {
            // keep the sweeper alive even if one publish fails
        }
    }

    private void publish(Long reviewRequestId) {
        realtimeService.publish(reviewRequestId, "PRESENCE", activeUsers(reviewRequestId));
    }
}