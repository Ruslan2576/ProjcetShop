package com.example.shopproject.config;

import com.example.shopproject.models.Role;
import org.springframework.cglib.proxy.NoOp;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password4j.BcryptPassword4jPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/goods", "/show-details-of-goods",
                        "/registration", "/create-user", "/reset-password", "/forgot-password",
                        "/css/**", "/js/**", "/uploads/**", "/images/**").permitAll()
                .requestMatchers("/admin/**").hasAuthority(Role.ADMIN.getAuthority())
                .anyRequest().authenticated()
        )
        .formLogin(form -> form
                .loginPage("/login")
                .failureUrl("/login?error")
                .successHandler((request, response, auth) -> {
                    String r = request.getParameter("redirect");
                    response.sendRedirect(r != null && !r.isBlank() ? r : "/goods");
                }).permitAll()
        )
        .logout(logout -> logout
                .logoutSuccessUrl("/goods"));

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
