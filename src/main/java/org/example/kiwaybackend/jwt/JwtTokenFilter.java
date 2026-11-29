package org.example.kiwaybackend.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.example.kiwaybackend.exception.auth.TokenBlacklistedException;
import org.example.kiwaybackend.service.TokenBlacklistService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;

@RequiredArgsConstructor
public class JwtTokenFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final TokenBlacklistService tokenBlacklistService;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String bearerToken = request.getHeader("Authorization");
        String token = null;

        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            token = bearerToken.substring(7);
        }

        if (token != null) {
            try {
                // Проверка чёрного списка
                if (tokenBlacklistService.isTokenBlacklisted(token)) {
                    throw new TokenBlacklistedException("Token is blacklisted");
                }

                // Валидация токена
                jwtTokenProvider.validateToken(token);

                // Установка аутентификации
                Authentication auth = jwtTokenProvider.getAuthentication(token);
                SecurityContextHolder.getContext().setAuthentication(auth);

            } catch (RuntimeException e) {
                // Возвращаем JSON-ответ с ошибкой
                response.setStatus(HttpStatus.UNAUTHORIZED.value());
                response.setContentType("application/json");
                objectMapper.writeValue(response.getWriter(),
                        Map.of("error", e.getMessage()));
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}
