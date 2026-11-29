package com.example.Shoes_shop.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.Shoes_shop.assemblers.EstadoCarritoModelAssembler;
import com.example.Shoes_shop.model.EstadoCarrito;
import com.example.Shoes_shop.service.EstadoCarritoService;

import jakarta.validation.Valid;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Estado Carrito", description = "Endpoints para gestionar los estados del carrito")
@RestController
@RequestMapping("/api/v1/estado-carrito")
public class EstadoCarritoController {

    @Autowired
    private EstadoCarritoService estadoCarritoService;

    @Autowired
    private EstadoCarritoModelAssembler assembler;

    @Operation(summary = "Listar todos los estados")
    @GetMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<CollectionModel<EntityModel<EstadoCarrito>>> obtenerTodos() {

        List<EntityModel<EstadoCarrito>> estados = estadoCarritoService.obtenerTodos()
                .stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());

        if (estados.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(CollectionModel.of(
                estados,
                linkTo(methodOn(EstadoCarritoController.class).obtenerTodos()).withSelfRel()
        ));
    }

    @Operation(summary = "Buscar estado por ID")
    @GetMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<EntityModel<EstadoCarrito>> buscarPorId(@PathVariable Integer id) {
        try {
            EstadoCarrito estado = estadoCarritoService.buscarPorId(id);
            return ResponseEntity.ok(assembler.toModel(estado));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Registrar nuevo estado")
    @PostMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<EntityModel<EstadoCarrito>> registrar(
            @Valid @RequestBody EstadoCarrito estado) {
        try {
            EstadoCarrito nuevoEstado = estadoCarritoService.guardarEstado(estado);

            return ResponseEntity
                    .created(linkTo(methodOn(EstadoCarritoController.class)
                            .buscarPorId(nuevoEstado.getId())).toUri())
                    .body(assembler.toModel(nuevoEstado));

        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "Actualizar estado")
    @PutMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<EntityModel<EstadoCarrito>> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody EstadoCarrito estado) {
        try {
            EstadoCarrito actualizado = estadoCarritoService.actualizarEstado(id, estado);
            return ResponseEntity.ok(assembler.toModel(actualizado));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Eliminar estado")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        try {
            estadoCarritoService.eliminarEstado(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
