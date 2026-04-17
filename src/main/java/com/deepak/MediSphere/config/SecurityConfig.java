package com.deepak.MediSphere.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth

                // ✅ Allow register & login WITHOUT token
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/doctors/**").hasAnyRole("ADMIN", "DOCTOR")
                .requestMatchers("/api/patients/**").hasRole("RECEPTIONIST")
                .requestMatchers("/api/appointments/**").hasAnyRole("DOCTOR","RECEPTIONIST")
                .requestMatchers("/api/prescriptions/**").hasRole("DOCTOR")

                // 🔐 All other APIs require authentication
                .anyRequest().authenticated()
                
            ).addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
            

        return http.build();
    }
}