package com.portfolio.usermanagement.repository;

import com.portfolio.usermanagement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByUserEmail(String userEmail);

    Optional<User> findByUserPhone(String userPhone);

    boolean existsByUserEmail(String userEmail);

    boolean existsByUserPhone(String userPhone);
}
