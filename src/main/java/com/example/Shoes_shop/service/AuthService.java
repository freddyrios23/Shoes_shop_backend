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

    public AuthResponseDTO register(RegisterRequestDTO request) {
        log.info("Registrando usuario con email: {}", request.getEmail());

        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("El email ya se encuentra registrado");
        }

        Role userRole = request.getRole() != null ? request.getRole() : Role.CLIENTE;

        Usuario usuario = Usuario.builder()
                .nombre(request.getNombre())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(userRole)
                .build();

        usuarioRepository.save(usuario);
        String jwtToken = jwtService.generateToken(usuario);

        return AuthResponseDTO.builder()
                .token(jwtToken)
                .email(usuario.getEmail())
                .nombre(usuario.getNombre())
                .role(usuario.getRole())
                .build();
    }

    public AuthResponseDTO login(LoginRequestDTO request) {
        log.info("Iniciando sesión para: {}", request.getEmail());

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        String jwtToken = jwtService.generateToken(usuario);

        return AuthResponseDTO.builder()
                .token(jwtToken)
                .email(usuario.getEmail())
                .nombre(usuario.getNombre())
                .role(usuario.getRole())
                .build();
    }
}
