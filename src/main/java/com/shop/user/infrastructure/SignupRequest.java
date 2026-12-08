package com.shop.user.infrastructure;

import com.shop.user.domain.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SignupRequest(
        @Email @NotBlank String email,
        @NotBlank String password,
        @NotNull UserRole role
) {
}
