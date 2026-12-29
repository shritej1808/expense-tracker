package com.shritej.expensetracker.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() { return PasswordEncoderFactories.createDelegatingPasswordEncoder(); }

    @Bean
    UserDetailsService users(@Value("${app.auth.username}") String u, @Value("${app.auth.password}") String p, PasswordEncoder enc) {
        if (p.isBlank()) throw new IllegalStateException("APP_PASSWORD must be set");
        return new InMemoryUserDetailsManager(User.withUsername(u).password(enc.encode(p)).roles("OWNER").build());
    }

    @Bean
    SecurityFilterChain chain(HttpSecurity http, @Value("${app.ingest-token}") String ingestToken) throws Exception {
        http.csrf(c -> c.disable())
            .authorizeHttpRequests(a -> a.requestMatchers("/actuator/health").permitAll().anyRequest().authenticated())
            .httpBasic(Customizer.withDefaults())
            .addFilterBefore(new IngestTokenFilter(ingestToken), BasicAuthenticationFilter.class);
        return http.build();
    }

    static class IngestTokenFilter extends OncePerRequestFilter {
        private final String token;
        IngestTokenFilter(String token) { this.token = token; }

        @Override
        protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws ServletException, IOException {
            String h = req.getHeader("X-Ingest-Token");
            if (!token.isBlank() && token.equals(h) && req.getRequestURI().equals("/api/ingest/alert")) {
                SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                        "ingest", null, List.of(new SimpleGrantedAuthority("ROLE_INGEST"))));
            }
            chain.doFilter(req, res);
        }
    }
}
