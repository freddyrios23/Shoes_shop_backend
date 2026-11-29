
package com.example.Shoes_shop.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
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
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthFilter;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider =
                new DaoAuthenticationProvider(userDetailsService);

        authProvider.setPasswordEncoder(passwordEncoder());

        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {

        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .cors(Customizer.withDefaults())

            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            .authorizeHttpRequests(auth -> auth

                // Autenticación y documentación pública
                .requestMatchers("/api/v1/auth/**").permitAll()
                .requestMatchers(
                        "/swagger-ui/**",
                        "/v3/api-docs/**",
                        "/swagger-ui.html"
                ).permitAll()

                // Consultas públicas del catálogo
                .requestMatchers(
                        HttpMethod.GET,
                        "/api/v1/zapatillas/**"
                ).permitAll()

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/v1/marcas/**"
                ).permitAll()

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/v1/color/**",
                        "/api/v1/colores/**"
                ).permitAll()

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/v1/tipos/**",
                        "/api/v1/tipos_zapatillas/**"
                ).permitAll()

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/v1/material/**",
                        "/api/v1/materiales/**"
                ).permitAll()

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/v1/talla/**",
                        "/api/v1/tallass_zapatillas/**"
                ).permitAll()

                // Administración de zapatillas: solamente ADMIN
                .requestMatchers(
                        HttpMethod.POST,
                        "/api/v1/zapatillas/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                        HttpMethod.PUT,
                        "/api/v1/zapatillas/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                        HttpMethod.PATCH,
                        "/api/v1/zapatillas/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                        HttpMethod.DELETE,
                        "/api/v1/zapatillas/**"
                ).hasRole("ADMIN")

                // Registrar compras: solamente CLIENTE
                .requestMatchers(
                        HttpMethod.POST,
                        "/api/v1/compras/**"
                ).hasRole("CLIENTE")

                // Consultar boletas: ADMIN y VENDEDOR
                .requestMatchers(
                        HttpMethod.GET,
                        "/api/v1/boleta",
                        "/api/v1/boleta/**",
                        "/api/v1/boletas",
                        "/api/v1/boletas/**"
                ).hasAnyRole("ADMIN", "VENDEDOR")

                // Registrar boletas directamente: solamente ADMIN
                .requestMatchers(
                        HttpMethod.POST,
                        "/api/v1/boleta",
                        "/api/v1/boleta/**",
                        "/api/v1/boletas",
                        "/api/v1/boletas/**"
                ).hasRole("ADMIN")

                // Bloquear otros métodos de boletas no autorizados
                .requestMatchers(
                        "/api/v1/boleta/**",
                        "/api/v1/boletas/**"
                ).denyAll()

                // Comunas y regiones públicas
                .requestMatchers(
                        HttpMethod.GET,
                        "/api/v1/comunas/**",
                        "/api/v1/region/**"
                ).permitAll()

                // Métodos de envío y pago públicos
                .requestMatchers(
                        HttpMethod.GET,
                        "/api/v1/metodos_envio/**",
                        "/api/v1/metodo_pago/**"
                ).permitAll()

                // Acceso a clientes para usuarios autenticados
                .requestMatchers(
                        "/api/v1/clientes/**"
                ).hasAnyRole("ADMIN", "VENDEDOR", "CLIENTE")

                // El resto requiere autenticación
                .anyRequest().authenticated()
            )

            .authenticationProvider(authenticationProvider())

            .addFilterBefore(
                    jwtAuthFilter,
                    UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
