package com.gestionventa.msorden.controller;

import com.gestionventa.msorden.dto.OrdenRequest;
import com.gestionventa.msorden.model.OrdenCabecera;
import com.gestionventa.msorden.service.OrdenService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/ordenes")
public class OrdenController {

    private final OrdenService service;

    public OrdenController(OrdenService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrdenCabecera crear(@Valid @RequestBody OrdenRequest request) {
        return service.crear(request);
    }

    @PutMapping("/{idOrdenVenta}/cancelar")
    public OrdenCabecera cancelar(@PathVariable Long idOrdenVenta) {
        return service.cancelar(idOrdenVenta);
    }

    @GetMapping("/{idOrdenVenta}")
    public OrdenCabecera obtener(@PathVariable Long idOrdenVenta) {
        return service.obtenerPorId(idOrdenVenta);
    }

    @GetMapping("/fecha-creacion")
    public List<OrdenCabecera> porFechaCreacion(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return service.listarPorFechaCreacion(desde, hasta);
    }

    /** estado: 1 = activo, 2 = cancelado (por defecto 2, que es el que tiene fecha de cancelación). */
    @GetMapping("/fecha-cancelacion")
    public List<OrdenCabecera> porFechaCancelacion(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "2") int estado) {
        return service.listarPorFechaCancelacion(desde, hasta, estado);
    }
}
