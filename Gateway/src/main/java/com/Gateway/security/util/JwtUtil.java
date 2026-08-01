package com.Gateway.security.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.util.Date;
import java.util.List;
import java.util.function.Function;

@Component
public class JwtUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(JwtUtil.class);

    @Value("${security.jwt.secret-key}")
    private String secretKey;

    private final String issuer = "auth-service";

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes());
    }

    // Validate token more validation to be added here
    public boolean validateToken(String token) {

        Date expiration = extractExpiration(token);
        String tokenIssuer = extractIssuer(token);

        if (expiration == null || tokenIssuer == null) {
            return false;
        }

        boolean isExpired = expiration.before(new Date());
        boolean correctIssuer = issuer.equals(tokenIssuer);

        return !isExpired && correctIssuer;
    }


    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {

        try {
            final Claims claims = Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(token).getBody();
            return claimsResolver.apply(claims);
        } catch (RuntimeException ex) {
            LOGGER.error("Exception occurred : {} {}", ex, ex.getMessage());
        }
        return null;

    }

    public String extractUserId(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    @SuppressWarnings("unchecked")
    public List<String> extractRoles(String token) {
        return extractClaim(token, claim -> {

            List<?> rawRoles = claim.get("roles", List.class);

            if (rawRoles == null) {
                return java.util.Collections.emptyList();
            }

            return rawRoles.stream()
                    .map(roleObj -> {
                        if (roleObj instanceof java.util.Map) {

                            java.util.Map<?, ?> map = (java.util.Map<?, ?>) roleObj;
                            return map.containsKey("authority")
                                    ? (String) map.get("authority")
                                    : (String) map.get("role");
                        }

                        return roleObj != null ? roleObj.toString() : null;
                    })
                    .filter(roleName -> roleName != null)
                    .collect(java.util.stream.Collectors.toList());
        });
    }

    public String extractIssuer(String token) {
        return extractClaim(token, Claims::getIssuer);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

}
