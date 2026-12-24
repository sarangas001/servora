package com.saranga.dto.usersDto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.Locale;


public record UserRegisterRequestDto(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6, max = 72, message = "must be 6 to 72 characters") String password,
        @NotBlank @Pattern(regexp = "(?i)customer|business", message = "must be customer or business") String role,
        @NotBlank String phoneNumber,
        @NotNull @Past LocalDate dateOfBirth)
{
    public UserRegisterRequestDto {
        email = email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
