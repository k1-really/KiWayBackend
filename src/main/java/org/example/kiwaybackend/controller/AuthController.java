package org.example.kiwaybackend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.kiwaybackend.mapper.UserMapper;
import org.example.kiwaybackend.model.dto.auth.LoginRequestDto;
import org.example.kiwaybackend.model.dto.auth.LoginResponseDto;
import org.example.kiwaybackend.model.dto.auth.RefreshTokenRequestDto;
import org.example.kiwaybackend.model.dto.auth.RegisterRequestDto;
import org.example.kiwaybackend.model.dto.user.UserDto;
import org.example.kiwaybackend.model.entity.user.User;
import org.example.kiwaybackend.service.AuthService;
import org.example.kiwaybackend.service.TokenBlacklistService;
import org.example.kiwaybackend.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final UserMapper userMapper;
    private final TokenBlacklistService tokenBlacklistService;

    @PostMapping("/register")
    public ResponseEntity<UserDto> register(@Valid @RequestBody RegisterRequestDto request) {
        UserDto userDto = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(userDto);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
        LoginResponseDto response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponseDto> refresh(@Valid @RequestBody RefreshTokenRequestDto request) {
        LoginResponseDto response = authService.refresh(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            tokenBlacklistService.addToBlacklist(token);
            return ResponseEntity.ok("Logged out");
        }
        return ResponseEntity.badRequest().body("Invalid authorization header");
    }

    @GetMapping("/me")
    public ResponseEntity<UserDto> getCurrentUser(Authentication authentication) {
        String email = authentication.getName();
        User user = userService.getByEmail(email);
        return ResponseEntity.ok(userMapper.toUserDto(user));
    }
}
