package com.saranga.controller;

import com.saranga.dto.usersDto.*;
import com.saranga.service.JWTService;
import com.saranga.service.TokenDenylist;
import com.saranga.service.impl.IUserService;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "Auth controller", description = "Managing the Authentication & Authorization APIs")
@RequestMapping("/api/auth")
public class AuthController {

    private final IUserService service;
    private final TokenDenylist tokenDenylist;

    public AuthController(IUserService service, TokenDenylist tokenDenylist) {
        this.service = service;
        this.tokenDenylist = tokenDenylist;
    }

    @PostMapping("/register")
    @Operation(summary = "Users authentication", description = "Add new users to a system")
    public ResponseEntity<UserResponseDto> register(@Valid @RequestBody UserRegisterRequestDto user)
    {
        return new ResponseEntity<>(service.createUser(user), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    @Operation(summary = "Users login", description = "Login users to a system")
    public ResponseEntity<String> login(@Valid @RequestBody LoginRequestDto login)
    {
        return new ResponseEntity<>(service.login(login), HttpStatus.ACCEPTED);
    }

    @PostMapping("/logout")
    @Operation(summary = "Users logout", description = "Logged users logout this system")
    public ResponseEntity<String> logout(@RequestAttribute(name = JWTService.CLAIMS_ATTRIBUTE, required = false)Claims claims)
    {
        if (claims != null) tokenDenylist.revoke(claims);
        return new ResponseEntity<>("logout", HttpStatus.OK);
    }

    @PostMapping("/logout-all")
    @Operation(summary = "Logout everywhere", description = "Sign the user out on all devices")
    public ResponseEntity<String> logoutAll()
    {
        return new ResponseEntity<>(service.logoutAll(), HttpStatus.OK);
    }

    @PostMapping("/forget-pass")
    @Operation(summary = "Users forget password", description = "Users who forget password changed the password")
    public ResponseEntity<String> forgetPassword(@Valid @RequestBody ForgetPasswordRequestDto forgetPasswordRequestDto)
    {
        return new ResponseEntity<>(service.forgetPassword(forgetPasswordRequestDto), HttpStatus.OK);
    }

    @PostMapping("/reset-pass")
    @Operation(summary = "Users reset password", description = "Users reset the password")
    public ResponseEntity<String> resetPassword( @Valid @RequestBody ResetPasswordRequestDto resetPasswordRequestDto)
    {
        return new ResponseEntity<>(service.resetPassword(resetPasswordRequestDto), HttpStatus.OK);
    }
}
