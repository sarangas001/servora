package com.saranga.dto.usersDto;

import com.saranga.enums.Status;
import com.saranga.enums.UserRole;

public record GetUserResponse(Integer id, String firstName, String lastName, String email,String phoneNumber, UserRole role, String profileImageName, String profileImageType, byte[] profileData,Status status) {
}
