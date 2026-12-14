package com.codereview.admin;

import com.codereview.admin.dto.AdminAuditResponse;
import com.codereview.admin.dto.AdminResetPasswordRequest;
import com.codereview.admin.dto.AdminStatsResponse;
import com.codereview.common.dto.ApiResponse;
import com.codereview.common.dto.PageResponse;
import com.codereview.project.ProjectService;
import com.codereview.project.dto.ProjectResponse;
import com.codereview.user.User;
import com.codereview.user.UserService;
import com.codereview.user.dto.ChangeRoleRequest;
import com.codereview.user.dto.ChangeStatusRequest;
import com.codereview.user.dto.UserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final ProjectService projectService;
    private final UserService userService;

    @GetMapping("/stats")
    public ApiResponse<AdminStatsResponse> stats() {
        return ApiResponse.ok(adminService.stats());
    }

    @GetMapping("/users")
    public ApiResponse<PageResponse<UserResponse>> users(@RequestParam(required = false) String search,
                                                         @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ApiResponse.ok(PageResponse.from(adminService.users(search, pageable)));
    }

    @PatchMapping("/users/{id}/role")
    public ApiResponse<UserResponse> changeRole(@PathVariable Long id,
                                                @Valid @RequestBody ChangeRoleRequest request,
                                                Authentication authentication) {
        return ApiResponse.ok("Role updated", adminService.changeRole(id, request.globalRole(), actor(authentication)));
    }

    @PatchMapping("/users/{id}/status")
    public ApiResponse<UserResponse> changeStatus(@PathVariable Long id,
                                                  @RequestBody ChangeStatusRequest request,
                                                  Authentication authentication) {
        return ApiResponse.ok("Status updated", adminService.changeStatus(id, request.enabled(), actor(authentication)));
    }

    @PostMapping("/users/{id}/reset-password")
    public ApiResponse<Void> resetPassword(@PathVariable Long id,
                                           @Valid @RequestBody AdminResetPasswordRequest request,
                                           Authentication authentication) {
        adminService.resetPassword(id, request.newPassword(), actor(authentication));
        return ApiResponse.ok("Password reset by admin", null);
    }

    @GetMapping("/projects")
    public ApiResponse<PageResponse<ProjectResponse>> projects(@PageableDefault(size = 20, sort = "id") Pageable pageable,
                                                               Authentication authentication) {
        Page<ProjectResponse> page = projectService.listForUser(actor(authentication), pageable);
        return ApiResponse.ok(PageResponse.from(page));
    }

    @DeleteMapping("/projects/{id}")
    public ApiResponse<Void> deleteProject(@PathVariable Long id, Authentication authentication) {
        adminService.deleteProject(id, actor(authentication));
        return ApiResponse.ok("Project deleted by admin", null);
    }

    @GetMapping("/audit")
    public ApiResponse<PageResponse<AdminAuditResponse>> audit(@PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ApiResponse.ok(PageResponse.from(adminService.auditLog(pageable)));
    }

    private User actor(Authentication authentication) {
        return userService.getByEmail(authentication.getName());
    }
}