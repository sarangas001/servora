package com.saranga.dto.businessDtos;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BusinessDto(
        @NotBlank Integer id,
        @NotBlank String name,
        @NotBlank String description,
        @NotBlank @Email String email,
        @NotBlank String address,
        @Size(min = 10, max = 11, message = "must be 10 numbers") @NotBlank String phoneNumber,
        @NotBlank String status
) {
}
