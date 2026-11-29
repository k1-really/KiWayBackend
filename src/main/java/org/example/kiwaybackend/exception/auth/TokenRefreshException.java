package org.example.kiwaybackend.exception.auth;

import org.example.kiwaybackend.service.TokenBlacklistService;

public class TokenRefreshException extends RuntimeException{
    public TokenRefreshException(String message){
        super(message);
    }
}
