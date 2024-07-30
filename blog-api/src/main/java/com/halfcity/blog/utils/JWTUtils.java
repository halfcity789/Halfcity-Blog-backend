package com.halfcity.blog.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class JWTUtils {

    // private static final SecretKey jwtSecret = Jwts.SIG.HS256.key().build();
    private static final String jwtSecret = "P@assWord123456!";

    public static final Long jwtExpiration = 86400000L; // 24 * 60 * 60 * 1000 1天

    private static SecretKey getSigningKey() {
        byte[] keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public static String generateToken(Long userId, Integer isAdmin) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("isAdmin", isAdmin);

        JwtBuilder jwtBuilder = Jwts.builder()
                .id("loginToken")
                .issuer("halfcity")
                .claims(claims)
                .subject(userId.toString())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSigningKey());

        return jwtBuilder.compact();
    }

    public static boolean checkToken(String token) {
        try {
            Jwt<?, ?> parse = Jwts.parser().verifyWith(getSigningKey()).build().parse(token);
            // 有数据则为true 即验证通过
            return parse.getPayload() != null;
        } catch (ExpiredJwtException | UnsupportedJwtException e) {
            return false;
        } catch (Exception e) {
            log.info("JWT异常", e);
            return false;
        }
    }
}
