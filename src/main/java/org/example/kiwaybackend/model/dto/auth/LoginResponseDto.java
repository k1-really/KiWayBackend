package org.example.kiwaybackend.model.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.example.kiwaybackend.model.entity.enums.Role;

import java.util.Set;

@Data
@AllArgsConstructor
public class LoginResponseDto {
    private Long id;
    private String email;
    private Set<Role> roles;
    private String accessToken;
    private String refreshToken;
    private String tokenType = "Bearer";
}
