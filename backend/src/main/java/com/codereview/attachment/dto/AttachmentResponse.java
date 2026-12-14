package com.codereview.attachment.dto;

import com.codereview.attachment.Attachment;

import java.time.Instant;

public record AttachmentResponse(
        Long id,
        Long reviewRequestId,
        Long commentId,
        String originalName,
        String contentType,
        long sizeBytes,
        Long uploadedById,
        String uploadedByName,
        String downloadUrl,
        Instant createdAt
) {

    public static AttachmentResponse from(Attachment attachment) {
        return new AttachmentResponse(
                attachment.getId(),
                attachment.getReviewRequest().getId(),
                attachment.getComment() == null ? null : attachment.getComment().getId(),
                attachment.getOriginalName(),
                attachment.getContentType(),
                attachment.getSizeBytes(),
                attachment.getUploadedBy().getId(),
                attachment.getUploadedBy().getFullName(),
                "/api/attachments/" + attachment.getId() + "/download",
                attachment.getCreatedAt()
        );
    }
}