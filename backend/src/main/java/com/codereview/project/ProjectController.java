package com.codereview.project;

import com.codereview.common.dto.ApiResponse;
import com.codereview.common.dto.PageResponse;
import com.codereview.project.dto.AddMemberRequest;
import com.codereview.project.dto.ChangeMemberRoleRequest;
import com.codereview.project.dto.CreateProjectRequest;
import com.codereview.project.dto.MemberResponse;
import com.codereview.project.dto.ProjectResponse;
import com.codereview.project.dto.UpdateProjectRequest;
import com.codereview.user.User;
import com.codereview.user.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<ApiResponse<ProjectResponse>> create(@Valid @RequestBody CreateProjectRequest request,
                                                               Authentication authentication) {
        ProjectResponse data = projectService.create(request, actor(authentication));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Project created", data));
    }

    @GetMapping
    public ApiResponse<PageResponse<ProjectResponse>> list(@PageableDefault(size = 20, sort = "id") Pageable pageable,
                                                           Authentication authentication) {
        Page<ProjectResponse> page = projectService.listForUser(actor(authentication), pageable);
        return ApiResponse.ok(PageResponse.from(page));
    }

    @GetMapping("/{id}")
    public ApiResponse<ProjectResponse> get(@PathVariable Long id, Authentication authentication) {
        return ApiResponse.ok(projectService.get(id, actor(authentication)));
    }

    @PutMapping("/{id}")
    public ApiResponse<ProjectResponse> update(@PathVariable Long id,
                                               @Valid @RequestBody UpdateProjectRequest request,
                                               Authentication authentication) {
        return ApiResponse.ok("Project updated", projectService.update(id, request, actor(authentication)));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, Authentication authentication) {
        projectService.delete(id, actor(authentication));
        return ApiResponse.ok("Project deleted", null);
    }

    @GetMapping("/{id}/members")
    public ApiResponse<List<MemberResponse>> members(@PathVariable Long id, Authentication authentication) {
        return ApiResponse.ok(projectService.members(id, actor(authentication)));
    }

    @PostMapping("/{id}/members")
    public ApiResponse<MemberResponse> addMember(@PathVariable Long id,
                                                 @Valid @RequestBody AddMemberRequest request,
                                                 Authentication authentication) {
        return ApiResponse.ok("Member added", projectService.addMember(id, request, actor(authentication)));
    }

    @PatchMapping("/{id}/members/{userId}")
    public ApiResponse<MemberResponse> changeMemberRole(@PathVariable Long id,
                                                        @PathVariable Long userId,
                                                        @Valid @RequestBody ChangeMemberRoleRequest request,
                                                        Authentication authentication) {
        return ApiResponse.ok("Member role updated",
                projectService.changeMemberRole(id, userId, request, actor(authentication)));
    }

    @DeleteMapping("/{id}/members/{userId}")
    public ApiResponse<Void> removeMember(@PathVariable Long id,
                                          @PathVariable Long userId,
                                          Authentication authentication) {
        projectService.removeMember(id, userId, actor(authentication));
        return ApiResponse.ok("Member removed", null);
    }

    private User actor(Authentication authentication) {
        return userService.getByEmail(authentication.getName());
    }
}