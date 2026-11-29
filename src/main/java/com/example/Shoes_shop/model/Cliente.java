
package com.example.Shoes_shop.model;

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
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "clientes")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "El RUT es obligatorio")
    @Size(min = 9, max = 15, message = "El RUT debe tener entre 9 y 15 caracteres")
    @Column(nullable = false, length = 15)
    private String rut;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 1, max = 150, message = "El nombre debe tener entre 1 y 150 caracteres")
    @Column(nullable = false, length = 150)
    private String nombre;

    @NotBlank(message = "El teléfono es obligatorio")
    @Size(min = 9, max = 12, message = "El teléfono debe tener entre 9 y 12 caracteres")
    @Column(nullable = false, length = 12)
    private String telefono;

    // Nuevo campo: correo electrónico del cliente
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no tiene un formato válido")
    @Column(length = 150)
    private String correo;

    // Nuevo campo: dirección de entrega
    @NotBlank(message = "La dirección es obligatoria")
    @Size(max = 200, message = "La dirección no puede superar los 200 caracteres")
    @Column(length = 200)
    private String direccion;

    @OneToMany(mappedBy = "cliente")
    private List<Boleta> boletas;

    @ManyToOne
    @JoinColumn(name = "comuna_id")
    private Comuna comuna;
}
