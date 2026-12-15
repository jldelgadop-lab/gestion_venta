package com.gestionventa.msorden.dao;

import com.gestionventa.msorden.model.Cliente;

import java.util.Optional;

public interface ClienteDao {
    Cliente insertar(String nombreCliente);

    Optional<Cliente> buscarPorId(Long idCliente);
}
