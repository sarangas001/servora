package com.saranga.service;

import com.saranga.dto.UserPrincipal;
import com.saranga.dto.usersDto.LoginRequestDto;
import com.saranga.dto.usersDto.ResetPasswordRequestDto;
import com.saranga.dto.usersDto.UserRegisterRequestDto;
import com.saranga.dto.usersDto.UserResponseDto;
import com.saranga.entity.User;
import com.saranga.enums.Status;
import com.saranga.exception.UserException;
import com.saranga.mapper.UserMapper;
import com.saranga.repo.IUserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class UserService implements IUserService{
    @Autowired
    private IUserRepo repo;

    @Autowired
    private UserMapper mapper;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JWTService jwtService;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);


    @Override
    public UserResponseDto createUser(UserRegisterRequestDto user) {
        User mapperUser = mapper.toUser(user, encoder.encode(user.password()), null, Status.ACTIVE, LocalDate.now());
        User savedUser = repo.save(mapperUser);
        return mapper.toUserResponse(savedUser);
    }

    @Override
    public String login(LoginRequestDto loginUser) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginUser.email(), loginUser.password()));

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        User user = principal.getUser();
        return jwtService.generateToken(user.getId(), user.getEmail(), user.getRole());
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
}
