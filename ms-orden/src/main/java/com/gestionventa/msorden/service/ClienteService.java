package com.gestionventa.msorden.service;

import com.gestionventa.msorden.dto.ClienteRequest;
import com.gestionventa.msorden.model.Cliente;

public interface ClienteService {
    Cliente obtenerPorId(Long idCliente);

    Cliente crear(ClienteRequest request);
}
