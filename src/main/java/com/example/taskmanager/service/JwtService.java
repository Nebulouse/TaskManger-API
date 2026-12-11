
    package com.example.taskmanager.service;

    import io.jsonwebtoken.JwtException;
    import io.jsonwebtoken.Jwts;
    import io.jsonwebtoken.io.Decoders;
    import io.jsonwebtoken.security.Keys;
    import org.slf4j.Logger;
    import org.slf4j.LoggerFactory;
    import org.springframework.beans.factory.annotation.Value;
    import org.springframework.stereotype.Service;

    import javax.crypto.SecretKey;
    import java.util.Date;

    @Service
    public class JwtService {

        private static final Logger log = LoggerFactory.getLogger(JwtService.class);
        private final SecretKey secretKey;
        private final long expiration;

        public JwtService(
                @Value("${jwt.secret}") String secret,
                @Value("${jwt.expiration}") long expiration) {

            this.secretKey = Keys.hmacShaKeyFor(
                    Decoders.BASE64.decode(secret)
            );

            this.expiration = expiration;
        }

        public String gerarToken(String username){

            Date agora = new Date();
            Date expiracao = new Date(agora.getTime() + expiration);

            return Jwts.builder()
                    .subject(username)
                    .issuedAt(agora)
                    .expiration(expiracao)
                    .signWith(secretKey)
                    .compact();
        }

        public String extrairUsername(String token){

        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
        }

        public boolean tokenValido(String token, String username){

            try {
                String usernameToken = extrairUsername(token);

                return java.util.Objects.equals(usernameToken, username);

            }catch (JwtException | IllegalArgumentException e) {
                log.warn("Token JWT inválido: {}", e.getMessage()); ;
            }
            return false;
        }
    }

