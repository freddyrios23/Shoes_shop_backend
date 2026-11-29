package com.example.Shoes_shop.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.Shoes_shop.model.Boletas;
import com.example.Shoes_shop.repository.BoletasRepository;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional
@Slf4j
public class BoletasService {
@Autowired
    private BoletasRepository boletasRepository;

    public List<Boletas> obtenerTodas(){
        log.info("Obteniendo todas las relaciones entre boletas y zapatillas");
        return boletasRepository.findAll();
    }

    //guardar relacion

    public String guardarRelacion(Boletas relacion) {

    log.info("Guardando relación entre boleta y zapatilla");

    if (relacion.getBoleta() == null) {
        throw new RuntimeException("Debe indicar una boleta");
    }

    if (relacion.getZapatilla() == null) {
        throw new RuntimeException("Debe indicar una zapatilla");
    }

    if (relacion.getCantidad() == null || relacion.getCantidad() < 1) {
        throw new RuntimeException("La cantidad debe ser mayor a cero");
    }

    Boletas guardada = boletasRepository.save(relacion);

    log.info("Relación guardada exitosamente");

    return "La zapatilla " + guardada.getZapatilla().getNombre()
        + " fue agregada a la boleta " + guardada.getBoleta().getId();
}
}
