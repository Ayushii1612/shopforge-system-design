package com.shop.user.infrastructure;

public record AuthResponse(String accessToken, String tokenType, String email, String role, String userId) {
}
