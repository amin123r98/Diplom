package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Отключаем для разработки
                .authorizeHttpRequests(auth -> auth
                        // Разрешаем статику и основные страницы
                        .requestMatchers("/", "/register/**", "/login/**", "/error", "/css/**", "/js/**").permitAll()
                        // Разрешаем API для всех авторизованных (и учителей, и учеников)
                        .requestMatchers("/api/qr/**").authenticated()
                        // Строгие правила для кабинетов
                        .requestMatchers("/teacher/**").hasAnyAuthority("ROLE_TEACHER")
                        .requestMatchers("/student/**").hasAnyAuthority("ROLE_STUDENT")
                        .anyRequest().authenticated()
                )
                .formLogin(login -> login
                        .loginPage("/login")
                        .defaultSuccessUrl("/default", true)
                        .permitAll()
                )
                .logout(logout -> logout.logoutSuccessUrl("/").permitAll());

        return http.build();
    }
}