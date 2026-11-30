
package com.example.Shoes_shop.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.Shoes_shop.model.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> {

    // Buscar cliente por RUT
    Optional<Cliente> findByRut(String rut);

    // Buscar cliente por correo
    Optional<Cliente> findByCorreo(String correo);
}
