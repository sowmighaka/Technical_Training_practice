package com.example.queueless.config;

import com.example.queueless.entity.User;
import com.example.queueless.enums.UserRole;
import com.example.queueless.repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

import java.io.IOException;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public UserDetailsService userDetailsService(UserRepository userRepository) {
        return username -> {
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));

            if (!user.isActive()) {
                throw new UsernameNotFoundException("Account is disabled");
            }

            return org.springframework.security.core.userdetails.User
                    .withUsername(user.getUsername())
                    .password(user.getPassword())
                    .roles(user.getRole().name())
                    .build();
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            // ── URL authorisation rules ──────────────────────────────────────
            .authorizeHttpRequests(auth -> auth
                // Public pages
                .requestMatchers(
                    "/", "/login", "/register", "/register-organisation", "/relogin",
                    "/error/**", "/css/**", "/js/**", "/images/**",
                    "/fonts/**", "/favicon.ico"
                ).permitAll()

                // SSE endpoint — authenticated users only
                .requestMatchers("/api/sse/**").authenticated()

                // Notification API — authenticated users only
                .requestMatchers("/api/notifications/**").authenticated()

                // Super admin only
                .requestMatchers("/super-admin/**").hasRole("SUPER_ADMIN")

                // Organisation admin only
                .requestMatchers("/org/**").hasAnyRole("ORG_ADMIN", "SUPER_ADMIN")

                // Staff only
                .requestMatchers("/staff/**").hasAnyRole("STAFF", "ORG_ADMIN", "SUPER_ADMIN")

                // Customer and above
                .requestMatchers("/dashboard/**", "/queue/**", "/booking/**", "/track/**")
                    .hasAnyRole("CUSTOMER", "ORG_ADMIN", "STAFF", "SUPER_ADMIN")

                .anyRequest().authenticated()
            )

            // ── Login ────────────────────────────────────────────────────────
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .successHandler(roleBasedSuccessHandler())
                .failureUrl("/login?error=true")
                .permitAll()
            )

            // ── Logout ───────────────────────────────────────────────────────
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )

            // ── Exception handling ───────────────────────────────────────────
            .exceptionHandling(ex -> ex
                .accessDeniedPage("/error/403")
            )

            // ── Session management ───────────────────────────────────────────
            .sessionManagement(session -> session
                .maximumSessions(1)
                .expiredUrl("/login?expired=true")
            )

            // ── HTTP security headers ────────────────────────────────────────
            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
                .contentTypeOptions(ct -> {})
                .referrerPolicy(ref ->
                    ref.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                .httpStrictTransportSecurity(hsts -> hsts
                    .includeSubDomains(true)
                    .maxAgeInSeconds(31536000)
                )
            );

        return http.build();
    }

    // Redirect users to different dashboards based on their role after login
    @Bean
    public AuthenticationSuccessHandler roleBasedSuccessHandler() {
        return (HttpServletRequest request,
                HttpServletResponse response,
                Authentication authentication) -> {

            boolean isSuperAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));
            boolean isOrgAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ORG_ADMIN"));
            boolean isStaff = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_STAFF"));

            String redirectUrl;

            if (isSuperAdmin) {
                redirectUrl = "/super-admin/dashboard";
            } else if (isOrgAdmin) {
                redirectUrl = "/org/dashboard";
            } else if (isStaff) {
                redirectUrl = "/staff/counter";
            } else {
                redirectUrl = "/dashboard";
            }

            response.sendRedirect(request.getContextPath() + redirectUrl);
        };
    }
}
