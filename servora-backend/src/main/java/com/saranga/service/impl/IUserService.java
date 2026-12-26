package com.saranga.service.impl;


import com.saranga.dto.PageResponseDto;
import com.saranga.dto.usersDto.*;
import org.springframework.web.multipart.MultipartFile;

public interface IUserService {
    UserResponseDto createUser(UserRegisterRequestDto user);
    String login(LoginRequestDto loginUser);
    String forgetPassword(ForgetPasswordRequestDto forgetPasswordRequestDto);
    String resetPassword(ResetPasswordRequestDto resetPasswordRequestDto);
    GetUserResponseDto getUser(Integer id);
    ProfileImageResponseDto uploadProfileImage(Integer id, MultipartFile image);
    UpdateUserDetailsDto updateUser(UpdateUserDetailsDto user);
    String activeTheUser(Integer id);
    String inActiveTheUser(Integer id);
    String logoutAll();
    PublicUserDetailsDto getDetailsUser(Integer id);
    PageResponseDto<SimpleUserDetailsDto> getUsersByNames(String name, Integer pageNo, Integer size);
}
