package com.example.Shoes_shop.assemblers;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import com.example.Shoes_shop.controller.EstadoCarritoController;
import com.example.Shoes_shop.model.EstadoCarrito;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class EstadoCarritoModelAssembler implements RepresentationModelAssembler<EstadoCarrito, EntityModel<EstadoCarrito>> {

    @Override
    public EntityModel<EstadoCarrito> toModel(EstadoCarrito estado) {
        return EntityModel.of(estado,
                linkTo(methodOn(EstadoCarritoController.class).buscarPorId(estado.getId())).withSelfRel(),
                linkTo(methodOn(EstadoCarritoController.class).obtenerTodos()).withRel("estados")
        );
    }
}
