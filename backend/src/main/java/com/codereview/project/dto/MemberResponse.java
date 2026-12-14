package com.codereview.project.dto;

import com.codereview.project.ProjectMember;
import com.codereview.project.ProjectRole;

public record MemberResponse(
        Long userId,
        String fullName,
        String email,
        ProjectRole projectRole
) {

    public static MemberResponse from(ProjectMember member) {
        return new MemberResponse(
                member.getUser().getId(),
                member.getUser().getFullName(),
                member.getUser().getEmail(),
                member.getProjectRole()
        );
    }
}