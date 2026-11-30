package com.example.demo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

	@Bean
	public InMemoryUserDetailsManager userDetailsService() {
		UserDetails user = User.withUsername("user")
				.password("{noop}password")
				.roles("USER")
				.build();

		UserDetails moderator = User.withUsername("moderator")
				.password("{noop}password")
				.roles("MODERATOR")
				.build();

		UserDetails analyst = User.withUsername("analyst")
				.password("{noop}password")
				.roles("ANALYST")
				.build();

		return new InMemoryUserDetailsManager(user, moderator, analyst);
	}

}
