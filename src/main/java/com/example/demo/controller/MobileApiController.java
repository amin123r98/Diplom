package com.example.demo.controller;

import com.example.demo.model.StudyGroup;
import com.example.demo.model.User;
import com.example.demo.repository.StudyGroupRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.AttendanceService;
import com.example.demo.service.GroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mobile") // ВОТ ЭТОТ ПУТЬ ИСКАЛА МОБИЛКА
@RequiredArgsConstructor
public class MobileApiController {

    private final GroupService groupService;
    private final StudyGroupRepository groupRepository;
    private final UserRepository userRepository;
    private final AttendanceService attendanceService;

    // 1. Получить список групп ученика для мобилки
    @GetMapping("/groups")
    public List<Map<String, Object>> getMyGroups(Principal principal) {
        User student = userRepository.findByEmail(principal.getName()).orElseThrow();
        List<StudyGroup> groups = groupRepository.findByStudentsContaining(student);

        return groups.stream().map(g -> Map.of(
                "id", (Object)g.getId(),
                "name", (Object)g.getName(),
                "teacher", (Object)(g.getTeacher().getLastName() + " " + g.getTeacher().getFirstName())
        )).toList();
    }

    // 2. Вступить в группу (тот самый метод, который выдал 404)
    @PostMapping("/join")
    public ResponseEntity<String> joinGroup(@RequestParam String code, Principal principal) {
        User student = userRepository.findByEmail(principal.getName()).orElseThrow();
        try {
            groupService.joinGroup(code, student);
            return ResponseEntity.ok("Вы успешно вступили в группу");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка: " + e.getMessage());
        }
    }

    // 3. Сканирование QR-кода
    @PostMapping("/scan")
    public ResponseEntity<String> scanQr(@RequestParam String token, Principal principal) {
        User student = userRepository.findByEmail(principal.getName()).orElseThrow();
        String result = attendanceService.processScan(token, student);

        if (result.contains("Ошибка")) {
            return ResponseEntity.badRequest().body(result);
        }
        return ResponseEntity.ok(result);
    }
}