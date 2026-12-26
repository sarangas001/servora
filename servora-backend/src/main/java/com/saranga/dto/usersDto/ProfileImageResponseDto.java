package com.saranga.dto.usersDto;

public record ProfileImageResponseDto
        (String profileImageName, String profileImageType, byte[] profileData)
{
}
