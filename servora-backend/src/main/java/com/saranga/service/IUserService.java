package com.saranga.service;


import com.saranga.dto.usersDto.LoginRequestDto;
import com.saranga.dto.usersDto.ResetPasswordRequestDto;
import com.saranga.dto.usersDto.UserRegisterRequestDto;
import com.saranga.dto.usersDto.UserResponseDto;

public interface IUserService {
    UserResponseDto createUser(UserRegisterRequestDto user);
    String login(LoginRequestDto loginUser);
    String forgetPassword(ResetPasswordRequestDto resetPasswordRequestDto);
    String resetPassword(ResetPasswordRequestDto resetPasswordRequestDto);
}
