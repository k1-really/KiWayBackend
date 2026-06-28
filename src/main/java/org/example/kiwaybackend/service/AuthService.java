package org.example.kiwaybackend.service;


import lombok.RequiredArgsConstructor;
import org.example.kiwaybackend.dto.auth.RegisterRequestDto;
import org.example.kiwaybackend.dto.user.UserDto;
import org.example.kiwaybackend.exception.user.UserAlreadyExistsException;
import org.example.kiwaybackend.exception.auth.PasswordsDoNotMatchException;
import org.example.kiwaybackend.mapper.UserMapper;
import org.example.kiwaybackend.model.user.User;
import org.example.kiwaybackend.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserDto register(RegisterRequestDto request) {
        if (!request.getPassword().equals(request.getPasswordConfirm())) {
            throw new PasswordsDoNotMatchException("Passwords do not match");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("User already exists with email: " + request.getEmail());
        }

        User user = userMapper.toUser(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user);
        return userMapper.toUserDto(savedUser);
    }
}
