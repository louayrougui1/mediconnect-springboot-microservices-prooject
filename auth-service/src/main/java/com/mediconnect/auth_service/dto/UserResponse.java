
package com.mediconnect.auth_service.dto;

import com.mediconnect.auth_service.entity.UserRole;

public record UserResponse(
        Long id,
        String name,
        String email,
        UserRole role
) {}
