package com.codereview.github;

import com.codereview.common.exception.BusinessException;
import com.codereview.project.ProjectMember;
import com.codereview.project.ProjectMemberRepository;
import com.codereview.project.ProjectRole;
import com.codereview.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GithubAccountService {

    private final GithubAccountRepository accountRepository;
    private final ProjectMemberRepository memberRepository;
    private final GithubClient githubClient;

    @Transactional
    public GithubAccount connect(User user, String token) {
        String cleanToken = token.trim();
        GithubClient.GithubUser githubUser = githubClient.fetchUser(cleanToken);

        GithubAccount account = accountRepository.findByUserId(user.getId())
                .orElseGet(() -> new GithubAccount(user));
        account.setGithubLogin(githubUser.login());
        account.setGithubUserId(githubUser.id());
        account.setAccessToken(cleanToken);
        account.setConnectedAt(Instant.now());
        return accountRepository.save(account);
    }

    @Transactional(readOnly = true)
    public Optional<GithubAccount> find(User user) {
        return accountRepository.findByUserId(user.getId());
    }

    @Transactional
    public void disconnect(User user) {
        accountRepository.findByUserId(user.getId()).ifPresent(accountRepository::delete);
    }

    @Transactional(readOnly = true)
    public String requireToken(User user) {
        return accountRepository.findByUserId(user.getId())
                .map(GithubAccount::getAccessToken)
                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST,
                        "Connect your GitHub account first"));
    }

    @Transactional(readOnly = true)
    public String requireTokenForProject(User actor, Long projectId) {
        Optional<GithubAccount> own = accountRepository.findByUserId(actor.getId());
        if (own.isPresent()) {
            return own.get().getAccessToken();
        }
        for (ProjectMember member : memberRepository.findByProjectId(projectId)) {
            if (member.getProjectRole() == ProjectRole.PROJECT_MANAGER) {
                Optional<GithubAccount> manager = accountRepository.findByUserId(member.getUser().getId());
                if (manager.isPresent()) {
                    return manager.get().getAccessToken();
                }
            }
        }
        throw new BusinessException(HttpStatus.BAD_REQUEST,
                "The project manager needs to connect GitHub to view this data");
    }
}