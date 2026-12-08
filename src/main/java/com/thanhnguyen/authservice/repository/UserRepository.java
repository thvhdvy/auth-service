package com.thanhnguyen.authservice.repository;

import com.thanhnguyen.authservice.domain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByUsernameNormalized(String usernameNormalized);

    Optional<User> findByEmailNormalized(String emailNormalized);

    boolean existsByUsernameNormalized(String usernameNormalized);

    boolean existsByEmailNormalized(String emailNormalized);

    @Query("""
            SELECT u FROM User u
            WHERE u.emailNormalized = :identifier
               OR u.usernameNormalized = :identifier
            """)
    Optional<User> findByEmailOrUsernameNormalized(@Param("identifier") String identifier);

}
