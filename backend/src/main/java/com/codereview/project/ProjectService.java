package com.codereview.project;

import com.codereview.common.exception.BusinessException;
import com.codereview.common.exception.ResourceNotFoundException;
import com.codereview.notification.NotificationService;
import com.codereview.project.dto.AddMemberRequest;
import com.codereview.project.dto.ChangeMemberRoleRequest;
import com.codereview.project.dto.CreateProjectRequest;
import com.codereview.project.dto.MemberResponse;
import com.codereview.project.dto.ProjectResponse;
import com.codereview.project.dto.UpdateProjectRequest;
import com.codereview.user.GlobalRole;
import com.codereview.user.User;
import com.codereview.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository memberRepository;
    private final UserService userService;
    private final NotificationService notificationService;

    @Transactional
    public ProjectResponse create(CreateProjectRequest request, User actor) {
        Project project = new Project(request.name().trim(), trimToNull(request.description()), actor);
        projectRepository.save(project);
        memberRepository.save(new ProjectMember(project, actor, ProjectRole.PROJECT_MANAGER));
        return ProjectResponse.from(project);
    }

    @Transactional(readOnly = true)
    public Page<ProjectResponse> listForUser(User actor, Pageable pageable) {
        if (actor.getGlobalRole() == GlobalRole.ADMIN) {
            return projectRepository.findAll(pageable).map(ProjectResponse::from);
        }
        return memberRepository.findByUserId(actor.getId(), pageable)
                .map(member -> ProjectResponse.from(member.getProject()));
    }

    @Transactional(readOnly = true)
    public ProjectResponse get(Long projectId, User actor) {
        Project project = findProject(projectId);
        requireMember(project, actor);
        return ProjectResponse.from(project);
    }

    @Transactional
    public ProjectResponse update(Long projectId, UpdateProjectRequest request, User actor) {
        Project project = findProject(projectId);
        requireManager(project, actor);
        if (request.name() != null) {
            project.setName(request.name().trim());
        }
        if (request.description() != null) {
            project.setDescription(trimToNull(request.description()));
        }
        return ProjectResponse.from(project);
    }

    @Transactional
    public void delete(Long projectId, User actor) {
        Project project = findProject(projectId);
        requireManager(project, actor);
        memberRepository.deleteAll(memberRepository.findByProjectId(projectId));
        memberRepository.flush();
        projectRepository.delete(project);
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> members(Long projectId, User actor) {
        Project project = findProject(projectId);
        requireMember(project, actor);
        return memberRepository.findByProjectId(projectId).stream()
                .map(MemberResponse::from)
                .toList();
    }

    @Transactional
    public MemberResponse addMember(Long projectId, AddMemberRequest request, User actor) {
        Project project = findProject(projectId);
        requireManager(project, actor);
        User user = userService.getById(request.userId());
        if (memberRepository.existsByProjectIdAndUserId(projectId, user.getId())) {
            throw new BusinessException(HttpStatus.CONFLICT, "User is already a member of this project");
        }
        ProjectMember member = memberRepository.save(new ProjectMember(project, user, request.projectRole()));
        notificationService.notifyMemberAdded(
                user,
                project.getName(),
                roleLabel(request.projectRole()),
                actor.getFullName());
        return MemberResponse.from(member);
    }

    @Transactional
    public MemberResponse changeMemberRole(Long projectId, Long userId, ChangeMemberRoleRequest request, User actor) {
        Project project = findProject(projectId);
        requireManager(project, actor);
        ProjectMember member = findMember(projectId, userId);
        ensureNotOwner(project, userId, "The project owner's role cannot be changed");
        member.setProjectRole(request.projectRole());
        return MemberResponse.from(member);
    }

    @Transactional
    public void removeMember(Long projectId, Long userId, User actor) {
        Project project = findProject(projectId);
        requireManager(project, actor);
        ProjectMember member = findMember(projectId, userId);
        ensureNotOwner(project, userId, "The project owner cannot be removed");
        memberRepository.delete(member);
    }

    @Transactional(readOnly = true)
    public Project findAccessible(Long projectId, User actor) {
        Project project = findProject(projectId);
        requireMember(project, actor);
        return project;
    }

    @Transactional(readOnly = true)
    public Project findManageable(Long projectId, User actor) {
        Project project = findProject(projectId);
        requireManager(project, actor);
        return project;
    }

    private Project findProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));
    }

    private ProjectMember findMember(Long projectId, Long userId) {
        return memberRepository.findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Project member", userId));
    }

    private void requireMember(Project project, User actor) {
        if (actor.getGlobalRole() == GlobalRole.ADMIN) {
            return;
        }
        if (!memberRepository.existsByProjectIdAndUserId(project.getId(), actor.getId())) {
            throw forbidden();
        }
    }

    private void requireManager(Project project, User actor) {
        if (actor.getGlobalRole() == GlobalRole.ADMIN) {
            return;
        }
        Optional<ProjectMember> membership = memberRepository.findByProjectIdAndUserId(project.getId(), actor.getId());
        if (membership.isEmpty() || membership.get().getProjectRole() != ProjectRole.PROJECT_MANAGER) {
            throw forbidden();
        }
    }

    private void ensureNotOwner(Project project, Long userId, String message) {
        if (project.getOwner().getId().equals(userId)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, message);
        }
    }

    private BusinessException forbidden() {
        return new BusinessException(HttpStatus.FORBIDDEN, "You do not have permission for this project");
    }

    private String roleLabel(ProjectRole role) {
        return switch (role) {
            case PROJECT_MANAGER -> "Project Manager";
            case DEVELOPER -> "Developer";
            case REVIEWER -> "Reviewer";
        };
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}