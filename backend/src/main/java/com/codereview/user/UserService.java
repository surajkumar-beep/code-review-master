package com.codereview.user;

import com.codereview.common.exception.BusinessException;
import com.codereview.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", email));
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    public Page<User> findAll(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    @Transactional
    public User save(User user) {
        return userRepository.save(user);
    }

    @Transactional
    public User changeRole(Long targetId, GlobalRole role, String actorEmail) {
        User target = getById(targetId);
        ensureNotSelf(target, actorEmail);
        target.setGlobalRole(role);
        return target;
    }

    @Transactional
    public User changeStatus(Long targetId, boolean enabled, String actorEmail) {
        User target = getById(targetId);
        ensureNotSelf(target, actorEmail);
        target.setEnabled(enabled);
        return target;
    }

    private void ensureNotSelf(User target, String actorEmail) {
        if (target.getEmail().equals(actorEmail)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "You cannot change your own role or status");
        }
    }
}