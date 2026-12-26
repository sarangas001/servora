package com.saranga.dto.usersDto;

public record SimpleUserDetailsDto
        (
                Integer id,
                String name,
                String profileImageName,
                String profileImageType,
                byte[] profileData
        )
{
}
