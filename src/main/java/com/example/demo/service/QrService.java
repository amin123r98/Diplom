package com.example.demo.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class QrService {

    // Берем секретный ключ из application.yml
    @Value("${app.qr-secret}")
    private String secret;

    // Генерация токена, который живет 15 секунд
    public String generateQrToken(Long lessonId) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));

        long nowMillis = System.currentTimeMillis();
        long expMillis = nowMillis + 15000; // +15 секунд

        return Jwts.builder()
                .subject(lessonId.toString()) // Зашиваем ID пары
                .issuedAt(new Date(nowMillis))
                .expiration(new Date(expMillis)) // Срок годности
                .signWith(key)
                .compact();
    }
}