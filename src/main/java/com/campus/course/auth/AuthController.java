package com.campus.course.auth;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.campus.course.common.ApiResponse;
import com.campus.course.common.BusinessException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserMapper userMapper;
    private final PasswordHasher passwordHasher;
    private final TokenService tokenService;

    public AuthController(
            UserMapper userMapper,
            PasswordHasher passwordHasher,
            TokenService tokenService
    ) {
        this.userMapper = userMapper;
        this.passwordHasher = passwordHasher;
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        UserEntity user = userMapper.selectOne(
                Wrappers.<UserEntity>lambdaQuery()
                        .eq(UserEntity::getUsername, request.username())
                        .eq(UserEntity::getStatus, 1)
        );
        if (user == null || !passwordHasher.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException(401, "username or password is incorrect");
        }

        return ApiResponse.success(new LoginResponse(
                tokenService.issue(user.getId(), user.getRole()),
                user.getId(),
                user.getUsername(),
                user.getRole()
        ));
    }

    public record LoginRequest(
            @NotBlank(message = "username is required") String username,
            @NotBlank(message = "password is required") String password
    ) {
    }

    public record LoginResponse(String token, Long userId, String username, String role) {
    }
}
