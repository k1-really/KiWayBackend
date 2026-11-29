package org.example.kiwaybackend.service;

import lombok.RequiredArgsConstructor;
import org.example.kiwaybackend.exception.auth.InvalidEmailException;
import org.example.kiwaybackend.exception.user.UserNotFoundException;
import org.example.kiwaybackend.model.entity.user.User;
import org.example.kiwaybackend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public User getById(Long id) {

        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User with this id not found"))  ;
    }

    @Transactional(readOnly = true)
    public User getByEmail(String email){
        if (email == null || email.isEmpty() ) {
            throw new InvalidEmailException("Invalid email!");
        }
        return userRepository.findByEmail(email).orElseThrow(() -> new UserNotFoundException("User with this email not found"));
    }
}
