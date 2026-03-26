package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import com.example.demo.service.GroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class WebController {

    private final GroupService groupService;
    private final StudyGroupRepository groupRepository;
    private final UserRepository userRepository;
    private final LessonRepository lessonRepository;
    private final AttendanceRepository attendanceRepository;

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/default")
    public String defaultAfterLogin(Principal principal) {
        User user = userRepository.findByEmail(principal.getName()).orElseThrow();
        if (user.getRole() == Role.TEACHER) return "redirect:/teacher";
        return "redirect:/student";
    }

    // --- УЧИТЕЛЬ ---
    @GetMapping("/teacher")
    public String teacherDashboard(Model model, Principal principal) {
        User teacher = userRepository.findByEmail(principal.getName()).orElseThrow();
        List<StudyGroup> myGroups = groupRepository.findAll().stream()
                .filter(g -> g.getTeacher().getId().equals(teacher.getId()))
                .toList();
        model.addAttribute("groups", myGroups);
        model.addAttribute("user", teacher);
        return "teacher";
    }

    @PostMapping("/teacher/create-group")
    public String createGroup(@RequestParam String groupName, Principal principal) {
        User teacher = userRepository.findByEmail(principal.getName()).orElseThrow();
        groupService.createGroup(groupName, teacher);
        return "redirect:/teacher";
    }

    @GetMapping("/teacher/group/{id}")
    public String groupDetails(@PathVariable Long id, Model model) {
        StudyGroup group = groupRepository.findById(id).orElseThrow();
        List<Lesson> lessons = lessonRepository.findByStudyGroupId(id);
        model.addAttribute("group", group);
        model.addAttribute("lessons", lessons);
        return "group-details";
    }

    @PostMapping("/teacher/group/{id}/create-lesson")
    public String createLesson(@PathVariable Long id,
                               @RequestParam String startTime,
                               @RequestParam String endTime,
                               @RequestParam Integer lateThreshold) {
        StudyGroup group = groupRepository.findById(id).orElseThrow();
        Lesson lesson = Lesson.builder()
                .studyGroup(group)
                .startTime(LocalDateTime.parse(startTime))
                .endTime(LocalDateTime.parse(endTime))
                .lateThresholdMinutes(lateThreshold)
                .build();
        lessonRepository.save(lesson);
        return "redirect:/teacher/group/" + id;
    }

    // СТРАНИЦА ОТМЕТОК (ПРОВЕРЬ ЭТОТ МЕТОД)
    @GetMapping("/teacher/lesson/{lessonId}/attendance")
    public String lessonAttendance(@PathVariable Long lessonId, Model model) {
        Lesson lesson = lessonRepository.findById(lessonId).orElseThrow();
        StudyGroup group = lesson.getStudyGroup();
        List<Attendance> attendances = attendanceRepository.findByLessonId(lessonId);

        Map<Long, Attendance> attendanceMap = attendances.stream()
                .collect(Collectors.toMap(a -> a.getStudent().getId(), a -> a, (a1, a2) -> a1));

        model.addAttribute("lesson", lesson);
        model.addAttribute("group", group);
        model.addAttribute("students", group.getStudents());
        model.addAttribute("attendanceMap", attendanceMap);
        model.addAttribute("allStatuses", AttendanceStatus.values());

        return "lesson-attendance";
    }

    @PostMapping("/teacher/lesson/{lessonId}/attendance/{studentId}")
    public String updateAttendance(@PathVariable Long lessonId,
                                   @PathVariable Long studentId,
                                   @RequestParam AttendanceStatus status) {
        Lesson lesson = lessonRepository.findById(lessonId).orElseThrow();
        User student = userRepository.findById(studentId).orElseThrow();
        Attendance attendance = attendanceRepository.findByLessonIdAndStudentId(lessonId, studentId)
                .orElse(Attendance.builder().lesson(lesson).student(student).build());
        attendance.setStatus(status);
        if (attendance.getScanTime() == null) attendance.setScanTime(LocalDateTime.now());
        attendanceRepository.save(attendance);
        return "redirect:/teacher/lesson/" + lessonId + "/attendance";
    }

    @GetMapping("/teacher/lesson/{lessonId}/qr")
    public String showQrScreen(@PathVariable Long lessonId, Model model) {
        model.addAttribute("lessonId", lessonId);
        return "qr-screen";
    }

    // --- УЧЕНИК ---
    @GetMapping("/student")
    public String studentDashboard(Model model, Principal principal) {
        User student = userRepository.findByEmail(principal.getName()).orElseThrow();
        model.addAttribute("user", student);
        List<StudyGroup> myGroups = groupRepository.findByStudentsContaining(student);
        model.addAttribute("myGroups", myGroups);
        return "student";
    }

    @PostMapping("/student/join")
    public String joinGroup(@RequestParam String groupCode, Principal principal) {
        User student = userRepository.findByEmail(principal.getName()).orElseThrow();
        groupService.joinGroup(groupCode, student);
        return "redirect:/student?success";
    }
}