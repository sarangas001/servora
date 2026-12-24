package com.saranga.dto.usersDto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.Locale;

public record LoginRequestDto(
        @NotBlank @Email String email,
        @NotBlank String password) {
    public LoginRequestDto {
        email = email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
