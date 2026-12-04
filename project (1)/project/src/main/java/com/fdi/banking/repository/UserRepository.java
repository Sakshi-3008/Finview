package com.fdi.banking.repository;

import com.fdi.banking.model.Enums.Role;
import com.fdi.banking.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByUserId(String userId);
    Optional<User> findByUserIdAndRole(String userId, Role role);
    boolean existsByUserId(String userId);
    java.util.List<User> findByRoleAndActiveTrue(Role role);
    java.util.List<User> findByRole(Role role);
}
