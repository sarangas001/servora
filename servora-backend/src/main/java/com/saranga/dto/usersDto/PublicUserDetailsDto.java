package com.saranga.dto.usersDto;

import java.time.LocalDate;

public record PublicUserDetailsDto(
        Integer id,
        String firstName,
        String lastName,
        String email,
        String profileImageName,
        LocalDate dateOfBirth,
        String profileImageType,
        byte[] profileData
        ) {
}
