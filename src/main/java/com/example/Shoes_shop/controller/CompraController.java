
package com.example.Shoes_shop.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.Shoes_shop.dto.CompraRequestDTO;
import com.example.Shoes_shop.dto.CompraResponseDTO;
import com.example.Shoes_shop.service.CompraService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/compras")
@RequiredArgsConstructor
@Tag(name = "Compras", description = "Registro de compras completas")
public class CompraController {

    private final CompraService compraService;

    @PostMapping
    @Operation(summary = "Registrar una compra completa")
    public ResponseEntity<CompraResponseDTO> registrarCompra(
            @Valid @RequestBody CompraRequestDTO compra,
            Authentication authentication) {

        // Obtenemos el correo del usuario autenticado mediante JWT
        String correoUsuario = authentication.getName();

        // Registramos la compra asociada al usuario autenticado
        CompraResponseDTO respuesta =
                compraService.registrarCompra(compra, correoUsuario);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(respuesta);
    }
}
