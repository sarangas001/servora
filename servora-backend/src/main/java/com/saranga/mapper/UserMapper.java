package com.saranga.mapper;

import com.saranga.dto.usersDto.GetUserResponseDto;
import com.saranga.dto.usersDto.UserRegisterRequestDto;
import com.saranga.dto.usersDto.UserResponseDto;
import com.saranga.entity.User;
import com.saranga.enums.Status;
import com.saranga.enums.UserRole;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class UserMapper {
    public User toUser(UserRegisterRequestDto u, String password, Status status, LocalDate created_at)
    {
        return new User(u.firstName(), u.lastName(), u.email(), password, u.phoneNumber(), toUserRole(u.role().toLowerCase()), status, toLocalDate(u.dateOfBirth()), created_at );
    }

    public User toUser(User user, GetUserResponseDto u)
    {
        user.setFirstName(u.firstName());
        user.setLastName(u.lastName());
        user.setEmail(u.email());
        user.setPhoneNumber(u.phoneNumber());
        user.setDateOfBirth(u.dateOfBirth());
        return user;
    }

    public UserResponseDto toUserResponse(User user)
    {
        return new UserResponseDto(user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(), user.getPhoneNumber(), user.getStatus());
    }

    public GetUserResponseDto toGetUserResponse(User user)
    {
        return new GetUserResponseDto(user.getId(), user.getFirstName(), user.getLastName(),user.getEmail(), user.getPhoneNumber(), user.getRole(), user.getProfileImageName(), user.getDateOfBirth(),user.getProfileImageType(), user.getProfileData(),user.getStatus());
    }

    private UserRole toUserRole(String role) {
        return switch (role) {
            case "business" -> UserRole.BUSINESS;
            case "admin" -> UserRole.ADMIN;
            default -> UserRole.CUSTOMER;
        };
    }

    private LocalDate toLocalDate(String date)
    {
        return LocalDate.parse(date);
    }
}
