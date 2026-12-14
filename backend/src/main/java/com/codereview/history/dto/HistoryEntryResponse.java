package com.codereview.history.dto;

import com.codereview.history.HistoryEventType;
import com.codereview.history.ReviewHistory;

import java.time.Instant;

public record HistoryEntryResponse(
        Long id,
        HistoryEventType eventType,
        String summary,
        Long actorId,
        String actorName,
        Instant at
) {

    public static HistoryEntryResponse from(ReviewHistory entry) {
        return new HistoryEntryResponse(
                entry.getId(),
                entry.getEventType(),
                entry.getSummary(),
                entry.getActor() == null ? null : entry.getActor().getId(),
                entry.getActor() == null ? "System" : entry.getActor().getFullName(),
                entry.getCreatedAt()
        );
    }
}