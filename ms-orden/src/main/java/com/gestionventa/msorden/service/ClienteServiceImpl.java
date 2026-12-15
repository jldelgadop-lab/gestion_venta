package com.gestionventa.msorden.service;

import com.gestionventa.msorden.dao.ClienteDao;
import com.gestionventa.msorden.dto.ClienteRequest;
import com.gestionventa.msorden.model.Cliente;
import com.gestionventa.msorden.exception.RecursoNoEncontradoException;
import org.springframework.stereotype.Service;

@Service
public class ClienteServiceImpl implements ClienteService {

    private final ClienteDao clienteDao;

    public ClienteServiceImpl(ClienteDao clienteDao) {
        this.clienteDao = clienteDao;
    }

    @Override
    public Cliente obtenerPorId(Long idCliente) {
        return clienteDao.buscarPorId(idCliente)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no existe: " + idCliente));
    }

    @Override
    public Cliente crear(ClienteRequest request) {
        return clienteDao.insertar(request.nombreCliente().trim());
    }
}
