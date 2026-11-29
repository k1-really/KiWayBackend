package org.example.kiwaybackend.model.dto.user;

import lombok.*;
import org.example.kiwaybackend.model.entity.enums.Role;

import java.time.LocalDateTime;
import java.util.Set;

@Data
public class UserDto {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private Set<Role> roles;
    private String nickname;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
