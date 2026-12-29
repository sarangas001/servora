package com.saranga.dto.usersDto;


public record PublicUserDetailsDto(
        Integer id,
        String firstName,
        String lastName,
        String profileImageName,
        String profileImageType,
        byte[] profileData
        ) {
}
