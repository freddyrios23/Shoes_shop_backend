package com.example.Shoes_shop.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.Shoes_shop.model.EstadoCarrito;

@Repository
public interface EstadoCarritoRepository extends JpaRepository<EstadoCarrito, Integer> {

    Optional<EstadoCarrito> findByNombre(String nombre);
}
