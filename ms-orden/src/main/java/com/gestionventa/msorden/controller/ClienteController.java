package com.gestionventa.msorden.controller;

import com.gestionventa.msorden.dto.ClienteRequest;
import com.gestionventa.msorden.model.Cliente;
import com.gestionventa.msorden.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    @GetMapping("/{idCliente}")
    public Cliente obtener(@PathVariable Long idCliente) {
        return service.obtenerPorId(idCliente);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Cliente crear(@Valid @RequestBody ClienteRequest request) {
        return service.crear(request);
    }
}
