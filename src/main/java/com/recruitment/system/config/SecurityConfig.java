package com.recruitment.system.config;

import com.recruitment.system.security.JwtRequestFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Enables method-level security like @PreAuthorize
public class SecurityConfig {

    @Autowired
    private JwtRequestFilter jwtRequestFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Disable CSRF for stateless APIs
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints
                        .requestMatchers("/signup", "/login").permitAll()

                        // Admin-only endpoints
                        .requestMatchers(HttpMethod.POST, "/admin/job").hasAuthority("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/admin/job/{job_id}").hasAuthority("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/admin/applicants").hasAuthority("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/admin/applicant/{applicant_id}").hasAuthority("ADMIN")

                        // Applicant-only endpoints
                        .requestMatchers(HttpMethod.POST, "/uploadResume").hasAuthority("APPLICANT")
                        .requestMatchers(HttpMethod.GET, "/jobs/apply").hasAuthority("APPLICANT")

                        // Authenticated (both roles) endpoints
                        .requestMatchers(HttpMethod.GET, "/jobs").authenticated()

                        // Deny all others by default if not specified (or use .anyRequest().authenticated())
                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS) // Use stateless sessions for JWT
                );

        // Add our custom JWT filter before the standard auth filter
        http.addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}