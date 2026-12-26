package com.saranga.dto.usersDto;

import com.saranga.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record UpdateUserDetailsDto(
        @NotNull Integer id,
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank @Email String email,
        @NotBlank String phoneNumber,
        @NotNull UserRole role,
        @NotNull LocalDate dateOfBirth) {
}
