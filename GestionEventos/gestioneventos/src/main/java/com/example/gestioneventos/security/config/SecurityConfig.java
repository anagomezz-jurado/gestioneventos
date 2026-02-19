package com.example.gestioneventos.security.config;

import com.example.gestioneventos.security.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

        private final CustomUserDetailsService userDetailsService;

        // FILTRO DE SEGURIDAD
        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

                http
                                .csrf(csrf -> csrf.disable())

                                .authorizeHttpRequests(auth -> auth
                                                // Rutas públicas
                                                .requestMatchers("/", "/login", "/signup", "/css/**", "/js/**",
                                                                "/images/**")
                                                .permitAll()

                                                // Solo ADMIN
                                                .requestMatchers("/eventos/nuevo", "/eventos/editar/**",
                                                                "/eventos/eliminar/**", "/usuarios/**")
                                                .hasAuthority("ADMIN")

                                                // ADMIN y USUARIO
                                                .requestMatchers("/eventos/**", "/inscripciones/**")
                                                .hasAnyAuthority("ADMIN", "USUARIO")

                                                // Todo lo demás requiere login
                                                .anyRequest()
                                                .authenticated())

                                // LOGIN PERSONALIZADO
                                .formLogin(form -> form
                                                .loginPage("/login")
                                                .loginProcessingUrl("/login")
                                                .defaultSuccessUrl("/eventos", true)
                                                .failureUrl("/login?error=true")
                                                .permitAll())

                                // LOGOUT
                                .logout(logout -> logout
                                                .logoutSuccessUrl("/login?logout=true")
                                                .permitAll());

                return http.build();
        }

        // ENCRIPTADOR DE CONTRASEÑA
        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        // AUTHENTICATION MANAGER
        @Bean
        public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
                return config.getAuthenticationManager();
        }

        // AUTHENTICATION PROVIDER
        @Bean
        public DaoAuthenticationProvider authenticationProvider() {
                DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
                authProvider.setUserDetailsService(userDetailsService);
                authProvider.setPasswordEncoder(passwordEncoder());
                return authProvider;
        }
}
