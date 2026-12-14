package com.codereview.admin.dto;

import com.codereview.admin.AdminAuditLog;

import java.time.Instant;

public record AdminAuditResponse(Long id, String actorName, String action, String target, Instant at) {

    public static AdminAuditResponse from(AdminAuditLog log) {
        return new AdminAuditResponse(
                log.getId(),
                log.getActor() == null ? "System" : log.getActor().getFullName(),
                log.getAction(),
                log.getTarget(),
                log.getCreatedAt()
        );
    }
}