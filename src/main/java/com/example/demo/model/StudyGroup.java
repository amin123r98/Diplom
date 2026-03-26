package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList; // Добавь импорт
import java.util.List;

// src/main/java/com/example/demo/model/StudyGroup.java

@Entity
@Table(name = "study_groups")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StudyGroup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String code;

    @ManyToOne
    @JoinColumn(name = "teacher_id", nullable = false)
    private User teacher;

    @ManyToMany
    @JoinTable(
            name = "group_students",
            joinColumns = @JoinColumn(name = "group_id"),
            inverseJoinColumns = @JoinColumn(name = "student_id")
    )
    @Builder.Default // ОБЯЗАТЕЛЬНО ДОБАВЬ ЭТО, чтобы список не был null
    private List<User> students = new ArrayList<>();
}