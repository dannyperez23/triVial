package com.dannyperez23.triVial.config;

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

    // CSRF can be off for signup because there is no logged-in user, '/error' must be open or else errors become 401/403
    // '/actuator/health' is public so tools can check the app is up without logging in.
    // Only health is opened. Other Actuator endpoints expose config and stay locked.
    // TODO: revisit CSRF when login/sessions are added
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/auth/signup"))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/signup", "/error", "/actuator/health").permitAll()
                        .anyRequest().authenticated()
                );
        return http.build();
    }
}
