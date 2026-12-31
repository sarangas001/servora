package com.saranga.service;

import com.saranga.Utils.UserUtils;
import com.saranga.dto.PageResponseDto;
import com.saranga.dto.UserPrincipal;
import com.saranga.dto.businessDtos.BusinessStatusDto;
import com.saranga.dto.usersDto.*;
import com.saranga.entity.User;
import com.saranga.enums.Status;
import com.saranga.enums.UserRole;
import com.saranga.exception.ApiException;
import com.saranga.exception.UserException;
import com.saranga.mapper.PageResponseMapper;
import com.saranga.mapper.UserMapper;
import com.saranga.repo.IBusinessRepo;
import com.saranga.repo.IUserRepo;
import com.saranga.service.impl.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@Service
public class UserService implements IUserService {

    @Autowired
    private IUserRepo repo;

    @Autowired
    private IBusinessRepo businessRepo;

    @Autowired
    private UserMapper mapper;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JWTService jwtService;

    @Autowired
    private TokenVersionService tokenVersions;

    @Autowired
    private PageResponseMapper<SimpleUserDetailsDto> pageResponseMapper;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);


    @Override
    public UserResponseDto createUser(UserRegisterRequestDto user) {
        boolean foundUser = repo.existsByEmail(user.email());
        if (foundUser) throw new UserException(HttpStatus.CONFLICT, "An account with this email already exists");
        User mapperUser = mapper.toUser(user, encoder.encode(user.password()), Status.ACTIVE, LocalDate.now(), user.role());
        User savedUser;

        try{
            savedUser = repo.save(mapperUser);
        }catch (DataIntegrityViolationException ex)
        {
            throw new UserException(HttpStatus.CONFLICT, "An account with this email exists");
        }
        return mapper.toUserResponse(savedUser);
    }

    @Override
    public String login(LoginRequestDto loginUser) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginUser.email(), loginUser.password()));

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        User user = principal.getUser();

        if (user.getStatus() == Status.INACTIVE) throw UserException.inactiveUserException("Your account is Inactive, Please request the active account");

        return jwtService.generateToken(user.getId(), user.getEmail(), user.getUserRole(), user.getTokenVersion());
    }

    @Override
    public String forgetPassword(ForgetPasswordRequestDto forgetPasswordRequestDto) {
        User user = repo.findByEmail(forgetPasswordRequestDto.email()).orElseThrow(() -> UserException.userNotFound("User not found"));
        String newHashedPassword = encoder.encode(forgetPasswordRequestDto.newPassword());

        user.setPassword(newHashedPassword);
        saveAndSignOutEverywhere(user);
        return "Successfully Changed password";
    }

    @Override
    public String resetPassword(ResetPasswordRequestDto dto) {
        if (!dto.confirmPassword().equals(dto.newPassword())) throw UserException.passwordNotMatched("Password is not Matched");

        Integer id = UserUtils.getUser().getId();
        User user = repo.findById(id).orElseThrow(() -> UserException.userNotFound("User not found : " + id));

        if (!encoder.matches(dto.currentPassword(), user.getPassword()))
        {
            throw ApiException.badRequest("Current password is incorrect");
        }

        user.setPassword(encoder.encode(dto.newPassword()));
        saveAndSignOutEverywhere(user);
        return "Successfully Changed password";
    }

    @Override
    public GetUserResponseDto getUser(Integer id)
    {
        User user = repo.findById(id).orElseThrow(() -> UserException.userNotFound("User not found : " + id));
        return mapper.toGetUserResponse(user);
    }

    @Override
    public ProfileImageResponseDto uploadProfileImage(Integer id, MultipartFile image) {

        User user = repo.findById(id).orElseThrow(() -> UserException.userNotFound("User not found : " + id));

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

        return mapper.toProfileImageResponse(savedUser);
    }

    @Override
    public UpdateUserDetailsDto updateUser(UpdateUserDetailsDto user) {

        User user1 = repo.findById(user.id()).orElseThrow(() -> UserException.userNotFound("User not found : " + user.id()));

        User mappedUser = mapper.toUser(user1, user);

        try {
            User savedUser = repo.save(mappedUser);
        } catch (DataIntegrityViolationException e) {
            throw new UserException(HttpStatus.CONFLICT, "An account with this email already exists.");
        }

        return user;
    }

    @Override
    public String activeTheUser(Integer id) {
        User user = repo.findById(id).orElseThrow(() -> UserException.userNotFound("User not found : " + id));
        if (user.getStatus() != Status.INACTIVE) throw UserException.allReadyActiveUserException("Your account has been already Active");
        user.setStatus(Status.ACTIVE);
        repo.save(user);
        return "Successfully, Active the account";
    }

    @Override
    @Transactional
    public String inActiveTheUser(Integer id) {
        User current = UserUtils.getUser();

        if (!current.getId().equals(id) && current.getUserRole() != UserRole.ADMIN)
        {
            throw UserException.userNotFound("User not found : " + id);
        }

        User user = repo.findById(id).orElseThrow(() -> UserException.userNotFound("User not found : " + id));

        List<BusinessStatusDto> list = businessRepo.findAllByUser(user);

        if (!list.isEmpty()) list.forEach(b -> businessRepo.updateStatusById(b.id(),Status.INACTIVE));

        user.setStatus(Status.INACTIVE);
        saveAndSignOutEverywhere(user);

        return "Successfully, Inactive your account, All the business";
    }

    @Override
    public String logoutAll() {
        Integer id = UserUtils.getUser().getId();
        User user = repo.findById(id).orElseThrow(() -> UserException.userNotFound("User not found : " + id));
        saveAndSignOutEverywhere(user);
        return "Signed out on all devices";
    }

    @Override
    public PublicUserDetailsDto getDetailsUser(Integer id) {
        return repo.findOthersById(id).orElseThrow(() -> UserException.userNotFound("User not found : " + id));
    }

    @Override
    public PageResponseDto<SimpleUserDetailsDto> getUsersByNames(String name, Integer pageNo, Integer size) {
        PageRequest pageable = PageRequest.of(pageNo, size, Sort.by("id"));
        Page<SimpleUserDetailsDto> page = repo.findByName(name, pageable);
        return pageResponseMapper.toPageResponse(page.getContent(), (int) page.getTotalElements(), page.getTotalPages());
    }


    private void saveAndSignOutEverywhere(User user) {
        user.setTokenVersion(user.getTokenVersion() + 1);
        repo.save(user);                    // 1. save first
        tokenVersions.clear(user.getId());  // 2. then clear the cache
    }

}
