package com.saranga.service.impl;


import com.saranga.dto.usersDto.*;
import org.springframework.web.multipart.MultipartFile;

public interface IUserService {
    UserResponseDto createUser(UserRegisterRequestDto user);
    String login(LoginRequestDto loginUser);
    String forgetPassword(ForgetPasswordRequestDto forgetPasswordRequestDto);
    String resetPassword(ResetPasswordRequestDto resetPasswordRequestDto);
    GetUserResponseDto getUser(Integer id);
    GetUserResponseDto uploadProfileImage(Integer id, MultipartFile image);
    GetUserResponseDto updateUser(GetUserResponseDto user);
    String activeTheUser(Integer id);
    String inActiveTheUser(Integer id);
    String logoutAll();
}
