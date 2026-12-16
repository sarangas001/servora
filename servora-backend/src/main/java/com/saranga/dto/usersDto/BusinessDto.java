package com.saranga.dto.usersDto;


import com.saranga.enums.Status;

public record BusinessDto(
        String name, String description, String email, String address,
        String phoneNumber, Status status
) {
}
