package com.example.demo.service;

import com.example.demo.model.Role;
import com.example.demo.model.StudyGroup;
import com.example.demo.model.User;
import com.example.demo.repository.StudyGroupRepository;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Random;

@Service
@RequiredArgsConstructor
public class GroupService {
    private final StudyGroupRepository groupRepository;
    private final UserRepository userRepository;

    // Метод создания группы
    public StudyGroup createGroup(String name, User teacher) {
        String code = generateUniqueCode();
        StudyGroup group = StudyGroup.builder()
                .name(name)
                .code(code)
                .teacher(teacher)
                .build();
        return groupRepository.save(group);
    }

    // ТОТ САМЫЙ МЕТОД, КОТОРОГО НЕ ХВАТАЛО
    @Transactional
    public void joinGroup(String code, User student) {
        StudyGroup group = groupRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Группа с кодом " + code + " не найдена"));

        // Добавляем студента в список группы
        if (!group.getStudents().contains(student)) {
            group.getStudents().add(student);
            groupRepository.save(group);
        }
    }

    private String generateUniqueCode() {
        Random random = new Random();
        String code;
        do {
            code = String.format("%03d-%03d", random.nextInt(1000), random.nextInt(1000));
        } while (groupRepository.findByCode(code).isPresent());
        return code;
    }
}