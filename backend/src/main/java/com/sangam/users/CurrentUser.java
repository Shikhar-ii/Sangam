package com.sangam.users;

import com.sangam.common.ApiException;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {
    private final UserRepository users;
    public CurrentUser(UserRepository users) { this.users = users; }

    public UUID id(Authentication auth) {
        Jwt jwt = (Jwt) auth.getPrincipal();
        UUID id = users.resolveOrCreate(jwt.getSubject(), Boolean.TRUE.equals(jwt.getClaimAsBoolean("email_verified")));
        if (!users.isActive(id)) throw new ApiException(HttpStatus.FORBIDDEN, "ACCOUNT_INACTIVE", "This account is not active.");
        return id;
    }
}
