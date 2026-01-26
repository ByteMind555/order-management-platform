package com.anz.retail.core.order.security;

import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class TokenValidationService {
    
    // Dummy tokens for demo
    private static final Set<String> VALID_TOKENS = Set.of(
        "order-management-platform"
    );
    
    public boolean validateToken(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        return VALID_TOKENS.contains(token);
    }
}