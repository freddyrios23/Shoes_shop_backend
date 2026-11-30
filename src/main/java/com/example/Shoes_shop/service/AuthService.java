
package com.example.Shoes_shop.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.Shoes_shop.dto.AuthResponseDTO;
import com.example.Shoes_shop.dto.LoginRequestDTO;
import com.example.Shoes_shop.dto.RegisterRequestDTO;
import com.example.Shoes_shop.model.Role;
import com.example.Shoes_shop.model.Usuario;
import com.example.Shoes_shop.repository.UsuarioRepository;
import com.example.Shoes_shop.security.JwtService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AuthService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private AuthenticationManager authenticationManager;

    // REGISTRO DE USUARIOS
    public AuthResponseDTO register(RegisterRequestDTO request) {

        log.info("Registrando usuario con email: {}", request.getEmail());

        // Comprobar si el correo ya está registrado
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("El email ya se encuentra registrado");
        }

        // Todos los registros públicos tendrán el rol CLIENTE
        Role userRole = Role.CLIENTE;

        // Crear usuario y cifrar su contraseña
        Usuario usuario = Usuario.builder()
                .nombre(request.getNombre())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(userRole)
                .build();

        // Guardar usuario en la base de datos
        usuarioRepository.save(usuario);

        // Generar token JWT
        String jwtToken = jwtService.generateToken(usuario);

        // Devolver información de autenticación
        return AuthResponseDTO.builder()
                .token(jwtToken)
                .email(usuario.getEmail())
                .nombre(usuario.getNombre())
                .role(usuario.getRole())
                .build();
    }

    // INICIO DE SESIÓN
    public AuthResponseDTO login(LoginRequestDTO request) {

        log.info("Iniciando sesión para: {}", request.getEmail());

        // Validar correo y contraseña
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // Buscar usuario autenticado
        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Generar token JWT
        String jwtToken = jwtService.generateToken(usuario);

        // Devolver información del usuario y token
        return AuthResponseDTO.builder()
                .token(jwtToken)
                .email(usuario.getEmail())
                .nombre(usuario.getNombre())
                .role(usuario.getRole())
                .build();
    }
}
