package com.saranga.mapper;

import com.saranga.dto.usersDto.*;
import com.saranga.entity.User;
import com.saranga.enums.Status;
import com.saranga.enums.UserRole;
import org.springframework.stereotype.Component;

import javax.print.DocFlavor;
import java.time.LocalDate;
import java.util.Locale;

@Component
public class UserMapper {
    public User toUser(UserRegisterRequestDto u, String password, Status status, LocalDate created_at, String userRole)
    {
        return new User(u.firstName(), u.lastName(), u.email(), password, u.phoneNumber(), toUserRole(userRole), status, u.dateOfBirth(), created_at );
    }

    public User toUser(User user, UpdateUserDetailsDto u)
    {
        user.setFirstName(u.firstName());
        user.setLastName(u.lastName());
        user.setEmail(u.email() == null ? null : u.email().trim().toLowerCase(Locale.ROOT));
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
        return new GetUserResponseDto(user.getId(), user.getFirstName(), user.getLastName(),user.getEmail(), user.getPhoneNumber(), user.getUserRole(), user.getProfileImageName(), user.getDateOfBirth(),user.getProfileImageType(), user.getProfileData(),user.getStatus());
    }

    public ProfileImageResponseDto toProfileImageResponse(User user)
    {
        return new ProfileImageResponseDto(user.getProfileImageName(),user.getProfileImageType(), user.getProfileData());
    }

    private UserRole toUserRole(String role)
    {
        role = role.toLowerCase();
        return switch (role) {
            case "business" -> UserRole.BUSINESS;
            default -> UserRole.CUSTOMER;
        };
    }
}
