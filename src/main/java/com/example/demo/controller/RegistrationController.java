package com.example.demo.controller;

import com.example.demo.model.Role;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class RegistrationController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // 1. Показываем форму регистрации. Роль передается в URL: /register?role=TEACHER
    @GetMapping("/register")
    public String registrationPage(@RequestParam Role role, Model model) {
        model.addAttribute("role", role);
        return "register";
    }

    // 2. Обработка данных формы
    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user) {
        // Шифруем пароль перед сохранением
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);
        return "redirect:/login?success";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }
}