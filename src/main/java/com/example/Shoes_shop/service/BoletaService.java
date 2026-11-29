package com.example.Shoes_shop.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.Shoes_shop.dto.BoletaDTO;
import com.example.Shoes_shop.model.Boleta;
import com.example.Shoes_shop.model.EstadoCarrito;
import com.example.Shoes_shop.repository.BoletaRepository;
import com.example.Shoes_shop.repository.EstadoCarritoRepository;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional
@Slf4j
public class BoletaService {

    @Autowired
    private BoletaRepository boletaRepository;

    @Autowired
    private EstadoCarritoRepository estadoCarritoRepository;

    // Convertir Boleta a DTO
    private BoletaDTO convertirDTO(Boleta boleta) {
        BoletaDTO boletaDto = new BoletaDTO();

        boletaDto.setId(boleta.getId());
        boletaDto.setFecha(boleta.getFecha());
        boletaDto.setTotal(boleta.getTotal());
        boletaDto.setCantidad(boleta.getCantidad());

        if (boleta.getBoletas() != null) {
            boletaDto.setZapatillasId(
                boleta.getBoletas().stream()
                    .filter(b -> b.getZapatilla() != null)
                    .map(b -> b.getZapatilla().getId())
                    .toList()
            );
        }

        if (boleta.getEstadoCarrito() != null) {
            boletaDto.setEstado(boleta.getEstadoCarrito().getNombre());
        }

        return boletaDto;
    }

    // Obtener todas las boletas
    public List<BoletaDTO> obtenerTodas() {
        log.info("Obteniendo todas las Boletas");

        return boletaRepository.findAll()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    // Buscar boleta por ID
    public BoletaDTO buscarPorId(Integer id) {
        log.info("Buscando boleta con id {}", id);

        Boleta boleta = boletaRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("No existe boleta con id {}", id);
                    return new RuntimeException("¡La Boleta no fue encontrada!");
                });

        log.info("Boleta encontrada con id {}", boleta.getId());

        return convertirDTO(boleta);
    }

    // Guardar nueva boleta
    public BoletaDTO guardarBoleta(Boleta boleta) {
        log.info("Guardando boleta con fecha {}", boleta.getFecha());

        EstadoCarrito estado = estadoCarritoRepository.findByNombre("PENDIENTE")
                .orElseThrow(() -> new RuntimeException("No existe el estado PENDIENTE"));

        boleta.setEstadoCarrito(estado);

        Boleta entidadGuardada = boletaRepository.save(boleta);

        log.info("Boleta guardada exitosamente con id {}", entidadGuardada.getId());

        return convertirDTO(entidadGuardada);
    }

    // Actualizar boleta
    public Boleta actualizarBoleta(Integer id, Boleta boleta) {
        log.info("Actualizando boleta con id {}", id);

        Boleta ticket = boletaRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("No existe boleta con id {}", id);
                    return new RuntimeException("¡La Boleta no fue encontrada!");
                });

        if (boleta.getFecha() != null) {
            ticket.setFecha(boleta.getFecha());
        }

        if (boleta.getTotal() != null) {
            ticket.setTotal(boleta.getTotal());
        }

        if (boleta.getCantidad() != null) {
            ticket.setCantidad(boleta.getCantidad());
        }

        if (boleta.getBoletas() != null) {
            ticket.setBoletas(boleta.getBoletas());
        }

        return boletaRepository.save(ticket);
    }

    // Eliminar boleta
    public String eliminarBoleta(Integer id) {
        log.info("Eliminando boleta con id {}", id);

        try {
            Boleta boleta = boletaRepository.findById(id)
                    .orElseThrow(() -> {
                        log.warn("No existe boleta con id {}", id);
                        return new RuntimeException(
                                "¡Imposible eliminar! La boleta con el id " + id + " no existe"
                        );
                    });

            boletaRepository.delete(boleta);

            log.info("Boleta eliminada con id {}", boleta.getId());

            return "La boleta '" + boleta.getId() + "' ha sido eliminada exitosamente";

        } catch (Exception e) {
            log.error("Error al eliminar boleta con id {}", id, e);
            return e.getMessage();
        }
    }

    // Buscar boleta asociada a una zapatilla
    public BoletaDTO buscarPorZapatilla(Integer zapatillaId) {
        log.info("Buscando boleta asociada a zapatilla con id {}", zapatillaId);

        Boleta boleta = boletaRepository.findFirstByBoletas_Zapatilla_Id(zapatillaId)
                .orElseThrow(() -> {
                    log.warn("No existe boleta asociada a zapatilla con id {}", zapatillaId);
                    return new RuntimeException("¡No se encontró boleta para esa zapatilla!");
                });

        log.info("Boleta encontrada para zapatilla con id {}", zapatillaId);

        return convertirDTO(boleta);
    }
}
