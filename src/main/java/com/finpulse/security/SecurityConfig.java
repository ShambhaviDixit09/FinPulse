package com.finpulse.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import static org.springframework.security.config.Customizer.withDefaults;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.http.HttpStatus;
import com.finpulse.security.JwtUtil;
import com.finpulse.security.JwtAuthenticationFilter;

/**
 * Security configuration that permits anonymous access to authentication endpoints
 * (register/login) and applies reasonable defaults for other endpoints.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private final JwtUtil jwtUtil;

    public SecurityConfig(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        try {
            JwtAuthenticationFilter jwtFilter = new JwtAuthenticationFilter(jwtUtil);

            http
                // Disable CSRF for the auth API endpoints to allow JSON clients to POST without CSRF token.
                // Adjust this if you plan to use cookies/session authentication for your API clients.
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/auth/**", "/api/categories/**", "/api/budgets/**","/api/expenses/**","/api/analytics/**","/api/scheduler/**"))
            .authorizeHttpRequests(auth -> auth
                // Allow registration/login endpoints without authentication
                .requestMatchers("/api/auth/register", "/api/auth/login").permitAll()
                // everything else requires authentication
                .anyRequest().authenticated()
            )
            // Stateless session (no sessions)
            .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // Return 401 for unauthorized requests instead of redirecting to login page
            .exceptionHandling(ex -> ex.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)));

            // Add JWT filter
            http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

            return http.build();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
