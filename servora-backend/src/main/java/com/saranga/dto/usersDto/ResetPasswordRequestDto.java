package com.saranga.dto.usersDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequestDto(
        @NotBlank String currentPassword,
        @NotBlank @Size(min = 6, max = 72, message = "must be 6 to 72 characters") String newPassword,
        @NotBlank String confirmPassword) {
}
