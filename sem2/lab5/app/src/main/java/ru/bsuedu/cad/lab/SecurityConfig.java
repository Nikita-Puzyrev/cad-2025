package ru.bsuedu.cad.lab;

import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

@Configuration(proxyBeanMethods = false)
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    @Order(1)
    SecurityFilterChain apiSecurity(HttpSecurity http) throws Exception {
        var tokens = new CookieCsrfTokenRepository();
        tokens.setCookiePath("/api");
        return http.securityMatcher("/api", "/api/**")
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(rules -> rules.anyRequest().hasAnyRole("USER", "MODERATOR"))
                .httpBasic(Customizer.withDefaults())
                .csrf(csrf -> csrf.csrfTokenRepository(tokens))
                .build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain securityFilterChain(HttpSecurity http, LoginAuditService audit) throws Exception {
        var success = new SavedRequestAwareAuthenticationSuccessHandler();
        success.setDefaultTargetUrl("/");
        return http.authorizeHttpRequests(rules -> rules
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/login", "/css/**").permitAll()
                        .requestMatchers("/").authenticated()
                        .requestMatchers("/tasks", "/tasks/**").hasAnyRole("USER", "MODERATOR")
                        .requestMatchers("/catalog", "/catalog/**").hasRole("CATALOG")
                        .anyRequest().denyAll())
                .formLogin(login -> login.loginPage("/login").successHandler((request, response, authentication) -> {
                    audit.record(authentication.getName(), request.getRemoteAddr());
                    success.onAuthenticationSuccess(request, response, authentication);
                }))
                .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService users(AppUserRepository users) {
        return username -> users.findByUsername(username)
                .map(user -> User.withUsername(user.getUsername()).password(user.getPasswordHash())
                        .roles(user.getRole()).build())
                .orElseThrow(() -> new UsernameNotFoundException("Учётная запись не найдена"));
    }

    @Bean
    ApplicationRunner seedUsers(AppUserRepository users, PasswordEncoder encoder,
                                @Value("${lab.password.user}") String userPassword,
                                @Value("${lab.password.moderator}") String moderatorPassword,
                                @Value("${lab.password.catalog}") String catalogPassword) {
        return args -> {
            createUser(users, encoder, "user", "USER", userPassword);
            createUser(users, encoder, "moderator", "MODERATOR", moderatorPassword);
            createUser(users, encoder, "catalog", "CATALOG", catalogPassword);
        };
    }

    private static void createUser(AppUserRepository users, PasswordEncoder encoder, String username,
                                   String role, String password) {
        if (users.findByUsername(username).isEmpty()) {
            users.createIfAbsent(username, username + "@example.invalid", encoder.encode(password), role);
        }
    }
}
