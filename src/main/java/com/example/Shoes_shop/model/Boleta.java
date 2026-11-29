package com.example.Shoes_shop.model;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "boleta")
public class Boleta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull
    @Column(nullable = false)
    private LocalDate fecha;

    @NotNull
    @Min(value = 1)
    @Column(nullable = false)
    private Integer total;

    @NotNull
    @Min(value = 1, message = "debe llevar al menos 1 zapatilla")
    @Column(nullable = false)
    private Integer cantidad;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "boleta")
    private List<Boletas> boletas;

    @ManyToOne
    @JoinColumn(name = "metodoEnvio_id", referencedColumnName = "id") // <- Obliga a buscar camelCase
    private MetodoEnvio metodoEnvio;

    // Busca la relación con MetodoPago y cámbiala a:
    @ManyToOne
    @JoinColumn(name = "metodoPago_id", referencedColumnName = "id")  // <- Obliga a buscar camelCase
    private MetodoPago metodoPago;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne
    @JoinColumn(name = "estado_carrito_id")
    private EstadoCarrito estadoCarrito;
}
