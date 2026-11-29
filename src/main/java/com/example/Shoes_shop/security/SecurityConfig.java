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
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Rutas públicas: Autenticación, Documentación Swagger y OpenAPI
                .requestMatchers("/api/v1/auth/**").permitAll()
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()

                // Consultas de catálogo públicas
                .requestMatchers(HttpMethod.GET, "/api/v1/zapatillas/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/marcas/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/color/**", "/api/v1/colores/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/tipos/**", "/api/v1/tipos_zapatillas/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/material/**", "/api/v1/materiales/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/talla/**", "/api/v1/tallass_zapatillas/**").permitAll()

                // Gestión de Zapatillas y Catálogo (Crear, Editar, Eliminar): ADMIN y VENDEDOR
                .requestMatchers(HttpMethod.POST, "/api/v1/zapatillas/**").hasAnyRole("ADMIN", "VENDEDOR")
                .requestMatchers(HttpMethod.PATCH, "/api/v1/zapatillas/**").hasAnyRole("ADMIN", "VENDEDOR")
                .requestMatchers(HttpMethod.PUT, "/api/v1/zapatillas/**").hasAnyRole("ADMIN", "VENDEDOR")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/zapatillas/**").hasRole("ADMIN")

                // Compras y Boletas: CLIENTE, VENDEDOR y ADMIN
                .requestMatchers(HttpMethod.POST, "/api/v1/compras/**").hasAnyRole("CLIENTE", "VENDEDOR", "ADMIN")
                .requestMatchers("/api/v1/boleta/**", "/api/v1/boletas/**").hasAnyRole("CLIENTE", "VENDEDOR", "ADMIN")

                // Clientes, Comunas, Regiones y Métodos de envío/pago
                .requestMatchers(HttpMethod.GET, "/api/v1/comunas/**", "/api/v1/region/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/metodos_envio/**", "/api/v1/metodo_pago/**").permitAll()
                .requestMatchers("/api/v1/clientes/**").hasAnyRole("ADMIN", "VENDEDOR", "CLIENTE")

                // Cualquier otra solicitud requiere estar autenticado
                .anyRequest().authenticated()
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}

