
package com.example.Shoes_shop.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.Shoes_shop.dto.CompraRequestDTO;
import com.example.Shoes_shop.dto.CompraResponseDTO;
import com.example.Shoes_shop.model.Boleta;
import com.example.Shoes_shop.model.Boletas;
import com.example.Shoes_shop.model.Cliente;
import com.example.Shoes_shop.model.Comuna;
import com.example.Shoes_shop.model.EstadoCarrito;
import com.example.Shoes_shop.model.MetodoEnvio;
import com.example.Shoes_shop.model.MetodoPago;
import com.example.Shoes_shop.model.Zapatilla;

import com.example.Shoes_shop.repository.BoletaRepository;
import com.example.Shoes_shop.repository.BoletasRepository;
import com.example.Shoes_shop.repository.ClienteRepository;
import com.example.Shoes_shop.repository.ComunaRepository;
import com.example.Shoes_shop.repository.EstadoCarritoRepository;
import com.example.Shoes_shop.repository.MetodoEnvioRepository;
import com.example.Shoes_shop.repository.MetodoPagoRepository;
import com.example.Shoes_shop.repository.ZapatillaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CompraService {

    private final ClienteRepository clienteRepository;
    private final ComunaRepository comunaRepository;
    private final MetodoPagoRepository metodoPagoRepository;
    private final MetodoEnvioRepository metodoEnvioRepository;
    private final EstadoCarritoRepository estadoCarritoRepository;
    private final ZapatillaRepository zapatillaRepository;
    private final BoletaRepository boletaRepository;
    private final BoletasRepository boletasRepository;

    @Transactional
    public CompraResponseDTO registrarCompra(CompraRequestDTO compra) {

        // 1. Buscar la comuna seleccionada
        Comuna comuna = comunaRepository.findById(compra.getComunaId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "La comuna no existe"));

        // 2. Buscar método de pago
        MetodoPago metodoPago = metodoPagoRepository
                .findById(compra.getMetodoPagoId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "El método de pago no existe"));

        // 3. Buscar método de envío
        MetodoEnvio metodoEnvio = metodoEnvioRepository
                .findById(compra.getMetodoEnvioId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "El método de envío no existe"));

        // 4. Buscar estado PENDIENTE
        EstadoCarrito estado = estadoCarritoRepository
                .findByNombre("PENDIENTE")
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "No existe el estado PENDIENTE"));

        // 5. Buscar cliente por RUT o registrar uno nuevo
        Cliente cliente = clienteRepository.findByRut(compra.getRut())
                .orElseGet(Cliente::new);

        cliente.setRut(compra.getRut());
        cliente.setNombre(compra.getNombre());
        cliente.setTelefono(compra.getTelefono());
        cliente.setCorreo(compra.getCorreo());
        cliente.setDireccion(compra.getDireccion());
        cliente.setComuna(comuna);

        cliente = clienteRepository.save(cliente);

        // 6. Preparar los detalles y calcular los importes
        List<Boletas> detalles = new ArrayList<>();

        long subtotal = 0;
        int cantidadTotal = 0;

        for (CompraRequestDTO.ProductoCompraDTO productoDTO
                : compra.getProductos()) {

            Zapatilla zapatilla = zapatillaRepository
                    .findById(productoDTO.getZapatillaId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "No existe la zapatilla con ID "
                                    + productoDTO.getZapatillaId()));

            int cantidad = productoDTO.getCantidad();

            subtotal = Math.addExact(
                    subtotal,
                    Math.multiplyExact(
                            (long) zapatilla.getPrecio(), cantidad));

            cantidadTotal = Math.addExact(cantidadTotal, cantidad);

            Boletas detalle = new Boletas();
            detalle.setZapatilla(zapatilla);
            detalle.setCantidad(cantidad);

            detalles.add(detalle);
        }

        // 7. Sumar el costo del envío
        long total = Math.addExact(
                subtotal,
                metodoEnvio.getCosto());

        // Evitar desbordamiento de los campos Integer de la boleta
        int totalFinal = Math.toIntExact(total);

        // 8. Crear la boleta
        Boleta boleta = new Boleta();

        boleta.setFecha(LocalDate.now());
        boleta.setTotal(totalFinal);
        boleta.setCantidad(cantidadTotal);
        boleta.setCliente(cliente);
        boleta.setMetodoPago(metodoPago);
        boleta.setMetodoEnvio(metodoEnvio);
        boleta.setEstadoCarrito(estado);

        // Guardar primero la boleta para obtener su ID
        Boleta boletaGuardada = boletaRepository.save(boleta);

        // 9. Asociar y guardar cada producto a la boleta
        for (Boletas detalle : detalles) {
            detalle.setBoleta(boletaGuardada);
            boletasRepository.save(detalle);
        }

        // 10. Preparar respuesta
        CompraResponseDTO respuesta = new CompraResponseDTO();

        respuesta.setBoletaId(boletaGuardada.getId());
        respuesta.setFecha(boletaGuardada.getFecha());
        respuesta.setTotal(totalFinal);
        respuesta.setCantidad(cantidadTotal);
        respuesta.setEstado(estado.getNombre());

        return respuesta;
    }
}
