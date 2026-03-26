package com.example.demo.repository;

import com.example.demo.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    // Проверка: отмечался ли ученик уже на этой паре
    boolean existsByLessonIdAndStudentId(Long lessonId, Long studentId);

    // Найти все отметки конкретной пары (для таблицы учителя)
    List<Attendance> findByLessonId(Long lessonId);

    // Найти отметку конкретного ученика на конкретной паре (для изменения статуса)
    Optional<Attendance> findByLessonIdAndStudentId(Long lessonId, Long studentId);
}