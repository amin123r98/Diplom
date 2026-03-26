package com.example.demo.repository;

import com.example.demo.model.StudyGroup;
import com.example.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudyGroupRepository extends JpaRepository<StudyGroup, Long> {
    Optional<StudyGroup> findByCode(String code);

    // Добавь этот метод: найти группы, где в списке студентов есть этот конкретный юзер
    List<StudyGroup> findByStudentsContaining(User student);
}