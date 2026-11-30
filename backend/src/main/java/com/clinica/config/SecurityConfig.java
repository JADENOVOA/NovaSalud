package com.clinica.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**", "/js/**", "/imagenes/**").permitAll()
                        .requestMatchers("/login", "/h2-console/**", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()

                        // Reglas API REST por rol (se admiten authorities con o sin ROLE_)
                        .requestMatchers("/api/usuarios/**").hasAnyAuthority("ADMIN", "ROLE_ADMIN")
                        .requestMatchers("/api/inventario/**", "/api/servicios/**", "/api/especialidades/**", "/api/medicos/**")
                        .hasAnyAuthority("ADMIN", "ROLE_ADMIN")
                        .requestMatchers("/api/citas/**", "/api/pacientes/**", "/api/horarios/**", "/api/seguimientos/**", "/api/reportes/**")
                        .hasAnyAuthority("ADMIN", "RECEPCIONISTA", "MEDICO", "ROLE_ADMIN", "ROLE_RECEPCIONISTA", "ROLE_MEDICO")
                        .requestMatchers("/api/**").authenticated()

                        // Reglas Thymeleaf existentes (acepta con o sin prefijo ROLE_)
                        .requestMatchers(HttpMethod.GET, "/pacientes")
                        .hasAnyAuthority("ADMIN", "RECEPCIONISTA", "MEDICO", "ROLE_ADMIN", "ROLE_RECEPCIONISTA", "ROLE_MEDICO")
                        .requestMatchers("/pacientes/**")
                        .hasAnyAuthority("ADMIN", "RECEPCIONISTA", "ROLE_ADMIN", "ROLE_RECEPCIONISTA")
                        .requestMatchers("/citas/registrar", "/citas/guardar", "/citas/cancelar/**")
                        .hasAnyAuthority("ADMIN", "RECEPCIONISTA", "ROLE_ADMIN", "ROLE_RECEPCIONISTA")
                        .requestMatchers("/citas/**").authenticated()
                        .requestMatchers("/dashboard", "/medicos/**", "/servicios/**").authenticated()
                        .requestMatchers("/reportes/**", "/seguimiento/**").authenticated()
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/dashboard", true)
                        .failureUrl("/login?error=true")
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout=true")
                        .permitAll());

        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        http.csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**", "/api/**"));
        http.headers(headers -> headers.frameOptions(frame -> frame.disable()));

        return http.build();
    }
}