package com.saranga.service;


import com.saranga.dto.usersDto.*;

public interface IUserService {
    UserResponseDto createUser(UserRegisterRequestDto user);
    String login(LoginRequestDto loginUser);
    String forgetPassword(ResetPasswordRequestDto resetPasswordRequestDto);
    String resetPassword(ResetPasswordRequestDto resetPasswordRequestDto);
    GetUserResponseDto getUser(Integer id);
}
