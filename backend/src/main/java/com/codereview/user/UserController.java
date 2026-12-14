package com.codereview.user;

import com.codereview.common.dto.ApiResponse;
import com.codereview.common.dto.PageResponse;
import com.codereview.user.dto.ChangeRoleRequest;
import com.codereview.user.dto.ChangeStatusRequest;
import com.codereview.user.dto.ProfileResponse;
import com.codereview.user.dto.UpdateProfileRequest;
import com.codereview.user.dto.UserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final ProfileService profileService;
    private final UserRepository userRepository;

    @GetMapping("/me/profile")
    public ApiResponse<ProfileResponse> myProfile(Authentication authentication) {
        return ApiResponse.ok(profileService.getProfile(currentUserId(authentication)));
    }

    @PutMapping("/me/profile")
    public ApiResponse<ProfileResponse> updateMyProfile(Authentication authentication,
                                                        @Valid @RequestBody UpdateProfileRequest request) {
        return ApiResponse.ok("Profile updated", profileService.updateProfile(currentUserId(authentication), request));
    }

    @PostMapping(value = "/me/profile-picture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<ProfileResponse> uploadPicture(Authentication authentication,
                                                      @RequestParam("file") MultipartFile file) {
        return ApiResponse.ok("Profile picture updated", profileService.uploadPicture(currentUserId(authentication), file));
    }

    @GetMapping("/search")
    public ApiResponse<List<UserResponse>> search(@RequestParam(value = "q", defaultValue = "") String q) {
        String term = q.trim();
        if (term.length() < 2) {
            return ApiResponse.ok(List.of());
        }
        return ApiResponse.ok(userRepository.searchActive(term, PageRequest.of(0, 8)).stream()
                .map(UserResponse::from)
                .toList());
    }

    @GetMapping("/{id}/profile")
    public ApiResponse<ProfileResponse> profileOf(@PathVariable Long id) {
        return ApiResponse.ok(profileService.getProfile(id));
    }

    @GetMapping("/{id}/profile-picture")
    public ResponseEntity<Resource> profilePicture(@PathVariable Long id) {
        Resource resource = profileService.getPictureResource(id);
        MediaType mediaType = MediaTypeFactory.getMediaType(resource).orElse(MediaType.APPLICATION_OCTET_STREAM);
        return ResponseEntity.ok().contentType(mediaType).body(resource);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PageResponse<UserResponse>> listUsers(@PageableDefault(size = 20, sort = "id") Pageable pageable) {
        Page<UserResponse> page = userService.findAll(pageable).map(UserResponse::from);
        return ApiResponse.ok(PageResponse.from(page));
    }

    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<UserResponse> changeRole(@PathVariable Long id,
                                                @Valid @RequestBody ChangeRoleRequest request,
                                                Authentication authentication) {
        User updated = userService.changeRole(id, request.globalRole(), authentication.getName());
        return ApiResponse.ok("Role updated", UserResponse.from(updated));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<UserResponse> changeStatus(@PathVariable Long id,
                                                  @RequestBody ChangeStatusRequest request,
                                                  Authentication authentication) {
        User updated = userService.changeStatus(id, request.enabled(), authentication.getName());
        return ApiResponse.ok("Status updated", UserResponse.from(updated));
    }

    private Long currentUserId(Authentication authentication) {
        return userService.getByEmail(authentication.getName()).getId();
    }
}