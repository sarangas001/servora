package com.saranga.service;

import com.saranga.dto.UserPrincipal;
import com.saranga.dto.usersDto.*;
import com.saranga.entity.User;
import com.saranga.entity.UsersRole;
import com.saranga.enums.Status;
import com.saranga.enums.UserRole;
import com.saranga.exception.UserException;
import com.saranga.mapper.UserMapper;
import com.saranga.repo.IUserRepo;
import com.saranga.repo.IUsersRoleRepo;
import com.saranga.service.impl.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;

@Service
public class UserService implements IUserService {

    @Autowired
    private IUserRepo repo;
    @Autowired
    private IUsersRoleRepo usersRoleRepo;

    @Autowired
    private UserMapper mapper;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JWTService jwtService;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);


    @Override
    public UserResponseDto createUser(UserRegisterRequestDto user) {
        UserRole role;
        if (user.role().equalsIgnoreCase("customer"))
        {
            role = UserRole.CUSTOMER;
        }else if (user.role().equalsIgnoreCase("admin"))
        {
            role = UserRole.ADMIN;
        } else if (user.role().equalsIgnoreCase("business")) {
            role = UserRole.BUSINESS;
        }else {
            role = UserRole.EMPLOYEE;
        }
        UsersRole usersRole = usersRoleRepo.findByRole(role);
        User mapperUser = mapper.toUser(user, encoder.encode(user.password()), Status.ACTIVE, LocalDate.now(), usersRole);
        User savedUser = repo.save(mapperUser);
        return mapper.toUserResponse(savedUser);
    }

    @Override
    public String login(LoginRequestDto loginUser) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginUser.email(), loginUser.password()));

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        User user = principal.getUser();

        if (user.getStatus() == Status.INACTIVE) throw UserException.inactiveUserException("Your account is Inactive, Please request the active account");

        return jwtService.generateToken(user.getId(), user.getEmail(), user.getUsersRole().getRole());
    }

    @Override
    public String forgetPassword(ResetPasswordRequestDto resetPasswordRequestDto) {
        if (!resetPasswordRequestDto.confirmPassword().equals(resetPasswordRequestDto.newPassword())) throw UserException.passwordNotMatched("Password is not matched");
        String newHashedPassword = encoder.encode(resetPasswordRequestDto.newPassword());

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        User user = principal.getUser();
        user.setPassword(newHashedPassword);
        repo.save(user);
        return "Successfully Changed password";
    }
    @Override
    public String resetPassword(ResetPasswordRequestDto resetPasswordRequestDto) {

        String newHashedPassword = encoder.encode(resetPasswordRequestDto.newPassword());

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        User user = principal.getUser();
        user.setPassword(newHashedPassword);
        repo.save(user);
        return "Successfully Changed password";
    }

    @Override
    public GetUserResponseDto getUser(Integer id)
    {
        User user = repo.findById(id).get();
        return mapper.toGetUserResponse(user);
    }

    @Override
    public GetUserResponseDto uploadProfileImage(Integer id, MultipartFile image) {
        User user = repo.findById(id).get();
        user.setProfileImageName(image.getOriginalFilename());
        user.setProfileImageType(image.getContentType());
        try {
            user.setProfileData(image.getBytes());
        } catch (IOException e) {
            throw UserException.imageProcessingException("Image not found, Upload again");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        User savedUser = repo.save(user);
        return mapper.toGetUserResponse(savedUser);
    }

    @Override
    public GetUserResponseDto updateUser(GetUserResponseDto user) {
        User user1 = repo.findById(user.id()).get();

        User mappedUser = mapper.toUser(user1, user);

        User savedUser = repo.save(mappedUser);
        return mapper.toGetUserResponse(savedUser);
    }

    @Override
    public String activeTheUser(Integer id) {
        User user = repo.findById(id).get();
        if (user.getStatus() != Status.INACTIVE) throw UserException.allReadyActiveUserException("Your account has been already Active");
        user.setStatus(Status.ACTIVE);
        repo.save(user);
        return "Successfully, Active the account";
    }

    @Override
    public String inActiveTheUser(Integer id) {
        User user = repo.findById(id).get();
        user.setStatus(Status.INACTIVE);
        repo.save(user);
        return "Successfully, Inactive your account ";
    }

}
