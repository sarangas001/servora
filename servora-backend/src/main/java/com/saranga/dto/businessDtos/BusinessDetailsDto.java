package com.saranga.dto.businessDtos;

import com.saranga.dto.usersDto.SimpleUserDetailsDto;

public record BusinessDetailsDto
        (
                Integer id,
                String name,
                String description,
                String email,
                String address,
                String phoneNumber,
                SimpleUserDetailsDto user
        )
{
    // Custom constructor for JPQL flat projection
    public BusinessDetailsDto(
            Integer id,
            String name,
            String description,
            String email,
            String address,
            String phoneNumber,
            Integer userId,
            String fullName,
            String profileImageName,
            String profileImageType,
            byte[] profileData
    ) {
        this(
                id,
                name,
                description,
                email,
                address,
                phoneNumber,
                new SimpleUserDetailsDto(userId, fullName, profileImageName, profileImageType, profileData)
        );
    }
}
