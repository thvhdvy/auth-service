package com.thanhnguyen.authservice.security;
import com.thanhnguyen.authservice.config.JwtProperties;
import com.thanhnguyen.authservice.domain.entity.Role;
import com.thanhnguyen.authservice.domain.entity.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

//Sinh và parse Access Token với đầy đủ các claim đã thống nhất:
//jti: UUID.randomUUID().toString() (phục vụ lưu vào revoked_access_tokens khi logout)
//sub: user.getId().toString()
//roles: danh sách tên role (ví dụ ["ROLE_USER"])
//ver: user.getTokenVersion()
//iat, exp: tính theo Instant.now() và accessTokenTtlSeconds

@Service
public class JwtService {

    public static final String CLAIM_ROLES = "roles";
    public static final String CLAIM_TOKEN_VERSION = "ver";

    private final SecretKey signingKey;
    private final long accessTokenTtlSeconds;

    public JwtService(JwtProperties properties) {
        this.signingKey = Keys.hmacShaKeyFor(properties.getSecret().getBytes(StandardCharsets.UTF_8));
        this.accessTokenTtlSeconds = properties.getAccessTokenTtlSeconds();
    }

    public GeneratedAccessToken generatedAccessToken(User user)
    {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(accessTokenTtlSeconds);
        String jti = UUID.randomUUID().toString();

        List<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .sorted()
                .toList();

        String token = Jwts.builder()
                .id(jti)
                .subject(user.getId().toString())
                .claim(CLAIM_ROLES, roles)
                .claim(CLAIM_TOKEN_VERSION, user.getTokenVersion())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
        return new GeneratedAccessToken(token, jti, expiresAt, accessTokenTtlSeconds);
    }

    // Check voi secret key va lay payload
    public Claims parseAndValidate(String token) throws JwtException {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
