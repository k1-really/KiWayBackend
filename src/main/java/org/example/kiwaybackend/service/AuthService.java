package org.example.kiwaybackend.service;

import lombok.RequiredArgsConstructor;
import org.example.kiwaybackend.model.dto.auth.LoginRequestDto;
import org.example.kiwaybackend.model.dto.auth.LoginResponseDto;
import org.example.kiwaybackend.model.dto.auth.RefreshTokenRequestDto;
import org.example.kiwaybackend.model.dto.auth.RegisterRequestDto;
import org.example.kiwaybackend.model.dto.user.UserDto;
import org.example.kiwaybackend.exception.auth.InvalidCredentialsException;
import org.example.kiwaybackend.exception.user.UserAlreadyExistsException;
import org.example.kiwaybackend.exception.auth.PasswordsDoNotMatchException;
import org.example.kiwaybackend.jwt.JwtTokenProvider;
import org.example.kiwaybackend.mapper.UserMapper;
import org.example.kiwaybackend.model.entity.enums.Role;
import org.example.kiwaybackend.model.entity.user.User;
import org.example.kiwaybackend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public UserDto register(RegisterRequestDto request) {
        if (!request.getPassword().equals(request.getPasswordConfirm())) {
            throw new PasswordsDoNotMatchException("Passwords do not match");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("User already exists with email: " + request.getEmail());
        }

        if (userRepository.existsByNickname(request.getNickname())) {
            throw new UserAlreadyExistsException("User already exists with nickname: " + request.getNickname());
        }

        User user = userMapper.toUser(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRoles(Set.of(Role.USER)); // По умолчанию USER

        User savedUser = userRepository.save(user);
        return userMapper.toUserDto(savedUser);
    }

    public LoginResponseDto login(LoginRequestDto request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        String accessToken = jwtTokenProvider.createAccessToken(user.getId(), user.getEmail(), user.getRoles());
        String refreshToken = jwtTokenProvider.createRefreshToken(user.getId(), user.getEmail());

        return new LoginResponseDto(
                user.getId(),
                user.getEmail(),
                user.getRoles(),
                accessToken,
                refreshToken,
                "Bearer"
        );
    }

    public LoginResponseDto refresh(RefreshTokenRequestDto request) {
        return jwtTokenProvider.refreshUserToken(request.getRefreshToken());
    }
}
