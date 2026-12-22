package com.ecotrack.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(a -> a
                        .requestMatchers("/", "/css/**", "/js/**", "/login", "/register", "/guidance", "/error").permitAll()
                        .requestMatchers("/citizen/**").hasRole("CITIZEN")
                        .requestMatchers("/crew/**").hasRole("COLLECTION_CREW")
                        .requestMatchers("/admin/**").hasRole("ADMINISTRATOR")
                        .requestMatchers("/facility/**").hasRole("FACILITY_OPERATOR")
                        .requestMatchers("/supervisor/**").hasAnyRole("SUPERVISOR", "ADMINISTRATOR")
                        .requestMatchers("/regulator/**").hasAnyRole("REGULATOR", "ADMINISTRATOR")
                        .requestMatchers("/reports/**").hasAnyRole("ADMINISTRATOR", "SUPERVISOR", "REGULATOR")
                        .anyRequest().authenticated())
                .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/dashboard", true).permitAll())
                .logout(l -> l.logoutSuccessUrl("/login?logout").permitAll());
        return http.build();
    }
}
