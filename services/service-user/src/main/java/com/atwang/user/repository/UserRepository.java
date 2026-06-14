package com.atwang.user.repository;

import com.atwang.user.bean.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    Page<User> findByEmailContainingOrNicknameContaining(String email, String nickname, Pageable pageable);

    Page<User> findAll(Pageable pageable);

    Long countByCreatedAtAfter(LocalDateTime dateTime);
}
