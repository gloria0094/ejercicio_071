package com.upiiz.ejercicio_07.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey llave;
    private final long tiempoParaExpirar;

    // La clave y la vigencia vienen de application.properties (jwt.secret y jwt.expiration-ms)
    public JwtService(@Value("${jwt.secret}") String secretBase64,
                      @Value("${jwt.expiration-ms}") long tiempoParaExpirar) {
        this.llave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretBase64));
        this.tiempoParaExpirar = tiempoParaExpirar;
    }

    // Generar el token firmado (HS256). Guardamos el username y el rol como claims
    public String generateJwtToken(String username, String rol) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(username)
                .claim("rol", rol)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + tiempoParaExpirar))
                .signWith(llave)
                .compact();
    }

    // Decodifica el token. Lanza JwtException si la firma es inválida, está manipulado o expiró
    private Claims obtenerClaims(String token) {
        return Jwts.parser()
                .verifyWith(llave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String obtenerNombreUsuario(String token) {
        return obtenerClaims(token).getSubject();
    }

    // Válido = firma correcta + no expirado + pertenece a ese usuario
    public boolean tokenValido(String username, String token) {
        try {
            Claims claims = obtenerClaims(token);
            return claims.getSubject().equals(username)
                    && claims.getExpiration().after(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
