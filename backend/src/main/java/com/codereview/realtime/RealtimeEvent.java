package com.codereview.realtime;

import java.time.Instant;

public record RealtimeEvent(String type, Object payload, Instant sentAt) {

    public static RealtimeEvent of(String type, Object payload) {
        return new RealtimeEvent(type, payload, Instant.now());
    }
}