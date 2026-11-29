
package com.example.Shoes_shop.dto;

import java.time.LocalDate;

import lombok.Data;

@Data
public class CompraResponseDTO {

    private Integer boletaId;
    private LocalDate fecha;
    private Integer total;
    private Integer cantidad;
    private String estado;

}
