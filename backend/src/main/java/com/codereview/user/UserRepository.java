package com.codereview.user;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByEnabledFalse();

    Page<User> findByEmailContainingIgnoreCaseOrFullNameContainingIgnoreCase(String email, String fullName, Pageable pageable);

    @Query("select u from User u where u.enabled = true and (lower(u.fullName) like lower(concat('%', :term, '%')) or lower(u.email) like lower(concat('%', :term, '%'))) order by u.fullName asc")
    List<User> searchActive(@Param("term") String term, Pageable pageable);
}