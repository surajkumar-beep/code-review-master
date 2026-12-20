package com.codereview.user;

import com.codereview.common.exception.BusinessException;
import com.codereview.common.exception.ResourceNotFoundException;
import com.codereview.user.dto.ProfileResponse;
import com.codereview.user.dto.UpdateProfileRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileService {

    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp");

    private final UserProfileRepository profileRepository;
    private final UserService userService;

    @Value("${app.upload-dir}")
    private String uploadDir;

    @Transactional
    public ProfileResponse getProfile(Long userId) {
        User user = userService.getById(userId);
        return ProfileResponse.from(user, getOrCreate(userId));
    }

    @Transactional
    public ProfileResponse updateProfile(Long userId, UpdateProfileRequest request) {
        UserProfile profile = getOrCreate(userId);
        User user = profile.getUser();
        if (request.fullName() != null) {
            String name = request.fullName().trim();
            if (name.isEmpty()) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "Name cannot be empty");
            }
            user.setFullName(name);
        }
        if (request.bio() != null) {
            profile.setBio(request.bio().trim());
        }
        if (request.experienceYears() != null) {
            profile.setExperienceYears(request.experienceYears());
        }
        if (request.skills() != null) {
            Set<String> cleaned = new LinkedHashSet<>();
            request.skills().stream()
                    .map(String::trim)
                    .filter(skill -> !skill.isEmpty())
                    .forEach(cleaned::add);
            profile.getSkills().clear();
            profile.getSkills().addAll(cleaned);
        }
        return ProfileResponse.from(user, profile);
    }

    @Transactional
    public ProfileResponse uploadPicture(Long userId, MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Please select a file");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Only JPG, PNG or WEBP images are allowed");
        }

        UserProfile profile = getOrCreate(userId);
        Path directory = Path.of(uploadDir, "profile-pictures");
        String fileName = userId + "-" + UUID.randomUUID() + "." + extensionFor(contentType);

        try {
            Files.createDirectories(directory);
            file.transferTo(directory.resolve(fileName));
        } catch (IOException e) {
            throw new IllegalStateException("Could not store profile picture", e);
        }

        deletePictureFile(profile.getProfilePicturePath());
        profile.setProfilePicturePath("profile-pictures/" + fileName);

        return ProfileResponse.from(profile.getUser(), profile);
    }

    public Resource getPictureResource(Long userId) {
        UserProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile picture", userId));
        if (profile.getProfilePicturePath() == null) {
            throw new ResourceNotFoundException("Profile picture", userId);
        }
        Path path = Path.of(uploadDir).resolve(profile.getProfilePicturePath()).normalize();
        if (!Files.exists(path)) {
            throw new ResourceNotFoundException("Profile picture", userId);
        }
        return new FileSystemResource(path);
    }

    private UserProfile getOrCreate(Long userId) {
        return profileRepository.findByUserId(userId)
                .orElseGet(() -> profileRepository.save(new UserProfile(userService.getById(userId))));
    }

    private void deletePictureFile(String relativePath) {
        if (relativePath == null) {
            return;
        }
        try {
            Files.deleteIfExists(Path.of(uploadDir).resolve(relativePath));
        } catch (IOException e) {
            log.warn("Could not delete old profile picture {}", relativePath, e);
        }
    }

    private String extensionFor(String contentType) {
        return switch (contentType) {
            case "image/png" -> "png";
            case "image/webp" -> "webp";
            default -> "jpg";
        };
    }
}