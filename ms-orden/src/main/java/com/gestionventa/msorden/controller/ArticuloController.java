package com.gestionventa.msorden.controller;

import com.gestionventa.msorden.dto.ArticuloRequest;
import com.gestionventa.msorden.model.Articulo;
import com.gestionventa.msorden.service.ArticuloService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/articulos")
public class ArticuloController {

    private final ArticuloService service;

    public ArticuloController(ArticuloService service) {
        this.service = service;
    }

    @GetMapping("/{idArticulo}")
    public Articulo obtener(@PathVariable Long idArticulo) {
        return service.obtenerPorId(idArticulo);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Articulo crear(@Valid @RequestBody ArticuloRequest request) {
        return service.crear(request);
    }
}
