package br.com.together.service;

import br.com.together.model.*;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Service
public class TokenLoginService {

    @Value("${senha.token.login}")
    private String stringSecreta;

    public String gerarToken(Usuaria usuaria) {
        Instant now = Instant.now();
        Instant expirationTime = now.plus(30, ChronoUnit.MINUTES);

        SecretKey key = getKey();

        return Jwts.builder()
                .setSubject(usuaria.getId())
                .claim("nome", usuaria.getNome())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(expirationTime))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String validarTokenEObterId(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();
        } catch (Exception e) {
            return null;
        }
    }

    public Date extrairDataExpiracao(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .getExpiration();
        } catch (Exception e) {
            return null;
        }
    }

    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(stringSecreta.getBytes(StandardCharsets.UTF_8));
    }
}