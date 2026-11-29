package com.example.Shoes_shop.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.Shoes_shop.dto.ZapatillaDTO;
import com.example.Shoes_shop.model.Zapatilla;
import com.example.Shoes_shop.repository.ZapatillaRepository;
import com.example.Shoes_shop.repository.MarcaRepository;
import com.example.Shoes_shop.model.Marca;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional
@Slf4j
public class ZapatillaService {

    @Autowired
    private ZapatillaRepository zapatillaRepository;

    @Autowired
    private ZapatillasValidaciones zapatillasValidaciones;

    @Autowired
    private MarcaRepository marcaRepository;

    public List<ZapatillaDTO> obtenerTodas() {
        log.info("Obteniendo todas las zapatillas");

        return zapatillaRepository.findAll().stream().map(zapatillasValidaciones::convertirADTO).toList();
    }

    public List<ZapatillaDTO> buscarPorMarca(String marca) {
        log.info("Buscando zapatillas por marca: {}", marca);

        return zapatillaRepository.findByMarca_NombreIgnoreCase(marca)
                .stream()
                .map(zapatillasValidaciones::convertirADTO)
                .toList();
    }

    public ZapatillaDTO buscarPorId(Integer id) {
        log.info("Buscando zapatilla con id {}", id);

        Zapatilla zapatilla = zapatillaRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("No existe zapatilla con id {}", id);
                    return new RuntimeException("¡La Zapatilla no encontrada!");
                });

        log.info("Zapatilla encontrada: {}", zapatilla.getNombre());

        return zapatillasValidaciones.convertirADTO(zapatilla);
    }

    public ZapatillaDTO guardarZapatilla(Zapatilla zapatilla) {
        log.info("Guardando zapatilla {}", zapatilla.getNombre());

        if (zapatilla.getStock() == null) {
            zapatilla.setStock(0);
        }
        validarPrecioYStock(zapatilla.getPrecio(), zapatilla.getStock());
        if (zapatilla.getMarca() == null || zapatilla.getMarca().getId() == null) {
            throw new IllegalArgumentException("Debe seleccionar una marca");
        }
        Marca marca = marcaRepository.findById(zapatilla.getMarca().getId())
                .orElseThrow(() -> new IllegalArgumentException("La marca seleccionada no existe"));
        zapatilla.setMarca(marca);

        Zapatilla nuevaZapatilla = zapatillaRepository.save(zapatilla);

        log.info("Zapatilla guardada exitosamente con id {}", nuevaZapatilla.getId());

        return zapatillasValidaciones.convertirADTO(nuevaZapatilla);
    }

    public Zapatilla actualizarZapatilla(Integer id, Zapatilla zapatilla) {
        log.info("Actualizando zapatilla con id {}", id);

        Zapatilla zapato = zapatillaRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("No existe zapatilla con id {}", id);
                    return new RuntimeException("¡La zapatilla no existe en los registros!");
                });

        if (zapatilla.getNombre() != null) {
            zapato.setNombre(zapatilla.getNombre());
        }

        if (zapatilla.getPrecio() != null) {
            if (zapatilla.getPrecio() < 0) {
                throw new IllegalArgumentException("El precio no puede ser negativo");
            }
            zapato.setPrecio(zapatilla.getPrecio());
        }

        if (zapatilla.getStock() != null) {
            if (zapatilla.getStock() < 0) {
                throw new IllegalArgumentException("El stock no puede ser negativo");
            }
            zapato.setStock(zapatilla.getStock());
        }

        if (zapatilla.getImagen() != null) {
            zapato.setImagen(zapatilla.getImagen());
        }

        if (zapatilla.getMarca() != null && zapatilla.getMarca().getId() != null) {
            Marca marca = marcaRepository.findById(zapatilla.getMarca().getId())
                    .orElseThrow(() -> new IllegalArgumentException("La marca seleccionada no existe"));
            zapato.setMarca(marca);
        }

        Zapatilla zapatillaActualizada = zapatillaRepository.save(zapato);

        log.info("Zapatilla con id {} actualizada correctamente", id);

        return zapatillaActualizada;
    }

    public void eliminarZapatilla(Integer id) {
        log.info("Intentando eliminar zapatilla con id {}", id);

        Zapatilla zapatilla = zapatillaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "La zapatilla con el id " + id + " no existe"));

        zapatillaRepository.delete(zapatilla);
        log.info("Zapatilla eliminada correctamente: {}", zapatilla.getNombre());
    }

    private void validarPrecioYStock(Integer precio, Integer stock) {
        if (precio == null || precio < 0) {
            throw new IllegalArgumentException("El precio es obligatorio y no puede ser negativo");
        }
        if (stock == null || stock < 0) {
            throw new IllegalArgumentException("El stock es obligatorio y no puede ser negativo");
        }
    }
}