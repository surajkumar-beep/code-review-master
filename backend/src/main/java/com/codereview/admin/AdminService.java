package com.codereview.admin;

import com.codereview.admin.dto.AdminAuditResponse;
import com.codereview.admin.dto.AdminStatsResponse;
import com.codereview.project.ProjectRepository;
import com.codereview.project.ProjectService;
import com.codereview.review.ReviewRequestRepository;
import com.codereview.review.ReviewStatus;
import com.codereview.user.GlobalRole;
import com.codereview.user.User;
import com.codereview.user.UserRepository;
import com.codereview.user.UserService;
import com.codereview.user.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final UserService userService;
    private final ProjectRepository projectRepository;
    private final ReviewRequestRepository reviewRequestRepository;
    private final ProjectService projectService;
    private final AdminAuditLogRepository auditRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public AdminStatsResponse stats() {
        return new AdminStatsResponse(
                userRepository.count(),
                userRepository.countByEnabledFalse(),
                projectRepository.count(),
                reviewRequestRepository.count(),
                reviewRequestRepository.countByStatus(ReviewStatus.OPEN)
        );
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> users(String search, Pageable pageable) {
        String term = search == null ? "" : search.trim();
        return userRepository.findByEmailContainingIgnoreCaseOrFullNameContainingIgnoreCase(term, term, pageable)
                .map(UserResponse::from);
    }

    @Transactional
    public UserResponse changeRole(Long userId, GlobalRole role, User admin) {
        User updated = userService.changeRole(userId, role, admin.getEmail());
        record(admin, "CHANGE_ROLE", "user " + userId + " set to " + role);
        return UserResponse.from(updated);
    }

    @Transactional
    public UserResponse changeStatus(Long userId, boolean enabled, User admin) {
        User updated = userService.changeStatus(userId, enabled, admin.getEmail());
        record(admin, "CHANGE_STATUS", "user " + userId + " enabled=" + enabled);
        return UserResponse.from(updated);
    }

    @Transactional
    public void resetPassword(Long userId, String newPassword, User admin) {
        User user = userService.getById(userId);
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        record(admin, "RESET_PASSWORD", "user " + userId);
    }

    @Transactional
    public void deleteProject(Long projectId, User admin) {
        projectService.delete(projectId, admin);
        record(admin, "DELETE_PROJECT", "project " + projectId);
    }

    @Transactional(readOnly = true)
    public Page<AdminAuditResponse> auditLog(Pageable pageable) {
        return auditRepository.findAllByOrderByIdDesc(pageable).map(AdminAuditResponse::from);
    }

    private void record(User admin, String action, String target) {
        auditRepository.save(new AdminAuditLog(admin, action, target));
    }
}