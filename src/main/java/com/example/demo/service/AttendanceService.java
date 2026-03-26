package com.example.demo.service;

import com.example.demo.model.Attendance;
import com.example.demo.model.AttendanceStatus;
import com.example.demo.model.Lesson;
import com.example.demo.model.User;
import com.example.demo.repository.AttendanceRepository;
import com.example.demo.repository.LessonRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final LessonRepository lessonRepository;

    // Берем секретный ключ для расшифровки QR-кода из application.yml
    @Value("${app.qr-secret:MySuperSecretKeyForQRCodeGeneration1234567890}")
    private String secret;

    public String processScan(String token, User student) {
        try {
            // 1. Создаем ключ
            SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));

            // 2. Расшифровываем токен. Если прошло 15 секунд — библиотека выкинет ошибку сама!
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            // 3. Достаем ID пары
            Long lessonId = Long.parseLong(claims.getSubject());
            Lesson lesson = lessonRepository.findById(lessonId)
                    .orElseThrow(() -> new RuntimeException("Пара не найдена"));

            // 4. Защита от чужаков: проверяем, состоит ли студент в группе
            if (!lesson.getStudyGroup().getStudents().contains(student)) {
                return "Ошибка: Вы не состоите в группе " + lesson.getStudyGroup().getName();
            }

            // 5. Защита от повторного сканирования
            if (attendanceRepository.existsByLessonIdAndStudentId(lessonId, student.getId())) {
                return "Ошибка: Вы уже отмечались на этой паре!";
            }

            // 6. Проверяем время (Опоздал или Пришел вовремя)
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime thresholdTime = lesson.getStartTime().plusMinutes(lesson.getLateThresholdMinutes());

            AttendanceStatus status = now.isAfter(thresholdTime) ? AttendanceStatus.LATE : AttendanceStatus.PRESENT;

            // 7. Сохраняем отметку в базу
            Attendance attendance = Attendance.builder()
                    .lesson(lesson)
                    .student(student)
                    .status(status)
                    .scanTime(now)
                    .build();
            attendanceRepository.save(attendance);

            return status == AttendanceStatus.PRESENT
                    ? "Успешно! Вы пришли вовремя."
                    : "Отмечено. Статус: Опоздал.";

        } catch (Exception e) {
            // Если токен просрочен (прошло больше 15 сек) или подделан
            return "Ошибка сканирования. QR-код устарел (прошло 15 секунд). Отсканируйте новый!";
        }
    }
}