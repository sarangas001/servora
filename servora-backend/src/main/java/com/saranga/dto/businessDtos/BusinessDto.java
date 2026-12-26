package com.saranga.dto.businessDtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record BusinessDto
        (
                Integer id,
                @NotBlank String name,
                @NotBlank String description,
                @NotBlank @Email String email,
                @NotBlank String address,
                @NotBlank String phoneNumber
        )
{
}
