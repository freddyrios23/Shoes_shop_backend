package com.example.Shoes_shop.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.example.Shoes_shop.dto.BoletaDTO;
import com.example.Shoes_shop.dto.ZapatillaDTO;
import com.example.Shoes_shop.model.Zapatilla;

import reactor.core.publisher.Mono;

@Service
public class ZapatillasValidaciones {

    @Autowired
    private WebClient.Builder webClientBuilder;

    public BoletaDTO obtenerBoleta(Integer id) {
        BoletaDTO boletaRecuperada = new BoletaDTO();

        try {
            BoletaDTO resultado = webClientBuilder.build()
                    .get()
                    .uri("http://shoes-shop/api/v1/boleta/buscar-por-zapatilla/" + id)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, response -> Mono.empty())
                    .bodyToMono(BoletaDTO.class)
                    .block();

            if (resultado != null) {
                return resultado;
            }

            boletaRecuperada.setId(0);
            boletaRecuperada.setZapatillasId(List.of(id));
            boletaRecuperada.setFecha(null);
            boletaRecuperada.setTotal(-1);
            boletaRecuperada.setCantidad(0);
            return boletaRecuperada;

        } catch (Exception e) {
            boletaRecuperada.setId(0);
            boletaRecuperada.setZapatillasId(List.of(id));
            boletaRecuperada.setFecha(null);
            boletaRecuperada.setTotal(-2);
            boletaRecuperada.setCantidad(0);
            return boletaRecuperada;
        }
    }

    public ZapatillaDTO convertirADTO(Zapatilla zapatilla) {
        ZapatillaDTO dto = new ZapatillaDTO();

        dto.setId(zapatilla.getId());
        dto.setNombre(zapatilla.getNombre());
        dto.setPrecio(zapatilla.getPrecio());
        dto.setStock(zapatilla.getStock());
        dto.setImagen(zapatilla.getImagen());
        if (zapatilla.getMarca() != null) {
            dto.setMarcaId(zapatilla.getMarca().getId());
            dto.setNombreMarca(zapatilla.getMarca().getNombre());
        }

        dto.setBoleta(obtenerBoleta(zapatilla.getId()));

        return dto;
    }
}