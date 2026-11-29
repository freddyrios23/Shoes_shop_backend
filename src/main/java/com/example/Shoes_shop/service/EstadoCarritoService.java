package com.example.Shoes_shop.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.Shoes_shop.model.EstadoCarrito;
import com.example.Shoes_shop.repository.EstadoCarritoRepository;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional
@Slf4j
public class EstadoCarritoService {

    @Autowired
    private EstadoCarritoRepository estadoCarritoRepository;

    public List<EstadoCarrito> obtenerTodos() {
        log.info("Obteniendo todos los estados del carrito");
        return estadoCarritoRepository.findAll();
    }

    public EstadoCarrito buscarPorId(Integer id) {
        log.info("Buscando estado con id {}", id);

        return estadoCarritoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Estado no encontrado"));
    }

    public EstadoCarrito guardarEstado(EstadoCarrito estado) {
        log.info("Guardando estado del carrito");
        return estadoCarritoRepository.save(estado);
    }

    public EstadoCarrito actualizarEstado(Integer id, EstadoCarrito estado) {
        log.info("Actualizando estado con id {}", id);

        EstadoCarrito existente = buscarPorId(id);

        if (estado.getNombre() != null) {
            existente.setNombre(estado.getNombre());
        }

        return estadoCarritoRepository.save(existente);
    }

    public String eliminarEstado(Integer id) {
        log.info("Eliminando estado con id {}", id);

        EstadoCarrito estado = buscarPorId(id);
        estadoCarritoRepository.delete(estado);

        return "Estado eliminado correctamente";
    }
}
