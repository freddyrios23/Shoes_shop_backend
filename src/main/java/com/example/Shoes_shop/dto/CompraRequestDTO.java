
package com.example.Shoes_shop.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class CompraRequestDTO {

    // Datos del cliente
    @NotBlank
    private String rut;

    @NotBlank
    private String nombre;

    @NotBlank
    private String telefono;

    @NotBlank
    @Email
    private String correo;

    @NotBlank
    private String direccion;

    @NotNull
    private Integer comunaId;

    // Identificadores de pago y envío
    @NotNull
    private Integer metodoPagoId;

    @NotNull
    private Integer metodoEnvioId;

    // Productos incluidos en la compra
    @NotEmpty
    @Valid
    private List<ProductoCompraDTO> productos;

    @Data
    public static class ProductoCompraDTO {

        @NotNull
        private Integer zapatillaId;

        @NotNull
        @Min(1)
        private Integer cantidad;
    }
}
