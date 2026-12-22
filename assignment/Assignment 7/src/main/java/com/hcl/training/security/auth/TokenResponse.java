package com.hcl.training.security.auth;

public record TokenResponse(String accessToken, String tokenType, long expiresInSeconds) {
}
