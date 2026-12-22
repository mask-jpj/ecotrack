package com.ecotrack.repository;

import com.ecotrack.model.entity.*;
import com.ecotrack.model.enums.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.*;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    List<User> findByRoleAndEnabledTrue(Role role);
    List<User> findAllByOrderByRoleAscUsernameAsc();
}
