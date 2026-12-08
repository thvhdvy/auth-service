package com.thanhnguyen.authservice.dto.response;

import com.thanhnguyen.authservice.domain.entity.Role;
import com.thanhnguyen.authservice.domain.entity.User;
import com.thanhnguyen.authservice.domain.model.UserStatus;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public record RegisterResponse(
        UUID id,
        String username,
        String email,
        UserStatus status,
        Set<String> roles,
        Instant createdAt
) {
    public static RegisterResponse from(User user) {
        Set<String> roleNames = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        return new RegisterResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getStatus(),
                roleNames,
                user.getCreatedAt()
        );
    }
}
