package ru.bsuedu.cad.lab;

import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(rules -> rules
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/login", "/css/**").permitAll()
                        .requestMatchers("/").authenticated()
                        .requestMatchers("/tasks", "/tasks/**").hasAnyRole("USER", "MODERATOR")
                        .requestMatchers("/catalog", "/catalog/**").hasRole("CATALOG")
                        .anyRequest().denyAll())
                .formLogin(login -> login.loginPage("/login").defaultSuccessUrl("/"))
                .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    InMemoryUserDetailsManager users(PasswordEncoder encoder,
                                     @Value("${lab.password.user}") String userPassword,
                                     @Value("${lab.password.moderator}") String moderatorPassword,
                                     @Value("${lab.password.catalog}") String catalogPassword) {
        return new InMemoryUserDetailsManager(
                User.withUsername("user").password(encoder.encode(userPassword)).roles("USER").build(),
                User.withUsername("moderator").password(encoder.encode(moderatorPassword)).roles("MODERATOR").build(),
                User.withUsername("catalog").password(encoder.encode(catalogPassword)).roles("CATALOG").build());
    }
}
