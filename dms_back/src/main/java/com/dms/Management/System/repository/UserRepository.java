package com.dms.Management.System.repository;

import com.dms.Management.System.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import com.dms.Management.System.entity.Status;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    long countByStatus(Status status);

    Optional<User> findByEmail(String email);

}