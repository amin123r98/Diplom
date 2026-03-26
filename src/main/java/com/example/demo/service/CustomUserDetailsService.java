package com.example.demo.service;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Мы ищем пользователя в нашей таблице users по email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден: " + email));

        // Возвращаем объект пользователя, который понятен для Spring Security
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail()) // логином будет email
                .password(user.getPassword()) // зашифрованный пароль из БД
                .roles(user.getRole().name()) // роль (TEACHER или STUDENT)
                .build();
    }
}