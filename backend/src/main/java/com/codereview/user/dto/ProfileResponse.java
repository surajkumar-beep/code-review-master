package com.codereview.user.dto;

import com.codereview.user.GlobalRole;
import com.codereview.user.User;
import com.codereview.user.UserProfile;

import java.util.LinkedHashSet;
import java.util.Set;

public record ProfileResponse(
        Long userId,
        String fullName,
        String email,
        GlobalRole globalRole,
        String bio,
        int experienceYears,
        Set<String> skills,
        String profilePictureUrl
) {

    public static ProfileResponse from(User user, UserProfile profile) {
        String pictureUrl = profile.getProfilePicturePath() == null
                ? null
                : "/api/users/" + user.getId() + "/profile-picture";
        return new ProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getGlobalRole(),
                profile.getBio(),
                profile.getExperienceYears(),
                new LinkedHashSet<>(profile.getSkills()),
                pictureUrl
        );
    }
}