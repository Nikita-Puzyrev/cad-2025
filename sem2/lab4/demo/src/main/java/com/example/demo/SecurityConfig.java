package com.example.demo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Включает работу аннотаций @PreAuthorize
public class SecurityConfig {

    // Настройка учетных записей пользователей в памяти
    @Bean
    public InMemoryUserDetailsManager userDetailsService() {
        // Обычный пользователь (USER)
        UserDetails user = User.withUsername("user")
                .password("{noop}password")
                .roles("USER")
                .build();

        // Модератор (MODERATOR)
        UserDetails moderator = User.withUsername("moderator")
                .password("{noop}password")
                .roles("MODERATOR")
                .build();

        // ДОП. ЗАДАНИЕ: Дополнительная роль Администратора (ADMIN)
        UserDetails admin = User.withUsername("admin")
                .password("{noop}password")
                .roles("ADMIN")
                .build();

        return new InMemoryUserDetailsManager(user, moderator, admin);
    }

    // Настройка цепочки фильтров безопасности (форма логина по умолчанию)
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .anyRequest().authenticated() // Все запросы требуют авторизации
            )
            .formLogin(Customizer.withDefaults()) // Стандартная форма логина Spring Security
            .logout(Customizer.withDefaults());

        return http.build();
    }
}