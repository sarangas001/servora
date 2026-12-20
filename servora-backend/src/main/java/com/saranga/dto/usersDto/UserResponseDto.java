package com.saranga.dto.usersDto;

import com.saranga.enums.Status;

public record UserResponseDto
        (Integer id, String firstName, String lastName, String email, String phoneNumber, Status status) {
}
