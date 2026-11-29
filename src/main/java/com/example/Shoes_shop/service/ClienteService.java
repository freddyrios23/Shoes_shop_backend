
package com.example.Shoes_shop.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.Shoes_shop.dto.ClienteDTO;
import com.example.Shoes_shop.model.Boleta;
import com.example.Shoes_shop.model.Cliente;
import com.example.Shoes_shop.repository.ClienteRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    // Convertir entidad Cliente a ClienteDTO
    public ClienteDTO convertirDTO(Cliente cliente) {

        ClienteDTO clienteDTO = new ClienteDTO();

        clienteDTO.setId(cliente.getId());
        clienteDTO.setRut(cliente.getRut());
        clienteDTO.setNombre(cliente.getNombre());
        clienteDTO.setTelefono(cliente.getTelefono());
        clienteDTO.setCorreo(cliente.getCorreo());
        clienteDTO.setDireccion(cliente.getDireccion());

        if (cliente.getComuna() != null) {
            clienteDTO.setComunaId(cliente.getComuna().getId());
        }

        if (cliente.getBoletas() != null) {
            clienteDTO.setBoletasId(
                cliente.getBoletas()
                    .stream()
                    .map(Boleta::getId)
                    .toList()
            );
        }

        return clienteDTO;
    }

    // Obtener todos los clientes
    public List<ClienteDTO> obtenertodos() {
        return clienteRepository.findAll()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    // Buscar cliente por ID
    public ClienteDTO buscarPorId(Integer id) {

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Cliente no encontrado")
                );

        return convertirDTO(cliente);
    }

    // Guardar cliente
    public Cliente guardarCliente(Cliente cliente) {
        return clienteRepository.save(cliente);
    }

    // Actualizar cliente
    public Cliente actualizarCliente(Integer id, Cliente cliente) {

        Cliente existente = clienteRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Cliente no encontrado")
                );

        if (cliente.getRut() != null) {
            existente.setRut(cliente.getRut());
        }

        if (cliente.getNombre() != null) {
            existente.setNombre(cliente.getNombre());
        }

        if (cliente.getTelefono() != null) {
            existente.setTelefono(cliente.getTelefono());
        }

        if (cliente.getCorreo() != null) {
            existente.setCorreo(cliente.getCorreo());
        }

        if (cliente.getDireccion() != null) {
            existente.setDireccion(cliente.getDireccion());
        }

        if (cliente.getComuna() != null) {
            existente.setComuna(cliente.getComuna());
        }

        if (cliente.getBoletas() != null) {
            existente.setBoletas(cliente.getBoletas());
        }

        return clienteRepository.save(existente);
    }

    // Eliminar cliente
    public String eliminarCliente(Integer id) {

        try {
            Cliente cliente = clienteRepository.findById(id)
                    .orElseThrow(() ->
                        new RuntimeException(
                            "No existe el cliente con ID " + id
                        )
                    );

            clienteRepository.delete(cliente);

            return "Cliente eliminado correctamente";

        } catch (Exception e) {
            return e.getMessage();
        }
    }
}
