package com.saranga.service;


import com.saranga.dto.usersDto.*;
import org.springframework.web.multipart.MultipartFile;

public interface IUserService {
    UserResponseDto createUser(UserRegisterRequestDto user);
    String login(LoginRequestDto loginUser);
    String forgetPassword(ResetPasswordRequestDto resetPasswordRequestDto);
    String resetPassword(ResetPasswordRequestDto resetPasswordRequestDto);
    GetUserResponseDto getUser(Integer id);
    GetUserResponseDto uploadProfileImage(Integer id, MultipartFile image);
    GetUserResponseDto updateUser(GetUserResponseDto user, MultipartFile image);
    String activeTheUser(Integer id);
    String inActiveTheUser(Integer id);
}
