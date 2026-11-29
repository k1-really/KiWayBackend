package org.example.kiwaybackend.jwt;

import io.jsonwebtoken.Claims;

import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.example.kiwaybackend.model.dto.auth.LoginResponseDto;
import org.example.kiwaybackend.exception.auth.TokenExpiredException;
import org.example.kiwaybackend.exception.auth.TokenRefreshException;
import org.example.kiwaybackend.model.entity.enums.Role;
import org.example.kiwaybackend.model.entity.user.User;
import org.example.kiwaybackend.service.UserService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Set;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class JwtTokenProvider {

    private final JwtProperties jwtProperties;
    private Key key;
    private final UserDetailsService userDetailsService;
    private final UserService userService;

    @PostConstruct
    public void init() {
        jwtProperties.validateSecret();
        this.key = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String createAccessToken(Long userId, String email, Set<Role> roles) {
        Instant validity = Instant.now().plus(jwtProperties.getAccess(), ChronoUnit.HOURS);
        return Jwts.builder()
                .claim("id", userId)
                .claim("roles", roles.stream().map(Enum::name).collect(Collectors.toList()))
                .setSubject(email)
                .setExpiration(Date.from(validity))
                .signWith(key)
                .setIssuedAt(new Date())
                .compact();
    }

    public String createRefreshToken(Long userId, String email) {
        Instant validity = Instant.now().plus(jwtProperties.getRefresh(), ChronoUnit.DAYS);
        return Jwts.builder()
                .claim("id", userId)
                .setSubject(email)
                .setExpiration(Date.from(validity))
                .signWith(key)
                .compact();
    }

    public LoginResponseDto refreshUserToken(String refreshToken) {
        if (!validateToken(refreshToken)) {
            throw new TokenRefreshException("Invalid refresh token");
        }
        Long userId = Long.valueOf(getUserIdFromToken(refreshToken));
        User user = userService.getById(userId);

        String newAccessToken = createAccessToken(userId, user.getEmail(), user.getRoles());
        String newRefreshToken = createRefreshToken(userId, user.getEmail());

        return new LoginResponseDto(
                userId,
                user.getEmail(),
                user.getRoles(),
                newAccessToken,
                newRefreshToken,
                "Bearer"
        );
    }

    public boolean validateToken(String token) {
        try {
            Jws<Claims> claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
            return !claims.getBody().getExpiration().before(new Date());
        } catch (Exception e) {
            throw new TokenExpiredException("Token is invalid or expired");
        }
    }

    public String getEmailFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public String getUserIdFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .get("id")
                .toString();
    }

    public Authentication getAuthentication(String token) {
        String email = getEmailFromToken(token);
        UserDetails userDetails = userDetailsService.loadUserByUsername(email);
        return new UsernamePasswordAuthenticationToken(userDetails, "", userDetails.getAuthorities());
    }

    public Date getExpirationDate(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getExpiration();
    }
}
